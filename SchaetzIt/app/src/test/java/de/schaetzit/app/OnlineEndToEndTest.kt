package de.schaetzit.app

import de.schaetzit.app.data.Repository
import de.schaetzit.app.game.OnlineSession
import de.schaetzit.app.online.ConnState
import de.schaetzit.app.online.OnlineClient
import de.schaetzit.core.ai.AiBrain
import de.schaetzit.core.model.GameConfig
import de.schaetzit.core.model.GameState
import de.schaetzit.core.model.Phase
import de.schaetzit.core.model.Player
import de.schaetzit.core.questions.QuestionDatabase
import de.schaetzit.server.RoomManager
import de.schaetzit.server.schaetzItModule
import io.ktor.server.engine.ApplicationEngine
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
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
 * Two real app clients (OnlineClient + OnlineSession) play a complete game through the real
 * server over WebSockets, including a network drop and a host migration.
 */
class OnlineEndToEndTest {
    @get:Rule val tmp = TemporaryFolder()
    private lateinit var server: ApplicationEngine
    private var port = 0
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Before fun start() {
        port = ServerSocket(0).use { it.localPort }
        server = embeddedServer(Netty, port = port, host = "127.0.0.1") {
            schaetzItModule(RoomManager(hostGraceMillis = 1500))
        }.start(wait = false)
    }

    @After fun stop() {
        scope.cancel()
        server.stop(100, 500)
    }

    private fun waitFor(timeoutMs: Long = 10_000, what: String, cond: () -> Boolean) {
        val end = System.currentTimeMillis() + timeoutMs
        while (!cond()) {
            if (System.currentTimeMillis() > end) throw AssertionError("timeout waiting for $what")
            Thread.sleep(20)
        }
    }

    private fun repo(name: String) = Repository(tmp.newFolder(name))

    private data class Setup(val a: OnlineSession, val b: OnlineSession, val ca: OnlineClient, val cb: OnlineClient)

    private fun setup(): Setup {
        val url = "127.0.0.1:$port"
        val ca = OnlineClient(scope, "token-a")
        ca.create(url, "Anna", 0)
        waitFor(what = "room created") { ca.room.value != null }
        val code = ca.room.value!!.code
        val cb = OnlineClient(scope, "token-b")
        cb.join(url, code, "Ben", 1)
        waitFor(what = "joined") { cb.room.value != null && ca.room.value!!.members.size == 2 }
        val a = OnlineSession(ca, scope, repo("a"))
        val b = OnlineSession(cb, scope, repo("b"))
        val members = ca.room.value!!.members
        val config = GameConfig(members.map { Player(it.id, it.name, it.color) }, seed = 3)
        a.startAsHost(a.engine.newGame(config, QuestionDatabase.all()))
        waitFor(what = "state at guest") { b.state.value != null }
        return Setup(a, b, ca, cb)
    }

    /** Plays one step for whoever's turn it is, using the AI brain to choose a legal action. */
    private fun step(sessions: List<OnlineSession>, rnd: Random) {
        val ref = sessions.first { it.isHost }.state.value!!
        val actor = sessions.first { it.myId == ref.currentPlayer.id && it.client.conn.value == ConnState.CONNECTED }
        val s = actor.state.value!!
        val brain = AiBrain(actor.engine)
        val d = brain.next(s, rnd)
        assertTrue(actor.perform(d.action), "action rejected: ${d.action} in ${s.phase}")
        waitFor(what = "sync after ${d.action}") {
            val versions = sessions.filter { it.client.conn.value == ConnState.CONNECTED }.map { it.state.value?.version }
            versions.distinct().size == 1 && versions[0] == ref.version + 1
        }
    }

    @Test fun fullGameStaysInSync() {
        val (a, b) = setup()
        val rnd = Random(1)
        var guard = 0
        while (a.state.value!!.phase != Phase.GAME_OVER) {
            step(listOf(a, b), rnd)
            check(++guard < 2000)
        }
        waitFor(what = "final sync") { b.state.value == a.state.value }
        val end: GameState = a.state.value!!
        assertEquals(Phase.GAME_OVER, end.phase)
        assertEquals(18, end.stats.values.sumOf { it.placements })
    }

    @Test fun guestReconnectsAfterNetworkDrop() {
        val (a, b, _, cb) = setup()
        val rnd = Random(2)
        repeat(15) { step(listOf(a, b), rnd) }
        cb.simulateDrop()
        // Host keeps playing its own steps while the guest is away (if it's the host's turn).
        waitFor(what = "guest reconnected", timeoutMs = 15_000) { cb.conn.value == ConnState.CONNECTED && cb.room.value?.members?.all { it.connected } == true }
        waitFor(what = "guest resynced") { b.state.value?.version == a.state.value?.version }
        repeat(15) { step(listOf(a, b), rnd) }
        assertEquals(a.state.value, b.state.value)
    }

    @Test fun hostMigrationContinuesTheGame() {
        val (a, b, ca, cb) = setup()
        b.autopilotSeconds = 1
        val rnd = Random(3)
        repeat(12) { step(listOf(a, b), rnd) }
        val before = a.state.value!!.version
        ca.simulateVanish()
        waitFor(what = "guest became host", timeoutMs = 15_000) { cb.room.value?.hostId == cb.myId.value }
        assertTrue(b.isHost)
        // New host continues; the vanished player's turns are played by the autopilot AI.
        var guard = 0
        while (b.state.value!!.phase != Phase.GAME_OVER) {
            val s = b.state.value!!
            if (s.currentPlayer.id == b.myId) {
                val d = AiBrain(b.engine).next(s, rnd)
                assertTrue(b.perform(d.action))
            }
            Thread.sleep(30)
            check(++guard < 20_000) { "game did not finish, phase ${b.state.value!!.phase}" }
        }
        assertTrue(b.state.value!!.version > before)
        assertNotNull(b.state.value)
    }
}
