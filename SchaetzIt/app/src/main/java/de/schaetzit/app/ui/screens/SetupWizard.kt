package de.schaetzit.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import de.schaetzit.app.AppViewModel
import de.schaetzit.app.Screen
import de.schaetzit.app.ui.board.Format
import de.schaetzit.app.ui.components.ChoiceChip
import de.schaetzit.app.ui.components.ColorDot
import de.schaetzit.app.ui.components.GlossyButton
import de.schaetzit.app.ui.components.IconCircleButton
import de.schaetzit.app.ui.components.LabeledSwitchRow
import de.schaetzit.app.ui.components.Panel
import de.schaetzit.app.ui.components.ScreenTitle
import de.schaetzit.app.ui.components.StepIndicator
import de.schaetzit.app.ui.theme.LocalLang
import de.schaetzit.app.ui.theme.LocalPalette
import de.schaetzit.app.ui.theme.LocalReduceMotion
import de.schaetzit.app.ui.theme.PlayerColorNames
import de.schaetzit.app.ui.theme.PlayerColors
import de.schaetzit.app.ui.theme.Type
import de.schaetzit.app.ui.theme.playerColor
import de.schaetzit.app.ui.theme.tr
import de.schaetzit.core.ai.AiPersonas
import de.schaetzit.core.engine.GameEngine
import de.schaetzit.core.model.AiLevel
import de.schaetzit.core.model.Category
import de.schaetzit.core.model.GameConfig
import de.schaetzit.core.model.Lang
import de.schaetzit.core.model.Player
import de.schaetzit.core.model.PlayerKind
import de.schaetzit.core.model.RuleConfig
import de.schaetzit.core.questions.QuestionDatabase
import de.schaetzit.core.stats.GameMode
import kotlin.random.Random

/** Wizard state (kept in the view model scope of this screen; survives rotation because the activity handles config changes). */
class WizardState(vm: AppViewModel, initialMode: GameMode?, overview: Boolean) {
    private val s = vm.settings.value
    var step by mutableStateOf(if (overview) 7 else if (initialMode != null) 1 else 0)
    var mode by mutableStateOf(initialMode ?: s.lastMode)
    val humans = mutableStateListOf<Player>()
    val ais = mutableStateListOf<Player>()
    var categories by mutableStateOf(s.defaultCategories)
    var difficulties by mutableStateOf(s.lastDifficulties)
    var rules by mutableStateOf(s.lastRules)
    var randomStarter by mutableStateOf(true)
    var starter by mutableStateOf(0)

    init { reset(vm, keepLast = true) }

    fun reset(vm: AppViewModel, keepLast: Boolean) {
        humans.clear(); ais.clear()
        val de = vm.lang == Lang.DE
        val me = s.playerName.ifBlank { if (de) "Spieler 1" else "Player 1" }
        when (mode) {
            GameMode.AI -> {
                humans += Player("h0", me, s.playerColor)
                val last = if (keepLast) s.lastAiPlayers else emptyList()
                if (last.isNotEmpty()) last.take(4).forEach { ais += it }
                else AiPersonas.all.take(s.lastAiCount.coerceIn(1, 4)).forEach { per -> ais += Player("ai-" + per.id, per.name, nextFreeColor(), PlayerKind.AI, per.id, s.lastAiLevel) }
                fixColors()
            }
            GameMode.LOCAL -> {
                val last = if (keepLast) s.lastLocalPlayers else emptyList()
                if (last.size >= 2) last.take(5).forEach { humans += it }
                else repeat(3) { i -> humans += Player("h$i", if (de) "Spieler ${i + 1}" else "Player ${i + 1}", i) }
                fixColors()
            }
            GameMode.ONLINE -> {}
        }
    }

    val players: List<Player> get() = humans.mapIndexed { i, p -> p.copy(id = "h$i") } + ais.mapIndexed { i, p -> p.copy(id = "ai$i-${p.aiPersona}") }

    fun nextFreeColor(): Int = PlayerColors.indices.firstOrNull { c -> humans.none { it.color == c } && ais.none { it.color == c } } ?: 0

