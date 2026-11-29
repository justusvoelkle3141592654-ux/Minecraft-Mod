package de.schaetzit.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** A text in both supported languages. */
@Serializable
data class L10n(val de: String, val en: String) {
    fun get(lang: Lang): String = if (lang == Lang.DE) de else en
}

@Serializable
enum class Lang { DE, EN }

@Serializable
enum class Category {
    ANIMALS, NATURE, SCIENCE, TECHNOLOGY, HISTORY, GEOGRAPHY,
    SPORT, FOOD, EVERYDAY, RECORDS, CURIOUS, ENTERTAINMENT,
    VEHICLES, SPACE, BUILDINGS, BODY
}

/** Sort direction for a card: the arrow on the card reads "from [Question.from] to [Question.to]". */
@Serializable
enum class SortOrder {
    /** Smallest value comes first (left), largest value last (right). */
    @SerialName("asc") ASC,
    /** Largest value comes first (left), smallest value last (right). */
    @SerialName("desc") DESC
}

@Serializable
data class QuestionItem(
    val name: L10n,
    /** Numeric comparison value in [Question.unit]. */
    val value: Double,
    /** Optional pre-formatted value shown at round end (e.g. "1170 v. Chr."). */
    val display: L10n? = null,
    /** Explains what exactly the value means (e.g. "male, average"). */
    val valueNote: L10n? = null,
)

/** Concrete, checkable source of a card. */
@Serializable
data class QuestionSource(
    val title: String,
    val publisher: String,
    /** Year or "Stand" of the data. */
    val year: Int? = null,
    val url: String? = null,
    val retrievedAt: String? = null,
) {
    fun label(): String = buildString {
        append(title); append(" – "); append(publisher)
        if (year != null) append(" ($year)")
    }
}

/**
 * One question card. A card holds a pool of at least [CARD_SIZE] items. For every game the
 * engine deals exactly [CARD_SIZE] of them (seeded), in a seeded reveal order.
 * Removing items from a valid pool can only increase the gaps between neighbours, so every
 * dealt subset is valid as well.
 */
@Serializable
data class Question(
    val id: String,
    val category: Category,
    /** 1 = easy, 2 = medium, 3 = hard. */
    val difficulty: Int,
    val question: L10n,
    /** Label at the start of the arrow ("leicht"). */
    val from: L10n,
    /** Label at the end of the arrow ("schwer"). */
    val to: L10n,
    val order: SortOrder,
    val unit: L10n,
    val items: List<QuestionItem>,
    val source: QuestionSource,
    /** Values are calendar years: neighbouring values are checked with an absolute gap. */
    val years: Boolean = false,
    val notes: String? = null,
    val tags: List<String> = emptyList(),
    val version: Int = 1,
    /** "verified" or "needs-review" (values not yet checked item by item against the source). */
    val verification: String = VERIFICATION_NEEDS_REVIEW,
) {
    /** Returns true if item [a] must stand strictly left of item [b]. Equal values never must. */
    fun before(a: Int, b: Int): Boolean {
        val va = items[a].value
        val vb = items[b].value
        return if (order == SortOrder.ASC) va < vb else va > vb
    }

    /** Correct order (left to right) of the given item indices (stable for equal values). */
    fun correctOrder(revealed: Collection<Int>): List<Int> =
        if (order == SortOrder.ASC) revealed.sortedBy { items[it].value }
        else revealed.sortedByDescending { items[it].value }

    /** An arrangement is correct if no neighbour pair is inverted (equal values are accepted in any order). */
    fun isCorrect(arrangement: List<Int>): Boolean =
        arrangement.zipWithNext().none { (a, b) -> before(b, a) }

    /** Returns a copy that only contains the dealt items (in reveal order). */
    fun dealt(indices: List<Int>): Question = copy(items = indices.map { items[it] })

    companion object {
        const val CARD_SIZE = 9
        const val VERIFICATION_NEEDS_REVIEW = "needs-review"
        const val VERIFICATION_VERIFIED = "verified"
    }
}

@Serializable
data class QuestionFile(val schemaVersion: Int = 2, val questions: List<Question>)
