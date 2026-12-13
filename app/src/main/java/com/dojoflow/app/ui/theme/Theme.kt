package com.dojoflow.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = CrimsonEmber,
    onPrimary = Color.White,
    primaryContainer = CrimsonContainer,
    onPrimaryContainer = Color(0xFFFFD9DC),
    secondary = JadeMint,
    onSecondary = Color(0xFF04201D),
    secondaryContainer = JadeContainer,
    onSecondaryContainer = Color(0xFFB8F5EE),
    tertiary = AmberGold,
    onTertiary = Color(0xFF261A00),
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = Color(0xFFFFE6A7),
    background = ObsidianBg,
    onBackground = TextPrimaryDark,
    surface = CharcoalSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = SlateElevated,
    onSurfaceVariant = TextSecondaryDark,
    outline = SlateOutline
)

private val LightColorScheme = lightColorScheme(
    primary = CrimsonLight,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDAD9),
    onPrimaryContainer = Color(0xFF410008),
    secondary = Color(0xFF0F8B80),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCF3EE),
    onSecondaryContainer = Color(0xFF00201C),
    tertiary = Color(0xFFC48600),
    onTertiary = Color.White,
    background = LightBg,
    onBackground = TextPrimaryLight,
    surface = LightSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = TextSecondaryLight,
    outline = LightOutline
)

@Composable
fun DojoFlowTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = DojoTypography,
        content = content
    )
}
