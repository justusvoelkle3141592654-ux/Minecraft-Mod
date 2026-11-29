package de.schaetzit.core.ai

import de.schaetzit.core.engine.GameEngine
import de.schaetzit.core.model.AiLevel
import de.schaetzit.core.model.Category
import de.schaetzit.core.model.GameAction
import de.schaetzit.core.model.GameState
import de.schaetzit.core.model.L10n
import de.schaetzit.core.model.Phase
import de.schaetzit.core.model.Player
import de.schaetzit.core.model.Question
import de.schaetzit.core.model.SortOrder
import java.util.Random
import kotlin.math.exp
import kotlin.math.ln

/** A computer opponent with its own personality. */
data class AiPersona(
    val id: String,
    val name: String,
    /** Avatar symbol shown in the UI. */
    val avatar: String,
    val tagline: L10n,
    /** Added to the expected value of doubting: > 0 doubts more often, < 0 trusts more. */
    val doubtBias: Double,
    /** Knowledge multiplier on the noise per category (< 1 = knows more, > 1 = knows less). */
    val strengths: Map<Category, Double> = emptyMap(),
    /** Extra random noise in decisions (gut feeling). */
    val whim: Double = 0.0,
    /** Multiplier on the think time. */
    val thinkFactor: Double = 1.0,
    val doubtLines: List<L10n>,
    val waveLines: List<L10n>,
    val placeLines: List<L10n> = emptyList(),
) {
    fun knowledgeFactor(c: Category) = strengths[c] ?: 1.0
}

object AiPersonas {
    private val strong = 0.55
    private val good = 0.75
    private val weak = 1.45

