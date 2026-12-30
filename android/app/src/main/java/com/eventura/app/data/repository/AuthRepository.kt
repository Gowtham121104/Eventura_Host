package com.eventura.app.data.repository

import com.eventura.app.network.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val authService: AuthService
) {

    // -------------------------------
    // LOGIN
    // -------------------------------
    suspend fun login(
        email: String,
        password: String
    ): Result<LoginData> {
        return withContext(Dispatchers.IO) {
            try {
                val response = authService.login(
                    ClientLoginRequest(
                        email = email,
                        password = password
                    )
                )

                val body = response.body()
                // FIX: Trust data existence over success flag
                // Some APIs might return success=false but still provide the token/user data
                if (response.isSuccessful && body != null) {
                    if (body.data != null) {
                        Result.success(body.data)
                    } else if (body.token != null && body.user != null) {
                        // Handle flat JSON structure
                        Result.success(LoginData(body.token, body.user))
                    } else if (body.success == true) { // Explicit check for true since it's nullable
                        Result.failure(Exception("No login data received"))
                    } else {
                        Result.failure(Exception(body.message))
                    }
                } else {
                    Result.failure(
                        Exception(body?.message ?: "Login failed")
                    )
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    // -------------------------------
    // REGISTER (PERMANENT FIX)
    // -------------------------------
    suspend fun register(
        name: String,
        email: String,
        phone: String,
        password: String,
        role: String = "client" // 👈 DEFAULT ROLE (client / organizer)
    ): Result<RegisterData> {
        return withContext(Dispatchers.IO) {
            try {
                val response = authService.register(
                    ClientRegisterRequest(
                        name = name,
                        email = email,
                        phone = phone,
                        password = password,
                        role = role // ✅ REQUIRED PARAM PASSED
                    )
                )

                val body = response.body()
                // FIX: Trust data existence over success flag
                if (response.isSuccessful && body != null) {
                    if (body.data != null) {
                        Result.success(body.data)
                    } else if (body.token != null && body.user != null) {
                        // Handle flat JSON structure
                        Result.success(RegisterData(body.token, body.user))
                    } else if (body.success == true) { // Explicit check for true since it's nullable
                        Result.failure(Exception("No registration data received"))
                    } else {
                        Result.failure(Exception(body.message))
                    }
                } else {
                    Result.failure(
                        Exception(body?.message ?: "Registration failed")
                    )
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}
