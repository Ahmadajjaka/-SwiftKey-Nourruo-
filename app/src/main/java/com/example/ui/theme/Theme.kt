package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

enum class AppThemeMode(val code: Int) {
    SYSTEM(0),
    IVORY_LIGHT(1),
    DARK(2),
    GREEN_WHITE(3);

    companion object {
        fun fromCode(code: Int): AppThemeMode = entries.firstOrNull { it.code == code } ?: IVORY_LIGHT
    }
}

private val LightColors = lightColorScheme(
    primary = EmeraldDeep,
    onPrimary = Color.White,
    primaryContainer = EmeraldSoft,
    onPrimaryContainer = EmeraldDark,
    secondary = GoldChampagne,
    onSecondary = EmeraldDark,
    secondaryContainer = GoldLight,
    onSecondaryContainer = InkPrimary,
    tertiary = EmeraldRich,
    onTertiary = Color.White,
    background = IvoryBg,
    onBackground = InkPrimary,
    surface = IvoryPaper,
    onSurface = InkPrimary,
    surfaceVariant = IvoryMuted,
    onSurfaceVariant = InkSecondary,
    outline = IvoryBorder,
    error = SemanticError,
    onError = Color.White
)

private val GreenWhiteColors = lightColorScheme(
    primary = EmeraldDeep,
    onPrimary = Color.White,
    primaryContainer = EmeraldSoft,
    onPrimaryContainer = EmeraldDark,
    secondary = EmeraldRich,
    onSecondary = Color.White,
    secondaryContainer = GreenWhiteVariant,
    onSecondaryContainer = EmeraldDark,
    tertiary = GoldChampagne,
    onTertiary = EmeraldDark,
    background = GreenWhiteBg,
    onBackground = InkPrimary,
    surface = GreenWhiteSurface,
    onSurface = InkPrimary,
    surfaceVariant = GreenWhiteVariant,
    onSurfaceVariant = InkSecondary,
    outline = GreenWhiteBorder,
    error = SemanticError,
    onError = Color.White
)

private val DarkColors = darkColorScheme(
    primary = EmeraldRich,
    onPrimary = Color.White,
    primaryContainer = EmeraldDark,
    onPrimaryContainer = GoldLight,
    secondary = GoldChampagne,
    onSecondary = EmeraldNight,
    secondaryContainer = Color(0xFF332A17),
    onSecondaryContainer = GoldLight,
    tertiary = GoldBright,
    onTertiary = EmeraldNight,
    background = DarkBg,
    onBackground = DarkInkPrimary,
    surface = DarkSurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkInkSecondary,
    outline = DarkBorder,
    error = Color(0xFFE57373),
    onError = Color.Black
)

val NoorShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun NoorWaRahmaTheme(
    themeMode: AppThemeMode = AppThemeMode.IVORY_LIGHT,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeMode) {
        AppThemeMode.SYSTEM -> if (darkTheme) DarkColors else LightColors
        AppThemeMode.IVORY_LIGHT -> LightColors
        AppThemeMode.DARK -> DarkColors
        AppThemeMode.GREEN_WHITE -> GreenWhiteColors
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NoorTypography,
            shapes = NoorShapes,
            content = content
        )
    }
}
