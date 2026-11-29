package de.schaetzit.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class QuestionDatabaseTest {

    private fun raw(): List<Question> = QuestionDatabase.FILES.flatMap { f ->
        val text = javaClass.getResourceAsStream("/questions/$f.json")!!.bufferedReader().readText()
        QuestionDatabase.parse(text)
    }

    @Test fun everyCardIsValid() {
        val problems = raw().flatMap { QuestionValidator.problems(it) }
        assertTrue(problems.isEmpty(), problems.joinToString("\n"))
    }

    @Test fun noCardIsDroppedAtLoadTime() {
        assertEquals(raw().size, QuestionDatabase.all().size)
    }

    @Test fun idsAreUnique() {
        val ids = raw().map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test fun databaseIsLargeAndCoversAllCategories() {
        val all = QuestionDatabase.all()
        assertTrue(all.size >= 60, "only ${all.size} cards")
        val counts = QuestionDatabase.countByCategory()
        Category.entries.forEach { assertTrue((counts[it] ?: 0) >= 2, "category $it has too few cards") }
        (1..3).forEach { d -> assertTrue(all.count { it.difficulty == d } >= 10, "difficulty $d") }
    }

    @Test fun revealOrderIsNotAlreadySorted() {
        // The first items should not trivially be in sorted order on every card.
        val sortedCards = QuestionDatabase.all().count { it.isCorrect(it.items.indices.toList()) }
        assertEquals(0, sortedCards)
    }

    @Test fun enoughQuestionsForLongestGame() {
        // 5 players x 5 cycles would need 25 cards with all categories.
        assertTrue(QuestionDatabase.all().size >= RuleConfig.MAX_PLAYERS * 5)
    }
}
