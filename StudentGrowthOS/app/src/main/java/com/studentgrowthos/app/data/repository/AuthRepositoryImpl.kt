package com.studentgrowthos.app.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.studentgrowthos.app.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : AuthRepository {

    private val _currentUser = MutableStateFlow(firebaseAuth.currentUser)
    override val currentUser: StateFlow<FirebaseUser?> = _currentUser

    init {
        firebaseAuth.addAuthStateListener { _currentUser.value = it.currentUser }
    }

    override suspend fun signUpWithEmail(email: String, password: String, displayName: String): Result<FirebaseUser> =
        runCatching {
            require(email.isNotBlank() && android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                "Invalid email address"
            }
            require(password.length >= 8) { "Password must be at least 8 characters" }

            val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user ?: error("Sign up failed: no user returned")
            user.updateProfile(userProfileChangeRequest { this.displayName = displayName }).await()
            createUserProfileDocument(user.uid, displayName, email)
            user
        }

    override suspend fun signInWithEmail(email: String, password: String): Result<FirebaseUser> = runCatching {
        val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
        result.user ?: error("Sign in failed: no user returned")
    }

    override suspend fun signInWithGoogle(idToken: String): Result<FirebaseUser> = runCatching {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        val result = firebaseAuth.signInWithCredential(credential).await()
        val user = result.user ?: error("Google sign-in failed")
        createUserProfileDocument(user.uid, user.displayName ?: "Student", user.email ?: "")
        user
    }

    override suspend fun sendPasswordReset(email: String): Result<Unit> = runCatching {
        firebaseAuth.sendPasswordResetEmail(email).await()
    }

    override fun signOut() = firebaseAuth.signOut()

    private suspend fun createUserProfileDocument(uid: String, name: String, email: String) {
        val doc = firestore.collection("users").document(uid)
        val snapshot = doc.get().await()
        if (!snapshot.exists()) {
            doc.set(
                mapOf(
                    "displayName" to name,
                    "email" to email,
                    "xp" to 0,
                    "level" to 1,
                    "createdAt" to System.currentTimeMillis()
                )
            ).await()
        }
    }
}
