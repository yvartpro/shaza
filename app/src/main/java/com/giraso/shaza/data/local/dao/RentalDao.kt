package com.giraso.shaza.data.local.dao

import androidx.room.*
import com.giraso.shaza.data.local.entity.RentalEntity
import com.giraso.shaza.data.local.entity.RentalItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RentalDao {
    @Query("SELECT * FROM rentals WHERE deletedAt IS NULL ORDER BY createdAt DESC")
    fun getAllRentals(): Flow<List<RentalEntity>>

    @Query("SELECT * FROM rentals WHERE uuid = :uuid AND deletedAt IS NULL")
    suspend fun getRentalByUuid(uuid: String): RentalEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRental(rental: RentalEntity)

    @Update
    suspend fun updateRental(rental: RentalEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRentalItems(items: List<RentalItemEntity>)

    @Query("SELECT * FROM rental_items WHERE rentalUuid = :rentalUuid AND deletedAt IS NULL")
    suspend fun getRentalItems(rentalUuid: String): List<RentalItemEntity>

    @Query("UPDATE rentals SET status = 'OVERDUE' WHERE endDate < :currentTime AND status = 'ACTIVE' AND deletedAt IS NULL")
    suspend fun updateOverdueRentals(currentTime: Long)

    @Query("SELECT * FROM rentals WHERE syncStatus = 'PENDING'")
    suspend fun getPendingSyncRentals(): List<RentalEntity>

    @Query("SELECT * FROM rental_items WHERE syncStatus = 'PENDING'")
    suspend fun getPendingSyncRentalItems(): List<RentalItemEntity>
}
