package com.eventura.app.viewmodel

import androidx.lifecycle.ViewModel
import com.eventura.app.utils.TokenManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val tokenManager: TokenManager
) : ViewModel() {

    // Single source of truth for auth state
    private val _authState = MutableStateFlow<AuthState>(
        if (tokenManager.isLoggedIn())
            AuthState.Authenticated
        else
            AuthState.Unauthenticated
    )

    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    /**
     * Call this after login or app launch
     */
    fun refreshAuthState() {
        _authState.value =
            if (tokenManager.isLoggedIn())
                AuthState.Authenticated
            else
                AuthState.Unauthenticated
    }

    /**
     * Logout user
     */
    fun logout() {
        tokenManager.clearAll()
        _authState.value = AuthState.Unauthenticated
    }
}

/**
 * Auth states used for navigation
 */
sealed class AuthState {
    object Authenticated : AuthState()
    object Unauthenticated : AuthState()
}
