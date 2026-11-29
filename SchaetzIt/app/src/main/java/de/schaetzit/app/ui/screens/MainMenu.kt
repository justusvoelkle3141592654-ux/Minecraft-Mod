package de.schaetzit.app.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.schaetzit.app.AppViewModel
import de.schaetzit.app.Screen
import de.schaetzit.app.ui.components.BlockView
import de.schaetzit.app.ui.components.GlossyButton
import de.schaetzit.app.ui.theme.LocalPalette
import de.schaetzit.app.ui.theme.LocalReduceMotion
import de.schaetzit.app.ui.theme.Type
import de.schaetzit.app.ui.theme.tr
import de.schaetzit.core.BlockColor
import kotlin.math.sin

@Composable
fun MainMenu(vm: AppViewModel) {
    val p = LocalPalette.current
    val reduce = LocalReduceMotion.current
    val statsVersion by vm.statsVersion.collectAsState()
    val hasSave = remember(statsVersion) { vm.repo.hasSavedGame() }
    val t = rememberInfiniteTransition(label = "logo")
    val wobble by t.animateFloat(-1f, 1f, infiniteRepeatable(tween(2200), RepeatMode.Reverse), label = "w")
    val float by t.animateFloat(0f, 6.283f, infiniteRepeatable(tween(5000, easing = LinearEasing)), label = "f")

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(18.dp))
        // floating blocks
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(BlockColor.CORAL, BlockColor.SUN, BlockColor.MINT, BlockColor.SKY, BlockColor.GRAPE).forEachIndexed { i, c ->
                BlockView(c, 40.dp, Modifier.graphicsLayer {
                    translationY = if (reduce) 0f else sin(float + i * 0.9f) * 10f
                    rotationZ = if (reduce) 0f else sin(float + i) * 8f
                })
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            "Schätz it!",
            style = Type.hero.copy(fontSize = 54.sp),
            color = p.accent,
            modifier = Modifier.graphicsLayer { rotationZ = if (reduce) -3f else -3f + wobble * 1.5f },
        )
        Text(tr("Das Schätz- und Bluffspiel", "The estimating & bluffing game"), style = Type.bodyBold, color = p.onSurface, textAlign = TextAlign.Center)
        Spacer(Modifier.height(26.dp))

        val items = buildList {
            add(MenuItem(tr("Spiel starten", "Start game"), tr("Schnell gegen den Computer", "Quick game vs. computer"), Icons.Default.PlayArrow, p.accent, Color(0xFF231A47)) { vm.quickStart() })
            if (hasSave) add(MenuItem(tr("Spiel fortsetzen", "Continue game"), null, Icons.Default.History, p.good, Color.White) { vm.resume() })
            add(MenuItem(tr("Neues Spiel", "New game"), tr("Mit Einrichtungsassistent", "With setup wizard"), Icons.Default.Add, p.accent2, Color.White) { vm.navigate(Screen.Wizard()) })
            add(MenuItem(tr("Spielmodus", "Game mode"), tr("Lokal · Online · Gegen KI", "Local · Online · Vs. AI"), Icons.Default.SportsEsports, p.accent3, Color.White) { vm.navigate(Screen.Wizard(null)) })
            add(MenuItem(tr("Fragen-Kategorien", "Question categories"), null, Icons.Default.Category, Color(0xFF9B5DE5), Color.White) { vm.navigate(Screen.Categories) })
            add(MenuItem(tr("Statistiken", "Statistics"), null, Icons.Default.BarChart, Color(0xFF2BB8A0), Color.White) { vm.navigate(Screen.Stats) })
            add(MenuItem(tr("Einstellungen", "Settings"), null, Icons.Default.Settings, Color(0xFF6C7AA0), Color.White) { vm.navigate(Screen.SettingsScreen) })
            add(MenuItem(tr("Spielregeln", "Rules"), null, Icons.AutoMirrored.Filled.MenuBook, Color(0xFFFF8A2B), Color.White) { vm.navigate(Screen.Rules) })
            add(MenuItem(tr("Über das Spiel", "About"), null, Icons.Default.Info, Color(0xFF8A94A6), Color.White) { vm.navigate(Screen.About) })
        }
        Column(Modifier.widthIn(max = 440.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            items.forEachIndexed { i, item ->
                val a = remember { Animatable(if (reduce) 1f else 0f) }
                LaunchedEffect(Unit) { kotlinx.coroutines.delay(i * 60L); a.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = 250f)) }
                Column(Modifier.graphicsLayer { translationX = (1f - a.value) * 300f; alpha = a.value.coerceIn(0f, 1f) }) {
                    GlossyButton(item.label, Modifier.fillMaxWidth(), color = item.color, textColor = item.textColor, icon = item.icon, height = if (i == 0) 64.dp else 54.dp, onClick = item.onClick)
                    if (item.sub != null) Text(item.sub, style = Type.small, color = p.muted, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 6.dp))
                }
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

private data class MenuItem(
    val label: String, val sub: String?, val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val color: Color, val textColor: Color, val onClick: () -> Unit,
)
