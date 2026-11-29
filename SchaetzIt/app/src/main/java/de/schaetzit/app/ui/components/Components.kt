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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import de.schaetzit.app.ui.theme.LocalPalette
import de.schaetzit.app.ui.theme.LocalReduceMotion
import de.schaetzit.app.ui.theme.Type
import de.schaetzit.core.BlockColor
import de.schaetzit.core.BlockSymbol
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Background with soft animated colour glows. */
@Composable
fun AppBackground(content: @Composable BoxScope.() -> Unit) {
    val p = LocalPalette.current
    val reduce = LocalReduceMotion.current
    val t = rememberInfiniteTransition(label = "bg")
    val phase by t.animateFloat(0f, 1f, infiniteRepeatable(tween(14000, easing = LinearEasing)), label = "phase")
    val ph = if (reduce) 0.2f else phase
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(p.bgTop, p.bgBottom)))
            .drawBehind {
                val a = ph * 2 * PI.toFloat()
                drawCircle(
                    Brush.radialGradient(listOf(p.glow1.copy(alpha = if (p.dark) 0.35f else 0.45f), Color.Transparent),
                        center = Offset(size.width * (0.2f + 0.1f * cos(a)), size.height * (0.15f + 0.05f * sin(a))), radius = size.width * 0.8f),
                    radius = size.width * 0.8f,
                    center = Offset(size.width * (0.2f + 0.1f * cos(a)), size.height * (0.15f + 0.05f * sin(a))),
                )
                drawCircle(
                    Brush.radialGradient(listOf(p.glow2.copy(alpha = if (p.dark) 0.28f else 0.4f), Color.Transparent),
                        center = Offset(size.width * (0.85f - 0.1f * sin(a)), size.height * (0.8f + 0.05f * cos(a))), radius = size.width * 0.9f),
                    radius = size.width * 0.9f,
                    center = Offset(size.width * (0.85f - 0.1f * sin(a)), size.height * (0.8f + 0.05f * cos(a))),
                )
            },
        content = content,
    )
}

/** Plastic 3D button with depth, sheen and press animation. */
@Composable
fun GlossyButton(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = LocalPalette.current.accent,
    textColor: Color = Color(0xFF231A47),
    icon: ImageVector? = null,
    enabled: Boolean = true,
    height: Dp = 56.dp,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val depth by animateFloatAsState(if (pressed) 1f else 5f, spring(stiffness = Spring.StiffnessHigh), label = "depth")
    val c = if (enabled) color else Color(0xFF8C86A8)
    val shape = RoundedCornerShape(height / 2)
    Box(
        modifier
            .heightIn(min = height)
            .alpha(if (enabled) 1f else 0.6f)
            .clickable(interaction, null, enabled = enabled, role = Role.Button, onClick = onClick),
    ) {
        // depth (darker base)
        Box(Modifier.matchParentSize().offset(y = 5.dp).clip(shape).background(lerp(c, Color.Black, 0.35f)))
        Box(
            Modifier
                .matchParentSize()
                .offset(y = (5f - depth).dp)
                .shadow(if (pressed) 2.dp else 8.dp, shape, ambientColor = c, spotColor = c)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(lerp(c, Color.White, 0.25f), c, lerp(c, Color.Black, 0.08f))))
                .drawBehind {
                    // glossy highlight
                    drawRoundRect(
                        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0f)), endY = size.height * 0.55f),
                        topLeft = Offset(size.width * 0.06f, size.height * 0.08f),
                        size = Size(size.width * 0.88f, size.height * 0.42f),
                        cornerRadius = CornerRadius(size.height * 0.3f),
                    )
                },
        )
        Row(
            Modifier.align(Alignment.Center).heightIn(min = height).offset(y = (5f - depth).dp).padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(icon, null, tint = textColor, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(10.dp))
            }
            Text(text, style = Type.button, color = textColor, textAlign = TextAlign.Center)
        }
    }
}

/** Rounded glassy panel. */
@Composable
fun Panel(modifier: Modifier = Modifier, padding: Dp = 18.dp, content: @Composable ColumnScope.() -> Unit) {
    val p = LocalPalette.current
    val shape = RoundedCornerShape(26.dp)
    Column(
        modifier
            .shadow(14.dp, shape, ambientColor = Color.Black.copy(alpha = 0.4f))
            .clip(shape)
            .background(Brush.verticalGradient(listOf(p.surfaceHi, p.surface)))
            .border(1.dp, Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.35f), Color.White.copy(alpha = 0.02f))), shape)
            .padding(padding),
        content = content,
    )
}

