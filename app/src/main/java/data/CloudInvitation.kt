package com.example.a212411_nurainanabiha_norizal_Project2.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.ServerTimestamp

data class CloudInvitation(

    val id: String = "",

    val conversationId: String = "",

    val rentalId: String = "",

    val rentalName: String = "",

    val roomId: Int = 0,

    val roomName: String = "",

    val ownerUid: String = "",

    val ownerName: String = "",

    val tenantUid: String = "",

    val tenantName: String = "",

    val status: String = "PENDING",

    @ServerTimestamp
    val createdAt: Timestamp? = null,

    val respondedAt: Timestamp? = null
)