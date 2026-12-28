
package com.example.a216645_rimaniza_lab1

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

private val HistoryBerry = Color(0xFF8A3158)
private val HistoryCard = Color(0xFFA94770)
private val HistoryPink = Color(0xFFFF8DB5)
private val HistoryLight = Color(0xFFFFE8F0)
private val HistoryText = Color(0xFFFFD5E3)
private val HistoryDark = Color(0xFF581838)

@Composable
fun CycleHistoryScreen(
    viewModel: CycleViewModel,
    onBack: () -> Unit
) {

    // =====================================
    // OBSERVE ROOM DATA
    // =====================================

    val cycleHistory by
    viewModel.cycleHistory
        .collectAsStateWithLifecycle()

    val cycles = remember(cycleHistory) {
        cycleHistory.sortedByDescending {
            it.startDate
        }
    }

    val today = LocalDate.now()

    val completedCycles = cycles.filter {
        it.endDate.isBefore(today)
    }

    val totalPeriods = cycles.size

    val averageDuration =
        if (completedCycles.isEmpty()) {

            null

        } else {

            completedCycles.map {
                it.duration
            }.average()
        }

    val cycleLengths = cycles
        .zipWithNext { current, previous ->

            ChronoUnit.DAYS.between(
                previous.startDate,
                current.startDate
            ).toDouble()
        }

    val averageCycleLength =
        if (cycleLengths.isEmpty()) {

            null

        } else {

            cycleLengths.average()
        }

    val latestPeriod =
        cycles.firstOrNull()?.startDate

    val shortFormatter =
        DateTimeFormatter.ofPattern(
            "d MMM",
            Locale.ENGLISH
        )

    val longestDuration =
        cycles.maxOfOrNull {
            it.duration
        } ?: 1


    // =====================================
    // MAIN SCREEN
    // =====================================

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HistoryBerry)
            .padding(16.dp)
    ) {

        // HEADER

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            IconButton(
                onClick = onBack
            ) {

                Icon(
                    imageVector =
                        Icons.Default.ArrowBack,
                    contentDescription = "Go back",
                    tint = Color.White
                )
            }

            Text(
                text = "Cycle History",
                color = Color.White,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(
            modifier = Modifier.height(6.dp)
        )

        Text(
            text =
                "Understand your previous period cycles.",
            color = HistoryText,
            fontSize = 13.sp
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )


        // =====================================
        // SCROLLABLE CONTENT
        // =====================================

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement =
                Arrangement.spacedBy(14.dp),
            contentPadding =
                PaddingValues(bottom = 16.dp)
        ) {

            // =====================================
            // CYCLE SUMMARY
            // =====================================

            item {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = HistoryCard
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        Text(
                            text = "Your Cycle Summary",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Row(
                            modifier =
                                Modifier.fillMaxWidth(),
                            horizontalArrangement =
                                Arrangement.spacedBy(10.dp)
                        ) {

                            HistorySummaryCard(
                                title = "Recorded Periods",
                                value = totalPeriods.toString(),
                                unit = "records",
                                modifier = Modifier.weight(1f)
                            )

                            HistorySummaryCard(
                                title = "Average Duration",
                                value = averageDuration?.let {

                                    String.format(
                                        Locale.ENGLISH,
                                        "%.1f",
                                        it
                                    )

                                } ?: "—",
                                unit = "days",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier =
                                Modifier.fillMaxWidth(),
                            horizontalArrangement =
                                Arrangement.spacedBy(10.dp)
                        ) {

                            HistorySummaryCard(
                                title = "Average Cycle",
                                value = averageCycleLength?.let {

                                    String.format(
                                        Locale.ENGLISH,
                                        "%.1f",
                                        it
                                    )

                                } ?: "—",
                                unit = "days",
                                modifier = Modifier.weight(1f)
                            )

                            HistorySummaryCard(
                                title = "Latest Period",
                                value = latestPeriod?.format(
                                    shortFormatter
                                ) ?: "—",
                                unit = latestPeriod
                                    ?.year
                                    ?.toString()
                                    ?: "No records",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }


            // SECTION TITLE

            item {

                Text(
                    text = "Period Records",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }


            // =====================================
            // EMPTY STATE
            // =====================================

            if (cycles.isEmpty()) {

                item {

                    Card(
                        modifier =
                            Modifier.fillMaxWidth(),
                        shape =
                            RoundedCornerShape(22.dp),
                        colors =
                            CardDefaults.cardColors(
                                containerColor =
                                    HistoryLight
                            )
                    ) {

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {

                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .background(
                                        HistoryText,
                                        CircleShape
                                    ),
                                contentAlignment =
                                    Alignment.Center
                            ) {

                                Icon(
                                    imageVector =
                                        Icons.Default.DateRange,
                                    contentDescription = null,
                                    tint = HistoryBerry,
                                    modifier =
                                        Modifier.size(42.dp)
                                )
                            }

                            Spacer(
                                modifier =
                                    Modifier.height(16.dp)
                            )

                            Text(
                                text = "No Period Records Yet",
                                color = HistoryDark,
                                fontSize = 18.sp,
                                fontWeight =
                                    FontWeight.Bold,
                                textAlign =
                                    TextAlign.Center
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(8.dp)
                            )

                            Text(
                                text =
                                    "Start marking your period dates in Calendar to build your cycle history.",
                                color = HistoryBerry,
                                fontSize = 13.sp,
                                textAlign =
                                    TextAlign.Center
                            )
                        }
                    }
                }

            } else {


                // =====================================
                // PERIOD RECORDS
                // =====================================

                itemsIndexed(
                    items = cycles,
                    key = { _, cycle ->
                        cycle.startDate.toString()
                    }
                ) { index, cycle ->

                    val previousCycle =
                        cycles.getOrNull(index + 1)

                    val cycleLength =
                        previousCycle?.let {

                            ChronoUnit.DAYS.between(
                                it.startDate,
                                cycle.startDate
                            ).toInt()
                        }

                    HistoryPeriodCard(
                        cycle = cycle,
                        cycleLength = cycleLength,
                        isLatest = index == 0,
                        isOngoing =
                            cycle.endDate == today,
                        longestDuration =
                            longestDuration
                    )
                }
            }


            // =====================================
            // INFORMATION CARD
            // =====================================

            item {

                Card(
                    modifier =
                        Modifier.fillMaxWidth(),
                    shape =
                        RoundedCornerShape(18.dp),
                    colors =
                        CardDefaults.cardColors(
                            containerColor =
                                HistoryCard
                        )
                ) {

                    Row(
                        modifier =
                            Modifier.padding(14.dp),
                        verticalAlignment =
                            Alignment.Top
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.Info,
                            contentDescription = null,
                            tint = HistoryText,
                            modifier =
                                Modifier.size(24.dp)
                        )

                        Spacer(
                            modifier =
                                Modifier.width(10.dp)
                        )

                        Column {

                            Text(
                                text =
                                    "Understanding Your Records",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight =
                                    FontWeight.Bold
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(6.dp)
                            )

                            Text(
                                text =
                                    "Period duration is calculated from consecutive recorded period dates. Cycle length is measured from the start of one period to the start of the next.",
                                color = HistoryText,
                                fontSize = 12.sp
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(8.dp)
                            )

                            Text(
                                text =
                                    "Missing dates may affect your records and averages.",
                                color = HistoryText,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            item {

                Text(
                    text =
                        "Your history is based on your recorded dates, not predicted dates.",
                    color = HistoryText,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier =
                        Modifier.fillMaxWidth()
                )
            }
        }
    }
}


// =====================================
// SUMMARY CARD COMPONENT
// =====================================

@Composable
private fun HistorySummaryCard(
    title: String,
    value: String,
    unit: String,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier
            .background(
                HistoryBerry,
                RoundedCornerShape(16.dp)
            )
            .padding(12.dp),
        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        Text(
            text = title,
            color = HistoryText,
            fontSize = 11.sp,
            textAlign = TextAlign.Center
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        Text(
            text = value,
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(
            modifier = Modifier.height(3.dp)
        )

        Text(
            text = unit,
            color = HistoryText,
            fontSize = 11.sp,
            textAlign = TextAlign.Center
        )
    }
}


// =====================================
// PERIOD RECORD CARD COMPONENT
// =====================================

@Composable
private fun HistoryPeriodCard(
    cycle: PeriodCycle,
    cycleLength: Int?,
    isLatest: Boolean,
    isOngoing: Boolean,
    longestDuration: Int
) {

    val monthFormatter =
        DateTimeFormatter.ofPattern(
            "MMMM yyyy",
            Locale.ENGLISH
        )

    val dateFormatter =
        DateTimeFormatter.ofPattern(
            "d MMM yyyy",
            Locale.ENGLISH
        )

    val durationProgress =
        (
                cycle.duration.toFloat() /
                        longestDuration.coerceAtLeast(1)
                ).coerceIn(0f, 1f)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = HistoryLight
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            // MONTH AND STATUS

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Icon(
                    imageVector =
                        Icons.Default.DateRange,
                    contentDescription = null,
                    tint = HistoryBerry,
                    modifier = Modifier.size(24.dp)
                )

                Spacer(
                    modifier = Modifier.width(8.dp)
                )

                Text(
                    text = cycle.startDate.format(
                        monthFormatter
                    ),
                    color = HistoryDark,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                if (isLatest) {

                    Box(
                        modifier = Modifier
                            .background(
                                HistoryText,
                                RoundedCornerShape(8.dp)
                            )
                            .padding(
                                horizontal = 10.dp,
                                vertical = 5.dp
                            )
                    ) {

                        Text(
                            text = "Latest",
                            color = HistoryBerry,
                            fontSize = 11.sp,
                            fontWeight =
                                FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            HorizontalDivider(
                color = HistoryBerry.copy(
                    alpha = 0.2f
                )
            )

            Spacer(
                modifier = Modifier.height(14.dp)
            )


            // START AND END DATE

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = "Start Date",
                        color = HistoryBerry,
                        fontSize = 12.sp
                    )

                    Spacer(
                        modifier =
                            Modifier.height(5.dp)
                    )

                    Text(
                        text = cycle.startDate.format(
                            dateFormatter
                        ),
                        color = HistoryDark,
                        fontSize = 15.sp,
                        fontWeight =
                            FontWeight.SemiBold
                    )
                }

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = if (isOngoing) {
                            "Last Recorded Date"
                        } else {
                            "End Date"
                        },
                        color = HistoryBerry,
                        fontSize = 12.sp
                    )

                    Spacer(
                        modifier =
                            Modifier.height(5.dp)
                    )

                    Text(
                        text = cycle.endDate.format(
                            dateFormatter
                        ),
                        color = HistoryDark,
                        fontSize = 15.sp,
                        fontWeight =
                            FontWeight.SemiBold
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(18.dp)
            )


            // PERIOD DURATION

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = "Period Duration",
                    color = HistoryBerry,
                    fontSize = 13.sp,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = "${cycle.duration} day(s)",
                    color = HistoryDark,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            LinearProgressIndicator(
                progress = { durationProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp),
                color = HistoryCard,
                trackColor = HistoryText
            )

            if (isOngoing) {

                Spacer(
                    modifier = Modifier.height(6.dp)
                )

                Text(
                    text = "Recorded duration so far",
                    color = HistoryBerry,
                    fontSize = 11.sp
                )
            }

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            HorizontalDivider(
                color = HistoryBerry.copy(
                    alpha = 0.2f
                )
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )


            // CYCLE LENGTH

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = "Cycle Length",
                    color = HistoryBerry,
                    fontSize = 13.sp,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = cycleLength?.let {
                        "$it days"
                    } ?: "Not available",
                    color = HistoryDark,
                    fontSize = 14.sp,
                    fontWeight =
                        FontWeight.SemiBold
                )
            }

            if (cycleLength == null) {

                Spacer(
                    modifier = Modifier.height(6.dp)
                )

                Text(
                    text =
                        "An earlier period record is needed to calculate cycle length.",
                    color = HistoryBerry,
                    fontSize = 11.sp
                )
            }
        }
    }
}
