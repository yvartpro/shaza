package com.giraso.shaza.domain.repository

import com.giraso.shaza.domain.model.Client
import kotlinx.coroutines.flow.Flow

interface ClientRepository {
    fun getAllClients(): Flow<List<Client>>
    suspend fun getClientByUuid(uuid: String): Client?
    suspend fun saveClient(client: Client)
    suspend fun deleteClient(uuid: String)
    suspend fun syncClients()
}
