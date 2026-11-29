package de.schaetzit.app.ui.board

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.schaetzit.app.ui.components.ColorDot
import de.schaetzit.app.ui.components.GlossyButton
import de.schaetzit.app.ui.components.Panel
import de.schaetzit.app.ui.components.SymbolBadge
import de.schaetzit.app.ui.theme.LocalLang
import de.schaetzit.app.ui.theme.LocalAnim
import de.schaetzit.app.ui.theme.LocalLook
import de.schaetzit.app.data.DesignStyle
import de.schaetzit.app.ui.components.BlockView
import de.schaetzit.core.engine.SortPlanner
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.foundation.layout.offset
import kotlin.math.cos
import de.schaetzit.app.ui.theme.LocalPalette
import de.schaetzit.app.ui.theme.LocalReduceMotion
import de.schaetzit.app.ui.theme.Type
import de.schaetzit.app.ui.theme.onPlayerColor
import de.schaetzit.app.ui.theme.playerColor
import de.schaetzit.app.ui.theme.tr
import de.schaetzit.core.model.BlockColor
import de.schaetzit.core.model.Player
import de.schaetzit.core.model.PlayerKind
import de.schaetzit.core.model.Question
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sin
import kotlin.random.Random

/** Full screen dimmer that swallows touches. */
@Composable
fun Scrim(alpha: Float = 0.6f, onTap: (() -> Unit)? = null, content: @Composable () -> Unit) {
    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = alpha)).clickable(remember { MutableInteractionSource() }, null) { onTap?.invoke() },
        contentAlignment = Alignment.Center,
    ) { content() }
}

/** A button that must be held for [holdMillis] (prevents accidental starts). */
@Composable
fun HoldButton(text: String, color: Color, holdMillis: Long = 600, modifier: Modifier = Modifier, onHeld: () -> Unit) {
    val progress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    Box(
        modifier
            .heightIn(min = 64.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .semantics { role = Role.Button; contentDescription = text }
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown()
                    val job = scope.launch {
                        progress.snapTo(0f)
                        progress.animateTo(1f, tween(holdMillis.toInt(), easing = LinearEasing))
                        onHeld()
                    }
                    waitForUpOrCancellation()
                    if (progress.value < 1f) { job.cancel(); scope.launch { progress.animateTo(0f, tween(150)) } }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.matchParentSize().graphicsLayer { scaleX = progress.value; transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f) }.background(color.copy(alpha = 0.35f)))
        Text(text, style = Type.button, color = Color(0xFF2B2B3A), modifier = Modifier.padding(horizontal = 22.dp, vertical = 14.dp), textAlign = TextAlign.Center)
    }
}

/** "Pass the device" screen: the board is fully covered; start by holding the button. */
@Composable
fun PassDeviceCurtain(player: Player, onReady: () -> Unit) {
    val c = playerColor(player.color)
    val reduce = LocalReduceMotion.current
    val anim = remember { Animatable(if (reduce) 1f else 0f) }
    LaunchedEffect(Unit) { anim.animateTo(1f, spring(0.6f, 200f)) }
    Box(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(c, lerp(c, Color.Black, 0.6f)))).clickable(remember { MutableInteractionSource() }, null) { },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier.padding(24.dp).graphicsLayer { translationY = (1f - anim.value) * 300f; alpha = anim.value },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ColorDot(c, 96.dp, label = player.name.take(1).uppercase())
            Spacer(Modifier.height(16.dp))
            Text(tr("Gib das Gerät an", "Pass the device to"), style = Type.heading, color = Color.White, textAlign = TextAlign.Center)
            Text(player.name, style = Type.hero, color = Color.White, textAlign = TextAlign.Center)
            Spacer(Modifier.height(10.dp))
            Text(tr("Alle anderen schauen bitte weg.", "Everybody else please look away."), style = Type.body, color = Color.White.copy(alpha = 0.85f))
            Spacer(Modifier.height(26.dp))
            HoldButton(tr("Gedrückt halten: Ich bin ${player.name}", "Hold: I'm ${player.name}"), c, onHeld = onReady)
        }
    }
}

/**
 * Secret check of the control window (final doubt, rulebook): only the doubted player looks;
 * the solution is visible only while the finger is pressed.
 */
