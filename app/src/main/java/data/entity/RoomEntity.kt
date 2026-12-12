package com.example.a212411_nurainanabiha_norizal_Project2.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "rooms",
    primaryKeys = ["rentalId", "roomId"],
    foreignKeys = [
        ForeignKey(
            entity = RentalEntity::class,
            parentColumns = ["id"],
            childColumns = ["rentalId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["rentalId"])]
)
data class RoomEntity(
    val rentalId: Int,
    val roomId: Int,
    val name: String,
    val capacity: Int
)