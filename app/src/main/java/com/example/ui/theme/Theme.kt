package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PadColorScheme = darkColorScheme(
    primary = SystemBlue,
    onPrimary = LabelWhite,
    primaryContainer = WeatherBlueTop,
    onPrimaryContainer = LabelWhite,
    secondary = AirplaneOrange,
    onSecondary = LabelWhite,
    tertiary = CellularGreen,
    onTertiary = LabelWhite,
    background = DeepNavy,
    onBackground = LabelWhite,
    surface = ColorTokens.ModalSurface,
    onSurface = LabelWhite,
    surfaceVariant = ControlTileDark,
    onSurfaceVariant = LabelWhiteMuted,
    outline = FrostWhiteBorder,
    outlineVariant = FrostWhiteBorderSubtle,
    error = CalendarRed,
    onError = LabelWhite
)

private object ColorTokens {
    val ModalSurface = androidx.compose.ui.graphics.Color(0xE6161F35)
}

val PadShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun PadHomeTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PadColorScheme,
        typography = PadTypography,
        shapes = PadShapes,
        content = content
    )
}
