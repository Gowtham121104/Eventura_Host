package com.eventura.app.ui.auth

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.eventura.app.data.models.client.ClientUser
import com.eventura.app.ui.admin.AdminDashboardActivity
import com.eventura.app.ui.dashboard.ClientDashboardActivity
import com.eventura.app.ui.dashboard.OrganizerDashboardActivity
import com.eventura.app.utils.TokenManager
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class LoginActivity : ComponentActivity() {

    @Inject
    lateinit var tokenManager: TokenManager

    @Inject
    lateinit var gson: Gson

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            EnhancedLoginScreen(
                onLoginSuccess = { _, _ ->

                    // 🔹 Fetch stored user info
                    val userName = tokenManager.getUserName() ?: ""
                    val userEmail = tokenManager.getUserEmail() ?: ""
                    val userJson = tokenManager.getUserJson()

                    // 🔹 Parse user_type safely
                    val userType = try {
                        if (!userJson.isNullOrBlank()) {
                            val type = object : TypeToken<ClientUser>() {}.type
                            val user: ClientUser = gson.fromJson(userJson, type)
                            user.user_type
                        } else {
                            null
                        }
                    } catch (e: Exception) {
                        null
                    }

                    // 🔹 Decide dashboard destination
                    val targetActivity = when (userType?.lowercase()?.trim()) {
                        "admin" -> AdminDashboardActivity::class.java
                        "organizer" -> OrganizerDashboardActivity::class.java
                        "client" -> ClientDashboardActivity::class.java
                        else -> ClientDashboardActivity::class.java
                    }

                    // 🔹 Navigate to dashboard
                    val intent = Intent(this, targetActivity).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        putExtra("USER_NAME", userName)
                        putExtra("USER_EMAIL", userEmail)
                    }

                    startActivity(intent)
                    finish()
                },

                onNavigateToRegister = {
                    val intent = Intent(this, SignUpActivity::class.java)
                    startActivity(intent)
                }
            )
        }
    }
}
