package com.eventura.app.network

import com.eventura.app.utils.TokenManager
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(
    private val tokenManager: TokenManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        android.util.Log.d("AuthInterceptor", "==================== INTERCEPTOR CALLED ====================")

        val request = chain.request()
        val path = request.url.encodedPath

        android.util.Log.d("AuthInterceptor", "🌐 URL: ${request.url}")
        android.util.Log.d("AuthInterceptor", "📍 Path: $path")

        // Skip token for auth endpoints
        if (path.contains("/auth/login") || path.contains("/auth/register")) {
            android.util.Log.d("AuthInterceptor", "⏭️ Skipping auth for login/register")
            return chain.proceed(request)
        }

        val token = tokenManager.getToken()
        android.util.Log.d("AuthInterceptor", "🔑 Token from TokenManager: ${if (token != null) "EXISTS (${token.length} chars)" else "NULL"}")

        val newRequest = if (token != null) {
            android.util.Log.d("AuthInterceptor", "✅ Adding Authorization header")
            request.newBuilder()
                .header("Authorization", "Bearer $token")  // ✅ FIXED: Changed from .addHeader() to .header()
                .build()
        } else {
            android.util.Log.e("AuthInterceptor", "❌ NO TOKEN AVAILABLE!")
            request
        }

        android.util.Log.d("AuthInterceptor", "📤 Proceeding with request...")
        return chain.proceed(newRequest)
    }
}