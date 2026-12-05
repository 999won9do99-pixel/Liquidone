package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.LauncherConfig
import com.example.ui.theme.LocalMonetPalette
import com.example.ui.theme.resolvedAccent
import com.example.ui.theme.resolvedGlassBase

@Composable
fun LiquidGlassSurface(
    config: LauncherConfig,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    tintOverride: Color? = null,
    opacityMultiplier: Float = 1f,
    borderWidth: Dp = 1.1.dp,
    elevation: Dp = 10.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val monet = LocalMonetPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && config.jellyPressEnabled && onClick != null) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "liquid_glass_press"
    )

    val coreBase = tintOverride ?: config.resolvedGlassBase(monet)
    val accent = config.resolvedAccent(monet)
    val effectiveAlpha = (config.glassOpacity * opacityMultiplier).coerceIn(0.06f, 0.85f)
    val specular = config.glassSpecularIntensity.coerceIn(0f, 1f)

    val fillBrush = remember(coreBase, accent, effectiveAlpha, specular, isPressed) {
        val pressBoost = if (isPressed) 0.08f else 0f
        Brush.linearGradient(
            colors = listOf(
                coreBase.copy(alpha = (effectiveAlpha + 0.10f * specular + pressBoost).coerceIn(0f, 0.92f)),
                coreBase.copy(alpha = (effectiveAlpha * 0.72f + pressBoost).coerceIn(0f, 0.88f)),
                accent.copy(alpha = (effectiveAlpha * 0.34f + 0.05f * specular).coerceIn(0f, 0.55f))
            ),
            start = Offset(0f, 0f),
            end = Offset(900f, 900f)
        )
    }

    val borderBrush = remember(accent, specular, isPressed) {
        val highlightAlpha = (0.58f * specular + if (isPressed) 0.18f else 0f).coerceIn(0.08f, 0.92f)
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = highlightAlpha),
                accent.copy(alpha = (0.34f * specular).coerceIn(0.05f, 0.65f)),
                Color.White.copy(alpha = (0.10f * specular).coerceIn(0.02f, 0.35f)),
                accent.copy(alpha = (0.28f * specular).coerceIn(0.04f, 0.55f))
            )
        )
    }

    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = accent.copy(alpha = 0.25f),
                spotColor = Color.Black.copy(alpha = 0.45f)
            )
            .clip(shape)
            .background(fillBrush)
            .drawBehind {
                if (specular > 0.05f) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.20f * specular),
                                Color.Transparent
                            ),
                            startY = 0f,
                            endY = size.height * 0.42f
                        )
                    )
                }
            }
            .border(BorderStroke(borderWidth, borderBrush), shape)
            .then(clickModifier),
        content = content
    )
}
