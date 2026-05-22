package com.giraso.shaza.ui.screens.clients

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.giraso.shaza.ui.components.AlertModal
import com.giraso.shaza.ui.components.DeleteConfirmationDialog
import com.giraso.shaza.ui.components.GirasoInput
import com.giraso.shaza.ui.components.GirasoPrimaryButton
import com.giraso.shaza.ui.components.ItemRow
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientDetailsScreen(
  navController: NavController,
  clientUuid: String,
  viewModel: ClientEditViewModel = koinViewModel { parametersOf(clientUuid) }
) {
  val state by viewModel.state.collectAsState()
  var isEditing by remember { mutableStateOf(false)}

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
        ItemRow(
          label = "Nom complet",
          value = state.name,
          icon = Icons.Rounded.Person,
          clickable = true,
          onClick = { isEditing = true }
        )
        Spacer(Modifier.height(8.dp))
        ItemRow(
          label = "Téléphone",
          value = state.phone,
          icon = Icons.Rounded.Call,
          clickable = true,
          onClick = { isEditing = true }
        )
        Spacer(Modifier.height(8.dp))
        ItemRow(
          label = "Email (optionel)",
          value = state.email,
          icon = Icons.Rounded.Email,
          clickable = true,
          onClick = { isEditing = true },
        )
        if (isEditing) {
          AlertModal(
            title = "Edit ${122}",
            confirmText = "Enregistrer",
            cancelText = "Annuler",
            onConfirm = {
              viewModel.updateClient {
                navController.popBackStack()
                navController.popBackStack()
              }
            },
            loading = false,
            onCancel = { isEditing = false},
            onDismiss = { isEditing = false}
          ) {
            GirasoInput(
              value = state.name,
              onValueChange = viewModel::onNameChange,
              label = "Nom complet",
              placeholder = "ex: Marie Dupont",
            )
          }
        }
        /*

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

         */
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
            DeleteConfirmationDialog(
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
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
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
