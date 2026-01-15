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
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.giraso.shaza.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GarmentAddScreen(
    navController: NavController,
    viewModel: GarmentAddViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()
    var showScanner by remember { mutableStateOf(false) }
    
    // Permission for Camera
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            showScanner = true
        }
    }

    if (showScanner) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { showScanner = false }) {
             // Full screen scanner
             androidx.compose.foundation.layout.Box(
                 modifier = Modifier
                     .fillMaxSize()
                     .background(androidx.compose.ui.graphics.Color.Black)
             ) {
                 com.giraso.shaza.ui.components.QrCodeScanner(
                     onQrCodeScanned = { code ->
                         viewModel.onUuidChange(code)
                         showScanner = false
                     }
                 )
                 // Close button
                 androidx.compose.material3.IconButton(
                     onClick = { showScanner = false },
                     modifier = Modifier.align(androidx.compose.ui.Alignment.TopEnd).padding(16.dp)
                 ) {
                     androidx.compose.material3.Icon(
                         imageVector = androidx.compose.material.icons.Icons.Default.Close,
                         contentDescription = "Close",
                         tint = androidx.compose.ui.graphics.Color.White
                     )
                 }
             }
        }
    }

    Scaffold(
        topBar = {
             androidx.compose.material3.CenterAlignedTopAppBar(
                 title = { Text("Nouveau Vêtement") },
                 navigationIcon = {
                     androidx.compose.material3.IconButton(onClick = { navController.popBackStack() }) {
                         androidx.compose.material3.Icon(androidx.compose.material.icons.Icons.AutoMirrored.Filled.ArrowBack, "Back")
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
                .verticalScroll(androidx.compose.foundation.rememberScrollState())
        ) {
            
            // Image Section
            androidx.compose.foundation.layout.Box(
                 modifier = Modifier
                     .fillMaxWidth()
                     .height(200.dp)
                     .background(androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant, shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                     .clickable {
                         // Trigger image picker
                     },
                 contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                 if (state.imageBytes != null) {
                     // In real app, load bitmap from bytes or uri. 
                     // For now just show text or icon.
                     // To show bitmap: Image(bitmap = ..., contentScale = ContentScale.Crop)
                     androidx.compose.material3.Icon(
                         imageVector = Icons.Default.CheckCircle,
                         contentDescription = "Photo Added",
                         tint = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                         modifier = Modifier.size(48.dp)
                     )
                 } else {
                     Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                         androidx.compose.material3.Icon(
                             imageVector = androidx.compose.material.icons.Icons.Default.Add,
                             contentDescription = "Add Photo",
                             tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                         )
                         Text("Ajouter une photo", color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                     }
                 }
            }
            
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
            
            Spacer(modifier = Modifier.height(8.dp))
             GirasoSecondaryButton(
                text = "Choisir une photo",
                onClick = {
                    imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            )

            Spacer(modifier = Modifier.height(24.dp))
            
            // QR Code Section
            Text("Identification", style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            
            GirasoSecondaryButton(
                text = if (state.uuid.isBlank()) "Scanner QR Code" else "QR: ${state.uuid.take(8)}...",
                onClick = { 
                     permissionLauncher.launch(android.Manifest.permission.CAMERA)
                },
                icon = Icons.Default.AddCircle
            )
            if (state.uuid.isNotBlank()) {
                Text(
                    text = "UUID: ${state.uuid}",
                    style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.outline
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            GirasoInput(
                value = state.id,
                onValueChange = viewModel::onIdChange,
                label = "Code Identifiant (ex: ROB-001)",
                placeholder = "Entrer le code manuel"
            )
            
            Spacer(modifier = Modifier.weight(1f))
            
            GirasoPrimaryButton(
                text = if (state.isCompressing) "Traitement..." else "Enregistrer",
                onClick = {
                    viewModel.saveGarment {
                        navController.popBackStack()
                        com.giraso.shaza.utils.Logger.d("Save","Garment Saved")
                    }
                },
                enabled = state.id.isNotBlank() && !state.isCompressing
            )
        }
    }
}
