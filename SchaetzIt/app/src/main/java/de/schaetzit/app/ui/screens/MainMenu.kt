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
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.schaetzit.app.AppViewModel
import de.schaetzit.app.Screen
import de.schaetzit.app.ui.board.Scrim
import de.schaetzit.app.ui.components.BlockView
import de.schaetzit.app.ui.components.GlossyButton
import de.schaetzit.app.ui.components.Panel
import de.schaetzit.app.ui.theme.LocalPalette
import de.schaetzit.app.ui.theme.LocalReduceMotion
import de.schaetzit.app.ui.theme.Type
import de.schaetzit.app.ui.theme.tr
import de.schaetzit.core.model.BlockColor
import de.schaetzit.core.stats.GameMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date
import kotlin.math.sin

/** Short animated intro: the blocks drop into a row, then the title appears. Tap to skip. */
@Composable
fun SplashScreen(vm: AppViewModel) {
    val p = LocalPalette.current
    val reduce = LocalReduceMotion.current
    val drops = remember { List(5) { Animatable(if (reduce) 1f else 0f) } }
    val title = remember { Animatable(if (reduce) 1f else 0f) }
    LaunchedEffect(Unit) {
        drops.forEachIndexed { i, a -> launch { delay(i * 110L); a.animateTo(1f, spring(0.45f, 260f)) } }
        delay(600); title.animateTo(1f, spring(0.55f, 200f))
        delay(if (reduce) 300 else 900)
        vm.replaceTop(Screen.Menu)
    }
    Box(Modifier.fillMaxSize().clickable(remember { MutableInteractionSource() }, null) { vm.replaceTop(Screen.Menu) }, contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(BlockColor.CORAL, BlockColor.SUN, BlockColor.TURQUOISE, BlockColor.SKY, BlockColor.VIOLET).forEachIndexed { i, c ->
                    BlockView(c, 48.dp, Modifier.graphicsLayer { translationY = (1f - drops[i].value) * -900f; rotationZ = (1f - drops[i].value) * 40f })
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("Schätz it!", style = Type.hero.copy(fontSize = 58.sp), color = p.accent2,
                modifier = Modifier.graphicsLayer { scaleX = title.value; scaleY = title.value; alpha = title.value.coerceIn(0f, 1f); rotationZ = -3f })
            Text(tr("Tippen zum Überspringen", "Tap to skip"), style = Type.small, color = p.muted)
        }
    }
}