    val all = listOf(
        AiPersona(
            id = "professor", name = "Prof. Pixel", avatar = "🎓",
            tagline = L10n("Gründlich und belesen, zweifelt nur mit gutem Grund.", "Thorough and well-read, only doubts with good reason."),
            doubtBias = -0.2, thinkFactor = 1.3,
            strengths = mapOf(Category.SCIENCE to strong, Category.HISTORY to strong, Category.TECHNOLOGY to good, Category.SPORT to weak, Category.ENTERTAINMENT to weak),
            doubtLines = listOf(L10n("Statistisch betrachtet … nein.", "Statistically speaking … no."), L10n("Das widerspricht meinen Daten.", "That contradicts my data.")),
            waveLines = listOf(L10n("Wissenschaftlich plausibel.", "Scientifically plausible."), L10n("Ich stimme zu.", "I concur.")),
            placeLines = listOf(L10n("Lassen Sie mich rechnen …", "Let me calculate …")),
        ),
        AiPersona(
            id = "zora", name = "Zocker-Zora", avatar = "🎲",
            tagline = L10n("Die Draufgängerin: zweifelt gern und oft, liebt das Risiko.", "The daredevil: doubts often and loves risk."),
            doubtBias = 0.5, whim = 0.3, thinkFactor = 0.7,
            strengths = mapOf(Category.ENTERTAINMENT to good, Category.CURIOUS to good, Category.SCIENCE to weak),
            doubtLines = listOf(L10n("Ich hege Zweifel! Alles oder nichts!", "I have my doubts! All or nothing!"), L10n("Das kauf ich dir nicht ab!", "I'm not buying that!")),
            waveLines = listOf(L10n("Na gut, diesmal noch.", "Fine, just this once."), L10n("Läuft!", "Looks good!")),
            placeLines = listOf(L10n("Volles Risiko!", "All in!")),
        ),
        AiPersona(
            id = "vito", name = "Vorsichtiger Vito", avatar = "🐢",
            tagline = L10n("Der Vorsichtige: winkt meist durch, zweifelt selten.", "The cautious one: mostly waves through, rarely doubts."),
            doubtBias = -0.55, thinkFactor = 1.4,
            strengths = mapOf(Category.EVERYDAY to good, Category.FOOD to good),
            doubtLines = listOf(L10n("Äh … ich glaube, da stimmt was nicht.", "Uh … I think something's off."), L10n("Ausnahmsweise: Zweifel.", "Just this once: doubt.")),
            waveLines = listOf(L10n("Wird schon passen.", "That'll be fine."), L10n("Lieber kein Risiko.", "Better safe than sorry.")),
        ),
        AiPersona(
            id = "sina", name = "Sportskanone Sina", avatar = "🏅",
            tagline = L10n("Stark bei Sport, Rekorden und Essen – Technik ist nicht ihr Ding.", "Strong in sport, records and food – technology isn't her thing."),
            doubtBias = 0.15, thinkFactor = 0.8,
            strengths = mapOf(Category.SPORT to strong, Category.RECORDS to strong, Category.FOOD to good, Category.TECHNOLOGY to weak, Category.SCIENCE to 1.2),
            doubtLines = listOf(L10n("Foul! Das stimmt nicht!", "Foul! That's wrong!"), L10n("Rote Karte für diese Reihe!", "Red card for this row!")),
            waveLines = listOf(L10n("Sauberer Pass!", "Clean pass!"), L10n("Weiter geht's!", "Keep going!")),
        ),
        AiPersona(
            id = "theo", name = "Tüftler Theo", avatar = "🔧",
            tagline = L10n("Der Tüftler: zu Hause in Technik, Alltag und Wissenschaft.", "The tinkerer: at home in technology, everyday life and science."),
            doubtBias = 0.0, thinkFactor = 1.1,
            strengths = mapOf(Category.TECHNOLOGY to strong, Category.EVERYDAY to strong, Category.SCIENCE to good, Category.ANIMALS to 1.3, Category.SPORT to 1.3),
            doubtLines = listOf(L10n("Da ist ein Konstruktionsfehler drin.", "There's a design flaw in there."), L10n("Das muss ich nachmessen – Zweifel!", "I need to measure that – doubt!")),
            waveLines = listOf(L10n("Läuft wie geschmiert.", "Runs like clockwork."), L10n("Passt technisch.", "Technically fine.")),
        ),
        AiPersona(
            id = "lexi", name = "Naturfreundin Lexi", avatar = "🌿",
            tagline = L10n("Die Naturfreundin: kennt Tiere, Natur und Geografie.", "The nature lover: knows animals, nature and geography."),
            doubtBias = 0.05, thinkFactor = 1.0,
            strengths = mapOf(Category.ANIMALS to strong, Category.NATURE to strong, Category.GEOGRAPHY to good, Category.TECHNOLOGY to 1.3, Category.ENTERTAINMENT to 1.3),
            doubtLines = listOf(L10n("So steht das nicht im Naturführer.", "That's not what the field guide says."), L10n("Hier stimmt was nicht!", "Something's wrong here!")),
            waveLines = listOf(L10n("Klingt natürlich.", "Sounds natural."), L10n("Abgehakt.", "Checked.")),
        ),
        AiPersona(
            id = "bruno", name = "Bruno Bauchgefühl", avatar = "🍀",
            tagline = L10n("Entscheidet aus dem Bauch – manchmal genial, manchmal daneben.", "Goes with his gut – sometimes brilliant, sometimes way off."),
            doubtBias = 0.0, whim = 0.8, thinkFactor = 0.6,
            strengths = mapOf(Category.FOOD to strong, Category.EVERYDAY to good, Category.TECHNOLOGY to weak),
            doubtLines = listOf(L10n("Mein Bauch sagt: falsch!", "My gut says: wrong!"), L10n("Hmm … nö.", "Hmm … nope.")),
            waveLines = listOf(L10n("Fühlt sich richtig an.", "Feels right."), L10n("Passt schon.", "Good enough.")),
        ),
        AiPersona(
            id = "knut", name = "Kapitän Knut", avatar = "⚓",
            tagline = L10n("Alter Seebär, kennt Rekorde, Geschichte und Kuriositäten.", "Old sea dog who knows records, history and oddities."),
            doubtBias = 0.15, thinkFactor = 1.2,
            strengths = mapOf(Category.RECORDS to good, Category.CURIOUS to strong, Category.HISTORY to good, Category.ENTERTAINMENT to weak),
            doubtLines = listOf(L10n("Klar zur Wende – das ist falsch!", "Ready about – that's wrong!"), L10n("Seemannsgarn!", "Tall tale!")),
            waveLines = listOf(L10n("Aye, das stimmt.", "Aye, that's right."), L10n("Volle Fahrt voraus.", "Full steam ahead.")),
        ),
    )

    fun byId(id: String?) = all.firstOrNull { it.id == id } ?: all[0]
}

/**
 * Decision making for computer players. The AI does not "cheat": it estimates every value
 * with a personal, stable log-normal error that depends on level, persona and card difficulty.
 * It only uses the real solution when the rules show it to everybody (control window open).
 */
class AiBrain(private val engine: GameEngine) {

