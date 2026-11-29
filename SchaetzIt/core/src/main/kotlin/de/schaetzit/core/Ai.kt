package de.schaetzit.core

import java.util.Random
import kotlin.math.exp

/** A computer opponent with its own personality. */
data class AiPersona(
    val id: String,
    val name: String,
    val tagline: L10n,
    /** Added to the expected value of doubting: > 0 doubts more often, < 0 trusts more. */
    val doubtBias: Double,
    /** Knowledge multiplier per category (< 1 = knows more). */
    val strengths: Map<Category, Double> = emptyMap(),
    /** Extra random noise in decisions (gut feeling). */
    val whim: Double = 0.0,
    val doubtLines: List<L10n>,
    val waveLines: List<L10n>,
) {
    fun knowledgeFactor(c: Category) = strengths[c] ?: 1.0
}

object AiPersonas {
    val all = listOf(
        AiPersona(
            id = "professor", name = "Prof. Pixel",
            tagline = L10n("Vorsichtig, belesen, zweifelt nur mit gutem Grund.", "Careful and well-read, only doubts with good reason."),
            doubtBias = -0.25,
            strengths = mapOf(Category.SCIENCE to 0.6, Category.TECHNOLOGY to 0.7, Category.HISTORY to 0.8, Category.SPORT to 1.4, Category.ENTERTAINMENT to 1.3),
            doubtLines = listOf(L10n("Statistisch betrachtet ... nein.", "Statistically speaking ... no."), L10n("Das widerspricht meinen Daten.", "That contradicts my data.")),
            waveLines = listOf(L10n("Wissenschaftlich plausibel.", "Scientifically plausible."), L10n("Ich stimme zu.", "I concur.")),
        ),
        AiPersona(
            id = "zora", name = "Zocker-Zora",
            tagline = L10n("Liebt das Risiko und zweifelt gern.", "Loves risk and likes to doubt."),
            doubtBias = 0.45, whim = 0.25,
            strengths = mapOf(Category.SPORT to 0.7, Category.ENTERTAINMENT to 0.7, Category.SCIENCE to 1.3),
            doubtLines = listOf(L10n("Ich hege Zweifel! Alles oder nichts!", "I have my doubts! All or nothing!"), L10n("Das kauf ich dir nicht ab!", "I'm not buying that!")),
            waveLines = listOf(L10n("Na gut, diesmal noch.", "Fine, just this once."), L10n("Läuft!", "Looks good!")),
        ),
        AiPersona(
            id = "bruno", name = "Bruno Bauchgefühl",
            tagline = L10n("Entscheidet aus dem Bauch – manchmal genial, manchmal daneben.", "Goes with his gut – sometimes brilliant, sometimes way off."),
            doubtBias = 0.0, whim = 0.8,
            strengths = mapOf(Category.FOOD to 0.6, Category.EVERYDAY to 0.7, Category.TECHNOLOGY to 1.4),
            doubtLines = listOf(L10n("Mein Bauch sagt: falsch!", "My gut says: wrong!"), L10n("Hmm ... nö.", "Hmm ... nope.")),
            waveLines = listOf(L10n("Fühlt sich richtig an.", "Feels right."), L10n("Passt schon.", "Good enough.")),
        ),
        AiPersona(
            id = "lexi", name = "Lexi Lexikon",
            tagline = L10n("Weltenbummlerin mit Atlas im Kopf.", "Globetrotter with an atlas in her head."),
            doubtBias = 0.05,
            strengths = mapOf(Category.GEOGRAPHY to 0.5, Category.NATURE to 0.6, Category.ANIMALS to 0.7, Category.SPORT to 1.3),
            doubtLines = listOf(L10n("Da muss ich nachschlagen – Zweifel!", "Let me look that up – doubt!"), L10n("So steht das nicht im Atlas.", "That's not what the atlas says.")),
            waveLines = listOf(L10n("Klingt korrekt.", "Sounds correct."), L10n("Abgehakt.", "Checked.")),
        ),
        AiPersona(
            id = "knut", name = "Kapitän Knut",
            tagline = L10n("Alter Seebär, kennt Rekorde und Kuriositäten.", "Old sea dog who knows records and oddities."),
            doubtBias = 0.15,
            strengths = mapOf(Category.RECORDS to 0.6, Category.CURIOUS to 0.6, Category.HISTORY to 0.7, Category.ENTERTAINMENT to 1.3),
            doubtLines = listOf(L10n("Klar zur Wende – das ist falsch!", "Ready about – that's wrong!"), L10n("Seemannsgarn!", "Tall tale!")),
            waveLines = listOf(L10n("Aye, das stimmt.", "Aye, that's right."), L10n("Volle Fahrt voraus.", "Full steam ahead.")),
        ),
    )

