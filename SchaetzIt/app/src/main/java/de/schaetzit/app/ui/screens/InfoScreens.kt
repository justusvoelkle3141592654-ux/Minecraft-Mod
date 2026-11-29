package de.schaetzit.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import de.schaetzit.app.AppViewModel
import de.schaetzit.app.BuildConfig
import de.schaetzit.app.Screen
import de.schaetzit.app.data.ThemeMode
import de.schaetzit.app.online.OnlineClient
import de.schaetzit.app.ui.board.Format
import de.schaetzit.app.ui.components.BlockView
import de.schaetzit.app.ui.components.ChoiceChip
import de.schaetzit.app.ui.components.GlossyButton
import de.schaetzit.app.ui.components.IconCircleButton
import de.schaetzit.app.ui.components.LabeledSwitchRow
import de.schaetzit.app.ui.components.Panel
import de.schaetzit.app.ui.components.ScreenTitle
import de.schaetzit.app.ui.components.StepIndicator
import de.schaetzit.app.ui.theme.LocalLang
import de.schaetzit.app.ui.theme.LocalPalette
import de.schaetzit.app.ui.theme.LocalReduceMotion
import de.schaetzit.app.ui.theme.PlayerColors
import de.schaetzit.app.ui.theme.Type
import de.schaetzit.app.ui.theme.playerColor
import de.schaetzit.app.ui.theme.tr
import de.schaetzit.core.model.BlockColor
import de.schaetzit.core.model.Category
import de.schaetzit.core.model.Lang
import de.schaetzit.core.questions.QuestionDatabase
import de.schaetzit.core.stats.GameMode
import de.schaetzit.core.stats.HistoryEntry
import de.schaetzit.core.stats.Profile
import de.schaetzit.core.stats.StatsFilter
import de.schaetzit.core.stats.StatsLogic
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
private fun ScreenScaffold(vm: AppViewModel, title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconCircleButton(Icons.AutoMirrored.Filled.ArrowBack, tr("Zurück", "Back")) { vm.back() }
            Spacer(Modifier.width(12.dp))
            ScreenTitle(title)
        }
        Spacer(Modifier.height(12.dp))
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).widthIn(max = 720.dp), content = content)
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = Type.heading, color = LocalPalette.current.onSurface, modifier = Modifier.padding(top = 14.dp, bottom = 6.dp))
}

private fun pct(v: Double) = "${(v * 100).roundToInt()} %"

