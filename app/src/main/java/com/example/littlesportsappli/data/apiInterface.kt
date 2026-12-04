package com.example.littlesportsappli.data

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

interface apiInterface {
    @POST("directions/v2:computeRoutes")
    suspend fun getRoutes(
        @Header("X-Goog-Api-Key") apiKey: String,
        @Header("X-Goog-FieldMask") fieldMask: String,
        @Body request: RoutesRequest
    ): RoutesResponse
}