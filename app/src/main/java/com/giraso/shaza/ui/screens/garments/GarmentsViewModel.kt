package com.giraso.shaza.ui.screens.garments

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.giraso.shaza.domain.model.Garment
import com.giraso.shaza.domain.repository.GarmentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class GarmentsViewModel(
    private val repository: GarmentRepository
) : ViewModel() {

    private val _state = MutableStateFlow(GarmentsState())
    val state = _state.asStateFlow()

    init {
        loadGarments()
    }

    private fun loadGarments() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            repository.getAllGarments()
                .catch { e ->
                    _state.value = _state.value.copy(isLoading = false, error = e.message)
                }
                .collect { garments ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        garments = garments,
                        error = null
                    )
                }
        }
    }
    
    fun onQrScanned(code: String) {
        // Handle scanned code. 
        // Could be lookup for existing garment, or pre-filling ID for new garment.
        viewModelScope.launch {
             val garment = repository.getGarmentByUuid(code)
             if (garment != null) {
                 // Found existing -> Show details?
                 // For now, update state to show logic
                 // navigate to details?
             } else {
                 // New garment?
             }
        }
    }
}

data class GarmentsState(
    val garments: List<Garment> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
