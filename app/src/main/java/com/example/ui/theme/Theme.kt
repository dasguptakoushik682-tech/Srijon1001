package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val GuitarverseDarkColorScheme = darkColorScheme(
    primary = AccentPrimary,
    onPrimary = TextPrimary,
    primaryContainer = AccentSecondary,
    onPrimaryContainer = TextPrimary,
    secondary = AccentNeon,
    onSecondary = StudioBg,
    secondaryContainer = StudioCardElevated,
    onSecondaryContainer = TextPrimary,
    tertiary = AccentGold,
    onTertiary = StudioBg,
    background = StudioBg,
    onBackground = TextPrimary,
    surface = StudioBgSecondary,
    onSurface = TextPrimary,
    surfaceVariant = StudioCard,
    onSurfaceVariant = TextSecondary,
    outline = StudioOutline,
    outlineVariant = StudioCardElevated,
    error = StatusError,
    onError = TextPrimary
)

val GuitarverseShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun GuitarverseTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = GuitarverseDarkColorScheme,
        typography = Typography,
        shapes = GuitarverseShapes,
        content = content
    )
}
