package com.example.a216645_rimaniza_lab1

import android.net.Uri
import androidx.lifecycle.ViewModel
import com.google.android.gms.tasks.Task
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

// Saved article model

data class SavedArticle(

    val id: String = "",

    val title: String = "",

    val url: String = "",

    val savedAt: Timestamp? = null
)

// UI state

data class SavedArticlesState(

    val articles: List<SavedArticle> = emptyList(),

    val isLoading: Boolean = true,

    val fromCache: Boolean = false,

    val hasPendingWrites: Boolean = false,

    val busyIds: Set<String> = emptySet(),

    val error: String? = null,

    val message: String? = null

) {

    fun isSaved(url: String): Boolean {

        val id = savedArticleId(url)

        return articles.any {
            it.id == id
        }
    }

    fun isBusy(url: String): Boolean {

        val id = savedArticleId(url)

        return id != null && id in busyIds
    }
}

// Normalize MedlinePlus source URLs

fun normalizeMedlinePlusUrl(
    rawUrl: String
): String? {

    return runCatching {

        val uri = Uri.parse(rawUrl.trim())

        require(
            uri.scheme == "http" ||
                    uri.scheme == "https"
        )

        require(
            uri.host.equals(
                "medlineplus.gov",
                ignoreCase = true
            ) ||
                    uri.host.equals(
                        "www.medlineplus.gov",
                        ignoreCase = true
                    )
        )

        require(
            !uri.encodedPath.isNullOrBlank() &&
                    uri.encodedPath != "/"
        )

        val normalized = uri.buildUpon()

            .scheme("https")

            .authority("www.medlineplus.gov")

            .fragment(null)

            .build()
            .toString()

        require(normalized.length <= 1000)

        require(normalized.none { it.isWhitespace() })

        normalized

    }.getOrNull()
}

// Unique article ID based on URL

fun savedArticleId(url: String): String? {

    val normalized =
        normalizeMedlinePlusUrl(url) ?: return null

    return MessageDigest.getInstance("SHA-256")

        .digest(
            normalized.toByteArray(Charsets.UTF_8)
        )

        .joinToString("") {
            "%02x".format(it)
        }
}

class SavedArticlesViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    private val userId = checkNotNull(

        auth.currentUser
            ?.takeUnless { it.isAnonymous }
            ?.uid

    ) {
        "Please log in first."
    }

    private val collection =
        FirebaseFirestore.getInstance()

            .collection("users")

            .document(userId)

            .collection("saved_articles")

    private val _state =
        MutableStateFlow(SavedArticlesState())

    val state = _state.asStateFlow()

    private var listener: ListenerRegistration? = null

    private var cleared = false

    private fun isActive(): Boolean {

        return !cleared &&
                auth.currentUser?.uid == userId &&
                auth.currentUser?.isAnonymous == false
    }

    init {

        loadArticles()
    }

    // =====================================
    // READ SAVED ARTICLES
    // =====================================

    fun loadArticles() {

        if (!isActive()) return

        listener?.remove()

        _state.update {

            it.copy(
                isLoading = true,
                error = null
            )
        }

        listener = collection

            .orderBy(
                "savedAt",
                Query.Direction.DESCENDING
            )

            .addSnapshotListener(

                MetadataChanges.INCLUDE

            ) { snapshot, error ->

                if (!isActive()) {
                    return@addSnapshotListener
                }

                if (error != null) {

                    _state.update {

                        it.copy(
                            isLoading = false,
                            error = "Unable to load saved articles."
                        )
                    }

                } else if (snapshot != null) {

                    val articles =
                        snapshot.documents.mapNotNull { doc ->

                            val url = normalizeMedlinePlusUrl(
                                doc.getString("url").orEmpty()
                            ) ?: return@mapNotNull null

                            SavedArticle(

                                id = doc.id,

                                title =
                                    doc.getString("title").orEmpty(),

                                url = url,

                                savedAt =
                                    doc.getTimestamp("savedAt")
                            )
                        }

                    _state.update {

                        it.copy(

                            articles = articles,

                            isLoading = false,

                            fromCache =
                                snapshot.metadata.isFromCache,

                            hasPendingWrites =
                                snapshot.metadata.hasPendingWrites(),

                            error = null
                        )
                    }
                }
            }
    }

    // =====================================
    // SAVE OR REMOVE ARTICLE
    // =====================================

    fun toggleArticle(
        title: String,
        url: String
    ) {

        if (!isActive() || _state.value.isLoading) {
            return
        }

        val normalized =
            normalizeMedlinePlusUrl(url)

        val id = savedArticleId(url)

        if (
            normalized == null ||
            id == null ||
            title.isBlank()
        ) {

            _state.update {

                it.copy(
                    error = "Invalid article information."
                )
            }

            return
        }

        if (id in _state.value.busyIds) return

        if (_state.value.articles.any { it.id == id }) {

            removeArticle(id)

        } else {

            performWrite(

                id = id,

                successMessage =
                    "Article saved successfully.",

                operation = {

                    collection.document(id).set(

                        mapOf(

                            "title" to title.trim().take(200),

                            "url" to normalized,

                            "savedAt" to
                                    FieldValue.serverTimestamp()
                        )
                    )
                }
            )
        }
    }

    // =====================================
    // REMOVE SAVED ARTICLE
    // =====================================

    fun removeArticle(id: String) {

        if (!id.matches(Regex("[0-9a-f]{64}"))) {
            return
        }

        performWrite(

            id = id,

            successMessage =
                "Article removed.",

            operation = {

                collection.document(id).delete()
            }
        )
    }

    // =====================================
    // HANDLE FIRESTORE WRITES
    // =====================================

    private fun performWrite(

        id: String,

        successMessage: String,

        operation: () -> Task<Void>

    ) {

        if (!isActive() || id in _state.value.busyIds) {
            return
        }

        _state.update {

            it.copy(

                busyIds = it.busyIds + id,

                message = null,

                error = null
            )
        }

        try {

            operation().addOnCompleteListener { task ->

                if (!isActive()) {
                    return@addOnCompleteListener
                }

                _state.update {

                    it.copy(

                        busyIds = it.busyIds - id,

                        message = if (task.isSuccessful)
                            successMessage
                        else
                            null,

                        error = if (task.isSuccessful)
                            null
                        else
                            "Unable to save changes. Please try again."
                    )
                }
            }

        } catch (error: Exception) {

            _state.update {

                it.copy(

                    busyIds = it.busyIds - id,

                    error =
                        "Unable to update saved articles."
                )
            }
        }
    }

    fun clearMessages() {

        _state.update {

            it.copy(
                message = null,
                error = null
            )
        }
    }

    override fun onCleared() {

        cleared = true

        listener?.remove()

        super.onCleared()
    }
}