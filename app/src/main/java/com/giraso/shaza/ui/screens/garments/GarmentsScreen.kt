package com.giraso.shaza.ui.screens.garments

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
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
                GarmentList(garments = state.garments)
            }
        }
    }
}

@Composable
fun GarmentList(garments: List<Garment>) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(garments) { garment ->
            GarmentItem(garment)
        }
    }
}

@Composable
fun GarmentItem(garment: Garment) {
    ListItem(
        headlineContent = { Text(garment.id) },
        supportingContent = { Text(garment.status.name) },
        leadingContent = {
            // TODO: Load Image using Coil
        }
    )
}
