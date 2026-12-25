package com.codemew.bluecall.data

import com.codemew.bluecall.call.EndReason
import com.codemew.bluecall.call.Transport
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class CallHistoryTest {
    private fun entry(id: Int, at: Long, name: String = "Phone $id") = CallLogEntry(
        phoneId = id,
        name = name,
        transport = Transport.WIFI,
        direction = CallDirection.OUTGOING,
        outcome = CallOutcome.COMPLETED,
        startedAtMs = at,
        durationMs = 61_000,
    )

    @Test
    fun entriesRoundTripIncludingAwkwardNames() {
        val entries = listOf(
            entry(1, 300, "Alex's Galaxy"),
            entry(-2, 200, "Tab\there\nnew line \\ back\\slash"),
            entry(3, 100, "Émilie ☎ 📱"),
            entry(4, 50, ""),
        ).map { it.copy(direction = CallDirection.INCOMING, outcome = CallOutcome.MISSED, transport = Transport.BLUETOOTH) }
        assertEquals(entries, CallHistory.decode(CallHistory.encode(entries)))
    }

    @Test
    fun unreadableLinesAreSkipped() {
        val good = CallHistory.encode(listOf(entry(1, 10)))
        val text = listOf("2\tfuture\tformat", "garbage", good, "1\tx\tWIFI\tOUTGOING\tCOMPLETED\t1\t1\tbad id").joinToString("\n")
        assertEquals(listOf(entry(1, 10)), CallHistory.decode(text))
        assertEquals(emptyList<CallLogEntry>(), CallHistory.decode(null))
        assertEquals(emptyList<CallLogEntry>(), CallHistory.decode(""))
    }

    @Test
    fun newestFirstAndCapped() {
        var list = emptyList<CallLogEntry>()
        for (i in 1..(CallHistory.MAX_ENTRIES + 10)) list = CallHistory.add(list, entry(i, i * 1000L))
        assertEquals(CallHistory.MAX_ENTRIES, list.size)
        assertEquals(CallHistory.MAX_ENTRIES + 10, list.first().phoneId)
        assertTrue(list.zipWithNext().all { (a, b) -> a.startedAtMs >= b.startedAtMs })
    }

    @Test
    fun removeTakesOutOneCall() {
        val list = listOf(entry(1, 300), entry(1, 200), entry(2, 100))
        assertEquals(listOf(entry(1, 300), entry(2, 100)), CallHistory.remove(list, entry(1, 200)))
    }

    @Test
    fun everyEndReasonHasAnOutcome() {
        for (reason in EndReason.entries) {
            CallHistory.outcomeOf(reason, connected = true)
            CallHistory.outcomeOf(reason, connected = false)
        }
        assertEquals(CallOutcome.COMPLETED, CallHistory.outcomeOf(EndReason.HUNG_UP, connected = true))
        assertEquals(CallOutcome.COMPLETED, CallHistory.outcomeOf(EndReason.REMOTE_HUNG_UP, connected = true))
        assertEquals(CallOutcome.COMPLETED, CallHistory.outcomeOf(EndReason.LINK_LOST, connected = true))
        assertEquals(CallOutcome.FAILED, CallHistory.outcomeOf(EndReason.LINK_LOST, connected = false))
        assertEquals(CallOutcome.MISSED, CallHistory.outcomeOf(EndReason.MISSED, connected = false))
        assertEquals(CallOutcome.DECLINED, CallHistory.outcomeOf(EndReason.DECLINED, connected = false))
        assertEquals(CallOutcome.DECLINED, CallHistory.outcomeOf(EndReason.REMOTE_DECLINED, connected = false))
        assertEquals(CallOutcome.BUSY, CallHistory.outcomeOf(EndReason.BUSY, connected = false))
        assertEquals(CallOutcome.NOT_ANSWERED, CallHistory.outcomeOf(EndReason.NO_ANSWER, connected = false))
        assertEquals(CallOutcome.FAILED, CallHistory.outcomeOf(EndReason.CONNECTION_FAILED, connected = false))
        assertEquals(CallOutcome.CANCELLED, CallHistory.outcomeOf(EndReason.CANCELLED, connected = false))
    }

    @Test
    fun favouritesToggleAndStaySorted() {
        var favs = CallHistory.toggleFavourite(emptyList(), 2, "zed")
        favs = CallHistory.toggleFavourite(favs, 1, "Amy")
        assertEquals(listOf(Favourite(1, "Amy"), Favourite(2, "zed")), favs)
        favs = CallHistory.toggleFavourite(favs, 2, "zed")
        assertEquals(listOf(Favourite(1, "Amy")), favs)
        val text = CallHistory.encodeFavourites(listOf(Favourite(1, "A\tB"), Favourite(5, "Kim")))
        assertEquals(listOf(Favourite(1, "A\tB"), Favourite(5, "Kim")), CallHistory.decodeFavourites(text))
    }

    @Test
    fun favouriteNamesFollowThePhone() {
        val favs = listOf(Favourite(1, "Old name"), Favourite(2, "Bo"))
        assertEquals(
            listOf(Favourite(2, "Bo"), Favourite(1, "New name")),
            CallHistory.renameFavourite(favs, 1, "New name"),
        )
        assertEquals(favs, CallHistory.renameFavourite(favs, 1, " "))
        assertEquals(favs, CallHistory.renameFavourite(favs, 9, "Not a favourite"))
    }

    @Test
    fun phoneIdsAreNeverZero() {
        val zeroFirst = object : Random() {
            var calls = 0
            override fun nextBits(bitCount: Int): Int = if (calls++ == 0) 0 else 42
        }
        assertEquals(42, PhoneIdentity.newId(zeroFirst))
        assertNotEquals(0, PhoneIdentity.newId())
    }
}
