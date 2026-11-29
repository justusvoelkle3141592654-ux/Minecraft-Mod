package de.schaetzit.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import de.schaetzit.app.AppViewModel
import de.schaetzit.app.BuildConfigInfo
import de.schaetzit.core.stats.Profile
import de.schaetzit.app.data.ThemeMode
import de.schaetzit.app.ui.board.Format
import de.schaetzit.app.ui.components.BlockView
import de.schaetzit.app.ui.components.ChoiceChip
import de.schaetzit.app.ui.components.GlossyButton
import de.schaetzit.app.ui.components.IconCircleButton
import de.schaetzit.app.ui.components.LabeledSwitchRow
import de.schaetzit.app.ui.components.Panel
import de.schaetzit.app.ui.components.ScreenTitle
import de.schaetzit.app.ui.theme.LocalLang
import de.schaetzit.app.ui.theme.LocalPalette
import de.schaetzit.app.ui.theme.Type
import de.schaetzit.app.ui.theme.tr
import de.schaetzit.core.model.BlockColor
import de.schaetzit.core.model.Lang
import de.schaetzit.core.questions.QuestionDatabase
import java.text.DateFormat
import java.util.Date

@Composable
private fun ScreenScaffold(vm: AppViewModel, title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconCircleButton(Icons.AutoMirrored.Filled.ArrowBack, tr("Zurück", "Back")) { vm.back() }
            Spacer(Modifier.width(12.dp))
            ScreenTitle(title)
        }
        Spacer(Modifier.height(12.dp))
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).widthIn(max = 640.dp), content = content)
    }
}

// =============================================================== STATISTICS

