package com.eventura.app.ui.auth

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import android.widget.Toast
import com.eventura.app.ui.auth.LoginActivity  // ✅ Add this import
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SignUpActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            SignUpScreen(
                onSignUpSuccess = {
                    // Show success message
                    Toast.makeText(
                        this,
                        "Account created successfully! Please login.",
                        Toast.LENGTH_LONG
                    ).show()

                    // Navigate back to login
                    val intent = Intent(this, LoginActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                        putExtra("signup_success", true)
                    }
                    startActivity(intent)
                    finish()
                },
                onNavigateToLogin = {
                    // Just go back to login
                    finish()
                }
            )
        }
    }
}