package com.example.ui.theme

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

private val LightColorScheme = lightColorScheme(
    primary = BlueprintNavy,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD7E5F7),
    onPrimaryContainer = BlueprintNavyDark,
    secondary = SignalCoral,
    onSecondary = Color.White,
    secondaryContainer = SignalCoralSoft,
    onSecondaryContainer = Color(0xFF4D1A08),
    tertiary = MintConnected,
    onTertiary = Color.White,
    tertiaryContainer = MintConnectedContainer,
    onTertiaryContainer = Color(0xFF0A3822),
    background = PaperCanvas,
    onBackground = InkCharcoal,
    surface = PaperSurface,
    onSurface = InkCharcoal,
    surfaceVariant = PaperVariant,
    onSurfaceVariant = InkMuted,
    outline = OutlineWarm
)

private val DarkColorScheme = darkColorScheme(
    primary = BlueprintNavyLight,
    onPrimary = BlueprintNavyDark,
    primaryContainer = BlueprintNavy,
    onPrimaryContainer = Color(0xFFE3EEFC),
    secondary = SignalCoralDark,
    onSecondary = Color(0xFF4A1806),
    secondaryContainer = Color(0xFF6B2A14),
    onSecondaryContainer = SignalCoralSoft,
    tertiary = Color(0xFF6AD5A0),
    onTertiary = Color(0xFF073820),
    tertiaryContainer = Color(0xFF145234),
    onTertiaryContainer = MintConnectedContainer,
    background = DarkCanvas,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkInkMuted,
    outline = DarkOutline
)

@Composable
fun P21LabelerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
