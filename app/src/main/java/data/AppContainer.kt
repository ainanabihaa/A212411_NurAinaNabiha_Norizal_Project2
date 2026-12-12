package com.example.a212411_nurainanabiha_norizal_Project2.data

import android.content.Context
import com.example.a212411_nurainanabiha_norizal_Project2.data.database.StayMateDatabase
import com.example.a212411_nurainanabiha_norizal_Project2.data.repository.StayMateRepository
import com.example.a212411_nurainanabiha_norizal_Project2.data.repository.OfflineStayMateRepository

interface AppContainer {
    val stayMateRepository: StayMateRepository
}

class AppDataContainer(
    private val context: Context
) : AppContainer {

    override val stayMateRepository: StayMateRepository by lazy {
        OfflineStayMateRepository(
            StayMateDatabase.getDatabase(context)
        )
    }
}