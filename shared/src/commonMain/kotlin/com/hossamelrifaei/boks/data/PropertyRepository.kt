package com.hossamelrifaei.boks.data

import io.ktor.client.call.body
import io.ktor.http.HttpMethod

class PropertyRepository(private val api: ApiClient) {
    suspend fun list(): List<Property> =
        api.sendSignedIn(HttpMethod.Get, "/properties").body()

    suspend fun get(id: String): Property =
        api.sendSignedIn(HttpMethod.Get, "/properties/$id").body()

    suspend fun create(request: CreatePropertyRequest) {
        api.sendSignedIn(HttpMethod.Post, "/properties", request)
    }

    suspend fun update(id: String, request: UpdatePropertyRequest) {
        api.sendSignedIn(HttpMethod.Patch, "/properties/$id", request)
    }

    suspend fun delete(id: String) {
        api.sendSignedIn(HttpMethod.Delete, "/properties/$id")
    }

    /** Newest first. */
    suspend fun valuations(id: String): List<Valuation> =
        api.sendSignedIn(HttpMethod.Get, "/properties/$id/valuations").body()

    /** Replaces the value already saved for that day, if there is one. */
    suspend fun saveValuation(id: String, amount: String, valuedOn: String) {
        val request = SaveValuationRequest(amount, valuedOn)
        api.sendSignedIn(HttpMethod.Post, "/properties/$id/valuations", request)
    }
}
