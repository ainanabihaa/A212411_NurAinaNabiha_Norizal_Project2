package com.example.a212411_nurainanabiha_norizal_Project2.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.AuthResult
import com.google.android.gms.tasks.Task

class AuthRepository {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    // Retrieve the currently authenticated user.
    val currentUser: FirebaseUser?
        get() = auth.currentUser

    // Register a new account.
    fun register(
        email: String,
        password: String
    ): Task<AuthResult> {
        return auth.createUserWithEmailAndPassword(
            email.trim(),
            password
        )
    }

    // Authenticate an existing account.
    fun login(
        email: String,
        password: String
    ): Task<AuthResult> {
        return auth.signInWithEmailAndPassword(
            email.trim(),
            password
        )
    }

    // Sign out the current user.
    fun logout() {
        auth.signOut()
    }
}