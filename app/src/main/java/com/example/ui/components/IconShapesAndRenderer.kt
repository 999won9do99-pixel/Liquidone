package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppEntry
import com.example.model.IconFinishStyle
import com.example.model.IconOverride
import com.example.model.IconShapeType
import com.example.model.LauncherConfig
import com.example.ui.theme.LocalMonetPalette
import com.example.ui.theme.PlusJakartaFontFamily
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

fun resolveIconShape(shapeType: IconShapeType, cornerRadiusDp: Float = 20f): Shape {
    return when (shapeType) {
        IconShapeType.SQUIRCLE -> superellipseShape(exponent = 3.3f)
        IconShapeType.CIRCLE -> CircleShape
        IconShapeType.ROUNDED_SQUARE -> RoundedCornerShape(cornerRadiusDp.dp)
        IconShapeType.PEBBLE -> RoundedCornerShape(
            topStartPercent = 48,
            topEndPercent = 48,
            bottomStartPercent = 48,
            bottomEndPercent = 16
        )
        IconShapeType.HEXAGON -> hexagonShape()
        IconShapeType.PILL -> superellipseShape(exponent = 2.15f)
    }
}

private fun superellipseShape(exponent: Float): Shape = GenericShape { size: Size, _: LayoutDirection ->
    val rx = size.width / 2f
    val ry = size.height / 2f
    val steps = 36
    val path = Path()
    for (i in 0..steps) {
        val theta = (2.0 * PI * i) / steps
        val cosT = cos(theta).toFloat()
        val sinT = sin(theta).toFloat()
        val x = rx + rx * sign(cosT) * abs(cosT).pow(2f / exponent)
        val y = ry + ry * sign(sinT) * abs(sinT).pow(2f / exponent)
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    addPath(path)
}

private fun hexagonShape(): Shape = GenericShape { size: Size, _: LayoutDirection ->
    val cx = size.width / 2f
    val cy = size.height / 2f
    val r = minOf(cx, cy) * 0.96f
    val path = Path()
    for (i in 0 until 6) {
        val angle = (PI / 3.0) * i - PI / 2.0
        val x = cx + (r * cos(angle)).toFloat()
        val y = cy + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    addPath(path)
}

data class CustomGlyphOption(
    val key: String,
    val label: String,
    val vector: ImageVector
)

object CustomGlyphCatalog {
    val options: List<CustomGlyphOption> = listOf(
        CustomGlyphOption("phone", "Звонок", Icons.Rounded.Call),
        CustomGlyphOption("chat", "Чат", Icons.Rounded.ChatBubble),
        CustomGlyphOption("camera", "Камера", Icons.Rounded.CameraAlt),
        CustomGlyphOption("music", "Музыка", Icons.Rounded.MusicNote),
        CustomGlyphOption("browser", "Браузер", Icons.Rounded.Language),
        CustomGlyphOption("mail", "Почта", Icons.Rounded.Mail),
        CustomGlyphOption("calendar", "Календарь", Icons.Rounded.CalendarMonth),
        CustomGlyphOption("map", "Карты", Icons.Rounded.Map),
        CustomGlyphOption("store", "Магазин", Icons.Rounded.ShoppingBag),
        CustomGlyphOption("video", "Видео", Icons.Rounded.PlayArrow),
        CustomGlyphOption("notes", "Заметки", Icons.Rounded.Description),
        CustomGlyphOption("folder", "Папка", Icons.Rounded.Folder),
        CustomGlyphOption("shield", "Защита", Icons.Rounded.Security),
        CustomGlyphOption("sparkle", "AI", Icons.Rounded.AutoAwesome),
        CustomGlyphOption("terminal", "Код", Icons.Rounded.Terminal),
        CustomGlyphOption("game", "Игры", Icons.Rounded.SportsEsports),
        CustomGlyphOption("clock", "Часы", Icons.Rounded.Schedule),
        CustomGlyphOption("settings", "Настройки", Icons.Rounded.Settings),
        CustomGlyphOption("cloud", "Облако", Icons.Rounded.Cloud),
        CustomGlyphOption("palette", "Дизайн", Icons.Rounded.Palette),
        CustomGlyphOption("heart", "Избранное", Icons.Rounded.Favorite),
        CustomGlyphOption("star", "Звезда", Icons.Rounded.Star),
        CustomGlyphOption("compass", "Компас", Icons.Rounded.Explore),
        CustomGlyphOption("bolt", "Энергия", Icons.Rounded.Bolt)
    )

    fun find(key: String?): ImageVector? = options.firstOrNull { it.key == key }?.vector
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LauncherAppIcon(
    app: AppEntry,
    config: LauncherConfig,
    modifier: Modifier = Modifier,
    showLabel: Boolean = config.showLabels,
    iconSizeOverrideDp: Dp? = null,
    badgeCount: Int = 0,
    onBoundsChanged: ((Rect) -> Unit)? = null,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val override: IconOverride? = config.iconOverrides[app.id]
    val effectiveShapeType = override?.customShape ?: config.iconShape
    val shape = remember(effectiveShapeType, config.iconCornerRadiusDp) {
        resolveIconShape(effectiveShapeType, config.iconCornerRadiusDp)
    }
    val effectiveSize = iconSizeOverrideDp ?: config.iconSizeDp.dp
    val effectiveLabel = override?.customLabel?.takeIf { it.isNotBlank() } ?: app.label
    val effectiveTint = override?.customTintArgb?.let { Color(it) } ?: Color(config.iconTintArgb)
    val effectiveZoom = (override?.iconZoomOverride ?: config.iconInnerZoom).coerceIn(0.60f, 1.20f)
    val customGlyph = CustomGlyphCatalog.find(override?.customGlyphKey)

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && config.jellyPressEnabled) 0.87f else 1f,
        animationSpec = spring(
            dampingRatio = if (config.jellyPressEnabled) 0.56f else 0.85f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "icon_jelly_scale"
    )

    Column(
        modifier = modifier
            .testTag("app_icon_${app.packageName}")
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(vertical = 4.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(effectiveSize)
                .onGloballyPositioned { coords ->
                    onBoundsChanged?.invoke(coords.boundsInRoot())
                },
            contentAlignment = Alignment.Center
        ) {
            StyledIconTile(
                app = app,
                config = config,
                shape = shape,
                effectiveTint = effectiveTint,
                effectiveZoom = effectiveZoom,
                customGlyph = customGlyph,
                modifier = Modifier.fillMaxSize()
            )

            if (config.showNotificationDots && badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 2.dp, y = (-2).dp)
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(effectiveTint)
                        .border(1.5.dp, Color.White, CircleShape)
                )
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = effectiveLabel,
                color = Color.White,
                fontSize = config.labelSizeSp.sp,
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.Medium,
                maxLines = if (config.labelTwoLines) 2 else 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                style = TextStyle(
                    shadow = androidx.compose.ui.graphics.Shadow(
                        color = Color.Black.copy(alpha = 0.72f),
                        offset = Offset(0f, 1.5f),
                        blurRadius = 6f
                    )
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun StyledIconTile(
    app: AppEntry,
    config: LauncherConfig,
    shape: Shape,
    effectiveTint: Color,
    effectiveZoom: Float,
    customGlyph: ImageVector?,
    modifier: Modifier = Modifier
) {
    val monet = LocalMonetPalette.current
    val finish = config.iconFinish
    val borderWidth = config.iconBorderWidthDp.dp
    val glassAlpha = config.iconGlassOpacity.coerceIn(0.08f, 0.75f)
    val specular = config.glassSpecularIntensity.coerceIn(0f, 1f)

    val tileBackground = remember(finish, effectiveTint, app.dominantColor, glassAlpha, monet) {
        when (finish) {
            IconFinishStyle.ORIGINAL -> Brush.linearGradient(
                listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.02f))
            )
            IconFinishStyle.LIQUID_GLASS -> Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = (glassAlpha + 0.14f).coerceAtMost(0.70f)),
                    effectiveTint.copy(alpha = glassAlpha * 0.70f),
                    app.dominantColor.copy(alpha = glassAlpha * 0.55f)
                ),
                start = Offset(0f, 0f),
                end = Offset(180f, 180f)
            )
            IconFinishStyle.MATERIAL_YOU -> Brush.linearGradient(
                colors = listOf(
                    monet.container.copy(alpha = 0.92f),
                    monet.primary.copy(alpha = 0.24f)
                ),
                start = Offset(0f, 0f),
                end = Offset(180f, 180f)
            )
            IconFinishStyle.TINTED_MONO -> Brush.linearGradient(
                colors = listOf(
                    effectiveTint.copy(alpha = 0.34f),
                    effectiveTint.copy(alpha = 0.16f)
                )
            )
            IconFinishStyle.DARK_OBSIDIAN -> Brush.linearGradient(
                colors = listOf(
                    Color(0xFF1A2233).copy(alpha = 0.90f),
                    Color(0xFF0A0F1A).copy(alpha = 0.94f)
                )
            )
            IconFinishStyle.NEON_RIM -> Brush.linearGradient(
                colors = listOf(
                    Color(0xFF0F182A).copy(alpha = 0.80f),
                    effectiveTint.copy(alpha = 0.18f)
                )
            )
            IconFinishStyle.AURORA_GRADIENT -> Brush.linearGradient(
                colors = listOf(
                    effectiveTint.copy(alpha = 0.45f),
                    Color(0xFFB39DFF).copy(alpha = 0.35f),
                    Color(0xFFFF8F70).copy(alpha = 0.30f)
                ),
                start = Offset(0f, 0f),
                end = Offset(180f, 180f)
            )
        }
    }

    val borderBrush = remember(finish, effectiveTint, specular, monet) {
        when (finish) {
            IconFinishStyle.ORIGINAL -> Brush.linearGradient(
                listOf(Color.White.copy(alpha = 0.18f * specular), Color.Transparent)
            )
            IconFinishStyle.MATERIAL_YOU -> Brush.linearGradient(
                listOf(monet.primary.copy(alpha = 0.72f), monet.secondary.copy(alpha = 0.36f))
            )
            IconFinishStyle.NEON_RIM -> Brush.linearGradient(
                listOf(effectiveTint, Color(0xFFB39DFF), Color.White.copy(alpha = 0.9f))
            )
            else -> Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = 0.72f * specular),
                    effectiveTint.copy(alpha = 0.45f * specular),
                    Color.White.copy(alpha = 0.14f * specular)
                )
            )
        }
    }

    val colorFilter = remember(finish, effectiveTint, monet) {
        when (finish) {
            IconFinishStyle.TINTED_MONO -> ColorFilter.tint(effectiveTint.copy(alpha = 0.95f))
            IconFinishStyle.MATERIAL_YOU -> ColorFilter.tint(monet.onContainer)
            IconFinishStyle.DARK_OBSIDIAN -> ColorFilter.colorMatrix(
                ColorMatrix().apply { setToSaturation(0.85f) }
            )
            else -> null
        }
    }

    val shadowColor = if (config.iconGlowEnabled) {
        when (finish) {
            IconFinishStyle.MATERIAL_YOU -> monet.primary.copy(alpha = 0.44f)
            IconFinishStyle.NEON_RIM, IconFinishStyle.TINTED_MONO -> effectiveTint.copy(alpha = 0.48f)
            IconFinishStyle.AURORA_GRADIENT -> Color(0xFF9C7BFF).copy(alpha = 0.45f)
            else -> app.dominantColor.copy(alpha = 0.34f)
        }
    } else {
        Color.Black.copy(alpha = 0.25f)
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(tileBackground)
            .then(
                if (config.iconGlowEnabled && finish != IconFinishStyle.ORIGINAL) {
                    Modifier.border(
                        BorderStroke((borderWidth + 0.5.dp), shadowColor),
                        shape
                    )
                } else {
                    Modifier
                }
            )
            .then(
                if (config.iconBorderWidthDp > 0.1f && finish != IconFinishStyle.ORIGINAL) {
                    Modifier.border(BorderStroke(borderWidth, borderBrush), shape)
                } else if (finish == IconFinishStyle.ORIGINAL && config.iconBorderWidthDp > 0.1f) {
                    Modifier.border(BorderStroke(0.6.dp, borderBrush), shape)
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        // Inner specular top highlight for Liquid Glass & Aurora
        if (finish == IconFinishStyle.LIQUID_GLASS || finish == IconFinishStyle.AURORA_GRADIENT) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.24f * specular),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        if (customGlyph != null) {
            Icon(
                imageVector = customGlyph,
                contentDescription = app.label,
                tint = when (finish) {
                    IconFinishStyle.TINTED_MONO -> Color.White
                    IconFinishStyle.MATERIAL_YOU -> monet.onContainer
                    IconFinishStyle.DARK_OBSIDIAN, IconFinishStyle.NEON_RIM -> effectiveTint
                    else -> Color.White
                },
                modifier = Modifier
                    .fillMaxSize(0.56f * effectiveZoom)
            )
        } else if (app.iconBitmap != null) {
            val innerFraction = if (finish == IconFinishStyle.ORIGINAL) {
                (effectiveZoom * 1.12f).coerceAtMost(1.05f)
            } else {
                (effectiveZoom * 0.78f).coerceIn(0.50f, 0.96f)
            }
            Image(
                bitmap = app.iconBitmap,
                contentDescription = app.label,
                contentScale = ContentScale.Crop,
                colorFilter = colorFilter,
                modifier = Modifier
                    .fillMaxSize(innerFraction)
                    .clip(shape)
            )
        }
    }
}
