package de.schaetzit.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import de.schaetzit.app.AppViewModel
import de.schaetzit.app.Screen
import de.schaetzit.app.data.AnimLevel
import de.schaetzit.app.data.AnimSettings
import de.schaetzit.app.data.BackgroundPattern
import de.schaetzit.app.data.CardLook
import de.schaetzit.app.data.DesignSettings
import de.schaetzit.app.data.DesignStyle
import de.schaetzit.app.data.PlaySettings
import de.schaetzit.app.data.Settings
import de.schaetzit.app.data.ThemeMode
import de.schaetzit.app.online.OnlineClient
import de.schaetzit.app.ui.components.BlockView
import de.schaetzit.app.ui.components.ChoiceChip
import de.schaetzit.app.ui.components.GlossyButton
import de.schaetzit.app.ui.components.IconCircleButton
import de.schaetzit.app.ui.components.LabeledSwitchRow
import de.schaetzit.app.ui.components.Panel
import de.schaetzit.app.ui.components.ScreenTitle
import de.schaetzit.app.ui.theme.AccentChoices
import de.schaetzit.app.ui.theme.BackgroundChoices
import de.schaetzit.app.ui.theme.LocalAnim
import de.schaetzit.app.ui.theme.LocalLook
import de.schaetzit.app.ui.theme.LocalPalette
import de.schaetzit.app.ui.theme.PlayerColors
import de.schaetzit.app.ui.theme.SchaetzTheme
import de.schaetzit.app.ui.theme.Type
import de.schaetzit.app.ui.theme.tr
import de.schaetzit.app.ui.components.AppBackground
import de.schaetzit.app.ui.theme.LocalLang
import de.schaetzit.core.model.BlockColor
import de.schaetzit.core.model.Lang
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** The five tabs of the settings (spec V3, part 10). */
enum class SettingsTab { GENERAL, DESIGN, ANIMATION, GAME, AUDIO }

@Composable
fun SettingsScreen(vm: AppViewModel, initialTab: SettingsTab = SettingsTab.GENERAL) {
    val p = LocalPalette.current
    val anim = LocalAnim.current
    var tab by rememberSaveable { mutableStateOf(initialTab) }
    Column(Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconCircleButton(Icons.AutoMirrored.Filled.ArrowBack, tr("Zurück", "Back")) { vm.back() }
            Spacer(Modifier.width(12.dp))
            ScreenTitle(tr("Einstellungen", "Settings"))
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            SettingsTab.entries.forEach { t ->
                ChoiceChip(tabName(t), tab == t, Modifier.semantics { contentDescription = "tab_" + t.name.lowercase() }) { tab = t; vm.sound.play(de.schaetzit.app.audio.Sfx.TICK) }
            }
        }
        Spacer(Modifier.height(8.dp))
        AnimatedContent(
            targetState = tab,
            transitionSpec = {
                if (!anim.pages) fadeIn(tween(anim.ms(80))) togetherWith fadeOut(tween(anim.ms(80)))
                else {
                    val dir = if (targetState.ordinal > initialState.ordinal) 1 else -1
                    (slideInHorizontally(tween(anim.ms(300))) { it / 4 * dir } + fadeIn(tween(anim.ms(250)))) togetherWith
                        (slideOutHorizontally(tween(anim.ms(300))) { -it / 6 * dir } + fadeOut(tween(anim.ms(200))))
                }
            },
            modifier = Modifier.weight(1f).fillMaxWidth(), label = "settingsTab",
        ) { t ->
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).widthIn(max = 720.dp)) {
                when (t) {
                    SettingsTab.GENERAL -> GeneralTab(vm)
                    SettingsTab.DESIGN -> DesignTab(vm)
                    SettingsTab.ANIMATION -> AnimationTab(vm)
                    SettingsTab.GAME -> GameTab(vm)
                    SettingsTab.AUDIO -> AudioTab(vm)
                }
                Spacer(Modifier.height(28.dp))
            }
        }
    }
}

