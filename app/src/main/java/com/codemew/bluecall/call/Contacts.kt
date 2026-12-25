package com.codemew.bluecall.call

import com.codemew.bluecall.data.CallLogEntry
import com.codemew.bluecall.data.Favourite

/** A starred phone, and whether it's nearby right now. */
data class FavouriteContact(val phoneId: Int, val name: String, val nearby: NearbyPeer?)

/** A recent call, and whether that phone is nearby right now. */
data class RecentCall(val entry: CallLogEntry, val nearby: NearbyPeer?, val favourite: Boolean)

/**
 * Joins favourites and recent calls with the Nearby list: pure, so the
 * matching and the suggested connection are unit-tested.
 */
object Contacts {
    /**
     * The connection to offer first: direct Wi-Fi when the other phone has it
     * (better sound and range, and it leaves Bluetooth free for earphones),
     * otherwise Bluetooth.
     */
    fun suggestedTransport(peer: NearbyPeer): Transport? = when {
        peer.wifi -> Transport.WIFI
        peer.bluetooth -> Transport.BLUETOOTH
        else -> null
    }

    /** Favourites with nearby ones first, each group in name order; names follow what the phone shows now. */
    fun favourites(favourites: List<Favourite>, nearby: List<NearbyPeer>): List<FavouriteContact> {
        val byId = nearby.associateBy { it.sessionId }
        return favourites
            .map { f ->
                val peer = byId[f.phoneId]
                FavouriteContact(f.phoneId, peer?.name?.takeIf { it.isNotBlank() } ?: f.name, peer)
            }
            .sortedWith(compareBy<FavouriteContact>({ it.nearby == null }, { it.name.lowercase() }, { it.phoneId }))
    }

    /** The newest [limit] calls, newest first. */
    fun recents(
        entries: List<CallLogEntry>,
        nearby: List<NearbyPeer>,
        favourites: List<Favourite>,
        limit: Int = 12,
    ): List<RecentCall> {
        val byId = nearby.associateBy { it.sessionId }
        val starred = favourites.mapTo(HashSet()) { it.phoneId }
        return entries.sortedByDescending { it.startedAtMs }.take(limit).map {
            RecentCall(it, byId[it.phoneId], it.phoneId in starred)
        }
    }

    fun isFavourite(favourites: List<Favourite>, phoneId: Int): Boolean = favourites.any { it.phoneId == phoneId }
}
