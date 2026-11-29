package de.schaetzit.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import de.schaetzit.app.ui.theme.LocalPalette
import de.schaetzit.app.ui.theme.LocalReduceMotion
import de.schaetzit.app.ui.theme.Type
import de.schaetzit.core.model.BlockColor
import de.schaetzit.core.model.BlockSymbol
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** Background: warm cream (light) or petrol felt (dark) with soft, slowly moving light spots. */
@Composable
fun AppBackground(content: @Composable BoxScope.() -> Unit) {
    val p = LocalPalette.current
    val reduce = LocalReduceMotion.current
    val t = rememberInfiniteTransition(label = "bg")
    val phase by t.animateFloat(0f, 1f, infiniteRepeatable(tween(16000, easing = LinearEasing)), label = "phase")
    val ph = if (reduce) 0.2f else phase
    // Felt texture: fixed pseudo-random fibres (computed once, no allocation while drawing).
    val fibres = remember { val r = Random(7); FloatArray(900) { r.nextFloat() } }
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(p.bgTop, p.bgBottom)))
            .drawBehind {
                val a = ph * 2 * PI.toFloat()
                val c1 = Offset(size.width * (0.2f + 0.08f * cos(a)), size.height * (0.12f + 0.04f * sin(a)))
                drawCircle(Brush.radialGradient(listOf(p.glow1.copy(alpha = 0.30f), Color.Transparent), center = c1, radius = size.width * 0.8f), size.width * 0.8f, c1)
                val c2 = Offset(size.width * (0.85f - 0.08f * sin(a)), size.height * (0.82f + 0.04f * cos(a)))
                drawCircle(Brush.radialGradient(listOf(p.glow2.copy(alpha = 0.22f), Color.Transparent), center = c2, radius = size.width * 0.9f), size.width * 0.9f, c2)
                val fibre = if (p.dark) Color.White.copy(alpha = 0.035f) else Color(0xFF8A5A2B).copy(alpha = 0.04f)
                for (i in 0 until 300) {
                    val x = fibres[i * 3] * size.width
                    val y = fibres[i * 3 + 1] * size.height
                    val ang = fibres[i * 3 + 2] * 6.28f
                    drawLine(fibre, Offset(x, y), Offset(x + cos(ang) * 14f, y + sin(ang) * 14f), 1.5f)
                }
            },
        content = content,
    )
}

/** Plastic 3D button with depth, sheen and press animation (min. 48 dp touch target). */
@Composable
fun GlossyButton(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = LocalPalette.current.accent,
    textColor: Color = Color(0xFF2B2B3A),
    icon: ImageVector? = null,
    enabled: Boolean = true,
    height: Dp = 56.dp,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val depth by animateFloatAsState(if (pressed) 1f else 5f, spring(stiffness = Spring.StiffnessHigh), label = "depth")
    val c = if (enabled) color else Color(0xFF9C97A8)
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier
            .heightIn(min = maxOf(height, 48.dp))
            .alpha(if (enabled) 1f else 0.6f)
            .clickable(interaction, null, enabled = enabled, role = Role.Button, onClick = onClick),
    ) {
        Box(Modifier.matchParentSize().offset(y = 5.dp).clip(shape).background(lerp(c, Color.Black, 0.32f)))
        Box(
            Modifier
                .matchParentSize()
                .offset(y = (5f - depth).dp)
                .shadow(if (pressed) 2.dp else 8.dp, shape, ambientColor = c, spotColor = c)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(lerp(c, Color.White, 0.28f), c, lerp(c, Color.Black, 0.08f))))
                .drawBehind {
                    drawRoundRect(
                        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0f)), endY = size.height * 0.55f),
                        topLeft = Offset(size.width * 0.05f, size.height * 0.08f), size = Size(size.width * 0.9f, size.height * 0.40f),
                        cornerRadius = CornerRadius(size.height * 0.25f),
                    )
                },
        )
        Row(
            Modifier.align(Alignment.Center).heightIn(min = height).offset(y = (5f - depth).dp).padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) { Icon(icon, null, tint = textColor, modifier = Modifier.size(22.dp)); Spacer(Modifier.width(10.dp)) }
            Text(text, style = Type.button, color = textColor, textAlign = TextAlign.Center)
        }
    }
}