@Composable
fun tabName(t: SettingsTab) = when (t) {
    SettingsTab.GENERAL -> tr("Allgemein", "General")
    SettingsTab.DESIGN -> tr("Design", "Design")
    SettingsTab.ANIMATION -> tr("Animationen", "Animations")
    SettingsTab.GAME -> tr("Spiel", "Game")
    SettingsTab.AUDIO -> tr("Audio & Haptik", "Audio & haptics")
}

@Composable
private fun sliderColors() = SliderDefaults.colors(thumbColor = LocalPalette.current.accent, activeTrackColor = LocalPalette.current.accent3)

@Composable
private fun SliderRow(label: String, value: Float, range: ClosedFloatingPointRange<Float>, valueText: String, enabled: Boolean = true, onChange: (Float) -> Unit) {
    val p = LocalPalette.current
    Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = Type.small, color = p.muted, modifier = Modifier.weight(1f))
        Text(valueText, style = Type.smallBold, color = p.onSurface)
    }
    Slider(value, onChange, valueRange = range, enabled = enabled, colors = sliderColors(), modifier = Modifier.semantics { contentDescription = label })
}

// =============================================================== GENERAL

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GeneralTab(vm: AppViewModel) {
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

    SectionTitle(tr("Sprache", "Language"))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ChoiceChip("Deutsch", s.lang == Lang.DE, Modifier.weight(1f)) { vm.updateSettings { it.copy(lang = Lang.DE) } }
        ChoiceChip("English", s.lang == Lang.EN, Modifier.weight(1f)) { vm.updateSettings { it.copy(lang = Lang.EN) } }
        ChoiceChip(tr("System", "System"), s.lang == null, Modifier.weight(1f)) { vm.updateSettings { it.copy(lang = null) } }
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

    SectionTitle(tr("Bedienung & Barrierefreiheit", "Controls & accessibility"))
    Panel(Modifier.fillMaxWidth(), padding = 12.dp) {
        LabeledSwitchRow(tr("Alternative Steuerung", "Alternative controls"), s.altControls,
            tr("Tasten statt Wischgesten für alle Spielaktionen.", "Buttons instead of swipe gestures for all game actions.")) { v -> vm.updateSettings { it.copy(altControls = v) } }
        LabeledSwitchRow(tr("Große Bedienelemente", "Large touch targets"), s.largeTargets) { v -> vm.updateSettings { it.copy(largeTargets = v) } }
        SliderRow(tr("Textgröße", "Text size"), s.textScale, 0.85f..1.5f, "${(s.textScale * 100).roundToInt()} %") { v -> vm.updateSettings { it.copy(textScale = (v * 20).roundToInt() / 20f) } }
    }

    SectionTitle(tr("Online-Server", "Online server"))
    Panel(Modifier.fillMaxWidth(), padding = 12.dp) {
        OutlinedTextField(server, { server = it.trim(); testResult = null }, singleLine = true, modifier = Modifier.fillMaxWidth(),
            label = { Text(tr("Server-Adresse (z. B. 192.168.0.10:8080)", "Server address (e.g. 192.168.0.10:8080)")) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri), colors = fieldColors)
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            GlossyButton(tr("Speichern", "Save"), Modifier.weight(1f), color = p.accent3, height = 46.dp) { vm.updateSettings { it.copy(serverUrl = server) } }
            Spacer(Modifier.width(8.dp))
            GlossyButton(tr("Testen", "Test"), Modifier.weight(1f), enabled = server.isNotBlank() && !testing, color = p.surfaceHi, textColor = p.onSurface, height = 46.dp) {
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

    SectionTitle(tr("Datenverwaltung", "Data management"))
    Panel(Modifier.fillMaxWidth(), padding = 12.dp) {
        GlossyButton(tr("Daten exportieren", "Export data"), Modifier.fillMaxWidth(), color = p.surfaceHi, textColor = p.onSurface, height = 46.dp) { exportLauncher.launch("schaetzit-export.json") }
        Spacer(Modifier.height(8.dp))
        GlossyButton(tr("Daten importieren", "Import data"), Modifier.fillMaxWidth(), color = p.surfaceHi, textColor = p.onSurface, height = 46.dp) { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) }
        Spacer(Modifier.height(8.dp))
        GlossyButton(tr("Gespeichertes Spiel löschen", "Delete saved game"), Modifier.fillMaxWidth(), enabled = vm.repo.hasSavedGame(), color = p.surfaceHi, textColor = p.onSurface, height = 46.dp) { confirm = "save" }
        Spacer(Modifier.height(8.dp))
        GlossyButton(tr("Fragen-Wiederholungsschutz zurücksetzen", "Reset question repeat protection"), Modifier.fillMaxWidth(), color = p.surfaceHi, textColor = p.onSurface, height = 46.dp) { confirm = "recent" }
        Spacer(Modifier.height(8.dp))
        GlossyButton(tr("Statistiken zurücksetzen", "Reset statistics"), Modifier.fillMaxWidth(), color = p.bad, height = 46.dp) { confirm = "stats" }
        Spacer(Modifier.height(8.dp))
        GlossyButton(tr("Alle Einstellungen zurücksetzen", "Reset all settings"), Modifier.fillMaxWidth(), color = p.bad, height = 46.dp) { confirm = "settings" }
        message?.let { Text(it, style = Type.smallBold, color = p.accent3) }
    }

    SectionTitle(tr("Info", "Info"))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        GlossyButton(tr("Spielregeln", "Rules"), Modifier.weight(1f), color = p.surfaceHi, textColor = p.onSurface, height = 46.dp) { vm.navigate(Screen.Rules) }
        GlossyButton(tr("Über & Lizenzen", "About & licences"), Modifier.weight(1f), color = p.surfaceHi, textColor = p.onSurface, height = 46.dp) { vm.navigate(Screen.About) }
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
                    else -> { vm.updateSettings { Settings() }; server = "" }
                }
                confirm = null
            },
            onDismiss = { confirm = null },
        )
    }
}

