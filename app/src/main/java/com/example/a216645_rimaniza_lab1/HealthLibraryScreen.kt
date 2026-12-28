package com.example.a216645_rimaniza_lab1

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.a216645_rimaniza_lab1.data.remote.HealthArticle

@Composable
fun HealthLibraryScreen(
    viewModel: HealthLibraryViewModel,
    savedArticlesViewModel: SavedArticlesViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val savedState by savedArticlesViewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Resolve reading colours from actual light sensor data or manual preference.
    val (readingState, onModeChanged) = rememberSmartReadingMode()
    val palette = readingState.palette

    var selectedArticle by remember { mutableStateOf<HealthArticle?>(null) }
    var browserError by remember { mutableStateOf(false) }

    val readingScheme = if (readingState.isDark) {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            secondary = palette.accent,
            onSecondary = palette.onAccent,
            background = palette.background,
            onBackground = palette.pageText,
            surface = palette.panel,
            onSurface = palette.text,
            surfaceVariant = palette.panel,
            onSurfaceVariant = palette.muted,
            outline = palette.outline,
            outlineVariant = palette.outline,
            error = palette.error
        )
    } else {
        MaterialTheme.colorScheme
    }

    // Apply only inside Health Library, not to other LunaCycle screens.
    MaterialTheme(colorScheme = readingScheme) {

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            item {
                ProjectPageHeader(
                    title = "Health Library",
                    onBack = onBack,
                    contentColor = palette.pageText
                )
            }

            item {
                ReadingPanel(palette) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "Understand Your Cycle",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = palette.text
                        )
                    }

                    Text(
                        "Explore reliable information about menstrual health and well-being.",
                        color = palette.text
                    )

                    Text(
                        "Health information from MedlinePlus.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.muted
                    )
                }
            }

            // SMART NIGHT MODE: live light sensor and manual controls.
            item {
                SmartReadingModePanel(
                    state = readingState,
                    onModeChanged = onModeChanged
                )
            }

            // Bookmark status
            savedState.message?.let { message ->
                item {
                    ReadingPanel(palette) {
                        Text(
                            message,
                            color = palette.accent,
                            fontWeight = FontWeight.Medium
                        )
                        TextButton(
                            onClick = { savedArticlesViewModel.clearMessages() },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = palette.accent
                            )
                        ) { Text("Dismiss") }
                    }
                }
            }

            savedState.error?.let { error ->
                item {
                    ReadingPanel(palette) {
                        Text(error, color = palette.error)
                        TextButton(
                            onClick = {
                                savedArticlesViewModel.clearMessages()
                                savedArticlesViewModel.loadArticles()
                            },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = palette.accent
                            )
                        ) { Text("Retry") }
                    }
                }
            }

            if (savedState.hasPendingWrites) {
                item {
                    Text(
                        "Waiting to sync bookmarks...",
                        color = palette.pageMuted,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            // Health topics
            item {
                ReadingPanel(palette) {
                    Text(
                        "Explore Health Topics",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.text
                    )

                    HealthTopic.entries.chunked(2).forEach { topics ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            topics.forEach { topic ->
                                FilterChip(
                                    selected = state.selectedTopic == topic,
                                    onClick = { viewModel.selectTopic(topic) },
                                    enabled = !state.isLoading,
                                    label = { Text(topic.label) },
                                    modifier = Modifier.weight(1f),
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = palette.panel,
                                        labelColor = palette.text,
                                        selectedContainerColor = palette.accent,
                                        selectedLabelColor = palette.onAccent
                                    )
                                )
                            }
                            if (topics.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }

                    Button(
                        onClick = {
                            browserError = false
                            viewModel.searchArticles()
                        },
                        enabled = !state.isLoading,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = palette.onAccent
                        )
                    ) {
                        Text(if (state.isLoading) "Loading..." else "Find Articles")
                    }

                    if (state.isLoading) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = palette.accent,
                            trackColor = palette.outline.copy(alpha = 0.35f)
                        )
                        Text(
                            "Fetching articles from MedlinePlus...",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.muted
                        )
                    }

                    state.error?.let { error ->
                        Text(error, color = palette.error)
                    }
                }
            }

            // API search results
            if (state.hasSearched) {
                item {
                    Text(
                        state.selectedTopic.label,
                        color = palette.pageText,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "${state.articles.size} articles found",
                        color = palette.pageMuted
                    )
                }

                if (state.articles.isEmpty() && !state.isLoading && state.error == null) {
                    item {
                        ReadingPanel(palette) {
                            Text(
                                "No articles found. Try another topic.",
                                color = palette.text
                            )
                        }
                    }
                }

                items(state.articles, key = { it.url }) { article ->
                    val isSaved = savedState.isSaved(article.url)
                    val isBusy = savedState.isBusy(article.url)

                    ReadingPanel(palette) {
                        Text(
                            article.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.text
                        )

                        if (article.summary.isNotBlank()) {
                            Text(
                                article.summary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.text
                            )
                        }

                        Text(
                            "Source: MedlinePlus",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.muted
                        )

                        if (isSaved) {
                            Text(
                                "♥ Saved to your reading list",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.accent,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        OutlinedButton(
                            onClick = { selectedArticle = article },
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, palette.outline),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = palette.accent
                            )
                        ) {
                            Text("Read Article Summary")
                        }

                        OutlinedButton(
                            onClick = {
                                savedArticlesViewModel.toggleArticle(
                                    title = article.title,
                                    url = article.url
                                )
                            },
                            enabled = !savedState.isLoading &&
                                    !isBusy &&
                                    normalizeMedlinePlusUrl(article.url) != null,
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, palette.outline),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = palette.accent
                            )
                        ) {
                            Text(
                                when {
                                    savedState.isLoading -> "Loading bookmarks..."
                                    isBusy -> "Saving changes..."
                                    isSaved -> "♥ Remove Bookmark"
                                    else -> "♡ Save Article"
                                }
                            )
                        }
                    }
                }
            }

            if (browserError) {
                item {
                    ReadingPanel(palette) {
                        Text(
                            "Unable to open the article source.",
                            color = palette.error
                        )
                        TextButton(
                            onClick = { browserError = false },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = palette.accent
                            )
                        ) { Text("Dismiss") }
                    }
                }
            }

            item {
                Text(
                    "Health information from MedlinePlus.gov, " +
                            "National Library of Medicine. " +
                            "For educational purposes only, not a medical diagnosis.",
                    color = palette.pageMuted,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            item { Spacer(Modifier.height(16.dp)) }
        }

        // In-app article reader also follows the current reading mode.
        selectedArticle?.let { article ->
            AlertDialog(
                onDismissRequest = { selectedArticle = null },
                containerColor = palette.panel,
                title = {
                    Text(
                        article.title,
                        color = palette.text,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(
                        modifier = Modifier
                            .heightIn(max = 400.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            article.fullSummary.ifBlank {
                                article.summary.ifBlank { "Summary unavailable." }
                            },
                            color = palette.text,
                            style = MaterialTheme.typography.bodyMedium
                        )

                        HorizontalDivider(color = palette.outline.copy(alpha = 0.5f))

                        Text(
                            "Source: MedlinePlus.gov",
                            color = palette.muted,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = { selectedArticle = null },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = palette.accent
                        )
                    ) { Text("Close") }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            val sourceUrl = normalizeMedlinePlusUrl(article.url)

                            browserError = if (sourceUrl == null) {
                                true
                            } else {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(sourceUrl))
                                    )
                                }.isFailure
                            }

                            selectedArticle = null
                        },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = palette.accent
                        )
                    ) { Text("Visit Source") }
                }
            )
        }
    }
}
