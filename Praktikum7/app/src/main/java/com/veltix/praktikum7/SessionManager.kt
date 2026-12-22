package com.veltix.praktikum7

import android.content.Context

class SessionManager(context: Context) {

    private val preferences = context.getSharedPreferences(
        "member_session",
        Context.MODE_PRIVATE
    )

    fun saveSession(name: String, token: String) {
        preferences.edit()
            .putString("member_name", name)
            .putString("member_token", token)
            .putBoolean("is_logged_in", true)
            .apply()
    }

    fun getMemberName(): String? {
        return preferences.getString("member_name", null)
    }

    fun getMemberToken(): String? {
        return preferences.getString("member_token", null)
    }

    fun isLoggedIn(): Boolean {
        return preferences.getBoolean("is_logged_in", false) &&
                !getMemberToken().isNullOrBlank()
    }

    fun clearSession() {
        preferences.edit().clear().apply()
    }
}
