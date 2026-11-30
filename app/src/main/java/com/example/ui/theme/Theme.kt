package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.domain.model.FontScaleOption
import com.example.domain.model.ThemeMode

private val HavadethDarkColorScheme = darkColorScheme(
    primary = RoyalPurplePrimary,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = RoyalPurpleContainer,
    onPrimaryContainer = PrimaryTextLight,
    secondary = GoldAccent,
    onSecondary = Color(0xFF1F1600),
    secondaryContainer = GoldContainer,
    onSecondaryContainer = GoldAccent,
    tertiary = NoteEmeraldDark,
    onTertiary = Color(0xFF002116),
    background = DeepObsidianBg,
    onBackground = PrimaryTextLight,
    surface = RoyalNightSurface,
    onSurface = PrimaryTextLight,
    surfaceVariant = RoyalNightSurfaceHigh,
    onSurfaceVariant = SecondaryTextLight,
    surfaceContainerLow = RoyalNightSurface,
    surfaceContainer = RoyalNightSurfaceHigh,
    surfaceContainerHigh = RoyalNightSurfaceHighest,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = ErrorRoseDark,
    onError = Color(0xFF330606)
)

private val HavadethLightColorScheme = lightColorScheme(
    primary = RoyalPurpleLightPrimary,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = RoyalPurpleLightContainer,
    onPrimaryContainer = Color(0xFF2E1065),
    secondary = GoldAccentDark,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = GoldLightContainer,
    onSecondaryContainer = Color(0xFF451A03),
    tertiary = NoteEmeraldLight,
    onTertiary = Color(0xFFFFFFFF),
    background = LightLavenderBg,
    onBackground = PrimaryTextDark,
    surface = LightCardSurface,
    onSurface = PrimaryTextDark,
    surfaceVariant = LightSurfaceHigh,
    onSurfaceVariant = SecondaryTextDark,
    surfaceContainerLow = LightCardSurface,
    surfaceContainer = LightSurfaceHigh,
    surfaceContainerHigh = LightSurfaceHighest,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = ErrorRoseLight,
    onError = Color(0xFFFFFFFF)
)

val HavadethShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

data class HavadethExtraColors(
    val goldAccent: Color,
    val noteAccent: Color,
    val isDark: Boolean
)

val LocalExtraColors = compositionLocalOf {
    HavadethExtraColors(
        goldAccent = GoldAccent,
        noteAccent = NoteEmeraldDark,
        isDark = true
    )
}

@Composable
fun HavadethTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    fontScaleOption: FontScaleOption = FontScaleOption.NORMAL,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (isDark) HavadethDarkColorScheme else HavadethLightColorScheme
    val extraColors = HavadethExtraColors(
        goldAccent = if (isDark) GoldAccent else GoldAccentDark,
        noteAccent = if (isDark) NoteEmeraldDark else NoteEmeraldLight,
        isDark = isDark
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !isDark
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalExtraColors provides extraColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildHavadethTypography(fontScaleOption.scale),
            shapes = HavadethShapes,
            content = content
        )
    }
}
