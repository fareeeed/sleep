package com.sleepflow.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class SleepFlowColors(
    val primaryBackground: Color,
    val secondaryBackground: Color,
    val cardBackground: Color,
    val elevatedCard: Color,
    val primaryPurple: Color,
    val secondaryPurple: Color,
    val accentBlue: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val success: Color,
    val borderSubtle: Color
)

private val DarkSleepFlowColors = SleepFlowColors(
    primaryBackground = PrimaryBackgroundDark,
    secondaryBackground = SecondaryBackgroundDark,
    cardBackground = CardBackgroundDark,
    elevatedCard = ElevatedCardDark,
    primaryPurple = PrimaryPurple,
    secondaryPurple = SecondaryPurple,
    accentBlue = AccentBlue,
    primaryText = PrimaryTextDark,
    secondaryText = SecondaryTextDark,
    success = SuccessGreen,
    borderSubtle = PrimaryPurple.copy(alpha = 0.20f)
)

private val LightSleepFlowColors = SleepFlowColors(
    primaryBackground = PrimaryBackgroundLight,
    secondaryBackground = SecondaryBackgroundLight,
    cardBackground = CardBackgroundLight,
    elevatedCard = ElevatedCardLight,
    primaryPurple = PrimaryPurpleLight,
    secondaryPurple = SecondaryPurpleLight,
    accentBlue = AccentBlueLight,
    primaryText = PrimaryTextLight,
    secondaryText = SecondaryTextLight,
    success = SuccessGreenLight,
    borderSubtle = PrimaryPurpleLight.copy(alpha = 0.16f)
)

val LocalSleepFlowColors = staticCompositionLocalOf { DarkSleepFlowColors }

private val DarkMaterialScheme = darkColorScheme(
    primary = PrimaryPurple,
    onPrimary = PrimaryTextDark,
    secondary = AccentBlue,
    onSecondary = PrimaryBackgroundDark,
    tertiary = SecondaryPurple,
    background = PrimaryBackgroundDark,
    onBackground = PrimaryTextDark,
    surface = CardBackgroundDark,
    onSurface = PrimaryTextDark,
    surfaceVariant = ElevatedCardDark,
    onSurfaceVariant = SecondaryTextDark
)

private val LightMaterialScheme = lightColorScheme(
    primary = PrimaryPurpleLight,
    onPrimary = Color.White,
    secondary = AccentBlueLight,
    onSecondary = Color.White,
    tertiary = SecondaryPurpleLight,
    background = PrimaryBackgroundLight,
    onBackground = PrimaryTextLight,
    surface = CardBackgroundLight,
    onSurface = PrimaryTextLight,
    surfaceVariant = ElevatedCardLight,
    onSurfaceVariant = SecondaryTextLight
)

object SleepFlowTheme {
    val colors: SleepFlowColors
        @Composable get() = LocalSleepFlowColors.current
}

@Composable
fun SleepFlowTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val customColors = if (darkTheme) DarkSleepFlowColors else LightSleepFlowColors
    val materialScheme = if (darkTheme) DarkMaterialScheme else LightMaterialScheme

    CompositionLocalProvider(LocalSleepFlowColors provides customColors) {
        MaterialTheme(
            colorScheme = materialScheme,
            typography = SleepFlowTypography,
            content = content
        )
    }
}
