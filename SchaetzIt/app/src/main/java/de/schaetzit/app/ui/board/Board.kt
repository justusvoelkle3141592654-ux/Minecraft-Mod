package de.schaetzit.app.ui.board

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.compose.ui.platform.testTag
import de.schaetzit.app.audio.Sfx
import de.schaetzit.app.audio.SoundEngine
import de.schaetzit.app.ui.components.BlockView
import de.schaetzit.app.ui.components.GlossyButton
import de.schaetzit.app.ui.components.SymbolBadge
import de.schaetzit.app.ui.theme.LocalLang
import de.schaetzit.app.ui.theme.LocalPalette
import de.schaetzit.app.ui.theme.LocalReduceMotion
import de.schaetzit.app.ui.theme.Type
import de.schaetzit.app.ui.theme.tr
import de.schaetzit.core.BlockColor
import de.schaetzit.core.GameAction
import de.schaetzit.core.GameState
import de.schaetzit.core.Phase
import de.schaetzit.core.Question
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

/** Pixel geometry of the table, derived from the available size. */
class BoardGeometry(val w: Float, val h: Float, private val density: Float) {
    private fun dp(v: Float) = v * density
    val pad = dp(10f)
    val gap = dp(8f)
    val block = minOf((w - 2 * pad) / 9.9f, dp(56f), h * 0.075f)
    val railH = block * 1.75f
    val trayH = block * 1.35f
    val ctrlH = maxOf(block * 0.95f, dp(34f))
    val bottomH = ctrlH + gap * 2
    val holder = Rect(pad, 0f, w - pad, h - railH - trayH - bottomH - gap * 2)
    private val inset = dp(10f)
    val cardWindow = Rect(holder.left + inset, holder.top + inset, holder.right - inset, holder.bottom - ctrlH - inset * 2)
    val control = Rect(holder.left + inset * 2.2f, holder.bottom - inset - ctrlH, holder.right - inset * 2.2f, holder.bottom - inset)
    val rail = Rect(pad, holder.bottom + gap, w - pad, holder.bottom + gap + railH)
    val tray = Rect(pad, rail.bottom + gap * 0.5f, w - pad, rail.bottom + gap * 0.5f + trayH)
    val beamRest = Rect(w / 2 - control.width * 0.42f, h - bottomH + gap, w / 2 + control.width * 0.42f, h - bottomH + gap + ctrlH)
    val rowH = (cardWindow.height * 0.64f / 9f).coerceIn(dp(17f), dp(36f))
    val headerH = cardWindow.height - rowH * 9
    val sliver = dp(12f)
    private val deckH = (h - rail.top - gap * 2)
    val deckW = minOf(w * 0.42f, deckH * 0.72f)
    val deck = Rect(w / 2 - deckW / 2, h - gap - deckW / 0.72f, w / 2 + deckW / 2, h - gap)

    fun railSlot(index: Int, count: Int): Offset {
        val spacing = block * 1.07f
        val total = spacing * (count - 1)
        val x = rail.center.x - total / 2 + index * spacing - block / 2
        return Offset(x, rail.center.y - block / 2 + block * 0.05f)
    }

    fun traySlot(colorIndex: Int): Offset {
        val spacing = (tray.width - block) / 8f
        return Offset(tray.left + colorIndex * spacing, tray.center.y - block / 2)
    }

    /** Insertion index on the rail for a block centre at [x] given [count] blocks without the dragged one. */
    fun insertIndex(x: Float, count: Int): Int {
        if (count == 0) return 0
        val spacing = block * 1.07f
        val total = spacing * count
        val left = rail.center.x - total / 2
        return ((x - left) / spacing).roundToInt().coerceIn(0, count)
    }

    fun nearRail(y: Float) = y > rail.top - block * 0.9f && y < rail.bottom + block * 0.6f

    /** Visible card height inside the window for [revealed] items. */
    fun visibleCard(revealed: Int, inserted: Boolean): Float = when {
        !inserted -> 0f
        revealed == 0 -> sliver
        else -> headerH + revealed * rowH
    }
}

private fun cardInserted(s: GameState) = s.phase !in setOf(Phase.DRAW_CARD, Phase.FLIP_TO_BACK, Phase.INSERT_CARD) && s.questionId != null

