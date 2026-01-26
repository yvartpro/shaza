package com.giraso.shaza.ui.screens.rentals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.giraso.shaza.domain.model.Rental
import com.giraso.shaza.domain.model.SyncStatus
import com.giraso.shaza.domain.repository.RentalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class RentalEditViewModel(
    private val repository: RentalRepository,
    private val garmentRepository: com.giraso.shaza.domain.repository.GarmentRepository,
    private val rentalUuid: String
) : ViewModel() {

    private val _state = MutableStateFlow(RentalEditState())
    val state = _state.asStateFlow()

    init {
        loadRental()
    }

    private fun loadRental() {
        viewModelScope.launch {
            try {
                _state.value = _state.value.copy(isLoading = true)
                val rental = repository.getRentalByUuid(rentalUuid)
                if (rental != null) {
                    _state.value = _state.value.copy(
                        rental = rental,
                        startDate = rental.startDate,
                        endDate = rental.endDate,
                        clientName = rental.clientName,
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

    fun onStartDateChange(date: Long) {
        _state.value = _state.value.copy(startDate = date)
    }

    fun onEndDateChange(date: Long) {
        _state.value = _state.value.copy(endDate = date)
    }

    fun updateRental(onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                val currentState = _state.value
                val rental = currentState.rental ?: return@launch

                if (currentState.startDate >= currentState.endDate) {
                    _state.value = _state.value.copy(error = "La date de fin doit être après la date de début")
                    return@launch
                }

                val updatedRental = rental.copy(
                    startDate = currentState.startDate,
                    endDate = currentState.endDate,
                    updatedAt = System.currentTimeMillis(),
                    syncStatus = SyncStatus.PENDING
                )
                
                repository.saveRental(updatedRental)
                onSuccess()
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message)
            }
        }
    }
    
    fun addGarment(garmentIdOrUuid: String) {
        viewModelScope.launch {
            try {
                _state.value = _state.value.copy(error = null)
                val currentRental = _state.value.rental ?: return@launch
                
                // Find garment
                val garments = garmentRepository.getAllGarments().first()
                val garment = garments.find { it.id == garmentIdOrUuid || it.uuid == garmentIdOrUuid }
                
                if (garment == null) {
                    _state.value = _state.value.copy(error = "Vêtement non trouvé")
                    return@launch
                }
                
                if (garment.status != com.giraso.shaza.domain.model.GarmentStatus.AVAILABLE) {
                    _state.value = _state.value.copy(error = "Vêtement non disponible (${garment.status})")
                    return@launch
                }
                
                // Create new RentalItem
                val newItem = com.giraso.shaza.domain.model.RentalItem(
                    uuid = java.util.UUID.randomUUID().toString(),
                    rentalUuid = currentRental.uuid,
                    garmentUuid = garment.uuid,
                    garmentId = garment.id,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis(),
                    syncStatus = SyncStatus.PENDING
                )
                
                val updatedItems = currentRental.items + newItem
                
                val updatedRental = currentRental.copy(
                    items = updatedItems,
                    updatedAt = System.currentTimeMillis(),
                    syncStatus = SyncStatus.PENDING
                )
                  
                 // Mark garment as RENTED
                val updatedGarment = garment.copy(
                    status = com.giraso.shaza.domain.model.GarmentStatus.RENTED,
                    updatedAt = System.currentTimeMillis(),
                    syncStatus = SyncStatus.PENDING
                )
                garmentRepository.saveGarment(updatedGarment)
                
                // Save rental
                repository.saveRental(updatedRental)
                
                _state.value = _state.value.copy(rental = updatedRental)
                
            } catch (e: Exception) {
                 _state.value = _state.value.copy(error = e.message)
            }
        }
    }
    
    fun removeGarment(rentalItemUuid: String) {
        viewModelScope.launch {
            try {
                val currentRental = _state.value.rental ?: return@launch
                val updatedItems = currentRental.items.filterNot { it.uuid == rentalItemUuid }
                
                val updatedRental = currentRental.copy(
                    items = updatedItems,
                    updatedAt = System.currentTimeMillis(),
                    syncStatus = SyncStatus.PENDING
                )
                
                // Optimistic update
                _state.value = _state.value.copy(rental = updatedRental)
                
                // For a real app, we might need to mark the RentalItem as deleted in DB or just update the Rental's list relationships
                // Assuming saving the rental updates its items cascade or we handle it manually
                repository.saveRental(updatedRental)
                
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message)
                // Revert or reload if failed
                loadRental() 
            }
        }
    }
    
    fun deleteRental(onSuccess: () -> Unit) {
        // Implement delete if supported by repository (currently mostly close/cancel logic is preferred for rentals)
        // But for completeness we can implement soft delete or cancel
        // For now let's assume update logic primarily
    }
}

data class RentalEditState(
    val rental: Rental? = null,
    val startDate: Long = 0,
    val endDate: Long = 0,
    val clientName: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)
