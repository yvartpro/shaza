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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.giraso.shaza.domain.model.GarmentStatus
import com.giraso.shaza.ui.components.GirasoInput
import com.giraso.shaza.ui.components.GirasoPrimaryButton
import com.giraso.shaza.ui.components.GirasoSecondaryButton
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import java.io.InputStream
import com.giraso.shaza.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GarmentEditScreen(
  navController: NavController,
  garmentUuid: String,
  viewModel: GarmentEditViewModel = koinViewModel { parametersOf(garmentUuid) }
) {
  val state by viewModel.state.collectAsState()
  val context = LocalContext.current
  var tempUri by remember { androidx.compose.runtime.mutableStateOf<Uri?>(null) }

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

  var showImageSourceOption by remember { androidx.compose.runtime.mutableStateOf(false) }

  if (showImageSourceOption) {
    AlertDialog(
      onDismissRequest = { showImageSourceOption = false },
      title = { Text(stringResource(R.string.pick_img)) },
      text = { Text(stringResource(R.string.img_src)) },
      confirmButton = {
        TextButton(onClick = {
          showImageSourceOption = false
          imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }) {
          Text(stringResource(R.string.galerie))
        }
      },
      dismissButton = {
        TextButton(onClick = {
          showImageSourceOption = false
          tempUri = com.giraso.shaza.utils.FileUtils.createTempPictureUri(context)
          cameraLauncher.launch(tempUri!!)
        }) {
          Text(stringResource(R.string.camera))
        }
      }
    )
  }

  Scaffold(
    topBar = {
      CenterAlignedTopAppBar(
        title = { Text(stringResource(R.string.edit_cloth)) },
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
    } else if (state.error != null) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(padding),
        contentAlignment = Alignment.Center
      ) {
        Text("${state.error}", color = MaterialTheme.colorScheme.error)
      }
    } else {
      Column(
        modifier = Modifier
          .padding(padding)
          .fillMaxSize()
          .padding(16.dp)
          .verticalScroll(rememberScrollState())
      ) {
        // Image Section
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .background(
              MaterialTheme.colorScheme.surfaceVariant,
              shape = RoundedCornerShape(12.dp)
            )
            .clickable { showImageSourceOption = true },
          contentAlignment = Alignment.Center
        ) {
          // Show new image if selected, otherwise existing image
          if (state.newImageBytes != null) {
            val bitmap = remember(state.newImageBytes) {
              android.graphics.BitmapFactory.decodeByteArray(
                state.newImageBytes,
                0,
                state.newImageBytes!!.size
              )
            }

            if (bitmap != null) {
              Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Preview",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
              )

              Box(
                modifier = Modifier
                  .fillMaxSize()
                  .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.CheckCircle,
                  contentDescription = "Selected",
                  tint = androidx.compose.ui.graphics.Color.White,
                  modifier = Modifier.size(48.dp)
                )
              }
            }
          } else if (state.existingImagePath != null) {
            AsyncImage(
              model = ImageRequest.Builder(context)
                .data(state.existingImagePath)
                .crossfade(true)
                .build(),
              contentDescription = "Garment Image",
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize()
            )
          } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add Photo",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
              )
              Text(
                stringResource(R.string.take_pic),
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        GirasoSecondaryButton(
          text = if (state.newImageBytes != null) stringResource(R.string.change_pic) else stringResource(R.string.edit_pic),
          onClick = { showImageSourceOption = true },
          shapeRadius = 12
        )

        Spacer(modifier = Modifier.height(24.dp))

        // ID Field
        GirasoInput(
          value = state.id,
          onValueChange = viewModel::onIdChange,
          label = stringResource(R.string.label_id),
          placeholder = stringResource(R.string.label_place),
        )

        Spacer(modifier = Modifier.height(16.dp))

        // UUID Display (read-only)
        GirasoInput(
          value = state.uuid,
          onValueChange = {},
          label = stringResource(R.string.label_uuid),
          placeholder = stringResource(R.string.label_uuid),
          readOnly = true,
          enabled = false
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Status Dropdown
        Text(stringResource(R.string.status), style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        var expanded by remember { androidx.compose.runtime.mutableStateOf(false) }

        ExposedDropdownMenuBox(
          expanded = expanded,
          onExpandedChange = { expanded = !expanded }
        ) {
          OutlinedTextField(
            value = when (state.status) {
              GarmentStatus.AVAILABLE -> stringResource(R.string.available)
              GarmentStatus.RENTED -> stringResource(R.string.taken)
              GarmentStatus.LOST -> stringResource(R.string.lost)
              GarmentStatus.MAINTENANCE -> stringResource(R.string.maintainance)
            },
            onValueChange = {},
            readOnly = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
              .fillMaxWidth(0.5f)
              .menuAnchor(),
            shape = RoundedCornerShape(12.dp),
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
          )

          ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
          ) {
            GarmentStatus.entries.forEach { status ->
              DropdownMenuItem(
                text = {
                  Text(
                    when (status) {
                      GarmentStatus.AVAILABLE -> stringResource(R.string.available)
                      GarmentStatus.RENTED -> stringResource(R.string.taken)
                      GarmentStatus.LOST -> stringResource(R.string.lost)
                      GarmentStatus.MAINTENANCE -> stringResource(R.string.maintainance)
                    }
                  )
                },
                onClick = {
                  viewModel.onStatusChange(status)
                  expanded = false
                }
              )
            }
          }
        }

        Spacer(modifier = Modifier.weight(1f))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
          var showDeleteDialog by remember { androidx.compose.runtime.mutableStateOf(false) }

          if (showDeleteDialog) {
            com.giraso.shaza.ui.components.DeleteConfirmationDialog(
              itemName = state.id,
              onConfirm = {
                viewModel.deleteGarment {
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
            Text(stringResource(R.string.delete))
          }

          GirasoPrimaryButton(
            text = if (state.isCompressing) stringResource(R.string.treating) else stringResource(R.string.save),
            onClick = {
              viewModel.updateGarment {
                navController.popBackStack()
              }
            },
            enabled = state.id.isNotBlank() && !state.isCompressing,
            modifier = Modifier.weight(1f)
          )
        }
      }
    }
  }
}