@Composable
fun SecretPeek(doubted: Player, q: Question, colors: List<Int>, revealed: Int, orderWasCorrect: Boolean, onDone: () -> Unit) {
    var pressed by remember { mutableStateOf(false) }
    var seen by remember { mutableStateOf(false) }
    val c = playerColor(doubted.color)
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF082733), lerp(c, Color.Black, 0.5f)))).clickable(remember { MutableInteractionSource() }, null) { },
        contentAlignment = Alignment.Center) {
        Column(Modifier.padding(24.dp).widthIn(max = 480.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🔍", fontSize = 48.sp)
            Text(tr("${doubted.name}, du wurdest angezweifelt!", "${doubted.name}, you've been doubted!"), style = Type.heading, color = Color.White, textAlign = TextAlign.Center)
            Text(tr("Prüfe heimlich das Kontrollfenster. Die anderen schauen weg.", "Secretly check the control window. Everybody else looks away."),
                style = Type.body, color = Color.White.copy(alpha = 0.85f), textAlign = TextAlign.Center)
            Spacer(Modifier.height(18.dp))
            Box(
                Modifier.fillMaxWidth().heightIn(min = 110.dp).clip(RoundedCornerShape(18.dp))
                    .background(if (pressed) Color(0xFF071A21) else Color(0xFFD9A15B))
                    .semantics { role = Role.Button; contentDescription = "peek" }
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            awaitFirstDown(); pressed = true; seen = true
                            waitForUpOrCancellation(); pressed = false
                        }
                    }
                    .padding(14.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (pressed) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            q.correctOrder((0 until revealed).toList()).forEach { SymbolBadge(BlockColor.entries[colors[it]], 30.dp) }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(if (orderWasCorrect) tr("Die Reihe auf dem Pfeil-Feld ist KORREKT.", "The row on the arrow field is CORRECT.")
                             else tr("Die Reihe auf dem Pfeil-Feld ist FALSCH.", "The row on the arrow field is WRONG."),
                            style = Type.bodyBold, color = Color.White, textAlign = TextAlign.Center)
                    }
                } else Text(tr("Gedrückt halten zum Ansehen", "Press and hold to view"), style = Type.button, color = Color(0xFF2B2B3A))
            }
            Spacer(Modifier.height(22.dp))
            GlossyButton(tr("Ergebnis laut verkünden", "Announce the result"), enabled = seen && !pressed, color = Color.White, onClick = onDone)
        }
    }
}

/** Animated player-switch banner: avatar flies in. */
@Composable
fun PlayerSwitchBanner(player: Player, modifier: Modifier = Modifier) {
    val reduce = LocalReduceMotion.current
    val anim = LocalAnim.current
    val a = remember(player.id) { Animatable(if (reduce) 1f else 0f) }
    LaunchedEffect(player.id) { a.animateTo(1f, if (anim.rich) spring(0.45f, 220f * anim.s.speed) else spring(0.6f, 260f * anim.s.speed)) }
    val c = playerColor(player.color)
    Row(
        modifier.graphicsLayer {
            translationX = (1f - a.value) * -600f; alpha = a.value.coerceIn(0f, 1f)
            if (anim.rich) { rotationZ = (1f - a.value) * -8f; val sc = 0.85f + 0.15f * a.value; scaleX = sc; scaleY = sc }
        }
            .clip(RoundedCornerShape(22.dp)).background(c).padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ColorDot(lerp(c, Color.White, 0.3f), 28.dp, label = if (player.kind == PlayerKind.AI) "🤖" else player.name.take(1).uppercase())
        Spacer(Modifier.width(8.dp))
        Text(tr("${player.name} ist am Zug", "${player.name}'s turn"), style = Type.bodyBold, color = onPlayerColor(player.color))
    }
}

/**
 * Dramatic doubt reveal: darkening, spotlight on the control window, heartbeat, big text,
 * then the result. For the final doubt the result is only shown after the secret check.
 */
