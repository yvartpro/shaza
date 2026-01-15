package com.giraso.shaza.ui.screens.garments

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.giraso.shaza.domain.model.Garment
import com.giraso.shaza.domain.model.SyncStatus
import com.giraso.shaza.domain.repository.GarmentRepository
import com.giraso.shaza.utils.ImageCompressor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GarmentEditViewModel(
    private val context: android.content.Context,
    private val repository: GarmentRepository,
    private val imageCompressor: ImageCompressor,
    private val garmentUuid: String
) : ViewModel() {

    private val _state = MutableStateFlow(GarmentEditState())
    val state = _state.asStateFlow()

    init {
        loadGarment()
    }

    private fun loadGarment() {
        viewModelScope.launch {
            try {
                _state.value = _state.value.copy(isLoading = true)
                val garment = repository.getGarmentByUuid(garmentUuid)
                if (garment != null) {
                    _state.value = _state.value.copy(
                        id = garment.id,
                        uuid = garment.uuid,
                        status = garment.status,
                        existingImagePath = garment.localImagePath,
                        isLoading = false
                    )
                } else {
                    _state.value = _state.value.copy(
                        error = "Vêtement non trouvé",
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    error = e.message,
                    isLoading = false
                )
            }
        }
    }

    fun onIdChange(id: String) {
        _state.value = _state.value.copy(id = id)
    }

    fun onStatusChange(status: com.giraso.shaza.domain.model.GarmentStatus) {
        _state.value = _state.value.copy(status = status)
    }

    fun onImageSelected(bytes: ByteArray) {
        viewModelScope.launch {
            try {
                _state.value = _state.value.copy(isCompressing = true)
                val compressed = imageCompressor.compress(bytes, 1024, 80)
                _state.value = _state.value.copy(
                    newImageBytes = compressed,
                    isCompressing = false
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    error = e.message,
                    isCompressing = false
                )
            }
        }
    }

    fun updateGarment(onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                val currentState = _state.value
                
                // Save new image if selected
                var localPath: String? = currentState.existingImagePath
                currentState.newImageBytes?.let { bytes ->
                    val filename = "garment_${currentState.uuid}.jpg"
                    val file = java.io.File(context.filesDir, filename)
                    file.writeBytes(bytes)
                    localPath = file.absolutePath
                }

                val garment = Garment(
                    uuid = currentState.uuid,
                    id = currentState.id,
                    status = currentState.status,
                    localImagePath = localPath,
                    createdAt = System.currentTimeMillis(), // Will be preserved by DB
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
    fun deleteGarment(onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                _state.value = _state.value.copy(isLoading = true)
                repository.deleteGarment(garmentUuid)
                onSuccess()
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    error = e.message,
                    isLoading = false
                )
            }
        }
    }
}

data class GarmentEditState(
    val id: String = "",
    val uuid: String = "",
    val status: com.giraso.shaza.domain.model.GarmentStatus = com.giraso.shaza.domain.model.GarmentStatus.AVAILABLE,
    val existingImagePath: String? = null,
    val newImageBytes: ByteArray? = null,
    val isLoading: Boolean = false,
    val isCompressing: Boolean = false,
    val error: String? = null
)
