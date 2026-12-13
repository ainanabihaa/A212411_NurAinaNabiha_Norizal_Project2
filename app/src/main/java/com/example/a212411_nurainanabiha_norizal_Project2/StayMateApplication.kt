
package com.example.a212411_nurainanabiha_norizal_Project2

import android.app.Application
import android.util.Log
import com.google.firebase.FirebaseApp
import com.example.a212411_nurainanabiha_norizal_Project2.data.AppContainer
import com.example.a212411_nurainanabiha_norizal_Project2.data.AppDataContainer

class StayMateApplication : Application() {

    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()

        // Existing Room Database configuration
        container = AppDataContainer(this)

        // Verify Firebase initialization
        if (FirebaseApp.getApps(this).isNotEmpty()) {
            Log.d("StayMateFirebase", "Firebase initialized successfully")
        } else {
            Log.e("StayMateFirebase", "Firebase initialization failed")
        }
    }
}