private fun beamOnWindow(s: GameState) = !s.windowOpen && s.phase in setOf(
    Phase.REVEAL_FIRST, Phase.PLACE, Phase.DECIDE, Phase.ADVANCE, Phase.FINAL_RESORT, Phase.ROUND_END,
)

private fun pushAllowed(s: GameState) = s.phase in setOf(Phase.REVEAL_FIRST, Phase.DECIDE, Phase.ADVANCE, Phase.ROUND_END)

@Composable
fun Board(
    state: GameState,
    question: Question?,
    canAct: Boolean,
    sound: SoundEngine,
    onAction: (GameAction) -> Boolean,
    onCardOut: () -> Unit,
    onBlockInfo: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val onActionState = rememberUpdatedState(onAction)
    val onCardOutState = rememberUpdatedState(onCardOut)
    val onBlockInfoState = rememberUpdatedState(onBlockInfo)
    BoardImpl(state, question, canAct, sound, { onActionState.value(it) }, { onCardOutState.value() }, { onBlockInfoState.value(it) }, modifier)
}

@Composable
private fun BoardImpl(
    state: GameState,
    question: Question?,
    canAct: Boolean,
    sound: SoundEngine,
    onAction: (GameAction) -> Boolean,
    onCardOut: () -> Unit,
    onBlockInfo: (Int) -> Unit,
    modifier: Modifier,
) {
    val p = LocalPalette.current
    val lang = LocalLang.current
    val reduce = LocalReduceMotion.current
    val scope = rememberCoroutineScope()
    val st by rememberUpdatedState(state)
    val act by rememberUpdatedState(canAct)
    fun me() = st.currentPlayer.id

    BoxWithConstraints(modifier.fillMaxSize()) {
        val density = LocalDensity.current.density
        val wPx = constraints.maxWidth.toFloat()
        val hPx = constraints.maxHeight.toFloat()
        val g = remember(wPx, hPx) { BoardGeometry(wPx, hPx, density) }
        fun Float.toDp(): Dp = (this / density).dp
        val springSpec = if (reduce) spring<Float>(stiffness = Spring.StiffnessHigh) else spring(dampingRatio = 0.72f, stiffness = 380f)

        // ------------------------------------------------------------ holder rotation (flip)
        val rotation = remember { Animatable(if (state.holderFlipped) 180f else 0f) }
        var flipDragging by remember { mutableStateOf(false) }
        LaunchedEffect(state.holderFlipped, flipDragging) {
            if (!flipDragging) rotation.animateTo(if (state.holderFlipped) 180f else 0f, if (reduce) tween(150) else spring(dampingRatio = 0.6f, stiffness = 180f))
        }

        // ------------------------------------------------------------ card push offset
        val inserted = cardInserted(state)
        val cardLift = remember { Animatable(0f) } // extra upward drag in px
        var pushDragging by remember { mutableStateOf(false) }
        val targetVisible = g.visibleCard(state.revealed, inserted)
        val visibleAnim = remember { Animatable(targetVisible) }
        LaunchedEffect(targetVisible) { visibleAnim.animateTo(targetVisible, springSpec) }
        LaunchedEffect(pushDragging, state.revealed, state.phase) { if (!pushDragging) cardLift.animateTo(0f, springSpec) }

        // ------------------------------------------------------------ beam
        val beamTarget = if (beamOnWindow(state)) Offset(g.control.left, g.control.top) else Offset(g.beamRest.left, g.beamRest.top)
        val beamPos = remember { Animatable(beamTarget, Offset.VectorConverter) }
        var beamDragging by remember { mutableStateOf(false) }
        LaunchedEffect(beamTarget, beamDragging) {
            if (!beamDragging) beamPos.animateTo(beamTarget, if (reduce) spring(stiffness = Spring.StiffnessHigh) else spring(dampingRatio = 0.65f, stiffness = 300f))
        }
        val beamOnWin = beamOnWindow(state)
        // beam width interpolates between rest size and window size
        val beamProgress = ((g.beamRest.top - beamPos.value.y) / (g.beamRest.top - g.control.top)).coerceIn(0f, 1f)
        val beamW = g.beamRest.width + (g.control.width - g.beamRest.width) * beamProgress

        // ------------------------------------------------------------ deck / in-hand card
        val handCard = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
        var handDragging by remember { mutableStateOf(false) }
        LaunchedEffect(state.phase, handDragging) { if (!handDragging) handCard.animateTo(Offset.Zero, springSpec.let { spring(dampingRatio = 0.7f, stiffness = 300f) }) }

        // ============================================================ TABLE (rail + tray)
        RailAndTray(g, state, question)

        // ============================================================ HOLDER
        Box(
            Modifier
                .offset { IntOffset(g.holder.left.roundToInt(), g.holder.top.roundToInt()) }
                .size(g.holder.width.toDp(), g.holder.height.toDp())
                .testTag("holder")
                .graphicsLayer {
                    rotationY = rotation.value
                    cameraDistance = 14f * density
                }
                .pointerInput(Unit) {
                    var startRot = 0f
                    var accum = 0f
                    var mode = 0 // 1 = flip, 2 = push
                    detectDragGestures(
                        onDragStart = {
                            val s = st
                            mode = when {
                                !act -> 0
                                s.phase == Phase.FLIP_TO_BACK || s.phase == Phase.FLIP_TO_FRONT -> 1
                                pushAllowed(s) -> 2
                                else -> 0
                            }
                            if (mode == 1) { flipDragging = true; startRot = rotation.value; accum = 0f; sound.play(Sfx.TICK) }
                            if (mode == 2) { pushDragging = true }
                        },
                        onDragEnd = {
                            val s = st
                            if (mode == 1) {
                                val delta = abs(rotation.value - startRot)
                                if (delta > 70f && onAction(GameAction.FlipHolder(me()))) { sound.play(Sfx.FLIP); sound.haptic() }
                                flipDragging = false
                            }
                            if (mode == 2) {
                                val step = if (s.phase == Phase.REVEAL_FIRST) g.headerH + 2 * g.rowH - g.sliver else g.rowH
                                if (cardLift.value > step * 0.45f) {
                                    if (s.phase == Phase.ROUND_END) { sound.play(Sfx.WHOOSH); onCardOut() }
                                    else if (onAction(GameAction.AdvanceCard(me()))) { sound.play(Sfx.SLIDE); sound.haptic() }
                                }
                                pushDragging = false
                            }
                            mode = 0
                        },
                        onDragCancel = { flipDragging = false; pushDragging = false; mode = 0 },
                        onDrag = { change, d ->
                            change.consume()
                            if (mode == 1) {
                                accum += abs(d.x)
                                val target = if (st.phase == Phase.FLIP_TO_BACK) 180f else 0f
                                val dir = if (target > startRot) 1f else -1f
                                val nv = startRot + dir * minOf(accum / size.width * 220f, 180f)
                                scope.launch { rotation.snapTo(nv) }
                            }
                            if (mode == 2) scope.launch {
                                val max = if (st.phase == Phase.REVEAL_FIRST) g.headerH + 2 * g.rowH else g.rowH * 1.3f
                                cardLift.snapTo((cardLift.value - d.y).coerceIn(0f, max))
                            }
                        },
                    )
                },
        ) {
            val showBack = (rotation.value % 360f).let { it > 90f && it < 270f }
            if (showBack) {
                HolderBack(g, Modifier.graphicsLayer { rotationY = 180f })
            } else {
                HolderFront(g, state, question, visibleAnim.value + cardLift.value, inserted, lang)
            }
        }

        // ============================================================ BEAM
        val beamDraggable = act && (beamOnWin && state.phase in setOf(Phase.DECIDE, Phase.FINAL_RESORT) ||
            !beamOnWin && state.phase in setOf(Phase.CLOSE_WINDOW, Phase.CLOSE_AFTER_WRONG_DOUBT, Phase.CORRECT_BLOCKS))
        val beamHint = beamDraggable
        Beam(
            modifier = Modifier
                .zIndex(5f)
                .offset { IntOffset((beamPos.value.x + (g.control.width - beamW) * 0f).roundToInt(), beamPos.value.y.roundToInt()) }
                .size(beamW.toDp(), g.ctrlH.toDp())
                .testTag("beam")
                .pointerInput(beamDraggable) {
                    if (!beamDraggable) return@pointerInput
                    detectDragGestures(
                        onDragStart = { beamDragging = true; sound.play(Sfx.CLACK); sound.haptic() },
                        onDragEnd = {
                            val s = st
                            val pos = beamPos.value
                            if (beamOnWindow(s)) {
                                val dist = hypot(pos.x - g.control.left, pos.y - g.control.top)
                                if (dist > g.ctrlH * 1.2f) {
                                    val a = if (s.phase == Phase.FINAL_RESORT) GameAction.RevealFinal(me()) else GameAction.Doubt(me())
                                    if (onAction(a)) { sound.play(Sfx.DRUMROLL); sound.haptic(true) }
                                }
                            } else {
                                val center = Offset(pos.x + beamW / 2, pos.y + g.ctrlH / 2)
                                val zone = g.control.inflate(g.ctrlH * 1.1f)
                                if (zone.contains(center)) {
                                    if (onAction(GameAction.CloseWindow(me()))) { sound.play(Sfx.SNAP); sound.haptic() }
                                    else sound.play(Sfx.FAIL)
                                }
                            }
                            beamDragging = false
                        },
                        onDragCancel = { beamDragging = false },
                        onDrag = { change, d -> change.consume(); scope.launch { beamPos.snapTo(beamPos.value + d) } },
                    )
                },
            highlight = beamHint,
        )

        // ============================================================ BLOCKS
        BlockLayer(g, state, act, sound, onAction, onBlockInfo)

        // ============================================================ DECK and CARD IN HAND
        if (state.phase == Phase.DRAW_CARD || state.phase == Phase.FLIP_TO_BACK || state.phase == Phase.INSERT_CARD) {
            val deckDraggable = act && state.phase == Phase.DRAW_CARD
            val handDraggable = act && state.phase == Phase.INSERT_CARD
            Box(
                Modifier.zIndex(25f)
                    .offset { IntOffset(g.deck.left.roundToInt(), g.deck.top.roundToInt()) }
                    .size(g.deck.width.toDp(), g.deck.height.toDp()),
            ) {
                // remaining stack
                val remaining = (state.deck.size - state.round - if (state.phase == Phase.DRAW_CARD) 0 else 1).coerceAtLeast(0)
                if (state.phase == Phase.DRAW_CARD || remaining > 0) DeckStack(remaining.coerceAtMost(6), Modifier.fillMaxSize())
            }
            if (state.phase == Phase.DRAW_CARD || state.phase == Phase.FLIP_TO_BACK || state.phase == Phase.INSERT_CARD) {
                val inHand = state.phase != Phase.DRAW_CARD
                val baseY = if (inHand) g.deck.top - g.deck.height * 0.18f else g.deck.top
                Box(
                    Modifier.zIndex(26f)
                        .offset { IntOffset((g.deck.left + handCard.value.x).roundToInt(), (baseY + handCard.value.y).roundToInt()) }
                        .size(g.deck.width.toDp(), g.deck.height.toDp())
                        .testTag("handcard")
                        .graphicsLayer {
                            val lift = (-handCard.value.y / g.deck.height).coerceIn(0f, 1f)
                            scaleX = 1f + lift * 0.06f; scaleY = 1f + lift * 0.06f
                            rotationZ = if (inHand) -4f + handCard.value.x / 40f else handCard.value.x / 40f
                            shadowElevation = 8f + lift * 30f
                        }
                        .pointerInput(deckDraggable, handDraggable) {
                            if (!deckDraggable && !handDraggable) return@pointerInput
                            detectDragGestures(
                                onDragStart = { handDragging = true; sound.play(Sfx.SLIDE) },
                                onDragEnd = {
                                    val dy = handCard.value.y
                                    if (deckDraggable && dy < -g.deck.height * 0.35f) {
                                        if (onAction(GameAction.DrawCard(me()))) { sound.play(Sfx.WHOOSH); sound.haptic() }
                                    } else if (handDraggable && baseY + dy < g.holder.bottom - g.deck.height * 0.1f) {
                                        if (onAction(GameAction.InsertCard(me()))) { sound.play(Sfx.SLIDE); sound.haptic() }
                                    }
                                    handDragging = false
                                },
                                onDragCancel = { handDragging = false },
                                onDrag = { change, d -> change.consume(); scope.launch { handCard.snapTo(handCard.value + d) } },
                            )
                        },
                ) {
                    CardBack(Modifier.fillMaxSize(), glow = deckDraggable || handDraggable)
                }
            }
        }
    }
}

