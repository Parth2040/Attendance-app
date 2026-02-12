package com.meet.attenadmin

import android.content.Context
import java.util.UUID

/**
 * Local profile that replaces Google / Firebase sign-in.
 * The name is typed in once on the welcome screen and a random ID is generated on this device.
 */
object LocalUser {
    private const val PREFS = "localUser"
    private const val KEY_NAME = "name"
    private const val KEY_UID = "uid"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun isSetUp(context: Context): Boolean = name(context).isNotEmpty()

    fun name(context: Context): String =
        prefs(context).getString(KEY_NAME, "").orEmpty()

    fun setName(context: Context, name: String) {
        prefs(context).edit().putString(KEY_NAME, name.trim()).apply()
        uid(context)
    }

    fun uid(context: Context): String {
        val p = prefs(context)
        var id = p.getString(KEY_UID, null)
        if (id.isNullOrEmpty()) {
            id = UUID.randomUUID().toString()
            p.edit().putString(KEY_UID, id).apply()
        }
        return id
    }

    fun clear(context: Context) {
        prefs(context).edit().clear().apply()
    }
}
