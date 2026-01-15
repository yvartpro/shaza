package com.giraso.shaza.domain.repository

import com.giraso.shaza.domain.model.Garment
import kotlinx.coroutines.flow.Flow

interface GarmentRepository {
    fun getAllGarments(): Flow<List<Garment>>
    suspend fun getGarmentByUuid(uuid: String): Garment?
    suspend fun getGarmentByReadableId(id: String): Garment?
    suspend fun saveGarment(garment: Garment)
    suspend fun deleteGarment(uuid: String)
    suspend fun syncGarments()
}
