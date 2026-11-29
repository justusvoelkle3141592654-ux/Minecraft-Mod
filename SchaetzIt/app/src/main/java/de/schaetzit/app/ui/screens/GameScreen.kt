package de.schaetzit.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import de.schaetzit.app.AppViewModel
import de.schaetzit.app.Screen
import de.schaetzit.app.audio.Haptic
import de.schaetzit.app.audio.Sfx
import de.schaetzit.app.game.GameSession
import de.schaetzit.app.game.OnlineSession
import de.schaetzit.app.online.ConnState
import de.schaetzit.app.ui.board.Board
import de.schaetzit.app.ui.board.Confetti
import de.schaetzit.app.ui.board.DoubtDrama
import de.schaetzit.app.ui.board.PassDeviceCurtain
import de.schaetzit.app.ui.board.PlayerSwitchBanner
import de.schaetzit.app.ui.board.Podium
import de.schaetzit.app.ui.board.RoundSummary
import de.schaetzit.app.ui.board.Scrim
import de.schaetzit.app.ui.board.ScorePop
import de.schaetzit.app.ui.board.SecretPeek
import de.schaetzit.app.ui.board.SpeechBubble
import de.schaetzit.app.ui.components.ChoiceChip
import de.schaetzit.app.ui.components.ColorDot
import de.schaetzit.app.ui.components.GlossyButton
import de.schaetzit.app.ui.components.IconCircleButton
import de.schaetzit.app.ui.components.Panel
import de.schaetzit.app.ui.theme.LocalLang
import de.schaetzit.app.ui.theme.LocalPalette
import de.schaetzit.app.ui.theme.Type
import de.schaetzit.app.ui.theme.onPlayerColor
import de.schaetzit.app.ui.theme.playerColor
import de.schaetzit.app.ui.theme.tr
import de.schaetzit.core.ai.AiPersonas
import de.schaetzit.core.model.GameAction
import de.schaetzit.core.model.GameState
import de.schaetzit.core.model.Lang
import de.schaetzit.core.model.Phase
import de.schaetzit.core.model.PlayerKind
import de.schaetzit.core.model.Question
import de.schaetzit.core.model.ScoreEvent
import de.schaetzit.core.stats.GameMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.text.style.TextOverflow
import de.schaetzit.app.ui.theme.LocalAnim
import de.schaetzit.app.ui.theme.LocalLook
import de.schaetzit.core.engine.SortPlanner
import de.schaetzit.app.ui.board.DefeatEffect

private data class Summary(val question: Question, val colors: List<Int>, val round: Int, val points: Map<String, Int>, val row: List<Int>)

@Composable
fun GameScreen(vm: AppViewModel) {
    val session by vm.session.collectAsState()
    val s = session ?: run { LaunchedEffect(Unit) { vm.home() }; return }
    val state by s.state.collectAsState()
    val st = state
    if (st == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(tr("Warte auf den Spielstand …", "Waiting for the game state …"), style = Type.heading, color = LocalPalette.current.onSurface)
        }
        return
    }
    GameContent(vm, s, st)
}

