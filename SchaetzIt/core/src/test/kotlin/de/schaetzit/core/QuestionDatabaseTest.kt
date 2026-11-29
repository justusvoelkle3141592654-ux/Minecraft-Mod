package de.schaetzit.core

import de.schaetzit.core.model.*
import de.schaetzit.core.questions.QuestionDatabase
import de.schaetzit.core.questions.QuestionValidator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Automatic validation of the question database (Masterprompt V2, 13.5). Runs with every build. */
class QuestionDatabaseTest {
    private val raw = QuestionDatabase.loadRaw()

    @Test fun indexListsAllFiles() {
        assertTrue(QuestionDatabase.files().size >= 12, "files: ${QuestionDatabase.files()}")
    }

    @Test fun everyCardPassesAllQualityRules() {
        val problems = raw.flatMap { QuestionValidator.problems(it) }
        assertTrue(problems.isEmpty(), problems.take(50).joinToString("\n"))
    }

    @Test fun noCardIsDroppedAtLoadTime() = assertEquals(raw.size, QuestionDatabase.all().size)

    @Test fun distributionMeetsTheMinimums() {
        val problems = QuestionValidator.distributionProblems(raw)
        assertTrue(problems.isEmpty(), problems.joinToString("\n"))
        println(QuestionValidator.report(raw))
    }

    @Test fun difficultyMixPerCategoryIsRoughly304030() {
        Category.entries.forEach { c ->
            val l = raw.filter { it.category == c }
            (1..3).forEach { d ->
                val share = l.count { it.difficulty == d }.toDouble() / l.size
                assertTrue(share in 0.2..0.5, "$c difficulty $d share $share")
            }
        }
    }

    @Test fun validatorRejectsBadCards() {
        val ok = TestFixtures.card("tst-ok")
        assertTrue(QuestionValidator.problems(ok).isEmpty(), QuestionValidator.problems(ok).toString())
        val close = TestFixtures.card("tst-close", values = listOf(100.0, 105.0, 200.0, 300.0, 400.0, 500.0, 600.0, 700.0, 800.0))
        assertTrue(QuestionValidator.problems(close).any { "closer" in it })
        val tie = TestFixtures.card("tst-tie", values = listOf(100.0, 100.0, 200.0, 300.0, 400.0, 500.0, 600.0, 700.0, 800.0))
        assertTrue(QuestionValidator.problems(tie).any { "tie" in it })
        val code = ok.copy(id = "tst-code", unit = L10n("Vorwahl", "dialling code"))
        assertTrue(QuestionValidator.problems(code).any { "forbidden" in it })
        val generic = ok.copy(id = "tst-gen", source = QuestionSource("Wikipedia", "Wikipedia"))
        assertTrue(QuestionValidator.problems(generic).any { "generic" in it })
        val few = ok.copy(id = "tst-few", items = ok.items.take(8))
        assertTrue(QuestionValidator.problems(few).isNotEmpty())
    }

    @Test fun everyDealtSubsetIsValid() {
        raw.filter { it.items.size > 9 }.take(40).forEach { q ->
            (1L..5L).forEach { seed ->
                val d = q.dealt(de.schaetzit.core.engine.GameEngine.dealItems(q, seed))
                assertTrue(QuestionValidator.problems(d).isEmpty())
            }
        }
    }
}
