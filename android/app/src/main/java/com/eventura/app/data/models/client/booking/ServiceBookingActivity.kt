package com.eventura.app.ui.client.booking

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import android.util.Log
import com.eventura.app.ui.theme.EventuraTheme
import com.eventura.app.viewmodel.BookingViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint  // Add this annotation
@OptIn(ExperimentalMaterial3Api::class)
class ServiceBookingActivity : ComponentActivity() {

    private val viewModel: BookingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Get data from intent
        val serviceId = intent.getStringExtra("service_id") ?: ""
        val serviceName = intent.getStringExtra("service_name") ?: ""
        val vendorId = intent.getStringExtra("vendor_id") ?: ""
        val vendorName = intent.getStringExtra("vendor_name") ?: ""
        val basePrice = intent.getDoubleExtra("base_price", 0.0)

        // Log initialization
        Log.d("ServiceBookingActivity", "🔥 onCreate called")
        Log.d("ServiceBookingActivity", "serviceId: $serviceId, serviceName: $serviceName")
        Log.d("ServiceBookingActivity", "vendorId: $vendorId, vendorName: $vendorName")
        Log.d("ServiceBookingActivity", "basePrice: $basePrice")

        // Initialize ViewModel
        viewModel.initializeBooking(
            serviceId = serviceId,
            serviceName = serviceName,
            vendorId = vendorId,
            vendorName = vendorName,
            basePrice = basePrice
        )

        // Log after initialization
        Log.d("ServiceBookingActivity", "✅ ViewModel initialized")

        setContent {
            EventuraTheme {
                ServiceBookingScreen(
                    viewModel = viewModel,
                    onBackClick = { handleBackPress() },
                    onBookingSuccess = { handleBookingSuccess() }
                )
            }
        }
    }

    private fun handleBackPress() {
        val currentStep = viewModel.currentStep.value ?: 1
        Log.d("ServiceBookingActivity", "↩️ Back pressed, current step: $currentStep")
        if (currentStep > 1) {
            Log.d("ServiceBookingActivity", "⬅️ Moving to previous step")
            viewModel.previousStep()
        } else {
            Log.d("ServiceBookingActivity", "❌ Finishing activity")
            finish()
        }
    }

    private fun handleBookingSuccess() {
        Log.d("ServiceBookingActivity", "🎉 Booking successful! Showing toast")
        Toast.makeText(this, "Booking request submitted successfully!", Toast.LENGTH_LONG).show()
        finish()
    }
}

// Rest of the code remains the same...
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServiceBookingScreen(
    viewModel: BookingViewModel,
    onBackClick: () -> Unit,
    onBookingSuccess: () -> Unit
) {
    val currentStep by viewModel.currentStep.observeAsState(1)
    val serviceNameState by viewModel.serviceName.observeAsState()
    val vendorNameState by viewModel.vendorName.observeAsState()
    val serviceName = serviceNameState ?: "Service"
    val vendorName = vendorNameState ?: "Vendor"
    val isLoading by viewModel.isLoading.observeAsState(false)
    val bookingSuccess by viewModel.bookingSuccess.observeAsState(false)
    val errorMessage by viewModel.errorMessage.observeAsState()

    // Log state changes
    Log.d("ServiceBookingScreen", "🔄 Current step: $currentStep")
    Log.d("ServiceBookingScreen", "Service name: $serviceName")
    Log.d("ServiceBookingScreen", "Vendor name: $vendorName")
    Log.d("ServiceBookingScreen", "Is loading: $isLoading")
    Log.d("ServiceBookingScreen", "Booking success: $bookingSuccess")
    Log.d("ServiceBookingScreen", "Error message: $errorMessage")

    // Handle booking success
    LaunchedEffect(bookingSuccess) {
        if (bookingSuccess) {
            Log.d("ServiceBookingScreen", "✅ Booking success detected, calling onBookingSuccess")
            onBookingSuccess()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Book Service", fontWeight = FontWeight.Bold)
                        Text(
                            text = "$serviceName - $vendorName",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        Log.d("ServiceBookingScreen", "👆 Back button clicked in TopBar")
                        onBackClick()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Progress Stepper
            BookingStepper(
                currentStep = currentStep,
                modifier = Modifier.padding(16.dp)
            )

            HorizontalDivider()

            // Content based on current step
            Box(modifier = Modifier.weight(1f)) {
                when (currentStep) {
                    1 -> EventDetailsScreen(
                        viewModel = viewModel,
                        onNext = {
                            Log.d("ServiceBookingScreen", "➡️ Moving to step 2")
                            viewModel.nextStep()
                        }
                    )
                    2 -> CustomizationScreen(
                        viewModel = viewModel,
                        onNext = {
                            Log.d("ServiceBookingScreen", "➡️ Moving to step 3")
                            viewModel.nextStep()
                        },
                        onBack = {
                            Log.d("ServiceBookingScreen", "⬅️ Moving back to step 1")
                            viewModel.previousStep()
                        }
                    )
                    3 -> ContactInfoScreen(
                        viewModel = viewModel,
                        onNext = {
                            Log.d("ServiceBookingScreen", "➡️ Moving to step 4")
                            viewModel.nextStep()
                        },
                        onBack = {
                            Log.d("ServiceBookingScreen", "⬅️ Moving back to step 2")
                            viewModel.previousStep()
                        }
                    )
                    4 -> ReviewScreen(
                        viewModel = viewModel,
                        onConfirm = {
                            Log.d("ServiceBookingScreen", "🔥 Confirm button clicked!")
                            Log.d("ServiceBookingScreen", "Event details: ${viewModel.eventDetails.value}")
                            Log.d("ServiceBookingScreen", "Customer info: ${viewModel.customerInfo.value}")
                            viewModel.submitBooking()
                            Log.d("ServiceBookingScreen", "submitBooking() called")
                        },
                        onBack = {
                            Log.d("ServiceBookingScreen", "⬅️ Moving back to step 3")
                            viewModel.previousStep()
                        }
                    )
                }

                // Loading overlay
                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Log.d("ServiceBookingScreen", "⏳ Showing loading overlay")
                        CircularProgressIndicator()
                    }
                }
            }

            // Error message
            errorMessage?.let { message ->
                Log.d("ServiceBookingScreen", "❌ Error message displayed: $message")
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFEBEE)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Error,
                            contentDescription = "Error",
                            tint = Color(0xFFC62828)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = message,
                            color = Color(0xFFC62828)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BookingStepper(
    currentStep: Int,
    modifier: Modifier = Modifier
) {
    val steps = listOf("Event Details", "Customize", "Contact Info", "Review")

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { index, stepName ->
            val stepNumber = index + 1
            val isCompleted = stepNumber < currentStep
            val isCurrent = stepNumber == currentStep

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                // Step Circle
                Surface(
                    shape = RoundedCornerShape(50),
                    color = when {
                        isCompleted -> Color(0xFF4CAF50)
                        isCurrent -> Color(0xFF6200EE)
                        else -> Color.LightGray
                    },
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (isCompleted) "✓" else stepNumber.toString(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))

                // Step Name
                Text(
                    text = stepName,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                    color = if (isCurrent || isCompleted) Color.Black else Color.Gray
                )
            }

            // Connector Line
            if (index < steps.size - 1) {
                HorizontalDivider(
                    modifier = Modifier
                        .weight(0.5f)
                        .padding(horizontal = 4.dp),
                    color = if (stepNumber < currentStep) Color(0xFF4CAF50) else Color.LightGray,
                    thickness = 2.dp
                )
            }
        }
    }
}