package com.eventura.app.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

// Client-specific models
data class ClientUser(
    val id: Int,
    val name: String,
    val email: String,
    val phone: String?,
    val user_type: String
)

data class ClientLoginRequest(
    val email: String,
    val password: String
)

data class ClientRegisterRequest(
    val name: String,
    val email: String,
    val phone: String,
    val password: String,
    val role: String
)

data class LoginResponse(
    val success: Boolean?,
    val message: String,
    val data: LoginData?,
    // Add flat fields for direct access
    val token: String?,
    val user: ClientUser?
)

data class LoginData(
    val token: String,
    val user: ClientUser
)

data class RegisterResponse(
    val success: Boolean?,
    val message: String,
    val data: RegisterData?,
    // Add flat fields for direct access
    val token: String?,
    val user: ClientUser?
)

data class RegisterData(
    val token: String,
    val user: ClientUser
)

/**
 * Authentication API service for CLIENT login/register
 */
interface AuthService {

    @POST("auth/login.php")
    suspend fun login(@Body request: ClientLoginRequest): Response<LoginResponse>

    @POST("auth/register.php")
    suspend fun register(@Body request: ClientRegisterRequest): Response<RegisterResponse>
}