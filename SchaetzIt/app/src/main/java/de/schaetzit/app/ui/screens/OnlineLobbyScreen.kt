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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
import de.schaetzit.app.ui.theme.PlayerColors
import de.schaetzit.app.ui.theme.Type
import de.schaetzit.app.ui.theme.playerColor
import de.schaetzit.app.ui.theme.tr
import de.schaetzit.core.ai.AiPersonas
import de.schaetzit.core.engine.GameEngine
import de.schaetzit.core.model.GameConfig
import de.schaetzit.core.model.Lang
import de.schaetzit.core.model.Player
import de.schaetzit.core.model.PlayerKind
import de.schaetzit.core.model.RuleConfig
import de.schaetzit.core.protocol.RoomCodes
import de.schaetzit.core.questions.QuestionDatabase
import de.schaetzit.core.stats.GameMode
import kotlinx.coroutines.launch

@Composable
fun OnlineLobbyScreen(vm: AppViewModel) {
    val p = LocalPalette.current
    val settings by vm.settings.collectAsState()
    val clientState by vm.onlineClient.collectAsState()
    val scope = rememberCoroutineScope()
    var serverUrl by remember { mutableStateOf(settings.serverUrl) }
    var name by remember { mutableStateOf(settings.playerName) }
    var color by remember { mutableStateOf(settings.playerColor.coerceIn(PlayerColors.indices)) }
    var code by remember { mutableStateOf("") }
    var testResult by remember { mutableStateOf<Boolean?>(null) }
    var testing by remember { mutableStateOf(false) }
    val fieldColors = OutlinedTextFieldDefaults.colors(focusedTextColor = p.onSurface, unfocusedTextColor = p.onSurface, focusedBorderColor = p.accent3, unfocusedBorderColor = p.muted, focusedLabelColor = p.accent3, unfocusedLabelColor = p.muted)

    fun leaveAndBack() { clientState?.leave(); vm.onlineClient.value = null; vm.back() }

    Column(Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconCircleButton(Icons.AutoMirrored.Filled.ArrowBack, tr("Zurück", "Back")) { leaveAndBack() }
            Spacer(Modifier.width(12.dp))
            ScreenTitle(tr("Online spielen", "Play online"))
        }
        Spacer(Modifier.height(12.dp))
        val client = clientState
        if (client != null) { Lobby(vm, client); return@Column }

        if (!settings.onlinePrivacyAccepted) {
            // Privacy note before the first online game (spec: data protection note).
            Panel(Modifier.fillMaxWidth()) {
                Text(tr("Hinweis zum Datenschutz", "Privacy note"), style = Type.heading, color = p.onSurface)
                Text(tr(
                    "Im Online-Modus werden dein Spielername, deine Farbe, eine zufällige Geräte-ID (für das Wiederverbinden) und deine Spielzüge an den eingetragenen Server übertragen. Der Server speichert nichts dauerhaft; Räume werden spätestens 30 Minuten nach Inaktivität gelöscht. Es gibt keine Werbung, kein Tracking und keine Konten.",
                    "In online mode your player name, colour, a random device ID (for reconnecting) and your moves are sent to the configured server. The server stores nothing permanently; rooms are deleted at the latest 30 minutes after inactivity. There are no ads, no tracking and no accounts."),
                    style = Type.small, color = p.muted)
                Spacer(Modifier.height(10.dp))
                GlossyButton(tr("Verstanden", "Got it"), Modifier.fillMaxWidth(), color = p.accent3, textColor = Color.White, height = 48.dp) {
                    vm.updateSettings { it.copy(onlinePrivacyAccepted = true) }
                }
            }
            return@Column
        }

        Panel(Modifier.fillMaxWidth()) {
            Text(tr("Server", "Server"), style = Type.heading, color = p.onSurface)
            Text(tr("Online-Spiele laufen über deinen eigenen Schätz-it!-Server (im Projekt enthalten, siehe SERVER_SETUP.md). Es wird kein kostenpflichtiger Dienst verwendet.",
                    "Online games run via your own Schätz it! server (included in the project, see SERVER_SETUP.md). No paid service is used."),
                style = Type.small, color = p.muted)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(serverUrl, { serverUrl = it.trim(); testResult = null }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                label = { Text(tr("Server-Adresse (z. B. 192.168.0.10:8080)", "Server address (e.g. 192.168.0.10:8080)")) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri), colors = fieldColors)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                GlossyButton(tr("Verbindung testen", "Test connection"), Modifier.weight(1f), enabled = serverUrl.isNotBlank() && !testing, color = p.surfaceHi, textColor = p.onSurface, height = 48.dp) {
                    testing = true
                    scope.launch { testResult = OnlineClient(scope, "test").testServer(serverUrl); testing = false }
                }
                Spacer(Modifier.width(10.dp))
                when {
                    testing -> CircularProgressIndicator(Modifier.padding(4.dp), color = p.accent3)
                    testResult == true -> Text(tr("✓ erreichbar", "✓ reachable"), style = Type.smallBold, color = p.good)
                    testResult == false -> Text(tr("✕ nicht erreichbar", "✕ unreachable"), style = Type.smallBold, color = p.bad)
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(name, { name = it.take(16) }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                label = { Text(tr("Dein Name", "Your name")) }, colors = fieldColors)
            Spacer(Modifier.height(6.dp))
            ColorPicker(color, emptySet()) { color = it }
        }
        Spacer(Modifier.height(14.dp))
        val ready = serverUrl.isNotBlank() && name.isNotBlank()
        fun saveInputs() = vm.updateSettings { it.copy(serverUrl = serverUrl, playerName = name.trim(), playerColor = color) }
        GlossyButton(tr("Privaten Raum erstellen", "Create private room"), Modifier.fillMaxWidth(), enabled = ready) {
            saveInputs(); vm.newOnlineClient().create(serverUrl, name.trim(), color)
        }
        Spacer(Modifier.height(18.dp))
        Panel(Modifier.fillMaxWidth()) {
            Text(tr("Raum beitreten", "Join a room"), style = Type.heading, color = p.onSurface)
            OutlinedTextField(code, { code = RoomCodes.normalize(it).take(RoomCodes.LENGTH) }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                label = { Text(tr("Einladungscode (5 Zeichen)", "Invite code (5 characters)")) },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters), colors = fieldColors,
                textStyle = Type.title.copy(letterSpacing = 6.sp, color = p.onSurface))
            Spacer(Modifier.height(10.dp))
            GlossyButton(tr("Beitreten", "Join"), Modifier.fillMaxWidth(), enabled = ready && RoomCodes.isValid(code), color = p.accent3, textColor = Color.White) {
                saveInputs(); vm.newOnlineClient().join(serverUrl, code, name.trim(), color)
            }
        }
    }
}