@Composable
private fun GameContent(vm: AppViewModel, session: GameSession, state: GameState) {
    val p = LocalPalette.current
    val lang = LocalLang.current
    val settings by vm.settings.collectAsState()
    val q: Question? = session.engine.question(state)
    val bubble by session.bubble.collectAsState()

    var showMenu by remember { mutableStateOf(false) }
    var blockInfo by remember { mutableStateOf<Int?>(null) }

    // ----- pass device curtain (several humans on one device)
    val humans = state.players.count { it.kind == PlayerKind.HUMAN }
    val localMulti = session.mode != GameMode.ONLINE && humans >= 2 && settings.passScreen
    var confirmedHuman by remember { mutableStateOf<String?>(if (session.isLocal(state.currentPlayer.id)) state.currentPlayer.id else null) }
    val needCurtain = localMulti && session.isLocal(state.currentPlayer.id) && confirmedHuman != state.currentPlayer.id && state.phase != Phase.GAME_OVER

    // ----- doubt drama and secret check
    var seenDoubt by remember { mutableStateOf(state.lastDoubt?.let { state.round to it.seq }) }
    val doubt = state.lastDoubt
    val showDoubt = doubt != null && seenDoubt != (state.round to doubt.seq)
    var peekActive by remember { mutableStateOf(false) }
    var peekDone by remember { mutableStateOf(false) }
    val doubtedLocalHuman = doubt != null && session.mode != GameMode.ONLINE && state.player(doubt.doubtedId).kind == PlayerKind.HUMAN
    val needsPeek = showDoubt && doubt!!.final && doubtedLocalHuman

    // ----- round summary when the round changes
    var lastRound by remember { mutableIntStateOf(state.round) }
    var lastQuestion by remember { mutableStateOf(q) }
    var lastColors by remember { mutableStateOf(state.itemColors) }
    var lastRow by remember { mutableStateOf(state.arrangement) }
    var summary by remember { mutableStateOf<Summary?>(null) }
    LaunchedEffect(state.round, state.questionId) {
        if (state.round != lastRound && lastQuestion != null) {
            val pts = state.events.filter { it.round == lastRound }.groupBy { it.playerId }.mapValues { e -> e.value.sumOf { it.delta } }
            summary = Summary(lastQuestion!!, lastColors, lastRound, pts, lastRow)
        }
        lastRound = state.round
        if (q != null) { lastQuestion = q; lastColors = state.itemColors }
    }
    LaunchedEffect(state.arrangement, state.round) { if (state.arrangement.isNotEmpty()) lastRow = state.arrangement }

    // ----- score pops
    val pops = remember { mutableStateListOf<ScoreEvent>() }
    var seenEvents by remember { mutableIntStateOf(state.events.size) }
    LaunchedEffect(state.events.size) {
        if (state.events.size > seenEvents) state.events.drop(seenEvents).forEach { e ->
            pops += e
            if (e.delta != 0) vm.sound.play(if (e.delta > 0) Sfx.POINTS else Sfx.FAIL)
        }
        seenEvents = state.events.size
    }
    LaunchedEffect(pops.size) { if (pops.isNotEmpty()) { delay(1400); pops.clear() } }

    // ----- player switch: banner + jingle
    var lastCurrent by remember { mutableStateOf(state.currentPlayer.id) }
    var bannerFor by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(state.currentPlayer.id) {
        if (state.currentPlayer.id != lastCurrent) {
            lastCurrent = state.currentPlayer.id
            bannerFor = state.currentPlayer.id
            vm.sound.play(Sfx.SWITCH)
            delay(1800)
            if (bannerFor == state.currentPlayer.id) bannerFor = null
        }
    }

    // ----- AI holds while overlays are shown; privacy flag while secrets are on screen
    val holding = showDoubt || summary != null || needCurtain || showMenu || peekActive
    LaunchedEffect(holding) { session.holdAi.value = holding }
    LaunchedEffect(needCurtain, peekActive) { vm.secure.value = needCurtain || peekActive }

    // ----- sounds for watched (non-local) actions
    var lastPhase by remember { mutableStateOf(state.phase) }
    LaunchedEffect(state.version) {
        if (!session.isLocal(state.currentPlayer.id) || state.currentPlayer.kind == PlayerKind.AI) {
            when (state.phase) {
                Phase.FLIP_TO_BACK -> vm.sound.play(Sfx.WHOOSH)
                Phase.INSERT_CARD, Phase.CLOSE_WINDOW -> vm.sound.play(Sfx.FLIP)
                Phase.REVEAL_FIRST -> vm.sound.play(Sfx.SNAP)
                Phase.PLACE, Phase.DECIDE -> vm.sound.play(Sfx.PLOPP)
                else -> {}
            }
        }
        if (state.phase == Phase.GAME_OVER && lastPhase != Phase.GAME_OVER) { vm.sound.play(Sfx.FANFARE); vm.sound.haptic(Haptic.SUCCESS) }
        lastPhase = state.phase
    }
    LaunchedEffect(showDoubt) {
        if (showDoubt && doubt != null) {
            vm.sound.play(Sfx.HEARTBEAT); vm.sound.haptic(Haptic.DOUBT)
            if (!needsPeek) { delay(1300); vm.sound.play(if (!doubt.orderWasCorrect) Sfx.SUCCESS else Sfx.FAIL) }
        }
    }

    val canAct = session.isLocal(state.currentPlayer.id) && state.currentPlayer.kind == PlayerKind.HUMAN && !holding
    val anim = LocalAnim.current

    // ----- automatic comfort sorting after a justified doubt (never for decisions, see SortPlanner)
    var autoSorting by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val sortAllowed = canAct && q != null && settings.play.autoSort && SortPlanner.autoSortAllowed(state) && !q.isCorrect(state.arrangement)
    val sortAnimated = settings.play.sortAnimation && anim.sorting
    fun runAutoSort() {
        if (autoSorting || q == null) return
        val actions = SortPlanner.actions(state, q, state.currentPlayer.id)
        autoSorting = true
        scope.launch {
            for (a in actions) {
                if (!session.perform(a)) break
                vm.sound.play(Sfx.PLOPP)
                delay(if (sortAnimated) settings.play.sortStepMillis.toLong() else 40L)
            }
            autoSorting = false
        }
    }
    LaunchedEffect(sortAllowed, state.lastDoubt?.seq) {
        if (sortAllowed && !settings.play.confirmAuto) { delay(if (sortAnimated) 500L else 0L); runAutoSort() }
    }
    val borderColor by animateColorAsState(playerColor(state.currentPlayer.color), tween(500), label = "border")

    val look = LocalLook.current
    Column(Modifier.fillMaxSize().border(if (look.style == de.schaetzit.app.data.DesignStyle.PARTY) 4.dp else 2.dp, borderColor.copy(alpha = 0.7f), RoundedCornerShape((18 * look.corners).dp))) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconCircleButton(Icons.Default.Menu, tr("Menü", "Menu")) { showMenu = true }
            Spacer(Modifier.width(8.dp))
            Row(Modifier.weight(1f).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                state.players.forEachIndexed { i, pl ->
                    val active = i == state.current
                    val score by animateIntAsState(state.scores[pl.id] ?: 0, tween(700), label = "score")
                    Box {
                        Row(
                            Modifier.clip(RoundedCornerShape(14.dp))
                                .background(if (active) playerColor(pl.color) else p.surface.copy(alpha = 0.9f))
                                .border(if (i == state.starter) 2.dp else 0.dp, p.accent, RoundedCornerShape(14.dp))
                                .padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ColorDot(playerColor(pl.color), 18.dp, label = if (pl.kind == PlayerKind.AI) AiPersonas.byId(pl.aiPersona).avatar else null)
                            Spacer(Modifier.width(5.dp))
                            Text(pl.name.take(12), style = Type.smallBold, color = if (active) onPlayerColor(pl.color) else p.onSurface, maxLines = 1)
                            Spacer(Modifier.width(5.dp))
                            Text("$score", style = Type.bodyBold, color = if (active) onPlayerColor(pl.color) else p.accent3)
                        }
                        pops.filter { it.playerId == pl.id }.forEach { e -> key(e.seq) { ScorePop(e.delta, Modifier.align(Alignment.Center)) } }
                    }
                }
            }
        }
        val roundText = tr("Runde ${minOf(state.round + 1, state.totalRounds)}/${state.totalRounds}", "Round ${minOf(state.round + 1, state.totalRounds)}/${state.totalRounds}")
        HintBar(roundText, hintText(state, q, canAct, lang))
        if (session is OnlineSession) OnlineStatus(session)
        Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 2.dp, vertical = 2.dp)) {
            if (state.phase != Phase.GAME_OVER) {
                Board(
                    state = state, question = q, canAct = canAct, sound = vm.sound,
                    onAction = { a -> session.perform(a) },
                    onCardOut = { session.perform(GameAction.PullCard(state.currentPlayer.id)) },
                    onBlockInfo = { blockInfo = it },
                    play = settings.play,
                    instantMoves = autoSorting && !sortAnimated,
                )
                if (sortAllowed && settings.play.confirmAuto && !autoSorting) {
                    GlossyButton(tr("Automatisch sortieren", "Sort automatically"), icon = Icons.Default.Refresh, height = 46.dp,
                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp)) { runAutoSort() }
                }
                if (canAct && state.phase == Phase.PLACE && state.pendingItems.isEmpty() && !settings.altControls) {
                    GlossyButton(tr("Reihe festlegen – weitergeben", "Lock in row – pass on"), icon = Icons.AutoMirrored.Filled.ArrowForward,
                        color = p.good, height = 46.dp, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp)) {
                        session.perform(GameAction.ConfirmPlacement(state.currentPlayer.id)); vm.sound.play(Sfx.WHOOSH)
                    }
                }
                bannerFor?.let { id -> state.players.firstOrNull { it.id == id }?.let { PlayerSwitchBanner(it, Modifier.align(Alignment.TopCenter).padding(top = 8.dp)) } }
                bubble?.let { b ->
                    var visible by remember(b.id) { mutableStateOf(true) }
                    LaunchedEffect(b.id) { delay(2600); visible = false }
                    if (visible) state.players.firstOrNull { it.id == b.playerId }?.let { pl ->
                        SpeechBubble(pl, AiPersonas.byId(pl.aiPersona).avatar, b.text.get(lang), Modifier.align(Alignment.TopCenter).padding(top = 52.dp))
                    }
                }
                blockInfo?.let { item ->
                    LaunchedEffect(item) { delay(2200); blockInfo = null }
                    if (q != null) Text(q.items[item].name.get(lang), style = Type.bodyBold, color = Color(0xFF2B2B3A), textAlign = TextAlign.Center,
                        modifier = Modifier.align(Alignment.Center).clip(RoundedCornerShape(14.dp)).background(Color.White).padding(12.dp))
                }
            }
        }
        if (settings.altControls && state.phase != Phase.GAME_OVER) AltControls(session, state, canAct, vm)
    }

    if (state.phase == Phase.GAME_OVER && summary == null && !showDoubt) GameOver(vm, session, state)

    summary?.let { sm ->
        RoundSummary(sm.question, sm.colors, sm.round + 1, state.totalRounds, state.players.map { it to (sm.points[it.id] ?: 0) },
            onNext = { summary = null; vm.sound.play(Sfx.TICK) },
            nextLabel = if (state.phase == Phase.GAME_OVER) tr("Zur Siegerehrung", "To the award ceremony") else tr("Karte unter den Stapel – weiter", "Card under the stack – continue"),
            playerRow = sm.row, autoSort = settings.play.autoSort, sortAnimation = settings.play.sortAnimation, stepMillis = settings.play.sortStepMillis)
    }

    if (showDoubt && doubt != null && summary == null && !peekActive) {
        DoubtDrama(state.player(doubt.doubterId), state.player(doubt.doubtedId), doubt.orderWasCorrect, doubt.final,
            waitForPeek = needsPeek && !peekDone,
            onPeekNeeded = { peekActive = true },
            onDone = { seenDoubt = state.round to doubt.seq; peekDone = false })
    }
    if (peekActive && doubt != null && q != null) {
        val doubted = state.player(doubt.doubtedId)
        if (localMulti && confirmedHuman != doubted.id) {
            PassDeviceCurtain(doubted) { confirmedHuman = doubted.id; vm.sound.play(Sfx.TICK) }
        } else {
            SecretPeek(doubted, q, state.itemColors, state.revealed, doubt.orderWasCorrect) {
                peekActive = false; peekDone = true
                vm.sound.play(if (!doubt.orderWasCorrect) Sfx.SUCCESS else Sfx.FAIL)
            }
        }
    }

    if (needCurtain && !showDoubt && summary == null && !peekActive) {
        PassDeviceCurtain(state.currentPlayer) { confirmedHuman = state.currentPlayer.id; vm.sound.play(Sfx.TICK) }
    } else if (!localMulti && session.isLocal(state.currentPlayer.id)) {
        LaunchedEffect(state.currentPlayer.id) { confirmedHuman = state.currentPlayer.id }
    }

    if (showMenu) PauseMenu(vm, session, onClose = { showMenu = false })
}

