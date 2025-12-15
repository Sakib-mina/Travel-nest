package com.sajjathossansumon.travelnest.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.sajjathossansumon.travelnest.data.core.Nodes
import com.sajjathossansumon.travelnest.data.core.Resource
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import kotlin.coroutines.resume

class AuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    suspend fun registerUser(
        email: String,
        password: String,
        name: String
    ): Resource<FirebaseUser> =
        suspendCancellableCoroutine { continuation ->

            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->

                    if (!task.isSuccessful) {
                        continuation.resume(
                            Resource.Error(
                                task.exception?.localizedMessage ?: "Registration failed"
                            )
                        )
                        return@addOnCompleteListener
                    }

                    val user = task.result?.user
                    if (user == null) {
                        continuation.resume(Resource.Error("User is null"))
                        return@addOnCompleteListener
                    }

                    // Now build user data
                    val userData = hashMapOf(
                        "uid" to user.uid,
                        "name" to name,
                        "email" to email,
                        "createdAt" to System.currentTimeMillis()
                    )

                    // Save to Firestore
                    firestore.collection(Nodes.USER)
                        .document(user.uid)
                        .set(userData)
                        .addOnSuccessListener {
                            continuation.resume(Resource.Success(user))
                        }
                        .addOnFailureListener { e ->
                            continuation.resume(
                                Resource.Error("Firestore save failed: ${e.localizedMessage}")
                            )
                        }
                }
        }


    suspend fun loginUser(email: String, password: String): Resource<FirebaseUser> =
        suspendCancellableCoroutine { continuation ->
            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->

                    if (!task.isSuccessful) {
                        continuation.resume(
                            Resource.Error(task.exception?.localizedMessage ?: "Login failed")
                        )
                        return@addOnCompleteListener
                    }

                    val user = task.result?.user
                    if (user != null) {
                        continuation.resume(Resource.Success(user))
                    } else {
                        continuation.resume(Resource.Error("User is null"))
                    }
                }
        }

    fun getCurrentUser(): FirebaseUser? = auth.currentUser

    suspend fun logoutUser(): Resource<String> = suspendCancellableCoroutine { continuation ->
        try {
            auth.signOut()
            continuation.resume(Resource.Success("Logged out successfully"))
        } catch (e: Exception) {
            continuation.resume(Resource.Error(e.localizedMessage ?: "Logout failed"))
        }
    }
}