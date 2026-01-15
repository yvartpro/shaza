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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate(com.giraso.shaza.ui.navigation.Screen.GarmentsAdd.route) }) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (state.error != null) {
                Text("Error: ${state.error}", modifier = Modifier.align(Alignment.Center))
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
