package com.eventura.app.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eventura.app.ui.theme.admin.AdminColors
import com.eventura.app.ui.theme.admin.AdminDimensions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SystemSettingsScreen(
    onBackPressed: () -> Unit = {}
) {
    var selectedSettingCategory by remember { mutableStateOf(0) } // 0: General, 1: Payment, 2: Categories, 3: Locations, 4: Policies, 5: Roles
    
    val generalSettings = remember { getSampleGeneralSettings() }
    val paymentSettings = remember { getSamplePaymentSettings() }
    val eventCategories = remember { getSampleEventCategories() }
    val serviceCategories = remember { getSampleServiceCategories() }
    val locations = remember { getSampleLocations() }
    val policies = remember { getSamplePolicies() }
    val roles = remember { getSampleRoles() }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "System Settings",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = AdminColors.TextPrimary
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackPressed) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = AdminColors.TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AdminColors.Surface
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(AdminColors.Background)
                .padding(paddingValues),
            contentPadding = PaddingValues(AdminDimensions.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceMedium)
        ) {
            // Setting Categories Tabs
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = AdminColors.CardBackground
                    ),
                    shape = RoundedCornerShape(AdminDimensions.CardCornerRadius)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Tab Row
                        ScrollableTabRow(
                            selectedTabIndex = selectedSettingCategory,
                            containerColor = AdminColors.Surface,
                            edgePadding = 0.dp
                        ) {
                            Tab(
                                selected = selectedSettingCategory == 0,
                                onClick = { selectedSettingCategory = 0 },
                                text = {
                                    Text(
                                        text = "General",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = if (selectedSettingCategory == 0) AdminColors.Primary else AdminColors.TextSecondary
                                        )
                                    )
                                }
                            )
                            
                            Tab(
                                selected = selectedSettingCategory == 1,
                                onClick = { selectedSettingCategory = 1 },
                                text = {
                                    Text(
                                        text = "Payment",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = if (selectedSettingCategory == 1) AdminColors.Primary else AdminColors.TextSecondary
                                        )
                                    )
                                }
                            )
                            
                            Tab(
                                selected = selectedSettingCategory == 2,
                                onClick = { selectedSettingCategory = 2 },
                                text = {
                                    Text(
                                        text = "Categories",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = if (selectedSettingCategory == 2) AdminColors.Primary else AdminColors.TextSecondary
                                        )
                                    )
                                }
                            )
                            
                            Tab(
                                selected = selectedSettingCategory == 3,
                                onClick = { selectedSettingCategory = 3 },
                                text = {
                                    Text(
                                        text = "Locations",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = if (selectedSettingCategory == 3) AdminColors.Primary else AdminColors.TextSecondary
                                        )
                                    )
                                }
                            )
                            
                            Tab(
                                selected = selectedSettingCategory == 4,
                                onClick = { selectedSettingCategory = 4 },
                                text = {
                                    Text(
                                        text = "Policies",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = if (selectedSettingCategory == 4) AdminColors.Primary else AdminColors.TextSecondary
                                        )
                                    )
                                }
                            )
                            
                            Tab(
                                selected = selectedSettingCategory == 5,
                                onClick = { selectedSettingCategory = 5 },
                                text = {
                                    Text(
                                        text = "Roles",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = if (selectedSettingCategory == 5) AdminColors.Primary else AdminColors.TextSecondary
                                        )
                                    )
                                }
                            )
                        }
                        
                        // Setting Content
                        when (selectedSettingCategory) {
                            0 -> GeneralSettingsTab(generalSettings)
                            1 -> PaymentSettingsTab(paymentSettings)
                            2 -> CategoriesSettingsTab(eventCategories, serviceCategories)
                            3 -> LocationsSettingsTab(locations)
                            4 -> PoliciesSettingsTab(policies)
                            5 -> RolesSettingsTab(roles)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GeneralSettingsTab(settings: GeneralSettings) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(AdminDimensions.CardPadding),
        verticalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceMedium)
    ) {
        Text(
            text = "Platform Configuration",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = AdminColors.TextPrimary
            )
        )
        
        OutlinedTextField(
            value = settings.platformName,
            onValueChange = { /* Handle change */ },
            label = { Text("Platform Name") },
            modifier = Modifier.fillMaxWidth()
        )
        
        OutlinedTextField(
            value = settings.platformCommission.toString(),
            onValueChange = { /* Handle change */ },
            label = { Text("Default Commission (%)") },
            modifier = Modifier.fillMaxWidth()
        )
        
        OutlinedTextField(
            value = settings.supportEmail,
            onValueChange = { /* Handle change */ },
            label = { Text("Support Email") },
            modifier = Modifier.fillMaxWidth()
        )
        
        OutlinedTextField(
            value = settings.contactPhone,
            onValueChange = { /* Handle change */ },
            label = { Text("Contact Phone") },
            modifier = Modifier.fillMaxWidth()
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Maintenance Mode",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = AdminColors.TextPrimary
                )
            )
            
            Switch(
                checked = settings.maintenanceMode,
                onCheckedChange = { /* Handle change */ }
            )
        }
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Button(
                onClick = { /* Handle save */ },
                colors = ButtonDefaults.buttonColors(
                    containerColor = AdminColors.Primary
                )
            ) {
                Text(
                    text = "Save Changes",
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun PaymentSettingsTab(settings: PaymentSettings) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(AdminDimensions.CardPadding),
        verticalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceMedium)
    ) {
        Text(
            text = "Payment Gateway Configuration",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = AdminColors.TextPrimary
            )
        )
        
        OutlinedTextField(
            value = settings.gatewayProvider,
            onValueChange = { /* Handle change */ },
            label = { Text("Gateway Provider") },
            modifier = Modifier.fillMaxWidth()
        )
        
        OutlinedTextField(
            value = settings.apiKey,
            onValueChange = { /* Handle change */ },
            label = { Text("API Key") },
            modifier = Modifier.fillMaxWidth()
        )
        
        OutlinedTextField(
            value = settings.webhookUrl,
            onValueChange = { /* Handle change */ },
            label = { Text("Webhook URL") },
            modifier = Modifier.fillMaxWidth()
        )
        
        OutlinedTextField(
            value = settings.currency,
            onValueChange = { /* Handle change */ },
            label = { Text("Default Currency") },
            modifier = Modifier.fillMaxWidth()
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Enable Test Mode",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = AdminColors.TextPrimary
                )
            )
            
            Switch(
                checked = settings.testMode,
                onCheckedChange = { /* Handle change */ }
            )
        }
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Button(
                onClick = { /* Handle save */ },
                colors = ButtonDefaults.buttonColors(
                    containerColor = AdminColors.Primary
                )
            ) {
                Text(
                    text = "Save Changes",
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun CategoriesSettingsTab(eventCategories: List<Category>, serviceCategories: List<Category>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(AdminDimensions.CardPadding),
        verticalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceMedium)
    ) {
        Text(
            text = "Event Categories",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = AdminColors.TextPrimary
            )
        )
        
        // Event Categories List
        Card(
            colors = CardDefaults.cardColors(
                containerColor = AdminColors.Background
            ),
            shape = RoundedCornerShape(AdminDimensions.CardCornerRadius)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                eventCategories.forEachIndexed { index, category ->
                    CategoryItem(category = category)
                    if (index < eventCategories.size - 1) {
                        Divider(color = AdminColors.Divider)
                    }
                }
            }
        }
        
        OutlinedTextField(
            value = "",
            onValueChange = { /* Handle new category */ },
            label = { Text("Add New Event Category") },
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = {
                IconButton(onClick = { /* Handle add */ }) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Add"
                    )
                }
            }
        )
        
        Spacer(modifier = Modifier.height(AdminDimensions.SpaceMedium))
        
        Text(
            text = "Service Categories",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = AdminColors.TextPrimary
            )
        )
        
        // Service Categories List
        Card(
            colors = CardDefaults.cardColors(
                containerColor = AdminColors.Background
            ),
            shape = RoundedCornerShape(AdminDimensions.CardCornerRadius)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                serviceCategories.forEachIndexed { index, category ->
                    CategoryItem(category = category)
                    if (index < serviceCategories.size - 1) {
                        Divider(color = AdminColors.Divider)
                    }
                }
            }
        }
        
        OutlinedTextField(
            value = "",
            onValueChange = { /* Handle new category */ },
            label = { Text("Add New Service Category") },
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = {
                IconButton(onClick = { /* Handle add */ }) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Add"
                    )
                }
            }
        )
    }
}

