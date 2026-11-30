package com.example.spaceexplorer.data.remote

import com.example.spaceexplorer.data.remote.dto.*
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface NasaApiService {

    @GET("planetary/apod")
    suspend fun getApod(
        @Query("api_key") apiKey: String
    ): ApodDto

    @GET("planetary/apod")
    suspend fun getRandomApod(
        @Query("api_key") apiKey: String,
        @Query("count") count: Int = 1
    ): List<ApodDto>

    @GET("neo/rest/v1/feed")
    suspend fun getAsteroidsFeed(
        @Query("start_date") startDate: String? = null,
        @Query("end_date") endDate: String? = null,
        @Query("api_key") apiKey: String
    ): NeoWsFeedDto

    @GET("neo/rest/v1/neo/{asteroid_id}")
    suspend fun getAsteroidDetails(
        @Path("asteroid_id") asteroidId: String,
        @Query("api_key") apiKey: String
    ): NeoWsItemDto

    @GET("DONKI/FLR")
    suspend fun getSolarFlares(
        @Query("startDate") startDate: String? = null,
        @Query("endDate") endDate: String? = null,
        @Query("api_key") apiKey: String
    ): List<SolarFlareDto>

    @GET("DONKI/CME")
    suspend fun getCmes(
        @Query("startDate") startDate: String? = null,
        @Query("endDate") endDate: String? = null,
        @Query("api_key") apiKey: String
    ): List<CmeDto>

    @GET("DONKI/GST")
    suspend fun getGeomagneticStorms(
        @Query("startDate") startDate: String? = null,
        @Query("endDate") endDate: String? = null,
        @Query("api_key") apiKey: String
    ): List<GeomagneticStormDto>
}
