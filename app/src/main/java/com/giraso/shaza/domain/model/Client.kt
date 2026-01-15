package com.giraso.shaza.domain.model

import com.giraso.shaza.data.local.entity.ClientEntity
import kotlinx.serialization.Serializable

@Serializable
data class Client(
    val uuid: String,
    val name: String,
    val phone: String,
    val email: String? = null,
    val createdAt: Long,
    val updatedAt: Long,
    val syncStatus: SyncStatus,
    val metadata: String? = null
)

fun ClientEntity.toDomain() = Client(
    uuid = uuid,
    name = name,
    phone = phone,
    email = email,
    createdAt = createdAt,
    updatedAt = updatedAt,
    syncStatus = SyncStatus.valueOf(syncStatus),
    metadata = metadata
)

fun Client.toEntity() = ClientEntity(
    uuid = uuid,
    name = name,
    phone = phone,
    email = email,
    createdAt = createdAt,
    updatedAt = updatedAt,
    syncStatus = syncStatus.name,
    metadata = metadata
)
