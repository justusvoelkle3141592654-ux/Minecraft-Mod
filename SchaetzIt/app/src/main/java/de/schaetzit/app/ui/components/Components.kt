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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.unit.IntOffset
import de.schaetzit.app.data.BackgroundPattern
import de.schaetzit.app.data.CardLook
import de.schaetzit.app.data.DesignStyle
import de.schaetzit.app.ui.theme.LocalAnim
import de.schaetzit.app.ui.theme.LocalLook
import de.schaetzit.app.ui.theme.LocalPalette
import de.schaetzit.app.ui.theme.LocalReduceMotion
import de.schaetzit.app.ui.theme.Type
import de.schaetzit.app.ui.theme.onColor
import de.schaetzit.core.model.BlockColor
import de.schaetzit.core.model.BlockSymbol
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Background of every screen. Pattern, particles, brightness and glass blur follow the design
 * settings ([LocalLook]); light spots move slowly unless animations are reduced.
 */
@Composable
fun AppBackground(content: @Composable BoxScope.() -> Unit) {
    val p = LocalPalette.current
    val look = LocalLook.current
    val anim = LocalAnim.current
    val t = rememberInfiniteTransition(label = "bg")
    val phase by t.animateFloat(0f, 1f, infiniteRepeatable(tween(if (anim.max) 11000 else 16000, easing = LinearEasing)), label = "phase")
    val ph = if (anim.reduced) 0.2f else phase
    val seeds = remember { val r = Random(7); FloatArray(900) { r.nextFloat() } }
    Box(Modifier.fillMaxSize().background(if (look.pattern == BackgroundPattern.PLAIN) Brush.verticalGradient(listOf(p.bgTop, p.bgTop)) else Brush.verticalGradient(listOf(p.bgTop, p.bgBottom)))) {
        // Light spots in their own layer so the glass blur only softens the lights, not the content.
        if (look.pattern == BackgroundPattern.GLOW || look.pattern == BackgroundPattern.GRADIENT) {
            val blur = if (look.style == DesignStyle.GLASS && android.os.Build.VERSION.SDK_INT >= 31) (40 * look.glass).dp else 0.dp
            Canvas(Modifier.fillMaxSize().then(if (blur > 0.dp) Modifier.blur(blur) else Modifier)) {
                val a = ph * 2 * PI.toFloat()
                val strength = if (look.pattern == BackgroundPattern.GRADIENT) 0.6f else 1f
                val glassBoost = if (look.style == DesignStyle.GLASS) 1.25f else 1f
                val c1 = Offset(size.width * (0.2f + 0.08f * cos(a)), size.height * (0.12f + 0.04f * sin(a)))
                drawCircle(Brush.radialGradient(listOf(p.glow1.copy(alpha = 0.30f * strength * glassBoost), Color.Transparent), center = c1, radius = size.width * 0.8f), size.width * 0.8f, c1)
                val c2 = Offset(size.width * (0.85f - 0.08f * sin(a)), size.height * (0.82f + 0.04f * cos(a)))
                drawCircle(Brush.radialGradient(listOf(p.glow2.copy(alpha = 0.22f * strength * glassBoost), Color.Transparent), center = c2, radius = size.width * 0.9f), size.width * 0.9f, c2)
                if (look.style == DesignStyle.PARTY && look.pattern == BackgroundPattern.GLOW) {
                    val fibre = if (p.dark) Color.White.copy(alpha = 0.035f) else Color(0xFF8A5A2B).copy(alpha = 0.04f)
                    for (i in 0 until 300) {
                        val x = seeds[i * 3] * size.width; val y = seeds[i * 3 + 1] * size.height; val ang = seeds[i * 3 + 2] * 6.28f
                        drawLine(fibre, Offset(x, y), Offset(x + cos(ang) * 14f, y + sin(ang) * 14f), 1.5f)
                    }
                }
            }
        }
        if (look.pattern == BackgroundPattern.DOTS || look.pattern == BackgroundPattern.GRID) {
            Canvas(Modifier.fillMaxSize()) {
                val ink = p.onSurface.copy(alpha = if (p.dark) 0.13f else 0.12f)
                val step = 18.dp.toPx()
                if (look.pattern == BackgroundPattern.DOTS) {
                    var y = step / 2
                    while (y < size.height) { var x = step / 2; while (x < size.width) { drawCircle(ink, 1.2.dp.toPx(), Offset(x, y)); x += step }; y += step }
                } else {
                    val g = step * 2
                    var x = 0f; while (x < size.width) { drawLine(ink.copy(alpha = ink.alpha * 0.7f), Offset(x, 0f), Offset(x, size.height), 1f); x += g }
                    var y = 0f; while (y < size.height) { drawLine(ink.copy(alpha = ink.alpha * 0.7f), Offset(0f, y), Offset(size.width, y), 1f); y += g }
                }
            }
        }
        if (look.particles && !anim.reduced) {
            Canvas(Modifier.fillMaxSize()) {
                val n = if (anim.max) 40 else if (anim.rich) 28 else 18
                for (i in 0 until n) {
                    val sx = seeds[300 + i * 3]; val sy = seeds[301 + i * 3]; val sz = seeds[302 + i * 3]
                    val y = ((sy - ph * (0.3f + sz * 0.5f)) % 1f + 1f) % 1f
                    val x = sx + 0.02f * sin((ph * 6.28f) + i)
                    val c = when (look.style) { DesignStyle.MINIMAL -> p.onSurface; DesignStyle.GLASS -> Color.White; DesignStyle.PARTY -> if (i % 2 == 0) p.glow1 else p.glow2 }
                    drawCircle(c.copy(alpha = 0.10f + 0.12f * sz), (1.5f + 3f * sz).dp.toPx(), Offset(x * size.width, y * size.height))
                }
            }
        }
        content()
    }
}

