package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AnimationFeel
import com.example.model.GlassTintPreset
import com.example.model.HomeGridItem
import com.example.model.IconFinishStyle
import com.example.model.IconOverride
import com.example.model.IconShapeType
import com.example.model.LauncherConfig
import com.example.model.LockClockStyle
import com.example.model.WallpaperSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(name = "liquid_one_prefs")

class LauncherPreferencesRepository(private val context: Context) {

    private object Keys {
        val ICON_SHAPE = stringPreferencesKey("icon_shape")
        val ICON_FINISH = stringPreferencesKey("icon_finish")
        val ICON_CORNER_RADIUS = floatPreferencesKey("icon_corner_radius")
        val ICON_SIZE = floatPreferencesKey("icon_size")
        val ICON_INNER_ZOOM = floatPreferencesKey("icon_inner_zoom")
        val ICON_TINT_ARGB = longPreferencesKey("icon_tint_argb")
        val ICON_GLASS_OPACITY = floatPreferencesKey("icon_glass_opacity")
        val ICON_BORDER_WIDTH = floatPreferencesKey("icon_border_width")
        val ICON_GLOW = booleanPreferencesKey("icon_glow")
        val SHOW_LABELS = booleanPreferencesKey("show_labels")
        val LABEL_SIZE = floatPreferencesKey("label_size")
        val LABEL_TWO_LINES = booleanPreferencesKey("label_two_lines")
        val SHOW_NOTIF_DOTS = booleanPreferencesKey("show_notif_dots")

        val GLASS_BLUR = floatPreferencesKey("glass_blur")
        val GLASS_OPACITY = floatPreferencesKey("glass_opacity")
        val GLASS_SPECULAR = floatPreferencesKey("glass_specular")
        val GLASS_TINT_PRESET = stringPreferencesKey("glass_tint_preset")

        val ANIMATION_FEEL = stringPreferencesKey("animation_feel")
        val ANIMATION_SPEED = floatPreferencesKey("animation_speed")
        val LAUNCH_DEPTH_BLUR = booleanPreferencesKey("launch_depth_blur")
        val JELLY_PRESS = booleanPreferencesKey("jelly_press")

        val MATERIAL_YOU_ENABLED = booleanPreferencesKey("material_you_enabled")
        val MATERIAL_YOU_WALLPAPER_SYNC = booleanPreferencesKey("material_you_wallpaper_sync")
        val LOCK_SCREEN_ENABLED = booleanPreferencesKey("lock_screen_enabled")
        val LOCK_SCREEN_ON_WAKE = booleanPreferencesKey("lock_screen_on_wake")
        val DOUBLE_TAP_TO_LOCK = booleanPreferencesKey("double_tap_to_lock")
        val LOCK_CLOCK_STYLE = stringPreferencesKey("lock_clock_style")
        val LOCK_SHOW_WIDGETS = booleanPreferencesKey("lock_show_widgets")
        val LOCK_PIN_CODE = stringPreferencesKey("lock_pin_code")

        val GRID_COLUMNS = intPreferencesKey("grid_columns")
        val GRID_ROWS = intPreferencesKey("grid_rows")
        val DOCK_VISIBLE = booleanPreferencesKey("dock_visible")
        val SHOW_CLOCK_WIDGET = booleanPreferencesKey("show_clock_widget")
        val SHOW_SEARCH_PILL = booleanPreferencesKey("show_search_pill")
        val SHOW_QUICK_TOGGLES = booleanPreferencesKey("show_quick_toggles")

        val WALLPAPER_SOURCE = stringPreferencesKey("wallpaper_source")
        val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
        val WALLPAPER_DIMMING = floatPreferencesKey("wallpaper_dimming")

        val DOCK_APPS_JSON = stringPreferencesKey("dock_apps_json")
        val HOME_PAGES_JSON = stringPreferencesKey("home_pages_json")
        val HIDDEN_APPS_JSON = stringPreferencesKey("hidden_apps_json")
        val FAVORITE_APPS_JSON = stringPreferencesKey("favorite_apps_json")
        val RECENT_APPS_JSON = stringPreferencesKey("recent_apps_json")
        val ICON_OVERRIDES_JSON = stringPreferencesKey("icon_overrides_json")
        val LAYOUT_INITIALIZED = booleanPreferencesKey("layout_initialized")
    }

