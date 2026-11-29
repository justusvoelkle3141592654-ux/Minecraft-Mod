package de.schaetzit.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import de.schaetzit.app.audio.Sfx
import de.schaetzit.app.data.GameMode
import de.schaetzit.app.game.GameSession
import de.schaetzit.app.game.OnlineSession
import de.schaetzit.app.online.ConnState
import de.schaetzit.app.ui.board.Board
import de.schaetzit.app.ui.board.Confetti
import de.schaetzit.app.ui.board.DoubtDrama
import de.schaetzit.app.ui.board.PassDeviceCurtain
import de.schaetzit.app.ui.board.RoundSummary
import de.schaetzit.app.ui.board.Scrim
import de.schaetzit.app.ui.board.ScorePop
import de.schaetzit.app.ui.board.SpeechBubble
import de.schaetzit.app.ui.components.ColorDot
import de.schaetzit.app.ui.components.GlossyButton
import de.schaetzit.app.ui.components.IconCircleButton
import de.schaetzit.app.ui.components.Panel
import de.schaetzit.app.ui.theme.LocalLang
import de.schaetzit.app.ui.theme.LocalPalette
import de.schaetzit.app.ui.theme.Type
import de.schaetzit.app.ui.theme.playerColor
import de.schaetzit.app.ui.theme.tr
import de.schaetzit.core.GameAction
import de.schaetzit.core.GameState
import de.schaetzit.core.Phase
import de.schaetzit.core.PlayerKind
import de.schaetzit.core.Question
import de.schaetzit.core.QuestionDatabase
import kotlinx.coroutines.delay

