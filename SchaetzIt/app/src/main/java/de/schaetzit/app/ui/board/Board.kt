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
import androidx.compose.foundation.systemGestureExclusion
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
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import de.schaetzit.app.audio.Haptic
import de.schaetzit.app.audio.Sfx
import de.schaetzit.app.audio.SoundEngine
import de.schaetzit.app.ui.components.BlockView
import de.schaetzit.app.ui.components.SymbolBadge
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.Immutable
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawscope.DrawScope
import de.schaetzit.app.data.DesignStyle
import de.schaetzit.app.data.PlaySettings
import de.schaetzit.app.ui.theme.LocalAnim
import de.schaetzit.app.ui.theme.LocalLook
import de.schaetzit.app.ui.theme.LocalLang
import de.schaetzit.app.ui.theme.LocalLargeTargets
import de.schaetzit.app.ui.theme.LocalPalette
import de.schaetzit.app.ui.theme.LocalReduceMotion
import de.schaetzit.app.ui.theme.Type
import de.schaetzit.app.ui.theme.tr
import de.schaetzit.core.model.BlockColor
import de.schaetzit.core.model.GameAction
import de.schaetzit.core.model.GameState
import de.schaetzit.core.model.Lang
import de.schaetzit.core.model.Phase
import de.schaetzit.core.model.Question
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * Pixel geometry of the table, derived from the available size. Portrait: holder on top,
 * arrow field, tray, beam/stack below. Landscape: holder left, everything else on the right.
 */
class BoardGeometry(val w: Float, val h: Float, private val density: Float, large: Boolean) {
    private fun dp(v: Float) = v * density
    val landscape = w > h * 1.15f
    val pad = dp(5f)
    val gap = dp(6f)
    private val rightLeft = if (landscape) w * 0.52f else pad
    private val rightW = if (landscape) w - rightLeft - pad else w - 2 * pad
    val block = minOf(rightW / 9.7f, dp(if (large) 68f else 62f), h * 0.092f)
    val railH = block * 1.62f
    val trayH = block * 1.28f
    val ctrlH = maxOf(block * 0.95f, dp(34f))
    val bottomH = ctrlH + gap * 2
    val holder: Rect = if (landscape) Rect(pad, pad, w * 0.5f - pad, h - pad)
                       else Rect(pad, 0f, w - pad, h - railH - trayH - bottomH - gap * 2)
    private val inset = dp(8f)
    val cardWindow = Rect(holder.left + inset, holder.top + inset, holder.right - inset, holder.bottom - ctrlH - inset * 2)
    val control = Rect(holder.left + inset * 2.2f, holder.bottom - inset - ctrlH, holder.right - inset * 2.2f, holder.bottom - inset)
    val rail: Rect = if (landscape) Rect(rightLeft, h * 0.18f, rightLeft + rightW, h * 0.18f + railH)
                     else Rect(pad, holder.bottom + gap, w - pad, holder.bottom + gap + railH)
    val tray = Rect(rail.left, rail.bottom + gap * 0.5f, rail.right, rail.bottom + gap * 0.5f + trayH)
    private val beamW = control.width * (if (landscape) 0.75f else 0.84f)
    val beamRest: Rect = if (landscape) Rect(rail.center.x - beamW / 2, h - bottomH, rail.center.x + beamW / 2, h - bottomH + ctrlH)
                         else Rect(w / 2 - beamW / 2, h - bottomH + gap, w / 2 + beamW / 2, h - bottomH + gap + ctrlH)
    val rowH = (cardWindow.height * 0.67f / 9f).coerceIn(dp(17f), dp(42f))
    val headerH = cardWindow.height - rowH * 9
    val sliver = dp(12f)
    private val deckAreaTop = if (landscape) tray.bottom + gap else rail.top
    private val deckH = (h - deckAreaTop - gap * 2).coerceAtLeast(dp(80f))
    val deckW = minOf(rightW * 0.42f, deckH * 0.72f)
    val deck = Rect(rail.center.x - deckW / 2, h - gap - deckW / 0.72f, rail.center.x + deckW / 2, h - gap)

    fun railSlot(index: Int, count: Int): Offset {
        val spacing = block * 1.07f
        val total = spacing * (count - 1)
        return Offset(rail.center.x - total / 2 + index * spacing - block / 2, rail.center.y - block / 2 + block * 0.05f)
    }

    fun traySlot(colorIndex: Int): Offset {
        val spacing = (tray.width - block) / 8f
        return Offset(tray.left + colorIndex * spacing, tray.center.y - block / 2)
    }

    fun insertIndex(x: Float, count: Int): Int {
        if (count == 0) return 0
        val spacing = block * 1.07f
        val left = rail.center.x - spacing * count / 2
        return ((x - left) / spacing).roundToInt().coerceIn(0, count)
    }

    fun nearRail(y: Float) = y > rail.top - block * GestureConfig.RAIL_CATCH_ABOVE && y < rail.bottom + block * GestureConfig.RAIL_CATCH_BELOW

    fun visibleCard(revealed: Int, inserted: Boolean): Float = when {
        !inserted -> 0f
        revealed == 0 -> sliver
        else -> headerH + revealed * rowH
    }
}

/** Materials of the board for the current design world. */
@Immutable
data class BoardSkin(
    val style: DesignStyle,
    /** Outline of control window / arrow field and the arrow-field labels. */
    val rim: Color,
    val window: Color,
    val railTop: Color,
    val railBottom: Color,
    val holderBrush: List<Color>,
    val cardTop: Color,
    val cardBottom: Color,
    val cardBack: List<Color>,
    val categoryInk: Color,
    val starInk: Color,
    val bandBg: Color,
    val bandInk: Color,
    val shadow: Float,
    val corners: Float,
    val glass: Float,
)