    data class Decision(val action: GameAction, val line: L10n? = null)

    companion object {
        /** Noise factors from the specification: estimates lie within ×/÷ factor (1 σ). */
        fun noiseFactor(level: AiLevel) = when (level) {
            AiLevel.EASY -> 3.0
            AiLevel.MEDIUM -> 1.8
            AiLevel.HARD -> 1.35
            AiLevel.EXPERT -> 1.15
        }

        /** Think time in ms for the current phase (decisions 0.8–2.5 s, physical steps shorter). */
        fun thinkMillis(state: GameState, player: Player, rnd: Random, reduceMotion: Boolean = false): Long {
            val persona = AiPersonas.byId(player.aiPersona)
            val decision = state.phase in setOf(Phase.DECIDE, Phase.FINAL_RESORT) ||
                (state.phase == Phase.PLACE && state.pendingItems.isNotEmpty())
            val base = if (decision) (800 + rnd.nextInt(1700)) * persona.thinkFactor
                       else when (state.phase) {
                           Phase.ROUND_END -> 3000.0
                           Phase.CORRECT_BLOCKS -> 900.0
                           else -> 550.0 + rnd.nextInt(300)
                       }
            val ms = base.toLong().coerceIn(300, 3500)
            return if (reduceMotion) ms / 2 else ms
        }
    }

    fun sigma(player: Player, q: Question): Double {
        val diff = when (q.difficulty) { 1 -> 0.8; 2 -> 1.0; else -> 1.25 }
        return ln(noiseFactor(player.aiLevel)) * diff * AiPersonas.byId(player.aiPersona).knowledgeFactor(q.category)
    }

    private fun seed(vararg parts: Any): Long = parts.joinToString("|").hashCode().toLong() * 31 + 17

    /** Value as this AI believes it to be (stable for player/card/item). */
    fun perceived(player: Player, q: Question, item: Int): Double {
        val g = Random(seed(player.id, q.id, q.items[item].name.en)).nextGaussian()
        val v = q.items[item].value
        val s = sigma(player, q)
        // Years and negative values: use an additive error relative to the spread of the card.
        return if (q.years || v <= 0) v + g * s * spread(q) * 0.35 else v * exp(s * g)
    }

    private fun spread(q: Question): Double {
        val vs = q.items.map { it.value }
        return (vs.max() - vs.min()).coerceAtLeast(1.0)
    }

    private fun believedBefore(player: Player, q: Question, a: Int, b: Int): Boolean {
        val va = perceived(player, q, a)
        val vb = perceived(player, q, b)
        return if (q.order == SortOrder.ASC) va < vb else va > vb
    }

    /** Best position for [item] in [arrangement] according to this AI's beliefs. */
    fun bestPosition(player: Player, q: Question, arrangement: List<Int>, item: Int, rnd: Random): Int {
        val others = arrangement - item
        val costs = (0..others.size).map { pos ->
            var c = 0
            others.forEachIndexed { i, o ->
                if (i < pos && believedBefore(player, q, item, o)) c++
                if (i >= pos && believedBefore(player, q, o, item)) c++
            }
            c
        }
        val min = costs.min()
        val best = costs.indices.filter { costs[it] == min }
        return best[rnd.nextInt(best.size)]
    }

    /** Probability (from this AI's point of view) that [arrangement] is correct. */
    fun probabilityCorrect(player: Player, q: Question, arrangement: List<Int>, samples: Int = 200): Double {
        if (arrangement.size < 2) return 1.0
        val rnd = Random(seed(player.id, q.id, arrangement.toString()))
        val s = sigma(player, q)
        val sp = spread(q)
        val base = arrangement.map { perceived(player, q, it) }
        val additive = q.years || q.items.any { it.value <= 0 }
        var ok = 0
        repeat(samples) {
            val v = base.map { if (additive) it + rnd.nextGaussian() * s * sp * 0.35 else it * exp(s * rnd.nextGaussian()) }
            val sorted = if (q.order == SortOrder.ASC) v.zipWithNext().all { (a, b) -> a <= b } else v.zipWithNext().all { (a, b) -> a >= b }
            if (sorted) ok++
        }
        return ok.toDouble() / samples
    }

