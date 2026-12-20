package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class DynamicAppTheme(
    val primaryBg: Color = PrimaryBg,
    val secondaryBg: Color = SecondaryBg,
    val cardBg: Color = CardBg,
    val textPrimary: Color = TextPrimary,
    val textSecondary: Color = TextSecondary,
    val accentColor: Color = AccentAmber,
    val primaryButtonBg: Color = PrimaryBlue,
    val borderColor: Color = BorderLight,
    val successColor: Color = SuccessGreen,
    val dangerColor: Color = DangerRed,
    val warningColor: Color = WarningAmber
)

val LocalAppTheme = staticCompositionLocalOf { DynamicAppTheme() }

fun parseHexColor(hex: String?, fallback: Color): Color {
    if (hex.isNullOrBlank()) return fallback
    return try {
        val cleaned = hex.trim().removePrefix("#")
        val full = when (cleaned.length) {
            6 -> "FF$cleaned"
            8 -> cleaned
            else -> return fallback
        }
        Color(full.toLong(16))
    } catch (_: Exception) {
        fallback
    }
}

fun buildDynamicThemeFromMap(themeMap: Map<String, String>): DynamicAppTheme {
    if (themeMap.isEmpty()) return DynamicAppTheme()
    return DynamicAppTheme(
        primaryBg = parseHexColor(themeMap["primary-bg"], PrimaryBg),
        secondaryBg = parseHexColor(themeMap["secondary-bg"], SecondaryBg),
        cardBg = parseHexColor(themeMap["card-bg"], CardBg),
        textPrimary = parseHexColor(themeMap["text-primary"], TextPrimary),
        textSecondary = parseHexColor(themeMap["text-secondary"], TextSecondary),
        accentColor = parseHexColor(themeMap["accent-color"], AccentAmber),
        primaryButtonBg = parseHexColor(themeMap["primary-button-bg"], PrimaryBlue),
        borderColor = parseHexColor(themeMap["border-color"], BorderLight),
        successColor = parseHexColor(themeMap["success-color"], SuccessGreen),
        dangerColor = parseHexColor(themeMap["danger-color"], DangerRed),
        warningColor = parseHexColor(themeMap["warning-color"], WarningAmber)
    )
}

@Composable
fun KheloFreeFireTheme(
    dynamicTheme: DynamicAppTheme = DynamicAppTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = lightColorScheme(
        primary = dynamicTheme.primaryButtonBg,
        onPrimary = Color.White,
        secondary = dynamicTheme.accentColor,
        onSecondary = TextPrimary,
        tertiary = dynamicTheme.successColor,
        background = dynamicTheme.primaryBg,
        onBackground = dynamicTheme.textPrimary,
        surface = dynamicTheme.secondaryBg,
        onSurface = dynamicTheme.textPrimary,
        surfaceVariant = dynamicTheme.cardBg,
        onSurfaceVariant = dynamicTheme.textSecondary,
        outline = dynamicTheme.borderColor,
        error = dynamicTheme.dangerColor,
        onError = Color.White
    )

    CompositionLocalProvider(LocalAppTheme provides dynamicTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            content = content
        )
    }
}