/** Main button: plastic 3D (Party), translucent glass pill (Glass) or flat technical bar (Minimal). */
@Composable
fun GlossyButton(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = LocalPalette.current.accent,
    textColor: Color = onColor(color),
    icon: ImageVector? = null,
    enabled: Boolean = true,
    height: Dp = 56.dp,
    onClick: () -> Unit,
) {
    val look = LocalLook.current
    val p = LocalPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val depth by animateFloatAsState(if (pressed) 1f else 5f, spring(stiffness = Spring.StiffnessHigh), label = "depth")
    val press by animateFloatAsState(if (pressed) 0.96f else 1f, spring(0.5f, Spring.StiffnessMedium), label = "press")
    val c = if (enabled) color else Color(0xFF9C97A8)
    val shape = RoundedCornerShape(look.r(16.dp))
    val content: @Composable (Modifier, Color) -> Unit = { m, tc ->
        Row(m.heightIn(min = height).padding(horizontal = 20.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) { Icon(icon, null, tint = tc, modifier = Modifier.size(21.dp)); Spacer(Modifier.width(10.dp)) }
            Text(if (look.style == DesignStyle.MINIMAL) text.uppercase() else text, style = Type.button, color = tc, textAlign = TextAlign.Center)
        }
    }
    val base = modifier.heightIn(min = maxOf(height, 48.dp)).alpha(if (enabled) 1f else 0.55f).scale(press)
        .clickable(interaction, null, enabled = enabled, role = Role.Button, onClick = onClick)
    when (look.style) {
        DesignStyle.PARTY -> Box(base) {
            if (look.isFlat) {
                Box(Modifier.matchParentSize().clip(shape).background(c))
                content(Modifier.align(Alignment.Center), textColor)
            } else {
                Box(Modifier.matchParentSize().offset(y = 5.dp).clip(shape).background(lerp(c, Color.Black, 0.32f)))
                Box(
                    Modifier.matchParentSize().offset { IntOffset(0, (5f - depth).dp.roundToPx()) }
                        .shadow(look.shadowDp(if (pressed) 2.dp else 8.dp), shape, ambientColor = c, spotColor = c).clip(shape)
                        .background(Brush.verticalGradient(listOf(lerp(c, Color.White, 0.28f), c, lerp(c, Color.Black, 0.08f))))
                        .drawBehind {
                            drawRoundRect(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0f)), endY = size.height * 0.55f),
                                topLeft = Offset(size.width * 0.05f, size.height * 0.08f), size = Size(size.width * 0.9f, size.height * 0.40f), cornerRadius = CornerRadius(size.height * 0.25f))
                        },
                )
                content(Modifier.align(Alignment.Center).offset { IntOffset(0, (5f - depth).dp.roundToPx()) }, textColor)
            }
        }
        DesignStyle.GLASS -> {
            val pill = RoundedCornerShape(look.r(22.dp))
            Box(
                base.shadow(look.shadowDp(10.dp), pill, ambientColor = c.copy(alpha = 0.5f), spotColor = c.copy(alpha = 0.5f)).clip(pill)
                    .background(Brush.verticalGradient(listOf(c.copy(alpha = 0.92f), lerp(c, Color.Black, 0.18f).copy(alpha = 0.92f))))
                    .drawBehind {
                        // soft top reflection and thin bright rim = glass edge
                        drawRect(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.32f * look.glass), Color.Transparent), endY = size.height * 0.5f))
                    }
                    .border(1.dp, Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.05f))), pill),
            ) { content(Modifier.align(Alignment.Center), textColor) }
        }
        DesignStyle.MINIMAL -> {
            val sq = RoundedCornerShape(look.r(10.dp))
            val filled = c != p.surfaceHi && c != p.surface
            Box(
                base.clip(sq).background(if (filled) c else Color.Transparent)
                    .border(1.dp, if (filled) c else p.onSurface.copy(alpha = 0.6f), sq),
            ) { content(Modifier.align(Alignment.Center), if (filled) textColor else p.onSurface) }
        }
    }
}