@Composable
fun ChoiceChip(text: String, selected: Boolean, modifier: Modifier = Modifier, color: Color = LocalPalette.current.accent3, onClick: () -> Unit) {
    val p = LocalPalette.current
    val scale by animateFloatAsState(if (selected) 1.04f else 1f, label = "chip")
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier
            .scale(scale)
            .heightIn(min = 44.dp)
            .clip(shape)
            .background(if (selected) Brush.verticalGradient(listOf(lerp(color, Color.White, 0.2f), color)) else Brush.verticalGradient(listOf(p.surfaceHi, p.surface)))
            .border(1.5.dp, if (selected) Color.White.copy(alpha = 0.5f) else p.muted.copy(alpha = 0.35f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = Type.bodyBold, color = if (selected) Color.White else p.onSurface, textAlign = TextAlign.Center)
    }
}

/** Round colour dot / player avatar. */
@Composable
fun ColorDot(color: Color, size: Dp = 28.dp, selected: Boolean = false, label: String? = null, onClick: (() -> Unit)? = null) {
    val s by animateFloatAsState(if (selected) 1.15f else 1f, label = "dot")
    Box(
        Modifier
            .size(size)
            .scale(s)
            .shadow(if (selected) 8.dp else 3.dp, CircleShape, spotColor = color)
            .clip(CircleShape)
            .background(Brush.radialGradient(listOf(lerp(color, Color.White, 0.45f), color, lerp(color, Color.Black, 0.2f)), center = Offset(size.value * 0.9f, size.value * 0.8f)))
            .border(if (selected) 3.dp else 0.dp, Color.White, CircleShape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        if (label != null) Text(label, style = Type.bodyBold, color = Color.White)
    }
}

@Composable
fun StepIndicator(count: Int, current: Int, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        repeat(count) { i ->
            val w by animateFloatAsState(if (i == current) 28f else 10f, label = "step")
            Box(
                Modifier.height(10.dp).width(w.dp).clip(CircleShape)
                    .background(if (i <= current) p.accent else p.muted.copy(alpha = 0.35f)),
            )
        }
    }
}

@Composable
fun ScreenTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, style = Type.title, color = LocalPalette.current.onSurface, modifier = modifier)
}

@Composable
fun IconCircleButton(icon: ImageVector, contentDescription: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val p = LocalPalette.current
    Box(
        modifier
            .size(48.dp)
            .shadow(6.dp, CircleShape)
            .clip(CircleShape)
            .background(Brush.verticalGradient(listOf(p.surfaceHi, p.surface)))
            .clickable(onClick = onClick, role = Role.Button),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, contentDescription, tint = p.onSurface) }
}

fun blockColor(c: BlockColor) = Color(c.argb)

