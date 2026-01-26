package com.giraso.shaza.ui.screens.garments

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.giraso.shaza.domain.model.Garment
import org.koin.androidx.compose.koinViewModel

@Composable
fun GarmentsScreen(
    navController: NavController,
    viewModel: GarmentsViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val filterStatus by viewModel.filterStatus.collectAsState()
    val sortOrder by viewModel.sortOrder.collectAsState()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate(com.giraso.shaza.ui.navigation.Screen.GarmentsAdd.route) }) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            // Search and Filters
            Column(modifier = Modifier.padding(16.dp)) {
                // Search Bar
                androidx.compose.material3.OutlinedTextField(
                    value = searchQuery,
                    onValueChange = viewModel::onSearchQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Rechercher (Code)") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            androidx.compose.material3.IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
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
                    com.giraso.shaza.domain.model.GarmentStatus.values().forEach { status ->
                        item {
                            FilterChip(
                                selected = filterStatus == status,
                                onClick = { viewModel.onFilterStatusChange(status) },
                                label = { 
                                    Text(
                                        when(status) {
                                            com.giraso.shaza.domain.model.GarmentStatus.AVAILABLE -> "Dispo"
                                            com.giraso.shaza.domain.model.GarmentStatus.RENTED -> "Loué"
                                            com.giraso.shaza.domain.model.GarmentStatus.LOST -> "Perdu"
                                            com.giraso.shaza.domain.model.GarmentStatus.MAINTENANCE -> "Maint."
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
                            SortOrder.DATE_DESC -> SortOrder.DATE_ASC
                            SortOrder.DATE_ASC -> SortOrder.NAME_ASC
                            SortOrder.NAME_ASC -> SortOrder.DATE_DESC
                        }
                        viewModel.onSortOrderChange(nextOrder)
                    }) {
                        Icon(Icons.Filled.List, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            when(sortOrder) {
                                SortOrder.DATE_DESC -> "Récents"
                                SortOrder.DATE_ASC -> "Anciens"
                                SortOrder.NAME_ASC -> "Nom A-Z"
                            }
                        )
                    }
                }
            }

            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (state.error != null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Error: ${state.error}")
                }
            } else {
                GarmentList(garments = state.garments, navController = navController)
            }
        }
    }
}

@Composable
fun GarmentList(garments: List<Garment>, navController: NavController) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(garments) { garment ->
            GarmentItem(
                garment = garment,
                onClick = {
                    navController.navigate(com.giraso.shaza.ui.navigation.Screen.garmentEdit(garment.uuid))
                }
            )
        }
    }
}

@Composable
fun GarmentItem(garment: Garment, onClick: () -> Unit = {}) {
    androidx.compose.material3.Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        ListItem(
            headlineContent = { Text(garment.id, style = MaterialTheme.typography.titleMedium) },
            supportingContent = { 
                Column {
                    Text("Status: ${garment.status.name}", style = MaterialTheme.typography.bodyMedium)
                    if (garment.syncStatus != com.giraso.shaza.domain.model.SyncStatus.SYNCED) {
                        Text(
                            "Sync: ${garment.syncStatus}", 
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            },
            leadingContent = {
                Box(
                    modifier = Modifier
                        .size(56.dp)
//                        .shape(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    if (garment.localImagePath != null || garment.imageUrl != null) {
                         coil.compose.AsyncImage(
                            model = coil.request.ImageRequest.Builder(androidx.compose.ui.platform.LocalContext.current)
                                .data(garment.localImagePath ?: garment.imageUrl)
                                .crossfade(true)
                                .build(),
                            contentDescription = "Garment Image",
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Add, // Placeholder
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            trailingContent = {
                // Optional: Action button or Status dot
            }
        )
    }
}
