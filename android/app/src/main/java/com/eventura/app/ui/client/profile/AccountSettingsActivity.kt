package com.eventura.app.ui.client.profile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eventura.app.ui.theme.EventuraTheme

class AccountSettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EventuraTheme {
                AccountSettingsScreen(
                    onBackClick = { finish() }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountSettingsScreen(
    onBackClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("App Settings") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // App Information Section
            item {
                SectionHeader("App Information")
            }

            item {
                InfoCard(
                    icon = Icons.Default.Info,
                    label = "App Version",
                    value = "1.0.0"
                )
            }

            item {
                InfoCard(
                    icon = Icons.Default.Build,
                    label = "Build Number",
                    value = "100"
                )
            }

            item {
                InfoCard(
                    icon = Icons.Default.Android,
                    label = "Platform",
                    value = "Android"
                )
            }

            // Support Section
            item {
                Spacer(Modifier.height(8.dp))
                SectionHeader("Support & Help")
            }

            item {
                InfoCard(
                    icon = Icons.Default.Email,
                    label = "Support Email",
                    value = "support@eventura.com"
                )
            }

            item {
                InfoCard(
                    icon = Icons.Default.Phone,
                    label = "Support Phone",
                    value = "+1 (234) 567-8900"
                )
            }

            item {
                InfoCard(
                    icon = Icons.Default.Language,
                    label = "Website",
                    value = "www.eventura.com"
                )
            }

            // About Section
            item {
                Spacer(Modifier.height(8.dp))
                SectionHeader("About Eventura")
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFF5F5F5)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Eventura - Event Management Made Easy",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Plan, manage, and execute perfect events with our comprehensive event management platform.",
                            fontSize = 14.sp,
                            color = Color.Gray,
                            lineHeight = 20.sp
                        )
                    }
                }
            }

            // Terms & Conditions
            item {
                Spacer(Modifier.height(8.dp))
                SectionHeader("Legal")
            }

            item {
                InfoCard(
                    icon = Icons.Default.Description,
                    label = "Terms & Conditions",
                    value = "View"
                )
            }

            item {
                InfoCard(
                    icon = Icons.Default.Security,
                    label = "Privacy Policy",
                    value = "View"
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text = text,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(vertical = 8.dp)
    )
}

@Composable
private fun InfoCard(
    icon: ImageVector,
    label: String,
    value: String,
    valueColor: Color = Color.Black
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(12.dp)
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
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = label,
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
            Text(
                text = value,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = valueColor
            )
        }
    }
}