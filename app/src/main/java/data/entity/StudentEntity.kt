package com.example.a212411_nurainanabiha_norizal_Project2.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey
    val username: String,
    val tenantPreference: String?
)