package com.giraso.shaza.data.repository

import com.giraso.shaza.data.local.dao.GarmentDao
import com.giraso.shaza.data.local.entity.GarmentEntity
import com.giraso.shaza.data.remote.ShazaApiService
import com.giraso.shaza.domain.model.Garment
import com.giraso.shaza.domain.model.SyncStatus
import com.giraso.shaza.domain.model.toDomain
import com.giraso.shaza.domain.model.toEntity
import com.giraso.shaza.domain.repository.GarmentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GarmentRepositoryImpl(
    private val dao: GarmentDao,
    private val api: ShazaApiService
) : GarmentRepository {

    override fun getAllGarments(): Flow<List<Garment>> {
        return dao.getAllGarments().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getGarmentByUuid(uuid: String): Garment? {
        return dao.getGarmentByUuid(uuid)?.toDomain()
    }

    override suspend fun getGarmentByReadableId(id: String): Garment? {
        return dao.getGarmentByReadableId(id)?.toDomain()
    }

    override suspend fun saveGarment(garment: Garment) {
        dao.insertGarment(garment.toEntity())
    }

    override suspend fun deleteGarment(uuid: String) {
        dao.softDeleteGarment(uuid)
    }

    override suspend fun syncGarments() {
        val pendingGarments = dao.getPendingSyncGarments()
        pendingGarments.forEach { garment ->
            try {
                val response = api.syncGarment(garment)
                if (response.success == true) {
                    dao.updateGarment(garment.copy(syncStatus = SyncStatus.SYNCED.name))
                }
            } catch (e: Exception) {
                // Keep as PENDING or mark mechanism for retry count if needed
                e.printStackTrace()
            }
        }
    }
}