@Composable
fun rememberBoardSkin(): BoardSkin {
    val p = LocalPalette.current
    val look = LocalLook.current
    return remember(p, look) {
        when (look.style) {
            DesignStyle.PARTY -> BoardSkin(look.style, Color(0xFFFFC93C), Color(0xFF071A21), lerp(p.holder, Color.Black, 0.1f), lerp(p.holder, Color.Black, 0.35f),
                listOf(p.holderHi, p.holder, lerp(p.holder, Color.Black, 0.3f)), p.card, lerp(p.card, Color(0xFFF5E9D2), 0.6f),
                listOf(Color(0xFF0F3D4C), Color(0xFF2EC4B6), Color(0xFFFFC93C)), Color(0xFF8E6CFF), Color(0xFFE0A800), Color(0xFF0F3D4C), Color(0xFFFFC93C),
                look.shadow, look.corners, look.glass)
            DesignStyle.GLASS -> BoardSkin(look.style, Color.White.copy(alpha = 0.55f), Color(0xF2050608), Color(0xFF15161B).copy(alpha = 0.9f), Color(0xFF050507).copy(alpha = 0.9f),
                listOf(Color(0xFF3A3C45), Color(0xFF17181D), Color(0xFF0A0A0D)), Color(0xFFFBFBFD), Color(0xFFEDEEF2),
                listOf(Color(0xFF1C1D24), lerp(p.accent, Color.Black, 0.35f), Color(0xFF2A2B33)), p.accent, Color(0xFF8E8E98), Color(0xFF1C1C1E), Color.White,
                look.shadow, look.corners, look.glass)
            DesignStyle.MINIMAL -> BoardSkin(look.style, Color.White.copy(alpha = 0.9f), Color(0xFF000000), Color(0xFF0C0C0C), Color(0xFF000000),
                listOf(Color(0xFF151515), Color(0xFF0B0B0B), Color(0xFF050505)), Color.White, Color.White,
                listOf(Color(0xFF0A0A0A), Color(0xFF0A0A0A), Color(0xFF1A1A1A)), Color(0xFFD7261F), Color(0xFF0A0A0A), Color(0xFF0A0A0A), Color.White,
                look.shadow, look.corners, look.glass)
        }
    }
}

private fun cardInserted(s: GameState) = s.phase !in setOf(Phase.DRAW_CARD, Phase.FLIP_TO_BACK, Phase.INSERT_CARD) && s.questionId != null

private fun beamOnWindow(s: GameState) = !s.windowOpen && s.phase in setOf(Phase.REVEAL_FIRST, Phase.PLACE, Phase.DECIDE, Phase.ADVANCE, Phase.FINAL_RESORT, Phase.ROUND_END)

private fun pushAllowed(s: GameState) = s.phase in setOf(Phase.REVEAL_FIRST, Phase.DECIDE, Phase.ADVANCE, Phase.ROUND_END)

