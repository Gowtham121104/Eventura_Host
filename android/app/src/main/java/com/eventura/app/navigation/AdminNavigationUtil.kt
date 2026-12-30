package com.eventura.app.navigation

import android.content.Context
import android.content.Intent
import com.eventura.app.ui.admin.AdminDashboardActivity

/**
 * Utility class for navigating to the Admin Dashboard
 */
object AdminNavigationUtil {
    
    /**
     * Navigate to the Admin Dashboard from any context
     */
    fun navigateToAdminDashboard(context: Context) {
        val intent = Intent(context, AdminDashboardActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        context.startActivity(intent)
    }
}