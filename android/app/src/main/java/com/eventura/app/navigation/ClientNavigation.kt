package com.eventura.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember  // ✅ ADD THIS
import androidx.compose.ui.platform.LocalContext  // ✅ ADD THIS
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.eventura.app.utils.UserSessionManager
import com.eventura.app.ui.client.bookings.BookingDetailScreen
import com.eventura.app.data.models.client.EventPackage
import com.eventura.app.data.models.client.PackageInclusion
import com.eventura.app.ui.client.ai.RagLauncherScreen
import com.eventura.app.ui.client.ai.RagRecommendationScreen
import com.eventura.app.ui.client.bookings.MyEventsScreen  // ✅ ADD THIS
import com.eventura.app.ui.client.bookings.RecentBookingsScreen
import com.eventura.app.ui.client.customize.CustomizePackageScreen
import com.eventura.app.ui.client.dashboard.EnhancedClientDashboardScreen
import com.eventura.app.ui.client.details.PackageDetailsScreen
import com.eventura.app.ui.client.review.ReviewBookingScreen
import com.eventura.app.utils.TokenManager  // ✅ ADD THIS
import com.google.gson.Gson

/**
 * Navigation routes for the client section
 */
sealed class ClientRoute(val route: String) {
    object Dashboard : ClientRoute("dashboard")

    object PackageDetails : ClientRoute("package_details/{packageId}") {
        fun createRoute(packageId: String): String {
            return "package_details/$packageId"
        }
    }

    object CustomizePackage : ClientRoute("customize_package/{packageId}") {
        fun createRoute(packageId: String): String {
            return "customize_package/$packageId"
        }
    }

    object ReviewBooking : ClientRoute("review_booking/{packageId}/{selectedInclusionsJson}/{totalPrice}") {
        fun createRoute(packageId: String, selectedInclusions: List<PackageInclusion>, totalPrice: Double): String {
            val inclusionsJson = Gson().toJson(selectedInclusions)
            return "review_booking/$packageId/${java.net.URLEncoder.encode(inclusionsJson, "UTF-8")}/$totalPrice"
        }
    }

    object EventPackages : ClientRoute("event_packages/{eventType}") {
        fun createRoute(eventType: String): String {
            return "event_packages/$eventType"
        }
    }


    object RecentBookings : ClientRoute("recentBookings")

    // ✅ RAG Routes
    object RagLauncher : ClientRoute("rag_launcher")

    object RagRecommendations : ClientRoute("rag_recommendations/{eventType}/{budget}") {
        fun createRoute(eventType: String, budget: Double?): String {  // ✅ Accept nullable
            return "rag_recommendations/$eventType/${budget ?: 0.0}"    // ✅ Provide default
        }
    }
}

/**
 * Main navigation host for client dashboard
 */