// =============================================================== STATISTICS

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StatsScreen(vm: AppViewModel) {
    val p = LocalPalette.current
    val lang = LocalLang.current
    val version by vm.statsVersion.collectAsState()
    var period by remember { mutableStateOf(0) } // 0 = all, 1 = 30 days, 2 = 7 days
    var mode by remember { mutableStateOf<GameMode?>(null) }
    var confirmReset by remember { mutableStateOf(false) }
    var openEntry by remember { mutableStateOf<HistoryEntry?>(null) }
    val data = remember(version) { vm.repo.stats }
    val since = when (period) { 1 -> System.currentTimeMillis() - 30L * 86_400_000; 2 -> System.currentTimeMillis() - 7L * 86_400_000; else -> 0L }
    val history = remember(version, period, mode) { StatsLogic.filterHistory(data, StatsFilter(since, mode)) }
    val profiles = remember(history) { StatsLogic.profilesFrom(history) }
    val humans = profiles.filter { !it.ai }

    ScreenScaffold(vm, tr("Statistiken", "Statistics")) {
        // Filters
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(tr("Gesamt", "All time"), tr("30 Tage", "30 days"), tr("7 Tage", "7 days")).forEachIndexed { i, t -> ChoiceChip(t, period == i) { period = i } }
        }
        Spacer(Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ChoiceChip(tr("Alle Modi", "All modes"), mode == null) { mode = null }
            ChoiceChip(tr("Gegen KI", "vs AI"), mode == GameMode.AI) { mode = GameMode.AI }
            ChoiceChip(tr("Ein Gerät", "One device"), mode == GameMode.LOCAL) { mode = GameMode.LOCAL }
            ChoiceChip("Online", mode == GameMode.ONLINE) { mode = GameMode.ONLINE }
        }
        if (history.isEmpty()) {
            Spacer(Modifier.height(20.dp))
            Panel(Modifier.fillMaxWidth()) {
                Text(tr("Noch keine Spiele in diesem Zeitraum.", "No games in this period yet."), style = Type.heading, color = p.onSurface)
                Text(tr("Spiele eine Partie – danach erscheinen hier Siege, Quoten und Diagramme.", "Play a game – wins, rates and charts will show up here afterwards."), style = Type.body, color = p.muted)
            }
        } else {
            val me = humans.maxByOrNull { it.games }
            if (me != null) {
                SectionTitle(tr("Überblick: ${me.name}", "Overview: ${me.name}"))
                Panel(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        BigNumber("${me.games}", tr("Spiele", "Games"))
                        BigNumber("${me.wins}", tr("Siege", "Wins"))
                        BigNumber("${me.draws}", tr("Unentsch.", "Draws"))
                        BigNumber("${me.losses}", tr("Niederl.", "Losses"))
                    }
                    Spacer(Modifier.height(8.dp))
                    StatLine(tr("Ø Punkte pro Spiel", "Avg. points per game"), Format.number(me.averagePoints, lang))
                    StatLine(tr("Bester Punktestand", "Best score"), "${me.bestScore}")
                    StatLine(tr("Richtig platziert", "Correct placements"), "${me.correctPlacements}/${me.placements} (${pct(me.rate(me.correctPlacements, me.placements))})")
                    StatLine(tr("Erfolgreich gezweifelt", "Successful doubts"), "${me.correctDoubts}/${me.doubts} (${pct(me.rate(me.correctDoubts, me.doubts))})")
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Donut(me.rate(me.correctDoubts, me.doubts).toFloat(), p.good, p.bad, tr("Zweifel-Quote", "Doubt rate"))
                        Spacer(Modifier.width(16.dp))
                        Donut(me.rate(me.correctPlacements, me.placements).toFloat(), p.accent3, p.surfaceHi, tr("Platzier-Quote", "Placement rate"))
                    }
                }
            }

            SectionTitle(tr("Siege je Spieler", "Wins per player"))
            Panel(Modifier.fillMaxWidth()) {
                val board = StatsLogic.leaderboard(profiles).take(8)
                BarChart(board.map { it.name + if (it.ai) " 🤖" else "" }, board.map { it.wins.toFloat() }, board.indices.map { playerColor(it) })
            }

            SectionTitle(tr("Punkte der letzten Spiele", "Points in recent games"))
            Panel(Modifier.fillMaxWidth()) {
                val recent = history.takeLast(20)
                val series = humans.take(3).map { pr -> pr.name to recent.map { e -> e.players.firstOrNull { !it.ai && it.name.equals(pr.name, true) }?.score?.toFloat() } }
                LineChart(series.map { it.second }, series.indices.map { playerColor(it) })
                Legend(series.map { it.first }, series.indices.map { playerColor(it) })
            }

            val last = history.last()
            SectionTitle(tr("Punkteverlauf pro Runde (letztes Spiel)", "Score progression per round (last game)"))
            Panel(Modifier.fillMaxWidth()) {
                LineChart(last.players.map { hp -> hp.roundScores.map { it.toFloat() } }, last.players.indices.map { playerColor(it) })
                Legend(last.players.map { it.name }, last.players.indices.map { playerColor(it) })
            }

            SectionTitle(tr("Rangliste", "Leaderboard"))
            Panel(Modifier.fillMaxWidth()) {
                StatsLogic.leaderboard(profiles).forEachIndexed { i, pr ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                        Text("${i + 1}.", style = Type.bodyBold, color = p.accent3, modifier = Modifier.width(32.dp))
                        Text(pr.name + if (pr.ai) " 🤖" else "", style = Type.bodyBold, color = p.onSurface, modifier = Modifier.weight(1f))
                        Text(tr("${pr.wins} S · ${pr.draws} U · ${pr.losses} N", "${pr.wins} W · ${pr.draws} D · ${pr.losses} L"), style = Type.small, color = p.muted)
                    }
                }
            }

            SectionTitle(tr("Top 10 Ergebnisse", "Top 10 results"))
            Panel(Modifier.fillMaxWidth()) {
                StatsLogic.topScores(history).forEachIndexed { i, (name, score, ts) ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                        Text("${i + 1}.", style = Type.bodyBold, color = p.accent3, modifier = Modifier.width(32.dp))
                        Text(name, style = Type.bodyBold, color = p.onSurface, modifier = Modifier.weight(1f))
                        Text("$score  ·  " + DateFormat.getDateInstance(DateFormat.SHORT).format(Date(ts)), style = Type.small, color = p.muted)
                    }
                }
            }

            val full = data.profiles.values.filter { !it.ai && it.byCategory.isNotEmpty() }.maxByOrNull { it.games }
            if (full != null) {
                SectionTitle(tr("Treffer je Kategorie (${full.name}, gesamt)", "Hits per category (${full.name}, all time)"))
                Panel(Modifier.fillMaxWidth()) {
                    Category.entries.forEach { c ->
                        val cs = full.byCategory[c] ?: return@forEach
                        val r = if (cs.placements == 0) 0f else cs.correct.toFloat() / cs.placements
                        Text("${Format.categoryEmoji(c)} ${Format.category(c, lang)}: ${cs.correct}/${cs.placements} (${pct(r.toDouble())})", style = Type.small, color = p.onSurface)
                        RateBar(r)
                    }
                }
            }

            SectionTitle(tr("Verlauf", "History"))
            history.asReversed().take(50).forEach { e ->
                Panel(Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { openEntry = e }, padding = 12.dp) {
                    Text(DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(e.timestamp)) + " · " + modeName(e.mode), style = Type.smallBold, color = p.muted)
                    Text(e.players.sortedBy { it.place }.joinToString { "${it.place}. ${it.name} (${it.score})" }, style = Type.body, color = p.onSurface)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        GlossyButton(tr("Statistiken zurücksetzen", "Reset statistics"), Modifier.fillMaxWidth(), color = p.bad, textColor = Color.White, height = 48.dp) { confirmReset = true }
        Spacer(Modifier.height(24.dp))
    }

    if (confirmReset) ConfirmDialog(tr("Alle Statistiken löschen?", "Delete all statistics?"), tr("Das kann nicht rückgängig gemacht werden.", "This cannot be undone."),
        onConfirm = { vm.resetStats(); confirmReset = false }, onDismiss = { confirmReset = false })
    openEntry?.let { e -> HistoryDetail(e) { openEntry = null } }
}

@Composable
private fun modeName(m: GameMode) = when (m) { GameMode.AI -> tr("gegen KI", "vs AI"); GameMode.LOCAL -> tr("ein Gerät", "one device"); GameMode.ONLINE -> "online" }

