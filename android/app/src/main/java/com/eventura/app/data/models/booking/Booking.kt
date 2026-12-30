package com.eventura.app.data.models.booking

import com.google.gson.annotations.SerializedName
import java.util.Date

/**
 * Complete booking model representing a booking in the system
 * This is what we receive from the API
 */
data class Booking(
    @SerializedName("id")
    val id: Int,

    @SerializedName("booking_reference")
    val bookingReference: String,

    @SerializedName("booking_type")
    val bookingType: String,

    @SerializedName("client_id")
    val clientId: Int,

    @SerializedName("client_name")
    val clientName: String? = null,

    @SerializedName("client_email")
    val clientEmail: String? = null,

    @SerializedName("client_phone")
    val clientPhone: String? = null,

    @SerializedName("vendor_id")
    val vendorId: Int? = null,

    @SerializedName("vendor_name")
    val vendorName: String? = null,

    @SerializedName("service_id")
    val serviceId: String? = null,

    @SerializedName("service_name")
    val serviceName: String? = null,

    @SerializedName("package_id")
    val packageId: Int? = null,

    @SerializedName("package_name")
    val packageName: String? = null,

    @SerializedName("event_type")
    val eventType: String,

    @SerializedName("event_name")
    val eventName: String? = null,

    @SerializedName("event_date")
    val eventDate: String,

    @SerializedName("event_time")
    val eventTime: String,

    @SerializedName("duration")
    val duration: String? = null,

    @SerializedName("venue")
    val venue: String,

    @SerializedName("guest_count")
    val guestCount: Int = 0,

    @SerializedName("customer_name")
    val customerName: String,

    @SerializedName("customer_phone")
    val customerPhone: String,

    @SerializedName("customer_email")
    val customerEmail: String,

    @SerializedName("total_amount")
    val totalAmount: Double,

    @SerializedName("modified_price")
    val modifiedPrice: Double? = null,

    @SerializedName("status")
    val status: String, // PENDING, CONFIRMED, REJECTED, CANCELLED, COMPLETED

    @SerializedName("admin_remarks")
    val adminRemarks: String? = null,

    @SerializedName("rejection_reason")
    val rejectionReason: String? = null,

    @SerializedName("special_requirements")
    val specialRequirements: String? = null,

    @SerializedName("approved_by")
    val approvedBy: Int? = null,

    @SerializedName("approved_at")
    val approvedAt: String? = null,

    @SerializedName("rejected_at")
    val rejectedAt: String? = null,

    @SerializedName("assigned_organizer_id")
    val assignedOrganizerId: Int? = null,

    @SerializedName("created_at")
    val createdAt: String
) {
    /**
     * Get status as enum for type safety
     */
    fun getStatusEnum(): BookingStatus {
        return BookingStatus.fromString(status)
    }

    /**
     * Get booking type as enum
     */
    fun getBookingTypeEnum(): BookingType {
        return BookingType.fromString(bookingType)
    }

    /**
     * Check if booking can be cancelled by client
     */
    fun canBeCancelled(): Boolean {
        return getStatusEnum() == BookingStatus.PENDING
    }

    /**
     * Get final price (modified price if set by admin, otherwise total amount)
     */
    fun getFinalPrice(): Double {
        return modifiedPrice ?: totalAmount
    }

    /**
     * Check if invoice can be downloaded
     */
    fun canDownloadInvoice(): Boolean {
        return getStatusEnum() == BookingStatus.CONFIRMED ||
                getStatusEnum() == BookingStatus.COMPLETED
    }

    /**
     * Check if review can be submitted
     */
    fun canSubmitReview(): Boolean {
        return getStatusEnum() == BookingStatus.COMPLETED
    }
}