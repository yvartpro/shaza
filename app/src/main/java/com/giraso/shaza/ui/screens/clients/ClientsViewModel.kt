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

    init {
        loadClients()
    }

    private fun loadClients() {
        viewModelScope.launch {
            repository.getAllClients().collect { clients ->
                _state.value = _state.value.copy(clients = clients)
            }
        }
    }
}

data class ClientsState(
    val clients: List<Client> = emptyList()
)
