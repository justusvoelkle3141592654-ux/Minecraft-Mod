package de.schaetzit.core

import de.schaetzit.core.engine.GameEngine
import de.schaetzit.core.model.*

/** Shared helpers for engine tests. */
object TestFixtures {
    /** Card whose item i has value (i+1)*10. With a pool of 9, dealt order is a permutation. */
    fun card(id: String = "tst-card", order: SortOrder = SortOrder.ASC, poolSize: Int = 9, values: List<Double>? = null) = Question(
        id = id, category = Category.CURIOUS, difficulty = 1,
        question = L10n("Test", "Test"), from = L10n("a", "a"), to = L10n("b", "b"),
        order = order, unit = L10n("x", "x"),
        items = (values ?: (0 until poolSize).map { (it + 1) * 10.0 }).mapIndexed { i, v -> QuestionItem(L10n("I$i", "I$i"), v) },
        source = QuestionSource("Testdaten", "Unit-Test"),
    )

    val pool: List<Question> = (0 until 30).map { card("tst-card$it") }

    fun engine(p: List<Question> = pool) = GameEngine { id -> p.first { it.id == id } }

    fun players(n: Int) = (0 until n).map { Player("p$it", "P$it", it) }
}
