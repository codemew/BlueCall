package com.codemew.bluecall.call

import com.codemew.bluecall.data.CallDirection
import com.codemew.bluecall.data.CallLogEntry
import com.codemew.bluecall.data.CallOutcome
import com.codemew.bluecall.data.Favourite
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ContactsTest {
    private val both = NearbyPeer(1, "Alex", bluetoothBars = 3, wifi = true)
    private val btOnly = NearbyPeer(2, "Bo", bluetoothBars = 4, wifi = false)
    private val wifiOnly = NearbyPeer(3, "Cy", bluetoothBars = null, wifi = true)

    private fun call(id: Int, at: Long) =
        CallLogEntry(id, "Phone $id", Transport.BLUETOOTH, CallDirection.INCOMING, CallOutcome.MISSED, at, 0)

    @Test
    fun wifiIsSuggestedWhenTheOtherPhoneHasIt() {
        assertEquals(Transport.WIFI, Contacts.suggestedTransport(both))
        assertEquals(Transport.WIFI, Contacts.suggestedTransport(wifiOnly))
        assertEquals(Transport.BLUETOOTH, Contacts.suggestedTransport(btOnly))
        assertNull(Contacts.suggestedTransport(NearbyPeer(9, "Gone")))
    }

    @Test
    fun nearbyFavouritesComeFirstWithTheirCurrentName() {
        val favs = listOf(Favourite(2, "Bo"), Favourite(7, "Away"), Favourite(1, "Old Alex"), Favourite(8, "Also away"))
        val result = Contacts.favourites(favs, listOf(both, btOnly, wifiOnly))
        assertEquals(listOf(1, 2, 8, 7), result.map { it.phoneId })
        assertEquals("Alex", result.first().name)
        assertEquals(both, result.first().nearby)
        assertNull(result.last().nearby)
        assertEquals("Away", result.last().name)
    }

    @Test
    fun recentsAreNewestFirstAndKnowWhoIsNearby() {
        val entries = listOf(call(2, 100), call(5, 300), call(1, 200))
        val recents = Contacts.recents(entries, listOf(both, btOnly), listOf(Favourite(1, "Alex")))
        assertEquals(listOf(5, 1, 2), recents.map { it.entry.phoneId })
        assertNull(recents[0].nearby)
        assertEquals(both, recents[1].nearby)
        assertTrue(recents[1].favourite)
        assertFalse(recents[2].favourite)
    }

    @Test
    fun recentsAreLimited() {
        val entries = (1..30).map { call(it, it.toLong()) }
        assertEquals(12, Contacts.recents(entries, emptyList(), emptyList()).size)
        assertEquals(5, Contacts.recents(entries, emptyList(), emptyList(), limit = 5).size)
    }
}