/** Velocity tracking for one drag (one pointer – further fingers are ignored by detectDragGestures). */
private class DragVelocity {
    private val tracker = VelocityTracker()
    fun reset() = tracker.resetTracking()
    fun add(change: PointerInputChange) = tracker.addPosition(change.uptimeMillis, change.position)
    /** Velocity in dp/s. */
    fun get(density: Float): Offset = tracker.calculateVelocity().let { Offset(it.x / density, it.y / density) }
}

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
    play: PlaySettings = PlaySettings(),
    /** Blocks jump instead of gliding (automatic sorting without animation). */
    instantMoves: Boolean = false,
) {
    val a = rememberUpdatedState(onAction)
    val c = rememberUpdatedState(onCardOut)
    val bi = rememberUpdatedState(onBlockInfo)
    BoardImpl(state, question, canAct, sound, { a.value(it) }, { c.value() }, { bi.value(it) }, modifier, play, instantMoves)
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
    play: PlaySettings,
    instantMoves: Boolean,
) {
    val lang = LocalLang.current
    val reduce = LocalReduceMotion.current
    val anim = LocalAnim.current
    val skin = rememberBoardSkin()
    val large = LocalLargeTargets.current
    val scope = rememberCoroutineScope()
    val st by rememberUpdatedState(state)
    val act by rememberUpdatedState(canAct)
    fun me() = st.currentPlayer.id

    BoxWithConstraints(modifier.fillMaxSize().systemGestureExclusion()) {
        val density = LocalDensity.current.density
        val wPx = constraints.maxWidth.toFloat()
        val hPx = constraints.maxHeight.toFloat()
        val g = remember(wPx, hPx, large) { BoardGeometry(wPx, hPx, density, large) }
        fun Float.toDp(): Dp = (this / density).dp
        val snap = if (reduce) spring<Float>(stiffness = Spring.StiffnessHigh) else spring(GestureConfig.SPRING_DAMPING, GestureConfig.SPRING_STIFFNESS)

        // ------------------------------------------------------------ holder rotation (flip)
        val rotation = remember { Animatable(if (state.holderFlipped) 180f else 0f) }
        var flipDragging by remember { mutableStateOf(false) }
        LaunchedEffect(state.holderFlipped, flipDragging) {
            if (!flipDragging) rotation.animateTo(if (state.holderFlipped) 180f else 0f,
                if (!anim.board) tween(anim.ms(150)) else spring(if (anim.rich) 0.55f else 0.62f, 170f * anim.s.speed))
        }

        // ------------------------------------------------------------ card push offset
        val inserted = cardInserted(state)
        val cardLift = remember { Animatable(0f) }
        var pushDragging by remember { mutableStateOf(false) }
        val targetVisible = g.visibleCard(state.revealed, inserted)
        val visibleAnim = remember { Animatable(targetVisible) }
        LaunchedEffect(targetVisible) {
            visibleAnim.animateTo(targetVisible, if (anim.cards && anim.rich) spring(0.5f, 260f * anim.s.speed) else if (anim.cards) snap else tween(anim.ms(120)))
        }
        // light sweep over a newly revealed item
        val revealFlash = remember { Animatable(0f) }
        LaunchedEffect(state.revealed) {
            if (anim.cards && state.revealed > 0) { revealFlash.snapTo(0.001f); revealFlash.animateTo(1f, tween(anim.ms(if (anim.rich) 900 else 650))); revealFlash.snapTo(0f) }
        }
        LaunchedEffect(pushDragging, state.revealed, state.phase) { if (!pushDragging) cardLift.animateTo(0f, snap) }

        // ------------------------------------------------------------ beam
        val beamTarget = if (beamOnWindow(state)) Offset(g.control.left, g.control.top) else Offset(g.beamRest.left, g.beamRest.top)
        val beamPos = remember { Animatable(beamTarget, Offset.VectorConverter) }
        var beamDragging by remember { mutableStateOf(false) }
        LaunchedEffect(beamTarget, beamDragging) {
            if (!beamDragging) beamPos.animateTo(beamTarget, if (reduce) spring(stiffness = Spring.StiffnessHigh) else spring(0.6f, GestureConfig.SPRING_STIFFNESS))
        }
        val beamOnWin = beamOnWindow(state)
        val catchPx = GestureConfig.BEAM_CATCH_DP * density
        val doubtPx = GestureConfig.BEAM_DOUBT_DISTANCE_DP * density
        val restDist = hypot(g.beamRest.left - g.control.left, g.beamRest.top - g.control.top).coerceAtLeast(1f)
        val curDist = hypot(beamPos.value.x - g.control.left, beamPos.value.y - g.control.top)
        val beamProgress = (1f - curDist / restDist).coerceIn(0f, 1f)
        val beamW = g.beamRest.width + (g.control.width - g.beamRest.width) * beamProgress
        val beamCenter = Offset(beamPos.value.x + beamW / 2, beamPos.value.y + g.ctrlH / 2)
        val beamInZone = g.control.inflate(catchPx).contains(beamCenter)
        val beamDoubtArmed = beamOnWin && curDist > doubtPx

        // ------------------------------------------------------------ hand card
        val handCard = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
        val handTilt = remember { Animatable(0f) }
        var handDragging by remember { mutableStateOf(false) }
        LaunchedEffect(state.phase, handDragging) {
            if (!handDragging) { handCard.animateTo(Offset.Zero, spring(GestureConfig.SPRING_DAMPING, 300f)); handTilt.animateTo(0f) }
        }

        // ============================================================ TABLE (rail + tray)
        var blockDragging by remember { mutableStateOf(false) }
        val guideCount = if (play.guideLines && state.itemColors.size == 9 && state.phase in setOf(Phase.PLACE, Phase.CORRECT_BLOCKS, Phase.FINAL_RESORT))
            state.arrangement.size + if (state.phase == Phase.PLACE) state.pendingItems.size.coerceAtMost(1) else 0 else 0
        RailAndTray(g, question, highlight = blockDragging, lang = lang, skin = skin, guideCount = guideCount)

        // ============================================================ HOLDER
        val holderDesc = tr("Kartenhalter", "Card holder")
        Box(
            Modifier
                .offset { IntOffset(g.holder.left.roundToInt(), g.holder.top.roundToInt()) }
                .size(g.holder.width.toDp(), g.holder.height.toDp())
                .testTag("holder")
                .semantics { contentDescription = holderDesc }
                .graphicsLayer {
                    rotationY = rotation.value; cameraDistance = 14f * density
                    // the holder moves back a little while it turns (depth)
                    if (anim.board) { val d = (1f - 0.07f * kotlin.math.sin(Math.toRadians(rotation.value.toDouble())).toFloat().let { abs(it) }); scaleX = d; scaleY = d }
                }
                .pointerInput(Unit) {
                    var startRot = 0f
                    var accum = 0f
                    var mode = 0 // 1 = flip, 2 = push
                    val vel = DragVelocity()
                    detectDragGestures(
                        onDragStart = {
                            val s = st
                            vel.reset()
                            mode = when {
                                !act -> 0
                                s.phase == Phase.FLIP_TO_BACK || s.phase == Phase.FLIP_TO_FRONT -> 1
                                pushAllowed(s) -> 2
                                else -> 0
                            }
                            if (mode == 1) { flipDragging = true; startRot = rotation.value; accum = 0f; sound.haptic(Haptic.TICK) }
                            if (mode == 2) { pushDragging = true; sound.haptic(Haptic.TICK) }
                        },
                        onDragEnd = {
                            val s = st
                            val v = vel.get(density)
                            if (mode == 1) {
                                val fraction = abs(rotation.value - startRot) / 180f
                                if ((fraction > GestureConfig.FLIP_COMMIT_FRACTION || abs(v.x) > GestureConfig.FLIP_FLING_DP_S) && onAction(GameAction.FlipHolder(me()))) {
                                    sound.play(Sfx.FLIP); sound.haptic(Haptic.CLICK)
                                }
                                flipDragging = false
                            }
                            if (mode == 2) {
                                val step = if (s.phase == Phase.REVEAL_FIRST) g.headerH + 2 * g.rowH - g.sliver else g.rowH
                                val commit = cardLift.value > step * GestureConfig.PUSH_COMMIT_FRACTION || (-v.y > GestureConfig.PUSH_FLING_DP_S && cardLift.value > step * 0.1f)
                                if (commit) {
                                    if (s.phase == Phase.ROUND_END) { sound.play(Sfx.WHOOSH); onCardOut() }
                                    else if (onAction(GameAction.AdvanceCard(me()))) { sound.play(Sfx.SLIDE); sound.haptic(Haptic.CLICK) }
                                }
                                pushDragging = false
                            }
                            mode = 0
                        },
                        onDragCancel = { flipDragging = false; pushDragging = false; mode = 0 },
                        onDrag = { change, d ->
                            change.consume()
                            vel.add(change)
                            if (mode == 1) {
                                accum += abs(d.x)
                                val target = if (st.phase == Phase.FLIP_TO_BACK) 180f else 0f
                                val dir = if (target > startRot) 1f else -1f
                                // rotation follows the finger proportionally (half the width = 180°)
                                val nv = startRot + dir * minOf(accum / (size.width * 0.5f) * 180f, 180f)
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
            if (showBack) HolderBack(Modifier.graphicsLayer { rotationY = 180f }, slotGlow = act && state.phase == Phase.INSERT_CARD, skin = skin)
            else HolderFront(g, state, question, visibleAnim.value + cardLift.value, inserted, lang,
                windowGlow = beamDragging && !beamOnWin && beamInZone,
                pushHint = act && pushAllowed(state),
                flipHint = act && (state.phase == Phase.FLIP_TO_BACK || state.phase == Phase.FLIP_TO_FRONT), skin = skin, revealFlash = revealFlash.value)
        }

        // ============================================================ BEAM
        val beamDraggable = act && (beamOnWin && state.phase in setOf(Phase.DECIDE, Phase.FINAL_RESORT) ||
            !beamOnWin && state.phase in setOf(Phase.CLOSE_WINDOW, Phase.CLOSE_AFTER_WRONG_DOUBT, Phase.CORRECT_BLOCKS))
        val beamDesc = tr("Holzbalken", "Wooden beam")
        Beam(
            modifier = Modifier
                .zIndex(5f)
                .offset { IntOffset(beamPos.value.x.roundToInt(), beamPos.value.y.roundToInt()) }
                .size(beamW.toDp(), g.ctrlH.toDp())
                .testTag("beam")
                .semantics { contentDescription = beamDesc }
                .graphicsLayer {
                    val s = if (beamDragging) GestureConfig.LIFT_SCALE else 1f
                    scaleX = s; scaleY = s
                    shadowElevation = if (beamDragging) 24f else 6f
                }
                .pointerInput(beamDraggable) {
                    if (!beamDraggable) return@pointerInput
                    detectDragGestures(
                        onDragStart = { beamDragging = true; sound.play(Sfx.CLACK); sound.haptic(Haptic.TICK) },
                        onDragEnd = {
                            val s = st
                            val pos = beamPos.value
                            if (beamOnWindow(s)) {
                                // Doubt only on release far enough away – never on touch.
                                val dist = hypot(pos.x - g.control.left, pos.y - g.control.top)
                                if (dist > doubtPx) {
                                    val action = if (s.phase == Phase.FINAL_RESORT) GameAction.RevealFinal(me()) else GameAction.Doubt(me())
                                    if (onAction(action)) { sound.play(Sfx.DRUMROLL); sound.haptic(Haptic.DOUBT) }
                                }
                            } else {
                                val center = Offset(pos.x + beamW / 2, pos.y + g.ctrlH / 2)
                                if (g.control.inflate(catchPx).contains(center)) {
                                    if (onAction(GameAction.CloseWindow(me()))) { sound.play(Sfx.SNAP); sound.haptic(Haptic.CLICK) } else sound.play(Sfx.FAIL)
                                }
                            }
                            beamDragging = false
                        },
                        onDragCancel = { beamDragging = false },
                        onDrag = { change, d -> change.consume(); scope.launch { beamPos.snapTo(beamPos.value + d) } },
                    )
                },
            highlight = beamDraggable && !beamDragging,
            skin = skin,
        )
        if (beamDragging) {
            val hint = when {
                beamOnWin && beamDoubtArmed -> if (state.phase == Phase.FINAL_RESORT) tr("Loslassen = aufdecken", "Release = reveal") else tr("Loslassen = „Ich hege Zweifel!“", "Release = \"I have doubts!\"")
                beamOnWin -> tr("Weiter wegziehen …", "Pull further away …")
                beamInZone -> tr("Loslassen = auflegen", "Release = place")
                else -> tr("Auf das Kontrollfenster ziehen", "Drag onto the control window")
            }
            Text(hint, style = Type.smallBold, color = Color.White, textAlign = TextAlign.Center,
                modifier = Modifier.zIndex(30f)
                    .offset { IntOffset((beamPos.value.x).roundToInt(), (beamPos.value.y - g.ctrlH * 1.1f).roundToInt()) }
                    .clip(RoundedCornerShape(10.dp)).background(if (beamDoubtArmed) Color(0xFFE5484D) else Color(0xCC2B2B3A)).padding(horizontal = 10.dp, vertical = 4.dp))
        }

        // ============================================================ BLOCKS
        BlockLayer(g, state, act, sound, onAction, onBlockInfo, play, instantMoves) { blockDragging = it }

        // ============================================================ STACK and CARD IN HAND
        if (state.phase == Phase.DRAW_CARD || state.phase == Phase.FLIP_TO_BACK || state.phase == Phase.INSERT_CARD) {
            val deckDraggable = act && state.phase == Phase.DRAW_CARD
            val handDraggable = act && state.phase == Phase.INSERT_CARD
            Box(Modifier.zIndex(25f).offset { IntOffset(g.deck.left.roundToInt(), g.deck.top.roundToInt()) }.size(g.deck.width.toDp(), g.deck.height.toDp())) {
                val remaining = (state.deck.size - state.round - if (state.phase == Phase.DRAW_CARD) 0 else 1).coerceAtLeast(0)
                if (remaining > 0) DeckStack(remaining.coerceAtMost(6), Modifier.fillMaxSize(), skin)
            }
            val inHand = state.phase != Phase.DRAW_CARD
            val baseY = if (inHand) g.deck.top - g.deck.height * 0.18f else g.deck.top
            // While inserting, everything above the holder's bottom edge disappears into the slot (clip).
            val clipTop = if (state.phase == Phase.INSERT_CARD && !g.landscape) g.holder.bottom else 0f
            Box(
                Modifier.zIndex(26f)
                    .offset { IntOffset(0, clipTop.roundToInt()) }
                    .size(wPx.toDp(), (hPx - clipTop).toDp())
                    .clip(RoundedCornerShape(0.dp)),
            ) {
                val cardDesc = if (deckDraggable) tr("Kartenstapel – unterste Karte nach oben ziehen", "Card stack – drag the bottom card up")
                               else tr("Fragekarte", "Question card")
                Box(
                    Modifier
                        .offset { IntOffset((g.deck.left + handCard.value.x).roundToInt(), (baseY - clipTop + handCard.value.y).roundToInt()) }
                        .size(g.deck.width.toDp(), g.deck.height.toDp())
                        .testTag("handcard")
                        .semantics { contentDescription = cardDesc }
                        .graphicsLayer {
                            val lift = (-handCard.value.y / g.deck.height).coerceIn(0f, 1f)
                            val s = if (handDragging) GestureConfig.LIFT_SCALE else 1f + lift * 0.04f
                            scaleX = s; scaleY = s
                            rotationZ = (if (inHand) -4f else 0f) + handTilt.value
                            shadowElevation = 8f + lift * 30f
                        }
                        .pointerInput(deckDraggable, handDraggable) {
                            if (!deckDraggable && !handDraggable) return@pointerInput
                            val vel = DragVelocity()
                            detectDragGestures(
                                onDragStart = { handDragging = true; vel.reset(); sound.play(Sfx.SLIDE); sound.haptic(Haptic.TICK) },
                                onDragEnd = {
                                    val dy = handCard.value.y
                                    val v = vel.get(density)
                                    if (deckDraggable) {
                                        val commit = -dy > g.deck.height * GestureConfig.DRAW_COMMIT_FRACTION || (-v.y > GestureConfig.DRAW_FLING_DP_S && dy < 0)
                                        if (commit && onAction(GameAction.DrawCard(me()))) { sound.play(Sfx.WHOOSH); sound.haptic(Haptic.CLICK) }
                                    } else if (handDraggable) {
                                        val top = baseY + dy
                                        val inside = g.holder.bottom - top
                                        val commit = inside > g.deck.height * GestureConfig.INSERT_COMMIT_FRACTION || (-v.y > GestureConfig.INSERT_FLING_DP_S && top < g.holder.bottom + g.deck.height * 0.3f)
                                        if (commit && onAction(GameAction.InsertCard(me()))) { sound.play(Sfx.CLACK); sound.haptic(Haptic.CLICK) }
                                    }
                                    handDragging = false
                                },
                                onDragCancel = { handDragging = false },
                                onDrag = { change, d ->
                                    change.consume(); vel.add(change)
                                    val tilt = (vel.get(density).x / GestureConfig.TILT_FULL_SPEED * GestureConfig.MAX_TILT_DEG).coerceIn(-GestureConfig.MAX_TILT_DEG, GestureConfig.MAX_TILT_DEG)
                                    scope.launch { handCard.snapTo(handCard.value + d); handTilt.snapTo(tilt) }
                                },
                            )
                        },
                ) { CardBack(Modifier.fillMaxSize(), glow = deckDraggable || handDraggable, skin = skin) }
            }
        }
    }
}

// ================================================================= table parts

@Composable
private fun RailAndTray(g: BoardGeometry, q: Question?, highlight: Boolean, lang: Lang, skin: BoardSkin, guideCount: Int) {
    val p = LocalPalette.current
    val density = LocalDensity.current.density
    fun Float.toDp(): Dp = (this / density).dp
    val railDesc = tr("Pfeil-Feld", "Arrow field")
    val hl by animateFloatAsState(if (highlight) 1f else 0f, tween(220), label = "railHl")
    Box(
        Modifier.offset { IntOffset(g.rail.left.roundToInt(), g.rail.top.roundToInt()) }
            .size(g.rail.width.toDp(), g.rail.height.toDp())
            .testTag("rail")
            .semantics { contentDescription = railDesc },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val r = CornerRadius(size.height * 0.3f * skin.corners.coerceIn(0.3f, 1.3f))
            if (skin.shadow > 0f) drawRoundRect(Color.Black.copy(alpha = 0.25f * skin.shadow.coerceAtMost(1.5f)), Offset(4f, 7f), size, r)
            drawRoundRect(Brush.verticalGradient(listOf(skin.railTop, skin.railBottom)), size = size, cornerRadius = r)
            if (skin.style == DesignStyle.GLASS) {
                drawRoundRect(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.16f * skin.glass), Color.Transparent), endY = size.height * 0.5f), size = size, cornerRadius = r)
            }
            if (skin.style == DesignStyle.MINIMAL) {
                val step = size.height / 7f
                var x = step; while (x < size.width) { drawCircle(Color.White.copy(alpha = 0.12f), 1.4f * density, Offset(x, size.height - step)); x += step }
            }
            if (hl > 0f) drawRoundRect(skin.rim.copy(alpha = 0.32f * hl), size = size, cornerRadius = r)
            drawRoundRect(skin.rim, style = Stroke(width = size.height * (0.05f + 0.04f * hl) * if (skin.style == DesignStyle.MINIMAL) 0.5f else 1f),
                topLeft = Offset(size.height * 0.08f, size.height * 0.08f), size = Size(size.width - size.height * 0.16f, size.height * 0.84f), cornerRadius = r)
            val y = size.height * 0.5f
            drawPath(Path().apply {
                moveTo(size.width * 0.04f, y - size.height * 0.08f); lineTo(size.width * 0.9f, y - size.height * 0.08f)
                lineTo(size.width * 0.9f, y - size.height * 0.22f); lineTo(size.width * 0.97f, y); lineTo(size.width * 0.9f, y + size.height * 0.22f)
                lineTo(size.width * 0.9f, y + size.height * 0.08f); lineTo(size.width * 0.04f, y + size.height * 0.08f); close()
            }, Color.White.copy(alpha = 0.14f))
            // optional guide lines between the slots (setting "Hilfslinien")
            if (guideCount > 0) {
                val spacing = g.block * 1.07f
                val left = g.rail.width / 2 - spacing * guideCount / 2
                for (k in 0..guideCount) {
                    val x = left + k * spacing
                    drawLine(skin.rim.copy(alpha = 0.45f), Offset(x, size.height * 0.2f), Offset(x, size.height * 0.8f), 1.2f * density,
                        pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(4f * density, 4f * density)))
                }
            }
        }
        if (q != null) {
            Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(q.from.get(lang), style = Type.tiny, color = skin.rim)
                Text(q.to.get(lang) + " ➜", style = Type.tiny, color = skin.rim)
            }
        }
    }
    Box(
        Modifier.offset { IntOffset(g.tray.left.roundToInt(), g.tray.top.roundToInt()) }
            .size(g.tray.width.toDp(), g.tray.height.toDp())
            .clip(RoundedCornerShape((16 * skin.corners).dp))
            .background(if (skin.style == DesignStyle.PARTY) p.table.copy(alpha = 0.7f) else p.onSurface.copy(alpha = 0.06f))
            .then(if (skin.style != DesignStyle.PARTY) Modifier.border(1.dp, p.onSurface.copy(alpha = 0.10f), RoundedCornerShape((16 * skin.corners).dp)) else Modifier),
    )
}

