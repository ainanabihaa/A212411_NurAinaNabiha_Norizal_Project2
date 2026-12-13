package com.example.a212411_nurainanabiha_norizal_Project2.data

data class Room(
    val id: Int,
    val name: String,
    val capacity: Int,
    val occupantUsernames: List<String> = emptyList(),
    val cloudOccupiedCount: Int? = null
) {
    val occupiedCount: Int
        get() = cloudOccupiedCount ?: occupantUsernames.size

    val availableSpots: Int
        get() = (capacity - occupiedCount).coerceAtLeast(0)

    val isFull: Boolean
        get() = availableSpots == 0
}