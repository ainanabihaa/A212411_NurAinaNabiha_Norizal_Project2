package com.example.a212411_nurainanabiha_norizal_Project2.data

data class Campus(
    val name: String,
    val latitude: Double,
    val longitude: Double
)

object CampusLocation {

    val campuses = listOf(
        Campus(
            name = "UKM Bangi",
            latitude = 2.92952621,
            longitude = 101.77993864
        ),
        Campus(
            name = "UKM Cheras",
            latitude = 3.09844655,
            longitude = 101.72447509
        ),
        Campus(
            name = "UKM Kuala Lumpur",
            latitude = 3.16895435,
            longitude = 101.70102684
        )
    )
}