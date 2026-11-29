package de.schaetzit.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import de.schaetzit.app.audio.Sfx
import de.schaetzit.app.audio.SoundEngine
import de.schaetzit.app.data.GameMode
import de.schaetzit.app.data.Repository
import de.schaetzit.app.data.Settings
import de.schaetzit.app.game.GameSession
import de.schaetzit.app.game.LocalSession
import de.schaetzit.app.game.OnlineSession
import de.schaetzit.app.game.createEngine
import de.schaetzit.app.online.OnlineClient
import de.schaetzit.core.AiLevel
import de.schaetzit.core.AiPersonas
import de.schaetzit.core.GameConfig
import de.schaetzit.core.Lang
import de.schaetzit.core.Player
import de.schaetzit.core.PlayerKind
import de.schaetzit.core.QuestionDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import java.util.Locale
import kotlin.random.Random

sealed interface Screen {
    data object Menu : Screen
    data class Wizard(val mode: GameMode? = null) : Screen
    data object Game : Screen
    data object Stats : Screen
    data object SettingsScreen : Screen
    data object Rules : Screen
    data object About : Screen
    data object Categories : Screen
    data object OnlineLobby : Screen
}

class AppViewModel(app: Application) : AndroidViewModel(app) {
    val repo = Repository(app.filesDir.resolve("data"))
    val sound = SoundEngine(app)
    val settings = MutableStateFlow(repo.settings)
    val stack = MutableStateFlow<List<Screen>>(listOf(Screen.Menu))
    val session = MutableStateFlow<GameSession?>(null)
    val onlineClient = MutableStateFlow<OnlineClient?>(null)
    val statsVersion = MutableStateFlow(0)

    init { applyAudio(repo.settings) }

    val lang: Lang get() = settings.value.lang
        ?: if (Locale.getDefault().language == "de") Lang.DE else Lang.EN

    fun navigate(s: Screen) {
        sound.play(Sfx.TICK)
        stack.value = stack.value + s
    }

    fun replaceTop(s: Screen) { stack.value = stack.value.dropLast(1) + s }

    fun back(): Boolean {
        if (stack.value.size <= 1) return false
        stack.value = stack.value.dropLast(1)
        return true
    }

    fun home() { stack.value = listOf(Screen.Menu) }

    fun updateSettings(f: (Settings) -> Settings) {
        repo.updateSettings(f)
        settings.value = repo.settings
        applyAudio(repo.settings)
        session.value?.reduceMotion = repo.settings.reduceMotion
    }

    private fun applyAudio(s: Settings) {
        sound.sfxOn = s.sfx
        sound.hapticsOn = s.haptics
        sound.volume = s.volume
        sound.setMusic(s.music)
    }

    fun startLocalGame(config: GameConfig, mode: GameMode) {
        endSession()
        val engine = createEngine()
        val state = engine.newGame(config, QuestionDatabase.all(), repo.stats.recentQuestions.toSet())
        session.value = LocalSession(mode, state, viewModelScope, repo).also { it.reduceMotion = settings.value.reduceMotion }
        stack.value = listOf(Screen.Menu, Screen.Game)
    }

    /** "Spiel starten": quick game against the computer with the last used settings. */
    fun quickStart() {
        val s = settings.value
        val name = s.playerName.ifBlank { if (lang == Lang.DE) "Ich" else "Me" }
        val players = mutableListOf(Player("h0", name, s.playerColor))
        val personas = AiPersonas.all.shuffled()
        val colors = (0 until 8).filter { it != s.playerColor }
        repeat(s.lastAiCount.coerceIn(1, 4)) { i ->
            val persona = personas[i]
            players += Player("ai$i", persona.name, colors[i], PlayerKind.AI, persona.id, s.lastAiLevel)
        }
        startLocalGame(
            GameConfig(players, s.lastRules, s.defaultCategories, setOf(1, 2, 3), firstStarter = Random.nextInt(players.size), seed = Random.nextLong()),
            GameMode.AI,
        )
    }

    fun resume(): Boolean {
        val saved = repo.loadSavedGame() ?: return false
        endSession()
        session.value = LocalSession(saved.mode, saved.state, viewModelScope, repo).also { it.reduceMotion = settings.value.reduceMotion }
        stack.value = listOf(Screen.Menu, Screen.Game)
        return true
    }

    fun newOnlineClient(): OnlineClient {
        onlineClient.value?.leave()
        return OnlineClient(viewModelScope, repo.deviceToken).also { onlineClient.value = it }
    }

    fun startOnlineSession(client: OnlineClient): OnlineSession {
        session.value?.let { if (it !is OnlineSession) it.dispose() }
        val existing = session.value as? OnlineSession
        if (existing != null && existing.client === client) return existing
        return OnlineSession(client, viewModelScope, repo).also {
            it.reduceMotion = settings.value.reduceMotion
            session.value = it
        }
    }

    fun endSession() {
        session.value?.dispose()
        session.value = null
        onlineClient.value = null
        statsVersion.value++
    }

    fun resetStats() { repo.resetStats(); statsVersion.value++ }

    override fun onCleared() {
        session.value?.dispose()
        sound.setMusic(false)
    }

    companion object {
        val DEFAULT_AI_LEVEL = AiLevel.MEDIUM
    }
}