@Composable
fun DoubtDrama(doubter: Player, doubted: Player, orderWasCorrect: Boolean, final: Boolean, waitForPeek: Boolean, onPeekNeeded: () -> Unit, onDone: () -> Unit) {
    val p = LocalPalette.current
    val reduce = LocalReduceMotion.current
    val stage = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        stage.animateTo(1f, tween(if (reduce) 300 else 1200, easing = LinearEasing))
        if (waitForPeek) { onPeekNeeded(); return@LaunchedEffect }
        stage.animateTo(2f, tween(if (reduce) 200 else 450))
        delay(if (reduce) 900 else 1800)
        onDone()
    }
    val pulse = rememberInfiniteTransition(label = "spot").animateFloat(0.85f, 1.1f, infiniteRepeatable(tween(420), androidx.compose.animation.core.RepeatMode.Reverse), label = "p")
    val shake = if (!reduce && stage.value < 1f) sin(stage.value * 60f) * 10f * (1f - stage.value) else 0f
    Box(Modifier.fillMaxSize().clickable(remember { MutableInteractionSource() }, null) { if (stage.value >= 2f) onDone() }) {
        Canvas(Modifier.fillMaxSize()) {
            // spotlight (darkened screen with a light cone towards the control window area)
            drawRect(Color.Black.copy(alpha = 0.62f))
            val r = size.minDimension * 0.42f * (if (reduce) 1f else pulse.value)
            drawCircle(Brush.radialGradient(listOf(Color(0x66FFF2C0), Color.Transparent), center = Offset(size.width / 2, size.height * 0.42f), radius = r), r, Offset(size.width / 2, size.height * 0.42f))
        }
        Column(Modifier.align(Alignment.Center).padding(24.dp).graphicsLayer { translationX = shake }, horizontalAlignment = Alignment.CenterHorizontally) {
            Text(tr("„Ich hege Zweifel!“", "\"I have my doubts!\""), style = Type.title, color = Color.White, textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer { val s = 0.6f + 0.4f * stage.value.coerceAtMost(1f); scaleX = s; scaleY = s })
            Text("${doubter.name} ➜ ${doubted.name}", style = Type.bodyBold, color = Color.White.copy(alpha = 0.85f))
            Spacer(Modifier.height(18.dp))
            if (final && stage.value < 2f) {
                Text(tr("${doubted.name} prüft heimlich das Kontrollfenster …", "${doubted.name} secretly checks the control window …"), style = Type.body, color = Color.White, textAlign = TextAlign.Center)
            }
            if (stage.value >= 1.5f) {
                val good = !orderWasCorrect
                val col = if (good) p.good else p.bad
                Box(
                    Modifier.graphicsLayer { val s = (stage.value - 1f).coerceIn(0f, 1f); scaleX = 2f - s; scaleY = 2f - s; rotationZ = -6f }
                        .clip(RoundedCornerShape(16.dp)).background(col).padding(horizontal = 22.dp, vertical = 12.dp),
                ) {
                    Text((if (good) "✔ " else "✘ ") + if (good) tr("Gut gezweifelt!", "Well doubted!") else tr("Reihe war korrekt!", "The row was correct!"),
                        style = Type.subheading, color = Color.White)
                }
                Spacer(Modifier.height(14.dp))
                val line = if (good) {
                    if (final) tr("${doubter.name} +1 und darf jetzt neu sortieren (+1 bei Erfolg)", "${doubter.name} +1 and may re-sort now (+1 if correct)")
                    else tr("${doubter.name} +1 · ${doubted.name} geht leer aus", "${doubter.name} +1 · ${doubted.name} gets nothing")
                } else tr("${doubter.name} −1 · ${doubted.name} +2", "${doubter.name} −1 · ${doubted.name} +2")
                Text(line, style = Type.bodyBold, color = Color.White, textAlign = TextAlign.Center)
            }
        }
        if (stage.value >= 1.5f && !orderWasCorrect) Confetti(Modifier.fillMaxSize(), particles = 40)
    }
}