// =============================================================== DESIGN

@Composable
private fun styleName(st: DesignStyle) = when (st) {
    DesignStyle.GLASS -> tr("Premium Glas", "Premium glass")
    DesignStyle.PARTY -> tr("Bunte Party", "Colourful party")
    DesignStyle.MINIMAL -> tr("Minimal", "Minimal")
}

@Composable
private fun styleInfo(st: DesignStyle) = when (st) {
    DesignStyle.GLASS -> tr("Schwarz & Anthrazit, Glasflächen, weiche Unschärfe, dezente Lichtreflexe.", "Black & anthracite, glass panels, soft blur, subtle reflections.")
    DesignStyle.PARTY -> tr("Lebendige Farben, plastische 3D-Teile, Glanz und fröhliche Atmosphäre.", "Vivid colours, plastic 3D parts, gloss and a cheerful mood.")
    DesignStyle.MINIMAL -> tr("Schwarz-Weiß, Punktraster, technische Schrift, feine Linien.", "Black & white, dot grid, technical type, fine lines.")
}

/** Small live sample of the current design: background, panel, button, chips, blocks. */
@Composable
fun DesignPreview(modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    val look = LocalLook.current
    Box(modifier.clip(RoundedCornerShape((18 * look.corners).dp)).border(1.dp, p.onSurface.copy(alpha = 0.15f), RoundedCornerShape((18 * look.corners).dp))) {
        AppBackground {
            Column(Modifier.padding(12.dp)) {
                Text(tr("Vorschau", "Preview"), style = Type.heading, color = p.onSurface)
                Spacer(Modifier.height(6.dp))
                Panel(Modifier.fillMaxWidth(), padding = 10.dp) {
                    Text(tr("Wie schwer ist das Tier?", "How heavy is the animal?"), style = Type.bodyBold, color = p.onSurface)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(BlockColor.CORAL, BlockColor.SUN, BlockColor.TURQUOISE, BlockColor.SKY, BlockColor.VIOLET).forEachIndexed { i, b -> BlockView(b, 32.dp, glow = i == 2) }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    GlossyButton(tr("Spielen", "Play"), Modifier.weight(1f), height = 44.dp) {}
                    ChoiceChip(tr("An", "On"), true) {}
                    ChoiceChip(tr("Aus", "Off"), false) {}
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DesignTab(vm: AppViewModel) {
    val p = LocalPalette.current
    val s by vm.settings.collectAsState()
    val d = s.design
    fun upd(f: (DesignSettings) -> DesignSettings) = vm.updateSettings { it.copy(design = f(it.design)) }

    DesignPreview(Modifier.fillMaxWidth().padding(top = 4.dp).testTagSafe("design_preview"))

    SectionTitle(tr("Designwelt", "Design world"))
    DesignStyle.entries.forEach { st ->
        val sel = d.style == st
        Panel(Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { upd { it.copy(style = st) }; vm.sound.play(de.schaetzit.app.audio.Sfx.TICK) }, padding = 12.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // a miniature of the world, rendered with its own theme
                Box(Modifier.size(width = 86.dp, height = 64.dp)) {
                    SchaetzTheme(dark = p.dark, lang = LocalLang.current, design = d.copy(style = st, accent = null, background = null, cardLook = CardLook.STYLE, pattern = BackgroundPattern.STYLE), anim = AnimSettings(level = AnimLevel.REDUCED)) {
                        MiniWorld()
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(styleName(st), style = Type.bodyBold, color = p.onSurface)
                    Text(styleInfo(st), style = Type.small, color = p.muted)
                }
                if (sel) Text("✓", style = Type.title, color = p.accent3)
            }
        }
    }

    SectionTitle(tr("Erscheinungsbild", "Appearance"))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ChoiceChip(tr("System", "System"), s.theme == ThemeMode.SYSTEM, Modifier.weight(1f)) { vm.updateSettings { it.copy(theme = ThemeMode.SYSTEM) } }
        ChoiceChip(tr("Hell", "Light"), s.theme == ThemeMode.LIGHT, Modifier.weight(1f)) { vm.updateSettings { it.copy(theme = ThemeMode.LIGHT) } }
        ChoiceChip(tr("Dunkel", "Dark"), s.theme == ThemeMode.DARK, Modifier.weight(1f)) { vm.updateSettings { it.copy(theme = ThemeMode.DARK) } }
    }
    if (d.background != null) Text(tr("Hinweis: Mit eigener Hintergrundfarbe richtet sich Hell/Dunkel nach dieser Farbe.", "Note: with a custom background colour, light/dark follows that colour."), style = Type.tiny, color = p.muted)

    SectionTitle(tr("Akzentfarbe", "Accent colour"))
    Swatches(AccentChoices, d.accent) { c -> upd { it.copy(accent = c) } }

    SectionTitle(tr("Hintergrundfarbe", "Background colour"))
    Swatches(BackgroundChoices, d.background) { c -> upd { it.copy(background = c) } }

    SectionTitle(tr("Hintergrundgestaltung", "Background style"))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        BackgroundPattern.entries.forEach { bp ->
            ChoiceChip(when (bp) {
                BackgroundPattern.STYLE -> tr("Passend zum Design", "Design default")
                BackgroundPattern.PLAIN -> tr("Einfarbig", "Plain")
                BackgroundPattern.GRADIENT -> tr("Verlauf", "Gradient")
                BackgroundPattern.GLOW -> tr("Lichter", "Lights")
                BackgroundPattern.DOTS -> tr("Punktraster", "Dot grid")
                BackgroundPattern.GRID -> tr("Linienraster", "Line grid")
            }, d.pattern == bp) { upd { it.copy(pattern = bp) } }
        }
    }
    Spacer(Modifier.height(4.dp))
    LabeledSwitchRow(tr("Partikel im Hintergrund", "Background particles"), d.particles, tr("Langsam schwebende Lichtpunkte.", "Slowly floating specks of light.")) { v -> upd { it.copy(particles = v) } }

    SectionTitle(tr("Karten & Spielteile", "Cards & pieces"))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        CardLook.entries.forEach { cl ->
            ChoiceChip(when (cl) {
                CardLook.STYLE -> tr("Passend zum Design", "Design default")
                CardLook.PLASTIC -> tr("Plastisch", "Plastic")
                CardLook.GLASS -> tr("Glas", "Glass")
                CardLook.FLAT -> tr("Flach", "Flat")
                CardLook.OUTLINE -> tr("Kontur", "Outline")
            }, d.cardLook == cl) { upd { it.copy(cardLook = cl) } }
        }
    }

    SectionTitle(tr("Feinabstimmung", "Fine tuning"))
    Panel(Modifier.fillMaxWidth(), padding = 12.dp) {
        SliderRow(tr("Deckkraft / Transparenz", "Opacity / transparency"), d.opacity, 0.35f..1f, "${(d.opacity * 100).roundToInt()} %") { v -> upd { it.copy(opacity = v) } }
        SliderRow(tr("Glas-Effekte", "Glass effects"), d.glass, 0f..1f, "${(d.glass * 100).roundToInt()} %") { v -> upd { it.copy(glass = v) } }
        SliderRow(tr("Schattenstärke", "Shadow strength"), d.shadow, 0f..2f, "${(d.shadow * 100).roundToInt()} %") { v -> upd { it.copy(shadow = v) } }
        SliderRow(tr("Rundungen", "Corner rounding"), d.corners, 0.25f..1.6f, "${(d.corners * 100).roundToInt()} %") { v -> upd { it.copy(corners = v) } }
        SliderRow(tr("Helligkeit", "Brightness"), d.brightness, 0.8f..1.2f, "${(d.brightness * 100).roundToInt()} %") { v -> upd { it.copy(brightness = v) } }
    }
    Spacer(Modifier.height(10.dp))
    GlossyButton(tr("Design-Einstellungen zurücksetzen", "Reset design settings"), Modifier.fillMaxWidth(), color = p.surfaceHi, textColor = p.onSurface, height = 46.dp) {
        upd { DesignSettings(style = it.style) }
    }
}

/** Miniature of a design world for the selection list. */
@Composable
private fun MiniWorld() {
    val p = LocalPalette.current
    val look = LocalLook.current
    Box(Modifier.fillMaxSize().clip(RoundedCornerShape((12 * look.corners).dp))) {
        AppBackground {
            Column(Modifier.padding(6.dp)) {
                Box(Modifier.fillMaxWidth().height(22.dp).clip(RoundedCornerShape((8 * look.corners).dp)).background(p.surface.copy(alpha = look.panelAlpha))
                    .border(1.dp, p.onSurface.copy(alpha = 0.12f), RoundedCornerShape((8 * look.corners).dp)))
                Spacer(Modifier.height(5.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    listOf(BlockColor.CORAL, BlockColor.SUN, BlockColor.SKY).forEach { BlockView(it, 18.dp) }
                }
                Spacer(Modifier.height(4.dp))
                Box(Modifier.fillMaxWidth(0.7f).height(8.dp).clip(RoundedCornerShape((4 * look.corners).dp)).background(p.accent))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Swatches(choices: List<Long?>, selected: Long?, onPick: (Long?) -> Unit) {
    val p = LocalPalette.current
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        choices.forEach { c ->
            val sel = c == selected
            Box(
                Modifier.size(42.dp).clip(CircleShape)
                    .background(if (c == null) p.surface else Color(c))
                    .border(if (sel) 3.dp else 1.dp, if (sel) p.accent3 else p.onSurface.copy(alpha = 0.25f), CircleShape)
                    .clickable { onPick(c) }
                    .semantics { contentDescription = if (c == null) "default" else "#" + java.lang.Long.toHexString(c) },
                contentAlignment = Alignment.Center,
            ) {
                if (c == null) Text("A", style = Type.smallBold, color = p.onSurface)
                else if (sel) Text("✓", style = Type.bodyBold, color = de.schaetzit.app.ui.theme.onColor(Color(c)))
            }
        }
    }
}

private fun Modifier.testTagSafe(tag: String) = this.then(Modifier.semantics { contentDescription = tag })

// =============================================================== ANIMATION

@Composable
private fun AnimationTab(vm: AppViewModel) {
    val p = LocalPalette.current
    val s by vm.settings.collectAsState()
    val a = s.anim
    fun upd(f: (AnimSettings) -> AnimSettings) = vm.updateSettings { it.copy(anim = f(it.anim)) }

    AnimationPreview(Modifier.fillMaxWidth().height(110.dp))

    SectionTitle(tr("Animationsstufe", "Animation level"))
    AnimLevel.entries.forEach { lv ->
        val sel = a.level == lv
        Panel(Modifier.fillMaxWidth().padding(vertical = 3.dp).clickable { upd { it.copy(level = lv) } }, padding = 12.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(levelTitle(lv), style = Type.bodyBold, color = p.onSurface)
                    Text(levelInfo(lv), style = Type.small, color = p.muted)
                }
                if (sel) Text("✓", style = Type.title, color = p.accent3)
            }
        }
    }

    SectionTitle(tr("Geschwindigkeit", "Speed"))
    Panel(Modifier.fillMaxWidth(), padding = 12.dp) {
        SliderRow(tr("Animationsgeschwindigkeit", "Animation speed"), a.speed, 0.5f..2f, "${(a.speed * 100).roundToInt()} %") { v -> upd { it.copy(speed = (v * 10).roundToInt() / 10f) } }
    }

    SectionTitle(tr("Einzelne Effekte", "Individual effects"))
    Panel(Modifier.fillMaxWidth(), padding = 12.dp) {
        LabeledSwitchRow(tr("Kartenanimationen", "Card animations"), a.cards, tr("Karten und Klötzchen federn, gleiten, rasten ein.", "Cards and blocks bounce, glide and snap.")) { v -> upd { it.copy(cards = v) } }
        LabeledSwitchRow(tr("Spielbrettanimationen", "Board animations"), a.board, tr("Drehung des Kartenhalters mit Tiefenwirkung.", "Holder rotation with depth.")) { v -> upd { it.copy(board = v) } }
        LabeledSwitchRow(tr("Intro-Animation", "Intro animation"), a.intro) { v -> upd { it.copy(intro = v) } }
        LabeledSwitchRow(tr("Seitenübergänge", "Page transitions"), a.pages) { v -> upd { it.copy(pages = v) } }
        LabeledSwitchRow(tr("Partikeleffekte", "Particle effects"), a.particles) { v -> upd { it.copy(particles = v) } }
        LabeledSwitchRow(tr("Siegereffekte", "Victory effects"), a.victory, tr("Konfetti, Niederlagen-Animation.", "Confetti, defeat animation.")) { v -> upd { it.copy(victory = v) } }
        LabeledSwitchRow(tr("Sortieranimationen", "Sorting animations"), a.sorting) { v -> upd { it.copy(sorting = v) } }
        LabeledSwitchRow(tr("Haptisches Feedback", "Haptic feedback"), s.haptics) { v -> vm.updateSettings { it.copy(haptics = v) } }
    }
    if (a.level == AnimLevel.REDUCED) Text(tr("Bei „Reduziert“ sind Bewegungen auf kurze Überblendungen beschränkt; Partikel sind aus.",
        "With \"Reduced\" movements are limited to short fades; particles are off."), style = Type.small, color = p.muted, modifier = Modifier.padding(top = 6.dp))
}

@Composable
fun levelTitle(l: AnimLevel) = when (l) {
    AnimLevel.REDUCED -> tr("Reduziert", "Reduced")
    AnimLevel.NORMAL -> tr("Normal", "Normal")
    AnimLevel.RICH -> tr("Ausführlich", "Rich")
    AnimLevel.MAX -> tr("Maximum", "Maximum")
}

@Composable
private fun levelInfo(l: AnimLevel) = when (l) {
    AnimLevel.REDUCED -> tr("Sehr wenige Animationen, nur notwendige Übergänge, schnelle Bedienung.", "Very few animations, only necessary transitions, fast use.")
    AnimLevel.NORMAL -> tr("Dezente Animationen und flüssige Übergänge.", "Subtle animations and smooth transitions.")
    AnimLevel.RICH -> tr("Mehr Bewegung: Überschwingen, Lichtreflexe, Einrast-Wellen.", "More movement: overshoot, light sweeps, snap ripples.")
    AnimLevel.MAX -> tr("Alle Effekte: doppelte Partikel, Tiefenwirkung, aufwendige Übergänge.", "All effects: double particles, depth, elaborate transitions.")
}

/** A block that keeps dropping onto a line – shows level and speed live. */
@Composable
private fun AnimationPreview(modifier: Modifier) {
    val p = LocalPalette.current
    val anim = LocalAnim.current
    val y = remember { Animatable(0f) }
    val squash = remember { Animatable(1f) }
    LaunchedEffect(anim) {
        while (true) {
            y.snapTo(0f); squash.snapTo(1f)
            if (anim.reduced) { y.snapTo(1f); delay(1200); continue }
            y.animateTo(1f, if (anim.rich) spring(0.45f, 200f * anim.s.speed) else spring(0.75f, 220f * anim.s.speed))
            if (anim.cards) { squash.snapTo(if (anim.rich) 1.2f else 1.1f); squash.animateTo(1f, spring(0.35f, 500f)) }
            delay((900 / anim.s.speed).toLong())
        }
    }
    Panel(modifier, padding = 10.dp) {
        Box(Modifier.fillMaxSize()) {
            Canvas(Modifier.fillMaxSize()) { drawLine(p.muted.copy(alpha = 0.5f), Offset(0f, size.height * 0.92f), Offset(size.width, size.height * 0.92f), 2f) }
            BlockView(BlockColor.SKY, 40.dp, Modifier.align(Alignment.TopCenter).offset(y = (y.value * 46).dp)
                .graphicsLayer { scaleY = squash.value; scaleX = 2f - squash.value })
            Text(levelTitle(anim.level), style = Type.tiny, color = p.muted, modifier = Modifier.align(Alignment.TopStart))
        }
    }
}

// =============================================================== GAME

@Composable
private fun GameTab(vm: AppViewModel) {
    val p = LocalPalette.current
    val s by vm.settings.collectAsState()
    val g = s.play
    fun upd(f: (PlaySettings) -> PlaySettings) = vm.updateSettings { it.copy(play = f(it.play)) }

    SectionTitle(tr("Sortierung", "Sorting"))
    Panel(Modifier.fillMaxWidth(), padding = 12.dp) {
        LabeledSwitchRow(tr("Automatische Sortierung", "Automatic sorting"), g.autoSort,
            tr("Klötzchen gleiten von selbst in die richtige Reihenfolge – nur wenn die Reihenfolge schon feststeht: nach berechtigtem Zweifel (Fenster offen) und bei der Auflösung. Deine eigenen Schätzungen bleiben immer deine Entscheidung.",
               "Blocks glide into the correct order by themselves – only when the order is already decided: after a justified doubt (window open) and in the solution. Your own estimates always stay your decision.")) { v -> upd { it.copy(autoSort = v) } }
        LabeledSwitchRow(tr("Sortieranimation", "Sorting animation"), g.sortAnimation, tr("Aus: Klötzchen springen sofort an ihren Platz.", "Off: blocks jump to their place immediately."), ) { v -> upd { it.copy(sortAnimation = v) } }
        // stepMillis 900 (slow) .. 150 (fast) shown as speed
        val speed = (900 - g.sortStepMillis) / 750f
        SliderRow(tr("Sortiergeschwindigkeit", "Sorting speed"), speed, 0f..1f, when { speed < 0.34f -> tr("langsam", "slow"); speed < 0.67f -> tr("mittel", "medium"); else -> tr("schnell", "fast") },
            enabled = g.sortAnimation) { v -> upd { it.copy(sortStepMillis = (900 - v * 750).roundToInt()) } }
        LabeledSwitchRow(tr("Bestätigung automatischer Aktionen", "Confirm automatic actions"), g.confirmAuto,
            tr("Vor dem automatischen Sortieren erscheint eine Taste, statt sofort zu sortieren.", "A button appears before sorting automatically instead of sorting right away.")) { v -> upd { it.copy(confirmAuto = v) } }
    }

    SectionTitle(tr("Manuelles Sortieren & Hilfen", "Manual sorting & aids"))
    Panel(Modifier.fillMaxWidth(), padding = 12.dp) {
        LabeledSwitchRow(tr("Automatisches Einrasten", "Automatic snapping"), g.autoSnap,
            tr("Die Reihe macht beim Ziehen Platz, das Klötzchen rastet magnetisch ein.", "The row makes room while dragging, the block snaps magnetically.")) { v -> upd { it.copy(autoSnap = v) } }
        LabeledSwitchRow(tr("Hilfslinien", "Guide lines"), g.guideLines, tr("Gestrichelte Linien zwischen den Plätzen auf dem Pfeil-Feld.", "Dashed lines between the slots on the arrow field.")) { v -> upd { it.copy(guideLines = v) } }
        LabeledSwitchRow(tr("Positionshinweise", "Position hints"), g.positionHints, tr("Markierung und Punkte zeigen beim Ziehen alle möglichen Plätze.", "Marker and dots show all possible slots while dragging.")) { v -> upd { it.copy(positionHints = v) } }
    }

    SectionTitle(tr("Spielverhalten", "Game behaviour"))
    Panel(Modifier.fillMaxWidth(), padding = 12.dp) {
        LabeledSwitchRow(tr("Übergabe-Bildschirm", "Pass-device screen"), s.passScreen, tr("Zwischen zwei Menschen am selben Gerät (empfohlen).", "Between two humans on the same device (recommended).")) { v -> vm.updateSettings { it.copy(passScreen = v) } }
    }
    Spacer(Modifier.height(8.dp))
    GlossyButton(tr("Spiel-Einstellungen zurücksetzen", "Reset game settings"), Modifier.fillMaxWidth(), color = p.surfaceHi, textColor = p.onSurface, height = 46.dp) { upd { PlaySettings() } }
}

// =============================================================== AUDIO

@Composable
private fun AudioTab(vm: AppViewModel) {
    val s by vm.settings.collectAsState()
    SectionTitle(tr("Musik", "Music"))
    Panel(Modifier.fillMaxWidth(), padding = 12.dp) {
        LabeledSwitchRow(tr("Musik", "Music"), s.music) { v -> vm.updateSettings { it.copy(music = v) } }
        SliderRow(tr("Musiklautstärke", "Music volume"), s.musicVolume, 0f..1f, "${(s.musicVolume * 100).roundToInt()} %", enabled = s.music) { v -> vm.updateSettings { it.copy(musicVolume = v) } }
    }
    SectionTitle(tr("Soundeffekte", "Sound effects"))
    Panel(Modifier.fillMaxWidth(), padding = 12.dp) {
        LabeledSwitchRow(tr("Soundeffekte", "Sound effects"), s.sfx) { v -> vm.updateSettings { it.copy(sfx = v) } }
        SliderRow(tr("Effektlautstärke", "Effects volume"), s.sfxVolume, 0f..1f, "${(s.sfxVolume * 100).roundToInt()} %", enabled = s.sfx) { v -> vm.updateSettings { it.copy(sfxVolume = v) } }
    }
    SectionTitle(tr("Lautstärke", "Volume"))
    Panel(Modifier.fillMaxWidth(), padding = 12.dp) {
        SliderRow(tr("Gesamtlautstärke", "Master volume"), s.volume, 0f..1f, "${(s.volume * 100).roundToInt()} %") { v -> vm.updateSettings { it.copy(volume = v) } }
    }
    SectionTitle(tr("Vibration", "Vibration"))
    Panel(Modifier.fillMaxWidth(), padding = 12.dp) {
        LabeledSwitchRow(tr("Vibration / haptisches Feedback", "Vibration / haptic feedback"), s.haptics) { v -> vm.updateSettings { it.copy(haptics = v) } }
    }
}
