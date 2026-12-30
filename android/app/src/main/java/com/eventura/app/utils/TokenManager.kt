package com.eventura.app.utils

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("eventura_prefs", Context.MODE_PRIVATE)

    fun saveToken(token: String) {
        sharedPreferences.edit().putString("auth_token", token).apply()
    }

    fun getToken(): String? {
        return sharedPreferences.getString("auth_token", null)
    }

    fun saveUserInfo(userId: String, userName: String, userEmail: String) {
        sharedPreferences.edit().apply {
            putString("user_id", userId)
            putString("user_name", userName)
            putString("user_email", userEmail)
            apply()
        }
    }

    fun getUserId(): Int {
        val userId = sharedPreferences.getString("user_id", null)
        return userId?.toIntOrNull() ?: -1  // ✅ Convert String to Int
    }    fun getUserName(): String? = sharedPreferences.getString("user_name", null)
    fun getUserEmail(): String? = sharedPreferences.getString("user_email", null)

    fun saveBusinessName(businessName: String) {
        sharedPreferences.edit().putString("business_name", businessName).apply()
    }

    fun getBusinessName(): String? {
        return sharedPreferences.getString("business_name", null)
    }

    fun saveOrganizerInfo(
        userId: String,
        organizerId: Int,
        userName: String,
        userEmail: String,
        businessName: String
    ) {
        sharedPreferences.edit().apply {
            putString("user_id", userId)
            putInt("organizer_id", organizerId)
            putString("user_name", userName)
            putString("user_email", userEmail)
            putString("business_name", businessName)
            apply()
        }
    }

    fun getOrganizerId(): Int {
        return sharedPreferences.getInt("organizer_id", -1)
    }

    // Add this ONLY ONCE - check if it already exists
    fun saveUserJson(userJson: String) {
        sharedPreferences.edit().putString("user_json", userJson).apply()
    }

    fun getUserJson(): String? {
        return sharedPreferences.getString("user_json", null)
    }

    fun isLoggedIn(): Boolean {
        return getToken() != null
    }

    fun clearAll() {
        sharedPreferences.edit().clear().apply()
    }

    // Add these methods to TokenManager.kt

    fun clearToken() {
        sharedPreferences.edit().remove("auth_token").apply()
    }

    fun clearUserData() {
        sharedPreferences.edit().apply {
            remove("user_id")
            remove("user_name")
            remove("user_email")
            remove("user_json")
            apply()
        }
    }

    fun clearSavedCredentials() {
        sharedPreferences.edit().apply {
            remove("saved_email")
            remove("saved_password")
            apply()
        }
    }

    fun saveCredentials(email: String, password: String) {
        sharedPreferences.edit().apply {
            putString("saved_email", email)
            putString("saved_password", password)
            apply()
        }
    }

    fun getSavedCredentials(): Pair<String?, String?> {
        val email = sharedPreferences.getString("saved_email", null)
        val password = sharedPreferences.getString("saved_password", null)
        return Pair(email, password)
    }
}