/** Card pulled out of the holder: correct order with values. */
@Composable
fun RoundSummary(
    q: Question, colors: List<Int>, roundNumber: Int, totalRounds: Int, roundPoints: List<Pair<Player, Int>>, onNext: () -> Unit, nextLabel: String,
    playerRow: List<Int> = emptyList(), autoSort: Boolean = false, sortAnimation: Boolean = true, stepMillis: Int = 380,
) {
    val p = LocalPalette.current
    val lang = LocalLang.current
    Box(Modifier.fillMaxSize()) {
        Scrim(0.6f) {
            Panel(Modifier.padding(16.dp).widthIn(max = 520.dp)) {
                Text(tr("Auflösung – Runde $roundNumber von $totalRounds", "Solution – round $roundNumber of $totalRounds"), style = Type.smallBold, color = p.accent3)
                Text(q.question.get(lang), style = Type.heading, color = p.onSurface)
                Text(q.from.get(lang) + " ➜ " + q.to.get(lang), style = Type.small, color = p.muted)
                Spacer(Modifier.height(8.dp))
                if (colors.size == 9 && playerRow.size >= 2) SortedRow(q, colors, playerRow, autoSort, sortAnimation, stepMillis)
                Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                    q.correctOrder(q.items.indices.toList()).forEachIndexed { rank, item ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("${rank + 1}.", style = Type.bodyBold, color = p.muted, modifier = Modifier.width(30.dp))
                            if (colors.size == 9) SymbolBadge(BlockColor.entries[colors[item]], 26.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(q.items[item].name.get(lang), style = Type.bodyBold, color = p.onSurface)
                                q.items[item].valueNote?.let { Text(it.get(lang), style = Type.tiny, color = p.muted) }
                            }
                            Text(Format.value(q, item, lang), style = Type.bodyBold, color = p.accent3)
                        }
                    }
                    if (roundPoints.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text(tr("Punkte in dieser Runde", "Points this round"), style = Type.smallBold, color = p.muted)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            roundPoints.forEach { (pl, pts) ->
                                Text("${pl.name}: ${if (pts > 0) "+" else ""}$pts", style = Type.bodyBold, color = if (pts > 0) p.good else if (pts < 0) p.bad else p.muted)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(tr("Quelle: ", "Source: ") + q.source.label() + if (q.verification == Question.VERIFICATION_NEEDS_REVIEW) tr(" (Werte noch nicht einzeln geprüft)", " (values not yet individually verified)") else "",
                    style = Type.tiny, color = p.muted)
                Spacer(Modifier.height(12.dp))
                GlossyButton(nextLabel, Modifier.fillMaxWidth(), onClick = onNext)
            }
        }
        if (roundPoints.any { it.second > 0 }) Confetti(Modifier.fillMaxSize(), particles = 30)
    }
}

/**
 * The row of blocks as it lay on the arrow field. With automatic sorting the blocks then glide one
 * after another into the correct order (the card is already revealed, so this decides nothing).
 */
@Composable
fun SortedRow(q: Question, colors: List<Int>, playerRow: List<Int>, autoSort: Boolean, sortAnimation: Boolean, stepMillis: Int) {
    val p = LocalPalette.current
    val anim = LocalAnim.current
    val order = remember(playerRow) { mutableStateListOf<Int>().apply { addAll(playerRow) } }
    val correct = remember(playerRow) { q.correctOrder(playerRow) }
    var done by remember(playerRow) { mutableStateOf(!autoSort) }
    LaunchedEffect(playerRow, autoSort) {
        if (!autoSort) return@LaunchedEffect
        delay(if (sortAnimation && anim.sorting) 600L else 0L)
        for ((item, idx) in SortPlanner.plan(playerRow, correct)) {
            order.remove(item); order.add(idx, item)
            if (sortAnimation && anim.sorting) delay(stepMillis.toLong())
        }
        done = true
    }
    val wasRight = q.isCorrect(playerRow)
    Text(
        when {
            wasRight -> tr("Eure Reihe war richtig!", "Your row was correct!")
            autoSort && !done -> tr("Eure Reihe – wird sortiert …", "Your row – sorting …")
            autoSort -> tr("Richtig sortiert:", "Sorted correctly:")
            else -> tr("Eure Reihe:", "Your row:")
        }, style = Type.smallBold, color = if (wasRight) p.good else p.muted,
    )
    BoxWithConstraints(Modifier.fillMaxWidth().height(44.dp)) {
        val slot = maxWidth / playerRow.size
        playerRow.forEach { item ->
            val x by animateDpAsState(slot * order.indexOf(item), if (sortAnimation && anim.sorting) spring(0.62f, 260f * anim.s.speed) else snap(), label = "sort$item")
            val moved = order.indexOf(item) != playerRow.indexOf(item)
            BlockView(BlockColor.entries[colors[item]], minOf(slot - 4.dp, 38.dp), Modifier.offset(x = x + 2.dp, y = if (moved && !done) (-4).dp else 0.dp), lifted = moved && !done)
        }
    }
    Spacer(Modifier.height(6.dp))
}

/** Award ceremony podium. */
@Composable
fun Podium(ranking: List<Triple<Int, Player, Int>>, modifier: Modifier = Modifier) {
    val reduce = LocalReduceMotion.current
    val rise = remember { Animatable(if (reduce) 1f else 0f) }
    LaunchedEffect(Unit) { rise.animateTo(1f, spring(0.7f, 120f)) }
    val top3 = ranking.take(3)
    val order = listOfNotNull(top3.getOrNull(1), top3.getOrNull(0), top3.getOrNull(2))
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
        order.forEach { (place, pl, score) ->
            val h = when (place) { 1 -> 110f; 2 -> 80f; else -> 60f }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(92.dp)) {
                if (place == 1) Text("🏆", fontSize = 34.sp)
                ColorDot(playerColor(pl.color), 40.dp, label = pl.name.take(1).uppercase())
                Text(pl.name, style = Type.smallBold, color = LocalPalette.current.onSurface, maxLines = 1)
                Text("$score", style = Type.heading, color = LocalPalette.current.accent3)
                Box(
                    Modifier.width(84.dp).height((h * rise.value).dp).clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                        .background(Brush.verticalGradient(listOf(lerp(playerColor(pl.color), Color.White, 0.3f), playerColor(pl.color)))),
                    contentAlignment = Alignment.TopCenter,
                ) { Text("$place", style = Type.title, color = Color.White) }
            }
        }
    }
}

