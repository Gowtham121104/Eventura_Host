package com.eventura.app.ui.organizer.payments

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eventura.app.data.models.organizer.*
import com.eventura.app.ui.theme.organizer.OrganizerColors
import com.eventura.app.ui.theme.organizer.OrganizerDimensions
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

/**
 * Payments and Earnings Screen - Track financial transactions
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentsScreen(
    onNavigateBack: () -> Unit = {},
    onPaymentClick: (String) -> Unit = {},
    onGenerateInvoice: (String) -> Unit = {}
) {
    // Sample data - replace with ViewModel
    val revenueSummary = remember { getSampleRevenueSummary() }
    val payments = remember { getSamplePayments() }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Payments & Earnings",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = OrganizerColors.TextPrimary
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = OrganizerColors.TextPrimary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { /* Export */ }) {
                        Icon(
                            Icons.Filled.Download,
                            contentDescription = "Export",
                            tint = OrganizerColors.TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = OrganizerColors.SurfaceDark
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(OrganizerColors.BackgroundDark)
                .padding(paddingValues),
            contentPadding = PaddingValues(OrganizerDimensions.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(OrganizerDimensions.SpaceMedium)
        ) {
            // Revenue summary cards
            item {
                RevenueSummarySection(revenueSummary)
            }
            
            // Revenue chart
            item {
                RevenueChartSection(revenueSummary.revenueByMonth)
            }
            
            // Payment history
            item {
                Text(
                    text = "Payment History",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = OrganizerColors.TextPrimary
                    )
                )
            }
            
            items(payments) { payment ->
                PaymentCard(
                    payment = payment,
                    onClick = { onPaymentClick(payment.id) },
                    onGenerateInvoice = { onGenerateInvoice(payment.id) }
                )
            }
        }
    }
}

/**
 * Revenue summary section with stats cards
 */
@Composable
fun RevenueSummarySection(summary: RevenueSummary) {
    Column(
        verticalArrangement = Arrangement.spacedBy(OrganizerDimensions.SpaceSmall)
    ) {
        Text(
            text = "Revenue Overview",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = OrganizerColors.TextPrimary
            )
        )
        
        // Main revenue card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = OrganizerColors.Primary
            ),
            shape = RoundedCornerShape(OrganizerDimensions.CardCornerRadius)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                OrganizerColors.GradientStart,
                                OrganizerColors.GradientEnd
                            )
                        )
                    )
                    .padding(OrganizerDimensions.PaddingLarge)
            ) {
                Column {
                    Text(
                        text = "Total Revenue",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = OrganizerColors.TextPrimary.copy(alpha = 0.8f)
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatCurrency(summary.totalRevenue),
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = OrganizerColors.TextPrimary
                        )
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Sub-stats
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(OrganizerDimensions.SpaceSmall)
        ) {
            RevenueStatCard(
                title = "This Month",
                amount = summary.monthlyRevenue,
                icon = Icons.Filled.CalendarMonth,
                color = OrganizerColors.Info,
                modifier = Modifier.weight(1f)
            )
            RevenueStatCard(
                title = "This Year",
                amount = summary.yearlyRevenue,
                icon = Icons.Filled.CalendarToday,
                color = OrganizerColors.Success,
                modifier = Modifier.weight(1f)
            )
        }
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(OrganizerDimensions.SpaceSmall)
        ) {
            RevenueStatCard(
                title = "Pending",
                amount = summary.pendingPayments,
                icon = Icons.Filled.HourglassEmpty,
                color = OrganizerColors.Warning,
                modifier = Modifier.weight(1f)
            )
            RevenueStatCard(
                title = "Completed",
                amount = summary.completedPayments,
                icon = Icons.Filled.CheckCircle,
                color = OrganizerColors.Accent,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun RevenueStatCard(
    title: String,
    amount: Double,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = OrganizerColors.CardDark
        ),
        shape = RoundedCornerShape(OrganizerDimensions.CardCornerRadius)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(OrganizerDimensions.CardPadding)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = formatCurrency(amount),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = OrganizerColors.TextPrimary
                )
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = OrganizerColors.TextSecondary
                )
            )
        }
    }
}

/**
 * Revenue chart section
 */
@Composable
fun RevenueChartSection(monthlyData: List<MonthlyRevenue>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = OrganizerColors.CardDark
        ),
        shape = RoundedCornerShape(OrganizerDimensions.CardCornerRadius)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(OrganizerDimensions.CardPadding)
        ) {
            Text(
                text = "Revenue Trend",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = OrganizerColors.TextPrimary
                )
            )
            
            Spacer(modifier = Modifier.height(OrganizerDimensions.SpaceMedium))
            
            // Simple bar chart
            val maxRevenue = monthlyData.maxOfOrNull { it.revenue } ?: 1.0
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                monthlyData.takeLast(6).forEach { month ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "$${String.format("%.0f", month.revenue / 1000)}K",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = OrganizerColors.TextSecondary
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .width(24.dp)
                                .height(((month.revenue / maxRevenue) * 150).dp)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            OrganizerColors.GradientAccentStart,
                                            OrganizerColors.GradientAccentEnd
                                        )
                                    ),
                                    shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                                )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = month.month.substring(0, 3),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = OrganizerColors.TextSecondary
                            )
                        )
                    }
                }
            }
        }
    }
}