@Composable
fun ClientNavigationHost(
    userName: String,
    onLogout: () -> Unit,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = ClientRoute.Dashboard.route
    ) {
        // Dashboard Screen
        composable(ClientRoute.Dashboard.route) {
            EnhancedClientDashboardScreen(
                userName = userName,
                onLogout = onLogout,
                onPackageClick = { eventPackage ->
                    val route = ClientRoute.PackageDetails.createRoute(eventPackage.id)
                    navController.navigate(route)
                },
                onAiClick = {
                    navController.navigateToRagLauncher()
                },
                navController = navController
            )
        }


        // Add this composable route
        composable("my_events") {
            val context = LocalContext.current
            val gson = remember { Gson() }
            val userSessionManager = remember { UserSessionManager(context, gson) }
            val userId = userSessionManager.getUserId()  // ✅ Use UserSessionManager

            // ✅ Add log to verify userId
            android.util.Log.d("MyEvents", "🔥 Current userId: $userId")

            MyEventsScreen(
                userId = userId,
                onBackClick = { navController.popBackStack() },
                onBookingClick = { booking ->
                    navController.navigate("booking_detail/${booking.id}")
                }
            )
        }

        // Booking Detail Screen
        composable(
            route = "booking_detail/{bookingId}",
            arguments = listOf(navArgument("bookingId") { type = NavType.IntType })
        ) { backStackEntry ->
            val bookingId = backStackEntry.arguments?.getInt("bookingId") ?: return@composable

            BookingDetailScreen(
                bookingId = bookingId,
                onBackClick = { navController.popBackStack() }
            )
        }



        // Package Details Screen
        composable(
            route = ClientRoute.PackageDetails.route,
            arguments = listOf(navArgument("packageId") { type = NavType.StringType })
        ) { backStackEntry ->
            val packageId = backStackEntry.arguments?.getString("packageId") ?: return@composable

            PackageDetailsScreen(
                packageId = packageId,
                onBackClick = {
                    navController.popBackStack()
                },
                onBookNow = { selectedPackage ->
                    val route = ClientRoute.ReviewBooking.createRoute(
                        packageId = selectedPackage.id,
                        selectedInclusions = selectedPackage.inclusions,
                        totalPrice = selectedPackage.price
                    )
                    navController.navigate(route)
                },
                onCustomize = { pkgId ->
                    val route = ClientRoute.CustomizePackage.createRoute(pkgId)
                    navController.navigate(route)
                },
                onContactOrganizer = {
                    // TODO: Open contact dialog or navigate to contact screen
                }
            )
        }

        // Customize Package Screen
        composable(
            route = ClientRoute.CustomizePackage.route,
            arguments = listOf(navArgument("packageId") { type = NavType.StringType })
        ) { backStackEntry ->
            val packageId = backStackEntry.arguments?.getString("packageId") ?: return@composable

            CustomizePackageScreen(
                packageId = packageId,
                onBackClick = {
                    navController.popBackStack()
                },
                onReviewBooking = { pkgId, selectedInclusions, totalPrice ->
                    val route = ClientRoute.ReviewBooking.createRoute(
                        packageId = pkgId,
                        selectedInclusions = selectedInclusions,
                        totalPrice = totalPrice
                    )
                    navController.navigate(route)
                }
            )
        }


        composable(
            route = ClientRoute.EventPackages.route,
            arguments = listOf(
                navArgument("eventType") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val eventType = backStackEntry.arguments?.getString("eventType") ?: return@composable

            // TEMP: log to prove navigation works
            android.util.Log.d("NAV_DEBUG", "Navigated to EventPackages: $eventType")

            // TODO: Replace with your real screen
            EnhancedClientDashboardScreen(
                userName = userName,
                onLogout = onLogout,
                navController = navController,
                onPackageClick = { eventPackage ->
                    navController.navigate(
                        ClientRoute.PackageDetails.createRoute(eventPackage.id)
                    )
                },
                onAiClick = {
                    navController.navigateToRagLauncher()
                }
            )

        }


        // Recent Bookings Screen
        composable(ClientRoute.RecentBookings.route) {
            RecentBookingsScreen(
                onBackClick = { navController.popBackStack() },
                onBookingClick = { booking ->
                    // TODO: Navigate to booking details
                }
            )
        }

        // Review Booking Screen
        composable(
            route = ClientRoute.ReviewBooking.route,
            arguments = listOf(
                navArgument("packageId") { type = NavType.StringType },
                navArgument("selectedInclusionsJson") { type = NavType.StringType },
                navArgument("totalPrice") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val packageId = backStackEntry.arguments?.getString("packageId") ?: return@composable
            val inclusionsJson = backStackEntry.arguments?.getString("selectedInclusionsJson") ?: return@composable
            val totalPrice = backStackEntry.arguments?.getString("totalPrice")?.toDoubleOrNull() ?: return@composable

            val decodedJson = java.net.URLDecoder.decode(inclusionsJson, "UTF-8")
            val selectedInclusions = Gson().fromJson(decodedJson, Array<PackageInclusion>::class.java).toList()

            ReviewBookingScreen(
                packageId = packageId,
                selectedInclusions = selectedInclusions,
                totalPrice = totalPrice,
                onBackClick = {
                    navController.popBackStack()
                },
                onConfirmBooking = {
                    navController.popBackStack(ClientRoute.Dashboard.route, inclusive = false)
                }
            )
        }

        // ✅ NEW: RAG Launcher Screen (Event Type Selection)
        composable(ClientRoute.RagLauncher.route) {
            RagLauncherScreen(
                navController = navController,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // ✅ RAG Recommendations Screen
        composable(
            route = ClientRoute.RagRecommendations.route,
            arguments = listOf(
                navArgument("eventType") {
                    type = NavType.StringType
                    defaultValue = "wedding"
                },
                navArgument("budget") {
                    type = NavType.StringType
                    defaultValue = "0"
                }
            )
        ) { backStackEntry ->
            val eventType = backStackEntry.arguments?.getString("eventType") ?: "wedding"
            val budgetStr = backStackEntry.arguments?.getString("budget") ?: "0"
            val budget = budgetStr.toDoubleOrNull()

            RagRecommendationScreen(
                eventType = eventType,
                budget = budget,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onPackageClick = { packageId ->
                    val route = ClientRoute.PackageDetails.createRoute(packageId)
                    navController.navigate(route)
                }
            )
        }
    }
}

/**
 * Extension function to navigate to RAG Launcher
 * Usage: navController.navigateToRagLauncher()
 */
fun NavHostController.navigateToRagLauncher() {
    this.navigate(ClientRoute.RagLauncher.route)
}

/**
 * Extension function to navigate directly to RAG Recommendations
 * Usage: navController.navigateToRagRecommendations("wedding", 250000.0)
 */
fun NavHostController.navigateToRagRecommendations(
    eventType: String,
    budget: Double
) {
    val route = ClientRoute.RagRecommendations.createRoute(eventType, budget)
    this.navigate(route)
}