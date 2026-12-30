package com.eventura.app.data.models.organizer

import java.util.Date

/**
 * Payment transaction record
 */
data class Payment(
    val id: String,
    val eventId: String,
    val eventTitle: String,
    val clientId: String,
    val clientName: String,
    val amount: Double,
    val paymentMethod: PaymentMethod,
    val status: PaymentStatus,
    val transactionId: String?,
    val paymentDate: Date,
    val dueDate: Date?,
    val description: String,
    val invoiceNumber: String,
    val invoiceUrl: String?,
    val receiptUrl: String?,
    val notes: String,
    val createdAt: Date
)

/**
 * Payment methods
 */
enum class PaymentMethod(val displayName: String) {
    CASH("Cash"),
    CREDIT_CARD("Credit Card"),
    DEBIT_CARD("Debit Card"),
    BANK_TRANSFER("Bank Transfer"),
    UPI("UPI"),
    PAYPAL("PayPal"),
    CHECK("Check"),
    OTHER("Other")
}

/**
 * Payment status
 */
enum class PaymentStatus(val displayName: String, val color: String) {
    PENDING("Pending", "#FF9800"),
    COMPLETED("Completed", "#4CAF50"),
    FAILED("Failed", "#F44336"),
    REFUNDED("Refunded", "#9C27B0"),
    PARTIALLY_PAID("Partially Paid", "#2196F3")
}

/**
 * Revenue summary data
 */
data class RevenueSummary(
    val totalRevenue: Double,
    val monthlyRevenue: Double,
    val yearlyRevenue: Double,
    val pendingPayments: Double,
    val completedPayments: Double,
    val revenueByMonth: List<MonthlyRevenue>,
    val revenueByEventType: Map<EventCategory, Double>,
    val topPayingClients: List<ClientRevenue>
)

/**
 * Monthly revenue data for charts
 */
data class MonthlyRevenue(
    val month: String, // "Jan 2024"
    val revenue: Double,
    val eventCount: Int
)

/**
 * Client revenue contribution
 */
data class ClientRevenue(
    val clientId: String,
    val clientName: String,
    val totalRevenue: Double,
    val eventCount: Int
)

/**
 * Invoice data
 */
data class Invoice(
    val id: String,
    val invoiceNumber: String,
    val eventId: String,
    val eventTitle: String,
    val clientName: String,
    val clientEmail: String,
    val clientAddress: String,
    val items: List<InvoiceItem>,
    val subtotal: Double,
    val tax: Double,
    val discount: Double,
    val total: Double,
    val paidAmount: Double,
    val remainingAmount: Double,
    val issueDate: Date,
    val dueDate: Date,
    val status: PaymentStatus,
    val notes: String,
    val termsAndConditions: String
)

/**
 * Invoice line item
 */
data class InvoiceItem(
    val description: String,
    val quantity: Int,
    val unitPrice: Double,
    val total: Double
)
