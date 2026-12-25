package com.codemew.bluecall.data

import android.content.Context
import androidx.core.content.edit
import java.security.SecureRandom
import kotlin.random.Random
import kotlin.random.asKotlinRandom

/**
 * This phone's BlueCall id: a random number made once and kept, so other phones
 * recognise it again (recent calls, favourites). It's advertised next to the
 * display name while BlueCall is open, and never leaves the phone otherwise.
 *
 * Kept in a tiny SharedPreferences file so the service can read it straight away.
 */
object PhoneIdentity {
    private const val PREFS = "identity"
    private const val KEY = "phone_id"

    fun get(context: Context): Int {
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val stored = prefs.getInt(KEY, 0)
        if (stored != 0) return stored
        val id = newId()
        prefs.edit { putInt(KEY, id) }
        return id
    }

    /** A new id. Other phones will see this one as a new phone: favourites there won't match it. */
    fun reset(context: Context): Int {
        val id = newId()
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit { putInt(KEY, id) }
        return id
    }

    /** A random non-zero id (zero means "unknown" on the wire). */
    fun newId(random: Random = secureRandom): Int {
        while (true) {
            val id = random.nextInt()
            if (id != 0) return id
        }
    }

    private val secureRandom: Random by lazy { SecureRandom().asKotlinRandom() }
}
