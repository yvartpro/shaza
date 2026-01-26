package com.giraso.shaza.ui.screens.rentals

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.giraso.shaza.domain.model.Rental
import com.giraso.shaza.domain.model.RentalStatus
import com.giraso.shaza.utils.CsvExporter
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.*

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

    Scaffold(
        topBar = {
            @OptIn(ExperimentalMaterial3Api::class)
            CenterAlignedTopAppBar(
                title = { Text("Locations") },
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
                onClick = { navController.navigate("rentals/add") }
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
             // Search and Filters
            Column(modifier = Modifier.padding(16.dp)) {
                // Search Bar
                androidx.compose.material3.OutlinedTextField(
                    value = searchQuery,
                    onValueChange = viewModel::onSearchQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Rechercher (Client)") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                Icon(Icons.Filled.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Filters Row (Horizontal Scroll)
                androidx.compose.foundation.lazy.LazyRow(
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        FilterChip(
                            selected = filterStatus == null,
                            onClick = { viewModel.onFilterStatusChange(null) },
                            label = { Text("Tous") }
                        )
                    }
                    com.giraso.shaza.domain.model.RentalStatus.values().forEach { status ->
                        item {
                            FilterChip(
                                selected = filterStatus == status,
                                onClick = { viewModel.onFilterStatusChange(status) },
                                label = { 
                                    Text(
                                        when(status) {
                                            com.giraso.shaza.domain.model.RentalStatus.ACTIVE -> "Actif"
                                            com.giraso.shaza.domain.model.RentalStatus.OVERDUE -> "Retard"
                                            com.giraso.shaza.domain.model.RentalStatus.CLOSED -> "Terminé"
                                        }
                                    ) 
                                },
                                leadingIcon = if (filterStatus == status) {
                                    { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                } else null
                            )
                        }
                    }
                }
                
                // Sort Toggle
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.material3.TextButton(onClick = {
                        val nextOrder = when (sortOrder) {
                            RentalSortOrder.DATE_DESC -> RentalSortOrder.DATE_ASC
                            RentalSortOrder.DATE_ASC -> RentalSortOrder.DATE_DESC
                        }
                        viewModel.onSortOrderChange(nextOrder)
                    }) {
                        Icon(Icons.Filled.List, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            when(sortOrder) {
                                RentalSortOrder.DATE_DESC -> "Récents"
                                RentalSortOrder.DATE_ASC -> "Anciens"
                            }
                        )
                    }
                }
            }

            if (state.rentals.isEmpty() && searchQuery.isEmpty() && filterStatus == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.outline
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "Aucune location",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.rentals) { rental ->
                        RentalItem(
                            rental = rental,
                            onClick = {
                                // Navigate to return screen for active/overdue rentals
                                if (rental.status == RentalStatus.ACTIVE || rental.status == RentalStatus.OVERDUE) {
                                    navController.navigate(com.giraso.shaza.ui.navigation.Screen.rentalReturn(rental.uuid))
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
fun RentalItem(rental: Rental, onClick: () -> Unit = {}) {
    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = rental.clientName ?: "Client",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.outline
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${dateFormat.format(Date(rental.startDate))} → ${dateFormat.format(Date(rental.endDate))}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                    
                    if (rental.items.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${rental.items.size} vêtement(s)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
                
                // Status Badge
                Surface(
                    color = when (rental.status) {
                        RentalStatus.ACTIVE -> MaterialTheme.colorScheme.primaryContainer
                        RentalStatus.OVERDUE -> MaterialTheme.colorScheme.errorContainer
                        RentalStatus.CLOSED -> MaterialTheme.colorScheme.surfaceVariant
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = when (rental.status) {
                            RentalStatus.ACTIVE -> "Actif"
                            RentalStatus.OVERDUE -> "En retard"
                            RentalStatus.CLOSED -> "Terminé"
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = when (rental.status) {
                            RentalStatus.ACTIVE -> MaterialTheme.colorScheme.onPrimaryContainer
                            RentalStatus.OVERDUE -> MaterialTheme.colorScheme.onErrorContainer
                            RentalStatus.CLOSED -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }
    }
}
