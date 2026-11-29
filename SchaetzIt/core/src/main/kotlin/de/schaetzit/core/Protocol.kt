package de.schaetzit.core

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Online protocol (WebSocket, JSON text frames).
 *
 * Model: the room host's device is authoritative and runs the [GameEngine]. Other players send
 * [ClientMessage.Intent]s; the host validates them and publishes the new state with an increasing
 * version. The server stores the latest state so that reconnecting players and a new host
 * (host migration) can continue the game.
 */
object Protocol {
    const val VERSION = 1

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
)

@Serializable
data class LobbySettings(
    val categories: Set<Category> = Category.entries.toSet(),
    val difficulties: Set<Int> = setOf(1, 2, 3),
    val rules: RuleConfig = RuleConfig(),
    /** AI opponents added by the host. */
    val aiPlayers: List<Player> = emptyList(),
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
    /** [token] is a secret per device+room used to reconnect. */
    @Serializable @SerialName("create")
    data class Create(val name: String, val color: Int, val token: String, val protocol: Int = Protocol.VERSION) : ClientMessage

    @Serializable @SerialName("join")
    data class Join(val code: String, val name: String, val color: Int, val token: String, val protocol: Int = Protocol.VERSION) : ClientMessage

    @Serializable @SerialName("settings")
    data class UpdateSettings(val settings: LobbySettings) : ClientMessage

    /** Host publishes a new authoritative state. */
    @Serializable @SerialName("state")
    data class PublishState(val version: Int, val state: String) : ClientMessage

    /** A non-host player asks the host to perform [action]. */
    @Serializable @SerialName("intent")
    data class Intent(val action: GameAction, val baseVersion: Int) : ClientMessage

    @Serializable @SerialName("leave")
    data object Leave : ClientMessage

    @Serializable @SerialName("ping")
    data class Ping(val t: Long) : ClientMessage
}

@Serializable
sealed interface ServerMessage {
    /** Sent after create/join; [you] is the public player id of this device. */
    @Serializable @SerialName("welcome")
    data class Welcome(val you: String, val room: RoomInfo) : ServerMessage

    @Serializable @SerialName("room")
    data class Room(val room: RoomInfo) : ServerMessage

    @Serializable @SerialName("state")
    data class State(val version: Int, val state: String) : ServerMessage

    /** Forwarded to the host only. */
    @Serializable @SerialName("intent")
    data class Intent(val from: String, val action: GameAction, val baseVersion: Int) : ServerMessage

    @Serializable @SerialName("error")
    data class Error(val code: String, val message: String = "") : ServerMessage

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
