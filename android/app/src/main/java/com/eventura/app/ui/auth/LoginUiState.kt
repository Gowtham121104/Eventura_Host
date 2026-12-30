package com.eventura.app.ui.auth.login

sealed class LoginUiState {
    object Idle : LoginUiState()
    object Loading : LoginUiState()
    data class Success(
        val userName: String,
        val userEmail: String,
        val userRole: String,
        val token: String
    ) : LoginUiState()
    data class Error(val message: String) : LoginUiState()
}