package de.schaetzit.core

import de.schaetzit.core.ai.AiBrain
import de.schaetzit.core.ai.AiPersonas
import de.schaetzit.core.engine.GameEngine
import de.schaetzit.core.model.*
import de.schaetzit.core.questions.QuestionDatabase
import java.io.File
import java.util.Random
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * 10,000 AI-vs-AI games (Masterprompt V2, part 19.1). Run with `./gradlew :core:simulate`.
 * Checks: no crash, every intermediate state is valid, scores equal the sum of score events.
 * Writes a report with win rates per level and personality to docs/SIMULATION.md.
 */
class SimulationTest {
    private val pool = QuestionDatabase.all()
    private val engine = GameEngine { id -> QuestionDatabase.byId(id)!! }

    data class Result(val players: List<Player>, val ranking: List<Triple<Int, Player, Int>>, val steps: Int)

    private fun play(players: List<Player>, seed: Long): Result {
        val brain = AiBrain(engine)
        var s = engine.newGame(GameConfig(players, seed = seed, firstStarter = (seed % players.size).toInt()), pool)
        val rnd = Random(seed)
        var steps = 0
        while (s.phase != Phase.GAME_OVER) {
            val next = engine.reduce(s, brain.next(s, rnd).action).getOrThrow()
            s = next
            s.players.forEach { p -> check(s.events.filter { it.playerId == p.id }.sumOf { it.delta } == s.scores[p.id]) }
            check(s.scores.values.all { it >= 0 })
            check(++steps < 20_000)
        }
        return Result(players, engine.ranking(s), steps)
    }

    @Test fun tenThousandGames() {
        val games = (System.getProperty("simulation.games") ?: "10000").toInt()
        val levels = AiLevel.entries
        val personas = AiPersonas.all
        val pool = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors())
        val started = System.currentTimeMillis()
        val done = AtomicInteger()
        val futures = (0 until games).map { g ->
            pool.submit<Result> {
                val rnd = Random(g.toLong())
                val n = 2 + rnd.nextInt(4)
                val players = (0 until n).map { i ->
                    Player("ai$i", "AI$i", i, PlayerKind.AI, personas[rnd.nextInt(personas.size)].id, levels[rnd.nextInt(levels.size)])
                }
                play(players, g.toLong()).also { done.incrementAndGet() }
            }
        }
        val results = futures.map { it.get() }
        pool.shutdown()
        val seconds = (System.currentTimeMillis() - started) / 1000.0
        assertEquals(games, results.size)

        // --- head to head: EXPERT vs EASY (2 players, same persona to isolate the level)
        var expertWins = 0; var easyWins = 0; var draws = 0
        val h2h = 1000
        repeat(h2h) { g ->
            val persona = personas[g % personas.size].id
            val players = listOf(Player("ex", "Expert", 0, PlayerKind.AI, persona, AiLevel.EXPERT), Player("ea", "Easy", 1, PlayerKind.AI, persona, AiLevel.EASY))
            val r = play(players, 900_000L + g).ranking
            val winners = r.filter { it.first == 1 }.map { it.second.id }
            when { winners.size > 1 -> draws++; winners[0] == "ex" -> expertWins++; else -> easyWins++ }
        }

        // --- statistics per level and persona (share of games won incl. shared wins, normalized by appearances)
        fun rateBy(key: (Player) -> String): Map<String, Pair<Int, Int>> {
            val m = HashMap<String, IntArray>()
            results.forEach { r ->
                r.ranking.forEach { (place, p, _) ->
                    val a = m.getOrPut(key(p)) { IntArray(2) }
                    a[0]++; if (place == 1) a[1]++
                }
            }
            return m.mapValues { it.value[0] to it.value[1] }
        }
        val byLevel = rateBy { it.aiLevel.name }
        val byPersona = rateBy { AiPersonas.byId(it.aiPersona).name }
        val avgSteps = results.map { it.steps }.average()

        val report = buildString {
            appendLine("# KI-Simulation")
            appendLine()
            appendLine("Erzeugt durch `./gradlew :core:simulate` (Test `SimulationTest`).")
            appendLine()
            appendLine("- Partien: **$games** (2–5 KI-Spieler, zufällige Stufen und Persönlichkeiten, ${pool.toString().length.let { "" }}Fragen-Datenbank mit ${this@SimulationTest.pool.size} Karten)")
            appendLine("- Laufzeit: ${"%.1f".format(seconds)} s, durchschnittlich ${"%.0f".format(avgSteps)} Aktionen pro Partie")
            appendLine("- Abstürze: **0**, ungültige Zustände: **0** (jede Aktion über `reduce` validiert; Punkte = Summe der Punkte-Ereignisse; keine negativen Punkte)")
            appendLine()
            appendLine("## Direkter Vergleich EXPERT gegen EASY ($h2h Partien, 2 Spieler, gleiche Persönlichkeit)")
            appendLine()
            appendLine("| EXPERT gewinnt | EASY gewinnt | Unentschieden |")
            appendLine("|---|---|---|")
            appendLine("| $expertWins (${pct(expertWins, h2h)}) | $easyWins (${pct(easyWins, h2h)}) | $draws (${pct(draws, h2h)}) |")
            appendLine()
            appendLine("## Siegquote nach Stufe (Platz 1 inkl. geteilter Siege / Teilnahmen)")
            appendLine()
            appendLine("| Stufe | Teilnahmen | Siege | Quote |")
            appendLine("|---|---|---|---|")
            levels.forEach { l -> val (n, w) = byLevel[l.name] ?: (0 to 0); appendLine("| $l | $n | $w | ${pct(w, n)} |") }
            appendLine()
            appendLine("## Siegquote nach Persönlichkeit")
            appendLine()
            appendLine("| Persönlichkeit | Teilnahmen | Siege | Quote |")
            appendLine("|---|---|---|---|")
            personas.forEach { p -> val (n, w) = byPersona[p.name] ?: (0 to 0); appendLine("| ${p.name} | $n | $w | ${pct(w, n)} |") }
        }
        System.getProperty("simulation.report")?.let { File(it).writeText(report) }
        println(report)

        assertTrue(expertWins > h2h / 2, "EXPERT must win clearly more than 50 % against EASY ($expertWins/$h2h)")
        val rate = { l: AiLevel -> byLevel[l.name]!!.let { it.second.toDouble() / it.first } }
        assertTrue(rate(AiLevel.EXPERT) > rate(AiLevel.HARD) && rate(AiLevel.HARD) > rate(AiLevel.MEDIUM) && rate(AiLevel.MEDIUM) > rate(AiLevel.EASY),
            "win rates must increase with the level: ${levels.map { rate(it) }}")
    }

    private fun pct(a: Int, b: Int) = if (b == 0) "–" else "%.1f %%".format(100.0 * a / b)
}
