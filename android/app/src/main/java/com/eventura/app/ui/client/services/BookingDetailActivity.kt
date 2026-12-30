package com.eventura.app.ui.client.services

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.eventura.app.data.models.organizer.EventCategory
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

class BookingDetailActivity : ComponentActivity() {

    private val WRITE_EXTERNAL_STORAGE_REQUEST = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Get data from intent
        val bookingId = intent.getStringExtra("booking_id") ?: ""
        val eventName = intent.getStringExtra("event_name") ?: ""
        val eventDate = intent.getStringExtra("event_date") ?: ""
        val eventTime = intent.getStringExtra("event_time") ?: ""
        val eventVenue = intent.getStringExtra("event_venue") ?: ""
        val packageName = intent.getStringExtra("package_name") ?: ""
        val bookingStatus = intent.getStringExtra("booking_status") ?: ""
        val totalPrice = intent.getDoubleExtra("total_price", 0.0)

        setContent {
            MaterialTheme {
                BookingDetailScreen(
                    bookingId = bookingId,
                    eventName = eventName,
                    eventDate = eventDate,
                    eventTime = eventTime,
                    eventVenue = eventVenue,
                    packageName = packageName,
                    bookingStatus = bookingStatus,
                    totalPrice = totalPrice,
                    onBackClick = { finish() },
                    onDownloadInvoice = { booking ->
                        checkPermissionAndDownloadInvoice(booking)
                    }
                )
            }
        }
    }

    private fun checkPermissionAndDownloadInvoice(booking: BookingDetail) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Android 11+ - use scoped storage
            downloadInvoicePdf(booking)
        } else {
            // Android 10 and below - check permission
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE),
                    WRITE_EXTERNAL_STORAGE_REQUEST
                )
            } else {
                downloadInvoicePdf(booking)
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == WRITE_EXTERNAL_STORAGE_REQUEST) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Permission granted. Please try again.", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Permission denied. Cannot download invoice.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun downloadInvoicePdf(booking: BookingDetail) {
        try {
            val pdfDocument = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 size
            val page = pdfDocument.startPage(pageInfo)
            val canvas: Canvas = page.canvas

            // Draw PDF content
            drawInvoicePdf(canvas, booking)

            pdfDocument.finishPage(page)

            // Save PDF
            val fileName = "Invoice_${booking.bookingId}_${System.currentTimeMillis()}.pdf"
            val file = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                // Android 10+ - use Downloads directory
                File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName)
            } else {
                File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName)
            }

            val fos = FileOutputStream(file)
            pdfDocument.writeTo(fos)
            pdfDocument.close()
            fos.close()

            Toast.makeText(this, "Invoice downloaded: ${file.absolutePath}", Toast.LENGTH_LONG).show()

            // Open the PDF
            openPdfFile(file)

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error generating invoice: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun openPdfFile(file: File) {
        try {
            val uri = FileProvider.getUriForFile(
                this,
                "${packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY)
            }
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "No PDF viewer found", Toast.LENGTH_SHORT).show()
        }
    }

    private fun drawInvoicePdf(canvas: Canvas, booking: BookingDetail) {
        val paint = Paint()
        var yPos = 50f

        // Title
        paint.textSize = 24f
        paint.color = Color.parseColor("#6200EE")
        paint.isFakeBoldText = true
        canvas.drawText("INVOICE", 50f, yPos, paint)
        yPos += 40f

        // Company Info
        paint.textSize = 16f
        paint.color = Color.BLACK
        paint.isFakeBoldText = false
        canvas.drawText("Eventura Event Management", 50f, yPos, paint)
        yPos += 25f

        paint.textSize = 12f
        paint.color = Color.DKGRAY
        canvas.drawText("Email: info@eventura.com", 50f, yPos, paint)
        yPos += 20f
        canvas.drawText("Phone: +91 12345 67890", 50f, yPos, paint)
        yPos += 40f

        // Divider
        paint.strokeWidth = 2f
        paint.color = Color.LTGRAY
        canvas.drawLine(50f, yPos, 545f, yPos, paint)
        yPos += 30f

        // Invoice Details
        paint.textSize = 14f
        paint.color = Color.BLACK
        paint.isFakeBoldText = true
        canvas.drawText("Invoice Details:", 50f, yPos, paint)
        yPos += 25f

        paint.isFakeBoldText = false
        paint.textSize = 12f
        canvas.drawText("Booking ID: ${booking.bookingId}", 50f, yPos, paint)
        yPos += 20f
        canvas.drawText("Invoice Date: ${SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())}", 50f, yPos, paint)
        yPos += 20f
        canvas.drawText("Status: ${booking.status}", 50f, yPos, paint)
        yPos += 40f

        // Event Details
        paint.textSize = 14f
        paint.isFakeBoldText = true
        canvas.drawText("Event Details:", 50f, yPos, paint)
        yPos += 25f

        paint.isFakeBoldText = false
        paint.textSize = 12f
        canvas.drawText("Event: ${booking.eventName}", 50f, yPos, paint)
        yPos += 20f
        canvas.drawText("Date: ${booking.date}", 50f, yPos, paint)
        yPos += 20f
        canvas.drawText("Time: ${booking.time}", 50f, yPos, paint)
        yPos += 20f
        canvas.drawText("Venue: ${booking.venue}", 50f, yPos, paint)
        yPos += 20f
        if (booking.packageName.isNotEmpty()) {
            canvas.drawText("Package: ${booking.packageName}", 50f, yPos, paint)
            yPos += 20f
        }
        yPos += 20f

        // Divider
        paint.strokeWidth = 2f
        paint.color = Color.LTGRAY
        canvas.drawLine(50f, yPos, 545f, yPos, paint)
        yPos += 30f

        // Amount Details
        paint.textSize = 14f
        paint.color = Color.BLACK
        paint.isFakeBoldText = true
        canvas.drawText("Amount Details:", 50f, yPos, paint)
        yPos += 30f

        paint.isFakeBoldText = false
        paint.textSize = 12f

        // Subtotal
        canvas.drawText("Subtotal:", 50f, yPos, paint)
        canvas.drawText("₹${String.format("%,.2f", booking.totalPrice)}", 450f, yPos, paint)
        yPos += 25f

        // Tax (assuming 18% GST)
        val tax = booking.totalPrice * 0.18
        canvas.drawText("GST (18%):", 50f, yPos, paint)
        canvas.drawText("₹${String.format("%,.2f", tax)}", 450f, yPos, paint)
        yPos += 35f

        // Divider
        paint.strokeWidth = 1f
        paint.color = Color.LTGRAY
        canvas.drawLine(50f, yPos, 545f, yPos, paint)
        yPos += 25f

        // Total
        paint.textSize = 16f
        paint.isFakeBoldText = true
        paint.color = Color.parseColor("#6200EE")
        canvas.drawText("Total Amount:", 50f, yPos, paint)
        canvas.drawText("₹${String.format("%,.2f", booking.totalPrice + tax)}", 430f, yPos, paint)
        yPos += 50f

        // Footer
        paint.textSize = 10f
        paint.color = Color.DKGRAY
        paint.isFakeBoldText = false
        paint.textAlign = Paint.Align.CENTER
        yPos = 800f
        canvas.drawText("Thank you for choosing Eventura!", 297.5f, yPos, paint)
        yPos += 15f
        canvas.drawText("For any queries, contact us at support@eventura.com", 297.5f, yPos, paint)
    }
}

