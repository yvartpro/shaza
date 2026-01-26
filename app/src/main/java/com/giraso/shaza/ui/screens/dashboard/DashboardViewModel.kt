package com.giraso.shaza.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.giraso.shaza.domain.model.RentalStatus
import com.giraso.shaza.domain.repository.ClientRepository
import com.giraso.shaza.domain.repository.GarmentRepository
import com.giraso.shaza.domain.repository.RentalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DashboardViewModel(
  private val garmentRepository: GarmentRepository,
  private val clientRepository: ClientRepository,
  private val rentalRepository: RentalRepository
) : ViewModel() {

  private val _state = MutableStateFlow(DashboardState())
  val state = _state.asStateFlow()

  init {
    loadStats()
  }

  private fun loadStats() {
    viewModelScope.launch {
      garmentRepository.getAllGarments().collect { garments ->
        _state.value = _state.value.copy(totalGarments = garments.size)
      }
    }
    viewModelScope.launch {
      rentalRepository.getAllRentals().collect { rentals ->
        val active = rentals.count { it.status == RentalStatus.ACTIVE }
        val overdue = rentals.count { it.status == RentalStatus.OVERDUE }
        _state.value = _state.value.copy(activeRentals = active, overDueRentals = overdue)
      }
    }
    viewModelScope.launch {
      clientRepository.getAllClients().collect { clients ->
        _state.value = _state.value.copy(clientsCount = clients.size)
      }
    }
  }
}

data class DashboardState(
  val totalGarments: Int = 0,
  val activeRentals: Int = 0,
  val clientsCount: Int = 0,
  val overDueRentals: Int = 0,
  val isLoading: Boolean = false
)
