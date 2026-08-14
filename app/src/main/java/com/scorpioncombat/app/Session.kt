package com.scorpioncombat.app

import android.content.Context

/** Guarda el access/refresh token en SharedPreferences (simple, sin cifrar). */
object Session {
    private const val PREFS = "sc_session"

    fun save(context: Context, access: String, refresh: String?) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.edit()
            .putString("access", access)
            .putString("refresh", refresh)
            .apply()
    }

    fun getAccess(context: Context): String? {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("access", null)
    }

    fun clear(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
    }
}
