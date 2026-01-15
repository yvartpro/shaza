package com.giraso.shaza.domain.model

import com.giraso.shaza.data.local.entity.GarmentEntity
import kotlinx.serialization.Serializable

@Serializable
data class Garment(
    val uuid: String,
    val id: String,
    val status: GarmentStatus,
    val imageUrl: String? = null,
    val localImagePath: String? = null,
    val createdAt: Long,
    val updatedAt: Long,
    val syncStatus: SyncStatus,
    val metadata: String? = null
)

enum class GarmentStatus {
    AVAILABLE, RENTED, LOST, MAINTENANCE
}

enum class SyncStatus {
    PENDING, SYNCED, FAILED
}

fun GarmentEntity.toDomain() = Garment(
    uuid = uuid,
    id = id,
    status = GarmentStatus.valueOf(status),
    imageUrl = imageUrl,
    localImagePath = localImagePath,
    createdAt = createdAt,
    updatedAt = updatedAt,
    syncStatus = SyncStatus.valueOf(syncStatus),
    metadata = metadata
)

fun Garment.toEntity() = GarmentEntity(
    uuid = uuid,
    id = id,
    status = status.name,
    imageUrl = imageUrl,
    localImagePath = localImagePath,
    createdAt = createdAt,
    updatedAt = updatedAt,
    syncStatus = syncStatus.name,
    metadata = metadata
)
