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

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryLight,
    onPrimary = SlateNavyDark,
    primaryContainer = PrimaryDark,
    onPrimaryContainer = Color.White,
    secondary = SecondaryEmerald,
    onSecondary = Color.White,
    tertiary = TertiaryCyan,
    background = SlateNavyDark,
    onBackground = Color.White,
    surface = SlateSurfaceDark,
    onSurface = Color.White,
    surfaceVariant = SlateCardDark,
    onSurfaceVariant = Color(0xFFCBD5E1),
    error = EmergencyRed,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = Color.White,
    primaryContainer = PrimaryContainerLight,
    onPrimaryContainer = OnPrimaryContainerLight,
    secondary = SecondaryEmerald,
    onSecondary = Color.White,
    tertiary = TertiaryCyan,
    background = NeutralBackgroundLight,
    onBackground = SlateTextPrimary,
    surface = NeutralSurfaceLight,
    onSurface = SlateTextPrimary,
    surfaceVariant = NeutralCardLight,
    onSurfaceVariant = SlateTextSecondary,
    outline = SleekBorderLight,
    error = EmergencyRed,
    onError = Color.White
)

@Composable
fun NexusHealthTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Use intentional health brand colors
    content: @Composable () -> Unit,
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
        typography = Typography,
        content = content
    )
}

