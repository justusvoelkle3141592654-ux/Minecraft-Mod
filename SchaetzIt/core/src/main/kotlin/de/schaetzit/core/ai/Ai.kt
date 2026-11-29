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

/** Basic temperament of a computer player (spec V3, part 4). */
enum class AiTrait {
    /** Rarely doubts, avoids losses, plays safe when ahead. */
    CAUTIOUS,
    /** Doubts readily, keeps taking risks even when ahead. */
    RISKY,
    /** Trusts its own estimates strongly (sharp, decisive judgements). */
    CONFIDENT,
    /** Watches score, rounds left and the other players' track record. */
    STRATEGIC,
    /** Gut decisions with a lot of randomness. */
    UNPREDICTABLE,
    /** No special tendency. */
    BALANCED,
}

/** A computer opponent with its own personality. */
data class AiPersona(
    val id: String,
    val name: String,
    /** Avatar symbol shown in the UI. */
    val avatar: String,
    val tagline: L10n,
    val trait: AiTrait = AiTrait.BALANCED,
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
            id = "professor", name = "Prof. Pixel", avatar = "🎓", trait = AiTrait.STRATEGIC,
            tagline = L10n("Gründlich und belesen, zweifelt nur mit gutem Grund.", "Thorough and well-read, only doubts with good reason."),
            doubtBias = -0.2, thinkFactor = 1.3,
            strengths = mapOf(Category.SCIENCE to strong, Category.HISTORY to strong, Category.TECHNOLOGY to good, Category.SPACE to good, Category.SPORT to weak, Category.ENTERTAINMENT to weak),
            doubtLines = listOf(L10n("Statistisch betrachtet … nein.", "Statistically speaking … no."), L10n("Das widerspricht meinen Daten.", "That contradicts my data.")),
            waveLines = listOf(L10n("Wissenschaftlich plausibel.", "Scientifically plausible."), L10n("Ich stimme zu.", "I concur.")),
            placeLines = listOf(L10n("Lassen Sie mich rechnen …", "Let me calculate …"), L10n("Interessante Frage.", "Interesting question.")),
        ),
        AiPersona(
            id = "zora", name = "Zocker-Zora", avatar = "🎲", trait = AiTrait.RISKY,
            tagline = L10n("Die Draufgängerin: zweifelt gern und oft, liebt das Risiko.", "The daredevil: doubts often and loves risk."),
            doubtBias = 0.5, whim = 0.3, thinkFactor = 0.7,
            strengths = mapOf(Category.ENTERTAINMENT to good, Category.CURIOUS to good, Category.SCIENCE to weak),
            doubtLines = listOf(L10n("Ich hege Zweifel! Alles oder nichts!", "I have my doubts! All or nothing!"), L10n("Das kauf ich dir nicht ab!", "I'm not buying that!")),
            waveLines = listOf(L10n("Na gut, diesmal noch.", "Fine, just this once."), L10n("Läuft!", "Looks good!")),
            placeLines = listOf(L10n("Volles Risiko!", "All in!"), L10n("Mutig gesetzt!", "Bold move!")),
        ),
        AiPersona(
            id = "vito", name = "Vorsichtiger Vito", avatar = "🐢", trait = AiTrait.CAUTIOUS,
            tagline = L10n("Der Vorsichtige: winkt meist durch, zweifelt selten.", "The cautious one: mostly waves through, rarely doubts."),
            doubtBias = -0.55, thinkFactor = 1.4,
            strengths = mapOf(Category.EVERYDAY to good, Category.FOOD to good, Category.BODY to good),
            doubtLines = listOf(L10n("Äh … ich glaube, da stimmt was nicht.", "Uh … I think something's off."), L10n("Ausnahmsweise: Zweifel.", "Just this once: doubt.")),
            waveLines = listOf(L10n("Wird schon passen.", "That'll be fine."), L10n("Lieber kein Risiko.", "Better safe than sorry.")),
            placeLines = listOf(L10n("Ganz vorsichtig …", "Very carefully …")),
        ),
        AiPersona(
            id = "sina", name = "Sportskanone Sina", avatar = "🏅", trait = AiTrait.CONFIDENT,
            tagline = L10n("Selbstbewusst bei Sport, Rekorden und Essen – Technik ist nicht ihr Ding.", "Confident in sport, records and food – technology isn't her thing."),
            doubtBias = 0.15, thinkFactor = 0.8,
            strengths = mapOf(Category.SPORT to strong, Category.RECORDS to strong, Category.FOOD to good, Category.BODY to good, Category.TECHNOLOGY to weak, Category.SCIENCE to 1.2),
            doubtLines = listOf(L10n("Foul! Das stimmt nicht!", "Foul! That's wrong!"), L10n("Rote Karte für diese Reihe!", "Red card for this row!")),
            waveLines = listOf(L10n("Sauberer Pass!", "Clean pass!"), L10n("Weiter geht's!", "Keep going!")),
            placeLines = listOf(L10n("Easy!", "Easy!")),
        ),
        AiPersona(
            id = "theo", name = "Tüftler Theo", avatar = "🔧", trait = AiTrait.BALANCED,
            tagline = L10n("Der Tüftler: zu Hause in Technik, Fahrzeugen und Wissenschaft.", "The tinkerer: at home in technology, vehicles and science."),
            doubtBias = 0.0, thinkFactor = 1.1,
            strengths = mapOf(Category.TECHNOLOGY to strong, Category.VEHICLES to strong, Category.EVERYDAY to good, Category.SCIENCE to good, Category.BUILDINGS to good, Category.ANIMALS to 1.3, Category.SPORT to 1.3),
            doubtLines = listOf(L10n("Da ist ein Konstruktionsfehler drin.", "There's a design flaw in there."), L10n("Das muss ich nachmessen – Zweifel!", "I need to measure that – doubt!")),
            waveLines = listOf(L10n("Läuft wie geschmiert.", "Runs like clockwork."), L10n("Passt technisch.", "Technically fine.")),
        ),
        AiPersona(
            id = "lexi", name = "Naturfreundin Lexi", avatar = "🌿", trait = AiTrait.BALANCED,
            tagline = L10n("Die Naturfreundin: kennt Tiere, Natur und Geografie.", "The nature lover: knows animals, nature and geography."),
            doubtBias = 0.05, thinkFactor = 1.0,
            strengths = mapOf(Category.ANIMALS to strong, Category.NATURE to strong, Category.GEOGRAPHY to good, Category.BODY to good, Category.TECHNOLOGY to 1.3, Category.ENTERTAINMENT to 1.3),
            doubtLines = listOf(L10n("So steht das nicht im Naturführer.", "That's not what the field guide says."), L10n("Hier stimmt was nicht!", "Something's wrong here!")),
            waveLines = listOf(L10n("Klingt natürlich.", "Sounds natural."), L10n("Abgehakt.", "Checked.")),
        ),
        AiPersona(
            id = "bruno", name = "Bruno Bauchgefühl", avatar = "🍀", trait = AiTrait.UNPREDICTABLE,
            tagline = L10n("Entscheidet aus dem Bauch – manchmal genial, manchmal daneben.", "Goes with his gut – sometimes brilliant, sometimes way off."),
            doubtBias = 0.0, whim = 0.8, thinkFactor = 0.6,
            strengths = mapOf(Category.FOOD to strong, Category.EVERYDAY to good, Category.TECHNOLOGY to weak),
            doubtLines = listOf(L10n("Mein Bauch sagt: falsch!", "My gut says: wrong!"), L10n("Hmm … nö.", "Hmm … nope.")),
            waveLines = listOf(L10n("Fühlt sich richtig an.", "Feels right."), L10n("Passt schon.", "Good enough.")),
        ),
        AiPersona(
            id = "knut", name = "Kapitän Knut", avatar = "⚓", trait = AiTrait.CONFIDENT,
            tagline = L10n("Alter Seebär, kennt Rekorde, Geschichte, Bauwerke und Kuriositäten.", "Old sea dog who knows records, history, buildings and oddities."),
            doubtBias = 0.15, thinkFactor = 1.2,
            strengths = mapOf(Category.RECORDS to good, Category.CURIOUS to strong, Category.HISTORY to good, Category.BUILDINGS to good, Category.ENTERTAINMENT to weak),
            doubtLines = listOf(L10n("Klar zur Wende – das ist falsch!", "Ready about – that's wrong!"), L10n("Seemannsgarn!", "Tall tale!")),
            waveLines = listOf(L10n("Aye, das stimmt.", "Aye, that's right."), L10n("Volle Fahrt voraus.", "Full steam ahead.")),
        ),
        AiPersona(
            id = "stella", name = "Strategin Stella", avatar = "♟️", trait = AiTrait.STRATEGIC,
            tagline = L10n("Merkt sich jeden Zug und rechnet Punkte und Risiken durch.", "Remembers every move and weighs points and risks."),
            doubtBias = 0.0, thinkFactor = 1.25,
            strengths = mapOf(Category.GEOGRAPHY to strong, Category.SPACE to good, Category.HISTORY to good, Category.FOOD to 1.25),
            doubtLines = listOf(L10n("Die Wahrscheinlichkeit spricht gegen euch.", "The odds are against you."), L10n("Kalkuliertes Risiko: Zweifel.", "Calculated risk: doubt.")),
            waveLines = listOf(L10n("Lohnt sich nicht anzuzweifeln.", "Not worth doubting."), L10n("Durchgewunken – vorerst.", "Waved through – for now.")),
            placeLines = listOf(L10n("Genau überlegt.", "Carefully considered.")),
        ),
        AiPersona(
            id = "selma", name = "Selbstbewusste Selma", avatar = "😎", trait = AiTrait.CONFIDENT,
            tagline = L10n("Ist sich ihrer Sache sicher – meistens zu Recht.", "Sure of herself – usually rightly so."),
            doubtBias = 0.2, thinkFactor = 0.75,
            strengths = mapOf(Category.ENTERTAINMENT to strong, Category.VEHICLES to good, Category.SPORT to good, Category.NATURE to 1.25),
            doubtLines = listOf(L10n("Das weiß ich genau: falsch!", "I know that for sure: wrong!"), L10n("Nicht mit mir!", "Not with me!")),
            waveLines = listOf(L10n("Sieht gut aus, Kompliment.", "Looks good, compliments."), L10n("Korrekt.", "Correct.")),
            placeLines = listOf(L10n("Ganz klar hier.", "Clearly here.")),
        ),
        AiPersona(
            id = "charly", name = "Chaos-Charly", avatar = "🌀", trait = AiTrait.UNPREDICTABLE,
            tagline = L10n("Völlig unberechenbar – niemand weiß, was als Nächstes kommt.", "Completely unpredictable – nobody knows what comes next."),
            doubtBias = 0.1, whim = 1.0, thinkFactor = 0.9,
            strengths = mapOf(Category.CURIOUS to strong, Category.SPACE to good, Category.EVERYDAY to 1.2),
            doubtLines = listOf(L10n("Zweifel! Einfach so!", "Doubt! Just because!"), L10n("Überraschung!", "Surprise!")),
            waveLines = listOf(L10n("Ach, egal – weiter!", "Oh whatever – go on!"), L10n("Kann man so lassen.", "Can stay like that.")),
            placeLines = listOf(L10n("Mal sehen, was passiert …", "Let's see what happens …")),
        ),
    )

    fun byId(id: String?) = all.firstOrNull { it.id == id } ?: all[0]
}

