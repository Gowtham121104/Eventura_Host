package com.eventura.app.data.models.ai

import com.google.gson.annotations.SerializedName
import java.util.Date

// =============================================
// AI REQUEST/RESPONSE MODELS
// =============================================

data class AIRecommendationRequest(
    @SerializedName("user_id")
    val userId: Int,

    @SerializedName("conversation_id")
    val conversationId: String? = null,

    @SerializedName("event_type")
    val eventType: String,

    @SerializedName("budget")
    val budget: Double,

    @SerializedName("guest_count")
    val guestCount: Int,

    @SerializedName("services")
    val services: List<String>,

    @SerializedName("date")
    val date: String
)

data class AIRecommendationResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("conversation_id")
    val conversationId: String,

    @SerializedName("recommendations")
    val recommendations: RecommendationData,

    @SerializedName("message")
    val message: String
)

data class RecommendationData(
    @SerializedName("packages")
    val packages: List<PackageRecommendation>,

    @SerializedName("services")
    val services: List<ServiceRecommendation>
)

data class PackageRecommendation(
    @SerializedName("packageDetails")  // ← Add this annotation
    val packageDetails: PackageDetails,
    val score: Double,
    @SerializedName("matchReasons")
    val matchReasons: List<String>,
    @SerializedName("aiExplanation")
    val aiExplanation: String
)

data class ServiceRecommendation(
    @SerializedName("service")
    val serviceDetails: ServiceDetails,

    @SerializedName("score")
    val score: Float,

    @SerializedName("match_reasons")
    val matchReasons: List<String>
)

// =============================================
// PACKAGE & SERVICE DETAILS
// =============================================

data class PackageDetails(
    @SerializedName("id")
    val id: Int,

    @SerializedName("name")
    val name: String,

    @SerializedName("description")
    val description: String,

    @SerializedName("price")
    val price: Double,

    @SerializedName("eventType")  // ← Changed from "event_type"
    val eventType: String,

    @SerializedName("rating")  // ← Moved up, remove nullable
    val rating: Double,

    @SerializedName("imageUrl")  // ← Changed from "image_url"
    val imageUrl: String?
)
data class ServiceDetails(
    @SerializedName("id")
    val id: Int,

    @SerializedName("name")
    val name: String,

    @SerializedName("category")
    val category: String,

    @SerializedName("description")
    val description: String,

    @SerializedName("price")
    val price: Double?,

    @SerializedName("rating")
    val rating: Float?,

    @SerializedName("image_url")
    val imageUrl: String?
)

// =============================================
// CONVERSATION MODELS
// =============================================

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val sender: MessageSender,
    val messageType: MessageType,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val metadata: Map<String, Any>? = null
)

enum class MessageSender {
    USER, AI
}

enum class MessageType {
    TEXT,
    QUICK_REPLY,
    PACKAGE_CARD,
    SERVICE_CARD,
    LOADING
}

// =============================================
// CONVERSATION STEP MODELS
// =============================================

data class ConversationStep(
    val stepNumber: Int,
    val question: String,
    val inputType: InputType,
    val options: List<String>? = null,
    val validation: ((String) -> Boolean)? = null,
    val errorMessage: String = ""
)

enum class InputType {
    SINGLE_CHOICE,      // Radio buttons
    MULTIPLE_CHOICE,    // Checkboxes
    TEXT_INPUT,         // Text field
    NUMBER_INPUT,       // Number field
    DATE_PICKER,        // Date picker
    SLIDER              // Range slider for budget
}

// =============================================
// USER REQUIREMENTS MODEL
// =============================================

data class UserRequirements(
    var eventType: String = "",
    var guestCount: Int = 0,
    var budget: Double = 0.0,
    var preferredServices: MutableList<String> = mutableListOf(),
    var eventDate: String = "",
    var additionalNotes: String = ""
) {
    fun isComplete(): Boolean {
        return eventType.isNotEmpty() &&
                guestCount > 0 &&
                budget > 0 &&
                preferredServices.isNotEmpty() &&
                eventDate.isNotEmpty()
    }

    fun completionPercentage(): Int {
        var completed = 0
        var total = 5

        if (eventType.isNotEmpty()) completed++
        if (guestCount > 0) completed++
        if (budget > 0) completed++
        if (preferredServices.isNotEmpty()) completed++
        if (eventDate.isNotEmpty()) completed++

        return (completed * 100) / total
    }
}

// =============================================
// CONVERSATION STATE
// =============================================

data class ConversationState(
    val conversationId: String = java.util.UUID.randomUUID().toString(),
    val currentStep: Int = 0,
    val totalSteps: Int = 5,
    val messages: MutableList<ChatMessage> = mutableListOf(),
    val requirements: UserRequirements = UserRequirements(),
    val isComplete: Boolean = false,
    val recommendations: RecommendationData? = null
)

// =============================================
// QUICK REPLY OPTIONS
// =============================================

data class QuickReply(
    val text: String,
    val value: String,
    val icon: String? = null
)

// =============================================
// FEEDBACK MODEL
// =============================================

data class RecommendationFeedback(
    @SerializedName("user_id")
    val userId: Int,

    @SerializedName("conversation_id")
    val conversationId: String,

    @SerializedName("recommendation_id")
    val recommendationId: Int,

    @SerializedName("feedback_type")
    val feedbackType: FeedbackType,

    @SerializedName("rating")
    val rating: Int? = null,

    @SerializedName("feedback_text")
    val feedbackText: String? = null
)

enum class FeedbackType {
    @SerializedName("rating")
    RATING,

    @SerializedName("booking")
    BOOKING,

    @SerializedName("dismissal")
    DISMISSAL,

    @SerializedName("modification")
    MODIFICATION
}