    fun byId(id: String?) = all.firstOrNull { it.id == id } ?: all[0]
}

/**
 * Decision making for computer players. The AI does not "cheat": it estimates every value
 * with a personal, stable error that depends on level, persona and card difficulty.
 * It only uses the real solution when the rules show it to everybody (control window open).
 */
class AiBrain(private val engine: GameEngine) {

    data class Decision(val action: GameAction, val line: L10n? = null)

    fun sigma(player: Player, q: Question): Double {
        val base = when (player.aiLevel) {
            AiLevel.EASY -> 0.85
            AiLevel.MEDIUM -> 0.45
            AiLevel.HARD -> 0.22
            AiLevel.EXPERT -> 0.10
        }
        val diff = when (q.difficulty) { 1 -> 0.8; 2 -> 1.0; else -> 1.25 }
        return base * diff * AiPersonas.byId(player.aiPersona).knowledgeFactor(q.category)
    }

    private fun seed(vararg parts: Any): Long = parts.joinToString("|").hashCode().toLong() * 31 + 17

    /** Value as this AI believes it to be (stable for player/card/item). */
    fun perceived(player: Player, q: Question, item: Int): Double {
        val g = Random(seed(player.id, q.id, item)).nextGaussian()
        return q.items[item].value * exp(sigma(player, q) * g) +
            // Small additive term so that zero/negative values are also perturbed.
            sigma(player, q) * g * 0.01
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
        var pos = best[rnd.nextInt(best.size)]
        // Beginners sometimes misplace a block by one slot.
        if (player.aiLevel == AiLevel.EASY && rnd.nextDouble() < 0.15) {
            pos = (pos + if (rnd.nextBoolean()) 1 else -1).coerceIn(0, others.size)
        }
        return pos
    }

    /** Probability (from this AI's point of view) that [arrangement] is correct. */
    fun probabilityCorrect(player: Player, q: Question, arrangement: List<Int>, samples: Int = 300): Double {
        val rnd = Random(seed(player.id, q.id, arrangement.toString()))
        val s = sigma(player, q)
        val base = arrangement.associateWith { perceived(player, q, it) }
        var ok = 0
        repeat(samples) {
            // Sample "true" values around the own belief.
            val v = arrangement.map { base.getValue(it) * exp(s * rnd.nextGaussian()) }
            val sorted = if (q.order == SortOrder.ASC) v.zipWithNext().all { (a, b) -> a <= b }
                         else v.zipWithNext().all { (a, b) -> a >= b }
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
        // Expected own gain minus a share of the opponents' gain.
        val evDoubt = pWrong * (rules.pointsCorrectDoubt + if (final) 0.4 * rules.pointsFinalResort else 0.0) +
            pCorrect * (rules.pointsWrongDoubt - opp * rules.pointsDoubtedButCorrect)
        // Waving means taking over responsibility for possible errors (risk of being doubted later).
        val evWave = -opp * rules.pointsWave - if (final) 0.0 else pWrong * 1.6
        val noise = (rnd.nextGaussian() * persona.whim) + if (player.aiLevel == AiLevel.EASY) rnd.nextGaussian() * 0.5 else 0.0
        return evDoubt + persona.doubtBias + noise > evWave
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
                else Decision(GameAction.PlaceBlock(me, item, bestPosition(player, q!!, state.arrangement, item, rnd)))
            }
            Phase.DECIDE -> if (shouldDoubt(state, player, q!!, rnd))
                Decision(GameAction.Doubt(me), persona.doubtLines[rnd.nextInt(persona.doubtLines.size)])
            else Decision(GameAction.AdvanceCard(me), persona.waveLines[rnd.nextInt(persona.waveLines.size)])
            Phase.CORRECT_BLOCKS -> {
                // The window is open: everyone sees the solution.
                val target = q!!.correctOrder(state.arrangement)
                stepTowards(me, state.arrangement, target) ?: Decision(GameAction.CloseWindow(me))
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
        for (i in target.indices) {
            if (current[i] != target[i]) return Decision(GameAction.PlaceBlock(me, target[i], i))
        }
        return null
    }
}
