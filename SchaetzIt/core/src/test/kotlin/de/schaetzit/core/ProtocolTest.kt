package de.schaetzit.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertFalse

class ProtocolTest {
    @Test fun clientMessagesRoundTrip() {
        val msgs = listOf(
            ClientMessage.Create("Anna", 1, "tok"),
            ClientMessage.Join("ABCDE", "Ben", 2, "tok2"),
            ClientMessage.Intent(GameAction.PlaceBlock("p1", 3, 2), 17),
            ClientMessage.PublishState(3, "{}"),
            ClientMessage.UpdateSettings(LobbySettings(categories = setOf(Category.SPORT))),
            ClientMessage.Leave,
            ClientMessage.Ping(5),
        )
        msgs.forEach { assertEquals(it, Protocol.decodeClient(Protocol.encode(it))) }
    }

    @Test fun serverMessagesRoundTrip() {
        val room = RoomInfo("ABCDE", listOf(MemberInfo("a", "Anna", 0, true, true)), "a", false, LobbySettings())
        val msgs = listOf(
            ServerMessage.Welcome("a", room), ServerMessage.Room(room), ServerMessage.State(1, "{}"),
            ServerMessage.Intent("b", GameAction.Doubt("b"), 4), ServerMessage.Error("x"), ServerMessage.Pong(1),
        )
        msgs.forEach { assertEquals(it, Protocol.decodeServer(Protocol.encode(it))) }
    }

    @Test fun roomCodes() {
        val c = RoomCodes.random()
        assertTrue(RoomCodes.isValid(c))
        assertEquals("ABCDE", RoomCodes.normalize(" ab-cde "))
        assertFalse(RoomCodes.isValid("AB0DE"))
    }
}
