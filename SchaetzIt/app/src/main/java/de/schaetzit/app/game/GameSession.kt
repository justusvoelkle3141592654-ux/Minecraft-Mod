package de.schaetzit.app.game

import de.schaetzit.app.data.Repository
import de.schaetzit.app.data.SavedGame
import de.schaetzit.app.online.ConnState
import de.schaetzit.app.online.OnlineClient
import de.schaetzit.core.ai.AiBrain
import de.schaetzit.core.engine.GameEngine
import de.schaetzit.core.model.GameAction
import de.schaetzit.core.model.GameState
import de.schaetzit.core.model.L10n
import de.schaetzit.core.model.Phase
import de.schaetzit.core.model.PlayerKind
import de.schaetzit.core.questions.QuestionDatabase
import de.schaetzit.core.stats.GameMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Random

/** A speech bubble of a computer player. */
data class Bubble(val playerId: String, val text: L10n, val id: Long = System.nanoTime())

fun createEngine() = GameEngine { id -> QuestionDatabase.byId(id) ?: error("unknown question $id") }

/** Common interface for local and online games. The UI only talks to this. */
abstract class GameSession(val mode: GameMode, protected val scope: CoroutineScope, protected val repo: Repository) {
    val engine = createEngine()
    val state = MutableStateFlow<GameState?>(null)
    val bubble = MutableStateFlow<Bubble?>(null)
    val lastError = MutableStateFlow<String?>(null)
    /** When true, computer players wait (e.g. while the UI shows a dramatic reveal). */
    val holdAi = MutableStateFlow(false)
    var reduceMotion = false
    private var recorded = false

    /** Player ids that may be controlled on this device. */
    abstract fun isLocal(playerId: String): Boolean

    /** Performs [action] for a local player. Returns false if it was rejected. */
    abstract fun perform(action: GameAction): Boolean

    open fun dispose() {}

    protected fun recordIfOver(s: GameState) {
        if (s.phase == Phase.GAME_OVER && !recorded) {
            recorded = true
            repo.recordGame(s, mode, engine.ranking(s))
        }
    }
}

/** Offline game (vs. AI or several people on one device). The AI runs in a background coroutine. */
class LocalSession(
    mode: GameMode,
    initial: GameState,
    scope: CoroutineScope,
    repo: Repository,
) : GameSession(mode, scope, repo) {
    private val brain = AiBrain(engine)
    private val rnd = Random()
    private var aiJob: Job? = null

    init {
        state.value = initial
        aiJob = scope.launch {
            combine(state, holdAi) { s, h -> s to h }.collectLatest { (s, hold) ->
                if (s == null || hold || s.phase == Phase.GAME_OVER) return@collectLatest
                val p = s.currentPlayer
                if (p.kind != PlayerKind.AI) return@collectLatest
                delay(AiBrain.thinkMillis(s, p, rnd, reduceMotion))
                // AI computation (Monte Carlo) off the main thread.
                val d = withContext(Dispatchers.Default) { brain.next(s, rnd) }
                if (state.value !== s) return@collectLatest
                d.line?.let { bubble.value = Bubble(p.id, it) }
                apply(d.action)
            }
        }
    }

    override fun isLocal(playerId: String) = state.value?.player(playerId)?.kind == PlayerKind.HUMAN

    override fun perform(action: GameAction): Boolean {
        val s = state.value ?: return false
        if (!isLocal(s.currentPlayer.id)) return false
        return apply(action)
    }

    private fun apply(action: GameAction): Boolean {
        val s = state.value ?: return false
        val next = engine.reduce(s, action).getOrElse { lastError.value = it.message; return false }
        state.value = next
        recordIfOver(next)
        if (next.phase == Phase.GAME_OVER) repo.deleteSavedGame()
        else repo.saveGame(SavedGame(mode, next, System.currentTimeMillis()))
        return true
    }

    override fun dispose() { aiJob?.cancel() }
}

/**
 * Online game, server-authoritative: the server validates every action, runs the AI and the
 * autopilot. This device only sends intents and shows the state the server publishes.
 * For a responsive feel the result of a local action is previewed immediately; if the server
 * does not confirm it within a few seconds, the last confirmed state is shown again.
 */
class OnlineSession(val client: OnlineClient, scope: CoroutineScope, repo: Repository) : GameSession(GameMode.ONLINE, scope, repo) {
    val myId get() = client.myId.value
    val isHost get() = client.room.value?.hostId == myId && myId != null
    @Volatile private var confirmed: GameState? = null

    init {
        scope.launch {
            client.state.collect { s ->
                if (s == null) return@collect
                confirmed = s
                state.value = s
                recordIfOver(s)
            }
        }
    }

    override fun isLocal(playerId: String) = playerId == myId

    override fun perform(action: GameAction): Boolean {
        val s = state.value ?: return false
        if (action.playerId != myId) return false
        if (client.conn.value != ConnState.CONNECTED) { lastError.value = "offline"; return false }
        val preview = engine.reduce(s, action).getOrElse { lastError.value = it.message; return false }
        if (!client.sendIntent(action, s.version)) return false
        state.value = preview
        scope.launch {
            delay(4000)
            val c = confirmed
            if (c != null && state.value === preview) state.value = c
        }
        return true
    }

    override fun dispose() { client.leave() }
}