/** Rounded card panel. */
@Composable
fun Panel(modifier: Modifier = Modifier, padding: Dp = 18.dp, content: @Composable ColumnScope.() -> Unit) {
    val p = LocalPalette.current
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier
            .shadow(10.dp, shape, ambientColor = Color.Black.copy(alpha = 0.3f))
            .clip(shape)
            .background(Brush.verticalGradient(listOf(p.surfaceHi, p.surface)))
            .border(1.dp, Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.6f), Color.White.copy(alpha = 0.04f))), shape)
            .padding(padding),
        content = content,
    )
}

@Composable
fun ChoiceChip(text: String, selected: Boolean, modifier: Modifier = Modifier, color: Color = LocalPalette.current.accent3, enabled: Boolean = true, onClick: () -> Unit) {
    val p = LocalPalette.current
    val scale by animateFloatAsState(if (selected) 1.03f else 1f, label = "chip")
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier
            .scale(scale)
            .heightIn(min = 48.dp)
            .alpha(if (enabled) 1f else 0.5f)
            .clip(shape)
            .background(if (selected) Brush.verticalGradient(listOf(lerp(color, Color.White, 0.2f), color)) else Brush.verticalGradient(listOf(p.surfaceHi, p.surface)))
            .border(1.5.dp, if (selected) Color.White.copy(alpha = 0.6f) else p.muted.copy(alpha = 0.35f), shape)
            .clickable(enabled = enabled, role = Role.Checkbox, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = Type.bodyBold, color = if (selected) Color.White else p.onSurface, textAlign = TextAlign.Center)
    }
}

/** Round colour dot / player avatar. */
@Composable
fun ColorDot(color: Color, size: Dp = 28.dp, selected: Boolean = false, label: String? = null, description: String? = null, onClick: (() -> Unit)? = null) {
    val s by animateFloatAsState(if (selected) 1.15f else 1f, label = "dot")
    Box(
        Modifier
            .size(if (onClick != null) maxOf(size, 48.dp) else size),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(size)
                .scale(s)
                .shadow(if (selected) 8.dp else 3.dp, CircleShape, spotColor = color)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(lerp(color, Color.White, 0.45f), color, lerp(color, Color.Black, 0.2f)), center = Offset(size.value * 0.9f, size.value * 0.8f)))
                .border(if (selected) 3.dp else 0.dp, Color.White, CircleShape)
                .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
                .then(if (description != null) Modifier.semantics { contentDescription = description } else Modifier),
            contentAlignment = Alignment.Center,
        ) {
            if (label != null) Text(label, style = Type.smallBold, color = Color.White)
        }
    }
}

@Composable
fun StepIndicator(count: Int, current: Int, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
        repeat(count) { i ->
            val w by animateFloatAsState(if (i == current) 26f else 9f, label = "step")
            Box(Modifier.height(9.dp).width(w.dp).clip(CircleShape).background(if (i <= current) p.accent else p.muted.copy(alpha = 0.35f)))
        }
    }
}

@Composable
fun ScreenTitle(text: String, modifier: Modifier = Modifier) = Text(text, style = Type.title, color = LocalPalette.current.onSurface, modifier = modifier)

@Composable
fun IconCircleButton(icon: ImageVector, contentDescription: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val p = LocalPalette.current
    Box(
        modifier.size(48.dp).shadow(6.dp, CircleShape).clip(CircleShape)
            .background(Brush.verticalGradient(listOf(p.surfaceHi, p.surface)))
            .clickable(onClick = onClick, role = Role.Button),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, contentDescription, tint = p.onSurface) }
}

fun blockColor(c: BlockColor) = Color(c.argb)

