package de.schaetzit.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.schaetzit.app.R
import de.schaetzit.app.data.AnimLevel
import de.schaetzit.app.data.AnimSettings
import de.schaetzit.app.data.BackgroundPattern
import de.schaetzit.app.data.CardLook
import de.schaetzit.app.data.DesignSettings
import de.schaetzit.app.data.DesignStyle
import de.schaetzit.core.model.Lang

/** Party design fonts (SIL Open Font License, bundled). */
val Fredoka = FontFamily(Font(R.font.fredoka_semibold, FontWeight.SemiBold))
val Nunito = FontFamily(Font(R.font.nunito_medium, FontWeight.Medium), Font(R.font.nunito_extrabold, FontWeight.ExtraBold))

/**
 * Colour tokens. Light source: top left – all shadows fall to the bottom right.
 * The field names stay the same in all three design worlds so every screen works unchanged.
 */
@Immutable
data class Palette(
    val dark: Boolean,
    val bgTop: Color, val bgBottom: Color, val felt: Color,
    val glow1: Color, val glow2: Color,
    val surface: Color, val surfaceHi: Color,
    val onSurface: Color, val muted: Color,
    /** Primary accent (buttons). */
    val accent: Color,
    /** Secondary accent (warnings, AI). */
    val accent2: Color,
    /** Selection / information accent. */
    val accent3: Color,
    val turquoise: Color, val violet: Color,
    val good: Color, val bad: Color,
    val holder: Color, val holderHi: Color, val table: Color,
    /** The wooden beam (Party), frosted metal (Glass) or a plain bar (Minimal). */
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

/** Premium glass – dark: black/anthracite surfaces, soft blue accent. */
val GlassDarkPalette = Palette(
    dark = true,
    bgTop = Color(0xFF1B1C21), bgBottom = Color(0xFF050507), felt = Color(0xFF111216),
    glow1 = Color(0xFF6F9BFF), glow2 = Color(0xFF9D7BFF),
    surface = Color(0xFF24252B), surfaceHi = Color(0xFF34353D),
    onSurface = Color(0xFFF3F3F6), muted = Color(0xFF9B9BA6),
    accent = Color(0xFF7AA7FF), accent2 = Color(0xFFFF7A85), accent3 = Color(0xFF7AA7FF),
    turquoise = Color(0xFF64D2C4), violet = Color(0xFFB39BFF),
    good = Color(0xFF4CD18A), bad = Color(0xFFFF6B6B),
    holder = Color(0xFF0D0E11), holderHi = Color(0xFF2B2D34), table = Color(0xFF15161A),
    wood = Color(0xFFC9CDD6), woodDark = Color(0xFF8E939E), woodLight = Color(0xFFF1F3F7),
    card = Color(0xFFF7F7F9), cardInk = Color(0xFF1C1C1E),
)

/** Premium glass – light: frosted white on cool grey. */
val GlassLightPalette = Palette(
    dark = false,
    bgTop = Color(0xFFF5F6F9), bgBottom = Color(0xFFD9DCE4), felt = Color(0xFFE9EBF0),
    glow1 = Color(0xFF8DB4FF), glow2 = Color(0xFFC5B2FF),
    surface = Color(0xFFFFFFFF), surfaceHi = Color(0xFFF9FAFC),
    onSurface = Color(0xFF1C1C1E), muted = Color(0xFF6E6E78),
    accent = Color(0xFF3A75F0), accent2 = Color(0xFFE5484D), accent3 = Color(0xFF3A75F0),
    turquoise = Color(0xFF2BB5A5), violet = Color(0xFF7D63E8),
    good = Color(0xFF1E9E63), bad = Color(0xFFE5484D),
    holder = Color(0xFF1E2026), holderHi = Color(0xFF3B3E47), table = Color(0xFFE4E6EC),
    wood = Color(0xFFB8BDC8), woodDark = Color(0xFF8A909C), woodLight = Color(0xFFF4F5F8),
    card = Color(0xFFFFFFFF), cardInk = Color(0xFF1C1C1E),
)

/** Minimal – dark: pure black, white, one red accent. */
val MinimalDarkPalette = Palette(
    dark = true,
    bgTop = Color(0xFF000000), bgBottom = Color(0xFF0B0B0B), felt = Color(0xFF111111),
    glow1 = Color(0xFFFFFFFF), glow2 = Color(0xFFE8322B),
    surface = Color(0xFF0E0E0E), surfaceHi = Color(0xFF181818),
    onSurface = Color(0xFFFFFFFF), muted = Color(0xFF8C8C8C),
    accent = Color(0xFFFFFFFF), accent2 = Color(0xFFE8322B), accent3 = Color(0xFFFFFFFF),
    turquoise = Color(0xFFBDBDBD), violet = Color(0xFF9E9E9E),
    good = Color(0xFFEDEDED), bad = Color(0xFFE8322B),
    holder = Color(0xFF050505), holderHi = Color(0xFF2A2A2A), table = Color(0xFF0A0A0A),
    wood = Color(0xFFF2F2F2), woodDark = Color(0xFFB5B5B5), woodLight = Color(0xFFFFFFFF),
    card = Color(0xFFFFFFFF), cardInk = Color(0xFF000000),
)

/** Minimal – light: paper white, black ink, one red accent. */
val MinimalLightPalette = Palette(
    dark = false,
    bgTop = Color(0xFFF6F6F4), bgBottom = Color(0xFFEAEAE6), felt = Color(0xFFEFEFEB),
    glow1 = Color(0xFF000000), glow2 = Color(0xFFD7261F),
    surface = Color(0xFFFFFFFF), surfaceHi = Color(0xFFFAFAF8),
    onSurface = Color(0xFF0A0A0A), muted = Color(0xFF6F6F6F),
    accent = Color(0xFF0A0A0A), accent2 = Color(0xFFD7261F), accent3 = Color(0xFF0A0A0A),
    turquoise = Color(0xFF555555), violet = Color(0xFF777777),
    good = Color(0xFF111111), bad = Color(0xFFD7261F),
    holder = Color(0xFF111111), holderHi = Color(0xFF3A3A3A), table = Color(0xFFE2E2DE),
    wood = Color(0xFF1A1A1A), woodDark = Color(0xFF000000), woodLight = Color(0xFF4A4A4A),
    card = Color(0xFFFFFFFF), cardInk = Color(0xFF0A0A0A),
)

/** Accent colours offered in the design tab (the first entry = default of the design world). */
val AccentChoices: List<Long?> = listOf(null, 0xFFFFC93C, 0xFFFF5A5F, 0xFF3FA7FF, 0xFF7AA7FF, 0xFF2EC4B6, 0xFF8E6CFF, 0xFFFF8A2B, 0xFFFF6FC8, 0xFF6BBF3F, 0xFFE8322B, 0xFFFFFFFF)
val BackgroundChoices: List<Long?> = listOf(null, 0xFF0B0B0F, 0xFF1B1C21, 0xFF0F3D4C, 0xFF14213D, 0xFF2D1B3D, 0xFF0F2F24, 0xFFFFF6E5, 0xFFF5F6F9, 0xFFFFFFFF, 0xFFEFE6FF, 0xFFE3F4EF)

fun luminance(c: Color): Float = 0.2126f * c.red + 0.7152f * c.green + 0.0722f * c.blue

/** Readable text colour on a coloured surface. */
fun onColor(c: Color): Color = if (luminance(c) > 0.55f) Color(0xFF1C1C24) else Color.White

/** Builds the palette from the design world, light/dark and the personal colours. */
fun buildPalette(d: DesignSettings, darkSetting: Boolean): Palette {
    // A custom background decides light/dark itself so text always stays readable.
    val dark = d.background?.let { luminance(Color(it)) < 0.45f } ?: darkSetting
    var p = when (d.style) {
        DesignStyle.PARTY -> if (dark) DarkPalette else LightPalette
        DesignStyle.GLASS -> if (dark) GlassDarkPalette else GlassLightPalette
        DesignStyle.MINIMAL -> if (dark) MinimalDarkPalette else MinimalLightPalette
    }
    d.accent?.let { a ->
        val c = Color(a)
        p = p.copy(accent = c, accent3 = if (d.style == DesignStyle.PARTY) p.accent3 else c, glow1 = c)
    }
    d.background?.let { b ->
        val c = Color(b)
        p = p.copy(bgTop = c, bgBottom = lerp(c, if (dark) Color.Black else Color(0xFF9A9A9A), 0.22f), felt = lerp(c, Color.Gray, 0.08f))
    }
    val br = d.brightness.coerceIn(0.8f, 1.2f)
    if (br != 1f) {
        fun adj(c: Color) = if (br > 1f) lerp(c, Color.White, (br - 1f) * 1.5f) else lerp(c, Color.Black, (1f - br) * 1.5f)
        p = p.copy(bgTop = adj(p.bgTop), bgBottom = adj(p.bgBottom), felt = adj(p.felt))
    }
    return p
}

/** Resolved shape/material tokens of the current design (read by all components). */
@Immutable
data class Look(
    val style: DesignStyle,
    val cardLook: CardLook,
    val pattern: BackgroundPattern,
    val corners: Float,
    val shadow: Float,
    val opacity: Float,
    val glass: Float,
    val particles: Boolean,
) {
    fun r(base: Dp): Dp = (base.value * corners).dp
    fun shadowDp(base: Dp): Dp = (base.value * shadow).dp
    /** Alpha used for panel / card fills. Glass panels are always somewhat translucent. */
    val panelAlpha: Float get() = if (cardLook == CardLook.GLASS) (opacity * 0.62f).coerceIn(0.18f, 0.85f) else opacity.coerceIn(0.35f, 1f)
    val isGlass get() = cardLook == CardLook.GLASS
    val isFlat get() = cardLook == CardLook.FLAT || cardLook == CardLook.OUTLINE
}

fun resolveLook(d: DesignSettings): Look = Look(
    style = d.style,
    cardLook = if (d.cardLook != CardLook.STYLE) d.cardLook else when (d.style) {
        DesignStyle.PARTY -> CardLook.PLASTIC
        DesignStyle.GLASS -> CardLook.GLASS
        DesignStyle.MINIMAL -> CardLook.OUTLINE
    },
    pattern = if (d.pattern != BackgroundPattern.STYLE) d.pattern else when (d.style) {
        DesignStyle.PARTY -> BackgroundPattern.GLOW
        DesignStyle.GLASS -> BackgroundPattern.GLOW
        DesignStyle.MINIMAL -> BackgroundPattern.DOTS
    },
    corners = d.corners.coerceIn(0.25f, 1.6f) * if (d.style == DesignStyle.MINIMAL) 0.7f else 1f,
    shadow = d.shadow.coerceIn(0f, 2f) * when (d.style) { DesignStyle.PARTY -> 1f; DesignStyle.GLASS -> 0.8f; DesignStyle.MINIMAL -> 0.25f },
    opacity = d.opacity.coerceIn(0.35f, 1f),
    glass = d.glass.coerceIn(0f, 1f),
    particles = d.particles,
)

/** Resolved animation tokens. */
@Immutable
data class Anim(val s: AnimSettings) {
    val level get() = s.level
    val reduced get() = s.level == AnimLevel.REDUCED
    /** Extra movements (RICH and MAX). */
    val rich get() = s.level >= AnimLevel.RICH
    val max get() = s.level == AnimLevel.MAX
    val cards get() = s.cards && !reduced
    val board get() = s.board && !reduced
    val pages get() = s.pages && !reduced
    val particles get() = s.particles && s.level >= AnimLevel.NORMAL
    val victory get() = s.victory
    val intro get() = s.intro && !reduced
    val sorting get() = s.sorting && !reduced
    /** Scales a duration by the speed setting (and shortens it for REDUCED). */
    fun ms(base: Int): Int = ((if (reduced) base * 0.4f else base.toFloat()) / s.speed.coerceIn(0.5f, 2f)).toInt().coerceAtLeast(1)
    /** Number of particles for a burst. */
    fun particleCount(base: Int): Int = when { !particles -> 0; max -> base * 2; rich -> (base * 1.4f).toInt(); else -> base }
}

/** Typography set of a design world. */
@Immutable
data class TypeSet(
    val hero: TextStyle, val title: TextStyle, val subheading: TextStyle, val heading: TextStyle, val button: TextStyle,
    val body: TextStyle, val bodyBold: TextStyle, val small: TextStyle, val smallBold: TextStyle, val tiny: TextStyle,
)

private fun typeSet(display: FontFamily, displayWeight: FontWeight, body: FontFamily, bodyW: FontWeight, bodyBoldW: FontWeight, track: Float, scale: Float) = TypeSet(
    hero = TextStyle(fontFamily = display, fontWeight = displayWeight, fontSize = (46 * scale).sp, lineHeight = (50 * scale).sp, letterSpacing = (track * 2).sp),
    title = TextStyle(fontFamily = display, fontWeight = displayWeight, fontSize = (30 * scale).sp, lineHeight = (34 * scale).sp, letterSpacing = track.sp),
    subheading = TextStyle(fontFamily = display, fontWeight = displayWeight, fontSize = (22 * scale).sp, lineHeight = (27 * scale).sp, letterSpacing = track.sp),
    heading = TextStyle(fontFamily = display, fontWeight = displayWeight, fontSize = (19 * scale).sp, lineHeight = (23 * scale).sp),
    button = TextStyle(fontFamily = display, fontWeight = displayWeight, fontSize = (17 * scale).sp),
    body = TextStyle(fontFamily = body, fontWeight = bodyW, fontSize = (15.5 * scale).sp, lineHeight = (21 * scale).sp),
    bodyBold = TextStyle(fontFamily = body, fontWeight = bodyBoldW, fontSize = (15.5 * scale).sp, lineHeight = (21 * scale).sp),
    small = TextStyle(fontFamily = body, fontWeight = bodyW, fontSize = (13.5 * scale).sp, lineHeight = (18 * scale).sp),
    smallBold = TextStyle(fontFamily = body, fontWeight = bodyBoldW, fontSize = (13.5 * scale).sp, lineHeight = (18 * scale).sp),
    tiny = TextStyle(fontFamily = body, fontWeight = bodyBoldW, fontSize = (11.5 * scale).sp, lineHeight = (14.5 * scale).sp),
)

val PartyType = typeSet(Fredoka, FontWeight.SemiBold, Nunito, FontWeight.Medium, FontWeight.ExtraBold, 0f, 1f)
/** Glass: system sans serif (Roboto on most devices) with light weights and tight tracking. */
val GlassType = typeSet(FontFamily.SansSerif, FontWeight.Medium, FontFamily.SansSerif, FontWeight.Normal, FontWeight.SemiBold, -0.4f, 0.97f)
/** Minimal: technical monospace headings, plain sans text. */
val MinimalType = typeSet(FontFamily.Monospace, FontWeight.Bold, FontFamily.SansSerif, FontWeight.Normal, FontWeight.Medium, 0.6f, 0.95f)

fun typeFor(style: DesignStyle) = when (style) {
    DesignStyle.PARTY -> PartyType
    DesignStyle.GLASS -> GlassType
    DesignStyle.MINIMAL -> MinimalType
}

/** The five player colours. Text on them uses [onPlayerColor]. */
val PlayerColors = listOf(Color(0xFFFF5A5F), Color(0xFFFFC93C), Color(0xFF2EC4A6), Color(0xFF3FA7FF), Color(0xFF8E6CFF))
val PlayerColorNames = listOf("Koralle" to "Coral", "Gelb" to "Yellow", "Minze" to "Mint", "Blau" to "Blue", "Violett" to "Violet")

fun playerColor(i: Int) = PlayerColors[((i % PlayerColors.size) + PlayerColors.size) % PlayerColors.size]

/** Dark text on light player colours keeps the contrast ≥ 4.5:1. */
fun onPlayerColor(i: Int): Color = if (luminance(playerColor(i)) > 0.45f) Color(0xFF2B2B3A) else Color.White

val LocalPalette = staticCompositionLocalOf { LightPalette }
val LocalLook = staticCompositionLocalOf { resolveLook(DesignSettings()) }
val LocalAnim = staticCompositionLocalOf { Anim(AnimSettings()) }
val LocalTypeSet = staticCompositionLocalOf { PartyType }
val LocalLang = staticCompositionLocalOf { Lang.DE }
/** True for the REDUCED animation level (kept for the many places that only need a yes/no). */
val LocalReduceMotion = staticCompositionLocalOf { false }
val LocalLargeTargets = staticCompositionLocalOf { false }

/** Inline translation: every UI text is written in both languages at its point of use. */
@Composable
fun tr(de: String, en: String): String = if (LocalLang.current == Lang.DE) de else en

/** Type scale of the current design world. */
object Type {
    val hero: TextStyle @Composable @ReadOnlyComposable get() = LocalTypeSet.current.hero
    val title: TextStyle @Composable @ReadOnlyComposable get() = LocalTypeSet.current.title
    val subheading: TextStyle @Composable @ReadOnlyComposable get() = LocalTypeSet.current.subheading
    val heading: TextStyle @Composable @ReadOnlyComposable get() = LocalTypeSet.current.heading
    val button: TextStyle @Composable @ReadOnlyComposable get() = LocalTypeSet.current.button
    val body: TextStyle @Composable @ReadOnlyComposable get() = LocalTypeSet.current.body
    val bodyBold: TextStyle @Composable @ReadOnlyComposable get() = LocalTypeSet.current.bodyBold
    val small: TextStyle @Composable @ReadOnlyComposable get() = LocalTypeSet.current.small
    val smallBold: TextStyle @Composable @ReadOnlyComposable get() = LocalTypeSet.current.smallBold
    val tiny: TextStyle @Composable @ReadOnlyComposable get() = LocalTypeSet.current.tiny
}

@Composable
fun SchaetzTheme(
    dark: Boolean, lang: Lang, design: DesignSettings = DesignSettings(), anim: AnimSettings = AnimSettings(),
    largeTargets: Boolean = false, textScale: Float = 1f, content: @Composable () -> Unit,
) {
    val p = buildPalette(design, dark)
    val scheme = if (p.dark) darkColorScheme(primary = p.accent, secondary = p.accent2, background = p.bgTop, surface = p.surface, onSurface = p.onSurface)
                 else lightColorScheme(primary = p.accent3, secondary = p.accent2, background = p.bgTop, surface = p.surface, onSurface = p.onSurface)
    val base = LocalDensity.current
    val density = Density(base.density, (base.fontScale * textScale).coerceIn(0.85f, 2.0f))
    val a = Anim(anim)
    CompositionLocalProvider(
        LocalPalette provides p, LocalLook provides resolveLook(design), LocalAnim provides a, LocalTypeSet provides typeFor(design.style),
        LocalLang provides lang, LocalReduceMotion provides a.reduced, LocalLargeTargets provides largeTargets, LocalDensity provides density,
    ) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
