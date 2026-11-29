package de.schaetzit.app.data

import kotlinx.serialization.Serializable

/** The three design worlds (spec V3, part 1). All of them offer exactly the same functions. */
@Serializable
enum class DesignStyle {
    /** Black/anthracite surfaces, translucent glass panels, soft light reflections. */
    GLASS,
    /** The colourful, plastic party look of versions 1 and 2 (default). */
    PARTY,
    /** Black and white, dot grid, technical typography, few accents. */
    MINIMAL,
}

/** Background treatment; [STYLE] uses the default of the chosen design world. */
@Serializable
enum class BackgroundPattern { STYLE, PLAIN, GRADIENT, GLOW, DOTS, GRID }

/** Look of cards, holder and blocks; [STYLE] uses the default of the chosen design world. */
@Serializable
enum class CardLook { STYLE, PLASTIC, GLASS, FLAT, OUTLINE }

/**
 * Personalisation of the design (spec V3, part 2). Every value is applied immediately and stored.
 * Colours are ARGB values; null means "default of the design world".
 */
@Serializable
data class DesignSettings(
    val style: DesignStyle = DesignStyle.PARTY,
    val accent: Long? = null,
    val background: Long? = null,
    val pattern: BackgroundPattern = BackgroundPattern.STYLE,
    /** Opacity of panels and cards, 0.35 (very transparent) .. 1.0 (opaque). */
    val opacity: Float = 0.9f,
    /** Strength of glass effects (reflections, frosted edges, blur of background lights) 0..1. */
    val glass: Float = 0.7f,
    /** Shadow strength 0 (none) .. 2 (strong). */
    val shadow: Float = 1f,
    val cardLook: CardLook = CardLook.STYLE,
    /** Corner rounding factor 0.25 (sharp) .. 1.6 (very round). */
    val corners: Float = 1f,
    /** Floating particles in the background. */
    val particles: Boolean = true,
    /** Overall brightness of the background 0.8 .. 1.2. */
    val brightness: Float = 1f,
)

/** Animation intensity levels (spec V3, part 7). */
@Serializable
enum class AnimLevel { REDUCED, NORMAL, RICH, MAX }

@Serializable
data class AnimSettings(
    val level: AnimLevel = AnimLevel.NORMAL,
    /** Speed factor: 0.5 = slow, 1 = normal, 2 = fast. */
    val speed: Float = 1f,
    val cards: Boolean = true,
    val board: Boolean = true,
    val intro: Boolean = true,
    val pages: Boolean = true,
    val particles: Boolean = true,
    val victory: Boolean = true,
    val sorting: Boolean = true,
)

/** Sorting and play comfort (spec V3, part 5). */
@Serializable
data class PlaySettings(
    /**
     * Automatic comfort sorting. Only applied where the order is already decided by the rules
     * (values visible): correcting the row after a justified doubt and showing the solution at the
     * end of a round. Never for the player's own estimate or the secret final re-sort.
     */
    val autoSort: Boolean = false,
    val sortAnimation: Boolean = true,
    /** Delay between two automatic moves in ms (lower = faster). */
    val sortStepMillis: Int = 380,
    /** Blocks are magnetically pulled into the nearest slot while dragging. */
    val autoSnap: Boolean = true,
    /** Thin lines between the slots on the arrow field. */
    val guideLines: Boolean = false,
    /** Glowing marker where the dragged block would be inserted. */
    val positionHints: Boolean = true,
    /** Ask before an automatic action is carried out. */
    val confirmAuto: Boolean = false,
)