/** Card panel: plastic, frosted glass, flat or outlined depending on the design. */
@Composable
fun Panel(modifier: Modifier = Modifier, padding: Dp = 16.dp, content: @Composable ColumnScope.() -> Unit) {
    val p = LocalPalette.current
    val look = LocalLook.current
    val shape = RoundedCornerShape(look.r(20.dp))
    val a = look.panelAlpha
    val m = when {
        look.isGlass -> modifier.shadow(look.shadowDp(12.dp), shape, ambientColor = Color.Black.copy(alpha = 0.4f)).clip(shape)
            .background(Brush.verticalGradient(listOf(p.surfaceHi.copy(alpha = a), p.surface.copy(alpha = a * 0.85f))))
            .drawBehind {
                drawRect(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.14f * look.glass), Color.Transparent), start = Offset.Zero, end = Offset(size.width * 0.6f, size.height * 0.6f)))
            }
            .border(1.dp, Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.30f + 0.2f * look.glass), Color.White.copy(alpha = 0.04f))), shape)
        look.cardLook == CardLook.OUTLINE -> modifier.clip(shape).background(p.surface.copy(alpha = a)).border(1.dp, p.onSurface.copy(alpha = 0.22f), shape)
        look.cardLook == CardLook.FLAT -> modifier.shadow(look.shadowDp(3.dp), shape).clip(shape).background(p.surface.copy(alpha = a))
        else -> modifier.shadow(look.shadowDp(10.dp), shape, ambientColor = Color.Black.copy(alpha = 0.3f)).clip(shape)
            .background(Brush.verticalGradient(listOf(p.surfaceHi.copy(alpha = a), p.surface.copy(alpha = a))))
            .border(1.dp, Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.6f), Color.White.copy(alpha = 0.04f))), shape)
    }
    Column(m.padding(padding), content = content)
}

@Composable
fun ChoiceChip(text: String, selected: Boolean, modifier: Modifier = Modifier, color: Color = LocalPalette.current.accent3, enabled: Boolean = true, onClick: () -> Unit) {
    val p = LocalPalette.current
    val look = LocalLook.current
    val scale by animateFloatAsState(if (selected && look.style == DesignStyle.PARTY) 1.03f else 1f, label = "chip")
    val shape = RoundedCornerShape(look.r(14.dp))
    val bg = when {
        selected && look.style == DesignStyle.GLASS -> Brush.verticalGradient(listOf(color.copy(alpha = 0.85f), color.copy(alpha = 0.7f)))
        selected && look.style == DesignStyle.MINIMAL -> Brush.verticalGradient(listOf(color, color))
        selected -> Brush.verticalGradient(listOf(lerp(color, Color.White, 0.2f), color))
        else -> Brush.verticalGradient(listOf(p.surfaceHi.copy(alpha = look.panelAlpha), p.surface.copy(alpha = look.panelAlpha)))
    }
    Box(
        modifier.scale(scale).heightIn(min = 46.dp).alpha(if (enabled) 1f else 0.45f).clip(shape).background(bg)
            .border(if (look.style == DesignStyle.MINIMAL) 1.dp else 1.5.dp, if (selected) Color.White.copy(alpha = if (look.style == DesignStyle.MINIMAL) 0f else 0.55f) else p.muted.copy(alpha = 0.35f), shape)
            .clickable(enabled = enabled, role = Role.Checkbox, onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = Type.bodyBold, color = if (selected) onColor(color) else p.onSurface, textAlign = TextAlign.Center)
    }
}

