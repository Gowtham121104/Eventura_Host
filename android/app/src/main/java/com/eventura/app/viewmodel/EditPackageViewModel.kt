package com.eventura.app.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventura.app.data.models.organizer.OrganizerPackage
import com.eventura.app.repository.OrganizerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject

@HiltViewModel
class EditPackageViewModel @Inject constructor(
    private val repository: OrganizerRepository
) : ViewModel() {

    // ✅ ONE-TIME navigation event (FIXED location)
    private val _navigateBackEvent = MutableSharedFlow<Unit>()
    val navigateBackEvent = _navigateBackEvent.asSharedFlow()

    var packageData by mutableStateOf<OrganizerPackage?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isSaving by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun loadPackage(packageId: Int) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            val result = repository.getPackageById(packageId)

            if (result.isSuccess) {
                packageData = result.getOrNull()
            } else {
                errorMessage = result.exceptionOrNull()?.message
            }

            isLoading = false
        }
    }

    fun updateField(
        name: String? = null,
        description: String? = null,
        price: Double? = null
    ) {
        packageData = packageData?.copy(
            name = name ?: packageData!!.name,
            description = description ?: packageData!!.description,
            price = price ?: packageData!!.price
        )
    }

    fun savePackage() {
        viewModelScope.launch {
            isSaving = true
            errorMessage = null

            val result = repository.updatePackage(packageData!!)

            if (result.isSuccess) {
                _navigateBackEvent.emit(Unit) // ✅ navigation event
            } else {
                errorMessage = result.exceptionOrNull()?.message
            }

            isSaving = false
        }
    }
}