@Composable
fun CategoryItem(category: Category) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(AdminDimensions.CardPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = category.name,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = AdminColors.TextPrimary
            )
        )
        
        Row {
            IconButton(
                onClick = { /* Handle edit */ },
                modifier = Modifier.size(AdminDimensions.IconSizeMedium)
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = "Edit",
                    tint = AdminColors.Primary
                )
            }
            
            Spacer(modifier = Modifier.width(AdminDimensions.SpaceSmall))
            
            IconButton(
                onClick = { /* Handle delete */ },
                modifier = Modifier.size(AdminDimensions.IconSizeMedium)
            ) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Delete",
                    tint = AdminColors.Danger
                )
            }
        }
    }
}

@Composable
fun LocationsSettingsTab(locations: List<Location>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(AdminDimensions.CardPadding),
        verticalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceMedium)
    ) {
        Text(
            text = "Supported Locations",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = AdminColors.TextPrimary
            )
        )
        
        // Locations List
        Card(
            colors = CardDefaults.cardColors(
                containerColor = AdminColors.Background
            ),
            shape = RoundedCornerShape(AdminDimensions.CardCornerRadius)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                locations.forEachIndexed { index, location ->
                    LocationItem(location = location)
                    if (index < locations.size - 1) {
                        Divider(color = AdminColors.Divider)
                    }
                }
            }
        }
        
        OutlinedTextField(
            value = "",
            onValueChange = { /* Handle new location */ },
            label = { Text("Add New Location") },
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = {
                IconButton(onClick = { /* Handle add */ }) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Add"
                    )
                }
            }
        )
    }
}

