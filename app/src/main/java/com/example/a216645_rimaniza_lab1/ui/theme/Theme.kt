
package com.example.a216645_rimaniza_lab1.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LunaLightColors = lightColorScheme(
    primary = Color(0xFF8A3158),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE8F0),
    onPrimaryContainer = Color(0xFF581838),

    secondary = Color(0xFFA94770),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF8C9D9),
    onSecondaryContainer = Color(0xFF581838),

    background = Color(0xFFFFF7FA),
    onBackground = Color(0xFF581838),

    surface = Color(0xFFFFF7FA),
    onSurface = Color(0xFF581838),

    surfaceVariant = Color(0xFFFFE8F0),
    onSurfaceVariant = Color(0xFF8A3158)
)

private val LunaDarkColors = darkColorScheme(
    primary = Color(0xFFFFB1CE),
    onPrimary = Color(0xFF581838),
    primaryContainer = Color(0xFF8A3158),
    onPrimaryContainer = Color(0xFFFFE8F0),

    secondary = Color(0xFFF8C9D9),
    onSecondary = Color(0xFF581838),

    background = Color(0xFF27141D),
    onBackground = Color(0xFFFFE8F0),

    surface = Color(0xFF35202A),
    onSurface = Color(0xFFFFE8F0)
)

@Composable
fun LunaCycleTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >=
                Build.VERSION_CODES.S -> {
            if (darkTheme) {
                dynamicDarkColorScheme(context)
            } else {
                dynamicLightColorScheme(context)
            }
        }

        darkTheme -> LunaDarkColors

        else -> LunaLightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
