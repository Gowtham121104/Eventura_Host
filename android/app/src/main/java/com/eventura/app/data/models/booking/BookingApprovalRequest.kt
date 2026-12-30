package com.eventura.app.data.models.booking

import com.google.gson.annotations.SerializedName

/**
 * Request model for admin to approve/reject bookings
 */
data class BookingApprovalRequest(
    @SerializedName("booking_id")
    val bookingId: Int,

    @SerializedName("action")
    val action: String, // "APPROVE" or "REJECT"

    @SerializedName("remarks")
    val remarks: String? = null,

    @SerializedName("rejection_reason")
    val rejectionReason: String? = null,

    @SerializedName("modified_price")
    val modifiedPrice: Double? = null,

    @SerializedName("assigned_organizer_id")
    val assignedOrganizerId: Int? = null
)