package com.example.a212411_nurainanabiha_norizal_Project2.data

data class CloudRoom(
    val id: Int = 0,
    val name: String = "",
    val capacity: Int = 0,
    val occupantUids: List<String> = emptyList(),
    val occupiedCount: Int = 0
)