/** Accessibility: visible buttons that trigger the same actions as the gestures (setting "Bedienhilfen"). */
@Composable
private fun AltControls(session: GameSession, state: GameState, canAct: Boolean, vm: AppViewModel) {
    val p = LocalPalette.current
    val me = state.currentPlayer.id
    var selected by remember(state.version) { mutableStateOf(state.pendingItems.firstOrNull() ?: state.arrangement.firstOrNull()) }
    var pos by remember(state.version) { mutableIntStateOf(state.arrangement.size) }
    fun act(a: GameAction) { if (session.perform(a)) vm.sound.play(Sfx.CLACK) else vm.sound.play(Sfx.FAIL) }
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        if (!canAct) { Text(tr("Bedienhilfe: warte auf deinen Zug", "Assist: wait for your turn"), style = Type.small, color = p.muted); return@Row }
        when (state.phase) {
            Phase.DRAW_CARD -> ChoiceChip(tr("Karte ziehen", "Draw card"), false) { act(GameAction.DrawCard(me)) }
            Phase.FLIP_TO_BACK, Phase.FLIP_TO_FRONT -> ChoiceChip(tr("Halter drehen", "Turn holder"), false) { act(GameAction.FlipHolder(me)) }
            Phase.INSERT_CARD -> ChoiceChip(tr("Karte einschieben", "Insert card"), false) { act(GameAction.InsertCard(me)) }
            Phase.CLOSE_WINDOW, Phase.CLOSE_AFTER_WRONG_DOUBT -> ChoiceChip(tr("Balken auflegen", "Place beam"), false) { act(GameAction.CloseWindow(me)) }
            Phase.REVEAL_FIRST, Phase.ADVANCE -> ChoiceChip(tr("Karte hochschieben", "Push card up"), false) { act(GameAction.AdvanceCard(me)) }
            Phase.DECIDE -> {
                ChoiceChip(tr("Ich hege Zweifel!", "I have doubts!"), false, color = p.bad) { act(GameAction.Doubt(me)) }
                ChoiceChip(tr("Alles korrekt!", "All correct!"), false, color = p.good) { act(GameAction.AdvanceCard(me)) }
            }
            Phase.PLACE, Phase.CORRECT_BLOCKS, Phase.FINAL_RESORT -> {
                val movable = if (state.phase == Phase.PLACE) state.pendingItems + state.placedThisTurn else state.arrangement
                movable.distinct().forEach { item -> ChoiceChip("${item + 1}", selected == item) { selected = item } }
                ChoiceChip("◀", false) { pos = (pos - 1).coerceAtLeast(0) }
                Text("${tr("Platz", "slot")} ${pos + 1}", style = Type.bodyBold, color = p.onSurface, modifier = Modifier.align(Alignment.CenterVertically))
                ChoiceChip("▶", false) { pos = (pos + 1).coerceAtMost(state.arrangement.size) }
                ChoiceChip(tr("Einsetzen", "Place"), false, color = p.good) { selected?.let { act(GameAction.PlaceBlock(me, it, pos.coerceAtMost((state.arrangement - it).size))) } }
                if (state.phase == Phase.PLACE && state.pendingItems.isEmpty()) ChoiceChip(tr("Reihe festlegen", "Lock in row"), false, color = p.accent3) { act(GameAction.ConfirmPlacement(me)) }
                if (state.phase == Phase.CORRECT_BLOCKS) ChoiceChip(tr("Balken auflegen", "Place beam"), false) { act(GameAction.CloseWindow(me)) }
                if (state.phase == Phase.FINAL_RESORT) ChoiceChip(tr("Aufdecken", "Reveal"), false) { act(GameAction.RevealFinal(me)) }
            }
            Phase.ROUND_END -> ChoiceChip(tr("Karte herausziehen", "Pull out card"), false) { act(GameAction.PullCard(me)) }
            Phase.GAME_OVER -> {}
        }
    }
}

