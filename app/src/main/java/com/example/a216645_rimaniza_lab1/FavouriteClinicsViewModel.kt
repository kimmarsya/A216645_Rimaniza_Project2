package com.example.a216645_rimaniza_lab1

import androidx.lifecycle.ViewModel
import com.example.a216645_rimaniza_lab1.data.remote.CareFacility
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.security.MessageDigest

data class FavouriteClinic(
    val id: String,
    val name: String,
    val category: String,
    val latitude: Double,
    val longitude: Double,
    val savedAt: Timestamp? = null
)

fun favouriteClinicId(facility: CareFacility): String {
    return MessageDigest.getInstance("SHA-256")
        .digest(facility.id.toByteArray(Charsets.UTF_8))
        .joinToString("") {
            (it.toInt() and 0xff).toString(16).padStart(2, '0')
        }
}

data class FavouriteClinicsState(
    val clinics: List<FavouriteClinic> = emptyList(),
    val isLoading: Boolean = true,
    val hasLoaded: Boolean = false,
    val fromCache: Boolean = false,
    val hasPendingWrites: Boolean = false,
    val busyIds: Set<String> = emptySet(),
    val error: String? = null,
    val message: String? = null
) {
    fun isSaved(facility: CareFacility): Boolean =
        clinics.any { it.id == favouriteClinicId(facility) }

    fun isBusy(facility: CareFacility): Boolean =
        favouriteClinicId(facility) in busyIds
}

class FavouriteClinicsViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    // Bind this ViewModel to its signed-in account.
    private val ownerUid = auth.currentUser
        ?.takeUnless { it.isAnonymous }
        ?.uid

    private val _state = MutableStateFlow(FavouriteClinicsState())
    val state = _state.asStateFlow()

    private var registration: ListenerRegistration? = null
    private var generation = 0L
    private var sessionGeneration = 0L
    private var cleared = false

    private fun ownsSession(): Boolean {
        val user = auth.currentUser
        return !cleared && ownerUid != null &&
                user != null && !user.isAnonymous &&
                user.uid == ownerUid
    }

    private val authListener = FirebaseAuth.AuthStateListener {
        if (cleared) {
            return@AuthStateListener
        }
        if (!ownsSession()) {
            sessionGeneration++
            generation++
            registration?.remove()
            registration = null
            _state.value = FavouriteClinicsState(
                isLoading = false,
                error = "Sign in to access your favourite clinics."
            )
        } else if (registration == null) {
            loadClinics()
        }
    }

    init {
        auth.addAuthStateListener(authListener)
    }

    // All bookmarks belong to this user's private subcollection.
    private fun collection() = firestore.collection("users")
        .document(requireNotNull(ownerUid))
        .collection("favourite_clinics")

    fun loadClinics() {
        if (!ownsSession()) {
            _state.value = FavouriteClinicsState(
                isLoading = false,
                error = "Sign in to access your favourite clinics."
            )
            return
        }

        registration?.remove()
        val currentGeneration = ++generation

        _state.update {
            it.copy(isLoading = true, hasLoaded = false, error = null)
        }

        registration = collection()
            .orderBy("savedAt", Query.Direction.DESCENDING)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->

                if (!ownsSession() || currentGeneration != generation) {
                    return@addSnapshotListener
                }

                if (error != null || snapshot == null) {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            hasLoaded = false,
                            error = "Unable to load favourites. Check your connection and Firebase rules."
                        )
                    }
                    return@addSnapshotListener
                }

                val clinics = snapshot.documents.mapNotNull { doc ->
                    runCatching {
                        val name = doc.getString("name") ?: return@mapNotNull null
                        val category = doc.getString("category") ?: return@mapNotNull null
                        val latitude = doc.getDouble("latitude") ?: return@mapNotNull null
                        val longitude = doc.getDouble("longitude") ?: return@mapNotNull null

                        if (!latitude.isFinite() || latitude !in -90.0..90.0 ||
                            !longitude.isFinite() || longitude !in -180.0..180.0
                        ) return@mapNotNull null

                        FavouriteClinic(
                            id = doc.id,
                            name = name,
                            category = category,
                            latitude = latitude,
                            longitude = longitude,
                            savedAt = doc.getTimestamp("savedAt")
                        )
                    }.getOrNull()
                }

                _state.update {
                    it.copy(
                        clinics = clinics,
                        isLoading = false,
                        hasLoaded = true,
                        fromCache = snapshot.metadata.isFromCache,
                        hasPendingWrites = snapshot.metadata.hasPendingWrites()
                    )
                }
            }
    }

    fun toggleClinic(facility: CareFacility) {
        if (!ownsSession() || !_state.value.hasLoaded) return

        val id = favouriteClinicId(facility)
        if (id in _state.value.busyIds) return

        if (_state.value.clinics.any { it.id == id }) {
            removeClinic(id)
            return
        }

        val name = facility.name.trim().take(250)
        val category = facility.category.trim().take(50)

        if (name.isBlank() || category.isBlank() ||
            !facility.latitude.isFinite() ||
            facility.latitude !in -90.0..90.0 ||
            !facility.longitude.isFinite() ||
            facility.longitude !in -180.0..180.0
        ) {
            _state.update { it.copy(error = "Invalid facility details.") }
            return
        }

        // Store the facility coordinates, not the user's GPS location.
        val data = mapOf(
            "name" to name,
            "category" to category,
            "latitude" to facility.latitude,
            "longitude" to facility.longitude,
            "savedAt" to FieldValue.serverTimestamp()
        )

        markBusy(id)
        val writeSession = sessionGeneration
        collection().document(id).set(data)
            .addOnSuccessListener {
                if (ownsSession() && writeSession == sessionGeneration) {
                    finishWrite(id, "Clinic saved to favourites.")
                }
            }
            .addOnFailureListener {
                if (ownsSession() && writeSession == sessionGeneration) {
                    finishWrite(id, error = "Unable to save clinic. Please try again.")
                }
            }
    }

    fun removeClinic(id: String) {
        if (!ownsSession() || !_state.value.hasLoaded ||
            id in _state.value.busyIds ||
            _state.value.clinics.none { it.id == id }
        ) return

        markBusy(id)
        val writeSession = sessionGeneration

        collection().document(id).delete()
            .addOnSuccessListener {
                if (ownsSession() && writeSession == sessionGeneration) {
                    finishWrite(id, "Removed from favourites.")
                }
            }
            .addOnFailureListener {
                if (ownsSession() && writeSession == sessionGeneration) {
                    finishWrite(id, error = "Unable to remove clinic. Please try again.")
                }
            }
    }

    private fun markBusy(id: String) {
        _state.update {
            it.copy(
                busyIds = it.busyIds + id,
                message = null,
                error = null
            )
        }
    }

    private fun finishWrite(
        id: String,
        message: String? = null,
        error: String? = null
    ) {
        _state.update {
            it.copy(
                busyIds = it.busyIds - id,
                message = message,
                error = error
            )
        }
    }

    fun clearMessages() {
        _state.update { it.copy(message = null, error = null) }
    }

    override fun onCleared() {
        cleared = true
        generation++
        registration?.remove()
        registration = null
        auth.removeAuthStateListener(authListener)
        _state.value = FavouriteClinicsState(isLoading = false)
        super.onCleared()
    }
}
