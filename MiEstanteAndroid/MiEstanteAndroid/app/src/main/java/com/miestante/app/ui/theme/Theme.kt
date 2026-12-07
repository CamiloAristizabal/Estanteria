package com.miestante.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val DarkBackground = Color(0xFF0F0F12)
val DarkSurface = Color(0xFF1A1A20)
val DarkSurfaceElevated = Color(0xFF24242C)
val DarkBorder = Color(0xFF2E2E38)
val ShelfWood = Color(0xFF261E19)
val ShelfHighlight = Color(0xFF3A2D25)

val OrangeAccent = Color(0xFFFF6D00)
val OrangeSoft = Color(0xFFFF8F3F)
val TextPrimary = Color(0xFFF5F5F7)
val TextSecondary = Color(0xFF9E9EA8)
val SuccessGreen = Color(0xFF4CAF50)
val ErrorRed = Color(0xFFEF5350)

private val ForcedDarkColorScheme = darkColorScheme(
    primary = OrangeAccent,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF3D1F00),
    onPrimaryContainer = OrangeSoft,
    secondary = OrangeSoft,
    onSecondary = Color.Black,
    background = DarkBackground,
    onBackground = TextPrimary,
    surface = DarkSurface,
    onSurface = TextPrimary,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = DarkBorder,
    error = ErrorRed,
    onError = Color.White
)

private val AppTypography = Typography(
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        color = TextPrimary
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        color = TextPrimary
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        color = TextPrimary
    ),
    bodyLarge = TextStyle(
        fontSize = 16.sp,
        color = TextPrimary
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        color = TextSecondary
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        color = TextSecondary
    )
)

@Composable
fun MiEstanteTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ForcedDarkColorScheme,
        typography = AppTypography,
        content = content
    )
}
