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
    private val repository: GarmentRepository,
    private val imageCompressor: ImageCompressor
) : ViewModel() {

    private val _state = MutableStateFlow(GarmentAddState())
    val state = _state.asStateFlow()

    fun onIdChange(id: String) {
        _state.value = _state.value.copy(id = id)
    }

    fun onScanned(code: String) {
        // Assume code is UUID or ID.
        // For new garment, if code is UUID format, we use it as UUID.
        // If it's short, maybe ID?
        // User said: "QR code encodes the garment UUID".
        // So we use it as UUID.
        _state.value = _state.value.copy(uuid = code)
    }

    fun onImageSelected(bytes: ByteArray) {
        viewModelScope.launch {
            try {
                _state.value = _state.value.copy(isCompressing = true)
                val compressed = imageCompressor.compress(bytes, 1024, 80)
                // Save locally to temp or use directly?
                // For now, keep bytes in memory or save to file and keep path.
                // Since `Garment` entity uses paths/urls, we need to save to file.
                // But ViewModel shouldn't deal with File I/O directly if possible, or use a helper.
                // We'll store bytes in state to be saved on "Save".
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
                
                // Save image to file if exists
                var localPath: String? = null
                currentState.imageBytes?.let { bytes ->
                    // Logic to save bytes to app storage
                    // Ideally we inject a FileManager or similar.
                    // For simplicity here, we assume we can't do it easily without Context.
                    // We'll skip file saving implementation details or assume repository handles it?
                    // Repository `saveGarment` takes a `Garment` object.
                    // `Garment` has `localImagePath`.
                    // We need to save the file.
                    // TODO: Implement file saving.
                }

                val garment = Garment(
                    uuid = uuid,
                    id = currentState.id,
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
