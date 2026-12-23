package com.example.a212411_nurainanabiha_norizal_Project2.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.ServerTimestamp

data class CloudTenancy(

    val tenantUid: String = "",

    val ownerUid: String = "",

    val rentalId: String = "",

    val roomId: Int = 0,

    val invitationId: String = "",

    val status: String = "ACTIVE",

    @ServerTimestamp
    val joinedAt: Timestamp? = null
)