@Composable
fun MainMenu(vm: AppViewModel) {
    val p = LocalPalette.current
    val reduce = LocalReduceMotion.current
    val statsVersion by vm.statsVersion.collectAsState()
    val settings by vm.settings.collectAsState()
    val saved = remember(statsVersion) { vm.repo.loadSavedGame() }
    var askOverwrite by remember { mutableStateOf(false) }
    var showModes by remember { mutableStateOf(false) }
    var discardNotice by remember { mutableStateOf(vm.repo.discardedOldSave) }
    val t = rememberInfiniteTransition(label = "logo")
    val wobble by t.animateFloat(-1f, 1f, infiniteRepeatable(tween(2200), RepeatMode.Reverse), label = "w")
    val float by t.animateFloat(0f, 6.283f, infiniteRepeatable(tween(5000, easing = LinearEasing)), label = "f")

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(BlockColor.CORAL, BlockColor.SUN, BlockColor.TURQUOISE, BlockColor.SKY, BlockColor.VIOLET).forEachIndexed { i, c ->
                    BlockView(c, 40.dp, Modifier.graphicsLayer {
                        translationY = if (reduce) 0f else sin(float + i * 0.9f) * 10f
                        rotationZ = if (reduce) 0f else sin(float + i) * 8f
                    })
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("Schätz it!", style = Type.hero.copy(fontSize = 54.sp), color = p.accent2,
                modifier = Modifier.graphicsLayer { rotationZ = if (reduce) -3f else -3f + wobble * 1.5f })
            Text(tr("Das Schätz- und Bluffspiel", "The estimating & bluffing game"), style = Type.bodyBold, color = p.onSurface, textAlign = TextAlign.Center)
            Spacer(Modifier.height(22.dp))

            val df = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
            val items = buildList {
                add(MenuItem(tr("Spiel starten", "Start game"), tr("Mit deinen letzten Einstellungen", "With your last settings"), Icons.Default.PlayArrow, p.accent, Color(0xFF2B2B3A)) {
                    vm.navigate(Screen.Wizard(settings.lastMode, overview = true))
                })
                add(MenuItem(tr("Spiel fortsetzen", "Continue game"),
                    saved?.let {
                        val mode = when (it.mode) { GameMode.AI -> tr("gegen KI", "vs. AI"); GameMode.LOCAL -> tr("ein Gerät", "one device"); GameMode.ONLINE -> "online" }
                        "$mode · ${it.state.players.joinToString { pl -> pl.name }} · " + tr("Runde ${it.state.round + 1}/${it.state.totalRounds}", "round ${it.state.round + 1}/${it.state.totalRounds}") + " · " + df.format(Date(it.savedAt))
                    } ?: tr("Kein gespeichertes Spiel", "No saved game"),
                    Icons.Default.History, p.good, Color.White, enabled = saved != null) { vm.resume() })
                add(MenuItem(tr("Neues Spiel", "New game"), tr("Assistent von vorn", "Wizard from the start"), Icons.Default.Add, p.accent2, Color.White) {
                    if (saved != null) askOverwrite = true else vm.navigate(Screen.Wizard())
                })
                add(MenuItem(tr("Spielmodus", "Game mode"), tr("Ein Gerät · Online · Gegen KI", "One device · Online · Vs. AI"), Icons.Default.SportsEsports, p.accent3, Color.White) { showModes = true })
                add(MenuItem(tr("Fragen-Kategorien", "Question categories"), null, Icons.Default.Category, p.violet, Color.White) { vm.navigate(Screen.Categories) })
                add(MenuItem(tr("Statistiken", "Statistics"), null, Icons.Default.BarChart, p.turquoise, Color.White) { vm.navigate(Screen.Stats) })
                add(MenuItem(tr("Einstellungen", "Settings"), null, Icons.Default.Settings, Color(0xFF5D6475), Color.White) { vm.navigate(Screen.SettingsScreen) })
                add(MenuItem(tr("Spielregeln", "Rules"), null, Icons.AutoMirrored.Filled.MenuBook, Color(0xFFFF8A2B), Color.White) { vm.navigate(Screen.Rules) })
                add(MenuItem(tr("Über das Spiel", "About"), null, Icons.Default.Info, Color(0xFF8A94A6), Color.White) { vm.navigate(Screen.About) })
            }
            Column(Modifier.widthIn(max = 440.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items.forEachIndexed { i, item ->
                    val a = remember { Animatable(if (reduce) 1f else 0f) }
                    LaunchedEffect(Unit) { delay(i * 60L); a.animateTo(1f, spring(0.6f, 240f)) }
                    Column(Modifier.graphicsLayer {
                        translationX = (1f - a.value) * 420f; rotationZ = (1f - a.value) * 12f; alpha = a.value.coerceIn(0f, 1f)
                    }) {
                        GlossyButton(item.label, Modifier.fillMaxWidth(), color = item.color, textColor = item.textColor, icon = item.icon,
                            height = if (i == 0) 64.dp else 54.dp, enabled = item.enabled, onClick = item.onClick)
                        if (item.sub != null) Text(item.sub, style = Type.small, color = p.muted, textAlign = TextAlign.Center,
                            modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 5.dp))
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }

        if (askOverwrite) Scrim(0.55f, onTap = { askOverwrite = false }) {
            Panel(Modifier.padding(24.dp).widthIn(max = 420.dp)) {
                Text(tr("Gespeichertes Spiel überschreiben?", "Overwrite saved game?"), style = Type.heading, color = p.onSurface)
                Text(tr("Ein neues Spiel ersetzt den gespeicherten Spielstand, sobald es startet.", "A new game replaces the saved game as soon as it starts."), style = Type.body, color = p.muted)
                Spacer(Modifier.height(14.dp))
                GlossyButton(tr("Ja, neues Spiel", "Yes, new game"), Modifier.fillMaxWidth(), color = p.accent2, textColor = Color.White) { askOverwrite = false; vm.navigate(Screen.Wizard()) }
                Spacer(Modifier.height(10.dp))
                GlossyButton(tr("Abbrechen", "Cancel"), Modifier.fillMaxWidth(), color = p.surfaceHi, textColor = p.onSurface) { askOverwrite = false }
            }
        }
        if (showModes) Scrim(0.55f, onTap = { showModes = false }) {
            Panel(Modifier.padding(24.dp).widthIn(max = 420.dp)) {
                Text(tr("Spielmodus wählen", "Choose a game mode"), style = Type.heading, color = p.onSurface)
                Spacer(Modifier.height(12.dp))
                listOf(
                    Triple(GameMode.AI, "🤖 " + tr("Gegen KI", "Against AI"), p.accent),
                    Triple(GameMode.LOCAL, "📱 " + tr("Multiplayer – ein Gerät", "Multiplayer – one device"), p.turquoise),
                    Triple(GameMode.ONLINE, "🌐 " + tr("Multiplayer – online", "Multiplayer – online"), p.accent3),
                ).forEach { (mode, label, color) ->
                    GlossyButton(label, Modifier.fillMaxWidth().padding(vertical = 5.dp), color = color, textColor = if (mode == GameMode.AI) Color(0xFF2B2B3A) else Color.White) {
                        showModes = false; vm.navigate(Screen.Wizard(mode))
                    }
                }
            }
        }
        if (discardNotice) Scrim(0.55f, onTap = { discardNotice = false; vm.repo.acknowledgeDiscardNotice() }) {
            Panel(Modifier.padding(24.dp).widthIn(max = 420.dp)) {
                Text(tr("Alter Spielstand verworfen", "Old saved game discarded"), style = Type.heading, color = p.onSurface)
                Text(tr("Der gespeicherte Spielstand stammt aus einer älteren App-Version und passt nicht mehr zur aktuellen Fragen-Datenbank.",
                        "The saved game comes from an older app version and no longer matches the current question database."), style = Type.body, color = p.muted)
                Spacer(Modifier.height(12.dp))
                GlossyButton("OK", Modifier.fillMaxWidth()) { discardNotice = false; vm.repo.acknowledgeDiscardNotice() }
            }
        }
    }
}

private data class MenuItem(
    val label: String, val sub: String?, val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val color: Color, val textColor: Color, val enabled: Boolean = true, val onClick: () -> Unit,
)
