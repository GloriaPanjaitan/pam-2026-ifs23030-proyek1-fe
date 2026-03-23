package org.delcom.blog.prefs

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

class AuthTokenPref(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_AUTH_TOKEN = "AUTH_TOKEN"
        private const val KEY_REFRESH_TOKEN = "REFRESH_TOKEN"
    }

    fun saveAuthToken(token: String) = prefs.edit { putString(KEY_AUTH_TOKEN, token) }
    fun getAuthToken(): String? = prefs.getString(KEY_AUTH_TOKEN, null)
    fun clearAuthToken() = prefs.edit { remove(KEY_AUTH_TOKEN) }

    fun saveRefreshToken(token: String) = prefs.edit { putString(KEY_REFRESH_TOKEN, token) }
    fun getRefreshToken(): String? = prefs.getString(KEY_REFRESH_TOKEN, null)
    fun clearRefreshToken() = prefs.edit { remove(KEY_REFRESH_TOKEN) }

    fun isLoggedIn(): Boolean = getAuthToken() != null
    fun clearAll() = prefs.edit { clear() }
}