@Composable
private fun HintBar(round: String, hint: String) {
    val p = LocalPalette.current
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 8.dp).clip(RoundedCornerShape((12 * LocalLook.current.corners).dp)).background(p.surface.copy(alpha = 0.88f)).padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(round, style = Type.tiny, color = p.accent3)
        Spacer(Modifier.width(10.dp))
        Text(hint, style = Type.small, color = p.onSurface, modifier = Modifier.weight(1f).heightIn(min = 34.dp), maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun OnlineStatus(session: OnlineSession) {
    val p = LocalPalette.current
    val conn by session.client.conn.collectAsState()
    val room by session.client.room.collectAsState()
    val de = LocalLang.current == Lang.DE
    val offline = room?.members?.filter { !it.connected }.orEmpty()
    val text = when {
        conn != ConnState.CONNECTED -> if (de) "Verbindung verloren – verbinde neu …" else "Connection lost – reconnecting …"
        offline.isNotEmpty() -> offline.joinToString { m ->
            if (m.autopilot) (if (de) "${m.name} ist offline – KI spielt" else "${m.name} is offline – AI is playing")
            else (if (de) "${m.name} ist offline (seit ${m.offlineSeconds} s)" else "${m.name} is offline (for ${m.offlineSeconds} s)")
        }
        else -> null
    }
    if (text != null) Text(text, style = Type.smallBold, color = Color.White,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp).clip(RoundedCornerShape(12.dp)).background(p.bad).padding(8.dp))
}

