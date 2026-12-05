package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.example.model.AppEntry
import com.example.model.LauncherConfig
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.viewmodel.LaunchAnimationState
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun OneUi9LaunchOverlay(
    launchState: LaunchAnimationState?,
    config: LauncherConfig,
    onFireSystemLaunch: (AppEntry) -> Unit,
    onPreviewFinished: () -> Unit
) {
    if (launchState == null) return

    val progress = remember(launchState) { Animatable(0f) }

    LaunchedEffect(launchState) {
        val speed = config.animationSpeedMultiplier.coerceIn(0.5f, 1.8f)
        val stiffness = (config.animationFeel.stiffness / speed).coerceIn(140f, 900f)
        val damping = config.animationFeel.dampingRatio

        var launched = false
        progress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = damping,
                stiffness = stiffness
            )
        ) {
            if (!launchState.isPreviewOnly && !launched && value >= 0.78f) {
                launched = true
                onFireSystemLaunch(launchState.app)
            }
        }

        if (!launchState.isPreviewOnly && !launched) {
            onFireSystemLaunch(launchState.app)
        }

        if (launchState.isPreviewOnly) {
            delay(420L)
            progress.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = damping,
                    stiffness = stiffness * 0.9f
                )
            )
            onPreviewFinished()
        }
    }

    val t = progress.value.coerceIn(0f, 1.08f)
    val clampedT = t.coerceIn(0f, 1f)
    val density = LocalDensity.current

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val fullW = with(density) { maxWidth.toPx() }
        val fullH = with(density) { maxHeight.toPx() }
        val src = launchState.sourceBounds

        val curLeft = lerp(src.left, 0f, clampedT)
        val curTop = lerp(src.top, 0f, clampedT)
        val curW = lerp(src.width.coerceAtLeast(120f), fullW, clampedT)
        val curH = lerp(src.height.coerceAtLeast(120f), fullH, clampedT)

        val cornerRadiusDp = lerp(24f, 0f, clampedT).dp
        val shape = RoundedCornerShape(cornerRadiusDp)

        val override = config.iconOverrides[launchState.app.id]
        val effectiveTint = override?.customTintArgb?.let { Color(it) } ?: launchState.app.dominantColor
        val effectiveLabel = override?.customLabel?.takeIf { it.isNotBlank() } ?: launchState.app.label
        val customGlyph = CustomGlyphCatalog.find(override?.customGlyphKey)

        val windowBrush = Brush.radialGradient(
            colors = listOf(
                effectiveTint.copy(alpha = lerp(0.32f, 0.42f, clampedT)),
                Color(0xFF0A1120).copy(alpha = lerp(0.65f, 0.96f, clampedT)),
                Color(0xFF050811).copy(alpha = lerp(0.75f, 0.99f, clampedT))
            )
        )

        val curWDp = with(density) { curW.toDp() }
        val curHDp = with(density) { curH.toDp() }

        Box(
            modifier = Modifier
                .offset { IntOffset(curLeft.roundToInt(), curTop.roundToInt()) }
                .size(width = curWDp, height = curHDp)
                .clip(shape)
                .background(windowBrush)
                .border(
                    BorderStroke(
                        width = lerp(1.5f, 0f, clampedT).dp,
                        color = Color.White.copy(alpha = lerp(0.70f, 0.0f, clampedT))
                    ),
                    shape = shape
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(24.dp)
            ) {
                val iconScaleSize = lerp(config.iconSizeDp, 96f, clampedT).dp
                val iconShape = resolveIconShape(
                    override?.customShape ?: config.iconShape,
                    config.iconCornerRadiusDp
                )
                StyledIconTile(
                    app = launchState.app,
                    config = config,
                    shape = iconShape,
                    effectiveTint = effectiveTint,
                    effectiveZoom = override?.iconZoomOverride ?: config.iconInnerZoom,
                    customGlyph = customGlyph,
                    modifier = Modifier.size(iconScaleSize)
                )

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = effectiveLabel,
                    color = Color.White,
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 22.sp,
                    modifier = Modifier.alpha(((clampedT - 0.25f) * 1.6f).coerceIn(0f, 1f))
                )

                if (launchState.isPreviewOnly) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Предпросмотр анимации One UI 9",
                        color = Color.White.copy(alpha = 0.68f),
                        fontFamily = PlusJakartaFontFamily,
                        fontSize = 13.sp,
                        modifier = Modifier.alpha(((clampedT - 0.45f) * 2f).coerceIn(0f, 1f))
                    )
                }
            }
        }
    }
}
