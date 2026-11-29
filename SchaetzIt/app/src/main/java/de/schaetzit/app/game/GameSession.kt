package de.schaetzit.app.game

import de.schaetzit.app.data.GameMode
import de.schaetzit.app.data.Repository
import de.schaetzit.app.data.SavedGame
import de.schaetzit.app.online.ConnState
import de.schaetzit.app.online.OnlineClient
import de.schaetzit.core.AiBrain
import de.schaetzit.core.ClientMessage
import de.schaetzit.core.GameAction
import de.schaetzit.core.GameEngine
import de.schaetzit.core.GameState
import de.schaetzit.core.L10n
import de.schaetzit.core.Phase
import de.schaetzit.core.PlayerKind
import de.schaetzit.core.Protocol
import de.schaetzit.core.QuestionDatabase
import de.schaetzit.core.RuleViolation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/** A speech bubble of a computer player. */
data class Bubble(val playerId: String, val text: L10n, val id: Long = System.nanoTime())

fun createEngine() = GameEngine { id -> QuestionDatabase.byId(id) ?: error("unknown question $id") }

/**
 * Common interface for local and online games. The UI only talks to this.
 */
abstract class GameSession(val mode: GameMode, protected val scope: CoroutineScope, protected val repo: Repository) {
    val engine = createEngine()
    protected val brain = AiBrain(engine)
    val state = MutableStateFlow<GameState?>(null)
    val bubble = MutableStateFlow<Bubble?>(null)
    val lastError = MutableStateFlow<String?>(null)
    /** When true, computer players wait (e.g. while the UI shows a dramatic reveal). */
    val holdAi = MutableStateFlow(false)
    /** Incremented to make the AI loop re-evaluate without a state change (e.g. autopilot timers). */
    protected val aiTrigger = MutableStateFlow(0)
    var reduceMotion = false
    private var aiJob: Job? = null
    private var recorded = false

    /** Player ids that may be controlled on this device. */
    abstract fun isLocal(playerId: String): Boolean

    abstract fun perform(action: GameAction): Boolean

    open fun dispose() { aiJob?.cancel() }

    /** Should this device run computer players? (local games and the online host) */
    protected abstract val runsAi: Boolean

    protected fun startAiLoop() {
        aiJob?.cancel()
        aiJob = scope.launch {
            kotlinx.coroutines.flow.combine(state, holdAi, aiTrigger) { s, h, _ -> s to h }.collectLatest { (s, hold) ->
                if (s == null || hold || !runsAi || s.phase == Phase.GAME_OVER) return@collectLatest
                val p = s.currentPlayer
                if (!shouldAutoPlay(s, p.id)) return@collectLatest
                delay(aiDelay(s))
                val d = brain.next(s)
                if (d.line != null) bubble.value = Bubble(p.id, d.line!!)
                applyLocally(d.action)
            }
        }
    }

    protected open fun shouldAutoPlay(s: GameState, playerId: String) =
        s.player(playerId).kind == PlayerKind.AI

    private fun aiDelay(s: GameState): Long {
        val base = when (s.phase) {
            Phase.DECIDE -> 1600L
            Phase.CORRECT_BLOCKS, Phase.CLOSE_AFTER_WRONG_DOUBT -> 1400L
            Phase.PLACE -> if (s.pendingItems.isEmpty()) 700L else 1100L
            Phase.ROUND_END -> 3500L
            Phase.FINAL_RESORT -> 1200L
            Phase.FLIP_TO_BACK, Phase.FLIP_TO_FRONT -> 750L
            else -> 650L
        }
        return if (reduceMotion) base / 2 else base
    }

    /** Applies an action with this device's engine (local game / online host). */
    protected fun applyLocally(action: GameAction): Boolean {
        val s = state.value ?: return false
        return try {
            val next = engine.apply(s, action)
            state.value = next
            onStateChanged(next)
            true
        } catch (e: RuleViolation) {
            lastError.value = e.message
            false
        }
    }

    protected open fun onStateChanged(s: GameState) = recordIfOver(s)

    protected fun recordIfOver(s: GameState) {
        if (s.phase == Phase.GAME_OVER && !recorded) {
            recorded = true
            if (recordsStats) repo.recordGame(s, mode, engine.ranking(s))
        }
    }

    protected open val recordsStats = true
}

