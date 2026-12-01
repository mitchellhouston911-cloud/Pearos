package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val PearLightColorScheme = lightColorScheme(
    primary = PearBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6EAFF),
    onPrimaryContainer = Color(0xFF002B5B),
    secondary = PearViolet,
    onSecondary = Color.White,
    tertiary = PearEmerald,
    onTertiary = Color.White,
    background = PearLightBackground,
    onBackground = PearLightOnSurface,
    surface = PearLightSurface,
    onSurface = PearLightOnSurface,
    surfaceVariant = PearLightSurfaceVariant,
    onSurfaceVariant = PearLightSecondaryText,
    error = PearCrimson,
    onError = Color.White
)

private val PearDarkColorScheme = darkColorScheme(
    primary = PearBlueBright,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF003B73),
    onPrimaryContainer = Color(0xFFD6EAFF),
    secondary = Color(0xFF8B5CF6),
    onSecondary = Color.White,
    tertiary = PearEmerald,
    onTertiary = Color.Black,
    background = PearDarkBackground,
    onBackground = PearDarkOnSurface,
    surface = PearDarkSurface,
    onSurface = PearDarkOnSurface,
    surfaceVariant = PearDarkSurfaceVariant,
    onSurfaceVariant = PearDarkSecondaryText,
    error = PearCrimson,
    onError = Color.White
)

val PearShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun PearOsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> PearDarkColorScheme
        else -> PearLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = PearTypography,
        shapes = PearShapes,
        content = content
    )
}
