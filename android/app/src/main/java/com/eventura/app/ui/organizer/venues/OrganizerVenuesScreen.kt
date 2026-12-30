package com.eventura.app.ui.organizer.venues

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.eventura.app.data.models.client.booking.Venue
import com.eventura.app.network.RetrofitClient
import com.eventura.app.viewmodel.PackageBookingViewModel
import java.io.ByteArrayOutputStream
import java.io.InputStream

// Compress + convert Uri to base64 string
private fun uriToBase64(context: Context, uri: Uri): String? {
    return try {
        val stream: InputStream? = context.contentResolver.openInputStream(uri)
        val bitmap = BitmapFactory.decodeStream(stream)
        stream?.close()
        val out = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 75, out)
        Base64.encodeToString(out.toByteArray(), Base64.DEFAULT)
    } catch (e: Exception) {
        null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrganizerVenuesScreen(
    onBackClick: () -> Unit,
    viewModel: PackageBookingViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val venuesList by viewModel.venuesFlow.collectAsState()
    val isLoading by viewModel.isLoading.observeAsState(false)
    val errorMessage by viewModel.errorMessage.observeAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var venueToDelete by remember { mutableStateOf<Venue?>(null) }
    var venueToEdit   by remember { mutableStateOf<Venue?>(null) }
    var activePreviewImageUrl by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) { viewModel.loadVenues() }

    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.clearError()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Venues Management", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFE65100),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = Color(0xFFE65100),
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Venue")
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF5F5F5))
        ) {
            when {
                isLoading && venuesList.isEmpty() -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = Color(0xFFE65100)
                    )
                }
                venuesList.isEmpty() -> EmptyVenuesState()
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(venuesList) { venue ->
                            VenueCard(
                                venue = venue,
                                onEdit = { venueToEdit = venue },
                                onDelete = { venueToDelete = venue },
                                onImageClick = { url -> activePreviewImageUrl = url }
                            )
                        }
                    }
                }
            }
        }
    }

    // ── Add Venue Dialog ──────────────────────────────────────────────────────
    if (showAddDialog) {
        AddVenueDialog(
            context = context,
            isLoading = isLoading,
            onDismiss = { showAddDialog = false },
            onSave = { name, address, city, amount, images ->
                viewModel.addVenue(name, address, city, amount, images) {
                    Toast.makeText(context, "Venue added successfully!", Toast.LENGTH_SHORT).show()
                    showAddDialog = false
                }
            }
        )
    }

    // ── Edit Venue Dialog ──────────────────────────────────────────────────────
    venueToEdit?.let { venue ->
        EditVenueDialog(
            context = context,
            venue = venue,
            isLoading = isLoading,
            onDismiss = { venueToEdit = null },
            onSave = { name, address, city, amount, deletedImages, newImages ->
                viewModel.editVenue(venue.id, name, address, city, amount, deletedImages, newImages) {
                    Toast.makeText(context, "Venue updated successfully!", Toast.LENGTH_SHORT).show()
                    venueToEdit = null
                }
            }
        )
    }

    // ── Delete Confirmation ───────────────────────────────────────────────────
    venueToDelete?.let { venue ->
        AlertDialog(
            onDismissRequest = { venueToDelete = null },
            title = { Text("Delete Venue") },
            text = { Text("Are you sure you want to delete '${venue.name}'? This cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteVenue(venue.id) {
                            Toast.makeText(context, "Venue deleted.", Toast.LENGTH_SHORT).show()
                            venueToDelete = null
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { venueToDelete = null }) { Text("Cancel") }
            }
        )
    }

    // ── Fullscreen Image Preview Dialog ───────────────────────────────────────
    activePreviewImageUrl?.let { url ->
        FullscreenImagePreviewDialog(
            imageUrl = url,
            onDismiss = { activePreviewImageUrl = null }
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Venue Card with photo carousel
// ─────────────────────────────────────────────────────────────────────────────
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun VenueCard(venue: Venue, onEdit: () -> Unit, onDelete: () -> Unit, onImageClick: (String) -> Unit) {
    val photos = venue.allImages()
    val pagerState = rememberPagerState(pageCount = { photos.size.coerceAtLeast(1) })
    var loadError by remember { mutableStateOf<String?>(null) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column {
            // ── Photo carousel ──
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            ) {
                if (photos.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFFEEEEEE)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Place,
                            contentDescription = null,
                            tint = Color.LightGray,
                            modifier = Modifier.size(64.dp)
                        )
                    }
                } else {
                    HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFF1E1E1E))
                                .clickable { onImageClick(RetrofitClient.BASE_URL + photos[page]) }
                        ) {
                            AsyncImage(
                                model = RetrofitClient.BASE_URL + photos[page],
                                contentDescription = "Venue photo ${page + 1}",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit,
                                onError = { errorState ->
                                    val exception = errorState.result.throwable
                                    loadError = exception.localizedMessage ?: "Unknown load error"
                                    android.util.Log.e("CoilError", "Error loading image: ${RetrofitClient.BASE_URL + photos[page]}", exception)
                                }
                            )

                            loadError?.let { err ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.75f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    androidx.compose.ui.text.style.TextAlign
                                    Text(
                                        text = "Image Error:\n$err\n\nURL:\n${RetrofitClient.BASE_URL + photos[page]}",
                                        color = Color.Red,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        lineHeight = 14.sp,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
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
                                        .clip(CircleShape)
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
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // ── Venue details ──
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = venue.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(2.dp))
                        Text(
                            text = "${venue.address}, ${venue.city}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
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
                IconButton(onClick = onEdit) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Edit",
                        tint = Color(0xFFE65100)
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Add Venue Dialog with multi-image picker
// ─────────────────────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddVenueDialog(
    context: Context,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Double, List<String>) -> Unit
) {
    var name    by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var city    by remember { mutableStateOf("") }
    var amount  by remember { mutableStateOf("") }
    var selectedUris by remember { mutableStateOf<List<Uri>>(emptyList()) }

    // Multi-image picker launcher
    val pickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        selectedUris = (selectedUris + uris).take(6) // max 6 photos
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    "Add New Venue",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE65100)
                )

                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Venue Name *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = address, onValueChange = { address = it },
                    label = { Text("Full Address *") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = city, onValueChange = { city = it },
                    label = { Text("City / Area *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = amount, onValueChange = { amount = it },
                    label = { Text("Booking Amount (₹) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // ── Photo picker section ──
                Text("Photos (up to 6)", style = MaterialTheme.typography.labelLarge, color = Color.DarkGray)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(selectedUris) { index, uri ->
                        Box(modifier = Modifier.size(80.dp)) {
                            AsyncImage(
                                model = uri,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(RoundedCornerShape(10.dp)),
                                contentScale = ContentScale.Crop
                            )
                            // Remove button
                            IconButton(
                                onClick = { selectedUris = selectedUris.toMutableList().also { it.removeAt(index) } },
                                modifier = Modifier
                                    .size(22.dp)
                                    .align(Alignment.TopEnd)
                                    .background(Color.Red.copy(alpha = 0.85f), CircleShape)
                            ) {
                                Icon(Icons.Default.Close, null, tint = Color.White, modifier = Modifier.size(12.dp))
                            }
                        }
                    }
                    // Add photo button
                    if (selectedUris.size < 6) {
                        item {
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(2.dp, Color(0xFFE65100), RoundedCornerShape(10.dp))
                                    .clickable { pickerLauncher.launch("image/*") },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.AddPhotoAlternate, null, tint = Color(0xFFE65100), modifier = Modifier.size(28.dp))
                                    Text("Add", fontSize = 11.sp, color = Color(0xFFE65100))
                                }
                            }
                        }
                    }
                }
                if (selectedUris.isEmpty()) {
                    Text(
                        "Tap + to add venue photos",
                        fontSize = 12.sp, color = Color.Gray,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }

                // ── Buttons ──
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) { Text("Cancel") }

                    Button(
                        onClick = {
                            val amt = amount.toDoubleOrNull()
                            if (name.isBlank() || address.isBlank() || city.isBlank() || amt == null) {
                                Toast.makeText(context, "Please fill all required fields", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            // Convert selected URIs to base64
                            val base64Images = selectedUris.mapNotNull { uri ->
                                uriToBase64(context, uri)
                            }
                            onSave(name.trim(), address.trim(), city.trim(), amt, base64Images)
                        },
                        enabled = !isLoading,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100)),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Save")
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Empty state
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun EmptyVenuesState() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.Place, null,
            modifier = Modifier.size(80.dp), tint = Color.LightGray
        )
        Spacer(Modifier.height(16.dp))
        Text("No Venues Added", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
        Spacer(Modifier.height(8.dp))
        Text("Tap the '+' button to add your first venue", fontSize = 14.sp, color = Color.Gray)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditVenueDialog(
    context: Context,
    venue: Venue,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Double, List<String>, List<String>) -> Unit
) {
    var name    by remember { mutableStateOf(venue.name) }
    var address by remember { mutableStateOf(venue.address) }
    var city    by remember { mutableStateOf(venue.city) }
    var amount  by remember { mutableStateOf(venue.amount.toString()) }

    // List of existing image paths, and a track of which ones are deleted
    val existingImages = remember { mutableStateListOf<String>().apply { addAll(venue.allImages()) } }
    val deletedImages = remember { mutableStateListOf<String>() }

    // List of new base64 images to upload
    val newSelectedUris = remember { mutableStateListOf<Uri>() }

    val pickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        val remainingSpace = 6 - (existingImages.size - deletedImages.size)
        if (remainingSpace > 0) {
            newSelectedUris.addAll(uris.take(remainingSpace))
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(androidx.compose.foundation.rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    "Edit Venue",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE65100)
                )

                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Venue Name *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = address, onValueChange = { address = it },
                    label = { Text("Full Address *") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = city, onValueChange = { city = it },
                    label = { Text("City / Area *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = amount, onValueChange = { amount = it },
                    label = { Text("Booking Amount (₹) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // ── Existing Photos Row ──
                val visibleExistingImages = existingImages.filter { it !in deletedImages }
                if (visibleExistingImages.isNotEmpty()) {
                    Text("Existing Photos", style = MaterialTheme.typography.labelLarge, color = Color.DarkGray)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(existingImages) { path ->
                            if (path !in deletedImages) {
                                Box(modifier = Modifier.size(80.dp)) {
                                    AsyncImage(
                                        model = RetrofitClient.BASE_URL + path,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(80.dp)
                                            .clip(RoundedCornerShape(10.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                    // Delete existing image button
                                    IconButton(
                                        onClick = { deletedImages.add(path) },
                                        modifier = Modifier
                                            .size(22.dp)
                                            .align(Alignment.TopEnd)
                                            .background(Color.Red.copy(alpha = 0.85f), CircleShape)
                                    ) {
                                        Icon(Icons.Default.Close, null, tint = Color.White, modifier = Modifier.size(12.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                // ── New Selected Photos Row ──
                val totalVisiblePhotos = visibleExistingImages.size + newSelectedUris.size
                Text("New Photos to Add (Total max 6)", style = MaterialTheme.typography.labelLarge, color = Color.DarkGray)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(newSelectedUris) { index, uri ->
                        Box(modifier = Modifier.size(80.dp)) {
                            AsyncImage(
                                model = uri,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(RoundedCornerShape(10.dp)),
                                contentScale = ContentScale.Crop
                            )
                            IconButton(
                                onClick = { newSelectedUris.removeAt(index) },
                                modifier = Modifier
                                    .size(22.dp)
                                    .align(Alignment.TopEnd)
                                    .background(Color.Red.copy(alpha = 0.85f), CircleShape)
                            ) {
                                Icon(Icons.Default.Close, null, tint = Color.White, modifier = Modifier.size(12.dp))
                            }
                        }
                    }
                    if (totalVisiblePhotos < 6) {
                        item {
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(2.dp, Color(0xFFE65100), RoundedCornerShape(10.dp))
                                    .clickable { pickerLauncher.launch("image/*") },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.AddPhotoAlternate, null, tint = Color(0xFFE65100), modifier = Modifier.size(28.dp))
                                    Text("Add", fontSize = 11.sp, color = Color(0xFFE65100))
                                }
                            }
                        }
                    }
                }

                // ── Buttons ──
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) { Text("Cancel") }

                    Button(
                        onClick = {
                            val amt = amount.toDoubleOrNull()
                            if (name.isBlank() || address.isBlank() || city.isBlank() || amt == null) {
                                Toast.makeText(context, "Please fill all required fields", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            val base64NewImages = newSelectedUris.mapNotNull { uri ->
                                uriToBase64(context, uri)
                            }
                            onSave(
                                name.trim(),
                                address.trim(),
                                city.trim(),
                                amt,
                                deletedImages.toList(),
                                base64NewImages
                            )
                        },
                        enabled = !isLoading,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100)),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Save")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FullscreenImagePreviewDialog(
    imageUrl: String,
    onDismiss: () -> Unit
) {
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
                .clickable { onDismiss() }
        ) {
            AsyncImage(
                model = imageUrl,
                contentDescription = "Fullscreen preview",
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .align(Alignment.Center),
                contentScale = ContentScale.Fit
            )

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

