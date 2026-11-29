package de.schaetzit.app.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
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

enum class Sfx { CLACK, WHOOSH, FLIP, SLIDE, SNAP, SUCCESS, FAIL, DRUMROLL, FANFARE, TICK, POINTS }

/**
 * All sounds are synthesised at runtime – no external audio files are used.
 */
class SoundEngine(context: Context) {
    private val rate = 22050
    private val executor = Executors.newSingleThreadExecutor()
    private val buffers = HashMap<Sfx, ShortArray>()
    private var musicTrack: AudioTrack? = null
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= 31) {
        (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION") context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    var sfxOn = true
    var hapticsOn = true
    var volume = 0.7f
        set(value) { field = value; musicTrack?.setVolume(value * 0.35f) }

    init {
        executor.execute { Sfx.entries.forEach { buffers[it] = synth(it) } }
    }

    fun play(s: Sfx) {
        if (!sfxOn || volume <= 0f) return
        executor.execute {
            val data = buffers[s] ?: synth(s).also { buffers[s] = it }
            try {
                val track = AudioTrack.Builder()
                    .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                    .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(rate).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                    .setBufferSizeInBytes(data.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(data, 0, data.size)
                track.setVolume(volume)
                track.setNotificationMarkerPosition(data.size - 1)
                track.setPlaybackPositionUpdateListener(object : AudioTrack.OnPlaybackPositionUpdateListener {
                    override fun onMarkerReached(t: AudioTrack) { t.release() }
                    override fun onPeriodicNotification(t: AudioTrack) {}
                })
                track.play()
            } catch (_: Exception) { }
        }
    }

    fun haptic(strong: Boolean = false) {
        if (!hapticsOn) return
        val v = vibrator ?: return
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                v.vibrate(VibrationEffect.createPredefined(if (strong) VibrationEffect.EFFECT_HEAVY_CLICK else VibrationEffect.EFFECT_TICK))
            } else {
                v.vibrate(VibrationEffect.createOneShot(if (strong) 40 else 15, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        } catch (_: Exception) { }
    }

    fun setMusic(on: Boolean) {
        executor.execute {
            if (on && musicTrack == null) {
                val data = MusicSynth.loop(rate)
                try {
                    val t = AudioTrack.Builder()
                        .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
                        .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(rate).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                        .setBufferSizeInBytes(data.size * 2)
                        .setTransferMode(AudioTrack.MODE_STATIC)
                        .build()
                    t.write(data, 0, data.size)
                    t.setLoopPoints(0, data.size, -1)
                    t.setVolume(volume * 0.35f)
                    t.play()
                    musicTrack = t
                } catch (_: Exception) { }
            } else if (!on) {
                musicTrack?.let { runCatching { it.stop(); it.release() } }
                musicTrack = null
            }
        }
    }

    fun pauseMusic() = executor.execute { runCatching { musicTrack?.pause() } }
    fun resumeMusic() = executor.execute { runCatching { musicTrack?.play() } }

    // ---------------------------------------------------------------- synthesis

    private fun synth(s: Sfx): ShortArray = when (s) {
        Sfx.CLACK -> wood(0.09, 1800.0)
        Sfx.SNAP -> wood(0.07, 2400.0)
        Sfx.FLIP -> concat(wood(0.06, 1300.0), silence(0.07), wood(0.07, 1600.0))
        Sfx.WHOOSH -> noiseSweep(0.35, 300.0, 2600.0)
        Sfx.SLIDE -> noiseSweep(0.22, 900.0, 500.0, gain = 0.35)
        Sfx.TICK -> tone(0.03, 1500.0, 0.25)
        Sfx.SUCCESS -> concat(tone(0.09, 523.25), tone(0.09, 659.25), tone(0.16, 783.99))
        Sfx.FAIL -> concat(tone(0.14, 392.0, wave = 1), tone(0.24, 311.13, wave = 1))
        Sfx.POINTS -> concat(tone(0.06, 880.0, 0.35), tone(0.1, 1318.5, 0.35))
        Sfx.DRUMROLL -> drumroll(0.9)
        Sfx.FANFARE -> concat(tone(0.12, 523.25), tone(0.12, 659.25), tone(0.12, 783.99), tone(0.4, 1046.5))
    }

    private fun n(sec: Double) = (sec * rate).toInt()

    private fun silence(sec: Double) = ShortArray(n(sec))

    private fun concat(vararg parts: ShortArray): ShortArray {
        val out = ShortArray(parts.sumOf { it.size })
        var i = 0
        parts.forEach { it.copyInto(out, i); i += it.size }
        return out
    }

    /** Short percussive "wooden block" sound: damped sine + noise click. */
    private fun wood(sec: Double, freq: Double): ShortArray {
        val rnd = Random(freq.toInt())
        return ShortArray(n(sec)) { i ->
            val t = i.toDouble() / rate
            val env = exp(-t * 55)
            val v = sin(2 * PI * freq * t) * 0.6 + sin(2 * PI * freq * 2.7 * t) * 0.25 + (rnd.nextDouble() - 0.5) * exp(-t * 400) * 0.8
            (v * env * 0.8 * Short.MAX_VALUE).toInt().toShort()
        }
    }

    /** wave: 0 = sine, 1 = triangle */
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

    /** Filtered noise with a moving one-pole low-pass cutoff. */
    private fun noiseSweep(sec: Double, f0: Double, f1: Double, gain: Double = 0.5): ShortArray {
        val len = n(sec)
        val rnd = Random(7)
        var y = 0.0
        return ShortArray(len) { i ->
            val p = i.toDouble() / len
            val f = f0 + (f1 - f0) * p
            val a = (2 * PI * f / rate).coerceAtMost(1.0)
            y += a * ((rnd.nextDouble() * 2 - 1) - y)
            val env = sin(PI * p)
            (y * env * gain * 2.2 * Short.MAX_VALUE).coerceIn(-32000.0, 32000.0).toInt().toShort()
        }
    }

    private fun drumroll(sec: Double): ShortArray {
        val len = n(sec)
        val rnd = Random(3)
        val hit = n(0.045)
        return ShortArray(len) { i ->
            val local = (i % hit).toDouble() / rate
            val grow = 0.3 + 0.7 * i / len
            val v = (rnd.nextDouble() * 2 - 1) * exp(-local * 70) * grow
            (v * 0.55 * Short.MAX_VALUE).toInt().toShort()
        }
    }
}

/** Generates a short, light-hearted background loop (original composition, procedurally synthesised). */
object MusicSynth {
    fun loop(rate: Int): ShortArray {
        val bpm = 104.0
        val beat = 60.0 / bpm
        val bars = 8
        val len = (bars * 4 * beat * rate).toInt()
        val out = DoubleArray(len)
        // Chord roots per bar (C, Am, F, G, C, Am, Dm, G) as MIDI notes
        val roots = intArrayOf(48, 45, 41, 43, 48, 45, 50, 43)
        val minor = booleanArrayOf(false, true, false, false, false, true, true, false)
        fun hz(m: Int) = 440.0 * Math.pow(2.0, (m - 69) / 12.0)
        fun add(start: Double, dur: Double, freq: Double, gain: Double, decay: Double, tri: Boolean) {
            val s = (start * rate).toInt()
            val e = minOf(len, ((start + dur) * rate).toInt())
            for (i in s until e) {
                val t = (i - s).toDouble() / rate
                val ph = (freq * t) % 1.0
                val w = if (tri) 4 * kotlin.math.abs(ph - 0.5) - 1 else sin(2 * PI * ph)
                val env = exp(-t * decay) * ((i - s) / (rate * 0.008)).coerceAtMost(1.0) * ((e - i) / (rate * 0.02)).coerceAtMost(1.0)
                out[i] += w * gain * env
            }
        }
        val melody = intArrayOf(0, 4, 7, 12, 7, 4, 9, 7)
        for (bar in 0 until bars) {
            val t0 = bar * 4 * beat
            val r = roots[bar]
            val third = if (minor[bar]) 3 else 4
            // bass on 1 and 3
            add(t0, beat * 1.8, hz(r - 12), 0.32, 2.0, true)
            add(t0 + 2 * beat, beat * 1.8, hz(r - 12 + 7), 0.28, 2.0, true)
            // off-beat chord stabs
            for (b in 0 until 4) {
                val ts = t0 + b * beat + beat / 2
                listOf(0, third, 7).forEach { add(ts, beat * 0.35, hz(r + 12 + it), 0.06, 7.0, false) }
            }
            // playful melody, eighth notes, pattern varies by bar
            for (k in 0 until 8) {
                if ((k + bar) % 3 == 2) continue
                val m = r + 24 + melody[(k + bar * 3) % melody.size].let { if (minor[bar] && it == 4) 3 else it }
                add(t0 + k * beat / 2, beat * 0.45, hz(m), 0.07, 5.0, false)
            }
        }
        val peak = out.maxOf { kotlin.math.abs(it) }.coerceAtLeast(1e-6)
        return ShortArray(len) { (out[it] / peak * 0.8 * Short.MAX_VALUE).toInt().toShort() }
    }
}