    /** Colours must be unique; conflicts get the next free colour. */
    fun fixColors() {
        val used = mutableSetOf<Int>()
        for (i in humans.indices) { if (humans[i].color in used || humans[i].color !in PlayerColors.indices) humans[i] = humans[i].copy(color = (PlayerColors.indices.first { it !in used })); used += humans[i].color }
        for (i in ais.indices) { if (ais[i].color in used || ais[i].color !in PlayerColors.indices) ais[i] = ais[i].copy(color = (PlayerColors.indices.first { it !in used })); used += ais[i].color }
    }

    fun config(): GameConfig {
        val pl = players
        return GameConfig(pl, rules, categories, difficulties,
            if (randomStarter) Random.nextInt(pl.size.coerceAtLeast(1)) else starter.coerceIn(0, (pl.size - 1).coerceAtLeast(0)), Random.nextLong())
    }
}

@Composable
fun SetupWizard(vm: AppViewModel, initialMode: GameMode?, overview: Boolean) {
    val p = LocalPalette.current
    val reduce = LocalReduceMotion.current
    val w = remember { WizardState(vm, initialMode, overview) }
    val steps = 8
    val config = w.config()
    val errors = GameEngine.validateConfig(config, QuestionDatabase.all())
    val settings by vm.settings.collectAsState()

    Column(Modifier.fillMaxSize().padding(16.dp).imePadding()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconCircleButton(Icons.Default.Close, tr("Schließen", "Close")) { vm.back() }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                ScreenTitle(tr("Neues Spiel", "New game"))
                StepIndicator(steps, w.step)
            }
            Text("${w.step + 1}/$steps", style = Type.smallBold, color = p.muted)
        }
        Spacer(Modifier.height(10.dp))
        AnimatedContent(
            targetState = w.step,
            transitionSpec = {
                if (reduce) fadeIn(tween(100)) togetherWith fadeOut(tween(100))
                else if (targetState > initialState) (slideInHorizontally { it } + fadeIn()) togetherWith (slideOutHorizontally { -it } + fadeOut())
                else (slideInHorizontally { -it } + fadeIn()) togetherWith (slideOutHorizontally { it } + fadeOut())
            },
            modifier = Modifier.weight(1f).fillMaxWidth(), label = "wizard",
        ) { step ->
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                when (step) {
                    0 -> ModeStep(w, vm, settings.serverUrl.isNotBlank())
                    1 -> PlayersStep(w)
                    2 -> AiStep(w, vm)
                    3 -> CategoriesStep(w)
                    4 -> DifficultyStep(w)
                    5 -> RulesStep(w)
                    6 -> LanguageStep(vm)
                    else -> OverviewStep(w, errors)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        val available = GameEngine.availableQuestions(QuestionDatabase.all(), w.categories, w.difficulties)
        val stepOk = when (w.step) {
            0 -> w.mode != GameMode.ONLINE || settings.serverUrl.isNotBlank()
            1, 2 -> listOf("too_few_players", "too_many_players", "empty_name", "duplicate_names", "duplicate_colors").none { it in errors }
            3 -> w.categories.isNotEmpty()
            4 -> w.difficulties.isNotEmpty() && available >= config.players.size * w.rules.cycles
            5 -> w.rules.problems().isEmpty()
            else -> true
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (w.step > 0) GlossyButton(tr("Zurück", "Back"), Modifier.weight(1f), color = p.surfaceHi, textColor = p.onSurface, icon = Icons.AutoMirrored.Filled.ArrowBack) { w.step-- }
            if (w.step < steps - 1) {
                GlossyButton(tr("Weiter", "Next"), Modifier.weight(1f), enabled = stepOk, icon = Icons.AutoMirrored.Filled.ArrowForward) {
                    if (w.step == 0 && w.mode == GameMode.ONLINE) vm.replaceTop(Screen.OnlineLobby) else w.step++
                }
            } else {
                GlossyButton(tr("Spiel starten!", "Start game!"), Modifier.weight(1f), enabled = errors.isEmpty(), color = p.good, textColor = Color.White, icon = Icons.Default.PlayArrow) {
                    vm.updateSettings { st ->
                        st.copy(
                            lastMode = w.mode, lastRules = w.rules, defaultCategories = w.categories, lastDifficulties = w.difficulties,
                            lastAiCount = w.ais.size.coerceAtLeast(1), lastAiLevel = w.ais.firstOrNull()?.aiLevel ?: st.lastAiLevel,
                            lastAiPlayers = w.ais.toList(),
                            lastLocalPlayers = if (w.mode == GameMode.LOCAL) w.humans.toList() else st.lastLocalPlayers,
                            playerName = w.humans.firstOrNull()?.name ?: st.playerName, playerColor = w.humans.firstOrNull()?.color ?: st.playerColor,
                        )
                    }
                    vm.startLocalGame(config, w.mode)
                }
            }
        }
    }
}

