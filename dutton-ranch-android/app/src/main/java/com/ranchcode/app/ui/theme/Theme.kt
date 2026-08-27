package com.ranchcode.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

/**
 * Un seul theme, sombre. Le ranch ne change pas de visage selon les reglages
 * du telephone.
 */
private val RanchColors = darkColorScheme(
    primary = Brass,
    onPrimary = RanchNight,
    primaryContainer = BrassDim,
    onPrimaryContainer = Bone,
    secondary = Leather,
    onSecondary = Bone,
    tertiary = Sage,
    onTertiary = RanchNight,
    background = RanchNight,
    onBackground = Bone,
    surface = RanchSurface,
    onSurface = Bone,
    surfaceVariant = RanchSurfaceHigh,
    onSurfaceVariant = Dust,
    outline = RanchOutline,
    outlineVariant = RanchOutline,
    error = Oxblood,
    onError = Bone
)

@Suppress("UNUSED_PARAMETER")
@Composable
fun RanchTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RanchColors,
        typography = RanchTypography,
        content = content
    )
}
