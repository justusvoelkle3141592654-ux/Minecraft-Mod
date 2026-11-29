package de.schaetzit.server

import de.schaetzit.core.ai.AiBrain
import de.schaetzit.core.engine.GameEngine
import de.schaetzit.core.model.GameConfig
import de.schaetzit.core.model.GameState
import de.schaetzit.core.model.Phase
import de.schaetzit.core.model.Player
import de.schaetzit.core.model.PlayerKind
import de.schaetzit.core.model.RuleConfig
import de.schaetzit.core.protocol.ClientMessage
import de.schaetzit.core.protocol.LobbySettings
import de.schaetzit.core.protocol.MemberInfo
import de.schaetzit.core.protocol.Protocol
import de.schaetzit.core.protocol.RoomCodes
import de.schaetzit.core.protocol.RoomInfo
import de.schaetzit.core.protocol.ServerMessage
import de.schaetzit.core.questions.QuestionDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.slf4j.LoggerFactory
import java.util.Random
import java.util.UUID

/** A connected client (WebSocket session or test double). */
interface Connection {
    suspend fun send(text: String)
}

/**
 * Server-authoritative room management.
 *
 * - The server owns the [GameState] of every room and validates every intent with the shared
 *   [GameEngine] (correct player, current state version, rules). Clients only send intents.
 * - Sequence numbers make client messages idempotent: a repeated message is acknowledged but
 *   not applied twice.
 * - AI opponents and the autopilot for players who are offline longer than
 *   [LobbySettings.autopilotSeconds] are played by the server.
 * - If the host leaves the lobby or is offline longer than [hostGraceMillis], another connected
 *   member becomes host (the host only matters for lobby settings and the start).
 * - Rooms without any connected member are removed after [roomTtlMillis].
 */
