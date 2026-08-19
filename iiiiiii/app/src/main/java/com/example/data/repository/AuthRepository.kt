package com.example.data.repository

import com.example.data.model.User
import com.example.data.model.UserRole
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

sealed class AuthResult {
    data class Success(val user: User) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

class AuthRepository {

    private val auth: FirebaseAuth? = try {
        FirebaseAuth.getInstance()
    } catch (e: Exception) {
        null
    }

    private val firestore: FirebaseFirestore? = try {
        FirebaseFirestore.getInstance()
    } catch (e: Exception) {
        null
    }

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    init {
        // Check if there is an active Firebase session or demo session
        try {
            val firebaseUser = auth?.currentUser
            if (firebaseUser != null) {
                _currentUser.value = User(
                    uid = firebaseUser.uid,
                    name = firebaseUser.displayName ?: "User",
                    email = firebaseUser.email ?: "",
                    role = UserRole.USER
                )
            }
        } catch (e: Exception) {
            // Ignore during startup
        }
    }

    suspend fun login(email: String, password: String): AuthResult = withContext(Dispatchers.IO) {
        if (email.isBlank() || password.isBlank()) {
            return@withContext AuthResult.Error("Please enter email and password.")
        }

        if (auth != null) {
            try {
                val result = auth.signInWithEmailAndPassword(email, password).await()
                val uid = result.user?.uid ?: ""
                var role = UserRole.USER
                var name = result.user?.displayName ?: email.substringBefore("@")
                var phone = ""

                // Fetch user document from Firestore
                firestore?.let { db ->
                    try {
                        val doc = db.collection("users").document(uid).get().await()
                        if (doc.exists()) {
                            name = doc.getString("name") ?: name
                            phone = doc.getString("phone") ?: ""
                            val roleStr = doc.getString("role") ?: "USER"
                            role = if (roleStr.equals("ADMIN", ignoreCase = true)) UserRole.ADMIN else UserRole.USER
                        }
                    } catch (e: Exception) {
                        // Log error or handle missing profile
                    }
                }

                val loggedInUser = User(uid = uid, name = name, email = email, phone = phone, role = role)
                _currentUser.value = loggedInUser
                return@withContext AuthResult.Success(loggedInUser)
            } catch (e: Exception) {
                return@withContext AuthResult.Error(e.localizedMessage ?: "Authentication failed.")
            }
        } else {
            return@withContext AuthResult.Error("Firebase is not initialized. Please check your configuration.")
        }
    }

    suspend fun register(name: String, email: String, password: String, phone: String): AuthResult = withContext(Dispatchers.IO) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            return@withContext AuthResult.Error("All required fields must be filled.")
        }
        if (password.length < 6) {
            return@withContext AuthResult.Error("Password must be at least 6 characters.")
        }

        if (auth != null) {
            try {
                val result = auth.createUserWithEmailAndPassword(email, password).await()
                val uid = result.user?.uid ?: throw Exception("User creation failed")
                val role = if (email.contains("admin", ignoreCase = true)) UserRole.ADMIN else UserRole.USER

                val newUser = User(
                    uid = uid,
                    name = name,
                    email = email,
                    phone = phone,
                    role = role,
                    createdAt = System.currentTimeMillis()
                )

                // Save to Firestore users collection
                firestore?.let { db ->
                    val userMap = hashMapOf(
                        "uid" to uid,
                        "name" to name,
                        "email" to email,
                        "phone" to phone,
                        "role" to role.name,
                        "createdAt" to newUser.createdAt
                    )
                    db.collection("users").document(uid).set(userMap).await()
                }

                _currentUser.value = newUser
                return@withContext AuthResult.Success(newUser)
            } catch (e: Exception) {
                return@withContext AuthResult.Error(e.localizedMessage ?: "Registration failed.")
            }
        } else {
            return@withContext AuthResult.Error("Firebase is not initialized.")
        }
    }

    suspend fun resetPassword(email: String): String? = withContext(Dispatchers.IO) {
        if (email.isBlank()) return@withContext "Please enter your email address."
        try {
            auth?.sendPasswordResetEmail(email)?.await()
            return@withContext null // Success
        } catch (e: Exception) {
            return@withContext e.localizedMessage ?: "Failed to send reset email."
        }
    }

    fun logout() {
        try {
            auth?.signOut()
        } catch (e: Exception) {}
        _currentUser.value = null
    }

    fun setDemoUser(user: User) {
        _currentUser.value = user
    }
}