/**
 * Decision making for computer players. The AI never cheats: it estimates every value with a
 * personal, stable log-normal error (level, persona, card difficulty) and only uses information
 * the rules make public: the order shown through the open control window after a doubt
 * ([GameState.knownOrder]), the doubt history ([GameState.doubtLog]) and the scores.
 *
 * Version 3 additions (switch off with [v2Behaviour] to compare in the simulation):
 * - memory: publicly revealed orders are treated as certain,
 * - opponent model: players whose rows were often wrong are doubted more readily, players who
 *   doubt a lot without reason make waving through less risky,
 * - score strategy: behind → more risk, ahead late in the game → safer,
 * - personality traits change probability judgement, risk and randomness.
 */
class AiBrain(private val engine: GameEngine, private val v2Behaviour: Boolean = false) {

    data class Decision(val action: GameAction, val line: L10n? = null)

    companion object {
        /** Noise factors from the specification: estimates lie within ×/÷ factor (1 σ). */
        fun noiseFactor(level: AiLevel) = when (level) {
            AiLevel.EASY -> 3.0
            AiLevel.MEDIUM -> 1.8
            AiLevel.HARD -> 1.35
            AiLevel.EXPERT -> 1.15
        }

        /** How strongly the level uses memory and the opponent model (0 = not at all). */
        fun insight(level: AiLevel) = when (level) {
            AiLevel.EASY -> 0.0
            AiLevel.MEDIUM -> 0.35
            AiLevel.HARD -> 0.7
            AiLevel.EXPERT -> 1.0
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

    /** Uses the public order if both items were shown in the open window (memory, V3). */
    private fun knownBefore(state: GameState?, player: Player, q: Question, a: Int, b: Int): Boolean? {
        if (v2Behaviour || state == null || insight(player.aiLevel) == 0.0) return null
        val ia = state.knownOrder.indexOf(a)
        val ib = state.knownOrder.indexOf(b)
        return if (ia >= 0 && ib >= 0) ia < ib else null
    }

    private fun believedBefore(player: Player, q: Question, a: Int, b: Int, state: GameState? = null): Boolean {
        knownBefore(state, player, q, a, b)?.let { return it }
        val va = perceived(player, q, a)
        val vb = perceived(player, q, b)
        return if (q.order == SortOrder.ASC) va < vb else va > vb
    }

    /** Best position for [item] in [arrangement] according to this AI's beliefs. */
    fun bestPosition(player: Player, q: Question, arrangement: List<Int>, item: Int, rnd: Random, state: GameState? = null): Int {
        val others = arrangement - item
        val costs = (0..others.size).map { pos ->
            var c = 0
            others.forEachIndexed { i, o ->
                if (i < pos && believedBefore(player, q, item, o, state)) c++
                if (i >= pos && believedBefore(player, q, o, item, state)) c++
            }
            c
        }
        val min = costs.min()
        val best = costs.indices.filter { costs[it] == min }
        var pos = best[rnd.nextInt(best.size)]
        // Unpredictable personalities sometimes take a neighbouring slot on purpose.
        val persona = AiPersonas.byId(player.aiPersona)
        if (!v2Behaviour && persona.trait == AiTrait.UNPREDICTABLE && rnd.nextDouble() < 0.12 * persona.whim) {
            pos = (pos + if (rnd.nextBoolean()) 1 else -1).coerceIn(0, others.size)
        }
        return pos
    }

    /** Probability (from this AI's point of view) that [arrangement] is correct. */
    fun probabilityCorrect(player: Player, q: Question, arrangement: List<Int>, samples: Int = 200, state: GameState? = null): Double {
        if (arrangement.size < 2) return 1.0
        val persona = AiPersonas.byId(player.aiPersona)
        val rnd = Random(seed(player.id, q.id, arrangement.toString()))
        // Self-assessment: beginners overrate their (inaccurate) estimates, confident players judge
        // more sharply. Both use a smaller spread in their own simulation than their real error.
        var confidence = if (v2Behaviour) 1.0 else when (player.aiLevel) {
            AiLevel.EASY -> 0.45
            AiLevel.MEDIUM -> 0.75
            else -> 1.0
        }
        if (!v2Behaviour && persona.trait == AiTrait.CONFIDENT) confidence *= 0.7
        val s = sigma(player, q) * confidence
        val sp = spread(q)
        val base = arrangement.map { perceived(player, q, it) }
        val additive = q.years || q.items.any { it.value <= 0 }
        val known = (0 until arrangement.size - 1).map { i -> knownBefore(state, player, q, arrangement[i], arrangement[i + 1]) }
        val n = if (!v2Behaviour && player.aiLevel == AiLevel.EXPERT) samples * 2 else samples
        var ok = 0
        repeat(n) {
            val v = base.map { if (additive) it + rnd.nextGaussian() * s * sp * 0.35 else it * exp(s * rnd.nextGaussian()) }
            var sorted = true
            for (i in 0 until v.size - 1) {
                val k = known[i]
                val pairOk = k ?: if (q.order == SortOrder.ASC) v[i] <= v[i + 1] else v[i] >= v[i + 1]
                if (!pairOk) { sorted = false; break }
            }
            if (sorted) ok++
        }
        return ok.toDouble() / n
    }

    /**
     * Track record of a player from the public doubt history: share of their rows that turned out
     * to be correct when doubted (Laplace-smoothed). 0.5 = no information.
     */
    fun rowReliability(state: GameState, playerId: String): Double {
        val doubted = state.doubtLog.filter { it.doubtedId == playerId }
        return (doubted.count { it.orderWasCorrect } + 1.0) / (doubted.size + 2.0)
    }

    /** How often a player doubts without reason (Laplace-smoothed share of unjustified doubts). */
    fun recklessness(state: GameState, playerId: String): Double {
        val made = state.doubtLog.filter { it.doubterId == playerId }
        return (made.count { it.orderWasCorrect } + 1.0) / (made.size + 2.0)
    }

    private fun logit(p: Double) = ln(p.coerceIn(0.01, 0.99) / (1 - p.coerceIn(0.01, 0.99)))
    private fun sigmoid(x: Double) = 1.0 / (1.0 + exp(-x))

    /** Probability that the current row is wrong, combining own estimate and opponent model. */
    fun probabilityWrong(state: GameState, player: Player, q: Question): Double {
        val pOwn = 1 - probabilityCorrect(player, q, state.arrangement, state = state)
        if (v2Behaviour) return pOwn
        val persona = AiPersonas.byId(player.aiPersona)
        var k = insight(player.aiLevel) * if (persona.trait == AiTrait.STRATEGIC) 1.3 else 1.0
        if (persona.trait == AiTrait.CONFIDENT) k *= 0.6 // relies on own knowledge
        val prevId = state.lastPlacer?.let { state.players[it].id } ?: return pOwn
        val reliability = rowReliability(state, prevId)
        // rows of an unreliable player are more likely wrong, and vice versa (0.5 = neutral)
        return sigmoid(logit(pOwn) + k * 1.2 * logit(1 - reliability) - k * 1.2 * logit(0.5))
    }

    fun shouldDoubt(state: GameState, player: Player, q: Question, rnd: Random): Boolean {
        val persona = AiPersonas.byId(player.aiPersona)
        val rules = state.config.rules
        val pWrong = probabilityWrong(state, player, q)
        val pCorrect = 1 - pWrong
        val opp = 1.0 / (state.players.size - 1).coerceAtLeast(1)
        val final = state.revealed == Question.CARD_SIZE
        val evDoubt = pWrong * (rules.pointsCorrectDoubt + if (final) 0.4 * rules.pointsFinalResort else 0.0) +
            pCorrect * (rules.pointsWrongDoubt - opp * rules.pointsDoubtedButCorrect)
        // Waving means taking over responsibility for possible errors (risk of being doubted later).
        var takeoverRisk = if (final) 0.0 else pWrong * 1.6
        if (!v2Behaviour && !final && insight(player.aiLevel) > 0) {
            // If the next player doubts recklessly, taking over a row is less dangerous (they often doubt wrongly).
            val next = state.players[(state.current + 1) % state.players.size]
            val reckless = recklessness(state, next.id)
            takeoverRisk *= (1.25 - 0.5 * reckless * insight(player.aiLevel)).coerceIn(0.7, 1.3)
        }
        val evWave = -opp * rules.pointsWave - takeoverRisk
        var bias = persona.doubtBias
        var noise = rnd.nextGaussian() * persona.whim
        when (player.aiLevel) {
            // Beginners: strong reluctance in V3, but their noisy estimates still make them doubt often and mostly wrongly.
            AiLevel.EASY -> { bias -= if (v2Behaviour) 0.35 else 0.9; noise += rnd.nextGaussian() * 0.7 }
            AiLevel.MEDIUM -> { if (!v2Behaviour) bias -= 0.2; noise += rnd.nextGaussian() * 0.25 }
            AiLevel.HARD -> noise += rnd.nextGaussian() * 0.08
            AiLevel.EXPERT -> Unit
        }
        bias += scoreStrategy(state, player, persona)
        if (!v2Behaviour) {
            when (persona.trait) {
                AiTrait.CAUTIOUS -> if (pWrong < 0.75) bias -= 0.15
                AiTrait.RISKY -> bias += 0.1
                AiTrait.UNPREDICTABLE -> noise += rnd.nextGaussian() * 0.3
                else -> Unit
            }
        }
        return evDoubt + bias + noise > evWave
    }

    /** Behind → more risk, ahead late in the game → safer (HARD/EXPERT, and STRATEGIC from MEDIUM on). */
    private fun scoreStrategy(state: GameState, player: Player, persona: AiPersona): Double {
        val strategic = player.aiLevel == AiLevel.EXPERT || (!v2Behaviour && (player.aiLevel == AiLevel.HARD ||
            (persona.trait == AiTrait.STRATEGIC && player.aiLevel != AiLevel.EASY)))
        if (!strategic) return 0.0
        val mine = state.scores[player.id] ?: 0
        val best = state.players.filter { it.id != player.id }.maxOfOrNull { state.scores[it.id] ?: 0 } ?: 0
        val roundsLeft = (state.totalRounds - state.round).coerceAtLeast(1)
        var b = ((best - mine).coerceIn(-6, 6) * 0.04) / roundsLeft.coerceAtMost(3)
        if (!v2Behaviour) {
            if (persona.trait == AiTrait.RISKY && b < 0) b = 0.0          // never plays it safe
            if (persona.trait == AiTrait.CAUTIOUS && b > 0) b *= 0.5      // takes only half the extra risk
            // last round and clearly behind: everything on one card
            if (roundsLeft == 1 && best - mine >= 3) b += 0.25
        }
        return b
    }

    /** Next single step for the AI player whose turn it is. */
    fun next(state: GameState, rnd: Random = Random()): Decision {
        val player = state.currentPlayer
        val me = player.id
        val q = engine.question(state)
        val persona = AiPersonas.byId(player.aiPersona)
        val talk = if (v2Behaviour) 5 else 3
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
                    GameAction.PlaceBlock(me, item, bestPosition(player, q!!, state.arrangement, item, rnd, state)),
                    if (persona.placeLines.isNotEmpty() && rnd.nextInt(talk) == 0) persona.placeLines[rnd.nextInt(persona.placeLines.size)] else null,
                )
            }
            Phase.DECIDE -> if (shouldDoubt(state, player, q!!, rnd))
                Decision(GameAction.Doubt(me), persona.doubtLines[rnd.nextInt(persona.doubtLines.size)])
            else Decision(GameAction.AdvanceCard(me), if (rnd.nextInt(talk - 1) == 0) persona.waveLines[rnd.nextInt(persona.waveLines.size)] else null)
            Phase.CORRECT_BLOCKS -> {
                // The window is open: everyone sees the solution.
                stepTowards(me, state.arrangement, q!!.correctOrder(state.arrangement)) ?: Decision(GameAction.CloseWindow(me))
            }
            Phase.FINAL_RESORT -> {
                val asc = q!!.order == SortOrder.ASC
                val byBelief = state.arrangement.sortedBy { if (asc) perceived(player, q, it) else -perceived(player, q, it) }
                // publicly known items keep their known relative order (consistent, no comparator tricks)
                val target = if (v2Behaviour || insight(player.aiLevel) == 0.0) byBelief else {
                    val knownHere = state.knownOrder.filter { it in byBelief }
                    var k = 0
                    byBelief.map { if (it in knownHere) knownHere[k++] else it }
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
