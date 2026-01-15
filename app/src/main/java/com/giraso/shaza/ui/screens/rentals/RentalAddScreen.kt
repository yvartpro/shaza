package com.giraso.shaza.ui.screens.rentals

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.giraso.shaza.domain.model.Client
import com.giraso.shaza.domain.model.Garment
import com.giraso.shaza.ui.components.GirasoPrimaryButton
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RentalAddScreen(
    navController: NavController,
    viewModel: RentalAddViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()
    var showClientPicker by remember { mutableStateOf(false) }
    var showGarmentPicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Nouvelle Location") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            
            // Client Selection
            Text("Client", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showClientPicker = true },
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = state.selectedClient?.name ?: "Sélectionner un client",
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (state.selectedClient != null) 
                            MaterialTheme.colorScheme.onSurface 
                        else 
                            MaterialTheme.colorScheme.outline
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Garments Selection
            Text("Vêtements (${state.selectedGarments.size})", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showGarmentPicker = true },
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    if (state.selectedGarments.isEmpty()) {
                        Text(
                            text = "Sélectionner des vêtements",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.outline
                        )
                    } else {
                        state.selectedGarments.forEach { garment ->
                            Text(
                                text = "• ${garment.id}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Dates (simplified - using current date and +7 days)
            Text("Période", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            
            val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Début: ${dateFormat.format(Date(state.startDate))}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Fin: ${dateFormat.format(Date(state.endDate))}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            GirasoPrimaryButton(
                text = "Créer la location",
                onClick = {
                    viewModel.saveRental {
                        navController.popBackStack()
                    }
                },
                enabled = state.selectedClient != null && state.selectedGarments.isNotEmpty()
            )
        }
    }
    
    // Client Picker Dialog
    if (showClientPicker) {
        AlertDialog(
            onDismissRequest = { showClientPicker = false },
            title = { Text("Sélectionner un client") },
            text = {
                LazyColumn {
                    items(state.availableClients) { client ->
                        ClientPickerItem(
                            client = client,
                            isSelected = state.selectedClient == client,
                            onClick = {
                                viewModel.onClientSelected(client)
                                showClientPicker = false
                            }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showClientPicker = false }) {
                    Text("Annuler")
                }
            }
        )
    }
    
    // Garment Picker Dialog
    if (showGarmentPicker) {
        AlertDialog(
            onDismissRequest = { showGarmentPicker = false },
            title = { Text("Sélectionner des vêtements") },
            text = {
                LazyColumn {
                    items(state.availableGarments) { garment ->
                        GarmentPickerItem(
                            garment = garment,
                            isSelected = state.selectedGarments.contains(garment),
                            onClick = { viewModel.toggleGarmentSelection(garment) }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showGarmentPicker = false }) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
fun ClientPickerItem(
    client: Client,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isSelected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        } else {
            Spacer(modifier = Modifier.width(24.dp))
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(text = client.name, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = client.phone,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline
            )
        }
    }
}

@Composable
fun GarmentPickerItem(
    garment: Garment,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = isSelected,
            onCheckedChange = { onClick() }
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = garment.id, style = MaterialTheme.typography.bodyLarge)
    }
}
