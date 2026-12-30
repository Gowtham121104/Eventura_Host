package com.eventura.app.network

import android.os.Build
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    // The app runs on two different targets and each needs a different host:
    //   - Android emulator  -> 10.0.2.2 (a fixed alias the emulator maps to the host PC)
    //   - Physical phone    -> the PC's real LAN IP (10.0.2.2 does NOT exist off-emulator,
    //                          so the request just times out after 30s)
    // We detect which one we're on instead of making you edit this file every time.
    private const val EMULATOR_IP = "10.0.2.2"

    // ➔ CHANGE THIS if your PC gets a new address from DHCP (run `ipconfig` to check).
    private const val LAN_IP = "10.233.138.58"

    private val IP_ADDRESS: String = if (isEmulator()) EMULATOR_IP else LAN_IP

    // ➔ CHANGE THE PORT HERE IF XAMPP PORT HAS A CONFLICT (e.g. use "8080" instead of "80")
    private const val PORT = "80"

    val BASE_URL: String = "http://" + IP_ADDRESS + ":" + PORT + "/eventura_api/"

    // Detected host only (no scheme/port) — reused by the RAG clients so every
    // service in the app targets the same machine.
    val HOST: String = IP_ADDRESS

    // Port the RAG microservice listens on.
    const val RAG_PORT = "8000"

    val RAG_BASE_URL: String = "http://" + IP_ADDRESS + ":" + RAG_PORT + "/"

    // Standard emulator detection — matches the AVD images Android Studio ships.
    private fun isEmulator(): Boolean {
        return Build.FINGERPRINT.startsWith("generic")
                || Build.FINGERPRINT.startsWith("unknown")
                || Build.MODEL.contains("google_sdk")
                || Build.MODEL.contains("Emulator")
                || Build.MODEL.contains("Android SDK built for x86")
                || Build.MANUFACTURER.contains("Genymotion")
                || Build.PRODUCT.startsWith("sdk")
                || Build.PRODUCT.startsWith("google_sdk")
                || Build.PRODUCT.startsWith("sdk_x86")
                || Build.PRODUCT.startsWith("vbox86p")
                || Build.HARDWARE.contains("goldfish")
                || Build.HARDWARE.contains("ranchu")
                || (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic"))
                || Build.PRODUCT.contains("sdk_gphone")
                || Build.PRODUCT.contains("emulator")
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val apiService: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }
}