@Composable
private fun Lobby(vm: AppViewModel, client: OnlineClient) {
    val p = LocalPalette.current
    val lang = LocalLang.current
    val conn by client.conn.collectAsState()
    val room by client.room.collectAsState()
    val myId by client.myId.collectAsState()
    val gameState by client.state.collectAsState()
    var lastError by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(client) { client.errors.collect { lastError = it } }
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    // As soon as the server sends a game state, switch to the game screen.
    LaunchedEffect(gameState != null) {
        if (gameState != null) {
            vm.startOnlineSession(client)
            vm.stack.value = listOf(Screen.Menu, Screen.Game)
        }
    }

    val r = room
    if (r == null) {
        Panel(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (conn != ConnState.FAILED) { CircularProgressIndicator(color = p.accent3); Spacer(Modifier.width(12.dp)) }
                Text(when (conn) {
                    ConnState.FAILED -> tr("Verbindung fehlgeschlagen.", "Connection failed.")
                    ConnState.RECONNECTING -> tr("Verbinde erneut …", "Reconnecting …")
                    else -> tr("Verbinde mit dem Server …", "Connecting to server …")
                }, style = Type.heading, color = p.onSurface)
            }
            lastError?.let { Text(errorText(it, lang), style = Type.bodyBold, color = p.bad) }
            Spacer(Modifier.height(10.dp))
            if (conn == ConnState.FAILED) {
                GlossyButton(tr("Erneut versuchen", "Try again"), Modifier.fillMaxWidth(), color = p.accent3, textColor = Color.White, height = 48.dp) { lastError = null; client.retry() }
                Spacer(Modifier.height(8.dp))
                GlossyButton(tr("Offline gegen KI spielen", "Play offline against AI"), Modifier.fillMaxWidth(), color = p.surfaceHi, textColor = p.onSurface, height = 48.dp) {
                    client.leave(); vm.onlineClient.value = null; vm.replaceTop(Screen.Wizard(GameMode.AI))
                }
                Spacer(Modifier.height(8.dp))
            }
            GlossyButton(tr("Abbrechen", "Cancel"), Modifier.fillMaxWidth(), color = p.accent2, textColor = Color.White, height = 48.dp) { client.leave(); vm.onlineClient.value = null }
        }
        return
    }
    val isHost = r.hostId == myId
    Panel(Modifier.fillMaxWidth()) {
        Text(tr("Einladungscode", "Invite code"), style = Type.smallBold, color = p.muted)
        Text(r.code, style = Type.hero.copy(letterSpacing = 8.sp), color = p.accent,
            modifier = Modifier.semantics { contentDescription = r.code.toList().joinToString(" ") })
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GlossyButton(tr("Kopieren", "Copy"), Modifier.weight(1f), color = p.surfaceHi, textColor = p.onSurface, icon = Icons.Default.ContentCopy, height = 48.dp) {
                clipboard.setText(AnnotatedString(r.code))
            }
            GlossyButton(tr("Teilen", "Share"), Modifier.weight(1f), color = p.accent3, textColor = Color.White, icon = Icons.Default.Share, height = 48.dp) {
                val text = if (lang == Lang.DE) "Spiel mit mir Schätz it! – Raumcode: ${r.code}" else "Play Schätz it! with me – room code: ${r.code}"
                val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(android.content.Intent.EXTRA_TEXT, text) }
                context.startActivity(android.content.Intent.createChooser(intent, null))
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(when (conn) {
            ConnState.CONNECTED -> tr("● verbunden", "● connected")
            ConnState.RECONNECTING, ConnState.CONNECTING -> tr("● Verbindung unterbrochen – verbinde neu …", "● connection lost – reconnecting …")
            else -> tr("● getrennt", "● disconnected")
        }, style = Type.smallBold, color = if (conn == ConnState.CONNECTED) p.good else p.bad)
        if (conn == ConnState.FAILED) GlossyButton(tr("Erneut verbinden", "Reconnect"), Modifier.fillMaxWidth(), color = p.accent3, textColor = Color.White, height = 48.dp) { client.retry() }
    }
    Spacer(Modifier.height(12.dp))
    Panel(Modifier.fillMaxWidth()) {
        val total = r.members.size + r.settings.aiPlayers.size
        Text(tr("Spieler ($total/${RuleConfig.MAX_PLAYERS})", "Players ($total/${RuleConfig.MAX_PLAYERS})"), style = Type.heading, color = p.onSurface)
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
                ColorDot(playerColor(ai.color), 26.dp, label = AiPersonas.byId(ai.aiPersona).avatar)
                Spacer(Modifier.width(8.dp))
                Text(ai.name + " (" + levelName(ai.aiLevel, lang) + ")", style = Type.bodyBold, color = p.onSurface, modifier = Modifier.weight(1f))
                if (isHost) ChoiceChip("✕", false) { client.updateSettings(r.settings.copy(aiPlayers = r.settings.aiPlayers - ai)) }
            }
        }
        if (isHost && total < RuleConfig.MAX_PLAYERS) {
            Spacer(Modifier.height(6.dp))
            GlossyButton(tr("+ KI-Gegner", "+ AI opponent"), Modifier.fillMaxWidth(), color = p.accent2, textColor = Color.White, height = 48.dp) {
                val used = r.settings.aiPlayers.map { it.aiPersona }.toSet()
                val per = AiPersonas.all.firstOrNull { it.id !in used } ?: return@GlossyButton
                val usedColors = r.members.map { it.color } + r.settings.aiPlayers.map { it.color }
                val color = PlayerColors.indices.firstOrNull { it !in usedColors } ?: return@GlossyButton
                val ai = Player("ai-" + per.id, per.name, color, PlayerKind.AI, per.id, vm.settings.value.lastAiLevel)
                client.updateSettings(r.settings.copy(aiPlayers = r.settings.aiPlayers + ai))
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    if (isHost) {
        Panel(Modifier.fillMaxWidth()) {
            Text(tr("Fragen & Regeln", "Questions & rules"), style = Type.heading, color = p.onSurface)
            Spacer(Modifier.height(6.dp))
            CategoryPicker(r.settings.categories) { client.updateSettings(r.settings.copy(categories = it)) }
            Spacer(Modifier.height(10.dp))
            DifficultyPicker(r.settings.difficulties) { client.updateSettings(r.settings.copy(difficulties = it)) }
            Spacer(Modifier.height(10.dp))
            RuleEditor(r.settings.rules) { client.updateSettings(r.settings.copy(rules = it)) }
        }
        Spacer(Modifier.height(12.dp))
        val players = r.members.map { Player(it.id, it.name, it.color) } + r.settings.aiPlayers
        val config = GameConfig(players, r.settings.rules, r.settings.categories, r.settings.difficulties, 0, 0L)
        val errors = GameEngine.validateConfig(config, QuestionDatabase.all())
        if (errors.isNotEmpty()) Text(tr("Noch nicht startbereit: ", "Not ready yet: ") + errors.joinToString { configErrorText(it, lang) }, style = Type.smallBold, color = p.muted)
        GlossyButton(tr("Spiel starten!", "Start game!"), Modifier.fillMaxWidth(), enabled = errors.isEmpty() && conn == ConnState.CONNECTED, color = p.good, textColor = Color.White, icon = Icons.Default.PlayArrow) {
            // Server-authoritative: the server creates the game and broadcasts the state.
            client.startGame()
        }
    } else {
        Text(tr("Warte, bis der Host das Spiel startet …", "Waiting for the host to start the game …"), style = Type.bodyBold, color = p.muted)
    }
    lastError?.let { Text(errorText(it, lang), style = Type.smallBold, color = p.bad) }
}

fun configErrorText(code: String, lang: Lang): String {
    val de = lang == Lang.DE
    return when (code) {
        "too_few_players" -> if (de) "mindestens 2 Spieler" else "at least 2 players"
        "too_many_players" -> if (de) "höchstens 5 Spieler" else "at most 5 players"
        "empty_name" -> if (de) "leerer Name" else "empty name"
        "duplicate_names" -> if (de) "doppelte Namen" else "duplicate names"
        "duplicate_colors" -> if (de) "doppelte Farben" else "duplicate colours"
        "no_categories" -> if (de) "keine Kategorie" else "no category"
        "not_enough_questions" -> if (de) "zu wenige Karten" else "not enough cards"
        else -> code
    }
}

fun errorText(code: String, lang: Lang): String {
    val de = lang == Lang.DE
    return when (code) {
        "room_not_found" -> if (de) "Raum nicht gefunden. Code prüfen." else "Room not found. Check the code."
        "invalid_code" -> if (de) "Ungültiger Raumcode." else "Invalid room code."
        "already_started" -> if (de) "Das Spiel in diesem Raum läuft bereits." else "The game in this room has already started."
        "room_full" -> if (de) "Der Raum ist voll (max. 5 Spieler)." else "The room is full (max. 5 players)."
        "protocol_mismatch" -> if (de) "App- und Serverversion passen nicht zusammen." else "App and server versions don't match."
        "bad_url" -> if (de) "Ungültige Server-Adresse." else "Invalid server address."
        "unreachable" -> if (de) "Server nicht erreichbar. Adresse und WLAN prüfen." else "Server unreachable. Check the address and Wi-Fi."
        "not_host" -> if (de) "Nur der Host darf das." else "Only the host may do that."
        "invalid_config", "bad_rules" -> if (de) "Die Einstellungen sind ungültig." else "The settings are invalid."
        "empty_name" -> if (de) "Bitte einen Namen eingeben." else "Please enter a name."
        "wrong_player", "rule_violation", "stale_version", "not_started" -> if (de) "Dieser Zug ist gerade nicht möglich." else "This move isn't possible right now."
        else -> if (de) "Fehler: $code" else "Error: $code"
    }
}
