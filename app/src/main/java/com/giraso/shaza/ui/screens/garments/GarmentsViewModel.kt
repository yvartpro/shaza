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

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()
    
    private val _filterStatus = MutableStateFlow<com.giraso.shaza.domain.model.GarmentStatus?>(null)
    val filterStatus = _filterStatus.asStateFlow()
    
    private val _sortOrder = MutableStateFlow(SortOrder.DATE_DESC)
    val sortOrder = _sortOrder.asStateFlow()

    init {
        loadGarments()
    }
    
    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        applyFilters()
    }
    
    fun onFilterStatusChange(status: com.giraso.shaza.domain.model.GarmentStatus?) {
        _filterStatus.value = status
        applyFilters()
    }
    
    fun onSortOrderChange(order: SortOrder) {
        _sortOrder.value = order
        applyFilters()
    }

    private var allGarments: List<Garment> = emptyList()

    private fun loadGarments() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            repository.getAllGarments()
                .catch { e ->
                    _state.value = _state.value.copy(isLoading = false, error = e.message)
                }
                .collect { garments ->
                    allGarments = garments
                    applyFilters()
                }
        }
    }
    
    private fun applyFilters() {
        var filtered = allGarments
        
        // Filter by Query
        val query = _searchQuery.value
        if (query.isNotBlank()) {
            filtered = filtered.filter { 
                it.id.contains(query, ignoreCase = true) 
                // Add name lookup if available in future, currently ID/UUID
            }
        }
        
        // Filter by Status
        val status = _filterStatus.value
        if (status != null) {
            filtered = filtered.filter { it.status == status }
        }
        
        // Sort
        filtered = when (_sortOrder.value) {
            SortOrder.DATE_DESC -> filtered.sortedByDescending { it.createdAt }
            SortOrder.DATE_ASC -> filtered.sortedBy { it.createdAt }
            SortOrder.NAME_ASC -> filtered.sortedBy { it.id } // ID serves as name for now
        }
        
        _state.value = _state.value.copy(
            isLoading = false,
            garments = filtered,
            error = null
        )
    }
    
    fun onQrScanned(code: String) {
        // Implement if needed for search
        onSearchQueryChange(code)
    }
}

enum class SortOrder {
    DATE_DESC,
    DATE_ASC,
    NAME_ASC
}

data class GarmentsState(
    val garments: List<Garment> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
