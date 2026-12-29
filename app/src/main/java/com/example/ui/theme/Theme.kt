package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MonochromaticBlueColorScheme = lightColorScheme(
    primary = SapphireBlue,
    onPrimary = PureWhite,
    primaryContainer = SapphireTintMedium,
    onPrimaryContainer = MidnightNavy,
    secondary = SteelBlue,
    onSecondary = PureWhite,
    secondaryContainer = SteelTintSoft,
    onSecondaryContainer = MidnightNavy,
    tertiary = MidnightNavy,
    onTertiary = PureWhite,
    tertiaryContainer = NavyTintSoft,
    onTertiaryContainer = MidnightNavy,
    background = BackgroundIce,
    onBackground = MidnightNavy,
    surface = PureWhite,
    onSurface = MidnightNavy,
    surfaceVariant = BackgroundIce,
    onSurfaceVariant = SteelBlue,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = BackgroundIce,
    surfaceContainer = BackgroundIce,
    surfaceContainerHigh = SapphireTintSoft,
    surfaceContainerHighest = SapphireTintMedium,
    outline = SilverBlue,
    outlineVariant = SilverBorder,
    error = MidnightNavy,
    onError = PureWhite,
    errorContainer = NavyTintSoft,
    onErrorContainer = MidnightNavy
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun MyPeriodDiaryTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MonochromaticBlueColorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