/** Draws the symbol of a block (for colour-blind friendly identification). */
fun DrawScope.drawBlockSymbol(symbol: BlockSymbol, color: Color, center: Offset, r: Float) {
    val stroke = Stroke(width = r * 0.32f)
    when (symbol) {
        BlockSymbol.CIRCLE -> drawCircle(color, r * 0.8f, center, style = stroke)
        BlockSymbol.TRIANGLE -> drawPath(Path().apply {
            moveTo(center.x, center.y - r * 0.85f); lineTo(center.x + r * 0.85f, center.y + r * 0.65f); lineTo(center.x - r * 0.85f, center.y + r * 0.65f); close()
        }, color, style = stroke)
        BlockSymbol.SQUARE -> drawRect(color, Offset(center.x - r * 0.7f, center.y - r * 0.7f), Size(r * 1.4f, r * 1.4f), style = stroke)
        BlockSymbol.DIAMOND -> drawPath(Path().apply {
            moveTo(center.x, center.y - r * 0.9f); lineTo(center.x + r * 0.75f, center.y); lineTo(center.x, center.y + r * 0.9f); lineTo(center.x - r * 0.75f, center.y); close()
        }, color, style = stroke)
        BlockSymbol.STAR -> drawPath(Path().apply {
            for (k in 0 until 10) {
                val rr = if (k % 2 == 0) r * 0.95f else r * 0.42f
                val a = -PI / 2 + k * PI / 5
                val x = center.x + rr * cos(a).toFloat(); val y = center.y + rr * sin(a).toFloat()
                if (k == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }, color, style = Stroke(width = r * 0.25f))
        BlockSymbol.PLUS -> {
            drawLine(color, Offset(center.x - r * 0.8f, center.y), Offset(center.x + r * 0.8f, center.y), r * 0.34f)
            drawLine(color, Offset(center.x, center.y - r * 0.8f), Offset(center.x, center.y + r * 0.8f), r * 0.34f)
        }
        BlockSymbol.HEART -> drawPath(Path().apply {
            moveTo(center.x, center.y + r * 0.8f)
            cubicTo(center.x - r * 1.3f, center.y - r * 0.1f, center.x - r * 0.6f, center.y - r * 1.1f, center.x, center.y - r * 0.4f)
            cubicTo(center.x + r * 0.6f, center.y - r * 1.1f, center.x + r * 1.3f, center.y - r * 0.1f, center.x, center.y + r * 0.8f)
            close()
        }, color, style = stroke)
        BlockSymbol.HEXAGON -> drawPath(Path().apply {
            for (k in 0 until 6) {
                val a = PI / 6 + k * PI / 3
                val x = center.x + r * 0.85f * cos(a).toFloat(); val y = center.y + r * 0.85f * sin(a).toFloat()
                if (k == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }, color, style = stroke)
        BlockSymbol.CROSS -> {
            drawLine(color, Offset(center.x - r * 0.65f, center.y - r * 0.65f), Offset(center.x + r * 0.65f, center.y + r * 0.65f), r * 0.34f)
            drawLine(color, Offset(center.x + r * 0.65f, center.y - r * 0.65f), Offset(center.x - r * 0.65f, center.y + r * 0.65f), r * 0.34f)
        }
    }
}

/** A plastic/wooden 3D block with symbol. */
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
        if (glow) {
            drawRoundRect(Color.White.copy(alpha = if (reduce) 0.5f else 0.25f + 0.45f * pulse), Offset(-w * 0.08f, -h * 0.08f - lift), Size(w * 1.16f, h * 1.16f), CornerRadius(w * 0.26f))
        }
        // shadow on the table
        drawRoundRect(Color.Black.copy(alpha = if (lifted) 0.22f else 0.35f), Offset(w * 0.06f + lift, h * 0.12f + lift * 2), Size(w * 0.94f, h * 0.9f), CornerRadius(w * 0.2f))
        // side (depth)
        drawRoundRect(lerp(base, Color.Black, 0.35f), Offset(0f, depth - lift), Size(w, h - depth), CornerRadius(w * 0.2f))
        // top face
        drawRoundRect(
            Brush.linearGradient(listOf(lerp(base, Color.White, 0.35f), base, lerp(base, Color.Black, 0.1f)), Offset(0f, -lift), Offset(w, h - depth - lift)),
            Offset(0f, -lift), Size(w, h - depth), CornerRadius(w * 0.2f),
        )
        // gloss
        drawRoundRect(Color.White.copy(alpha = 0.38f), Offset(w * 0.1f, h * 0.06f - lift), Size(w * 0.8f, h * 0.2f), CornerRadius(w * 0.12f))
        drawBlockSymbol(color.symbol, Color.White.copy(alpha = 0.95f), Offset(w / 2, (h - depth) / 2 - lift + h * 0.02f), w * 0.22f)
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
        Modifier.fillMaxWidth().heightIn(min = 52.dp).clickable { onChange(!checked) }.padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, style = Type.bodyBold, color = p.onSurface)
            if (sub != null) Text(sub, style = Type.small, color = p.muted)
        }
        val x by animateFloatAsState(if (checked) 1f else 0f, label = "sw")
        Box(
            Modifier.width(54.dp).height(32.dp).clip(CircleShape)
                .background(lerp(p.muted.copy(alpha = 0.4f), p.good, x))
                .padding(4.dp),
        ) {
            Box(Modifier.offset(x = (22 * x).dp).size(24.dp).shadow(3.dp, CircleShape).clip(CircleShape).background(Color.White))
        }
    }
}
