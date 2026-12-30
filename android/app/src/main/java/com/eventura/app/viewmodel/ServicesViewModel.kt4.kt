package com.eventura.app.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventura.app.data.models.organizer.OrganizerService
import com.eventura.app.repository.OrganizerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ServicesViewModel @Inject constructor(
    private val repository: OrganizerRepository
) : ViewModel() {

    var services by mutableStateOf<List<OrganizerService>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    fun loadServices() {
        viewModelScope.launch {
            isLoading = true
            val result = repository.getServices()
            if (result.isSuccess) {
                services = result.getOrNull() ?: emptyList()
            }
            isLoading = false
        }
    }
}
