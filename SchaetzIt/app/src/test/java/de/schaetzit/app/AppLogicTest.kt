package de.schaetzit.app

import de.schaetzit.core.stats.GameMode
import de.schaetzit.app.data.Repository
import de.schaetzit.app.data.SavedGame
import de.schaetzit.core.stats.StatsData
import de.schaetzit.core.stats.StatsLogic
import de.schaetzit.app.data.ThemeMode
import de.schaetzit.app.game.createEngine
import de.schaetzit.app.online.OnlineClient
import de.schaetzit.app.ui.board.Format
import de.schaetzit.core.model.GameConfig
import de.schaetzit.core.model.Lang
import de.schaetzit.core.model.Player
import de.schaetzit.core.model.PlayerKind
import de.schaetzit.core.questions.QuestionDatabase
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AppLogicTest {
    @get:Rule val tmp = TemporaryFolder()

    private val engine = createEngine()
    private fun game() = engine.newGame(
        GameConfig(listOf(Player("h0", "Anna", 0), Player("ai1", "Prof. Pixel", 1, PlayerKind.AI, "professor")), seed = 5),
        QuestionDatabase.all(),
    )

    @Test fun settingsArePersisted() {
        val dir = tmp.newFolder()
        Repository(dir).updateSettings { it.copy(lang = Lang.EN, music = false, theme = ThemeMode.DARK, volume = 0.3f) }
        val s = Repository(dir).settings
        assertEquals(Lang.EN, s.lang)
        assertEquals(false, s.music)
        assertEquals(ThemeMode.DARK, s.theme)
        assertEquals(0.3f, s.volume)
    }

    @Test fun savedGameRoundTrip() {
        val dir = tmp.newFolder()
        val g = game()
        Repository(dir).saveGame(SavedGame(GameMode.AI, g, 1L))
        val loaded = Repository(dir).loadSavedGame()
        assertNotNull(loaded)
        assertEquals(g, loaded.state)
        Repository(dir).deleteSavedGame()
        assertNull(Repository(dir).loadSavedGame())
    }

    @Test fun corruptFilesFallBackToDefaults() {
        val dir = tmp.newFolder()
        dir.resolve("settings.json").writeText("{ not json")
        assertEquals(true, Repository(dir).settings.music)
    }

    @Test fun statsAreRecorded() {
        val g = game().copy(scores = mapOf("h0" to 7, "ai1" to 4))
        val ranking = engine.ranking(g)
        val data = StatsLogic.record(StatsData(), g, GameMode.AI, 1000L, ranking) { QuestionDatabase.byId(it)?.category }
        val anna = data.profiles[StatsLogic.profileKey("Anna", false)]!!
        assertEquals(1, anna.games); assertEquals(1, anna.wins); assertEquals(7, anna.totalPoints); assertEquals(7, anna.bestScore)
        val ai = data.profiles[StatsLogic.profileKey("Prof. Pixel", true)]!!
        assertEquals(1, ai.losses)
        assertEquals(1, data.history.size)
        assertTrue(data.recentQuestions.containsAll(g.deck))
        val data2 = StatsLogic.record(data, g.copy(scores = mapOf("h0" to 2, "ai1" to 9)), GameMode.AI, 2000L, engine.ranking(g.copy(scores = mapOf("h0" to 2, "ai1" to 9)))) { QuestionDatabase.byId(it)?.category }
        val anna2 = data2.profiles[StatsLogic.profileKey("anna ", false)]!!
        assertEquals(2, anna2.games); assertEquals(1, anna2.losses); assertEquals(9, anna2.totalPoints); assertEquals(7, anna2.bestScore)
        assertEquals(2000L, data2.history.first().timestamp)
    }

    @Test fun statsSurviveRestartAndReset() {
        val dir = tmp.newFolder()
        val g = game()
        Repository(dir).recordGame(g, GameMode.LOCAL, engine.ranking(g))
        assertEquals(1, Repository(dir).stats.history.size)
        Repository(dir).resetStats()
        assertEquals(0, Repository(dir).stats.history.size)
    }

    @Test fun valueFormatting() {
        val years = QuestionDatabase.byId("his-mix-005")!!
        val rome = years.items.indexOfFirst { it.value == -753.0 }
        assertEquals("753 v. Chr.", Format.value(years, rome, Lang.DE))
        assertEquals("753 BC", Format.value(years, rome, Lang.EN))
        val area = QuestionDatabase.byId("geo-area-012")!!
        val usa = Format.value(area, area.items.indexOfFirst { it.name.de == "USA" }, Lang.DE)
        assertTrue(usa.endsWith("km²"), usa)
        assertEquals("1.141 m", Format.number(1141.0, Lang.DE) + " m")
    }

    @Test fun exportImportRoundTrip() {
        val a = Repository(tmp.newFolder())
        a.updateSettings { it.copy(playerName = "Mia", lang = Lang.EN) }
        val g = game()
        a.recordGame(g, GameMode.AI, engine.ranking(g))
        val text = a.exportJson()
        val b = Repository(tmp.newFolder())
        assertTrue(b.importJson(text))
        assertEquals("Mia", b.settings.playerName)
        assertEquals(1, b.stats.history.size)
        kotlin.test.assertFalse(b.importJson("{\"format\":\"other\"}"))
        kotlin.test.assertFalse(b.importJson("kaputt"))
        assertEquals("Mia", b.settings.playerName)
    }

    @Test fun savegameWithOldSchemaIsDiscarded() {
        val dir = tmp.newFolder()
        Repository(dir).saveGame(SavedGame(GameMode.AI, game(), 1L, schemaVersion = 1))
        val repo = Repository(dir)
        assertNull(repo.loadSavedGame())
        assertTrue(repo.discardedOldSave)
        kotlin.test.assertFalse(dir.resolve("savegame.json").exists())
    }

    @Test fun backoffIsBoundedBetweenOneAndFifteenSeconds() {
        assertEquals(listOf(1000L, 2000L, 4000L, 8000L, 15000L, 15000L), (1..6).map { OnlineClient.backoffMillis(it) })
    }

    @Test fun serverUrlNormalisation() {
        assertEquals("ws://192.168.0.5:8080/ws", OnlineClient.normalizeUrl("192.168.0.5:8080"))
        assertEquals("wss://example.org/ws", OnlineClient.normalizeUrl("https://example.org/"))
        assertEquals("ws://h:1/custom", OnlineClient.normalizeUrl("ws://h:1/custom"))
    }

    @Test fun everyCategoryHasALabelInBothLanguages() {
        de.schaetzit.core.model.Category.entries.forEach {
            assertTrue(Format.category(it, Lang.DE).isNotBlank())
            assertTrue(Format.category(it, Lang.EN).isNotBlank())
        }
    }
}
