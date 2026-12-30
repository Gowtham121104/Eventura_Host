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
import com.eventura.app.viewmodel.PackageBookingViewModel

@OptIn(ExperimentalMaterial3Api::class)
class PackageBookingActivity : ComponentActivity() {

    private val viewModel: PackageBookingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Get data from intent
        val packageId = intent.getStringExtra("package_id") ?: ""
        val packageName = intent.getStringExtra("package_name") ?: ""
        val vendorId = intent.getStringExtra("vendor_id") ?: ""
        val vendorName = intent.getStringExtra("vendor_name") ?: ""
        val basePrice = intent.getDoubleExtra("base_price", 0.0)

        Log.d("PackageBookingActivity", "🔥 onCreate called")
        Log.d("PackageBookingActivity", "packageId: $packageId, packageName: $packageName")
        Log.d("PackageBookingActivity", "vendorId: $vendorId, vendorName: $vendorName")
        Log.d("PackageBookingActivity", "basePrice: $basePrice")

        // Initialize ViewModel
        viewModel.initializeBooking(
            packageId = packageId,
            packageName = packageName,
            vendorId = vendorId,
            vendorName = vendorName,
            basePrice = basePrice
        )

        setContent {
            EventuraTheme {
                PackageBookingScreen(
                    viewModel = viewModel,
                    onBackClick = { handleBackPress() },
                    onBookingSuccess = { handleBookingSuccess() }
                )
            }
        }
    }

    private fun handleBackPress() {
        val currentStep = viewModel.currentStep.value ?: 1
        if (currentStep > 1) {
            viewModel.previousStep()
        } else {
            finish()
        }
    }

    private fun handleBookingSuccess() {
        Toast.makeText(this, "Package booking submitted successfully!", Toast.LENGTH_LONG).show()
        finish()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PackageBookingScreen(
    viewModel: PackageBookingViewModel,
    onBackClick: () -> Unit,
    onBookingSuccess: () -> Unit
) {
    val currentStep by viewModel.currentStep.observeAsState(1)
    val packageNameState by viewModel.packageName.observeAsState()
    val vendorNameState by viewModel.vendorName.observeAsState()
    val packageName = packageNameState ?: "Package"
    val vendorName = vendorNameState ?: "Vendor"
    val isLoading by viewModel.isLoading.observeAsState(false)
    val bookingSuccess by viewModel.bookingSuccess.observeAsState(false)
    val errorMessage by viewModel.errorMessage.observeAsState()

    // Handle booking success
    LaunchedEffect(bookingSuccess) {
        if (bookingSuccess) {
            onBookingSuccess()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Book Package", fontWeight = FontWeight.Bold)
                        Text(
                            text = "$packageName - $vendorName",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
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
                        onNext = { viewModel.nextStep() }
                    )
                    2 -> CustomizationScreen(
                        viewModel = viewModel,
                        onNext = { viewModel.nextStep() },
                        onBack = { viewModel.previousStep() }
                    )
                    3 -> ContactInfoScreen(
                        viewModel = viewModel,
                        onNext = { viewModel.nextStep() },
                        onBack = { viewModel.previousStep() }
                    )
                    4 -> ReviewScreen(
                        viewModel = viewModel,
                        onConfirm = {
                            viewModel.submitBooking()
                        },
                        onBack = { viewModel.previousStep() }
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
                        CircularProgressIndicator()
                    }
                }
            }

            // Error message
            errorMessage?.let { message ->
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