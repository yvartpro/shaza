package com.giraso.shaza.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.giraso.shaza.domain.repository.ClientRepository
import com.giraso.shaza.domain.repository.GarmentRepository
import com.giraso.shaza.domain.repository.RentalRepository
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class SyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params), KoinComponent {

    private val garmentRepository: GarmentRepository by inject()
    private val clientRepository: ClientRepository by inject()
    private val rentalRepository: RentalRepository by inject()

    override suspend fun doWork(): Result {
        return try {
            garmentRepository.syncGarments()
            clientRepository.syncClients()
            rentalRepository.syncRentals()
            // Check overdue
            rentalRepository.checkOverdueRentals()
            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.retry()
        }
    }
}