/** Round colour dot / player avatar. */
@Composable
fun ColorDot(color: Color, size: Dp = 28.dp, selected: Boolean = false, label: String? = null, description: String? = null, onClick: (() -> Unit)? = null) {
    val look = LocalLook.current
    val s by animateFloatAsState(if (selected) 1.15f else 1f, label = "dot")
    Box(Modifier.size(if (onClick != null) maxOf(size, 48.dp) else size), contentAlignment = Alignment.Center) {
        val fill = if (look.isFlat) Brush.verticalGradient(listOf(color, color))
                   else Brush.radialGradient(listOf(lerp(color, Color.White, 0.45f), color, lerp(color, Color.Black, 0.2f)), center = Offset(size.value * 0.9f, size.value * 0.8f))
        Box(
            Modifier.size(size).scale(s).shadow(look.shadowDp(if (selected) 8.dp else 3.dp), CircleShape, spotColor = color).clip(CircleShape)
                .background(fill)
                .border(if (selected) 3.dp else 0.dp, if (look.style == DesignStyle.MINIMAL) LocalPalette.current.onSurface else Color.White, CircleShape)
                .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
                .then(if (description != null) Modifier.semantics { contentDescription = description } else Modifier),
            contentAlignment = Alignment.Center,
        ) { if (label != null) Text(label, style = Type.smallBold, color = Color.White) }
    }
}

@Composable
fun StepIndicator(count: Int, current: Int, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    val look = LocalLook.current
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
        repeat(count) { i ->
            val w by animateFloatAsState(if (i == current) (if (look.style == DesignStyle.MINIMAL) 9f else 26f) else 9f, label = "step")
            val shape = if (look.style == DesignStyle.MINIMAL) RoundedCornerShape(2.dp) else CircleShape
            Box(Modifier.height(if (look.style == DesignStyle.MINIMAL) 7.dp else 9.dp).width(w.dp).clip(shape)
                .background(if (i == current && look.style == DesignStyle.MINIMAL) p.accent2 else if (i <= current) p.accent else p.muted.copy(alpha = 0.35f)))
        }
    }
}

@Composable
fun ScreenTitle(text: String, modifier: Modifier = Modifier) =
    Text(if (LocalLook.current.style == DesignStyle.MINIMAL) text.uppercase() else text, style = Type.title, color = LocalPalette.current.onSurface, modifier = modifier)

