package com.example.a212411_nurainanabiha_norizal_Project2.data.mapper

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

import com.example.a212411_nurainanabiha_norizal_Project2.R
import com.example.a212411_nurainanabiha_norizal_Project2.data.Rental
import com.example.a212411_nurainanabiha_norizal_Project2.data.Room
import com.example.a212411_nurainanabiha_norizal_Project2.data.entity.SavedRentalEntity

private val savedRentalGson = Gson()

// =====================================
// RENTAL MODEL TO SAVED RENTAL ENTITY
// =====================================

fun Rental.toSavedRentalEntity(
    context: Context,
    accountUid: String,
    savedAt: Long = System.currentTimeMillis()
): SavedRentalEntity {

    require(accountUid.isNotBlank())
    require(cloudId.isNotBlank())

    val imageKey = try {

        context.resources.getResourceEntryName(imageRes)

    } catch (e: Exception) {

        ""
    }

    // Cache room capacity and occupancy counts,
    // without storing individual tenant identities.
    val cachedRooms = rooms.map { room ->

        Room(
            id = room.id,
            name = room.name,
            capacity = room.capacity,
            occupantUsernames = emptyList(),
            cloudOccupiedCount = room.occupiedCount
        )
    }

    return SavedRentalEntity(
        accountUid = accountUid,
        cloudId = cloudId,
        rentalId = id,

        name = name,
        locationRange = locationRange,
        rentalPrice = rentalPrice,
        posterName = posterName,
        imageKey = imageKey,

        bedrooms = bedrooms,
        bathrooms = bathrooms,
        housemates = housemates,
        furnishing = furnishing,
        wifi = wifi,
        deposit = deposit,
        tenantPreference = tenantPreference,

        roomsJson = savedRentalGson.toJson(cachedRooms),

        ownerUid = ownerUid,
        isDemo = isDemo,

        address = address,
        latitude = latitude,
        longitude = longitude,

        savedAt = savedAt,
        lastUpdatedAt = System.currentTimeMillis()
    )
}

// =====================================
// SAVED RENTAL ENTITY TO RENTAL MODEL
// =====================================

fun SavedRentalEntity.toSavedRentalModel(
    context: Context
): Rental {

    val resolvedImageRes = context.resources.getIdentifier(
        imageKey,
        "drawable",
        context.packageName
    )

    val imageRes = if (resolvedImageRes != 0) {

        resolvedImageRes

    } else {

        R.drawable.vistabangiahmad
    }

    val roomListType = object :
        TypeToken<List<Room>>() {}.type

    val cachedRooms: List<Room> = try {

        savedRentalGson.fromJson<List<Room>>(
            roomsJson,
            roomListType
        ) ?: emptyList()

    } catch (e: Exception) {

        emptyList()
    }

    return Rental(
        id = rentalId,
        name = name,
        locationRange = locationRange,
        rentalPrice = rentalPrice,
        posterName = posterName,
        imageRes = imageRes,

        bedrooms = bedrooms,
        bathrooms = bathrooms,
        housemates = housemates,
        furnishing = furnishing,
        wifi = wifi,
        deposit = deposit,

        rooms = cachedRooms,
        tenantPreference = tenantPreference,

        cloudId = cloudId,
        ownerUid = ownerUid,
        isDemo = isDemo,

        address = address,
        latitude = latitude,
        longitude = longitude
    )
}