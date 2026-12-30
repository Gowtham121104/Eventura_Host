package com.eventura.app.config

import android.content.Context
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName

/**
 * Main application configuration
 * Reads credentials from credentials.json and provides centralized access
 */
object AppConfig {
    
    private var credentials: Credentials? = null
    
    /**
     * Initialize configuration by reading credentials.json
     */
    fun initialize(context: Context) {
        try {
            val json = context.assets.open("config/credentials.json")
                .bufferedReader()
                .use { it.readText() }
            credentials = Gson().fromJson(json, Credentials::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            // Use default values if file not found
            credentials = Credentials()
        }
    }
    
    /**
     * Get API base URL based on environment
     */
    fun getApiBaseUrl(isDevelopment: Boolean = true): String {
        return if (isDevelopment) {
            credentials?.api?.developmentUrl ?: "http://localhost:8080/api/v1"
        } else {
            credentials?.api?.productionUrl ?: "https://api.eventura.com/v1"
        }
    }
    
    /**
     * Get API timeout
     */
    fun getApiTimeout(): Long {
        return credentials?.api?.timeout ?: 30000L
    }
    
    /**
     * Get support email
     */
    fun getSupportEmail(): String {
        return credentials?.support?.supportEmail ?: "support@eventura.com"
    }
    
    /**
     * Get support phone
     */
    fun getSupportPhone(): String {
        return credentials?.support?.supportPhone ?: ""
    }
    
    /**
     * Check if feature is enabled
     */
    fun isFeatureEnabled(feature: String): Boolean {
        return when (feature) {
            "analytics" -> credentials?.features?.enableAnalytics ?: false
            "pushNotifications" -> credentials?.features?.enablePushNotifications ?: false
            "chatSupport" -> credentials?.features?.enableChatSupport ?: false
            "paymentGateway" -> credentials?.features?.enablePaymentGateway ?: false
            "socialSharing" -> credentials?.features?.enableSocialSharing ?: false
            else -> false
        }
    }
    
    /**
     * Get full credentials object
     */
    fun getCredentials(): Credentials? = credentials
}

/**
 * Credentials data classes matching credentials.json structure
 */
data class Credentials(
    val api: ApiConfig = ApiConfig(),
    val authentication: AuthConfig = AuthConfig(),
    val firebase: FirebaseConfig = FirebaseConfig(),
    val payment: PaymentConfig = PaymentConfig(),
    val analytics: AnalyticsConfig = AnalyticsConfig(),
    val storage: StorageConfig = StorageConfig(),
    val communication: CommunicationConfig = CommunicationConfig(),
    val maps: MapsConfig = MapsConfig(),
    val support: SupportConfig = SupportConfig(),
    val social: SocialConfig = SocialConfig(),
    val features: FeaturesConfig = FeaturesConfig(),
    val debug: DebugConfig = DebugConfig()
)

data class ApiConfig(
    val baseUrl: String = "https://api.eventura.com/v1",
    val developmentUrl: String = "http://localhost:8080/api/v1",
    val stagingUrl: String = "https://staging-api.eventura.com/v1",
    val productionUrl: String = "https://api.eventura.com/v1",
    val timeout: Long = 30000,
    val maxRetries: Int = 3
)

data class AuthConfig(
    val authToken: String = "",
    val refreshToken: String = "",
    val tokenExpiryMinutes: Int = 60
)

data class FirebaseConfig(
    val projectId: String = "",
    val apiKey: String = "",
    val messagingSenderId: String = "",
    val appId: String = "",
    val storageBucket: String = ""
)

data class PaymentConfig(
    val paymentGatewayKey: String = "",
    val paymentGatewaySecret: String = "",
    val merchantId: String = "",
    val webhookSecret: String = ""
)

data class AnalyticsConfig(
    val googleAnalyticsId: String = "",
    val mixpanelToken: String = "",
    val amplitudeApiKey: String = ""
)

data class StorageConfig(
    val awsAccessKey: String = "",
    val awsSecretKey: String = "",
    val s3BucketName: String = "",
    val cloudinaryCloudName: String = "",
    val cloudinaryApiKey: String = "",
    val cloudinaryApiSecret: String = ""
)

data class CommunicationConfig(
    val twilioAccountSid: String = "",
    val twilioAuthToken: String = "",
    val twilioPhoneNumber: String = "",
    val sendgridApiKey: String = "",
    val firebaseCloudMessagingKey: String = ""
)

data class MapsConfig(
    val googleMapsApiKey: String = "",
    val mapboxAccessToken: String = ""
)

data class SupportConfig(
    val supportEmail: String = "support@eventura.com",
    val supportPhone: String = "+1-800-EVENTURA",
    val helpDeskUrl: String = "https://help.eventura.com",
    val feedbackUrl: String = "https://eventura.com/feedback"
)

data class SocialConfig(
    val facebookAppId: String = "",
    val twitterApiKey: String = "",
    val instagramClientId: String = "",
    val linkedinClientId: String = ""
)

data class FeaturesConfig(
    val enableAnalytics: Boolean = true,
    val enablePushNotifications: Boolean = true,
    val enableChatSupport: Boolean = true,
    val enablePaymentGateway: Boolean = true,
    val enableSocialSharing: Boolean = true,
    val maintenanceMode: Boolean = false
)

data class DebugConfig(
    val enableLogging: Boolean = true,
    val logLevel: String = "DEBUG",
    val enableNetworkLogging: Boolean = true,
    val showDebugInfo: Boolean = true
)
