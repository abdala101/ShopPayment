package com.abdala.shoppayments.data

import com.google.firebase.auth.FirebaseAuth

object FirebaseAuthRepository {

    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    fun currentUserId(): String? = auth.currentUser?.uid

    fun isLoggedIn(): Boolean = auth.currentUser != null

    fun signIn(
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e -> onError(e.message ?: "Login failed") }
    }

    fun signOut() {
        auth.signOut()
    }
}