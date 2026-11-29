package de.schaetzit.server

import de.schaetzit.core.protocol.Protocol
import de.schaetzit.core.questions.QuestionDatabase
import io.ktor.http.ContentType
import io.ktor.server.application.Application
import io.ktor.server.application.call
import io.ktor.server.application.install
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
import org.slf4j.LoggerFactory
import java.time.Duration

private class WsConnection(private val session: WebSocketServerSession) : Connection {
    override suspend fun send(text: String) = session.send(Frame.Text(text))
}

/**
 * Ktor module. Heartbeat: the server pings every 10 s; a client that does not answer within
 * 30 s is disconnected and marked offline.
 */
fun Application.schaetzItModule(managerFactory: (kotlinx.coroutines.CoroutineScope) -> RoomManager = { RoomManager(it) }) {
    val manager = managerFactory(this)
    install(WebSockets) {
        pingPeriod = Duration.ofSeconds(10)
        timeout = Duration.ofSeconds(30)
        maxFrameSize = 1024 * 1024
    }
    launch {
        while (true) {
            delay(1000)
            manager.tick()
        }
    }
    routing {
        get("/") { call.respondText("Schätz it! server OK") }
        get("/health") {
            call.respondText(
                """{"status":"ok","protocol":${Protocol.VERSION},"rooms":${manager.roomCount()},"questions":${QuestionDatabase.all().size}}""",
                ContentType.Application.Json,
            )
        }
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
    LoggerFactory.getLogger("SchaetzItServer").info("Schätz it! server starting on port {} (protocol {}, {} questions)", port, Protocol.VERSION, QuestionDatabase.all().size)
    embeddedServer(Netty, port = port, host = "0.0.0.0") { schaetzItModule() }.start(wait = true)
}