/** Draws the symbol of a block (double coding for colour-blind players). */
fun DrawScope.drawBlockSymbol(symbol: BlockSymbol, color: Color, center: Offset, r: Float) {
    val stroke = Stroke(width = r * 0.30f)
    when (symbol) {
        BlockSymbol.CIRCLE -> drawCircle(color, r * 0.78f, center, style = stroke)
        BlockSymbol.TRIANGLE -> drawPath(Path().apply {
            moveTo(center.x, center.y - r * 0.85f); lineTo(center.x + r * 0.85f, center.y + r * 0.65f); lineTo(center.x - r * 0.85f, center.y + r * 0.65f); close()
        }, color, style = stroke)
        BlockSymbol.DIAMOND -> drawPath(Path().apply {
            moveTo(center.x, center.y - r * 0.92f); lineTo(center.x + r * 0.72f, center.y); lineTo(center.x, center.y + r * 0.92f); lineTo(center.x - r * 0.72f, center.y); close()
        }, color, style = stroke)
        BlockSymbol.STAR -> drawPath(Path().apply {
            for (k in 0 until 10) {
                val rr = if (k % 2 == 0) r * 0.95f else r * 0.42f
                val a = -PI / 2 + k * PI / 5
                val x = center.x + rr * cos(a).toFloat(); val y = center.y + rr * sin(a).toFloat()
                if (k == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }, color)
        BlockSymbol.HEART -> drawPath(Path().apply {
            moveTo(center.x, center.y + r * 0.8f)
            cubicTo(center.x - r * 1.3f, center.y - r * 0.1f, center.x - r * 0.6f, center.y - r * 1.1f, center.x, center.y - r * 0.4f)
            cubicTo(center.x + r * 0.6f, center.y - r * 1.1f, center.x + r * 1.3f, center.y - r * 0.1f, center.x, center.y + r * 0.8f)
            close()
        }, color)
        BlockSymbol.DROP -> drawPath(Path().apply {
            moveTo(center.x, center.y - r * 0.95f)
            cubicTo(center.x + r * 0.2f, center.y - r * 0.5f, center.x + r * 0.8f, center.y, center.x + r * 0.7f, center.y + r * 0.35f)
            cubicTo(center.x + r * 0.6f, center.y + r * 0.95f, center.x - r * 0.6f, center.y + r * 0.95f, center.x - r * 0.7f, center.y + r * 0.35f)
            cubicTo(center.x - r * 0.8f, center.y, center.x - r * 0.2f, center.y - r * 0.5f, center.x, center.y - r * 0.95f)
            close()
        }, color)
        BlockSymbol.MOON -> {
            val outer = Path().apply { addOval(androidx.compose.ui.geometry.Rect(center.x - r * 0.88f, center.y - r * 0.88f, center.x + r * 0.88f, center.y + r * 0.88f)) }
            val cut = Path().apply { addOval(androidx.compose.ui.geometry.Rect(center.x - r * 0.35f, center.y - r * 1.05f, center.x + r * 1.15f, center.y + r * 0.55f)) }
            drawPath(Path.combine(androidx.compose.ui.graphics.PathOperation.Difference, outer, cut), color)
        }
        BlockSymbol.BOLT -> drawPath(Path().apply {
            moveTo(center.x + r * 0.15f, center.y - r * 0.95f); lineTo(center.x - r * 0.6f, center.y + r * 0.12f); lineTo(center.x - r * 0.02f, center.y + r * 0.12f)
            lineTo(center.x - r * 0.2f, center.y + r * 0.95f); lineTo(center.x + r * 0.62f, center.y - r * 0.18f); lineTo(center.x + r * 0.05f, center.y - r * 0.18f); close()
        }, color)
        BlockSymbol.LEAF -> {
            drawPath(Path().apply {
                moveTo(center.x - r * 0.8f, center.y + r * 0.8f)
                cubicTo(center.x - r * 0.9f, center.y - r * 0.5f, center.x + r * 0.2f, center.y - r * 1.0f, center.x + r * 0.85f, center.y - r * 0.85f)
                cubicTo(center.x + r * 0.95f, center.y + r * 0.1f, center.x + r * 0.1f, center.y + r * 0.95f, center.x - r * 0.8f, center.y + r * 0.8f)
                close()
            }, color)
            drawLine(Color(0x66000000), Offset(center.x - r * 0.75f, center.y + r * 0.75f), Offset(center.x + r * 0.5f, center.y - r * 0.5f), r * 0.12f)
        }
    }
}

/** A plastic 3D block with symbol: base, side face, gloss, soft shadow (light from top left). */
@Composable
fun BlockView(color: BlockColor, size: Dp, modifier: Modifier = Modifier, lifted: Boolean = false, glow: Boolean = false) {
    val base = blockColor(color)
    val reduce = LocalReduceMotion.current
    val t = rememberInfiniteTransition(label = "glow")
    val pulse by t.animateFloat(0.3f, 1f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "pulse")
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val depth = h * 0.14f
        val lift = if (lifted) h * 0.08f else 0f
        if (glow) drawRoundRect(Color.White.copy(alpha = if (reduce) 0.6f else 0.3f + 0.45f * pulse), Offset(-w * 0.08f, -h * 0.08f - lift), Size(w * 1.16f, h * 1.16f), CornerRadius(w * 0.26f))
        drawRoundRect(Color.Black.copy(alpha = if (lifted) 0.18f else 0.30f), Offset(w * 0.08f + lift, h * 0.12f + lift * 2.5f), Size(w * 0.94f, h * 0.9f), CornerRadius(w * 0.2f))
        drawRoundRect(lerp(base, Color.Black, 0.35f), Offset(0f, depth - lift), Size(w, h - depth), CornerRadius(w * 0.2f))
        drawRoundRect(Brush.linearGradient(listOf(lerp(base, Color.White, 0.35f), base, lerp(base, Color.Black, 0.1f)), Offset(0f, -lift), Offset(w, h - depth - lift)),
            Offset(0f, -lift), Size(w, h - depth), CornerRadius(w * 0.2f))
        drawRoundRect(Color.White.copy(alpha = 0.38f), Offset(w * 0.1f, h * 0.06f - lift), Size(w * 0.8f, h * 0.18f), CornerRadius(w * 0.12f))
        drawBlockSymbol(color.symbol, Color.White.copy(alpha = 0.96f), Offset(w / 2, (h - depth) / 2 - lift + h * 0.02f), w * 0.22f)
    }
}

/** Small symbol badge used on cards and in the control window. */
@Composable
fun SymbolBadge(color: BlockColor, size: Dp, modifier: Modifier = Modifier) {
    val c = blockColor(color)
    Canvas(modifier.size(size)) {
        drawRoundRect(Brush.verticalGradient(listOf(lerp(c, Color.White, 0.25f), c)), cornerRadius = CornerRadius(this.size.width * 0.25f))
        drawBlockSymbol(color.symbol, Color.White, Offset(this.size.width / 2, this.size.height / 2), this.size.width * 0.28f)
    }
}

@Composable
fun LabeledSwitchRow(label: String, checked: Boolean, sub: String? = null, onChange: (Boolean) -> Unit) {
    val p = LocalPalette.current
    Row(
        Modifier.fillMaxWidth().heightIn(min = 52.dp).clickable(role = Role.Switch) { onChange(!checked) }.padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, style = Type.bodyBold, color = p.onSurface)
            if (sub != null) Text(sub, style = Type.small, color = p.muted)
        }
        val x by animateFloatAsState(if (checked) 1f else 0f, label = "sw")
        Box(Modifier.width(54.dp).height(32.dp).clip(CircleShape).background(lerp(p.muted.copy(alpha = 0.4f), p.good, x)).padding(4.dp)) {
            Box(Modifier.offset(x = (22 * x).dp).size(24.dp).shadow(3.dp, CircleShape).clip(CircleShape).background(Color.White))
        }
    }
}
