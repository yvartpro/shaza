package com.giraso.shaza.ui.screens.clients

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.giraso.shaza.domain.model.Client
import com.giraso.shaza.domain.repository.ClientRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ClientsViewModel(
    private val repository: ClientRepository
) : ViewModel() {
    private val _state = MutableStateFlow(ClientsState())
    val state = _state.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()
    
    // Hold original list
    private var allClients: List<Client> = emptyList()

    init {
        loadClients()
    }
    
    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        applyFilters()
    }

    private fun loadClients() {
        viewModelScope.launch {
            repository.getAllClients().collect { clients ->
                allClients = clients
                applyFilters()
            }
        }
    }
    
    private fun applyFilters() {
        val query = _searchQuery.value
        val filtered = if (query.isBlank()) {
            allClients
        } else {
            allClients.filter { 
                it.name.contains(query, ignoreCase = true) ||
                it.phone.contains(query, ignoreCase = true)
            }
        }
        _state.value = _state.value.copy(clients = filtered.sortedBy { it.name })
    }
}

data class ClientsState(
    val clients: List<Client> = emptyList()
)