// ================================================================= table parts

@Composable
private fun RailAndTray(g: BoardGeometry, state: GameState, q: Question?) {
    val p = LocalPalette.current
    val lang = LocalLang.current
    val density = LocalDensity.current.density
    fun Float.toDp(): Dp = (this / density).dp
    // Rail with arrow
    Box(
        Modifier
            .offset { IntOffset(g.rail.left.roundToInt(), g.rail.top.roundToInt()) }
            .size(g.rail.width.toDp(), g.rail.height.toDp())
            .testTag("rail"),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val r = CornerRadius(size.height * 0.3f)
            drawRoundRect(Color.Black.copy(alpha = 0.25f), Offset(0f, 6f), size, r)
            drawRoundRect(Brush.verticalGradient(listOf(lerp(p.holder, Color.Black, 0.25f), lerp(p.holder, Color.Black, 0.45f))), size = size, cornerRadius = r)
            drawRoundRect(Color(0xFFFFE14D), style = Stroke(width = size.height * 0.06f), topLeft = Offset(size.height * 0.08f, size.height * 0.08f),
                size = Size(size.width - size.height * 0.16f, size.height * 0.84f), cornerRadius = r)
            // arrow
            val y = size.height * 0.5f
            val path = Path().apply {
                moveTo(size.width * 0.04f, y - size.height * 0.08f)
                lineTo(size.width * 0.9f, y - size.height * 0.08f)
                lineTo(size.width * 0.9f, y - size.height * 0.22f)
                lineTo(size.width * 0.97f, y)
                lineTo(size.width * 0.9f, y + size.height * 0.22f)
                lineTo(size.width * 0.9f, y + size.height * 0.08f)
                lineTo(size.width * 0.04f, y + size.height * 0.08f)
                close()
            }
            drawPath(path, Color.White.copy(alpha = 0.16f))
        }
        if (q != null) {
            Row(Modifier.fillMaxWidth().padding(start = 22.dp, end = 22.dp, top = 5.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(q.from.get(lang), style = Type.smallBold.copy(fontSize = 11.sp), color = Color(0xFFFFE14D))
                Text(q.to.get(lang) + " ➜", style = Type.smallBold.copy(fontSize = 11.sp), color = Color(0xFFFFE14D))
            }
        }
    }
    // tray (table area)
    Box(
        Modifier
            .offset { IntOffset(g.tray.left.roundToInt(), g.tray.top.roundToInt()) }
            .size(g.tray.width.toDp(), g.tray.height.toDp())
            .clip(RoundedCornerShape(16.dp))
            .background(p.table.copy(alpha = 0.55f)),
    )
}

