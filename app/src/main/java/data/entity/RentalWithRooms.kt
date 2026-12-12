package com.example.a212411_nurainanabiha_norizal_Project2.data.entity

import androidx.room.Embedded
import androidx.room.Relation

data class RentalWithRooms(

    @Embedded
    val rental: RentalEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "rentalId"
    )
    val rooms: List<RoomEntity>
)