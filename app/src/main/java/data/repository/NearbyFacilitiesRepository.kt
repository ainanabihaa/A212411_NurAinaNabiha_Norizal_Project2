package com.example.a212411_nurainanabiha_norizal_Project2.data.repository

import android.util.Log

import com.example.a212411_nurainanabiha_norizal_Project2.data.DistanceUtils
import com.example.a212411_nurainanabiha_norizal_Project2.data.NearbyFacility
import com.example.a212411_nurainanabiha_norizal_Project2.data.remote.RetrofitClient
import com.example.a212411_nurainanabiha_norizal_Project2.data.remote.model.OverpassResponse

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

import retrofit2.HttpException
import java.io.IOException

class NearbyFacilitiesRepository {

    private val primaryApi =
        RetrofitClient.overpassApi

    private val fallbackApi =
        RetrofitClient.overpassFallbackApi

    private val requestMutex = Mutex()

    private val searchRadiusMeters = 2000

    // =====================================
    // TEMPORARY CACHE
    // =====================================

    private data class CacheEntry(
        val facilities: List<NearbyFacility>,
        val savedAt: Long
    )

    private val cache =
        mutableMapOf<String, CacheEntry>()

    private val cacheDuration =
        10 * 60 * 1000L

    // =====================================
    // RETRIEVE NEARBY FACILITIES
    // =====================================

    suspend fun getNearbyFacilities(
        latitude: Double,
        longitude: Double
    ): List<NearbyFacility> = requestMutex.withLock {

        require(
            DistanceUtils.isValidLocation(
                latitude,
                longitude
            )
        ) {
            "Invalid property coordinates."
        }

        // Cache is based on property coordinates.

        val cacheKey = "$latitude,$longitude"

        val cached = cache[cacheKey]

        if (
            cached != null &&
            System.currentTimeMillis() - cached.savedAt <
            cacheDuration
        ) {

            Log.d(
                "StayMateFacilities",
                "Using cached facility results."
            )

            return@withLock cached.facilities
        }

        // Remove expired cache entries.

        cache.entries.removeAll { entry ->

            System.currentTimeMillis() -
                    entry.value.savedAt >= cacheDuration
        }

        // =====================================
        // OVERPASS QUERY
        // =====================================

        val query = """
            [out:json][timeout:25];
            (
              nwr["amenity"~"^(restaurant|cafe|fast_food)$"]
                (around:$searchRadiusMeters,$latitude,$longitude);

              nwr["shop"~"^(supermarket|convenience|mall)$"]
                (around:$searchRadiusMeters,$latitude,$longitude);

              nwr["amenity"~"^(hospital|clinic|pharmacy|doctors)$"]
                (around:$searchRadiusMeters,$latitude,$longitude);

              nwr["highway"="bus_stop"]
                (around:$searchRadiusMeters,$latitude,$longitude);

              nwr["railway"~"^(station|halt)$"]
                (around:$searchRadiusMeters,$latitude,$longitude);

              nwr["amenity"="bus_station"]
                (around:$searchRadiusMeters,$latitude,$longitude);

              nwr["amenity"~"^(bank|atm)$"]
                (around:$searchRadiusMeters,$latitude,$longitude);

              nwr["shop"="laundry"]
                (around:$searchRadiusMeters,$latitude,$longitude);
            );
            out center;
        """.trimIndent()

        val response = requestFacilities(query)

        val elements = response.elements
            ?: throw IOException(
                "Invalid facility response."
            )

        // =====================================
        // MAP API RESPONSE TO FACILITY MODEL
        // =====================================

        val facilities = elements.mapNotNull { element ->

            val id = element.id
                ?: return@mapNotNull null

            val type = element.type
                ?: return@mapNotNull null

            val tags = element.tags
                ?: return@mapNotNull null

            val facilityLatitude =
                element.latitude
                    ?: element.center?.latitude
                    ?: return@mapNotNull null

            val facilityLongitude =
                element.longitude
                    ?: element.center?.longitude
                    ?: return@mapNotNull null

            if (
                !DistanceUtils.isValidLocation(
                    facilityLatitude,
                    facilityLongitude
                )
            ) {
                return@mapNotNull null
            }

            val category = determineCategory(tags)
                ?: return@mapNotNull null

            val defaultName = (
                    tags["amenity"]
                        ?: tags["shop"]
                        ?: tags["highway"]
                        ?: tags["railway"]
                        ?: "Facility"
                    ).replace("_", " ")
                .replaceFirstChar { it.uppercase() }

            val name =
                tags["name"]?.takeIf { it.isNotBlank() }
                    ?: tags["brand"]?.takeIf { it.isNotBlank() }
                    ?: defaultName

            val distance = DistanceUtils.distanceKm(
                fromLatitude = latitude,
                fromLongitude = longitude,
                toLatitude = facilityLatitude,
                toLongitude = facilityLongitude
            )

            NearbyFacility(
                id = "$type/$id",
                name = name,
                category = category,
                latitude = facilityLatitude,
                longitude = facilityLongitude,
                distanceKm = distance
            )

        }.filter {

            it.distanceKm <=
                    searchRadiusMeters / 1000.0

        }.distinctBy {

            it.id

        }.sortedBy {

            it.distanceKm
        }

        // =====================================
        // CACHE SUCCESSFUL RESULTS
        // =====================================

        cache[cacheKey] = CacheEntry(
            facilities = facilities,
            savedAt = System.currentTimeMillis()
        )

        Log.d(
            "StayMateFacilities",
            "${facilities.size} facilities retrieved successfully."
        )

        facilities
    }