@Composable
fun LocationItem(location: Location) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(AdminDimensions.CardPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = location.name,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = AdminColors.TextPrimary
            )
        )
        
        Row {
            IconButton(
                onClick = { /* Handle edit */ },
                modifier = Modifier.size(AdminDimensions.IconSizeMedium)
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = "Edit",
                    tint = AdminColors.Primary
                )
            }
            
            Spacer(modifier = Modifier.width(AdminDimensions.SpaceSmall))
            
            IconButton(
                onClick = { /* Handle delete */ },
                modifier = Modifier.size(AdminDimensions.IconSizeMedium)
            ) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Delete",
                    tint = AdminColors.Danger
                )
            }
        }
    }
}

@Composable
fun PoliciesSettingsTab(policies: List<Policy>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(AdminDimensions.CardPadding),
        verticalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceMedium)
    ) {
        Text(
            text = "Platform Policies",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = AdminColors.TextPrimary
            )
        )
        
        // Policies List
        Card(
            colors = CardDefaults.cardColors(
                containerColor = AdminColors.Background
            ),
            shape = RoundedCornerShape(AdminDimensions.CardCornerRadius)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                policies.forEachIndexed { index, policy ->
                    PolicyItem(policy = policy)
                    if (index < policies.size - 1) {
                        Divider(color = AdminColors.Divider)
                    }
                }
            }
        }
        
        OutlinedTextField(
            value = "",
            onValueChange = { /* Handle new policy */ },
            label = { Text("Add New Policy") },
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = {
                IconButton(onClick = { /* Handle add */ }) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Add"
                    )
                }
            }
        )
    }
}

@Composable
fun PolicyItem(policy: Policy) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(AdminDimensions.CardPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = policy.title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = AdminColors.TextPrimary
                )
            )
            Text(
                text = policy.description,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = AdminColors.TextSecondary
                )
            )
        }
        
        Row {
            IconButton(
                onClick = { /* Handle edit */ },
                modifier = Modifier.size(AdminDimensions.IconSizeMedium)
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = "Edit",
                    tint = AdminColors.Primary
                )
            }
            
            Spacer(modifier = Modifier.width(AdminDimensions.SpaceSmall))
            
            IconButton(
                onClick = { /* Handle delete */ },
                modifier = Modifier.size(AdminDimensions.IconSizeMedium)
            ) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Delete",
                    tint = AdminColors.Danger
                )
            }
        }
    }
}

@Composable
fun RolesSettingsTab(roles: List<Role>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(AdminDimensions.CardPadding),
        verticalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceMedium)
    ) {
        Text(
            text = "User Roles & Permissions",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = AdminColors.TextPrimary
            )
        )
        
        // Roles List
        Card(
            colors = CardDefaults.cardColors(
                containerColor = AdminColors.Background
            ),
            shape = RoundedCornerShape(AdminDimensions.CardCornerRadius)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                roles.forEachIndexed { index, role ->
                    RoleItem(role = role)
                    if (index < roles.size - 1) {
                        Divider(color = AdminColors.Divider)
                    }
                }
            }
        }
        
        OutlinedTextField(
            value = "",
            onValueChange = { /* Handle new role */ },
            label = { Text("Add New Role") },
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = {
                IconButton(onClick = { /* Handle add */ }) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Add"
                    )
                }
            }
        )
    }
}

