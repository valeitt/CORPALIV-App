package com.example.corpaliv.data.local

import android.content.Context

class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences("corpaliv_session", Context.MODE_PRIVATE)

    fun guardar(token: String, rol: String, email: String) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_ROL, rol)
            .putString(KEY_EMAIL, email)
            .apply()
    }

    fun limpiar() {
        prefs.edit()
            .remove(KEY_TOKEN)
            .remove(KEY_ROL)
            .remove(KEY_EMAIL)
            .apply()
    }

    val token: String?
        get() = prefs.getString(KEY_TOKEN, null)

    val rol: String?
        get() = prefs.getString(KEY_ROL, null)

    val email: String?
        get() = prefs.getString(KEY_EMAIL, null)

    private companion object {
        const val KEY_TOKEN = "token"
        const val KEY_ROL = "rol"
        const val KEY_EMAIL = "email"
    }
}
