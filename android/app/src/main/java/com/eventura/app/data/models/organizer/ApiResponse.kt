package com.eventura.app.data.models.organizer

data class ApiResponse<T>(
    val success: Boolean,
    val message: String?,
    val data: T?
)