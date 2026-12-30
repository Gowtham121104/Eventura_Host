package com.eventura.app.ui.admin

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.eventura.app.ui.MainActivity
import com.eventura.app.ui.theme.EventuraTheme
import com.eventura.app.utils.TokenManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class AdminDashboardActivity : ComponentActivity() {

    @Inject
    lateinit var tokenManager: TokenManager   // ✅ Hilt-injected

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            EventuraTheme {
                ProfessionalAdminDashboard(
                    onLogout = {
                        handleLogout()
                    },
                    onNavigateToUsers = { /* TODO */ },
                    onNavigateToVendors = { /* TODO */ },
                    onNavigateToEvents = { /* TODO */ },
                    onNavigateToRevenue = { /* TODO */ },
                    onNavigateToSettings = { /* TODO */ }
                )
            }
        }
    }

    private fun handleLogout() {
        // Clear all session-related data
        tokenManager.clearToken()
        tokenManager.clearUserData()
        tokenManager.clearSavedCredentials()

        // Back to the app's main flow: with the token gone it lands on the
        // Compose login screen. (ui.auth.LoginActivity is not declared in the
        // manifest, so sending users there throws ActivityNotFoundException.)
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
}
