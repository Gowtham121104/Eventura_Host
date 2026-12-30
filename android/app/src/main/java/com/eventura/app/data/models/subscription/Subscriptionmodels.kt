package com.eventura.app.data.models.subscription

import com.google.gson.annotations.SerializedName

// Subscription Plan Model
data class SubscriptionPlan(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String,
    @SerializedName("durationDays") val durationDays: Int,
    @SerializedName("originalPrice") val originalPrice: Double,
    @SerializedName("discount") val discount: Double,
    @SerializedName("finalPrice") val finalPrice: Double,
    @SerializedName("displayPrice") val displayPrice: String,
    @SerializedName("savings") val savings: Double,
    @SerializedName("features") val features: List<PlanFeature>,
    @SerializedName("isPopular") val isPopular: Boolean,
    @SerializedName("isBestValue") val isBestValue: Boolean,
    @SerializedName("badge") val badge: String?
)

// Plan Feature Model
data class PlanFeature(
    @SerializedName("name") val name: String,
    @SerializedName("value") val value: String?,
    @SerializedName("included") val included: Boolean
)

// User Subscription Model
data class UserSubscription(
    @SerializedName("id") val id: Int,
    @SerializedName("planId") val planId: Int,
    @SerializedName("planName") val planName: String,
    @SerializedName("price") val price: Double,
    @SerializedName("startDate") val startDate: String,
    @SerializedName("endDate") val endDate: String,
    @SerializedName("status") val status: String,
    @SerializedName("autoRenew") val autoRenew: Boolean,
    @SerializedName("daysRemaining") val daysRemaining: Int,
    @SerializedName("features") val features: List<PlanFeature>
)

// API Responses
data class SubscriptionPlansResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: List<SubscriptionPlan>
)

data class UserSubscriptionData(
    @SerializedName("hasSubscription") val hasSubscription: Boolean,
    @SerializedName("subscription") val subscription: UserSubscription?,
    @SerializedName("message") val message: String?
)

data class UserSubscriptionResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: UserSubscriptionData
)

data class CreateSubscriptionRequest(
    @SerializedName("planId") val planId: Int,
    @SerializedName("paymentId") val paymentId: String?,
    @SerializedName("orderId") val orderId: String?,
    @SerializedName("paymentMethod") val paymentMethod: String = "razorpay"
)

data class CreateSubscriptionData(
    @SerializedName("subscriptionId") val subscriptionId: Int,
    @SerializedName("planName") val planName: String,
    @SerializedName("startDate") val startDate: String,
    @SerializedName("endDate") val endDate: String,
    @SerializedName("amountPaid") val amountPaid: Double
)

data class CreateSubscriptionResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: CreateSubscriptionData?
)