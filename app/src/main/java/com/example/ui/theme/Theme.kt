package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val IronPulseDarkColorScheme = darkColorScheme(
    primary = VoltLime,
    onPrimary = OnVoltLime,
    primaryContainer = ColorTokens.PrimaryContainer,
    onPrimaryContainer = VoltLime,
    secondary = ElectricTeal,
    onSecondary = OnElectricTeal,
    secondaryContainer = ColorTokens.SecondaryContainer,
    onSecondaryContainer = ElectricTeal,
    tertiary = SkyCyan,
    onTertiary = ObsidianBg,
    tertiaryContainer = ColorTokens.TertiaryContainer,
    onTertiaryContainer = SkyCyan,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = CharcoalSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLow = CharcoalSurface,
    surfaceContainer = SlateCard,
    surfaceContainerHigh = SlateElevated,
    outline = SlateBorder,
    outlineVariant = ColorTokens.SubtleBorder,
    error = CoralRose,
    onError = ObsidianBg,
    errorContainer = ColorTokens.ErrorContainer,
    onErrorContainer = CoralRose,
)

private object ColorTokens {
    val PrimaryContainer = androidx.compose.ui.graphics.Color(0xFF23300E)
    val SecondaryContainer = androidx.compose.ui.graphics.Color(0xFF102E2B)
    val TertiaryContainer = androidx.compose.ui.graphics.Color(0xFF10293B)
    val ErrorContainer = androidx.compose.ui.graphics.Color(0xFF3A1620)
    val SubtleBorder = androidx.compose.ui.graphics.Color(0xFF1E2936)
}

val IronPulseShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun IronPulseTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = IronPulseDarkColorScheme,
        typography = IronPulseTypography,
        shapes = IronPulseShapes,
        content = content
    )
}
