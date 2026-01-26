package com.giraso.shaza.ui.screens.garments

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.giraso.shaza.domain.model.Garment
import com.giraso.shaza.domain.model.GarmentStatus
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GarmentsScreen(
    navController: NavController,
    viewModel: GarmentsViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val filterStatus by viewModel.filterStatus.collectAsState()
    val colors = MaterialTheme.colorScheme

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Garde-robe", style = MaterialTheme.typography.titleLarge) },
                actions = {
                    IconButton(onClick = { /* Sort logic */ }) {
                        Icon(Icons.Default.List, contentDescription = "Sort")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { navController.navigate(com.giraso.shaza.ui.navigation.Screen.GarmentsAdd.route) },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Ajouter") },
                containerColor = colors.primary,
                contentColor = colors.onPrimary,
                shape = RoundedCornerShape(20.dp)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            // Search Bar
            androidx.compose.material3.OutlinedTextField(
                value = searchQuery,
                onValueChange = viewModel::onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Rechercher un vêtement...") },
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

            // Status Filter Chips
            androidx.compose.foundation.lazy.LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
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
                GarmentStatus.values().forEach { status ->
                    item {
                        FilterChip(
                            selected = filterStatus == status,
                            onClick = { viewModel.onFilterStatusChange(status) },
                            label = { 
                                Text(
                                    when(status) {
                                        GarmentStatus.AVAILABLE -> "Disponible"
                                        GarmentStatus.RENTED -> "Loué"
                                        GarmentStatus.LOST -> "Perdu"
                                        GarmentStatus.MAINTENANCE -> "Maint."
                                    }
                                )
                            },
                            shape = RoundedCornerShape(12.dp)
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
                    Text("Error: ${state.error}", color = colors.error)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(state.garments) { garment ->
                        GarmentCard(
                            garment = garment,
                            onClick = {
                                navController.navigate(com.giraso.shaza.ui.navigation.Screen.garmentEdit(garment.uuid))
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GarmentCard(garment: Garment, onClick: () -> Unit) {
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
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(colors.surfaceVariant)
            ) {
                if (garment.localImagePath != null || garment.imageUrl != null) {
                    coil.compose.AsyncImage(
                        model = garment.localImagePath ?: garment.imageUrl,
                        contentDescription = "Garment Image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = null,
                        tint = colors.onSurfaceVariant.copy(alpha = 0.3f),
                        modifier = Modifier.size(48.dp).align(Alignment.Center)
                    )
                }
                
                // Status Badge in top-right
                Surface(
                    color = when(garment.status) {
                        GarmentStatus.AVAILABLE -> Color(0xFF4CAF50)
                        GarmentStatus.RENTED -> colors.primary
                        GarmentStatus.LOST -> colors.error
                        GarmentStatus.MAINTENANCE -> colors.tertiary
                    },
                    modifier = Modifier
                        .padding(8.dp)
                        .align(Alignment.TopEnd),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = when(garment.status) {
                            GarmentStatus.AVAILABLE -> "Dispo"
                            GarmentStatus.RENTED -> "Loué"
                            else -> garment.status.name.take(5)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = garment.id,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1
                )
                if (garment.syncStatus != com.giraso.shaza.domain.model.SyncStatus.SYNCED) {
                    Text(
                        text = "Non synchronisé",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.outline
                    )
                }
            }
        }
    }
}