@Composable
fun RoleItem(role: Role) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(AdminDimensions.CardPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = role.name,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = AdminColors.TextPrimary
                )
            )
            Text(
                text = "${role.permissionsCount} permissions",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = AdminColors.TextSecondary
                )
            )
        }
        
        Row {
            IconButton(
                onClick = { /* Handle edit */ },
                modifier = Modifier.size(AdminDimensions.IconSizeMedium)
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = "Edit",
                    tint = AdminColors.Primary
                )
            }
            
            Spacer(modifier = Modifier.width(AdminDimensions.SpaceSmall))
            
            IconButton(
                onClick = { /* Handle delete */ },
                modifier = Modifier.size(AdminDimensions.IconSizeMedium)
            ) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Delete",
                    tint = AdminColors.Danger
                )
            }
        }
    }
}

// Data Models
data class GeneralSettings(
    val platformName: String,
    val platformCommission: Double,
    val supportEmail: String,
    val contactPhone: String,
    val maintenanceMode: Boolean
)

data class PaymentSettings(
    val gatewayProvider: String,
    val apiKey: String,
    val webhookUrl: String,
    val currency: String,
    val testMode: Boolean
)

data class Category(
    val id: String,
    val name: String
)

data class Location(
    val id: String,
    val name: String
)

data class Policy(
    val id: String,
    val title: String,
    val description: String
)

data class Role(
    val id: String,
    val name: String,
    val permissionsCount: Int
)

// Sample Data
fun getSampleGeneralSettings(): GeneralSettings {
    return GeneralSettings(
        platformName = "Eventura",
        platformCommission = 15.0,
        supportEmail = "support@eventura.com",
        contactPhone = "+91-9876543210",
        maintenanceMode = false
    )
}

fun getSamplePaymentSettings(): PaymentSettings {
    return PaymentSettings(
        gatewayProvider = "Razorpay",
        apiKey = "rzp_live_XXXXXXXXXXXXXX",
        webhookUrl = "https://api.eventura.com/webhooks/payment",
        currency = "INR",
        testMode = false
    )
}

fun getSampleEventCategories(): List<Category> {
    return listOf(
        Category(id = "CAT-EVT-001", name = "Wedding"),
        Category(id = "CAT-EVT-002", name = "Corporate"),
        Category(id = "CAT-EVT-003", name = "Birthday Party"),
        Category(id = "CAT-EVT-004", name = "Conference"),
        Category(id = "CAT-EVT-005", name = "Concert")
    )
}

fun getSampleServiceCategories(): List<Category> {
    return listOf(
        Category(id = "CAT-SVC-001", name = "Catering"),
        Category(id = "CAT-SVC-002", name = "Decoration"),
        Category(id = "CAT-SVC-003", name = "Photography"),
        Category(id = "CAT-SVC-004", name = "Entertainment"),
        Category(id = "CAT-SVC-005", name = "Venue")
    )
}

fun getSampleLocations(): List<Location> {
    return listOf(
        Location(id = "LOC-001", name = "Mumbai"),
        Location(id = "LOC-002", name = "Delhi"),
        Location(id = "LOC-003", name = "Bangalore"),
        Location(id = "LOC-004", name = "Chennai"),
        Location(id = "LOC-005", name = "Hyderabad")
    )
}

fun getSamplePolicies(): List<Policy> {
    return listOf(
        Policy(
            id = "POL-001",
            title = "Cancellation Policy",
            description = "Rules for event cancellations and refunds"
        ),
        Policy(
            id = "POL-002",
            title = "Privacy Policy",
            description = "How we collect and use user data"
        ),
        Policy(
            id = "POL-003",
            title = "Terms of Service",
            description = "Legal terms governing platform usage"
        ),
        Policy(
            id = "POL-004",
            title = "Vendor Agreement",
            description = "Contract terms for vendor partnerships"
        )
    )
}

fun getSampleRoles(): List<Role> {
    return listOf(
        Role(id = "ROLE-001", name = "Super Admin", permissionsCount = 45),
        Role(id = "ROLE-002", name = "Finance Admin", permissionsCount = 28),
        Role(id = "ROLE-003", name = "Support Admin", permissionsCount = 22),
        Role(id = "ROLE-004", name = "Moderator", permissionsCount = 15),
        Role(id = "ROLE-005", name = "Limited Admin", permissionsCount = 8)
    )
}