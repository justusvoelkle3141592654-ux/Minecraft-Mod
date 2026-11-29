package de.schaetzit.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import de.schaetzit.app.R
import de.schaetzit.core.Lang

val Display = FontFamily(Font(R.font.fredoka_semibold, FontWeight.SemiBold))
val Body = FontFamily(Font(R.font.nunito_medium, FontWeight.Medium), Font(R.font.nunito_extrabold, FontWeight.ExtraBold))

/** Design tokens of "Schätz it!". */
@Immutable
data class Palette(
    val dark: Boolean,
    val bgTop: Color,
    val bgBottom: Color,
    val glow1: Color,
    val glow2: Color,
    val surface: Color,
    val surfaceHi: Color,
    val onSurface: Color,
    val muted: Color,
    val accent: Color,
    val accent2: Color,
    val accent3: Color,
    val good: Color,
    val bad: Color,
    val holder: Color,
    val holderHi: Color,
    val table: Color,
    val wood: Color,
    val woodDark: Color,
    val card: Color,
    val cardInk: Color,
)

val NightPalette = Palette(
    dark = true,
    bgTop = Color(0xFF1B1340), bgBottom = Color(0xFF0E0A24),
    glow1 = Color(0xFFB23CFF), glow2 = Color(0xFF2BB8FF),
    surface = Color(0xFF2A2060), surfaceHi = Color(0xFF3A2C82),
    onSurface = Color(0xFFF6F2FF), muted = Color(0xFFB3A8DA),
    accent = Color(0xFFFFC93C), accent2 = Color(0xFFFF4FA3), accent3 = Color(0xFF3FD0FF),
    good = Color(0xFF2BD9A6), bad = Color(0xFFFF5A5F),
    holder = Color(0xFF1F4E79), holderHi = Color(0xFF2E6FA8),
    table = Color(0xFF241A55),
    wood = Color(0xFFD9A066), woodDark = Color(0xFF9C6A3A),
    card = Color(0xFFFFFBF2), cardInk = Color(0xFF2A1B4A),
)

val DayPalette = Palette(
    dark = false,
    bgTop = Color(0xFFF4EEFF), bgBottom = Color(0xFFDCCFFF),
    glow1 = Color(0xFFFF8BD1), glow2 = Color(0xFF7CD6FF),
    surface = Color(0xFFFFFFFF), surfaceHi = Color(0xFFF1EAFF),
    onSurface = Color(0xFF231A47), muted = Color(0xFF6E6492),
    accent = Color(0xFFFFB800), accent2 = Color(0xFFE8338A), accent3 = Color(0xFF1597D6),
    good = Color(0xFF13A97B), bad = Color(0xFFE23D44),
    holder = Color(0xFF2763A0), holderHi = Color(0xFF3D85C9),
    table = Color(0xFFE6DBFF),
    wood = Color(0xFFD9A066), woodDark = Color(0xFF9C6A3A),
    card = Color(0xFFFFFDF7), cardInk = Color(0xFF2A1B4A),
)

/** Colours players can choose. */
val PlayerColors = listOf(
    Color(0xFFFF5A5F), Color(0xFFFFB627), Color(0xFF2BD9A6), Color(0xFF3FA9FF),
    Color(0xFFA66CFF), Color(0xFFFF6FC8), Color(0xFF8BD450), Color(0xFFFF8A2B),
)

fun playerColor(i: Int) = PlayerColors[((i % PlayerColors.size) + PlayerColors.size) % PlayerColors.size]

val LocalPalette = staticCompositionLocalOf { NightPalette }
val LocalLang = staticCompositionLocalOf { Lang.DE }
val LocalReduceMotion = staticCompositionLocalOf { false }

/** Inline translation helper: every UI text is written in both languages. */
@Composable
fun tr(de: String, en: String): String = if (LocalLang.current == Lang.DE) de else en

object Type {
    val hero = TextStyle(fontFamily = Display, fontWeight = FontWeight.SemiBold, fontSize = 44.sp, lineHeight = 46.sp)
    val title = TextStyle(fontFamily = Display, fontWeight = FontWeight.SemiBold, fontSize = 28.sp, lineHeight = 32.sp)
    val heading = TextStyle(fontFamily = Display, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 24.sp)
    val button = TextStyle(fontFamily = Display, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
    val body = TextStyle(fontFamily = Body, fontWeight = FontWeight.Medium, fontSize = 15.sp, lineHeight = 21.sp)
    val bodyBold = TextStyle(fontFamily = Body, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, lineHeight = 21.sp)
    val small = TextStyle(fontFamily = Body, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp)
    val smallBold = TextStyle(fontFamily = Body, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, lineHeight = 16.sp)
}

@Composable
fun SchaetzTheme(dark: Boolean, lang: Lang, reduceMotion: Boolean, content: @Composable () -> Unit) {
    val p = if (dark) NightPalette else DayPalette
    val scheme = if (dark) darkColorScheme(primary = p.accent, secondary = p.accent2, background = p.bgTop, surface = p.surface, onSurface = p.onSurface)
                 else lightColorScheme(primary = p.accent3, secondary = p.accent2, background = p.bgTop, surface = p.surface, onSurface = p.onSurface)
    CompositionLocalProvider(LocalPalette provides p, LocalLang provides lang, LocalReduceMotion provides reduceMotion) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
