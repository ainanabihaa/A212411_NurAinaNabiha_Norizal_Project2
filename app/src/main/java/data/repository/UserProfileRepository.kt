package com.example.a212411_nurainanabiha_norizal_Project2.data.repository

import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import com.example.a212411_nurainanabiha_norizal_Project2.data.UserProfile

class UserProfileRepository {

    private val firestore = FirebaseFirestore.getInstance()

    private val users = firestore.collection("users")

    // Create a new user profile in Firestore.
    fun createProfile(profile: UserProfile): Task<Void> {

        return users.document(profile.uid).set(profile)
    }

    // Retrieve profile directly from the server.
    fun getProfile(uid: String): Task<DocumentSnapshot> {

        return users.document(uid).get(Source.SERVER)
    }

    // Retrieve previously cached profile without internet.
    fun getCachedProfile(uid: String): Task<DocumentSnapshot> {

        return users.document(uid).get(Source.CACHE)
    }
}