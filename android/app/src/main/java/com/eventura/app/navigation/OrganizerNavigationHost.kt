package com.eventura.app.navigation

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.eventura.app.ui.client.services.BookingDetailActivity
import com.eventura.app.ui.dashboard.EnhancedOrganizerDashboardScreen
import com.eventura.app.viewmodel.NotificationsViewModel
import com.eventura.app.ui.organizer.bookings.BookingRequestsScreen
import com.eventura.app.ui.organizer.events.CreateEventScreen
import com.eventura.app.ui.organizer.events.OrganizerEditPackageScreen
import com.eventura.app.ui.organizer.events.OrganizerPackagesScreen
import com.eventura.app.ui.organizer.profile.AboutScreen
import com.eventura.app.ui.organizer.profile.ChangePasswordScreen
import com.eventura.app.ui.organizer.profile.EditOrganizerProfileScreen
import com.eventura.app.ui.organizer.profile.PrivacyPolicyScreen
import com.eventura.app.ui.organizer.notifications.NotificationsScreen
import com.eventura.app.ui.organizer.services.CreateServiceScreen
import com.eventura.app.ui.organizer.services.EditServiceScreen
import com.eventura.app.ui.organizer.services.OrganizerServicesScreen
import com.eventura.app.ui.organizer.venues.OrganizerVenuesScreen

sealed class OrganizerRoute(val route: String) {
    object Dashboard : OrganizerRoute("organizer_dashboard")
    object BookingRequests : OrganizerRoute("booking_requests")
    object Notifications : OrganizerRoute("organizer_notifications")
    object Services : OrganizerRoute("organizer_services")
    object CreateService : OrganizerRoute("create_service")
    object EditService : OrganizerRoute("edit_service/{serviceId}") {
        fun createRoute(serviceId: Int) = "edit_service/$serviceId"
    }
    object EditProfile : OrganizerRoute("edit_organizer_profile")
    object ChangePassword : OrganizerRoute("change_password")
    object About : OrganizerRoute("about")
    object PrivacyPolicy : OrganizerRoute("privacy_policy")
    // ✅ Previously missing routes — added to fix crashes
    object ManageVenues : OrganizerRoute("manage_venues")
    object OrganizerPackages : OrganizerRoute("organizer_packages")
    object CreateEvent : OrganizerRoute("create_event")
    object EditPackage : OrganizerRoute("edit_package/{packageId}") {
        fun createRoute(packageId: Int) = "edit_package/$packageId"
    }
    object EditEvent : OrganizerRoute("edit_event/{eventId}")
}

