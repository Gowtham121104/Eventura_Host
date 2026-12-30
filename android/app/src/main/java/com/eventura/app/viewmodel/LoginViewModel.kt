package com.eventura.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventura.app.data.repository.AuthRepository
import com.eventura.app.ui.admin.User  // ✅ ADD THIS IMPORT
import com.eventura.app.utils.TokenManager
import com.eventura.app.utils.UserSessionManager  // ✅ ADD THIS IMPORT
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val tokenManager: TokenManager,
    private val userSessionManager: UserSessionManager,  // ✅ ADD THIS
    private val gson: com.google.gson.Gson
) : ViewModel() {

    // Use LoginUiState instead of LoginUiState for consistency with UI
    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _rememberedCredentials = MutableStateFlow<Pair<String?, String?>>(Pair(null, null))
    val rememberedCredentials: StateFlow<Pair<String?, String?>> = _rememberedCredentials.asStateFlow()

    init {
        // Load saved credentials on init
        _rememberedCredentials.value = tokenManager.getSavedCredentials()
    }

    fun login(email: String, password: String, rememberMe: Boolean = false) {
        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading

            authRepository.login(email, password).fold(
                onSuccess = { loginData ->
                    // ✅ ADD THIS LOG
                    android.util.Log.d("LoginVM", "Login user data: ${gson.toJson(loginData.user)}")

                    // Save auth data in TokenManager
                    tokenManager.saveToken(loginData.token)
                    // Save auth data in TokenManager
                    tokenManager.saveToken(loginData.token)
                    tokenManager.saveUserInfo(
                        userId = loginData.user.id.toString(),
                        userName = loginData.user.name,
                        userEmail = loginData.user.email
                    )

                    // ✅ ADD THIS - Save user in UserSessionManager
                    // ✅ ADD THIS - Save user in UserSessionManager
                    userSessionManager.saveUser(
                        User(
                            id = loginData.user.id.toString(),
                            name = loginData.user.name,
                            email = loginData.user.email,
                            type = loginData.user.user_type,  // ✅ FIXED
                            phone = loginData.user.phone ?: "",
                            joinDate = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                                .format(java.util.Date()),
                            status = "active"
                        )
                    )

                    // Save user JSON for role detection
                    val userJson = gson.toJson(loginData.user)
                    tokenManager.saveUserJson(userJson)

                    // Save credentials if remember me is checked
                    if (rememberMe) {
                        tokenManager.saveCredentials(email, password)
                    } else {
                        tokenManager.clearSavedCredentials()
                    }

                    _uiState.value = LoginUiState.Success
                },
                onFailure = { error ->
                    _uiState.value = LoginUiState.Error(error.message ?: "Login failed")
                }
            )
        }
    }

    fun resetState() {
        _uiState.value = LoginUiState.Idle
    }

    fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()
}

/**
 * Login UI states - renamed to LoginUiState for consistency
 */
sealed class LoginUiState {
    object Idle : LoginUiState()
    object Loading : LoginUiState()
    object Success : LoginUiState()
    data class Error(val message: String) : LoginUiState()
}