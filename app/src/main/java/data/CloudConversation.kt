package com.example.a212411_nurainanabiha_norizal_Project2.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.ServerTimestamp

data class CloudConversation(

    val id: String = "",

    val rentalId: String = "",

    val rentalName: String = "",

    val ownerUid: String = "",

    val ownerName: String = "",

    val tenantUid: String = "",

    val tenantName: String = "",

    val participantUids: List<String> = emptyList(),

    val lastMessage: String = "",

    @ServerTimestamp
    val createdAt: Timestamp? = null,

    @ServerTimestamp
    val updatedAt: Timestamp? = null,

    // PARTICIPANT EMAILS

    val ownerEmail: String = "",

    val tenantEmail: String = ""
)