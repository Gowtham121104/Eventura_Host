package com.eventura.app.ui.client.events

import android.os.Bundle
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import com.google.gson.Gson
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.rememberAsyncImagePainter
import com.eventura.app.ui.theme.EventuraTheme

@OptIn(ExperimentalMaterial3Api::class)
class EventDetailsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val eventName = intent.getStringExtra("event_name") ?: "Event"
        val pricing = loadPricing()
        setContent {
            EventuraTheme {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("$eventName Details") },
                            navigationIcon = {
                                IconButton(onClick = { finish() }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                                }
                            }
                        )
                    }
                ) { inner ->
                    EventDetailsContent(modifier = Modifier.padding(inner), eventName = eventName, pricing = pricing)
                }
            }
        }
    }
}

@Composable
private fun EventDetailsContent(modifier: Modifier = Modifier, eventName: String, pricing: PricingConfig?) {
    val base = pricing?.base?.get(eventName) ?: 15000
    val basePrice = remember { mutableStateOf(base) }
    val services = remember {
        mutableStateListOf(*((pricing?.services ?: emptyList()).map { ServiceOption(it.name, it.price, false) }.toTypedArray()))
    }
    val reviewVisible = remember { mutableStateOf(false) }
    val selectedServices = services.filter { it.selected }
    val total = basePrice.value + selectedServices.sumOf { it.price }

    LazyColumn(modifier = modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Text(text = eventName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
        item {
            val images = remember(eventName) {
                when (eventName.lowercase()) {
                    "wedding" -> listOf("https://picsum.photos/seed/wedding1/800/500", "https://picsum.photos/seed/wedding2/800/500", "https://picsum.photos/seed/wedding3/800/500")
                    "birthday" -> listOf("https://picsum.photos/seed/birthday1/800/500", "https://picsum.photos/seed/birthday2/800/500")
                    "corporate meet", "corporate" -> listOf("https://picsum.photos/seed/corporate1/800/500", "https://picsum.photos/seed/corporate2/800/500")
                    else -> listOf("https://picsum.photos/seed/event1/800/500", "https://picsum.photos/seed/event2/800/500")
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(images.size) { i ->
                    Card(shape = RoundedCornerShape(12.dp)) {
                        androidx.compose.foundation.Image(
                            painter = rememberAsyncImagePainter(images[i]),
                            contentDescription = null,
                            modifier = Modifier.size(280.dp, 160.dp),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }
        }
        item { Text(text = "Customize your package", style = MaterialTheme.typography.titleMedium) }
        item {
            Card(shape = RoundedCornerShape(12.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Select Package")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { basePrice.value = 15000 }) { Text("Basic") }
                        Button(onClick = { basePrice.value = 22000 }) { Text("Premium") }
                        Button(onClick = { basePrice.value = 12000 }) { Text("Custom") }
                    }
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(12.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Add/Remove Services")
                    services.forEachIndexed { index, s ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("${s.name} (₹${s.price})")
                            if (!s.selected) {
                                IconButton(onClick = { services[index] = s.copy(selected = true) }) { Icon(Icons.Filled.Add, null) }
                            } else {
                                IconButton(onClick = { services[index] = s.copy(selected = false) }) { Icon(Icons.Filled.Delete, null) }
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(onClick = { reviewVisible.value = true }, enabled = selectedServices.isNotEmpty()) { Text("Review") }
                    }
                }
            }
        }
        item {
            val ctx = LocalContext.current
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Total: ₹$total", style = MaterialTheme.typography.titleMedium)
                Button(onClick = { Toast.makeText(ctx, "Proceed to booking", Toast.LENGTH_SHORT).show() }) { Text("Book Event") }
            }
        }
    }

    if (reviewVisible.value) {
        Dialog(onDismissRequest = { reviewVisible.value = false }) {
            Card(shape = RoundedCornerShape(12.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.fillMaxWidth()) {
                        Text("Review Package", style = MaterialTheme.typography.titleMedium)
                        IconButton(onClick = { reviewVisible.value = false }, modifier = Modifier.align(Alignment.TopEnd)) {
                            Icon(Icons.Filled.Delete, null)
                        }
                    }
                    Text("Selected Base: ₹${basePrice.value}")
                    selectedServices.forEach { s ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(s.name)
                            Text("₹${s.price}")
                        }
                    }
                    HorizontalDivider()
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Total")
                        Text("₹$total", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

private data class ServiceOption(val name: String, val price: Int, val selected: Boolean)
private data class PricingConfig(val base: Map<String, Int>, val services: List<ServicePrice>)
private data class ServicePrice(val name: String, val price: Int)

private fun ComponentActivity.loadPricing(): PricingConfig? = try {
    val input = assets.open("services.json").bufferedReader().use { it.readText() }
    Gson().fromJson(input, PricingConfig::class.java)
} catch (_: Exception) { null }
