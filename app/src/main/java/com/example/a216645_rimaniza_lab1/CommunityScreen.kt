package com.example.a216645_rimaniza_lab1

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun CommunityScreen(
    viewModel: ForumViewModel,
    onBack: () -> Unit,
    onCreatePost: () -> Unit,
    onOpenPost: (String) -> Unit
) {

    val state by viewModel.state.collectAsStateWithLifecycle()

    LazyColumn(

        modifier = Modifier
            .fillMaxSize()
            .background(WildBerry),

        contentPadding = PaddingValues(16.dp),

        verticalArrangement = Arrangement.spacedBy(14.dp)

    ) {

        // HEADER
        item {

            ProjectPageHeader(
                title = "Luna Community",
                onBack = onBack
            )
        }

        // INTRODUCTION
        item {

            Text(
                text = "Connect, share experiences and support each other.",
                fontSize = 14.sp,
                color = GreyText
            )
        }

        // COMMUNITY GUIDELINES
        item {

            Card(

                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(18.dp),

                colors = CardDefaults.cardColors(
                    containerColor = LightPurple
                )

            ) {

                Column(
                    modifier = Modifier.padding(15.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {

                    Text(
                        text = "Community Guidelines",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkPurple
                    )

                    Text(
                        text = "Be respectful and protect your privacy. Share experiences, not medical diagnoses or unverified treatments.",
                        fontSize = 12.sp,
                        color = WildBerry
                    )
                }
            }
        }

        // SEARCH POSTS
        item {

            OutlinedTextField(

                value = state.searchQuery,

                onValueChange = viewModel::searchPosts,

                placeholder = {
                    Text("Search discussions...")
                },

                leadingIcon = {

                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = WildBerry
                    )
                },

                singleLine = true,

                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(18.dp),

                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = LightPurple,
                    unfocusedContainerColor = LightPurple,
                    focusedBorderColor = Pink,
                    unfocusedBorderColor = CardBerry,
                    focusedTextColor = DarkPurple,
                    unfocusedTextColor = DarkPurple,
                    cursorColor = WildBerry
                )
            )
        }

        // CREATE POST
        item {

            Button(

                onClick = {
                    viewModel.clearMessages()
                    onCreatePost()
                },

                enabled = !state.isSaving,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),

                shape = RoundedCornerShape(20.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = Pink,
                    contentColor = DarkPurple
                )

            ) {

                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    text = "Create New Post",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }

        // CATEGORY FILTER
        item {

            Row(

                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(
                        rememberScrollState()
                    ),

                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)

            ) {

                FilterChip(

                    selected = state.selectedCategory == null,

                    onClick = {
                        viewModel.selectCategory(null)
                    },

                    label = {
                        Text("All")
                    },

                    colors = forumFilterColors()
                )

                ForumCategory.entries.forEach { category ->

                    FilterChip(

                        selected =
                            state.selectedCategory == category,

                        onClick = {

                            viewModel.selectCategory(category)
                        },

                        label = {

                            Text(category.label)
                        },

                        colors = forumFilterColors()
                    )
                }
            }
        }

        // FEED HEADER
        item {

            Row(

                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.SpaceBetween,

                verticalAlignment =
                    Alignment.CenterVertically

            ) {

                Text(
                    text = "Discussions",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = White
                )

                TextButton(

                    onClick = {
                        viewModel.loadPosts()
                    },

                    enabled = !state.isLoading

                ) {

                    Text(
                        text = "Refresh",
                        color = GreyText
                    )
                }
            }

            Text(

                text = when {

                    state.hasPendingWrites ->
                        "Changes waiting to sync"

                    state.fromCache ->
                        "Showing cached discussions"

                    else ->
                        "${state.filteredPosts.size} recent discussions"
                },

                fontSize = 12.sp,

                color = GreyText
            )
        }

        // ACTION STATUS
        if (
            state.message != null ||
            state.actionError != null
        ) {

            item {

                ForumActionStatus(
                    message = state.message,
                    error = state.actionError,
                    onDismiss = viewModel::clearMessages
                )
            }
        }

        // LOADING STATE
        if (state.isLoading) {

            item {

                Box(

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),

                    contentAlignment = Alignment.Center

                ) {

                    CircularProgressIndicator(
                        color = Pink
                    )
                }
            }
        }

        // ERROR STATE
        state.feedError?.let { error ->

            item {

                Card(

                    modifier = Modifier.fillMaxWidth(),

                    colors = CardDefaults.cardColors(
                        containerColor = LightPurple
                    )

                ) {

                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        Text(
                            text = error,
                            color = DarkPurple
                        )

                        TextButton(
                            onClick = viewModel::loadPosts
                        ) {

                            Text(
                                text = "Try Again",
                                color = WildBerry
                            )
                        }
                    }
                }
            }
        }

        // EMPTY STATE
        if (
            !state.isLoading &&
            state.filteredPosts.isEmpty() &&
            state.feedError == null
        ) {

            item {

                Card(

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(20.dp),

                    colors = CardDefaults.cardColors(
                        containerColor = LightPurple
                    )

                ) {

                    Column(

                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),

                        horizontalAlignment =
                            Alignment.CenterHorizontally,

                        verticalArrangement =
                            Arrangement.spacedBy(10.dp)

                    ) {

                        Icon(

                            imageVector =
                                Icons.Default.ChatBubbleOutline,

                            contentDescription = null,

                            tint = WildBerry,

                            modifier = Modifier.size(40.dp)
                        )

                        Text(

                            text = if (state.posts.isEmpty())
                                "No discussions yet"
                            else
                                "No matching discussions",

                            fontWeight = FontWeight.Bold,

                            color = DarkPurple
                        )

                        Text(

                            text = if (state.posts.isEmpty())
                                "Start the first conversation."
                            else
                                "Try another search or category.",

                            fontSize = 13.sp,

                            color = WildBerry
                        )
                    }
                }
            }
        }

        // FORUM POSTS
        items(

            items = state.filteredPosts,

            key = { it.id }

        ) { post ->

            ForumPostCard(

                post = post,

                isOwner =
                    post.authorId == state.userId,

                onOpenPost = {

                    viewModel.clearMessages()

                    onOpenPost(post.id)
                }
            )
        }

        item {

            Spacer(Modifier.height(12.dp))
        }
    }
}

