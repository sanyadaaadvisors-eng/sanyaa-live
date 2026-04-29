package com.sanyaa.live.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val SanyaaColorScheme = lightColorScheme(
    primary = RosePrimary,
    onPrimary = SurfaceWhite,
    primaryContainer = RoseSoft,
    onPrimaryContainer = RoseDeep,
    secondary = GoldPrimary,
    onSecondary = SurfaceWhite,
    secondaryContainer = GoldSoft,
    onSecondaryContainer = CharcoalDark,
    tertiary = RoseDeep,
    background = IvoryWhite,
    onBackground = CharcoalDark,
    surface = SurfaceWhite,
    onSurface = CharcoalDark,
    surfaceVariant = CreamSoft,
    onSurfaceVariant = CharcoalMid,
    outline = GrayLight,
    error = LiveRed
)

@Composable
fun SanyaaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SanyaaColorScheme,
        typography = SanyaaTypography,
        content = content
    )
}
