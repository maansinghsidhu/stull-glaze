package com.northfield.stullglaze.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val StullLightColorScheme =
    lightColorScheme(
        primary = CobaltPrimary,
        onPrimary = CobaltOnPrimary,
        primaryContainer = CobaltContainer,
        onPrimaryContainer = CobaltOnContainer,
        secondary = TerracottaSecondary,
        onSecondary = TerracottaOnSecondary,
        secondaryContainer = TerracottaContainer,
        onSecondaryContainer = TerracottaOnContainer,
        tertiary = CeladonTertiary,
        onTertiary = CeladonOnTertiary,
        tertiaryContainer = CeladonContainer,
        onTertiaryContainer = CeladonOnContainer,
        background = KaolinBackground,
        onBackground = IronOxideInk,
        surface = KaolinBackground,
        onSurface = IronOxideInk,
        surfaceVariant = BisqueSurfaceContainer,
        onSurfaceVariant = RawUmberText,
        surfaceContainerLow = KaolinSurfaceLow,
        surfaceContainer = BisqueSurfaceContainer,
        surfaceContainerHigh = BisqueSurfaceHigh,
        outline = LightOutline,
        outlineVariant = LightOutlineVariant,
        error = LightError,
        onError = LightOnError,
    )

private val StullDarkColorScheme =
    darkColorScheme(
        primary = CobaltDarkPrimary,
        onPrimary = CobaltDarkOnPrimary,
        primaryContainer = CobaltDarkContainer,
        onPrimaryContainer = CobaltDarkOnContainer,
        secondary = TerracottaDarkSecondary,
        onSecondary = TerracottaDarkOnSecondary,
        secondaryContainer = TerracottaDarkContainer,
        onSecondaryContainer = TerracottaDarkOnContainer,
        tertiary = CeladonDarkTertiary,
        onTertiary = CeladonDarkOnTertiary,
        tertiaryContainer = CeladonDarkContainer,
        onTertiaryContainer = CeladonDarkOnContainer,
        background = KilnSootBackground,
        onBackground = WarmPorcelainInk,
        surface = KilnSootBackground,
        onSurface = WarmPorcelainInk,
        surfaceVariant = KilnSurfaceContainer,
        onSurfaceVariant = StonewareMutedText,
        surfaceContainerLow = KilnSurfaceLow,
        surfaceContainer = KilnSurfaceContainer,
        surfaceContainerHigh = KilnSurfaceHigh,
        outline = DarkOutline,
        outlineVariant = DarkOutlineVariant,
        error = DarkError,
        onError = DarkOnError,
    )

@Composable
fun StullGlazeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme =
        when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }
            darkTheme -> StullDarkColorScheme
            else -> StullLightColorScheme
        }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = StullTypography,
        content = content,
    )
}
