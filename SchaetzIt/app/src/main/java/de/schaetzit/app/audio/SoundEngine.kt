package de.schaetzit.app.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

enum class Sfx { CLACK, WHOOSH, FLIP, SLIDE, SNAP, PLOPP, SUCCESS, FAIL, DRUMROLL, HEARTBEAT, FANFARE, TICK, POINTS, SWITCH }

enum class Haptic { TICK, CLICK, DOUBT, SUCCESS }

enum class MusicTrack { MENU, GAME }

/**
 * Procedurally synthesised sound effects and music (no external audio files).
 * Effects are synthesised once in the background and kept in memory (no latency hiccups).
 * Respects audio focus: pauses when another app takes focus, ducks when asked to.
 */
class SoundEngine(private val context: Context) {
    private val rate = 22050
    private val executor = Executors.newSingleThreadExecutor()
    private val buffers = HashMap<Sfx, ShortArray>()
    private var musicTrack: AudioTrack? = null
    private var currentTrack: MusicTrack? = null
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private var focusRequest: AudioFocusRequest? = null
    @Volatile private var ducked = false
    @Volatile private var pausedByFocus = false
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= 31) {
        (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION") context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    var sfxOn = true
    var musicOn = true
    var hapticsOn = true
    var masterVolume = 0.8f
        set(v) { field = v; applyMusicVolume() }
    var musicVolume = 0.5f
        set(v) { field = v; applyMusicVolume() }
    var sfxVolume = 0.9f

    private val attributesGame = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
    private val attributesMusic = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()

    private val focusListener = AudioManager.OnAudioFocusChangeListener { change ->
        when (change) {
            AudioManager.AUDIOFOCUS_LOSS, AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> { pausedByFocus = true; executor.execute { runCatching { musicTrack?.pause() } } }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> { ducked = true; applyMusicVolume() }
            AudioManager.AUDIOFOCUS_GAIN -> {
                ducked = false; applyMusicVolume()
                if (pausedByFocus) { pausedByFocus = false; executor.execute { runCatching { musicTrack?.play() } } }
            }
        }
    }

    init { executor.execute { Sfx.entries.forEach { buffers[it] = synth(it) } } }

    private fun applyMusicVolume() {
        val v = masterVolume * musicVolume * 0.6f * if (ducked) 0.3f else 1f
        runCatching { musicTrack?.setVolume(v) }
    }

    fun play(s: Sfx) {
        if (!sfxOn || masterVolume * sfxVolume <= 0f) return
        executor.execute {
            val data = buffers[s] ?: synth(s).also { buffers[s] = it }
            try {
                val track = AudioTrack.Builder()
                    .setAudioAttributes(attributesGame)
                    .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(rate).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                    .setBufferSizeInBytes(data.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(data, 0, data.size)
                track.setVolume(masterVolume * sfxVolume)
                track.setNotificationMarkerPosition(data.size - 1)
                track.setPlaybackPositionUpdateListener(object : AudioTrack.OnPlaybackPositionUpdateListener {
                    override fun onMarkerReached(t: AudioTrack) { t.release() }
                    override fun onPeriodicNotification(t: AudioTrack) {}
                })
                track.play()
            } catch (_: Exception) { }
        }
    }

    /** Haptic patterns; devices without a vibrator are simply skipped. */
    fun haptic(kind: Haptic = Haptic.TICK) {
        if (!hapticsOn) return
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        try {
            val effect = when (kind) {
                Haptic.TICK -> if (Build.VERSION.SDK_INT >= 29) VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK) else VibrationEffect.createOneShot(10, VibrationEffect.DEFAULT_AMPLITUDE)
                Haptic.CLICK -> if (Build.VERSION.SDK_INT >= 29) VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK) else VibrationEffect.createOneShot(25, VibrationEffect.DEFAULT_AMPLITUDE)
                Haptic.DOUBT -> VibrationEffect.createWaveform(longArrayOf(0, 40, 90, 60), -1) // double pulse ("heartbeat")
                Haptic.SUCCESS -> VibrationEffect.createWaveform(longArrayOf(0, 20, 60, 20, 60, 50), -1)
            }
            v.vibrate(effect)
        } catch (_: Exception) { }
    }

    /** Backwards compatible helper. */
    fun haptic(strong: Boolean) = haptic(if (strong) Haptic.DOUBT else Haptic.TICK)

    fun setMusic(track: MusicTrack?) {
        executor.execute {
            val wanted = if (musicOn) track else null
            if (wanted == currentTrack && (wanted == null || musicTrack != null)) return@execute
            musicTrack?.let { runCatching { it.stop(); it.release() } }
            musicTrack = null
            currentTrack = wanted
            if (wanted == null) { abandonFocus(); return@execute }
            if (!requestFocus()) return@execute
            val data = if (wanted == MusicTrack.MENU) MusicSynth.menuLoop(rate) else MusicSynth.gameLoop(rate)
            try {
                val t = AudioTrack.Builder()
                    .setAudioAttributes(attributesMusic)
                    .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(rate).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                    .setBufferSizeInBytes(data.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                t.write(data, 0, data.size)
                t.setLoopPoints(0, data.size, -1)
                musicTrack = t
                applyMusicVolume()
                t.play()
            } catch (_: Exception) { }
        }
    }

    private fun requestFocus(): Boolean {
        val am = audioManager ?: return true
        return try {
            if (Build.VERSION.SDK_INT >= 26) {
                val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN).setAudioAttributes(attributesMusic)
                    .setWillPauseWhenDucked(false).setOnAudioFocusChangeListener(focusListener).build()
                focusRequest = req
                am.requestAudioFocus(req) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
            } else true
        } catch (_: Exception) { true }
    }

    private fun abandonFocus() {
        val am = audioManager ?: return
        focusRequest?.let { runCatching { am.abandonAudioFocusRequest(it) } }
        focusRequest = null
    }

    fun pauseMusic() = executor.execute { runCatching { musicTrack?.pause() } }
    fun resumeMusic() = executor.execute { if (!pausedByFocus) runCatching { musicTrack?.play() } }

    // ---------------------------------------------------------------- synthesis

    private fun synth(s: Sfx): ShortArray = when (s) {
        Sfx.CLACK -> wood(0.09, 1800.0)
        Sfx.SNAP -> wood(0.07, 2400.0)
        Sfx.PLOPP -> plopp()
        Sfx.FLIP -> concat(wood(0.06, 1300.0), silence(0.07), wood(0.07, 1600.0))
        Sfx.WHOOSH -> noiseSweep(0.35, 300.0, 2600.0)
        Sfx.SLIDE -> noiseSweep(0.22, 900.0, 500.0, gain = 0.35)
        Sfx.TICK -> tone(0.03, 1500.0, 0.25)
        Sfx.SUCCESS -> concat(tone(0.09, 523.25), tone(0.09, 659.25), tone(0.16, 783.99))
        Sfx.FAIL -> concat(tone(0.14, 392.0, wave = 1), tone(0.24, 311.13, wave = 1))
        Sfx.POINTS -> concat(tone(0.06, 880.0, 0.35), tone(0.1, 1318.5, 0.35))
        Sfx.DRUMROLL -> drumroll(0.9)
        Sfx.HEARTBEAT -> concat(thump(), silence(0.12), thump(), silence(0.4), thump(), silence(0.12), thump())
        Sfx.FANFARE -> concat(tone(0.12, 523.25), tone(0.12, 659.25), tone(0.12, 783.99), tone(0.4, 1046.5))
        Sfx.SWITCH -> concat(tone(0.07, 659.25, 0.35), tone(0.07, 880.0, 0.35), tone(0.12, 1174.7, 0.35))
    }

    private fun n(sec: Double) = (sec * rate).toInt()
    private fun silence(sec: Double) = ShortArray(n(sec))
    private fun concat(vararg parts: ShortArray): ShortArray {
        val out = ShortArray(parts.sumOf { it.size })
        var i = 0
        parts.forEach { it.copyInto(out, i); i += it.size }
        return out
    }

    private fun wood(sec: Double, freq: Double): ShortArray {
        val rnd = Random(freq.toInt())
        return ShortArray(n(sec)) { i ->
            val t = i.toDouble() / rate
            val env = exp(-t * 55)
            val v = sin(2 * PI * freq * t) * 0.6 + sin(2 * PI * freq * 2.7 * t) * 0.25 + (rnd.nextDouble() - 0.5) * exp(-t * 400) * 0.8
            (v * env * 0.8 * Short.MAX_VALUE).toInt().toShort()
        }
    }

    /** "Plopp": short downward pitch glide. */
    private fun plopp(): ShortArray {
        val len = n(0.11)
        var ph = 0.0
        return ShortArray(len) { i ->
            val t = i.toDouble() / rate
            val f = 900.0 * exp(-t * 18) + 180.0
            ph += 2 * PI * f / rate
            (sin(ph) * exp(-t * 30) * 0.7 * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun thump(): ShortArray {
        val len = n(0.12)
        return ShortArray(len) { i ->
            val t = i.toDouble() / rate
            (sin(2 * PI * 60 * t) * exp(-t * 28) * 0.9 * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun tone(sec: Double, freq: Double, gain: Double = 0.5, wave: Int = 0): ShortArray {
        val len = n(sec)
        return ShortArray(len) { i ->
            val t = i.toDouble() / rate
            val attack = (i / (rate * 0.005)).coerceAtMost(1.0)
            val release = ((len - i) / (rate * 0.03)).coerceAtMost(1.0)
            val ph = (freq * t) % 1.0
            val w = if (wave == 0) sin(2 * PI * ph) else (4 * kotlin.math.abs(ph - 0.5) - 1)
            (w * gain * attack * release * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun noiseSweep(sec: Double, f0: Double, f1: Double, gain: Double = 0.5): ShortArray {
        val len = n(sec)
        val rnd = Random(7)
        var y = 0.0
        return ShortArray(len) { i ->
            val p = i.toDouble() / len
            val a = (2 * PI * (f0 + (f1 - f0) * p) / rate).coerceAtMost(1.0)
            y += a * ((rnd.nextDouble() * 2 - 1) - y)
            (y * sin(PI * p) * gain * 2.2 * Short.MAX_VALUE).coerceIn(-32000.0, 32000.0).toInt().toShort()
        }
    }

    private fun drumroll(sec: Double): ShortArray {
        val len = n(sec)
        val rnd = Random(3)
        val hit = n(0.045)
        return ShortArray(len) { i ->
            val local = (i % hit).toDouble() / rate
            val grow = 0.3 + 0.7 * i / len
            ((rnd.nextDouble() * 2 - 1) * exp(-local * 70) * grow * 0.55 * Short.MAX_VALUE).toInt().toShort()
        }
    }
}

/** Two short, original, procedurally synthesised loops (menu: calm; game: a bit livelier). */
object MusicSynth {
    private fun hz(m: Int) = 440.0 * Math.pow(2.0, (m - 69) / 12.0)

    private fun render(rate: Int, bpm: Double, roots: IntArray, minor: BooleanArray, melody: IntArray, melodyGain: Double, swing: Boolean): ShortArray {
        val beat = 60.0 / bpm
        val bars = roots.size
        val len = (bars * 4 * beat * rate).toInt()
        val out = DoubleArray(len)
        fun add(start: Double, dur: Double, freq: Double, gain: Double, decay: Double, tri: Boolean) {
            val s = (start * rate).toInt()
            val e = minOf(len, ((start + dur) * rate).toInt())
            for (i in s until e) {
                val t = (i - s).toDouble() / rate
                val ph = (freq * t) % 1.0
                val w = if (tri) 4 * kotlin.math.abs(ph - 0.5) - 1 else sin(2 * PI * ph)
                out[i] += w * gain * exp(-t * decay) * ((i - s) / (rate * 0.008)).coerceAtMost(1.0) * ((e - i) / (rate * 0.02)).coerceAtMost(1.0)
            }
        }
        for (bar in 0 until bars) {
            val t0 = bar * 4 * beat
            val r = roots[bar]
            val third = if (minor[bar]) 3 else 4
            add(t0, beat * 1.8, hz(r - 12), 0.30, 2.0, true)
            add(t0 + 2 * beat, beat * 1.8, hz(r - 12 + 7), 0.26, 2.0, true)
            for (b in 0 until 4) listOf(0, third, 7).forEach { add(t0 + b * beat + beat / 2, beat * 0.35, hz(r + 12 + it), 0.055, 7.0, false) }
            for (k in 0 until 8) {
                if ((k + bar) % 3 == 2) continue
                val m = r + 24 + melody[(k + bar * 3) % melody.size].let { if (minor[bar] && it == 4) 3 else it }
                val off = if (swing && k % 2 == 1) beat * 0.08 else 0.0
                add(t0 + k * beat / 2 + off, beat * 0.45, hz(m), melodyGain, 5.0, false)
            }
        }
        val peak = out.maxOf { kotlin.math.abs(it) }.coerceAtLeast(1e-6)
        return ShortArray(len) { (out[it] / peak * 0.8 * Short.MAX_VALUE).toInt().toShort() }
    }

    fun menuLoop(rate: Int) = render(rate, 92.0, intArrayOf(48, 45, 41, 43, 48, 45, 50, 43), booleanArrayOf(false, true, false, false, false, true, true, false),
        intArrayOf(0, 4, 7, 12, 7, 4, 9, 7), 0.06, swing = false)

    fun gameLoop(rate: Int) = render(rate, 112.0, intArrayOf(43, 48, 45, 41, 43, 48, 50, 43), booleanArrayOf(false, false, true, false, false, false, true, false),
        intArrayOf(7, 4, 0, 4, 9, 7, 12, 9), 0.07, swing = true)
}
