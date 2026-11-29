package de.schaetzit.server

import de.schaetzit.core.ClientMessage
import de.schaetzit.core.LobbySettings
import de.schaetzit.core.MemberInfo
import de.schaetzit.core.Protocol
import de.schaetzit.core.RoomCodes
import de.schaetzit.core.RoomInfo
import de.schaetzit.core.RuleConfig
import de.schaetzit.core.ServerMessage
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID

/** A connected client (WebSocket session or test double). */
interface Connection {
    suspend fun send(text: String)
}

/**
 * Relay and storage for online rooms. The server does not run game rules itself; the host
 * device is authoritative. The server enforces who may publish states (only the host),
 * that versions only increase, stores the latest state for reconnects and migrates the
 * host role if the host stays offline.
 */
class RoomManager(
    private val clock: () -> Long = System::currentTimeMillis,
    val hostGraceMillis: Long = 10_000,
    val roomTtlMillis: Long = 2 * 60 * 60 * 1000L,
) {
    class Member(
        val id: String,
        val token: String,
        var name: String,
        var color: Int,
        var connection: Connection?,
        var lastSeen: Long,
    ) {
        val connected get() = connection != null
    }

    class Room(val code: String, var hostId: String) {
        val members = LinkedHashMap<String, Member>()
        var started = false
        var settings = LobbySettings()
        var stateVersion = -1
        var state: String? = null
        var hostOfflineSince: Long? = null
        var lastActivity = 0L

        fun info() = RoomInfo(
            code = code,
            members = members.values.map { MemberInfo(it.id, it.name, it.color, it.connected, it.id == hostId) },
            hostId = hostId,
            started = started,
            settings = settings,
        )
    }

    private val mutex = Mutex()
    private val rooms = HashMap<String, Room>()
    private val byConnection = HashMap<Connection, Pair<String, String>>() // connection -> (code, memberId)

    suspend fun roomCount() = mutex.withLock { rooms.size }
    suspend fun room(code: String) = mutex.withLock { rooms[code] }

    suspend fun handle(conn: Connection, text: String) {
        val msg = try { Protocol.decodeClient(text) } catch (e: Exception) {
            conn.send(Protocol.encode(ServerMessage.Error("bad_message", e.message ?: "")))
            return
        }
        val out = mutex.withLock { process(conn, msg) }
        out.forEach { (c, m) -> runCatching { c.send(m) } }
    }

    suspend fun disconnected(conn: Connection) {
        val out = mutex.withLock {
            val (code, memberId) = byConnection.remove(conn) ?: return@withLock emptyList()
            val room = rooms[code] ?: return@withLock emptyList()
            val m = room.members[memberId] ?: return@withLock emptyList()
            if (m.connection === conn) {
                m.connection = null
                m.lastSeen = clock()
            }
            if (room.hostId == memberId) room.hostOfflineSince = clock()
            broadcastRoom(room)
        }
        out.forEach { (c, m) -> runCatching { c.send(m) } }
    }

    /** Periodic maintenance: host migration and removal of abandoned rooms. */
    suspend fun tick() {
        val out = mutex.withLock {
            val now = clock()
            val result = mutableListOf<Pair<Connection, String>>()
            val it = rooms.values.iterator()
            while (it.hasNext()) {
                val room = it.next()
                val anyConnected = room.members.values.any { m -> m.connected }
                if (!anyConnected && now - room.lastActivity > roomTtlMillis) { it.remove(); continue }
                val since = room.hostOfflineSince
                val host = room.members[room.hostId]
                if (host != null && !host.connected && since != null && now - since >= hostGraceMillis) {
                    val newHost = room.members.values.firstOrNull { m -> m.connected }
                    if (newHost != null) {
                        room.hostId = newHost.id
                        room.hostOfflineSince = null
                        result += broadcastRoom(room)
                    }
                }
            }
            result
        }
        out.forEach { (c, m) -> runCatching { c.send(m) } }
    }

    private fun process(conn: Connection, msg: ClientMessage): List<Pair<Connection, String>> {
        val now = clock()
        fun err(code: String) = listOf(conn to Protocol.encode(ServerMessage.Error(code)))
        return when (msg) {
            is ClientMessage.Ping -> listOf(conn to Protocol.encode(ServerMessage.Pong(msg.t)))
            is ClientMessage.Create -> {
                if (msg.protocol != Protocol.VERSION) return err("protocol_mismatch")
                if (msg.name.isBlank()) return err("empty_name")
                detach(conn)
                var code: String
                do { code = RoomCodes.random() } while (rooms.containsKey(code))
                val id = newId()
                val room = Room(code, id)
                room.members[id] = Member(id, msg.token, msg.name.trim().take(20), msg.color, conn, now)
                room.lastActivity = now
                rooms[code] = room
                byConnection[conn] = code to id
                listOf(conn to Protocol.encode(ServerMessage.Welcome(id, room.info())))
            }
            is ClientMessage.Join -> {
                if (msg.protocol != Protocol.VERSION) return err("protocol_mismatch")
                val code = RoomCodes.normalize(msg.code)
                val room = rooms[code] ?: return err("room_not_found")
                val existing = room.members.values.firstOrNull { it.token == msg.token }
                detach(conn)
                val member = if (existing != null) {
                    // Reconnect: replace the old connection.
                    existing.connection?.let { byConnection.remove(it) }
                    existing.connection = conn
                    existing.lastSeen = now
                    if (room.hostId == existing.id) room.hostOfflineSince = null
                    existing
                } else {
                    if (room.started) return err("already_started")
                    if (room.members.size + room.settings.aiPlayers.size >= RuleConfig.MAX_PLAYERS) return err("room_full")
                    if (msg.name.isBlank()) return err("empty_name")
                    val id = newId()
                    val name = uniqueName(room, msg.name.trim().take(20))
                    Member(id, msg.token, name, msg.color, conn, now).also { room.members[id] = it }
                }
                byConnection[conn] = code to member.id
                room.lastActivity = now
                val out = mutableListOf(conn to Protocol.encode(ServerMessage.Welcome(member.id, room.info())))
                room.state?.let { out += conn to Protocol.encode(ServerMessage.State(room.stateVersion, it)) }
                out += broadcastRoom(room, except = conn)
                out
            }
            is ClientMessage.UpdateSettings -> {
                val (room, member) = memberOf(conn) ?: return err("not_in_room")
                if (member.id != room.hostId) return err("not_host")
                if (room.started) return err("already_started")
                if (room.members.size + msg.settings.aiPlayers.size > RuleConfig.MAX_PLAYERS) return err("room_full")
                room.settings = msg.settings
                room.lastActivity = now
                broadcastRoom(room)
            }
            is ClientMessage.PublishState -> {
                val (room, member) = memberOf(conn) ?: return err("not_in_room")
                if (member.id != room.hostId) return err("not_host")
                if (msg.version <= room.stateVersion) return err("stale_version")
                val wasStarted = room.started
                room.state = msg.state
                room.stateVersion = msg.version
                room.started = true
                room.lastActivity = now
                val text = Protocol.encode(ServerMessage.State(msg.version, msg.state))
                val out = room.members.values.mapNotNull { m -> m.connection?.takeIf { it !== conn }?.let { it to text } }.toMutableList()
                if (!wasStarted) out += broadcastRoom(room)
                out
            }
            is ClientMessage.Intent -> {
                val (room, member) = memberOf(conn) ?: return err("not_in_room")
                val host = room.members[room.hostId]?.connection ?: return err("host_offline")
                if (msg.action.playerId != member.id) return err("wrong_player")
                room.lastActivity = now
                listOf(host to Protocol.encode(ServerMessage.Intent(member.id, msg.action, msg.baseVersion)))
            }
            ClientMessage.Leave -> {
                val (room, member) = memberOf(conn) ?: return emptyList()
                byConnection.remove(conn)
                if (!room.started) {
                    room.members.remove(member.id)
                    if (room.members.isEmpty()) { rooms.remove(room.code); return emptyList() }
                    if (room.hostId == member.id) room.hostId = room.members.keys.first()
                } else {
                    member.connection = null
                    if (room.hostId == member.id) {
                        room.members.values.firstOrNull { it.connected }?.let { room.hostId = it.id }
                    }
                }
                broadcastRoom(room)
            }
        }
    }

    private fun detach(conn: Connection) {
        val (code, id) = byConnection.remove(conn) ?: return
        rooms[code]?.members?.get(id)?.let { if (it.connection === conn) it.connection = null }
    }

    private fun memberOf(conn: Connection): Pair<Room, Member>? {
        val (code, id) = byConnection[conn] ?: return null
        val room = rooms[code] ?: return null
        val m = room.members[id] ?: return null
        return room to m
    }

    private fun broadcastRoom(room: Room, except: Connection? = null): List<Pair<Connection, String>> {
        val text = Protocol.encode(ServerMessage.Room(room.info()))
        return room.members.values.mapNotNull { m -> m.connection?.takeIf { it !== except }?.let { it to text } }
    }

    private fun uniqueName(room: Room, name: String): String {
        val taken = room.members.values.map { it.name.lowercase() }.toSet() + room.settings.aiPlayers.map { it.name.lowercase() }
        if (name.lowercase() !in taken) return name
        var i = 2
        while ("$name $i".lowercase() in taken) i++
        return "$name $i"
    }

    private fun newId() = "m" + UUID.randomUUID().toString().replace("-", "").take(10)
}
