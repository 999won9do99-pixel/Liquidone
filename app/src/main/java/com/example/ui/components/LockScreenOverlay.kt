package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.provider.MediaStore
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LauncherConfig
import com.example.model.LockClockStyle
import com.example.ui.theme.LocalMonetPalette
import com.example.ui.theme.MintGlass
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.resolvedAccent
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun LockScreenOverlay(
    config: LauncherConfig,
    isPreviewMode: Boolean = false,
    onUnlock: () -> Unit
) {
    val context = LocalContext.current
    val monet = LocalMonetPalette.current
    val accent = config.resolvedAccent(monet)
    val scope = rememberCoroutineScope()

    // Prevent system back button from bypassing lock screen unless in preview or no PIN is set
    BackHandler(enabled = true) {
        if (isPreviewMode && config.lockPinCode.isNullOrEmpty()) {
            onUnlock()
        }
    }

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var batteryPct by remember { mutableIntStateOf(readLockBatteryPercent(context)) }
    var showPinPad by remember { mutableStateOf(false) }
    var enteredPin by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }

    val dragOffsetY = remember { Animatable(0f) }
    val shakeOffsetX = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            batteryPct = readLockBatteryPercent(context)
            delay(15_000L)
        }
    }

    val hourFormat = remember { SimpleDateFormat("HH", Locale.getDefault()) }
    val minuteFormat = remember { SimpleDateFormat("mm", Locale.getDefault()) }
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val dateFormat = remember { SimpleDateFormat("EEEE, d MMMM", Locale("ru")) }
    val dateLabel = remember(nowMillis) {
        dateFormat.format(Date(nowMillis)).replaceFirstChar { it.uppercase() }
    }

    val unlockWithSpring: () -> Unit = {
        scope.launch {
            dragOffsetY.animateTo(
                targetValue = -1400f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            onUnlock()
        }
    }

    val handlePinDigit: (String) -> Unit = { digit ->
        if (enteredPin.length < 4) {
            pinError = false
            val next = enteredPin + digit
            enteredPin = next
            if (next.length == 4) {
                if (next == config.lockPinCode) {
                    unlockWithSpring()
                } else {
                    pinError = true
                    scope.launch {
                        for (dx in listOf(-24f, 24f, -16f, 16f, 0f)) {
                            shakeOffsetX.animateTo(dx, spring(stiffness = Spring.StiffnessHigh))
                        }
                        enteredPin = ""
                    }
                }
            }
        }
    }

    val dragProgress = ((-dragOffsetY.value) / 520f).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("lock_screen_overlay")
            .offset { IntOffset(0, dragOffsetY.value.roundToInt()) }
            .graphicsLayer {
                alpha = (1f - dragProgress * 0.72f).coerceIn(0.15f, 1f)
                val s = 1f - (dragProgress * 0.04f)
                scaleX = s
                scaleY = s
            }
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF040812).copy(alpha = 0.54f),
                        Color(0xFF070E1C).copy(alpha = 0.38f),
                        Color(0xFF040812).copy(alpha = 0.72f)
                    )
                )
            )
            .pointerInput(config.lockPinCode, showPinPad) {
                if (!showPinPad) {
                    detectVerticalDragGestures(
                        onVerticalDrag = { _, dragAmount ->
                            scope.launch {
                                val next = (dragOffsetY.value + dragAmount).coerceAtMost(0f)
                                dragOffsetY.snapTo(next)
                            }
                        },
                        onDragEnd = {
                            scope.launch {
                                if (dragOffsetY.value < -210f) {
                                    if (!config.lockPinCode.isNullOrEmpty()) {
                                        dragOffsetY.animateTo(0f, spring(stiffness = Spring.StiffnessMedium))
                                        showPinPad = true
                                    } else {
                                        unlockWithSpring()
                                    }
                                } else {
                                    dragOffsetY.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = 360f))
                                }
                            }
                        },
                        onDragCancel = {
                            scope.launch { dragOffsetY.animateTo(0f) }
                        }
                    )
                }
            }
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Lock Icon + Preview Badge
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (dragProgress > 0.35f) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                        contentDescription = "Экран блокировки",
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                    if (isPreviewMode) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Предпросмотр блокировки",
                            color = Color.White.copy(alpha = 0.76f),
                            fontFamily = PlusJakartaFontFamily,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Clock section based on selected LockClockStyle
                when (config.lockClockStyle) {
                    LockClockStyle.GLASS_OUTLINE -> {
                        LiquidGlassSurface(
                            config = config,
                            shape = RoundedCornerShape(34.dp),
                            opacityMultiplier = 1.15f,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp, horizontal = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = dateLabel,
                                    color = accent,
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = timeFormat.format(Date(nowMillis)),
                                    color = Color.White,
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Light,
                                    fontSize = 76.sp,
                                    lineHeight = 80.sp,
                                    letterSpacing = (-2).sp
                                )
                            }
                        }
                    }
                    LockClockStyle.POSTER_BOLD -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = dateLabel,
                                color = Color.White.copy(alpha = 0.85f),
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = hourFormat.format(Date(nowMillis)),
                                color = Color.White,
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 88.sp,
                                lineHeight = 82.sp
                            )
                            Text(
                                text = minuteFormat.format(Date(nowMillis)),
                                color = accent,
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 88.sp,
                                lineHeight = 82.sp
                            )
                        }
                    }
                    LockClockStyle.CLASSIC -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = dateLabel,
                                color = Color.White.copy(alpha = 0.84f),
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 16.sp
                            )
                            Text(
                                text = timeFormat.format(Date(nowMillis)),
                                color = Color.White,
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = 74.sp,
                                style = TextStyle(
                                    shadow = androidx.compose.ui.graphics.Shadow(
                                        color = Color.Black.copy(alpha = 0.45f),
                                        blurRadius = 16f
                                    )
                                )
                            )
                        }
                    }
                    LockClockStyle.MINIMAL -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(
                                text = timeFormat.format(Date(nowMillis)),
                                color = Color.White,
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 60.sp
                            )
                            Text(
                                text = dateLabel,
                                color = accent,
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 15.sp
                            )
                        }
                    }
                }

                // Lock Screen Liquid Glass Widgets
                if (config.lockShowWidgets && !showPinPad) {
                    Spacer(modifier = Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LiquidGlassSurface(
                            config = config,
                            shape = RoundedCornerShape(22.dp),
                            elevation = 4.dp,
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (batteryPct > 85) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                                    contentDescription = "Заряд",
                                    tint = MintGlass,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "$batteryPct%",
                                        color = Color.White,
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 15.sp
                                    )
                                    Text(
                                        text = "Батарея",
                                        color = Color.White.copy(alpha = 0.65f),
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        LiquidGlassSurface(
                            config = config,
                            shape = RoundedCornerShape(22.dp),
                            elevation = 4.dp,
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Palette,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = if (config.materialYouEnabled) "Material You" else "Liquid Glass",
                                        color = Color.White,
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = config.glassTintPreset.displayName,
                                        color = Color.White.copy(alpha = 0.65f),
                                        fontSize = 11.sp,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Center PIN Pad (if activated)
            AnimatedVisibility(
                visible = showPinPad && !config.lockPinCode.isNullOrEmpty(),
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .offset { IntOffset(shakeOffsetX.value.roundToInt(), 0) }
                        .testTag("lock_pin_pad")
                ) {
                    Text(
                        text = if (pinError) "Неверный PIN-код" else "Введите PIN-код",
                        color = if (pinError) Color(0xFFFF7A7A) else Color.White.copy(alpha = 0.88f),
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        repeat(4) { idx ->
                            val filled = idx < enteredPin.length
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(if (filled) accent else Color.Transparent)
                                    .border(
                                        BorderStroke(1.5.dp, if (pinError) Color(0xFFFF7A7A) else Color.White.copy(alpha = 0.7f)),
                                        CircleShape
                                    )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(18.dp))

                    val rows = listOf(
                        listOf("1", "2", "3"),
                        listOf("4", "5", "6"),
                        listOf("7", "8", "9"),
                        listOf("BACK", "0", "CANCEL")
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        rows.forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                row.forEach { key ->
                                    when (key) {
                                        "BACK" -> PinGlassKey(
                                            config = config,
                                            onClick = {
                                                if (enteredPin.isNotEmpty()) {
                                                    enteredPin = enteredPin.dropLast(1)
                                                    pinError = false
                                                }
                                            }
                                        ) {
                                            Icon(
                                                Icons.AutoMirrored.Rounded.Backspace,
                                                contentDescription = "Стереть",
                                                tint = Color.White,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        "CANCEL" -> PinGlassKey(
                                            config = config,
                                            onClick = {
                                                enteredPin = ""
                                                showPinPad = false
                                            }
                                        ) {
                                            Text("Скрыть", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                                        }
                                        else -> PinGlassKey(
                                            config = config,
                                            onClick = { handlePinDigit(key) }
                                        ) {
                                            Text(
                                                text = key,
                                                color = Color.White,
                                                fontFamily = OutfitFontFamily,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 24.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Swipe Pill & Corner Shortcuts
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassSurface(
                    config = config,
                    shape = CircleShape,
                    elevation = 4.dp,
                    onClick = {
                        val dial = Intent(Intent.ACTION_DIAL).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                        runCatching { context.startActivity(dial) }
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Call, contentDescription = "Телефон", tint = Color.White, modifier = Modifier.size(21.dp))
                    }
                }

                if (!showPinPad) {
                    LiquidGlassSurface(
                        config = config,
                        shape = CircleShape,
                        elevation = 6.dp,
                        onClick = {
                            if (!config.lockPinCode.isNullOrEmpty()) {
                                showPinPad = true
                            } else {
                                unlockWithSpring()
                            }
                        },
                        modifier = Modifier
                            .height(44.dp)
                            .testTag("lock_unlock_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowUp,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (!config.lockPinCode.isNullOrEmpty()) "PIN / Разблокировать" else "Свайп вверх",
                                color = Color.White,
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.width(48.dp))
                }

                LiquidGlassSurface(
                    config = config,
                    shape = CircleShape,
                    elevation = 4.dp,
                    onClick = {
                        val cam = Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        runCatching { context.startActivity(cam) }
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = "Камера", tint = Color.White, modifier = Modifier.size(21.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun PinGlassKey(
    config: LauncherConfig,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    LiquidGlassSurface(
        config = config,
        shape = CircleShape,
        elevation = 4.dp,
        onClick = onClick,
        modifier = Modifier.size(66.dp)
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            content()
        }
    }
}

private fun readLockBatteryPercent(context: Context): Int {
    val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
    return if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt() else 100
}
