package com.example.a216645_rimaniza_lab1

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

private val MineBerry = Color(0xFF8A3158)
private val MineCard = Color(0xFFA94770)
private val MinePink = Color(0xFFFF8DB5)
private val MineLight = Color(0xFFFFE8F0)
private val MineText = Color(0xFFFFD5E3)
private val MineDark = Color(0xFF581838)

@Composable
fun MyLogsScreen(
    viewModel: CycleViewModel,
    account: AuthAccount,
    onLogout: () -> Unit,
    onCycleHistory: () -> Unit = {},
    onHealthInsights: () -> Unit = {},
    onSavedArticles: () -> Unit,
    onFavouriteClinics: () -> Unit,
    onReminderSettings: () -> Unit = {}
) {

    // =====================================
    // OBSERVE ROOM DATA
    // =====================================

    val profile by
    viewModel.profile.collectAsStateWithLifecycle()

    val reminder by
    viewModel.reminder.collectAsStateWithLifecycle()

    var showEditProfile by remember {
        mutableStateOf(false)
    }

    var showLogoutDialog by remember {
        mutableStateOf(false)
    }

    val displayName = profile.userName
        .takeUnless {
            it.isBlank() || it == "LunaCycle User"
        }
        ?: account.name.ifBlank {
            "LunaCycle User"
        }

    var editedName by remember {
        mutableStateOf("")
    }

    var editedCycleLength by remember {
        mutableStateOf("")
    }

    var editedPeriodLength by remember {
        mutableStateOf("")
    }

    fun openEditProfile() {

        editedName = displayName

        editedCycleLength =
            profile.cycleLength.toString()

        editedPeriodLength =
            profile.periodLength.toString()

        showEditProfile = true
    }


    // =====================================
    // MAIN SCREEN
    // =====================================

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MineBerry)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {

        // HEADER

        Text(
            text = "Mine",
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Your profile and cycle preferences.",
            color = MineText,
            fontSize = 13.sp
        )


        // =====================================
        // PROFILE CARD
        // =====================================

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MineCard
            )
        ) {

            Column(
                modifier = Modifier.padding(18.dp)
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .background(
                                MineLight,
                                CircleShape
                            ),
                        contentAlignment =
                            Alignment.Center
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.Person,
                            contentDescription =
                                "Profile",
                            tint = MineBerry,
                            modifier =
                                Modifier.size(42.dp)
                        )
                    }

                    Spacer(
                        modifier = Modifier.width(14.dp)
                    )

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = displayName,
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(
                            modifier =
                                Modifier.height(5.dp)
                        )

                        Text(
                            text = account.email,
                            color = MineText,
                            fontSize = 12.sp
                        )
                    }

                    IconButton(
                        onClick = {
                            openEditProfile()
                        }
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.Edit,
                            contentDescription =
                                "Edit profile",
                            tint = Color.White
                        )
                    }
                }

                Spacer(
                    modifier = Modifier.height(18.dp)
                )

                HorizontalDivider(
                    color = MineText.copy(
                        alpha = 0.3f
                    )
                )

                Spacer(
                    modifier = Modifier.height(18.dp)
                )


                // CYCLE PREFERENCES

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    MinePreferenceCard(
                        title = "Cycle Length",
                        value =
                            profile.cycleLength.toString(),
                        modifier = Modifier.weight(1f)
                    )

                    MinePreferenceCard(
                        title = "Period Duration",
                        value =
                            profile.periodLength.toString(),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                Button(
                    onClick = {
                        openEditProfile()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MinePink,
                        contentColor = MineDark
                    )
                ) {

                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null
                    )

                    Spacer(
                        modifier = Modifier.width(8.dp)
                    )

                    Text(
                        text = "Edit Profile",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }


        // =====================================
        // MY HEALTH MENU
        // =====================================

        Text(
            text = "My Health",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )


        // CYCLE HISTORY

        MineMenuCard(
            title = "Cycle History",
            description =
                "View your previous period cycles",
            icon = Icons.Default.DateRange,
            onClick = onCycleHistory
        )


        // HEALTH INSIGHTS

        MineMenuCard(
            title = "Health Insights",
            description =
                "Understand your cycle patterns",
            icon = Icons.Default.BarChart,
            onClick = onHealthInsights
        )


        // REMINDER SETTINGS

        MineMenuCard(
            title = "Reminder Settings",
            description = if (reminder.isEnabled) {

                if (reminder.daysBefore == 0) {
                    "Enabled for predicted period day"
                } else {
                    "Enabled ${reminder.daysBefore} day(s) before period"
                }

            } else {

                "Manage your period notifications"
            },
            icon = Icons.Default.Notifications,
            onClick = onReminderSettings
        )


        // SAVED ARTICLES

        MineMenuCard(
            title = "Saved Articles",
            description =
                "Revisit your bookmarked health articles",
            icon = Icons.Default.Bookmark,
            onClick = onSavedArticles
        )


        // FAVOURITE CLINICS

        MineMenuCard(
            title = "Favourite Clinics",
            description = "Access your saved care locations",
            icon = Icons.Default.LocationOn,
            onClick = onFavouriteClinics
        )


        // =====================================
        // ABOUT LUNACYCLE
        // =====================================

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MineCard
            )
        ) {

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                Row(
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.Favorite,
                        contentDescription = null,
                        tint = MinePink,
                        modifier =
                            Modifier.size(26.dp)
                    )

                    Spacer(
                        modifier = Modifier.width(10.dp)
                    )

                    Text(
                        text = "About LunaCycle",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                Text(
                    text =
                        "LunaCycle helps you track your menstrual cycle, record symptoms and build healthy self-care habits.",
                    color = MineText,
                    fontSize = 13.sp
                )

                Spacer(
                    modifier = Modifier.height(14.dp)
                )

                HorizontalDivider(
                    color = MineText.copy(
                        alpha = 0.3f
                    )
                )

                Spacer(
                    modifier = Modifier.height(14.dp)
                )
            }
        }


        // =====================================
        // LOCAL DATA INFORMATION
        // =====================================

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Icon(
                imageVector = Icons.Default.Storage,
                contentDescription = null,
                tint = MineText,
                modifier = Modifier.size(22.dp)
            )

            Spacer(
                modifier = Modifier.width(10.dp)
            )

            Text(
                text =
                    "Your cycle records are stored in a local database on your device.",
                color = MineText,
                fontSize = 12.sp,
                modifier = Modifier.weight(1f)
            )
        }
        OutlinedButton(
            onClick = {
                showLogoutDialog = true
            },

            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),

            shape = RoundedCornerShape(16.dp),

            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Color.White
            ),

            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                MinePink
            )
        ) {

            Icon(
                imageVector = Icons.Default.Logout,
                contentDescription = null
            )

            Spacer(Modifier.width(8.dp))

            Text(
                text = "Logout",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            text = "LunaCycle • Version 2.0",
            color = MineText,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )
    }


    // =====================================
    // EDIT PROFILE DIALOG
    // =====================================
    if (showLogoutDialog) {

        AlertDialog(

            onDismissRequest = {
                showLogoutDialog = false
            },

            containerColor = MineLight,

            title = {

                Text(
                    text = "Logout?",
                    color = MineDark,
                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Text(
                    text = "Are you sure you want to log out of LunaCycle?",
                    color = MineDark
                )
            },

            confirmButton = {

                Button(

                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },

                    colors = ButtonDefaults.buttonColors(
                        containerColor = MineBerry,
                        contentColor = Color.White
                    )
                ) {

                    Text("Logout")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showLogoutDialog = false
                    }
                ) {

                    Text(
                        text = "Cancel",
                        color = MineBerry
                    )
                }
            }
        )
    }
    if (showEditProfile) {

        val cycleValue =
            editedCycleLength.toIntOrNull()

        val periodValue =
            editedPeriodLength.toIntOrNull()

        val isNameValid =
            editedName.trim().isNotEmpty()

        val isCycleValid =
            cycleValue != null &&
                    cycleValue in 15..60

        val isPeriodValid =
            periodValue != null &&
                    periodValue in 1..30 &&
                    cycleValue != null &&
                    periodValue < cycleValue

        val isFormValid =
            isNameValid &&
                    isCycleValid &&
                    isPeriodValid

        AlertDialog(
            onDismissRequest = {
                showEditProfile = false
            },
            containerColor = MineLight,

            title = {

                Text(
                    text = "Edit Profile",
                    color = MineDark,
                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(
                            rememberScrollState()
                        ),
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    // USER NAME

                    OutlinedTextField(
                        value = editedName,
                        onValueChange = {
                            editedName = it.take(50)
                        },
                        label = {
                            Text("Your name")
                        },
                        singleLine = true,
                        isError = !isNameValid,
                        modifier =
                            Modifier.fillMaxWidth(),
                        colors = mineTextFieldColors()
                    )


                    // CYCLE LENGTH

                    OutlinedTextField(
                        value = editedCycleLength,
                        onValueChange = {

                            editedCycleLength =
                                it.filter { char ->
                                    char.isDigit()
                                }.take(2)
                        },
                        label = {
                            Text("Cycle length (days)")
                        },
                        keyboardOptions =
                            KeyboardOptions(
                                keyboardType =
                                    KeyboardType.Number
                            ),
                        singleLine = true,
                        isError = !isCycleValid,
                        modifier =
                            Modifier.fillMaxWidth(),
                        supportingText = {

                            Text(
                                text =
                                    "From the start of one period to the start of the next. Enter 15–60 days.",
                                fontSize = 11.sp
                            )
                        },
                        colors = mineTextFieldColors()
                    )


                    // PERIOD DURATION

                    OutlinedTextField(
                        value = editedPeriodLength,
                        onValueChange = {

                            editedPeriodLength =
                                it.filter { char ->
                                    char.isDigit()
                                }.take(2)
                        },
                        label = {
                            Text("Period duration (days)")
                        },
                        keyboardOptions =
                            KeyboardOptions(
                                keyboardType =
                                    KeyboardType.Number
                            ),
                        singleLine = true,
                        isError = !isPeriodValid,
                        modifier =
                            Modifier.fillMaxWidth(),
                        supportingText = {

                            Text(
                                text =
                                    "Expected bleeding duration. Enter 1–30 days, shorter than your cycle length.",
                                fontSize = 11.sp
                            )
                        },
                        colors = mineTextFieldColors()
                    )

                    Text(
                        text =
                            "These preferences are used to estimate your next period. Actual period dates can be recorded in Calendar.",
                        color = MineBerry,
                        fontSize = 12.sp
                    )
                }
            },

            confirmButton = {

                TextButton(
                    enabled = isFormValid,
                    onClick = {

                        viewModel.updateProfile(
                            name = editedName.trim(),
                            cycleLength =
                                editedCycleLength.toInt(),
                            periodLength =
                                editedPeriodLength.toInt()
                        )

                        showEditProfile = false
                    }
                ) {

                    Text(
                        text = "Save Changes",
                        color = if (isFormValid) {
                            MineBerry
                        } else {
                            MineBerry.copy(
                                alpha = 0.4f
                            )
                        },
                        fontWeight =
                            FontWeight.Bold
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showEditProfile = false
                    }
                ) {

                    Text(
                        text = "Cancel",
                        color = MineBerry
                    )
                }
            }
        )
    }
}


