package com.giraso.shaza.ui.screens.rentals

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.giraso.shaza.ui.components.GirasoPrimaryButton
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RentalEditScreen(
    navController: NavController,
    rentalUuid: String,
    viewModel: RentalEditViewModel = koinViewModel { parametersOf(rentalUuid) }
) {
    val state by viewModel.state.collectAsState()
    
    // Date Picker State
    val datePickerState = rememberDatePickerState()
    var showDatePicker by remember { androidx.compose.runtime.mutableStateOf(false) }
    var isSelectingStartDate by remember { androidx.compose.runtime.mutableStateOf(true) }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { date ->
                        if (isSelectingStartDate) {
                            viewModel.onStartDateChange(date)
                        } else {
                            viewModel.onEndDateChange(date)
                        }
                    }
                    showDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Annuler")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Modifier Location") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Retour")
                    }
                }
            )
        }
    ) { padding ->
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (state.error != null && state.rental == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Erreur: ${state.error}", color = MaterialTheme.colorScheme.error)
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

                // Client Info (Read-only)
                OutlinedTextField(
                    value = state.clientName ?: "Client inconnu",
                    onValueChange = {},
                    label = { Text("Client") },
                    readOnly = true,
                    enabled = false,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Start Date
                OutlinedTextField(
                    value = if (state.startDate > 0) dateFormat.format(Date(state.startDate)) else "",
                    onValueChange = {},
                    label = { Text("Date de début") },
                    readOnly = true,
                    trailingIcon = {
                        IconButton(onClick = {
                            isSelectingStartDate = true
                             // datePickerState.setSelection(state.startDate) // API differences might need handling
                            showDatePicker = true
                        }) {
                            Icon(Icons.Default.DateRange, contentDescription = "Select Start Date")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // End Date
                OutlinedTextField(
                    value = if (state.endDate > 0) dateFormat.format(Date(state.endDate)) else "",
                    onValueChange = {},
                    label = { Text("Date de fin") },
                    readOnly = true,
                    trailingIcon = {
                        IconButton(onClick = {
                            isSelectingStartDate = false
                             // datePickerState.setSelection(state.endDate)
                            showDatePicker = true
                        }) {
                            Icon(Icons.Default.DateRange, contentDescription = "Select End Date")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                if (state.error != null && state.rental != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = state.error ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Items Management
                Text(
                    "Articles loués (${state.rental?.items?.size ?: 0})",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                // Add Item Row
                var newItemId by remember { androidx.compose.runtime.mutableStateOf("") }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newItemId,
                        onValueChange = { newItemId = it },
                        label = { Text("Code Vêtement") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { 
                            if (newItemId.isNotBlank()) {
                                viewModel.addGarment(newItemId)
                                newItemId = ""
                            }
                        },
                        enabled = newItemId.isNotBlank()
                    ) {
                        Text("Ajouter")
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Items List
                state.rental?.items?.forEach { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = item.garmentId ?: "N/A",
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                            IconButton(onClick = { viewModel.removeGarment(item.uuid) }) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Remove",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                GirasoPrimaryButton(
                    text = "Enregistrer",
                    onClick = {
                        viewModel.updateRental {
                            navController.popBackStack()
                        }
                    },
                    enabled = state.startDate > 0 && state.endDate > 0
                )
            }
        }
    }
}
