package com.giraso.shaza.ui.screens.clients

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.giraso.shaza.ui.components.GirasoInput
import com.giraso.shaza.ui.components.GirasoPrimaryButton
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientAddScreen(
    navController: NavController,
    viewModel: ClientAddViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Nouveau Client") },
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
            
            Text("Informations", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(16.dp))
            
            GirasoInput(
                value = state.name,
                onValueChange = viewModel::onNameChange,
                label = "Nom complet",
                placeholder = "ex: Marie Dupont",
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            GirasoInput(
                value = state.phone,
                onValueChange = viewModel::onPhoneChange,
                label = "Téléphone",
                placeholder = "ex: +33 6 12 34 56 78",
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            GirasoInput(
                value = state.email,
                onValueChange = viewModel::onEmailChange,
                label = "Email (optionnel)",
                placeholder = "ex: marie@example.com",
            )
            
            Spacer(modifier = Modifier.weight(1f))
            
            GirasoPrimaryButton(
                text = "Enregistrer",
                onClick = {
                    viewModel.saveClient {
                        navController.popBackStack()
                    }
                },
                enabled = state.name.isNotBlank() && state.phone.isNotBlank()
            )
        }
    }
}
