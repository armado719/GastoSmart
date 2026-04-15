package com.tuapp.gastosmart.data.repository

import com.google.firebase.auth.FirebaseUser
import com.tuapp.gastosmart.AuthManager

class AuthRepository(private val authManager: AuthManager = AuthManager()) {

    fun getCurrentUser(): FirebaseUser? = authManager.getCurrentUser()

    fun register(email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        authManager.register(email, password, onResult)
    }

    fun login(email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        authManager.login(email, password, onResult)
    }

    fun signOut() {
        authManager.signOut()
    }
}
