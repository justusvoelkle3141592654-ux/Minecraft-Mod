package de.schaetzit.server

import de.schaetzit.core.ClientMessage
import de.schaetzit.core.GameAction
import de.schaetzit.core.LobbySettings
import de.schaetzit.core.Player
import de.schaetzit.core.PlayerKind
import de.schaetzit.core.Protocol
import de.schaetzit.core.ServerMessage
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.server.testing.testApplication
import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class RoomManagerTest {
    private class FakeConn : Connection {
        val received = mutableListOf<ServerMessage>()
        override suspend fun send(text: String) { received += Protocol.decodeServer(text) }
        inline fun <reified T> last(): T = received.filterIsInstance<T>().last()
    }

    private var now = 0L
    private val mgr = RoomManager(clock = { now }, hostGraceMillis = 1000)

    private suspend fun RoomManager.send(c: Connection, m: ClientMessage) = handle(c, Protocol.encode(m))

    private suspend fun createRoom(): Pair<FakeConn, String> {
        val host = FakeConn()
        mgr.send(host, ClientMessage.Create("Anna", 0, "t-host"))
        return host to host.last<ServerMessage.Welcome>().room.code
    }

    @Test fun createAndJoin() = runBlocking {
        val (host, code) = createRoom()
        val guest = FakeConn()
        mgr.send(guest, ClientMessage.Join(code.lowercase(), "Ben", 1, "t-guest"))
        val w = guest.last<ServerMessage.Welcome>()
        assertEquals(2, w.room.members.size)
        assertEquals(2, host.last<ServerMessage.Room>().room.members.size)
    }

    @Test fun unknownRoomIsRejected() = runBlocking {
        val c = FakeConn()
        mgr.send(c, ClientMessage.Join("ZZZZZ", "Ben", 1, "t"))
        assertEquals("room_not_found", c.last<ServerMessage.Error>().code)
    }

    @Test fun duplicateNamesGetSuffix() = runBlocking {
        val (_, code) = createRoom()
        val g = FakeConn()
        mgr.send(g, ClientMessage.Join(code, "anna", 1, "t2"))
        assertEquals("anna 2", g.last<ServerMessage.Welcome>().room.members.last().name)
    }

    @Test fun roomIsLimitedToFivePlayersIncludingAi() = runBlocking {
        val (host, code) = createRoom()
        val ai = (0 until 2).map { Player("ai$it", "KI $it", it, PlayerKind.AI) }
        mgr.send(host, ClientMessage.UpdateSettings(LobbySettings(aiPlayers = ai)))
        val guests = (0 until 3).map { FakeConn() }
        guests.forEachIndexed { i, g -> mgr.send(g, ClientMessage.Join(code, "G$i", i, "tg$i")) }
        assertIs<ServerMessage.Welcome>(guests[0].received.first())
        assertIs<ServerMessage.Welcome>(guests[1].received.first())
        assertEquals("room_full", guests[2].last<ServerMessage.Error>().code)
    }

    @Test fun onlyHostPublishesAndVersionsIncrease() = runBlocking {
        val (host, code) = createRoom()
        val g = FakeConn()
        mgr.send(g, ClientMessage.Join(code, "Ben", 1, "t2"))
        mgr.send(g, ClientMessage.PublishState(1, "x"))
        assertEquals("not_host", g.last<ServerMessage.Error>().code)
        mgr.send(host, ClientMessage.PublishState(1, "s1"))
        assertEquals("s1", g.last<ServerMessage.State>().state)
        mgr.send(host, ClientMessage.PublishState(1, "old"))
        assertEquals("stale_version", host.last<ServerMessage.Error>().code)
        assertEquals("s1", mgr.room(code)!!.state)
    }

    @Test fun intentsAreForwardedToHostOnlyForOwnPlayer() = runBlocking {
        val (host, code) = createRoom()
        val g = FakeConn()
        mgr.send(g, ClientMessage.Join(code, "Ben", 1, "t2"))
        val me = g.last<ServerMessage.Welcome>().you
        mgr.send(g, ClientMessage.Intent(GameAction.Doubt(me), 3))
        val i = host.last<ServerMessage.Intent>()
        assertEquals(me, i.from)
        mgr.send(g, ClientMessage.Intent(GameAction.Doubt("someone-else"), 3))
        assertEquals("wrong_player", g.last<ServerMessage.Error>().code)
    }

    @Test fun reconnectRestoresStateAndNewJoinsAreBlockedAfterStart() = runBlocking {
        val (host, code) = createRoom()
        val g = FakeConn()
        mgr.send(g, ClientMessage.Join(code, "Ben", 1, "t2"))
        val id = g.last<ServerMessage.Welcome>().you
        mgr.send(host, ClientMessage.PublishState(5, "s5"))
        mgr.disconnected(g)
        assertTrue(host.last<ServerMessage.Room>().room.members.any { it.id == id && !it.connected })
        val g2 = FakeConn()
        mgr.send(g2, ClientMessage.Join(code, "Ben", 1, "t2"))
        assertEquals(id, g2.last<ServerMessage.Welcome>().you)
        assertEquals("s5", g2.last<ServerMessage.State>().state)
        val stranger = FakeConn()
        mgr.send(stranger, ClientMessage.Join(code, "Eve", 2, "t3"))
        assertEquals("already_started", stranger.last<ServerMessage.Error>().code)
    }

    @Test fun hostMigratesAfterGracePeriod() = runBlocking {
        val (host, code) = createRoom()
        val g = FakeConn()
        mgr.send(g, ClientMessage.Join(code, "Ben", 1, "t2"))
        val gid = g.last<ServerMessage.Welcome>().you
        mgr.send(host, ClientMessage.PublishState(1, "s1"))
        mgr.disconnected(host)
        now += 500
        mgr.tick()
        assertTrue(mgr.room(code)!!.hostId != gid)
        now += 600
        mgr.tick()
        assertEquals(gid, mgr.room(code)!!.hostId)
        assertEquals(gid, g.last<ServerMessage.Room>().room.hostId)
        // New host may publish now.
        mgr.send(g, ClientMessage.PublishState(2, "s2"))
        assertEquals("s2", mgr.room(code)!!.state)
    }

    @Test fun hostReconnectWithinGraceKeepsRole() = runBlocking {
        val (host, code) = createRoom()
        val hostId = host.last<ServerMessage.Welcome>().you
        val g = FakeConn()
        mgr.send(g, ClientMessage.Join(code, "Ben", 1, "t2"))
        mgr.disconnected(host)
        now += 500
        val host2 = FakeConn()
        mgr.send(host2, ClientMessage.Join(code, "Anna", 0, "t-host"))
        now += 2000
        mgr.tick()
        assertEquals(hostId, mgr.room(code)!!.hostId)
    }

    @Test fun abandonedRoomsAreRemoved() = runBlocking {
        val (host, _) = createRoom()
        mgr.disconnected(host)
        now += mgr.roomTtlMillis + 1
        mgr.tick()
        assertEquals(0, mgr.roomCount())
    }

    @Test fun websocketEndToEnd() = testApplication {
        application { schaetzItModule() }
        val client = createClient { install(WebSockets) }
        client.webSocket("/ws") {
            send(Frame.Text(Protocol.encode(ClientMessage.Create("Anna", 0, "tok"))))
            val reply = Protocol.decodeServer((incoming.receive() as Frame.Text).readText())
            assertIs<ServerMessage.Welcome>(reply)
            assertEquals(5, reply.room.code.length)
            send(Frame.Text(Protocol.encode(ClientMessage.Ping(42))))
            val pong = Protocol.decodeServer((incoming.receive() as Frame.Text).readText())
            assertEquals(ServerMessage.Pong(42), pong)
        }
    }
}
