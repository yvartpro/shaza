package com.giraso.shaza.ui.screens.rentals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.giraso.shaza.domain.model.Rental
import com.giraso.shaza.domain.repository.RentalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RentalsViewModel(
    private val repository: RentalRepository
) : ViewModel() {
    private val _state = MutableStateFlow(RentalsState())
    val state = _state.asStateFlow()

    init {
        loadRentals()
    }

    private fun loadRentals() {
        viewModelScope.launch {
            repository.getAllRentals().collect { rentals ->
                _state.value = _state.value.copy(rentals = rentals)
            }
        }
    }
}

data class RentalsState(
    val rentals: List<Rental> = emptyList()
)