@Composable
private fun hintText(state: GameState, q: Question?, canAct: Boolean, lang: Lang): String {
    val name = state.currentPlayer.name
    if (!canAct) {
        val what = when (state.phase) {
            Phase.DRAW_CARD, Phase.FLIP_TO_BACK, Phase.INSERT_CARD, Phase.FLIP_TO_FRONT, Phase.CLOSE_WINDOW, Phase.REVEAL_FIRST -> tr("bereitet die Karte vor", "is preparing the card")
            Phase.PLACE -> tr("schätzt und setzt ein Klötzchen", "is estimating and placing a block")
            Phase.DECIDE -> tr("überlegt: anzweifeln oder durchwinken?", "is thinking: doubt or wave through?")
            Phase.CORRECT_BLOCKS -> tr("sortiert die Klötzchen richtig", "is sorting the blocks correctly")
            Phase.CLOSE_AFTER_WRONG_DOUBT -> tr("legt den Holzbalken zurück", "is putting the beam back")
            Phase.ADVANCE -> tr("schiebt die Karte weiter", "is pushing the card on")
            Phase.FINAL_RESORT -> tr("sortiert neu", "is re-sorting")
            Phase.ROUND_END -> tr("zieht die Karte heraus", "is pulling out the card")
            Phase.GAME_OVER -> ""
        }
        return "$name $what …"
    }
    return when (state.phase) {
        Phase.DRAW_CARD -> tr("$name, du beginnst! Ziehe die unterste Karte vom Stapel nach oben.", "$name, you start! Drag the bottom card up from the stack.")
        Phase.FLIP_TO_BACK -> tr("Wische seitlich über den Kartenhalter, um ihn auf die Rückseite zu drehen.", "Swipe sideways across the card holder to turn it to its back.")
        Phase.INSERT_CARD -> tr("Schiebe die Karte von unten in den Schlitz des Kartenhalters.", "Slide the card into the holder's slot from below.")
        Phase.FLIP_TO_FRONT -> tr("Wische erneut, um den Kartenhalter wieder umzudrehen.", "Swipe again to turn the holder back around.")
        Phase.CLOSE_WINDOW -> tr("Ziehe den Holzbalken auf das Kontrollfenster.", "Drag the wooden beam onto the control window.")
        Phase.REVEAL_FIRST -> tr("Schiebe die Karte nach oben, bis Frage und zwei Begriffe zu sehen sind.", "Push the card up until the question and two items are visible.")
        Phase.PLACE -> when (state.pendingItems.size) {
            2 -> tr("Lies vor und ordne beide Klötzchen auf dem Pfeil-Feld an.", "Read aloud and arrange both blocks on the arrow field.")
            1 -> tr("Ordne „${q?.items?.get(state.pendingItems[0])?.name?.get(lang)}“ in die Reihe ein.", "Place \"${q?.items?.get(state.pendingItems[0])?.name?.get(lang)}\" into the row.")
            else -> tr("Alles platziert? Dann Reihe festlegen.", "All placed? Then lock in the row.")
        }
        Phase.DECIDE -> if (state.revealed == 9)
            tr("Letzte Chance: Balken wegziehen = anzweifeln · Karte hochschieben = „Alles korrekt!“", "Last chance: pull the beam away = doubt · push the card up = \"All correct!\"")
        else tr("Balken wegziehen = „Ich hege Zweifel!“ · Karte weiterschieben = „Alles korrekt!“", "Pull the beam away = \"I have doubts!\" · push the card on = \"All correct!\"")
        Phase.CORRECT_BLOCKS -> tr("Gut gezweifelt! Sortiere die Klötzchen wie im Fenster und lege den Balken zurück.", "Well doubted! Sort the blocks as shown in the window and put the beam back.")
        Phase.CLOSE_AFTER_WRONG_DOUBT -> tr("Lege den Holzbalken zurück auf das Kontrollfenster.", "Put the wooden beam back onto the control window.")
        Phase.ADVANCE -> tr("Schiebe die Karte um einen Begriff weiter nach oben.", "Push the card up by one item.")
        Phase.FINAL_RESORT -> tr("Sortiere beliebig viele Klötzchen neu – dann Balken wegziehen zum Aufdecken.", "Re-sort as many blocks as you like – then pull the beam away to reveal.")
        Phase.ROUND_END -> tr("Runde vorbei! Schiebe die Karte ganz nach oben heraus.", "Round over! Push the card all the way up and out.")
        Phase.GAME_OVER -> tr("Spiel beendet!", "Game over!")
    }
}

