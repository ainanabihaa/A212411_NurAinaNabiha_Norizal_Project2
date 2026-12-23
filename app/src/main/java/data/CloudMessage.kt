package com.example.a212411_nurainanabiha_norizal_Project2.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.ServerTimestamp

data class CloudMessage(

    val id: String = "",

    val senderUid: String = "",

    val text: String = "",

    @ServerTimestamp
    val createdAt: Timestamp? = null
)