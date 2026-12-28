package com.example.a216645_rimaniza_lab1

import androidx.lifecycle.ViewModel
import com.example.a216645_rimaniza_lab1.data.repository.ForumRepository
import com.example.a216645_rimaniza_lab1.data.repository.ForumLikes
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ForumUiState(

    val userId: String = "",

    val posts: List<ForumPost> = emptyList(),

    val searchQuery: String = "",

    val selectedCategory: ForumCategory? = null,

    val isLoading: Boolean = true,

    val fromCache: Boolean = false,

    val hasPendingWrites: Boolean = false,

    val feedError: String? = null,

    val selectedPostId: String? = null,

    val selectedPost: ForumPost? = null,

    val comments: List<ForumComment> = emptyList(),

    val likes: ForumLikes = ForumLikes(),

    val isDetailLoading: Boolean = false,

    val isCommentsLoading: Boolean = false,

    val isLikesLoading: Boolean = false,

    val detailError: String? = null,

    val isSaving: Boolean = false,

    val actionError: String? = null,

    val message: String? = null

) {

    // Dynamic search and category filter
    val filteredPosts: List<ForumPost>

        get() = posts.filter { post ->

            val categoryMatches =
                selectedCategory == null ||
                        post.category == selectedCategory.label

            val query = searchQuery.trim()

            val searchMatches =
                query.isBlank() ||
                        post.title.contains(
                            query,
                            ignoreCase = true
                        ) ||
                        post.body.contains(
                            query,
                            ignoreCase = true
                        ) ||
                        post.category.contains(
                            query,
                            ignoreCase = true
                        )

            categoryMatches && searchMatches
        }
}

class ForumViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    private val userId = checkNotNull(
        auth.currentUser
            ?.takeUnless { it.isAnonymous }
            ?.uid
    ) {
        "Please log in before opening the forum."
    }

    private val repository = ForumRepository(userId)

    private val _state = MutableStateFlow(
        ForumUiState(userId = userId)
    )

    val state = _state.asStateFlow()

    private var feedListener: ListenerRegistration? = null

    private var postListener: ListenerRegistration? = null

    private var commentsListener: ListenerRegistration? = null

    private var likesListener: ListenerRegistration? = null

    private var cleared = false

    private fun isActive(): Boolean {

        return !cleared &&
                auth.currentUser?.uid == userId &&
                auth.currentUser?.isAnonymous == false
    }

    init {

        loadPosts()
    }

    // =====================================
    // LOAD COMMUNITY FEED
    // =====================================

    fun loadPosts() {

        if (!isActive()) return

        feedListener?.remove()

        _state.update {
            it.copy(
                isLoading = true,
                feedError = null
            )
        }

        try {

            feedListener = repository.observePosts { result ->

                if (!isActive()) return@observePosts

                result.onSuccess { snapshot ->

                    _state.update {
                        it.copy(
                            posts = snapshot.items,
                            fromCache = snapshot.fromCache,
                            hasPendingWrites =
                                snapshot.hasPendingWrites,
                            isLoading = false,
                            feedError = null
                        )
                    }

                }.onFailure { error ->

                    _state.update {
                        it.copy(
                            isLoading = false,
                            feedError = errorMessage(error)
                        )
                    }
                }
            }

        } catch (error: Exception) {

            _state.update {
                it.copy(
                    isLoading = false,
                    feedError = errorMessage(error)
                )
            }
        }
    }

    // =====================================
    // SEARCH AND FILTER
    // =====================================

    fun searchPosts(query: String) {

        _state.update {
            it.copy(searchQuery = query)
        }
    }

    fun selectCategory(
        category: ForumCategory?
    ) {

        _state.update {
            it.copy(selectedCategory = category)
        }
    }

    // =====================================
    // OPEN FORUM DISCUSSION
    // =====================================

    fun openDiscussion(postId: String) {

        if (!isActive()) return

        removeDetailListeners()

        _state.update {

            it.copy(
                selectedPostId = postId,

                selectedPost = it.posts.firstOrNull { post ->
                    post.id == postId
                },

                comments = emptyList(),

                likes = ForumLikes(),

                isDetailLoading = true,

                isCommentsLoading = true,

                isLikesLoading = true,

                detailError = null
            )
        }

        try {

            // Observe selected post
            postListener = repository.observePost(
                postId
            ) { result ->

                if (
                    !isActive() ||
                    _state.value.selectedPostId != postId
                ) return@observePost

                result.onSuccess { post ->

                    _state.update {
                        it.copy(
                            selectedPost = post,
                            isDetailLoading = false,

                            detailError = if (post == null)
                                "This post is no longer available."
                            else
                                null
                        )
                    }

                }.onFailure { error ->

                    _state.update {
                        it.copy(
                            isDetailLoading = false,
                            detailError = errorMessage(error)
                        )
                    }
                }
            }

            // Observe comments
            commentsListener = repository.observeComments(
                postId
            ) { result ->

                if (
                    !isActive() ||
                    _state.value.selectedPostId != postId
                ) return@observeComments

                result.onSuccess { snapshot ->

                    _state.update {
                        it.copy(
                            comments = snapshot.items,
                            isCommentsLoading = false
                        )
                    }

                }.onFailure { error ->

                    _state.update {
                        it.copy(
                            isCommentsLoading = false,
                            detailError = errorMessage(error)
                        )
                    }
                }
            }

            // Observe real-time likes
            likesListener = repository.observeLikes(
                postId
            ) { result ->

                if (
                    !isActive() ||
                    _state.value.selectedPostId != postId
                ) return@observeLikes

                result.onSuccess { likes ->

                    _state.update {
                        it.copy(
                            likes = likes,
                            isLikesLoading = false
                        )
                    }

                }.onFailure { error ->

                    _state.update {
                        it.copy(
                            isLikesLoading = false,
                            detailError = errorMessage(error)
                        )
                    }
                }
            }

        } catch (error: Exception) {

            removeDetailListeners()

            _state.update {
                it.copy(
                    isDetailLoading = false,
                    isCommentsLoading = false,
                    isLikesLoading = false,
                    detailError = errorMessage(error)
                )
            }
        }
    }

    // =====================================
    // CREATE POST
    // =====================================

    fun createPost(
        title: String,
        body: String,
        category: ForumCategory,
        anonymous: Boolean,
        onSuccess: () -> Unit = {}
    ) {

        performAction(
            operation = {

                repository.createPost(
                    title,
                    body,
                    category,
                    anonymous
                )
            },

            successMessage = {
                "Post published successfully."
            },

            onSuccess = onSuccess
        )
    }

    // =====================================
    // EDIT POST
    // =====================================

    fun updatePost(
        postId: String,
        title: String,
        body: String,
        category: ForumCategory,
        onSuccess: () -> Unit = {}
    ) {

        performAction(
            operation = {

                repository.updatePost(
                    postId,
                    title,
                    body,
                    category
                )
            },

            successMessage = {
                "Post updated successfully."
            },

            onSuccess = onSuccess
        )
    }

    // =====================================
    // DELETE POST
    // =====================================

    fun deletePost(
        postId: String,
        onSuccess: () -> Unit = {}
    ) {

        performAction(
            operation = {

                repository.deletePost(postId)
            },

            successMessage = {
                "Post deleted successfully."
            },

            onSuccess = onSuccess
        )
    }

    // =====================================
    // ADD COMMENT
    // =====================================

    fun addComment(
        postId: String,
        body: String,
        anonymous: Boolean,
        onSuccess: () -> Unit = {}
    ) {

        performAction(
            operation = {

                repository.addComment(
                    postId,
                    body,
                    anonymous
                )
            },

            successMessage = {
                "Reply added successfully."
            },

            onSuccess = onSuccess
        )
    }

    // =====================================
    // EDIT COMMENT
    // =====================================

    fun updateComment(
        postId: String,
        commentId: String,
        body: String,
        onSuccess: () -> Unit = {}
    ) {

        performAction(
            operation = {

                repository.updateComment(
                    postId,
                    commentId,
                    body
                )
            },

            successMessage = {
                "Reply updated successfully."
            },

            onSuccess = onSuccess
        )
    }

    // =====================================
    // DELETE COMMENT
    // =====================================

    fun deleteComment(
        postId: String,
        commentId: String
    ) {

        performAction(
            operation = {

                repository.deleteComment(
                    postId,
                    commentId
                )
            },

            successMessage = {
                "Reply deleted successfully."
            }
        )
    }

    // =====================================
    // LIKE / UNLIKE POST
    // =====================================

    fun toggleLike(postId: String) {

        performAction(
            operation = {

                repository.toggleLike(postId)
            },

            successMessage = { liked ->

                if (liked == true)
                    "Post liked."
                else
                    "Like removed."
            }
        )
    }

    // =====================================
    // REPORT POST
    // =====================================

    fun reportPost(
        postId: String,
        reason: ForumReportReason,
        onSuccess: () -> Unit = {}
    ) {

        performAction(
            operation = {

                repository.reportPost(
                    postId,
                    reason
                )
            },

            successMessage = { submitted ->

                if (submitted == true)
                    "Report submitted for review."
                else
                    "You have already reported this post."
            },

            onSuccess = onSuccess
        )
    }

    // =====================================
    // REUSABLE FIRESTORE ACTION HANDLER
    // =====================================

    private fun <T> performAction(

        operation: () -> Task<T>,

        successMessage: (T?) -> String,

        onSuccess: () -> Unit = {}

    ) {

        if (!isActive() || _state.value.isSaving) return

        _state.update {
            it.copy(
                isSaving = true,
                actionError = null,
                message = null
            )
        }

        try {

            operation().addOnCompleteListener { task ->

                if (!isActive()) {
                    return@addOnCompleteListener
                }

                if (task.isSuccessful) {

                    _state.update {
                        it.copy(
                            isSaving = false,
                            message = successMessage(task.result)
                        )
                    }

                    onSuccess()

                } else {

                    _state.update {
                        it.copy(
                            isSaving = false,
                            actionError =
                                errorMessage(task.exception)
                        )
                    }
                }
            }

        } catch (error: Exception) {

            _state.update {
                it.copy(
                    isSaving = false,
                    actionError = errorMessage(error)
                )
            }
        }
    }

    // =====================================
    // ERROR HANDLING
    // =====================================

    private fun errorMessage(
        error: Throwable?
    ): String {

        return when {

            error is FirebaseFirestoreException -> {

                when (error.code) {

                    FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                        "Access denied. Check your account and Firestore rules."

                    FirebaseFirestoreException.Code.UNAVAILABLE ->
                        "Unable to connect. Check your internet connection."

                    FirebaseFirestoreException.Code.NOT_FOUND ->
                        "This content is no longer available."

                    else ->
                        "Unable to complete the request. Please try again."
                }
            }

            error is IllegalArgumentException ->
                "Please check your input."

            else ->
                "Something went wrong. Please try again."
        }
    }

    // Clear status messages
    fun clearMessages() {

        _state.update {
            it.copy(
                message = null,
                actionError = null
            )
        }
    }

    // Close discussion page
    fun closeDiscussion() {

        removeDetailListeners()

        _state.update {
            it.copy(
                selectedPostId = null,
                selectedPost = null,
                comments = emptyList(),
                likes = ForumLikes(),
                isDetailLoading = false,
                isCommentsLoading = false,
                isLikesLoading = false,
                detailError = null
            )
        }
    }

    private fun removeDetailListeners() {

        postListener?.remove()

        commentsListener?.remove()

        likesListener?.remove()

        postListener = null

        commentsListener = null

        likesListener = null
    }

    // Remove all listeners when ViewModel ends
    override fun onCleared() {

        cleared = true

        feedListener?.remove()

        removeDetailListeners()

        super.onCleared()
    }
}