@Composable
fun StatsScreen(vm: AppViewModel) {
    val p = LocalPalette.current
    val lang = LocalLang.current
    val version by vm.statsVersion.collectAsState()
    val stats = remember(version) { vm.repo.stats }
    val humans = stats.profiles.values.filter { !it.ai }.sortedByDescending { it.games }
    var selected by remember { mutableStateOf(humans.firstOrNull()?.name) }
    ScreenScaffold(vm, tr("Statistiken", "Statistics")) {
        if (stats.history.isEmpty()) {
            Panel(Modifier.fillMaxWidth()) {
                Text(tr("Noch keine Spiele gespielt.", "No games played yet."), style = Type.heading, color = p.onSurface)
                Text(tr("Nach jedem beendeten Spiel erscheinen hier Kennzahlen, Ranglisten und die Spielhistorie.", "After each finished game you'll find key figures, rankings and the game history here."), style = Type.body, color = p.muted)
            }
            return@ScreenScaffold
        }
        // personal stats
        @OptIn(ExperimentalLayoutApi::class)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            humans.forEach { pr -> ChoiceChip(pr.name, selected == pr.name) { selected = pr.name } }
        }
        Spacer(Modifier.height(10.dp))
        humans.firstOrNull { it.name == selected }?.let { pr -> ProfileCard(pr) }
        Spacer(Modifier.height(14.dp))
        // ranking
        Panel(Modifier.fillMaxWidth()) {
            Text(tr("Rangliste (Siege)", "Leaderboard (wins)"), style = Type.heading, color = p.onSurface)
            Spacer(Modifier.height(6.dp))
            stats.profiles.values.sortedWith(compareByDescending<Profile> { it.wins }.thenByDescending { it.totalPoints }).take(10).forEachIndexed { i, pr ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${i + 1}.", style = Type.bodyBold, color = p.muted, modifier = Modifier.width(30.dp))
                    Text(pr.name + if (pr.ai) " 🤖" else "", style = Type.bodyBold, color = p.onSurface, modifier = Modifier.weight(1f))
                    Text(tr("${pr.wins} Siege · ${pr.games} Spiele", "${pr.wins} wins · ${pr.games} games"), style = Type.small, color = p.muted)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        // points chart of last games for selected player
        val recent = stats.history.take(12).reversed()
        Panel(Modifier.fillMaxWidth()) {
            Text(tr("Punkte der letzten Spiele", "Points in recent games") + (selected?.let { " – $it" } ?: ""), style = Type.heading, color = p.onSurface)
            Spacer(Modifier.height(8.dp))
            val values = recent.map { e -> e.players.firstOrNull { it.name == selected && !it.ai }?.score }
            val max = (values.filterNotNull().maxOrNull() ?: 1).coerceAtLeast(1)
            Canvas(Modifier.fillMaxWidth().height(140.dp)) {
                val n = values.size.coerceAtLeast(1)
                val bw = size.width / n
                values.forEachIndexed { i, v ->
                    if (v != null) {
                        val h = size.height * 0.9f * v / max
                        val won = recent[i].players.firstOrNull { it.name == selected && !it.ai }?.place == 1
                        drawRoundRect(if (won) p.accent else p.accent3, Offset(i * bw + bw * 0.15f, size.height - h), Size(bw * 0.7f, h), CornerRadius(8f))
                    }
                }
            }
            Text(tr("Gelb = gewonnen", "Yellow = won"), style = Type.small, color = p.muted)
        }
        Spacer(Modifier.height(14.dp))
        Panel(Modifier.fillMaxWidth()) {
            Text(tr("Spielhistorie", "Game history"), style = Type.heading, color = p.onSurface)
            val df = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
            stats.history.take(30).forEach { e ->
                Column(Modifier.padding(vertical = 6.dp)) {
                    Text(df.format(Date(e.timestamp)) + " · " + when (e.mode) {
                        de.schaetzit.core.stats.GameMode.AI -> tr("gegen KI", "vs. AI")
                        de.schaetzit.core.stats.GameMode.LOCAL -> tr("ein Gerät", "one device")
                        de.schaetzit.core.stats.GameMode.ONLINE -> "online"
                    }, style = Type.small, color = p.muted)
                    Text(e.players.sortedBy { it.place }.joinToString("  ") { "${it.place}. ${it.name} ${it.score}" }, style = Type.bodyBold, color = p.onSurface)
                }
            }
        }
    }
}

@Composable
private fun ProfileCard(pr: Profile) {
    val p = LocalPalette.current
    Panel(Modifier.fillMaxWidth()) {
        Text(pr.name, style = Type.title, color = p.onSurface)
        Spacer(Modifier.height(8.dp))
        val tiles = listOf(
            tr("Spiele", "Games") to "${pr.games}",
            tr("Siege", "Wins") to "${pr.wins}",
            tr("Niederlagen", "Losses") to "${pr.losses}",
            tr("Gesamtpunkte", "Total points") to "${pr.totalPoints}",
            tr("Bestes Ergebnis", "Best score") to "${pr.bestScore}",
            tr("Richtige Schätzungen", "Correct estimates") to "${pr.correctPlacements}/${pr.placements}",
            tr("Erfolgreiche Zweifel", "Successful doubts") to "${pr.correctDoubts}/${pr.doubts}",
            tr("Siegquote", "Win rate") to (if (pr.games > 0) "${pr.wins * 100 / pr.games} %" else "–"),
        )
        tiles.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { (label, value) ->
                    Column(Modifier.weight(1f).padding(vertical = 6.dp)) {
                        Text(value, style = Type.title, color = p.accent)
                        Text(label, style = Type.small, color = p.muted)
                    }
                }
            }
        }
        if (pr.placements > 0) {
            Spacer(Modifier.height(6.dp))
            Text(tr("Schätzgenauigkeit", "Estimation accuracy"), style = Type.smallBold, color = p.muted)
            val frac = pr.correctPlacements.toFloat() / pr.placements
            Canvas(Modifier.fillMaxWidth().height(16.dp)) {
                drawRoundRect(p.muted.copy(alpha = 0.3f), cornerRadius = CornerRadius(20f))
                drawRoundRect(p.good, size = Size(size.width * frac, size.height), cornerRadius = CornerRadius(20f))
            }
        }
    }
}

// =============================================================== SETTINGS

