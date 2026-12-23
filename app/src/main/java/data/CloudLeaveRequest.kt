package com.example.a212411_nurainanabiha_norizal_Project2.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.ServerTimestamp

data class CloudLeaveRequest(

    val id: String = "",

    val tenancyId: String = "",

    val invitationId: String = "",

    val rentalId: String = "",

    val rentalName: String = "",

    val roomId: Int = 0,

    val roomName: String = "",

    val ownerUid: String = "",

    val tenantUid: String = "",

    val tenantName: String = "",

    val reason: String = "",

    val status: String = "PENDING",

    @ServerTimestamp
    val createdAt: Timestamp? = null,

    val respondedAt: Timestamp? = null
)