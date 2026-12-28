package com.example.a216645_rimaniza_lab1

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
fun CreateForumPostScreen(
    viewModel: ForumViewModel,
    onBack: () -> Unit,
    editingPost: ForumPost? = null,
    onSaved: () -> Unit = onBack
) {

    val state by viewModel.state.collectAsStateWithLifecycle()

    val isEditing = editingPost != null

    var title by rememberSaveable(editingPost?.id) {

        mutableStateOf(
            editingPost?.title.orEmpty()
        )
    }

    var body by rememberSaveable(editingPost?.id) {

        mutableStateOf(
            editingPost?.body.orEmpty()
        )
    }

    var categoryLabel by rememberSaveable(editingPost?.id) {

        mutableStateOf(
            editingPost?.category
                ?: ForumCategory.GENERAL.label
        )
    }

    var isAnonymous by rememberSaveable(editingPost?.id) {

        mutableStateOf(
            editingPost?.isAnonymous ?: true
        )
    }

    val selectedCategory =
        ForumCategory.entries.firstOrNull {

            it.label == categoryLabel

        } ?: ForumCategory.GENERAL

    val isFormValid =
        title.isNotBlank() &&
                body.isNotBlank()

    // Prevent navigation from an old callback
    // if the user has already left this screen
    val screenActive = remember {
        mutableStateOf(true)
    }

    DisposableEffect(Unit) {

        screenActive.value = true

        onDispose {
            screenActive.value = false
        }
    }

    LaunchedEffect(editingPost?.id) {

        viewModel.clearMessages()
    }

    Column(

        modifier = Modifier
            .fillMaxSize()
            .background(WildBerry)
            .imePadding()
            .verticalScroll(
                rememberScrollState()
            )
            .padding(16.dp),

        verticalArrangement =
            Arrangement.spacedBy(16.dp)

    ) {

        // HEADER

        ProjectPageHeader(

            title = if (isEditing)
                "Edit Post"
            else
                "Create Post",

            onBack = onBack
        )

        // PRIVACY MESSAGE

        Card(

            modifier = Modifier.fillMaxWidth(),

            shape = RoundedCornerShape(18.dp),

            colors = CardDefaults.cardColors(
                containerColor = LightPurple
            )

        ) {

            Column(

                modifier = Modifier.padding(16.dp),

                verticalArrangement =
                    Arrangement.spacedBy(6.dp)

            ) {

                Text(

                    text = "Share Safely",

                    fontSize = 17.sp,

                    fontWeight = FontWeight.Bold,

                    color = DarkPurple
                )

                Text(

                    text = "Your post will be visible to registered community members. Avoid sharing personal details, medical documents or contact information.",

                    fontSize = 13.sp,

                    color = WildBerry
                )
            }
        }

        // MAIN FORM

        Card(

            modifier = Modifier.fillMaxWidth(),

            shape = RoundedCornerShape(24.dp),

            colors = CardDefaults.cardColors(
                containerColor = LightPurple
            )

        ) {

            Column(

                modifier = Modifier.padding(18.dp),

                verticalArrangement =
                    Arrangement.spacedBy(14.dp)

            ) {

                // TITLE

                Text(
                    text = "Discussion Title",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkPurple
                )

                OutlinedTextField(

                    value = title,

                    onValueChange = {

                        title = it.take(120)

                        viewModel.clearMessages()
                    },

                    placeholder = {

                        Text("What would you like to discuss?")
                    },

                    singleLine = true,

                    enabled = !state.isSaving,

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(14.dp),

                    colors = forumTextFieldColors(),

                    supportingText = {

                        Text("${title.length}/120")
                    }
                )

                // CATEGORY

                Text(
                    text = "Category",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkPurple
                )

                ForumCategory.entries
                    .chunked(2)
                    .forEach { categories ->

                        Row(

                            modifier = Modifier.fillMaxWidth(),

                            horizontalArrangement =
                                Arrangement.spacedBy(8.dp)

                        ) {

                            categories.forEach { category ->

                                FilterChip(

                                    selected =
                                        categoryLabel == category.label,

                                    onClick = {

                                        categoryLabel =
                                            category.label
                                    },

                                    enabled = !state.isSaving,

                                    label = {

                                        Text(
                                            text = category.label,
                                            fontSize = 13.sp
                                        )
                                    },

                                    modifier = Modifier.weight(1f),

                                    colors = FilterChipDefaults
                                        .filterChipColors(

                                            labelColor = DarkPurple,

                                            selectedContainerColor =
                                                WildBerry,

                                            selectedLabelColor =
                                                White
                                        )
                                )
                            }

                            if (categories.size == 1) {

                                Spacer(
                                    Modifier.weight(1f)
                                )
                            }
                        }
                    }

                // DESCRIPTION

                Text(
                    text = "Your Discussion",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkPurple
                )

                OutlinedTextField(

                    value = body,

                    onValueChange = {

                        body = it.take(1500)

                        viewModel.clearMessages()
                    },

                    placeholder = {

                        Text(
                            "Ask a question or share your experience..."
                        )
                    },

                    enabled = !state.isSaving,

                    minLines = 5,

                    maxLines = 9,

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(14.dp),

                    colors = forumTextFieldColors(),

                    supportingText = {

                        Text("${body.length}/1500")
                    }
                )

                HorizontalDivider(
                    color = CardBerry.copy(alpha = 0.2f)
                )

                // ANONYMOUS POST

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically

                ) {

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(

                            text = "Post Anonymously",

                            fontSize = 16.sp,

                            fontWeight = FontWeight.Bold,

                            color = DarkPurple
                        )

                        Spacer(Modifier.height(4.dp))

                        Text(

                            text = if (isEditing)
                                "This setting cannot be changed after publishing."
                            else
                                "Hide your display name from the forum interface.",

                            fontSize = 12.sp,

                            color = WildBerry
                        )
                    }

                    Switch(

                        checked = isAnonymous,

                        onCheckedChange = {

                            isAnonymous = it
                        },

                        enabled =
                            !state.isSaving && !isEditing,

                        colors = SwitchDefaults.colors(

                            checkedThumbColor = White,

                            checkedTrackColor = WildBerry
                        )
                    )
                }

                if (isAnonymous) {

                    Text(

                        text = "Your display name is hidden, but the post remains linked to your account.",

                        color = WildBerry,

                        fontSize = 12.sp
                    )
                }
            }
        }

        // ERROR AND STATUS MESSAGE

        ForumActionStatus(

            message = state.message,

            error = state.actionError,

            onDismiss = viewModel::clearMessages
        )

        // LOADING

        if (state.isSaving) {

            LinearProgressIndicator(

                modifier = Modifier.fillMaxWidth(),

                color = Pink,

                trackColor = CardBerry
            )

            Text(
                text = "Waiting for Firebase to confirm your changes...",
                color = GreyText,
                fontSize = 12.sp
            )
        }

        // SUBMIT BUTTON

        Button(

            onClick = {

                if (editingPost != null) {

                    viewModel.updatePost(

                        postId = editingPost.id,

                        title = title,

                        body = body,

                        category = selectedCategory,

                        onSuccess = {

                            if (screenActive.value) {

                                onSaved()
                            }
                        }
                    )

                } else {

                    viewModel.createPost(

                        title = title,

                        body = body,

                        category = selectedCategory,

                        anonymous = isAnonymous,

                        onSuccess = {

                            if (screenActive.value) {

                                onSaved()
                            }
                        }
                    )
                }
            },

            enabled =
                isFormValid && !state.isSaving,

            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),

            shape = RoundedCornerShape(22.dp),

            colors = ButtonDefaults.buttonColors(

                containerColor = Pink,

                contentColor = DarkPurple
            )

        ) {

            Text(

                text = when {

                    state.isSaving -> "Saving..."

                    isEditing -> "Save Changes"

                    else -> "Publish Post"
                },

                fontWeight = FontWeight.Bold,

                fontSize = 16.sp
            )
        }

        // CANCEL

        OutlinedButton(

            onClick = onBack,

            modifier = Modifier.fillMaxWidth(),

            colors = ButtonDefaults.outlinedButtonColors(

                contentColor = White
            ),

            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                Pink
            )

        ) {

            Text(
                text = if (state.isSaving)
                    "Back"
                else
                    "Cancel"
            )
        }

        if (state.isSaving) {

            Text(

                text = "Going back will not cancel a write that is already pending.",

                color = GreyText,

                fontSize = 12.sp
            )
        }

        Spacer(Modifier.height(12.dp))
    }
}

// =====================================
// REUSABLE TEXT FIELD COLOURS
// =====================================

@Composable
fun forumTextFieldColors() =
    OutlinedTextFieldDefaults.colors(

        focusedContainerColor = White,

        unfocusedContainerColor = White,

        focusedBorderColor = WildBerry,

        unfocusedBorderColor = CardBerry,

        focusedTextColor = DarkPurple,

        unfocusedTextColor = DarkPurple,

        focusedPlaceholderColor = WildBerry.copy(alpha = 0.6f),

        unfocusedPlaceholderColor = WildBerry.copy(alpha = 0.6f),

        cursorColor = WildBerry
    )