@Composable
fun StepHeader(title: String, sub: String) {
    val p = LocalPalette.current
    Text(title, style = Type.subheading, color = p.onSurface)
    Text(sub, style = Type.body, color = p.muted)
    Spacer(Modifier.height(12.dp))
}

@Composable
private fun ModeStep(w: WizardState, vm: AppViewModel, serverConfigured: Boolean) {
    val p = LocalPalette.current
    StepHeader(tr("1 · Spielmodus", "1 · Game mode"), tr("Wie möchtest du spielen?", "How do you want to play?"))
    listOf(
        Triple(GameMode.AI, tr("Gegen KI", "Against AI") to tr("1–4 computergesteuerte Gegner mit eigenen Persönlichkeiten. Komplett offline.", "1–4 computer opponents with their own personalities. Fully offline."), "🤖"),
        Triple(GameMode.LOCAL, tr("Multiplayer – ein Gerät", "Multiplayer – one device") to tr("2–5 Personen geben das Gerät weiter, auch mit KI gemischt. Offline.", "2–5 people pass the device, can be mixed with AI. Offline."), "📱"),
        Triple(GameMode.ONLINE, tr("Multiplayer – online", "Multiplayer – online") to tr("Privater Raum mit Einladungscode über deinen eigenen Server.", "Private room with invite code via your own server."), "🌐"),
    ).forEach { (mode, texts, icon) ->
        val sel = w.mode == mode
        Panel(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(icon, style = Type.title)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(texts.first, style = Type.heading, color = p.onSurface)
                    Text(texts.second, style = Type.small, color = p.muted)
                }
            }
            Spacer(Modifier.height(8.dp))
            ChoiceChip(if (sel) tr("Ausgewählt ✓", "Selected ✓") else tr("Auswählen", "Select"), sel, Modifier.fillMaxWidth(),
                enabled = mode != GameMode.ONLINE || serverConfigured) {
                if (w.mode != mode) { w.mode = mode; w.reset(vm, keepLast = true) }
            }
            if (mode == GameMode.ONLINE && !serverConfigured) {
                Spacer(Modifier.height(6.dp))
                Text(tr("Online ist erst wählbar, wenn in den Einstellungen eine Server-Adresse eingetragen ist.", "Online can be chosen once a server address is set in the settings."),
                    style = Type.small, color = p.bad)
                GlossyButton(tr("Zu den Einstellungen", "Open settings"), Modifier.fillMaxWidth(), color = p.surfaceHi, textColor = p.onSurface, height = 48.dp) { vm.navigate(Screen.SettingsScreen) }
            }
        }
    }
}

@Composable
private fun nameField(value: String, onChange: (String) -> Unit, modifier: Modifier) {
    val p = LocalPalette.current
    OutlinedTextField(
        value = value, onValueChange = { onChange(it.take(16)) }, singleLine = true, modifier = modifier,
        label = { Text(tr("Name", "Name")) }, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = p.onSurface, unfocusedTextColor = p.onSurface, focusedBorderColor = p.accent3, unfocusedBorderColor = p.muted, focusedLabelColor = p.accent3, unfocusedLabelColor = p.muted),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColorPicker(selected: Int, taken: Set<Int>, onPick: (Int) -> Unit) {
    val lang = LocalLang.current
    FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        PlayerColors.indices.forEach { c ->
            val name = PlayerColorNames[c].let { if (lang == Lang.DE) it.first else it.second }
            ColorDot(playerColor(c), 30.dp, selected = c == selected, description = name, label = if (c in taken && c != selected) "✕" else null) {
                if (c !in taken || c == selected) onPick(c)
            }
        }
    }
}

