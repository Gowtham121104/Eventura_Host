package com.eventura.app.data.models.organizer

data class ServiceResponse(
    val success: Boolean,
    val message: String,
    val data: OrganizerService? = null
)