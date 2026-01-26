package com.giraso.shaza.ui.screens.garments

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.giraso.shaza.ui.components.GirasoInput
import com.giraso.shaza.ui.components.GirasoPrimaryButton
import com.giraso.shaza.ui.components.GirasoSecondaryButton
import com.giraso.shaza.utils.FileUtils
import org.koin.androidx.compose.koinViewModel
import java.io.InputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GarmentAddScreen(
    navController: NavController,
    viewModel: GarmentAddViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()
    var showScanner by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    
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
             Box(
                 modifier = Modifier
                     .fillMaxSize()
                     .background(Color.Black)
             ) {
                 com.giraso.shaza.ui.components.QrCodeScanner(
                     onQrCodeScanned = { code ->
                         viewModel.onUuidChange(code)
                         showScanner = false
                     }
                 )
                 IconButton(
                     onClick = { showScanner = false },
                     modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)
                 ) {
                     Icon(
                         imageVector = Icons.Default.Close,
                         contentDescription = "Close",
                         tint = Color.White
                     )
                 }
             }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Ajouter au catalogue", style = MaterialTheme.typography.titleLarge) },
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
            
            // Photo Picker Section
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
                ModalBottomSheet(
                    onDismissRequest = { showImageSourceOption = false },
                    dragHandle = { BottomSheetDefaults.DragHandle() }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 40.dp, start = 20.dp, end = 20.dp)
                    ) {
                        Text("Source de l'image", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(20.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            SourceOption(
                                icon = Icons.Default.Add, 
                                label = "Galerie", 
                                color = colors.primary,
                                onClick = {
                                    showImageSourceOption = false
                                    imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                modifier = Modifier.weight(1f)
                            )
                            SourceOption(
                                icon = Icons.Default.Refresh, // Camera icon would be better
                                label = "Caméra", 
                                color = colors.secondary,
                                onClick = {
                                    showImageSourceOption = false
                                    tempUri = FileUtils.createTempPictureUri(context)
                                    cameraLauncher.launch(tempUri!!)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Hero Image Preview
            Box(
                 modifier = Modifier
                     .fillMaxWidth()
                     .aspectRatio(1f)
                     .clip(RoundedCornerShape(32.dp))
                     .background(colors.surfaceVariant.copy(alpha = 0.5f))
                     .clickable { showImageSourceOption = true },
                 contentAlignment = Alignment.Center
            ) {
                 if (state.imageBytes != null) {
                     val bitmap = remember(state.imageBytes) {
                         android.graphics.BitmapFactory.decodeByteArray(state.imageBytes, 0, state.imageBytes!!.size)
                     }
                     
                     if (bitmap != null) {
                         Image(
                             bitmap = bitmap.asImageBitmap(),
                             contentDescription = "Preview",
                             contentScale = ContentScale.Crop,
                             modifier = Modifier.fillMaxSize()
                         )
                         
                         // Clear button
                         IconButton(
                             onClick = { /* Clear logic */ },
                             modifier = Modifier.align(Alignment.TopEnd).padding(16.dp).background(Color.Black.copy(alpha = 0.5f), CircleShape)
                         ) {
                             Icon(Icons.Default.Close, null, tint = Color.White, modifier = Modifier.size(20.dp))
                         }
                     }
                 } else {
                     Column(horizontalAlignment = Alignment.CenterHorizontally) {
                         Surface(
                             modifier = Modifier.size(64.dp),
                             shape = CircleShape,
                             color = colors.primaryContainer
                         ) {
                             Icon(
                                 imageVector = Icons.Default.Add,
                                 contentDescription = "Add Photo",
                                 tint = colors.primary,
                                 modifier = Modifier.padding(16.dp)
                             )
                         }
                         Spacer(modifier = Modifier.height(12.dp))
                         Text("Ajouter une photo", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                         Text("Appuyez pour commencer", style = MaterialTheme.typography.bodySmall, color = colors.outline)
                     }
                 }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Inputs Section
            Text("Détails du vêtement", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(16.dp))
            
            // Identification Row (Scan + ID)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                 GirasoInput(
                     value = state.uuid,
                     onValueChange = viewModel::onUuidChange,
                     label = "Code UUID",
                     placeholder = "Scanner pour remplir",
                     modifier = Modifier.weight(1f),
                     readOnly = true,
                     leadingIcon = Icons.Default.Search // Should be QR
                )
                
                Surface(
                    onClick = { permissionLauncher.launch(android.Manifest.permission.CAMERA) },
                    modifier = Modifier.size(56.dp).padding(top = 22.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.primaryContainer,
                    tonalElevation = 2.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Add, // Should be QR
                            contentDescription = "Scan QR",
                            tint = colors.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            GirasoInput(
                value = state.id,
                onValueChange = viewModel::onIdChange,
                label = "Référence catalogue",
                placeholder = "ex: ROB-PINK-001",
                leadingIcon = Icons.Default.Info
            )
            
            Spacer(modifier = Modifier.height(40.dp))
            
            GirasoPrimaryButton(
                text = if (state.isCompressing) "Chargement..." else "Ajouter à la collection",
                onClick = {
                    viewModel.saveGarment {
                        navController.popBackStack()
                    }
                },
                enabled = (state.id.isNotBlank() || state.uuid.isNotBlank()) && !state.isCompressing,
                modifier = Modifier.padding(bottom = 32.dp)
            )
        }
    }
}

@Composable
fun SourceOption(icon: ImageVector, label: String, color: Color, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = color.copy(alpha = 0.1f),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, color = color, fontWeight = FontWeight.Bold)
        }
    }
}
