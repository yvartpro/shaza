package com.giraso.shaza.data.remote

import com.giraso.shaza.data.local.entity.ClientEntity
import com.giraso.shaza.data.local.entity.GarmentEntity
import com.giraso.shaza.data.local.entity.RentalEntity
import com.giraso.shaza.data.local.entity.RentalItemEntity
import com.giraso.shaza.data.model.ApiResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class ShazaApiService(private val client: HttpClient, private val baseUrl: String) {

    // Garments
    suspend fun syncGarment(garment: GarmentEntity): ApiResponse<GarmentEntity> =
        client.post("$baseUrl/garments/sync") {
            contentType(ContentType.Application.Json)
            setBody(garment)
        }.body()

    suspend fun fetchGarments(): ApiResponse<List<GarmentEntity>> =
        client.get("$baseUrl/garments").body()

    // Clients
    suspend fun syncClient(clientData: ClientEntity): ApiResponse<ClientEntity> =
        client.post("$baseUrl/clients/sync") {
            contentType(ContentType.Application.Json)
            setBody(clientData)
        }.body()

    suspend fun fetchClients(): ApiResponse<List<ClientEntity>> =
        client.get("$baseUrl/clients").body()

    // Rentals
    suspend fun syncRental(rental: RentalEntity): ApiResponse<RentalEntity> =
        client.post("$baseUrl/rentals/sync") {
            contentType(ContentType.Application.Json)
            setBody(rental)
        }.body()

    suspend fun syncRentalItems(items: List<RentalItemEntity>): ApiResponse<List<RentalItemEntity>> =
        client.post("$baseUrl/rentals/items/sync") {
            contentType(ContentType.Application.Json)
            setBody(items)
        }.body()
}
