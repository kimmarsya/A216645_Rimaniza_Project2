package com.example.a216645_rimaniza_lab1

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun ForumDiscussionScreen(
    postId: String,
    viewModel: ForumViewModel,
    onBack: () -> Unit,
    onEditPost: (String) -> Unit
) {

    val state by viewModel.state.collectAsStateWithLifecycle()

    val post = state.selectedPost?.takeIf {
        it.id == postId
    }

    var reply by rememberSaveable(postId) {
        mutableStateOf("")
    }

    var anonymousReply by rememberSaveable(postId) {
        mutableStateOf(true)
    }

    var showDeletePost by remember {
        mutableStateOf(false)
    }

    var showReportDialog by remember {
        mutableStateOf(false)
    }

    var reportReason by remember {
        mutableStateOf(ForumReportReason.OTHER)
    }

    var editingComment by remember {
        mutableStateOf<ForumComment?>(null)
    }

    var editedReply by remember {
        mutableStateOf("")
    }

    var deletingComment by remember {
        mutableStateOf<ForumComment?>(null)
    }

    val screenActive = remember {
        mutableStateOf(true)
    }

    DisposableEffect(Unit) {

        screenActive.value = true

        onDispose {
            screenActive.value = false
        }
    }

    LaunchedEffect(postId) {

        viewModel.openDiscussion(postId)
    }

    LazyColumn(

        modifier = Modifier
            .fillMaxSize()
            .background(WildBerry)
            .imePadding(),

        contentPadding = PaddingValues(16.dp),

        verticalArrangement = Arrangement.spacedBy(14.dp)

    ) {

        // HEADER
        item {

            ProjectPageHeader(
                title = "Discussion",
                onBack = onBack
            )
        }

        // LOADING

        if (
            state.isDetailLoading ||
            state.selectedPostId != postId
        ) {

            item {

                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = Pink,
                    trackColor = CardBerry
                )
            }
        }

        // ERROR

        state.detailError?.let { error ->

            item {

                Card(

                    colors = CardDefaults.cardColors(
                        containerColor = LightPurple
                    ),

                    modifier = Modifier.fillMaxWidth()

                ) {

                    Column(
                        modifier = Modifier.padding(15.dp)
                    ) {

                        Text(
                            text = error,
                            color = DarkPurple
                        )

                        TextButton(
                            onClick = {
                                viewModel.openDiscussion(postId)
                            }
                        ) {

                            Text(
                                text = "Refresh",
                                color = WildBerry
                            )
                        }
                    }
                }
            }
        }

        // FULL DISCUSSION POST

        if (post != null) {

            item {

                Card(

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(22.dp),

                    colors = CardDefaults.cardColors(
                        containerColor = LightPurple
                    )

                ) {

                    Column(

                        modifier = Modifier.padding(18.dp),

                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)

                    ) {

                        Text(

                            text = if (post.isAnonymous)
                                "Anonymous member"
                            else
                                post.authorName,

                            fontSize = 14.sp,

                            fontWeight = FontWeight.Bold,

                            color = WildBerry
                        )

                        Text(
                            text = formatForumDate(post.createdAt),
                            fontSize = 12.sp,
                            color = WildBerry
                        )

                        Surface(

                            color = GreyText,

                            shape = RoundedCornerShape(18.dp)

                        ) {

                            Text(
                                text = post.category,
                                fontSize = 12.sp,
                                color = WildBerry,
                                modifier = Modifier.padding(
                                    horizontal = 12.dp,
                                    vertical = 6.dp
                                )
                            )
                        }

                        Text(
                            text = post.title,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPurple
                        )

                        Text(
                            text = post.body,
                            fontSize = 15.sp,
                            color = DarkPurple
                        )

                        HorizontalDivider(
                            color = CardBerry.copy(alpha = 0.2f)
                        )

                        // LIKE BUTTON

                        OutlinedButton(

                            onClick = {

                                viewModel.toggleLike(postId)
                            },

                            enabled =
                                !state.isSaving &&
                                        !state.isLikesLoading,

                            colors = ButtonDefaults
                                .outlinedButtonColors(
                                    contentColor = WildBerry
                                )

                        ) {

                            Icon(

                                imageVector = if (
                                    state.likes.likedByMe
                                ) {

                                    Icons.Default.Favorite

                                } else {

                                    Icons.Default.FavoriteBorder
                                },

                                contentDescription = null
                            )

                            Spacer(Modifier.width(8.dp))

                            Text(

                                text = if (
                                    state.isLikesLoading
                                ) {

                                    "Loading likes..."

                                } else {

                                    "${state.likes.count} Likes"
                                }
                            )
                        }

                        // OWNER ACTIONS

                        if (post.authorId == state.userId) {

                            Row(

                                modifier =
                                    Modifier.fillMaxWidth(),

                                horizontalArrangement =
                                    Arrangement.spacedBy(8.dp)

                            ) {

                                OutlinedButton(

                                    onClick = {
                                        onEditPost(post.id)
                                    },

                                    enabled = !state.isSaving,

                                    modifier = Modifier.weight(1f),

                                    colors = ButtonDefaults
                                        .outlinedButtonColors(
                                            contentColor = WildBerry
                                        )

                                ) {

                                    Text("Edit Post")
                                }

                                OutlinedButton(

                                    onClick = {

                                        showDeletePost = true
                                    },

                                    enabled = !state.isSaving,

                                    modifier = Modifier.weight(1f),

                                    colors = ButtonDefaults
                                        .outlinedButtonColors(
                                            contentColor =
                                                MaterialTheme.colorScheme.error
                                        )

                                ) {

                                    Text("Delete")
                                }
                            }

                        } else {

                            TextButton(

                                onClick = {

                                    reportReason =
                                        ForumReportReason.OTHER

                                    showReportDialog = true
                                },

                                enabled = !state.isSaving

                            ) {

                                Text(
                                    text = "Report Post",
                                    color = WildBerry
                                )
                            }
                        }
                    }
                }
            }

            // ADD REPLY

            item {

                Card(

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(20.dp),

                    colors = CardDefaults.cardColors(
                        containerColor = LightPurple
                    )

                ) {

                    Column(

                        modifier = Modifier.padding(16.dp),

                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)

                    ) {

                        Text(
                            text = "Share Your Experience",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPurple
                        )

                        OutlinedTextField(

                            value = reply,

                            onValueChange = {

                                reply = it.take(800)

                                viewModel.clearMessages()
                            },

                            placeholder = {

                                Text("Write a supportive reply...")
                            },

                            enabled = !state.isSaving,

                            minLines = 3,

                            maxLines = 6,

                            modifier = Modifier.fillMaxWidth(),

                            shape = RoundedCornerShape(14.dp),

                            colors = forumTextFieldColors(),

                            supportingText = {

                                Text("${reply.length}/800")
                            }
                        )

                        Row(

                            verticalAlignment =
                                Alignment.CenterVertically

                        ) {

                            Text(
                                text = "Reply anonymously",
                                color = DarkPurple,
                                modifier = Modifier.weight(1f)
                            )

                            Switch(

                                checked = anonymousReply,

                                onCheckedChange = {

                                    anonymousReply = it
                                },

                                enabled = !state.isSaving,

                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = White,
                                    checkedTrackColor = WildBerry
                                )
                            )
                        }

                        Button(

                            onClick = {

                                viewModel.addComment(

                                    postId = postId,

                                    body = reply,

                                    anonymous = anonymousReply,

                                    onSuccess = {

                                        if (screenActive.value) {

                                            reply = ""
                                        }
                                    }
                                )
                            },

                            enabled =
                                reply.isNotBlank() &&
                                        !state.isSaving,

                            modifier = Modifier.fillMaxWidth(),

                            shape = RoundedCornerShape(18.dp),

                            colors = ButtonDefaults.buttonColors(
                                containerColor = WildBerry,
                                contentColor = White
                            )

                        ) {

                            Text("Post Reply")
                        }
                    }
                }
            }

            // ACTION STATUS

            item {

                ForumActionStatus(
                    message = state.message,
                    error = state.actionError,
                    onDismiss = viewModel::clearMessages
                )

                if (state.isSaving) {

                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = Pink,
                        trackColor = CardBerry
                    )

                    Text(
                        text = "Waiting for Firebase...",
                        color = GreyText,
                        fontSize = 12.sp
                    )
                }
            }

            // COMMENTS HEADER

            item {

                Text(

                    text = if (state.isCommentsLoading)
                        "Loading replies..."
                    else
                        "Replies (${state.comments.size})",

                    fontSize = 20.sp,

                    fontWeight = FontWeight.Bold,

                    color = White
                )
            }

            // EMPTY COMMENTS

            if (
                !state.isCommentsLoading &&
                state.comments.isEmpty() &&
                state.detailError == null
            ) {

                item {

                    Text(
                        text = "No replies yet. Start the conversation.",
                        color = GreyText,
                        fontSize = 13.sp
                    )
                }
            }

            // COMMENT LIST

            items(

                items = state.comments,

                key = { it.id }

            ) { comment ->

                ForumCommentCard(

                    comment = comment,

                    isOwner =
                        comment.authorId == state.userId,

                    enabled = !state.isSaving,

                    onEdit = {

                        viewModel.clearMessages()

                        editingComment = comment

                        editedReply = comment.body
                    },

                    onDelete = {

                        deletingComment = comment
                    }
                )
            }
        }

        item {

            Text(
                text = "Community replies are for peer support, not medical diagnosis or treatment.",
                fontSize = 12.sp,
                color = GreyText
            )

            Spacer(Modifier.height(12.dp))
        }
    }

    // =====================================
    // DELETE POST CONFIRMATION
    // =====================================

    if (showDeletePost) {

        AlertDialog(

            onDismissRequest = {

                showDeletePost = false
            },

            containerColor = LightPurple,

            title = {

                Text("Delete Post?")
            },

            text = {

                Text(
                    "This post and its replies will no longer be visible in the forum."
                )
            },

            confirmButton = {

                TextButton(

                    onClick = {

                        showDeletePost = false

                        viewModel.deletePost(

                            postId = postId,

                            onSuccess = {

                                if (screenActive.value) {

                                    onBack()
                                }
                            }
                        )
                    },

                    enabled = !state.isSaving

                ) {

                    Text(
                        text = "Delete",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showDeletePost = false
                    }
                ) {

                    Text("Cancel")
                }
            }
        )
    }

    // =====================================
    // REPORT POST DIALOG
    // =====================================

    if (showReportDialog) {

        AlertDialog(

            onDismissRequest = {

                showReportDialog = false
            },

            containerColor = LightPurple,

            title = {

                Text("Report Post")
            },

            text = {

                Column {

                    Text(
                        text = "Why are you reporting this post?",
                        color = DarkPurple,
                        fontSize = 13.sp
                    )

                    ForumReportReason.entries.forEach { reason ->

                        Row(

                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(
                                    enabled = !state.isSaving
                                ) {

                                    reportReason = reason
                                },

                            verticalAlignment =
                                Alignment.CenterVertically

                        ) {

                            RadioButton(

                                selected =
                                    reportReason == reason,

                                onClick = {

                                    reportReason = reason
                                },

                                enabled = !state.isSaving,

                                colors = RadioButtonDefaults
                                    .colors(
                                        selectedColor = WildBerry
                                    )
                            )

                            Text(
                                text = reason.label,
                                color = DarkPurple,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            },

            confirmButton = {

                TextButton(

                    enabled = !state.isSaving,

                    onClick = {

                        showReportDialog = false

                        viewModel.reportPost(
                            postId = postId,
                            reason = reportReason
                        )
                    }

                ) {

                    Text(
                        text = "Submit Report",
                        color = WildBerry
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showReportDialog = false
                    }
                ) {

                    Text("Cancel")
                }
            }
        )
    }

    // =====================================
    // EDIT COMMENT DIALOG
    // =====================================

    editingComment?.let { comment ->

        AlertDialog(

            onDismissRequest = {

                editingComment = null
            },

            containerColor = LightPurple,

            title = {

                Text("Edit Reply")
            },

            text = {

                Column {

                    OutlinedTextField(

                        value = editedReply,

                        onValueChange = {

                            editedReply = it.take(800)

                            viewModel.clearMessages()
                        },

                        enabled = !state.isSaving,

                        minLines = 3,

                        modifier = Modifier.fillMaxWidth(),

                        colors = forumTextFieldColors()
                    )

                    state.actionError?.let { error ->

                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp
                        )
                    }

                    if (state.isSaving) {

                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = WildBerry
                        )
                    }
                }
            },

            confirmButton = {

                TextButton(

                    enabled =
                        editedReply.isNotBlank() &&
                                !state.isSaving,

                    onClick = {

                        viewModel.updateComment(

                            postId = postId,

                            commentId = comment.id,

                            body = editedReply,

                            onSuccess = {

                                editingComment = null
                            }
                        )
                    }

                ) {

                    Text(
                        text = "Save",
                        color = WildBerry
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {

                        editingComment = null
                    }
                ) {

                    Text("Cancel")
                }
            }
        )
    }

    // =====================================
    // DELETE COMMENT CONFIRMATION
    // =====================================

    deletingComment?.let { comment ->

        AlertDialog(

            onDismissRequest = {

                deletingComment = null
            },

            containerColor = LightPurple,

            title = {

                Text("Delete Reply?")
            },

            text = {

                Text("Do you want to remove your reply?")
            },

            confirmButton = {

                TextButton(

                    enabled = !state.isSaving,

                    onClick = {

                        deletingComment = null

                        viewModel.deleteComment(
                            postId = postId,
                            commentId = comment.id
                        )
                    }

                ) {

                    Text(
                        text = "Delete",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {

                        deletingComment = null
                    }
                ) {

                    Text("Cancel")
                }
            }
        )
    }
}

// =====================================
// REUSABLE COMMENT CARD
// =====================================

@Composable
fun ForumCommentCard(
    comment: ForumComment,
    isOwner: Boolean,
    enabled: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {

    Card(

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(18.dp),

        colors = CardDefaults.cardColors(
            containerColor = LightPurple
        )

    ) {

        Column(

            modifier = Modifier.padding(15.dp),

            verticalArrangement =
                Arrangement.spacedBy(8.dp)

        ) {

            Text(

                text = if (comment.isAnonymous)
                    "Anonymous member"
                else
                    comment.authorName,

                fontWeight = FontWeight.Bold,

                fontSize = 14.sp,

                color = WildBerry
            )

            Text(
                text = formatForumDate(comment.createdAt),
                fontSize = 11.sp,
                color = WildBerry
            )

            Text(
                text = comment.body,
                fontSize = 14.sp,
                color = DarkPurple
            )

            if (isOwner) {

                Row(

                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)

                ) {

                    TextButton(
                        onClick = onEdit,
                        enabled = enabled
                    ) {

                        Text(
                            text = "Edit",
                            color = WildBerry
                        )
                    }

                    TextButton(
                        onClick = onDelete,
                        enabled = enabled
                    ) {

                        Text(
                            text = "Delete",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}