@Composable
private fun HistoryDetail(e: HistoryEntry, onDismiss: () -> Unit) {
    val p = LocalPalette.current
    val lang = LocalLang.current
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text(tr("Schließen", "Close")) } },
        title = { Text(tr("Spieldetails", "Game details"), style = Type.heading) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(e.timestamp)), style = Type.small)
                Text(tr("Modus: ", "Mode: ") + modeName(e.mode) + " · " + tr("Runden: ", "Rounds: ") + e.rounds, style = Type.small)
                Text(tr("Dauer: ", "Duration: ") + if (e.durationSeconds > 0) "${e.durationSeconds / 60} min ${e.durationSeconds % 60} s" else tr("unbekannt", "unknown"), style = Type.small)
                if (e.categories.isNotEmpty()) Text(tr("Kategorien: ", "Categories: ") + e.categories.joinToString { Format.category(it, lang) }, style = Type.small)
                Spacer(Modifier.height(8.dp))
                e.players.sortedBy { it.place }.forEach { hp ->
                    Text("${hp.place}. ${hp.name}${if (hp.ai) " 🤖" else ""} – ${hp.score} " + tr("Punkte", "points"), style = Type.bodyBold)
                    Text(tr("Richtig platziert ${hp.correctPlacements}/${hp.placements} · Zweifel ${hp.correctDoubts}/${hp.doubts}", "Correct placements ${hp.correctPlacements}/${hp.placements} · doubts ${hp.correctDoubts}/${hp.doubts}"), style = Type.small, color = p.muted)
                }
                if (e.players.any { it.roundScores.isNotEmpty() }) {
                    Spacer(Modifier.height(8.dp))
                    LineChart(e.players.map { hp -> hp.roundScores.map { it.toFloat() } }, e.players.indices.map { playerColor(it) })
                }
            }
        },
    )
}

@Composable
private fun BigNumber(value: String, label: String) {
    val p = LocalPalette.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = Type.title, color = p.accent3)
        Text(label, style = Type.tiny, color = p.muted)
    }
}

@Composable
private fun StatLine(label: String, value: String) {
    val p = LocalPalette.current
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Text(label, style = Type.small, color = p.muted, modifier = Modifier.weight(1f))
        Text(value, style = Type.smallBold, color = p.onSurface)
    }
}

@Composable
private fun RateBar(rate: Float) {
    val p = LocalPalette.current
    Canvas(Modifier.fillMaxWidth().height(10.dp).padding(vertical = 2.dp)) {
        drawRoundRect(p.surfaceHi, cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2))
        drawRoundRect(p.good, size = Size(size.width * rate.coerceIn(0f, 1f), size.height), cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2))
    }
}

/** Donut chart for a rate in 0..1. */
@Composable
private fun Donut(rate: Float, on: Color, off: Color, label: String) {
    val p = LocalPalette.current
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.semantics { contentDescription = "$label ${(rate * 100).roundToInt()} %" }) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(84.dp)) {
                val stroke = 14.dp.toPx()
                val inset = stroke / 2
                val arcSize = Size(size.width - stroke, size.height - stroke)
                drawArc(off, 0f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(stroke))
                drawArc(on, -90f, 360f * rate.coerceIn(0f, 1f), false, Offset(inset, inset), arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
            }
            Text("${(rate * 100).roundToInt()}%", style = Type.smallBold, color = p.onSurface)
        }
        Text(label, style = Type.tiny, color = p.muted)
    }
}

@Composable
private fun BarChart(labels: List<String>, values: List<Float>, colors: List<Color>) {
    val p = LocalPalette.current
    val maxV = max(1f, values.maxOrNull() ?: 1f)
    Column {
        labels.forEachIndexed { i, l ->
            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(l, style = Type.small, color = p.onSurface, modifier = Modifier.width(110.dp), maxLines = 1)
                Canvas(Modifier.weight(1f).height(18.dp)) {
                    drawRoundRect(colors[i], size = Size(size.width * (values[i] / maxV).coerceAtLeast(0.02f), size.height), cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f))
                }
                Text(" ${values[i].roundToInt()}", style = Type.smallBold, color = p.onSurface, modifier = Modifier.width(36.dp))
            }
        }
    }
}

/** Simple multi-series line chart; null values are gaps. */
@Composable
private fun LineChart(series: List<List<Float?>>, colors: List<Color>) {
    val p = LocalPalette.current
    val all = series.flatten().filterNotNull()
    if (all.isEmpty()) { Text(tr("Keine Daten", "No data"), style = Type.small, color = p.muted); return }
    val minV = minOf(0f, all.min())
    val maxV = max(minV + 1f, all.max())
    val n = series.maxOf { it.size }
    Canvas(Modifier.fillMaxWidth().height(150.dp).padding(vertical = 6.dp)) {
        val w = size.width; val h = size.height
        for (k in 0..4) { val y = h * k / 4f; drawLine(p.muted.copy(alpha = 0.25f), Offset(0f, y), Offset(w, y), 1f) }
        fun x(i: Int) = if (n <= 1) w / 2 else w * i / (n - 1)
        fun y(v: Float) = h - (v - minV) / (maxV - minV) * h
        series.forEachIndexed { si, s ->
            val path = Path(); var started = false
            s.forEachIndexed { i, v ->
                if (v == null) { started = false; return@forEachIndexed }
                if (!started) { path.moveTo(x(i), y(v)); started = true } else path.lineTo(x(i), y(v))
                drawCircle(colors[si % colors.size], 4.dp.toPx(), Offset(x(i), y(v)))
            }
            drawPath(path, colors[si % colors.size], style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
        }
    }
    Row { Text("${minV.roundToInt()} – ${maxV.roundToInt()} " + tr("Punkte", "points"), style = Type.tiny, color = p.muted) }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Legend(names: List<String>, colors: List<Color>) {
    val p = LocalPalette.current
    FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        names.forEachIndexed { i, n ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Canvas(Modifier.size(10.dp)) { drawCircle(colors[i % colors.size]) }
                Spacer(Modifier.width(4.dp))
                Text(n, style = Type.tiny, color = p.onSurface)
            }
        }
    }
}