/**
 * Celebration particles, styled per design world: colourful confetti (Party), soft glowing bokeh
 * (Glass) or black/white squares with a red accent (Minimal). Count follows the animation level;
 * nothing is drawn when particles are switched off.
 */
@Composable
fun Confetti(modifier: Modifier = Modifier, particles: Int = 90) {
    val anim = LocalAnim.current
    val look = LocalLook.current
    val p = LocalPalette.current
    val n = anim.particleCount(particles)
    if (n == 0) return
    val t = rememberInfiniteTransition(label = "confetti")
    val time by t.animateFloat(0f, 1f, infiniteRepeatable(tween((4000 / anim.s.speed).toInt(), easing = LinearEasing)), label = "t")
    val parts = remember(n) {
        val r = Random(42)
        List(n) { floatArrayOf(r.nextFloat(), r.nextFloat(), 0.4f + r.nextFloat() * 0.8f, r.nextFloat() * 6.28f, r.nextInt(6).toFloat()) }
    }
    val colors = when (look.style) {
        DesignStyle.PARTY -> listOf(Color(0xFFFF5A5F), Color(0xFFFFC93C), Color(0xFF2EC4B6), Color(0xFF3FA7FF), Color(0xFF8E6CFF), Color(0xFFFF6FC8))
        DesignStyle.GLASS -> listOf(Color.White, p.accent, Color.White, lerp(p.accent, Color.White, 0.5f), Color.White, p.glow2)
        DesignStyle.MINIMAL -> listOf(p.onSurface, p.onSurface, p.muted, p.onSurface, p.accent2, p.muted)
    }
    Canvas(modifier.fillMaxSize()) {
        parts.forEach { pt ->
            when (look.style) {
                DesignStyle.GLASS -> { // rising soft bubbles of light
                    val y = size.height * 1.05f - ((pt[1] + time * pt[2] * 0.6f) % 1f) * size.height * 1.1f
                    val x = pt[0] * size.width + sin(time * 6.28f + pt[3]) * 18f
                    val rr = (6f + pt[2] * 14f) * density / 2f
                    drawCircle(Brush.radialGradient(listOf(colors[pt[4].toInt()].copy(alpha = 0.55f), Color.Transparent), Offset(x, y), rr * 1.8f), rr * 1.8f, Offset(x, y))
                }
                DesignStyle.MINIMAL -> { // straight falling dots and squares
                    val y = ((pt[1] + time * pt[2]) % 1f) * size.height * 1.1f - size.height * 0.05f
                    val x = pt[0] * size.width
                    val sz = 3f * density
                    if (pt[4].toInt() % 2 == 0) drawCircle(colors[pt[4].toInt()], sz, Offset(x, y)) else drawRect(colors[pt[4].toInt()], Offset(x - sz, y - sz), Size(sz * 2, sz * 2))
                }
                DesignStyle.PARTY -> {
                    val y = ((pt[1] + time * pt[2]) % 1f) * size.height * 1.1f - size.height * 0.05f
                    val x = pt[0] * size.width + sin(time * 6.28f * 2 + pt[3]) * 30f
                    rotate(time * 720f * pt[2] + pt[3] * 57f, Offset(x, y)) { drawRect(colors[pt[4].toInt()], Offset(x - 6f, y - 3f), Size(12f, 6f)) }
                }
            }
        }
    }
}