@Composable
private fun HolderFront(g: BoardGeometry, state: GameState, q: Question?, visible: Float, inserted: Boolean, lang: de.schaetzit.core.Lang) {
    val p = LocalPalette.current
    val density = LocalDensity.current.density
    fun Float.toDp(): Dp = (this / density).dp
    Box(Modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) {
            val r = CornerRadius(size.width * 0.06f)
            drawRoundRect(Color.Black.copy(alpha = 0.35f), Offset(0f, 10f), size, r)
            drawRoundRect(Brush.linearGradient(listOf(p.holderHi, p.holder, lerp(p.holder, Color.Black, 0.3f)), Offset.Zero, Offset(size.width, size.height)), size = size, cornerRadius = r)
            drawRoundRect(Color.White.copy(alpha = 0.18f), topLeft = Offset(size.width * 0.03f, size.height * 0.01f), size = Size(size.width * 0.94f, size.height * 0.05f), cornerRadius = CornerRadius(20f))
            // window cut-outs
            val cw = g.cardWindow.translate(-g.holder.left, -g.holder.top)
            drawRoundRect(Color(0xFF0B0820), cw.topLeft, cw.size, CornerRadius(18f))
            val ctl = g.control.translate(-g.holder.left, -g.holder.top)
            drawRoundRect(Color(0xFF0B0820), ctl.topLeft, ctl.size, CornerRadius(14f))
            drawRoundRect(Color(0xFFFFE14D), ctl.topLeft - Offset(4f, 4f), Size(ctl.width + 8f, ctl.height + 8f), CornerRadius(16f), style = Stroke(4f))
        }
        // card inside the window (clipped)
        val cwX = g.cardWindow.left - g.holder.left
        val cwY = g.cardWindow.top - g.holder.top
        Box(
            Modifier
                .offset { IntOffset(cwX.roundToInt(), cwY.roundToInt()) }
                .size(g.cardWindow.width.toDp(), g.cardWindow.height.toDp())
                .clip(RoundedCornerShape(18.dp)),
        ) {
            if (inserted && q != null) {
                val offsetY = g.cardWindow.height - visible
                QuestionCard(
                    q, state, g,
                    Modifier
                        .offset { IntOffset(0, offsetY.roundToInt()) }
                        .size(g.cardWindow.width.toDp(), g.cardWindow.height.toDp()),
                    lang,
                )
            }
        }
        // control window content
        val ctX = g.control.left - g.holder.left
        val ctY = g.control.top - g.holder.top
        Row(
            Modifier
                .offset { IntOffset(ctX.roundToInt(), ctY.roundToInt()) }
                .size(g.control.width.toDp(), g.control.height.toDp())
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (q != null && state.windowOpen && state.revealed >= 2) {
                val order = q.correctOrder((0 until state.revealed).toList())
                order.forEach { item ->
                    SymbolBadge(BlockColor.entries[state.itemColors[item]], (g.ctrlH * 0.62f).toDp())
                }
            } else if (state.windowOpen) {
                Text(if (lang == de.schaetzit.core.Lang.DE) "Kontrollfenster" else "Control window", style = Type.small, color = Color.White.copy(alpha = 0.5f))
            }
        }
    }
}