@Composable
private fun ConfirmDialog(title: String, text: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onConfirm) { Text(tr("Ja, löschen", "Yes, delete")) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Abbrechen", "Cancel")) } },
        title = { Text(title) }, text = { Text(text) },
    )
}

// =============================================================== SETTINGS

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(vm: AppViewModel) {
    val p = LocalPalette.current
    val s by vm.settings.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var server by remember { mutableStateOf(s.serverUrl) }
    var testResult by remember { mutableStateOf<Boolean?>(null) }
    var testing by remember { mutableStateOf(false) }
    var confirm by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    val fieldColors = OutlinedTextFieldDefaults.colors(focusedTextColor = p.onSurface, unfocusedTextColor = p.onSurface, focusedBorderColor = p.accent3, unfocusedBorderColor = p.muted, focusedLabelColor = p.accent3, unfocusedLabelColor = p.muted)
    val sliderColors = SliderDefaults.colors(thumbColor = p.accent, activeTrackColor = p.accent3)
    val okExport = tr("Export gespeichert.", "Export saved.")
    val okImport = tr("Daten importiert.", "Data imported.")
    val badImport = tr("Import fehlgeschlagen: Datei ist keine gültige Schätz-it!-Exportdatei.", "Import failed: file is not a valid Schätz it! export.")

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) runCatching { context.contentResolver.openOutputStream(uri)?.use { it.write(vm.repo.exportJson().toByteArray()) } }
            .onSuccess { message = okExport }.onFailure { message = it.message }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val text = runCatching { context.contentResolver.openInputStream(uri)?.use { it.readBytes().decodeToString() } }.getOrNull()
            message = if (text != null && vm.importData(text)) okImport else badImport
        }
    }

    ScreenScaffold(vm, tr("Einstellungen", "Settings")) {
        SectionTitle(tr("Sprache", "Language"))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChoiceChip("Deutsch", s.lang == Lang.DE, Modifier.weight(1f)) { vm.updateSettings { it.copy(lang = Lang.DE) } }
            ChoiceChip("English", s.lang == Lang.EN, Modifier.weight(1f)) { vm.updateSettings { it.copy(lang = Lang.EN) } }
            ChoiceChip(tr("System", "System"), s.lang == null, Modifier.weight(1f)) { vm.updateSettings { it.copy(lang = null) } }
        }

        SectionTitle(tr("Audio & Haptik", "Audio & haptics"))
        Panel(Modifier.fillMaxWidth(), padding = 12.dp) {
            LabeledSwitchRow(tr("Musik", "Music"), s.music) { v -> vm.updateSettings { it.copy(music = v) } }
            Text(tr("Musiklautstärke", "Music volume"), style = Type.small, color = p.muted)
            Slider(s.musicVolume, { v -> vm.updateSettings { it.copy(musicVolume = v) } }, enabled = s.music, colors = sliderColors,
                modifier = Modifier.semantics { contentDescription = "Music volume" })
            LabeledSwitchRow(tr("Soundeffekte", "Sound effects"), s.sfx) { v -> vm.updateSettings { it.copy(sfx = v) } }
            Text(tr("Effektlautstärke", "Effects volume"), style = Type.small, color = p.muted)
            Slider(s.sfxVolume, { v -> vm.updateSettings { it.copy(sfxVolume = v) } }, enabled = s.sfx, colors = sliderColors,
                modifier = Modifier.semantics { contentDescription = "Effects volume" })
            Text(tr("Gesamtlautstärke", "Master volume"), style = Type.small, color = p.muted)
            Slider(s.volume, { v -> vm.updateSettings { it.copy(volume = v) } }, colors = sliderColors, modifier = Modifier.semantics { contentDescription = "Master volume" })
            LabeledSwitchRow(tr("Vibration", "Haptics"), s.haptics) { v -> vm.updateSettings { it.copy(haptics = v) } }
        }

        SectionTitle(tr("Darstellung", "Appearance"))
        Panel(Modifier.fillMaxWidth(), padding = 12.dp) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoiceChip(tr("System", "System"), s.theme == ThemeMode.SYSTEM, Modifier.weight(1f)) { vm.updateSettings { it.copy(theme = ThemeMode.SYSTEM) } }
                ChoiceChip(tr("Hell", "Light"), s.theme == ThemeMode.LIGHT, Modifier.weight(1f)) { vm.updateSettings { it.copy(theme = ThemeMode.LIGHT) } }
                ChoiceChip(tr("Dunkel", "Dark"), s.theme == ThemeMode.DARK, Modifier.weight(1f)) { vm.updateSettings { it.copy(theme = ThemeMode.DARK) } }
            }
            LabeledSwitchRow(tr("Animationen reduzieren", "Reduce animations"), s.reduceMotion, tr("Kürzere, ruhigere Übergänge.", "Shorter, calmer transitions.")) { v -> vm.updateSettings { it.copy(reduceMotion = v) } }
            LabeledSwitchRow(tr("Übergabe-Bildschirm", "Pass-device screen"), s.passScreen, tr("Zwischen zwei Menschen am selben Gerät (empfohlen).", "Between two humans on the same device (recommended).")) { v -> vm.updateSettings { it.copy(passScreen = v) } }
        }

        SectionTitle(tr("Barrierefreiheit", "Accessibility"))
        Panel(Modifier.fillMaxWidth(), padding = 12.dp) {
            LabeledSwitchRow(tr("Alternative Steuerung", "Alternative controls"), s.altControls,
                tr("Tasten statt Wischgesten für alle Spielaktionen.", "Buttons instead of swipe gestures for all game actions.")) { v -> vm.updateSettings { it.copy(altControls = v) } }
            LabeledSwitchRow(tr("Große Bedienelemente", "Large touch targets"), s.largeTargets) { v -> vm.updateSettings { it.copy(largeTargets = v) } }
            Text(tr("Textgröße: ${(s.textScale * 100).roundToInt()} %", "Text size: ${(s.textScale * 100).roundToInt()} %"), style = Type.small, color = p.muted)
            Slider(s.textScale, { v -> vm.updateSettings { it.copy(textScale = (v * 20).roundToInt() / 20f) } }, valueRange = 0.85f..1.5f, colors = sliderColors,
                modifier = Modifier.semantics { contentDescription = "Text size" })
        }

        SectionTitle(tr("Profil", "Profile"))
        Panel(Modifier.fillMaxWidth(), padding = 12.dp) {
            OutlinedTextField(s.playerName, { v -> vm.updateSettings { it.copy(playerName = v.take(16)) } }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                label = { Text(tr("Dein Name", "Your name")) }, colors = fieldColors)
            Spacer(Modifier.height(6.dp))
            ColorPicker(s.playerColor.coerceIn(PlayerColors.indices), emptySet()) { c -> vm.updateSettings { it.copy(playerColor = c) } }
        }

        SectionTitle(tr("Standard-Kategorien", "Default categories"))
        CategoryPicker(s.defaultCategories) { c -> vm.updateSettings { it.copy(defaultCategories = c) } }

        SectionTitle(tr("Online-Server", "Online server"))
        Panel(Modifier.fillMaxWidth(), padding = 12.dp) {
            OutlinedTextField(server, { server = it.trim(); testResult = null }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                label = { Text(tr("Server-Adresse (z. B. 192.168.0.10:8080)", "Server address (e.g. 192.168.0.10:8080)")) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri), colors = fieldColors)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                GlossyButton(tr("Speichern", "Save"), Modifier.weight(1f), color = p.accent3, textColor = Color.White, height = 48.dp) { vm.updateSettings { it.copy(serverUrl = server) } }
                Spacer(Modifier.width(8.dp))
                GlossyButton(tr("Testen", "Test"), Modifier.weight(1f), enabled = server.isNotBlank() && !testing, color = p.surfaceHi, textColor = p.onSurface, height = 48.dp) {
                    testing = true
                    scope.launch { testResult = OnlineClient(scope, "test").testServer(server); testing = false }
                }
            }
            when {
                testing -> CircularProgressIndicator(color = p.accent3)
                testResult == true -> Text(tr("✓ Server erreichbar", "✓ Server reachable"), style = Type.smallBold, color = p.good)
                testResult == false -> Text(tr("✕ Server nicht erreichbar", "✕ Server unreachable"), style = Type.smallBold, color = p.bad)
            }
        }

        SectionTitle(tr("Daten", "Data"))
        Panel(Modifier.fillMaxWidth(), padding = 12.dp) {
            GlossyButton(tr("Daten exportieren", "Export data"), Modifier.fillMaxWidth(), color = p.surfaceHi, textColor = p.onSurface, height = 48.dp) { exportLauncher.launch("schaetzit-export.json") }
            Spacer(Modifier.height(8.dp))
            GlossyButton(tr("Daten importieren", "Import data"), Modifier.fillMaxWidth(), color = p.surfaceHi, textColor = p.onSurface, height = 48.dp) { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) }
            Spacer(Modifier.height(8.dp))
            GlossyButton(tr("Gespeichertes Spiel löschen", "Delete saved game"), Modifier.fillMaxWidth(), enabled = vm.repo.hasSavedGame(), color = p.surfaceHi, textColor = p.onSurface, height = 48.dp) { confirm = "save" }
            Spacer(Modifier.height(8.dp))
            GlossyButton(tr("Fragen-Wiederholungsschutz zurücksetzen", "Reset question repeat protection"), Modifier.fillMaxWidth(), color = p.surfaceHi, textColor = p.onSurface, height = 48.dp) { confirm = "recent" }
            Spacer(Modifier.height(8.dp))
            GlossyButton(tr("Statistiken zurücksetzen", "Reset statistics"), Modifier.fillMaxWidth(), color = p.bad, textColor = Color.White, height = 48.dp) { confirm = "stats" }
            Spacer(Modifier.height(8.dp))
            GlossyButton(tr("Einstellungen zurücksetzen", "Reset settings"), Modifier.fillMaxWidth(), color = p.bad, textColor = Color.White, height = 48.dp) { confirm = "settings" }
            message?.let { Text(it, style = Type.smallBold, color = p.accent3) }
        }

        SectionTitle(tr("Info", "Info"))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GlossyButton(tr("Spielregeln", "Rules"), Modifier.weight(1f), color = p.surfaceHi, textColor = p.onSurface, height = 48.dp) { vm.navigate(Screen.Rules) }
            GlossyButton(tr("Über & Lizenzen", "About & licences"), Modifier.weight(1f), color = p.surfaceHi, textColor = p.onSurface, height = 48.dp) { vm.navigate(Screen.About) }
        }
        Spacer(Modifier.height(24.dp))
    }

    confirm?.let { what ->
        ConfirmDialog(
            when (what) {
                "save" -> tr("Gespeichertes Spiel löschen?", "Delete saved game?")
                "recent" -> tr("Wiederholungsschutz zurücksetzen?", "Reset repeat protection?")
                "stats" -> tr("Alle Statistiken löschen?", "Delete all statistics?")
                else -> tr("Alle Einstellungen zurücksetzen?", "Reset all settings?")
            },
            tr("Das kann nicht rückgängig gemacht werden.", "This cannot be undone."),
            onConfirm = {
                when (what) {
                    "save" -> vm.repo.deleteSavedGame()
                    "recent" -> vm.repo.resetRecentQuestions()
                    "stats" -> vm.resetStats()
                    else -> { vm.updateSettings { de.schaetzit.app.data.Settings() }; server = "" }
                }
                confirm = null
            },
            onDismiss = { confirm = null },
        )
    }
}

