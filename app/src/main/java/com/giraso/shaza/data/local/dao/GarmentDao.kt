package com.giraso.shaza.data.local.dao

import androidx.room.*
import com.giraso.shaza.data.local.entity.GarmentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GarmentDao {
    @Query("SELECT * FROM garments WHERE deletedAt IS NULL")
    fun getAllGarments(): Flow<List<GarmentEntity>>

    @Query("SELECT * FROM garments WHERE uuid = :uuid AND deletedAt IS NULL")
    suspend fun getGarmentByUuid(uuid: String): GarmentEntity?

    @Query("SELECT * FROM garments WHERE id = :id AND deletedAt IS NULL")
    suspend fun getGarmentByReadableId(id: String): GarmentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGarment(garment: GarmentEntity)

    @Update
    suspend fun updateGarment(garment: GarmentEntity)

    @Query("UPDATE garments SET deletedAt = :timestamp, syncStatus = 'PENDING' WHERE uuid = :uuid")
    suspend fun softDeleteGarment(uuid: String, timestamp: Long = System.currentTimeMillis())

    @Query("SELECT * FROM garments WHERE syncStatus = 'PENDING'")
    suspend fun getPendingSyncGarments(): List<GarmentEntity>
}
