package de.schaetzit.app

import de.schaetzit.app.data.Repository
import de.schaetzit.app.game.OnlineSession
import de.schaetzit.app.online.ConnState
import de.schaetzit.app.online.OnlineClient
import de.schaetzit.core.ai.AiBrain
import de.schaetzit.core.model.GameState
import de.schaetzit.core.model.Phase
import de.schaetzit.core.model.PlayerKind
import de.schaetzit.core.protocol.LobbySettings
import de.schaetzit.server.RoomManager
import de.schaetzit.server.schaetzItModule
import io.ktor.server.engine.ApplicationEngine
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.net.ServerSocket
import java.util.Random
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Three real app clients (OnlineClient + OnlineSession) play complete games through the real,
 * server-authoritative Ktor server over WebSockets – including an AI opponent run by the server,
 * a network drop with automatic reconnect, and a player who vanishes (host migration + autopilot).
 */
class OnlineEndToEndTest {
    @get:Rule val tmp = TemporaryFolder()
    private lateinit var server: ApplicationEngine
    private var port = 0
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Before fun start() {
        port = ServerSocket(0).use { it.localPort }
        server = embeddedServer(Netty, port = port, host = "127.0.0.1") {
            schaetzItModule { RoomManager(it, hostGraceMillis = 1500) }
        }.start(wait = false)
    }

    @After fun stop() {
        scope.cancel()
        server.stop(100, 500)
    }

    /** Server error codes received by any client (shown when a wait times out). */
    private val errors = java.util.concurrent.ConcurrentLinkedQueue<String>()

    private fun watch(c: OnlineClient) = c.also { cl -> scope.launch { cl.errors.collect { errors += it } } }

    private fun waitFor(timeoutMs: Long = 15_000, what: String, cond: () -> Boolean) {
        val end = System.currentTimeMillis() + timeoutMs
        while (!cond()) {
            if (System.currentTimeMillis() > end) throw AssertionError("timeout waiting for $what; server errors: $errors")
            Thread.sleep(20)
        }
    }

    private fun repo(name: String) = Repository(tmp.newFolder(name))

    /** Creates a room with three humans and optionally one server AI, then starts the game. */
    private fun setup(withAi: Boolean, autopilotSeconds: Int = 60): List<OnlineSession> {
        val url = "127.0.0.1:$port"
        val ca = watch(OnlineClient(scope, "token-a"))
        ca.create(url, "Anna", 0)
        waitFor(what = "room created") { ca.room.value != null }
        val code = ca.room.value!!.code
        val cb = watch(OnlineClient(scope, "token-b")).also { it.join(url, code, "Ben", 1) }
        val cc = watch(OnlineClient(scope, "token-c")).also { it.join(url, code, "Cem", 2) }
        waitFor(what = "joined") { ca.room.value!!.members.size == 3 && cb.room.value != null && cc.room.value != null }
        val ai = if (withAi) listOf(de.schaetzit.core.model.Player("ai-x", "Prof. Pixel", 3, PlayerKind.AI, "professor")) else emptyList()
        ca.updateSettings(LobbySettings(aiPlayers = ai, autopilotSeconds = autopilotSeconds, aiSpeed = 0.0))
        waitFor(what = "settings applied") { cc.room.value?.settings?.aiPlayers?.size == ai.size && cc.room.value?.settings?.autopilotSeconds == autopilotSeconds }
        val sessions = listOf(OnlineSession(ca, scope, repo("a")), OnlineSession(cb, scope, repo("b")), OnlineSession(cc, scope, repo("c")))
        assertTrue(ca.startGame())
        waitFor(what = "state at all clients") { sessions.all { it.client.state.value != null } }
        return sessions
    }

    private fun connected(sessions: List<OnlineSession>) = sessions.filter { it.client.conn.value == ConnState.CONNECTED && it.client.state.value != null }

    /** Server state as seen by the connected client with the highest version. */
    private fun serverState(sessions: List<OnlineSession>): GameState = connected(sessions).mapNotNull { it.client.state.value }.maxBy { it.version }