@Composable
fun SettingsScreen(vm: AppViewModel) {
    val p = LocalPalette.current
    val s by vm.settings.collectAsState()
    var confirmReset by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    ScreenScaffold(vm, tr("Einstellungen", "Settings")) {
        Panel(Modifier.fillMaxWidth()) {
            Text(tr("Sprache", "Language"), style = Type.heading, color = p.onSurface)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoiceChip(tr("System", "System"), s.lang == null, Modifier.weight(1f)) { vm.updateSettings { it.copy(lang = null) } }
                ChoiceChip("Deutsch", s.lang == Lang.DE, Modifier.weight(1f)) { vm.updateSettings { it.copy(lang = Lang.DE) } }
                ChoiceChip("English", s.lang == Lang.EN, Modifier.weight(1f)) { vm.updateSettings { it.copy(lang = Lang.EN) } }
            }
            Spacer(Modifier.height(12.dp))
            Text(tr("Design", "Theme"), style = Type.heading, color = p.onSurface)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoiceChip(tr("System", "System"), s.theme == ThemeMode.SYSTEM, Modifier.weight(1f)) { vm.updateSettings { it.copy(theme = ThemeMode.SYSTEM) } }
                ChoiceChip(tr("Hell", "Light"), s.theme == ThemeMode.LIGHT, Modifier.weight(1f)) { vm.updateSettings { it.copy(theme = ThemeMode.LIGHT) } }
                ChoiceChip(tr("Dunkel", "Dark"), s.theme == ThemeMode.DARK, Modifier.weight(1f)) { vm.updateSettings { it.copy(theme = ThemeMode.DARK) } }
            }
        }
        Spacer(Modifier.height(12.dp))
        Panel(Modifier.fillMaxWidth()) {
            Text(tr("Ton & Gefühl", "Sound & feel"), style = Type.heading, color = p.onSurface)
            LabeledSwitchRow(tr("Musik", "Music"), s.music) { v -> vm.updateSettings { it.copy(music = v) } }
            LabeledSwitchRow(tr("Soundeffekte", "Sound effects"), s.sfx) { v -> vm.updateSettings { it.copy(sfx = v) } }
            Text(tr("Lautstärke", "Volume") + " ${(s.volume * 100).toInt()} %", style = Type.bodyBold, color = p.onSurface)
            Slider(s.volume, { v -> vm.updateSettings { it.copy(volume = v) } }, colors = SliderDefaults.colors(thumbColor = p.accent, activeTrackColor = p.accent))
            LabeledSwitchRow(tr("Haptisches Feedback", "Haptic feedback"), s.haptics) { v -> vm.updateSettings { it.copy(haptics = v) } }
            LabeledSwitchRow(tr("Animationen reduzieren", "Reduce animations"), s.reduceMotion, tr("Kürzere, ruhigere Bewegungen", "Shorter, calmer motion")) { v -> vm.updateSettings { it.copy(reduceMotion = v) } }
            LabeledSwitchRow(
                tr("Weitergabe-Bildschirm", "Pass-device screen"), s.passScreen,
                tr("Bei mehreren Personen an einem Gerät vor jedem Zug anzeigen", "Show before each turn when several people share a device"),
            ) { v -> vm.updateSettings { it.copy(passScreen = v) } }
        }
        Spacer(Modifier.height(12.dp))
        Panel(Modifier.fillMaxWidth()) {
            Text(tr("Spielregeln", "Rules"), style = Type.heading, color = p.onSurface)
            Text(tr("Standardregeln für neue Spiele:", "Default rules for new games:"), style = Type.small, color = p.muted)
            RuleEditor(s.lastRules) { r -> vm.updateSettings { it.copy(lastRules = r) } }
            Spacer(Modifier.height(8.dp))
            GlossyButton(tr("Spielregeln lesen", "Read the rules"), Modifier.fillMaxWidth(), color = p.accent3, textColor = Color.White, height = 48.dp) { vm.navigate(de.schaetzit.app.Screen.Rules) }
        }
        Spacer(Modifier.height(12.dp))
        Panel(Modifier.fillMaxWidth()) {
            Text(tr("Datenverwaltung", "Data management"), style = Type.heading, color = p.onSurface)
            Spacer(Modifier.height(8.dp))
            if (!confirmReset) {
                GlossyButton(tr("Statistiken zurücksetzen", "Reset statistics"), Modifier.fillMaxWidth(), color = p.bad, textColor = Color.White, height = 48.dp) { confirmReset = true }
            } else {
                Text(tr("Wirklich alle Statistiken löschen?", "Really delete all statistics?"), style = Type.bodyBold, color = p.bad)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlossyButton(tr("Ja, löschen", "Yes, delete"), Modifier.weight(1f), color = p.bad, textColor = Color.White, height = 46.dp) {
                        vm.resetStats(); confirmReset = false; message = "ok_stats"
                    }
                    GlossyButton(tr("Abbrechen", "Cancel"), Modifier.weight(1f), color = p.surfaceHi, textColor = p.onSurface, height = 46.dp) { confirmReset = false }
                }
            }
            Spacer(Modifier.height(8.dp))
            GlossyButton(tr("Gespeichertes Spiel löschen", "Delete saved game"), Modifier.fillMaxWidth(), color = p.surfaceHi, textColor = p.onSurface, height = 48.dp) {
                vm.repo.deleteSavedGame(); vm.statsVersion.value++; message = "ok_save"
            }
            Spacer(Modifier.height(8.dp))
            GlossyButton(tr("Gespielte Karten vergessen", "Forget played cards"), Modifier.fillMaxWidth(), color = p.surfaceHi, textColor = p.onSurface, height = 48.dp) {
                vm.repo.resetRecentQuestions(); message = "ok_cards"
            }
            message?.let {
                Text(when (it) {
                    "ok_stats" -> tr("Statistiken gelöscht.", "Statistics deleted.")
                    "ok_save" -> tr("Spielstand gelöscht.", "Saved game deleted.")
                    else -> tr("Karten werden wieder neu gemischt.", "Cards will be shuffled fresh again.")
                }, style = Type.smallBold, color = p.good)
            }
        }
        Spacer(Modifier.height(12.dp))
        Panel(Modifier.fillMaxWidth()) {
            Text(tr("Online", "Online"), style = Type.heading, color = p.onSurface)
            Text(tr("Server-Adresse: ", "Server address: ") + s.serverUrl.ifBlank { tr("nicht gesetzt", "not set") }, style = Type.body, color = p.muted)
        }
        Spacer(Modifier.height(24.dp))
    }
}

