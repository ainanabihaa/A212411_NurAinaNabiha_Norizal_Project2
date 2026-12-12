package com.example.a212411_nurainanabiha_norizal_Project2.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rentals")
data class RentalEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val locationRange: String,
    val rentalPrice: String,
    val posterName: String,
    val imageRes: Int,
    val bedrooms: String,
    val bathrooms: String,
    val housemates: String,
    val furnishing: String,
    val wifi: String,
    val deposit: String,
    val tenantPreference: String = "Not Specified"
)