private data class Summary(val questionId: String, val colors: List<Int>, val round: Int)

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
    val q: Question? = state.questionId?.let { QuestionDatabase.byId(it) }
    val bubble by session.bubble.collectAsState()

    var showMenu by remember { mutableStateOf(false) }
    var blockInfo by remember { mutableStateOf<Int?>(null) }

    // ----- pass device curtain (local multi human)
    val humans = state.players.count { it.kind == PlayerKind.HUMAN }
    val localMulti = session.mode != GameMode.ONLINE && humans >= 2 && settings.passScreen
    var confirmedHuman by remember { mutableStateOf<String?>(if (session.isLocal(state.currentPlayer.id)) state.currentPlayer.id else null) }
    val needCurtain = localMulti && session.isLocal(state.currentPlayer.id) && confirmedHuman != state.currentPlayer.id && state.phase != Phase.GAME_OVER

    // ----- doubt drama
    var seenDoubt by remember { mutableStateOf(state.lastDoubt?.let { state.round to it.seq }) }
    val doubt = state.lastDoubt
    val showDoubt = doubt != null && seenDoubt != (state.round to doubt.seq)

    // ----- round summary when the round changes
    var lastRound by remember { mutableIntStateOf(state.round) }
    var lastQuestion by remember { mutableStateOf(state.questionId) }
    var lastColors by remember { mutableStateOf(state.itemColors) }
    var summary by remember { mutableStateOf<Summary?>(null) }
    LaunchedEffect(state.round, state.questionId) {
        if (state.round != lastRound && lastQuestion != null) {
            summary = Summary(lastQuestion!!, lastColors, lastRound)
        }
        lastRound = state.round
        if (state.questionId != null) { lastQuestion = state.questionId; lastColors = state.itemColors }
    }

    // ----- score pops
    val pops = remember { mutableStateListOf<Pair<Int, de.schaetzit.core.ScoreEvent>>() }
    var seenEvents by remember { mutableIntStateOf(state.events.size) }
    LaunchedEffect(state.events.size) {
        if (state.events.size > seenEvents) {
            state.events.drop(seenEvents).forEach { e -> pops += (e.seq to e); if (e.delta != 0) vm.sound.play(if (e.delta > 0) Sfx.POINTS else Sfx.FAIL) }
        }
        seenEvents = state.events.size
    }
    LaunchedEffect(pops.size) { if (pops.isNotEmpty()) { delay(1400); pops.clear() } }

    // ----- AI holds while overlays are shown
    val holding = showDoubt || summary != null || needCurtain || showMenu
    LaunchedEffect(holding) { session.holdAi.value = holding }

    // ----- sounds for watched (non-local) actions
    var lastPhase by remember { mutableStateOf(state.phase) }
    LaunchedEffect(state.version) {
        if (!session.isLocal(state.currentPlayer.id) || state.currentPlayer.kind == PlayerKind.AI) {
            when (state.phase) {
                Phase.FLIP_TO_BACK -> vm.sound.play(Sfx.WHOOSH)
                Phase.INSERT_CARD, Phase.CLOSE_WINDOW -> vm.sound.play(Sfx.FLIP)
                Phase.REVEAL_FIRST -> vm.sound.play(Sfx.SNAP)
                Phase.PLACE, Phase.DECIDE -> vm.sound.play(Sfx.CLACK)
                else -> {}
            }
        }
        if (state.phase == Phase.GAME_OVER && lastPhase != Phase.GAME_OVER) vm.sound.play(Sfx.FANFARE)
        lastPhase = state.phase
    }
    LaunchedEffect(showDoubt) {
        if (showDoubt && doubt != null) {
            vm.sound.play(Sfx.DRUMROLL)
            delay(1300)
            vm.sound.play(if (!doubt.orderWasCorrect) Sfx.SUCCESS else Sfx.FAIL)
            vm.sound.haptic(true)
        }
    }

    val canAct = session.isLocal(state.currentPlayer.id) && state.currentPlayer.kind == PlayerKind.HUMAN && !holding

    Column(Modifier.fillMaxSize()) {
        // ------------------------------------------------ top bar
        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            IconCircleButton(Icons.Default.Menu, tr("Menü", "Menu")) { showMenu = true }
            Spacer(Modifier.width(8.dp))
            Row(Modifier.weight(1f).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                state.players.forEachIndexed { i, pl ->
                    val active = i == state.current
                    val score by animateIntAsState(state.scores[pl.id] ?: 0, tween(600), label = "score")
                    Box {
                        Row(
                            Modifier.clip(RoundedCornerShape(16.dp))
                                .background(if (active) playerColor(pl.color) else p.surface.copy(alpha = 0.8f))
                                .border(if (i == state.starter) 2.dp else 0.dp, p.accent, RoundedCornerShape(16.dp))
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ColorDot(playerColor(pl.color), 20.dp, label = if (pl.kind == PlayerKind.AI) "🤖" else null)
                            Spacer(Modifier.width(5.dp))
                            Text(pl.name.take(10), style = Type.smallBold, color = if (active) Color.White else p.onSurface, maxLines = 1)
                            Spacer(Modifier.width(5.dp))
                            Text("$score", style = Type.heading, color = if (active) Color.White else p.accent)
                        }
                        pops.filter { it.second.playerId == pl.id }.forEach { (seq, e) ->
                            androidx.compose.runtime.key(seq) { ScorePop(e.delta, Modifier.align(Alignment.Center)) }
                        }
                    }
                }
            }
        }
        // ------------------------------------------------ status
        val roundText = tr("Runde ${minOf(state.round + 1, state.totalRounds)}/${state.totalRounds}", "Round ${minOf(state.round + 1, state.totalRounds)}/${state.totalRounds}")
        HintBar(roundText, hintText(state, q, canAct, session, lang), state)
        if (session is OnlineSession) OnlineStatus(session, state)
        // ------------------------------------------------ board
        Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp)) {
            if (state.phase != Phase.GAME_OVER) {
                Board(
                    state = state, question = q, canAct = canAct, sound = vm.sound,
                    onAction = { a -> session.perform(a) },
                    onCardOut = { session.perform(GameAction.PullCard(state.currentPlayer.id)) },
                    onBlockInfo = { blockInfo = it },
                )
                // Confirm placement button
                if (canAct && state.phase == Phase.PLACE && state.pendingItems.isEmpty()) {
                    GlossyButton(
                        tr("Fertig – weitergeben", "Done – pass on"), icon = Icons.AutoMirrored.Filled.ArrowForward,
                        color = p.good, textColor = Color.White,
                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp),
                    ) { session.perform(GameAction.ConfirmPlacement(state.currentPlayer.id)); vm.sound.play(Sfx.WHOOSH) }
                }
                bubble?.let { b ->
                    var visible by remember(b.id) { mutableStateOf(true) }
                    LaunchedEffect(b.id) { delay(2600); visible = false }
                    if (visible) {
                        val pl = state.players.firstOrNull { it.id == b.playerId }
                        if (pl != null) SpeechBubble(pl, b.text.get(lang), Modifier.align(Alignment.TopCenter).padding(top = 40.dp))
                    }
                }
                blockInfo?.let { item ->
                    LaunchedEffect(item) { delay(2200); blockInfo = null }
                    if (q != null) Text(
                        q.items[item].name.get(lang),
                        style = Type.bodyBold, color = Color(0xFF231A47), textAlign = TextAlign.Center,
                        modifier = Modifier.align(Alignment.Center).clip(RoundedCornerShape(14.dp)).background(Color.White).padding(12.dp),
                    )
                }
            }
        }
    }

    // ------------------------------------------------ overlays
    if (state.phase == Phase.GAME_OVER && summary == null) GameOver(vm, session, state)

    summary?.let { sm ->
        val sq = QuestionDatabase.byId(sm.questionId)
        if (sq != null) {
            RoundSummary(sq, sm.colors, sm.round + 1, state.totalRounds,
                onNext = { summary = null; vm.sound.play(Sfx.TICK) },
                nextLabel = if (state.phase == Phase.GAME_OVER) tr("Zum Ergebnis", "Show results") else tr("Karte unter den Stapel – weiter", "Card under the stack – continue"))
        } else summary = null
    }

    if (showDoubt && doubt != null && summary == null) {
        DoubtDrama(state.player(doubt.doubterId), state.player(doubt.doubtedId), doubt.orderWasCorrect, doubt.final) {
            seenDoubt = state.round to doubt.seq
        }
    }

    if (needCurtain && !showDoubt && summary == null) {
        PassDeviceCurtain(state.currentPlayer) { confirmedHuman = state.currentPlayer.id; vm.sound.play(Sfx.TICK) }
    } else if (!needCurtain && session.isLocal(state.currentPlayer.id)) {
        LaunchedEffect(state.currentPlayer.id) { confirmedHuman = state.currentPlayer.id }
    }

    if (showMenu) PauseMenu(vm, session, onClose = { showMenu = false })
}

