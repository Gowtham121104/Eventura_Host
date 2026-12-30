package com.eventura.app.ui.client.review

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.ui.unit.sp
import com.eventura.app.network.RetrofitClient
import coil.compose.AsyncImage
import com.eventura.app.data.models.client.booking.Venue
import com.eventura.app.data.models.client.PackageInclusion
import com.eventura.app.ui.client.dashboard.getSamplePackages
import com.eventura.app.viewmodel.PackageBookingViewModel
import java.text.SimpleDateFormat
import java.util.*

/**
 * Review Booking Screen - Final review before confirming booking
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ReviewBookingScreen(
    packageId: String,
    selectedInclusions: List<PackageInclusion>,
    totalPrice: Double,
    onBackClick: () -> Unit,
    onConfirmBooking: () -> Unit,
    viewModel: PackageBookingViewModel = hiltViewModel()  // ✅ FIXED
) {
    val context = LocalContext.current

    // Look up the package
    val eventPackage = getSamplePackages().find { it.id == packageId } ?: return

    val guestCountFlowValue by viewModel.guestCountFlow.collectAsState()
    val totalPriceFlowValue by viewModel.totalPriceFlow.collectAsState()

    // Collect venues list and selected venue
    val venuesList by viewModel.venuesFlow.collectAsState()
    val selectedVenueOption by viewModel.selectedVenueFlow.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadVenues()
    }

    // Form state variables
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var mobileNumber by remember { mutableStateOf("") }

    // Venue Details State variables
    var venueType by remember { mutableStateOf("Client's Own Venue") }
    var venueName by remember { mutableStateOf("") }
    var venueAddress by remember { mutableStateOf("") }
    var venueCity by remember { mutableStateOf("") }

    var selectedDate by remember { mutableStateOf<Long?>(null) }
    var selectedTime by remember { mutableStateOf("") }
    var selectedVenue by remember { mutableStateOf("") }
    var numberOfGuests by remember { mutableStateOf("") }
    var specialRequirements by remember { mutableStateOf("") }
    var alternateDate by remember { mutableStateOf<Long?>(null) }
    var alternateTime by remember { mutableStateOf("") }
    var howDidYouHear by remember { mutableStateOf("") }

    LaunchedEffect(key1 = totalPrice) {
        val initialGuests = if (totalPrice > 0) (totalPrice / 1000.0).toInt() else 100
        numberOfGuests = initialGuests.toString()
        viewModel.updateGuestCount(initialGuests)
    }

    // Confirmation checkboxes
    var venueDetailsReviewed by remember { mutableStateOf(false) }
    var pricingUnderstood by remember { mutableStateOf(false) }
    var depositTermsAccepted by remember { mutableStateOf(false) }
    var cancellationPolicyAccepted by remember { mutableStateOf(false) }

    var showConfirmDialog by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var activePreviewImageIndex by remember { mutableStateOf<Int?>(null) }
    var activePreviewPhotos by remember { mutableStateOf<List<String>?>(null) }

    // Date picker states
    var showDatePicker by remember { mutableStateOf(false) }
    var showAlternateDatePicker by remember { mutableStateOf(false) }

    // Venue options
    val venueOptions = listOf(
        "Grand Ballroom - Marriott Hotel",
        "Garden Pavilion - Central Park",
        "Celebration Hall - Downtown",
        "Conference Center - Business District",
        "Beach Resort - Coastal Paradise",
        "Rooftop Lounge - City View",
        "Community Hall - Riverside",
        "Luxury Villa - Hill Station"
    )

    // Referral sources
    val referralSources = listOf(
        "Social Media",
        "Google Search",
        "Friend/Family Referral",
        "Previous Event",
        "Advertisement",
        "Website",
        "Other"
    )

    // Dropdown states
    var venueExpanded by remember { mutableStateOf(false) }
    var referralExpanded by remember { mutableStateOf(false) }

    // Form validation
    val isVenueValid = if (venueType == "Organizer Arranged Venue") {
        selectedVenueOption != null
    } else {
        venueName.isNotBlank() && venueAddress.isNotBlank() && venueCity.isNotBlank()
    }

    val isFormValid = fullName.isNotBlank() &&
            email.isNotBlank() &&
            mobileNumber.isNotBlank() &&
            selectedDate != null &&
            selectedTime.isNotBlank() &&
            isVenueValid &&
            numberOfGuests.isNotBlank() && (numberOfGuests.toIntOrNull() ?: 0) > 0 &&
            venueDetailsReviewed &&
            pricingUnderstood &&
            depositTermsAccepted &&
            cancellationPolicyAccepted

    // Observe ViewModel LiveData
    val isLoading by viewModel.isLoading.observeAsState(false)
    val bookingSuccess by viewModel.bookingSuccess.observeAsState(false)
    val errorMessage by viewModel.errorMessage.observeAsState()

    // Handle booking success
    LaunchedEffect(bookingSuccess) {
        if (bookingSuccess) {
            showConfirmDialog = false
            showSuccessDialog = true
            viewModel.resetBooking()
        }
    }

    // Handle error messages
    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.clearError()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Review Booking") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item { Spacer(modifier = Modifier.height(8.dp)) }
                item { PackageSummaryCard(eventPackage = eventPackage) }
                item { SelectedServicesCard(selectedInclusions = selectedInclusions, totalCount = eventPackage.inclusions.size) }

                // Feature 2: Venue Details Section
                item { SectionHeader(title = "Venue Details", isRequired = true) }

                item {
                    var venueTypeExpanded by remember { mutableStateOf(false) }
                    val venueTypes = listOf(
                        "Client's Own Venue",
                        "Organizer Arranged Venue",
                        "Banquet Hall"
                    )
                    ExposedDropdownMenuBox(
                        expanded = venueTypeExpanded,
                        onExpandedChange = { venueTypeExpanded = !venueTypeExpanded }
                    ) {
                        OutlinedTextField(
                            value = venueType,
                            onValueChange = { },
                            label = { Text("Venue Type *") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            readOnly = true,
                            leadingIcon = { Icon(Icons.Filled.Home, contentDescription = null) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = venueTypeExpanded) }
                        )
                        ExposedDropdownMenu(
                            expanded = venueTypeExpanded,
                            onDismissRequest = { venueTypeExpanded = false }
                        ) {
                            venueTypes.forEach { type ->
                                DropdownMenuItem(
                                    text = { Text(type) },
                                    onClick = {
                                        venueType = type
                                        venueTypeExpanded = false
                                        if (type == "Organizer Arranged Venue") {
                                            selectedVenue = "Organizer Arranged"
                                            viewModel.selectVenue(null)
                                        } else {
                                            selectedVenue = "$venueName, $venueAddress, $venueCity"
                                            viewModel.selectVenue(null)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                if (venueType == "Organizer Arranged Venue") {
                    item {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer
                            ),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Please select one of the premium venues arranged by the organizer below:",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }

                    if (venuesList.isEmpty()) {
                        item {
                            Text(
                                text = "Loading available venues...",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(16.dp),
                                color = Color.Gray
                            )
                        }
                    } else {
                        venuesList.forEach { venue ->
                            item {
                                val isSelected = selectedVenueOption?.id == venue.id
                                val cardBorder = if (isSelected) {
                                    Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
                                } else {
                                    Modifier
                                }
                                val cardBg = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                                } else {
                                    MaterialTheme.colorScheme.surface
                                }
                                
                                val photos = venue.allImages()
                                val pagerState = rememberPagerState(pageCount = { photos.size.coerceAtLeast(1) })

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp)
                                        .then(cardBorder)
                                        .clickable {
                                            viewModel.selectVenue(venue)
                                            selectedVenue = "${venue.name}, ${venue.address}, ${venue.city}"
                                        },
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = cardBg),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                                ) {
                                    Column {
                                        // ── Photo Carousel at the top of the selection card ──
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(160.dp)
                                                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                                        ) {
                                            if (photos.isEmpty()) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .background(Color(0xFFEEEEEE)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Place,
                                                        contentDescription = null,
                                                        tint = Color.LightGray,
                                                        modifier = Modifier.size(48.dp)
                                                    )
                                                }
                                            } else {
                                                HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .background(Color(0xFF1E1E1E))
                                                            .clickable {
                                                                activePreviewPhotos = photos
                                                                activePreviewImageIndex = page
                                                            }
                                                    ) {
                                                        AsyncImage(
                                                            model = RetrofitClient.BASE_URL + photos[page],
                                                            contentDescription = "Venue photo ${page + 1}",
                                                            modifier = Modifier.fillMaxSize(),
                                                            contentScale = androidx.compose.ui.layout.ContentScale.Fit
                                                        )
                                                    }
                                                }
                                                // Page indicator dots
                                                if (photos.size > 1) {
                                                    Row(
                                                        modifier = Modifier
                                                            .align(Alignment.BottomCenter)
                                                            .padding(bottom = 8.dp),
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        repeat(photos.size) { index ->
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(if (pagerState.currentPage == index) 8.dp else 5.dp)
                                                                    .clip(androidx.compose.foundation.shape.CircleShape)
                                                                    .background(
                                                                        if (pagerState.currentPage == index) Color.White
                                                                        else Color.White.copy(alpha = 0.5f)
                                                                    )
                                                            )
                                                        }
                                                    }
                                                    // Photo count badge
                                                    Surface(
                                                        modifier = Modifier
                                                            .align(Alignment.TopEnd)
                                                            .padding(8.dp),
                                                        shape = RoundedCornerShape(12.dp),
                                                        color = Color.Black.copy(alpha = 0.6f)
                                                    ) {
                                                        Text(
                                                            text = "${pagerState.currentPage + 1}/${photos.size}",
                                                            color = Color.White,
                                                            fontSize = 11.sp,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        // Details under the Carousel
                                        Row(
                                            modifier = Modifier.padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = venue.name,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        imageVector = Icons.Default.LocationOn,
                                                        contentDescription = null,
                                                        tint = Color.Gray,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Spacer(Modifier.width(4.dp))
                                                    Text(
                                                        text = "${venue.address}, ${venue.city}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = Color.Gray
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(
                                                    text = "₹${venue.amount.toInt()}",
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFFE65100)
                                                )
                                            }
                                            RadioButton(
                                                selected = isSelected,
                                                onClick = {
                                                    viewModel.selectVenue(venue)
                                                    selectedVenue = "${venue.name}, ${venue.address}, ${venue.city}"
                                                },
                                                colors = RadioButtonDefaults.colors(selectedColor = Color(0xFFE65100))
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    item {
                        OutlinedTextField(
                            value = venueName,
                            onValueChange = {
                                venueName = it
                                selectedVenue = "$venueName, $venueAddress, $venueCity"
                            },
                            label = { Text("Venue Name *") },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = { Icon(Icons.Filled.Place, contentDescription = null) },
                            singleLine = true
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = venueAddress,
                            onValueChange = {
                                venueAddress = it
                                selectedVenue = "$venueName, $venueAddress, $venueCity"
                            },
                            label = { Text("Full Venue Address *") },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = { Icon(Icons.Filled.LocationOn, contentDescription = null) },
                            singleLine = false,
                            maxLines = 3
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = venueCity,
                            onValueChange = {
                                venueCity = it
                                selectedVenue = "$venueName, $venueAddress, $venueCity"
                            },
                            label = { Text("City / Area *") },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = { Icon(Icons.Filled.LocationCity, contentDescription = null) },
                            singleLine = true
                        )
                    }
                }

                item { SectionHeader(title = "Personal Information", isRequired = true) }

                item {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Full Name *") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                        singleLine = true
                    )
                }

                item {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address *") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true
                    )
                }

                item {
                    OutlinedTextField(
                        value = mobileNumber,
                        onValueChange = { mobileNumber = it },
                        label = { Text("Mobile Number *") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true
                    )
                }

                item {
                    OutlinedTextField(
                        value = numberOfGuests,
                        onValueChange = {
                            numberOfGuests = it
                            val count = it.toIntOrNull() ?: 0
                            viewModel.updateGuestCount(count)
                        },
                        label = { Text("Number of Guests *") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Filled.People, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }

                item { SectionHeader(title = "Event Details", isRequired = true) }

                item {
                    OutlinedTextField(
                        value = selectedDate?.let {
                            SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(it))
                        } ?: "",
                        onValueChange = { },
                        label = { Text("Preferred Date *") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Filled.CalendarToday, contentDescription = null) },
                        readOnly = true,
                        trailingIcon = {
                            IconButton(onClick = { showDatePicker = true }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Select date")
                            }
                        }
                    )
                }

                item {
                    OutlinedTextField(
                        value = selectedTime,
                        onValueChange = { selectedTime = it },
                        label = { Text("Preferred Time *") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Filled.AccessTime, contentDescription = null) },
                        placeholder = { Text("HH:MM") },
                        singleLine = true
                    )
                }

                item { SectionHeader(title = "Additional Details (Optional)", isRequired = false) }

                item {
                    OutlinedTextField(
                        value = specialRequirements,
                        onValueChange = { specialRequirements = it },
                        label = { Text("Special Requirements or Requests") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Filled.Notes, contentDescription = null) },
                        minLines = 3,
                        maxLines = 5,
                        placeholder = { Text("Any dietary restrictions, accessibility needs, etc.") }
                    )
                }

                item {
                    Text(
                        text = "Alternate Date & Time (if preferred date unavailable)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                item {
                    OutlinedTextField(
                        value = alternateDate?.let {
                            SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(it))
                        } ?: "",
                        onValueChange = { },
                        label = { Text("Alternate Date") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Filled.CalendarToday, contentDescription = null) },
                        readOnly = true,
                        trailingIcon = {
                            IconButton(onClick = { showAlternateDatePicker = true }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Select alternate date")
                            }
                        }
                    )
                }

                item {
                    OutlinedTextField(
                        value = alternateTime,
                        onValueChange = { alternateTime = it },
                        label = { Text("Alternate Time") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Filled.AccessTime, contentDescription = null) },
                        placeholder = { Text("HH:MM") },
                        singleLine = true
                    )
                }

                item {
                    ExposedDropdownMenuBox(
                        expanded = referralExpanded,
                        onExpandedChange = { referralExpanded = !referralExpanded }
                    ) {
                        OutlinedTextField(
                            value = howDidYouHear,
                            onValueChange = { },
                            label = { Text("How did you hear about us?") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),  // ✅ FIXED - Separate lines
                            readOnly = true,
                            leadingIcon = { Icon(Icons.Filled.Info, contentDescription = null) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = referralExpanded) }
                        )
                        ExposedDropdownMenu(
                            expanded = referralExpanded,
                            onDismissRequest = { referralExpanded = false }
                        ) {
                            referralSources.forEach { source ->
                                DropdownMenuItem(
                                    text = { Text(source) },
                                    onClick = {
                                        howDidYouHear = source
                                        referralExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                item { SectionHeader(title = "Terms & Confirmations", isRequired = true) }

                item {
                    ConfirmationCheckbox(
                        checked = venueDetailsReviewed,
                        onCheckedChange = { venueDetailsReviewed = it },
                        text = "I have reviewed the venue details (capacity, amenities, location)"
                    )
                }

                item {
                    ConfirmationCheckbox(
                        checked = pricingUnderstood,
                        onCheckedChange = { pricingUnderstood = it },
                        text = "I understand the pricing and what's included in this package"
                    )
                }

                item {
                    ConfirmationCheckbox(
                        checked = depositTermsAccepted,
                        onCheckedChange = { depositTermsAccepted = it },
                        text = "I accept the deposit and payment terms (25% advance required)"
                    )
                }

                item {
                    ConfirmationCheckbox(
                        checked = cancellationPolicyAccepted,
                        onCheckedChange = { cancellationPolicyAccepted = it },
                        text = "I acknowledge the cancellation policy (refund terms apply)"
                    )
                }

                item { PriceBreakdownCard(totalPrice = totalPriceFlowValue, selectedInclusions = selectedInclusions) }
                item { PaymentTermsCard(totalPrice = totalPriceFlowValue) }
                item { TermsCard() }

                item {
                    if (!isFormValid) {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Warning,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Please fill all required fields and accept the terms to proceed",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(100.dp)) }
            }

            ConfirmBookingSection(
                totalPrice = totalPriceFlowValue,
                onConfirmClick = {
                    if (isFormValid) {
                        showConfirmDialog = true
                    }
                },
                isEnabled = isFormValid
            )
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismiss = { showDatePicker = false },
            onDateSelected = { date ->
                selectedDate = date
                showDatePicker = false
            }
        )
    }

    if (showAlternateDatePicker) {
        DatePickerDialog(
            onDismiss = { showAlternateDatePicker = false },
            onDateSelected = { date ->
                alternateDate = date
                showAlternateDatePicker = false
            }
        )
    }

     if (showConfirmDialog) {
         ConfirmBookingDialog(
             totalPrice = totalPriceFlowValue,
             bookingDetails = mapOf(
                 "Name" to fullName,
                 "Email" to email,
                 "Mobile" to mobileNumber,
                 "Date" to (selectedDate?.let {
                     SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(it))
                 } ?: ""),
                 "Time" to selectedTime,
                 "Venue Type" to venueType,
                 "Venue" to (if (venueType == "Organizer Arranged Venue") (selectedVenueOption?.name ?: "Organizer Arranged") else "$venueName, $venueCity"),
                 "Guests" to numberOfGuests
             ),
             onDismiss = { showConfirmDialog = false },
             onConfirm = {
                 val eventDate = selectedDate?.let {
                     SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(it))
                 } ?: ""

                 viewModel.submitPackageBookingFromReview(
                     packageId = packageId,
                     packageName = eventPackage.name,
                     vendorId = eventPackage.vendorId,
                     vendorName = eventPackage.vendorName,
                     clientName = fullName,
                     clientEmail = email,
                     clientPhone = mobileNumber,
                     eventDate = eventDate,
                     eventTime = selectedTime,
                     venue = selectedVenue,
                     guestCount = numberOfGuests.toIntOrNull() ?: 0,
                     specialRequirements = specialRequirements,
                     totalAmount = totalPriceFlowValue,
                     selectedServices = selectedInclusions.map { it.name },
                     venueName = if (venueType == "Organizer Arranged Venue") selectedVenueOption?.name else venueName,
                     venueAddress = if (venueType == "Organizer Arranged Venue") selectedVenueOption?.address else venueAddress,
                     venueCity = if (venueType == "Organizer Arranged Venue") selectedVenueOption?.city else venueCity,
                     venueType = venueType,
                     numberOfGuests = numberOfGuests.toIntOrNull() ?: 0
                 )
             },
            isLoading = isLoading
        )
    }

    if (showSuccessDialog) {
        BookingSuccessDialog(
            bookingReference = "PKG-${System.currentTimeMillis() / 1000}",
            onDismiss = {
                showSuccessDialog = false
                onConfirmBooking()
            }
        )
    }

    if (activePreviewImageIndex != null && activePreviewPhotos != null) {
        FullscreenImagePreviewDialog(
            photos = activePreviewPhotos!!,
            initialPage = activePreviewImageIndex!!,
            onDismiss = {
                activePreviewImageIndex = null
                activePreviewPhotos = null
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FullscreenImagePreviewDialog(
    photos: List<String>,
    initialPage: Int,
    onDismiss: () -> Unit
) {
    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { photos.size })
    Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.95f))
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = RetrofitClient.BASE_URL + photos[page],
                        contentDescription = "Fullscreen preview venue photo ${page + 1}",
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight()
                            .clickable { onDismiss() },
                        contentScale = androidx.compose.ui.layout.ContentScale.Fit
                    )
                }
            }

            if (photos.size > 1) {
                Text(
                    text = "${pagerState.currentPage + 1} / ${photos.size}",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(top = 20.dp)
                        .align(Alignment.TopCenter)
                )
            }

            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(16.dp)
                    .align(Alignment.TopEnd)
                    .background(Color.Black.copy(alpha = 0.6f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    tint = Color.White
                )
            }
        }
    }
}

// ALL THE @Composable HELPER FUNCTIONS BELOW (same as before)

@Composable
private fun SectionHeader(title: String, isRequired: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
        Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        if (isRequired) {
            Text(text = " *", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun ConfirmationCheckbox(checked: Boolean, onCheckedChange: (Boolean) -> Unit, text: String) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Text(text = text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(start = 8.dp, top = 12.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DatePickerDialog(onDismiss: () -> Unit, onDateSelected: (Long) -> Unit) {
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = System.currentTimeMillis())
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = { datePickerState.selectedDateMillis?.let { onDateSelected(it) } }) { Text("OK") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    ) {
        DatePicker(state = datePickerState)
    }
}

@Composable
private fun PackageSummaryCard(eventPackage: com.eventura.app.data.models.client.EventPackage) {
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = "Package Details", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                    Text(text = eventPackage.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f))
            Spacer(modifier = Modifier.height(12.dp))
            InfoRow(icon = Icons.Filled.Category, label = "Event Type", value = eventPackage.eventType.displayName)
            InfoRow(icon = Icons.Filled.Star, label = "Rating", value = "${eventPackage.rating} (${eventPackage.reviewCount} reviews)")
        }
    }
}

@Composable
private fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = "$label: ", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SelectedServicesCard(selectedInclusions: List<PackageInclusion>, totalCount: Int) {
    Card(shape = RoundedCornerShape(16.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Selected Services", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                    Text(text = "${selectedInclusions.size} of $totalCount", modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            selectedInclusions.forEach { inclusion ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.Top) {
                    Icon(imageVector = Icons.Filled.CheckCircle, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = inclusion.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text(text = inclusion.description, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
                }
            }
        }
    }
}

@Composable
private fun PriceBreakdownCard(totalPrice: Double, selectedInclusions: List<PackageInclusion>) {
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBE6))) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Price Breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            val servicesCost = totalPrice * 0.85
            val taxes = totalPrice * 0.10
            val serviceCharges = totalPrice * 0.05
            PriceRow(label = "Selected Services (${selectedInclusions.size})", amount = servicesCost)
            PriceRow(label = "Taxes (GST 10%)", amount = taxes)
            PriceRow(label = "Service Charges (5%)", amount = serviceCharges)
            Spacer(modifier = Modifier.height(8.dp))
            Divider()
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "Total Amount", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(text = "₹${totalPrice.toInt()}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun PriceRow(label: String, amount: Double) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF666666))
        Text(text = "₹${amount.toInt()}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun PaymentTermsCard(totalPrice: Double) {
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Filled.Payment, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Payment Terms", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(12.dp))
            PaymentTermItem("25% Advance", "₹${(totalPrice * 0.25).toInt()}", "At booking")
            PaymentTermItem("50% Before Event", "₹${(totalPrice * 0.50).toInt()}", "7 days before")
            PaymentTermItem("25% After Event", "₹${(totalPrice * 0.25).toInt()}", "Within 3 days")
        }
    }
}

@Composable
private fun PaymentTermItem(stage: String, amount: String, timing: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Column {
            Text(text = stage, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text(text = timing, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        }
        Text(text = amount, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
    }
}

@Composable
private fun TermsCard() {
    Card(shape = RoundedCornerShape(16.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Important Information", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            TermItem("✓ Minimum 30 days advance booking recommended")
            TermItem("✓ Full refund if cancelled 15+ days before event")
            TermItem("✓ 50% refund if cancelled 7-14 days before event")
            TermItem("✓ No refund if cancelled within 7 days")
            TermItem("✓ Prices may vary based on actual requirements")
        }
    }
}

@Composable
private fun TermItem(text: String) {
    Text(text = text, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 4.dp), color = Color(0xFF666666))
}

@Composable
private fun ConfirmBookingSection(totalPrice: Double, onConfirmClick: () -> Unit, isEnabled: Boolean = true) {
    Surface(modifier = Modifier.fillMaxWidth(), shadowElevation = 8.dp, color = Color.White) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(text = "Total Amount", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                    Text(text = "₹${totalPrice.toInt()}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "Pay Now", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Text(text = "₹${(totalPrice * 0.25).toInt()}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color(0xFF4CAF50))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onConfirmClick, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(12.dp), enabled = isEnabled) {
                Icon(imageVector = Icons.Filled.CheckCircle, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Confirm Booking", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ConfirmBookingDialog(
    totalPrice: Double,
    bookingDetails: Map<String, String>,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    isLoading: Boolean = false
) {
    Dialog(onDismissRequest = { if (!isLoading) onDismiss() }) {  // ✅ FIXED
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = "Processing your booking...", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                } else {
                    Icon(imageVector = Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = "Confirm Your Booking?", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))
                    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        bookingDetails.forEach { (key, value) ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(text = "$key:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                Text(text = value, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = "You need to pay ₹${(totalPrice * 0.25).toInt()} (25% advance) to confirm this booking.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Cancel") }
                        Button(onClick = onConfirm, modifier = Modifier.weight(1f)) { Text("Confirm") }
                    }
                }
            }
        }
    }
}

@Composable
private fun BookingSuccessDialog(bookingReference: String, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(imageVector = Icons.Filled.CheckCircle, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(64.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = "Booking Confirmed!", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                if (bookingReference.isNotBlank()) {
                    Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                        Text(text = "Ref: $bookingReference", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
                Text(text = "Your booking has been confirmed. You will receive a confirmation email shortly with all the details.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                Spacer(modifier = Modifier.height(24.dp))
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text("Back to Dashboard") }
            }
        }
    }
}