@Composable
private fun PlayersStep(w: WizardState) {
    val p = LocalPalette.current
    val lang = LocalLang.current
    StepHeader(tr("2 · Spieler", "2 · Players"), tr("Namen und Farben (jede Farbe nur einmal). Insgesamt 2–5 Spieler laut Spielregel.", "Names and colours (each colour only once). 2–5 players in total according to the rules."))
    w.humans.forEachIndexed { i, pl ->
        Panel(Modifier.fillMaxWidth().padding(vertical = 5.dp), padding = 12.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                nameField(pl.name, { v -> w.humans[i] = pl.copy(name = v) }, Modifier.weight(1f))
                val canRemove = w.mode == GameMode.LOCAL && w.humans.size > 1 && w.humans.size + w.ais.size > RuleConfig.MIN_PLAYERS
                if (canRemove) IconButton(onClick = { w.humans.removeAt(i) }) { Icon(Icons.Default.Close, tr("Entfernen", "Remove"), tint = p.muted) }
            }
            Spacer(Modifier.height(6.dp))
            val taken = (w.humans.map { it.color } + w.ais.map { it.color }).toSet()
            ColorPicker(pl.color, taken) { c -> w.humans[i] = pl.copy(color = c) }
        }
    }
    if (w.mode == GameMode.LOCAL && w.humans.size + w.ais.size < RuleConfig.MAX_PLAYERS) {
        GlossyButton(tr("+ Mitspieler", "+ Player"), Modifier.fillMaxWidth(), color = p.accent3, textColor = Color.White) {
            w.humans += Player("h${w.humans.size}", if (lang == Lang.DE) "Spieler ${w.humans.size + 1}" else "Player ${w.humans.size + 1}", w.nextFreeColor())
        }
    }
    val names = w.players.map { it.name.trim().lowercase() }
    if (names.toSet().size != names.size) Text(tr("Jeder Name darf nur einmal vorkommen.", "Each name may only be used once."), style = Type.smallBold, color = p.bad)
    if (w.players.any { it.name.isBlank() }) Text(tr("Bitte alle Namen eingeben.", "Please enter all names."), style = Type.smallBold, color = p.bad)
    if (w.players.size < RuleConfig.MIN_PLAYERS) Text(tr("Mindestens 2 Spieler (KI-Gegner im nächsten Schritt).", "At least 2 players (AI opponents in the next step)."), style = Type.smallBold, color = p.muted)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AiStep(w: WizardState, vm: AppViewModel) {
    val p = LocalPalette.current
    val lang = LocalLang.current
    StepHeader(tr("3 · KI-Gegner", "3 · AI opponents"),
        if (w.mode == GameMode.AI) tr("1 bis 4 Gegner, je mit Stufe und Persönlichkeit.", "1 to 4 opponents, each with level and personality.")
        else tr("Optional: KI-Gegner zu den Menschen dazumischen.", "Optional: mix AI opponents in with the humans."))
    w.ais.forEachIndexed { i, ai ->
        val per = AiPersonas.byId(ai.aiPersona)
        Panel(Modifier.fillMaxWidth().padding(vertical = 5.dp), padding = 12.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ColorDot(playerColor(ai.color), 34.dp, label = per.avatar)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(ai.name, style = Type.bodyBold, color = p.onSurface)
                    Text(per.tagline.get(lang), style = Type.small, color = p.muted)
                }
                val minAi = if (w.mode == GameMode.AI) 1 else 0
                if (w.ais.size > minAi && w.humans.size + w.ais.size > RuleConfig.MIN_PLAYERS) IconButton(onClick = { w.ais.removeAt(i) }) { Icon(Icons.Default.Close, tr("Entfernen", "Remove"), tint = p.muted) }
            }
            Text(tr("Persönlichkeit", "Personality"), style = Type.smallBold, color = p.muted)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AiPersonas.all.forEach { pe ->
                    ChoiceChip(pe.avatar + " " + pe.name, ai.aiPersona == pe.id, enabled = w.ais.none { it.aiPersona == pe.id } || ai.aiPersona == pe.id) {
                        w.ais[i] = ai.copy(aiPersona = pe.id, name = pe.name)
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(tr("Schwierigkeit", "Difficulty"), style = Type.smallBold, color = p.muted)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AiLevel.entries.forEach { lv -> ChoiceChip(levelName(lv, lang), ai.aiLevel == lv, Modifier.weight(1f)) { w.ais[i] = ai.copy(aiLevel = lv) } }
            }
            Spacer(Modifier.height(6.dp))
            val taken = (w.humans.map { it.color } + w.ais.map { it.color }).toSet()
            ColorPicker(ai.color, taken) { c -> w.ais[i] = ai.copy(color = c) }
        }
    }
    if (w.humans.size + w.ais.size < RuleConfig.MAX_PLAYERS) {
        GlossyButton(tr("+ KI-Gegner", "+ AI opponent"), Modifier.fillMaxWidth(), color = p.accent2, textColor = Color.White) {
            val per = AiPersonas.all.firstOrNull { pe -> w.ais.none { it.aiPersona == pe.id } } ?: AiPersonas.all[0]
            w.ais += Player("ai-" + per.id, per.name, w.nextFreeColor(), PlayerKind.AI, per.id, vm.settings.value.lastAiLevel)
        }
    } else Text(tr("Maximal 5 Spieler laut Spielregel.", "Maximum of 5 players according to the rules."), style = Type.small, color = p.muted)
}

