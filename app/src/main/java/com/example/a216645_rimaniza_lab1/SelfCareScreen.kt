
package com.example.a216645_rimaniza_lab1

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val CareBerry = Color(0xFF8A3158)
private val CareCard = Color(0xFFA94770)
private val CarePink = Color(0xFFFF8DB5)
private val CareLight = Color(0xFFFFE8F0)
private val CareText = Color(0xFFFFD5E3)
private val CareDark = Color(0xFF581838)

private data class CareActivity(
    val title: String,
    val description: String,
    val tips: List<String>,
    val icon: ImageVector
)

@Composable
fun SelfCareScreen(
    viewModel: CycleViewModel,
    onNearbyCare: () -> Unit,
    onCommunity: () -> Unit,
    onHealthLibrary: () -> Unit
) {

    // =====================================
    // OBSERVE ROOM DATA
    // =====================================

    val selfCareRecords by
    viewModel.selfCareProgress
        .collectAsStateWithLifecycle()

    val today = LocalDate.now()

    val todayString = today.toString()

    val formattedDate = today.format(
        DateTimeFormatter.ofPattern(
            "EEEE, d MMMM",
            Locale.ENGLISH
        )
    )

    var showResetDialog by remember {
        mutableStateOf(false)
    }

    val expandedActivities = remember {
        mutableStateMapOf<String, Boolean>()
    }


    // =====================================
    // SELF CARE ACTIVITIES
    // =====================================

    val activities = remember {

        listOf(

            CareActivity(
                title = "Stay Hydrated",
                description =
                    "Keep your body hydrated throughout the day.",
                tips = listOf(
                    "Drink water regularly.",
                    "Keep a water bottle nearby.",
                    "Drink more when active or in hot weather."
                ),
                icon = Icons.Default.WaterDrop
            ),

            CareActivity(
                title = "Get Enough Rest",
                description =
                    "Give your body time to rest and recover.",
                tips = listOf(
                    "Maintain a consistent sleep schedule.",
                    "Aim for sufficient sleep.",
                    "Take short breaks when feeling tired."
                ),
                icon = Icons.Default.Bedtime
            ),

            CareActivity(
                title = "Gentle Movement",
                description =
                    "Move your body at a comfortable pace.",
                tips = listOf(
                    "Try a short walk.",
                    "Practice gentle stretching.",
                    "Rest if movement causes discomfort."
                ),
                icon = Icons.Default.DirectionsWalk
            ),

            CareActivity(
                title = "Eat Balanced Meals",
                description =
                    "Nourish your body with balanced meals.",
                tips = listOf(
                    "Include fruits and vegetables.",
                    "Choose iron-rich foods.",
                    "Eat regular, balanced meals."
                ),
                icon = Icons.Default.Restaurant
            ),

            CareActivity(
                title = "Relax Your Mind",
                description =
                    "Make time for your emotional well-being.",
                tips = listOf(
                    "Practice slow, comfortable breathing.",
                    "Listen to relaxing music.",
                    "Make time for activities you enjoy."
                ),
                icon = Icons.Default.SelfImprovement
            ),

            CareActivity(
                title = "Manage Discomfort",
                description =
                    "Take care of yourself when experiencing discomfort.",
                tips = listOf(
                    "Try a comfortably warm heat pad.",
                    "Rest in a comfortable position.",
                    "Seek medical advice for severe or unusual pain."
                ),
                icon = Icons.Default.Favorite
            )
        )
    }


    // =====================================
    // CALCULATE DAILY PROGRESS
    // =====================================

    val completedActivities = selfCareRecords
        .filter {
            it.date == todayString &&
                    it.isCompleted
        }
        .map {
            it.activity
        }
        .toSet()

    val completedCount = activities.count {
        it.title in completedActivities
    }

    val totalActivities = activities.size

    val progress =
        completedCount.toFloat() /
                totalActivities.toFloat()

    val percentage =
        (progress * 100).toInt()

    val allCompleted =
        completedCount == totalActivities


    // =====================================
    // MAIN SCREEN
    // =====================================

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CareBerry)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement =
            Arrangement.spacedBy(14.dp)
    ) {

        // HEADER

        Text(
            text = "Self Care",
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Small steps towards a healthier you.",
            color = CareText,
            fontSize = 13.sp
        )


        // Project 2: access health resources and community from Self Care.
        ProjectFeatureCard(
            title = "Nearby Care",
            description = "Find clinics, hospitals and pharmacies around you.",
            icon = Icons.Default.LocationOn,
            onClick = onNearbyCare
        )
        ProjectFeatureCard(

            title = "Luna Community",

            description = "Ask questions, share experiences and support each other.",

            icon = Icons.Default.Groups,

            onClick = onCommunity
        )
        ProjectFeatureCard(
            title = "Health Library",
            description = "Explore menstrual health articles from MedlinePlus.",
            icon = Icons.Default.MenuBook,
            onClick = onHealthLibrary
        )

        // =====================================
        // DAILY PROGRESS CARD
        // =====================================

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = CareCard
            )
        ) {

            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = "Today's Progress",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight =
                                FontWeight.SemiBold
                        )

                        Spacer(
                            modifier =
                                Modifier.height(8.dp)
                        )

                        Text(
                            text =
                                "$completedCount / $totalActivities",
                            color = Color.White,
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Activities completed",
                            color = CareText,
                            fontSize = 12.sp
                        )

                        Spacer(
                            modifier =
                                Modifier.height(8.dp)
                        )

                        Text(
                            text = formattedDate,
                            color = CareText,
                            fontSize = 11.sp
                        )
                    }


                    // CIRCULAR PROGRESS

                    Box(
                        modifier = Modifier.size(88.dp),
                        contentAlignment =
                            Alignment.Center
                    ) {

                        CircularProgressIndicator(
                            progress = { progress },
                            modifier =
                                Modifier.fillMaxSize(),
                            color = CarePink,
                            trackColor = CareBerry,
                            strokeWidth = 8.dp
                        )

                        Text(
                            text = "$percentage%",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(
                    modifier = Modifier.height(20.dp)
                )


                // LINEAR PROGRESS

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = CarePink,
                    trackColor = CareBerry
                )

                Spacer(
                    modifier = Modifier.height(14.dp)
                )

                Text(
                    text = when {

                        allCompleted ->
                            "Amazing! You've completed today's checklist."

                        completedCount == 0 ->
                            "Start with one small act of self-care."

                        completedCount < 3 ->
                            "Every small step counts!"

                        else ->
                            "You're doing great. Keep going!"
                    },
                    color = Color.White,
                    fontSize = 13.sp
                )
            }
        }


        // =====================================
        // DAILY ACHIEVEMENT
        // =====================================

        AnimatedVisibility(
            visible = allCompleted
        ) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = CareLight
                )
            ) {

                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .background(
                                CarePink,
                                CircleShape
                            ),
                        contentAlignment =
                            Alignment.Center
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.EmojiEvents,
                            contentDescription =
                                "Daily achievement",
                            tint = CareDark,
                            modifier =
                                Modifier.size(32.dp)
                        )
                    }

                    Spacer(
                        modifier = Modifier.width(14.dp)
                    )

                    Column {

                        Text(
                            text = "Daily Achievement!",
                            color = CareDark,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(
                            modifier =
                                Modifier.height(4.dp)
                        )

                        Text(
                            text =
                                "You made time for yourself today.",
                            color = CareBerry,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }


        // =====================================
        // DAILY CHECKLIST
        // =====================================

        Text(
            text = "Daily Self-Care Checklist",
            color = Color.White,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Tick completed activities and explore helpful tips.",
            color = CareText,
            fontSize = 12.sp
        )

        activities.forEach { activity ->

            val isCompleted =
                activity.title in completedActivities

            val isExpanded =
                expandedActivities[activity.title]
                    ?: false

            CareActivityCard(
                activity = activity,
                isCompleted = isCompleted,
                isExpanded = isExpanded,

                onCheckedChange = { checked ->

                    viewModel.setSelfCareCompleted(
                        date = todayString,
                        activity = activity.title,
                        isCompleted = checked
                    )
                },

                onExpand = {

                    expandedActivities[activity.title] =
                        !isExpanded
                }
            )
        }


        // =====================================
        // RESET DAILY CHECKLIST
        // =====================================

        OutlinedButton(
            onClick = {
                showResetDialog = true
            },
            enabled = completedCount > 0,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                CareText
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Color.White,
                disabledContentColor =
                    CareText.copy(alpha = 0.5f)
            )
        ) {

            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = null
            )

            Spacer(
                modifier = Modifier.width(8.dp)
            )

            Text(
                text = "Reset Today's Checklist",
                fontWeight = FontWeight.Medium
            )
        }


        // FOOTER

        Text(
            text =
                "Taking care of yourself is always worth it.",
            color = CareText,
            fontSize = 13.sp,
            fontStyle = FontStyle.Italic,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        )

        Text(
            text =
                "These are general wellness tips, not medical advice.",
            color = CareText,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )
    }


    // =====================================
    // RESET CONFIRMATION DIALOG
    // =====================================

    if (showResetDialog) {

        AlertDialog(
            onDismissRequest = {
                showResetDialog = false
            },
            containerColor = CareLight,

            title = {

                Text(
                    text = "Reset today's checklist?",
                    color = CareDark,
                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Text(
                    text =
                        "Today's completed activities will be reset. Previous days will not be affected.",
                    color = CareBerry
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        viewModel.resetDailySelfCare(
                            todayString
                        )

                        showResetDialog = false
                    }
                ) {

                    Text(
                        text = "Reset",
                        color = CareBerry,
                        fontWeight =
                            FontWeight.SemiBold
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showResetDialog = false
                    }
                ) {

                    Text(
                        text = "Cancel",
                        color = CareBerry
                    )
                }
            }
        )
    }
}


