package com.dhruv.savediscipline.data.repository

class AuthRepository {

    suspend fun signInUser(email: String, password: String) {
        // Dummy logic for now
        if (email.isBlank() || password.isBlank()) {
            throw Exception("Email or Password cannot be empty")
        }
        // In a real app, this would be a network or database call
    }
}
