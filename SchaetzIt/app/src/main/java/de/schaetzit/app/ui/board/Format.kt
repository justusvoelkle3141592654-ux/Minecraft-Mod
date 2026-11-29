package de.schaetzit.app.ui.board

import de.schaetzit.core.model.Category
import de.schaetzit.core.model.Lang
import de.schaetzit.core.model.Question
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

object Format {
    private fun nf(lang: Lang, maxFrac: Int): NumberFormat =
        NumberFormat.getNumberInstance(if (lang == Lang.DE) Locale.GERMANY else Locale.UK).apply {
            maximumFractionDigits = maxFrac
            minimumFractionDigits = 0
        }

    fun number(v: Double, lang: Lang): String {
        val a = abs(v)
        val (scaled, suffix) = when {
            a >= 1e12 -> v / 1e12 to if (lang == Lang.DE) " Bio." else " trillion"
            a >= 1e9 -> v / 1e9 to if (lang == Lang.DE) " Mrd." else " billion"
            a >= 1e7 -> v / 1e6 to if (lang == Lang.DE) " Mio." else " million"
            else -> v to ""
        }
        val sa = abs(scaled)
        val frac = when {
            sa == 0.0 -> 0
            sa >= 100 -> if (suffix.isEmpty()) 0 else 1
            sa >= 10 -> 2
            sa >= 1 -> 3
            sa >= 0.01 -> 4
            else -> 6
        }
        return nf(lang, frac).format(scaled) + suffix
    }

    fun value(q: Question, item: Int, lang: Lang): String {
        val it = q.items[item]
        it.display?.let { return it.get(lang) }
        val v = it.value
        if (q.years) {
            val y = abs(v).toLong()
            return when {
                v < 0 -> if (lang == Lang.DE) "$y v. Chr." else "$y BC"
                v < 1000 -> if (lang == Lang.DE) "$y n. Chr." else "AD $y"
                else -> "$y"
            }
        }
        val unit = q.unit.get(lang)
        return when (unit) {
            "+" -> "+" + number(v, lang)
            "" -> number(v, lang)
            else -> number(v, lang) + " " + unit
        }
    }

    fun category(c: Category, lang: Lang): String = when (c) {
        Category.ANIMALS -> if (lang == Lang.DE) "Tiere" else "Animals"
        Category.NATURE -> if (lang == Lang.DE) "Natur" else "Nature"
        Category.SCIENCE -> if (lang == Lang.DE) "Wissenschaft" else "Science"
        Category.TECHNOLOGY -> if (lang == Lang.DE) "Technik" else "Technology"
        Category.HISTORY -> if (lang == Lang.DE) "Geschichte" else "History"
        Category.GEOGRAPHY -> if (lang == Lang.DE) "Geografie" else "Geography"
        Category.SPORT -> "Sport"
        Category.FOOD -> if (lang == Lang.DE) "Essen & Trinken" else "Food & drink"
        Category.EVERYDAY -> if (lang == Lang.DE) "Alltag" else "Everyday life"
        Category.RECORDS -> if (lang == Lang.DE) "Weltrekorde" else "World records"
        Category.CURIOUS -> if (lang == Lang.DE) "Kurioses" else "Curiosities"
        Category.ENTERTAINMENT -> if (lang == Lang.DE) "Unterhaltung" else "Entertainment"
        Category.VEHICLES -> if (lang == Lang.DE) "Fahrzeuge" else "Vehicles"
        Category.SPACE -> if (lang == Lang.DE) "Weltraum" else "Space"
        Category.BUILDINGS -> if (lang == Lang.DE) "Bauwerke" else "Buildings"
        Category.BODY -> if (lang == Lang.DE) "Körper & Gesundheit" else "Body & health"
    }

    fun categoryEmoji(c: Category): String = when (c) {
        Category.ANIMALS -> "🐘"
        Category.NATURE -> "🌋"
        Category.SCIENCE -> "🔬"
        Category.TECHNOLOGY -> "⚙️"
        Category.HISTORY -> "🏛️"
        Category.GEOGRAPHY -> "🗺️"
        Category.SPORT -> "⚽"
        Category.FOOD -> "🍫"
        Category.EVERYDAY -> "🏠"
        Category.RECORDS -> "🏆"
        Category.CURIOUS -> "🦄"
        Category.ENTERTAINMENT -> "🎬"
        Category.VEHICLES -> "🚗"
        Category.SPACE -> "🪐"
        Category.BUILDINGS -> "🏗️"
        Category.BODY -> "🫀"
    }

    fun difficulty(d: Int, lang: Lang) = when (d) {
        1 -> if (lang == Lang.DE) "Leicht" else "Easy"
        2 -> if (lang == Lang.DE) "Mittel" else "Medium"
        else -> if (lang == Lang.DE) "Schwer" else "Hard"
    }
}
