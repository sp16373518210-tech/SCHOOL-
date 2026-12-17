package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SchoolColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = Color.White,
    primaryContainer = NavySecondary,
    onPrimaryContainer = Color.White,
    secondary = LimeAccent,
    onSecondary = NavyPrimary,
    secondaryContainer = LimeSoft,
    onSecondaryContainer = NavyPrimary,
    tertiary = StatusGoodFg,
    onTertiary = Color.White,
    background = AppBackground,
    onBackground = TextPrimary,
    surface = CardSurface,
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = TextSecondary,
    outline = SoftBorder,
    error = StatusBadFg,
    onError = Color.White,
    errorContainer = StatusBadBg,
    onErrorContainer = StatusBadFg
)

private val SchoolShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SchoolAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SchoolColorScheme,
        typography = Typography,
        shapes = SchoolShapes,
        content = content
    )
}
