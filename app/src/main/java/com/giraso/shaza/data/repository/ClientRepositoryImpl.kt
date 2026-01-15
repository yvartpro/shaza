package com.giraso.shaza.data.repository

import com.giraso.shaza.data.local.dao.ClientDao
import com.giraso.shaza.data.remote.ShazaApiService
import com.giraso.shaza.domain.model.Client
import com.giraso.shaza.domain.model.SyncStatus
import com.giraso.shaza.domain.model.toDomain
import com.giraso.shaza.domain.model.toEntity
import com.giraso.shaza.domain.repository.ClientRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ClientRepositoryImpl(
    private val dao: ClientDao,
    private val api: ShazaApiService
) : ClientRepository {

    override fun getAllClients(): Flow<List<Client>> {
        return dao.getAllClients().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getClientByUuid(uuid: String): Client? {
        return dao.getClientByUuid(uuid)?.toDomain()
    }

    override suspend fun saveClient(client: Client) {
        dao.insertClient(client.toEntity())
    }

    override suspend fun deleteClient(uuid: String) {
        dao.softDeleteClient(uuid)
    }

    override suspend fun syncClients() {
        val pending = dao.getPendingSyncClients()
        pending.forEach { client ->
            try {
                val response = api.syncClient(client)
                if (response.success == true) {
                    dao.updateClient(client.copy(syncStatus = SyncStatus.SYNCED.name))
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
