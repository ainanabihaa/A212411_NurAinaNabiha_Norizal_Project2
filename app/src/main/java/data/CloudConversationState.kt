package com.example.a212411_nurainanabiha_norizal_Project2.data

import com.google.firebase.Timestamp

data class CloudConversationState(
    val isStarred: Boolean = false,
    val archivedAt: Timestamp? = null,
    val lastReadAt: Timestamp? = null
)