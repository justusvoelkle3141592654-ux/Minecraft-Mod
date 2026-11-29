package de.schaetzit.app.online

import de.schaetzit.core.model.GameAction
import de.schaetzit.core.model.GameState
import de.schaetzit.core.protocol.ClientMessage
import de.schaetzit.core.protocol.LobbySettings
import de.schaetzit.core.protocol.Protocol
import de.schaetzit.core.protocol.RoomInfo
import de.schaetzit.core.protocol.ServerMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong

enum class ConnState { IDLE, CONNECTING, CONNECTED, RECONNECTING, FAILED }

/**
 * WebSocket client for the server-authoritative online mode.
 * - Every message carries a sequence number; the server ignores duplicates.
 * - Automatic reconnect with exponential backoff (1 s, 2 s, 4 s, 8 s, max. 15 s); after a
 *   reconnect the client re-joins with its device token and receives the full current state.
 * - Heartbeat: OkHttp pings every 10 s (the server additionally pings and drops silent clients after 30 s).
 */
class OnlineClient(private val scope: CoroutineScope, private val token: String) {
    private val http = OkHttpClient.Builder().pingInterval(10, TimeUnit.SECONDS).connectTimeout(8, TimeUnit.SECONDS).build()

    private var ws: WebSocket? = null
    private var url = ""
    private var name = ""
    private var color = 0
    private var wantCreate = false
    private var closedByUser = false
    private var reconnectJob: Job? = null
    private var attempts = 0
    private val seq = AtomicLong(System.currentTimeMillis())
    private var joinCode: String? = null

    val conn = MutableStateFlow(ConnState.IDLE)
    val room = MutableStateFlow<RoomInfo?>(null)
    val myId = MutableStateFlow<String?>(null)
    val state = MutableStateFlow<GameState?>(null)
    private val _errors = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val errors: SharedFlow<String> = _errors

    fun create(serverUrl: String, name: String, color: Int) {
        url = normalizeUrl(serverUrl); this.name = name; this.color = color
        wantCreate = true; joinCode = null; attempts = 0
        open()
    }

    fun join(serverUrl: String, code: String, name: String, color: Int) {
        url = normalizeUrl(serverUrl); this.name = name; this.color = color
        wantCreate = false; joinCode = code; attempts = 0
        open()
    }

    private fun nextSeq() = seq.incrementAndGet()

    fun sendIntent(action: GameAction, baseVersion: Int): Boolean = send(ClientMessage.Intent(action, baseVersion, nextSeq()))
    fun updateSettings(s: LobbySettings) = send(ClientMessage.UpdateSettings(s, nextSeq()))
    fun startGame(firstStarter: Int? = null) = send(ClientMessage.StartGame(firstStarter, nextSeq()))

    private fun send(m: ClientMessage): Boolean = ws?.send(Protocol.encode(m)) ?: false

    fun leave() {
        closedByUser = true
        reconnectJob?.cancel()
        send(ClientMessage.Leave(nextSeq()))
        ws?.close(1000, "bye")
        ws = null
        conn.value = ConnState.IDLE
        room.value = null; myId.value = null; state.value = null
    }

    /** Simulates a network drop (tests): the client reconnects automatically. */
    fun simulateDrop() { ws?.cancel() }

    /** Simulates a device that disappears without saying goodbye (tests). */
    fun simulateVanish() { closedByUser = true; reconnectJob?.cancel(); ws?.cancel() }

    /** Manual retry after FAILED. */
    fun retry() { attempts = 0; closedByUser = false; open() }

    private fun open() {
        closedByUser = false
        conn.value = if (attempts == 0) ConnState.CONNECTING else ConnState.RECONNECTING
        val request = try { Request.Builder().url(url).build() } catch (e: IllegalArgumentException) {
            conn.value = ConnState.FAILED; _errors.tryEmit("bad_url"); return
        }
        ws = http.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                attempts = 0
                val code = room.value?.code ?: joinCode
                val msg = when {
                    code != null -> ClientMessage.Join(code, name, color, token, seq = nextSeq())
                    wantCreate -> ClientMessage.Create(name, color, token, seq = nextSeq())
                    else -> null
                }
                // "Connected" only once the server has (re-)admitted us (Welcome), so no intent
                // can be sent in the gap between socket open and join.
                if (msg == null) conn.value = ConnState.CONNECTED else webSocket.send(Protocol.encode(msg))
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                val m = try { Protocol.decodeServer(text) } catch (e: Exception) { return }
                when (m) {
                    is ServerMessage.Welcome -> { myId.value = m.you; room.value = m.room; joinCode = m.room.code; wantCreate = false; conn.value = ConnState.CONNECTED }
                    is ServerMessage.Room -> room.value = m.room
                    is ServerMessage.State -> {
                        val cur = state.value
                        if (cur == null || m.version >= cur.version) state.value = m.state
                    }
                    is ServerMessage.Error -> {
                        _errors.tryEmit(m.code)
                        if (m.code in FATAL && room.value == null) {
                            closedByUser = true
                            webSocket.close(1000, m.code)
                            conn.value = ConnState.FAILED
                        }
                    }
                    is ServerMessage.Ack, is ServerMessage.Pong -> Unit
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) = scheduleReconnect()
            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) = scheduleReconnect()
        })
    }

    private fun scheduleReconnect() {
        if (closedByUser) return
        attempts++
        // Without a room yet (first connection failed), give up after a few tries instead of loading endlessly.
        if ((room.value == null && attempts > 3) || attempts > 60) { conn.value = ConnState.FAILED; _errors.tryEmit("unreachable"); return }
        conn.value = ConnState.RECONNECTING
        reconnectJob?.cancel()
        reconnectJob = scope.launch {
            delay(backoffMillis(attempts))
            if (!closedByUser) open()
        }
    }

    /** Tests the server via its health endpoint. */
    suspend fun testServer(serverUrl: String): Boolean = withContext(Dispatchers.IO) {
        val ws = normalizeUrl(serverUrl)
        val httpUrl = ws.replaceFirst("wss://", "https://").replaceFirst("ws://", "http://").removeSuffix("/ws") + "/health"
        try {
            http.newCall(Request.Builder().url(httpUrl).build()).execute().use { r -> r.isSuccessful && r.body?.string()?.contains("\"status\":\"ok\"") == true }
        } catch (e: Exception) { false }
    }

    companion object {
        val FATAL = setOf("room_not_found", "already_started", "room_full", "protocol_mismatch", "invalid_code")

        fun backoffMillis(attempt: Int): Long = minOf(15_000L, 1000L * (1L shl (attempt - 1).coerceIn(0, 4)))

        /** Accepts "host:port", "http(s)://host" or "ws(s)://host/ws" and returns a ws(s) URL. */
        fun normalizeUrl(input: String): String {
            var u = input.trim().trimEnd('/')
            if (u.startsWith("http://")) u = "ws://" + u.removePrefix("http://")
            if (u.startsWith("https://")) u = "wss://" + u.removePrefix("https://")
            if (!u.startsWith("ws://") && !u.startsWith("wss://")) u = "ws://$u"
            if (!u.substringAfter("://").contains("/")) u += "/ws"
            return u
        }
    }
}
