package com.eventura.app.ui.organizer.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen(
    navController: NavHostController
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Privacy Policy",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1976D2),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF5F7FA))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Text(
                            text = "🔒 Your Privacy Matters",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF263238)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Last updated: January 28, 2026",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Eventura is committed to protecting your privacy. This Privacy Policy explains how we collect, use, disclose, and safeguard your information when you use our mobile application and services.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color(0xFF546E7A),
                            lineHeight = MaterialTheme.typography.bodyLarge.lineHeight * 1.5f
                        )
                    }
                }

                // Section 1: Information We Collect
                PolicySection(
                    title = "1. Information We Collect",
                    content = listOf(
                        PolicyItem(
                            subtitle = "Personal Information",
                            description = "We collect information you provide directly, including your name, email address, phone number, business details, and payment information when you register or use our services."
                        ),
                        PolicyItem(
                            subtitle = "Usage Data",
                            description = "We automatically collect information about your interactions with our app, including pages viewed, features used, and time spent on different sections."
                        ),
                        PolicyItem(
                            subtitle = "Device Information",
                            description = "We may collect device-specific information such as your device type, operating system, unique device identifiers, and mobile network information."
                        )
                    )
                )

                // Section 2: How We Use Your Information
                PolicySection(
                    title = "2. How We Use Your Information",
                    content = listOf(
                        PolicyItem(
                            subtitle = "Service Delivery",
                            description = "To provide, maintain, and improve our event management services, process transactions, and send you service-related communications."
                        ),
                        PolicyItem(
                            subtitle = "Personalization",
                            description = "To personalize your experience, provide AI-powered recommendations, and show relevant event services based on your preferences."
                        ),
                        PolicyItem(
                            subtitle = "Communication",
                            description = "To send you updates, notifications about bookings, promotional materials, and respond to your inquiries and support requests."
                        ),
                        PolicyItem(
                            subtitle = "Security & Fraud Prevention",
                            description = "To protect against unauthorized access, maintain data security, and prevent fraudulent activities."
                        )
                    )
                )

                // Section 3: Information Sharing
                PolicySection(
                    title = "3. Information Sharing and Disclosure",
                    content = listOf(
                        PolicyItem(
                            subtitle = "Service Providers",
                            description = "We may share your information with third-party service providers who perform services on our behalf, such as payment processing, data analysis, and customer service."
                        ),
                        PolicyItem(
                            subtitle = "Event Organizers",
                            description = "When you book an event, we share necessary information with the event organizer to facilitate the service."
                        ),
                        PolicyItem(
                            subtitle = "Legal Requirements",
                            description = "We may disclose your information if required by law or in response to valid requests by public authorities."
                        ),
                        PolicyItem(
                            subtitle = "Business Transfers",
                            description = "In the event of a merger, acquisition, or sale of assets, your information may be transferred as part of that transaction."
                        )
                    )
                )

                // Section 4: Data Security
                PolicySection(
                    title = "4. Data Security",
                    content = listOf(
                        PolicyItem(
                            subtitle = "Security Measures",
                            description = "We implement appropriate technical and organizational measures to protect your personal information against unauthorized access, alteration, disclosure, or destruction."
                        ),
                        PolicyItem(
                            subtitle = "Encryption",
                            description = "We use industry-standard encryption to protect sensitive data during transmission and storage."
                        ),
                        PolicyItem(
                            subtitle = "No Absolute Security",
                            description = "While we strive to protect your information, no method of transmission over the Internet or electronic storage is 100% secure. We cannot guarantee absolute security."
                        )
                    )
                )

                // Section 5: Your Rights
                PolicySection(
                    title = "5. Your Rights and Choices",
                    content = listOf(
                        PolicyItem(
                            subtitle = "Access and Update",
                            description = "You can access and update your personal information through your account settings at any time."
                        ),
                        PolicyItem(
                            subtitle = "Data Deletion",
                            description = "You have the right to request deletion of your personal information, subject to certain legal obligations."
                        ),
                        PolicyItem(
                            subtitle = "Opt-Out",
                            description = "You can opt-out of receiving promotional communications by following the unsubscribe instructions in those communications."
                        ),
                        PolicyItem(
                            subtitle = "Cookie Preferences",
                            description = "You can manage cookie preferences through your device settings, though this may limit some functionality."
                        )
                    )
                )

                // Section 6: Data Retention
                PolicySection(
                    title = "6. Data Retention",
                    content = listOf(
                        PolicyItem(
                            subtitle = "Retention Period",
                            description = "We retain your personal information for as long as necessary to fulfill the purposes outlined in this Privacy Policy, unless a longer retention period is required by law."
                        ),
                        PolicyItem(
                            subtitle = "Deletion",
                            description = "When your information is no longer needed, we will securely delete or anonymize it."
                        )
                    )
                )

                // Section 7: Children's Privacy
                PolicySection(
                    title = "7. Children's Privacy",
                    content = listOf(
                        PolicyItem(
                            subtitle = "Age Restriction",
                            description = "Our services are not intended for children under 18 years of age. We do not knowingly collect personal information from children under 18."
                        ),
                        PolicyItem(
                            subtitle = "Parental Notice",
                            description = "If we become aware that we have collected personal information from a child under 18, we will take steps to delete such information."
                        )
                    )
                )

                // Section 8: Changes to Privacy Policy
                PolicySection(
                    title = "8. Changes to This Privacy Policy",
                    content = listOf(
                        PolicyItem(
                            subtitle = "Updates",
                            description = "We may update this Privacy Policy from time to time. We will notify you of any material changes by posting the new Privacy Policy on this page and updating the \"Last updated\" date."
                        ),
                        PolicyItem(
                            subtitle = "Continued Use",
                            description = "Your continued use of our services after any changes constitutes your acceptance of the new Privacy Policy."
                        )
                    )
                )

                // Contact Information
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Text(
                            text = "📧 Contact Us",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF263238)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "If you have any questions about this Privacy Policy or our privacy practices, please contact us at:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF546E7A)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Email: privacy@eventura.com\nPhone: +91 1800-XXX-XXXX\nAddress: Eventura HQ, India",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF1976D2),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun PolicySection(
    title: String,
    content: List<PolicyItem>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF263238)
            )

            Spacer(modifier = Modifier.height(16.dp))

            content.forEachIndexed { index, item ->
                if (index > 0) {
                    Spacer(modifier = Modifier.height(16.dp))
                }

                Column {
                    Text(
                        text = item.subtitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF1976D2)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF546E7A),
                        lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.6f
                    )
                }
            }
        }
    }
}

private data class PolicyItem(
    val subtitle: String,
    val description: String
)