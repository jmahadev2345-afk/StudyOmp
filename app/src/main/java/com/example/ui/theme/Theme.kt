package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val StudyompDarkColorScheme = darkColorScheme(
    primary = ImperialGold,
    onPrimary = ObsidianBlack,
    primaryContainer = Color(0xFF2E2410),
    onPrimaryContainer = ChampagneGold,
    secondary = BurnishedGold,
    onSecondary = ObsidianBlack,
    secondaryContainer = ElevatedGraphite,
    onSecondaryContainer = ChampagneGold,
    tertiary = SapphireInfo,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = TextOnDarkPrimary,
    surface = OnyxSurface,
    onSurface = TextOnDarkPrimary,
    surfaceVariant = CharcoalCard,
    onSurfaceVariant = TextOnDarkSecondary,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = OnyxSurface,
    surfaceContainer = CharcoalCard,
    surfaceContainerHigh = ElevatedGraphite,
    outline = SubtleGoldOutlineDark,
    outlineVariant = Color(0xFF282834),
    error = CrimsonError,
    onError = ObsidianBlack,
    errorContainer = CrimsonErrorContainer,
    onErrorContainer = Color(0xFFFFD6DA)
)

private val StudyompLightColorScheme = lightColorScheme(
    primary = AmberGoldLight,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFECC2),
    onPrimaryContainer = Color(0xFF362400),
    secondary = DeepBronzeGold,
    onSecondary = Color.White,
    secondaryContainer = WarmSandCard,
    onSecondaryContainer = TextOnLightPrimary,
    tertiary = Color(0xFF1D62A8),
    onTertiary = Color.White,
    background = IvoryBackground,
    onBackground = TextOnLightPrimary,
    surface = WarmParchment,
    onSurface = TextOnLightPrimary,
    surfaceVariant = SoftAlabaster,
    onSurfaceVariant = TextOnLightSecondary,
    surfaceContainerLowest = WarmParchment,
    surfaceContainerLow = IvoryBackground,
    surfaceContainer = SoftAlabaster,
    surfaceContainerHigh = WarmSandCard,
    outline = SubtleGoldOutlineLight,
    outlineVariant = Color(0xFFE7DEC9),
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B)
)

val StudyompShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun StudyompTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) StudyompDarkColorScheme else StudyompLightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = StudyompTypography,
        shapes = StudyompShapes,
        content = content
    )
}
