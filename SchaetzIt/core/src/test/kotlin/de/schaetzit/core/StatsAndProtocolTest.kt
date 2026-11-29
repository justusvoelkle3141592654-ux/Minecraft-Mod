package de.schaetzit.core

import de.schaetzit.core.model.*
import de.schaetzit.core.protocol.*
import de.schaetzit.core.stats.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class StatsAndProtocolTest {
    private val engine = TestFixtures.engine()
    private val players = listOf(Player("h0", "Anna", 0), Player("h1", "Ben", 1), Player("ai", "Prof. Pixel", 2, PlayerKind.AI, "professor"))
    private fun game(scores: Map<String, Int>) =
        engine.newGame(GameConfig(players, seed = 5, createdAt = 1_000), TestFixtures.pool).copy(scores = scores, phase = Phase.GAME_OVER,
            stats = mapOf("h0" to PlayerGameStats(placements = 4, correctPlacements = 3, doubts = 2, correctDoubts = 1, waves = 3, correctWaves = 2,
                byCategory = mapOf(Category.SPORT to CategoryStat(4, 3)))))

    private fun record(d: StatsData, scores: Map<String, Int>, now: Long, mode: GameMode = GameMode.LOCAL): StatsData {
        val g = game(scores)
        return StatsLogic.record(d, g, mode, now, engine.ranking(g)) { Category.SPORT }
    }

    @Test fun winsDrawsLossesAndAverages() {
        var d = record(StatsData(), mapOf("h0" to 7, "h1" to 4, "ai" to 2), 11_000)
        d = record(d, mapOf("h0" to 5, "h1" to 5, "ai" to 1), 21_000)
        d = record(d, mapOf("h0" to 1, "h1" to 6, "ai" to 0), 31_000, GameMode.AI)
        val anna = d.profiles[StatsLogic.profileKey("anna", false)]!!
        assertEquals(3, anna.games); assertEquals(1, anna.wins); assertEquals(1, anna.draws); assertEquals(1, anna.losses)
        assertEquals(13, anna.totalPoints); assertEquals(7, anna.bestScore)
        assertEquals(13 / 3.0, anna.averagePoints, 1e-9)
        assertEquals(9, anna.correctPlacements); assertEquals(3, anna.failedDoubts); assertEquals(6, anna.correctWaves)
        assertEquals(CategoryStat(12, 9), anna.byCategory[Category.SPORT])
        val ai = d.profiles[StatsLogic.profileKey("Prof. Pixel", true)]!!
        assertEquals(3, ai.losses)
        assertEquals(3, d.history.size)
        assertEquals(10L, d.history.last().durationSeconds)
        assertEquals(listOf(Category.SPORT), d.history.first().categories)
    }

    @Test fun filtersTopScoresAndLeaderboard() {
        var d = record(StatsData(), mapOf("h0" to 7, "h1" to 4, "ai" to 2), 10_000)
        d = record(d, mapOf("h0" to 2, "h1" to 9, "ai" to 1), 20_000, GameMode.AI)
        assertEquals(1, StatsLogic.filterHistory(d, StatsFilter(mode = GameMode.AI)).size)
        assertEquals(1, StatsLogic.filterHistory(d, StatsFilter(sinceMillis = 15_000)).size)
        val top = StatsLogic.topScores(d.history)
        assertEquals(listOf(9, 7, 4, 2), top.map { it.second })
        val lb = StatsLogic.leaderboard(StatsLogic.profilesFrom(d.history))
        assertEquals(setOf("Anna", "Ben"), lb.take(2).map { it.name }.toSet())
        assertEquals(2, lb.size + 0 - lb.count { it.ai })
    }

    @Test fun clientMessagesRoundTrip() {
        val msgs = listOf(
            ClientMessage.Create("Anna", 1, "tok", seq = 1),
            ClientMessage.Join("ABCDE", "Ben", 2, "tok2", seq = 2),
            ClientMessage.Intent(GameAction.PlaceBlock("p1", 3, 2), 17, seq = 3),
            ClientMessage.UpdateSettings(LobbySettings(categories = setOf(Category.SPORT)), seq = 4),
            ClientMessage.StartGame(1, seq = 5),
            ClientMessage.Leave(6),
            ClientMessage.Ping(5, 7),
        )
        msgs.forEach { assertEquals(it, Protocol.decodeClient(Protocol.encode(it))) }
    }

    @Test fun serverMessagesRoundTrip() {
        val room = RoomInfo("ABCDE", listOf(MemberInfo("a", "Anna", 0, true, true)), "a", false, LobbySettings())
        val st = engine.newGame(GameConfig(TestFixtures.players(2), seed = 1), TestFixtures.pool)
        val msgs = listOf(ServerMessage.Welcome("a", room), ServerMessage.Room(room), ServerMessage.State(1, st),
            ServerMessage.Ack(4), ServerMessage.Error("x", "y", 3), ServerMessage.Pong(1))
        msgs.forEach { assertEquals(it, Protocol.decodeServer(Protocol.encode(it))) }
    }

    @Test fun roomCodes() {
        repeat(50) { assertTrue(RoomCodes.isValid(RoomCodes.random())) }
        assertEquals("ABCDE", RoomCodes.normalize(" ab-cde "))
        assertFalse(RoomCodes.isValid("AB0DE"))
        assertFalse(RoomCodes.isValid("ABCD"))
    }
}
