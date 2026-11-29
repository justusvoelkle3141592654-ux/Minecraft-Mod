package de.schaetzit.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import de.schaetzit.app.AppViewModel
import de.schaetzit.app.Screen
import de.schaetzit.app.data.GameMode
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
import de.schaetzit.app.ui.theme.PlayerColors
import de.schaetzit.app.ui.theme.Type
import de.schaetzit.app.ui.theme.playerColor
import de.schaetzit.app.ui.theme.tr
import de.schaetzit.core.AiLevel
import de.schaetzit.core.AiPersonas
import de.schaetzit.core.Category
import de.schaetzit.core.GameConfig
import de.schaetzit.core.GameEngine
import de.schaetzit.core.Lang
import de.schaetzit.core.Player
import de.schaetzit.core.PlayerKind
import de.schaetzit.core.QuestionDatabase
import de.schaetzit.core.RuleConfig
import kotlin.random.Random

/** Editable player slot in the wizard. */
data class Slot(val name: String, val color: Int, val ai: Boolean, val persona: String = AiPersonas.all[0].id, val level: AiLevel = AiLevel.MEDIUM)

class WizardState(initialMode: GameMode?, vm: AppViewModel) {
    val s = vm.settings.value
    var step by mutableIntStateOf(if (initialMode == null) 0 else 1)
    var mode by mutableStateOf(initialMode ?: GameMode.AI)
    val slots = mutableStateListOf<Slot>()
    var categories by mutableStateOf(s.defaultCategories)
    var difficulties by mutableStateOf(setOf(1, 2, 3))
    var rules by mutableStateOf(s.lastRules)
    var randomStarter by mutableStateOf(true)
    var starter by mutableIntStateOf(0)

    init { resetSlots(vm) }

    fun resetSlots(vm: AppViewModel) {
        slots.clear()
        val me = s.playerName.ifBlank { if (vm.lang == Lang.DE) "Spieler 1" else "Player 1" }
        when (mode) {
            GameMode.AI -> {
                slots += Slot(me, s.playerColor, false)
                val personas = AiPersonas.all
                repeat(s.lastAiCount.coerceIn(1, 4)) { i ->
                    slots += Slot(personas[i].name, nextFreeColor(), true, personas[i].id, s.lastAiLevel)
                }
            }
            GameMode.LOCAL -> {
                val names = s.lastLocalNames
                repeat(maxOf(3, names.size.coerceAtMost(5))) { i ->
                    val n = names.getOrNull(i) ?: if (vm.lang == Lang.DE) "Spieler ${i + 1}" else "Player ${i + 1}"
                    slots += Slot(n, nextFreeColor(), false)
                }
            }
            GameMode.ONLINE -> {}
        }
    }

    fun nextFreeColor(): Int = (PlayerColors.indices).firstOrNull { c -> slots.none { it.color == c } } ?: 0

    fun config(): GameConfig {
        val players = slots.mapIndexed { i, sl ->
            Player(if (sl.ai) "ai$i" else "h$i", sl.name.trim(), sl.color, if (sl.ai) PlayerKind.AI else PlayerKind.HUMAN, if (sl.ai) sl.persona else null, sl.level)
        }
        return GameConfig(
            players = players, rules = rules, categories = categories, difficulties = difficulties,
            firstStarter = if (randomStarter) Random.nextInt(players.size.coerceAtLeast(1)) else starter.coerceIn(0, (players.size - 1).coerceAtLeast(0)),
            seed = Random.nextLong(),
        )
    }
}

