package de.schaetzit.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp
import de.schaetzit.app.R
import de.schaetzit.core.model.Lang

/** Display font (titles, numbers) and text font – both SIL Open Font License. */
val Display = FontFamily(Font(R.font.fredoka_semibold, FontWeight.SemiBold))
val Body = FontFamily(Font(R.font.nunito_medium, FontWeight.Medium), Font(R.font.nunito_extrabold, FontWeight.ExtraBold))

/**
 * Design tokens of "Schätz it!" (see docs/DESIGN.md). Light source: top left – all shadows fall
 * to the bottom right.
 */
@Immutable
data class Palette(
    val dark: Boolean,
    val bgTop: Color, val bgBottom: Color, val felt: Color,
    val glow1: Color, val glow2: Color,
    val surface: Color, val surfaceHi: Color,
    val onSurface: Color, val muted: Color,
    /** Primary: sun yellow. */
    val accent: Color,
    /** Coral. */
    val accent2: Color,
    /** Sky blue. */
    val accent3: Color,
    val turquoise: Color, val violet: Color,
    val good: Color, val bad: Color,
    val holder: Color, val holderHi: Color, val table: Color,
    val wood: Color, val woodDark: Color, val woodLight: Color,
    val card: Color, val cardInk: Color,
)

val LightPalette = Palette(
    dark = false,
    bgTop = Color(0xFFFFF6E5), bgBottom = Color(0xFFFBE7C6), felt = Color(0xFFF3DDB7),
    glow1 = Color(0xFFFFC93C), glow2 = Color(0xFF2EC4B6),
    surface = Color(0xFFFFFFFF), surfaceHi = Color(0xFFFFFBF2),
    onSurface = Color(0xFF2B2B3A), muted = Color(0xFF6B6577),
    accent = Color(0xFFFFC93C), accent2 = Color(0xFFFF5A5F), accent3 = Color(0xFF3FA7FF),
    turquoise = Color(0xFF2EC4B6), violet = Color(0xFF8E6CFF),
    good = Color(0xFF1FA67A), bad = Color(0xFFE5484D),
    holder = Color(0xFF0F3D4C), holderHi = Color(0xFF1C6178), table = Color(0xFFF1D9AE),
    wood = Color(0xFFD9A15B), woodDark = Color(0xFFB97A3A), woodLight = Color(0xFFF2C688),
    card = Color(0xFFFFFDF7), cardInk = Color(0xFF2B2B3A),
)

val DarkPalette = Palette(
    dark = true,
    bgTop = Color(0xFF0F3D4C), bgBottom = Color(0xFF082733), felt = Color(0xFF134B5C),
    glow1 = Color(0xFF2EC4B6), glow2 = Color(0xFF8E6CFF),
    surface = Color(0xFF15485A), surfaceHi = Color(0xFF1C5A6F),
    onSurface = Color(0xFFF5F1E8), muted = Color(0xFFB4C8CC),
    accent = Color(0xFFFFC93C), accent2 = Color(0xFFFF6B70), accent3 = Color(0xFF5DB6FF),
    turquoise = Color(0xFF2EC4B6), violet = Color(0xFFA48BFF),
    good = Color(0xFF39D3A0), bad = Color(0xFFFF6B70),
    holder = Color(0xFF0A2E3A), holderHi = Color(0xFF1C6178), table = Color(0xFF0D3543),
    wood = Color(0xFFD9A15B), woodDark = Color(0xFFB97A3A), woodLight = Color(0xFFF2C688),
    card = Color(0xFFFFFDF7), cardInk = Color(0xFF2B2B3A),
)

/** The five player colours (spec 15.2). Text on them uses [onPlayerColor]. */
val PlayerColors = listOf(Color(0xFFFF5A5F), Color(0xFFFFC93C), Color(0xFF2EC4A6), Color(0xFF3FA7FF), Color(0xFF8E6CFF))
val PlayerColorNames = listOf("Koralle" to "Coral", "Gelb" to "Yellow", "Minze" to "Mint", "Blau" to "Blue", "Violett" to "Violet")

fun playerColor(i: Int) = PlayerColors[((i % PlayerColors.size) + PlayerColors.size) % PlayerColors.size]

/** Dark text on light player colours keeps the contrast ≥ 4.5:1. */
fun onPlayerColor(i: Int): Color = if (playerColor(i).luminance() > 0.45f) Color(0xFF2B2B3A) else Color.White

private fun Color.luminance(): Float = 0.2126f * red + 0.7152f * green + 0.0722f * blue

val LocalPalette = staticCompositionLocalOf { LightPalette }
val LocalLang = staticCompositionLocalOf { Lang.DE }
val LocalReduceMotion = staticCompositionLocalOf { false }
val LocalLargeTargets = staticCompositionLocalOf { false }

/** Inline translation: every UI text is written in both languages at its point of use. */
@Composable
fun tr(de: String, en: String): String = if (LocalLang.current == Lang.DE) de else en

/** Type scale 12/14/16/20/24/32/48 sp (spec 15.3). */
object Type {
    val hero = TextStyle(fontFamily = Display, fontWeight = FontWeight.SemiBold, fontSize = 48.sp, lineHeight = 50.sp)
    val title = TextStyle(fontFamily = Display, fontWeight = FontWeight.SemiBold, fontSize = 32.sp, lineHeight = 36.sp)
    val heading = TextStyle(fontFamily = Display, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 24.sp)
    val subheading = TextStyle(fontFamily = Display, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 28.sp)
    val button = TextStyle(fontFamily = Display, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
    val body = TextStyle(fontFamily = Body, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 22.sp)
    val bodyBold = TextStyle(fontFamily = Body, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, lineHeight = 22.sp)
    val small = TextStyle(fontFamily = Body, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 19.sp)
    val smallBold = TextStyle(fontFamily = Body, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, lineHeight = 19.sp)
    val tiny = TextStyle(fontFamily = Body, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, lineHeight = 15.sp)
}

@Composable
fun SchaetzTheme(dark: Boolean, lang: Lang, reduceMotion: Boolean, largeTargets: Boolean = false, textScale: Float = 1f, content: @Composable () -> Unit) {
    val p = if (dark) DarkPalette else LightPalette
    val scheme = if (dark) darkColorScheme(primary = p.accent, secondary = p.accent2, background = p.bgTop, surface = p.surface, onSurface = p.onSurface)
                 else lightColorScheme(primary = p.accent3, secondary = p.accent2, background = p.bgTop, surface = p.surface, onSurface = p.onSurface)
    val base = LocalDensity.current
    val density = Density(base.density, (base.fontScale * textScale).coerceIn(0.85f, 2.0f))
    CompositionLocalProvider(
        LocalPalette provides p, LocalLang provides lang, LocalReduceMotion provides reduceMotion,
        LocalLargeTargets provides largeTargets, LocalDensity provides density,
    ) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
