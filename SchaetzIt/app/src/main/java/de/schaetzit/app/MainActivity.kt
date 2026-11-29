package de.schaetzit.app

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideOutHorizontally
import de.schaetzit.app.ui.theme.LocalAnim
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import de.schaetzit.app.audio.MusicTrack
import de.schaetzit.app.data.ThemeMode
import de.schaetzit.app.ui.components.AppBackground
import de.schaetzit.app.ui.screens.AboutScreen
import de.schaetzit.app.ui.screens.CategoriesScreen
import de.schaetzit.app.ui.screens.GameScreen
import de.schaetzit.app.ui.screens.MainMenu
import de.schaetzit.app.ui.screens.OnlineLobbyScreen
import de.schaetzit.app.ui.screens.RulesScreen
import de.schaetzit.app.ui.screens.SettingsScreen
import de.schaetzit.app.ui.screens.SetupWizard
import de.schaetzit.app.ui.screens.SplashScreen
import de.schaetzit.app.ui.screens.StatsScreen
import de.schaetzit.app.ui.theme.SchaetzTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val vm: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        lifecycleScope.launch {
            vm.secure.collect { on ->
                if (on) window.addFlags(WindowManager.LayoutParams.FLAG_SECURE) else window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
            }
        }
        setContent { App(vm) }
    }

    override fun onPause() { super.onPause(); vm.sound.pauseMusic() }
    override fun onResume() { super.onResume(); vm.sound.resumeMusic() }
}

@Composable
fun App(vm: AppViewModel) {
    val settings by vm.settings.collectAsState()
    val stack by vm.stack.collectAsState()
    val top = stack.last()
    val dark = when (settings.theme) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    LaunchedEffect(top is Screen.Game, settings.music) {
        vm.sound.setMusic(if (top is Screen.Game) MusicTrack.GAME else MusicTrack.MENU)
    }
    SchaetzTheme(dark = dark, lang = vm.lang, design = settings.design, anim = settings.anim, largeTargets = settings.largeTargets, textScale = settings.textScale) {
        val anim = LocalAnim.current
        BackHandler(enabled = stack.size > 1) { vm.back() }
        AppBackground {
            AnimatedContent(
                targetState = top,
                transitionSpec = {
                    // Page transitions: overlapping (incoming scales/slides in while the old page
                    // recedes in depth). Depth and parallax grow with the animation level.
                    val forward = initialState in stack // the old page is still below → we went forward
                    when {
                        !anim.pages -> fadeIn(tween(anim.ms(90))) togetherWith fadeOut(tween(anim.ms(90)))
                        anim.rich -> (fadeIn(tween(anim.ms(320))) + scaleIn(tween(anim.ms(420)), initialScale = 0.9f) +
                            slideInHorizontally(tween(anim.ms(420))) { if (forward) it / 5 else -it / 5 }) togetherWith
                            (fadeOut(tween(anim.ms(300))) + scaleOut(tween(anim.ms(420)), targetScale = 1.06f) +
                                slideOutHorizontally(tween(anim.ms(420))) { if (forward) -it / 8 else it / 8 })
                        else -> (fadeIn(tween(anim.ms(260))) + scaleIn(tween(anim.ms(320)), initialScale = 0.96f) + slideInHorizontally(tween(anim.ms(320))) { it / 14 }) togetherWith
                            (fadeOut(tween(anim.ms(220))) + scaleOut(tween(anim.ms(320)), targetScale = 1.02f))
                    }
                },
                label = "screen",
                modifier = Modifier.fillMaxSize().safeDrawingPadding(),
            ) { screen ->
                when (screen) {
                    Screen.Splash -> SplashScreen(vm)
                    Screen.Menu -> MainMenu(vm)
                    is Screen.Wizard -> SetupWizard(vm, screen.mode, screen.overview)
                    Screen.Game -> GameScreen(vm)
                    Screen.Stats -> StatsScreen(vm)
                    Screen.SettingsScreen -> SettingsScreen(vm)
                    Screen.Rules -> RulesScreen(vm)
                    Screen.About -> AboutScreen(vm)
                    Screen.Categories -> CategoriesScreen(vm)
                    Screen.OnlineLobby -> OnlineLobbyScreen(vm)
                }
            }
        }
    }
}