// =============================================================== RULES

private data class RulePage(val title: String, val body: String, val demo: Int)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RulesScreen(vm: AppViewModel) {
    val p = LocalPalette.current
    val scope = rememberCoroutineScope()
    val pages = listOf(
        RulePage(tr("Ziel", "Goal"), tr(
            "Ordnet Runde für Runde neun Begriffe nach einer Eigenschaft (z. B. Gewicht oder Jahr). Wer gut schätzt, Fehler der anderen erkennt oder überzeugend blufft, sammelt die meisten Punkte. 2–5 Spieler.",
            "Round by round, sort nine items by a property (e.g. weight or year). Whoever estimates well, spots the others' mistakes or bluffs convincingly collects the most points. 2–5 players."), 0),
        RulePage(tr("Material", "Components"), tr(
            "Fragenstapel, Kartenhalter mit Kontrollfenster, Holzbalken, neun farbige Klötzchen und ein Pfeil-Feld. Jedes Klötzchen gehört zum Begriff mit derselben Farbe und demselben Symbol.",
            "Question stack, card holder with control window, wooden beam, nine coloured blocks and an arrow field. Each block belongs to the item with the same colour and symbol."), 0),
        RulePage(tr("Runde vorbereiten", "Preparing a round"), tr(
            "Wer die Runde beginnt, zieht die unterste Karte vom Stapel, dreht den Kartenhalter auf die Rückseite, schiebt die Karte von unten hinein, dreht ihn zurück, legt den Holzbalken auf das Kontrollfenster und schiebt die Karte hoch, bis Frage und die ersten zwei Begriffe zu sehen sind.",
            "The round's starter pulls the bottom card from the stack, turns the holder to its back, slides the card in from below, turns it back, covers the control window with the wooden beam and pushes the card up until the question and the first two items are visible."), 1),
        RulePage(tr("Erster Tipp", "First guess"), tr(
            "Der Beginner legt die beiden passenden Klötzchen in der vermuteten Reihenfolge auf das Pfeil-Feld. Es zählt nur die Reihenfolge, keine Werte.",
            "The starter places the two matching blocks on the arrow field in the order they believe is right. Only the order counts, not values."), 2),
        RulePage(tr("Durchwinken", "Wave through"), tr(
            "Hältst du die Reihe für richtig, sagst du „Alles korrekt!“ und schiebst die Karte weiter. Die Person vor dir bekommt 2 Punkte – auch wenn später ein Fehler auffällt – und du übernimmst die Verantwortung für die Reihe. Dann schätzt du den nächsten Begriff.",
            "If you think the row is right, say \"All correct!\" and push the card on. The previous player gets 2 points – even if a mistake shows up later – and you take over responsibility for the row. Then you estimate the next item."), 3),
        RulePage(tr("Anzweifeln", "Doubt"), tr(
            "Zweifelst du, ziehst du den Holzbalken weg. War die Reihe falsch: 1 Punkt für dich, du sortierst richtig. War sie korrekt: −1 Punkt für dich, 2 Punkte für die Person vor dir. Laut Originalregel schätzt du danach in jedem Fall den nächsten Begriff (die App folgt der Originalregel).",
            "If you doubt, pull the wooden beam away. If the row was wrong: 1 point for you and you sort it correctly. If it was correct: −1 point for you, 2 points for the previous player. According to the original rules you then estimate the next item in any case (the app follows the original rules)."), 4),
        RulePage(tr("Ein letztes Mal anzweifeln", "One last doubt"), tr(
            "Nach dem neunten Begriff darf die nächste Person noch einmal durchwinken (2 Punkte für die Person davor) oder anzweifeln. Die angezweifelte Person prüft heimlich („Gedrückt halten zum Ansehen“). Ist die Reihe korrekt: −1/+2. Ist sie falsch: 1 Punkt fürs Zweifeln, und man darf beliebig viele Klötzchen neu sortieren – stimmt die neue Reihe, gibt es einen weiteren Punkt.",
            "After the ninth item the next player may wave through once more (2 points for the previous player) or doubt. The doubted player checks secretly (\"hold to view\"). If the row is correct: −1/+2. If it is wrong: 1 point for doubting, and any number of blocks may be re-sorted – if the new row is correct, one more point."), 4),
        RulePage(tr("Rundenende & Spielende", "End of round & game"), tr(
            "Die Karte wird herausgezogen, die Werte werden angezeigt. Die Person links vom letzten Beginner startet die nächste Runde. Hat jeder einmal begonnen, endet das Spiel (mehr Durchgänge einstellbar). Die meisten Punkte gewinnen; bei Gleichstand teilen sich die Spieler den Sieg (die Tiebreak-Karte des Originals ist nicht umgesetzt).",
            "The card is pulled out and the values are shown. The player to the left of the last starter begins the next round. Once everyone has started a round, the game ends (more cycles configurable). Most points win; a tie means a shared victory (the original tie-break card is not implemented)."), 0),
        RulePage(tr("Gesten", "Gestures"), tr(
            "Karte vom Stapel nach oben ziehen · Kartenhalter seitlich wischen zum Drehen · Karte von unten einschieben · Holzbalken auf das Fenster ziehen bzw. wegziehen (= Zweifel) · Karte nach oben schieben (= „Alles korrekt!“) · Klötzchen auf das Pfeil-Feld ziehen oder schnippen · Klötzchen antippen zeigt den Begriff. In den Einstellungen gibt es eine alternative Steuerung mit Tasten.",
            "Drag the card up from the stack · swipe the holder sideways to turn it · slide the card in from below · drag the wooden beam onto or away from the window (= doubt) · push the card up (= \"All correct!\") · drag or flick blocks onto the arrow field · tap a block to see its item. The settings offer alternative button controls."), 2),
        RulePage(tr("Hinweise zur Umsetzung", "Implementation notes"), tr(
            "Die Regeln folgen der gedruckten Anleitung (moses. Verlag). Nicht geregelt ist, ob Punktestände unter null fallen können – einstellbar (Standard: nein). Bei der letzten Prüfung übernimmt die App das heimliche Nachsehen.",
            "The rules follow the printed rulebook (moses. Verlag). It does not specify whether scores can drop below zero – configurable (default: no). For the final check, the app performs the secret look-up."), 0),
    )
    val pager = rememberPagerState { pages.size }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconCircleButton(Icons.AutoMirrored.Filled.ArrowBack, tr("Zurück", "Back")) { vm.back() }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                ScreenTitle(tr("Spielregeln", "Rules"))
                StepIndicator(pages.size, pager.currentPage)
            }
            Text("${pager.currentPage + 1}/${pages.size}", style = Type.smallBold, color = p.muted)
        }
        Spacer(Modifier.height(12.dp))
        HorizontalPager(pager, Modifier.weight(1f).fillMaxWidth()) { i ->
            val page = pages[i]
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                Panel(Modifier.fillMaxWidth()) {
                    Text(page.title, style = Type.subheading, color = p.accent)
                    Spacer(Modifier.height(8.dp))
                    if (page.demo > 0) { MiniDemo(page.demo); Spacer(Modifier.height(10.dp)) }
                    Text(page.body, style = Type.body, color = p.onSurface)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GlossyButton(tr("Zurück", "Back"), Modifier.weight(1f), enabled = pager.currentPage > 0, color = p.surfaceHi, textColor = p.onSurface, icon = Icons.AutoMirrored.Filled.ArrowBack, height = 48.dp) {
                scope.launch { pager.animateScrollToPage(pager.currentPage - 1) }
            }
            GlossyButton(tr("Weiter", "Next"), Modifier.weight(1f), enabled = pager.currentPage < pages.size - 1, icon = Icons.AutoMirrored.Filled.ArrowForward, height = 48.dp) {
                scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
            }
        }
    }
}

