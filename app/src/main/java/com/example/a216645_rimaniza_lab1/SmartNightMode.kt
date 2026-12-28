package com.example.a216645_rimaniza_lab1

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.firebase.auth.FirebaseAuth
import java.util.Locale

// Three reading modes. Auto uses the ambient light sensor.
enum class ReadingMode(val label: String) {
    AUTO("Auto"),
    LIGHT("Light"),
    DARK("Dark")
}

data class AmbientLightReading(
    val available: Boolean = false,
    val listening: Boolean = false,
    val lux: Float? = null,
    val dark: Boolean = false,
    val failed: Boolean = false
)

data class ReadingPalette(
    val background: Color,
    val panel: Color,
    val text: Color,
    val accent: Color,
    val onAccent: Color,
    val muted: Color,
    val pageText: Color,
    val pageMuted: Color,
    val outline: Color,
    val error: Color
)

private val DayReadingPalette = ReadingPalette(
    background = WildBerry,
    panel = LightPurple,
    text = DarkPurple,
    accent = WildBerry,
    onAccent = White,
    muted = WildBerry,
    pageText = White,
    pageMuted = GreyText,
    outline = Color(0xFFB97A95),
    error = Color(0xFF9F173D)
)

// Keep a deep berry identity rather than Android's default blue theme.
private val NightReadingPalette = ReadingPalette(
    background = Color(0xFF24131E),
    panel = Color(0xFF3A2332),
    text = Color(0xFFFFE9F3),
    accent = Color(0xFFFF9DBF),
    onAccent = Color(0xFF46162E),
    muted = Color(0xFFE3B8CC),
    pageText = Color(0xFFFFE9F3),
    pageMuted = Color(0xFFE3B8CC),
    outline = Color(0xFF94677F),
    error = Color(0xFFFFB4C5)
)

data class SmartReadingState(
    val mode: ReadingMode,
    val reading: AmbientLightReading,
    val isDark: Boolean,
    val palette: ReadingPalette
)

@Composable
fun rememberSmartReadingMode(): Pair<SmartReadingState, (ReadingMode) -> Unit> {

    val context = LocalContext.current.applicationContext
    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: "local"
    val preferences = remember(context) {
        context.getSharedPreferences("luna_reading_preferences", Context.MODE_PRIVATE)
    }
    val key = "reading_mode_$uid"

    // Keep this non-sensitive preference on the device, by account.
    var modeName by rememberSaveable(uid) {
        mutableStateOf(
            preferences.getString(key, ReadingMode.AUTO.name)
                ?: ReadingMode.AUTO.name
        )
    }

    val mode = ReadingMode.entries.firstOrNull { it.name == modeName }
        ?: ReadingMode.AUTO

    val reading = rememberAmbientLight(mode == ReadingMode.AUTO)

    val isDark = when (mode) {
        ReadingMode.AUTO -> reading.available && !reading.failed && reading.dark
        ReadingMode.LIGHT -> false
        ReadingMode.DARK -> true
    }

    val palette = if (isDark) NightReadingPalette else DayReadingPalette

    val onModeChanged: (ReadingMode) -> Unit = { selected ->
        modeName = selected.name
        preferences.edit().putString(key, selected.name).apply()
    }

    return SmartReadingState(mode, reading, isDark, palette) to onModeChanged
}

@Composable
private fun rememberAmbientLight(enabled: Boolean): AmbientLightReading {

    val context = LocalContext.current.applicationContext
    val lifecycleOwner = LocalLifecycleOwner.current

    val sensorManager = remember(context) {
        context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    }

    val lightSensor = remember(sensorManager) {
        sensorManager?.getDefaultSensor(Sensor.TYPE_LIGHT)
    }

    var reading by remember(lightSensor, enabled) {
        mutableStateOf(AmbientLightReading(available = lightSensor != null))
    }

    // Sensor is active only while Auto is selected and this screen is resumed.
    DisposableEffect(sensorManager, lightSensor, enabled, lifecycleOwner) {

        if (!enabled || sensorManager == null || lightSensor == null) {
            onDispose { }
        } else {

            var registered = false

            val listener = object : SensorEventListener {

                override fun onSensorChanged(event: SensorEvent) {
                    if (!registered || event.sensor.type != Sensor.TYPE_LIGHT) return

                    val lux = event.values.firstOrNull() ?: return

                    if (!lux.isFinite() || lux < 0f) return

                    // Hysteresis: avoid flickering near one threshold.
                    // Enter night mode below 20 lux; leave above 40 lux.
                    val shouldBeDark = when {
                        lux < 20f -> true
                        lux > 40f -> false
                        else -> reading.dark
                    }

                    reading = reading.copy(
                        lux = lux,
                        dark = shouldBeDark,
                        listening = true,
                        failed = false
                    )
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                    // No action is required for this reading-mode feature.
                }
            }

            fun startListening() {
                if (registered) return

                registered = runCatching {
                    sensorManager.registerListener(
                        listener,
                        lightSensor,
                        SensorManager.SENSOR_DELAY_NORMAL
                    )
                }.getOrDefault(false)

                reading = reading.copy(
                    listening = registered,
                    lux = null,
                    failed = !registered
                )
            }

            fun stopListening() {
                if (registered) {
                    sensorManager.unregisterListener(listener)
                    registered = false
                }
                reading = reading.copy(listening = false)
            }

            val lifecycle = lifecycleOwner.lifecycle

            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> startListening()
                    Lifecycle.Event.ON_PAUSE,
                    Lifecycle.Event.ON_STOP,
                    Lifecycle.Event.ON_DESTROY -> stopListening()
                    else -> Unit
                }
            }

            lifecycle.addObserver(observer)

            if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                startListening()
            }

            onDispose {
                lifecycle.removeObserver(observer)
                stopListening()
            }
        }
    }

    return reading
}

@Composable
fun ReadingPanel(
    palette: ReadingPalette,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = palette.panel,
            contentColor = palette.text
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content
        )
    }
}

@Composable
fun SmartReadingModePanel(
    state: SmartReadingState,
    onModeChanged: (ReadingMode) -> Unit
) {
    val palette = state.palette

    ReadingPanel(palette) {
        Text(
            "Smart Night Mode",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = palette.text
        )

        Text(
            "Auto adapts to ambient light while you read.",
            color = palette.muted,
            style = MaterialTheme.typography.bodySmall
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ReadingMode.entries.forEach { mode ->
                FilterChip(
                    selected = state.mode == mode,
                    onClick = { onModeChanged(mode) },
                    label = { Text(mode.label) },
                    modifier = Modifier.weight(1f),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = palette.panel,
                        labelColor = palette.text,
                        selectedContainerColor = palette.accent,
                        selectedLabelColor = palette.onAccent
                    )
                )
            }
        }

        Text(
            text = when {
                state.mode != ReadingMode.AUTO ->
                    "Manual ${if (state.isDark) "dark" else "light"} mode"

                !state.reading.available ->
                    "Light sensor unavailable. Choose Light or Dark manually."

                state.reading.failed ->
                    "Unable to read the light sensor. Choose a manual mode."

                state.reading.lux == null ->
                    "Waiting for ambient light reading..."

                else ->
                    "Ambient light: ${String.format(Locale.US, "%.1f", state.reading.lux)} lux"
            },
            color = palette.muted,
            style = MaterialTheme.typography.bodySmall
        )

        Text(
            text = if (state.isDark) "● Night reading" else "● Day reading",
            fontWeight = FontWeight.SemiBold,
            color = palette.accent,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
