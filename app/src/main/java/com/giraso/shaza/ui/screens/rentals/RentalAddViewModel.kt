package com.giraso.shaza.ui.screens.rentals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.giraso.shaza.domain.model.*
import com.giraso.shaza.domain.repository.ClientRepository
import com.giraso.shaza.domain.repository.GarmentRepository
import com.giraso.shaza.domain.repository.RentalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class RentalAddViewModel(
    private val rentalRepository: RentalRepository,
    private val clientRepository: ClientRepository,
    private val garmentRepository: GarmentRepository
) : ViewModel() {

    private val _state = MutableStateFlow(RentalAddState())
    val state = _state.asStateFlow()

    init {
        loadClientsAndGarments()
    }

    private fun loadClientsAndGarments() {
        viewModelScope.launch {
            clientRepository.getAllClients().collect { clients ->
                _state.value = _state.value.copy(availableClients = clients)
            }
        }
        viewModelScope.launch {
            garmentRepository.getAllGarments().collect { garments ->
                _state.value = _state.value.copy(
                    availableGarments = garments.filter { it.status == GarmentStatus.AVAILABLE }
                )
            }
        }
    }

    fun onClientSelected(client: Client) {
        _state.value = _state.value.copy(selectedClient = client)
    }

    fun toggleGarmentSelection(garment: Garment) {
        val current = _state.value.selectedGarments
        _state.value = if (current.contains(garment)) {
            _state.value.copy(selectedGarments = current - garment)
        } else {
            _state.value.copy(selectedGarments = current + garment)
        }
    }

    fun onStartDateChange(date: Long) {
        _state.value = _state.value.copy(startDate = date)
    }

    fun onEndDateChange(date: Long) {
        _state.value = _state.value.copy(endDate = date)
    }

    fun saveRental(onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                val currentState = _state.value
                val client = currentState.selectedClient ?: return@launch
                
                val rentalUuid = UUID.randomUUID().toString()
                val rental = Rental(
                    uuid = rentalUuid,
                    clientUuid = client.uuid,
                    clientName = client.name,
                    startDate = currentState.startDate,
                    endDate = currentState.endDate,
                    status = RentalStatus.ACTIVE,
                    items = currentState.selectedGarments.map { garment ->
                        RentalItem(
                            uuid = UUID.randomUUID().toString(),
                            rentalUuid = rentalUuid,
                            garmentUuid = garment.uuid,
                            garmentId = garment.id,
                            createdAt = System.currentTimeMillis(),
                            updatedAt = System.currentTimeMillis(),
                            syncStatus = SyncStatus.PENDING
                        )
                    },
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis(),
                    syncStatus = SyncStatus.PENDING
                )
                
                rentalRepository.saveRental(rental)
                
                // Update garment statuses to RENTED
                currentState.selectedGarments.forEach { garment ->
                    garmentRepository.saveGarment(
                        garment.copy(
                            status = GarmentStatus.RENTED,
                            updatedAt = System.currentTimeMillis()
                        )
                    )
                }
                
                onSuccess()
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message)
            }
        }
    }
}

data class RentalAddState(
    val availableClients: List<Client> = emptyList(),
    val availableGarments: List<Garment> = emptyList(),
    val selectedClient: Client? = null,
    val selectedGarments: Set<Garment> = emptySet(),
    val startDate: Long = System.currentTimeMillis(),
    val endDate: Long = System.currentTimeMillis() + (7 * 24 * 60 * 60 * 1000), // 7 days from now
    val error: String? = null
)
