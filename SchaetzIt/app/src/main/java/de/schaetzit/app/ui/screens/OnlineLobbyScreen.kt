package de.schaetzit.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.schaetzit.app.AppViewModel
import de.schaetzit.app.Screen
import de.schaetzit.app.online.ConnState
import de.schaetzit.app.online.OnlineClient
import de.schaetzit.app.ui.components.ChoiceChip
import de.schaetzit.app.ui.components.ColorDot
import de.schaetzit.app.ui.components.GlossyButton
import de.schaetzit.app.ui.components.IconCircleButton
import de.schaetzit.app.ui.components.Panel
import de.schaetzit.app.ui.components.ScreenTitle
import de.schaetzit.app.ui.theme.LocalLang
import de.schaetzit.app.ui.theme.LocalPalette
import de.schaetzit.app.ui.theme.Type
import de.schaetzit.app.ui.theme.playerColor
import de.schaetzit.app.ui.theme.tr
import de.schaetzit.core.ai.AiPersonas
import de.schaetzit.core.protocol.ClientMessage
import de.schaetzit.core.model.GameConfig
import de.schaetzit.core.engine.GameEngine
import de.schaetzit.core.protocol.LobbySettings
import de.schaetzit.core.model.Player
import de.schaetzit.core.model.PlayerKind
import de.schaetzit.core.questions.QuestionDatabase
import de.schaetzit.core.protocol.RoomCodes
import de.schaetzit.core.model.RuleConfig
import kotlin.random.Random