    val configFlow: Flow<LauncherConfig> = context.launcherDataStore.data.map { prefs ->
        LauncherConfig(
            iconShape = enumOrDefault(prefs[Keys.ICON_SHAPE], IconShapeType.SQUIRCLE),
            iconFinish = enumOrDefault(prefs[Keys.ICON_FINISH], IconFinishStyle.LIQUID_GLASS),
            iconCornerRadiusDp = prefs[Keys.ICON_CORNER_RADIUS] ?: 20f,
            iconSizeDp = prefs[Keys.ICON_SIZE] ?: 60f,
            iconInnerZoom = prefs[Keys.ICON_INNER_ZOOM] ?: 0.88f,
            iconTintArgb = prefs[Keys.ICON_TINT_ARGB] ?: 0xFF56E2FF,
            iconGlassOpacity = prefs[Keys.ICON_GLASS_OPACITY] ?: 0.26f,
            iconBorderWidthDp = prefs[Keys.ICON_BORDER_WIDTH] ?: 1.2f,
            iconGlowEnabled = prefs[Keys.ICON_GLOW] ?: true,
            showLabels = prefs[Keys.SHOW_LABELS] ?: true,
            labelSizeSp = prefs[Keys.LABEL_SIZE] ?: 11.5f,
            labelTwoLines = prefs[Keys.LABEL_TWO_LINES] ?: false,
            showNotificationDots = prefs[Keys.SHOW_NOTIF_DOTS] ?: true,
            glassBlurDp = prefs[Keys.GLASS_BLUR] ?: 18f,
            glassOpacity = prefs[Keys.GLASS_OPACITY] ?: 0.24f,
            glassSpecularIntensity = prefs[Keys.GLASS_SPECULAR] ?: 0.75f,
            glassTintPreset = enumOrDefault(prefs[Keys.GLASS_TINT_PRESET], GlassTintPreset.MATERIAL_YOU),
            animationFeel = enumOrDefault(prefs[Keys.ANIMATION_FEEL], AnimationFeel.ONE_UI_SPRING),
            animationSpeedMultiplier = prefs[Keys.ANIMATION_SPEED] ?: 1.0f,
            launchDepthBlurEnabled = prefs[Keys.LAUNCH_DEPTH_BLUR] ?: true,
            jellyPressEnabled = prefs[Keys.JELLY_PRESS] ?: true,
            materialYouEnabled = prefs[Keys.MATERIAL_YOU_ENABLED] ?: true,
            materialYouWallpaperSync = prefs[Keys.MATERIAL_YOU_WALLPAPER_SYNC] ?: true,
            lockScreenEnabled = prefs[Keys.LOCK_SCREEN_ENABLED] ?: true,
            lockScreenOnWake = prefs[Keys.LOCK_SCREEN_ON_WAKE] ?: false,
            doubleTapToLock = prefs[Keys.DOUBLE_TAP_TO_LOCK] ?: true,
            lockClockStyle = enumOrDefault(prefs[Keys.LOCK_CLOCK_STYLE], LockClockStyle.GLASS_OUTLINE),
            lockShowWidgets = prefs[Keys.LOCK_SHOW_WIDGETS] ?: true,
            lockPinCode = prefs[Keys.LOCK_PIN_CODE],
            gridColumns = prefs[Keys.GRID_COLUMNS] ?: 4,
            gridRows = prefs[Keys.GRID_ROWS] ?: 5,
            dockVisible = prefs[Keys.DOCK_VISIBLE] ?: true,
            showClockWidget = prefs[Keys.SHOW_CLOCK_WIDGET] ?: true,
            showSearchPill = prefs[Keys.SHOW_SEARCH_PILL] ?: true,
            showQuickTogglesWidget = prefs[Keys.SHOW_QUICK_TOGGLES] ?: true,
            wallpaperSource = enumOrDefault(prefs[Keys.WALLPAPER_SOURCE], WallpaperSource.AURORA),
            customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI],
            wallpaperDimming = prefs[Keys.WALLPAPER_DIMMING] ?: 0.12f,
            dockAppIds = parseStringList(prefs[Keys.DOCK_APPS_JSON]),
            homePages = parseHomePages(prefs[Keys.HOME_PAGES_JSON]),
            hiddenAppIds = parseStringList(prefs[Keys.HIDDEN_APPS_JSON]).toSet(),
            favoriteAppIds = parseStringList(prefs[Keys.FAVORITE_APPS_JSON]).toSet(),
            recentAppIds = parseStringList(prefs[Keys.RECENT_APPS_JSON]),
            iconOverrides = parseIconOverrides(prefs[Keys.ICON_OVERRIDES_JSON]),
            layoutInitialized = prefs[Keys.LAYOUT_INITIALIZED] ?: false
        )
    }

    suspend fun saveConfig(config: LauncherConfig) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.ICON_SHAPE] = config.iconShape.name
            prefs[Keys.ICON_FINISH] = config.iconFinish.name
            prefs[Keys.ICON_CORNER_RADIUS] = config.iconCornerRadiusDp
            prefs[Keys.ICON_SIZE] = config.iconSizeDp
            prefs[Keys.ICON_INNER_ZOOM] = config.iconInnerZoom
            prefs[Keys.ICON_TINT_ARGB] = config.iconTintArgb
            prefs[Keys.ICON_GLASS_OPACITY] = config.iconGlassOpacity
            prefs[Keys.ICON_BORDER_WIDTH] = config.iconBorderWidthDp
            prefs[Keys.ICON_GLOW] = config.iconGlowEnabled
            prefs[Keys.SHOW_LABELS] = config.showLabels
            prefs[Keys.LABEL_SIZE] = config.labelSizeSp
            prefs[Keys.LABEL_TWO_LINES] = config.labelTwoLines
            prefs[Keys.SHOW_NOTIF_DOTS] = config.showNotificationDots

            prefs[Keys.GLASS_BLUR] = config.glassBlurDp
            prefs[Keys.GLASS_OPACITY] = config.glassOpacity
            prefs[Keys.GLASS_SPECULAR] = config.glassSpecularIntensity
            prefs[Keys.GLASS_TINT_PRESET] = config.glassTintPreset.name

            prefs[Keys.ANIMATION_FEEL] = config.animationFeel.name
            prefs[Keys.ANIMATION_SPEED] = config.animationSpeedMultiplier
            prefs[Keys.LAUNCH_DEPTH_BLUR] = config.launchDepthBlurEnabled
            prefs[Keys.JELLY_PRESS] = config.jellyPressEnabled

            prefs[Keys.MATERIAL_YOU_ENABLED] = config.materialYouEnabled
            prefs[Keys.MATERIAL_YOU_WALLPAPER_SYNC] = config.materialYouWallpaperSync
            prefs[Keys.LOCK_SCREEN_ENABLED] = config.lockScreenEnabled
            prefs[Keys.LOCK_SCREEN_ON_WAKE] = config.lockScreenOnWake
            prefs[Keys.DOUBLE_TAP_TO_LOCK] = config.doubleTapToLock
            prefs[Keys.LOCK_CLOCK_STYLE] = config.lockClockStyle.name
            prefs[Keys.LOCK_SHOW_WIDGETS] = config.lockShowWidgets
            if (config.lockPinCode != null) {
                prefs[Keys.LOCK_PIN_CODE] = config.lockPinCode
            } else {
                prefs.remove(Keys.LOCK_PIN_CODE)
            }

            prefs[Keys.GRID_COLUMNS] = config.gridColumns
            prefs[Keys.GRID_ROWS] = config.gridRows
            prefs[Keys.DOCK_VISIBLE] = config.dockVisible
            prefs[Keys.SHOW_CLOCK_WIDGET] = config.showClockWidget
            prefs[Keys.SHOW_SEARCH_PILL] = config.showSearchPill
            prefs[Keys.SHOW_QUICK_TOGGLES] = config.showQuickTogglesWidget

            prefs[Keys.WALLPAPER_SOURCE] = config.wallpaperSource.name
            if (config.customWallpaperUri != null) {
                prefs[Keys.CUSTOM_WALLPAPER_URI] = config.customWallpaperUri
            } else {
                prefs.remove(Keys.CUSTOM_WALLPAPER_URI)
            }
            prefs[Keys.WALLPAPER_DIMMING] = config.wallpaperDimming

            prefs[Keys.DOCK_APPS_JSON] = encodeStringList(config.dockAppIds)
            prefs[Keys.HOME_PAGES_JSON] = encodeHomePages(config.homePages)
            prefs[Keys.HIDDEN_APPS_JSON] = encodeStringList(config.hiddenAppIds.toList())
            prefs[Keys.FAVORITE_APPS_JSON] = encodeStringList(config.favoriteAppIds.toList())
            prefs[Keys.RECENT_APPS_JSON] = encodeStringList(config.recentAppIds)
            prefs[Keys.ICON_OVERRIDES_JSON] = encodeIconOverrides(config.iconOverrides)
            prefs[Keys.LAYOUT_INITIALIZED] = config.layoutInitialized
        }
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, default: T): T {
        if (raw.isNullOrBlank()) return default
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(default)
    }

    private fun encodeStringList(list: List<String>): String {
        val arr = JSONArray()
        list.forEach { arr.put(it) }
        return arr.toString()
    }

    private fun parseStringList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    add(arr.getString(i))
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeHomePages(pages: List<List<HomeGridItem>>): String {
        val pagesArr = JSONArray()
        pages.forEach { page ->
            val pageArr = JSONArray()
            page.forEach { item ->
                val obj = JSONObject()
                when (item) {
                    is HomeGridItem.AppShortcut -> {
                        obj.put("type", "app")
                        obj.put("id", item.id)
                        obj.put("pkg", item.packageName)
                        obj.put("act", item.activityName)
                    }
                    is HomeGridItem.FolderItem -> {
                        obj.put("type", "folder")
                        obj.put("id", item.id)
                        obj.put("title", item.title)
                        val appIdsArr = JSONArray()
                        item.appIds.forEach { appIdsArr.put(it) }
                        obj.put("apps", appIdsArr)
                        if (item.tintArgb != null) obj.put("tint", item.tintArgb)
                    }
                }
                pageArr.put(obj)
            }
            pagesArr.put(pageArr)
        }
        return pagesArr.toString()
    }

    private fun parseHomePages(raw: String?): List<List<HomeGridItem>> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val pagesArr = JSONArray(raw)
            buildList {
                for (p in 0 until pagesArr.length()) {
                    val pageArr = pagesArr.getJSONArray(p)
                    val items = buildList {
                        for (i in 0 until pageArr.length()) {
                            val obj = pageArr.getJSONObject(i)
                            when (obj.optString("type")) {
                                "app" -> add(
                                    HomeGridItem.AppShortcut(
                                        id = obj.getString("id"),
                                        packageName = obj.getString("pkg"),
                                        activityName = obj.getString("act")
                                    )
                                )
                                "folder" -> {
                                    val appsArr = obj.getJSONArray("apps")
                                    val apps = buildList {
                                        for (a in 0 until appsArr.length()) {
                                            add(appsArr.getString(a))
                                        }
                                    }
                                    add(
                                        HomeGridItem.FolderItem(
                                            id = obj.getString("id"),
                                            title = obj.getString("title"),
                                            appIds = apps,
                                            tintArgb = if (obj.has("tint")) obj.getLong("tint") else null
                                        )
                                    )
                                }
                            }
                        }
                    }
                    add(items)
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeIconOverrides(map: Map<String, IconOverride>): String {
        val root = JSONObject()
        map.forEach { (appId, ov) ->
            val obj = JSONObject()
            ov.customLabel?.let { obj.put("label", it) }
            ov.customTintArgb?.let { obj.put("tint", it) }
            ov.customShape?.let { obj.put("shape", it.name) }
            ov.customGlyphKey?.let { obj.put("glyph", it) }
            ov.iconZoomOverride?.let { obj.put("zoom", it.toDouble()) }
            root.put(appId, obj)
        }
        return root.toString()
    }

    private fun parseIconOverrides(raw: String?): Map<String, IconOverride> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val root = JSONObject(raw)
            buildMap {
                val keys = root.keys()
                while (keys.hasNext()) {
                    val appId = keys.next()
                    val obj = root.getJSONObject(appId)
                    val shapeStr = if (obj.has("shape")) obj.getString("shape") else null
                    put(
                        appId,
                        IconOverride(
                            customLabel = if (obj.has("label")) obj.getString("label") else null,
                            customTintArgb = if (obj.has("tint")) obj.getLong("tint") else null,
                            customShape = shapeStr?.let { s ->
                                runCatching { IconShapeType.valueOf(s) }.getOrNull()
                            },
                            customGlyphKey = if (obj.has("glyph")) obj.getString("glyph") else null,
                            iconZoomOverride = if (obj.has("zoom")) obj.getDouble("zoom").toFloat() else null
                        )
                    )
                }
            }
        }.getOrDefault(emptyMap())
    }
}