// =============================================================== RULES

@Composable
fun RulesScreen(vm: AppViewModel) {
    val p = LocalPalette.current
    ScreenScaffold(vm, tr("Spielregeln", "Rules")) {
        val sections = listOf(
            tr("Ziel", "Goal") to tr(
                "Ordnet Runde für Runde neun Begriffe nach einer Eigenschaft (z. B. Gewicht oder Jahr). Wer gut schätzt, Fehler der anderen erkennt oder überzeugend blufft, sammelt die meisten Punkte.",
                "Round by round, sort nine items by a property (e.g. weight or year). Whoever estimates well, spots the others' mistakes or bluffs convincingly collects the most points."),
            tr("Material", "Components") to tr(
                "Fragenstapel, Kartenhalter mit Kontrollfenster, Holzbalken, neun farbige Klötzchen und ein Pfeil-Feld. Jedes Klötzchen gehört zum Begriff mit derselben Farbe und demselben Symbol.",
                "Question stack, card holder with control window, wooden beam, nine coloured blocks and an arrow field. Each block belongs to the item with the same colour and symbol."),
            tr("Runde vorbereiten", "Preparing a round") to tr(
                "Wer die Runde beginnt, zieht die unterste Karte vom Stapel, dreht den Kartenhalter auf die Rückseite, schiebt die Karte von unten hinein, dreht ihn zurück, legt den Holzbalken auf das Kontrollfenster und schiebt die Karte hoch, bis Frage und die ersten zwei Begriffe zu sehen sind.",
                "The round's starter pulls the bottom card from the stack, turns the holder to its back, slides the card in from below, turns it back, covers the control window with the wooden beam and pushes the card up until the question and the first two items are visible."),
            tr("Erster Tipp", "First guess") to tr(
                "Der Beginner legt die beiden passenden Klötzchen in der vermuteten Reihenfolge auf das Pfeil-Feld. Es zählt nur die Reihenfolge, keine Werte.",
                "The starter places the two matching blocks on the arrow field in the order they believe is right. Only the order counts, not values."),
            tr("Dein Zug", "Your turn") to tr(
                "1) Durchwinken oder anzweifeln: Hältst du die Reihe für richtig, sagst du „Alles korrekt!“ (Karte weiterschieben) – die Person vor dir bekommt 2 Punkte, auch wenn später ein Fehler auffällt, und du übernimmst die Verantwortung für die Reihe. Zweifelst du, ziehst du den Holzbalken weg: War die Reihe falsch, bekommst du 1 Punkt und sortierst die Klötzchen richtig; war sie korrekt, verlierst du 1 Punkt und die Person vor dir bekommt 2 Punkte.\n2) Schätzen: Schiebe die Karte einen Begriff weiter und setze das neue Klötzchen an die passende Stelle.",
                "1) Wave through or doubt: if you think the row is right, say \"All correct!\" (push the card on) – the previous player gets 2 points even if a mistake shows up later, and you take over responsibility for the row. If you doubt, pull the wooden beam away: if the row was wrong, you get 1 point and sort the blocks correctly; if it was correct, you lose 1 point and the previous player gets 2 points.\n2) Estimate: push the card on by one item and put the new block where you think it belongs."),
            tr("Ein letztes Mal anzweifeln", "One last doubt") to tr(
                "Nach dem neunten Begriff darf die nächste Person noch einmal durchwinken (2 Punkte für die Person davor) oder anzweifeln. Die angezweifelte Person prüft heimlich. Ist die Reihe korrekt, gibt es wie gewohnt −1/+2. Ist sie falsch, gibt es 1 Punkt fürs Zweifeln, und man darf beliebig viele Klötzchen neu sortieren: Stimmt die neue Reihe, gibt es einen weiteren Punkt.",
                "After the ninth item the next player may wave through once more (2 points for the previous player) or doubt. The doubted player checks secretly. If the row is correct, the usual −1/+2 applies. If it is wrong, the doubter gets 1 point and may re-sort any number of blocks: if the new row is correct, they get one more point."),
            tr("Rundenende & Spielende", "End of round & game") to tr(
                "Die Karte wird herausgezogen, die Werte werden angezeigt. Die Person links vom letzten Beginner startet die nächste Runde. Hat jeder einmal begonnen, endet das Spiel (mehr Durchgänge sind einstellbar). Die meisten Punkte gewinnen, Gleichstand bedeutet geteilter Sieg.",
                "The card is pulled out and the values are shown. The player to the left of the last starter begins the next round. Once everyone has started a round, the game ends (more cycles can be set). Most points win; a tie means a shared victory."),
            tr("Gesten in der App", "Gestures in the app") to tr(
                "Karte vom Stapel nach oben ziehen · Kartenhalter seitlich wischen zum Drehen · Karte von unten einschieben · Holzbalken auf das Fenster ziehen bzw. wegziehen (= Zweifel) · Karte nach oben schieben (= weiter / „Alles korrekt!“) · Klötzchen auf das Pfeil-Feld ziehen · Klötzchen antippen zeigt den Begriff.",
                "Drag the card up from the stack · swipe the holder sideways to turn it · slide the card in from below · drag the wooden beam onto or away from the window (= doubt) · push the card up (= next / \"All correct!\") · drag blocks onto the arrow field · tap a block to see its item."),
            tr("Hinweise zur Umsetzung", "Implementation notes") to tr(
                "Die Regeln folgen der gedruckten Anleitung. Nicht geregelt ist, ob Punktestände unter null fallen können – das ist einstellbar (Standard: nein). Bei der letzten Prüfung übernimmt die App das heimliche Nachsehen.",
                "The rules follow the printed rulebook. It does not specify whether scores can drop below zero – this is configurable (default: no). For the final check, the app performs the secret look-up."),
        )
        sections.forEach { (title, body) ->
            Panel(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                Text(title, style = Type.heading, color = p.accent)
                Spacer(Modifier.height(4.dp))
                Text(body, style = Type.body, color = p.onSurface)
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

// =============================================================== ABOUT

@Composable
fun AboutScreen(vm: AppViewModel) {
    val p = LocalPalette.current
    ScreenScaffold(vm, tr("Über das Spiel", "About")) {
        Panel(Modifier.fillMaxWidth()) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(BlockColor.CORAL, BlockColor.SUN, BlockColor.SKY).forEach { BlockView(it, 34.dp) }
            }
            Spacer(Modifier.height(8.dp))
            Text("Schätz it!", style = Type.title, color = p.accent)
            Text(tr("Version ", "Version ") + BuildConfigInfo.VERSION, style = Type.small, color = p.muted)
            Spacer(Modifier.height(8.dp))
            Text(
                tr("Eine digitale Umsetzung der Spielmechanik des Gesellschaftsspiels „Schätz it – if you can!“ (Autor: Ralf zur Linde, moses. Verlag). Diese App ist ein privates Projekt und steht in keiner Verbindung zum Verlag. Alle Grafiken, Sounds, Musik und Fragen wurden eigens erstellt; es werden keine Originalkarten, Logos oder Illustrationen verwendet. Der Name „Schätz it!“ ist ein Projektname – vor einer kommerziellen Veröffentlichung müssen Marken- und Nutzungsrechte geprüft werden.",
                   "A digital implementation of the game mechanics of the board game \"Schätz it – if you can!\" (designer: Ralf zur Linde, moses. Verlag). This app is a private project and not affiliated with the publisher. All graphics, sounds, music and questions were created for this app; no original cards, logos or illustrations are used. \"Schätz it!\" is a project name – trademark and usage rights must be checked before any commercial release."),
                style = Type.body, color = p.onSurface,
            )
        }
        Spacer(Modifier.height(12.dp))
        Panel(Modifier.fillMaxWidth()) {
            Text(tr("Fragen-Datenbank", "Question database"), style = Type.heading, color = p.onSurface)
            Text(tr("${QuestionDatabase.all().size} Karten mit je 9 Begriffen. Werte sind gerundete Referenzwerte; zu jeder Karte ist angegeben, wo sie sich nachprüfen lassen.", "${QuestionDatabase.all().size} cards with 9 items each. Values are rounded reference values; each card states where they can be checked."), style = Type.body, color = p.muted)
        }
        Spacer(Modifier.height(12.dp))
        Panel(Modifier.fillMaxWidth()) {
            Text(tr("Schriftarten & Lizenzen", "Fonts & licences"), style = Type.heading, color = p.onSurface)
            Text("Fredoka, Nunito – SIL Open Font License 1.1. Jetpack Compose, OkHttp, Ktor, kotlinx.serialization – Apache License 2.0.", style = Type.body, color = p.muted)
        }
    }
}

// =============================================================== CATEGORIES

@Composable
fun CategoriesScreen(vm: AppViewModel) {
    val p = LocalPalette.current
    val lang = LocalLang.current
    val s by vm.settings.collectAsState()
    var difficulties by remember { mutableStateOf(setOf(1, 2, 3)) }
    ScreenScaffold(vm, tr("Fragen-Kategorien", "Question categories")) {
        Text(tr("Wähle, welche Kategorien standardmäßig in neuen Spielen vorkommen.", "Choose which categories are used by default in new games."), style = Type.body, color = p.muted)
        Spacer(Modifier.height(10.dp))
        CategoryPicker(s.defaultCategories, difficulties, { c -> vm.updateSettings { it.copy(defaultCategories = c) } }, { difficulties = it })
        Spacer(Modifier.height(16.dp))
        Text(tr("Karten in der Auswahl", "Cards in selection"), style = Type.heading, color = p.onSurface)
        QuestionDatabase.all().filter { it.category in s.defaultCategories && it.difficulty in difficulties }.forEach { q ->
            Panel(Modifier.fillMaxWidth().padding(vertical = 4.dp), padding = 12.dp) {
                Text(Format.categoryEmoji(q.category) + " " + Format.category(q.category, lang) + " · " + "★".repeat(q.difficulty), style = Type.smallBold, color = p.accent3)
                Text(q.question.get(lang), style = Type.bodyBold, color = p.onSurface)
                Text(q.from.get(lang) + " ⟷ " + q.to.get(lang), style = Type.small, color = p.muted)
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
