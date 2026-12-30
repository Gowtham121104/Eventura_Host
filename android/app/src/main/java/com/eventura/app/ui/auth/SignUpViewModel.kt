package com.eventura.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventura.app.data.repository.AuthRepository
import com.eventura.app.utils.TokenManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SignUpViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _signUpState = MutableStateFlow<SignUpUiState>(SignUpUiState.Idle)
    val uiState: StateFlow<SignUpUiState> = _signUpState.asStateFlow()

    fun signUp(
        name: String,
        email: String,
        phone: String,
        password: String,
        role: String
    ) {
        viewModelScope.launch {
            _signUpState.value = SignUpUiState.Loading

            authRepository.register(name, email, phone, password, role).fold(
                onSuccess = { _ ->
                    // Do NOT save token or user info.
                    // Registration success only means we can redirect to login.
                    _signUpState.value = SignUpUiState.Success
                },
                onFailure = { error ->
                    _signUpState.value = SignUpUiState.Error(error.message ?: "Registration failed")
                }
            )
        }
    }
}

sealed class SignUpUiState {
    object Idle : SignUpUiState()
    object Loading : SignUpUiState()
    object Success : SignUpUiState()
    data class Error(val message: String) : SignUpUiState()
}