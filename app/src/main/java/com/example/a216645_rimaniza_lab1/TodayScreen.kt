
package com.example.a216645_rimaniza_lab1

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.LocalDate
import java.time.DayOfWeek
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters
import java.util.Locale

private val TodayBerry = Color(0xFF8A3158)
private val TodayCard = Color(0xFFA94770)
private val TodayPink = Color(0xFFFF8DB5)
private val TodayLight = Color(0xFFFFE8F0)
private val TodayText = Color(0xFFFFD5E3)
private val TodayDark = Color(0xFF581838)

@Composable
fun TodayScreen(
    viewModel: CycleViewModel,
    onAddSymptom: () -> Unit,
    onCalendar: () -> Unit,
    onMine: () -> Unit
) {

    // =====================================
    // OBSERVE ROOM DATA
    // =====================================

    val periodDates by
    viewModel.periodDates.collectAsStateWithLifecycle()

    val profile by
    viewModel.profile.collectAsStateWithLifecycle()

    val predictedPeriod by
    viewModel.nextPredictedPeriod.collectAsStateWithLifecycle()

    val logs by
    viewModel.logs.collectAsStateWithLifecycle()

    val today = LocalDate.now()

    val dateFormatter = DateTimeFormatter.ofPattern(
        "EEEE, d MMMM",
        Locale.ENGLISH
    )

    val shortFormatter = DateTimeFormatter.ofPattern(
        "d MMMM",
        Locale.ENGLISH
    )

    val periodDay = remember(periodDates, today) {

        if (!periodDates.contains(today.toString())) {

            null

        } else {

            var start = today

            while (
                periodDates.contains(
                    start.minusDays(1).toString()
                )
            ) {
                start = start.minusDays(1)
            }

            ChronoUnit.DAYS.between(
                start,
                today
            ).toInt() + 1
        }
    }

    val daysUntilPeriod = predictedPeriod?.let {

        ChronoUnit.DAYS.between(today, it)

    }

    val todaySymptoms = logs.filter {
        it.date == today.toString()
    }

    val weekStart = today.with(
        TemporalAdjusters.previousOrSame(
            DayOfWeek.MONDAY
        )
    )

    val weekDates = (0..6).map {
        weekStart.plusDays(it.toLong())
    }

    val dayLabels = listOf(
        "M", "T", "W", "T", "F", "S", "S"
    )


    // =====================================
    // MAIN SCREEN
    // =====================================

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TodayBerry)
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // HEADER

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = "LunaCycle",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Your cycle, your journey.",
                    color = TodayText,
                    fontSize = 12.sp
                )
            }

            IconButton(
                onClick = onMine
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Profile settings",
                    tint = Color.White
                )
            }
        }


        // GREETING

        Column {

            Text(
                text = "Hello, ${profile.userName}!",
                color = Color.White,
                fontSize = 21.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = today.format(dateFormatter),
                color = TodayText,
                fontSize = 14.sp
            )
        }


        // =====================================
        // CURRENT PERIOD STATUS
        // =====================================

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = TodayCard
            )
        ) {

            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = "CURRENT STATUS",
                            color = TodayText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )

                        Spacer(
                            modifier = Modifier.height(8.dp)
                        )

                        Text(
                            text = when {

                                periodDay != null ->
                                    "Period Day $periodDay"

                                periodDates.isEmpty() ->
                                    "Start Tracking"

                                else ->
                                    "No Period Today"
                            },
                            color = Color.White,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(
                            modifier = Modifier.height(6.dp)
                        )

                        Text(
                            text = when {

                                periodDay != null ->
                                    "Take your time and be kind to yourself."

                                periodDates.isEmpty() ->
                                    "Record your period to begin tracking."

                                else ->
                                    "Keep track of how you feel today."
                            },
                            color = TodayLight,
                            fontSize = 13.sp
                        )
                    }

                    Image(
                        painter = painterResource(
                            id = R.drawable.corgi
                        ),
                        contentDescription = "LunaCycle corgi",
                        modifier = Modifier.size(100.dp)
                    )
                }

                Spacer(
                    modifier = Modifier.height(18.dp)
                )

                HorizontalDivider(
                    color = TodayText.copy(alpha = 0.4f)
                )

                Spacer(
                    modifier = Modifier.height(16.dp)
                )


                // NEXT PERIOD PREDICTION

                Text(
                    text = "Next Predicted Period",
                    color = TodayText,
                    fontSize = 13.sp
                )

                Spacer(
                    modifier = Modifier.height(5.dp)
                )

                Text(
                    text = predictedPeriod?.format(
                        shortFormatter
                    ) ?: "Not enough data",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(5.dp)
                )

                Text(
                    text = when {

                        daysUntilPeriod == null ->
                            "Log your period dates to get an estimate."

                        daysUntilPeriod > 0 ->
                            "$daysUntilPeriod days to go"

                        daysUntilPeriod == 0L ->
                            "Expected today"

                        else ->
                            "${-daysUntilPeriod} days past estimated date"
                    },
                    color = TodayLight,
                    fontSize = 14.sp
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                Text(
                    text = "Predictions are estimates and may vary.",
                    color = TodayText,
                    fontSize = 11.sp,
                    fontStyle = FontStyle.Italic
                )
            }
        }


        // =====================================
        // WEEKLY CALENDAR
        // =====================================

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = TodayCard
            )
        ) {

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = "This Week",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )

                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = null,
                        tint = Color.White
                    )
                }

                Spacer(
                    modifier = Modifier.height(18.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    weekDates.forEachIndexed { index, date ->

                        val isPeriod = periodDates.contains(
                            date.toString()
                        )

                        val isToday = date == today

                        val isPredicted = predictedPeriod?.let {
                                start ->

                            val end = start.plusDays(
                                profile.periodLength.toLong() - 1
                            )

                            !date.isBefore(start) &&
                                    !date.isAfter(end) &&
                                    !date.isBefore(today)

                        } ?: false

                        Column(
                            horizontalAlignment =
                                Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(
                                text = dayLabels[index],
                                color = TodayText,
                                fontSize = 12.sp
                            )

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .background(
                                        color = when {

                                            isPeriod ->
                                                TodayPink

                                            isPredicted ->
                                                TodayLight

                                            else ->
                                                TodayBerry
                                        },
                                        shape = CircleShape
                                    )
                                    .then(
                                        if (isToday) {

                                            Modifier.border(
                                                width = 2.dp,
                                                color = Color.White,
                                                shape = CircleShape
                                            )

                                        } else {

                                            Modifier
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {

                                Text(
                                    text = date.dayOfMonth.toString(),
                                    color = if (
                                        isPredicted && !isPeriod
                                    ) {
                                        TodayDark
                                    } else {
                                        Color.White
                                    },
                                    fontSize = 13.sp,
                                    fontWeight = if (isToday) {
                                        FontWeight.Bold
                                    } else {
                                        FontWeight.Normal
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                Row(
                    horizontalArrangement =
                        Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    TodayLegend(
                        color = TodayPink,
                        label = "Period"
                    )

                    TodayLegend(
                        color = TodayLight,
                        label = "Predicted"
                    )
                }

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                TextButton(
                    onClick = onCalendar,
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text(
                        text = "View Calendar",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(
                        modifier = Modifier.width(6.dp)
                    )

                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }
        }


        // =====================================
        // TODAY'S SYMPTOMS
        // =====================================

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = TodayLight
            )
        ) {

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                Text(
                    text = "Today's Symptoms",
                    color = TodayDark,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                Text(
                    text = if (todaySymptoms.isEmpty()) {

                        "How are you feeling today?"

                    } else {

                        "${todaySymptoms.size} symptom(s) recorded today"
                    },
                    color = TodayBerry,
                    fontSize = 13.sp
                )

                if (todaySymptoms.isNotEmpty()) {

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text = todaySymptoms
                            .take(3)
                            .joinToString(", ") {
                                it.symptom
                            } + if (todaySymptoms.size > 3) {
                            " and more"
                        } else {
                            ""
                        },
                        color = TodayDark,
                        fontSize = 13.sp
                    )
                }

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                Button(
                    onClick = onAddSymptom,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TodayBerry,
                        contentColor = Color.White
                    )
                ) {

                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null
                    )

                    Spacer(
                        modifier = Modifier.width(6.dp)
                    )

                    Text(
                        text = if (todaySymptoms.isEmpty()) {
                            "Log Symptoms"
                        } else {
                            "Edit Symptoms"
                        }
                    )
                }
            }
        }

        // DAILY QUOTE

        Text(
            text = "Every cycle is unique, just like you.",
            color = TodayText,
            fontSize = 13.sp,
            fontStyle = FontStyle.Italic,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )
    }
}


// =====================================
// CALENDAR LEGEND COMPONENT
// =====================================

@Composable
private fun TodayLegend(
    color: Color,
    label: String
) {

    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(10.dp)
                .background(
                    color = color,
                    shape = CircleShape
                )
        )

        Spacer(
            modifier = Modifier.width(6.dp)
        )

        Text(
            text = label,
            color = TodayText,
            fontSize = 11.sp
        )
    }
}
