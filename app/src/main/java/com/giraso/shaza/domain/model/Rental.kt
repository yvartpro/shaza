package com.giraso.shaza.domain.model

import com.giraso.shaza.data.local.entity.RentalEntity
import com.giraso.shaza.data.local.entity.RentalItemEntity
import kotlinx.serialization.Serializable

@Serializable
data class Rental(
    val uuid: String,
    val clientUuid: String,
    val clientName: String? = null, // Convenience field for UI
    val startDate: Long,
    val endDate: Long,
    val status: RentalStatus,
    val items: List<RentalItem> = emptyList(),
    val createdAt: Long,
    val updatedAt: Long,
    val syncStatus: SyncStatus,
    val metadata: String? = null
)

enum class RentalStatus {
    ACTIVE, OVERDUE, CLOSED
}

@Serializable
data class RentalItem(
    val uuid: String,
    val rentalUuid: String,
    val garmentUuid: String,
    val garmentId: String? = null, // Convenience field for UI
    val createdAt: Long,
    val updatedAt: Long,
    val syncStatus: SyncStatus
)

fun RentalEntity.toDomain(items: List<RentalItem> = emptyList(), clientName: String? = null) = Rental(
    uuid = uuid,
    clientUuid = clientUuid,
    clientName = clientName,
    startDate = startDate,
    endDate = endDate,
    status = RentalStatus.valueOf(status),
    items = items,
    createdAt = createdAt,
    updatedAt = updatedAt,
    syncStatus = SyncStatus.valueOf(syncStatus),
    metadata = metadata
)

fun Rental.toEntity() = RentalEntity(
    uuid = uuid,
    clientUuid = clientUuid,
    startDate = startDate,
    endDate = endDate,
    status = status.name,
    createdAt = createdAt,
    updatedAt = updatedAt,
    syncStatus = syncStatus.name,
    metadata = metadata
)

fun RentalItemEntity.toDomain(garmentId: String? = null) = RentalItem(
    uuid = uuid,
    rentalUuid = rentalUuid,
    garmentUuid = garmentUuid,
    garmentId = garmentId,
    createdAt = createdAt,
    updatedAt = updatedAt,
    syncStatus = SyncStatus.valueOf(syncStatus)
)

fun RentalItem.toEntity() = RentalItemEntity(
    uuid = uuid,
    rentalUuid = rentalUuid,
    garmentUuid = garmentUuid,
    createdAt = createdAt,
    updatedAt = updatedAt,
    syncStatus = syncStatus.name
)