@Composable
fun SetupWizard(vm: AppViewModel, initialMode: GameMode?) {
    val p = LocalPalette.current
    val lang = LocalLang.current
    val reduce = LocalReduceMotion.current
    val w = remember { WizardState(initialMode, vm) }
    val steps = 5
    val config = w.config()
    val errors = if (w.mode == GameMode.ONLINE) emptyList() else GameEngine.validateConfig(config, QuestionDatabase.all())

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconCircleButton(Icons.Default.Close, tr("Schließen", "Close")) { vm.back() }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                ScreenTitle(tr("Neues Spiel", "New game"))
                StepIndicator(steps, w.step)
            }
            // language toggle
            ChoiceChip(if (lang == Lang.DE) "DE" else "EN", true) {
                vm.updateSettings { it.copy(lang = if (lang == Lang.DE) Lang.EN else Lang.DE) }
            }
        }
        Spacer(Modifier.height(12.dp))
        AnimatedContent(
            targetState = w.step,
            transitionSpec = {
                if (reduce) fadeIn(tween(100)) togetherWith fadeOut(tween(100))
                else if (targetState > initialState) (slideInHorizontally { it } + fadeIn()) togetherWith (slideOutHorizontally { -it } + fadeOut())
                else (slideInHorizontally { -it } + fadeIn()) togetherWith (slideOutHorizontally { it } + fadeOut())
            },
            modifier = Modifier.weight(1f).fillMaxWidth(),
            label = "wizard",
        ) { step ->
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                when (step) {
                    0 -> ModeStep(w, vm)
                    1 -> PlayersStep(w, vm)
                    2 -> QuestionsStep(w)
                    3 -> RulesStep(w)
                    else -> OverviewStep(w, errors)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (w.step > 0) GlossyButton(tr("Zurück", "Back"), Modifier.weight(1f), color = p.surfaceHi, textColor = p.onSurface, icon = Icons.AutoMirrored.Filled.ArrowBack) { w.step-- }
            if (w.step < steps - 1) {
                val ok = when (w.step) {
                    1 -> config.players.size in RuleConfig.MIN_PLAYERS..RuleConfig.MAX_PLAYERS && config.players.all { it.name.isNotBlank() } &&
                        config.players.map { it.name.trim().lowercase() }.toSet().size == config.players.size
                    2 -> w.categories.isNotEmpty() && w.difficulties.isNotEmpty() && GameEngine.availableQuestions(QuestionDatabase.all(), w.categories, w.difficulties) >= config.players.size * w.rules.cycles
                    else -> true
                }
                GlossyButton(tr("Weiter", "Next"), Modifier.weight(1f), enabled = ok, icon = Icons.AutoMirrored.Filled.ArrowForward) {
                    if (w.step == 0 && w.mode == GameMode.ONLINE) { vm.replaceTop(Screen.OnlineLobby) } else w.step++
                }
            } else {
                GlossyButton(tr("Spiel starten!", "Start game!"), Modifier.weight(1f), enabled = errors.isEmpty(), color = p.good, textColor = Color.White, icon = Icons.Default.PlayArrow) {
                    vm.updateSettings { st ->
                        st.copy(
                            lastRules = w.rules, defaultCategories = w.categories,
                            lastAiCount = w.slots.count { it.ai }.coerceAtLeast(1),
                            lastAiLevel = w.slots.firstOrNull { it.ai }?.level ?: st.lastAiLevel,
                            lastLocalNames = if (w.mode == GameMode.LOCAL) w.slots.filter { !it.ai }.map { it.name } else st.lastLocalNames,
                            playerName = w.slots.firstOrNull { !it.ai }?.name ?: st.playerName,
                            playerColor = w.slots.firstOrNull { !it.ai }?.color ?: st.playerColor,
                        )
                    }
                    vm.startLocalGame(config, w.mode)
                }
            }
        }
    }
}

