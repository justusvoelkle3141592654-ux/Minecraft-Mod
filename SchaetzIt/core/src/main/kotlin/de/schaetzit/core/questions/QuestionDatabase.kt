package de.schaetzit.core.questions

import de.schaetzit.core.model.Category
import de.schaetzit.core.model.Question
import de.schaetzit.core.model.QuestionFile
import kotlinx.serialization.json.Json
import kotlin.math.abs

/** Quality rules of the question database (Masterprompt V2, part 13). Used by tests and at load time. */
object QuestionValidator {
    /** Minimum relative gap between two neighbouring (sorted) values. */
    const val MIN_RELATIVE_GAP = 0.08
    /** Minimum gap in years for year-based cards. */
    const val MIN_YEAR_GAP = 2.0
    const val MIN_PER_CATEGORY = 40
    const val MIN_TOTAL = 1000
    /** Two cards with the same unit may share at most this many items (otherwise near-duplicates). */
    const val MAX_SHARED_ITEMS = 6
    const val MAX_POOL = 12

    /** Units/words that indicate codes or numbers without a quantity (not an estimation task). */
    val FORBIDDEN_UNIT_WORDS = listOf("vorwahl", "nummer", "code", "postleitzahl", "ordnungszahl", "dialling", "number", "zip", "kennzahl", "+")

    /** Sources that are too generic on their own. */
    private val GENERIC_SOURCES = setOf("wikipedia", "internet", "google", "allgemeinwissen", "general knowledge")

    fun problems(q: Question): List<String> {
        val p = mutableListOf<String>()
        val id = q.id
        if (!Regex("[a-z]{3}-[a-z0-9-]+").matches(id)) p += "$id: bad id format"
        if (q.items.size < Question.CARD_SIZE) p += "$id: needs at least ${Question.CARD_SIZE} items, has ${q.items.size}"
        if (q.items.size > MAX_POOL) p += "$id: more than $MAX_POOL items"
        if (q.difficulty !in 1..3) p += "$id: difficulty out of range"
        // source
        val s = q.source
        if (s.title.isBlank() || s.publisher.isBlank()) p += "$id: source title/publisher missing"
        if (s.title.trim().lowercase() in GENERIC_SOURCES || s.publisher.trim().lowercase() in GENERIC_SOURCES && s.title.trim().lowercase() in GENERIC_SOURCES)
            p += "$id: generic source"
        if (s.url != null && !s.url.startsWith("https://")) p += "$id: source url must be https"
        if (q.verification !in setOf(Question.VERIFICATION_NEEDS_REVIEW, Question.VERIFICATION_VERIFIED)) p += "$id: bad verification value"
        // texts
        listOf(q.question, q.from, q.to, q.unit).forEach {
            if (it.de.isBlank() || it.en.isBlank()) p += "$id: missing translation"
        }
        val unitText = (q.unit.de + " " + q.unit.en).lowercase()
        if (FORBIDDEN_UNIT_WORDS.any { w -> unitText.split(' ', '.', '(', ')').any { it == w } || unitText.trim() == w })
            p += "$id: forbidden unit (not a quantity): ${q.unit.de}"
        q.items.forEach {
            if (it.name.de.isBlank() || it.name.en.isBlank()) p += "$id: item without name"
            if (it.value.isNaN() || it.value.isInfinite()) p += "$id: value not numeric"
        }
        val namesDe = q.items.map { it.name.de.trim().lowercase() }
        val namesEn = q.items.map { it.name.en.trim().lowercase() }
        if (namesDe.toSet().size != namesDe.size) p += "$id: duplicate item names (de)"
        if (namesEn.toSet().size != namesEn.size) p += "$id: duplicate item names (en)"
        // values: no ties, minimum gap
        val sorted = q.items.map { it.value }.sorted()
        for (i in 1 until sorted.size) {
            val a = sorted[i - 1]
            val b = sorted[i]
            if (a == b) { p += "$id: tie at value $a"; continue }
            val base = maxOf(abs(a), abs(b))
            val tooClose = if (q.years) b - a < MIN_YEAR_GAP else base > 0 && (b - a) / base < MIN_RELATIVE_GAP
            if (tooClose) p += "$id: values $a and $b are closer than allowed"
        }
        return p
    }

    /** Distribution problems of a whole database. */
    fun distributionProblems(all: List<Question>): List<String> {
        val p = mutableListOf<String>()
        if (all.size < MIN_TOTAL) p += "only ${all.size} cards (min $MIN_TOTAL)"
        val ids = all.map { it.id }
        ids.groupingBy { it }.eachCount().filter { it.value > 1 }.keys.forEach { p += "duplicate id $it" }
        // near-duplicates: same unit and more than MAX_SHARED_ITEMS identical items
        all.groupBy { it.unit.de }.values.forEach { group ->
            val sets = group.map { q -> q.id to q.items.map { it.name.de }.toSet() }
            for (a in sets.indices) for (b in a + 1 until sets.size) {
                val shared = (sets[a].second intersect sets[b].second).size
                if (shared > MAX_SHARED_ITEMS) p += "near-duplicate ${sets[a].first} / ${sets[b].first} ($shared shared items)"
            }
        }
        Category.entries.forEach { c ->
            val n = all.count { it.category == c }
            if (n < MIN_PER_CATEGORY) p += "category $c has $n cards (min $MIN_PER_CATEGORY)"
        }
        return p
    }

    /** Text report: cards per category and difficulty. */
    fun report(all: List<Question>): String = buildString {
        appendLine("| Kategorie | gesamt | leicht | mittel | schwer |")
        appendLine("|---|---|---|---|---|")
        Category.entries.forEach { c ->
            val l = all.filter { it.category == c }
            appendLine("| $c | ${l.size} | ${l.count { it.difficulty == 1 }} | ${l.count { it.difficulty == 2 }} | ${l.count { it.difficulty == 3 }} |")
        }
        appendLine("| **Summe** | ${all.size} | ${all.count { it.difficulty == 1 }} | ${all.count { it.difficulty == 2 }} | ${all.count { it.difficulty == 3 }} |")
    }
}

/**
 * Loads the bundled question database from the classpath (works on JVM and Android).
 * All JSON files listed in /questions/index.txt (generated at build time) are loaded.
 */
object QuestionDatabase {
    private val json = Json { ignoreUnknownKeys = true }

    @Volatile private var cache: List<Question>? = null
    @Volatile private var byIdCache: Map<String, Question> = emptyMap()

    fun all(): List<Question> = cache ?: synchronized(this) {
        cache ?: load().also { list -> cache = list; byIdCache = list.associateBy { it.id } }
    }

    fun byId(id: String): Question? { all(); return byIdCache[id] }

    fun parse(text: String): List<Question> = json.decodeFromString(QuestionFile.serializer(), text).questions

    fun files(): List<String> =
        QuestionDatabase::class.java.getResourceAsStream("/questions/index.txt")
            ?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
            ?.lines()?.map { it.trim() }?.filter { it.endsWith(".json") }
            ?: emptyList()

    /** Raw content of all files, without validation filter (for tests). */
    fun loadRaw(): List<Question> = files().flatMap { f ->
        val stream = QuestionDatabase::class.java.getResourceAsStream("/questions/$f") ?: return@flatMap emptyList()
        parse(stream.bufferedReader(Charsets.UTF_8).use { it.readText() })
    }

    private fun load(): List<Question> = loadRaw().filter { QuestionValidator.problems(it).isEmpty() }

    fun countByCategory(): Map<Category, Int> = all().groupingBy { it.category }.eachCount()
}
