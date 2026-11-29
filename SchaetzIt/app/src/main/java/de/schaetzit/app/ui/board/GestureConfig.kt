package de.schaetzit.app.ui.board

/**
 * All gesture thresholds and physics values in one place (see docs/GESTURES.md).
 * Distances in dp, speeds in dp/s, angles in degrees.
 */
object GestureConfig {
    // --- lifting objects
    /** Scale of a lifted object. */
    const val LIFT_SCALE = 1.08f
    /** Maximum tilt depending on horizontal speed. */
    const val MAX_TILT_DEG = 6f
    /** Horizontal speed (dp/s) at which the maximum tilt is reached. */
    const val TILT_FULL_SPEED = 1500f

    // --- springs (snap / rubber band)
    const val SPRING_DAMPING = 0.70f
    const val SPRING_STIFFNESS = 400f

    // --- A: draw a card from the stack
    /** Commit if the card was pulled up by more than this share of its height. */
    const val DRAW_COMMIT_FRACTION = 0.40f
    /** ... or flung upwards faster than this. */
    const val DRAW_FLING_DP_S = 1200f

    // --- B: flip the card holder
    /** Commit if the swipe covers more than this share of the holder width. */
    const val FLIP_COMMIT_FRACTION = 0.35f
    const val FLIP_FLING_DP_S = 800f

    // --- C: insert the card
    /** Commit when the top edge of the card is this far (share of card height) inside the slot. */
    const val INSERT_COMMIT_FRACTION = 0.30f
    const val INSERT_FLING_DP_S = 1000f

    // --- D: wooden beam
    /** Catch radius around the control window for placing the beam. */
    const val BEAM_CATCH_DP = 48f
    /** Pulling the beam further than this away from the window (and releasing) means "doubt". */
    const val BEAM_DOUBT_DISTANCE_DP = 72f

    // --- E: push the card up
    /** Commit when the card was pushed up by more than this share of one item row. */
    const val PUSH_COMMIT_FRACTION = 0.45f
    const val PUSH_FLING_DP_S = 900f

    // --- F: blocks
    /** Vertical catch zone around the arrow field (in block heights). */
    const val RAIL_CATCH_ABOVE = 0.9f
    const val RAIL_CATCH_BELOW = 0.7f
    /** A drop in the tray is "invalid" and triggers a small shake (dp amplitude). */
    const val SHAKE_DP = 7f

    /** Edge zones that are excluded from system back gestures. */
    const val EDGE_EXCLUSION_DP = 24f
}