@Composable
fun OrganizerNavigationHost(
    userName: String,
    userEmail: String,
    onLogout: () -> Unit,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = OrganizerRoute.Dashboard.route
    ) {
        // ✅ Main Dashboard
        composable(OrganizerRoute.Dashboard.route) {
            EnhancedOrganizerDashboardScreen(
                navController = navController,
                userName = userName,
                userEmail = userEmail,
                onLogout = onLogout
            )
        }

        // ✅ Booking Requests Screen
        composable(OrganizerRoute.BookingRequests.route) {
            BookingRequestsScreen(
                onBackClick = { navController.popBackStack() },
                onBookingClick = { /* TODO: Navigate to booking detail */ }
            )
        }

        // ✅ Real notifications — new booking requests, approvals, cancellations
        composable(OrganizerRoute.Notifications.route) {
            val context = LocalContext.current
            val viewModel: NotificationsViewModel = hiltViewModel()

            NotificationsScreen(
                onNavigateBack = { navController.popBackStack() },
                onNotificationClick = { notification ->
                    // Booking notifications open the booking request list where
                    // the full details (customer, venue, amount) live.
                    if (notification.relatedEntityType == "booking") {
                        navController.navigate(OrganizerRoute.BookingRequests.route)
                    }
                },
                onViewDetails = { notification ->
                    // "View Details" opens THAT booking's full record — event,
                    // date, time, venue, status and amount — fetched live.
                    val bookingId = notification.relatedEntityId?.toIntOrNull()
                    if (bookingId != null) {
                        viewModel.fetchBooking(bookingId) { booking ->
                            if (booking == null) return@fetchBooking
                            val intent = Intent(context, BookingDetailActivity::class.java).apply {
                                putExtra("booking_id", booking.bookingReference)
                                putExtra(
                                    "event_name",
                                    booking.eventName ?: booking.packageName ?: booking.serviceName ?: ""
                                )
                                putExtra("event_date", booking.eventDate)
                                putExtra("event_time", booking.eventTime)
                                putExtra("event_venue", booking.venue)
                                putExtra("package_name", booking.packageName ?: booking.serviceName ?: "")
                                putExtra("booking_status", booking.status)
                                putExtra("total_price", booking.getFinalPrice())
                            }
                            context.startActivity(intent)
                        }
                    }
                }
            )
        }

        // ✅ Services List Screen
        composable(OrganizerRoute.Services.route) {
            val viewModel: com.eventura.app.viewmodel.OrganizerServicesViewModel = hiltViewModel()
            val services by viewModel.services.collectAsState()
            val loading by viewModel.loading.collectAsState()

            OrganizerServicesScreen(
                services = services,
                isLoading = loading,
                onRefresh = { viewModel.loadServices() },
                onEditService = { service ->
                    navController.navigate(OrganizerRoute.EditService.createRoute(service.id))
                },
                onCreateService = {
                    navController.navigate(OrganizerRoute.CreateService.route)
                },
                onToggleStatus = { service ->
                    viewModel.toggleServiceStatus(service.id)
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        // ✅ Create Service Screen
        composable(OrganizerRoute.CreateService.route) {
            CreateServiceScreen(
                onBackClick = { navController.popBackStack() },
                onServiceCreated = { navController.popBackStack() }
            )
        }

        // ✅ Edit Service Screen
        composable(
            route = OrganizerRoute.EditService.route,
            arguments = listOf(navArgument("serviceId") { type = NavType.IntType })
        ) { backStackEntry ->
            val serviceId = backStackEntry.arguments?.getInt("serviceId") ?: return@composable
            EditServiceScreen(
                serviceId = serviceId,
                onBackClick = { navController.popBackStack() },
                onServiceUpdated = { navController.popBackStack() }
            )
        }

        // ✅ Edit Organizer Profile Screen
        composable(OrganizerRoute.EditProfile.route) {
            EditOrganizerProfileScreen(navController = navController)
        }

        // ✅ Change Password Screen
        composable(OrganizerRoute.ChangePassword.route) {
            ChangePasswordScreen(navController = navController)
        }

        // ✅ About Screen
        composable(OrganizerRoute.About.route) {
            AboutScreen(navController = navController)
        }

        // ✅ Privacy Policy Screen
        composable(OrganizerRoute.PrivacyPolicy.route) {
            PrivacyPolicyScreen(navController = navController)
        }

        // ✅ Manage Venues Screen — was missing, caused the crash
        composable(OrganizerRoute.ManageVenues.route) {
            OrganizerVenuesScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        // ✅ Organizer Packages Screen
        composable(OrganizerRoute.OrganizerPackages.route) {
            OrganizerPackagesScreen(navController = navController)
        }

        // ✅ Create Event Screen
        composable(OrganizerRoute.CreateEvent.route) {
            CreateEventScreen(
                onBackPressed = { navController.popBackStack() },
                onCreateEvent = { navController.popBackStack() }
            )
        }

        // ✅ Edit Package Screen
        composable(
            route = OrganizerRoute.EditPackage.route,
            arguments = listOf(navArgument("packageId") { type = NavType.IntType })
        ) { backStackEntry ->
            val packageId = backStackEntry.arguments?.getInt("packageId") ?: return@composable
            OrganizerEditPackageScreen(
                packageId = packageId,
                onBack = { navController.popBackStack() }
            )
        }

        // ✅ Edit Event Screen (reuses CreateEventScreen)
        composable(
            route = OrganizerRoute.EditEvent.route,
            arguments = listOf(navArgument("eventId") { type = NavType.IntType })
        ) {
            CreateEventScreen(
                onBackPressed = { navController.popBackStack() },
                onCreateEvent = { navController.popBackStack() }
            )
        }
    }
}

// Extension functions for easy navigation
fun NavHostController.navigateToBookingRequests() {
    this.navigate(OrganizerRoute.BookingRequests.route)
}

fun NavHostController.navigateToServices() {
    this.navigate(OrganizerRoute.Services.route)
}

fun NavHostController.navigateToCreateService() {
    this.navigate(OrganizerRoute.CreateService.route)
}

fun NavHostController.navigateToEditService(serviceId: Int) {
    this.navigate(OrganizerRoute.EditService.createRoute(serviceId))
}

fun NavHostController.navigateToEditProfile() {
    this.navigate(OrganizerRoute.EditProfile.route)
}

fun NavHostController.navigateToChangePassword() {
    this.navigate(OrganizerRoute.ChangePassword.route)
}

fun NavHostController.navigateToAbout() {
    this.navigate(OrganizerRoute.About.route)
}

fun NavHostController.navigateToPrivacyPolicy() {
    this.navigate(OrganizerRoute.PrivacyPolicy.route)
}

fun NavHostController.navigateToManageVenues() {
    this.navigate(OrganizerRoute.ManageVenues.route)
}

fun NavHostController.navigateToOrganizerPackages() {
    this.navigate(OrganizerRoute.OrganizerPackages.route)
}