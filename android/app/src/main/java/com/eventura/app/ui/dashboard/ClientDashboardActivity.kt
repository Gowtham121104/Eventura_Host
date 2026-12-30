package com.eventura.app.ui.dashboard

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.eventura.app.navigation.ClientNavigationHost
import com.eventura.app.ui.auth.LoginActivity
import com.eventura.app.ui.theme.EventuraTheme
import com.eventura.app.utils.TokenManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Main Activity for Client Dashboard
 * Shows the enhanced client dashboard with navigation support
 */
@AndroidEntryPoint
class ClientDashboardActivity : ComponentActivity() {

    @Inject
    lateinit var tokenManager: TokenManager   // ✅ injected by Hilt

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Get user info from intent
        val userName = intent.getStringExtra("USER_NAME") ?: "Guest"

        setContent {
            EventuraTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ClientNavigationHost(
                        userName = userName,
                        onLogout = { handleLogout() }
                    )
                }
            }
        }
    }

    private fun handleLogout() {
        // Clear token
        tokenManager.clearToken()

        // Navigate to login
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
