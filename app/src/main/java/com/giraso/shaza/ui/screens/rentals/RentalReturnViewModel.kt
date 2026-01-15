package com.giraso.shaza.ui.screens.rentals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.giraso.shaza.domain.model.Garment
import com.giraso.shaza.domain.model.GarmentStatus
import com.giraso.shaza.domain.model.Rental
import com.giraso.shaza.domain.model.RentalStatus
import com.giraso.shaza.domain.model.SyncStatus
import com.giraso.shaza.domain.repository.GarmentRepository
import com.giraso.shaza.domain.repository.RentalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RentalReturnViewModel(
    private val rentalRepository: RentalRepository,
    private val garmentRepository: GarmentRepository,
    private val rentalUuid: String
) : ViewModel() {

    private val _state = MutableStateFlow(RentalReturnState())
    val state = _state.asStateFlow()

    init {
        loadRental()
    }

    private fun loadRental() {
        viewModelScope.launch {
            try {
                _state.value = _state.value.copy(isLoading = true)
                val rental = rentalRepository.getRentalByUuid(rentalUuid)
                
                if (rental != null) {
                    // Load full garment details for each item
                    val garments = rental.items.mapNotNull { item ->
                        garmentRepository.getGarmentByUuid(item.garmentUuid)
                    }
                    
                    val returnItems = garments.map { garment ->
                        ReturnItem(
                            garment = garment,
                            isReturned = false,
                            isLost = false
                        )
                    }
                    
                    _state.value = _state.value.copy(
                        rental = rental,
                        returnItems = returnItems,
                        isLoading = false
                    )
                } else {
                    _state.value = _state.value.copy(
                        error = "Location non trouvée",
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

    fun onQrScanned(uuid: String) {
        val currentState = _state.value
        val itemIndex = currentState.returnItems.indexOfFirst { it.garment.uuid == uuid }
        
        if (itemIndex != -1) {
            val updatedItems = currentState.returnItems.toMutableList()
            updatedItems[itemIndex] = updatedItems[itemIndex].copy(isReturned = true)
            _state.value = _state.value.copy(
                returnItems = updatedItems,
                lastScannedUuid = uuid,
                scanError = null
            )
        } else {
            _state.value = _state.value.copy(
                scanError = "Ce vêtement ne fait pas partie de cette location"
            )
        }
    }

    fun toggleReturnStatus(garmentUuid: String) {
        val currentState = _state.value
        val itemIndex = currentState.returnItems.indexOfFirst { it.garment.uuid == garmentUuid }
        
        if (itemIndex != -1) {
            val updatedItems = currentState.returnItems.toMutableList()
            val currentItem = updatedItems[itemIndex]
            updatedItems[itemIndex] = currentItem.copy(
                isReturned = !currentItem.isReturned,
                isLost = if (!currentItem.isReturned) false else currentItem.isLost // Reset lost if marking as returned
            )
            _state.value = _state.value.copy(returnItems = updatedItems)
        }
    }

    fun toggleLostStatus(garmentUuid: String) {
        val currentState = _state.value
        val itemIndex = currentState.returnItems.indexOfFirst { it.garment.uuid == garmentUuid }
        
        if (itemIndex != -1) {
            val updatedItems = currentState.returnItems.toMutableList()
            val currentItem = updatedItems[itemIndex]
            updatedItems[itemIndex] = currentItem.copy(
                isLost = !currentItem.isLost,
                isReturned = if (!currentItem.isLost) true else currentItem.isReturned // Mark as returned if marking as lost
            )
            _state.value = _state.value.copy(returnItems = updatedItems)
        }
    }

    fun closeRental(onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                _state.value = _state.value.copy(isSaving = true)
                val currentState = _state.value
                
                // Update rental status to CLOSED
                val updatedRental = currentState.rental?.copy(
                    status = RentalStatus.CLOSED,
                    updatedAt = System.currentTimeMillis(),
                    syncStatus = SyncStatus.PENDING
                )
                
                if (updatedRental != null) {
                    rentalRepository.saveRental(updatedRental)
                    
                    // Update garment statuses
                    currentState.returnItems.forEach { item ->
                        val newStatus = when {
                            item.isLost -> GarmentStatus.LOST
                            item.isReturned -> GarmentStatus.AVAILABLE
                            else -> GarmentStatus.AVAILABLE // Default to available
                        }
                        
                        val updatedGarment = item.garment.copy(
                            status = newStatus,
                            updatedAt = System.currentTimeMillis(),
                            syncStatus = SyncStatus.PENDING
                        )
                        garmentRepository.saveGarment(updatedGarment)
                    }
                    
                    _state.value = _state.value.copy(isSaving = false)
                    onSuccess()
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    error = e.message,
                    isSaving = false
                )
            }
        }
    }
}

data class RentalReturnState(
    val rental: Rental? = null,
    val returnItems: List<ReturnItem> = emptyList(),
    val lastScannedUuid: String? = null,
    val scanError: String? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null
)

data class ReturnItem(
    val garment: Garment,
    val isReturned: Boolean,
    val isLost: Boolean
)