data class BookingDetail(
    val bookingId: String,
    val eventName: String,
    val date: String,
    val time: String,
    val venue: String,
    val packageName: String,
    val status: String,
    val totalPrice: Double,
    val organizerInfo: OrganizerInfo
)

data class OrganizerInfo(
    val name: String,
    val email: String,
    val phone: String,
    val businessName: String,
    val address: String,
    val website: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingDetailScreen(
    bookingId: String,
    eventName: String,
    eventDate: String,
    eventTime: String,
    eventVenue: String,
    packageName: String,
    bookingStatus: String,
    totalPrice: Double,
    onBackClick: () -> Unit,
    onDownloadInvoice: (BookingDetail) -> Unit,
    viewModel: com.eventura.app.viewmodels.ReviewViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val context = LocalContext.current
    var showContactDialog by remember { mutableStateOf(false) }
    var showReviewDialog by remember { mutableStateOf(false) }

    val reviewSuccess by viewModel.reviewSuccess.observeAsState(false)
    val errorMessage by viewModel.errorMessage.observeAsState()

    // Handle review success
    LaunchedEffect(reviewSuccess) {
        if (reviewSuccess) {
            Toast.makeText(context, "Review submitted successfully!", Toast.LENGTH_SHORT).show()
            viewModel.resetReviewState()
        }
    }

    // Handle errors
    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.clearError()
        }
    }

    // Sample organizer info (in production, fetch from API)
    val organizerInfo = remember {
        OrganizerInfo(
            name = "Rajesh Kumar",
            email = "rajesh@eventura.com",
            phone = "+91 98765 43210",
            businessName = "Eventura Event Management",
            address = "123 MG Road, Bangalore, Karnataka 560001",
            website = "www.eventura.com"
        )
    }

    val bookingDetail = remember {
        BookingDetail(
            bookingId = bookingId,
            eventName = eventName,
            date = eventDate,
            time = eventTime,
            venue = eventVenue,
            packageName = packageName,
            status = bookingStatus,
            totalPrice = totalPrice,
            organizerInfo = organizerInfo
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Booking Details") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Booking ID
            DetailItem(label = "Booking ID", value = bookingId)

            // Event Details
            DetailItem(label = "Event", value = eventName)
            DetailItem(label = "Date & Time", value = "$eventDate at $eventTime")
            DetailItem(label = "Venue", value = eventVenue)

            if (packageName.isNotEmpty()) {
                DetailItem(label = "Package", value = packageName)
            }

            // Status Badge
            DetailItem(label = "Status") {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = when (bookingStatus) {
                        "UPCOMING" -> androidx.compose.ui.graphics.Color(0xFFE3F2FD)
                        "COMPLETED" -> androidx.compose.ui.graphics.Color(0xFFE8F5E9)
                        "CANCELLED" -> androidx.compose.ui.graphics.Color(0xFFFFEBEE)
                        else -> androidx.compose.ui.graphics.Color.LightGray
                    }
                ) {
                    Text(
                        text = bookingStatus,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = when (bookingStatus) {
                            "UPCOMING" -> androidx.compose.ui.graphics.Color(0xFF1976D2)
                            "COMPLETED" -> androidx.compose.ui.graphics.Color(0xFF2E7D32)
                            "CANCELLED" -> androidx.compose.ui.graphics.Color(0xFFD32F2F)
                            else -> androidx.compose.ui.graphics.Color.DarkGray
                        }
                    )
                }
            }

            // Price
            DetailItem(label = "Total Price", value = "₹${totalPrice.toInt()}")

            Spacer(modifier = Modifier.height(24.dp))

            // Review Button for Completed Events
            if (bookingStatus == "COMPLETED") {
                Button(
                    onClick = { showReviewDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = androidx.compose.ui.graphics.Color(0xFFFFB300)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        Icons.Filled.Star,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Leave a Review")
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { onDownloadInvoice(bookingDetail) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = androidx.compose.ui.graphics.Color(0xFF6200EE)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        Icons.Filled.Download,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Download Invoice")
                }

                Button(
                    onClick = { showContactDialog = true },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = androidx.compose.ui.graphics.Color(0xFF7C4DFF)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        Icons.Filled.Support,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Contact Support")
                }
            }
        }
    }

    // Contact Support Dialog
    if (showContactDialog) {
        OrganizerContactDialog(
            organizerInfo = organizerInfo,
            onDismiss = { showContactDialog = false }
        )
    }

    // Review Dialog
    if (showReviewDialog) {
        ReviewDialog(
            onDismiss = { showReviewDialog = false },
            onSubmit = { rating, comment ->
                // Extract booking ID number from reference (e.g., "booking_1" -> 1)
                val bookingIdNumber = bookingId.replace("booking_", "").toIntOrNull() ?: 0

                viewModel.submitReview(
                    bookingType = "service", // or "package" based on booking type
                    bookingId = bookingIdNumber,
                    rating = rating,
                    comment = comment
                )
                showReviewDialog = false
            }
        )
    }
}