// =====================================
// REUSABLE FORUM POST CARD
// =====================================

@Composable
fun ForumPostCard(
    post: ForumPost,
    isOwner: Boolean,
    onOpenPost: () -> Unit
) {

    Card(

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(22.dp),

        colors = CardDefaults.cardColors(
            containerColor = LightPurple
        )

    ) {

        Column(

            modifier = Modifier.padding(16.dp),

            verticalArrangement = Arrangement.spacedBy(12.dp)

        ) {

            // Author information
            Row(

                verticalAlignment = Alignment.CenterVertically

            ) {

                Box(

                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            GreyText,
                            CircleShape
                        ),

                    contentAlignment = Alignment.Center

                ) {

                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = WildBerry
                    )
                }

                Spacer(Modifier.width(10.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(

                        text = if (post.isAnonymous)
                            "Anonymous member"
                        else
                            post.authorName.ifBlank {
                                "LunaCycle Member"
                            },

                        fontWeight = FontWeight.Bold,

                        color = DarkPurple,

                        fontSize = 14.sp
                    )

                    Text(
                        text = formatForumDate(post.createdAt),
                        fontSize = 11.sp,
                        color = WildBerry
                    )
                }

                if (isOwner) {

                    Text(
                        text = "Your post",
                        fontSize = 11.sp,
                        color = WildBerry,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Post category
            Surface(

                color = GreyText,

                shape = RoundedCornerShape(20.dp)

            ) {

                Text(
                    text = post.category,
                    color = WildBerry,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(
                        horizontal = 11.dp,
                        vertical = 5.dp
                    )
                )
            }

            // Post title
            Text(
                text = post.title,
                color = DarkPurple,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            // Post content
            Text(

                text = post.body,

                fontSize = 14.sp,

                color = DarkPurple,

                maxLines = 4,

                overflow = TextOverflow.Ellipsis
            )

            HorizontalDivider(
                color = CardBerry.copy(alpha = 0.2f)
            )

            // Open discussion
            OutlinedButton(

                onClick = onOpenPost,

                modifier = Modifier.fillMaxWidth(),

                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = WildBerry
                )

            ) {

                Icon(
                    imageVector = Icons.Default.ChatBubbleOutline,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    text = "View Discussion",
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

// =====================================
// REUSABLE STATUS PANEL
// =====================================

@Composable
fun ForumActionStatus(
    message: String?,
    error: String?,
    onDismiss: () -> Unit
) {

    val text = error ?: message ?: return

    Card(

        modifier = Modifier.fillMaxWidth(),

        colors = CardDefaults.cardColors(
            containerColor = if (error != null)
                MaterialTheme.colorScheme.errorContainer
            else
                LightPurple
        )

    ) {

        Row(

            modifier = Modifier.padding(12.dp),

            verticalAlignment = Alignment.CenterVertically

        ) {

            Text(

                text = text,

                color = if (error != null)
                    MaterialTheme.colorScheme.onErrorContainer
                else
                    DarkPurple,

                fontSize = 13.sp,

                modifier = Modifier.weight(1f)
            )

            TextButton(onClick = onDismiss) {

                Text(
                    text = "OK",
                    color = WildBerry
                )
            }
        }
    }
}

// Filter chip colours
@Composable
fun forumFilterColors() =
    FilterChipDefaults.filterChipColors(

        containerColor = CardBerry,

        labelColor = White,

        selectedContainerColor = Pink,

        selectedLabelColor = DarkPurple
    )

// Format Firestore timestamp
fun formatForumDate(
    timestamp: Timestamp?
): String {

    if (timestamp == null) {

        return "Pending timestamp"
    }

    return SimpleDateFormat(
        "dd MMM yyyy, h:mm a",
        Locale.ENGLISH
    ).format(timestamp.toDate())
}