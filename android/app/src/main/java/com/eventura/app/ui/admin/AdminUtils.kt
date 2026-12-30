package com.eventura.app.ui.admin

/**
 * Format currency value for display
 */
fun formatCurrency(amount: Double): String {
    return String.format("%,.0f", amount)
}