@Composable
private fun ModeStep(w: WizardState, vm: AppViewModel) {
    val p = LocalPalette.current
    StepHeader(tr("Wie möchtest du spielen?", "How do you want to play?"), tr("Wähle einen Spielmodus.", "Choose a game mode."))
    listOf(
        Triple(GameMode.AI, tr("Gegen KI", "Against AI") to tr("Spiele gegen computergesteuerte Gegner mit eigenen Persönlichkeiten. Komplett offline.", "Play against computer opponents with their own personalities. Fully offline."), "🤖"),
        Triple(GameMode.LOCAL, tr("Multiplayer – ein Gerät", "Multiplayer – one device") to tr("2–5 Personen, das Gerät wird nach jedem Zug weitergereicht. Offline.", "2–5 people pass the device after each turn. Offline."), "📱"),
        Triple(GameMode.ONLINE, tr("Multiplayer – online", "Multiplayer – online") to tr("Privaten Raum erstellen und Freunde per Code einladen. Benötigt einen Server.", "Create a private room and invite friends by code. Needs a server."), "🌐"),
    ).forEach { (mode, texts, icon) ->
        val sel = w.mode == mode
        Panel(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(icon, style = Type.title)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(texts.first, style = Type.heading, color = p.onSurface)
                    Text(texts.second, style = Type.small, color = p.muted)
                }
            }
            Spacer(Modifier.height(8.dp))
            ChoiceChip(if (sel) tr("Ausgewählt ✓", "Selected ✓") else tr("Auswählen", "Select"), sel, Modifier.fillMaxWidth()) {
                if (w.mode != mode) { w.mode = mode; w.resetSlots(vm) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlayersStep(w: WizardState, vm: AppViewModel) {
    val p = LocalPalette.current
    val lang = LocalLang.current
    StepHeader(
        tr("Wer spielt mit?", "Who is playing?"),
        tr("2 bis 5 Spieler laut Spielregel. Tippe auf die Farbe, um sie zu ändern.", "2 to 5 players according to the rules. Tap a colour to change it."),
    )
    w.slots.forEachIndexed { i, sl ->
        Panel(Modifier.fillMaxWidth().padding(vertical = 5.dp), padding = 12.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ColorDot(playerColor(sl.color), 34.dp, label = if (sl.ai) "🤖" else "${i + 1}") {
                    // cycle to next free colour
                    var c = sl.color
                    do { c = (c + 1) % PlayerColors.size } while (w.slots.any { it.color == c } && c != sl.color)
                    w.slots[i] = sl.copy(color = c)
                }
                Spacer(Modifier.width(10.dp))
                if (sl.ai) {
                    Column(Modifier.weight(1f)) {
                        Text(sl.name, style = Type.bodyBold, color = p.onSurface)
                        Text(AiPersonas.byId(sl.persona).tagline.get(lang), style = Type.small, color = p.muted)
                    }
                } else {
                    OutlinedTextField(
                        value = sl.name, onValueChange = { v -> w.slots[i] = sl.copy(name = v.take(16)) },
                        singleLine = true, modifier = Modifier.weight(1f),
                        label = { Text(tr("Name", "Name")) },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = p.onSurface, unfocusedTextColor = p.onSurface, focusedBorderColor = p.accent, unfocusedBorderColor = p.muted, focusedLabelColor = p.accent, unfocusedLabelColor = p.muted),
                    )
                }
                if (w.slots.size > RuleConfig.MIN_PLAYERS && !(w.mode == GameMode.AI && !sl.ai && w.slots.count { !it.ai } == 1)) {
                    IconButton(onClick = { w.slots.removeAt(i) }) { Icon(Icons.Default.Close, tr("Entfernen", "Remove"), tint = p.muted) }
                }
            }
            if (sl.ai) {
                Spacer(Modifier.height(8.dp))
                Text(tr("Persönlichkeit", "Personality"), style = Type.smallBold, color = p.muted)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    AiPersonas.all.forEach { per ->
                        ChoiceChip(per.name, sl.persona == per.id) {
                            val taken = w.slots.any { it.ai && it.name == per.name && it !== sl }
                            w.slots[i] = sl.copy(persona = per.id, name = if (taken) per.name + " " + (i + 1) else per.name)
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(tr("Schwierigkeit", "Difficulty"), style = Type.smallBold, color = p.muted)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AiLevel.entries.forEach { lv ->
                        ChoiceChip(levelName(lv, lang), sl.level == lv, Modifier.weight(1f)) { w.slots[i] = sl.copy(level = lv) }
                    }
                }
            }
        }
    }
    Spacer(Modifier.height(8.dp))
    if (w.slots.size < RuleConfig.MAX_PLAYERS) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (w.mode == GameMode.LOCAL) {
                GlossyButton(tr("+ Mitspieler", "+ Player"), Modifier.weight(1f), color = p.accent3, textColor = Color.White) {
                    val n = if (lang == Lang.DE) "Spieler ${w.slots.size + 1}" else "Player ${w.slots.size + 1}"
                    w.slots += Slot(n, w.nextFreeColor(), false)
                }
            }
            GlossyButton(tr("+ KI-Gegner", "+ AI opponent"), Modifier.weight(1f), color = p.accent2, textColor = Color.White) {
                val used = w.slots.filter { it.ai }.map { it.persona }.toSet()
                val per = AiPersonas.all.firstOrNull { it.id !in used } ?: AiPersonas.all[0]
                w.slots += Slot(per.name, w.nextFreeColor(), true, per.id, vm.settings.value.lastAiLevel)
            }
        }
    } else {
        Text(tr("Maximal 5 Spieler laut Spielregel.", "Maximum of 5 players according to the rules."), style = Type.small, color = p.muted)
    }
    val names = w.slots.map { it.name.trim().lowercase() }
    if (names.toSet().size != names.size) Text(tr("Jeder Name darf nur einmal vorkommen.", "Each name may only be used once."), style = Type.smallBold, color = p.bad)
    if (w.slots.any { it.name.isBlank() }) Text(tr("Bitte alle Namen eingeben.", "Please enter all names."), style = Type.smallBold, color = p.bad)
}

