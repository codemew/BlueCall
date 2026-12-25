package com.codemew.bluecall.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

private val Context.historyStore: DataStore<Preferences> by preferencesDataStore(name = "history")

/** Recent calls and favourites, stored on this phone only (in a file of their own). */
class CallHistoryRepository(context: Context) {
    private val store = context.applicationContext.historyStore

    val entries: Flow<List<CallLogEntry>> = store.data
        .map { CallHistory.decode(it[ENTRIES]) }
        .distinctUntilChanged()

    val favourites: Flow<List<Favourite>> = store.data
        .map { CallHistory.decodeFavourites(it[FAVOURITES]) }
        .distinctUntilChanged()

    /** Adds a finished call, and refreshes the name of a favourite that has changed it. */
    suspend fun record(entry: CallLogEntry) = store.edit {
        it[ENTRIES] = CallHistory.encode(CallHistory.add(CallHistory.decode(it[ENTRIES]), entry))
        val favourites = CallHistory.decodeFavourites(it[FAVOURITES])
        val renamed = CallHistory.renameFavourite(favourites, entry.phoneId, entry.name)
        if (renamed != favourites) it[FAVOURITES] = CallHistory.encodeFavourites(renamed)
    }

    suspend fun remove(entry: CallLogEntry) = store.edit {
        it[ENTRIES] = CallHistory.encode(CallHistory.remove(CallHistory.decode(it[ENTRIES]), entry))
    }

    suspend fun toggleFavourite(phoneId: Int, name: String) = store.edit {
        val updated = CallHistory.toggleFavourite(CallHistory.decodeFavourites(it[FAVOURITES]), phoneId, name)
        it[FAVOURITES] = CallHistory.encodeFavourites(updated)
    }

    /** Forgets every recent call. Favourites are kept. */
    suspend fun clearRecents() = store.edit { it.remove(ENTRIES) }

    private companion object {
        val ENTRIES = stringPreferencesKey("entries")
        val FAVOURITES = stringPreferencesKey("favourites")
    }
}
