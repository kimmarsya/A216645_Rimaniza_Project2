package com.example.a216645_rimaniza_lab1.data.repository

import com.example.a216645_rimaniza_lab1.ForumPost
import com.example.a216645_rimaniza_lab1.ForumComment
import com.example.a216645_rimaniza_lab1.ForumCategory
import com.example.a216645_rimaniza_lab1.ForumReportReason
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query

data class ForumSnapshot<T>(
    val items: List<T>,
    val fromCache: Boolean,
    val hasPendingWrites: Boolean
)

data class ForumLikes(
    val count: Int = 0,
    val likedByMe: Boolean = false
)

class ForumRepository(
    private val userId: String
) {

    private val auth = FirebaseAuth.getInstance()

    private val database = FirebaseFirestore.getInstance()

    private val posts =
        database.collection("forum_posts")

    // =====================================
    // AUTHENTICATED USER
    // =====================================

    private fun requireUser(): FirebaseUser {

        val user = auth.currentUser

        check(
            user != null &&
                    !user.isAnonymous &&
                    user.uid == userId
        ) {
            "Please log in first."
        }

        return user
    }

    private fun isActiveUser(): Boolean {

        val user = auth.currentUser

        return user != null &&
                !user.isAnonymous &&
                user.uid == userId
    }

    private fun authorName(
        user: FirebaseUser,
        anonymous: Boolean
    ): String {

        return if (anonymous) {

            "Anonymous member"

        } else {

            user.displayName
                .orEmpty()
                .trim()
                .ifBlank { "LunaCycle Member" }
                .take(80)
        }
    }

    // =====================================
    // FIRESTORE DOCUMENT MAPPING
    // =====================================

    private fun mapPost(
        doc: DocumentSnapshot
    ): ForumPost {

        return ForumPost(

            id = doc.id,

            authorId =
                doc.getString("authorId").orEmpty(),

            authorName =
                doc.getString("authorName").orEmpty(),

            isAnonymous =
                doc.getBoolean("isAnonymous") ?: false,

            title =
                doc.getString("title").orEmpty(),

            body =
                doc.getString("body").orEmpty(),

            category =
                doc.getString("category").orEmpty(),

            createdAt =
                doc.getTimestamp("createdAt"),

            updatedAt =
                doc.getTimestamp("updatedAt")
        )
    }

    private fun mapComment(
        doc: DocumentSnapshot
    ): ForumComment {

        return ForumComment(

            id = doc.id,

            authorId =
                doc.getString("authorId").orEmpty(),

            authorName =
                doc.getString("authorName").orEmpty(),

            isAnonymous =
                doc.getBoolean("isAnonymous") ?: false,

            body =
                doc.getString("body").orEmpty(),

            createdAt =
                doc.getTimestamp("createdAt"),

            updatedAt =
                doc.getTimestamp("updatedAt")
        )
    }

    // =====================================
    // READ ALL POSTS IN REAL TIME
    // =====================================

    fun observePosts(
        onResult: (Result<ForumSnapshot<ForumPost>>) -> Unit
    ): ListenerRegistration {

        requireUser()

        return posts
            .orderBy(
                "createdAt",
                Query.Direction.DESCENDING
            )
            .limit(50)
            .addSnapshotListener(
                MetadataChanges.INCLUDE
            ) { snapshot, error ->

                if (!isActiveUser()) {
                    return@addSnapshotListener
                }

                if (error != null) {

                    onResult(Result.failure(error))

                } else if (snapshot != null) {

                    onResult(
                        runCatching {

                            ForumSnapshot(
                                items = snapshot.documents
                                    .map { mapPost(it) },

                                fromCache =
                                    snapshot.metadata.isFromCache,

                                hasPendingWrites =
                                    snapshot.metadata.hasPendingWrites()
                            )
                        }
                    )
                }
            }
    }

    // =====================================
    // READ SINGLE POST
    // =====================================

    fun observePost(
        postId: String,
        onResult: (Result<ForumPost?>) -> Unit
    ): ListenerRegistration {

        requireUser()

        return posts.document(postId)
            .addSnapshotListener { snapshot, error ->

                if (!isActiveUser()) {
                    return@addSnapshotListener
                }

                if (error != null) {

                    onResult(Result.failure(error))

                } else if (snapshot != null) {

                    onResult(
                        runCatching {

                            if (snapshot.exists()) {
                                mapPost(snapshot)
                            } else {
                                null
                            }
                        }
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
        anonymous: Boolean
    ): Task<Void> {

        val user = requireUser()

        require(title.trim().length in 1..120)

        require(body.trim().length in 1..1500)

        val data = hashMapOf<String, Any>(

            "authorId" to user.uid,

            "authorName" to authorName(
                user,
                anonymous
            ),

            "isAnonymous" to anonymous,

            "title" to title.trim(),

            "body" to body.trim(),

            "category" to category.label,

            "createdAt" to FieldValue.serverTimestamp(),

            "updatedAt" to FieldValue.serverTimestamp()
        )

        return posts.document().set(data)
    }

    // =====================================
    // EDIT POST
    // =====================================

    fun updatePost(
        postId: String,
        title: String,
        body: String,
        category: ForumCategory
    ): Task<Void> {

        requireUser()

        require(title.trim().length in 1..120)

        require(body.trim().length in 1..1500)

        val updates = hashMapOf<String, Any>(

            "title" to title.trim(),

            "body" to body.trim(),

            "category" to category.label,

            "updatedAt" to FieldValue.serverTimestamp()
        )

        return posts.document(postId)
            .update(updates)
    }

    // =====================================
    // DELETE POST
    // =====================================

    fun deletePost(
        postId: String
    ): Task<Void> {

        requireUser()

        return posts.document(postId).delete()
    }

    // =====================================
    // READ COMMENTS
    // =====================================

    fun observeComments(
        postId: String,
        onResult: (Result<ForumSnapshot<ForumComment>>) -> Unit
    ): ListenerRegistration {

        requireUser()

        return posts.document(postId)
            .collection("comments")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .addSnapshotListener(
                MetadataChanges.INCLUDE
            ) { snapshot, error ->

                if (!isActiveUser()) {
                    return@addSnapshotListener
                }

                if (error != null) {

                    onResult(Result.failure(error))

                } else if (snapshot != null) {

                    onResult(
                        runCatching {

                            ForumSnapshot(
                                items = snapshot.documents
                                    .map { mapComment(it) },

                                fromCache =
                                    snapshot.metadata.isFromCache,

                                hasPendingWrites =
                                    snapshot.metadata.hasPendingWrites()
                            )
                        }
                    )
                }
            }
    }

    // =====================================
    // ADD COMMENT / REPLY
    // =====================================

    fun addComment(
        postId: String,
        body: String,
        anonymous: Boolean
    ): Task<Void> {

        val user = requireUser()

        require(body.trim().length in 1..800)

        val data = hashMapOf<String, Any>(

            "authorId" to user.uid,

            "authorName" to authorName(
                user,
                anonymous
            ),

            "isAnonymous" to anonymous,

            "body" to body.trim(),

            "createdAt" to FieldValue.serverTimestamp(),

            "updatedAt" to FieldValue.serverTimestamp()
        )

        return posts.document(postId)
            .collection("comments")
            .document()
            .set(data)
    }

    // =====================================
    // EDIT COMMENT
    // =====================================

    fun updateComment(
        postId: String,
        commentId: String,
        body: String
    ): Task<Void> {

        requireUser()

        require(body.trim().length in 1..800)

        return posts.document(postId)
            .collection("comments")
            .document(commentId)
            .update(
                mapOf(
                    "body" to body.trim(),

                    "updatedAt" to
                            FieldValue.serverTimestamp()
                )
            )
    }

    // =====================================
    // DELETE COMMENT
    // =====================================

    fun deleteComment(
        postId: String,
        commentId: String
    ): Task<Void> {

        requireUser()

        return posts.document(postId)
            .collection("comments")
            .document(commentId)
            .delete()
    }

    // =====================================
    // OBSERVE LIKES
    // =====================================

    fun observeLikes(
        postId: String,
        onResult: (Result<ForumLikes>) -> Unit
    ): ListenerRegistration {

        requireUser()

        return posts.document(postId)
            .collection("likes")
            .addSnapshotListener { snapshot, error ->

                if (!isActiveUser()) {
                    return@addSnapshotListener
                }

                if (error != null) {

                    onResult(Result.failure(error))

                } else if (snapshot != null) {

                    onResult(
                        Result.success(

                            ForumLikes(
                                count = snapshot.size(),

                                likedByMe =
                                    snapshot.documents.any {
                                        it.id == userId
                                    }
                            )
                        )
                    )
                }
            }
    }

    // =====================================
    // LIKE / UNLIKE POST
    // =====================================

    fun toggleLike(
        postId: String
    ): Task<Boolean> {

        val user = requireUser()

        val likeRef = posts.document(postId)
            .collection("likes")
            .document(user.uid)

        return database.runTransaction { transaction ->

            val existingLike =
                transaction.get(likeRef)

            if (existingLike.exists()) {

                transaction.delete(likeRef)

                false

            } else {

                transaction.set(
                    likeRef,
                    mapOf(
                        "createdAt" to
                                FieldValue.serverTimestamp()
                    )
                )

                true
            }
        }
    }

    // =====================================
    // REPORT POST
    // =====================================

    fun reportPost(
        postId: String,
        reason: ForumReportReason
    ): Task<Boolean> {

        val user = requireUser()

        val reportRef = posts.document(postId)
            .collection("reports")
            .document(user.uid)

        return database.runTransaction { transaction ->

            val existingReport =
                transaction.get(reportRef)

            if (existingReport.exists()) {

                false

            } else {

                transaction.set(
                    reportRef,
                    mapOf(

                        "reason" to reason.label,

                        "createdAt" to
                                FieldValue.serverTimestamp()
                    )
                )

                true
            }
        }
    }
}