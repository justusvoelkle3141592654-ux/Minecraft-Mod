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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.schaetzit.app.ui.components.ColorDot
import de.schaetzit.app.ui.components.GlossyButton
import de.schaetzit.app.ui.components.Panel
import de.schaetzit.app.ui.components.SymbolBadge
import de.schaetzit.app.ui.theme.LocalLang
import de.schaetzit.app.ui.theme.LocalPalette
import de.schaetzit.app.ui.theme.LocalReduceMotion
import de.schaetzit.app.ui.theme.Type
import de.schaetzit.app.ui.theme.playerColor
import de.schaetzit.app.ui.theme.tr
import de.schaetzit.core.BlockColor
import de.schaetzit.core.Player
import de.schaetzit.core.Question
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** Full screen dimmer that swallows touches. */
@Composable
fun Scrim(alpha: Float = 0.6f, onTap: (() -> Unit)? = null, content: @Composable () -> Unit) {
    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = alpha))
            .clickable(remember { MutableInteractionSource() }, null) { onTap?.invoke() },
        contentAlignment = Alignment.Center,
    ) { content() }
}

/** "Pass the device" curtain between human players on one device. */
@Composable
fun PassDeviceCurtain(player: Player, onReady: () -> Unit) {
    val c = playerColor(player.color)
    val reduce = LocalReduceMotion.current
    val anim = remember { Animatable(if (reduce) 1f else 0f) }
    LaunchedEffect(Unit) { anim.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = 200f)) }
    Box(
        Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(c, androidx.compose.ui.graphics.lerp(c, Color.Black, 0.55f))))
            .clickable(remember { MutableInteractionSource() }, null) { },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier.padding(24.dp).graphicsLayer { scaleX = 0.7f + 0.3f * anim.value; scaleY = 0.7f + 0.3f * anim.value; alpha = anim.value },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("📱➜", fontSize = 56.sp)
            Spacer(Modifier.height(12.dp))
            Text(tr("Gib das Gerät weiter an", "Pass the device to"), style = Type.heading, color = Color.White, textAlign = TextAlign.Center)
            Text(player.name, style = Type.hero, color = Color.White, textAlign = TextAlign.Center)
            Spacer(Modifier.height(28.dp))
            GlossyButton(tr("Ich bin ${player.name} – los!", "I'm ${player.name} – let's go!"), color = Color.White, onClick = onReady)
        }
    }
}

/** Turn banner that slides in when the active player changes. */
@Composable
fun TurnBanner(player: Player, text: String, modifier: Modifier = Modifier) {
    val c = playerColor(player.color)
    Row(
        modifier.clip(RoundedCornerShape(20.dp)).background(c).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, style = Type.bodyBold, color = Color.White)
    }
}

/** Dramatic doubt reveal. */
@Composable
fun DoubtDrama(doubter: Player, doubted: Player, orderWasCorrect: Boolean, final: Boolean, onDone: () -> Unit) {
    val p = LocalPalette.current
    val reduce = LocalReduceMotion.current
    val stage = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        stage.animateTo(1f, tween(if (reduce) 300 else 1100, easing = LinearEasing))
        stage.animateTo(2f, tween(if (reduce) 200 else 450))
        kotlinx.coroutines.delay(if (reduce) 900 else 1700)
        onDone()
    }
    val shake = if (!reduce && stage.value < 1f) sin(stage.value * 60f) * 10f * (1f - stage.value) else 0f
    Scrim(0.55f, onTap = onDone) {
        Column(
            Modifier.padding(24.dp).graphicsLayer { translationX = shake },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                tr("„Ich hege Zweifel!“", "\"I have my doubts!\""),
                style = Type.title, color = Color.White, textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer { val s = 0.6f + 0.4f * stage.value.coerceAtMost(1f); scaleX = s; scaleY = s },
            )
            Text("${doubter.name} ➜ ${doubted.name}", style = Type.bodyBold, color = Color.White.copy(alpha = 0.8f))
            Spacer(Modifier.height(18.dp))
            if (final && stage.value < 2f) {
                Text(tr("${doubted.name} prüft heimlich das Kontrollfenster …", "${doubted.name} secretly checks the control window …"),
                    style = Type.body, color = Color.White, textAlign = TextAlign.Center)
            }
            if (stage.value >= 1.5f) {
                val good = !orderWasCorrect
                val col = if (good) p.good else p.bad
                Box(
                    Modifier.graphicsLayer { val s = (stage.value - 1f).coerceIn(0f, 1f); scaleX = 2f - s; scaleY = 2f - s; rotationZ = -8f }
                        .clip(RoundedCornerShape(16.dp)).background(col).padding(horizontal = 22.dp, vertical = 12.dp),
                ) {
                    Text(
                        if (good) tr("FALSCH SORTIERT!", "WRONG ORDER!") else tr("KORREKT SORTIERT!", "ORDER IS CORRECT!"),
                        style = Type.title, color = Color.White,
                    )
                }
                Spacer(Modifier.height(14.dp))
                val line = if (good) {
                    if (final) tr("${doubter.name} +1 und darf jetzt neu sortieren (+1 bei Erfolg)", "${doubter.name} +1 and may re-sort now (+1 if correct)")
                    else tr("${doubter.name} +1 · ${doubted.name} geht leer aus", "${doubter.name} +1 · ${doubted.name} gets nothing")
                } else tr("${doubter.name} −1 · ${doubted.name} +2", "${doubter.name} −1 · ${doubted.name} +2")
                Text(line, style = Type.bodyBold, color = Color.White, textAlign = TextAlign.Center)
            }
        }
    }
}

