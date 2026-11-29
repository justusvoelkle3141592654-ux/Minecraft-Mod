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
    SchaetzTheme(dark = dark, lang = vm.lang, reduceMotion = settings.reduceMotion, largeTargets = settings.largeTargets, textScale = settings.textScale) {
        BackHandler(enabled = stack.size > 1) { vm.back() }
        AppBackground {
            AnimatedContent(
                targetState = top,
                transitionSpec = {
                    if (settings.reduceMotion) fadeIn(tween(120)) togetherWith fadeOut(tween(120))
                    else (fadeIn(tween(280)) + scaleIn(tween(320), initialScale = 0.95f) + slideInHorizontally(tween(320)) { it / 12 }) togetherWith fadeOut(tween(200))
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
