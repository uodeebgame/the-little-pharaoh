package com.egyphs.littlepharaoh.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val PharaohColorScheme = darkColorScheme(
    primary = PharaohColors.Gold500,
    onPrimary = PharaohColors.Teal900,
    primaryContainer = PharaohColors.Gold700,
    onPrimaryContainer = PharaohColors.Ink100,
    secondary = PharaohColors.Teal700,
    onSecondary = PharaohColors.Ink100,
    secondaryContainer = PharaohColors.Teal800,
    onSecondaryContainer = PharaohColors.Ink100,
    tertiary = PharaohColors.Gold400,
    onTertiary = PharaohColors.Teal900,
    background = PharaohColors.Teal900,
    onBackground = PharaohColors.Ink100,
    surface = PharaohColors.Teal850,
    onSurface = PharaohColors.Ink100,
    surfaceVariant = PharaohColors.Teal800,
    onSurfaceVariant = PharaohColors.Ink300,
    outline = PharaohColors.Teal600,
    error = PharaohColors.ErrorFill,
    onError = PharaohColors.Ink100
)

val PharaohShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(20.dp)
)

@Composable
fun LittlePharaohTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = PharaohColorScheme,
            typography = LittlePharaohTypography,
            shapes = PharaohShapes,
            content = content
        )
    }
}