@Composable
fun IconCircleButton(icon: ImageVector, contentDescription: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val p = LocalPalette.current
    val look = LocalLook.current
    val shape = if (look.style == DesignStyle.MINIMAL) RoundedCornerShape(look.r(10.dp)) else CircleShape
    Box(
        modifier.size(46.dp).shadow(look.shadowDp(6.dp), shape).clip(shape)
            .background(Brush.verticalGradient(listOf(p.surfaceHi.copy(alpha = look.panelAlpha), p.surface.copy(alpha = look.panelAlpha))))
            .then(if (look.style != DesignStyle.PARTY) Modifier.border(1.dp, p.onSurface.copy(alpha = if (look.style == DesignStyle.GLASS) 0.15f else 0.4f), shape) else Modifier)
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

/**
 * A game block with symbol (double coding for colour-blind players). Plastic 3D (default), glass
 * (translucent with reflection), flat or outlined – following the card look of the design.
 */
@Composable
fun BlockView(color: BlockColor, size: Dp, modifier: Modifier = Modifier, lifted: Boolean = false, glow: Boolean = false) {
    val base = blockColor(color)
    val look = LocalLook.current
    val reduce = LocalReduceMotion.current
    val ink = LocalPalette.current.onSurface
    val t = rememberInfiniteTransition(label = "glow")
    val pulse by t.animateFloat(0.3f, 1f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "pulse")
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val rr = CornerRadius(w * 0.2f * look.corners.coerceIn(0.3f, 1.4f))
        val lift = if (lifted) h * 0.08f else 0f
        if (glow) drawRoundRect(Color.White.copy(alpha = if (reduce) 0.6f else 0.3f + 0.45f * pulse), Offset(-w * 0.08f, -h * 0.08f - lift), Size(w * 1.16f, h * 1.16f), CornerRadius(w * 0.26f))
        when (look.cardLook) {
            CardLook.FLAT, CardLook.OUTLINE -> {
                if (look.shadow > 0f) drawRoundRect(Color.Black.copy(alpha = 0.18f * look.shadow), Offset(w * 0.04f, h * 0.06f + lift), Size(w, h * 0.94f), rr)
                if (look.cardLook == CardLook.FLAT) {
                    drawRoundRect(base, Offset(0f, -lift), Size(w, h * 0.94f), rr)
                    drawBlockSymbol(color.symbol, Color.White, Offset(w / 2, h * 0.47f - lift), w * 0.24f)
                } else {
                    drawRoundRect(base.copy(alpha = 0.16f), Offset(0f, -lift), Size(w, h * 0.94f), rr)
                    drawRoundRect(base, Offset(0f, -lift), Size(w, h * 0.94f), rr, style = Stroke(w * 0.07f))
                    drawBlockSymbol(color.symbol, base, Offset(w / 2, h * 0.47f - lift), w * 0.24f)
                }
            }
            CardLook.GLASS -> {
                drawRoundRect(Color.Black.copy(alpha = 0.22f * look.shadow), Offset(w * 0.06f + lift, h * 0.10f + lift * 2f), Size(w * 0.94f, h * 0.9f), rr)
                drawRoundRect(Brush.linearGradient(listOf(lerp(base, Color.White, 0.25f).copy(alpha = 0.95f), base.copy(alpha = 0.78f)), Offset(0f, -lift), Offset(w, h - lift)),
                    Offset(0f, -lift), Size(w, h * 0.92f), rr)
                drawRoundRect(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.55f * look.glass + 0.1f), Color.Transparent), Offset(0f, -lift), Offset(w * 0.6f, h * 0.5f - lift)),
                    Offset(w * 0.06f, h * 0.05f - lift), Size(w * 0.88f, h * 0.42f), CornerRadius(w * 0.14f))
                drawRoundRect(Color.White.copy(alpha = 0.5f), Offset(0f, -lift), Size(w, h * 0.92f), rr, style = Stroke(w * 0.025f))
                drawBlockSymbol(color.symbol, Color.White.copy(alpha = 0.95f), Offset(w / 2, h * 0.46f - lift), w * 0.22f)
            }
            else -> {
                val depth = h * 0.14f
                drawRoundRect(Color.Black.copy(alpha = (if (lifted) 0.18f else 0.30f) * look.shadow.coerceAtMost(1.5f)), Offset(w * 0.08f + lift, h * 0.12f + lift * 2.5f), Size(w * 0.94f, h * 0.9f), rr)
                drawRoundRect(lerp(base, Color.Black, 0.35f), Offset(0f, depth - lift), Size(w, h - depth), rr)
                drawRoundRect(Brush.linearGradient(listOf(lerp(base, Color.White, 0.35f), base, lerp(base, Color.Black, 0.1f)), Offset(0f, -lift), Offset(w, h - depth - lift)),
                    Offset(0f, -lift), Size(w, h - depth), rr)
                drawRoundRect(Color.White.copy(alpha = 0.38f), Offset(w * 0.1f, h * 0.06f - lift), Size(w * 0.8f, h * 0.18f), CornerRadius(w * 0.12f))
                drawBlockSymbol(color.symbol, Color.White.copy(alpha = 0.96f), Offset(w / 2, (h - depth) / 2 - lift + h * 0.02f), w * 0.22f)
            }
        }
        if (glow && look.style == DesignStyle.MINIMAL) drawRoundRect(ink, Offset(-w * 0.06f, -h * 0.06f - lift), Size(w * 1.12f, h * 1.06f), rr, style = Stroke(2f))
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
        val look = LocalLook.current
        val trackOn = if (look.style == DesignStyle.PARTY) p.good else p.accent
        val knob = if (look.style == DesignStyle.MINIMAL && x > 0.5f) onColor(trackOn) else Color.White
        Box(Modifier.width(52.dp).height(30.dp).clip(CircleShape).background(lerp(p.muted.copy(alpha = 0.4f), trackOn, x)).padding(4.dp)) {
            Box(Modifier.offset { IntOffset((22 * x).dp.roundToPx(), 0) }.size(22.dp).shadow(look.shadowDp(3.dp), CircleShape).clip(CircleShape).background(knob))
        }
    }
}
