package com.example.flowerworld.ui.theme

import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Sage,
    onPrimary = BrunswickGreen,
    primaryContainer = HunterGreen,
    onPrimaryContainer = Timberwolf,
    secondary = FernGreen,
    onSecondary = Timberwolf,
    tertiary = Timberwolf,
    onTertiary = BrunswickGreen,
    background = BrunswickGreen,
    onBackground = Timberwolf,
    surface = BrunswickGreen,
    onSurface = Timberwolf,
    surfaceVariant = BrunswickGreenLight,
    onSurfaceVariant = Sage,
    // menus, dialogs and fields inside dialogs; without them Material falls back to its lilac defaults
    surfaceContainer = HunterGreen,
    surfaceContainerHigh = HunterGreen,
    surfaceContainerHighest = BrunswickGreenLight,
    outline = FernGreen,
    outlineVariant = FernGreen,
    error = AlertDanger,
    onError = Timberwolf
)

private val LightColorScheme = lightColorScheme(
    primary = HunterGreen,
    onPrimary = White,
    primaryContainer = Mist,
    onPrimaryContainer = HunterGreen,
    secondary = FernGreen,
    onSecondary = White,
    secondaryContainer = Mist,
    onSecondaryContainer = HunterGreen,
    tertiary = BrunswickGreen,
    onTertiary = White,
    tertiaryContainer = Mist,
    onTertiaryContainer = HunterGreen,
    background = White,
    onBackground = TextPrimary,
    surface = White,
    onSurface = TextPrimary,
    surfaceVariant = Mist,
    onSurfaceVariant = TextSecondary,
    // menus, dialogs and fields inside dialogs; without them Material falls back to its lilac defaults
    surfaceContainer = White,
    surfaceContainerHigh = White,
    surfaceContainerHighest = Mist,
    outline = BorderStrong,
    outlineVariant = BorderLight,
    error = AlertDanger,
    onError = White
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(Dimens.CornerSmall),
    small = RoundedCornerShape(Dimens.CornerSmall),
    medium = RoundedCornerShape(Dimens.CornerMedium),
    large = RoundedCornerShape(Dimens.CornerLarge),
    extraLarge = RoundedCornerShape(Dimens.CornerLarge)
)

@Composable
fun FlowerWorldTheme(
    darkTheme: Boolean = false,
    // Dynamic color (Android 12+) is off so the brand palette is always used
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
