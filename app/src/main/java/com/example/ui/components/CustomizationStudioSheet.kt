package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AnimationFeel
import com.example.model.AppEntry
import com.example.model.GlassTintPreset
import com.example.model.IconFinishStyle
import com.example.model.IconShapeType
import com.example.model.LauncherConfig
import com.example.model.LockClockStyle
import com.example.model.WallpaperSource
import com.example.ui.theme.CyanRefraction
import com.example.ui.theme.LocalMonetPalette
import com.example.ui.theme.MintGlass
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaFontFamily

enum class StudioTab(val title: String, val icon: ImageVector) {
    ICONS("Иконки", Icons.Rounded.Palette),
    GLASS("Стекло и 1UI 9", Icons.Rounded.AutoAwesome),
    LOCK_SCREEN("Блокировка", Icons.Rounded.Lock),
    WALLPAPER("Обои", Icons.Rounded.Wallpaper),
    DESKTOP("Экран", Icons.Rounded.GridView)
}

@Composable
fun CustomizationStudioSheet(
    apps: List<AppEntry>,
    config: LauncherConfig,
    isDefaultHome: Boolean,
    initialTab: StudioTab = StudioTab.ICONS,
    onUpdateConfig: ((LauncherConfig) -> LauncherConfig) -> Unit,
    onRequestDefaultHome: () -> Unit,
    onPreviewLaunchAnimation: (AppEntry, Rect) -> Unit,
    onPreviewLockScreen: () -> Unit,
    onResetVisuals: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }
    var previewIconRect by remember { mutableStateOf(Rect(360f, 300f, 520f, 460f)) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onUpdateConfig { cfg ->
                cfg.copy(
                    wallpaperSource = WallpaperSource.CUSTOM_URI,
                    customWallpaperUri = uri.toString()
                )
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF040812).copy(alpha = 0.68f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .testTag("customization_studio_sheet")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Студия LiquidOne",
                        color = Color.White,
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 23.sp
                    )
                    Text(
                        text = "Иконки, жидкое стекло и физика One UI 9",
                        color = Color.White.copy(alpha = 0.66f),
                        fontFamily = PlusJakartaFontFamily,
                        fontSize = 12.sp
                    )
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("studio_close_btn")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Закрыть студию", tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Live Icon & Glass Preview Strip
            val previewApps = remember(apps) { apps.take(4) }
            LiquidGlassSurface(
                config = config,
                shape = RoundedCornerShape(26.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (previewApps.isEmpty()) {
                        Text(
                            text = "Предпросмотр стиля иконок",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 13.sp
                        )
                    } else {
                        previewApps.forEachIndexed { idx, app ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .then(
                                        if (idx == 0) {
                                            Modifier.onGloballyPositioned { previewIconRect = it.boundsInRoot() }
                                        } else Modifier
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                LauncherAppIcon(
                                    app = app,
                                    config = config,
                                    onClick = { onPreviewLaunchAnimation(app, previewIconRect) },
                                    onLongClick = {}
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Tab Bar
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(StudioTab.entries) { tab ->
                    val selected = tab == activeTab
                    LiquidGlassSurface(
                        config = config,
                        shape = CircleShape,
                        tintOverride = if (selected) CyanRefraction else null,
                        opacityMultiplier = if (selected) 1.55f else 0.85f,
                        elevation = if (selected) 6.dp else 0.dp,
                        onClick = { activeTab = tab },
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("studio_tab_${tab.name}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.title,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = tab.title,
                                color = Color.White,
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.5.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Tab Content Card
            LiquidGlassSurface(
                config = config,
                shape = RoundedCornerShape(28.dp),
                opacityMultiplier = 1.25f,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    when (activeTab) {
                        StudioTab.ICONS -> IconsStudioContent(config, onUpdateConfig)
                        StudioTab.GLASS -> GlassAndAnimationStudioContent(
                            config = config,
                            onUpdateConfig = onUpdateConfig,
                            onTestAnimation = {
                                previewApps.firstOrNull()?.let { onPreviewLaunchAnimation(it, previewIconRect) }
                            }
                        )
                        StudioTab.LOCK_SCREEN -> LockScreenStudioContent(
                            config = config,
                            onUpdateConfig = onUpdateConfig,
                            onPreviewLockScreen = {
                                onClose()
                                onPreviewLockScreen()
                            }
                        )
                        StudioTab.WALLPAPER -> WallpaperStudioContent(
                            config = config,
                            onUpdateConfig = onUpdateConfig,
                            onPickPhoto = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        )
                        StudioTab.DESKTOP -> DesktopStudioContent(
                            config = config,
                            isDefaultHome = isDefaultHome,
                            onUpdateConfig = onUpdateConfig,
                            onRequestDefaultHome = onRequestDefaultHome,
                            onResetVisuals = onResetVisuals
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IconsStudioContent(
    config: LauncherConfig,
    onUpdateConfig: ((LauncherConfig) -> LauncherConfig) -> Unit
) {
    SectionTitle("Размер иконок")
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf(
            "S • 48" to 48f,
            "M • 58" to 58f,
            "L • 68" to 68f,
            "XL • 78" to 78f
        ).forEach { (label, dpVal) ->
            val selected = kotlin.math.abs(config.iconSizeDp - dpVal) < 2.5f
            Box(modifier = Modifier.weight(1f)) {
                StudioChoiceChip(
                    label = label,
                    selected = selected,
                    onClick = { onUpdateConfig { it.copy(iconSizeDp = dpVal) } }
                )
            }
        }
    }
    StudioSlider(
        label = "Точный размер: ${config.iconSizeDp.toInt()} dp",
        value = config.iconSizeDp,
        range = 42f..82f,
        onValueChange = { v -> onUpdateConfig { it.copy(iconSizeDp = v) } }
    )

    SectionTitle("Форма иконок")
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        IconShapeType.entries.forEach { shape ->
            StudioChoiceChip(
                label = shape.displayName,
                selected = config.iconShape == shape,
                onClick = { onUpdateConfig { it.copy(iconShape = shape) } }
            )
        }
    }

    if (config.iconShape == IconShapeType.ROUNDED_SQUARE) {
        StudioSlider(
            label = "Скругление углов: ${config.iconCornerRadiusDp.toInt()} dp",
            value = config.iconCornerRadiusDp,
            range = 6f..30f,
            onValueChange = { v -> onUpdateConfig { it.copy(iconCornerRadiusDp = v) } }
        )
    }

    SectionTitle("Стиль покрытия")
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        IconFinishStyle.entries.forEach { finish ->
            val selected = config.iconFinish == finish
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        if (selected) CyanRefraction.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.08f)
                    )
                    .border(
                        BorderStroke(1.dp, if (selected) CyanRefraction else Color.White.copy(alpha = 0.14f)),
                        RoundedCornerShape(18.dp)
                    )
                    .clickable { onUpdateConfig { it.copy(iconFinish = finish) } }
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = finish.displayName,
                        color = Color.White,
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = finish.subtitle,
                        color = Color.White.copy(alpha = 0.65f),
                        fontFamily = PlusJakartaFontFamily,
                        fontSize = 11.5.sp
                    )
                }
                if (selected) {
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = CyanRefraction)
                }
            }
        }
    }

    SectionTitle("Оттенок иконок")
    val palette = remember {
        listOf(
            0xFF56E2FFL, 0xFF3E7BFAL, 0xFFB39DFFL, 0xFFFF8F70L, 0xFF4BE8B5L,
            0xFFFF5E97L, 0xFFFFD166L, 0xFFE2E8F0L, 0xFF6366F1L, 0xFF22D3EEL
        )
    }
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(palette) { argb ->
            val selected = config.iconTintArgb == argb
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(argb))
                    .border(BorderStroke(if (selected) 2.5.dp else 1.dp, Color.White), CircleShape)
                    .clickable { onUpdateConfig { it.copy(iconTintArgb = argb) } },
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                }
            }
        }
    }

    StudioSlider(
        label = "Масштаб рисунка внутри: ${(config.iconInnerZoom * 100).toInt()}%",
        value = config.iconInnerZoom,
        range = 0.65f..1.15f,
        onValueChange = { v -> onUpdateConfig { it.copy(iconInnerZoom = v) } }
    )
    StudioSlider(
        label = "Прозрачность плитки стекла: ${(config.iconGlassOpacity * 100).toInt()}%",
        value = config.iconGlassOpacity,
        range = 0.08f..0.70f,
        onValueChange = { v -> onUpdateConfig { it.copy(iconGlassOpacity = v) } }
    )
    StudioSlider(
        label = "Толщина грани иконки: ${String.format("%.1f", config.iconBorderWidthDp)} dp",
        value = config.iconBorderWidthDp,
        range = 0f..2.6f,
        onValueChange = { v -> onUpdateConfig { it.copy(iconBorderWidthDp = v) } }
    )

    StudioToggleRow(
        title = "Неоновое свечение тени",
        checked = config.iconGlowEnabled,
        onCheckedChange = { c -> onUpdateConfig { it.copy(iconGlowEnabled = c) } }
    )
    StudioToggleRow(
        title = "Показывать названия",
        checked = config.showLabels,
        onCheckedChange = { c -> onUpdateConfig { it.copy(showLabels = c) } }
    )
    if (config.showLabels) {
        StudioSlider(
            label = "Размер шрифта подписей: ${String.format("%.1f", config.labelSizeSp)} sp",
            value = config.labelSizeSp,
            range = 9.5f..15f,
            onValueChange = { v -> onUpdateConfig { it.copy(labelSizeSp = v) } }
        )
        StudioToggleRow(
            title = "Подписи в 2 строки",
            checked = config.labelTwoLines,
            onCheckedChange = { c -> onUpdateConfig { it.copy(labelTwoLines = c) } }
        )
    }
    StudioToggleRow(
        title = "Точки статуса на иконках",
        checked = config.showNotificationDots,
        onCheckedChange = { c -> onUpdateConfig { it.copy(showNotificationDots = c) } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GlassAndAnimationStudioContent(
    config: LauncherConfig,
    onUpdateConfig: ((LauncherConfig) -> LauncherConfig) -> Unit,
    onTestAnimation: () -> Unit
) {
    val monet = LocalMonetPalette.current

    SectionTitle("Material You (Монет)")
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(monet.container.copy(alpha = 0.52f))
            .border(BorderStroke(1.dp, monet.primary.copy(alpha = 0.65f)), RoundedCornerShape(20.dp))
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Палитра Material You",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(monet.primary, monet.secondary, monet.container, monet.onContainer).forEach { c ->
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(c)
                                .border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                        )
                    }
                }
            }
            StudioToggleRow(
                title = "Включить динамические цвета Material You",
                checked = config.materialYouEnabled,
                onCheckedChange = { c ->
                    onUpdateConfig {
                        it.copy(
                            materialYouEnabled = c,
                            glassTintPreset = if (c) GlassTintPreset.MATERIAL_YOU else it.glassTintPreset
                        )
                    }
                }
            )
            if (config.materialYouEnabled) {
                StudioToggleRow(
                    title = "Брать палитру из текущих обоев",
                    checked = config.materialYouWallpaperSync,
                    onCheckedChange = { c -> onUpdateConfig { it.copy(materialYouWallpaperSync = c) } }
                )
            }
        }
    }

    SectionTitle("Атмосфера Liquid Glass")
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        GlassTintPreset.entries.forEach { preset ->
            StudioChoiceChip(
                label = preset.displayName,
                selected = config.glassTintPreset == preset,
                onClick = { onUpdateConfig { it.copy(glassTintPreset = preset) } }
            )
        }
    }

    StudioSlider(
        label = "Глубина размытия (Blur): ${config.glassBlurDp.toInt()} dp",
        value = config.glassBlurDp,
        range = 0f..32f,
        onValueChange = { v -> onUpdateConfig { it.copy(glassBlurDp = v) } }
    )
    StudioSlider(
        label = "Плотность стекла: ${(config.glassOpacity * 100).toInt()}%",
        value = config.glassOpacity,
        range = 0.08f..0.68f,
        onValueChange = { v -> onUpdateConfig { it.copy(glassOpacity = v) } }
    )
    StudioSlider(
        label = "Яркость бликов и преломления: ${(config.glassSpecularIntensity * 100).toInt()}%",
        value = config.glassSpecularIntensity,
        range = 0f..1f,
        onValueChange = { v -> onUpdateConfig { it.copy(glassSpecularIntensity = v) } }
    )

    SectionTitle("Анимации открытий One UI 9")
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AnimationFeel.entries.forEach { feel ->
            StudioChoiceChip(
                label = feel.displayName,
                selected = config.animationFeel == feel,
                onClick = { onUpdateConfig { it.copy(animationFeel = feel) } }
            )
        }
    }

    StudioSlider(
        label = "Длительность / Плавноcть: ${String.format("%.2f", config.animationSpeedMultiplier)}x",
        value = config.animationSpeedMultiplier,
        range = 0.6f..1.6f,
        onValueChange = { v -> onUpdateConfig { it.copy(animationSpeedMultiplier = v) } }
    )

    StudioToggleRow(
        title = "Глубинное размытие обоев при открытии",
        checked = config.launchDepthBlurEnabled,
        onCheckedChange = { c -> onUpdateConfig { it.copy(launchDepthBlurEnabled = c) } }
    )
    StudioToggleRow(
        title = "Желейная упругость нажатий (Jelly)",
        checked = config.jellyPressEnabled,
        onCheckedChange = { c -> onUpdateConfig { it.copy(jellyPressEnabled = c) } }
    )

    Button(
        onClick = onTestAnimation,
        colors = ButtonDefaults.buttonColors(
            containerColor = CyanRefraction,
            contentColor = Color.Black
        ),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("test_one_ui_anim_btn")
    ) {
        Icon(Icons.Rounded.PlayCircle, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Протестировать анимацию One UI 9", fontWeight = FontWeight.Bold)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LockScreenStudioContent(
    config: LauncherConfig,
    onUpdateConfig: ((LauncherConfig) -> LauncherConfig) -> Unit,
    onPreviewLockScreen: () -> Unit
) {
    var pinInput by remember(config.lockPinCode) { mutableStateOf(config.lockPinCode ?: "") }

    SectionTitle("Экран блокировки LiquidOne")
    StudioToggleRow(
        title = "Включить экран блокировки",
        checked = config.lockScreenEnabled,
        onCheckedChange = { c -> onUpdateConfig { it.copy(lockScreenEnabled = c) } }
    )
    StudioToggleRow(
        title = "Показывать при включении экрана",
        checked = config.lockScreenOnWake,
        onCheckedChange = { c -> onUpdateConfig { it.copy(lockScreenOnWake = c) } }
    )
    StudioToggleRow(
        title = "Двойной тап по рабочему столу — заблокировать",
        checked = config.doubleTapToLock,
        onCheckedChange = { c -> onUpdateConfig { it.copy(doubleTapToLock = c) } }
    )
    StudioToggleRow(
        title = "Виджеты на экране блокировки",
        checked = config.lockShowWidgets,
        onCheckedChange = { c -> onUpdateConfig { it.copy(lockShowWidgets = c) } }
    )

    SectionTitle("Стиль часов блокировки")
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LockClockStyle.entries.forEach { style ->
            StudioChoiceChip(
                label = style.displayName,
                selected = config.lockClockStyle == style,
                onClick = { onUpdateConfig { it.copy(lockClockStyle = style) } }
            )
        }
    }

    SectionTitle("PIN-код (4 цифры, необязательно)")
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(
            value = pinInput,
            onValueChange = { raw ->
                val digits = raw.filter { it.isDigit() }.take(4)
                pinInput = digits
                if (digits.length == 4) {
                    onUpdateConfig { it.copy(lockPinCode = digits) }
                } else if (digits.isEmpty()) {
                    onUpdateConfig { it.copy(lockPinCode = null) }
                }
            },
            placeholder = { Text("Например, 1234") },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = CyanRefraction,
                unfocusedBorderColor = Color.White.copy(alpha = 0.28f)
            ),
            modifier = Modifier.weight(1f)
        )
        if (config.lockPinCode != null) {
            TextButton(
                onClick = {
                    pinInput = ""
                    onUpdateConfig { it.copy(lockPinCode = null) }
                }
            ) {
                Text("Сбросить", color = Color(0xFFFF8A80))
            }
        }
    }

    Button(
        onClick = onPreviewLockScreen,
        colors = ButtonDefaults.buttonColors(
            containerColor = CyanRefraction,
            contentColor = Color.Black
        ),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("preview_lock_screen_btn")
    ) {
        Icon(Icons.Rounded.Lock, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Открыть экран блокировки сейчас", fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun WallpaperStudioContent(
    config: LauncherConfig,
    onUpdateConfig: ((LauncherConfig) -> LauncherConfig) -> Unit,
    onPickPhoto: () -> Unit
) {
    SectionTitle("Обои Liquid Glass")

    val builtIns = listOf(
        WallpaperSource.AURORA to R.drawable.img_wall_aurora_1796496474171,
        WallpaperSource.OBSIDIAN to R.drawable.img_wall_obsidian_1796496474979,
        WallpaperSource.PRISM to R.drawable.img_wall_prism_1796496476170
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        builtIns.forEach { (source, resId) ->
            val selected = config.wallpaperSource == source
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onUpdateConfig { it.copy(wallpaperSource = source) } },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(145.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .border(
                            BorderStroke(
                                if (selected) 2.5.dp else 1.dp,
                                if (selected) CyanRefraction else Color.White.copy(alpha = 0.2f)
                            ),
                            RoundedCornerShape(18.dp)
                        )
                ) {
                    Image(
                        painter = painterResource(id = resId),
                        contentDescription = source.displayName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (selected) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(CyanRefraction),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(14.dp))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = source.displayName,
                    color = Color.White,
                    fontFamily = PlusJakartaFontFamily,
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Button(
            onClick = onPickPhoto,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White.copy(alpha = 0.16f),
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Из галереи", fontSize = 13.sp)
        }

        Button(
            onClick = { onUpdateConfig { it.copy(wallpaperSource = WallpaperSource.SYSTEM_WALLPAPER) } },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (config.wallpaperSource == WallpaperSource.SYSTEM_WALLPAPER) CyanRefraction else Color.White.copy(alpha = 0.16f),
                contentColor = if (config.wallpaperSource == WallpaperSource.SYSTEM_WALLPAPER) Color.Black else Color.White
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.weight(1f)
        ) {
            Text("Градиент", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    }

    StudioSlider(
        label = "Затемнение обоев для контраста: ${(config.wallpaperDimming * 100).toInt()}%",
        value = config.wallpaperDimming,
        range = 0f..0.55f,
        onValueChange = { v -> onUpdateConfig { it.copy(wallpaperDimming = v) } }
    )
}

@Composable
private fun ColumnScope.DesktopStudioContent(
    config: LauncherConfig,
    isDefaultHome: Boolean,
    onUpdateConfig: ((LauncherConfig) -> LauncherConfig) -> Unit,
    onRequestDefaultHome: () -> Unit,
    onResetVisuals: () -> Unit
) {
    SectionTitle("Системный рабочий стол")

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (isDefaultHome) MintGlass.copy(alpha = 0.18f) else CyanRefraction.copy(alpha = 0.18f)
            )
            .border(
                BorderStroke(1.dp, if (isDefaultHome) MintGlass else CyanRefraction),
                RoundedCornerShape(20.dp)
            )
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Home,
                    contentDescription = null,
                    tint = if (isDefaultHome) MintGlass else CyanRefraction
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = if (isDefaultHome) "LiquidOne выбран по умолчанию" else "Установить как основной лаунчер",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = if (isDefaultHome) "Кнопка Home всегда возвращает на LiquidOne."
                        else "Откроется системный выбор приложения «Главный экран».",
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 12.sp
                    )
                }
            }
            Button(
                onClick = onRequestDefaultHome,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDefaultHome) Color.White.copy(alpha = 0.18f) else CyanRefraction,
                    contentColor = if (isDefaultHome) Color.White else Color.Black
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("studio_set_default_home_btn")
            ) {
                Text(
                    text = if (isDefaultHome) "Открыть настройки лаунчера" else "Сделать рабочим столом",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    SectionTitle("Сетка рабочего стола")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(4, 5, 6).forEach { cols ->
            StudioChoiceChip(
                label = "$cols колонки",
                selected = config.gridColumns == cols,
                onClick = { onUpdateConfig { it.copy(gridColumns = cols) } }
            )
        }
    }

    SectionTitle("Виджеты и элементы")
    StudioToggleRow(
        title = "Виджет часов и батареи One UI",
        checked = config.showClockWidget,
        onCheckedChange = { c -> onUpdateConfig { it.copy(showClockWidget = c) } }
    )
    StudioToggleRow(
        title = "Быстрые переключатели",
        checked = config.showQuickTogglesWidget,
        onCheckedChange = { c -> onUpdateConfig { it.copy(showQuickTogglesWidget = c) } }
    )
    StudioToggleRow(
        title = "Строка поиска на главном экране",
        checked = config.showSearchPill,
        onCheckedChange = { c -> onUpdateConfig { it.copy(showSearchPill = c) } }
    )
    StudioToggleRow(
        title = "Плавающий Liquid Glass док",
        checked = config.dockVisible,
        onCheckedChange = { c -> onUpdateConfig { it.copy(dockVisible = c) } }
    )

    TextButton(
        onClick = onResetVisuals,
        modifier = Modifier.align(Alignment.CenterHorizontally)
    ) {
        Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = Color.White.copy(alpha = 0.72f))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Сбросить стиль к стандартному", color = Color.White.copy(alpha = 0.78f))
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        color = Color.White,
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.5.sp
    )
}

@Composable
private fun StudioChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) CyanRefraction.copy(alpha = 0.30f) else Color.White.copy(alpha = 0.10f))
            .border(
                BorderStroke(1.dp, if (selected) CyanRefraction else Color.White.copy(alpha = 0.20f)),
                CircleShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            color = Color.White,
            fontFamily = PlusJakartaFontFamily,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 12.5.sp
        )
    }
}

@Composable
private fun StudioSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.86f),
            fontFamily = PlusJakartaFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp
        )
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = CyanRefraction,
                activeTrackColor = CyanRefraction,
                inactiveTrackColor = Color.White.copy(alpha = 0.22f)
            )
        )
    }
}

@Composable
private fun StudioToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            color = Color.White.copy(alpha = 0.90f),
            fontFamily = PlusJakartaFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.5.sp,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = CyanRefraction,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color.White.copy(alpha = 0.22f)
            )
        )
    }
}
