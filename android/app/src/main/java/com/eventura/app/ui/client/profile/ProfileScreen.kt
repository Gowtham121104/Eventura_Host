package com.eventura.app.ui.client.profile

import android.content.Context
import android.net.Uri
import androidx.hilt.navigation.compose.hiltViewModel
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import com.eventura.app.data.models.client.UpcomingEventData
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import com.eventura.app.ui.client.profile.AccountSettingsActivity
import androidx.compose.material3.*
import androidx.compose.runtime.*
import android.content.Intent
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.navigation.NavHostController  // ✅ ADD THIS IMPORT
import coil.compose.AsyncImage
import com.eventura.app.data.models.client.*
import com.eventura.app.viewmodel.ProfileViewModel
import com.eventura.app.network.RetrofitClient
import java.io.File
import java.util.Date

@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    userProfile: UserProfile,
    isDarkMode: Boolean = false,
    onThemeChange: (Boolean) -> Unit = {},
    onLogout: () -> Unit = {},
    navController: NavHostController? = null
) {
    val context = LocalContext.current
    val viewModel: ProfileViewModel = hiltViewModel()

    // ✅ COLLECT STATE HERE (at the top level of ProfileScreen)
    val bookingStats by viewModel.bookingStats.collectAsState()
    val upcomingEvents by viewModel.upcomingEvents.collectAsState()  // ✅ ADD THIS HERE

    var showEditDialog by remember { mutableStateOf(false) }
    var showImagePicker by remember { mutableStateOf(false) }
    var showChangePasswordDialog by remember { mutableStateOf(false) }

    // Observe profile data
    val profileData by viewModel.profileData.observeAsState()
    val isLoading by viewModel.isLoading.observeAsState(false)
    val errorMessage by viewModel.errorMessage.observeAsState()

    // Set when a load attempt failed with no data to show. Without this the
    // header stayed on "Loading…" forever after a 401/network error.
    var loadFailed by remember { mutableStateOf(false) }

    // ✅ ADD THIS - Load profile AND stats on first composition
    LaunchedEffect(Unit) {
        viewModel.loadProfile()
        viewModel.loadBookingStats()
        viewModel.loadUpcomingEvents()  // ✅ ADD THIS LINE
    }

    // Image picker launcher
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            viewModel.uploadProfileImage(context, it)
        }
    }

    // Camera launcher
    var capturedImageUri by remember { mutableStateOf<Uri?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            capturedImageUri?.let { uri ->
                viewModel.uploadProfileImage(context, uri)
            }
        }
    }

    // Show error if any
    errorMessage?.let { error ->
        LaunchedEffect(error) {
            if (profileData == null) loadFailed = true
            Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
            viewModel.clearError()
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(if (isDarkMode) Color(0xFF121212) else Color(0xFFF5F5F5)),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        // Loading indicator
        if (isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }

        // Load failed with nothing to show — offer a retry instead of an
        // endless "Loading…" header.
        if (loadFailed && profileData == null && !isLoading) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDarkMode) Color(0xFF1E1E1E) else Color.White
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "⚠️",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Couldn't load your profile",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDarkMode) Color.White else Color.Black
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Check your connection and try again.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isDarkMode) Color.LightGray else Color.Gray
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = {
                            loadFailed = false
                            viewModel.loadProfile()
                        }) {
                            Text("Try Again")
                        }
                    }
                }
            }
        }

        // Profile Header
        item {
            EnhancedProfileHeader(
                userName = profileData?.name ?: if (isLoading) "Loading..." else "—",
                userEmail = profileData?.email ?: if (isLoading) "Loading..." else "—",
                userPhone = profileData?.phone ?: if (isLoading) "Loading..." else "—",
                profileImageUrl = profileData?.profile_image ?: "",
                isDarkMode = isDarkMode,
                onEditClick = { showEditDialog = true },
                onImageClick = { showImagePicker = true }
            )
        }

        // My Events Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clickable {
                        navController?.navigate("my_events")
                    },
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDarkMode) Color(0xFF1E1E1E) else Color.White
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Event,
                            contentDescription = null,
                            modifier = Modifier.size(32.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                text = "My Events",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isDarkMode) Color.White else Color.Black
                            )
                            Text(
                                text = "View your booking status",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color.Gray
                    )
                }
            }
        }

        // Stats Cards
        item {
            ProfileStatsCard(
                bookingStats = bookingStats,
                isDarkMode = isDarkMode
            )
        }

        // Account Information
        item {
            AccountInfoSection(
                userName = profileData?.name,
                userEmail = profileData?.email,
                userPhone = profileData?.phone,
                isDarkMode = isDarkMode
            )
        }

        // Theme Settings
        item {
            SettingsCard(
                title = "Theme Settings",
                icon = Icons.Filled.Palette,
                isDarkMode = isDarkMode
            ) {
                ThemeSettingsContent(
                    isDarkMode = isDarkMode,
                    onDarkModeChange = onThemeChange
                )
            }
        }

        // Account Settings
        // Account Settings
        item {
            SettingsCard(
                title = "Account Settings",
                icon = Icons.Filled.Settings,
                isDarkMode = isDarkMode
            ) {
                AccountSettingsContent(
                    isDarkMode = isDarkMode,
                    onChangePasswordClick = {
                        showChangePasswordDialog = true
                    },
                    onAppSettingsClick = {  // ✅ RENAMED
                        val intent = Intent(context, AccountSettingsActivity::class.java)
                        context.startActivity(intent)
                    }
                )
            }
        }

        // ✅ Upcoming Events Section (with real data)
        if (upcomingEvents.isNotEmpty()) {
            item {
                UpcomingEventsSection(
                    events = upcomingEvents,
                    isDarkMode = isDarkMode
                )
            }
        }

        // ❌ REMOVED CompletedEventsSection for now

        // Logout Button
        item {
            LogoutButton(
                onLogout = onLogout,
                isDarkMode = isDarkMode
            )
        }
    }

    // Edit Profile Dialog
    if (showEditDialog) {
        EditProfileDialog(
            currentName = profileData?.name ?: "",
            currentEmail = profileData?.email ?: "",
            currentPhone = profileData?.phone ?: "",
            onDismiss = { showEditDialog = false },
            onSave = { name, email, phone ->
                // ✅ ACTUALLY UPDATE THE PROFILE IN DATABASE
                viewModel.updateProfile(name, email, phone)
                showEditDialog = false
            }
        )
    }

    // Image Picker Dialog
    if (showImagePicker) {
        ImagePickerDialog(
            onDismiss = { showImagePicker = false },
            onCameraClick = {
                showImagePicker = false
                val photoFile = File(
                    context.cacheDir,
                    "profile_${System.currentTimeMillis()}.jpg"
                )
                capturedImageUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.provider",
                    photoFile
                )
                cameraLauncher.launch(capturedImageUri!!)
            },
            onGalleryClick = {
                showImagePicker = false
                imagePickerLauncher.launch("image/*")
            }
        )
    }

    // Change Password Dialog (✅ SEPARATE, NOT NESTED!)
    if (showChangePasswordDialog) {
        ChangePasswordDialog(
            onDismiss = { showChangePasswordDialog = false },
            onSave = { currentPassword, newPassword ->
                viewModel.changePassword(currentPassword, newPassword)
                showChangePasswordDialog = false
            }
        )
    }
}

