
package com.example.a216645_rimaniza_lab1

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.a216645_rimaniza_lab1.data.entity.SymptomEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val SymptomBerry = Color(0xFF8A3158)
private val SymptomCard = Color(0xFFA94770)
private val SymptomPink = Color(0xFFFF8DB5)
private val SymptomLight = Color(0xFFFFE8F0)
private val SymptomText = Color(0xFFFFD5E3)
private val SymptomDark = Color(0xFF581838)

private data class SymptomDraft(
    val id: Long = 0,
    val severity: Int = 1,
    val notes: String = ""
)

@Composable
fun AddSymptomScreen(
    date: String,
    viewModel: CycleViewModel,
    onBack: () -> Unit
) {

    // =====================================
    // ROOM DATA
    // =====================================

    val logs by
    viewModel.logs.collectAsStateWithLifecycle()

    val existingSymptoms = logs.filter {
        it.date == date
    }

    val selectedDate = LocalDate.parse(date)

    val formattedDate = selectedDate.format(
        DateTimeFormatter.ofPattern(
            "d MMMM yyyy",
            Locale.ENGLISH
        )
    )

    val scope = rememberCoroutineScope()

    var searchQuery by remember {
        mutableStateOf("")
    }

    var isSaving by remember {
        mutableStateOf(false)
    }

    var hasEdited by remember(date) {
        mutableStateOf(false)
    }

    var showDiscardDialog by remember {
        mutableStateOf(false)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    val selectedSymptoms = remember(date) {
        mutableStateMapOf<String, SymptomDraft>()
    }


    // =====================================
    // LOAD EXISTING SYMPTOMS
    // =====================================

    LaunchedEffect(date, existingSymptoms) {

        if (!hasEdited && !isSaving) {

            selectedSymptoms.clear()

            existingSymptoms.forEach { symptom ->

                selectedSymptoms[symptom.symptom] =
                    SymptomDraft(
                        id = symptom.id,
                        severity = symptom.severity,
                        notes = symptom.notes
                    )
            }
        }
    }


    // =====================================
    // SYMPTOM OPTIONS
    // =====================================

    val symptomOptions = listOf(
        "Cramps",
        "Headache",
        "Bloating",
        "Fatigue",
        "Back Pain",
        "Breast Tenderness",
        "Acne",
        "Mood Swings",
        "Food Cravings",
        "Nausea",
        "Dizziness",
        "Difficulty Sleeping",
        "Constipation",
        "Diarrhea",
        "Anxiety",
        "Irritability"
    )

    val allSymptoms = (
            symptomOptions +
                    existingSymptoms.map { it.symptom } +
                    selectedSymptoms.keys
            ).distinct()

    val filteredSymptoms = allSymptoms.filter {
        it.contains(
            searchQuery.trim(),
            ignoreCase = true
        )
    }

    val originalSelection =
        existingSymptoms.associate {
            it.symptom to SymptomDraft(
                id = it.id,
                severity = it.severity,
                notes = it.notes
            )
        }

    val hasChanges =
        selectedSymptoms.toMap() != originalSelection

    val isFutureDate =
        selectedDate.isAfter(LocalDate.now())

    val requestBack: () -> Unit = {

        if (!isSaving) {

            if (hasChanges) {
                showDiscardDialog = true
            } else {
                onBack()
            }
        }
    }

    BackHandler {
        requestBack()
    }


    // =====================================
    // MAIN SCREEN
    // =====================================

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SymptomBerry)
            .padding(16.dp)
    ) {

        // HEADER

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(
                onClick = requestBack,
                enabled = !isSaving
            ) {

                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Go back",
                    tint = Color.White
                )
            }

            Text(
                text = if (existingSymptoms.isEmpty()) {
                    "Add Symptom"
                } else {
                    "Edit Symptoms"
                },
                color = Color.White,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(
            modifier = Modifier.height(12.dp)
        )


        // SELECTED DATE

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = SymptomCard
            )
        ) {

            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )

                Spacer(
                    modifier = Modifier.width(12.dp)
                )

                Column {

                    Text(
                        text = "Selected date",
                        color = SymptomText,
                        fontSize = 11.sp
                    )

                    Text(
                        text = formattedDate,
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(
            modifier = Modifier.height(14.dp)
        )


        // =====================================
        // SEARCH BAR
        // =====================================

        OutlinedTextField(
            value = searchQuery,
            onValueChange = {
                searchQuery = it
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isSaving,
            placeholder = {

                Text(
                    text = "Search symptoms...",
                    color = SymptomBerry
                )
            },
            leadingIcon = {

                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = SymptomBerry
                )
            },
            trailingIcon = {

                if (searchQuery.isNotEmpty()) {

                    IconButton(
                        onClick = {
                            searchQuery = ""
                        }
                    ) {

                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear search",
                            tint = SymptomBerry
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SymptomLight,
                unfocusedContainerColor = SymptomLight,
                focusedTextColor = SymptomDark,
                unfocusedTextColor = SymptomDark,
                focusedBorderColor = SymptomPink,
                unfocusedBorderColor = Color.Transparent,
                cursorColor = SymptomBerry
            )
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        Text(
            text = "How are you feeling?",
            color = Color.White,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(
            modifier = Modifier.height(4.dp)
        )

        Text(
            text = "Select all symptoms that apply.",
            color = SymptomText,
            fontSize = 12.sp
        )

        if (isFutureDate) {

            Text(
                text = "Symptoms cannot be recorded for future dates.",
                color = SymptomText,
                fontSize = 13.sp
            )
        }

        Spacer(
            modifier = Modifier.height(12.dp)
        )


        // =====================================
        // SYMPTOM LIST
        // =====================================

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement =
                Arrangement.spacedBy(10.dp),
            contentPadding =
                PaddingValues(bottom = 12.dp)
        ) {

            if (filteredSymptoms.isEmpty()) {

                item {

                    Text(
                        text = "No matching symptoms found.",
                        color = SymptomText,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    )
                }
            }

            items(
                items = filteredSymptoms,
                key = { it }
            ) { symptom ->

                val draft = selectedSymptoms[symptom]

                val isSelected = draft != null

                val canEdit =
                    !isSaving && !isFutureDate

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) {
                            SymptomLight
                        } else {
                            SymptomCard
                        }
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(
                                    enabled = canEdit
                                ) {

                                    hasEdited = true

                                    if (isSelected) {

                                        selectedSymptoms.remove(
                                            symptom
                                        )

                                    } else {

                                        selectedSymptoms[symptom] =
                                            originalSelection[symptom]
                                                ?: SymptomDraft()
                                    }
                                },
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Checkbox(
                                checked = isSelected,
                                onCheckedChange = null,
                                enabled = canEdit,
                                colors = CheckboxDefaults.colors(
                                    checkedColor = SymptomBerry,
                                    uncheckedColor = Color.White,
                                    checkmarkColor = Color.White
                                )
                            )

                            Spacer(
                                modifier = Modifier.width(8.dp)
                            )

                            Text(
                                text = symptom,
                                color = if (isSelected) {
                                    SymptomDark
                                } else {
                                    Color.White
                                },
                                fontSize = 16.sp,
                                fontWeight =
                                    FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )

                            if (isSelected) {

                                Icon(
                                    imageVector =
                                        Icons.Default.ExpandLess,
                                    contentDescription = null,
                                    tint = SymptomBerry
                                )
                            }
                        }


                        // SEVERITY AND NOTES

                        if (draft != null) {

                            Spacer(
                                modifier = Modifier.height(10.dp)
                            )

                            HorizontalDivider(
                                color = SymptomBerry.copy(
                                    alpha = 0.2f
                                )
                            )

                            Spacer(
                                modifier = Modifier.height(10.dp)
                            )

                            Row(
                                modifier =
                                    Modifier.fillMaxWidth(),
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Text(
                                    text = "Severity",
                                    color = SymptomDark,
                                    fontSize = 13.sp,
                                    modifier = Modifier.weight(1f)
                                )

                                for (level in 1..4) {

                                    IconButton(
                                        enabled = canEdit,
                                        onClick = {

                                            hasEdited = true

                                            selectedSymptoms[symptom] =
                                                draft.copy(
                                                    severity = level
                                                )
                                        },
                                        modifier =
                                            Modifier.size(40.dp)
                                    ) {

                                        Icon(
                                            imageVector =
                                                Icons.Default.Star,
                                            contentDescription =
                                                "Severity $level of 4",
                                            tint = if (
                                                level <= draft.severity
                                            ) {
                                                SymptomBerry
                                            } else {
                                                SymptomBerry.copy(
                                                    alpha = 0.2f
                                                )
                                            },
                                            modifier =
                                                Modifier.size(28.dp)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = when (draft.severity) {
                                    1 -> "Mild"
                                    2 -> "Moderate"
                                    3 -> "Strong"
                                    else -> "Severe"
                                },
                                color = SymptomBerry,
                                fontSize = 12.sp,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.End
                            )

                            Spacer(
                                modifier = Modifier.height(12.dp)
                            )

                            OutlinedTextField(
                                value = draft.notes,
                                onValueChange = { notes ->

                                    hasEdited = true

                                    selectedSymptoms[symptom] =
                                        draft.copy(
                                            notes = notes.take(300)
                                        )
                                },
                                enabled = canEdit,
                                modifier =
                                    Modifier.fillMaxWidth(),
                                label = {

                                    Text(
                                        text = "Notes (optional)",
                                        color = SymptomBerry,
                                        fontSize = 12.sp
                                    )
                                },
                                minLines = 1,
                                maxLines = 3,
                                shape =
                                    RoundedCornerShape(12.dp),
                                colors =
                                    OutlinedTextFieldDefaults.colors(
                                        focusedTextColor =
                                            SymptomDark,
                                        unfocusedTextColor =
                                            SymptomDark,
                                        focusedBorderColor =
                                            SymptomBerry,
                                        unfocusedBorderColor =
                                            SymptomBerry.copy(
                                                alpha = 0.4f
                                            ),
                                        cursorColor =
                                            SymptomBerry
                                    )
                            )
                        }
                    }
                }
            }
        }


        // =====================================
        // SAVE SECTION
        // =====================================

        HorizontalDivider(
            color = SymptomText.copy(alpha = 0.3f)
        )

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        Text(
            text =
                "${selectedSymptoms.size} symptom(s) selected",
            color = SymptomText,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        Button(
            onClick = {

                val records = selectedSymptoms.map {
                        (name, draft) ->

                    SymptomEntity(
                        id = draft.id,
                        date = date,
                        symptom = name,
                        severity = draft.severity,
                        notes = draft.notes
                    )
                }

                isSaving = true

                scope.launch {

                    try {

                        viewModel.saveSymptomsForDate(
                            date = date,
                            symptoms = records
                        )

                        isSaving = false

                        onBack()

                    } catch (e: CancellationException) {

                        throw e

                    } catch (e: Exception) {

                        isSaving = false

                        errorMessage =
                            "Unable to save symptoms. Please try again."
                    }
                }
            },
            enabled = !isSaving &&
                    !isFutureDate &&
                    hasChanges,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = SymptomPink,
                contentColor = SymptomDark,
                disabledContainerColor = SymptomCard,
                disabledContentColor = SymptomText
            )
        ) {

            if (isSaving) {

                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = SymptomDark,
                    strokeWidth = 2.dp
                )

                Spacer(
                    modifier = Modifier.width(8.dp)
                )

                Text("Saving...")

            } else {

                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null
                )

                Spacer(
                    modifier = Modifier.width(8.dp)
                )

                Text(
                    text = if (existingSymptoms.isEmpty()) {
                        "Save Symptoms"
                    } else {
                        "Save Changes"
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }


    // =====================================
    // DISCARD CHANGES DIALOG
    // =====================================

    if (showDiscardDialog) {

        AlertDialog(
            onDismissRequest = {
                showDiscardDialog = false
            },
            containerColor = SymptomLight,
            title = {

                Text(
                    text = "Discard changes?",
                    color = SymptomDark,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {

                Text(
                    text = "Your unsaved changes will be lost.",
                    color = SymptomBerry
                )
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        showDiscardDialog = false

                        onBack()
                    }
                ) {

                    Text(
                        text = "Discard",
                        color = SymptomBerry
                    )
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        showDiscardDialog = false
                    }
                ) {

                    Text(
                        text = "Keep Editing",
                        color = SymptomBerry
                    )
                }
            }
        )
    }


    // =====================================
    // SAVE ERROR DIALOG
    // =====================================

    errorMessage?.let { message ->

        AlertDialog(
            onDismissRequest = {
                errorMessage = null
            },
            containerColor = SymptomLight,
            title = {

                Text(
                    text = "Save Failed",
                    color = SymptomDark
                )
            },
            text = {

                Text(
                    text = message,
                    color = SymptomBerry
                )
            },
            confirmButton = {

                TextButton(
                    onClick = {
                        errorMessage = null
                    }
                ) {

                    Text(
                        text = "OK",
                        color = SymptomBerry
                    )
                }
            }
        )
    }
}
