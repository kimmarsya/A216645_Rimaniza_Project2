package com.example.a216645_rimaniza_lab1

import android.util.Patterns
import androidx.lifecycle.ViewModel
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.SetOptions

data class AuthAccount(
    val uid: String,
    val name: String,
    val email: String
)

data class AuthUiState(
    val account: AuthAccount? = null,
    val isInitializing: Boolean = true,
    val isLoading: Boolean = false,
    val error: String? = null,
    val message: String? = null
)

class AuthViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    private val _profileSyncMessage =
        MutableStateFlow<String?>(null)

    val profileSyncMessage =
        _profileSyncMessage.asStateFlow()

    private val _state = MutableStateFlow(AuthUiState())
    val state = _state.asStateFlow()

    // Convert Firebase user into app account
    private fun getAccount(user: FirebaseUser?): AuthAccount? {

        if (user == null || user.isAnonymous) {
            return null
        }

        return AuthAccount(
            uid = user.uid,
            name = user.displayName.orEmpty(),
            email = user.email.orEmpty()
        )
    }

    // Observe authentication session
    private val authListener =
        FirebaseAuth.AuthStateListener { firebaseAuth ->

            _state.update {
                it.copy(
                    account = getAccount(firebaseAuth.currentUser),
                    isInitializing = false
                )
            }
        }

    init {
        auth.addAuthStateListener(authListener)
    }

    // REGISTER
    fun signUp(
        name: String,
        email: String,
        password: String,
        confirmPassword: String
    ) {

        if (_state.value.isLoading) return

        clearMessages()

        val cleanName = name.trim()
        val cleanEmail = email.trim()

        if (cleanName.isBlank()) {
            showError("Please enter your name.")
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            showError("Please enter a valid email address.")
            return
        }

        if (password.length < 8) {
            showError("Password must contain at least 8 characters.")
            return
        }

        if (password != confirmPassword) {
            showError("Passwords do not match.")
            return
        }

        _state.update {
            it.copy(isLoading = true)
        }

        auth.createUserWithEmailAndPassword(
            cleanEmail,
            password
        ).addOnCompleteListener { task ->

            if (task.isSuccessful) {

                val user = task.result?.user

                if (user == null) {
                    showError("Unable to load your account.")
                    return@addOnCompleteListener
                }

                val profileUpdates =
                    UserProfileChangeRequest.Builder()
                        .setDisplayName(cleanName)
                        .build()

                user.updateProfile(profileUpdates)
                    .addOnCompleteListener { profileTask ->

                        _state.update {
                            it.copy(
                                account = getAccount(auth.currentUser),
                                isLoading = false,
                                error = null,
                                message = if (profileTask.isSuccessful) {
                                    "Account created successfully!"
                                } else {
                                    "Account created. You can update your name later."
                                }
                            )
                        }
                    }

            } else {

                showError(
                    if (task.exception is FirebaseNetworkException) {
                        "Network error. Check your internet connection."
                    } else {
                        "Unable to create account. Check your details or try signing in."
                    }
                )
            }
        }
    }

    // LOGIN
    fun login(
        email: String,
        password: String
    ) {

        if (_state.value.isLoading) return

        clearMessages()

        val cleanEmail = email.trim()

        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            showError("Please enter a valid email address.")
            return
        }

        if (password.isEmpty()) {
            showError("Please enter your password.")
            return
        }

        _state.update {
            it.copy(isLoading = true)
        }

        auth.signInWithEmailAndPassword(
            cleanEmail,
            password
        ).addOnCompleteListener { task ->

            if (task.isSuccessful) {

                _state.update {
                    it.copy(
                        account = getAccount(auth.currentUser),
                        isLoading = false,
                        error = null,
                        message = "Login successful!"
                    )
                }

            } else {

                showError(
                    if (task.exception is FirebaseNetworkException) {
                        "Network error. Check your internet connection."
                    } else {
                        "Login failed. Please check your email and password."
                    }
                )
            }
        }
    }

    // FORGOT PASSWORD
    fun resetPassword(email: String) {

        if (_state.value.isLoading) return

        clearMessages()

        val cleanEmail = email.trim()

        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            showError("Please enter a valid email address.")
            return
        }

        _state.update {
            it.copy(isLoading = true)
        }

        auth.sendPasswordResetEmail(cleanEmail)
            .addOnCompleteListener { task ->

                if (
                    task.isSuccessful ||
                    task.exception is FirebaseAuthInvalidUserException
                ) {

                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = null,
                            message = "If an account exists, a password reset link will be sent to your email."
                        )
                    }

                } else {

                    showError(
                        "Unable to send reset email. Please try again."
                    )
                }
            }
    }

    // LOGOUT
    fun logout() {

        if (_state.value.isLoading) return

        auth.signOut()

        _state.update {
            AuthUiState(
                isInitializing = false
            )
        }
    }

    // Display error
    private fun showError(message: String) {

        _state.update {
            it.copy(
                isLoading = false,
                error = message,
                message = null
            )
        }
    }

    // Clear previous messages
    fun clearMessages() {

        _state.update {
            it.copy(
                error = null,
                message = null
            )
        }
    }

    // Sync user profile to Firebase Firestore
    fun syncUserProfile(account: AuthAccount) {

        val currentUser = auth.currentUser

        if (
            currentUser == null ||
            currentUser.isAnonymous ||
            currentUser.uid != account.uid
        ) return

        _profileSyncMessage.value = "Syncing profile..."

        val profileData = hashMapOf(
            "uid" to currentUser.uid,

            "name" to currentUser.displayName
                .orEmpty()
                .trim()
                .ifBlank { "LunaCycle User" }
                .take(80),

            "email" to currentUser.email.orEmpty(),

            "updatedAt" to FieldValue.serverTimestamp()
        )

        firestore.collection("users")
            .document(account.uid)
            .set(profileData, SetOptions.merge())

            .addOnSuccessListener {

                if (auth.currentUser?.uid == account.uid) {

                    _profileSyncMessage.value =
                        "Profile synced successfully."
                }
            }

            .addOnFailureListener {

                if (auth.currentUser?.uid == account.uid) {

                    _profileSyncMessage.value =
                        "Unable to sync profile. Please try again."
                }
            }
    }

    // Remove listener
    override fun onCleared() {

        auth.removeAuthStateListener(authListener)

        super.onCleared()
    }
}