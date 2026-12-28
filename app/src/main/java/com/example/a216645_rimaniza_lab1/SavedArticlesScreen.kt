package com.example.a216645_rimaniza_lab1

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun SavedArticlesScreen(
    viewModel: SavedArticlesViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val context = LocalContext.current

    var articleToRemove by remember {
        mutableStateOf<SavedArticle?>(null)
    }

    var browserError by remember {
        mutableStateOf(false)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WildBerry),

        contentPadding = PaddingValues(16.dp),

        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        // Header
        item {
            ProjectPageHeader(
                title = "Saved Articles",
                onBack = onBack
            )
        }

        // Introduction
        item {
            ProjectPanel {

                Text(
                    text = "♡ Your Health Reading List",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = DarkPurple
                )

                Text(
                    text = "Revisit the health articles you have bookmarked.",
                    color = DarkPurple
                )

                Text(
                    text = "${state.articles.size} saved articles",
                    color = WildBerry,
                    fontWeight = FontWeight.Bold
                )

                if (state.fromCache) {
                    Text(
                        text = "Showing cached articles.",
                        style = MaterialTheme.typography.bodySmall,
                        color = WildBerry
                    )
                }

                if (state.hasPendingWrites) {
                    Text(
                        text = "Waiting to sync changes...",
                        style = MaterialTheme.typography.bodySmall,
                        color = WildBerry
                    )
                }
            }
        }

        // Status messages
        state.error?.let { error ->
            item {
                ProjectPanel {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error
                    )

                    TextButton(
                        onClick = {
                            viewModel.clearMessages()
                            viewModel.loadArticles()
                        }
                    ) {
                        Text("Try Again", color = WildBerry)
                    }
                }
            }
        }

        state.message?.let { message ->
            item {
                ProjectPanel {
                    Text(
                        text = message,
                        color = WildBerry
                    )

                    TextButton(
                        onClick = {
                            viewModel.clearMessages()
                        }
                    ) {
                        Text("Dismiss", color = WildBerry)
                    }
                }
            }
        }

        if (browserError) {
            item {
                ProjectPanel {
                    Text(
                        text = "Unable to open article source.",
                        color = WildBerry
                    )
                }
            }
        }

        // Loading
        if (state.isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = Pink
                    )
                }
            }
        }

        // Empty state
        if (!state.isLoading && state.articles.isEmpty()) {
            item {
                ProjectPanel {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment =
                            Alignment.CenterHorizontally,

                        verticalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {

                        Text(
                            text = "♡",
                            style = MaterialTheme.typography.displayMedium,
                            color = WildBerry
                        )

                        Text(
                            text = "No saved articles yet",
                            fontWeight = FontWeight.Bold,
                            color = DarkPurple
                        )

                        Text(
                            text = "Bookmark an article from Health Library to see it here.",
                            color = WildBerry,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        // Saved articles list
        items(
            items = state.articles,
            key = { it.id }
        ) { article ->

            ProjectPanel {

                Text(
                    text = article.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = DarkPurple
                )

                Text(
                    text = "Source: MedlinePlus",
                    style = MaterialTheme.typography.bodySmall,
                    color = WildBerry
                )

                // Open article
                Button(
                    onClick = {
                        val url = normalizeMedlinePlusUrl(
                            article.url
                        )

                        browserError = if (url == null) {
                            true
                        } else {
                            runCatching {
                                context.startActivity(
                                    Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse(url)
                                    )
                                )
                            }.isFailure
                        }
                    },

                    modifier = Modifier.fillMaxWidth(),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = WildBerry,
                        contentColor = White
                    )
                ) {
                    Text("Visit Source")
                }

                // Remove article
                OutlinedButton(
                    onClick = {
                        articleToRemove = article
                    },

                    enabled = !state.busyIds.contains(article.id),

                    modifier = Modifier.fillMaxWidth(),

                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = WildBerry
                    )
                ) {
                    Text("Remove Bookmark")
                }
            }
        }

        item {
            Spacer(Modifier.height(16.dp))
        }
    }

    // Confirmation dialog
    articleToRemove?.let { article ->

        AlertDialog(
            onDismissRequest = {
                articleToRemove = null
            },

            containerColor = LightPurple,

            title = {
                Text(
                    text = "Remove Bookmark?",
                    color = DarkPurple,
                    fontWeight = FontWeight.Bold
                )
            },

            text = {
                Text(
                    text = "Remove this article from your saved reading list?",
                    color = DarkPurple
                )
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.removeArticle(article.id)
                        articleToRemove = null
                    }
                ) {
                    Text("Remove", color = WildBerry)
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        articleToRemove = null
                    }
                ) {
                    Text("Cancel", color = WildBerry)
                }
            }
        )
    }
}