@Composable
private fun HolderBack(g: BoardGeometry, modifier: Modifier) {
    val p = LocalPalette.current
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val r = CornerRadius(size.width * 0.06f)
            drawRoundRect(Color.Black.copy(alpha = 0.35f), Offset(0f, 10f), size, r)
            drawRoundRect(Brush.linearGradient(listOf(lerp(p.holder, Color.Black, 0.25f), lerp(p.holder, Color.Black, 0.5f))), size = size, cornerRadius = r)
            // yellow field with arrow pointing down
            val fw = size.width * 0.5f
            val fh = size.height * 0.5f
            val left = (size.width - fw) / 2
            val top = size.height * 0.15f
            drawRoundRect(Color(0xFFFFE14D), Offset(left, top), Size(fw, fh), CornerRadius(24f))
            val cx = size.width / 2
            val path = Path().apply {
                moveTo(cx - fw * 0.12f, top + fh * 0.15f); lineTo(cx + fw * 0.12f, top + fh * 0.15f)
                lineTo(cx + fw * 0.12f, top + fh * 0.6f); lineTo(cx + fw * 0.28f, top + fh * 0.6f)
                lineTo(cx, top + fh * 0.88f); lineTo(cx - fw * 0.28f, top + fh * 0.6f)
                lineTo(cx - fw * 0.12f, top + fh * 0.6f); close()
            }
            drawPath(path, lerp(p.holder, Color.Black, 0.3f))
            // card slot at the bottom
            drawRoundRect(Color(0xFF05040F), Offset(size.width * 0.12f, size.height - size.height * 0.06f), Size(size.width * 0.76f, size.height * 0.025f), CornerRadius(10f))
        }
        Text(
            tr("Karte von unten einschieben", "Slide the card in from below"),
            style = Type.bodyBold, color = Color.White, textAlign = TextAlign.Center,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 36.dp, start = 16.dp, end = 16.dp),
        )
    }
}