/** Shared holder body for front and back: plastic (Party), smoked glass (Glass) or matte black with dots (Minimal). */
private fun DrawScope.drawHolderBody(skin: BoardSkin, dim: Float = 0f) {
    val r = CornerRadius(size.width * 0.05f * skin.corners.coerceIn(0.3f, 1.4f))
    if (skin.shadow > 0f) drawRoundRect(Color.Black.copy(alpha = 0.3f * skin.shadow.coerceAtMost(1.5f)), Offset(8f, 12f), size, r)
    val cols = skin.holderBrush.map { lerp(it, Color.Black, dim) }
    drawRoundRect(Brush.linearGradient(cols, Offset.Zero, Offset(size.width, size.height)), size = size, cornerRadius = r)
    when (skin.style) {
        DesignStyle.PARTY -> drawRoundRect(Color.White.copy(alpha = 0.16f), topLeft = Offset(size.width * 0.03f, size.height * 0.008f), size = Size(size.width * 0.94f, size.height * 0.045f), cornerRadius = CornerRadius(20f))
        DesignStyle.GLASS -> {
            // diagonal light reflection + bright rim = glass
            drawRoundRect(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.20f * skin.glass), Color.Transparent), Offset.Zero, Offset(size.width * 0.7f, size.height * 0.45f)), size = size, cornerRadius = r)
            drawRoundRect(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.45f), Color.White.copy(alpha = 0.05f))), size = size, cornerRadius = r, style = Stroke(2f))
        }
        DesignStyle.MINIMAL -> {
            val step = size.width / 22f
            var y = step; while (y < size.height) { var x = step; while (x < size.width) { drawCircle(Color.White.copy(alpha = 0.07f), step * 0.08f, Offset(x, y)); x += step }; y += step }
            drawRoundRect(Color.White.copy(alpha = 0.25f), size = size, cornerRadius = r, style = Stroke(1.5f))
        }
    }
}