@Composable
private fun ChangePasswordDialog(
    onDismiss: () -> Unit,
    onSave: (currentPassword: String, newPassword: String) -> Unit
) {
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var currentPasswordVisible by remember { mutableStateOf(false) }
    var newPasswordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Change Password",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Error Message
                if (errorMessage.isNotEmpty()) {
                    Surface(
                        color = Color(0xFFFFEBEE),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = errorMessage,
                            color = Color(0xFFC62828),
                            fontSize = 12.sp,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }

                // Current Password
                OutlinedTextField(
                    value = currentPassword,
                    onValueChange = {
                        currentPassword = it
                        errorMessage = ""
                    },
                    label = { Text("Current Password") },
                    leadingIcon = {
                        Icon(Icons.Filled.Lock, contentDescription = null)
                    },
                    trailingIcon = {
                        IconButton(onClick = { currentPasswordVisible = !currentPasswordVisible }) {
                            Icon(
                                imageVector = if (currentPasswordVisible)
                                    Icons.Filled.Visibility
                                else
                                    Icons.Filled.VisibilityOff,
                                contentDescription = "Toggle password visibility"
                            )
                        }
                    },
                    visualTransformation = if (currentPasswordVisible)
                        androidx.compose.ui.text.input.VisualTransformation.None
                    else
                        androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // New Password
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = {
                        newPassword = it
                        errorMessage = ""
                    },
                    label = { Text("New Password") },
                    leadingIcon = {
                        Icon(Icons.Filled.Lock, contentDescription = null)
                    },
                    trailingIcon = {
                        IconButton(onClick = { newPasswordVisible = !newPasswordVisible }) {
                            Icon(
                                imageVector = if (newPasswordVisible)
                                    Icons.Filled.Visibility
                                else
                                    Icons.Filled.VisibilityOff,
                                contentDescription = "Toggle password visibility"
                            )
                        }
                    },
                    visualTransformation = if (newPasswordVisible)
                        androidx.compose.ui.text.input.VisualTransformation.None
                    else
                        androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Confirm New Password
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        errorMessage = ""
                    },
                    label = { Text("Confirm New Password") },
                    leadingIcon = {
                        Icon(Icons.Filled.Lock, contentDescription = null)
                    },
                    trailingIcon = {
                        IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                            Icon(
                                imageVector = if (confirmPasswordVisible)
                                    Icons.Filled.Visibility
                                else
                                    Icons.Filled.VisibilityOff,
                                contentDescription = "Toggle password visibility"
                            )
                        }
                    },
                    visualTransformation = if (confirmPasswordVisible)
                        androidx.compose.ui.text.input.VisualTransformation.None
                    else
                        androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Password Requirements
                Text(
                    text = "• Password must be at least 6 characters long",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        currentPassword.isBlank() -> {
                            errorMessage = "Please enter current password"
                        }
                        newPassword.isBlank() -> {
                            errorMessage = "Please enter new password"
                        }
                        newPassword.length < 6 -> {
                            errorMessage = "New password must be at least 6 characters"
                        }
                        newPassword != confirmPassword -> {
                            errorMessage = "Passwords do not match"
                        }
                        else -> {
                            onSave(currentPassword, newPassword)
                        }
                    }
                }
            ) {
                Text("Change Password")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun EnhancedProfileHeader(
    userName: String?,
    userEmail: String?,
    userPhone: String?,
    profileImageUrl: String,
    isDarkMode: Boolean,
    onEditClick: () -> Unit,
    onImageClick: () -> Unit,
    navController: NavHostController? = null  // ✅ This parameter is not used, remove it if you want
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDarkMode) Color(0xFF1E1E1E) else Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
        ) {
            // Background Gradient
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF6200EE),
                                Color(0xFF9C27B0)
                            )
                        )
                    )
            )

            // Profile Content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(40.dp))

                // Profile Image with Edit Button
                Box {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(4.dp, Color.White, CircleShape)
                            .clickable(onClick = onImageClick),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!profileImageUrl.isNullOrEmpty() && profileImageUrl != "default_avatar") {
                            val imageUrl = "${RetrofitClient.BASE_URL}$profileImageUrl"
                            AsyncImage(
                                model = imageUrl,
                                contentDescription = "Profile",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                                error = painterResource(android.R.drawable.ic_menu_gallery)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = "Profile",
                                modifier = Modifier.size(50.dp),
                                tint = Color.Gray
                            )
                        }
                    }

                    // Camera Icon Button
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = (-8).dp, y = (-8).dp)
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF6200EE))
                            .clickable(onClick = onImageClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CameraAlt,
                            contentDescription = "Change Photo",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = userName ?: "Your name",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDarkMode) Color.White else Color(0xFF1A1A1A)
                )

                if (userEmail != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Email,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = if (isDarkMode) Color.LightGray else Color.Gray
                        )
                        Text(
                            text = userEmail,
                            fontSize = 14.sp,
                            color = if (isDarkMode) Color.LightGray else Color.Gray
                        )
                    }
                }

                if (userPhone != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Phone,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = if (isDarkMode) Color.LightGray else Color.Gray
                        )
                        Text(
                            text = userPhone,
                            fontSize = 14.sp,
                            color = if (isDarkMode) Color.LightGray else Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Edit Profile Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(52.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(Color(0xFF6200EE))
                        .clickable(onClick = onEditClick),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp),
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Edit Profile",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileStatsCard(
    bookingStats: BookingStats,  // ✅ CHANGED PARAMETER
    isDarkMode: Boolean = false
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDarkMode) Color(0xFF1E1E1E) else Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatItem(
                count = "${bookingStats.totalEvents}",  // ✅ REAL DATA
                label = "Total Events",
                color = Color(0xFF6200EE),
                isDarkMode = isDarkMode
            )

            VerticalDivider(
                modifier = Modifier.height(50.dp),
                thickness = 1.dp,
                color = if (isDarkMode) Color.DarkGray else Color.LightGray
            )

            StatItem(
                count = "${bookingStats.upcoming}",  // ✅ REAL DATA
                label = "Upcoming",
                color = Color(0xFF4CAF50),
                isDarkMode = isDarkMode
            )

            VerticalDivider(
                modifier = Modifier.height(50.dp),
                thickness = 1.dp,
                color = if (isDarkMode) Color.DarkGray else Color.LightGray
            )

            StatItem(
                count = "${bookingStats.completed}",  // ✅ REAL DATA
                label = "Completed",
                color = Color(0xFF2196F3),
                isDarkMode = isDarkMode
            )
        }
    }
}

