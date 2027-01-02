package com.eventura.app.navigation

import android.app.Activity
import android.content.Intent
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.eventura.app.ui.auth.EnhancedLoginScreen
import com.eventura.app.ui.auth.SignUpScreen
import com.eventura.app.ui.admin.AdminDashboardActivity
import com.eventura.app.ui.dashboard.EnhancedOrganizerDashboardScreen
import com.eventura.app.ui.client.ai.RagRecommendationScreen
import com.eventura.app.ui.organizer.events.OrganizerEditPackageScreen
import com.eventura.app.utils.TokenManager
import com.eventura.app.ui.organizer.services.EditServiceScreen
import com.eventura.app.data.models.client.ClientUser
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.delay

@Composable
fun NavGraph(navController: NavHostController) {
    val context = LocalContext.current
    val tokenManager = remember { TokenManager(context) }
    val gson = remember { Gson() }

    val isLoggedIn = !tokenManager.getToken().isNullOrBlank()
    val startDest = if (isLoggedIn) {
        val userJson = tokenManager.getUserJson()
        val userType = try {
            if (!userJson.isNullOrBlank()) {
                val type = object : TypeToken<ClientUser>() {}.type
                val user: ClientUser = gson.fromJson(userJson, type)
                user.user_type
            } else "client"
        } catch (e: Exception) {
            "client"
        }
        when (userType) {
            "admin" -> "admin_dashboard"
            "organizer" -> "organizer_dashboard"
            else -> "client_dashboard"
        }
    } else {
        "login"
    }

    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {
        // 🚀 ANIMATED SPLASH SCREEN
        composable("splash") {
            SplashScreen(
                onTimeout = {
                    navController.navigate(startDest) {
                        popUpTo("splash") { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        // 🔐 LOGIN
        composable("login") {
            EnhancedLoginScreen(
                onLoginSuccess = { _: String, _: String ->
                    // ✅ FIX: Navigate based on user type directly
                    val userJson = tokenManager.getUserJson()
                    val userType = try {
                        if (!userJson.isNullOrBlank()) {
                            val type = object : TypeToken<ClientUser>() {}.type
                            val user: ClientUser = gson.fromJson(userJson, type)
                            user.user_type
                        } else "client"
                    } catch (e: Exception) {
                        "client"
                    }

                    // Navigate to appropriate dashboard
                    val destination = when (userType) {
                        "admin" -> "admin_dashboard"
                        "organizer" -> "organizer_dashboard"
                        else -> "client_dashboard"
                    }

                    navController.navigate(destination) {
                        popUpTo("login") { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToRegister = {
                    navController.navigate("signup")
                }
            )
        }

        // 📝 SIGN UP
        composable("signup") {
            SignUpScreen(
                onSignUpSuccess = {
                    navController.navigate("login") {
                        popUpTo("signup") { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        // 🏢 ORGANIZER DASHBOARD
        // In NavGraph.kt, update the organizer_dashboard composable:

// 🏢 ORGANIZER DASHBOARD
        composable("organizer_dashboard") {
            val userName = tokenManager.getUserName() ?: "Organizer"
            // No fabricated address — an empty email simply isn't rendered.
            val userEmail = tokenManager.getUserEmail() ?: ""

            OrganizerNavigationHost(  // CHANGE THIS LINE
                userName = userName,
                userEmail = userEmail,
                onLogout = {
                    tokenManager.clearToken()
                    navController.navigate("login") {
                        popUpTo(0)
                        launchSingleTop = true
                    }
                }
            )
        }

        // 🛡️ ADMIN DASHBOARD
        // The admin panel is its own activity (ProfessionalAdminDashboard), so
        // this route hands off to it instead of reusing the organizer shell —
        // which is what used to hide the admin's full services list and its
        // notification inbox behind the organizer's own catalog.
        composable("admin_dashboard") {
            LaunchedEffect(Unit) {
                context.startActivity(
                    Intent(context, AdminDashboardActivity::class.java)
                )
                (context as? Activity)?.finish()
            }
        }

        // 👤 CLIENT DASHBOARD
        composable("client_dashboard") {
            val userName = tokenManager.getUserName() ?: "User"

            ClientNavigationHost(
                userName = userName,
                onLogout = {
                    tokenManager.clearToken()
                    navController.navigate("login") {
                        popUpTo(0)
                        launchSingleTop = true
                    }
                }
            )
        }

        // 🤖 AI RAG SCREEN
        composable(
            route = "rag_recommendations/{event}/{budget}",
            arguments = listOf(
                navArgument("event") { type = NavType.StringType },
                // StringType: entry points pass values like "0.0", which an
                // IntType argument would reject and crash on.
                navArgument("budget") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val event = backStackEntry.arguments?.getString("event") ?: ""
            val budget = backStackEntry.arguments?.getString("budget")?.toDoubleOrNull()

            RagRecommendationScreen(
                eventType = event,
                budget = budget,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // ✏️ EDIT PACKAGE SCREEN (ORGANIZER)
        composable(
            route = "edit_package/{packageId}",
            arguments = listOf(
                navArgument("packageId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val packageId = backStackEntry.arguments?.getInt("packageId") ?: return@composable

            OrganizerEditPackageScreen(
                packageId = packageId,
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // ✏️ EDIT SERVICE SCREEN (ORGANIZER)
        composable(
            route = "edit_service/{serviceId}",
            arguments = listOf(
                navArgument("serviceId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val serviceId = backStackEntry.arguments?.getInt("serviceId") ?: return@composable

            com.eventura.app.ui.organizer.services.EditServiceScreen(
                serviceId = serviceId,
                onBackClick = {
                    navController.popBackStack()
                },
                onServiceUpdated = {
                    navController.popBackStack()
                }
            )
        }
    }
}

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    var startAnimation by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0.7f,
        animationSpec = tween(
            durationMillis = 1200,
            easing = FastOutSlowInEasing
        ),
        label = "scale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(
            durationMillis = 1200
        ),
        label = "alpha"
    )

    LaunchedEffect(key1 = true) {
        startAnimation = true
        delay(2200)
        onTimeout()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF2E0854),
                        Color(0xFF130124)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            Image(
                painter = painterResource(id = com.eventura.app.R.drawable.ic_app_logo),
                contentDescription = "Eventura Logo",
                modifier = Modifier
                    .size(220.dp)
                    .scale(scale)
                    .alpha(alpha)
                    .clip(RoundedCornerShape(32.dp))
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Sleek animated progress bar at the bottom
            Box(
                modifier = Modifier
                    .width(100.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.2f))
            ) {
                val progressAnimation = remember { Animatable(0f) }
                LaunchedEffect(startAnimation) {
                    if (startAnimation) {
                        progressAnimation.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(
                                durationMillis = 2000,
                                easing = FastOutSlowInEasing
                            )
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(progressAnimation.value)
                        .background(Color(0xFF03DAC5)) // beautiful teal loading bar
                )
            }
        }
    }
}