@Composable
private fun HolderFront(g: BoardGeometry, state: GameState, q: Question?, visible: Float, inserted: Boolean, lang: Lang,
                        windowGlow: Boolean, pushHint: Boolean, flipHint: Boolean, skin: BoardSkin, revealFlash: Float) {
    val density = LocalDensity.current.density
    fun Float.toDp(): Dp = (this / density).dp
    Box(Modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) {
            drawHolderBody(skin)
            val cw = g.cardWindow.translate(-g.holder.left, -g.holder.top)
            drawRoundRect(skin.window, cw.topLeft, cw.size, CornerRadius(18f * skin.corners))
            val ctl = g.control.translate(-g.holder.left, -g.holder.top)
            drawRoundRect(skin.window, ctl.topLeft, ctl.size, CornerRadius(14f * skin.corners))
            drawRoundRect(if (windowGlow) Color.White else skin.rim, ctl.topLeft - Offset(4f, 4f), Size(ctl.width + 8f, ctl.height + 8f), CornerRadius(16f * skin.corners),
                style = Stroke(if (windowGlow) 8f else if (skin.style == DesignStyle.MINIMAL) 2f else 4f))
            if (flipHint) {
                val y = size.height * 0.45f
                val c = Color.White.copy(alpha = 0.7f)
                drawLine(c, Offset(size.width * 0.25f, y), Offset(size.width * 0.75f, y), 6f)
                drawPath(Path().apply { moveTo(size.width * 0.75f, y - 18f); lineTo(size.width * 0.8f, y); lineTo(size.width * 0.75f, y + 18f) }, c, style = Stroke(6f))
                drawPath(Path().apply { moveTo(size.width * 0.25f, y - 18f); lineTo(size.width * 0.2f, y); lineTo(size.width * 0.25f, y + 18f) }, c, style = Stroke(6f))
            }
        }
        Box(
            Modifier.offset { IntOffset((g.cardWindow.left - g.holder.left).roundToInt(), (g.cardWindow.top - g.holder.top).roundToInt()) }
                .size(g.cardWindow.width.toDp(), g.cardWindow.height.toDp())
                .clip(RoundedCornerShape((18 * skin.corners).dp)),
        ) {
            if (inserted && q != null) {
                QuestionCard(q, state, g, Modifier.offset { IntOffset(0, (g.cardWindow.height - visible).roundToInt()) }.size(g.cardWindow.width.toDp(), g.cardWindow.height.toDp()), lang, skin)
                // light sweep over the newly revealed row (card "aufdecken")
                if (revealFlash > 0f && state.revealed > 0) {
                    val rowTop = g.cardWindow.height - visible + g.headerH + (state.revealed - 1) * g.rowH
                    Canvas(Modifier.fillMaxSize()) {
                        val x = size.width * (revealFlash * 1.6f - 0.3f)
                        drawRect(Brush.horizontalGradient(listOf(Color.Transparent, Color.White.copy(alpha = 0.55f), Color.Transparent), startX = x - size.width * 0.25f, endX = x + size.width * 0.25f),
                            Offset(0f, rowTop), Size(size.width, g.rowH))
                    }
                }
            }
            if (pushHint) Text("⬆", fontSize = 24.sp, color = Color.White.copy(alpha = 0.55f), modifier = Modifier.align(Alignment.TopCenter).padding(top = 4.dp))
        }
        Row(
            Modifier.offset { IntOffset((g.control.left - g.holder.left).roundToInt(), (g.control.top - g.holder.top).roundToInt()) }
                .size(g.control.width.toDp(), g.control.height.toDp()).padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (q != null && state.windowOpen && state.revealed >= 2) {
                q.correctOrder((0 until state.revealed).toList()).forEach { item ->
                    SymbolBadge(BlockColor.entries[state.itemColors[item]], (g.ctrlH * 0.62f).toDp())
                }
            } else if (state.windowOpen) {
                Text(tr("Kontrollfenster", "Control window"), style = Type.tiny, color = Color.White.copy(alpha = 0.5f))
            }
        }
    }
}

