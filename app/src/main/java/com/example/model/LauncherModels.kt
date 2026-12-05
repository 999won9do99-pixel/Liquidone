package com.example.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap

enum class IconShapeType(val displayName: String) {
    SQUIRCLE("One UI Сквиркл"),
    CIRCLE("Круг"),
    ROUNDED_SQUARE("Скруглённый"),
    PEBBLE("Капля"),
    HEXAGON("Гексагон"),
    PILL("Мягкий ромб")
}

enum class IconFinishStyle(val displayName: String, val subtitle: String) {
    ORIGINAL("Оригинал", "Нативные цвета в выбранной форме"),
    LIQUID_GLASS("Жидкое стекло", "Прозрачная линза с бликами"),
    MATERIAL_YOU("Material You", "Динамическая палитра системы и обоев"),
    TINTED_MONO("Монохром", "Единый тонированный оттенок"),
    DARK_OBSIDIAN("Тёмное стекло", "Глубокий дымчатый неон"),
    NEON_RIM("Неоновый контур", "Светящаяся грань по краю"),
    AURORA_GRADIENT("Аврора", "Радужное стекло с переливом")
}

enum class GlassTintPreset(
    val displayName: String,
    val baseColor: Color,
    val accentColor: Color
) {
    MATERIAL_YOU("Material You", Color(0xFF142033), Color(0xFF80D8FF)),
    CRYSTAL("Кристалл", Color(0xFFFFFFFF), Color(0xFF7BE8FF)),
    ICE("Арктический лёд", Color(0xFFD8F3FF), Color(0xFF52B6FF)),
    OBSIDIAN("Обсидиан", Color(0xFF0E1420), Color(0xFF6CD4FF)),
    AMETHYST("Аметист", Color(0xFF28194A), Color(0xFFC59BFF)),
    MINT("Мята", Color(0xFF10302E), Color(0xFF53F0C2)),
    PRISM("Призма", Color(0xFF2A1D3D), Color(0xFFFF9A76))
}

enum class AnimationFeel(
    val displayName: String,
    val dampingRatio: Float,
    val stiffness: Float
) {
    ONE_UI_SPRING("One UI 9 Пружина", 0.78f, 360f),
    CRISP_FAST("Молниеносная", 0.88f, 520f),
    FLUID_SILK("Шёлковый поток", 0.82f, 250f),
    JELLY_BOUNCE("Жидкий отскок", 0.64f, 320f)
}

enum class WallpaperSource(val displayName: String) {
    AURORA("Аврора"),
    OBSIDIAN("Обсидиан"),
    PRISM("Призма"),
    SYSTEM_WALLPAPER("Глубокий градиент"),
    CUSTOM_URI("Своё фото")
}

enum class LockClockStyle(val displayName: String) {
    GLASS_OUTLINE("Стеклянный"),
    POSTER_BOLD("Крупный One UI"),
    CLASSIC("Классика"),
    MINIMAL("Минимал")
}

data class MonetPalette(
    val primary: Color = Color(0xFF56E2FF),
    val secondary: Color = Color(0xFFB39DFF),
    val container: Color = Color(0xFF1B3354),
    val onContainer: Color = Color(0xFFD6F3FF)
)

data class AppEntry(
    val packageName: String,
    val activityName: String,
    val label: String,
    val iconBitmap: ImageBitmap?,
    val dominantColor: Color,
    val isSystemApp: Boolean = false
) {
    val id: String get() = "$packageName/$activityName"
}

data class IconOverride(
    val customLabel: String? = null,
    val customTintArgb: Long? = null,
    val customShape: IconShapeType? = null,
    val customGlyphKey: String? = null,
    val iconZoomOverride: Float? = null
)

sealed interface HomeGridItem {
    val id: String

    data class AppShortcut(
        override val id: String,
        val packageName: String,
        val activityName: String
    ) : HomeGridItem

    data class FolderItem(
        override val id: String,
        val title: String,
        val appIds: List<String>,
        val tintArgb: Long? = null
    ) : HomeGridItem
}

data class LauncherConfig(
    // Material You
    val materialYouEnabled: Boolean = true,
    val materialYouWallpaperSync: Boolean = true,

    // Icon appearance
    val iconShape: IconShapeType = IconShapeType.SQUIRCLE,
    val iconFinish: IconFinishStyle = IconFinishStyle.LIQUID_GLASS,
    val iconCornerRadiusDp: Float = 20f,
    val iconSizeDp: Float = 60f,
    val iconInnerZoom: Float = 0.88f,
    val iconTintArgb: Long = 0xFF56E2FF,
    val iconGlassOpacity: Float = 0.26f,
    val iconBorderWidthDp: Float = 1.2f,
    val iconGlowEnabled: Boolean = true,
    val showLabels: Boolean = true,
    val labelSizeSp: Float = 11.5f,
    val labelTwoLines: Boolean = false,
    val showNotificationDots: Boolean = true,

    // Liquid glass surface tuning
    val glassBlurDp: Float = 18f,
    val glassOpacity: Float = 0.24f,
    val glassSpecularIntensity: Float = 0.75f,
    val glassTintPreset: GlassTintPreset = GlassTintPreset.MATERIAL_YOU,

    // One UI 9 animation engine
    val animationFeel: AnimationFeel = AnimationFeel.ONE_UI_SPRING,
    val animationSpeedMultiplier: Float = 1.0f,
    val launchDepthBlurEnabled: Boolean = true,
    val jellyPressEnabled: Boolean = true,

    // Lock Screen
    val lockScreenEnabled: Boolean = true,
    val lockScreenOnWake: Boolean = false,
    val doubleTapToLock: Boolean = true,
    val lockClockStyle: LockClockStyle = LockClockStyle.GLASS_OUTLINE,
    val lockShowWidgets: Boolean = true,
    val lockPinCode: String? = null,

    // Layout & Dock
    val gridColumns: Int = 4,
    val gridRows: Int = 5,
    val dockVisible: Boolean = true,
    val showClockWidget: Boolean = true,
    val showSearchPill: Boolean = true,
    val showQuickTogglesWidget: Boolean = true,

    // Wallpaper
    val wallpaperSource: WallpaperSource = WallpaperSource.AURORA,
    val customWallpaperUri: String? = null,
    val wallpaperDimming: Float = 0.12f,

    // Per-app & layout state
    val dockAppIds: List<String> = emptyList(),
    val homePages: List<List<HomeGridItem>> = emptyList(),
    val hiddenAppIds: Set<String> = emptySet(),
    val favoriteAppIds: Set<String> = emptySet(),
    val recentAppIds: List<String> = emptyList(),
    val iconOverrides: Map<String, IconOverride> = emptyMap(),
    val layoutInitialized: Boolean = false
)
