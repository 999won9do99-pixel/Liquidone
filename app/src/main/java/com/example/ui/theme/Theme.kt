package com.example.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.example.model.MonetPalette

private val LiquidDarkColorScheme = darkColorScheme(
    primary = CyanRefraction,
    onPrimary = DeepSapphire,
    primaryContainer = CobaltAccent.copy(alpha = 0.30f),
    onPrimaryContainer = Color.White,
    secondary = IridescentLavender,
    onSecondary = DeepSapphire,
    tertiary = CoralPrism,
    background = DeepSapphire,
    onBackground = Color.White,
    surface = MidnightGlass,
    onSurface = Color.White,
    surfaceVariant = ElevatedGlass,
    onSurfaceVariant = GlassWhiteMedium,
    outline = GlassStrokeDim
)

@Composable
fun LiquidOneTheme(
    monetPalette: MonetPalette = MonetPalette(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val baseScheme = if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        dynamicDarkColorScheme(context).copy(
            primary = monetPalette.primary,
            secondary = monetPalette.secondary,
            primaryContainer = monetPalette.container,
            onPrimaryContainer = monetPalette.onContainer
        )
    } else {
        LiquidDarkColorScheme.copy(
            primary = monetPalette.primary,
            secondary = monetPalette.secondary,
            primaryContainer = monetPalette.container,
            onPrimaryContainer = monetPalette.onContainer
        )
    }

    CompositionLocalProvider(LocalMonetPalette provides monetPalette) {
        MaterialTheme(
            colorScheme = baseScheme,
            typography = Typography,
            content = content
        )
    }
}
