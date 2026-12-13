package com.example.a212411_nurainanabiha_norizal_Project2.data.repository

import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.example.a212411_nurainanabiha_norizal_Project2.data.UserProfile

class UserProfileRepository {

    private val firestore = FirebaseFirestore.getInstance()

    private val users = firestore.collection("users")

    // Save a newly registered user's profile.
    fun createProfile(profile: UserProfile): Task<Void> {
        return users.document(profile.uid).set(profile)
    }

    // Retrieve the authenticated user's profile.
    fun getProfile(uid: String): Task<DocumentSnapshot> {
        return users.document(uid).get()
    }
}