package com.giraso.shaza.data.remote

import com.giraso.shaza.data.model.ApiResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.json.Json
import org.awala.awala.utils.Logger

class ApiClient(private val client: HttpClient, private val baseUrl: String) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun requestRide(token: String?, request: RideRequest): ApiResponse<RideRequest> =
        client.post("$baseUrl/rider/request/ride") {
            contentType(ContentType.Application.Json)
            header("Authorization", "Bearer $token")
            setBody(request)
        }.body()
}