@Composable
fun ReviewDialog(
    onDismiss: () -> Unit,
    onSubmit: (Int, String) -> Unit
) {
    var rating by remember { mutableStateOf(0) }
    var comment by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Leave a Review",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close")
                    }
                }

                Divider()

                // Rating Section
                Column {
                    Text(
                        text = "Rating",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (i in 1..5) {
                            IconButton(
                                onClick = { rating = i },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = if (i <= rating) Icons.Filled.Star else Icons.Filled.StarBorder,
                                    contentDescription = "Rate $i stars",
                                    tint = if (i <= rating) androidx.compose.ui.graphics.Color(0xFFFFB300) else androidx.compose.ui.graphics.Color.Gray,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    }
                }

                // Comment Section
                Column {
                    Text(
                        text = "Comment",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = comment,
                        onValueChange = { comment = it },
                        placeholder = { Text("Share your experience...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        shape = RoundedCornerShape(12.dp),
                        maxLines = 5
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = { onSubmit(rating, comment) },
                        enabled = rating > 0,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = androidx.compose.ui.graphics.Color(0xFFFFB300)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Submit")
                    }
                }
            }
        }
    }
}

@Composable
fun DetailItem(
    label: String,
    value: String? = null,
    content: @Composable (() -> Unit)? = null
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = androidx.compose.ui.graphics.Color.Gray,
            fontSize = 12.sp
        )
        if (value != null) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
        content?.invoke()
    }
}

