package com.example.a212411_nurainanabiha_norizal_Project2

import android.app.Application
import com.example.a212411_nurainanabiha_norizal_Project2.data.AppContainer
import com.example.a212411_nurainanabiha_norizal_Project2.data.AppDataContainer

class StayMateApplication : Application() {

    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()

        container = AppDataContainer(this)
    }
}