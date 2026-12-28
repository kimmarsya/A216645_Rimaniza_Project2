package com.example.a216645_rimaniza_lab1

import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import android.Manifest
import android.os.Build
import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.example.a216645_rimaniza_lab1.notification.NotificationScheduler
import com.example.a216645_rimaniza_lab1.notification.PeriodReminderReceiver
import com.example.a216645_rimaniza_lab1.data.entity.ReminderEntity

private val ReminderBerry = Color(0xFF8A3158)
private val ReminderCard = Color(0xFFA94770)
private val ReminderPink = Color(0xFFFF8DB5)
private val ReminderLight = Color(0xFFFFE8F0)
private val ReminderText = Color(0xFFFFD5E3)
private val ReminderDark = Color(0xFF581838)

@Composable
fun ReminderSettingsScreen(
    viewModel: CycleViewModel,
    onBack: () -> Unit
) {

    // =====================================
    // OBSERVE ROOM DATA
    // =====================================

    val savedReminder by
    viewModel.reminder.collectAsStateWithLifecycle()

    val predictedPeriod by
    viewModel.nextPredictedPeriod
        .collectAsStateWithLifecycle()

    val context = LocalContext.current
    val reminderOwnerUid = remember {
        NotificationScheduler.currentUserId()
    }

    val scope = rememberCoroutineScope()

    var isEnabled by rememberSaveable {
        mutableStateOf(false)
    }

    var daysBefore by rememberSaveable {
        mutableIntStateOf(3)
    }

    var selectedHour by rememberSaveable {
        mutableIntStateOf(9)
    }

    var selectedMinute by rememberSaveable {
        mutableIntStateOf(0)
    }

    var hasEdited by rememberSaveable {
        mutableStateOf(false)
    }

    var isSaving by remember {
        mutableStateOf(false)
    }

    var showSavedDialog by remember {
        mutableStateOf(false)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }


    // =====================================
    // LOAD SAVED REMINDER SETTINGS
    // =====================================

    LaunchedEffect(savedReminder) {

        if (!hasEdited && !isSaving) {

            isEnabled =
                savedReminder.isEnabled

            daysBefore =
                savedReminder.daysBefore

            selectedHour =
                savedReminder.hour

            selectedMinute =
                savedReminder.minute
        }
    }


    // =====================================
    // CALCULATE REMINDER DATE AND TIME
    // =====================================

    val reminderDate =
        predictedPeriod?.minusDays(
            daysBefore.toLong()
        )

    val reminderTime = LocalTime.of(
        selectedHour,
        selectedMinute
    )

    val reminderDateTime =
        reminderDate?.atTime(reminderTime)

    val isReminderInPast =
        reminderDateTime?.let {

            !it.isAfter(LocalDateTime.now())

        } ?: false

    val dateFormatter =
        DateTimeFormatter.ofPattern(
            "d MMM yyyy",
            Locale.ENGLISH
        )

    val timeFormatter =
        DateTimeFormatter.ofPattern(
            "hh:mm a",
            Locale.ENGLISH
        )

    val formattedTime =
        reminderTime.format(timeFormatter)

    val reminderOptions = (0..7).toList()
    var notificationAllowed by remember {
        mutableStateOf(
            NotificationScheduler
                .canPostNotifications(context)
        )
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.RequestPermission()
        ) { granted ->

            notificationAllowed =
                NotificationScheduler
                    .canPostNotifications(context)

            if (granted) {

                NotificationScheduler.scheduleReminder(
                    context = context,
                    predictedPeriod = predictedPeriod,
                    reminder = savedReminder,
                    ownerUid = reminderOwnerUid
                )

            } else {

                Toast.makeText(
                    context,
                    "Notification permission was not granted.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    val settingsLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.StartActivityForResult()
        ) {

            notificationAllowed =
                NotificationScheduler
                    .canPostNotifications(context)

            NotificationScheduler.scheduleReminder(
                context = context,
                predictedPeriod = predictedPeriod,
                reminder = savedReminder,
                ownerUid = reminderOwnerUid
            )
        }

    val hasChanges =
        isEnabled != savedReminder.isEnabled ||
                daysBefore != savedReminder.daysBefore ||
                selectedHour != savedReminder.hour ||
                selectedMinute != savedReminder.minute


    // =====================================
    // MAIN SCREEN
    // =====================================

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ReminderBerry)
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
                onClick = onBack,
                enabled = !isSaving
            ) {

                Icon(
                    imageVector =
                        Icons.Default.ArrowBack,
                    contentDescription = "Go back",
                    tint = Color.White
                )
            }

            Text(
                text = "Reminder Settings",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            text = "Be prepared for your next period.",
            color = ReminderText,
            fontSize = 13.sp
        )


        // =====================================
        // ENABLE OR DISABLE REMINDER
        // =====================================

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = ReminderCard
            )
        ) {

            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(
                            ReminderLight,
                            CircleShape
                        ),
                    contentAlignment =
                        Alignment.Center
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.Notifications,
                        contentDescription = null,
                        tint = ReminderBerry,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Spacer(
                    modifier = Modifier.width(12.dp)
                )

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = "Period Reminder",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(4.dp)
                    )

                    Text(
                        text =
                            "Receive period notifications",
                        color = ReminderText,
                        fontSize = 12.sp
                    )
                }

                Switch(
                    checked = isEnabled,
                    enabled = !isSaving,
                    onCheckedChange = {

                        hasEdited = true

                        isEnabled = it
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor =
                            ReminderDark,
                        checkedTrackColor =
                            ReminderPink,
                        uncheckedThumbColor =
                            ReminderText,
                        uncheckedTrackColor =
                            ReminderBerry,
                        uncheckedBorderColor =
                            ReminderText
                    )
                )
            }
        }


        // =====================================
        // REMINDER OPTIONS
        // =====================================

        if (isEnabled) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = ReminderLight
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        text = "Remind Me Before",
                        color = ReminderDark,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    Text(
                        text =
                            "Choose how early to receive a reminder.",
                        color = ReminderBerry,
                        fontSize = 12.sp
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    reminderOptions.forEach { option ->

                        val label = when (option) {

                            0 ->
                                "On predicted period day"

                            1 ->
                                "1 day before"

                            else ->
                                "$option days before"
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .selectable(
                                    selected =
                                        daysBefore == option,
                                    enabled = !isSaving,
                                    role = Role.RadioButton,
                                    onClick = {

                                        hasEdited = true

                                        daysBefore = option
                                    }
                                )
                                .padding(vertical = 8.dp),
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            RadioButton(
                                selected =
                                    daysBefore == option,
                                onClick = null,
                                enabled = !isSaving,
                                colors =
                                    RadioButtonDefaults.colors(
                                        selectedColor =
                                            ReminderBerry,
                                        unselectedColor =
                                            ReminderBerry.copy(
                                                alpha = 0.5f
                                            )
                                    )
                            )

                            Spacer(
                                modifier =
                                    Modifier.width(12.dp)
                            )

                            Text(
                                text = label,
                                color = ReminderDark,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }


            // =====================================
            // NOTIFICATION TIME PICKER
            // =====================================

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = ReminderLight
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        text = "Notification Time",
                        color = ReminderDark,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(14.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.AccessTime,
                            contentDescription = null,
                            tint = ReminderBerry,
                            modifier = Modifier.size(30.dp)
                        )

                        Spacer(
                            modifier =
                                Modifier.width(12.dp)
                        )

                        Text(
                            text = formattedTime,
                            color = ReminderDark,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )

                        TextButton(
                            enabled = !isSaving,
                            onClick = {

                                TimePickerDialog(
                                    context,
                                    { _, hour, minute ->

                                        hasEdited = true

                                        selectedHour = hour

                                        selectedMinute = minute
                                    },
                                    selectedHour,
                                    selectedMinute,
                                    false
                                ).show()
                            }
                        ) {

                            Text(
                                text = "Change",
                                color = ReminderBerry,
                                fontWeight =
                                    FontWeight.SemiBold
                            )
                        }
                    }
                }
            }


            // =====================================
            // UPCOMING REMINDER PREVIEW
            // =====================================

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = ReminderCard
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.DateRange,
                            contentDescription = null,
                            tint = ReminderPink
                        )

                        Spacer(
                            modifier =
                                Modifier.width(8.dp)
                        )

                        Text(
                            text = "Upcoming Reminder",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    HorizontalDivider(
                        color = ReminderText.copy(
                            alpha = 0.3f
                        )
                    )

                    ReminderDetailRow(
                        label = "Predicted Period",
                        value = predictedPeriod?.format(
                            dateFormatter
                        ) ?: "Not available"
                    )

                    ReminderDetailRow(
                        label = "Reminder Date",
                        value = reminderDate?.format(
                            dateFormatter
                        ) ?: "Not available"
                    )

                    ReminderDetailRow(
                        label = "Reminder Time",
                        value = formattedTime
                    )

                    if (predictedPeriod == null) {

                        Text(
                            text =
                                "Record your period dates in Calendar to calculate your next predicted period.",
                            color = ReminderText,
                            fontSize = 12.sp
                        )

                    } else if (isReminderInPast) {

                        Text(
                            text =
                                "This reminder time has already passed. Choose a later reminder time or update your period records.",
                            color = ReminderText,
                            fontSize = 12.sp
                        )

                    } else {

                        Text(
                            text =
                                "This is your estimated reminder schedule.",
                            color = ReminderText,
                            fontSize = 12.sp
                        )
                    }
                }
            }


            // =====================================
            // NOTIFICATION PREVIEW
            // =====================================

            Text(
                text = "Notification Preview",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = ReminderLight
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
                                Icons.Default.Notifications,
                            contentDescription = null,
                            tint = ReminderBerry,
                            modifier =
                                Modifier.size(18.dp)
                        )

                        Spacer(
                            modifier =
                                Modifier.width(6.dp)
                        )

                        Text(
                            text = "LunaCycle",
                            color = ReminderBerry,
                            fontSize = 12.sp,
                            fontWeight =
                                FontWeight.Medium
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(10.dp)
                    )

                    Text(
                        text = "Your cycle reminder",
                        color = ReminderDark,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    Text(
                        text =
                            "Open LunaCycle to view your upcoming cycle information.",
                        color = ReminderBerry,
                        fontSize = 13.sp
                    )
                }
            }

        } else {


            // =====================================
            // REMINDER DISABLED STATE
            // =====================================

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = ReminderLight
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.NotificationsOff,
                        contentDescription = null,
                        tint = ReminderBerry,
                        modifier = Modifier.size(54.dp)
                    )

                    Spacer(
                        modifier = Modifier.height(14.dp)
                    )

                    Text(
                        text = "Reminders Are Turned Off",
                        color = ReminderDark,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text =
                            "Enable period reminders to customize your notification schedule.",
                        color = ReminderBerry,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }


        // =====================================
        // SAVE SETTINGS BUTTON
        // =====================================

        if (isEnabled && !notificationAllowed) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = ReminderLight
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        text = "Notification Permission",
                        color = ReminderDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text =
                            "Allow notifications so LunaCycle can send your cycle reminders.",
                        color = ReminderBerry,
                        fontSize = 13.sp
                    )

                    Spacer(
                        modifier = Modifier.height(10.dp)
                    )

                    Button(
                        onClick = {

                            if (
                                Build.VERSION.SDK_INT >=
                                Build.VERSION_CODES.TIRAMISU &&
                                androidx.core.content.ContextCompat
                                    .checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) !=
                                android.content.pm.PackageManager
                                    .PERMISSION_GRANTED
                            ) {

                                permissionLauncher.launch(
                                    Manifest.permission.POST_NOTIFICATIONS
                                )

                            } else {

                                settingsLauncher.launch(
                                    Intent(
                                        Settings.ACTION_APP_NOTIFICATION_SETTINGS
                                    ).apply {

                                        putExtra(
                                            Settings.EXTRA_APP_PACKAGE,
                                            context.packageName
                                        )
                                    }
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ReminderBerry,
                            contentColor = Color.White
                        )
                    ) {

                        Text("Allow Notifications")
                    }

                    TextButton(
                        onClick = {

                            settingsLauncher.launch(
                                Intent(
                                    Settings.ACTION_APP_NOTIFICATION_SETTINGS
                                ).apply {

                                    putExtra(
                                        Settings.EXTRA_APP_PACKAGE,
                                        context.packageName
                                    )
                                }
                            )
                        }
                    ) {

                        Text(
                            text = "Open Notification Settings",
                            color = ReminderBerry
                        )
                    }
                }
            }
        }

        Button(
            onClick = {

                isSaving = true

                scope.launch {

                    try {

                        viewModel.persistReminderSettings(
                            isEnabled = isEnabled,
                            daysBefore = daysBefore,
                            hour = selectedHour,
                            minute = selectedMinute
                        )
                        NotificationScheduler.scheduleReminder(
                            context = context.applicationContext,
                            predictedPeriod = predictedPeriod,
                            reminder = ReminderEntity(
                                id = 1,
                                isEnabled = isEnabled,
                                daysBefore = daysBefore,
                                hour = selectedHour,
                                minute = selectedMinute
                            ),
                            ownerUid = reminderOwnerUid
                        )

                        hasEdited = false

                        isSaving = false

                        showSavedDialog = true

                    } catch (e: CancellationException) {

                        throw e

                    } catch (e: Exception) {

                        isSaving = false

                        errorMessage =
                            "Unable to save settings. Please try again."
                    }
                }
            },
            enabled = hasChanges && !isSaving,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ReminderPink,
                contentColor = ReminderDark,
                disabledContainerColor =
                    ReminderCard,
                disabledContentColor =
                    ReminderText
            )
        ) {

            if (isSaving) {

                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = ReminderDark,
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
                    text = "Save Settings",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        OutlinedButton(
            onClick = {

                val posted =
                    PeriodReminderReceiver.showNotification(
                        context = context,
                        ownerUid = reminderOwnerUid
                    )

                if (posted) {

                    Toast.makeText(
                        context,
                        "Test notification sent",
                        Toast.LENGTH_SHORT
                    ).show()

                } else {

                    Toast.makeText(
                        context,
                        "Please allow notifications first.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Color.White
            ),
            border =
                androidx.compose.foundation.BorderStroke(
                    1.dp,
                    ReminderText
                )
        ) {

            Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = null
            )

            Spacer(
                modifier = Modifier.width(8.dp)
            )

            Text("Send Test Notification")
        }



        // DISCLAIMER

        Text(
            text =
                "Period predictions are estimates and may change when your cycle records are updated.",
            color = ReminderText,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text =
                "Notification delivery depends on your device permissions and settings.",
            color = ReminderText,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )
    }


    // =====================================
    // SAVE SUCCESS DIALOG
    // =====================================

    if (showSavedDialog) {

        AlertDialog(
            onDismissRequest = {
                showSavedDialog = false
            },
            containerColor = ReminderLight,

            icon = {

                Icon(
                    imageVector =
                        Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = ReminderBerry,
                    modifier = Modifier.size(40.dp)
                )
            },

            title = {

                Text(
                    text = "Settings Saved",
                    color = ReminderDark,
                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Text(
                    text =
                        "Your reminder preferences have been saved.",
                    color = ReminderBerry
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        showSavedDialog = false
                    }
                ) {

                    Text(
                        text = "OK",
                        color = ReminderBerry,
                        fontWeight =
                            FontWeight.SemiBold
                    )
                }
            }
        )
    }


    // =====================================
    // ERROR DIALOG
    // =====================================

    errorMessage?.let { message ->

        AlertDialog(
            onDismissRequest = {
                errorMessage = null
            },
            containerColor = ReminderLight,

            title = {

                Text(
                    text = "Save Failed",
                    color = ReminderDark
                )
            },

            text = {

                Text(
                    text = message,
                    color = ReminderBerry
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
                        color = ReminderBerry
                    )
                }
            }
        )
    }
}


// =====================================
// REMINDER DETAIL ROW
// =====================================

@Composable
private fun ReminderDetailRow(
    label: String,
    value: String
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Text(
            text = label,
            color = ReminderText,
            fontSize = 13.sp,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = value,
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
