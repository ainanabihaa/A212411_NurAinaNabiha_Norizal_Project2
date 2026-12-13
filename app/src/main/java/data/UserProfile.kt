package com.example.a212411_nurainanabiha_norizal_Project2.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.ServerTimestamp

data class UserProfile(
    val uid: String = "",
    val username: String = "",
    val email: String = "",
    val tenantPreference: String = "",

    @get:ServerTimestamp
    val createdAt: Timestamp? = null
)