    /**
     * Advances the game by one server version: if it is a connected human's turn, that client
     * sends an intent chosen by the AI brain; otherwise (server AI / autopilot) we just wait.
     */
    private fun step(sessions: List<OnlineSession>, rnd: Random) {
        val ref = serverState(sessions)
        if (ref.phase == Phase.GAME_OVER) return
        val actor = connected(sessions).firstOrNull { it.myId == ref.currentPlayer.id }
        if (actor != null) {
            waitFor(what = "actor in sync") { actor.client.state.value?.version == ref.version }
            val d = AiBrain(actor.engine).next(actor.client.state.value!!, rnd)
            assertTrue(actor.perform(d.action), "action rejected: ${d.action} in ${ref.phase}")
        }
        waitFor(what = "server confirmed version > ${ref.version}") { serverState(sessions).version > ref.version }
    }

    private fun playToEnd(sessions: List<OnlineSession>, rnd: Random) {
        var guard = 0
        while (serverState(sessions).phase != Phase.GAME_OVER) { step(sessions, rnd); check(++guard < 3000) }
    }

    private fun assertAllInSync(sessions: List<OnlineSession>) {
        val ref = serverState(sessions)
        waitFor(what = "all clients in sync") { connected(sessions).all { it.client.state.value == ref } }
    }

    @Test fun threeClientsAndServerAiPlayAFullGame() {
        val sessions = setup(withAi = true)
        playToEnd(sessions, Random(1))
        assertAllInSync(sessions)
        val end = serverState(sessions)
        assertEquals(Phase.GAME_OVER, end.phase)
        assertEquals(4, end.players.size)
        assertTrue(end.stats["ai-x"]!!.placements > 0, "the server AI must have played")
        // Every session's local view equals the server state.
        sessions.forEach { s -> waitFor(what = "session view") { s.state.value == end } }
    }

    @Test fun clientReconnectsAfterNetworkDropAndResyncs() {
        val sessions = setup(withAi = false)
        val rnd = Random(2)
        repeat(12) { step(sessions, rnd) }
        val dropped = sessions[1]
        dropped.client.simulateDrop()
        waitFor(what = "drop detected", timeoutMs = 5_000) { dropped.client.conn.value != ConnState.CONNECTED }
        waitFor(what = "reconnected", timeoutMs = 20_000) {
            dropped.client.conn.value == ConnState.CONNECTED && dropped.client.room.value?.members?.all { it.connected } == true
        }
        assertAllInSync(sessions)
        playToEnd(sessions, rnd)
        assertAllInSync(sessions)
        assertEquals(Phase.GAME_OVER, serverState(sessions).phase)
    }

    @Test fun vanishedHostIsReplacedAndAutopilotPlaysForHim() {
        val sessions = setup(withAi = false, autopilotSeconds = 1)
        val rnd = Random(3)
        repeat(10) { step(sessions, rnd) }
        val host = sessions[0]
        val oldHostId = host.myId
        host.client.simulateVanish()
        val rest = sessions.drop(1)
        waitFor(what = "new host", timeoutMs = 20_000) { rest[0].client.room.value?.hostId.let { it != null && it != oldHostId } }
        assertTrue(rest.any { it.isHost })
        val before = serverState(rest).version
        playToEnd(rest, rnd)
        val end = serverState(rest)
        assertEquals(Phase.GAME_OVER, end.phase)
        assertTrue(end.version > before)
        assertNotNull(rest[0].client.room.value?.members?.firstOrNull { it.id == oldHostId && !it.connected })
        assertAllInSync(rest)
    }

    @Test fun duplicateIntentIsIgnoredByServer() {
        val sessions = setup(withAi = false)
        val ref = serverState(sessions)
        val actor = sessions.first { it.myId == ref.currentPlayer.id }
        val d = AiBrain(actor.engine).next(ref, Random(4))
        assertTrue(actor.client.sendIntent(d.action, ref.version))
        assertTrue(actor.client.sendIntent(d.action, ref.version)) // stale base version → rejected
        waitFor(what = "one step") { serverState(sessions).version == ref.version + 1 }
        Thread.sleep(300)
        assertEquals(ref.version + 1, serverState(sessions).version)
    }
}
