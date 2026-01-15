package com.giraso.shaza.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "garments")
@Serializable
data class GarmentEntity(
    @PrimaryKey val uuid: String,
    val id: String, // Short human-readable code
    val status: String, // AVAILABLE | RENTED | LOST | MAINTENANCE
    val imageUrl: String? = null,
    val localImagePath: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val syncStatus: String = "PENDING", // PENDING | SYNCED | FAILED
    val deletedAt: Long? = null,
    val metadata: String? = null // JSON metadata
)
