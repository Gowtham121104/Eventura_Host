package com.eventura.app.data.models.client

data class ClientUser(
    val id: Int,
    val name: String,
    val email: String,
    val phone: String?,
    val user_type: String
)