// =====================================
// REUSABLE SELF CARE ACTIVITY CARD
// =====================================

@Composable
private fun CareActivityCard(
    activity: CareActivity,
    isCompleted: Boolean,
    isExpanded: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onExpand: () -> Unit
) {

    val backgroundColor =
        if (isCompleted) CareLight else CareCard

    val primaryTextColor =
        if (isCompleted) CareDark else Color.White

    val secondaryTextColor =
        if (isCompleted) CareBerry else CareText

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        )
    ) {

        Column(
            modifier = Modifier.padding(12.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(
                            if (isCompleted) {
                                CarePink.copy(
                                    alpha = 0.4f
                                )
                            } else {
                                CareBerry
                            },
                            CircleShape
                        ),
                    contentAlignment =
                        Alignment.Center
                ) {

                    Icon(
                        imageVector = activity.icon,
                        contentDescription = null,
                        tint = primaryTextColor,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(
                    modifier = Modifier.width(10.dp)
                )

                Text(
                    text = activity.title,
                    color = primaryTextColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )

                Checkbox(
                    checked = isCompleted,
                    onCheckedChange = onCheckedChange,
                    colors = CheckboxDefaults.colors(
                        checkedColor = CareBerry,
                        uncheckedColor = Color.White,
                        checkmarkColor = Color.White
                    )
                )

                IconButton(
                    onClick = onExpand,
                    modifier = Modifier.size(40.dp)
                ) {

                    Icon(
                        imageVector = if (isExpanded) {
                            Icons.Default.ExpandLess
                        } else {
                            Icons.Default.ExpandMore
                        },
                        contentDescription =
                            if (isExpanded) {
                                "Hide tips"
                            } else {
                                "Show tips"
                            },
                        tint = primaryTextColor
                    )
                }
            }


            // EXPANDABLE TIPS

            AnimatedVisibility(
                visible = isExpanded
            ) {

                Column {

                    Spacer(
                        modifier =
                            Modifier.height(10.dp)
                    )

                    HorizontalDivider(
                        color = secondaryTextColor.copy(
                            alpha = 0.3f
                        )
                    )

                    Spacer(
                        modifier =
                            Modifier.height(12.dp)
                    )

                    Text(
                        text = activity.description,
                        color = primaryTextColor,
                        fontSize = 13.sp,
                        fontWeight =
                            FontWeight.Medium
                    )

                    Spacer(
                        modifier =
                            Modifier.height(10.dp)
                    )

                    activity.tips.forEach { tip ->

                        Row(
                            modifier = Modifier.padding(
                                vertical = 4.dp
                            ),
                            verticalAlignment =
                                Alignment.Top
                        ) {

                            Text(
                                text = "•",
                                color =
                                    secondaryTextColor,
                                fontSize = 14.sp
                            )

                            Spacer(
                                modifier =
                                    Modifier.width(8.dp)
                            )

                            Text(
                                text = tip,
                                color =
                                    secondaryTextColor,
                                fontSize = 13.sp,
                                modifier =
                                    Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}