@Composable
private fun StatItem(
    count: String,
    label: String,
    color: Color,
    isDarkMode: Boolean = false
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = count,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = if (isDarkMode) Color.LightGray else Color.Gray
        )
    }
}

@Composable
private fun AccountInfoSection(
    userName: String?,
    userEmail: String?,
    userPhone: String?,
    isDarkMode: Boolean = false
) {
    SettingsCard(
        title = "Account Information",
        icon = Icons.Filled.Person,
        isDarkMode = isDarkMode
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            InfoRow(
                icon = Icons.Filled.Person,
                label = "Full Name",
                value = userName ?: "Not set",
                isDarkMode = isDarkMode
            )
            HorizontalDivider(color = if (isDarkMode) Color.DarkGray else Color.LightGray)
            InfoRow(
                icon = Icons.Filled.Email,
                label = "Email",
                value = userEmail ?: "Not set",
                isDarkMode = isDarkMode
            )
            HorizontalDivider(color = if (isDarkMode) Color.DarkGray else Color.LightGray)
            InfoRow(
                icon = Icons.Filled.Phone,
                label = "Phone",
                value = userPhone ?: "Not set",
                isDarkMode = isDarkMode
            )
        }
    }
}

@Composable
private fun InfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    isDarkMode: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFF6200EE),
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                fontSize = 14.sp,
                color = if (isDarkMode) Color.LightGray else Color.Gray
            )
        }
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = if (isDarkMode) Color.White else Color.Black
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    icon: ImageVector,
    isDarkMode: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDarkMode) Color(0xFF1E1E1E) else Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color(0xFF6200EE),
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isDarkMode) Color.White else Color.Black
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            content()
        }
    }
}

