package com.example.ui.theme

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.core.graphics.ColorUtils
import com.example.R
import com.example.model.GlassTintPreset
import com.example.model.LauncherConfig
import com.example.model.MonetPalette
import com.example.model.WallpaperSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

val LocalMonetPalette = staticCompositionLocalOf { MonetPalette() }

@Composable
fun rememberResolvedMonetPalette(config: LauncherConfig): MonetPalette {
    val context = LocalContext.current
    var palette by remember { mutableStateOf(MonetPalette()) }

    LaunchedEffect(
        config.materialYouEnabled,
        config.materialYouWallpaperSync,
        config.wallpaperSource,
        config.customWallpaperUri,
        config.iconTintArgb
    ) {
        palette = resolveMonetPalette(context, config)
    }

    return palette
}

fun LauncherConfig.resolvedAccent(monet: MonetPalette): Color {
    return if (materialYouEnabled && glassTintPreset == GlassTintPreset.MATERIAL_YOU) {
        monet.primary
    } else {
        glassTintPreset.accentColor
    }
}

fun LauncherConfig.resolvedGlassBase(monet: MonetPalette): Color {
    return if (materialYouEnabled && glassTintPreset == GlassTintPreset.MATERIAL_YOU) {
        monet.container
    } else {
        glassTintPreset.baseColor
    }
}

private suspend fun resolveMonetPalette(
    context: Context,
    config: LauncherConfig
): MonetPalette = withContext(Dispatchers.IO) {
    if (!config.materialYouEnabled) {
        val manual = Color(config.iconTintArgb)
        return@withContext derivePaletteFromSeed(manual)
    }

    if (config.materialYouWallpaperSync) {
        when (config.wallpaperSource) {
            WallpaperSource.AURORA -> return@withContext MonetPalette(
                primary = Color(0xFF66E4FF),
                secondary = Color(0xFF9FB8FF),
                container = Color(0xFF132948),
                onContainer = Color(0xFFD9F7FF)
            )
            WallpaperSource.OBSIDIAN -> return@withContext MonetPalette(
                primary = Color(0xFF7CE8E0),
                secondary = Color(0xFFB4C5D4),
                container = Color(0xFF17222B),
                onContainer = Color(0xFFD8F7F4)
            )
            WallpaperSource.PRISM -> return@withContext MonetPalette(
                primary = Color(0xFFFFA987),
                secondary = Color(0xFF81C6FF),
                container = Color(0xFF2D213B),
                onContainer = Color(0xFFFFEAE0)
            )
            WallpaperSource.CUSTOM_URI -> {
                config.customWallpaperUri?.let { uriStr ->
                    extractSeedFromUri(context, uriStr)?.let { seed ->
                        return@withContext derivePaletteFromSeed(seed)
                    }
                }
            }
            WallpaperSource.SYSTEM_WALLPAPER -> Unit
        }
    }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val dyn = dynamicDarkColorScheme(context)
        return@withContext MonetPalette(
            primary = dyn.primary,
            secondary = dyn.secondary,
            container = dyn.primaryContainer,
            onContainer = dyn.onPrimaryContainer
        )
    }

    // Fallback: extract from default aurora resource
    extractSeedFromDrawable(context, R.drawable.img_wall_aurora_1796496474171)
        ?.let { derivePaletteFromSeed(it) }
        ?: MonetPalette()
}

private fun derivePaletteFromSeed(seed: Color): MonetPalette {
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(seed.toArgb(), hsl)
    val hue = hsl[0]
    val sat = hsl[1].coerceIn(0.42f, 0.88f)

    val primary = Color(ColorUtils.HSLToColor(floatArrayOf(hue, sat, 0.72f)))
    val secondary = Color(ColorUtils.HSLToColor(floatArrayOf((hue + 38f) % 360f, (sat * 0.85f).coerceIn(0.30f, 0.80f), 0.76f)))
    val container = Color(ColorUtils.HSLToColor(floatArrayOf(hue, (sat * 0.65f).coerceIn(0.24f, 0.58f), 0.18f)))
    val onContainer = Color(ColorUtils.HSLToColor(floatArrayOf(hue, (sat * 0.75f).coerceIn(0.35f, 0.85f), 0.90f)))

    return MonetPalette(
        primary = primary,
        secondary = secondary,
        container = container,
        onContainer = onContainer
    )
}

private fun extractSeedFromUri(context: Context, uriStr: String): Color? {
    return runCatching {
        val uri = Uri.parse(uriStr)
        val opts = BitmapFactory.Options().apply { inSampleSize = 16 }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            val bmp = BitmapFactory.decodeStream(stream, null, opts) ?: return@use null
            val seed = sampleVibrantColor(bmp)
            bmp.recycle()
            seed
        }
    }.getOrNull()
}

private fun extractSeedFromDrawable(context: Context, resId: Int): Color? {
    return runCatching {
        val opts = BitmapFactory.Options().apply { inSampleSize = 16 }
        val bmp = BitmapFactory.decodeResource(context.resources, resId, opts) ?: return null
        val seed = sampleVibrantColor(bmp)
        bmp.recycle()
        seed
    }.getOrNull()
}

private fun sampleVibrantColor(bmp: Bitmap): Color {
    var bestScore = -1f
    var bestColor = Color(0xFF56E2FF)
    val hsl = FloatArray(3)
    val stepX = (bmp.width / 16).coerceAtLeast(1)
    val stepY = (bmp.height / 16).coerceAtLeast(1)
    for (x in 0 until bmp.width step stepX) {
        for (y in 0 until bmp.height step stepY) {
            val px = bmp.getPixel(x, y)
            ColorUtils.colorToHSL(px, hsl)
            val sat = hsl[1]
            val light = hsl[2]
            val score = sat * (1f - kotlin.math.abs(light - 0.55f))
            if (score > bestScore && light in 0.20f..0.85f) {
                bestScore = score
                bestColor = Color(px)
            }
        }
    }
    return bestColor
}
