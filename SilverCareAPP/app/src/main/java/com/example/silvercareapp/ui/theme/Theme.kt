package com.example.silvercareapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// 浅色配色 — 与设计稿保持一致
private val LightColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = PrimaryForeground,
    primaryContainer = PrimaryLight,
    onPrimaryContainer = PrimaryDark,
    secondary = PrimaryHover,
    onSecondary = PrimaryForeground,
    tertiary = StateInfo,
    onTertiary = PrimaryForeground,
    background = Background,
    onBackground = Foreground,
    surface = Card,
    onSurface = CardForeground,
    surfaceVariant = Muted,
    onSurfaceVariant = MutedForeground,
    surfaceTint = Primary,
    outline = Border,
    outlineVariant = Border,
    error = StateError,
    onError = PrimaryForeground,
    errorContainer = StateError.copy(alpha = 0.1f),
    onErrorContainer = StateError,
)

// 深色配色 — 暖色系夜间模式
private val DarkColorScheme = darkColorScheme(
    primary = PrimaryDarkTheme,
    onPrimary = PrimaryForeground,
    primaryContainer = PrimaryLightDark,
    onPrimaryContainer = PrimaryHoverDark,
    secondary = PrimaryHoverDark,
    onSecondary = PrimaryForeground,
    tertiary = StateInfoDark,
    onTertiary = PrimaryForeground,
    background = BackgroundDark,
    onBackground = ForegroundDark,
    surface = CardDark,
    onSurface = CardForegroundDark,
    surfaceVariant = MutedDark,
    onSurfaceVariant = MutedForegroundDark,
    surfaceTint = PrimaryDarkTheme,
    outline = BorderDark,
    outlineVariant = BorderDark,
    error = StateErrorDark,
    onError = PrimaryForeground,
    errorContainer = StateErrorDark.copy(alpha = 0.1f),
    onErrorContainer = StateErrorDark,
)

@Composable
fun SilverCareAPPTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