/** Defeat: the heading sinks and wobbles while grey drops fall (setting "Siegereffekte"). */
@Composable
fun DefeatEffect(modifier: Modifier = Modifier) {
    val anim = LocalAnim.current
    val p = LocalPalette.current
    if (!anim.victory || anim.reduced) return
    val t = rememberInfiniteTransition(label = "defeat")
    val time by t.animateFloat(0f, 1f, infiniteRepeatable(tween((5000 / anim.s.speed).toInt(), easing = LinearEasing)), label = "t")
    val drops = remember { val r = Random(9); List(anim.particleCount(30).coerceAtLeast(12)) { floatArrayOf(r.nextFloat(), r.nextFloat(), 0.5f + r.nextFloat()) } }
    Canvas(modifier.fillMaxSize()) {
        drops.forEach { d ->
            val y = ((d[1] + time * d[2]) % 1f) * size.height
            drawLine(p.muted.copy(alpha = 0.35f), Offset(d[0] * size.width, y), Offset(d[0] * size.width, y + 14f * density), 2f * density)
        }
    }
}

/** Floating "+2" / "−1" label that flies towards the player tile. */
@Composable
fun ScorePop(delta: Int, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    val a = remember { Animatable(0f) }
    val anim = LocalAnim.current
    LaunchedEffect(Unit) { a.animateTo(1f, tween(anim.ms(1300))) }
    Box(modifier) {
        // sparkles around big gains (RICH and MAX)
        if (anim.rich && delta > 0 && anim.particles) Canvas(Modifier.size(60.dp).align(Alignment.Center)) {
            for (k in 0 until 8) {
                val ang = k * 0.785f
                val r = size.minDimension * (0.2f + 0.45f * a.value)
                drawCircle(p.good.copy(alpha = (1f - a.value)), 3f * density * (1f - a.value) + 1f, center + Offset(cos(ang) * r, sin(ang) * r))
            }
        }
        Text((if (delta > 0) "+" else "") + delta, style = Type.title, color = if (delta >= 0) p.good else p.bad,
            modifier = Modifier.align(Alignment.Center).graphicsLayer {
                // arc: up and slightly sideways, then fade
                translationY = 80f * (1f - a.value) - 30f - (if (anim.rich) 40f * sin(a.value * 3.14f) else 0f)
                translationX = if (anim.rich) 18f * a.value else 0f
                alpha = 1f - a.value * a.value; scaleX = 1.4f - 0.4f * a.value; scaleY = 1.4f - 0.4f * a.value
            })
    }
}

/** Speech bubble of a computer player. */
@Composable
fun SpeechBubble(player: Player, avatar: String, text: String, modifier: Modifier = Modifier) {
    val a = remember { Animatable(0f) }
    LaunchedEffect(text) { a.snapTo(0f); a.animateTo(1f, spring(0.5f, 300f)) }
    Row(
        modifier.graphicsLayer { scaleX = a.value; scaleY = a.value }.clip(RoundedCornerShape(18.dp)).background(Color.White).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(28.dp).clip(CircleShape).background(playerColor(player.color)), contentAlignment = Alignment.Center) { Text(avatar, fontSize = 16.sp) }
        Spacer(Modifier.width(8.dp))
        Text(text, style = Type.bodyBold, color = Color(0xFF2B2B3A))
    }
}
