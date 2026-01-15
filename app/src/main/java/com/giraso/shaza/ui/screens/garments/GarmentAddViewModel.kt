package com.giraso.shaza.ui.screens.garments

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.giraso.shaza.domain.model.Garment
import com.giraso.shaza.domain.model.GarmentStatus
import com.giraso.shaza.domain.model.SyncStatus
import com.giraso.shaza.domain.repository.GarmentRepository
import com.giraso.shaza.utils.ImageCompressor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class GarmentAddViewModel(
    private val context: android.content.Context,
    private val repository: GarmentRepository,
    private val imageCompressor: ImageCompressor
) : ViewModel() {

    private val _state = MutableStateFlow(GarmentAddState())
    val state = _state.asStateFlow()

    fun onIdChange(id: String) {
        _state.value = _state.value.copy(id = id)
    }

    fun onUuidChange(code: String) {
        _state.value = _state.value.copy(uuid = code)
    }

    fun onImageSelected(bytes: ByteArray) {
        viewModelScope.launch {
            try {
                _state.value = _state.value.copy(isCompressing = true)
                val compressed = imageCompressor.compress(bytes, 1024, 80)
                _state.value = _state.value.copy(imageBytes = compressed, isCompressing = false)
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message, isCompressing = false)
            }
        }
    }

    fun saveGarment(onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                val currentState = _state.value
                val uuid = currentState.uuid.ifBlank { UUID.randomUUID().toString() }
                // If ID is blank, use a short version of UUID or a placeholder
                val id = currentState.id.ifBlank { uuid.take(8).uppercase() }
                
                // Save image to file if exists
                var localPath: String? = null
                currentState.imageBytes?.let { bytes ->
                    val filename = "garment_$uuid.jpg"
                    val file = java.io.File(context.filesDir, filename)
                    file.writeBytes(bytes)
                    localPath = file.absolutePath
                }

                val garment = Garment(
                    uuid = uuid,
                    id = id,
                    status = GarmentStatus.AVAILABLE,
                    localImagePath = localPath,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis(),
                    syncStatus = SyncStatus.PENDING
                )
                
                repository.saveGarment(garment)
                onSuccess()
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message)
            }
        }
    }
}

data class GarmentAddState(
    val id: String = "",
    val uuid: String = "", // Scanned UUID
    val imageBytes: ByteArray? = null,
    val isCompressing: Boolean = false,
    val error: String? = null
)
