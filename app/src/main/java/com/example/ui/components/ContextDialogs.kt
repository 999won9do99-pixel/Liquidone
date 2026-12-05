package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.activity.compose.BackHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppEntry
import com.example.model.HomeGridItem
import com.example.model.IconOverride
import com.example.model.IconShapeType
import com.example.model.LauncherConfig
import com.example.ui.theme.CyanRefraction
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaFontFamily

@Composable
fun AppContextMenuDialog(
    app: AppEntry,
    config: LauncherConfig,
    isPinnedToDock: Boolean,
    isOnCurrentHomePage: Boolean,
    onDismiss: () -> Unit,
    onCustomizeIcon: () -> Unit,
    onToggleDock: () -> Unit,
    onToggleHome: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleHidden: () -> Unit,
    onCreateFolder: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onUninstall: () -> Unit
) {
    val isFavorite = app.id in config.favoriteAppIds
    val isHidden = app.id in config.hiddenAppIds
    val customLabel = config.iconOverrides[app.id]?.customLabel ?: app.label

    BackHandler(onBack = onDismiss)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(onClick = onDismiss)
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
            LiquidGlassSurface(
                config = config,
                shape = RoundedCornerShape(30.dp),
                opacityMultiplier = 1.6f,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = false, onClick = {})
                    .testTag("app_context_menu")
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val ov = config.iconOverrides[app.id]
                        StyledIconTile(
                            app = app,
                            config = config,
                            shape = resolveIconShape(ov?.customShape ?: config.iconShape, config.iconCornerRadiusDp),
                            effectiveTint = ov?.customTintArgb?.let { Color(it) } ?: Color(config.iconTintArgb),
                            effectiveZoom = ov?.iconZoomOverride ?: config.iconInnerZoom,
                            customGlyph = CustomGlyphCatalog.find(ov?.customGlyphKey),
                            modifier = Modifier.size(52.dp)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = customLabel,
                                color = Color.White,
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 18.sp
                            )
                            Text(
                                text = app.packageName,
                                color = Color.White.copy(alpha = 0.56f),
                                fontFamily = PlusJakartaFontFamily,
                                fontSize = 11.5.sp,
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    ContextActionRow(
                        icon = Icons.Rounded.Palette,
                        label = "Кастомизировать иконку",
                        accent = CyanRefraction,
                        onClick = {
                            onDismiss()
                            onCustomizeIcon()
                        },
                        testTag = "ctx_customize_icon"
                    )
                    ContextActionRow(
                        icon = Icons.Rounded.PushPin,
                        label = if (isPinnedToDock) "Убрать из дока" else "Закрепить в доке",
                        onClick = {
                            onToggleDock()
                            onDismiss()
                        }
                    )
                    ContextActionRow(
                        icon = Icons.Rounded.AddToHomeScreen,
                        label = if (isOnCurrentHomePage) "Убрать с рабочего стола" else "Добавить на рабочий стол",
                        onClick = {
                            onToggleHome()
                            onDismiss()
                        }
                    )
                    ContextActionRow(
                        icon = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        label = if (isFavorite) "Убрать из избранного" else "В избранное",
                        onClick = {
                            onToggleFavorite()
                            onDismiss()
                        }
                    )
                    ContextActionRow(
                        icon = Icons.Rounded.CreateNewFolder,
                        label = "Создать папку на экране",
                        onClick = {
                            onCreateFolder()
                            onDismiss()
                        }
                    )
                    ContextActionRow(
                        icon = if (isHidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                        label = if (isHidden) "Показать приложение" else "Скрыть из списка",
                        onClick = {
                            onToggleHidden()
                            onDismiss()
                        }
                    )
                    ContextActionRow(
                        icon = Icons.Rounded.Info,
                        label = "О приложении",
                        onClick = {
                            onDismiss()
                            onOpenAppInfo()
                        }
                    )
                    if (!app.isSystemApp) {
                        ContextActionRow(
                            icon = Icons.Rounded.DeleteOutline,
                            label = "Удалить",
                            accent = Color(0xFFFF7A7A),
                            onClick = {
                                onDismiss()
                                onUninstall()
                            }
                        )
                    }
                }
            }
        }
}

