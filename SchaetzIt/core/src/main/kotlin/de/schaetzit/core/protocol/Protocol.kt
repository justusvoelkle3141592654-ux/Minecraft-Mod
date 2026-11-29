package de.schaetzit.core.protocol

import de.schaetzit.core.model.AiLevel
import de.schaetzit.core.model.Category
import de.schaetzit.core.model.GameAction
import de.schaetzit.core.model.GameState
import de.schaetzit.core.model.Player
import de.schaetzit.core.model.RuleConfig
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Online protocol (WebSocket, JSON text frames, field "type" as discriminator).
 *
 * Model: **server-authoritative**. The server owns the [GameState], runs the shared
 * [de.schaetzit.core.engine.GameEngine] and the AI players. Clients only send intents.
 * Every client message carries a sequence number [ClientMessage.seq] (monotonic per client);
 * duplicates are ignored (idempotent). Intents carry the state version they are based on;
 * intents based on an outdated version are rejected with "stale_version" and the client
 * receives the current state again.
 */
object Protocol {
    /** Increase when messages change incompatibly. App and server must use the same value. */
    const val VERSION = 2

    val json = Json {
        ignoreUnknownKeys = true
        classDiscriminator = "type"
        encodeDefaults = true
    }

    fun encode(m: ClientMessage): String = json.encodeToString(ClientMessage.serializer(), m)
    fun encode(m: ServerMessage): String = json.encodeToString(ServerMessage.serializer(), m)
    fun decodeClient(s: String): ClientMessage = json.decodeFromString(ClientMessage.serializer(), s)
    fun decodeServer(s: String): ServerMessage = json.decodeFromString(ServerMessage.serializer(), s)

    fun encodeState(s: GameState): String = json.encodeToString(GameState.serializer(), s)
    fun decodeState(s: String): GameState = json.decodeFromString(GameState.serializer(), s)
}

@Serializable
data class MemberInfo(
    val id: String,
    val name: String,
    val color: Int,
    val connected: Boolean,
    val isHost: Boolean,
    /** Seconds since the member went offline (0 when connected). */
    val offlineSeconds: Int = 0,
    /** The server's AI is currently playing for this member. */
    val autopilot: Boolean = false,
)

@Serializable
data class LobbySettings(
    val categories: Set<Category> = Category.entries.toSet(),
    val difficulties: Set<Int> = setOf(1, 2, 3),
    val rules: RuleConfig = RuleConfig(),
    /** AI opponents added by the host. */
    val aiPlayers: List<Player> = emptyList(),
    /** After this many seconds offline, the server AI plays for a member (default 60 s). */
    val autopilotSeconds: Int = 60,
    /** Think time of server AI players (1.0 = normal; tests use small values). */
    val aiSpeed: Double = 1.0,
)

@Serializable
data class RoomInfo(
    val code: String,
    val members: List<MemberInfo>,
    val hostId: String,
    val started: Boolean,
    val settings: LobbySettings,
)

@Serializable
sealed interface ClientMessage {
    val seq: Long

    /** [token] is a secret per device used to reconnect to the same seat. */
    @Serializable @SerialName("create")
    data class Create(val name: String, val color: Int, val token: String, val protocol: Int = Protocol.VERSION, override val seq: Long = 0) : ClientMessage

    @Serializable @SerialName("join")
    data class Join(val code: String, val name: String, val color: Int, val token: String, val protocol: Int = Protocol.VERSION, override val seq: Long = 0) : ClientMessage

    /** Host only, before the start. */
    @Serializable @SerialName("settings")
    data class UpdateSettings(val settings: LobbySettings, override val seq: Long = 0) : ClientMessage

    /** Host only: the server creates the game from members + settings. */
    @Serializable @SerialName("start")
    data class StartGame(val firstStarter: Int? = null, override val seq: Long = 0) : ClientMessage

    /** A player asks the server to perform [action] on state version [baseVersion]. */
    @Serializable @SerialName("intent")
    data class Intent(val action: GameAction, val baseVersion: Int, override val seq: Long = 0) : ClientMessage

    @Serializable @SerialName("leave")
    data class Leave(override val seq: Long = 0) : ClientMessage

    @Serializable @SerialName("ping")
    data class Ping(val t: Long, override val seq: Long = 0) : ClientMessage
}

@Serializable
sealed interface ServerMessage {
    /** Sent after create/join; [you] is the public player id of this device. */
    @Serializable @SerialName("welcome")
    data class Welcome(val you: String, val room: RoomInfo, val serverProtocol: Int = Protocol.VERSION) : ServerMessage

    @Serializable @SerialName("room")
    data class Room(val room: RoomInfo) : ServerMessage

    /** The authoritative state ("PublishState" of the server). */
    @Serializable @SerialName("state")
    data class State(val version: Int, val state: GameState) : ServerMessage

    /** Confirms an accepted message. */
    @Serializable @SerialName("ack")
    data class Ack(val seq: Long) : ServerMessage

    @Serializable @SerialName("error")
    data class Error(val code: String, val message: String = "", val seq: Long = 0) : ServerMessage

    @Serializable @SerialName("pong")
    data class Pong(val t: Long) : ServerMessage
}

object RoomCodes {
    /** No 0/O/1/I to avoid confusion when reading codes aloud. */
    const val ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    const val LENGTH = 5

    fun random(rnd: kotlin.random.Random = kotlin.random.Random): String =
        (1..LENGTH).map { ALPHABET[rnd.nextInt(ALPHABET.length)] }.joinToString("")

    fun normalize(input: String): String = input.trim().uppercase().filter { it in ALPHABET }

    fun isValid(code: String) = code.length == LENGTH && code.all { it in ALPHABET }
}

/** Default AI level helper for lobby UIs. */
val DEFAULT_ONLINE_AI_LEVEL = AiLevel.MEDIUM