fun levelName(l: AiLevel, lang: Lang) = when (l) {
    AiLevel.EASY -> if (lang == Lang.DE) "Leicht" else "Easy"
    AiLevel.MEDIUM -> if (lang == Lang.DE) "Mittel" else "Medium"
    AiLevel.HARD -> if (lang == Lang.DE) "Schwer" else "Hard"
    AiLevel.EXPERT -> if (lang == Lang.DE) "Profi" else "Expert"
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryPicker(categories: Set<Category>, onCategories: (Set<Category>) -> Unit) {
    val lang = LocalLang.current
    val counts = QuestionDatabase.countByCategory()
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ChoiceChip(tr("Alle", "All"), categories.size == Category.entries.size) { onCategories(Category.entries.toSet()) }
        ChoiceChip(tr("Keine", "None"), categories.isEmpty()) { onCategories(emptySet()) }
    }
    Spacer(Modifier.height(8.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Category.entries.forEach { c ->
            val sel = c in categories
            ChoiceChip("${Format.categoryEmoji(c)} ${Format.category(c, lang)} (${counts[c] ?: 0})", sel) { onCategories(if (sel) categories - c else categories + c) }
        }
    }
}

@Composable
fun DifficultyPicker(difficulties: Set<Int>, onChange: (Set<Int>) -> Unit) {
    val lang = LocalLang.current
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        (1..3).forEach { d -> ChoiceChip("★".repeat(d) + " " + Format.difficulty(d, lang), difficulties == setOf(d), Modifier.weight(1f)) { onChange(setOf(d)) } }
    }
    Spacer(Modifier.height(8.dp))
    ChoiceChip(tr("Gemischt (alle Stufen)", "Mixed (all levels)"), difficulties == setOf(1, 2, 3), Modifier.fillMaxWidth()) { onChange(setOf(1, 2, 3)) }
}

@Composable
private fun CardsAvailable(w: WizardState) {
    val p = LocalPalette.current
    val available = GameEngine.availableQuestions(QuestionDatabase.all(), w.categories, w.difficulties)
    val need = w.players.size.coerceAtLeast(2) * w.rules.cycles
    val rounds = available
    Spacer(Modifier.height(10.dp))
    if (available >= need) Text(tr("Es sind genug Karten vorhanden: $available Karten für bis zu $rounds Runden (benötigt: $need).", "Enough cards available: $available cards for up to $rounds rounds (needed: $need)."),
        style = Type.bodyBold, color = p.good)
    else Text(tr("Zu wenige Karten: $available verfügbar, $need benötigt. Bitte mehr Kategorien oder Stufen wählen.", "Not enough cards: $available available, $need needed. Please choose more categories or levels."),
        style = Type.bodyBold, color = p.bad)
}

