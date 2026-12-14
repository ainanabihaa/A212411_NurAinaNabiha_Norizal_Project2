
package com.example.a212411_nurainanabiha_norizal_Project2.data

import androidx.annotation.DrawableRes
import com.example.a212411_nurainanabiha_norizal_Project2.R

data class Rental(
    val id: Int,
    val name: String,
    val locationRange: String,
    val rentalPrice: String,
    val posterName: String,
    @DrawableRes val imageRes: Int,

    // Expandable Rental Details
    val bedrooms: String,
    val bathrooms: String,
    val housemates: String,
    val furnishing: String,
    val wifi: String,
    val deposit: String,

    // Room occupancy information
    val rooms: List<Room> = emptyList(),

    // Tenant preference
    val tenantPreference: String = "Not Specified",
    val cloudId: String = "",
    val ownerUid: String = "",
    val isDemo: Boolean = false,

    val address: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null
)

val rentalList = listOf(

    // ========================================
    // RENTAL 1 - MALE ONLY
    // ========================================
    Rental(
        id = 1,
        name = "Vista Bangi Apartment",
        locationRange = "1.2km from UKM Bangi",
        rentalPrice = "RM250/month",
        posterName = "ahmadhamdan",
        imageRes = R.drawable.vistabangiahmad,

        bedrooms = "3 Bedrooms",
        bathrooms = "2 Bathroom",
        housemates = "7 Housemates",
        furnishing = "Fully Furnished",
        wifi = "Available",
        deposit = "RM800",
        tenantPreference = "Male Only",

        rooms = listOf(
            Room(
                1, "Room 1", 3,
                listOf("Ahmad", "Amir", "Hakim")
            ),
            Room(
                2, "Room 2", 3,
                listOf("Danish", "Irfan")
            ),
            Room(
                3, "Room 3", 2,
                listOf("Faiz", "Syafiq")
            )
        )
    ),

    // ========================================
    // RENTAL 2 - FEMALE ONLY
    // ========================================
    Rental(
        id = 2,
        name = "Laman Midah Condominium",
        locationRange = "2km from UKM Cheras",
        rentalPrice = "RM300/month",
        posterName = "anitamah",
        imageRes = R.drawable.lamanmidah,

        bedrooms = "4 Bedrooms",
        bathrooms = "2 Bathroom",
        housemates = "5 Housemates",
        furnishing = "Fully Furnished",
        wifi = "Available",
        deposit = "RM1000",
        tenantPreference = "Female Only",

        rooms = listOf(
            Room(
                1, "Room 1", 2,
                listOf("Aisyah", "Farah")
            ),
            Room(
                2, "Room 2", 2,
                listOf("Nabila")
            ),
            Room(
                3, "Room 3", 2,
                listOf("Sofia")
            ),
            Room(
                4, "Room 4", 2,
                listOf("Huda")
            )
        )
    ),

    // ========================================
    // RENTAL 3 - FEMALE ONLY
    // ========================================
    Rental(
        id = 3,
        name = "Vista Bangi Apartment",
        locationRange = "1.2km from UKM Bangi",
        rentalPrice = "RM300/month",
        posterName = "missaisyah",
        imageRes = R.drawable.vistabangiahmad,

        bedrooms = "3 Bedrooms",
        bathrooms = "2 Bathroom",
        housemates = "8 Housemates",
        furnishing = "Partially Furnished",
        wifi = "Not Available",
        deposit = "RM400",
        tenantPreference = "Female Only",

        rooms = listOf(
            Room(
                1, "Room 1", 3,
                listOf("Alia", "Yasmin", "Iman")
            ),
            Room(
                2, "Room 2", 3,
                listOf("Nadia", "Yusra", "Izzah")
            ),
            Room(
                3, "Room 3", 3,
                listOf("Balqis", "Zahra")
            )
        )
    ),

    // ========================================
    // RENTAL 4 - FEMALE ONLY
    // ========================================
    Rental(
        id = 4,
        name = "Taman Perumahan Imperial Idaman",
        locationRange = "4km from UKM Cheras",
        rentalPrice = "RM400/month",
        posterName = "anitamah",
        imageRes = R.drawable.imperialidaman,

        bedrooms = "4 Bedrooms",
        bathrooms = "3 Bathroom",
        housemates = "4 Housemates",
        furnishing = "Partially Furnished",
        wifi = "Available",
        deposit = "RM700",
        tenantPreference = "Female Only",

        rooms = listOf(
            Room(
                1, "Room 1", 2,
                listOf("Amira")
            ),
            Room(
                2, "Room 2", 2,
                listOf("Izzati")
            ),
            Room(
                3, "Room 3", 2,
                listOf("Maisarah")
            ),
            Room(
                4, "Room 4", 2,
                listOf("Syahirah")
            )
        )
    ),

    // ========================================
    // RENTAL 5 - FEMALE ONLY
    // ========================================
    Rental(
        id = 5,
        name = "Residensi Ostia",
        locationRange = "5km from UKM Bangi",
        rentalPrice = "RM200/month",
        posterName = "missaisyah",
        imageRes = R.drawable.ostia,

        bedrooms = "4 Bedrooms",
        bathrooms = "3 Bathroom",
        housemates = "9 Housemates",
        furnishing = "Fully Furnished",
        wifi = "Not Available",
        deposit = "RM500",
        tenantPreference = "Female Only",

        rooms = listOf(
            Room(
                1, "Room 1", 3,
                listOf("Nurul", "Alya", "Sakinah")
            ),
            Room(
                2, "Room 2", 3,
                listOf("Aina", "Fatin")
            ),
            Room(
                3, "Room 3", 2,
                listOf("Husna", "Qistina")
            ),
            Room(
                4, "Room 4", 2,
                listOf("Marissa", "Najwa")
            )
        )
    ),

    // ========================================
    // RENTAL 6 - MALE ONLY
    // ========================================
    Rental(
        id = 6,
        name = "Vista Hijauan Apartment",
        locationRange = "5km from UKM Bangi",
        rentalPrice = "RM180/month",
        posterName = "ojiedaud",
        imageRes = R.drawable.vistahijauan,

        bedrooms = "4 Bedrooms",
        bathrooms = "2 Bathroom",
        housemates = "8 Housemates",
        furnishing = "Not Furnished",
        wifi = "Available",
        deposit = "RM300",
        tenantPreference = "Male Only",

        rooms = listOf(
            Room(
                1, "Room 1", 2,
                listOf("Mikhail", "Hafiz")
            ),
            Room(
                2, "Room 2", 3,
                listOf("Azim", "Ikmal")
            ),
            Room(
                3, "Room 3", 2,
                listOf("Afiq", "Khairul")
            ),
            Room(
                4, "Room 4", 3,
                listOf("Naufal", "Firdaus")
            )
        )
    )
)
