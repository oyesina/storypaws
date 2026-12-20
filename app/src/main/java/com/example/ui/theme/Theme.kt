package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.AppThemeId

private fun buildLightScheme(
    primary: Color,
    primaryContainer: Color,
    onPrimaryContainer: Color,
    secondary: Color,
    secondaryContainer: Color,
    onSecondaryContainer: Color,
    tertiary: Color,
    tertiaryContainer: Color,
    bg: Color,
    surface: Color,
    surfaceVar: Color,
    ink: Color,
    muted: Color
): ColorScheme = lightColorScheme(
    primary = primary,
    onPrimary = Color.White,
    primaryContainer = primaryContainer,
    onPrimaryContainer = onPrimaryContainer,
    secondary = secondary,
    onSecondary = Color.White,
    secondaryContainer = secondaryContainer,
    onSecondaryContainer = onSecondaryContainer,
    tertiary = tertiary,
    onTertiary = Color.White,
    tertiaryContainer = tertiaryContainer,
    onTertiaryContainer = ink,
    background = bg,
    onBackground = ink,
    surface = surface,
    onSurface = ink,
    surfaceVariant = surfaceVar,
    onSurfaceVariant = muted,
    outline = muted.copy(alpha = 0.28f),
    outlineVariant = muted.copy(alpha = 0.14f),
    error = SoftError,
    onError = Color.White,
    errorContainer = SoftErrorContainer,
    onErrorContainer = Color(0xFF4A0A10)
)

private fun buildDarkScheme(
    primary: Color,
    secondary: Color,
    tertiary: Color
): ColorScheme = darkColorScheme(
    primary = primary,
    onPrimary = Color(0xFF0A1714),
    primaryContainer = primary.copy(alpha = 0.24f),
    onPrimaryContainer = CozyNightInk,
    secondary = secondary,
    onSecondary = Color(0xFF1F1205),
    secondaryContainer = secondary.copy(alpha = 0.25f),
    onSecondaryContainer = CozyNightInk,
    tertiary = tertiary,
    onTertiary = Color(0xFF071929),
    tertiaryContainer = tertiary.copy(alpha = 0.25f),
    onTertiaryContainer = CozyNightInk,
    background = CozyNightBg,
    onBackground = CozyNightInk,
    surface = CozyNightSurface,
    onSurface = CozyNightInk,
    surfaceVariant = CozyNightSurfaceVar,
    onSurfaceVariant = CozyNightMuted,
    outline = CozyNightMuted.copy(alpha = 0.3f),
    outlineVariant = CozyNightMuted.copy(alpha = 0.15f),
    error = Color(0xFFFF7A85),
    onError = Color(0xFF3E050A),
    errorContainer = Color(0xFF5E1D23),
    onErrorContainer = Color(0xFFFFDAD9)
)

val PlayfulShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

fun colorSchemeFor(themeId: AppThemeId, darkMode: Boolean): ColorScheme =
    when (themeId) {
        AppThemeId.MEADOW -> if (darkMode) {
            buildDarkScheme(Color(0xFF5ADFB4), Color(0xFFFFAE70), Color(0xFF8EA7FF))
        } else {
            buildLightScheme(
                MeadowPrimary, MeadowPrimaryContainer, MeadowOnPrimaryContainer,
                MeadowSecondary, MeadowSecondaryContainer, MeadowOnSecondaryContainer,
                MeadowTertiary, MeadowTertiaryContainer,
                MeadowBg, MeadowSurface, MeadowSurfaceVar, MeadowInk, MeadowMuted
            )
        }
        AppThemeId.BERRY -> if (darkMode) {
            buildDarkScheme(Color(0xFFFF82AF), Color(0xFFFFBE66), Color(0xFF5EDAE4))
        } else {
            buildLightScheme(
                BerryPrimary, BerryPrimaryContainer, BerryOnPrimaryContainer,
                BerrySecondary, BerrySecondaryContainer, BerryOnSecondaryContainer,
                BerryTertiary, BerryTertiaryContainer,
                BerryBg, BerrySurface, BerrySurfaceVar, BerryInk, BerryMuted
            )
        }
        AppThemeId.LAGOON -> if (darkMode) {
            buildDarkScheme(Color(0xFF5DC4FF), Color(0xFF66E2AA), Color(0xFFFFCF66))
        } else {
            buildLightScheme(
                LagoonPrimary, LagoonPrimaryContainer, LagoonOnPrimaryContainer,
                LagoonSecondary, LagoonSecondaryContainer, LagoonOnSecondaryContainer,
                LagoonTertiary, LagoonTertiaryContainer,
                LagoonBg, LagoonSurface, LagoonSurfaceVar, LagoonInk, LagoonMuted
            )
        }
        AppThemeId.MANGO -> if (darkMode) {
            buildDarkScheme(Color(0xFFFF9B66), Color(0xFFB491FF), Color(0xFF5CE0D3))
        } else {
            buildLightScheme(
                MangoPrimary, MangoPrimaryContainer, MangoOnPrimaryContainer,
                MangoSecondary, MangoSecondaryContainer, MangoOnSecondaryContainer,
                MangoTertiary, MangoTertiaryContainer,
                MangoBg, MangoSurface, MangoSurfaceVar, MangoInk, MangoMuted
            )
        }
    }

@Composable
fun StoryPawsTheme(
    themeId: AppThemeId = AppThemeId.MEADOW,
    darkMode: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = colorSchemeFor(themeId, darkMode),
        typography = AppTypography,
        shapes = PlayfulShapes,
        content = content
    )
}