@Composable
private fun CategoriesStep(w: WizardState) {
    StepHeader(tr("4 · Kategorien", "4 · Categories"), tr("Mindestens eine Kategorie wählen.", "Choose at least one category."))
    CategoryPicker(w.categories) { w.categories = it }
    CardsAvailable(w)
}

@Composable
private fun DifficultyStep(w: WizardState) {
    StepHeader(tr("5 · Schwierigkeitsgrad der Karten", "5 · Card difficulty"), tr("Leicht, mittel, schwer oder gemischt.", "Easy, medium, hard or mixed."))
    DifficultyPicker(w.difficulties) { w.difficulties = it }
    CardsAvailable(w)
}

@Composable
fun RuleEditor(rules: RuleConfig, showPoints: Boolean = true, onChange: (RuleConfig) -> Unit) {
    val p = LocalPalette.current
    Text(tr("Spiellänge (Durchgänge)", "Game length (cycles)"), style = Type.heading, color = p.onSurface)
    Text(tr("Ein Durchgang: Jeder beginnt einmal eine Runde (Standard laut Regel).", "One cycle: everyone starts one round (rulebook default)."), style = Type.small, color = p.muted)
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { (1..RuleConfig.MAX_CYCLES).forEach { c -> ChoiceChip("$c", rules.cycles == c, Modifier.weight(1f)) { onChange(rules.copy(cycles = c)) } } }
    Spacer(Modifier.height(8.dp))
    LabeledSwitchRow(tr("Ein letztes Mal anzweifeln", "One last doubt"), rules.finalDoubt,
        tr("Nach dem neunten Begriff darf noch einmal angezweifelt werden (Spielregel).", "After the ninth item there is one more chance to doubt (rulebook).")) { onChange(rules.copy(finalDoubt = it)) }
    LabeledSwitchRow(tr("Negative Punktestände erlauben", "Allow negative scores"), rules.allowNegativeScore,
        tr("ANNAHME: Die Punkteleiste beginnt bei „Start“, daher standardmäßig aus.", "ASSUMPTION: the score track starts at \"Start\", so off by default.")) { onChange(rules.copy(allowNegativeScore = it)) }
    if (showPoints) {
        Spacer(Modifier.height(6.dp))
        Text(tr("Punktewerte", "Point values"), style = Type.heading, color = p.onSurface)
        PointRow(tr("Durchwinken: Person davor", "Wave through: previous player"), rules.pointsWave, 0..5) { onChange(rules.copy(pointsWave = it)) }
        PointRow(tr("Richtig gezweifelt", "Justified doubt"), rules.pointsCorrectDoubt, 0..5) { onChange(rules.copy(pointsCorrectDoubt = it)) }
        PointRow(tr("Falsch gezweifelt (Zweifler)", "Unjustified doubt (doubter)"), rules.pointsWrongDoubt, -5..0) { onChange(rules.copy(pointsWrongDoubt = it)) }
        PointRow(tr("Falsch gezweifelt (Person davor)", "Unjustified doubt (previous player)"), rules.pointsDoubtedButCorrect, 0..5) { onChange(rules.copy(pointsDoubtedButCorrect = it)) }
        PointRow(tr("Letzte Neusortierung richtig", "Final re-sort correct"), rules.pointsFinalResort, 0..5) { onChange(rules.copy(pointsFinalResort = it)) }
    }
    Spacer(Modifier.height(8.dp))
    GlossyButton(tr("Standard zurücksetzen", "Reset to default"), Modifier.fillMaxWidth(), color = p.surfaceHi, textColor = p.onSurface, height = 48.dp) { onChange(RuleConfig()) }
}

@Composable
private fun PointRow(label: String, value: Int, range: IntRange, onChange: (Int) -> Unit) {
    val p = LocalPalette.current
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = Type.small, color = p.onSurface, modifier = Modifier.weight(1f))
        ChoiceChip("−", false, enabled = value > range.first) { onChange(value - 1) }
        Text("${if (value > 0) "+" else ""}$value", style = Type.heading, color = p.accent3, modifier = Modifier.padding(horizontal = 10.dp))
        ChoiceChip("+", false, enabled = value < range.last) { onChange(value + 1) }
    }
}

