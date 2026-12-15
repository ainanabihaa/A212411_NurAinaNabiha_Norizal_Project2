package com.example.a212411_nurainanabiha_norizal_Project2.data.repository

import android.os.SystemClock

import com.example.a212411_nurainanabiha_norizal_Project2.data.DistanceUtils
import com.example.a212411_nurainanabiha_norizal_Project2.data.remote.RetrofitClient
import com.example.a212411_nurainanabiha_norizal_Project2.data.remote.model.NominatimResponse

import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

import java.util.Locale

class GeocodingRepository {

    private val api = RetrofitClient.nominatimApi


    // =====================================
    // SHARED CACHE AND RATE LIMIT
    // =====================================

    companion object {

        private val requestMutex = Mutex()

        private var lastRequestTime = 0L

        private const val MIN_REQUEST_INTERVAL = 1100L

        private val searchCache =
            mutableMapOf<String, List<NominatimResponse>>()

        private val reverseCache =
            mutableMapOf<String, NominatimResponse>()
    }


    // =====================================
    // WAIT BEFORE NEXT API REQUEST
    // =====================================

    private suspend fun waitForRequestInterval() {

        val elapsedTime =
            SystemClock.elapsedRealtime() - lastRequestTime

        val remainingTime =
            MIN_REQUEST_INTERVAL - elapsedTime

        if (remainingTime > 0) {
            delay(remainingTime)
        }

        lastRequestTime =
            SystemClock.elapsedRealtime()
    }


    // =====================================
    // FORWARD GEOCODING
    // =====================================

    suspend fun searchAddress(
        address: String
    ): List<NominatimResponse> {

        val cleanAddress = address.trim()

        require(cleanAddress.isNotBlank()) {
            "Property address cannot be empty."
        }

        val cacheKey =
            cleanAddress.lowercase(Locale.ROOT)

        return requestMutex.withLock {

            searchCache[cacheKey]?.let {
                return@withLock it
            }

            waitForRequestInterval()

            val results = api.searchAddress(
                address = cleanAddress
            ).filter { result ->

                val latitude =
                    result.latitude?.toDoubleOrNull()

                val longitude =
                    result.longitude?.toDoubleOrNull()

                DistanceUtils.isValidLocation(
                    latitude,
                    longitude
                ) &&
                        !result.displayName.isNullOrBlank()
            }

            searchCache[cacheKey] = results

            results
        }
    }


    // =====================================
    // REVERSE GEOCODING
    // =====================================

    suspend fun reverseGeocode(

        latitude: Double,

        longitude: Double

    ): NominatimResponse {

        require(
            DistanceUtils.isValidLocation(
                latitude,
                longitude
            )
        ) {
            "Invalid property coordinates."
        }

        val cacheKey = "$latitude,$longitude"

        return requestMutex.withLock {

            reverseCache[cacheKey]?.let {
                return@withLock it
            }

            waitForRequestInterval()

            val result = api.reverseGeocode(

                latitude = latitude,

                longitude = longitude
            )

            require(
                !result.displayName.isNullOrBlank()
            ) {
                "No address found for this location."
            }

            reverseCache[cacheKey] = result

            result
        }
    }
}