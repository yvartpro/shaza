package com.giraso.shaza.domain.repository

import com.giraso.shaza.domain.model.Rental
import kotlinx.coroutines.flow.Flow

interface RentalRepository {
    fun getAllRentals(): Flow<List<Rental>>
    suspend fun getRentalByUuid(uuid: String): Rental?
    suspend fun saveRental(rental: Rental)
    suspend fun checkOverdueRentals()
    suspend fun syncRentals()
}