/** Card pulled out of the holder: shows the correct order with values. */
@Composable
fun RoundSummary(q: Question, colors: List<Int>, roundNumber: Int, totalRounds: Int, onNext: () -> Unit, nextLabel: String) {
    val p = LocalPalette.current
    val lang = LocalLang.current
    Scrim(0.6f) {
        Panel(Modifier.padding(16.dp).widthIn(max = 520.dp)) {
            Text(tr("Auflösung – Runde $roundNumber von $totalRounds", "Solution – round $roundNumber of $totalRounds"), style = Type.smallBold, color = p.accent)
            Text(q.question.get(lang), style = Type.heading, color = p.onSurface)
            Text(q.from.get(lang) + " ➜ " + q.to.get(lang), style = Type.small, color = p.muted)
            Spacer(Modifier.height(10.dp))
            Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                q.correctOrder(q.items.indices.toList()).forEachIndexed { rank, item ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("${rank + 1}.", style = Type.bodyBold, color = p.muted, modifier = Modifier.width(28.dp))
                        if (colors.size == 9) SymbolBadge(BlockColor.entries[colors[item]], 26.dp)
                        Spacer(Modifier.width(10.dp))
                        Text(q.items[item].name.get(lang), style = Type.bodyBold, color = p.onSurface, modifier = Modifier.weight(1f))
                        Text(Format.value(q, item, lang), style = Type.bodyBold, color = p.accent3)
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(tr("Quelle: ", "Source: ") + q.source, style = Type.small, color = p.muted)
            Spacer(Modifier.height(14.dp))
            GlossyButton(nextLabel, Modifier.fillMaxWidth(), onClick = onNext)
        }
    }
}

/** Confetti particles. */
@Composable
fun Confetti(modifier: Modifier = Modifier) {
    if (LocalReduceMotion.current) return
    val t = rememberInfiniteTransition(label = "confetti")
    val time by t.animateFloat(0f, 1f, infiniteRepeatable(tween(4000, easing = LinearEasing)), label = "t")
    val parts = remember {
        val r = Random(42)
        List(90) { floatArrayOf(r.nextFloat(), r.nextFloat(), 0.4f + r.nextFloat() * 0.8f, r.nextFloat() * 6.28f, r.nextInt(6).toFloat()) }
    }
    val colors = listOf(Color(0xFFFF5A5F), Color(0xFFFFC93C), Color(0xFF2BD9A6), Color(0xFF3FA9FF), Color(0xFF9B5DE5), Color(0xFFFF6FC8))
    Canvas(modifier.fillMaxSize()) {
        parts.forEach { pt ->
            val y = ((pt[1] + time * pt[2]) % 1f) * size.height * 1.1f - size.height * 0.05f
            val x = pt[0] * size.width + sin(time * 6.28f * 2 + pt[3]) * 30f
            rotate(time * 720f * pt[2] + pt[3] * 57f, Offset(x, y)) {
                drawRect(colors[pt[4].toInt()], Offset(x - 6f, y - 3f), Size(12f, 6f))
            }
        }
    }
}

/** Floating "+2" / "−1" label. */
@Composable
fun ScorePop(delta: Int, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    val a = remember { Animatable(0f) }
    LaunchedEffect(Unit) { a.animateTo(1f, tween(1300)) }
    Text(
        (if (delta > 0) "+" else "") + delta,
        style = Type.title, color = if (delta >= 0) p.good else p.bad,
        modifier = modifier.graphicsLayer { translationY = -60f * a.value; alpha = 1f - a.value * a.value; scaleX = 1f + 0.3f * a.value; scaleY = 1f + 0.3f * a.value },
    )
}

/** Speech bubble of a computer player. */
@Composable
fun SpeechBubble(player: Player, text: String, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    val a = remember { Animatable(0f) }
    LaunchedEffect(text) { a.snapTo(0f); a.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 300f)) }
    Row(
        modifier.graphicsLayer { scaleX = a.value; scaleY = a.value }
            .clip(RoundedCornerShape(18.dp)).background(Color.White).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ColorDot(playerColor(player.color), 22.dp, label = player.name.take(1))
        Spacer(Modifier.width(8.dp))
        Text(text, style = Type.bodyBold, color = Color(0xFF231A47))
    }
}