@Composable
private fun HolderBack(modifier: Modifier, slotGlow: Boolean, skin: BoardSkin) {
    val p = LocalPalette.current
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            drawHolderBody(skin, dim = 0.15f)
            val fw = size.width * 0.5f
            val fh = size.height * 0.5f
            val left = (size.width - fw) / 2
            val top = size.height * 0.15f
            val accent = if (skin.style == DesignStyle.PARTY) Color(0xFFFFC93C) else skin.rim
            if (skin.style == DesignStyle.MINIMAL) drawRoundRect(accent, Offset(left, top), Size(fw, fh), CornerRadius(12f), style = Stroke(3f))
            else drawRoundRect(accent, Offset(left, top), Size(fw, fh), CornerRadius(24f * skin.corners))
            val cx = size.width / 2
            drawPath(Path().apply {
                moveTo(cx - fw * 0.12f, top + fh * 0.15f); lineTo(cx + fw * 0.12f, top + fh * 0.15f); lineTo(cx + fw * 0.12f, top + fh * 0.6f)
                lineTo(cx + fw * 0.28f, top + fh * 0.6f); lineTo(cx, top + fh * 0.88f); lineTo(cx - fw * 0.28f, top + fh * 0.6f); lineTo(cx - fw * 0.12f, top + fh * 0.6f); close()
            }, if (skin.style == DesignStyle.MINIMAL) accent else lerp(p.holder, Color.Black, 0.3f))
            drawRoundRect(if (slotGlow) Color.White else Color(0xFF020B0E), Offset(size.width * 0.12f, size.height - size.height * 0.06f),
                Size(size.width * 0.76f, size.height * 0.025f), CornerRadius(10f))
        }
        Text(tr("Karte von unten einschieben", "Slide the card in from below"), style = Type.bodyBold, color = Color.White, textAlign = TextAlign.Center,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 32.dp, start = 16.dp, end = 16.dp))
    }
}