@Composable
private fun PauseMenu(vm: AppViewModel, session: GameSession, onClose: () -> Unit) {
    val p = LocalPalette.current
    Scrim(0.6f, onTap = onClose) {
        Panel(Modifier.padding(24.dp).widthIn(max = 420.dp)) {
            Text(tr("Pause", "Paused"), style = Type.title, color = p.onSurface)
            Spacer(Modifier.height(16.dp))
            GlossyButton(tr("Fortsetzen", "Resume"), Modifier.fillMaxWidth(), onClick = onClose)
            Spacer(Modifier.height(12.dp))
            GlossyButton(tr("Spielregeln", "Rules"), Modifier.fillMaxWidth(), color = p.accent3, textColor = Color.White) { onClose(); vm.navigate(Screen.Rules) }
            Spacer(Modifier.height(12.dp))
            GlossyButton(tr("Einstellungen", "Settings"), Modifier.fillMaxWidth(), color = p.turquoise, textColor = Color.White) { onClose(); vm.navigate(Screen.SettingsScreen) }
            Spacer(Modifier.height(12.dp))
            val label = if (session is OnlineSession) tr("Raum verlassen", "Leave room") else tr("Spiel speichern und beenden", "Save and quit")
            GlossyButton(label, Modifier.fillMaxWidth(), color = p.accent2, textColor = Color.White, icon = Icons.Default.Home) { onClose(); vm.endSession(); vm.home() }
        }
    }
}

