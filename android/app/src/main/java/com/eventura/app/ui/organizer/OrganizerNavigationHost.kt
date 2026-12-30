package com.eventura.app.ui.organizer

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.eventura.app.ui.dashboard.EnhancedOrganizerDashboardScreen
import com.eventura.app.ui.organizer.bookings.BookingRequestsScreen
import com.eventura.app.ui.organizer.events.CreateEventScreen
import com.eventura.app.ui.organizer.profile.AboutScreen
import com.eventura.app.ui.organizer.profile.ChangePasswordScreen
import com.eventura.app.ui.organizer.profile.EditOrganizerProfileScreen
import com.eventura.app.ui.organizer.profile.PrivacyPolicyScreen
import com.eventura.app.ui.organizer.services.CreateServiceScreen
import com.eventura.app.ui.organizer.services.EditServiceScreen

@Composable
fun OrganizerNavigationHost(
    navController: NavHostController,
    userName: String,
    userEmail: String,
    onLogout: () -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = "organizer_dashboard"
    ) {
        // ✅ Main Dashboard
        composable("organizer_dashboard") {
            EnhancedOrganizerDashboardScreen(
                navController = navController,
                userName = userName,
                userEmail = userEmail,
                onLogout = onLogout
            )
        }

        // ✅ Booking Requests
        composable("booking_requests") {
            BookingRequestsScreen(
                onBackClick = { navController.popBackStack() },
                onBookingClick = { /* TODO: navigate to booking detail */ }
            )
        }

        // ✅ Create Event
        composable("create_event") {
            CreateEventScreen(
                onBackPressed = { navController.popBackStack() },
                onCreateEvent = { navController.popBackStack() }
            )
        }

        // ✅ Edit Event (reuse CreateEventScreen)
        composable("edit_event/{eventId}") {
            CreateEventScreen(
                onBackPressed = { navController.popBackStack() },
                onCreateEvent = { navController.popBackStack() }
            )
        }

        // ✅ Organizer Packages screen
        composable("organizer_packages") {
            com.eventura.app.ui.organizer.events.OrganizerPackagesScreen(
                navController = navController
            )
        }

        // ✅ Create Service
        composable("create_service") {
            CreateServiceScreen(
                onBackClick = { navController.popBackStack() },
                onServiceCreated = { navController.popBackStack() }
            )
        }

        // ✅ Edit Service
        composable(
            route = "edit_service/{serviceId}",
            arguments = listOf(navArgument("serviceId") { type = NavType.StringType })
        ) { backStackEntry ->
            val serviceId = backStackEntry.arguments?.getString("serviceId")?.toIntOrNull() ?: 0
            EditServiceScreen(
                serviceId = serviceId,
                onBackClick = { navController.popBackStack() },
                onServiceUpdated = { navController.popBackStack() }
            )
        }

        // ✅ Edit Package
        composable("edit_package/{packageId}") { backStackEntry ->
            val packageId = backStackEntry.arguments?.getString("packageId")?.toIntOrNull() ?: 0
            com.eventura.app.ui.organizer.events.OrganizerEditPackageScreen(
                packageId = packageId,
                onBack = { navController.popBackStack() }
            )
        }

        // ✅ Manage Venues
        composable("manage_venues") {
            com.eventura.app.ui.organizer.venues.OrganizerVenuesScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        // ✅ Edit Organizer Profile
        composable("edit_organizer_profile") {
            EditOrganizerProfileScreen(
                navController = navController
            )
        }

        // ✅ Change Password
        composable("change_password") {
            ChangePasswordScreen(
                navController = navController
            )
        }

        // ✅ About
        composable("about") {
            AboutScreen(
                navController = navController
            )
        }

        // ✅ Privacy Policy
        composable("privacy_policy") {
            PrivacyPolicyScreen(
                navController = navController
            )
        }
    }
}