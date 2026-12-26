package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.settings.AccentTheme
import com.example.settings.AppLanguage
import com.example.settings.ThemeMode

@Immutable
data class HridayBrandColors(
    val gradientStart: Color,
    val gradientEnd: Color,
    val glassSurface: Color,
    val glassBorder: Color,
    val keypadSurface: Color,
    val keypadOperator: Color,
    val success: Color,
    val danger: Color,
    val isDark: Boolean
) {
    val primaryBrush: Brush
        get() = Brush.linearGradient(listOf(gradientStart, gradientEnd))
}

val LocalBrandColors = staticCompositionLocalOf {
    HridayBrandColors(
        gradientStart = VioletGlow,
        gradientEnd = CyanGlow,
        glassSurface = ObsidianCard.copy(alpha = 0.78f),
        glassBorder = VioletGlow.copy(alpha = 0.28f),
        keypadSurface = Color(0xFF161C38),
        keypadOperator = Color(0xFF231D47),
        success = SuccessEmerald,
        danger = DangerRose,
        isDark = true
    )
}

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun HridayCalculatorTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    accentTheme: AccentTheme = AccentTheme.PURPLE_CYAN,
    language: AppLanguage = AppLanguage.EN,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val primary = Color(accentTheme.primaryHex)
    val secondary = Color(accentTheme.secondaryHex)
    val tertiary = Color(accentTheme.tertiaryHex)

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = primary,
            onPrimary = Color.White,
            primaryContainer = primary.copy(alpha = 0.22f),
            onPrimaryContainer = Color(0xFFEDE9FE),
            secondary = secondary,
            onSecondary = Color(0xFF062028),
            secondaryContainer = secondary.copy(alpha = 0.2f),
            onSecondaryContainer = Color(0xFFCFFAFE),
            tertiary = tertiary,
            onTertiary = Color(0xFF1E1038),
            background = ObsidianBg,
            onBackground = ObsidianText,
            surface = ObsidianSurface,
            onSurface = ObsidianText,
            surfaceContainerLowest = ObsidianBg,
            surfaceContainerLow = ObsidianSurface,
            surfaceContainer = ObsidianCard,
            surfaceContainerHigh = ObsidianCardHigh,
            surfaceVariant = ObsidianCard,
            onSurfaceVariant = ObsidianMuted,
            outline = ObsidianOutline,
            outlineVariant = ObsidianOutline.copy(alpha = 0.55f),
            error = DangerRose
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = Color.White,
            primaryContainer = primary.copy(alpha = 0.14f),
            onPrimaryContainer = Color(0xFF2E1065),
            secondary = secondary,
            onSecondary = Color.White,
            secondaryContainer = secondary.copy(alpha = 0.14f),
            onSecondaryContainer = Color(0xFF083344),
            tertiary = tertiary,
            onTertiary = Color.White,
            background = PearlBg,
            onBackground = PearlText,
            surface = PearlSurface,
            onSurface = PearlText,
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = PearlSurface,
            surfaceContainer = PearlCard,
            surfaceContainerHigh = PearlCardHigh,
            surfaceVariant = PearlCard,
            onSurfaceVariant = PearlMuted,
            outline = PearlOutline,
            outlineVariant = PearlOutline.copy(alpha = 0.65f),
            error = DangerRose
        )
    }

    val brand = HridayBrandColors(
        gradientStart = primary,
        gradientEnd = secondary,
        glassSurface = if (darkTheme) ObsidianCard.copy(alpha = 0.80f) else PearlSurface.copy(alpha = 0.86f),
        glassBorder = if (darkTheme) primary.copy(alpha = 0.28f) else primary.copy(alpha = 0.20f),
        keypadSurface = if (darkTheme) Color(0xFF141933) else Color(0xFFFFFFFF),
        keypadOperator = if (darkTheme) primary.copy(alpha = 0.22f) else primary.copy(alpha = 0.12f),
        success = SuccessEmerald,
        danger = DangerRose,
        isDark = darkTheme
    )

    CompositionLocalProvider(LocalBrandColors provides brand) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildAppTypography(isBengali = language == AppLanguage.BN),
            shapes = AppShapes,
            content = content
        )
    }
}
