package de.schaetzit.app

import android.os.Bundle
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
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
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
import de.schaetzit.app.ui.screens.StatsScreen
import de.schaetzit.app.ui.theme.SchaetzTheme

class MainActivity : ComponentActivity() {
    private val vm: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { App(vm) }
    }

    override fun onPause() { super.onPause(); vm.sound.pauseMusic() }
    override fun onResume() { super.onResume(); if (vm.settings.value.music) vm.sound.resumeMusic() }
}

@Composable
fun App(vm: AppViewModel) {
    val settings by vm.settings.collectAsState()
    val stack by vm.stack.collectAsState()
    val dark = when (settings.theme) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    SchaetzTheme(dark = dark, lang = vm.lang, reduceMotion = settings.reduceMotion) {
        BackHandler(enabled = stack.size > 1) { vm.back() }
        AppBackground {
            AnimatedContent(
                targetState = stack.last(),
                transitionSpec = {
                    if (settings.reduceMotion) fadeIn(tween(120)) togetherWith fadeOut(tween(120))
                    else (fadeIn(tween(260)) + scaleIn(tween(320), initialScale = 0.94f)) togetherWith fadeOut(tween(180))
                },
                label = "screen",
                modifier = Modifier.fillMaxSize().safeDrawingPadding(),
            ) { screen ->
                when (screen) {
                    Screen.Menu -> MainMenu(vm)
                    is Screen.Wizard -> SetupWizard(vm, screen.mode)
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
