package com.example.a212411_nurainanabiha_norizal_Project2.data.mapper

import android.content.Context
import com.example.a212411_nurainanabiha_norizal_Project2.data.CloudRental
import com.example.a212411_nurainanabiha_norizal_Project2.data.CloudRoom
import com.example.a212411_nurainanabiha_norizal_Project2.data.Rental
import com.example.a212411_nurainanabiha_norizal_Project2.data.Room
import com.example.a212411_nurainanabiha_norizal_Project2.R
import com.example.a212411_nurainanabiha_norizal_Project2.data.DistanceUtils
import com.example.a212411_nurainanabiha_norizal_Project2.data.CampusLocation

fun Rental.toCloudRental(
    context: Context,
    documentId: String,
    ownerUid: String,
    ownerName: String,
    demo: Boolean = false
): CloudRental {

    return CloudRental(
        id = documentId,
        ownerUid = ownerUid,
        posterName = ownerName,
        isDemo = demo,
        name = name,
        locationRange = locationRange,
        rentalPrice = rentalPrice,
        imageKey = context.resources.getResourceEntryName(imageRes),
        bedrooms = bedrooms,
        bathrooms = bathrooms,
        housemates = housemates,
        furnishing = furnishing,
        address = address,
        latitude = latitude,
        longitude = longitude,
        wifi = wifi,
        deposit = deposit,
        tenantPreference = tenantPreference,
        rooms = rooms.map { room ->
            CloudRoom(
                id = room.id,
                name = room.name,
                capacity = room.capacity,
                occupantUids = emptyList(),
                occupiedCount = if (demo) room.occupiedCount else 0
            )
        }
    )
}

// Convert Firestore rental into the existing UI model.
fun CloudRental.toModel(
    context: Context,
    localId: Int
): Rental {

    val drawableId = context.resources.getIdentifier(
        imageKey,
        "drawable",
        context.packageName
    )

    // Calculate distance from the nearest UKM campus
    val rentalLatitude = latitude
    val rentalLongitude = longitude

    val calculatedLocationRange =
        if (
            rentalLatitude != null &&
            rentalLongitude != null &&
            DistanceUtils.isValidLocation(
                rentalLatitude,
                rentalLongitude
            )
        ) {

            val nearestCampus = CampusLocation.campuses
                .map { campus ->

                    val distance = DistanceUtils.distanceKm(
                        fromLatitude = campus.latitude,
                        fromLongitude = campus.longitude,
                        toLatitude = rentalLatitude,
                        toLongitude = rentalLongitude
                    )

                    campus to distance
                }
                .minByOrNull { it.second }

            if (nearestCampus != null) {

                val campus = nearestCampus.first
                val distance = nearestCampus.second

                "${DistanceUtils.formatDistance(distance)} from ${campus.name}"

            } else {
                locationRange
            }

        } else {
            locationRange
        }

    return Rental(
        id = localId,
        name = name,
        locationRange = calculatedLocationRange,
        rentalPrice = rentalPrice,
        posterName = posterName,

        imageRes = if (drawableId != 0) {
            drawableId
        } else {
            R.drawable.vistabangiahmad
        },

        bedrooms = bedrooms,
        bathrooms = bathrooms,
        housemates = housemates,
        furnishing = furnishing,
        wifi = wifi,
        deposit = deposit,

        rooms = rooms.map { cloudRoom ->
            Room(
                id = cloudRoom.id,
                name = cloudRoom.name,
                capacity = cloudRoom.capacity,
                occupantUsernames = emptyList(),
                cloudOccupiedCount = cloudRoom.occupiedCount
            )
        },

        tenantPreference = tenantPreference,
        cloudId = id,
        ownerUid = ownerUid,
        isDemo = isDemo,
        address = address,
        latitude = latitude,
        longitude = longitude
    )
}