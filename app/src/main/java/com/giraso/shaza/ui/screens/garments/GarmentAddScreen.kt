package com.giraso.shaza.ui.screens.garments

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.giraso.shaza.ui.components.GirasoInput
import com.giraso.shaza.ui.components.GirasoPrimaryButton
import com.giraso.shaza.ui.components.GirasoSecondaryButton
import org.koin.androidx.compose.koinViewModel
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import android.net.Uri
import java.io.InputStream
import androidx.activity.result.launch
import androidx.compose.material.icons.filled.Star

@Composable
fun GarmentAddScreen(
    navController: NavController,
    viewModel: GarmentAddViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            // TODO: TopAppBar
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text("Nouveau Vêtement")
            
            Spacer(modifier = Modifier.height(16.dp))
            
            GirasoSecondaryButton(
                text = if (state.uuid.isBlank()) "Scanner QR Code" else "QR: ${state.uuid}",
                onClick = { 
                    // Open QR Scanner
                    // viewModel.onScanned("UUID-FROM-SCANNER")
                },
                icon = Icons.Default.Star // QR Code Icon
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            GirasoInput(
                value = state.id,
                onValueChange = viewModel::onIdChange,
                label = "Code Identifiant (ex: ROB-001)",
                placeholder = "Entrer le code"
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            val context = LocalContext.current
            val imagePicker = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickVisualMedia()
            ) { uri: Uri? ->
                uri?.let {
                    val stream: InputStream? = context.contentResolver.openInputStream(it)
                    val bytes = stream?.readBytes()
                    bytes?.let { b -> viewModel.onImageSelected(b) }
                    stream?.close()
                }
            }

            GirasoSecondaryButton(
                text = if (state.imageBytes == null) "Ajouter Photo" else "Photo ajoutée (${state.imageBytes?.size?.div(1024)} KB)",
                onClick = {
                    imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            )
            
            Spacer(modifier = Modifier.weight(1f))
            
            GirasoPrimaryButton(
                text = "Enregistrer",
                onClick = {
                    viewModel.saveGarment {
                        navController.popBackStack()
                    }
                },
                enabled = state.id.isNotBlank() && !state.isCompressing
            )
        }
    }
}