@Composable
private fun RulesStep(w: WizardState) {
    StepHeader(tr("6 · Regeln", "6 · Rules"), tr("Standardwerte entsprechen der Original-Spielregel.", "Defaults follow the original rulebook."))
    RuleEditor(w.rules) { w.rules = it }
}

@Composable
private fun LanguageStep(vm: AppViewModel) {
    val settings by vm.settings.collectAsState()
    StepHeader(tr("7 · Sprache", "7 · Language"), tr("Wirkt sofort – auch für die Fragen.", "Takes effect immediately – including the questions."))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ChoiceChip("Deutsch", vm.lang == Lang.DE, Modifier.weight(1f)) { vm.updateSettings { it.copy(lang = Lang.DE) } }
        ChoiceChip("English", vm.lang == Lang.EN, Modifier.weight(1f)) { vm.updateSettings { it.copy(lang = Lang.EN) } }
    }
    Spacer(Modifier.height(6.dp))
    ChoiceChip(tr("Systemsprache verwenden", "Use system language"), settings.lang == null, Modifier.fillMaxWidth()) { vm.updateSettings { it.copy(lang = null) } }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OverviewStep(w: WizardState, errors: List<String>) {
    val p = LocalPalette.current
    val lang = LocalLang.current
    StepHeader(tr("8 · Übersicht", "8 · Overview"), tr("Alles bereit? Du kannst jederzeit zurückgehen.", "All set? You can always go back."))
    Panel(Modifier.fillMaxWidth()) {
        OverviewRow(tr("Modus", "Mode"), when (w.mode) { GameMode.AI -> tr("Gegen KI", "Against AI"); GameMode.LOCAL -> tr("Ein Gerät", "One device"); GameMode.ONLINE -> "Online" })
        OverviewRow(tr("Spieler", "Players"), w.players.joinToString { it.name + if (it.kind == PlayerKind.AI) " (${levelName(it.aiLevel, lang)})" else "" })
        OverviewRow(tr("Kategorien", "Categories"), if (w.categories.size == Category.entries.size) tr("Alle", "All") else w.categories.joinToString { Format.category(it, lang) })
        OverviewRow(tr("Schwierigkeit", "Difficulty"), if (w.difficulties.size == 3) tr("Gemischt", "Mixed") else w.difficulties.sorted().joinToString { Format.difficulty(it, lang) })
        OverviewRow(tr("Runden", "Rounds"), "${w.players.size * w.rules.cycles}")
        OverviewRow(tr("Letzter Zweifel", "Final doubt"), if (w.rules.finalDoubt) tr("an", "on") else tr("aus", "off"))
        OverviewRow(tr("Punkte", "Points"), "${w.rules.pointsWave} / ${w.rules.pointsCorrectDoubt} / ${w.rules.pointsWrongDoubt} / ${w.rules.pointsDoubtedButCorrect} / ${w.rules.pointsFinalResort}")
        OverviewRow(tr("Sprache", "Language"), if (lang == Lang.DE) "Deutsch" else "English")
    }
    Spacer(Modifier.height(12.dp))
    Text(tr("Wer beginnt?", "Who starts?"), style = Type.heading, color = p.onSurface)
    Text(tr("Laut Regel: wer sich zuletzt gehörig verschätzt hat.", "Rulebook: whoever last made a big misjudgement."), style = Type.small, color = p.muted)
    Spacer(Modifier.height(6.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ChoiceChip(tr("🎲 Zufall", "🎲 Random"), w.randomStarter) { w.randomStarter = true }
        w.players.forEachIndexed { i, pl -> ChoiceChip(pl.name, !w.randomStarter && w.starter == i, color = playerColor(pl.color)) { w.randomStarter = false; w.starter = i } }
    }
    if (errors.isNotEmpty()) {
        Spacer(Modifier.height(8.dp))
        Text(tr("Bitte prüfe die Einstellungen: ", "Please check the settings: ") + errors.joinToString(), style = Type.smallBold, color = p.bad)
    }
}

@Composable
private fun OverviewRow(label: String, value: String) {
    val p = LocalPalette.current
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(label, style = Type.smallBold, color = p.muted, modifier = Modifier.width(120.dp))
        Text(value, style = Type.bodyBold, color = p.onSurface, modifier = Modifier.weight(1f))
    }
}