class RoomManager(
    private val scope: CoroutineScope,
    private val clock: () -> Long = System::currentTimeMillis,
    val hostGraceMillis: Long = 10_000,
    val roomTtlMillis: Long = 30 * 60 * 1000L,
) {
    private val log = LoggerFactory.getLogger("SchaetzItServer")
    private val engine = GameEngine { id -> QuestionDatabase.byId(id) ?: error("unknown question $id") }
    private val brain = AiBrain(engine)
    private val rnd = Random()

    class Member(val id: String, val token: String, var name: String, var color: Int, var connection: Connection?, var lastSeen: Long) {
        var offlineSince: Long? = null
        var lastSeq: Long = 0
        val connected get() = connection != null
    }

    class Room(val code: String, var hostId: String) {
        val members = LinkedHashMap<String, Member>()
        var settings = LobbySettings()
        var state: GameState? = null
        var lastActivity = 0L
        var aiJob: Job? = null
        val started get() = state != null
    }

    private val mutex = Mutex()
    private val rooms = HashMap<String, Room>()
    private val byConnection = HashMap<Connection, Pair<String, String>>()

    suspend fun roomCount() = mutex.withLock { rooms.size }
    suspend fun state(code: String) = mutex.withLock { rooms[code]?.state }
    suspend fun hostOf(code: String) = mutex.withLock { rooms[code]?.hostId }

    // ------------------------------------------------------------------ entry points

    suspend fun handle(conn: Connection, text: String) {
        val msg = try { Protocol.decodeClient(text) } catch (e: Exception) {
            runCatching { conn.send(Protocol.encode(ServerMessage.Error("bad_message", e.message ?: ""))) }
            return
        }
        val out = mutex.withLock { process(conn, msg) }
        deliver(out)
    }

    suspend fun disconnected(conn: Connection) {
        val out = mutex.withLock {
            val (code, memberId) = byConnection.remove(conn) ?: return@withLock emptyList()
            val room = rooms[code] ?: return@withLock emptyList()
            val m = room.members[memberId] ?: return@withLock emptyList()
            if (m.connection === conn) {
                m.connection = null
                m.offlineSince = clock()
                m.lastSeen = clock()
                log.info("room {}: {} disconnected", code, m.name)
            }
            roomUpdate(room)
        }
        deliver(out)
    }

    /** Periodic maintenance (call every second): host migration, autopilot, cleanup. */
    suspend fun tick() {
        val out = mutex.withLock {
            val now = clock()
            val result = mutableListOf<Pair<Connection, String>>()
            val it = rooms.values.iterator()
            while (it.hasNext()) {
                val room = it.next()
                if (room.members.values.none { m -> m.connected } && now - room.lastActivity > roomTtlMillis) {
                    room.aiJob?.cancel()
                    it.remove()
                    log.info("room {} removed (inactive)", room.code)
                    continue
                }
                val host = room.members[room.hostId]
                if (host != null && !host.connected && (host.offlineSince ?: now) <= now - hostGraceMillis) {
                    room.members.values.firstOrNull { m -> m.connected }?.let { nh ->
                        room.hostId = nh.id
                        log.info("room {}: host role moved to {}", room.code, nh.name)
                    }
                }
                result += roomUpdate(room)
                // Re-check whether the AI has to play (autopilot thresholds pass over time).
                if (room.aiJob?.isActive != true) scheduleAi(room)
            }
            result
        }
        deliver(out)
    }

    private suspend fun deliver(out: List<Pair<Connection, String>>) {
        out.forEach { (c, m) -> runCatching { c.send(m) } }
    }

    // ------------------------------------------------------------------ message processing

    private fun process(conn: Connection, msg: ClientMessage): List<Pair<Connection, String>> {
        val now = clock()
        fun err(code: String, message: String = "") = listOf(conn to Protocol.encode(ServerMessage.Error(code, message, msg.seq)))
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
                room.members[id] = Member(id, msg.token, msg.name.trim().take(20), msg.color, conn, now).also { it.lastSeq = msg.seq }
                room.lastActivity = now
                rooms[code] = room
                byConnection[conn] = code to id
                log.info("room {} created by {}", code, msg.name)
                listOf(conn to Protocol.encode(ServerMessage.Welcome(id, info(room))))
            }
            is ClientMessage.Join -> {
                if (msg.protocol != Protocol.VERSION) return err("protocol_mismatch")
                val code = RoomCodes.normalize(msg.code)
                if (!RoomCodes.isValid(code)) return err("invalid_code")
                val room = rooms[code] ?: return err("room_not_found")
                val existing = room.members.values.firstOrNull { it.token == msg.token }
                detach(conn)
                val member = if (existing != null) {
                    existing.connection?.let { byConnection.remove(it) }
                    existing.connection = conn
                    existing.lastSeen = now
                    existing.offlineSince = null
                    log.info("room {}: {} reconnected", code, existing.name)
                    existing
                } else {
                    if (room.started) return err("already_started")
                    if (room.members.size + room.settings.aiPlayers.size >= RuleConfig.MAX_PLAYERS) return err("room_full")
                    if (msg.name.isBlank()) return err("empty_name")
                    val id = newId()
                    val color = if (room.members.values.any { it.color == msg.color } || room.settings.aiPlayers.any { it.color == msg.color })
                        (0 until 8).first { c -> room.members.values.none { it.color == c } && room.settings.aiPlayers.none { it.color == c } }
                    else msg.color
                    Member(id, msg.token, uniqueName(room, msg.name.trim().take(20)), color, conn, now).also {
                        room.members[id] = it
                        log.info("room {}: {} joined", code, it.name)
                    }
                }
                member.lastSeq = maxOf(member.lastSeq, msg.seq)
                byConnection[conn] = code to member.id
                room.lastActivity = now
                val out = mutableListOf(conn to Protocol.encode(ServerMessage.Welcome(member.id, info(room))))
                room.state?.let { out += conn to Protocol.encode(ServerMessage.State(it.version, it)) }
                out += roomUpdate(room, except = conn)
                scheduleAi(room)
                out
            }
            else -> {
                val (room, member) = memberOf(conn) ?: return err("not_in_room")
                if (msg.seq != 0L && msg.seq <= member.lastSeq) {
                    // Duplicate (e.g. resent after a reconnect): acknowledge, do not apply twice.
                    return listOf(conn to Protocol.encode(ServerMessage.Ack(msg.seq)))
                }
                if (msg.seq != 0L) member.lastSeq = msg.seq
                room.lastActivity = now
                member.lastSeen = now
                processInRoom(conn, room, member, msg)
            }
        }
    }

    private fun processInRoom(conn: Connection, room: Room, member: Member, msg: ClientMessage): List<Pair<Connection, String>> {
        fun err(code: String, message: String = "") = listOf(conn to Protocol.encode(ServerMessage.Error(code, message, msg.seq)))
        return when (msg) {
            is ClientMessage.UpdateSettings -> {
                if (member.id != room.hostId) return err("not_host")
                if (room.started) return err("already_started")
                if (room.members.size + msg.settings.aiPlayers.size > RuleConfig.MAX_PLAYERS) return err("room_full")
                if (msg.settings.rules.problems().isNotEmpty()) return err("bad_rules")
                room.settings = msg.settings.copy(autopilotSeconds = msg.settings.autopilotSeconds.coerceIn(1, 600), aiSpeed = msg.settings.aiSpeed.coerceIn(0.0, 2.0))
                roomUpdate(room) + (conn to Protocol.encode(ServerMessage.Ack(msg.seq)))
            }
            is ClientMessage.StartGame -> {
                if (member.id != room.hostId) return err("not_host")
                if (room.started) return err("already_started")
                val players = room.members.values.map { Player(it.id, it.name, it.color) } +
                    room.settings.aiPlayers.map { it.copy(kind = PlayerKind.AI) }
                val starter = msg.firstStarter?.coerceIn(0, players.size - 1) ?: rnd.nextInt(players.size.coerceAtLeast(1))
                val config = GameConfig(players, room.settings.rules, room.settings.categories, room.settings.difficulties, starter, rnd.nextLong(), clock())
                val problems = GameEngine.validateConfig(config, QuestionDatabase.all())
                if (problems.isNotEmpty()) return err("invalid_config", problems.joinToString())
                val state = engine.newGame(config, QuestionDatabase.all())
                room.state = state
                log.info("room {}: game started with {} players", room.code, players.size)
                val out = broadcastState(room) + roomUpdate(room) + (conn to Protocol.encode(ServerMessage.Ack(msg.seq)))
                scheduleAi(room)
                out
            }
            is ClientMessage.Intent -> {
                val s = room.state ?: return err("not_started")
                if (msg.action.playerId != member.id) return err("wrong_player")
                if (msg.baseVersion != s.version) {
                    return err("stale_version") + (conn to Protocol.encode(ServerMessage.State(s.version, s)))
                }
                val result = engine.reduce(s, msg.action)
                val next = result.getOrElse { e ->
                    return err("rule_violation", e.message ?: "") + (conn to Protocol.encode(ServerMessage.State(s.version, s)))
                }
                room.state = next
                if (next.phase == Phase.GAME_OVER) log.info("room {}: game over", room.code)
                val out = broadcastState(room) + (conn to Protocol.encode(ServerMessage.Ack(msg.seq)))
                scheduleAi(room)
                out
            }
            is ClientMessage.Leave -> {
                byConnection.remove(conn)
                if (!room.started) {
                    room.members.remove(member.id)
                    if (room.members.isEmpty()) { rooms.remove(room.code); return emptyList() }
                    if (room.hostId == member.id) room.hostId = room.members.keys.first()
                } else {
                    member.connection = null
                    member.offlineSince = clock()
                    if (room.hostId == member.id) room.members.values.firstOrNull { it.connected }?.let { room.hostId = it.id }
                }
                log.info("room {}: {} left", room.code, member.name)
                roomUpdate(room)
            }
            else -> err("unexpected")
        }
    }

    // ------------------------------------------------------------------ AI and autopilot

    private fun autopilotActive(room: Room, playerId: String): Boolean {
        val m = room.members[playerId] ?: return false
        val since = m.offlineSince ?: return false
        return !m.connected && clock() - since >= room.settings.autopilotSeconds * 1000L
    }

    /** Must be called while holding the mutex. */
    private fun scheduleAi(room: Room) {
        val s = room.state ?: return
        if (s.phase == Phase.GAME_OVER) return
        val p = s.currentPlayer
        val aiTurn = p.kind == PlayerKind.AI || autopilotActive(room, p.id)
        if (!aiTurn) return
        if (room.aiJob?.isActive == true) return
        val version = s.version
        val wait = (AiBrain.thinkMillis(s, if (p.kind == PlayerKind.AI) p else p.copy(aiLevel = de.schaetzit.core.model.AiLevel.MEDIUM), rnd) * room.settings.aiSpeed).toLong()
        room.aiJob = scope.launch {
            delay(wait)
            val out = mutex.withLock {
                val cur = room.state
                if (cur == null || cur.version != version || rooms[room.code] !== room) return@withLock emptyList()
                val actor = cur.currentPlayer
                val playAs = if (actor.kind == PlayerKind.AI) actor else actor.copy(aiPersona = "vito", aiLevel = de.schaetzit.core.model.AiLevel.MEDIUM)
                val decision = brain.next(cur.copy(config = cur.config.copy(players = cur.players.map { if (it.id == actor.id) playAs else it })), rnd)
                val next = engine.reduce(cur, decision.action).getOrNull() ?: return@withLock emptyList()
                room.state = next
                room.lastActivity = clock()
                room.aiJob = null
                val o = broadcastState(room)
                scheduleAi(room)
                o
            }
            deliver(out)
        }
    }

    // ------------------------------------------------------------------ helpers

    private fun broadcastState(room: Room): List<Pair<Connection, String>> {
        val s = room.state ?: return emptyList()
        val text = Protocol.encode(ServerMessage.State(s.version, s))
        return room.members.values.mapNotNull { m -> m.connection?.let { it to text } }
    }

    private fun info(room: Room): RoomInfo {
        val now = clock()
        return RoomInfo(
            code = room.code,
            members = room.members.values.map {
                MemberInfo(it.id, it.name, it.color, it.connected, it.id == room.hostId,
                    offlineSeconds = it.offlineSince?.let { s -> ((now - s) / 1000).toInt() } ?: 0,
                    autopilot = room.started && autopilotActive(room, it.id))
            },
            hostId = room.hostId,
            started = room.started,
            settings = room.settings,
        )
    }

    private fun roomUpdate(room: Room, except: Connection? = null): List<Pair<Connection, String>> {
        val text = Protocol.encode(ServerMessage.Room(info(room)))
        return room.members.values.mapNotNull { m -> m.connection?.takeIf { it !== except }?.let { it to text } }
    }

    private fun detach(conn: Connection) {
        val (code, id) = byConnection.remove(conn) ?: return
        rooms[code]?.members?.get(id)?.let { if (it.connection === conn) { it.connection = null; it.offlineSince = clock() } }
    }

    private fun memberOf(conn: Connection): Pair<Room, Member>? {
        val (code, id) = byConnection[conn] ?: return null
        val room = rooms[code] ?: return null
        val m = room.members[id] ?: return null
        return room to m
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
