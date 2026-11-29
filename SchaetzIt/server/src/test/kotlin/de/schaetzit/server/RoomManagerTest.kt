package de.schaetzit.server

import de.schaetzit.core.ai.AiBrain
import de.schaetzit.core.engine.GameEngine
import de.schaetzit.core.model.AiLevel
import de.schaetzit.core.model.GameAction
import de.schaetzit.core.model.GameState
import de.schaetzit.core.model.Phase
import de.schaetzit.core.model.Player
import de.schaetzit.core.model.PlayerKind
import de.schaetzit.core.protocol.ClientMessage
import de.schaetzit.core.protocol.LobbySettings
import de.schaetzit.core.protocol.Protocol
import de.schaetzit.core.protocol.ServerMessage
import de.schaetzit.core.questions.QuestionDatabase
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.server.testing.testApplication
import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import java.util.Collections
import java.util.Random
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class RoomManagerTest {
    private class FakeConn : Connection {
        val received: MutableList<ServerMessage> = Collections.synchronizedList(mutableListOf())
        override suspend fun send(text: String) { received += Protocol.decodeServer(text) }
        inline fun <reified T> last(): T = synchronized(received) { received.filterIsInstance<T>().last() }
        inline fun <reified T> all(): List<T> = synchronized(received) { received.filterIsInstance<T>() }
        fun state(): GameState? = synchronized(received) { received.filterIsInstance<ServerMessage.State>().maxByOrNull { it.version }?.state }
    }

    @Volatile private var now = 1_000_000L
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val mgr = RoomManager(scope, clock = { now }, hostGraceMillis = 1000, roomTtlMillis = 60_000)
    private val engine = GameEngine { QuestionDatabase.byId(it)!! }
    private var seq = 100L

    @AfterTest fun tearDown() = scope.cancel()

    private suspend fun send(c: Connection, m: ClientMessage) = mgr.handle(c, Protocol.encode(m))

    private suspend fun create(name: String = "Anna", token: String = "t-host"): Pair<FakeConn, String> {
        val host = FakeConn()
        send(host, ClientMessage.Create(name, 0, token, seq = ++seq))
        return host to host.last<ServerMessage.Welcome>().room.code
    }

    private suspend fun join(code: String, name: String, token: String, color: Int = 1): FakeConn {
        val c = FakeConn()
        send(c, ClientMessage.Join(code, name, color, token, seq = ++seq))
        return c
    }

    private fun waitUntil(ms: Long = 10_000, what: String, cond: () -> Boolean) {
        val end = System.currentTimeMillis() + ms
        while (!cond()) { check(System.currentTimeMillis() < end) { "timeout: $what" }; Thread.sleep(10) }
    }

    @Test fun createJoinAndColorsStayUnique() = runBlocking<Unit> {
        val (host, code) = create()
        val g = join(code, "Ben", "t2", color = 0)
        val w = g.last<ServerMessage.Welcome>()
        assertEquals(2, w.room.members.size)
        assertEquals(2, w.room.members.map { it.color }.toSet().size, "colour conflict resolved")
        assertEquals(2, host.last<ServerMessage.Room>().room.members.size)
    }

    @Test fun invalidAndUnknownCodes() = runBlocking<Unit> {
        val c = FakeConn()
        send(c, ClientMessage.Join("ZZZZZ", "Ben", 1, "t", seq = 1))
        assertEquals("room_not_found", c.last<ServerMessage.Error>().code)
        send(c, ClientMessage.Join("AB0", "Ben", 1, "t", seq = 2))
        assertEquals("invalid_code", c.last<ServerMessage.Error>().code)
        send(c, ClientMessage.Create("Ben", 1, "t", protocol = 1, seq = 3))
        assertEquals("protocol_mismatch", c.last<ServerMessage.Error>().code)
    }

    @Test fun roomIsLimitedToFivePlayersIncludingAi() = runBlocking<Unit> {
        val (host, code) = create()
        val ai = (0 until 2).map { Player("ai$it", "KI $it", 5 + it, PlayerKind.AI) }
        send(host, ClientMessage.UpdateSettings(LobbySettings(aiPlayers = ai), seq = ++seq))
        val guests = (0 until 3).map { join(code, "G$it", "tg$it", color = it + 1) }
        assertIs<ServerMessage.Welcome>(guests[0].received.first())
        assertIs<ServerMessage.Welcome>(guests[1].received.first())
        assertEquals("room_full", guests[2].last<ServerMessage.Error>().code)
    }

    @Test fun onlyHostChangesSettingsAndStarts() = runBlocking<Unit> {
        val (host, code) = create()
        val g = join(code, "Ben", "t2")
        send(g, ClientMessage.StartGame(seq = ++seq))
        assertEquals("not_host", g.last<ServerMessage.Error>().code)
        send(g, ClientMessage.UpdateSettings(LobbySettings(), seq = ++seq))
        assertEquals("not_host", g.last<ServerMessage.Error>().code)
        send(host, ClientMessage.StartGame(0, seq = ++seq))
        assertEquals(0, g.last<ServerMessage.State>().version)
        assertEquals(0, host.last<ServerMessage.State>().version)
        val late = join(code, "Eve", "t3")
        assertEquals("already_started", late.last<ServerMessage.Error>().code)
    }

    @Test fun intentsAreValidatedByTheServer() = runBlocking<Unit> {
        val (host, code) = create()
        val g = join(code, "Ben", "t2")
        send(host, ClientMessage.StartGame(0, seq = ++seq))
        val s0 = host.state()!!
        val hostId = host.last<ServerMessage.Welcome>().you
        val guestId = g.last<ServerMessage.Welcome>().you
        // wrong player
        send(g, ClientMessage.Intent(GameAction.DrawCard(hostId), s0.version, seq = ++seq))
        assertEquals("wrong_player", g.last<ServerMessage.Error>().code)
        // not their turn
        send(g, ClientMessage.Intent(GameAction.DrawCard(guestId), s0.version, seq = ++seq))
        assertEquals("rule_violation", g.last<ServerMessage.Error>().code)
        // stale version
        send(host, ClientMessage.Intent(GameAction.DrawCard(hostId), s0.version + 5, seq = ++seq))
        assertEquals("stale_version", host.last<ServerMessage.Error>().code)
        // valid
        send(host, ClientMessage.Intent(GameAction.DrawCard(hostId), s0.version, seq = ++seq))
        assertEquals(Phase.FLIP_TO_BACK, g.state()!!.phase)
        assertEquals(s0.version + 1, g.state()!!.version)
    }

    @Test fun duplicateMessagesAreNotAppliedTwice() = runBlocking<Unit> {
        val (host, code) = create()
        join(code, "Ben", "t2")
        send(host, ClientMessage.StartGame(0, seq = ++seq))
        val hostId = host.last<ServerMessage.Welcome>().you
        val s0 = host.state()!!
        val intent = ClientMessage.Intent(GameAction.DrawCard(hostId), s0.version, seq = ++seq)
        send(host, intent)
        send(host, intent) // resent after a (simulated) reconnect
        assertEquals(s0.version + 1, mgr.state(code)!!.version)
        assertEquals(intent.seq, host.all<ServerMessage.Ack>().last().seq)
    }

    @Test fun aiOpponentsArePlayedByTheServer() = runBlocking<Unit> {
        val (host, code) = create()
        val ai = listOf(Player("ai-zora", "Zora", 4, PlayerKind.AI, "zora", AiLevel.HARD))
        send(host, ClientMessage.UpdateSettings(LobbySettings(aiPlayers = ai, aiSpeed = 0.0), seq = ++seq))
        send(host, ClientMessage.StartGame(1, seq = ++seq)) // AI starts
        waitUntil(what = "AI plays its setup and first placement") { (host.state()?.current ?: 1) == 0 && host.state()!!.phase == Phase.DECIDE }
        assertTrue(host.state()!!.arrangement.size == 2)
    }

    @Test fun autopilotPlaysForOfflinePlayers() = runBlocking<Unit> {
        val (host, code) = create()
        val g = join(code, "Ben", "t2")
        send(host, ClientMessage.UpdateSettings(LobbySettings(autopilotSeconds = 1, aiSpeed = 0.0), seq = ++seq))
        send(host, ClientMessage.StartGame(1, seq = ++seq)) // Ben starts
        mgr.disconnected(g)
        val v = mgr.state(code)!!.version
        now += 500; mgr.tick(); delay(100)
        assertEquals(v, mgr.state(code)!!.version, "not before the autopilot threshold")
        now += 1000; mgr.tick()
        waitUntil(what = "autopilot moves") { (host.state()?.version ?: 0) > v }
        assertTrue(host.last<ServerMessage.Room>().room.members.any { it.autopilot })
    }

    @Test fun reconnectRestoresSeatAndState() = runBlocking<Unit> {
        val (host, code) = create()
        val g = join(code, "Ben", "t2")
        val id = g.last<ServerMessage.Welcome>().you
        send(host, ClientMessage.StartGame(0, seq = ++seq))
        mgr.disconnected(g)
        assertTrue(host.last<ServerMessage.Room>().room.members.any { it.id == id && !it.connected })
        val g2 = join(code, "Ben", "t2")
        assertEquals(id, g2.last<ServerMessage.Welcome>().you)
        assertNotNull(g2.state())
    }

    @Test fun hostRoleMovesAfterGracePeriod() = runBlocking<Unit> {
        val (host, code) = create()
        val g = join(code, "Ben", "t2")
        val gid = g.last<ServerMessage.Welcome>().you
        mgr.disconnected(host)
        now += 500; mgr.tick()
        assertTrue(mgr.hostOf(code) != gid)
        now += 600; mgr.tick()
        assertEquals(gid, mgr.hostOf(code))
        send(g, ClientMessage.StartGame(seq = ++seq))
        assertNotNull(g.state())
    }

    @Test fun abandonedRoomsAreRemoved() = runBlocking<Unit> {
        val (host, _) = create()
        mgr.disconnected(host)
        now += mgr.roomTtlMillis + 1
        mgr.tick()
        assertEquals(0, mgr.roomCount())
    }

    /** Masterprompt 11.6: three clients play a complete game incl. forced disconnect and reconnect; all see the same final state. */
    @Test fun threeClientsCompleteGameWithReconnect() = runBlocking<Unit> {
        val (a, code) = create("Anna", "ta")
        var b = join(code, "Ben", "tb", 1)
        val c = join(code, "Cem", "tc", 2)
        send(a, ClientMessage.UpdateSettings(LobbySettings(autopilotSeconds = 600, aiSpeed = 0.0), seq = ++seq))
        send(a, ClientMessage.StartGame(0, seq = ++seq))
        val ids = mapOf(a to a.last<ServerMessage.Welcome>().you, c to c.last<ServerMessage.Welcome>().you)
        val bId = b.last<ServerMessage.Welcome>().you
        val rnd = Random(5)
        val brain = AiBrain(engine)
        var steps = 0
        var reconnected = false
        while (mgr.state(code)!!.phase != Phase.GAME_OVER) {
            val s = mgr.state(code)!!
            if (steps == 40 && !reconnected) {
                mgr.disconnected(b)            // forced disconnect
                b = join(code, "Ben", "tb", 1)  // reconnect with the same token
                assertEquals(bId, b.last<ServerMessage.Welcome>().you)
                assertEquals(s.version, b.state()!!.version, "full state after reconnect")
                reconnected = true
            }
            val actorId = s.currentPlayer.id
            val conn = when (actorId) { ids[a] -> a; ids[c] -> c; else -> b }
            val view = conn.state()!!
            assertEquals(s.version, view.version, "client view is up to date")
            val action = brain.next(view, rnd).action
            send(conn, ClientMessage.Intent(action, view.version, seq = ++seq))
            steps++
            check(steps < 5000)
        }
        val final = mgr.state(code)!!
        assertEquals(final, a.state()); assertEquals(final, b.state()); assertEquals(final, c.state())
        assertEquals(27, final.stats.values.sumOf { it.placements })
    }

    @Test fun websocketAndHealthEndpoint() = testApplication {
        application { schaetzItModule() }
        val health = client.get("/health").bodyAsText()
        assertTrue("\"status\":\"ok\"" in health && "\"protocol\":${Protocol.VERSION}" in health, health)
        val ws = createClient { install(WebSockets) }
        ws.webSocket("/ws") {
            send(Frame.Text(Protocol.encode(ClientMessage.Create("Anna", 0, "tok", seq = 1))))
            val reply = Protocol.decodeServer((incoming.receive() as Frame.Text).readText())
            assertIs<ServerMessage.Welcome>(reply)
            assertEquals(5, reply.room.code.length)
            send(Frame.Text(Protocol.encode(ClientMessage.Ping(42, seq = 2))))
            assertEquals(ServerMessage.Pong(42), Protocol.decodeServer((incoming.receive() as Frame.Text).readText()))
        }
    }
}