fun levelName(l: AiLevel, lang: Lang) = when (l) {
    AiLevel.EASY -> if (lang == Lang.DE) "Leicht" else "Easy"
    AiLevel.MEDIUM -> if (lang == Lang.DE) "Mittel" else "Medium"
    AiLevel.HARD -> if (lang == Lang.DE) "Schwer" else "Hard"
    AiLevel.EXPERT -> if (lang == Lang.DE) "Profi" else "Expert"
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryPicker(categories: Set<Category>, difficulties: Set<Int>, onCategories: (Set<Category>) -> Unit, onDifficulties: (Set<Int>) -> Unit) {
    val p = LocalPalette.current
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
            ChoiceChip("${Format.categoryEmoji(c)} ${Format.category(c, lang)} (${counts[c] ?: 0})", sel) {
                onCategories(if (sel) categories - c else categories + c)
            }
        }
    }
    Spacer(Modifier.height(16.dp))
    Text(tr("Schwierigkeitsgrad der Karten", "Card difficulty"), style = Type.heading, color = p.onSurface)
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        (1..3).forEach { d ->
            val sel = d in difficulties
            ChoiceChip("★".repeat(d) + " " + Format.difficulty(d, lang), sel, Modifier.weight(1f)) {
                onDifficulties(if (sel) difficulties - d else difficulties + d)
            }
        }
    }
    Spacer(Modifier.height(10.dp))
    val available = GameEngine.availableQuestions(QuestionDatabase.all(), categories, difficulties)
    Text(tr("$available passende Karten verfügbar", "$available matching cards available"), style = Type.bodyBold, color = if (available > 0) p.good else p.bad)
}

@Composable
private fun QuestionsStep(w: WizardState) {
    val p = LocalPalette.current
    StepHeader(tr("Welche Fragen?", "Which questions?"), tr("Wähle Kategorien und Schwierigkeit.", "Choose categories and difficulty."))
    CategoryPicker(w.categories, w.difficulties, { w.categories = it }, { w.difficulties = it })
    val need = w.slots.size * w.rules.cycles
    val available = GameEngine.availableQuestions(QuestionDatabase.all(), w.categories, w.difficulties)
    if (available < need) Text(tr("Für ${w.slots.size} Spieler × ${w.rules.cycles} Durchgang/Durchgänge werden $need Karten benötigt.", "${w.slots.size} players × ${w.rules.cycles} cycle(s) need $need cards."), style = Type.smallBold, color = p.bad)
}

@Composable
fun RuleEditor(rules: RuleConfig, onChange: (RuleConfig) -> Unit) {
    val p = LocalPalette.current
    Text(tr("Durchgänge", "Cycles"), style = Type.heading, color = p.onSurface)
    Text(tr("Ein Durchgang: Jeder beginnt einmal eine Runde (Standard).", "One cycle: everyone starts one round (default)."), style = Type.small, color = p.muted)
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        (1..3).forEach { c -> ChoiceChip("$c", rules.cycles == c, Modifier.weight(1f)) { onChange(rules.copy(cycles = c)) } }
    }
    Spacer(Modifier.height(10.dp))
    LabeledSwitchRow(
        tr("Ein letztes Mal anzweifeln", "One last doubt"), rules.finalDoubt,
        tr("Nach dem neunten Begriff darf noch einmal angezweifelt werden (Spielregel).", "After the ninth item there is one more chance to doubt (rulebook)."),
    ) { onChange(rules.copy(finalDoubt = it)) }
    LabeledSwitchRow(
        tr("Negative Punktestände erlauben", "Allow negative scores"), rules.allowNegativeScore,
        tr("Annahme: Die Punkteleiste beginnt bei „Start“, daher standardmäßig aus.", "Assumption: the score track starts at \"Start\", so off by default."),
    ) { onChange(rules.copy(allowNegativeScore = it)) }
}

