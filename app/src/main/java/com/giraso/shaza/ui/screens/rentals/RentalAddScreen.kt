package com.giraso.shaza.ui.screens.rentals

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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
    val colors = MaterialTheme.colorScheme

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Nouvelle Location", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Retour")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(10.dp))
            
            // Client Selection Container
            SelectionContainer(
                title = "Choisir le client",
                isSelected = state.selectedClient != null,
                onClick = { showClientPicker = true }
            ) {
                if (state.selectedClient != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(modifier = Modifier.size(40.dp), shape = CircleShape, color = colors.primaryContainer) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Person, null, tint = colors.primary, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(state.selectedClient!!.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                            Text(state.selectedClient!!.phone, style = MaterialTheme.typography.bodySmall, color = colors.outline)
                        }
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Add, null, tint = colors.outline)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Aucun client sélectionné", color = colors.outline)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Garments Selection Container
            SelectionContainer(
                title = "Vêtements à louer",
                isSelected = state.selectedGarments.isNotEmpty(),
                onClick = { showGarmentPicker = true }
            ) {
                if (state.selectedGarments.isNotEmpty()) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        state.selectedGarments.forEach { garment ->
                            SuggestionChip(
                                onClick = { viewModel.toggleGarmentSelection(garment) },
                                label = { Text(garment.id) },
                                colors = SuggestionChipDefaults.suggestionChipColors(
                                    containerColor = colors.secondaryContainer.copy(alpha = 0.5f),
                                    labelColor = colors.onSecondaryContainer
                                ),
                                border = null,
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.ShoppingCart, null, tint = colors.outline)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sélectionner des articles", color = colors.outline)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Period / Date Section
            Text("Période de location", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            
            val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = colors.surfaceColorAtElevation(1.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, colors.outline.copy(alpha = 0.1f))
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DateItem(label = "Sortie", date = dateFormat.format(Date(state.startDate)), icon = Icons.Default.DateRange)
                    Icon(Icons.Default.KeyboardArrowRight, null, tint = colors.outline.copy(alpha = 0.4f))
                    DateItem(label = "Retour prévu", date = dateFormat.format(Date(state.endDate)), icon = Icons.Default.CheckCircle)
                }
            }
            
            Spacer(modifier = Modifier.height(40.dp))
            
            GirasoPrimaryButton(
                text = "Confirmer la location",
                onClick = {
                    viewModel.saveRental {
                        navController.popBackStack()
                    }
                },
                enabled = state.selectedClient != null && state.selectedGarments.isNotEmpty(),
                modifier = Modifier.padding(bottom = 32.dp)
            )
        }
    }
    
    // Client Picker Bottom Sheet
    if (showClientPicker) {
        ModalBottomSheet(
            onDismissRequest = { showClientPicker = false },
            dragHandle = { BottomSheetDefaults.DragHandle() }
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 32.dp)) {
                Text("Sélectionner un client", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
                
                LazyColumn(modifier = Modifier.heightIn(max = 400.dp)) {
                    items(state.availableClients) { client ->
                        ClientPickerRow(
                            client = client,
                            isSelected = state.selectedClient == client,
                            onClick = {
                                viewModel.onClientSelected(client)
                                showClientPicker = false
                            }
                        )
                    }
                }
            }
        }
    }
    
    // Garment Picker Bottom Sheet
    if (showGarmentPicker) {
        ModalBottomSheet(
            onDismissRequest = { showGarmentPicker = false },
            dragHandle = { BottomSheetDefaults.DragHandle() }
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 32.dp)) {
                Text("Choisir les vêtements", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
                
                LazyColumn(modifier = Modifier.heightIn(max = 400.dp)) {
                    items(state.availableGarments) { garment ->
                        GarmentPickerRow(
                            garment = garment,
                            isSelected = state.selectedGarments.contains(garment),
                            onClick = { viewModel.toggleGarmentSelection(garment) }
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                GirasoPrimaryButton(text = "Terminer (${state.selectedGarments.size})", onClick = { showGarmentPicker = false })
            }
        }
    }
}

@Composable
fun SelectionContainer(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Column {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))
        Surface(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = if (isSelected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
            border = androidx.compose.foundation.BorderStroke(
                1.dp, 
                if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.3f) 
                else MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)
            )
        ) {
            Box(modifier = Modifier.padding(20.dp)) {
                content()
            }
        }
    }
}

@Composable
fun DateItem(label: String, date: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
            Text(date, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ClientPickerRow(client: Client, isSelected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = isSelected, onClick = onClick)
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(client.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            Text(client.phone, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
        }
    }
}

@Composable
fun GarmentPickerRow(garment: Garment, isSelected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = isSelected, onCheckedChange = { onClick() })
        Spacer(modifier = Modifier.width(8.dp))
        Text(garment.id, style = MaterialTheme.typography.bodyLarge)
    }
}
