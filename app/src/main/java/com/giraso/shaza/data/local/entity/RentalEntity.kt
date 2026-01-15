package com.giraso.shaza.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "rentals")
@Serializable
data class RentalEntity(
    @PrimaryKey val uuid: String,
    val clientUuid: String,
    val startDate: Long,
    val endDate: Long,
    val status: String, // ACTIVE | OVERDUE | CLOSED
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val syncStatus: String = "PENDING",
    val deletedAt: Long? = null,
    val metadata: String? = null
)

@Entity(tableName = "rental_items")
@Serializable
data class RentalItemEntity(
    @PrimaryKey val uuid: String,
    val rentalUuid: String,
    val garmentUuid: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val syncStatus: String = "PENDING",
    val deletedAt: Long? = null
)
