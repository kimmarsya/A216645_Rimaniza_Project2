
package com.example.a216645_rimaniza_lab1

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.Locale

private val InsightBerry = Color(0xFF8A3158)
private val InsightCard = Color(0xFFA94770)
private val InsightPink = Color(0xFFFF8DB5)
private val InsightLight = Color(0xFFFFE8F0)
private val InsightText = Color(0xFFFFD5E3)
private val InsightDark = Color(0xFF581838)

@Composable
fun HealthInsightsScreen(
    viewModel: CycleViewModel,
    onBack: () -> Unit
) {

    // =====================================
    // OBSERVE ROOM DATA
    // =====================================

    val logs by
    viewModel.logs.collectAsStateWithLifecycle()

    val cycleHistory by
    viewModel.cycleHistory
        .collectAsStateWithLifecycle()

    val today = LocalDate.now()


    // =====================================
    // CALCULATE HEALTH STATISTICS
    // =====================================

    val totalSymptoms = logs.size

    val symptomFrequency = remember(logs) {

        logs.groupingBy {
            it.symptom
        }.eachCount()
            .toList()
            .sortedWith(
                compareByDescending<Pair<String, Int>> {
                    it.second
                }.thenBy {
                    it.first
                }
            )
    }

    val mostFrequentSymptom =
        symptomFrequency.firstOrNull()

    val averageSeverity =
        if (logs.isEmpty()) {

            null

        } else {

            logs.map {
                it.severity
            }.average()
        }


    // AVERAGE PERIOD DURATION

    val completedCycles = cycleHistory.filter {
        it.endDate.isBefore(today)
    }

    val averagePeriodDuration =
        if (completedCycles.isEmpty()) {

            null

        } else {

            completedCycles.map {
                it.duration
            }.average()
        }


    // AVERAGE CYCLE LENGTH

    val sortedCycles = cycleHistory.sortedBy {
        it.startDate
    }

    val cycleLengths =
        sortedCycles.zipWithNext {
                previous, current ->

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


    // SEVERITY DISTRIBUTION

    val severityDistribution = remember(logs) {

        (1..4).associateWith { level ->

            logs.count {
                it.severity == level
            }
        }
    }

    val highestFrequency =
        symptomFrequency.maxOfOrNull {
            it.second
        } ?: 1

    var showAllSymptoms by remember {
        mutableStateOf(false)
    }

    val displayedSymptoms =
        if (showAllSymptoms) {
            symptomFrequency
        } else {
            symptomFrequency.take(5)
        }


    // =====================================
    // MAIN SCREEN
    // =====================================

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(InsightBerry)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement =
            Arrangement.spacedBy(16.dp)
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
                text = "Health Insights",
                color = Color.White,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            text =
                "Understand your body, one cycle at a time.",
            color = InsightText,
            fontSize = 13.sp
        )


        // =====================================
        // HEALTH OVERVIEW CARD
        // =====================================

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = InsightCard
            )
        ) {

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    text = "Your Health Overview",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    InsightStatisticCard(
                        title = "Average Cycle",
                        value = formatInsightValue(
                            averageCycleLength
                        ),
                        unit = "days",
                        modifier = Modifier.weight(1f)
                    )

                    InsightStatisticCard(
                        title = "Average Period",
                        value = formatInsightValue(
                            averagePeriodDuration
                        ),
                        unit = "days",
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    InsightStatisticCard(
                        title = "Symptoms Logged",
                        value = totalSymptoms.toString(),
                        unit = "records",
                        modifier = Modifier.weight(1f)
                    )

                    InsightStatisticCard(
                        title = "Average Severity",
                        value = formatInsightValue(
                            averageSeverity
                        ),
                        unit = "out of 4",
                        modifier = Modifier.weight(1f)
                    )
                }

                if (cycleHistory.size < 2) {

                    Text(
                        text =
                            "Record at least two periods to calculate your average cycle length.",
                        color = InsightText,
                        fontSize = 12.sp
                    )
                }
            }
        }


        // =====================================
        // EMPTY SYMPTOM STATE
        // =====================================

        if (logs.isEmpty()) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = InsightLight
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(
                                InsightText,
                                CircleShape
                            ),
                        contentAlignment =
                            Alignment.Center
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.BarChart,
                            contentDescription = null,
                            tint = InsightBerry,
                            modifier = Modifier.size(42.dp)
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    Text(
                        text = "No Symptom Insights Yet",
                        color = InsightDark,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text =
                            "Start recording symptoms in Calendar to discover your personal health patterns.",
                        color = InsightBerry,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

        } else {


            // =====================================
            // MOST FREQUENT SYMPTOM
            // =====================================

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = InsightLight
                )
            ) {

                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(
                                InsightText,
                                CircleShape
                            ),
                        contentAlignment =
                            Alignment.Center
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.Favorite,
                            contentDescription = null,
                            tint = InsightBerry,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    Spacer(
                        modifier = Modifier.width(14.dp)
                    )

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = "Most Frequent Symptom",
                            color = InsightBerry,
                            fontSize = 12.sp
                        )

                        Spacer(
                            modifier =
                                Modifier.height(6.dp)
                        )

                        Text(
                            text =
                                mostFrequentSymptom?.first
                                    ?: "None",
                            color = InsightDark,
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(
                            modifier =
                                Modifier.height(4.dp)
                        )

                        Text(
                            text =
                                "Recorded ${mostFrequentSymptom?.second ?: 0} time(s)",
                            color = InsightBerry,
                            fontSize = 13.sp
                        )

                        val tiedSymptoms =
                            symptomFrequency.count {
                                it.second ==
                                        mostFrequentSymptom?.second
                            }

                        if (tiedSymptoms > 1) {

                            Text(
                                text =
                                    "$tiedSymptoms symptoms share the highest frequency.",
                                color = InsightBerry,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }


            // =====================================
            // SYMPTOM FREQUENCY CHART
            // =====================================

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = InsightLight
                )
            ) {

                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(14.dp)
                ) {

                    Text(
                        text = "Symptom Frequency",
                        color = InsightDark,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text =
                            "Based on all recorded symptoms",
                        color = InsightBerry,
                        fontSize = 12.sp
                    )

                    displayedSymptoms.forEach {
                            (symptom, count) ->

                        InsightFrequencyBar(
                            label = symptom,
                            count = count,
                            maximum = highestFrequency,
                            barColor = InsightCard
                        )
                    }

                    if (symptomFrequency.size > 5) {

                        TextButton(
                            onClick = {

                                showAllSymptoms =
                                    !showAllSymptoms
                            },
                            modifier = Modifier.align(
                                Alignment.CenterHorizontally
                            )
                        ) {

                            Text(
                                text = if (showAllSymptoms) {
                                    "Show Less"
                                } else {
                                    "View All Symptoms"
                                },
                                color = InsightBerry,
                                fontWeight =
                                    FontWeight.SemiBold
                            )

                            Icon(
                                imageVector =
                                    if (showAllSymptoms) {
                                        Icons.Default.ExpandLess
                                    } else {
                                        Icons.Default.ExpandMore
                                    },
                                contentDescription = null,
                                tint = InsightBerry
                            )
                        }
                    }
                }
            }


            // =====================================
            // SEVERITY DISTRIBUTION
            // =====================================

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = InsightLight
                )
            ) {

                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(14.dp)
                ) {

                    Text(
                        text = "Severity Distribution",
                        color = InsightDark,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text =
                            "How intense your recorded symptoms were.",
                        color = InsightBerry,
                        fontSize = 12.sp
                    )

                    for (level in 1..4) {

                        val count =
                            severityDistribution[level] ?: 0

                        val severityLabel =
                            when (level) {
                                1 -> "Mild"
                                2 -> "Moderate"
                                3 -> "Strong"
                                else -> "Severe"
                            }

                        val severityColor =
                            when (level) {
                                1 -> Color(0xFFEAA4C0)
                                2 -> Color(0xFFD8759E)
                                3 -> Color(0xFFA94770)
                                else -> Color(0xFF8A3158)
                            }

                        val percentage =
                            count.toFloat() /
                                    totalSymptoms.coerceAtLeast(1) *
                                    100

                        Column {

                            Row(
                                modifier =
                                    Modifier.fillMaxWidth(),
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Row(
                                    modifier =
                                        Modifier.weight(1f),
                                    verticalAlignment =
                                        Alignment.CenterVertically
                                ) {

                                    repeat(4) { index ->

                                        Icon(
                                            imageVector =
                                                Icons.Default.Star,
                                            contentDescription =
                                                null,
                                            tint = if (
                                                index < level
                                            ) {
                                                InsightBerry
                                            } else {
                                                InsightBerry.copy(
                                                    alpha = 0.2f
                                                )
                                            },
                                            modifier =
                                                Modifier.size(14.dp)
                                        )
                                    }

                                    Spacer(
                                        modifier =
                                            Modifier.width(6.dp)
                                    )

                                    Text(
                                        text = severityLabel,
                                        color = InsightDark,
                                        fontSize = 12.sp
                                    )
                                }

                                Text(
                                    text = "$count records",
                                    color = InsightBerry,
                                    fontSize = 12.sp
                                )
                            }

                            Spacer(
                                modifier =
                                    Modifier.height(8.dp)
                            )

                            LinearProgressIndicator(
                                progress = {
                                    percentage / 100f
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(9.dp),
                                color = severityColor,
                                trackColor = InsightText
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(4.dp)
                            )

                            Text(
                                text = String.format(
                                    Locale.ENGLISH,
                                    "%.0f%%",
                                    percentage
                                ),
                                color = InsightBerry,
                                fontSize = 11.sp,
                                modifier =
                                    Modifier.align(
                                        Alignment.End
                                    )
                            )
                        }
                    }
                }
            }
        }


        // =====================================
        // HEALTH AWARENESS CARD
        // =====================================

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = InsightCard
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
                            Icons.Default.HealthAndSafety,
                        contentDescription = null,
                        tint = InsightPink,
                        modifier = Modifier.size(28.dp)
                    )

                    Spacer(
                        modifier = Modifier.width(10.dp)
                    )

                    Text(
                        text = "Health Awareness",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(
                    modifier = Modifier.height(14.dp)
                )

                Text(
                    text =
                        "Tracking your cycle regularly can help you recognize personal patterns and understand changes over time.",
                    color = InsightText,
                    fontSize = 13.sp
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                Text(
                    text =
                        "Consider discussing your records with a healthcare professional if you experience severe pain, unusually heavy bleeding or symptoms that interfere with daily activities.",
                    color = InsightText,
                    fontSize = 13.sp
                )

                Spacer(
                    modifier = Modifier.height(14.dp)
                )

                HorizontalDivider(
                    color = InsightText.copy(
                        alpha = 0.3f
                    )
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                Text(
                    text = "SDG 3 — Good Health and Well-being",
                    color = InsightPink,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }


        // =====================================
        // DISCLAIMER
        // =====================================

        Text(
            text =
                "These insights are based on your recorded data. They are not a medical diagnosis. Missing records may affect the results.",
            color = InsightText,
            fontSize = 11.sp,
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
// FORMAT STATISTIC VALUE
// =====================================

private fun formatInsightValue(
    value: Double?
): String {

    return value?.let {

        String.format(
            Locale.ENGLISH,
            "%.1f",
            it
        )

    } ?: "—"
}


// =====================================
// REUSABLE STATISTIC CARD
// =====================================

@Composable
private fun InsightStatisticCard(
    title: String,
    value: String,
    unit: String,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier
            .background(
                InsightBerry,
                RoundedCornerShape(16.dp)
            )
            .padding(12.dp),
        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        Text(
            text = title,
            color = InsightText,
            fontSize = 11.sp,
            textAlign = TextAlign.Center
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        Text(
            text = value,
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(
            modifier = Modifier.height(4.dp)
        )

        Text(
            text = unit,
            color = InsightText,
            fontSize = 11.sp
        )
    }
}


// =====================================
// REUSABLE HORIZONTAL BAR CHART
// =====================================

@Composable
private fun InsightFrequencyBar(
    label: String,
    count: Int,
    maximum: Int,
    barColor: Color
) {

    val progress =
        (
                count.toFloat() /
                        maximum.coerceAtLeast(1)
                ).coerceIn(0f, 1f)

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Text(
                text = label,
                color = InsightDark,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = count.toString(),
                color = InsightBerry,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(
            modifier = Modifier.height(7.dp)
        )

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp),
            color = barColor,
            trackColor = InsightText
        )
    }
}
