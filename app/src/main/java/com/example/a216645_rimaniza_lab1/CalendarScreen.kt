
package com.example.a216645_rimaniza_lab1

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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

private val CalendarBerry = Color(0xFF8A3158)
private val CalendarCard = Color(0xFFA94770)
private val CalendarPink = Color(0xFFFF8DB5)
private val CalendarLight = Color(0xFFFFE8F0)
private val CalendarText = Color(0xFFFFD5E3)
private val CalendarDark = Color(0xFF581838)

@Composable
fun CalendarScreen(
    viewModel: CycleViewModel,
    onAddSymptom: (String) -> Unit
) {

    // =====================================
    // OBSERVE ROOM DATA
    // =====================================

    val periodDates by
    viewModel.periodDates.collectAsStateWithLifecycle()

    val logs by
    viewModel.logs.collectAsStateWithLifecycle()

    val profile by
    viewModel.profile.collectAsStateWithLifecycle()

    val predictedPeriod by
    viewModel.nextPredictedPeriod.collectAsStateWithLifecycle()

    val today = LocalDate.now()

    var selectedDateString by rememberSaveable {
        mutableStateOf(today.toString())
    }

    var displayedMonthString by rememberSaveable {
        mutableStateOf(
            YearMonth.from(today).toString()
        )
    }

    var isEditingPeriod by rememberSaveable {
        mutableStateOf(false)
    }

    val selectedDate =
        LocalDate.parse(selectedDateString)

    val displayedMonth =
        YearMonth.parse(displayedMonthString)

    val monthFormatter =
        DateTimeFormatter.ofPattern(
            "MMMM yyyy",
            Locale.ENGLISH
        )

    val dateFormatter =
        DateTimeFormatter.ofPattern(
            "d MMMM yyyy",
            Locale.ENGLISH
        )

    val selectedSymptoms = logs.filter {
        it.date == selectedDateString
    }

    val symptomDates = remember(logs) {
        logs.map { it.date }.toSet()
    }

    val selectedPeriodDay = remember(
        selectedDateString,
        periodDates
    ) {

        if (!periodDates.contains(selectedDateString)) {

            null

        } else {

            var start = selectedDate

            while (
                periodDates.contains(
                    start.minusDays(1).toString()
                )
            ) {
                start = start.minusDays(1)
            }

            ChronoUnit.DAYS.between(
                start,
                selectedDate
            ).toInt() + 1
        }
    }


    // =====================================
    // GENERATE MONTHLY CALENDAR
    // =====================================

    val firstDayOfMonth =
        displayedMonth.atDay(1)

    val emptyDays =
        firstDayOfMonth.dayOfWeek.value - 1

    val totalDays =
        displayedMonth.lengthOfMonth()

    val calendarDays = mutableListOf<LocalDate?>()

    repeat(emptyDays) {
        calendarDays.add(null)
    }

    for (day in 1..totalDays) {
        calendarDays.add(
            displayedMonth.atDay(day)
        )
    }

    while (calendarDays.size % 7 != 0) {
        calendarDays.add(null)
    }

    val calendarWeeks =
        calendarDays.chunked(7)

    val dayLabels = listOf(
        "M", "T", "W", "T", "F", "S", "S"
    )


    // =====================================
    // MAIN SCREEN
    // =====================================

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CalendarBerry)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        // HEADER

        Text(
            text = "Calendar",
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Track your cycle and symptoms.",
            color = CalendarText,
            fontSize = 13.sp
        )


        // =====================================
        // MONTHLY CALENDAR CARD
        // =====================================

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = CalendarCard
            )
        ) {

            Column(
                modifier = Modifier.padding(12.dp)
            ) {

                // MONTH NAVIGATION

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    IconButton(
                        onClick = {

                            displayedMonthString =
                                displayedMonth
                                    .minusMonths(1)
                                    .toString()
                        }
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.ChevronLeft,
                            contentDescription =
                                "Previous month",
                            tint = Color.White
                        )
                    }

                    Text(
                        text = displayedMonth.format(
                            monthFormatter
                        ),
                        color = Color.White,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(
                        onClick = {

                            displayedMonthString =
                                displayedMonth
                                    .plusMonths(1)
                                    .toString()
                        }
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.ChevronRight,
                            contentDescription =
                                "Next month",
                            tint = Color.White
                        )
                    }
                }

                TextButton(
                    onClick = {

                        selectedDateString =
                            today.toString()

                        displayedMonthString =
                            YearMonth.from(today)
                                .toString()
                    },
                    modifier = Modifier.align(
                        Alignment.CenterHorizontally
                    )
                ) {

                    Text(
                        text = "Jump to Today",
                        color = CalendarText,
                        fontSize = 12.sp
                    )
                }


                // WEEKDAY LABELS

                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    dayLabels.forEach { label ->

                        Text(
                            text = label,
                            color = CalendarText,
                            fontSize = 12.sp,
                            fontWeight =
                                FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(
                    modifier = Modifier.height(8.dp)
                )


                // CALENDAR DATE CELLS

                calendarWeeks.forEach { week ->

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement =
                            Arrangement.SpaceEvenly
                    ) {

                        week.forEach { date ->

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
                                contentAlignment =
                                    Alignment.Center
                            ) {

                                if (date != null) {

                                    val dateString =
                                        date.toString()

                                    val isSelected =
                                        date == selectedDate

                                    val isPeriod =
                                        periodDates.contains(
                                            dateString
                                        )

                                    val isToday =
                                        date == today

                                    val hasSymptoms =
                                        symptomDates.contains(
                                            dateString
                                        )

                                    val isFuture =
                                        date.isAfter(today)

                                    val isPredicted =
                                        predictedPeriod?.let {
                                                start ->

                                            val end =
                                                start.plusDays(
                                                    profile
                                                        .periodLength
                                                        .toLong() - 1
                                                )

                                            !date.isBefore(start) &&
                                                    !date.isAfter(end) &&
                                                    !date.isBefore(today)

                                        } ?: false

                                    val cellColor = when {

                                        isPeriod ->
                                            CalendarPink

                                        isPredicted ->
                                            CalendarLight

                                        else ->
                                            Color.Transparent
                                    }

                                    val textColor = when {

                                        isPeriod ||
                                                isPredicted ->
                                            CalendarDark

                                        isFuture ->
                                            CalendarText

                                        else ->
                                            Color.White
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .background(
                                                color = cellColor,
                                                shape = CircleShape
                                            )
                                            .then(
                                                when {

                                                    isSelected ->
                                                        Modifier.border(
                                                            2.dp,
                                                            Color.White,
                                                            CircleShape
                                                        )

                                                    isToday ->
                                                        Modifier.border(
                                                            1.dp,
                                                            CalendarPink,
                                                            CircleShape
                                                        )

                                                    else ->
                                                        Modifier
                                                }
                                            )
                                            .clickable {

                                                selectedDateString =
                                                    dateString

                                                if (
                                                    isEditingPeriod &&
                                                    !isFuture
                                                ) {

                                                    viewModel
                                                        .togglePeriodDate(
                                                            dateString
                                                        )
                                                }
                                            },
                                        contentAlignment =
                                            Alignment.Center
                                    ) {

                                        Text(
                                            text =
                                                date.dayOfMonth
                                                    .toString(),
                                            color = textColor,
                                            fontSize = 14.sp,
                                            fontWeight =
                                                if (
                                                    isSelected ||
                                                    isToday
                                                ) {
                                                    FontWeight.Bold
                                                } else {
                                                    FontWeight.Normal
                                                }
                                        )

                                        if (hasSymptoms) {

                                            Box(
                                                modifier = Modifier
                                                    .align(
                                                        Alignment.BottomCenter
                                                    )
                                                    .padding(
                                                        bottom = 3.dp
                                                    )
                                                    .size(4.dp)
                                                    .background(
                                                        CalendarDark,
                                                        CircleShape
                                                    )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(
                    modifier = Modifier.height(14.dp)
                )


                // CALENDAR LEGEND

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.SpaceEvenly,
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    CalendarLegend(
                        color = CalendarPink,
                        label = "Period"
                    )

                    CalendarLegend(
                        color = CalendarLight,
                        label = "Predicted"
                    )

                    CalendarLegend(
                        color = CalendarDark,
                        label = "Symptom"
                    )
                }
            }
        }


        // =====================================
        // EDIT PERIOD DATES BUTTON
        // =====================================

        OutlinedButton(
            onClick = {

                isEditingPeriod = !isEditingPeriod

            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                CalendarText
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = if (isEditingPeriod) {
                    CalendarPink
                } else {
                    Color.Transparent
                },
                contentColor = if (isEditingPeriod) {
                    CalendarDark
                } else {
                    Color.White
                }
            )
        ) {

            Icon(
                imageVector = if (isEditingPeriod) {
                    Icons.Default.Check
                } else {
                    Icons.Default.Edit
                },
                contentDescription = null
            )

            Spacer(
                modifier = Modifier.width(8.dp)
            )

            Text(
                text = if (isEditingPeriod) {
                    "Done Editing"
                } else {
                    "Edit Period Dates"
                },
                fontWeight = FontWeight.SemiBold
            )
        }

        if (isEditingPeriod) {

            Text(
                text = "Tap a date to mark or unmark your period. Future dates cannot be marked.",
                color = CalendarText,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }


        // =====================================
        // ADD SYMPTOM BUTTON
        // =====================================

        Button(
            onClick = {

                onAddSymptom(selectedDateString)

            },
            enabled = !selectedDate.isAfter(today) &&
                    !isEditingPeriod,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CalendarPink,
                contentColor = CalendarDark,
                disabledContainerColor =
                    CalendarCard.copy(alpha = 0.6f),
                disabledContentColor = CalendarText
            )
        ) {

            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null
            )

            Spacer(
                modifier = Modifier.width(8.dp)
            )

            Text(
                text = "Add Symptom",
                fontWeight = FontWeight.Bold
            )
        }


        // =====================================
        // SINGLE SELECTED DATE CARD
        // =====================================

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = CalendarLight
            )
        ) {

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                Text(
                    text = selectedDate.format(
                        dateFormatter
                    ),
                    color = CalendarDark,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(5.dp)
                )

                Text(
                    text = when {

                        selectedPeriodDay != null ->
                            "Period Day $selectedPeriodDay"

                        selectedDate.isAfter(today) ->
                            "Future date"

                        else ->
                            "No period recorded"
                    },
                    color = CalendarBerry,
                    fontSize = 13.sp
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                HorizontalDivider(
                    color = CalendarBerry.copy(
                        alpha = 0.2f
                    )
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                Text(
                    text = "Symptoms",
                    color = CalendarDark,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                if (selectedSymptoms.isEmpty()) {

                    Text(
                        text = "No symptoms recorded.",
                        color = CalendarBerry,
                        fontSize = 13.sp
                    )

                } else {

                    selectedSymptoms.forEach { symptom ->

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                        ) {

                            Row(
                                modifier =
                                    Modifier.fillMaxWidth(),
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Text(
                                    text = symptom.symptom,
                                    color = CalendarDark,
                                    fontSize = 14.sp,
                                    fontWeight =
                                        FontWeight.Medium,
                                    modifier =
                                        Modifier.weight(1f)
                                )

                                Row {

                                    repeat(4) { index ->

                                        Icon(
                                            imageVector =
                                                Icons.Default.Star,
                                            contentDescription =
                                                null,
                                            tint = if (
                                                index <
                                                symptom.severity
                                            ) {
                                                CalendarBerry
                                            } else {
                                                CalendarBerry.copy(
                                                    alpha = 0.2f
                                                )
                                            },
                                            modifier =
                                                Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            if (symptom.notes.isNotBlank()) {

                                Spacer(
                                    modifier =
                                        Modifier.height(4.dp)
                                )

                                Text(
                                    text = symptom.notes,
                                    color = CalendarBerry,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(
            modifier = Modifier.height(8.dp)
        )
    }
}


// =====================================
// CALENDAR LEGEND COMPONENT
// =====================================

@Composable
private fun CalendarLegend(
    color: Color,
    label: String
) {

    Row(
        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(9.dp)
                .background(
                    color = color,
                    shape = CircleShape
                )
        )

        Spacer(
            modifier = Modifier.width(5.dp)
        )

        Text(
            text = label,
            color = Color.White,
            fontSize = 10.sp
        )
    }
}
