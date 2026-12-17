package com.homemadefood.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.material3.Shapes
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/*
 * HomemadeFood kendi marka paletini kullanır.
 * Dynamic Color bilinçli olarak kaldırılmıştır:
 * uygulamanın ana rengi cihaz duvar kağıdına göre değişmemelidir.
 */

private val DarkColorScheme =
    darkColorScheme(
        primary = HomemadeAmberDarkTheme,
        onPrimary = HomemadeText,
        primaryContainer =
            HomemadeAmberContainerDark,
        onPrimaryContainer =
            HomemadeOnAmberContainerDark,

        secondary = HomemadeBrownDarkTheme,
        onSecondary = HomemadeText,
        secondaryContainer =
            HomemadeBrownContainerDark,
        onSecondaryContainer =
            HomemadeOnBrownContainerDark,

        background = HomemadeBackgroundDark,
        onBackground = HomemadeTextDark,

        surface = HomemadeSurfaceDark,
        onSurface = HomemadeTextDark,
        surfaceVariant =
            HomemadeSurfaceVariantDark,
        onSurfaceVariant =
            HomemadeTextMutedDark,

        outline = HomemadeOutlineDark,

        error = HomemadeError,
        onError = HomemadeOnError
    )

private val LightColorScheme =
    lightColorScheme(
        primary = HomemadeAmber,
        onPrimary = BrandColors.Surface,
        primaryContainer =
            HomemadeAmberContainer,
        onPrimaryContainer =
            HomemadeOnAmberContainer,

        secondary = HomemadeBrown,
        onSecondary = HomemadeOnError,
        secondaryContainer =
            BrandColors.WarmYellow,
        onSecondaryContainer =
            HomemadeOnBrownContainer,

        tertiary = BrandColors.MintDeep,
        onTertiary = BrandColors.Surface,
        tertiaryContainer = BrandColors.Mint,
        onTertiaryContainer = BrandColors.Ink,
        surfaceTint = BrandColors.Surface,
        surfaceContainerLowest = BrandColors.Surface,
        surfaceContainerLow = BrandColors.SurfaceSoft,
        surfaceContainer = BrandColors.SurfaceSoft,
        surfaceContainerHigh = BrandColors.MintSoft,
        surfaceContainerHighest = BrandColors.PaleYellow,
        outlineVariant = BrandColors.Outline,
        errorContainer = BrandColors.PrimarySoft,
        onErrorContainer = BrandColors.Error,
        inverseSurface = BrandColors.Ink,
        inverseOnSurface = BrandColors.Surface,
        background = HomemadeBackground,
        onBackground = HomemadeText,

        surface = HomemadeSurface,
        onSurface = HomemadeText,
        surfaceVariant =
            HomemadeSurfaceVariant,
        onSurfaceVariant =
            HomemadeTextMuted,

        outline = HomemadeOutline,

        error = HomemadeError,
        onError = HomemadeOnError
    )

@Composable
fun HomemadeFoodTheme(
    darkTheme: Boolean =
        false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme =
            if (darkTheme) {
                DarkColorScheme
            } else {
                LightColorScheme
            },
        shapes = Shapes(
            extraSmall = RoundedCornerShape(8.dp), small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(16.dp), large = RoundedCornerShape(24.dp),
            extraLarge = RoundedCornerShape(24.dp)
        ),
        typography = Typography,
        content = content
    )
}