// =====================================
// CYCLE PREFERENCE CARD
// =====================================

@Composable
private fun MinePreferenceCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier
            .background(
                MineBerry,
                RoundedCornerShape(16.dp)
            )
            .padding(14.dp),
        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        Text(
            text = title,
            color = MineText,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        Text(
            text = value,
            color = Color.White,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "days",
            color = MineText,
            fontSize = 12.sp
        )
    }
}


// =====================================
// REUSABLE MENU CARD
// =====================================

@Composable
private fun MineMenuCard(
    title: String,
    description: String,
    icon: ImageVector,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onClick()
            },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MineLight
        )
    ) {

        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        MineText,
                        RoundedCornerShape(14.dp)
                    ),
                contentAlignment =
                    Alignment.Center
            ) {

                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MineBerry,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(
                modifier = Modifier.width(12.dp)
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = title,
                    color = MineDark,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                Text(
                    text = description,
                    color = MineBerry,
                    fontSize = 12.sp
                )
            }

            Icon(
                imageVector =
                    Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MineBerry
            )
        }
    }
}


// =====================================
// TEXT FIELD COLORS
// =====================================

@Composable
private fun mineTextFieldColors() =
    OutlinedTextFieldDefaults.colors(
        focusedTextColor = MineDark,
        unfocusedTextColor = MineDark,
        focusedBorderColor = MineBerry,
        unfocusedBorderColor =
            MineBerry.copy(alpha = 0.5f),
        focusedLabelColor = MineBerry,
        unfocusedLabelColor = MineBerry,
        cursorColor = MineBerry
    )
