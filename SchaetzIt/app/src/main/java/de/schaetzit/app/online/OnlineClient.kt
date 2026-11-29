package de.schaetzit.app.online

import de.schaetzit.core.ClientMessage
import de.schaetzit.core.Protocol
import de.schaetzit.core.RoomInfo
import de.schaetzit.core.ServerMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.util.concurrent.TimeUnit

enum class ConnState { IDLE, CONNECTING, CONNECTED, RECONNECTING, FAILED }

/**
 * WebSocket client with automatic reconnect. After a reconnect it re-joins the room with the
 * same device token, so the server restores the seat and sends the latest game state.
 */
class OnlineClient(
    private val scope: CoroutineScope,
    private val token: String,
) {
    private val http = OkHttpClient.Builder()
        .pingInterval(15, TimeUnit.SECONDS)
        .connectTimeout(10, TimeUnit.SECONDS)
        .build()

    private var ws: WebSocket? = null
    private var url: String = ""
    private var name = ""
    private var color = 0
    private var wantCreate = false
    private var closedByUser = false
    private var reconnectJob: Job? = null
    private var attempts = 0

    val conn = MutableStateFlow(ConnState.IDLE)
    val room = MutableStateFlow<RoomInfo?>(null)
    val myId = MutableStateFlow<String?>(null)
    val latestState = MutableStateFlow<Pair<Int, String>?>(null)
    private val _errors = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val errors: SharedFlow<String> = _errors
    private val _intents = MutableSharedFlow<ServerMessage.Intent>(extraBufferCapacity = 64)
    val intents: SharedFlow<ServerMessage.Intent> = _intents

    val roomCode: String? get() = room.value?.code
    private var joinCode: String? = null

    fun create(serverUrl: String, name: String, color: Int) {
        this.url = normalizeUrl(serverUrl); this.name = name; this.color = color
        wantCreate = true; joinCode = null
        open()
    }

    fun join(serverUrl: String, code: String, name: String, color: Int) {
        this.url = normalizeUrl(serverUrl); this.name = name; this.color = color
        wantCreate = false; joinCode = code
        open()
    }

    fun send(m: ClientMessage): Boolean = ws?.send(Protocol.encode(m)) ?: false

    fun leave() {
        closedByUser = true
        reconnectJob?.cancel()
        send(ClientMessage.Leave)
        ws?.close(1000, "bye")
        ws = null
        conn.value = ConnState.IDLE
        room.value = null
        myId.value = null
        latestState.value = null
    }

    /** Simulates a network drop (used by tests): the client reconnects automatically. */
    fun simulateDrop() { ws?.cancel() }

    /** Simulates a device that disappears without saying goodbye (used by tests). */
    fun simulateVanish() { closedByUser = true; reconnectJob?.cancel(); ws?.cancel() }

    private fun open() {
        closedByUser = false
        conn.value = if (attempts == 0) ConnState.CONNECTING else ConnState.RECONNECTING
        val request = try { Request.Builder().url(url).build() } catch (e: IllegalArgumentException) {
            conn.value = ConnState.FAILED
            _errors.tryEmit("bad_url")
            return
        }
        ws = http.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                attempts = 0
                conn.value = ConnState.CONNECTED
                val code = room.value?.code ?: joinCode
                val msg = if (code != null) ClientMessage.Join(code, name, color, token)
                          else if (wantCreate) ClientMessage.Create(name, color, token)
                          else null
                msg?.let { webSocket.send(Protocol.encode(it)) }
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                val m = try { Protocol.decodeServer(text) } catch (e: Exception) { return }
                when (m) {
                    is ServerMessage.Welcome -> { myId.value = m.you; room.value = m.room; joinCode = m.room.code }
                    is ServerMessage.Room -> room.value = m.room
                    is ServerMessage.State -> {
                        val cur = latestState.value
                        if (cur == null || m.version > cur.first) latestState.value = m.version to m.state
                    }
                    is ServerMessage.Intent -> _intents.tryEmit(m)
                    is ServerMessage.Error -> {
                        _errors.tryEmit(m.code)
                        if (m.code in setOf("room_not_found", "already_started", "room_full", "protocol_mismatch") && room.value == null) {
                            closedByUser = true
                            webSocket.close(1000, m.code)
                            conn.value = ConnState.FAILED
                        }
                    }
                    is ServerMessage.Pong -> Unit
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) = scheduleReconnect()
            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) = scheduleReconnect()
        })
    }

    private fun scheduleReconnect() {
        if (closedByUser) return
        attempts++
        if (attempts > 30) { conn.value = ConnState.FAILED; return }
        conn.value = ConnState.RECONNECTING
        reconnectJob?.cancel()
        reconnectJob = scope.launch {
            delay(minOf(10_000L, 500L * (1L shl minOf(attempts, 5))))
            if (!closedByUser) open()
        }
    }

    companion object {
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
