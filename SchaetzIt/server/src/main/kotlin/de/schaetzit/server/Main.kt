package de.schaetzit.server

import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.application.call
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import io.ktor.server.websocket.WebSocketServerSession
import io.ktor.server.websocket.WebSockets
import io.ktor.server.websocket.pingPeriod
import io.ktor.server.websocket.timeout
import io.ktor.server.websocket.webSocket
import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Duration

private class WsConnection(private val session: WebSocketServerSession) : Connection {
    override suspend fun send(text: String) = session.send(Frame.Text(text))
}

fun Application.schaetzItModule(manager: RoomManager = RoomManager()) {
    install(WebSockets) {
        pingPeriod = Duration.ofSeconds(15)
        timeout = Duration.ofSeconds(30)
        maxFrameSize = 512 * 1024
    }
    launch {
        while (true) {
            delay(1000)
            manager.tick()
        }
    }
    routing {
        get("/") { call.respondText("Schätz it! server OK") }
        webSocket("/ws") {
            val conn = WsConnection(this)
            try {
                for (frame in incoming) {
                    if (frame is Frame.Text) manager.handle(conn, frame.readText())
                }
            } finally {
                manager.disconnected(conn)
            }
        }
    }
}

fun main() {
    val port = System.getenv("PORT")?.toIntOrNull() ?: 8080
    embeddedServer(Netty, port = port, host = "0.0.0.0") { schaetzItModule() }.start(wait = true)
}
