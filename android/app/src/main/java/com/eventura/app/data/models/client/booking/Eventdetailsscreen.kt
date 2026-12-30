package com.eventura.app.ui.client.booking

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import android.util.Log
import com.eventura.app.data.models.client.EventDetails
import com.eventura.app.data.models.organizer.EventCategory
import com.eventura.app.viewmodel.IBookingViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDetailsScreen(
    viewModel: IBookingViewModel,
    onNext: () -> Unit
) {
    var selectedEventType by remember { mutableStateOf(EventCategory.WEDDING) }
    var eventName by remember { mutableStateOf("") }
    var eventDate by remember { mutableStateOf("") }
    var eventTime by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("4-8 hours") }
    var venue by remember { mutableStateOf("") }
    var guestCount by remember { mutableStateOf("") }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showDurationPicker by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Event Details",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Tell us about your event",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )
        }

        // Event Type
        item {
            Column {
                Text(
                    text = "Event Type *",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))

                EventCategorySelector(
                    selectedCategory = selectedEventType,
                    onCategorySelected = { selectedEventType = it }
                )
            }
        }

        // Event Name (Optional)
        item {
            OutlinedTextField(
                value = eventName,
                onValueChange = { eventName = it },
                label = { Text("Event Name (Optional)") },
                placeholder = { Text("Enter the event name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        // Event Date
        item {
            OutlinedTextField(
                value = eventDate,
                onValueChange = { },
                label = { Text("Event Date *") },
                placeholder = { Text("Select date") },
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
                trailingIcon = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(Icons.Filled.CalendarToday, "Select date")
                    }
                },
                singleLine = true
            )
        }

        // Event Time
        item {
            OutlinedTextField(
                value = eventTime,
                onValueChange = { },
                label = { Text("Event Time *") },
                placeholder = { Text("Select time") },
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
                trailingIcon = {
                    IconButton(onClick = { showTimePicker = true }) {
                        Icon(Icons.Filled.Schedule, "Select time")
                    }
                },
                singleLine = true
            )
        }

        // Duration
        item {
            OutlinedTextField(
                value = duration,
                onValueChange = { },
                label = { Text("Duration *") },
                placeholder = { Text("Select duration") },
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
                trailingIcon = {
                    IconButton(onClick = { showDurationPicker = true }) {
                        Icon(Icons.Filled.Schedule, "Select duration")
                    }
                },
                singleLine = true
            )
        }

        // Venue
        item {
            OutlinedTextField(
                value = venue,
                onValueChange = { venue = it },
                label = { Text("Venue / Location *") },
                placeholder = { Text("Enter the venue name") },
                leadingIcon = { Icon(Icons.Filled.LocationOn, "Venue") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 2
            )
        }

        // Guest Count
        item {
            OutlinedTextField(
                value = guestCount,
                onValueChange = {
                    if (it.isEmpty() || it.all { char -> char.isDigit() }) {
                        guestCount = it
                    }
                },
                label = { Text("Expected Guest Count *") },
                placeholder = { Text("Enter number of guests") },
                leadingIcon = { Icon(Icons.Filled.Group, "Guests") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )
        }

        // Next Button
        item {
            Button(
                onClick = {
                    // Validate
                    if (eventDate.isNotEmpty() && eventTime.isNotEmpty() &&
                        venue.isNotEmpty() && guestCount.isNotEmpty()) {

                        // Create EventDetails object
                        val eventDetails = EventDetails(
                            eventType = selectedEventType,
                            eventName = eventName.ifEmpty { null },
                            eventDate = parseDate(eventDate),
                            eventTime = eventTime,
                            duration = duration,
                            venue = venue,
                            guestCount = guestCount.toIntOrNull() ?: 0
                        )

                        // Log the event details
                        Log.d("EventDetailsScreen", "Event details: $eventDetails")

                        // Save to ViewModel
                        viewModel.updateEventDetails(eventDetails)

                        // Log confirmation
                        Log.d("EventDetailsScreen", "Saved to ViewModel, calling onNext")

                        // Navigate to next screen
                        onNext()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = eventDate.isNotEmpty() && eventTime.isNotEmpty() &&
                        venue.isNotEmpty() && guestCount.isNotEmpty()
            ) {
                Text("Next: Customize Service")
            }
        }

        item {
            Spacer(Modifier.height(24.dp))
        }
    }

    // Date Picker Dialog
    if (showDatePicker) {
        DatePickerDialog(
            onDateSelected = { selectedDate ->
                eventDate = selectedDate
                showDatePicker = false
                Log.d("EventDetailsScreen", "Date selected: $selectedDate")
            },
            onDismiss = { showDatePicker = false }
        )
    }

    // Time Picker Dialog
    if (showTimePicker) {
        TimePickerDialog(
            onTimeSelected = { selectedTime ->
                eventTime = selectedTime
                showTimePicker = false
            },
            onDismiss = { showTimePicker = false }
        )
    }

    // Duration Picker Dialog
    if (showDurationPicker) {
        DurationPickerDialog(
            onDurationSelected = { selectedDuration ->
                duration = selectedDuration
                showDurationPicker = false
            },
            onDismiss = { showDurationPicker = false }
        )
    }
}

@Composable
fun EventCategorySelector(
    selectedCategory: EventCategory,
    onCategorySelected: (EventCategory) -> Unit
) {
    val categories = listOf(
        EventCategory.WEDDING to "Wedding",
        EventCategory.BIRTHDAY to "Birthday",
        EventCategory.CORPORATE to "Corporate",
        EventCategory.PARTY to "Party",
        EventCategory.OTHER to "Other"
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        categories.chunked(2).forEach { rowCategories ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowCategories.forEach { (category, name) ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { onCategorySelected(category) },
                        label = { Text(name) },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF6200EE),
                            selectedLabelColor = Color.White
                        )
                    )
                }
                // Add empty space if odd number
                if (rowCategories.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerDialog(
    onDateSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    // Use Material3 DatePicker
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = System.currentTimeMillis()
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    // Format the selected date
                    datePickerState.selectedDateMillis?.let { millis ->
                        val date = Date(millis)
                        val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                        val formattedDate = formatter.format(date)
                        Log.d("DatePickerDialog", "Selected date: $formattedDate (millis: $millis)")
                        onDateSelected(formattedDate)
                    }
                }
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}

@Composable
fun TimePickerDialog(
    onTimeSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val times = listOf(
        "09:00 AM", "10:00 AM", "11:00 AM", "12:00 PM",
        "01:00 PM", "02:00 PM", "03:00 PM", "04:00 PM",
        "05:00 PM", "06:00 PM", "07:00 PM", "08:00 PM"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Event Time") },
        text = {
            LazyColumn {
                items(times.size) { index ->
                    TextButton(
                        onClick = { onTimeSelected(times[index]) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(times[index])
                    }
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

@Composable
fun DurationPickerDialog(
    onDurationSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val durations = listOf(
        "2-3 hours",
        "4 hours",
        "4-8 hours",
        "6-8 hours",
        "Full day",
        "Multiple days"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Duration") },
        text = {
            Column {
                durations.forEach { duration ->
                    TextButton(
                        onClick = { onDurationSelected(duration) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(duration)
                    }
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

private fun parseDate(dateString: String): Date {
    return try {
        val format = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        format.parse(dateString) ?: Date()
    } catch (e: Exception) {
        Date()
    }
}