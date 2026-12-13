package com.example.a212411_nurainanabiha_norizal_Project2.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.PropertyName

data class CloudRental(

    // Rental identity
    val id: String = "",
    val ownerUid: String = "",
    val posterName: String = "",
    @get:PropertyName("isDemo")
    val isDemo: Boolean = false,

    // Basic rental information
    val name: String = "",
    val locationRange: String = "",
    val rentalPrice: String = "",
    val imageKey: String = "",

    // Rental details
    val bedrooms: String = "",
    val bathrooms: String = "",
    val housemates: String = "",
    val furnishing: String = "",
    val wifi: String = "",
    val deposit: String = "",
    val tenantPreference: String = "Not Specified",

    // Room occupancy
    val rooms: List<CloudRoom> = emptyList(),

    // Location information
    val address: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,

    // Listing creation timestamp
    @get:ServerTimestamp
    val createdAt: Timestamp? = null
)