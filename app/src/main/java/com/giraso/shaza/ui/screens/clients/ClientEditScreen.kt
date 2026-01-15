package com.giraso.shaza.ui.screens.clients

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.giraso.shaza.ui.components.GirasoInput
import com.giraso.shaza.ui.components.GirasoPrimaryButton
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientEditScreen(
    navController: NavController,
    clientUuid: String,
    viewModel: ClientEditViewModel = koinViewModel { parametersOf(clientUuid) }
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Modifier Client") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Retour")
                    }
                }
            )
        }
    ) { padding ->
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (state.error != null && state.uuid.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Erreur: ${state.error}", color = MaterialTheme.colorScheme.error)
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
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
                    placeholder = "ex: 0612345678",
                    keyboardType = KeyboardType.Phone,
                )

                Spacer(modifier = Modifier.height(16.dp))

                GirasoInput(
                    value = state.email,
                    onValueChange = viewModel::onEmailChange,
                    label = "Email (optionnel)",
                    placeholder = "ex: marie@example.com",
                    keyboardType = KeyboardType.Email,
                )

                if (state.error != null && state.uuid.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = state.error ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    var showDeleteDialog by remember { mutableStateOf(false) }

                    if (showDeleteDialog) {
                        com.giraso.shaza.ui.components.DeleteConfirmationDialog(
                            itemName = state.name,
                            onConfirm = {
                                viewModel.deleteClient {
                                    navController.popBackStack()
                                    navController.popBackStack()
                                }
                            },
                            onDismiss = { showDeleteDialog = false }
                        )
                    }

                    OutlinedButton(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Supprimer")
                    }

                    GirasoPrimaryButton(
                        text = "Enregistrer",
                        onClick = {
                            viewModel.updateClient {
                                navController.popBackStack()
                            }
                        },
                        enabled = state.name.isNotBlank() && state.phone.isNotBlank(),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
