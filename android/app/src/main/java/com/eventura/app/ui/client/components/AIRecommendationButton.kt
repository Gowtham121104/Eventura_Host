package com.eventura.app.ui.client.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import com.eventura.app.navigation.navigateToRagRecommendations

/**
 * Reusable AI Recommendation Button
 */
@Composable
fun AIRecommendationButton(
    navController: NavHostController,
    eventType: String = "wedding",
    budget: Double? = null,
    modifier: Modifier = Modifier,
    text: String = "Get AI Recommendations"
) {
    Button(
        onClick = {
            navController.navigateToRagRecommendations(eventType, budget ?: 0.0)
        },
        modifier = modifier
    ) {
        Icon(Icons.Default.AutoAwesome, contentDescription = null)
        Text(text)
    }
}

/**
 * Floating Action Button for AI Recommendations
 */
@Composable
fun AIRecommendationFAB(
    navController: NavHostController,
    eventType: String = "wedding",
    budget: Double? = null
) {
    FloatingActionButton(
        onClick = {
            navController.navigateToRagRecommendations(eventType, budget ?: 0.0)
        }
    ) {
        Icon(Icons.Default.AutoAwesome, "AI Recommendations")
    }
}