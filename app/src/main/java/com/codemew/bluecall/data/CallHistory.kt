package com.codemew.bluecall.data

import com.codemew.bluecall.call.EndReason
import com.codemew.bluecall.call.Transport

enum class CallDirection { OUTGOING, INCOMING }

enum class CallOutcome {
    /** Connected and then ended normally. */
    COMPLETED,

    /** Incoming, not answered here. */
    MISSED,

    /** Declined, by this phone (incoming) or the other one (outgoing). */
    DECLINED,

    /** Outgoing, rang but wasn't answered. */
    NOT_ANSWERED,

    /** Outgoing, the other phone was on another call. */
    BUSY,

    /** Couldn't connect, or the connection dropped before the call was answered. */
    FAILED,

    /** Outgoing, hung up before it was answered. */
    CANCELLED,
}

/** One finished call. [phoneId] is the other phone's BlueCall id. */
data class CallLogEntry(
    val phoneId: Int,
    val name: String,
    val transport: Transport,
    val direction: CallDirection,
    val outcome: CallOutcome,
    val startedAtMs: Long,
    val durationMs: Long,
)

data class Favourite(val phoneId: Int, val name: String)

/**
 * Recent calls and favourites: pure rules and a small text format, so they're
 * unit-tested and stored without extra libraries. Everything stays on this phone.
 */
object CallHistory {
    const val MAX_ENTRIES = 50
    private const val VERSION = "1"

    /** How a call ended, as the history shows it. [connected] is whether it was ever answered. */
    fun outcomeOf(reason: EndReason, connected: Boolean): CallOutcome = when (reason) {
        EndReason.HUNG_UP, EndReason.REMOTE_HUNG_UP -> if (connected) CallOutcome.COMPLETED else CallOutcome.CANCELLED
        EndReason.LINK_LOST -> if (connected) CallOutcome.COMPLETED else CallOutcome.FAILED
        EndReason.DECLINED, EndReason.REMOTE_DECLINED -> CallOutcome.DECLINED
        EndReason.BUSY -> CallOutcome.BUSY
        EndReason.NO_ANSWER -> CallOutcome.NOT_ANSWERED
        EndReason.MISSED -> CallOutcome.MISSED
        EndReason.CONNECTION_FAILED -> CallOutcome.FAILED
        EndReason.CANCELLED -> CallOutcome.CANCELLED
    }

    /** Adds [entry] at the top, keeping the newest [MAX_ENTRIES]. */
    fun add(entries: List<CallLogEntry>, entry: CallLogEntry): List<CallLogEntry> =
        (listOf(entry) + entries).sortedByDescending { it.startedAtMs }.take(MAX_ENTRIES)

    fun remove(entries: List<CallLogEntry>, entry: CallLogEntry): List<CallLogEntry> =
        entries.filterNot { it.phoneId == entry.phoneId && it.startedAtMs == entry.startedAtMs }

    /** Stars or un-stars a phone. Favourites are kept in name order. */
    fun toggleFavourite(favourites: List<Favourite>, phoneId: Int, name: String): List<Favourite> =
        if (favourites.any { it.phoneId == phoneId }) {
            favourites.filterNot { it.phoneId == phoneId }
        } else {
            sortFavourites(favourites + Favourite(phoneId, name))
        }

    /** Keeps a favourite's name up to date when that phone shows a new one. */
    fun renameFavourite(favourites: List<Favourite>, phoneId: Int, name: String): List<Favourite> {
        if (name.isBlank() || favourites.none { it.phoneId == phoneId && it.name != name }) return favourites
        return sortFavourites(favourites.map { if (it.phoneId == phoneId) it.copy(name = name) else it })
    }

    private fun sortFavourites(list: List<Favourite>) = list.sortedWith(compareBy({ it.name.lowercase() }, { it.phoneId }))

    fun encode(entries: List<CallLogEntry>): String = entries.joinToString("\n") { e ->
        listOf(
            VERSION,
            e.phoneId.toString(),
            e.transport.name,
            e.direction.name,
            e.outcome.name,
            e.startedAtMs.toString(),
            e.durationMs.toString(),
            escape(e.name),
        ).joinToString("\t")
    }

    /** Reads what [encode] wrote. Lines it can't read (a newer format, damage) are skipped. */
    fun decode(text: String?): List<CallLogEntry> {
        if (text.isNullOrEmpty()) return emptyList()
        return text.split('\n').mapNotNull { line ->
            val f = line.split('\t')
            if (f.size != 8 || f[0] != VERSION) return@mapNotNull null
            CallLogEntry(
                phoneId = f[1].toIntOrNull() ?: return@mapNotNull null,
                transport = enumValueOrNull<Transport>(f[2]) ?: return@mapNotNull null,
                direction = enumValueOrNull<CallDirection>(f[3]) ?: return@mapNotNull null,
                outcome = enumValueOrNull<CallOutcome>(f[4]) ?: return@mapNotNull null,
                startedAtMs = f[5].toLongOrNull() ?: return@mapNotNull null,
                durationMs = f[6].toLongOrNull()?.coerceAtLeast(0) ?: return@mapNotNull null,
                name = unescape(f[7]),
            )
        }
    }

    fun encodeFavourites(favourites: List<Favourite>): String =
        favourites.joinToString("\n") { listOf(VERSION, it.phoneId.toString(), escape(it.name)).joinToString("\t") }

    fun decodeFavourites(text: String?): List<Favourite> {
        if (text.isNullOrEmpty()) return emptyList()
        return text.split('\n').mapNotNull { line ->
            val f = line.split('\t')
            if (f.size != 3 || f[0] != VERSION) return@mapNotNull null
            Favourite(f[1].toIntOrNull() ?: return@mapNotNull null, unescape(f[2]))
        }.distinctBy { it.phoneId }
    }

    private fun escape(s: String): String = buildString {
        for (c in s) {
            when (c) {
                '\\' -> append("\\\\")
                '\t' -> append("\\t")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                else -> append(c)
            }
        }
    }

    private fun unescape(s: String): String = buildString {
        var i = 0
        while (i < s.length) {
            val c = s[i]
            if (c == '\\' && i + 1 < s.length) {
                when (s[i + 1]) {
                    't' -> append('\t')
                    'n' -> append('\n')
                    'r' -> append('\r')
                    else -> append(s[i + 1])
                }
                i += 2
            } else {
                append(c)
                i++
            }
        }
    }

    private inline fun <reified E : Enum<E>> enumValueOrNull(name: String): E? =
        enumValues<E>().firstOrNull { it.name == name }
}