@Composable
private fun GameOver(vm: AppViewModel, session: GameSession, state: GameState) {
    val p = LocalPalette.current
    val ranking = session.engine.ranking(state)
    val winners = session.engine.winners(state)
    Box(Modifier.fillMaxSize()) {
        Scrim(0.65f) {
            Panel(Modifier.padding(16.dp).widthIn(max = 480.dp)) {
                Text(if (winners.size == 1) tr("${winners[0].name} gewinnt!", "${winners[0].name} wins!") else tr("Geteilter Sieg: ", "Shared victory: ") + winners.joinToString { it.name },
                    style = Type.subheading, color = p.onSurface, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Podium(ranking, Modifier.align(Alignment.CenterHorizontally))
                Spacer(Modifier.height(10.dp))
                ranking.forEach { (place, pl, score) ->
                    val st = state.stats[pl.id]
                    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("$place.", style = Type.bodyBold, color = if (place == 1) p.accent3 else p.muted, modifier = Modifier.width(30.dp))
                        Column(Modifier.weight(1f)) {
                            Text(pl.name, style = Type.bodyBold, color = p.onSurface)
                            if (st != null) Text(tr("${st.correctPlacements}/${st.placements} richtig geschätzt · ${st.correctDoubts}/${st.doubts} Zweifel erfolgreich",
                                "${st.correctPlacements}/${st.placements} estimates right · ${st.correctDoubts}/${st.doubts} doubts successful"), style = Type.tiny, color = p.muted)
                        }
                        Text("$score", style = Type.heading, color = p.accent3)
                    }
                }
                Spacer(Modifier.height(14.dp))
                if (session.mode != GameMode.ONLINE) {
                    GlossyButton(tr("Revanche!", "Rematch!"), Modifier.fillMaxWidth(), icon = Icons.Default.Refresh) {
                        vm.startLocalGame(state.config.copy(seed = kotlin.random.Random.nextLong(), firstStarter = (state.config.firstStarter + 1) % state.players.size), session.mode)
                    }
                    Spacer(Modifier.height(10.dp))
                }
                GlossyButton(tr("Statistiken", "Statistics"), Modifier.fillMaxWidth(), color = p.accent3, textColor = Color.White) { vm.endSession(); vm.home(); vm.navigate(Screen.Stats) }
                Spacer(Modifier.height(10.dp))
                GlossyButton(tr("Hauptmenü", "Main menu"), Modifier.fillMaxWidth(), color = p.accent2, textColor = Color.White, icon = Icons.Default.Home) { vm.endSession(); vm.home() }
            }
        }
        val localHumans = state.players.filter { it.kind == PlayerKind.HUMAN && session.isLocal(it.id) }
        val lost = localHumans.size == 1 && winners.none { it.id == localHumans[0].id }
        if (LocalAnim.current.victory) { if (lost) DefeatEffect() else Confetti(particles = 90) }
    }
}