@Composable
fun QuestionCard(q: Question, state: GameState, g: BoardGeometry, modifier: Modifier, lang: de.schaetzit.core.Lang) {
    val p = LocalPalette.current
    val density = LocalDensity.current.density
    fun Float.toDp(): Dp = (this / density).dp
    val headerFont = ((g.headerH / density) / 6.2f).coerceIn(12f, 19f)
    val rowFont = ((g.rowH / density) * 0.5f).coerceIn(10.5f, 16f)
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.verticalGradient(listOf(p.card, lerp(p.card, Color(0xFFE9E0FF), 0.6f)))),
    ) {
        Column(Modifier.height(g.headerH.toDp()).fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(Format.categoryEmoji(q.category) + " " + Format.category(q.category, lang), style = Type.smallBold, color = Color(0xFF7B2FF7))
                Spacer(Modifier.weight(1f))
                Text("★".repeat(q.difficulty), style = Type.smallBold, color = Color(0xFFFFB800))
            }
            Text(
                q.question.get(lang),
                style = Type.bodyBold.copy(fontSize = headerFont.sp, lineHeight = (headerFont * 1.15f).sp),
                color = p.cardInk, maxLines = 3, overflow = TextOverflow.Ellipsis,
            )
            Row(
                Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFF7B2FF7)).padding(horizontal = 8.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(q.from.get(lang) + "  ⟷  " + q.to.get(lang), style = Type.smallBold, color = Color.White)
            }
        }
        for (i in 0 until Question.CARD_SIZE) {
            Row(
                Modifier.height(g.rowH.toDp()).fillMaxWidth().padding(horizontal = 8.dp)
                    .background(if (i % 2 == 0) Color(0x10000000) else Color.Transparent),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (state.itemColors.size == 9) SymbolBadge(BlockColor.entries[state.itemColors[i]], (g.rowH * 0.78f).toDp())
                Spacer(Modifier.width(8.dp))
                Text(q.items[i].name.get(lang), style = Type.bodyBold.copy(fontSize = rowFont.sp), color = p.cardInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun Beam(modifier: Modifier, highlight: Boolean) {
    val p = LocalPalette.current
    Box(modifier) {
        Canvas(Modifier.fillMaxSize()) {
            val r = CornerRadius(size.height * 0.25f)
            if (highlight) drawRoundRect(Color.White.copy(alpha = 0.55f), Offset(-6f, -6f), Size(size.width + 12f, size.height + 12f), CornerRadius(size.height * 0.35f))
            drawRoundRect(Color.Black.copy(alpha = 0.3f), Offset(4f, 8f), size, r)
            drawRoundRect(Brush.verticalGradient(listOf(lerp(p.wood, Color.White, 0.2f), p.wood, p.woodDark)), size = size, cornerRadius = r)
            // wood grain
            for (k in 1..4) {
                val y = size.height * k / 5f
                drawLine(p.woodDark.copy(alpha = 0.35f), Offset(size.width * 0.05f, y), Offset(size.width * (0.55f + 0.1f * (k % 2)), y + (k % 2) * 3f), 2f)
            }
            drawRoundRect(Color.White.copy(alpha = 0.3f), Offset(size.width * 0.04f, size.height * 0.1f), Size(size.width * 0.92f, size.height * 0.18f), r)
        }
    }
}

@Composable
private fun DeckStack(count: Int, modifier: Modifier) {
    Box(modifier) {
        for (i in 0 until count) {
            CardBack(Modifier.fillMaxSize().offset(x = (i * 2).dp, y = (i * -3).dp).graphicsLayer { rotationZ = (i % 3 - 1) * 1.5f }, glow = false)
        }
    }
}

@Composable
fun CardBack(modifier: Modifier, glow: Boolean) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier
            .shadow(10.dp, shape)
            .clip(shape)
            .background(Brush.linearGradient(listOf(Color(0xFF7B2FF7), Color(0xFFFF4FA3), Color(0xFFFFC93C))))
            .border(if (glow) 4.dp else 2.dp, Color.White.copy(alpha = if (glow) 0.95f else 0.6f), shape),
        contentAlignment = Alignment.Center,
    ) {
        Text("Schätz\nit!", style = Type.title.copy(fontSize = 26.sp, lineHeight = 26.sp), color = Color.White, textAlign = TextAlign.Center)
    }
}

// ================================================================= blocks

@Composable
private fun BlockLayer(
    g: BoardGeometry,
    state: GameState,
    canAct: Boolean,
    sound: SoundEngine,
    onAction: (GameAction) -> Boolean,
    onBlockInfo: (Int) -> Unit,
) {
    val density = LocalDensity.current.density
    val reduce = LocalReduceMotion.current
    fun Float.toDp(): Dp = (this / density).dp
    val scope = rememberCoroutineScope()
    var dragItem by remember { mutableStateOf<Int?>(null) }
    var dragCenter by remember { mutableStateOf(Offset.Zero) }
    val st by rememberUpdatedState(state)
    val act by rememberUpdatedState(canAct)
    val hasCard = state.itemColors.size == 9

    // arrangement shown on the rail (with a gap while dragging)
    val dragged = dragItem
    val baseArr = if (dragged != null) state.arrangement - dragged else state.arrangement
    val hoverIndex = if (dragged != null && g.nearRail(dragCenter.y)) g.insertIndex(dragCenter.x, baseArr.size) else null
    val count = baseArr.size + if (hoverIndex != null) 1 else 0

    fun movable(item: Int): Boolean {
        val s = st
        if (!act) return false
        return when (s.phase) {
            Phase.PLACE -> item in s.pendingItems || item in s.placedThisTurn
            Phase.CORRECT_BLOCKS, Phase.FINAL_RESORT -> item in s.arrangement
            else -> false
        }
    }

    for (colorIndex in 0 until 9) {
        val item = if (hasCard) state.itemColors.indexOf(colorIndex) else -1
        val onRail = item >= 0 && item in baseArr
        val target = when {
            onRail -> {
                val idx = baseArr.indexOf(item)
                val shifted = if (hoverIndex != null && idx >= hoverIndex) idx + 1 else idx
                g.railSlot(shifted, count)
            }
            else -> g.traySlot(colorIndex)
        }
        val pos = remember { Animatable(target, Offset.VectorConverter) }
        val isDragged = dragged != null && dragged == item
        LaunchedEffect(target, isDragged) {
            if (!isDragged) pos.animateTo(target, if (reduce) spring(stiffness = Spring.StiffnessHigh) else spring(dampingRatio = 0.62f, stiffness = 320f))
        }
        val canMove = item >= 0 && movable(item)
        val pending = item >= 0 && item in state.pendingItems && canAct
        BlockView(
            BlockColor.entries[colorIndex], g.block.toDp(),
            Modifier
                .zIndex(if (isDragged) 20f else if (onRail) 9f else 8f)
                .offset { IntOffset(pos.value.x.roundToInt(), pos.value.y.roundToInt()) }
                .testTag("block_$item")
                .graphicsLayer {
                    val s = if (isDragged) 1.18f else 1f
                    scaleX = s; scaleY = s
                    alpha = if (!hasCard || item < st.revealed || onRail) 1f else 0.35f
                }
                .pointerInput(item) {
                    detectTapGestures(onTap = { if (item >= 0 && item < st.revealed) onBlockInfo(item) })
                }
                .pointerInput(item, canMove) {
                    if (!canMove) return@pointerInput
                    detectDragGestures(
                        onDragStart = {
                            dragItem = item
                            dragCenter = pos.value + Offset(g.block / 2, g.block / 2)
                            sound.play(Sfx.CLACK); sound.haptic()
                        },
                        onDragEnd = {
                            val s = st
                            val without = s.arrangement - item
                            if (g.nearRail(dragCenter.y)) {
                                val idx = g.insertIndex(dragCenter.x, without.size)
                                if (onAction(GameAction.PlaceBlock(s.currentPlayer.id, item, idx))) { sound.play(Sfx.SNAP); sound.haptic() }
                            }
                            dragItem = null
                        },
                        onDragCancel = { dragItem = null },
                        onDrag = { change, d ->
                            change.consume()
                            dragCenter += d
                            scope.launch { pos.snapTo(pos.value + d) }
                        },
                    )
                },
            lifted = isDragged,
            glow = pending && !isDragged,
        )
    }
}