@Composable
fun OrganizerContactDialog(
    organizerInfo: OrganizerInfo,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Organizer Contact",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close")
                    }
                }

                Divider()

                // Organizer Avatar
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(androidx.compose.ui.graphics.Color(0xFFE0E0E0))
                        .align(Alignment.CenterHorizontally),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Person,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = androidx.compose.ui.graphics.Color.Gray
                    )
                }

                // Organizer Details
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Name
                    ContactInfoItem(
                        icon = Icons.Filled.Person,
                        label = "Name",
                        value = organizerInfo.name
                    )

                    // Business Name
                    ContactInfoItem(
                        icon = Icons.Filled.Business,
                        label = "Business",
                        value = organizerInfo.businessName
                    )

                    // Phone
                    ContactInfoItem(
                        icon = Icons.Filled.Phone,
                        label = "Phone",
                        value = organizerInfo.phone,
                        isClickable = true,
                        onClick = {
                            val intent = Intent(Intent.ACTION_DIAL).apply {
                                data = Uri.parse("tel:${organizerInfo.phone}")
                            }
                            context.startActivity(intent)
                        }
                    )

                    // Email
                    ContactInfoItem(
                        icon = Icons.Filled.Email,
                        label = "Email",
                        value = organizerInfo.email,
                        isClickable = true,
                        onClick = {
                            val intent = Intent(Intent.ACTION_SENDTO).apply {
                                data = Uri.parse("mailto:${organizerInfo.email}")
                            }
                            context.startActivity(intent)
                        }
                    )

                    // Address
                    ContactInfoItem(
                        icon = Icons.Filled.LocationOn,
                        label = "Address",
                        value = organizerInfo.address
                    )

                    // Website
                    ContactInfoItem(
                        icon = Icons.Filled.Language,
                        label = "Website",
                        value = organizerInfo.website,
                        isClickable = true,
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                data = Uri.parse("https://${organizerInfo.website}")
                            }
                            context.startActivity(intent)
                        }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Quick Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Call Button
                    OutlinedButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_DIAL).apply {
                                data = Uri.parse("tel:${organizerInfo.phone}")
                            }
                            context.startActivity(intent)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            Icons.Filled.Phone,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Call")
                    }

                    // WhatsApp Button
                    OutlinedButton(
                        onClick = {
                            try {
                                val phoneNumber = organizerInfo.phone.replace("[^0-9]".toRegex(), "")
                                val intent = Intent(Intent.ACTION_VIEW).apply {
                                    data = Uri.parse("https://wa.me/$phoneNumber")
                                }
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                Toast.makeText(context, "WhatsApp not installed", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            Icons.Filled.Chat,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("WhatsApp")
                    }
                }
            }
        }
    }
}

@Composable
fun ContactInfoItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    isClickable: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isClickable && onClick != null) {
                    Modifier
                } else {
                    Modifier
                }
            ),
        colors = CardDefaults.cardColors(
            containerColor = androidx.compose.ui.graphics.Color(0xFFF5F5F5)
        ),
        shape = RoundedCornerShape(8.dp),
        onClick = onClick ?: {}
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = androidx.compose.ui.graphics.Color(0xFF6200EE),
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = androidx.compose.ui.graphics.Color.Gray,
                    fontSize = 11.sp
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
            }
            if (isClickable) {
                Icon(
                    Icons.Filled.ChevronRight,
                    contentDescription = null,
                    tint = androidx.compose.ui.graphics.Color.Gray,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}