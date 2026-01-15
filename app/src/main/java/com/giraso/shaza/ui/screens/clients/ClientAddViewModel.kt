package com.giraso.shaza.ui.screens.clients

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.giraso.shaza.domain.model.Client
import com.giraso.shaza.domain.model.SyncStatus
import com.giraso.shaza.domain.repository.ClientRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class ClientAddViewModel(
    private val repository: ClientRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ClientAddState())
    val state = _state.asStateFlow()

    fun onNameChange(name: String) {
        _state.value = _state.value.copy(name = name)
    }

    fun onPhoneChange(phone: String) {
        _state.value = _state.value.copy(phone = phone)
    }

    fun onEmailChange(email: String) {
        _state.value = _state.value.copy(email = email)
    }

    fun saveClient(onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                val currentState = _state.value
                val client = Client(
                    uuid = UUID.randomUUID().toString(),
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
}

data class ClientAddState(
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val error: String? = null
)
