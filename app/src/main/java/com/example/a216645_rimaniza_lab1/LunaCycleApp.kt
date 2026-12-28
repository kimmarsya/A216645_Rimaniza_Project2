package com.example.a216645_rimaniza_lab1

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel as composeViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import java.time.LocalDate
import androidx.navigation.compose.navigation
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.unit.dp

private val AppBerry = Color(0xFF8A3158)

@Composable
fun LunaCycleApp(
    viewModel: CycleViewModel,
    account: AuthAccount,
    onLogout: () -> Unit
) {

    // =====================================
    // NAVIGATION CONTROLLER
    // =====================================

    val navController =
        rememberNavController()

    val navBackStackEntry by
    navController.currentBackStackEntryAsState()

    val currentRoute =
        navBackStackEntry
            ?.destination
            ?.route ?: "today"


    // =====================================
    // MAIN BOTTOM NAVIGATION ROUTES
    // =====================================

    val mainRoutes = setOf(
        "today",
        "calendar",
        "selfcare",
        "logs"
    )

    val showBottomBar =
        currentRoute in mainRoutes


    // =====================================
    // NAVIGATE BETWEEN MAIN SCREENS
    // =====================================

    fun navigateMain(route: String) {

        if (currentRoute == route) return

        navController.navigate(route) {

            popUpTo(
                navController.graph
                    .findStartDestination().id
            ) {
                saveState = true
            }

            launchSingleTop = true

            restoreState = true
        }
    }


    // =====================================
    // NAVIGATE TO ADD SYMPTOM
    // =====================================

    fun openAddSymptom(date: String) {

        navController.navigate(
            "add/$date"
        ) {
            launchSingleTop = true
        }
    }


    // =====================================
    // NAVIGATE TO ADDITIONAL SCREENS
    // =====================================

    fun openPage(route: String) {

        if (currentRoute == route) return

        navController.navigate(route) {

            launchSingleTop = true
        }
    }


    // =====================================
    // BACK NAVIGATION
    // =====================================

    fun goBack() {

        if (!navController.popBackStack()) {

            navController.navigate("today") {

                launchSingleTop = true
            }
        }
    }


    // =====================================
    // MAIN APPLICATION SCAFFOLD
    // =====================================
    val savedArticlesViewModel: SavedArticlesViewModel =
        composeViewModel()
    val favouriteClinicsViewModel: FavouriteClinicsViewModel =
        composeViewModel(key = "favourite_clinics_${account.uid}")

    Scaffold(
        containerColor = AppBerry,

        bottomBar = {

            if (showBottomBar) {

                BottomNavigationBar(
                    currentRoute = currentRoute,

                    onNavigate = { route ->

                        if (route == "add") {

                            openAddSymptom(
                                LocalDate.now()
                                    .toString()
                            )

                        } else {

                            navigateMain(route)
                        }
                    }
                )
            }
        }

    ) { innerPadding ->


        // =====================================
        // NAVIGATION HOST
        // =====================================

        NavHost(
            navController = navController,
            startDestination = "today",
            modifier = Modifier
                .fillMaxSize()
                .background(AppBerry)
                .padding(innerPadding)
        ) {


            // =====================================
            // SCREEN 01 — TODAY
            // =====================================

            composable(
                route = "today"
            ) {

                TodayScreen(
                    viewModel = viewModel,

                    onAddSymptom = {

                        openAddSymptom(
                            LocalDate.now()
                                .toString()
                        )
                    },

                    onCalendar = {

                        navigateMain("calendar")
                    },

                    onMine = {

                        navigateMain("logs")
                    }


                )
            }


            // =====================================
            // SCREEN 02 — CALENDAR
            // =====================================

            composable(
                route = "calendar"
            ) {

                CalendarScreen(
                    viewModel = viewModel,

                    onAddSymptom = { selectedDate ->

                        openAddSymptom(
                            selectedDate
                        )
                    }
                )
            }


            // =====================================
            // SCREEN 03 — ADD SYMPTOM
            // =====================================

            composable(
                route = "add/{date}",

                arguments = listOf(

                    navArgument("date") {

                        type = NavType.StringType
                    }
                )
            ) { backStackEntry ->

                val date =
                    backStackEntry.arguments
                        ?.getString("date")
                        ?: LocalDate.now()
                            .toString()

                AddSymptomScreen(
                    date = date,
                    viewModel = viewModel,

                    onBack = {

                        goBack()
                    }
                )
            }


            // =====================================
            // SCREEN 04 — SELF CARE
            // =====================================

            composable(
                route = "selfcare"
            ) {

                SelfCareScreen(
                    viewModel = viewModel,
                    onNearbyCare = { openPage("nearby_care") },
                    onCommunity = { openPage("community") },
                    onHealthLibrary = { openPage("health_library") }
                )
            }


            // =====================================
            // SCREEN 05 — MINE
            // =====================================

            composable(
                route = "logs"
            ) {

                MyLogsScreen(
                    viewModel = viewModel,
                    account = account,
                    onLogout = onLogout,

                    onCycleHistory = {

                        openPage(
                            "cycle_history"
                        )
                    },

                    onHealthInsights = {

                        openPage(
                            "health_insights"
                        )
                    },

                    onSavedArticles = {
                        openPage("saved_articles")
                    },

                    onFavouriteClinics = {
                        openPage("favourite_clinics")
                    },

                    onReminderSettings = {

                        openPage(
                            "reminder_settings"
                        )
                    }
                )
            }


            // =====================================
            // SCREEN 06 — CYCLE HISTORY
            // =====================================

            composable(
                route = "cycle_history"
            ) {

                CycleHistoryScreen(
                    viewModel = viewModel,

                    onBack = {

                        goBack()
                    }
                )
            }


            // =====================================
            // SCREEN 07 — HEALTH INSIGHTS
            // =====================================

            composable(
                route = "health_insights"
            ) {

                HealthInsightsScreen(
                    viewModel = viewModel,

                    onBack = {

                        goBack()
                    }
                )
            }


            // =====================================
            // SCREEN 08 — REMINDER SETTINGS
            // =====================================

            composable(
                route = "reminder_settings"
            ) {

                ReminderSettingsScreen(
                    viewModel = viewModel,

                    onBack = {

                        goBack()
                    }
                )
            }

            // SCREEN 09 — GPS + REST API
            composable("nearby_care") {
                val nearbyViewModel: NearbyCareViewModel = composeViewModel()
                NearbyCareScreen(
                    viewModel = nearbyViewModel,
                    favouriteClinicsViewModel = favouriteClinicsViewModel,
                    onBack = { goBack() }
                )
            }

            // SCREEN 10 — Firebase community
            // =====================================
// COMMUNITY FORUM NAVIGATION
// =====================================

            navigation(

                startDestination = "community_home",

                route = "community"

            ) {

                // COMMUNITY FEED

                composable("community_home") { entry ->

                    val parentEntry = remember(entry) {

                        navController.getBackStackEntry(
                            "community"
                        )
                    }

                    val forumViewModel: ForumViewModel =
                        composeViewModel(
                            viewModelStoreOwner = parentEntry
                        )

                    LaunchedEffect(Unit) {

                        forumViewModel.closeDiscussion()
                    }

                    CommunityScreen(

                        viewModel = forumViewModel,

                        onBack = {
                            goBack()
                        },

                        onCreatePost = {

                            openPage("forum_create")
                        },

                        onOpenPost = { postId ->

                            openPage(
                                "forum_detail/${android.net.Uri.encode(postId)}"
                            )
                        }
                    )
                }

                // CREATE NEW POST

                composable("forum_create") { entry ->

                    val parentEntry = remember(entry) {

                        navController.getBackStackEntry(
                            "community"
                        )
                    }

                    val forumViewModel: ForumViewModel =
                        composeViewModel(
                            viewModelStoreOwner = parentEntry
                        )

                    CreateForumPostScreen(

                        viewModel = forumViewModel,

                        onBack = {

                            if (
                                navController.currentBackStackEntry == entry
                            ) {

                                goBack()
                            }
                        },

                        onSaved = {

                            if (
                                navController.currentBackStackEntry == entry
                            ) {

                                goBack()
                            }
                        }
                    )
                }

                // DISCUSSION DETAILS

                composable(

                    route = "forum_detail/{postId}",

                    arguments = listOf(

                        navArgument("postId") {

                            type = NavType.StringType
                        }
                    )

                ) { entry ->

                    val postId = entry.arguments
                        ?.getString("postId")
                        .orEmpty()

                    val parentEntry = remember(entry) {

                        navController.getBackStackEntry(
                            "community"
                        )
                    }

                    val forumViewModel: ForumViewModel =
                        composeViewModel(
                            viewModelStoreOwner = parentEntry
                        )

                    ForumDiscussionScreen(

                        postId = postId,

                        viewModel = forumViewModel,

                        onBack = {

                            if (
                                navController.currentBackStackEntry == entry
                            ) {

                                goBack()
                            }
                        },

                        onEditPost = { selectedId ->

                            openPage(
                                "forum_edit/${android.net.Uri.encode(selectedId)}"
                            )
                        }
                    )
                }

                // EDIT EXISTING POST

                composable(

                    route = "forum_edit/{postId}",

                    arguments = listOf(

                        navArgument("postId") {

                            type = NavType.StringType
                        }
                    )

                ) { entry ->

                    val postId = entry.arguments
                        ?.getString("postId")
                        .orEmpty()

                    val parentEntry = remember(entry) {

                        navController.getBackStackEntry(
                            "community"
                        )
                    }

                    val forumViewModel: ForumViewModel =
                        composeViewModel(
                            viewModelStoreOwner = parentEntry
                        )

                    val forumState by forumViewModel.state
                        .collectAsStateWithLifecycle()

                    LaunchedEffect(postId) {

                        if (
                            forumState.selectedPostId != postId ||
                            forumState.selectedPost == null
                        ) {

                            forumViewModel.openDiscussion(postId)
                        }
                    }

                    val editingPost = forumState.selectedPost
                        ?.takeIf { it.id == postId }
                        ?: forumState.posts.firstOrNull {
                            it.id == postId
                        }

                    val canEdit =
                        editingPost != null &&
                                editingPost.authorId == forumState.userId

                    if (editingPost != null && canEdit) {

                        CreateForumPostScreen(

                            viewModel = forumViewModel,

                            editingPost = editingPost,

                            onBack = {

                                if (
                                    navController.currentBackStackEntry == entry
                                ) {

                                    goBack()
                                }
                            },

                            onSaved = {

                                if (
                                    navController.currentBackStackEntry == entry
                                ) {

                                    goBack()
                                }
                            }
                        )

                    } else {

                        Column(

                            modifier = Modifier
                                .fillMaxSize()
                                .background(WildBerry)
                                .padding(16.dp),

                            verticalArrangement =
                                Arrangement.spacedBy(16.dp)

                        ) {

                            ProjectPageHeader(

                                title = "Edit Post",

                                onBack = { goBack() }
                            )

                            if (
                                editingPost == null &&
                                (
                                        forumState.isDetailLoading ||
                                                forumState.selectedPostId != postId
                                        )
                            ) {

                                CircularProgressIndicator(
                                    color = Pink
                                )

                            } else {

                                Text(

                                    text = forumState.detailError
                                        ?: "This post is unavailable or cannot be edited.",

                                    color = White
                                )
                            }
                        }
                    }
                }
            }
            // SCREEN 11 — HEALTH LIBRARY
            composable("health_library") {

                val healthLibraryViewModel: HealthLibraryViewModel =
                    composeViewModel()

                HealthLibraryScreen(
                    viewModel = healthLibraryViewModel,
                    savedArticlesViewModel = savedArticlesViewModel,
                    onBack = {
                        goBack()
                    }
                )
            }
            composable("favourite_clinics") {
                FavouriteClinicsScreen(
                    viewModel = favouriteClinicsViewModel,
                    onBack = { goBack() },
                    onFindCare = { openPage("nearby_care") }
                )
            }

            composable("saved_articles") {

                SavedArticlesScreen(
                    viewModel = savedArticlesViewModel,
                    onBack = {
                        goBack()
                    }
                )
            }
        }
    }
}
