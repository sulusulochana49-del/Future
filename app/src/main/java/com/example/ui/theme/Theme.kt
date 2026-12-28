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

private val FutureDarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = InkOnAccent,
    primaryContainer = DeepSlate,
    onPrimaryContainer = CyanGlow,
    secondary = NeonPurple,
    onSecondary = InkOnAccent,
    secondaryContainer = GlassElevated,
    onSecondaryContainer = SoftViolet,
    tertiary = CyanGlow,
    onTertiary = VoidBlack,
    background = VoidBlack,
    onBackground = InkPrimary,
    surface = MidnightNavy,
    onSurface = InkPrimary,
    surfaceVariant = GlassSurface,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = VoidBlack,
    surfaceContainerLow = MidnightNavy,
    surfaceContainer = DeepSlate,
    surfaceContainerHigh = GlassSurface,
    surfaceContainerHighest = GlassElevated,
    outline = GlassBorder,
    outlineVariant = GlassBorder.copy(alpha = 0.5f),
    error = RoseAlert,
    onError = InkOnAccent
)

val FutureShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun FutureMapTheme(
    isMalayalam: Boolean = false,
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
        colorScheme = FutureDarkColorScheme,
        typography = buildAppTypography(isMalayalam = isMalayalam),
        shapes = FutureShapes,
        content = content
    )
}
