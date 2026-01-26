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

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()
    
    private val _filterStatus = MutableStateFlow<com.giraso.shaza.domain.model.RentalStatus?>(null)
    val filterStatus = _filterStatus.asStateFlow()
    
    private val _sortOrder = MutableStateFlow(RentalSortOrder.DATE_DESC)
    val sortOrder = _sortOrder.asStateFlow()

    private var allRentals: List<Rental> = emptyList()

    init {
        loadRentals()
    }
    
    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        applyFilters()
    }
    
    fun onFilterStatusChange(status: com.giraso.shaza.domain.model.RentalStatus?) {
        _filterStatus.value = status
        applyFilters()
    }
    
    fun onSortOrderChange(order: RentalSortOrder) {
        _sortOrder.value = order
        applyFilters()
    }

    private fun loadRentals() {
        viewModelScope.launch {
            repository.getAllRentals().collect { rentals ->
                allRentals = rentals
                applyFilters()
            }
        }
    }
    
    private fun applyFilters() {
        var filtered = allRentals
        
        // Filter by Query (Client Name)
        val query = _searchQuery.value
        if (query.isNotBlank()) {
            filtered = filtered.filter { 
                it.clientName?.contains(query, ignoreCase = true) == true
            }
        }
        
        // Filter by Status
        val status = _filterStatus.value
        if (status != null) {
            filtered = filtered.filter { it.status == status }
        }
        
        // Sort
        filtered = when (_sortOrder.value) {
            RentalSortOrder.DATE_DESC -> filtered.sortedByDescending { it.startDate }
            RentalSortOrder.DATE_ASC -> filtered.sortedBy { it.startDate }
        }
        
        _state.value = _state.value.copy(rentals = filtered)
    }
}

enum class RentalSortOrder {
    DATE_DESC,
    DATE_ASC
}

data class RentalsState(
    val rentals: List<Rental> = emptyList()
)
