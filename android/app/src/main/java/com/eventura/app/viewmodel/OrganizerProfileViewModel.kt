package com.eventura.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventura.app.network.OrganizerProfileData
import com.eventura.app.network.UpdateOrganizerProfileRequest
import com.eventura.app.repository.OrganizerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import android.util.Log
import javax.inject.Inject

@HiltViewModel
class OrganizerProfileViewModel @Inject constructor(
    private val repository: OrganizerRepository
) : ViewModel() {

    companion object {
        private const val TAG = "OrganizerProfileVM"
    }

    // State Flows
    private val _organizerProfile = MutableStateFlow<OrganizerProfileData?>(null)
    val organizerProfile: StateFlow<OrganizerProfileData?> = _organizerProfile.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    // Password change states
    private val _isChangingPassword = MutableStateFlow(false)
    val isChangingPassword: StateFlow<Boolean> = _isChangingPassword.asStateFlow()

    private val _passwordChangeSuccess = MutableStateFlow(false)
    val passwordChangeSuccess: StateFlow<Boolean> = _passwordChangeSuccess.asStateFlow()

    /**
     * Load organizer profile from the backend API
     */
    fun loadOrganizerProfile() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _successMessage.value = null

            try {
                Log.d(TAG, "Loading organizer profile...")

                val result = repository.getOrganizerProfile()

                result.fold(
                    onSuccess = { profileData ->
                        Log.d(TAG, "Profile loaded successfully: ${profileData.businessName}")
                        _organizerProfile.value = profileData
                        _successMessage.value = "Profile loaded successfully"
                    },
                    onFailure = { error ->
                        val message = error.message ?: "Failed to load profile"
                        Log.e(TAG, "Failed to load profile: $message", error)
                        _errorMessage.value = message
                    }
                )
            } catch (e: Exception) {
                val message = "Unexpected error: ${e.message}"
                Log.e(TAG, message, e)
                _errorMessage.value = message
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Update organizer profile in the backend
     */
    fun updateOrganizerProfile(
        businessName: String,
        phone: String,
        email: String,
        description: String? = null,
        address: String? = null,
        city: String? = null,
        state: String? = null,
        country: String? = null,
        zipCode: String? = null,
        website: String? = null,
        establishedYear: Int? = null,
        teamSize: Int? = null
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _successMessage.value = null

            try {
                Log.d(TAG, "Updating organizer profile...")

                val request = UpdateOrganizerProfileRequest(
                    businessName = businessName,
                    email = email,
                    phone = phone,
                    description = description,
                    address = address,
                    city = city,
                    state = state,
                    country = country,
                    zipCode = zipCode,
                    website = website,
                    establishedYear = establishedYear,
                    teamSize = teamSize
                )

                Log.d(TAG, "Update request: $request")

                val result = repository.updateOrganizerProfile(request)

                result.fold(
                    onSuccess = { updatedProfile ->
                        Log.d(TAG, "Profile updated successfully: ${updatedProfile.businessName}")
                        _organizerProfile.value = updatedProfile
                        _successMessage.value = "Profile updated successfully"
                    },
                    onFailure = { error ->
                        val message = error.message ?: "Failed to update profile"
                        Log.e(TAG, "Failed to update profile: $message", error)
                        _errorMessage.value = message
                    }
                )
            } catch (e: Exception) {
                val message = "Unexpected error: ${e.message}"
                Log.e(TAG, message, e)
                _errorMessage.value = message
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Change user password
     */
    fun changePassword(
        currentPassword: String,
        newPassword: String
    ) {
        viewModelScope.launch {
            _isChangingPassword.value = true
            _errorMessage.value = null
            _successMessage.value = null
            _passwordChangeSuccess.value = false

            try {
                Log.d(TAG, "Changing password...")

                val result = repository.changePassword(currentPassword, newPassword)

                result.fold(
                    onSuccess = {
                        Log.d(TAG, "Password changed successfully")
                        _successMessage.value = "Password changed successfully"
                        _passwordChangeSuccess.value = true
                    },
                    onFailure = { error ->
                        val message = error.message ?: "Failed to change password"
                        Log.e(TAG, "Failed to change password: $message", error)
                        _errorMessage.value = message
                        _passwordChangeSuccess.value = false
                    }
                )
            } catch (e: Exception) {
                val message = "Unexpected error: ${e.message}"
                Log.e(TAG, message, e)
                _errorMessage.value = message
                _passwordChangeSuccess.value = false
            } finally {
                _isChangingPassword.value = false
            }
        }
    }

    /**
     * Clear success and error messages
     */
    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
        _passwordChangeSuccess.value = false
    }
}