@Composable
private fun RulesStep(w: WizardState) {
    val p = LocalPalette.current
    StepHeader(tr("Spielregeln anpassen", "Adjust rules"), tr("Standardwerte entsprechen der Original-Spielregel.", "Defaults follow the original rulebook."))
    RuleEditor(w.rules) { w.rules = it }
    Spacer(Modifier.height(12.dp))
    Text(tr("Wer beginnt?", "Who starts?"), style = Type.heading, color = p.onSurface)
    Text(tr("Laut Regel: wer sich zuletzt gehörig verschätzt hat.", "Rulebook: whoever last made a big misjudgement."), style = Type.small, color = p.muted)
    Spacer(Modifier.height(6.dp))
    @OptIn(ExperimentalLayoutApi::class)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ChoiceChip(tr("🎲 Zufall", "🎲 Random"), w.randomStarter) { w.randomStarter = true }
        w.slots.forEachIndexed { i, sl ->
            ChoiceChip(sl.name, !w.randomStarter && w.starter == i, color = playerColor(sl.color)) { w.randomStarter = false; w.starter = i }
        }
    }
}

@Composable
private fun OverviewStep(w: WizardState, errors: List<String>) {
    val p = LocalPalette.current
    val lang = LocalLang.current
    StepHeader(tr("Spielübersicht", "Game overview"), tr("Alles bereit? Du kannst jederzeit zurückgehen.", "All set? You can always go back."))
    Panel(Modifier.fillMaxWidth()) {
        OverviewRow(tr("Modus", "Mode"), when (w.mode) { GameMode.AI -> tr("Gegen KI", "Against AI"); GameMode.LOCAL -> tr("Ein Gerät", "One device"); GameMode.ONLINE -> "Online" })
        OverviewRow(tr("Spieler", "Players"), w.slots.joinToString { it.name + if (it.ai) " (${levelName(it.level, lang)})" else "" })
        OverviewRow(tr("Kategorien", "Categories"), if (w.categories.size == Category.entries.size) tr("Alle", "All") else w.categories.joinToString { Format.category(it, lang) })
        OverviewRow(tr("Schwierigkeit", "Difficulty"), w.difficulties.sorted().joinToString { Format.difficulty(it, lang) })
        OverviewRow(tr("Runden", "Rounds"), "${w.slots.size * w.rules.cycles}")
        OverviewRow(tr("Letzter Zweifel", "Final doubt"), if (w.rules.finalDoubt) tr("an", "on") else tr("aus", "off"))
        OverviewRow(tr("Beginner", "Starter"), if (w.randomStarter) tr("Zufall", "Random") else w.slots.getOrNull(w.starter)?.name ?: "-")
    }
    if (errors.isNotEmpty()) {
        Spacer(Modifier.height(8.dp))
        Text(tr("Bitte prüfe die Einstellungen: ", "Please check the settings: ") + errors.joinToString(), style = Type.smallBold, color = p.bad)
    }
}

@Composable
private fun OverviewRow(label: String, value: String) {
    val p = LocalPalette.current
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
        Text(label, style = Type.smallBold, color = p.muted, modifier = Modifier.width(110.dp))
        Text(value, style = Type.bodyBold, color = p.onSurface, modifier = Modifier.weight(1f))
    }
}

@Composable
fun StepHeader(title: String, sub: String) {
    val p = LocalPalette.current
    Text(title, style = Type.title, color = p.onSurface)
    Text(sub, style = Type.body, color = p.muted)
    Spacer(Modifier.height(12.dp))
}
