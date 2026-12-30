@file:OptIn(ExperimentalMaterial3Api::class)

package com.eventura.app.ui.organizer.events

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import com.eventura.app.viewmodel.EditPackageViewModel
import kotlinx.coroutines.delay

@Composable
fun OrganizerEditPackageScreen(
    packageId: Int,
    onBack: () -> Unit,
    viewModel: EditPackageViewModel = hiltViewModel()
) {

    // ✅ Snackbar state (KEPT)
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(packageId) {
        viewModel.loadPackage(packageId)
    }

    // ✅ FIXED: One-time navigation event listener (ONLY REAL FIX)
    LaunchedEffect(Unit) {
        viewModel.navigateBackEvent.collect {
            snackbarHostState.showSnackbar("Package updated successfully")
            delay(400)
            onBack()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Edit Package") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->

        when {
            viewModel.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            viewModel.packageData != null -> {
                val pkg = viewModel.packageData!!

                Column(
                    modifier = Modifier
                        .padding(padding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    OutlinedTextField(
                        value = pkg.name,
                        onValueChange = {
                            viewModel.updateField(name = it)
                        },
                        label = { Text("Package Name") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = pkg.description,
                        onValueChange = {
                            viewModel.updateField(description = it)
                        },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = pkg.price.toString(),
                        onValueChange = {
                            viewModel.updateField(
                                price = it.toDoubleOrNull() ?: pkg.price
                            )
                        },
                        label = { Text("Price") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            viewModel.savePackage()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !viewModel.isSaving
                    ) {
                        if (viewModel.isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Save Changes")
                        }
                    }
                }
            }
        }
    }
}