/**
 * Small looping animation illustrating a rule step (1 = card slides up, 2 = blocks onto arrow field,
 * 3 = wave through, 4 = beam pulled away). Static when "reduce animations" is on.
 */
@Composable
private fun MiniDemo(kind: Int) {
    val p = LocalPalette.current
    val reduce = LocalReduceMotion.current
    val t = if (reduce) 1f else {
        val inf = rememberInfiniteTransition(label = "demo")
        inf.animateFloat(0f, 1f, infiniteRepeatable(tween(1800), RepeatMode.Reverse), label = "t").value
    }
    Box(Modifier.fillMaxWidth().height(110.dp), contentAlignment = Alignment.Center) {
        when (kind) {
            1 -> Canvas(Modifier.size(width = 120.dp, height = 100.dp)) {
                drawRoundRect(p.holder, cornerRadius = androidx.compose.ui.geometry.CornerRadius(16f))
                drawRoundRect(p.card, topLeft = Offset(size.width * 0.12f, size.height * (0.9f - 0.6f * t)), size = Size(size.width * 0.76f, size.height * 0.5f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f))
            }
            2 -> Row(verticalAlignment = Alignment.CenterVertically) {
                BlockView(BlockColor.CORAL, 40.dp, Modifier.offset(x = (30 * (1 - t)).dp, y = (-30 * (1 - t)).dp))
                Spacer(Modifier.width(10.dp))
                Text("→", style = Type.title, color = p.muted)
                Spacer(Modifier.width(10.dp))
                BlockView(BlockColor.SKY, 40.dp, Modifier.offset(x = (-30 * (1 - t)).dp, y = (-30 * (1 - t)).dp))
            }
            3 -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(tr("Alles korrekt!", "All correct!"), style = Type.heading, color = p.good, modifier = Modifier.offset(y = (-12 * t).dp))
                Text("+2", style = Type.title, color = p.accent3)
            }
            else -> Canvas(Modifier.size(width = 160.dp, height = 90.dp)) {
                drawRoundRect(p.card, cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f))
                drawRoundRect(p.wood, topLeft = Offset(size.width * 0.6f * t, size.height * 0.3f), size = Size(size.width, size.height * 0.4f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f))
            }
        }
    }
}

