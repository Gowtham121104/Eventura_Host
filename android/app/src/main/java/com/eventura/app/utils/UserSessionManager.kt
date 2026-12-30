package com.eventura.app.utils

import android.content.Context
import android.content.SharedPreferences
import com.eventura.app.ui.admin.User
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserSessionManager @Inject constructor(
    @ApplicationContext context: Context,
    private val gson: Gson
) {
    private val prefs: SharedPreferences = context.getSharedPreferences(
        "user_session_prefs",
        Context.MODE_PRIVATE
    )

    companion object {
        private const val KEY_USER = "user"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_ROLE = "user_role"
    }

    /**
     * Save user session after login/register
     */
    fun saveUser(user: User) {
        prefs.edit().apply {
            putString(KEY_USER, gson.toJson(user))
            putString(KEY_USER_ID, user.id)        // ✅ Changed to putString
            putString(KEY_USER_NAME, user.name)
            putString(KEY_USER_EMAIL, user.email)
            putString(KEY_USER_ROLE, user.type)    // ✅ Changed to user.type
            apply()
        }
    }

    /**
     * Get current logged-in user
     */
    fun getUser(): User? {
        val userJson = prefs.getString(KEY_USER, null) ?: return null
        return try {
            gson.fromJson(userJson, User::class.java)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Get user ID (most commonly used)
     */
    fun getUserId(): Int {
        val idString = prefs.getString(KEY_USER_ID, null)
        return idString?.toIntOrNull() ?: -1
    }

    /**
     * Get user name
     */
    fun getUserName(): String? {
        return prefs.getString(KEY_USER_NAME, null)
    }

    /**
     * Get user email
     */
    fun getUserEmail(): String? {
        return prefs.getString(KEY_USER_EMAIL, null)
    }

    /**
     * Get user role
     */
    fun getUserRole(): String? {
        return prefs.getString(KEY_USER_ROLE, null)
    }

    /**
     * Check if user is logged in
     */
    fun isLoggedIn(): Boolean {
        return getUserId() > 0
    }

    /**
     * Clear user session on logout
     */
    fun clearUser() {
        prefs.edit().clear().apply()
    }
}