@Composable
private fun HintBar(round: String, hint: String, state: GameState) {
    val p = LocalPalette.current
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 10.dp).clip(RoundedCornerShape(16.dp))
            .background(p.surface.copy(alpha = 0.85f)).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(round, style = Type.smallBold, color = p.accent)
        Spacer(Modifier.width(10.dp))
        Text(hint, style = Type.bodyBold, color = p.onSurface, modifier = Modifier.weight(1f).heightIn(min = 40.dp), maxLines = 3)
    }
}

@Composable
private fun OnlineStatus(session: OnlineSession, state: GameState) {
    val p = LocalPalette.current
    val conn by session.client.conn.collectAsState()
    val room by session.client.room.collectAsState()
    var tick by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) { while (true) { delay(1000); tick++ } }
    val offline = room?.members?.filter { !it.connected }.orEmpty()
    val de = LocalLang.current == de.schaetzit.core.Lang.DE
    val text = when {
        conn != ConnState.CONNECTED -> tr("Verbindung unterbrochen – verbinde neu …", "Connection lost – reconnecting …")
        offline.isNotEmpty() -> offline.joinToString { m ->
            val left = (OnlineSession.AUTOPILOT_SECONDS - session.offlineSeconds(m.id)).coerceAtLeast(0)
            if (left > 0) (if (de) "${m.name} ist offline (KI übernimmt in ${left}s)" else "${m.name} is offline (AI takes over in ${left}s)")
            else (if (de) "${m.name} ist offline – KI spielt" else "${m.name} is offline – AI is playing")
        }
        else -> null
    }
    tick.let { }
    if (text != null) {
        Text(text, style = Type.smallBold, color = Color.White,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp).clip(RoundedCornerShape(12.dp)).background(p.bad).padding(8.dp))
    }
}

