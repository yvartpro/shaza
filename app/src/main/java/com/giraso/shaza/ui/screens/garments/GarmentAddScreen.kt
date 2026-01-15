package com.giraso.shaza.ui.screens.garments

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asImageBitmap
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
            
            
            val context = LocalContext.current
            var tempUri by remember { mutableStateOf<Uri?>(null) }
            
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

            val cameraLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.TakePicture()
            ) { success ->
                if (success && tempUri != null) {
                    val stream = context.contentResolver.openInputStream(tempUri!!)
                    val bytes = stream?.readBytes()
                    bytes?.let { b -> viewModel.onImageSelected(b) }
                    stream?.close()
                }
            }

            var showImageSourceOption by remember { mutableStateOf(false) }

            if (showImageSourceOption) {
                AlertDialog(
                    onDismissRequest = { showImageSourceOption = false },
                    title = { Text("Choisir une image") },
                    text = { Text("Source de l'image :") },
                    confirmButton = {
                        TextButton(onClick = {
                            showImageSourceOption = false
                            imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }) {
                            Text("Galerie")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = {
                            showImageSourceOption = false
                            tempUri = com.giraso.shaza.utils.FileUtils.createTempPictureUri(context)
                            cameraLauncher.launch(tempUri!!)
                        }) {
                            Text("Caméra")
                        }
                    }
                )
            }

            // Image Section
            Box(
                 modifier = Modifier
                     .fillMaxWidth()
                     .height(200.dp)
                     .background(MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp))
                     .clickable { showImageSourceOption = true },
                 contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                 if (state.imageBytes != null) {
                     val bitmap = remember(state.imageBytes) {
                         android.graphics.BitmapFactory.decodeByteArray(state.imageBytes, 0, state.imageBytes!!.size)
                     }
                     
                     if (bitmap != null) {
                         androidx.compose.foundation.Image(
                             bitmap = bitmap.asImageBitmap(),
                             contentDescription = "Preview",
                             contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                             modifier = Modifier.fillMaxSize()
                         )
                         
                         // Checkmark overlay
                         androidx.compose.foundation.layout.Box(
                             modifier = Modifier
                                 .fillMaxSize()
                                 .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.3f)),
                             contentAlignment = androidx.compose.ui.Alignment.Center
                         ) {
                             Icon(
                                 imageVector = Icons.Default.CheckCircle,
                                 contentDescription = "Selected",
                                 tint = androidx.compose.ui.graphics.Color.White,
                                 modifier = Modifier.size(48.dp)
                             )
                         }
                     }
                 } else {
                     Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                         Icon(
                             imageVector = Icons.Default.Add,
                             contentDescription = "Add Photo",
                             tint = MaterialTheme.colorScheme.onSurfaceVariant
                         )
                         Text("Prendre ou choisir une photo", color = MaterialTheme.colorScheme.onSurfaceVariant)
                     }
                 }
            }
            

            
            Spacer(modifier = Modifier.height(8.dp))
             GirasoSecondaryButton(
                text = "Modifier la photo",
                onClick = { showImageSourceOption = true }
            )

            Spacer(modifier = Modifier.height(24.dp))
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // UUID / QR Section
            Text("Identification", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            
            androidx.compose.foundation.layout.Row(
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                 GirasoInput(
                     value = state.uuid,
                     onValueChange = viewModel::onUuidChange,
                     label = "UUID (Scan ou Auto)",
                     placeholder = "Scanner pour remplir",
                     modifier = Modifier.weight(1f),
                     readOnly = true,
                     // Maybe allow edit? User said "qr enters uuid automatically", maybe manual too? "human will enter item id manually OR qr enters uuid". I'll keep it readonly for scan preference but user can type ID.
                )
                
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(8.dp))
                
                androidx.compose.material3.IconButton(
                    onClick = { 
                         permissionLauncher.launch(android.Manifest.permission.CAMERA)
                    },
                    modifier = Modifier
                        .size(56.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(12.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.AddCircle, // Or QrCode icon
                        contentDescription = "Scan QR",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            
            Text("OU", style = MaterialTheme.typography.bodySmall, modifier = Modifier.align(androidx.compose.ui.Alignment.CenterHorizontally))
            
            Spacer(modifier = Modifier.height(16.dp))

            GirasoInput(
                value = state.id,
                onValueChange = viewModel::onIdChange,
                label = "Code Identifiant (Manuel)",
                placeholder = "ex: ROB-001",
            )
            
            Spacer(modifier = Modifier.weight(1f))
            
            GirasoPrimaryButton(
                text = if (state.isCompressing) "Traitement..." else "Enregistrer",
                onClick = {
                    viewModel.saveGarment {
                        navController.popBackStack()
                        com.giraso.shaza.utils.Logger.d("Save", "Garment Saved")
                    }
                },
                enabled = (state.id.isNotBlank() || state.uuid.isNotBlank()) && !state.isCompressing
            )
        }
    }
}