@Composable
fun OnlineLobbyScreen(vm: AppViewModel) {
    val p = LocalPalette.current
    val settings by vm.settings.collectAsState()
    val clientState by vm.onlineClient.collectAsState()
    var serverUrl by remember { mutableStateOf(settings.serverUrl) }
    var name by remember { mutableStateOf(settings.playerName) }
    var code by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val fieldColors = OutlinedTextFieldDefaults.colors(focusedTextColor = p.onSurface, unfocusedTextColor = p.onSurface, focusedBorderColor = p.accent, unfocusedBorderColor = p.muted, focusedLabelColor = p.accent, unfocusedLabelColor = p.muted)

    Column(Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconCircleButton(Icons.AutoMirrored.Filled.ArrowBack, tr("Zurück", "Back")) { clientState?.leave(); vm.onlineClient.value = null; vm.back() }
            Spacer(Modifier.width(12.dp))
            ScreenTitle(tr("Online spielen", "Play online"))
        }
        Spacer(Modifier.height(12.dp))
        val client = clientState
        if (client == null) {
            Panel(Modifier.fillMaxWidth()) {
                Text(tr("Server", "Server"), style = Type.heading, color = p.onSurface)
                Text(
                    tr("Online-Spiele laufen über einen eigenen Schätz-it!-Server (im Projekt enthalten, siehe Dokumentation). Es wird kein kostenpflichtiger Dienst verwendet.",
                       "Online games run via your own Schätz it! server (included in the project, see documentation). No paid service is used."),
                    style = Type.small, color = p.muted,
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(serverUrl, { serverUrl = it.trim() }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                    label = { Text(tr("Server-Adresse (z. B. 192.168.0.10:8080)", "Server address (e.g. 192.168.0.10:8080)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri), colors = fieldColors)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(name, { name = it.take(16) }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                    label = { Text(tr("Dein Name", "Your name")) }, colors = fieldColors)
            }
            Spacer(Modifier.height(14.dp))
            val ready = serverUrl.isNotBlank() && name.isNotBlank()
            GlossyButton(tr("Privaten Raum erstellen", "Create private room"), Modifier.fillMaxWidth(), enabled = ready) {
                vm.updateSettings { it.copy(serverUrl = serverUrl, playerName = name) }
                vm.newOnlineClient().create(serverUrl, name, settings.playerColor)
            }
            Spacer(Modifier.height(18.dp))
            Panel(Modifier.fillMaxWidth()) {
                Text(tr("Raum beitreten", "Join a room"), style = Type.heading, color = p.onSurface)
                OutlinedTextField(code, { code = RoomCodes.normalize(it).take(RoomCodes.LENGTH) }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                    label = { Text(tr("Einladungscode", "Invite code")) },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters), colors = fieldColors,
                    textStyle = Type.title.copy(letterSpacing = 6.sp, color = p.onSurface))
                Spacer(Modifier.height(10.dp))
                GlossyButton(tr("Beitreten", "Join"), Modifier.fillMaxWidth(), enabled = ready && RoomCodes.isValid(code), color = p.accent3, textColor = Color.White) {
                    vm.updateSettings { it.copy(serverUrl = serverUrl, playerName = name) }
                    vm.newOnlineClient().join(serverUrl, code, name, settings.playerColor)
                }
            }
        } else {
            Lobby(vm, client)
        }
        error?.let { Text(it, color = p.bad, style = Type.smallBold) }
    }
}

@Composable
private fun Lobby(vm: AppViewModel, client: OnlineClient) {
    val p = LocalPalette.current
    val lang = LocalLang.current
    val conn by client.conn.collectAsState()
    val room by client.room.collectAsState()
    val myId by client.myId.collectAsState()
    val latest by client.latestState.collectAsState()
    var lastError by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(client) { client.errors.collect { lastError = it } }
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    // As soon as a game state arrives, switch to the game screen.
    LaunchedEffect(latest) {
        if (latest != null) {
            vm.startOnlineSession(client)
            vm.stack.value = listOf(Screen.Menu, Screen.Game)
        }
    }

    val r = room
    if (r == null) {
        Panel(Modifier.fillMaxWidth()) {
            Text(
                when (conn) {
                    ConnState.FAILED -> tr("Verbindung fehlgeschlagen.", "Connection failed.")
                    ConnState.RECONNECTING -> tr("Verbinde erneut …", "Reconnecting …")
                    else -> tr("Verbinde mit dem Server …", "Connecting to server …")
                },
                style = Type.heading, color = p.onSurface,
            )
            lastError?.let { Text(errorText(it, lang), style = Type.bodyBold, color = p.bad) }
            Spacer(Modifier.height(10.dp))
            GlossyButton(tr("Abbrechen", "Cancel"), Modifier.fillMaxWidth(), color = p.accent2, textColor = Color.White) { client.leave(); vm.onlineClient.value = null }
        }
        return
    }
    val isHost = r.hostId == myId
    Panel(Modifier.fillMaxWidth()) {
        Text(tr("Einladungscode", "Invite code"), style = Type.smallBold, color = p.muted)
        Text(r.code, style = Type.hero.copy(letterSpacing = 8.sp), color = p.accent)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GlossyButton(tr("Kopieren", "Copy"), Modifier.weight(1f), color = p.surfaceHi, textColor = p.onSurface, icon = Icons.Default.ContentCopy, height = 46.dp) {
                clipboard.setText(AnnotatedString(r.code))
            }
            GlossyButton(tr("Teilen", "Share"), Modifier.weight(1f), color = p.accent3, textColor = Color.White, icon = Icons.Default.Share, height = 46.dp) {
                val text = if (lang == de.schaetzit.core.model.Lang.DE) "Spiel mit mir Schätz it! – Raumcode: ${r.code}" else "Play Schätz it! with me – room code: ${r.code}"
                val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(android.content.Intent.EXTRA_TEXT, text) }
                context.startActivity(android.content.Intent.createChooser(intent, null))
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(when (conn) { ConnState.CONNECTED -> tr("● verbunden", "● connected"); else -> tr("● Verbindung unterbrochen", "● connection lost") },
            style = Type.smallBold, color = if (conn == ConnState.CONNECTED) p.good else p.bad)
    }
    Spacer(Modifier.height(12.dp))
    Panel(Modifier.fillMaxWidth()) {
        Text(tr("Spieler (${r.members.size + r.settings.aiPlayers.size}/5)", "Players (${r.members.size + r.settings.aiPlayers.size}/5)"), style = Type.heading, color = p.onSurface)
        r.members.forEach { m ->
            Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                ColorDot(playerColor(m.color), 26.dp)
                Spacer(Modifier.width(8.dp))
                Text(m.name + (if (m.isHost) " 👑" else "") + (if (m.id == myId) tr(" (du)", " (you)") else ""), style = Type.bodyBold, color = p.onSurface, modifier = Modifier.weight(1f))
                if (!m.connected) Text(tr("offline", "offline"), style = Type.small, color = p.bad)
            }
        }
        r.settings.aiPlayers.forEach { ai ->
            Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                ColorDot(playerColor(ai.color), 26.dp, label = "🤖")
                Spacer(Modifier.width(8.dp))
                Text(ai.name + " (" + levelName(ai.aiLevel, lang) + ")", style = Type.bodyBold, color = p.onSurface, modifier = Modifier.weight(1f))
                if (isHost) ChoiceChip("✕", false) {
                    client.send(ClientMessage.UpdateSettings(r.settings.copy(aiPlayers = r.settings.aiPlayers - ai)))
                }
            }
        }
        if (isHost && r.members.size + r.settings.aiPlayers.size < RuleConfig.MAX_PLAYERS) {
            Spacer(Modifier.height(6.dp))
            GlossyButton(tr("+ KI-Gegner", "+ AI opponent"), Modifier.fillMaxWidth(), color = p.accent2, textColor = Color.White, height = 46.dp) {
                val used = r.settings.aiPlayers.map { it.aiPersona }.toSet()
                val per = AiPersonas.all.firstOrNull { it.id !in used } ?: return@GlossyButton
                val usedColors = r.members.map { it.color } + r.settings.aiPlayers.map { it.color }
                val color = (0 until 8).first { it !in usedColors }
                val ai = Player("ai-" + per.id, per.name, color, PlayerKind.AI, per.id, vm.settings.value.lastAiLevel)
                client.send(ClientMessage.UpdateSettings(r.settings.copy(aiPlayers = r.settings.aiPlayers + ai)))
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    if (isHost) {
        Panel(Modifier.fillMaxWidth()) {
            Text(tr("Fragen & Regeln", "Questions & rules"), style = Type.heading, color = p.onSurface)
            Spacer(Modifier.height(6.dp))
            CategoryPicker(r.settings.categories, r.settings.difficulties,
                { client.send(ClientMessage.UpdateSettings(r.settings.copy(categories = it))) },
                { client.send(ClientMessage.UpdateSettings(r.settings.copy(difficulties = it))) })
            Spacer(Modifier.height(10.dp))
            RuleEditor(r.settings.rules) { client.send(ClientMessage.UpdateSettings(r.settings.copy(rules = it))) }
        }
        Spacer(Modifier.height(12.dp))
        val players = r.members.map { Player(it.id, it.name, it.color) } + r.settings.aiPlayers
        val config = GameConfig(players, r.settings.rules, r.settings.categories, r.settings.difficulties, firstStarter = Random.nextInt(players.size.coerceAtLeast(1)), seed = Random.nextLong())
        val errors = GameEngine.validateConfig(config, QuestionDatabase.all())
        if (errors.isNotEmpty()) Text(tr("Noch nicht startbereit: ", "Not ready yet: ") + errors.joinToString(), style = Type.smallBold, color = p.muted)
        GlossyButton(tr("Spiel starten!", "Start game!"), Modifier.fillMaxWidth(), enabled = errors.isEmpty() && conn == ConnState.CONNECTED, color = p.good, textColor = Color.White, icon = Icons.Default.PlayArrow) {
            val session = vm.startOnlineSession(client)
            val engine = session.engine
            session.startAsHost(engine.newGame(config, QuestionDatabase.all(), vm.repo.stats.recentQuestions.toSet()))
            vm.stack.value = listOf(Screen.Menu, Screen.Game)
        }
    } else {
        Text(tr("Warte, bis der Host das Spiel startet …", "Waiting for the host to start the game …"), style = Type.bodyBold, color = p.muted)
    }
    lastError?.let { Text(errorText(it, lang), style = Type.smallBold, color = p.bad) }
}

fun errorText(code: String, lang: de.schaetzit.core.model.Lang): String {
    val de = lang == de.schaetzit.core.model.Lang.DE
    return when (code) {
        "room_not_found" -> if (de) "Raum nicht gefunden. Code prüfen." else "Room not found. Check the code."
        "already_started" -> if (de) "Das Spiel in diesem Raum läuft bereits." else "The game in this room has already started."
        "room_full" -> if (de) "Der Raum ist voll (max. 5 Spieler)." else "The room is full (max. 5 players)."
        "protocol_mismatch" -> if (de) "App- und Serverversion passen nicht zusammen." else "App and server versions don't match."
        "bad_url" -> if (de) "Ungültige Server-Adresse." else "Invalid server address."
        "host_offline" -> if (de) "Der Host ist gerade offline." else "The host is offline right now."
        else -> code
    }
}