/** The question card; long texts shrink automatically. */
@Composable
fun QuestionCard(q: Question, state: GameState, g: BoardGeometry, modifier: Modifier, lang: Lang, skin: BoardSkin = rememberBoardSkin()) {
    val p = LocalPalette.current
    val density = LocalDensity.current
    fun Float.toDp(): Dp = (this / density.density).dp
    val qText = q.question.get(lang)
    val base = ((g.headerH / density.density) / 6.2f).coerceIn(11.5f, 19f)
    val headerFont = (if (qText.length > 60) base * 0.86f else base) / density.fontScale.coerceAtLeast(1f)
    val rowFont = (((g.rowH / density.density) * 0.48f).coerceIn(10.5f, 15.5f)) / density.fontScale.coerceAtLeast(1f)
    Column(modifier.clip(RoundedCornerShape((16 * skin.corners).dp)).background(Brush.verticalGradient(listOf(skin.cardTop, skin.cardBottom)))) {
        Column(Modifier.height(g.headerH.toDp()).fillMaxWidth().padding(horizontal = 10.dp, vertical = 5.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(Format.categoryEmoji(q.category) + " " + Format.category(q.category, lang), style = Type.tiny, color = skin.categoryInk)
                Spacer(Modifier.weight(1f))
                Text("★".repeat(q.difficulty), style = Type.tiny, color = skin.starInk)
            }
            Text(qText, style = Type.bodyBold.copy(fontSize = headerFont.sp, lineHeight = (headerFont * 1.15f).sp), color = p.cardInk, maxLines = 4, overflow = TextOverflow.Ellipsis)
            Row(Modifier.clip(RoundedCornerShape((8 * skin.corners).dp)).background(skin.bandBg).padding(horizontal = 8.dp, vertical = 2.dp)) {
                Text(q.from.get(lang) + "  ⟶  " + q.to.get(lang), style = Type.tiny, color = skin.bandInk)
            }
        }
        for (i in 0 until Question.CARD_SIZE) {
            Row(
                Modifier.height(g.rowH.toDp()).fillMaxWidth().padding(horizontal = 8.dp).background(if (i % 2 == 0) Color(0x0E000000) else Color.Transparent),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (state.itemColors.size == 9) SymbolBadge(BlockColor.entries[state.itemColors[i]], (g.rowH * 0.76f).toDp())
                Spacer(Modifier.width(8.dp))
                Text(q.items[i].name.get(lang), style = Type.bodyBold.copy(fontSize = rowFont.sp), color = p.cardInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun Beam(modifier: Modifier, highlight: Boolean, skin: BoardSkin) {
    val p = LocalPalette.current
    Box(modifier) {
        Canvas(Modifier.fillMaxSize()) {
            val r = CornerRadius(size.height * 0.25f * skin.corners.coerceIn(0.3f, 1.4f))
            if (highlight) drawRoundRect(Color.White.copy(alpha = 0.6f), Offset(-6f, -6f), Size(size.width + 12f, size.height + 12f), CornerRadius(size.height * 0.35f))
            if (skin.shadow > 0f) drawRoundRect(Color.Black.copy(alpha = 0.28f * skin.shadow.coerceAtMost(1.5f)), Offset(5f, 8f), size, r)
            drawRoundRect(Brush.verticalGradient(listOf(p.woodLight, p.wood, p.woodDark)), size = size, cornerRadius = r)
            when (skin.style) {
                DesignStyle.PARTY -> {
                    for (k in 1..5) {
                        val y = size.height * k / 6f
                        drawLine(p.woodDark.copy(alpha = 0.35f), Offset(size.width * (0.04f + 0.03f * (k % 3)), y), Offset(size.width * (0.5f + 0.12f * (k % 2)), y + (k % 2) * 3f), 2f)
                        drawLine(p.woodDark.copy(alpha = 0.25f), Offset(size.width * 0.6f, y + 2f), Offset(size.width * 0.95f, y - 1f), 1.5f)
                    }
                    drawRoundRect(Color.White.copy(alpha = 0.32f), Offset(size.width * 0.04f, size.height * 0.1f), Size(size.width * 0.92f, size.height * 0.16f), r)
                }
                DesignStyle.GLASS -> {
                    // brushed metal: fine lines and a sharp reflection band
                    for (k in 0 until 14) drawLine(Color.White.copy(alpha = 0.06f), Offset(0f, size.height * k / 14f), Offset(size.width, size.height * k / 14f), 1f)
                    drawRoundRect(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.7f * skin.glass), Color.Transparent)), Offset(size.width * 0.03f, size.height * 0.08f), Size(size.width * 0.94f, size.height * 0.28f), r)
                }
                DesignStyle.MINIMAL -> {
                    val n = 12
                    for (k in 0 until n) drawCircle(p.woodDark.copy(alpha = 0.55f), size.height * 0.06f, Offset(size.width * (k + 0.5f) / n, size.height / 2))
                }
            }
        }
    }
}

@Composable
private fun DeckStack(count: Int, modifier: Modifier, skin: BoardSkin) {
    Box(modifier) {
        for (i in 0 until count) {
            CardBack(Modifier.fillMaxSize().offset(x = (i * 2).dp, y = (i * -3).dp).graphicsLayer { rotationZ = (i % 3 - 1) * 1.5f }, glow = false, skin = skin)
        }
    }
}

/** Own card back design (no original artwork) in the style of the design world. */
@Composable
fun CardBack(modifier: Modifier, glow: Boolean, skin: BoardSkin = rememberBoardSkin()) {
    val shape = RoundedCornerShape((16 * skin.corners).dp)
    Box(
        modifier.shadow((10 * skin.shadow).dp, shape).clip(shape)
            .background(Brush.linearGradient(skin.cardBack))
            .then(if (skin.style == DesignStyle.MINIMAL) Modifier.drawBehind {
                val step = size.width / 9f
                var y = step / 2; while (y < size.height) { var x = step / 2; while (x < size.width) { drawCircle(Color.White.copy(alpha = 0.18f), step * 0.07f, Offset(x, y)); x += step }; y += step }
            } else Modifier)
            .border(if (glow) 4.dp else if (skin.style == DesignStyle.PARTY) 2.dp else 1.dp, Color.White.copy(alpha = if (glow) 0.95f else 0.55f), shape),
        contentAlignment = Alignment.Center,
    ) {
        val txt = if (skin.style == DesignStyle.MINIMAL) "SCHÄTZ\nIT_" else "Schätz\nit!"
        Text(txt, style = Type.subheading.copy(lineHeight = 24.sp), color = Color.White, textAlign = TextAlign.Center)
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
    play: PlaySettings,
    instantMoves: Boolean,
    onDragging: (Boolean) -> Unit,
) {
    val density = LocalDensity.current.density
    val reduce = LocalReduceMotion.current
    val anim = LocalAnim.current
    val skin = rememberBoardSkin()
    // ripple where a block snapped into place (RICH and MAX)
    val ripple = remember { Animatable(0f) }
    var ripplePos by remember { mutableStateOf(Offset.Zero) }
    val lang = LocalLang.current
    fun Float.toDp(): Dp = (this / density).dp
    val scope = rememberCoroutineScope()
    var dragItem by remember { mutableStateOf<Int?>(null) }
    var dragCenter by remember { mutableStateOf(Offset.Zero) }
    var tilt by remember { mutableStateOf(0f) }
    val st by rememberUpdatedState(state)
    val act by rememberUpdatedState(canAct)
    val hasCard = state.itemColors.size == 9
    val shake = remember { Animatable(0f) }
    var shakeItem by remember { mutableStateOf<Int?>(null) }

    val dragged = dragItem
    val baseArr = if (dragged != null) state.arrangement - dragged else state.arrangement
    val hoverIndex = if (dragged != null && g.nearRail(dragCenter.y)) g.insertIndex(dragCenter.x, baseArr.size) else null
    // "Automatisches Einrasten": the row opens a gap for the dragged block. Without it the row stays put.
    val gapIndex = if (play.autoSnap) hoverIndex else null
    val count = baseArr.size + if (gapIndex != null) 1 else 0

    fun movable(item: Int): Boolean {
        val s = st
        if (!act) return false
        return when (s.phase) {
            Phase.PLACE -> item in s.pendingItems || item in s.placedThisTurn
            Phase.CORRECT_BLOCKS, Phase.FINAL_RESORT -> item in s.arrangement
            else -> false
        }
    }

    // "Positionshinweise": glowing marker where the block would go + small dots at all possible positions
    if (hoverIndex != null && play.positionHints) {
        if (gapIndex != null) {
            val slot = g.railSlot(gapIndex, count)
            Box(Modifier.zIndex(7f).offset { IntOffset(slot.x.roundToInt(), slot.y.roundToInt()) }.size(g.block.toDp(), g.block.toDp())
                .border(2.dp, skin.rim.copy(alpha = 0.9f), RoundedCornerShape((10 * skin.corners).dp)))
        } else {
            val spacing = g.block * 1.07f
            val x = g.rail.center.x - spacing * baseArr.size / 2 + hoverIndex * spacing - spacing * 0.035f
            Box(Modifier.zIndex(7f).offset { IntOffset((x - 2 * density).roundToInt(), (g.rail.top + g.rail.height * 0.15f).roundToInt()) }
                .size(4.dp, (g.rail.height * 0.7f).toDp()).clip(RoundedCornerShape(2.dp)).background(skin.rim))
        }
    }
    if (dragged != null && play.positionHints) {
        Canvas(Modifier.zIndex(6f).fillMaxSize()) {
            val spacing = g.block * 1.07f
            for (k in 0..baseArr.size) {
                val x = g.rail.center.x - spacing * baseArr.size / 2 + k * spacing - spacing * 0.035f
                drawCircle(skin.rim.copy(alpha = if (k == hoverIndex) 1f else 0.45f), 3.5f * density, Offset(x, g.rail.bottom - g.rail.height * 0.12f))
            }
        }
    }
    if (ripple.value > 0f) {
        Canvas(Modifier.zIndex(19f).fillMaxSize()) {
            drawCircle(skin.rim.copy(alpha = (1f - ripple.value) * 0.8f), g.block * (0.5f + ripple.value * 0.9f), ripplePos, style = Stroke(3f * density * (1f - ripple.value) + 1f))
        }
    }

    for (colorIndex in 0 until 9) {
        val item = if (hasCard) state.itemColors.indexOf(colorIndex) else -1
        val onRail = item >= 0 && item in baseArr
        val target = if (onRail) {
            val idx = baseArr.indexOf(item)
            g.railSlot(if (gapIndex != null && idx >= gapIndex) idx + 1 else idx, count)
        } else g.traySlot(colorIndex)
        val pos = remember { Animatable(target, Offset.VectorConverter) }
        val isDragged = dragged != null && dragged == item
        // squash & stretch when a block lands on the arrow field ("einsetzen")
        val squash = remember { Animatable(1f) }
        LaunchedEffect(target, isDragged) {
            if (!isDragged) {
                if (instantMoves) pos.snapTo(target)
                else {
                    val landing = onRail && pos.value != target
                    pos.animateTo(target, if (!anim.cards) spring(stiffness = Spring.StiffnessHigh) else spring(if (anim.rich) 0.55f else 0.62f, 320f * anim.s.speed))
                    if (landing && anim.cards) { squash.snapTo(if (anim.rich) 1.18f else 1.1f); squash.animateTo(1f, spring(0.35f, 500f)) }
                }
            }
        }
        val canMove = item >= 0 && movable(item)
        val pending = item >= 0 && item in state.pendingItems && canAct
        val bc = BlockColor.entries[colorIndex]
        val desc = bc.label.get(lang) + if (onRail) (if (lang == Lang.DE) " (auf dem Pfeil-Feld)" else " (on the arrow field)") else ""
        BlockView(
            bc, g.block.toDp(),
            Modifier
                .zIndex(if (isDragged) 20f else if (onRail) 9f else 8f)
                .offset { IntOffset((pos.value.x + if (shakeItem == item) shake.value * density else 0f).roundToInt(), pos.value.y.roundToInt()) }
                .testTag("block_$item")
                .semantics { contentDescription = desc }
                .graphicsLayer {
                    val s = if (isDragged) GestureConfig.LIFT_SCALE + 0.1f else 1f
                    scaleX = s * (2f - squash.value).coerceIn(0.85f, 1.2f); scaleY = s * squash.value
                    rotationZ = if (isDragged) tilt else 0f
                    alpha = if (!hasCard || item < st.revealed || onRail) 1f else 0.35f
                }
                .pointerInput(item) { detectTapGestures(onTap = { if (item >= 0 && item < st.revealed) onBlockInfo(item) }) }
                .pointerInput(item, canMove) {
                    if (!canMove) return@pointerInput
                    val vel = DragVelocity()
                    detectDragGestures(
                        onDragStart = {
                            dragItem = item; onDragging(true); vel.reset()
                            dragCenter = pos.value + Offset(g.block / 2, g.block / 2)
                            sound.play(Sfx.CLACK); sound.haptic(Haptic.TICK)
                        },
                        onDragEnd = {
                            val s = st
                            val without = s.arrangement - item
                            if (g.nearRail(dragCenter.y)) {
                                val idx = g.insertIndex(dragCenter.x, without.size)
                                if (onAction(GameAction.PlaceBlock(s.currentPlayer.id, item, idx))) {
                                    sound.play(Sfx.PLOPP); sound.haptic(Haptic.CLICK)
                                    if (anim.cards && anim.rich) scope.launch {
                                        ripplePos = g.railSlot(idx, without.size + 1) + Offset(g.block / 2, g.block / 2)
                                        ripple.snapTo(0.01f); ripple.animateTo(1f, tween(anim.ms(520))); ripple.snapTo(0f)
                                    }
                                }
                            } else if (item !in s.arrangement) {
                                // Dropped outside the arrow field: back to the tray with a small shake.
                                shakeItem = item
                                scope.launch {
                                    shake.snapTo(0f)
                                    val a = GestureConfig.SHAKE_DP
                                    for (x in listOf(a, -a, a * 0.6f, -a * 0.6f, 0f)) shake.animateTo(x, tween(45))
                                    shakeItem = null
                                }
                            }
                            dragItem = null; onDragging(false); tilt = 0f
                        },
                        onDragCancel = { dragItem = null; onDragging(false); tilt = 0f },
                        onDrag = { change, d ->
                            change.consume(); vel.add(change)
                            dragCenter += d
                            tilt = (vel.get(density).x / GestureConfig.TILT_FULL_SPEED * GestureConfig.MAX_TILT_DEG).coerceIn(-GestureConfig.MAX_TILT_DEG, GestureConfig.MAX_TILT_DEG)
                            scope.launch { pos.snapTo(pos.value + d) }
                        },
                    )
                },
            lifted = isDragged,
            glow = pending && !isDragged,
        )
    }
}
