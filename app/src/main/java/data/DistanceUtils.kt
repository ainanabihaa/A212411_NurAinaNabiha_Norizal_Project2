package com.example.a212411_nurainanabiha_norizal_Project2.data

import android.location.Location
import java.util.Locale

object DistanceUtils {

    fun isValidLocation(
        latitude: Double?,
        longitude: Double?
    ): Boolean {
        return latitude != null &&
                longitude != null &&
                latitude in -90.0..90.0 &&
                longitude in -180.0..180.0
    }

    fun distanceKm(
        fromLatitude: Double,
        fromLongitude: Double,
        toLatitude: Double,
        toLongitude: Double
    ): Double {

        require(
            isValidLocation(fromLatitude, fromLongitude) &&
                    isValidLocation(toLatitude, toLongitude)
        )

        val result = FloatArray(1)

        Location.distanceBetween(
            fromLatitude,
            fromLongitude,
            toLatitude,
            toLongitude,
            result
        )

        return result[0].toDouble() / 1000.0
    }

    fun formatDistance(distanceKm: Double): String {
        return String.format(
            Locale.US,
            "%.1f km",
            distanceKm
        )
    }
}