@Composable
private fun hintText(state: GameState, q: Question?, canAct: Boolean, session: GameSession, lang: de.schaetzit.core.Lang): String {
    val name = state.currentPlayer.name
    if (!canAct) {
        val what = when (state.phase) {
            Phase.DRAW_CARD, Phase.FLIP_TO_BACK, Phase.INSERT_CARD, Phase.FLIP_TO_FRONT, Phase.CLOSE_WINDOW, Phase.REVEAL_FIRST ->
                tr("bereitet die Karte vor", "is preparing the card")
            Phase.PLACE -> tr("schätzt und setzt ein Klötzchen", "is estimating and placing a block")
            Phase.DECIDE -> tr("überlegt: anzweifeln oder durchwinken?", "is thinking: doubt or wave through?")
            Phase.CORRECT_BLOCKS -> tr("sortiert die Klötzchen richtig", "is sorting the blocks correctly")
            Phase.CLOSE_AFTER_WRONG_DOUBT -> tr("legt den Holzbalken zurück", "is putting the beam back")
            Phase.ADVANCE -> tr("schiebt die Karte weiter", "is pushing the card on")
            Phase.FINAL_RESORT -> tr("sortiert neu", "is re-sorting")
            Phase.ROUND_END -> tr("zieht die Karte heraus", "is pulling out the card")
            else -> ""
        }
        return "$name $what …"
    }
    return when (state.phase) {
        Phase.DRAW_CARD -> tr("$name, du beginnst! Ziehe die unterste Karte vom Stapel nach oben.", "$name, you start! Drag the bottom card up from the stack.")
        Phase.FLIP_TO_BACK -> tr("Wische seitlich über den Kartenhalter, um ihn auf die Rückseite zu drehen.", "Swipe sideways across the card holder to turn it to its back.")
        Phase.INSERT_CARD -> tr("Schiebe die Karte von unten in den Kartenhalter.", "Slide the card into the holder from below.")
        Phase.FLIP_TO_FRONT -> tr("Wische erneut, um den Kartenhalter wieder umzudrehen.", "Swipe again to turn the holder back around.")
        Phase.CLOSE_WINDOW -> tr("Ziehe den Holzbalken auf das Kontrollfenster.", "Drag the wooden beam onto the control window.")
        Phase.REVEAL_FIRST -> tr("Schiebe die Karte nach oben, bis Frage und zwei Begriffe zu sehen sind.", "Push the card up until the question and two items are visible.")
        Phase.PLACE -> when (state.pendingItems.size) {
            2 -> tr("Lies vor und ordne beide Klötzchen auf dem Pfeil-Feld an.", "Read aloud and arrange both blocks on the arrow field.")
            1 -> tr("Ordne „${q?.items?.get(state.pendingItems[0])?.name?.get(lang)}“ in die Reihe ein.", "Place \"${q?.items?.get(state.pendingItems[0])?.name?.get(lang)}\" into the row.")
            else -> tr("Alles platziert? Dann gib weiter.", "All placed? Then pass on.")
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
            GlossyButton(tr("Weiterspielen", "Resume"), Modifier.fillMaxWidth(), onClick = onClose)
            Spacer(Modifier.height(12.dp))
            GlossyButton(tr("Spielregeln", "Rules"), Modifier.fillMaxWidth(), color = p.accent3, textColor = Color.White) { onClose(); vm.navigate(Screen.Rules) }
            Spacer(Modifier.height(12.dp))
            GlossyButton(tr("Einstellungen", "Settings"), Modifier.fillMaxWidth(), color = p.accent3, textColor = Color.White) { onClose(); vm.navigate(Screen.SettingsScreen) }
            Spacer(Modifier.height(12.dp))
            val label = if (session is OnlineSession) tr("Raum verlassen", "Leave room") else tr("Zum Hauptmenü (Spiel wird gespeichert)", "Main menu (game is saved)")
            GlossyButton(label, Modifier.fillMaxWidth(), color = p.accent2, textColor = Color.White, icon = Icons.Default.Home) {
                onClose(); vm.endSession(); vm.home()
            }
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
            Panel(Modifier.padding(20.dp).widthIn(max = 460.dp)) {
                Text("🏆", style = Type.hero, modifier = Modifier.align(Alignment.CenterHorizontally))
                Text(
                    if (winners.size == 1) tr("${winners[0].name} gewinnt!", "${winners[0].name} wins!")
                    else tr("Geteilter Sieg: ", "Shared victory: ") + winners.joinToString { it.name },
                    style = Type.title, color = p.onSurface, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(14.dp))
                ranking.forEach { (place, pl, score) ->
                    val st = state.stats[pl.id]
                    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("$place.", style = Type.heading, color = if (place == 1) p.accent else p.muted, modifier = Modifier.width(34.dp))
                        ColorDot(playerColor(pl.color), 26.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(pl.name, style = Type.bodyBold, color = p.onSurface)
                            if (st != null) Text(
                                tr("${st.correctPlacements}/${st.placements} richtig geschätzt · ${st.correctDoubts}/${st.doubts} Zweifel erfolgreich",
                                   "${st.correctPlacements}/${st.placements} estimates right · ${st.correctDoubts}/${st.doubts} doubts successful"),
                                style = Type.small, color = p.muted,
                            )
                        }
                        Text("$score", style = Type.title, color = p.accent)
                    }
                }
                Spacer(Modifier.height(18.dp))
                if (session.mode != GameMode.ONLINE) {
                    GlossyButton(tr("Revanche!", "Rematch!"), Modifier.fillMaxWidth(), icon = Icons.Default.Refresh) {
                        vm.startLocalGame(state.config.copy(seed = kotlin.random.Random.nextLong(), firstStarter = (state.config.firstStarter + 1) % state.players.size), session.mode)
                    }
                    Spacer(Modifier.height(10.dp))
                }
                GlossyButton(tr("Statistiken", "Statistics"), Modifier.fillMaxWidth(), color = p.accent3, textColor = Color.White) {
                    vm.endSession(); vm.home(); vm.navigate(Screen.Stats)
                }
                Spacer(Modifier.height(10.dp))
                GlossyButton(tr("Hauptmenü", "Main menu"), Modifier.fillMaxWidth(), color = p.accent2, textColor = Color.White, icon = Icons.Default.Home) {
                    vm.endSession(); vm.home()
                }
            }
        }
        Confetti()
    }
}
