package com.example.a216645_rimaniza_lab1

import com.google.firebase.Timestamp

data class ForumPost(

    val id: String = "",

    val authorId: String = "",

    val authorName: String = "",

    val isAnonymous: Boolean = false,

    val title: String = "",

    val body: String = "",

    val category: String = "",

    val createdAt: Timestamp? = null,

    val updatedAt: Timestamp? = null
)

data class ForumComment(

    val id: String = "",

    val authorId: String = "",

    val authorName: String = "",

    val isAnonymous: Boolean = false,

    val body: String = "",

    val createdAt: Timestamp? = null,

    val updatedAt: Timestamp? = null
)

enum class ForumCategory(
    val label: String
) {

    PERIOD("Period"),

    SYMPTOMS("Symptoms"),

    DISCHARGE("Discharge"),

    MOOD("Mood"),

    SELF_CARE("Self Care"),

    GENERAL("General")
}

enum class ForumReportReason(
    val label: String
) {

    MEDICAL_MISINFORMATION("Medical misinformation"),

    HARASSMENT("Harassment"),

    PERSONAL_INFORMATION("Personal information"),

    SPAM("Spam"),

    OTHER("Other")
}