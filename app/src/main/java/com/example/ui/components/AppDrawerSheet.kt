package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppEntry
import com.example.model.LauncherConfig
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.viewmodel.DrawerFilter

@Composable
fun AppDrawerSheet(
    apps: List<AppEntry>,
    config: LauncherConfig,
    searchQuery: String,
    activeFilter: DrawerFilter,
    onSearchQueryChange: (String) -> Unit,
    onFilterChange: (DrawerFilter) -> Unit,
    onAppClick: (AppEntry, Rect) -> Unit,
    onAppLongClick: (AppEntry) -> Unit,
    onOpenStudio: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

    val boundsMap = remember { mutableStateMapOf<String, Rect>() }

    val filteredApps = remember(apps, searchQuery, activeFilter, config.hiddenAppIds, config.favoriteAppIds, config.recentAppIds, config.iconOverrides) {
        val base = when (activeFilter) {
            DrawerFilter.ALL -> apps.filterNot { it.id in config.hiddenAppIds }
            DrawerFilter.FAVORITES -> apps.filter { it.id in config.favoriteAppIds && it.id !in config.hiddenAppIds }
            DrawerFilter.RECENT -> {
                val byId = apps.associateBy { it.id }
                config.recentAppIds.mapNotNull { byId[it] }.filterNot { it.id in config.hiddenAppIds }
            }
            DrawerFilter.HIDDEN -> apps.filter { it.id in config.hiddenAppIds }
        }
        if (searchQuery.isBlank()) {
            base
        } else {
            val q = searchQuery.trim()
            base.filter { app ->
                val customLabel = config.iconOverrides[app.id]?.customLabel
                app.label.contains(q, ignoreCase = true) ||
                    (customLabel?.contains(q, ignoreCase = true) == true) ||
                    app.packageName.contains(q, ignoreCase = true)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF060B15).copy(alpha = 0.62f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp)
            .testTag("app_drawer_sheet")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Spacer(modifier = Modifier.height(8.dp))

            // Top bar with title, studio shortcut, and close button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Приложения",
                    color = Color.White,
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 24.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LiquidGlassSurface(
                        config = config,
                        shape = CircleShape,
                        elevation = 4.dp,
                        onClick = onOpenStudio,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("drawer_open_studio_btn")
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Настройки стиля",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    LiquidGlassSurface(
                        config = config,
                        shape = CircleShape,
                        elevation = 4.dp,
                        onClick = onClose,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("drawer_close_btn")
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Закрыть меню приложений",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Liquid Glass Search Box
            LiquidGlassSurface(
                config = config,
                shape = CircleShape,
                elevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("drawer_search_bar")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Поиск среди ${apps.size} приложений…",
                                color = Color.White.copy(alpha = 0.56f),
                                fontFamily = PlusJakartaFontFamily,
                                fontSize = 14.sp
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            singleLine = true,
                            textStyle = TextStyle(
                                color = Color.White,
                                fontFamily = PlusJakartaFontFamily,
                                fontSize = 14.5.sp
                            ),
                            cursorBrush = SolidColor(config.glassTintPreset.accentColor),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchQueryChange("") },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Очистить поиск",
                                tint = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Filter Pills
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(DrawerFilter.entries) { filter ->
                    val selected = filter == activeFilter
                    LiquidGlassSurface(
                        config = config,
                        shape = CircleShape,
                        tintOverride = if (selected) config.glassTintPreset.accentColor else null,
                        opacityMultiplier = if (selected) 1.55f else 0.85f,
                        elevation = if (selected) 6.dp else 0.dp,
                        onClick = { onFilterChange(filter) },
                        modifier = Modifier
                            .height(36.dp)
                            .testTag("drawer_filter_${filter.name}")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = filter.label,
                                color = Color.White,
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.5.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (filteredApps.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    LiquidGlassSurface(
                        config = config,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Text(
                            text = when (activeFilter) {
                                DrawerFilter.FAVORITES -> "Удерживайте любую иконку, чтобы добавить в избранное"
                                DrawerFilter.RECENT -> "Запустите приложение, чтобы оно появилось в недавних"
                                DrawerFilter.HIDDEN -> "Нет скрытых приложений"
                                DrawerFilter.ALL -> "Ничего не найдено по запросу «$searchQuery»"
                            },
                            color = Color.White.copy(alpha = 0.82f),
                            fontFamily = PlusJakartaFontFamily,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(config.gridColumns.coerceIn(4, 6)),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(filteredApps, key = { it.id }) { app ->
                        LauncherAppIcon(
                            app = app,
                            config = config,
                            onBoundsChanged = { rect -> boundsMap[app.id] = rect },
                            onClick = {
                                val bounds = boundsMap[app.id] ?: Rect(400f, 800f, 560f, 960f)
                                onAppClick(app, bounds)
                            },
                            onLongClick = { onAppLongClick(app) }
                        )
                    }
                }
            }
        }
    }
}
