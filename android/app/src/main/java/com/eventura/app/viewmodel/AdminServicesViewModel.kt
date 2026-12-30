package com.eventura.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventura.app.data.models.admin.AdminService
import com.eventura.app.network.AdminApiService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Loads the FULL service catalog for the admin's Vendors tab.
 *
 * The list is intentionally unscoped: `get_services.php` returns every service
 * in the system, which is what the admin needs to see.
 */
@HiltViewModel
class AdminServicesViewModel @Inject constructor(
    private val adminApi: AdminApiService
) : ViewModel() {

    private val _services = MutableStateFlow<List<AdminService>>(emptyList())
    val services: StateFlow<List<AdminService>> = _services.asStateFlow()

    private val _loading = MutableStateFlow(true)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    /**
     * Deliberately not called from `init`: the screen triggers the first load
     * from a `LaunchedEffect`, so switching away from and back to the tab
     * always re-reads the catalog instead of showing a stale snapshot.
     */
    fun load() {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null

            try {
                val response = adminApi.getServices()
                val body = response.body()

                if (response.isSuccessful && body != null && body.success) {
                    _services.value = body.data
                } else {
                    _error.value = body?.message
                        ?: if (!response.isSuccessful) "Server error: ${response.code()}"
                        else "Failed to load services"
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to load services"
            } finally {
                _loading.value = false
            }
        }
    }
}
