package com.example.a212411_nurainanabiha_norizal_Project2.data.remote.api

import com.example.a212411_nurainanabiha_norizal_Project2.data.remote.model.OverpassResponse

import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

interface OverpassApiService {

    // =====================================
    // NEARBY FACILITIES REQUEST
    // =====================================

    @FormUrlEncoded
    @POST("interpreter")
    suspend fun getNearbyFacilities(

        @Field("data")
        query: String

    ): OverpassResponse
}