@Composable
private fun ContextActionRow(
    icon: ImageVector,
    label: String,
    accent: Color = Color.White,
    testTag: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = accent,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            color = if (accent == Color.White) Color.White else accent,
            fontFamily = PlusJakartaFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.5.sp
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PerAppIconEditorDialog(
    app: AppEntry,
    config: LauncherConfig,
    onDismiss: () -> Unit,
    onSave: (IconOverride?) -> Unit
) {
    val existing = config.iconOverrides[app.id]
    var customLabel by remember { mutableStateOf(existing?.customLabel ?: "") }
    var selectedShape by remember { mutableStateOf(existing?.customShape) }
    var selectedTintArgb by remember { mutableStateOf(existing?.customTintArgb) }
    var selectedGlyphKey by remember { mutableStateOf(existing?.customGlyphKey) }
    var zoomOverride by remember { mutableFloatStateOf(existing?.iconZoomOverride ?: config.iconInnerZoom) }

    val tintPalette = remember {
        listOf(
            0xFF56E2FFL, 0xFF3E7BFAL, 0xFFB39DFFL, 0xFFFF8F70L, 0xFF4BE8B5L,
            0xFFFF5E97L, 0xFFFFD166L, 0xFF9BF6FFL, 0xFFE2E8F0L, 0xFF6366F1L
        )
    }

    BackHandler(onBack = onDismiss)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.58f))
            .clickable(onClick = onDismiss)
            .padding(horizontal = 18.dp, vertical = 32.dp),
        contentAlignment = Alignment.Center
    ) {
            LiquidGlassSurface(
                config = config,
                shape = RoundedCornerShape(30.dp),
                opacityMultiplier = 1.75f,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 680.dp)
                    .clickable(enabled = false, onClick = {})
                    .testTag("per_app_icon_editor")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Иконка: ${app.label}",
                            color = Color.White,
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 19.sp
                        )
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "Закрыть", tint = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Live Preview
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color.Black.copy(alpha = 0.28f))
                            .padding(vertical = 18.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            StyledIconTile(
                                app = app,
                                config = config,
                                shape = resolveIconShape(selectedShape ?: config.iconShape, config.iconCornerRadiusDp),
                                effectiveTint = selectedTintArgb?.let { Color(it) } ?: Color(config.iconTintArgb),
                                effectiveZoom = zoomOverride,
                                customGlyph = CustomGlyphCatalog.find(selectedGlyphKey),
                                modifier = Modifier.size(72.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = customLabel.ifBlank { app.label },
                                color = Color.White,
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = customLabel,
                        onValueChange = { customLabel = it },
                        label = { Text("Название на рабочем столе") },
                        placeholder = { Text(app.label) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = CyanRefraction,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.28f),
                            focusedLabelColor = CyanRefraction,
                            unfocusedLabelColor = Color.White.copy(alpha = 0.65f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Форма этой иконки",
                        color = Color.White.copy(alpha = 0.85f),
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ShapeChip(
                            label = "Как везде",
                            selected = selectedShape == null,
                            onClick = { selectedShape = null }
                        )
                        IconShapeType.entries.forEach { shape ->
                            ShapeChip(
                                label = shape.displayName,
                                selected = selectedShape == shape,
                                onClick = { selectedShape = shape }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Персональный оттенок стекла",
                        color = Color.White.copy(alpha = 0.85f),
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        item {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.14f))
                                    .border(
                                        BorderStroke(
                                            if (selectedTintArgb == null) 2.dp else 1.dp,
                                            if (selectedTintArgb == null) Color.White else Color.White.copy(alpha = 0.3f)
                                        ),
                                        CircleShape
                                    )
                                    .clickable { selectedTintArgb = null },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.RestartAlt,
                                    contentDescription = "Сброс цвета",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        items(tintPalette) { argb ->
                            val selected = selectedTintArgb == argb
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(argb))
                                    .border(
                                        BorderStroke(if (selected) 2.5.dp else 1.dp, Color.White),
                                        CircleShape
                                    )
                                    .clickable { selectedTintArgb = argb },
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = Color.Black,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Масштаб рисунка: ${(zoomOverride * 100).toInt()}%",
                        color = Color.White.copy(alpha = 0.85f),
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                    Slider(
                        value = zoomOverride,
                        onValueChange = { zoomOverride = it },
                        valueRange = 0.60f..1.15f,
                        colors = SliderDefaults.colors(
                            thumbColor = CyanRefraction,
                            activeTrackColor = CyanRefraction
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Заменить иконку на минималистичный символ",
                        color = Color.White.copy(alpha = 0.85f),
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ShapeChip(
                            label = "Стандартная",
                            selected = selectedGlyphKey == null,
                            onClick = { selectedGlyphKey = null }
                        )
                        CustomGlyphCatalog.options.forEach { glyph ->
                            val selected = selectedGlyphKey == glyph.key
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (selected) CyanRefraction.copy(alpha = 0.35f)
                                        else Color.White.copy(alpha = 0.10f)
                                    )
                                    .border(
                                        BorderStroke(
                                            1.dp,
                                            if (selected) CyanRefraction else Color.White.copy(alpha = 0.18f)
                                        ),
                                        RoundedCornerShape(14.dp)
                                    )
                                    .clickable { selectedGlyphKey = glyph.key },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = glyph.vector,
                                    contentDescription = glyph.label,
                                    tint = Color.White,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(
                            onClick = {
                                onSave(null)
                                onDismiss()
                            }
                        ) {
                            Text("Сбросить", color = Color.White.copy(alpha = 0.75f))
                        }

                        Button(
                            onClick = {
                                onSave(
                                    IconOverride(
                                        customLabel = customLabel.trim().takeIf { it.isNotEmpty() },
                                        customTintArgb = selectedTintArgb,
                                        customShape = selectedShape,
                                        customGlyphKey = selectedGlyphKey,
                                        iconZoomOverride = if (zoomOverride != config.iconInnerZoom) zoomOverride else null
                                    )
                                )
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyanRefraction,
                                contentColor = Color.Black
                            )
                        ) {
                            Text("Применить", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
}

@Composable
private fun ShapeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) CyanRefraction.copy(alpha = 0.32f) else Color.White.copy(alpha = 0.10f))
            .border(
                BorderStroke(1.dp, if (selected) CyanRefraction else Color.White.copy(alpha = 0.22f)),
                CircleShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            color = Color.White,
            fontFamily = PlusJakartaFontFamily,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
fun FolderExpandedModal(
    folder: HomeGridItem.FolderItem,
    appsById: Map<String, AppEntry>,
    config: LauncherConfig,
    onDismiss: () -> Unit,
    onLaunchApp: (AppEntry, Rect) -> Unit,
    onRename: (String) -> Unit,
    onRemoveApp: (String) -> Unit
) {
    var titleText by remember(folder.id) { mutableStateOf(folder.title) }
    var editingTitle by remember { mutableStateOf(false) }
    val boundsMap = remember { mutableStateMapOf<String, Rect>() }
    val folderApps = folder.appIds.mapNotNull { appsById[it] }

    BackHandler(onBack = onDismiss)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.48f))
            .clickable(onClick = onDismiss)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
            LiquidGlassSurface(
                config = config,
                shape = RoundedCornerShape(34.dp),
                opacityMultiplier = 1.65f,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = false, onClick = {})
                    .testTag("folder_expanded_modal")
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (editingTitle) {
                            OutlinedTextField(
                                value = titleText,
                                onValueChange = { titleText = it },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = CyanRefraction
                                )
                            )
                            IconButton(onClick = {
                                onRename(titleText)
                                editingTitle = false
                            }) {
                                Icon(Icons.Rounded.Check, contentDescription = "Сохранить имя", tint = CyanRefraction)
                            }
                        } else {
                            Text(
                                text = folder.title,
                                color = Color.White,
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 22.sp,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { editingTitle = true }
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "Закрыть папку", tint = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        contentPadding = PaddingValues(4.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.heightIn(max = 360.dp)
                    ) {
                        items(folderApps, key = { it.id }) { app ->
                            Box {
                                LauncherAppIcon(
                                    app = app,
                                    config = config,
                                    onBoundsChanged = { boundsMap[app.id] = it },
                                    onClick = {
                                        val rect = boundsMap[app.id] ?: Rect(400f, 800f, 560f, 960f)
                                        onDismiss()
                                        onLaunchApp(app, rect)
                                    },
                                    onLongClick = { onRemoveApp(app.id) }
                                )
                                Icon(
                                    imageVector = Icons.Rounded.RemoveCircleOutline,
                                    contentDescription = "Убрать из папки",
                                    tint = Color.White.copy(alpha = 0.65f),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(18.dp)
                                        .clickable { onRemoveApp(app.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
}
