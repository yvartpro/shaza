package com.giraso.shaza.ui.screens.clients

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.giraso.shaza.domain.model.Client
import com.giraso.shaza.domain.model.SyncStatus
import com.giraso.shaza.domain.repository.ClientRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ClientEditViewModel(
    private val repository: ClientRepository,
    private val clientUuid: String
) : ViewModel() {

    private val _state = MutableStateFlow(ClientEditState())
    val state = _state.asStateFlow()

    init {
        loadClient()
    }

    private fun loadClient() {
        viewModelScope.launch {
            try {
                _state.value = _state.value.copy(isLoading = true)
                val client = repository.getClientByUuid(clientUuid)
                if (client != null) {
                    _state.value = _state.value.copy(
                        name = client.name,
                        phone = client.phone,
                        email = client.email ?: "",
                        uuid = client.uuid,
                        isLoading = false
                    )
                } else {
                    _state.value = _state.value.copy(
                        error = "Client non trouvé",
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

    fun onNameChange(name: String) {
        _state.value = _state.value.copy(name = name)
    }

    fun onPhoneChange(phone: String) {
        _state.value = _state.value.copy(phone = phone)
    }

    fun onEmailChange(email: String) {
        _state.value = _state.value.copy(email = email)
    }

    fun updateClient(onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                val currentState = _state.value
                
                if (currentState.name.isBlank()) {
                    _state.value = _state.value.copy(error = "Le nom est requis")
                    return@launch
                }
                
                if (currentState.phone.isBlank()) {
                    _state.value = _state.value.copy(error = "Le téléphone est requis")
                    return@launch
                }

                val client = Client(
                    uuid = currentState.uuid,
                    name = currentState.name,
                    phone = currentState.phone,
                    email = currentState.email.ifBlank { null },
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis(),
                    syncStatus = SyncStatus.PENDING
                )
                
                repository.saveClient(client)
                onSuccess()
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message)
            }
        }
    }
    fun deleteClient(onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                _state.value = _state.value.copy(isLoading = true)
                repository.deleteClient(clientUuid)
                onSuccess()
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    error = e.message,
                    isLoading = false
                )
            }
        }
    }
}

data class ClientEditState(
    val uuid: String = "",
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)