// =============================================================== ABOUT

@Composable
fun AboutScreen(vm: AppViewModel) {
    val p = LocalPalette.current
    ScreenScaffold(vm, tr("Über & Lizenzen", "About & licences")) {
        Panel(Modifier.fillMaxWidth()) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(BlockColor.CORAL, BlockColor.SUN, BlockColor.SKY).forEach { BlockView(it, 34.dp) }
            }
            Spacer(Modifier.height(8.dp))
            Text("Schätz it!", style = Type.title, color = p.accent)
            Text(tr("Version ", "Version ") + BuildConfig.VERSION_NAME + " (" + BuildConfig.VERSION_CODE + ")", style = Type.small, color = p.muted)
            Spacer(Modifier.height(8.dp))
            Text(
                tr("Eine digitale Umsetzung der Spielmechanik des Gesellschaftsspiels „Schätz it – if you can!“ (Autor: Ralf zur Linde, moses. Verlag). Diese App ist ein privates Projekt und steht in keiner Verbindung zum Verlag. Alle Grafiken, Sounds, Musik und Fragen wurden eigens erstellt; es werden keine Originalkarten, Logos oder Illustrationen verwendet. Der Name „Schätz it!“ ist ein Projektname – vor einer Veröffentlichung müssen Marken- und Nutzungsrechte geprüft werden.",
                   "A digital implementation of the game mechanics of the board game \"Schätz it – if you can!\" (designer: Ralf zur Linde, moses. Verlag). This app is a private project and not affiliated with the publisher. All graphics, sounds, music and questions were created for this app; no original cards, logos or illustrations are used. \"Schätz it!\" is a project name – trademark and usage rights must be checked before any release."),
                style = Type.body, color = p.onSurface,
            )
        }
        Spacer(Modifier.height(12.dp))
        Panel(Modifier.fillMaxWidth()) {
            Text(tr("Fragen-Datenbank", "Question database"), style = Type.heading, color = p.onSurface)
            Text(tr("${QuestionDatabase.all().size} Karten mit je 9–12 Begriffen (pro Runde werden 9 gezogen). Werte sind gerundete Referenzwerte mit Quellenangabe; alle Karten sind als „zu prüfen“ markiert, bis sie von Hand gegengeprüft wurden.",
                    "${QuestionDatabase.all().size} cards with 9–12 items each (9 are dealt per round). Values are rounded reference values with a source; all cards are marked \"needs review\" until checked by hand."), style = Type.body, color = p.muted)
        }
        Spacer(Modifier.height(12.dp))
        Panel(Modifier.fillMaxWidth()) {
            Text(tr("Datenschutz", "Privacy"), style = Type.heading, color = p.onSurface)
            Text(tr("Keine Werbung, kein Tracking, keine Konten. Spielstände und Statistiken bleiben auf dem Gerät. Nur im Online-Modus werden Name, Farbe, eine zufällige Geräte-ID und Spielzüge an den selbst eingetragenen Server gesendet.",
                    "No ads, no tracking, no accounts. Saves and statistics stay on the device. Only in online mode are name, colour, a random device ID and moves sent to the server you configured."), style = Type.body, color = p.muted)
        }
        Spacer(Modifier.height(12.dp))
        Panel(Modifier.fillMaxWidth()) {
            Text(tr("Open-Source-Lizenzen", "Open source licences"), style = Type.heading, color = p.onSurface)
            listOf(
                "Fredoka, Nunito" to "SIL Open Font License 1.1",
                "Jetpack Compose, AndroidX" to "Apache License 2.0",
                "Kotlin, kotlinx.coroutines, kotlinx.serialization" to "Apache License 2.0",
                "OkHttp" to "Apache License 2.0",
                "Ktor (Server)" to "Apache License 2.0",
                "Material Icons" to "Apache License 2.0",
            ).forEach { (lib, lic) ->
                Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                    Text(lib, style = Type.small, color = p.onSurface, modifier = Modifier.weight(1f))
                    Text(lic, style = Type.smallBold, color = p.muted)
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

// =============================================================== CATEGORIES

@Composable
fun CategoriesScreen(vm: AppViewModel) {
    val p = LocalPalette.current
    val lang = LocalLang.current
    val s by vm.settings.collectAsState()
    var difficulties by remember { mutableStateOf(setOf(1, 2, 3)) }
    var expanded by remember { mutableStateOf<String?>(null) }
    ScreenScaffold(vm, tr("Fragen-Kategorien", "Question categories")) {
        Text(tr("Wähle, welche Kategorien standardmäßig in neuen Spielen vorkommen. Tippe eine Karte an, um eine Beispielreihe zu sehen.",
                "Choose which categories are used by default in new games. Tap a card to see a sample row."), style = Type.body, color = p.muted)
        Spacer(Modifier.height(10.dp))
        CategoryPicker(s.defaultCategories) { c -> vm.updateSettings { it.copy(defaultCategories = c) } }
        Spacer(Modifier.height(8.dp))
        DifficultyPicker(difficulties) { difficulties = it }
        Spacer(Modifier.height(16.dp))
        val cards = QuestionDatabase.all().filter { it.category in s.defaultCategories && it.difficulty in difficulties }
        Text(tr("${cards.size} Karten in der Auswahl", "${cards.size} cards in selection"), style = Type.heading, color = p.onSurface)
        cards.forEach { q ->
            val open = expanded == q.id
            Panel(Modifier.fillMaxWidth().padding(vertical = 4.dp).animateContentSize().clickable { expanded = if (open) null else q.id }, padding = 12.dp) {
                Text(Format.categoryEmoji(q.category) + " " + Format.category(q.category, lang) + " · " + "★".repeat(q.difficulty), style = Type.smallBold, color = p.accent3)
                Text(q.question.get(lang), style = Type.bodyBold, color = p.onSurface)
                Text(q.from.get(lang) + " ⟷ " + q.to.get(lang), style = Type.small, color = p.muted)
                if (open) {
                    Spacer(Modifier.height(6.dp))
                    val order = q.correctOrder(q.items.indices.toList())
                    order.forEachIndexed { rank, idx ->
                        Text("${rank + 1}. " + q.items[idx].name.get(lang) + " – " + Format.value(q, idx, lang), style = Type.small, color = p.onSurface)
                    }
                    Text(tr("Quelle: ", "Source: ") + q.source.label(), style = Type.tiny, color = p.muted)
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
