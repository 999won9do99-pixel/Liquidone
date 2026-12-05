package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.provider.AlarmClock
import android.provider.Settings
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppEntry
import com.example.model.HomeGridItem
import com.example.model.LauncherConfig
import com.example.ui.theme.CyanRefraction
import com.example.ui.theme.MintGlass
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LiquidClockHeroWidget(
    config: LauncherConfig,
    isDefaultHome: Boolean,
    onRequestDefaultHome: () -> Unit,
    onOpenStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var batteryPct by remember { mutableIntStateOf(readBatteryPercent(context)) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            batteryPct = readBatteryPercent(context)
            delay(15_000L)
        }
    }

    val timeFormatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val dateFormatter = remember { SimpleDateFormat("EEEE, d MMMM", Locale("ru")) }
    val dateText = remember(nowMillis) {
        dateFormatter.format(Date(nowMillis)).replaceFirstChar { it.uppercase() }
    }

    LiquidGlassSurface(
        config = config,
        shape = RoundedCornerShape(30.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("clock_hero_widget"),
        onClick = {
            val clockIntent = Intent(AlarmClock.ACTION_SHOW_ALARMS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(clockIntent) }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = timeFormatter.format(Date(nowMillis)),
                        color = Color.White,
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Light,
                        fontSize = 52.sp,
                        lineHeight = 54.sp,
                        letterSpacing = (-1.5).sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = dateText,
                        color = Color.White.copy(alpha = 0.80f),
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Battery glass pill
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = if (batteryPct > 85) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                            contentDescription = "Заряд батареи",
                            tint = MintGlass,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$batteryPct%",
                            color = Color.White,
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                    }

                    // Studio shortcut pill
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .testTag("studio_shortcut_pill")
                            .clip(CircleShape)
                            .background(config.glassTintPreset.accentColor.copy(alpha = 0.24f))
                            .clickable(onClick = onOpenStudio)
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "Студия LiquidOne",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Стиль",
                            color = Color.White,
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp
                        )
                    }
                }
            }

            if (!isDefaultHome) {
                Spacer(modifier = Modifier.height(12.dp))
                LiquidGlassSurface(
                    config = config,
                    shape = RoundedCornerShape(16.dp),
                    tintOverride = CyanRefraction,
                    opacityMultiplier = 0.95f,
                    elevation = 0.dp,
                    onClick = onRequestDefaultHome,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("set_default_home_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Home,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Поставить как рабочий стол",
                                color = Color.White,
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp
                            )
                        }
                        Text(
                            text = "Выбрать",
                            color = CyanRefraction,
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickableNoRipple(onOpenStudio)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MintGlass,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Активен как основной рабочий стол",
                        color = Color.White.copy(alpha = 0.72f),
                        fontFamily = PlusJakartaFontFamily,
                        fontSize = 11.5.sp
                    )
                }
            }
        }
    }
}

@Composable
fun LiquidQuickTogglesRow(
    config: LauncherConfig,
    onOpenStudio: () -> Unit,
    onLockScreen: () -> Unit,
    onOpenSystemSettings: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        QuickToggleGlassChip(
            config = config,
            icon = Icons.Rounded.Wifi,
            label = "Wi-Fi",
            onClick = { onOpenSystemSettings(Settings.ACTION_WIFI_SETTINGS) },
            modifier = Modifier.weight(1f)
        )
        QuickToggleGlassChip(
            config = config,
            icon = Icons.Rounded.Lock,
            label = "Блок",
            onClick = onLockScreen,
            modifier = Modifier.weight(1f)
        )
        QuickToggleGlassChip(
            config = config,
            icon = Icons.Rounded.Palette,
            label = "Иконки",
            onClick = onOpenStudio,
            modifier = Modifier.weight(1f)
        )
        QuickToggleGlassChip(
            config = config,
            icon = Icons.Rounded.Settings,
            label = "Система",
            onClick = { onOpenSystemSettings(Settings.ACTION_SETTINGS) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun QuickToggleGlassChip(
    config: LauncherConfig,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LiquidGlassSurface(
        config = config,
        shape = RoundedCornerShape(20.dp),
        elevation = 4.dp,
        onClick = onClick,
        modifier = modifier.height(54.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                color = Color.White.copy(alpha = 0.86f),
                fontFamily = PlusJakartaFontFamily,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@Composable
fun LiquidSearchPill(
    config: LauncherConfig,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LiquidGlassSurface(
        config = config,
        shape = CircleShape,
        elevation = 6.dp,
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("home_search_pill")
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Поиск приложений",
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Поиск приложений…",
                    color = Color.White.copy(alpha = 0.72f),
                    fontFamily = PlusJakartaFontFamily,
                    fontSize = 14.sp
                )
            }
            Text(
                text = "Свайп ↑",
                color = config.glassTintPreset.accentColor,
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.5.sp
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeFolderIconTile(
    folder: HomeGridItem.FolderItem,
    appsById: Map<String, AppEntry>,
    config: LauncherConfig,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val folderApps = folder.appIds.mapNotNull { appsById[it] }.take(4)
    val shape = remember(config.iconShape, config.iconCornerRadiusDp) {
        resolveIconShape(config.iconShape, config.iconCornerRadiusDp)
    }

    Column(
        modifier = modifier
            .testTag("folder_tile_${folder.id}")
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(vertical = 4.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LiquidGlassSurface(
            config = config,
            shape = shape,
            tintOverride = folder.tintArgb?.let { Color(it) },
            opacityMultiplier = 1.25f,
            elevation = 8.dp,
            modifier = Modifier.size(config.iconSizeDp.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(7.dp),
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                for (row in 0 until 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        for (col in 0 until 2) {
                            val idx = row * 2 + col
                            val miniApp = folderApps.getOrNull(idx)
                            val miniSize = (config.iconSizeDp * 0.31f).dp
                            if (miniApp?.iconBitmap != null) {
                                Image(
                                    bitmap = miniApp.iconBitmap,
                                    contentDescription = miniApp.label,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(miniSize)
                                        .clip(RoundedCornerShape(6.dp))
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(miniSize)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color.White.copy(alpha = 0.12f))
                                )
                            }
                        }
                    }
                }
            }
        }

        if (config.showLabels) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = folder.title,
                color = Color.White,
                fontSize = config.labelSizeSp.sp,
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

private fun readBatteryPercent(context: Context): Int {
    val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
    return if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt() else 100
}

@Composable
private fun Modifier.clickableNoRipple(onClick: () -> Unit): Modifier =
    this.clickable(
        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
        indication = null,
        onClick = onClick
    )
