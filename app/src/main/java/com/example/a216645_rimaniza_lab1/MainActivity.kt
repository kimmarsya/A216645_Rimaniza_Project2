package com.example.a216645_rimaniza_lab1

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import com.example.a216645_rimaniza_lab1.data.database.LunaCycleDatabase
import com.example.a216645_rimaniza_lab1.data.entity.ProfileEntity
import com.example.a216645_rimaniza_lab1.data.entity.LoginAccountEntity
import com.example.a216645_rimaniza_lab1.data.entity.ReminderEntity
import com.example.a216645_rimaniza_lab1.data.repository.CycleRepository
import com.example.a216645_rimaniza_lab1.notification.NotificationScheduler
import com.example.a216645_rimaniza_lab1.ui.theme.LunaCycleTheme
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import java.time.LocalDate

class MainActivity : ComponentActivity() {

    private val auth by lazy {

        FirebaseAuth.getInstance()
    }

    private var previousUserId: String? = null

    private var authInitialized = false


    // Monitor account changes

    private val authListener =
        FirebaseAuth.AuthStateListener { firebaseAuth ->

            val currentUserId = firebaseAuth.currentUser
                ?.takeUnless { it.isAnonymous }
                ?.uid

            val accountChanged =
                authInitialized &&
                        previousUserId != currentUserId

            if (
                accountChanged ||
                currentUserId == null
            ) {

                NotificationScheduler.cancelReminder(this)

                NotificationManagerCompat.from(this)
                    .cancel(
                        NotificationScheduler.NOTIFICATION_ID
                    )
            }

            previousUserId = currentUserId

            authInitialized = true
        }


    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        NotificationScheduler.createNotificationChannel(this)

        auth.addAuthStateListener(authListener)

        val authViewModel = ViewModelProvider(
            this
        )[AuthViewModel::class.java]

        setContent {

            LunaCycleTheme(
                dynamicColor = false,
                darkTheme = false
            ) {

                AuthNavigation(
                    viewModel = authViewModel
                ) { account ->

                    // Sync account to Firebase Firestore

                    LaunchedEffect(
                        account.uid,
                        account.name,
                        account.email
                    ) {

                        authViewModel.syncUserProfile(account)
                    }

                    UserSession(
                        account = account,

                        onLogout = {

                            authViewModel.logout()
                        }
                    )
                }
            }
        }
    }


    @Composable
    private fun UserSession(
        account: AuthAccount,
        onLogout: () -> Unit
    ) {

        // Separate Room Database for each Firebase user

        val database = remember(account.uid) {

            LunaCycleDatabase.getDatabase(
                context = applicationContext,
                userId = account.uid
            )
        }


        // =====================================
        // SAVE LOGIN ACCOUNT TO ROOM DATABASE
        // =====================================

        LaunchedEffect(
            database,
            account.uid,
            account.name,
            account.email
        ) {

            if (
                auth.currentUser?.uid == account.uid &&
                auth.currentUser?.isAnonymous == false
            ) {

                try {

                    database.cycleDao().saveLoginAccount(

                        LoginAccountEntity(
                            uid = account.uid,

                            name = account.name,

                            email = account.email,

                            lastSyncedAt =
                                System.currentTimeMillis()
                        )
                    )

                } catch (cancelled: CancellationException) {

                    throw cancelled

                } catch (_: Exception) {

                    Log.e(
                        "LunaCycle",
                        "Unable to save local account information."
                    )

                    if (
                        auth.currentUser?.uid == account.uid
                    ) {

                        Toast.makeText(
                            applicationContext,
                            "Unable to save local account information. Try signing in again.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }


        // Create repository

        val repository = remember(database) {

            CycleRepository(
                database.cycleDao()
            )
        }


        // Separate ViewModel store for each account

        val sessionOwner = remember(account.uid) {

            object : ViewModelStoreOwner {

                override val viewModelStore =
                    ViewModelStore()
            }
        }


        // Clear previous account ViewModels

        DisposableEffect(sessionOwner) {

            onDispose {

                sessionOwner.viewModelStore.clear()
            }
        }


        val cycleViewModel = remember(sessionOwner) {

            ViewModelProvider(

                sessionOwner,

                CycleViewModelFactory(repository)

            )[CycleViewModel::class.java]
        }


        // Observe current user's reminders

        LaunchedEffect(
            account.uid,
            repository
        ) {

            lifecycle.repeatOnLifecycle(
                Lifecycle.State.STARTED
            ) {

                combine(

                    repository.periodDates,

                    repository.profile,

                    repository.reminder

                ) { periods, profileRecord, reminderRecord ->

                    val profile =
                        profileRecord ?: ProfileEntity()

                    val reminder =
                        reminderRecord ?: ReminderEntity()

                    val dates = periods.mapNotNull {

                        runCatching {

                            LocalDate.parse(it.date)

                        }.getOrNull()

                    }.toSet()

                    var latestStart =
                        dates.maxOrNull()

                    if (latestStart != null) {

                        var start: LocalDate = latestStart

                        while (
                            start.minusDays(1) in dates
                        ) {

                            start = start.minusDays(1)
                        }

                        latestStart = start
                    }

                    val predictedPeriod =
                        latestStart?.plusDays(
                            profile.cycleLength.toLong()
                        )

                    Pair(
                        predictedPeriod,
                        reminder
                    )

                }.distinctUntilChanged()

                    .collect { (predictedPeriod, reminder) ->

                        if (
                            auth.currentUser?.uid == account.uid
                        ) {

                            NotificationScheduler.scheduleReminder(

                                context = applicationContext,

                                predictedPeriod = predictedPeriod,

                                reminder = reminder,

                                ownerUid = account.uid
                            )
                        }
                    }
            }
        }


        CompositionLocalProvider(
            LocalViewModelStoreOwner provides sessionOwner
        ) {

            LunaCycleApp(

                viewModel = cycleViewModel,

                account = account,

                onLogout = onLogout
            )
        }
    }


    override fun onDestroy() {

        auth.removeAuthStateListener(authListener)

        super.onDestroy()
    }
}