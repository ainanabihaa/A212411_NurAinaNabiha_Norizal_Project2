package com.example.a212411_nurainanabiha_norizal_Project2.data.entity

import androidx.room.Entity

@Entity(
    tableName = "saved_rentals",
    primaryKeys = ["accountUid", "cloudId"]
)
data class SavedRentalEntity(

    // =====================================
    // WISHLIST OWNERSHIP
    // =====================================

    val accountUid: String,
    val cloudId: String,
    val rentalId: Int,

    // =====================================
    // PROPERTY INFORMATION
    // =====================================

    val name: String,
    val locationRange: String,
    val rentalPrice: String,
    val posterName: String,
    val imageKey: String,

    // =====================================
    // RENTAL DETAILS
    // =====================================

    val bedrooms: String,
    val bathrooms: String,
    val housemates: String,
    val furnishing: String,
    val wifi: String,
    val deposit: String,
    val tenantPreference: String,

    // =====================================
    // ROOM INFORMATION
    // =====================================

    val roomsJson: String,

    // =====================================
    // CLOUD OWNERSHIP
    // =====================================

    val ownerUid: String,
    val isDemo: Boolean,

    // =====================================
    // PROPERTY LOCATION
    // =====================================

    val address: String,
    val latitude: Double?,
    val longitude: Double?,

    // =====================================
    // CACHE TIMESTAMPS
    // =====================================

    val savedAt: Long,
    val lastUpdatedAt: Long
)