package com.example.a212411_nurainanabiha_norizal_Project2.data.remote

import com.example.a212411_nurainanabiha_norizal_Project2.data.remote.api.NominatimApiService
import com.example.a212411_nurainanabiha_norizal_Project2.data.remote.api.OverpassApiService

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // =====================================
    // API BASE URLS
    // =====================================

    private const val NOMINATIM_BASE_URL =
        "https://nominatim.openstreetmap.org/"

    private const val OVERPASS_BASE_URL =
        "https://overpass.private.coffee/api/"

    private const val OVERPASS_FALLBACK_BASE_URL =
        "https://maps.vk.com/osm/tools/overpass/api/"

    // =====================================
    // HTTP CLIENT
    // =====================================

    private val httpClient = OkHttpClient.Builder()

        .connectTimeout(15, TimeUnit.SECONDS)

        .readTimeout(60, TimeUnit.SECONDS)

        .writeTimeout(15, TimeUnit.SECONDS)

        .retryOnConnectionFailure(false)

        .addInterceptor { chain ->

            val request = chain.request()
                .newBuilder()
                .header(
                    "User-Agent",
                    "StayMate-UKM-Project2/1.0 (+https://ainanabihaa.github.io/tm2213-staymate-eportfolio/)"
                )
                .header(
                    "Accept",
                    "application/json"
                )
                .build()

            chain.proceed(request)
        }

        .build()

    // =====================================
    // RETROFIT BUILDER
    // =====================================

    private fun createRetrofit(
        baseUrl: String
    ): Retrofit {

        return Retrofit.Builder()

            .baseUrl(baseUrl)

            .client(httpClient)

            .addConverterFactory(
                GsonConverterFactory.create()
            )

            .build()
    }

    // =====================================
    // NOMINATIM API
    // =====================================

    val nominatimApi: NominatimApiService by lazy {

        createRetrofit(
            NOMINATIM_BASE_URL
        ).create(
            NominatimApiService::class.java
        )
    }

    // =====================================
    // PRIMARY OVERPASS API
    // =====================================

    val overpassApi: OverpassApiService by lazy {

        createRetrofit(
            OVERPASS_BASE_URL
        ).create(
            OverpassApiService::class.java
        )
    }

    // =====================================
    // FALLBACK OVERPASS API
    // =====================================

    val overpassFallbackApi: OverpassApiService by lazy {

        createRetrofit(
            OVERPASS_FALLBACK_BASE_URL
        ).create(
            OverpassApiService::class.java
        )
    }
}