package com.eventura.app.ui.dashboard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.eventura.app.ui.organizer.OrganizerNavigationHost
import androidx.navigation.compose.rememberNavController
import com.eventura.app.ui.theme.EventuraTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class OrganizerDashboardActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 🔹 Get data from Intent — supports both key formats
        val userName = intent.getStringExtra("USER_NAME")
            ?: intent.getStringExtra("userName") ?: "Organizer"
        val userEmail = intent.getStringExtra("USER_EMAIL")
            ?: intent.getStringExtra("userEmail") ?: ""

        setContent {
            EventuraTheme {
                Surface(
                    color = MaterialTheme.colorScheme.background
                ) {

                    // ✅ CREATE ONE NAV CONTROLLER
                    val navController = rememberNavController()

                    // ✅ PASS IT PROPERLY
                    OrganizerNavigationHost(
                        navController = navController,
                        userName = userName,
                        userEmail = userEmail,
                        onLogout = {
                            finish() // or navigate to login
                        }
                    )
                }
            }
        }
    }
}