@Composable
private fun ThemeSettingsContent(
    isDarkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isDarkMode) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                contentDescription = null,
                tint = if (isDarkMode) Color(0xFFFFA000) else Color(0xFFFFC107)
            )
            Column {
                Text(
                    text = "Dark Mode",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    // No color here inherited a dark content colour on the
                    // dark card, making the label invisible in dark mode.
                    color = if (isDarkMode) Color.White else Color.Black
                )
                Text(
                    text = if (isDarkMode) "Enabled" else "Disabled",
                    fontSize = 12.sp,
                    color = if (isDarkMode) Color.LightGray else Color.Gray
                )
            }
        }
        Switch(
            checked = isDarkMode,
            onCheckedChange = onDarkModeChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color(0xFF6200EE)
            )
        )
    }
}

@Composable
private fun AccountSettingsContent(
    isDarkMode: Boolean = false,
    onChangePasswordClick: () -> Unit,
    onAppSettingsClick: () -> Unit  // ✅ RENAMED parameter
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SettingsItem(
            icon = Icons.Filled.Lock,
            title = "Change Password",
            onClick = onChangePasswordClick,
            isDarkMode = isDarkMode
        )
        HorizontalDivider(color = if (isDarkMode) Color.DarkGray else Color.LightGray)
        SettingsItem(
            icon = Icons.Filled.Info,        // ✅ CHANGED ICON
            title = "App Settings",          // ✅ CHANGED TEXT
            onClick = onAppSettingsClick,    // ✅ RENAMED
            isDarkMode = isDarkMode
        )
    }
}
@Composable
private fun SettingsItem(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    isDarkMode: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isDarkMode) Color.LightGray else Color.Gray,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = title,
                fontSize = 14.sp,
                color = if (isDarkMode) Color.White else Color.Black
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = if (isDarkMode) Color.LightGray else Color.Gray
        )
    }
}

