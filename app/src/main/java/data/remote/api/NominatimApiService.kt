package com.example.a212411_nurainanabiha_norizal_Project2.data.remote.api

import com.example.a212411_nurainanabiha_norizal_Project2.data.remote.model.NominatimResponse

import retrofit2.http.GET
import retrofit2.http.Query

interface NominatimApiService {

    // =====================================
    // FORWARD GEOCODING
    // Address -> Coordinates
    // =====================================

    @GET("search")
    suspend fun searchAddress(

        @Query("q")
        address: String,

        @Query("format")
        format: String = "jsonv2",

        @Query("countrycodes")
        countryCodes: String = "my",

        @Query("limit")
        limit: Int = 5

    ): List<NominatimResponse>


    // =====================================
    // REVERSE GEOCODING
    // Coordinates -> Address
    // =====================================

    @GET("reverse")
    suspend fun reverseGeocode(

        @Query("lat")
        latitude: Double,

        @Query("lon")
        longitude: Double,

        @Query("format")
        format: String = "jsonv2"

    ): NominatimResponse
}