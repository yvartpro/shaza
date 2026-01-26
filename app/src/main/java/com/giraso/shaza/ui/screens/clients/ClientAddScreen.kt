package com.giraso.shaza.ui.screens.clients

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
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
    val colors = MaterialTheme.colorScheme

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Nouveau Profil Client", style = MaterialTheme.typography.titleLarge) },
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
            
            Text(
                "Informations personnelles", 
                style = MaterialTheme.typography.titleLarge, 
                fontWeight = FontWeight.SemiBold
            )
            Text(
                "Remplissez les informations de contact pour le suivi des locations.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.outline,
                modifier = Modifier.padding(bottom = 24.dp)
            )
            
            GirasoInput(
                value = state.name,
                onValueChange = viewModel::onNameChange,
                label = "Nom complet",
                placeholder = "Marie Louise",
                leadingIcon = Icons.Default.Person
            )
            
            Spacer(modifier = Modifier.height(20.dp))
            
            GirasoInput(
                value = state.phone,
                onValueChange = viewModel::onPhoneChange,
                label = "Numéro de téléphone",
                placeholder = "+243 ...",
                leadingIcon = Icons.Default.Phone
            )
            
            Spacer(modifier = Modifier.height(20.dp))
            
            GirasoInput(
                value = state.email,
                onValueChange = viewModel::onEmailChange,
                label = "Adresse email (optionnel)",
                placeholder = "marie@mail.com",
                leadingIcon = Icons.Default.Email
            )
            
            Spacer(modifier = Modifier.height(40.dp))
            
            GirasoPrimaryButton(
                text = "Créer le compte client",
                onClick = {
                    viewModel.saveClient {
                        navController.popBackStack()
                    }
                },
                enabled = state.name.isNotBlank() && state.phone.isNotBlank()
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
