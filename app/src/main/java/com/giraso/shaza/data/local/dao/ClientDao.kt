package com.giraso.shaza.data.local.dao

import androidx.room.*
import com.giraso.shaza.data.local.entity.ClientEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ClientDao {
    @Query("SELECT * FROM clients WHERE deletedAt IS NULL")
    fun getAllClients(): Flow<List<ClientEntity>>

    @Query("SELECT * FROM clients WHERE uuid = :uuid AND deletedAt IS NULL")
    suspend fun getClientByUuid(uuid: String): ClientEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClient(client: ClientEntity)

    @Update
    suspend fun updateClient(client: ClientEntity)

    @Query("UPDATE clients SET deletedAt = :timestamp, syncStatus = 'PENDING' WHERE uuid = :uuid")
    suspend fun softDeleteClient(uuid: String, timestamp: Long = System.currentTimeMillis())

    @Query("SELECT * FROM clients WHERE syncStatus = 'PENDING'")
    suspend fun getPendingSyncClients(): List<ClientEntity>
}