@Composable
private fun LogoutButton(
    onLogout: () -> Unit,
    isDarkMode: Boolean = false
) {
    Button(
        onClick = onLogout,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .height(50.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFFE53935)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.Logout,
            contentDescription = null
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "Logout",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun EditProfileDialog(
    currentName: String?,
    currentEmail: String?,
    currentPhone: String?,
    onDismiss: () -> Unit,
    onSave: (name: String, email: String, phone: String) -> Unit
) {
    var name by remember { mutableStateOf(currentName ?: "") }
    var email by remember { mutableStateOf(currentEmail ?: "") }
    var phone by remember { mutableStateOf(currentPhone ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Edit Profile",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    leadingIcon = {
                        Icon(Icons.Filled.Person, contentDescription = null)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    leadingIcon = {
                        Icon(Icons.Filled.Email, contentDescription = null)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone") },
                    leadingIcon = {
                        Icon(Icons.Filled.Phone, contentDescription = null)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && email.isNotBlank() && phone.isNotBlank()) {
                        onSave(name, email, phone)
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun ImagePickerDialog(
    onDismiss: () -> Unit,
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Profile Photo") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onCameraClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.CameraAlt, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Take Photo")
                }
                Button(
                    onClick = onGalleryClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.PhotoLibrary, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Choose from Gallery")
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

// ✅ FIX: Updated function with correct parameter type
@Composable
private fun UpcomingEventsSection(
    events: List<UpcomingEventData>,  // ✅ CHANGED from UpcomingEvent to UpcomingEventData
    isDarkMode: Boolean = false
) {
    if (events.isEmpty()) return

    SettingsCard(
        title = "Upcoming Events",
        icon = Icons.Filled.Event,
        isDarkMode = isDarkMode
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            events.forEach { event ->
                UpcomingEventItem(event = event, isDarkMode = isDarkMode)
                if (event != events.last()) {
                    HorizontalDivider(color = if (isDarkMode) Color.DarkGray else Color.LightGray)
                }
            }
        }
    }
}

// ✅ FIX: Updated function with correct parameter type
@Composable
private fun UpcomingEventItem(
    event: UpcomingEventData,  // ✅ CHANGED TYPE
    isDarkMode: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = event.eventName ?: "Untitled Event",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isDarkMode) Color.White else Color.Black
            )
            Text(
                text = "${formatEventDate(event.date)} at ${formatEventTime(event.time)}",
                fontSize = 14.sp,
                color = if (isDarkMode) Color.LightGray else Color.Gray
            )
            Text(
                text = event.venue,
                fontSize = 14.sp,
                color = if (isDarkMode) Color.LightGray else Color.Gray
            )
            event.packageName?.let {
                Text(
                    text = "Package: $it",
                    fontSize = 12.sp,
                    color = Color(0xFF6200EE),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (event.status.equals("CONFIRMED", ignoreCase = true)) Color(0xFFE8F5E9) else Color(0xFFFFE0B2)
        ) {
            Text(
                text = event.status,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (event.status.equals("CONFIRMED", ignoreCase = true)) Color(0xFF2E7D32) else Color(0xFFE65100)
            )
        }
    }
}

// ✅ FIX: Removed duplicate function
// @Composable
// private fun UpcomingEventsSection(
//     events: List<UpcomingEvent>,
//     isDarkMode: Boolean = false
// ) {
//     if (events.isEmpty()) return
//
//     SettingsCard(
//         title = "Upcoming Events",
//         icon = Icons.Filled.Event,
//         isDarkMode = isDarkMode
//     ) {
//         Column(
//             verticalArrangement = Arrangement.spacedBy(12.dp)
//         ) {
//             events.forEach { event ->
//                 UpcomingEventItem(event = event, isDarkMode = isDarkMode)
//                 if (event != events.last()) {
//                     HorizontalDivider(color = if (isDarkMode) Color.DarkGray else Color.LightGray)
//                 }
//             }
//         }
//     }
// }

// Helper functions
private fun formatEventDate(dateString: String): String {
    return try {
        val inputFormat = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        val outputFormat = java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault())
        val date = inputFormat.parse(dateString)
        outputFormat.format(date ?: java.util.Date())
    } catch (e: Exception) {
        dateString
    }
}

private fun formatEventTime(timeString: String): String {
    return try {
        val inputFormat = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault())
        val outputFormat = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault())
        val time = inputFormat.parse(timeString)
        outputFormat.format(time ?: java.util.Date())
    } catch (e: Exception) {
        timeString
    }
}

@Composable
private fun CompletedEventItem(
    event: CompletedEvent,
    isDarkMode: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = event.eventName ?: "Untitled Event",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isDarkMode) Color.White else Color.Black
            )
            Text(
                text = event.date.toString(),
                fontSize = 14.sp,
                color = if (isDarkMode) Color.LightGray else Color.Gray
            )
            Text(
                text = event.venue,
                fontSize = 14.sp,
                color = if (isDarkMode) Color.LightGray else Color.Gray
            )
            event.packageName?.let {
                Text(
                    text = "Package: $it",
                    fontSize = 12.sp,
                    color = Color(0xFF6200EE),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (event.isReviewed) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = Color(0xFFFFC107),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = " ${event.rating}",
                        fontSize = 12.sp,
                        color = if (isDarkMode) Color.LightGray else Color.Gray
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFFE8F5E9)
        ) {
            Text(
                text = "COMPLETED",
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2E7D32)
            )
        }
    }
}

// These functions are already defined above, so remove the duplicate ones at the bottom
// private fun formatEventDate(dateString: String): String {
//     return try {
//         val inputFormat = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
//         val outputFormat = java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault())
//         val date = inputFormat.parse(dateString)
//         outputFormat.format(date ?: java.util.Date())
//     } catch (e: Exception) {
//         dateString
//     }
// }
//
// private fun formatEventTime(timeString: String): String {
//     return try {
//         val inputFormat = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault())
//         val outputFormat = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault())
//         val time = inputFormat.parse(timeString)
//         outputFormat.format(time ?: java.util.Date())
//     } catch (e: Exception) {
//         timeString
//     }
// }