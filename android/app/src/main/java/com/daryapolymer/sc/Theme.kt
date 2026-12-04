package com.daryapolymer.sc

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection

// Tokens from ui-ux-pro-max "Minimalism & Swiss Style": navy primary, blue secondary, green accent.
private val Light = lightColorScheme(
    primary = Color(0xFF1E3A5F), onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE6F3), onPrimaryContainer = Color(0xFF0F2540),
    secondary = Color(0xFF2563EB), onSecondary = Color.White,
    secondaryContainer = Color(0xFFE1EAFD), onSecondaryContainer = Color(0xFF0F2E73),
    tertiary = Color(0xFF047857), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD1FAE5), onTertiaryContainer = Color(0xFF064E3B),
    background = Color(0xFFF8FAFC), onBackground = Color(0xFF0F172A),
    surface = Color(0xFFF8FAFC), onSurface = Color(0xFF0F172A),
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color.White,
    surfaceContainer = Color(0xFFF1F3F5), surfaceContainerHigh = Color(0xFFEDF0F4),
    surfaceVariant = Color(0xFFF1F3F5), onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFF94A3B8), outlineVariant = Color(0xFFE4E7EB),
    error = Color(0xFFDC2626), onError = Color.White,
)

private val Dark = darkColorScheme(
    primary = Color(0xFF9DBCE3), onPrimary = Color(0xFF0B1E35),
    primaryContainer = Color(0xFF1E3A5F), onPrimaryContainer = Color(0xFFDCE6F3),
    secondary = Color(0xFF93B4FA), onSecondary = Color(0xFF0F2E73),
    secondaryContainer = Color(0xFF1E3A8A), onSecondaryContainer = Color(0xFFE1EAFD),
    tertiary = Color(0xFF6EE7B7), onTertiary = Color(0xFF064E3B),
    tertiaryContainer = Color(0xFF065F46), onTertiaryContainer = Color(0xFFD1FAE5),
    background = Color(0xFF0B1220), onBackground = Color(0xFFE2E8F0),
    surface = Color(0xFF0B1220), onSurface = Color(0xFFE2E8F0),
    surfaceContainerLowest = Color(0xFF080E19), surfaceContainerLow = Color(0xFF111A2B),
    surfaceContainer = Color(0xFF162033), surfaceContainerHigh = Color(0xFF1C2740),
    surfaceVariant = Color(0xFF1C2740), onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF64748B), outlineVariant = Color(0xFF243049),
    error = Color(0xFFF87171), onError = Color(0xFF450A0A),
)

private val Vazir = FontFamily(Font(R.font.vazirmatn_regular), Font(R.font.vazirmatn_bold, FontWeight.Bold))

private val AppTypography = Typography().run {
    Typography(
        displayLarge = displayLarge.copy(fontFamily = Vazir), displayMedium = displayMedium.copy(fontFamily = Vazir),
        displaySmall = displaySmall.copy(fontFamily = Vazir), headlineLarge = headlineLarge.copy(fontFamily = Vazir),
        headlineMedium = headlineMedium.copy(fontFamily = Vazir), headlineSmall = headlineSmall.copy(fontFamily = Vazir),
        titleLarge = titleLarge.copy(fontFamily = Vazir), titleMedium = titleMedium.copy(fontFamily = Vazir),
        titleSmall = titleSmall.copy(fontFamily = Vazir), bodyLarge = bodyLarge.copy(fontFamily = Vazir),
        bodyMedium = bodyMedium.copy(fontFamily = Vazir), bodySmall = bodySmall.copy(fontFamily = Vazir),
        labelLarge = labelLarge.copy(fontFamily = Vazir), labelMedium = labelMedium.copy(fontFamily = Vazir),
        labelSmall = labelSmall.copy(fontFamily = Vazir),
    )
}

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Dark else Light, typography = AppTypography) {
        // The whole UI is Persian, so force RTL regardless of the device language.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl, content = content)
    }
}
