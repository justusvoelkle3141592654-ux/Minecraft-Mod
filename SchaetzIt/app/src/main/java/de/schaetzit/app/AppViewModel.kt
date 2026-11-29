package de.schaetzit.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import de.schaetzit.app.audio.Sfx
import de.schaetzit.app.audio.SoundEngine
import de.schaetzit.app.data.Repository
import de.schaetzit.app.data.AnimLevel
import de.schaetzit.app.data.Settings
import de.schaetzit.app.game.GameSession
import de.schaetzit.app.game.LocalSession
import de.schaetzit.app.game.OnlineSession
import de.schaetzit.app.game.createEngine
import de.schaetzit.app.online.OnlineClient
import de.schaetzit.core.model.GameConfig
import de.schaetzit.core.model.Lang
import de.schaetzit.core.questions.QuestionDatabase
import de.schaetzit.core.stats.GameMode
import kotlinx.coroutines.flow.MutableStateFlow
import java.util.Locale

sealed interface Screen {
    data object Splash : Screen
    data object Menu : Screen
    /** Setup wizard. [mode] preselects a game mode; [overview] jumps to the overview with the last settings. */
    data class Wizard(val mode: GameMode? = null, val overview: Boolean = false) : Screen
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
    val stack = MutableStateFlow<List<Screen>>(listOf(Screen.Splash))
    val session = MutableStateFlow<GameSession?>(null)
    val onlineClient = MutableStateFlow<OnlineClient?>(null)
    val statsVersion = MutableStateFlow(0)
    /** When true, the window is protected against screenshots / app switcher previews (FLAG_SECURE). */
    val secure = MutableStateFlow(false)

    init { applyAudio(repo.settings) }

    val lang: Lang get() = settings.value.lang ?: if (Locale.getDefault().language == "de") Lang.DE else Lang.EN

    fun navigate(s: Screen) { sound.play(Sfx.TICK); stack.value = stack.value + s }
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
        session.value?.reduceMotion = repo.settings.anim.level == AnimLevel.REDUCED
    }

    private fun applyAudio(s: Settings) {
        sound.sfxOn = s.sfx
        sound.hapticsOn = s.haptics
        sound.masterVolume = s.volume
        sound.musicVolume = s.musicVolume
        sound.sfxVolume = s.sfxVolume
        sound.musicOn = s.music
    }

    fun startLocalGame(config: GameConfig, mode: GameMode) {
        endSession()
        val engine = createEngine()
        val state = engine.newGame(config.copy(createdAt = System.currentTimeMillis()), QuestionDatabase.all(), repo.stats.recentQuestions.toSet())
        session.value = LocalSession(mode, state, viewModelScope, repo).also { it.reduceMotion = settings.value.anim.level == AnimLevel.REDUCED }
        stack.value = listOf(Screen.Menu, Screen.Game)
    }

    fun resume(): Boolean {
        val saved = repo.loadSavedGame() ?: return false
        endSession()
        session.value = LocalSession(saved.mode, saved.state, viewModelScope, repo).also { it.reduceMotion = settings.value.anim.level == AnimLevel.REDUCED }
        stack.value = listOf(Screen.Menu, Screen.Game)
        return true
    }

    fun newOnlineClient(): OnlineClient {
        onlineClient.value?.leave()
        return OnlineClient(viewModelScope, repo.deviceToken).also { onlineClient.value = it }
    }

    fun startOnlineSession(client: OnlineClient): OnlineSession {
        (session.value as? OnlineSession)?.let { if (it.client === client) return it }
        session.value?.dispose()
        return OnlineSession(client, viewModelScope, repo).also { it.reduceMotion = settings.value.anim.level == AnimLevel.REDUCED; session.value = it }
    }

    fun endSession() {
        session.value?.dispose()
        session.value = null
        onlineClient.value = null
        secure.value = false
        statsVersion.value++
    }

    fun resetStats() { repo.resetStats(); statsVersion.value++ }

    fun importData(text: String): Boolean = repo.importJson(text).also {
        if (it) { settings.value = repo.settings; applyAudio(repo.settings); statsVersion.value++ }
    }

    override fun onCleared() {
        session.value?.dispose()
        sound.setMusic(null)
    }
}
