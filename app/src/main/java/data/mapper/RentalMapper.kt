package com.example.a212411_nurainanabiha_norizal_Project2.data.mapper

import com.example.a212411_nurainanabiha_norizal_Project2.data.Rental
import com.example.a212411_nurainanabiha_norizal_Project2.data.Room
import com.example.a212411_nurainanabiha_norizal_Project2.data.entity.RentalEntity
import com.example.a212411_nurainanabiha_norizal_Project2.data.entity.RoomEntity

fun Rental.toEntity(): RentalEntity {
    return RentalEntity(
        id = id,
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
        tenantPreference = tenantPreference
    )
}

fun Room.toEntity(rentalId: Int): RoomEntity {
    return RoomEntity(
        rentalId = rentalId,
        roomId = id,
        name = name,
        capacity = capacity
    )
}

fun RoomEntity.toModel(
    occupants: List<String> = emptyList()
): Room {
    return Room(
        id = roomId,
        name = name,
        capacity = capacity,
        occupantUsernames = occupants
    )
}

fun RentalEntity.toModel(
    rooms: List<Room>
): Rental {
    return Rental(
        id = id,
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
        rooms = rooms,
        tenantPreference = tenantPreference
    )
}