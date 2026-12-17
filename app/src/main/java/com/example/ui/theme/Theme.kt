package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = Terracotta,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE7E1),
    onPrimaryContainer = TerracottaDeep,
    secondary = InkDarkAction,
    onSecondary = Color.White,
    secondaryContainer = PaperElevated,
    onSecondaryContainer = InkPrimary,
    tertiary = StageScheduledHex,
    onTertiary = Color.White,
    background = PaperCream,
    onBackground = InkPrimary,
    surface = PaperCard,
    onSurface = InkPrimary,
    surfaceVariant = PaperElevated,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = PaperCard,
    surfaceContainerLow = PaperSubtle,
    surfaceContainer = PaperElevated,
    surfaceContainerHigh = Color(0xFFEDE8DF),
    outline = PaperBorder,
    outlineVariant = PaperBorderWarm,
    error = DangerRed,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = Terracotta,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF471B12),
    onPrimaryContainer = TerracottaLight,
    secondary = SlateInk,
    onSecondary = InkDarkAction,
    secondaryContainer = SlateElevated,
    onSecondaryContainer = SlateInk,
    tertiary = StageScheduledHex,
    onTertiary = Color.White,
    background = SlateBg,
    onBackground = SlateInk,
    surface = SlateCard,
    onSurface = SlateInk,
    surfaceVariant = SlateSubtle,
    onSurfaceVariant = SlateMuted,
    surfaceContainerLowest = Color(0xFF10151B),
    surfaceContainerLow = SlateSubtle,
    surfaceContainer = SlateCard,
    surfaceContainerHigh = SlateElevated,
    outline = SlateBorder,
    outlineVariant = Color(0xFF232C37),
    error = Color(0xFFEF4444),
    onError = Color.White
)

@Immutable
data class PostNoteExtendedColors(
    val isDark: Boolean,
    val cardBorder: Color,
    val subtleSurface: Color,
    val mutedText: Color,
    val terracotta: Color,
    val terracottaDeep: Color
)

val LocalPostNoteColors = staticCompositionLocalOf {
    PostNoteExtendedColors(
        isDark = false,
        cardBorder = PaperBorder,
        subtleSurface = PaperElevated,
        mutedText = InkMuted,
        terracotta = Terracotta,
        terracottaDeep = TerracottaDeep
    )
}

@Composable
fun PostNoteTheme(
    themeMode: String = "system",
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode.lowercase()) {
        "dark" -> true
        "light" -> false
        else -> systemDark
    }
    val colorScheme = if (useDark) DarkColorScheme else LightColorScheme
    val extended = if (useDark) {
        PostNoteExtendedColors(
            isDark = true,
            cardBorder = SlateBorder,
            subtleSurface = SlateSubtle,
            mutedText = SlateMuted,
            terracotta = Terracotta,
            terracottaDeep = TerracottaLight
        )
    } else {
        PostNoteExtendedColors(
            isDark = false,
            cardBorder = PaperBorder,
            subtleSurface = PaperElevated,
            mutedText = InkMuted,
            terracotta = Terracotta,
            terracottaDeep = TerracottaDeep
        )
    }

    CompositionLocalProvider(LocalPostNoteColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PostNoteTypography,
            shapes = PostNoteShapes,
            content = content
        )
    }
}
