package com.studentgrowthos.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext

private val LightColors = lightColorScheme(
    primary = PrimaryIndigo,
    secondary = AccentTeal,
    tertiary = PrimaryViolet,
    background = LightBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    error = DangerRed
)

private val DarkColors = darkColorScheme(
    primary = PrimaryIndigo,
    secondary = AccentTeal,
    tertiary = PrimaryViolet,
    background = DarkBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    error = DangerRed
)

/** Signature brand gradient used on hero cards, buttons and streak badges. */
val BrandGradient = Brush.linearGradient(listOf(PrimaryIndigo, PrimaryViolet))

@Composable
fun StudentGrowthOSTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