class LocalSession(
    mode: GameMode,
    initial: GameState,
    scope: CoroutineScope,
    repo: Repository,
) : GameSession(mode, scope, repo) {
    override val runsAi = true

    init {
        state.value = initial
        startAiLoop()
    }

    override fun isLocal(playerId: String) = state.value?.player(playerId)?.kind == PlayerKind.HUMAN

    override fun perform(action: GameAction): Boolean {
        val s = state.value ?: return false
        if (!isLocal(s.currentPlayer.id)) return false
        return applyLocally(action)
    }

    override fun onStateChanged(s: GameState) {
        super.onStateChanged(s)
        if (s.phase == Phase.GAME_OVER) repo.deleteSavedGame()
        else repo.saveGame(SavedGame(mode, s, System.currentTimeMillis()))
    }
}

/**
 * Online game. The host device runs the engine (and the AI players) and publishes every new
 * state; other devices send intents. If the host changes (migration), this device takes over
 * from the latest state it has received.
 */
class OnlineSession(
    val client: OnlineClient,
    scope: CoroutineScope,
    repo: Repository,
) : GameSession(GameMode.ONLINE, scope, repo) {
    val myId get() = client.myId.value
    val isHost get() = client.room.value?.hostId == myId && myId != null
    override val runsAi get() = isHost
    private val offlineSince = HashMap<String, Long>()
    @Volatile private var confirmed: GameState? = null
    private var autopiloted: Set<String> = emptySet()

    init {
        scope.launch {
            client.latestState.collect { v ->
                if (v == null) return@collect
                val s = try { Protocol.decodeState(v.second) } catch (e: Exception) { return@collect }
                val cur = state.value
                confirmed = s
                if (cur == null || s.version > cur.version || !isHost) {
                    state.value = s
                    recordIfOver(s)
                }
            }
        }
        scope.launch {
            client.intents.collect { intent ->
                if (!isHost) return@collect
                val s = state.value ?: return@collect
                if (intent.action.playerId != intent.from) return@collect
                // Reject intents based on an outdated state to avoid inconsistent games.
                if (intent.baseVersion != s.version) return@collect
                applyLocally(intent.action)
            }
        }
        scope.launch {
            // Autopilot: if a player is offline for a while during their turn, the host's AI plays for them.
            while (true) {
                delay(1000)
                val room = client.room.value ?: continue
                val now = System.currentTimeMillis()
                room.members.forEach { m ->
                    if (m.connected) offlineSince.remove(m.id) else offlineSince.putIfAbsent(m.id, now)
                }
                // Re-evaluate the AI loop only when the set of autopiloted players changes.
                val eligible = room.members.filter { !it.connected && offlineSeconds(it.id) >= autopilotSeconds }.map { it.id }.toSet()
                if (eligible != autopiloted) { autopiloted = eligible; aiTrigger.value++ }
            }
        }
        scope.launch { client.room.collect { startAiLoop() } }
    }

    fun offlineSeconds(playerId: String): Int =
        offlineSince[playerId]?.let { ((System.currentTimeMillis() - it) / 1000).toInt() } ?: 0

    override fun shouldAutoPlay(s: GameState, playerId: String): Boolean {
        val p = s.player(playerId)
        if (p.kind == PlayerKind.AI) return true
        return offlineSeconds(playerId) >= autopilotSeconds
    }

    /** Host starts the game with an initial state. */
    fun startAsHost(initial: GameState) {
        state.value = initial
        publish()
        startAiLoop()
    }

    override fun isLocal(playerId: String) = playerId == myId

    override fun perform(action: GameAction): Boolean {
        val s = state.value ?: return false
        if (action.playerId != myId) return false
        if (engine.check(s, action) != null) return false
        return if (isHost) {
            applyLocally(action)
        } else {
            if (client.conn.value != ConnState.CONNECTED) { lastError.value = "offline"; return false }
            // Optimistic local preview; the host's state will confirm or replace it.
            val ok = client.send(ClientMessage.Intent(action, s.version))
            if (ok) {
                state.value = engine.apply(s, action).copy(version = s.version)
                scope.launch {
                    // If the host does not confirm in time, fall back to the last confirmed state.
                    delay(4000)
                    val c = confirmed
                    if (c != null && state.value?.version == c.version && state.value != c) state.value = c
                }
            }
            ok
        }
    }

    override fun onStateChanged(s: GameState) {
        super.onStateChanged(s)
        if (isHost) publish()
    }

    private fun publish() {
        val s = state.value ?: return
        client.send(ClientMessage.PublishState(s.version, Protocol.encodeState(s)))
    }

    override fun dispose() {
        super.dispose()
        client.leave()
    }

    var autopilotSeconds = AUTOPILOT_SECONDS

    companion object { const val AUTOPILOT_SECONDS = 25 }
}
