package com.giraso.shaza.ui.screens.rentals

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.giraso.shaza.domain.model.Rental
import com.giraso.shaza.domain.model.RentalStatus
import com.giraso.shaza.utils.CsvExporter
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RentalsScreen(
    navController: NavController,
    viewModel: RentalsViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val filterStatus by viewModel.filterStatus.collectAsState()
    val sortOrder by viewModel.sortOrder.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current
    val colors = MaterialTheme.colorScheme

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Locations", style = MaterialTheme.typography.titleLarge) },
                actions = {
                    IconButton(onClick = { 
                        if (state.rentals.isNotEmpty()) {
                            CsvExporter.exportRentals(context, state.rentals)
                        }
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "Export CSV")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("rentals/add") },
                containerColor = colors.primary,
                contentColor = colors.onPrimary,
                shape = RoundedCornerShape(20.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Rental")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Search and Filter Bar
            Column(modifier = Modifier.padding(16.dp)) {
                androidx.compose.material3.OutlinedTextField(
                    value = searchQuery,
                    onValueChange = viewModel::onSearchQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Rechercher un client...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = colors.surfaceColorAtElevation(2.dp),
                        focusedContainerColor = colors.surfaceColorAtElevation(1.dp),
                        unfocusedBorderColor = Color.Transparent,
                        focusedBorderColor = colors.primary.copy(alpha = 0.5f)
                    )
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Horizontal Status Filters
                androidx.compose.foundation.lazy.LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        FilterChip(
                            selected = filterStatus == null,
                            onClick = { viewModel.onFilterStatusChange(null) },
                            label = { Text("Tous") },
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                    RentalStatus.values().forEach { status ->
                        item {
                            FilterChip(
                                selected = filterStatus == status,
                                onClick = { viewModel.onFilterStatusChange(status) },
                                label = { 
                                    Text(
                                        when(status) {
                                            RentalStatus.ACTIVE -> "Actif"
                                            RentalStatus.OVERDUE -> "Retard"
                                            RentalStatus.CLOSED -> "Terminé"
                                        }
                                    ) 
                                },
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }
                }
            }

            if (state.rentals.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            modifier = Modifier.size(80.dp),
                            shape = CircleShape,
                            color = colors.surfaceVariant
                        ) {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = null,
                                modifier = Modifier.padding(20.dp),
                                tint = colors.onSurfaceVariant.copy(alpha = 0.4f)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "Aucune location trouvée",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.outline
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(state.rentals) { rental ->
                        RentalCard(
                            rental = rental,
                            onClick = {
                                if (rental.status == RentalStatus.ACTIVE || rental.status == RentalStatus.OVERDUE) {
                                    navController.navigate(com.giraso.shaza.ui.navigation.Screen.rentalReturn(rental.uuid))
                                } else {
                                    // Maybe view details?
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RentalCard(rental: Rental, onClick: () -> Unit) {
    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    val colors = MaterialTheme.colorScheme
    
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = rental.clientName ?: "Client inconnu",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${rental.items.size} vêtement(s)",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
                
                Surface(
                    color = when (rental.status) {
                        RentalStatus.ACTIVE -> Color(0xFFE3F2FD)
                        RentalStatus.OVERDUE -> Color(0xFFFFEBEE)
                        RentalStatus.CLOSED -> colors.surfaceVariant
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = when (rental.status) {
                            RentalStatus.ACTIVE -> "ACTIF"
                            RentalStatus.OVERDUE -> "RETARD"
                            RentalStatus.CLOSED -> "TERMINÉ"
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = when (rental.status) {
                            RentalStatus.ACTIVE -> Color(0xFF1976D2)
                            RentalStatus.OVERDUE -> Color(0xFFD32F2F)
                            RentalStatus.CLOSED -> colors.onSurfaceVariant
                        }
                    )
                }
            }
            
            Divider(
                modifier = Modifier.padding(vertical = 16.dp),
                thickness = 0.5.dp,
                color = colors.outline.copy(alpha = 0.1f)
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DateInfo(
                    label = "Début",
                    date = dateFormat.format(Date(rental.startDate)),
                    icon = Icons.Default.DateRange,
                    iconColor = colors.primary
                )
                
                Icon(
                    imageVector = Icons.Default.KeyboardArrowRight,
                    contentDescription = null,
                    tint = colors.outline.copy(alpha = 0.3f),
                    modifier = Modifier.size(16.dp)
                )
                
                DateInfo(
                    label = "Fin",
                    date = dateFormat.format(Date(rental.endDate)),
                    icon = Icons.Default.CheckCircle,
                    iconColor = colors.secondary
                )
            }
        }
    }
}

@Composable
fun DateInfo(label: String, date: String, icon: androidx.compose.ui.graphics.vector.ImageVector, iconColor: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(iconColor.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(14.dp))
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
            Text(date, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
        }
    }
}