    fun shouldDoubt(state: GameState, player: Player, q: Question, rnd: Random): Boolean {
        val persona = AiPersonas.byId(player.aiPersona)
        val rules = state.config.rules
        val pCorrect = probabilityCorrect(player, q, state.arrangement)
        val pWrong = 1 - pCorrect
        val opp = 1.0 / (state.players.size - 1).coerceAtLeast(1)
        val final = state.revealed == Question.CARD_SIZE
        val evDoubt = pWrong * (rules.pointsCorrectDoubt + if (final) 0.4 * rules.pointsFinalResort else 0.0) +
            pCorrect * (rules.pointsWrongDoubt - opp * rules.pointsDoubtedButCorrect)
        // Waving means taking over responsibility for possible errors (risk of being doubted later).
        val evWave = -opp * rules.pointsWave - if (final) 0.0 else pWrong * 1.6
        var bias = persona.doubtBias
        var noise = rnd.nextGaussian() * persona.whim
        when (player.aiLevel) {
            // Beginners rarely doubt, and if they do, often without reason.
            AiLevel.EASY -> { bias -= 0.35; noise += rnd.nextGaussian() * 0.7 }
            AiLevel.MEDIUM -> noise += rnd.nextGaussian() * 0.25
            AiLevel.HARD -> Unit
            // Experts adapt their risk to the score: behind → more risk, ahead → safer.
            AiLevel.EXPERT -> {
                val mine = state.scores[player.id] ?: 0
                val best = state.players.filter { it.id != player.id }.maxOfOrNull { state.scores[it.id] ?: 0 } ?: 0
                val roundsLeft = (state.totalRounds - state.round).coerceAtLeast(1)
                bias += ((best - mine).coerceIn(-6, 6) * 0.04) / roundsLeft.coerceAtMost(3)
            }
        }
        return evDoubt + bias + noise > evWave
    }

    /** Next single step for the AI player whose turn it is. */
    fun next(state: GameState, rnd: Random = Random()): Decision {
        val player = state.currentPlayer
        val me = player.id
        val q = engine.question(state)
        val persona = AiPersonas.byId(player.aiPersona)
        return when (state.phase) {
            Phase.DRAW_CARD -> Decision(GameAction.DrawCard(me))
            Phase.FLIP_TO_BACK, Phase.FLIP_TO_FRONT -> Decision(GameAction.FlipHolder(me))
            Phase.INSERT_CARD -> Decision(GameAction.InsertCard(me))
            Phase.CLOSE_WINDOW, Phase.CLOSE_AFTER_WRONG_DOUBT -> Decision(GameAction.CloseWindow(me))
            Phase.REVEAL_FIRST, Phase.ADVANCE -> Decision(GameAction.AdvanceCard(me))
            Phase.PLACE -> {
                val item = state.pendingItems.firstOrNull()
                if (item == null) Decision(GameAction.ConfirmPlacement(me))
                else Decision(
                    GameAction.PlaceBlock(me, item, bestPosition(player, q!!, state.arrangement, item, rnd)),
                    if (persona.placeLines.isNotEmpty() && rnd.nextInt(5) == 0) persona.placeLines[rnd.nextInt(persona.placeLines.size)] else null,
                )
            }
            Phase.DECIDE -> if (shouldDoubt(state, player, q!!, rnd))
                Decision(GameAction.Doubt(me), persona.doubtLines[rnd.nextInt(persona.doubtLines.size)])
            else Decision(GameAction.AdvanceCard(me), persona.waveLines[rnd.nextInt(persona.waveLines.size)])
            Phase.CORRECT_BLOCKS -> {
                // The window is open: everyone sees the solution.
                stepTowards(me, state.arrangement, q!!.correctOrder(state.arrangement)) ?: Decision(GameAction.CloseWindow(me))
            }
            Phase.FINAL_RESORT -> {
                val target = state.arrangement.sortedWith { a, b ->
                    val va = perceived(player, q!!, a)
                    val vb = perceived(player, q, b)
                    if (q.order == SortOrder.ASC) va.compareTo(vb) else vb.compareTo(va)
                }
                stepTowards(me, state.arrangement, target) ?: Decision(GameAction.RevealFinal(me))
            }
            Phase.ROUND_END -> Decision(GameAction.PullCard(me))
            Phase.GAME_OVER -> throw IllegalStateException("game over")
        }
    }

    /** Moves the first misplaced block to its target position (one visible move per step). */
    private fun stepTowards(me: String, current: List<Int>, target: List<Int>): Decision? {
        for (i in target.indices) if (current[i] != target[i]) return Decision(GameAction.PlaceBlock(me, target[i], i))
        return null
    }
}