    // =====================================
    // VALIDATE API RESPONSE
    // =====================================

    private fun validateResponse(
        response: OverpassResponse
    ): OverpassResponse {

        if (!response.remark.isNullOrBlank()) {

            throw IOException(
                "Incomplete Overpass response: ${response.remark}"
            )
        }

        if (response.elements == null) {

            throw IOException(
                "Overpass response does not contain elements."
            )
        }

        return response
    }

    // =====================================
    // CONTROLLED SERVER FALLBACK
    // =====================================

    private suspend fun requestFacilities(
        query: String
    ): OverpassResponse {

        try {

            Log.d(
                "StayMateFacilities",
                "Requesting primary Overpass server."
            )

            val response = primaryApi
                .getNearbyFacilities(query)

            return validateResponse(response)

        } catch (e: CancellationException) {

            throw e

        } catch (e: HttpException) {

            Log.w(
                "StayMateFacilities",
                "Primary server HTTP error: ${e.code()}",
                e
            )

            // Do not bypass rate limits or access restrictions.

            if (e.code() !in listOf(500, 502, 503, 504)) {

                throw e
            }

        } catch (e: IOException) {

            // Includes connection errors, timeouts
            // and malformed JSON responses.

            Log.w(
                "StayMateFacilities",
                "Primary server network or response error.",
                e
            )
        }

        // Brief delay before attempting fallback.

        delay(2000L)

        Log.d(
            "StayMateFacilities",
            "Requesting fallback Overpass server."
        )

        val fallbackResponse =
            fallbackApi.getNearbyFacilities(query)

        return validateResponse(fallbackResponse)
    }

    // =====================================
    // FACILITY CATEGORY MAPPING
    // =====================================

    private fun determineCategory(
        tags: Map<String, String>
    ): String? {

        val amenity = tags["amenity"]
        val shop = tags["shop"]
        val highway = tags["highway"]
        val railway = tags["railway"]

        return when {

            amenity in listOf(
                "restaurant",
                "cafe",
                "fast_food"
            ) -> "Food & Drinks"

            shop in listOf(
                "supermarket",
                "convenience",
                "mall"
            ) -> "Shopping"

            amenity in listOf(
                "hospital",
                "clinic",
                "pharmacy",
                "doctors"
            ) -> "Healthcare"

            highway == "bus_stop" ||
                    railway in listOf("station", "halt") ||
                    amenity == "bus_station" -> "Transport"

            amenity in listOf(
                "bank",
                "atm"
            ) -> "Banking"

            shop == "laundry" -> "Laundry"

            else -> null
        }
    }
}