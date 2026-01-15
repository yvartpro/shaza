package com.giraso.shaza.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "clients")
@Serializable
data class ClientEntity(
    @PrimaryKey val uuid: String,
    val name: String,
    val phone: String,
    val email: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val syncStatus: String = "PENDING",
    val deletedAt: Long? = null,
    val metadata: String? = null
)