/**
 * Payment card item
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentCard(
    payment: Payment,
    onClick: () -> Unit,
    onGenerateInvoice: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = OrganizerColors.CardDark
        ),
        shape = RoundedCornerShape(OrganizerDimensions.CardCornerRadius)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(OrganizerDimensions.CardPadding),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = payment.eventTitle,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = OrganizerColors.TextPrimary
                    ),
                    maxLines = 1
                )
                Text(
                    text = payment.clientName,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = OrganizerColors.TextSecondary
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CalendarToday,
                        contentDescription = null,
                        tint = OrganizerColors.TextSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = formatDate(payment.paymentDate),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = OrganizerColors.TextSecondary
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Filled.CreditCard,
                        contentDescription = null,
                        tint = OrganizerColors.TextSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = payment.paymentMethod.displayName,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = OrganizerColors.TextSecondary
                        )
                    )
                }
            }
            
            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = formatCurrency(payment.amount),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = OrganizerColors.Accent
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                PaymentStatusChip(payment.status)
            }
            
            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(
                        Icons.Filled.MoreVert,
                        contentDescription = "More",
                        tint = OrganizerColors.TextPrimary
                    )
                }
                
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Generate Invoice") },
                        onClick = {
                            onGenerateInvoice()
                            showMenu = false
                        },
                        leadingIcon = {
                            Icon(Icons.Filled.Receipt, contentDescription = null)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("View Details") },
                        onClick = {
                            onClick()
                            showMenu = false
                        },
                        leadingIcon = {
                            Icon(Icons.Filled.Visibility, contentDescription = null)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun PaymentStatusChip(status: PaymentStatus) {
    val backgroundColor = when (status) {
        PaymentStatus.PENDING -> OrganizerColors.PaymentPending
        PaymentStatus.COMPLETED -> OrganizerColors.PaymentCompleted
        PaymentStatus.FAILED -> OrganizerColors.PaymentFailed
        PaymentStatus.REFUNDED -> OrganizerColors.PaymentRefunded
        PaymentStatus.PARTIALLY_PAID -> OrganizerColors.PaymentPartial
    }
    
    Surface(
        color = backgroundColor.copy(alpha = 0.2f),
        shape = RoundedCornerShape(OrganizerDimensions.ChipCornerRadius)
    ) {
        Text(
            text = status.displayName,
            style = MaterialTheme.typography.labelSmall.copy(
                color = backgroundColor,
                fontWeight = FontWeight.Bold
            ),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

// Helper functions
fun formatCurrency(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.US)
    return formatter.format(amount)
}

fun formatDate(date: Date): String {
    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    return dateFormat.format(date)
}

// Sample data
fun getSampleRevenueSummary(): RevenueSummary {
    return RevenueSummary(
        totalRevenue = 325000.0,
        monthlyRevenue = 45000.0,
        yearlyRevenue = 325000.0,
        pendingPayments = 12000.0,
        completedPayments = 313000.0,
        revenueByMonth = listOf(
            MonthlyRevenue("July 2024", 42000.0, 8),
            MonthlyRevenue("August 2024", 38000.0, 7),
            MonthlyRevenue("September 2024", 55000.0, 10),
            MonthlyRevenue("October 2024", 48000.0, 9),
            MonthlyRevenue("November 2024", 62000.0, 12),
            MonthlyRevenue("December 2024", 45000.0, 8)
        ),
        revenueByEventType = mapOf(),
        topPayingClients = listOf()
    )
}

fun getSamplePayments(): List<Payment> {
    return listOf(
        Payment(
            id = "p1",
            eventId = "e1",
            eventTitle = "Smith Wedding",
            clientId = "c1",
            clientName = "John Smith",
            amount = 25000.0,
            paymentMethod = PaymentMethod.BANK_TRANSFER,
            status = PaymentStatus.COMPLETED,
            transactionId = "TXN123456",
            paymentDate = Date(),
            dueDate = null,
            description = "Advance payment",
            invoiceNumber = "INV-2024-001",
            invoiceUrl = null,
            receiptUrl = null,
            notes = "",
            createdAt = Date()
        ),
        Payment(
            id = "p2",
            eventId = "e2",
            eventTitle = "TechCorp Conference",
            clientId = "c2",
            clientName = "Tech Corp",
            amount = 40000.0,
            paymentMethod = PaymentMethod.CREDIT_CARD,
            status = PaymentStatus.PENDING,
            transactionId = null,
            paymentDate = Date(),
            dueDate = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, 7) }.time,
            description = "Final payment",
            invoiceNumber = "INV-2024-002",
            invoiceUrl = null,
            receiptUrl = null,
            notes = "",
            createdAt = Date()
        )
    )
}
