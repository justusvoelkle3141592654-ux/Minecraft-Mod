package de.schaetzit.app

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.unit.center
import androidx.test.core.app.ApplicationProvider
import de.schaetzit.core.stats.GameMode
import de.schaetzit.core.model.GameAction
import de.schaetzit.core.model.GameConfig
import de.schaetzit.core.model.Lang
import de.schaetzit.core.model.Phase
import de.schaetzit.core.model.Player
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.test.assertEquals

/**
 * Drives the real Compose UI with touch gestures (no buttons) through a complete round setup
 * and the first turns, and stores screenshots in build/screenshots for visual review.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class UiFlowTest {
    @get:Rule val rule = androidx.compose.ui.test.junit4.createAndroidComposeRule<androidx.activity.ComponentActivity>()

    private val outDir = File("build/screenshots").apply { mkdirs() }

    private fun shot(name: String) {
        rule.mainClock.advanceTimeBy(1500)
        val view = rule.activity.window.decorView
        val img = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        rule.runOnUiThread { view.draw(android.graphics.Canvas(img)) }
        File(outDir, "$name.png").outputStream().use { img.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun vm(): AppViewModel {
        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        return AppViewModel(app).also { it.updateSettings { s -> s.copy(music = false, sfx = false, lang = Lang.DE) } }
    }

    @Test fun menuAndScreens() {
        val vm = vm()
        rule.mainClock.autoAdvance = false
        rule.setContent { App(vm) }
        shot("01_menu")
        vm.navigate(Screen.Wizard()); shot("02_wizard_mode")
        vm.back(); vm.navigate(Screen.Stats); shot("03_stats")
        vm.back(); vm.navigate(Screen.SettingsScreen); shot("04_settings")
        vm.back(); vm.navigate(Screen.Rules); shot("05_rules")
        vm.back(); vm.navigate(Screen.OnlineLobby); shot("06_online")
        vm.back(); vm.navigate(Screen.Categories); shot("07_categories")
        vm.back(); vm.navigate(Screen.About); shot("08_about")
    }

    @Test fun roundIsPlayedWithGestures() {
        val vm = vm()
        rule.mainClock.autoAdvance = false
        rule.setContent { App(vm) }
        // Two humans on one device, pass screen off so we can play both sides.
        vm.updateSettings { it.copy(passScreen = false) }
        vm.startLocalGame(GameConfig(listOf(Player("h0", "Anna", 0), Player("h1", "Ben", 3)), firstStarter = 0, seed = 11), GameMode.LOCAL)
        val session = vm.session.value!!
        fun phase() = session.state.value!!.phase
        shot("10_draw")

        // 1. drag the bottom card up from the stack
        rule.onNodeWithTag("handcard").performTouchInput { swipeUp(startY = bottom - 10f, endY = top - height * 0.8f, durationMillis = 400) }
        rule.mainClock.advanceTimeBy(800)
        assertEquals(Phase.FLIP_TO_BACK, phase())
        // 2. swipe the holder to flip it
        rule.onNodeWithTag("holder").performTouchInput { swipeLeft(durationMillis = 400) }
        rule.mainClock.advanceTimeBy(1200)
        assertEquals(Phase.INSERT_CARD, phase())
        shot("11_holder_back")
        // 3. slide the card into the holder from below
        rule.onNodeWithTag("handcard").performTouchInput { swipeUp(startY = top + 20f, endY = top - height * 1.2f, durationMillis = 500) }
        rule.mainClock.advanceTimeBy(800)
        assertEquals(Phase.FLIP_TO_FRONT, phase())
        // 4. flip back
        rule.onNodeWithTag("holder").performTouchInput { swipeLeft(durationMillis = 400) }
        rule.mainClock.advanceTimeBy(1200)
        assertEquals(Phase.CLOSE_WINDOW, phase())
        shot("12_window_open")
        // 5. drag the beam onto the control window
        val beam = rule.onNodeWithTag("beam").getBoundsInRoot()
        val holder = rule.onNodeWithTag("holder").getBoundsInRoot()
        val dy = (holder.bottom - beam.top).value * rule.density.density
        rule.onNodeWithTag("beam").performTouchInput { swipe(center, Offset(center.x, center.y + dy - height * 2f), 600) }
        rule.mainClock.advanceTimeBy(1000)
        assertEquals(Phase.REVEAL_FIRST, phase())
        // 6. push the card up
        rule.onNodeWithTag("holder").performTouchInput { swipeUp(startY = bottom * 0.7f, endY = top + 10f, durationMillis = 500) }
        rule.mainClock.advanceTimeBy(1000)
        assertEquals(Phase.PLACE, phase())
        shot("13_place")

        // 7. drag both pending blocks onto the rail
        val s0 = session.state.value!!
        fun dragToRail(item: Int, toRightEnd: Boolean) {
            val rail = rule.onNodeWithTag("rail").getBoundsInRoot()
            val b = rule.onNodeWithTag("block_$item").getBoundsInRoot()
            val density = rule.density.density
            val target = Offset(
                ((if (toRightEnd) rail.right - 30.dpv() else rail.left + 30.dpv()).value) * density,
                ((rail.top + rail.bottom).value / 2f) * density,
            )
            val start = Offset(((b.left + b.right).value / 2f) * density, ((b.top + b.bottom).value / 2f) * density)
            rule.onRoot().performTouchInput { swipe(start, target, 700) }
            rule.mainClock.advanceTimeBy(1000)
        }
        dragToRail(s0.pendingItems[0], false)
        dragToRail(1, true)
        assertEquals(2, session.state.value!!.arrangement.size)
        shot("14_placed")
        rule.onNodeWithText("Fertig – weitergeben").performClick()
        rule.mainClock.advanceTimeBy(1000)
        assertEquals(Phase.DECIDE, phase())
        assertEquals(1, session.state.value!!.current)
        shot("15_decide")

        // 8. Ben doubts by pulling the beam away
        rule.onNodeWithTag("beam").performTouchInput { swipe(center, Offset(center.x, center.y + height * 4f), 500) }
        rule.mainClock.advanceTimeBy(1200)
        shot("16_doubt_drama")
        rule.mainClock.advanceTimeBy(4000)
        val afterDoubt = session.state.value!!
        assert(afterDoubt.phase == Phase.CORRECT_BLOCKS || afterDoubt.phase == Phase.CLOSE_AFTER_WRONG_DOUBT)
        shot("17_after_doubt")
    }

    private fun Int.dpv() = androidx.compose.ui.unit.Dp(this.toFloat())
}
