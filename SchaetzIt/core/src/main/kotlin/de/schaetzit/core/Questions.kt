package de.schaetzit.core

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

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
    SPORT, FOOD, EVERYDAY, RECORDS, CURIOUS, ENTERTAINMENT
}

/** Sort direction for a card: the arrow on the card reads "from [from] to [to]". */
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
)

/**
 * One question card. A card always holds exactly [CARD_SIZE] items in the order in which
 * they are revealed (item 0 and 1 first, then one more per turn).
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
    /** Where the values come from (for verification). */
    val source: String,
    /** Values are calendar years: neighbouring values are checked with an absolute gap. */
    val years: Boolean = false,
) {
    /** Returns true if item [a] must stand left of item [b]. */
    fun before(a: Int, b: Int): Boolean {
        val va = items[a].value
        val vb = items[b].value
        return if (order == SortOrder.ASC) va < vb else va > vb
    }

    /** Correct order (left to right) of the given item indices. */
    fun correctOrder(revealed: Collection<Int>): List<Int> =
        if (order == SortOrder.ASC) revealed.sortedBy { items[it].value }
        else revealed.sortedByDescending { items[it].value }

    fun isCorrect(arrangement: List<Int>): Boolean = arrangement == correctOrder(arrangement)

    companion object {
        const val CARD_SIZE = 9
    }
}

@Serializable
data class QuestionFile(val version: Int = 1, val questions: List<Question>)

/** Validation problems of the question database (used by tests and at load time). */
object QuestionValidator {
    /** Minimum relative gap between two neighbouring values so the order stays unambiguous. */
    const val MIN_RELATIVE_GAP = 0.03
    /** Minimum gap in years for year-based cards. */
    const val MIN_YEAR_GAP = 3.0

    fun problems(q: Question): List<String> {
        val p = mutableListOf<String>()
        if (q.items.size != Question.CARD_SIZE) p += "${q.id}: needs ${Question.CARD_SIZE} items, has ${q.items.size}"
        if (q.difficulty !in 1..3) p += "${q.id}: difficulty out of range"
        if (q.source.isBlank()) p += "${q.id}: missing source"
        val sorted = q.items.map { it.value }.sorted()
        for (i in 1 until sorted.size) {
            val a = sorted[i - 1]
            val b = sorted[i]
            if (a == b) p += "${q.id}: duplicate value $a"
            else {
                val base = maxOf(kotlin.math.abs(a), kotlin.math.abs(b))
                val tooClose = if (q.years) b - a < MIN_YEAR_GAP
                               else base > 0 && (b - a) / base < MIN_RELATIVE_GAP
                if (tooClose) p += "${q.id}: values $a and $b are too close"
            }
        }
        val names = q.items.map { it.name.de.lowercase() }
        if (names.toSet().size != names.size) p += "${q.id}: duplicate item names"
        listOf(q.question, q.from, q.to).forEach {
            if (it.de.isBlank() || it.en.isBlank()) p += "${q.id}: missing translation"
        }
        q.items.forEach { if (it.name.de.isBlank() || it.name.en.isBlank()) p += "${q.id}: item without name" }
        return p
    }
}

/** Loads the bundled question database from the classpath (works on JVM and Android). */
object QuestionDatabase {
    private val json = Json { ignoreUnknownKeys = true }

    val FILES = listOf(
        "animals", "nature", "science", "technology", "history", "geography",
        "sport", "food", "everyday", "records", "curious", "entertainment"
    )

    @Volatile private var cache: List<Question>? = null

    fun all(): List<Question> = cache ?: synchronized(this) {
        cache ?: load().also { cache = it }
    }

    fun byId(id: String): Question? = all().firstOrNull { it.id == id }

    fun parse(text: String): List<Question> = json.decodeFromString(QuestionFile.serializer(), text).questions

    private fun load(): List<Question> {
        val result = mutableListOf<Question>()
        for (f in FILES) {
            val stream = QuestionDatabase::class.java.getResourceAsStream("/questions/$f.json")
                ?: continue
            val text = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            result += parse(text).filter { QuestionValidator.problems(it).isEmpty() }
        }
        return result
    }

    fun countByCategory(): Map<Category, Int> = all().groupingBy { it.category }.eachCount()
}
