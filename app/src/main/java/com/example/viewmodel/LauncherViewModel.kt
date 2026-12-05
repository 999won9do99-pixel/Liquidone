package com.example.viewmodel

import android.app.Application
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.ui.geometry.Rect
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.InstalledAppsRepository
import com.example.data.LauncherPreferencesRepository
import com.example.model.AppEntry
import com.example.model.HomeGridItem
import com.example.model.IconOverride
import com.example.model.LauncherConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

data class LaunchAnimationState(
    val app: AppEntry,
    val sourceBounds: Rect,
    val isPreviewOnly: Boolean = false
)

enum class DrawerFilter(val label: String) {
    ALL("Все"),
    FAVORITES("Избранные"),
    RECENT("Недавние"),
    HIDDEN("Скрытые")
}

data class LauncherUiState(
    val apps: List<AppEntry> = emptyList(),
    val appsById: Map<String, AppEntry> = emptyMap(),
    val config: LauncherConfig = LauncherConfig(),
    val isLoading: Boolean = true,
    val isDefaultHome: Boolean = false,
    val searchQuery: String = "",
    val drawerFilter: DrawerFilter = DrawerFilter.ALL,
    val isDrawerOpen: Boolean = false,
    val isEditMode: Boolean = false
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val appsRepo = InstalledAppsRepository(application)
    private val prefsRepo = LauncherPreferencesRepository(application)

    private val _apps = MutableStateFlow<List<AppEntry>>(emptyList())
    private val _isLoading = MutableStateFlow(true)
    private val _isDefaultHome = MutableStateFlow(false)
    private val _searchQuery = MutableStateFlow("")
    private val _drawerFilter = MutableStateFlow(DrawerFilter.ALL)
    private val _isDrawerOpen = MutableStateFlow(false)
    private val _isEditMode = MutableStateFlow(false)
    private val _isLockScreenVisible = MutableStateFlow(false)
    private val _isLockPreview = MutableStateFlow(false)

    val isLockScreenVisible: StateFlow<Boolean> = _isLockScreenVisible.asStateFlow()
    val isLockPreview: StateFlow<Boolean> = _isLockPreview.asStateFlow()

    private val _activeLaunch = MutableStateFlow<LaunchAnimationState?>(null)
    val activeLaunch: StateFlow<LaunchAnimationState?> = _activeLaunch.asStateFlow()

    private val _homeReturnTrigger = MutableStateFlow(0)
    val homeReturnTrigger: StateFlow<Int> = _homeReturnTrigger.asStateFlow()

    val uiState: StateFlow<LauncherUiState> = combine(
        _apps,
        prefsRepo.configFlow,
        _isLoading,
        _isDefaultHome,
        combine(_searchQuery, _drawerFilter, _isDrawerOpen, _isEditMode) { q, f, d, e ->
            Quad(q, f, d, e)
        }
    ) { apps, config, loading, defaultHome, uiFlags ->
        LauncherUiState(
            apps = apps,
            appsById = apps.associateBy { it.id },
            config = config,
            isLoading = loading,
            isDefaultHome = defaultHome,
            searchQuery = uiFlags.first,
            drawerFilter = uiFlags.second,
            isDrawerOpen = uiFlags.third,
            isEditMode = uiFlags.fourth
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LauncherUiState()
    )

    init {
        refreshInstalledApps()
        refreshDefaultHomeStatus()
        viewModelScope.launch {
            appsRepo.observePackageChanges().collect {
                refreshInstalledApps()
            }
        }
    }

    fun refreshDefaultHomeStatus() {
        _isDefaultHome.value = appsRepo.isDefaultHomeLauncher()
    }

    fun onHomeResumed() {
        refreshDefaultHomeStatus()
        if (_activeLaunch.value != null) {
            _activeLaunch.value = null
            _homeReturnTrigger.value += 1
        }
    }

    fun lockScreen(preview: Boolean = false) {
        _isDrawerOpen.value = false
        _isEditMode.value = false
        _isLockPreview.value = preview
        _isLockScreenVisible.value = true
    }

    fun unlockScreen() {
        _isLockScreenVisible.value = false
        _isLockPreview.value = false
    }

    fun onDeviceScreenOff() {
        viewModelScope.launch {
            val cfg = prefsRepo.configFlow.first()
            if (cfg.lockScreenEnabled && cfg.lockScreenOnWake) {
                _isLockPreview.value = false
                _isLockScreenVisible.value = true
            }
        }
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            val loaded = appsRepo.loadInstalledApps()
            _apps.value = loaded
            val currentConfig = prefsRepo.configFlow.first()
            if (!currentConfig.layoutInitialized && loaded.isNotEmpty()) {
                initializeDefaultLayout(loaded, currentConfig)
            }
            _isLoading.value = false
        }
    }

    private suspend fun initializeDefaultLayout(apps: List<AppEntry>, baseConfig: LauncherConfig) {
        val dockApps = pickInitialDockApps(apps)
        val dockSet = dockApps.map { it.id }.toSet()
        val remaining = apps.filterNot { it.id in dockSet }

        val page1Shortcuts = remaining.take(8).map {
            HomeGridItem.AppShortcut(
                id = "sc_${it.id}",
                packageName = it.packageName,
                activityName = it.activityName
            )
        }

        val folderApps = remaining.drop(8).take(4).map { it.id }
        val page1 = if (folderApps.size >= 2) {
            page1Shortcuts + HomeGridItem.FolderItem(
                id = "folder_tools",
                title = "Система",
                appIds = folderApps
            )
        } else {
            page1Shortcuts
        }

        val page2Shortcuts = remaining.drop(12).take(16).map {
            HomeGridItem.AppShortcut(
                id = "sc_${it.id}",
                packageName = it.packageName,
                activityName = it.activityName
            )
        }

        val pages = buildList {
            add(page1)
            if (page2Shortcuts.isNotEmpty()) add(page2Shortcuts)
        }

        prefsRepo.saveConfig(
            baseConfig.copy(
                dockAppIds = dockApps.map { it.id },
                homePages = pages,
                layoutInitialized = true
            )
        )
    }

    private fun pickInitialDockApps(apps: List<AppEntry>): List<AppEntry> {
        val keywords = listOf(
            listOf("dialer", "phone", "telecom", "call"),
            listOf("messaging", "mms", "sms", "messages"),
            listOf("chrome", "browser", "webview", "firefox"),
            listOf("camera", "cam"),
            listOf("settings", "gallery", "photos")
        )
        val picked = mutableListOf<AppEntry>()
        for (group in keywords) {
            val match = apps.firstOrNull { app ->
                app !in picked && group.any { kw ->
                    app.packageName.contains(kw, ignoreCase = true) ||
                        app.label.contains(kw, ignoreCase = true)
                }
            }
            if (match != null) picked.add(match)
        }
        for (app in apps) {
            if (picked.size >= 5) break
            if (app !in picked) picked.add(app)
        }
        return picked.take(5)
    }

    fun setDrawerOpen(open: Boolean) {
        _isDrawerOpen.value = open
        if (!open) _searchQuery.value = ""
    }

    fun setEditMode(edit: Boolean) {
        _isEditMode.value = edit
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setDrawerFilter(filter: DrawerFilter) {
        _drawerFilter.value = filter
    }

    fun updateConfig(transform: (LauncherConfig) -> LauncherConfig) {
        viewModelScope.launch {
            val current = prefsRepo.configFlow.first()
            prefsRepo.saveConfig(transform(current))
        }
    }

    fun startAppLaunchAnimation(app: AppEntry, sourceBounds: Rect, previewOnly: Boolean = false) {
        _activeLaunch.value = LaunchAnimationState(
            app = app,
            sourceBounds = sourceBounds,
            isPreviewOnly = previewOnly
        )
    }

    fun finishPreviewLaunch() {
        _activeLaunch.value = null
        _homeReturnTrigger.value += 1
    }

    fun clearLaunchAnimation() {
        _activeLaunch.value = null
    }

    fun launchSystemActivityForApp(app: AppEntry) {
        recordAppLaunch(app.id)
        val ctx = getApplication<Application>()
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            component = ComponentName(app.packageName, app.activityName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        }
        runCatching {
            ctx.startActivity(intent)
        }.onFailure {
            val fallback = ctx.packageManager.getLaunchIntentForPackage(app.packageName)
            if (fallback != null) {
                fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                runCatching { ctx.startActivity(fallback) }
            }
        }
    }

    fun openAppInfo(app: AppEntry) {
        val ctx = getApplication<Application>()
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", app.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { ctx.startActivity(intent) }
    }

    fun uninstallApp(app: AppEntry) {
        val ctx = getApplication<Application>()
        val intent = Intent(Intent.ACTION_DELETE).apply {
            data = Uri.fromParts("package", app.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { ctx.startActivity(intent) }
    }

    fun openSystemSettings(action: String) {
        val ctx = getApplication<Application>()
        val intent = Intent(action).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { ctx.startActivity(intent) }
    }

    private fun recordAppLaunch(appId: String) {
        updateConfig { cfg ->
            val updatedRecent = (listOf(appId) + cfg.recentAppIds.filterNot { it == appId }).take(16)
            cfg.copy(recentAppIds = updatedRecent)
        }
    }

    fun toggleDockPin(appId: String) {
        updateConfig { cfg ->
            val newDock = if (appId in cfg.dockAppIds) {
                cfg.dockAppIds - appId
            } else {
                (cfg.dockAppIds + appId).take(5)
            }
            cfg.copy(dockAppIds = newDock)
        }
    }

    fun addAppToHome(app: AppEntry, pageIndex: Int = 0) {
        updateConfig { cfg ->
            val pages = cfg.homePages.toMutableList()
            while (pages.size <= pageIndex) pages.add(emptyList())
            val targetPage = pages[pageIndex].toMutableList()
            val alreadyExists = targetPage.any {
                it is HomeGridItem.AppShortcut && it.packageName == app.packageName && it.activityName == app.activityName
            }
            if (!alreadyExists) {
                targetPage.add(
                    HomeGridItem.AppShortcut(
                        id = "sc_${app.id}_${UUID.randomUUID().toString().take(4)}",
                        packageName = app.packageName,
                        activityName = app.activityName
                    )
                )
                pages[pageIndex] = targetPage
            }
            cfg.copy(homePages = pages)
        }
    }

    fun removeHomeItem(itemId: String, pageIndex: Int) {
        updateConfig { cfg ->
            val pages = cfg.homePages.mapIndexed { idx, items ->
                if (idx == pageIndex) items.filterNot { it.id == itemId } else items
            }.filterIndexed { idx, items -> idx == 0 || items.isNotEmpty() }
            cfg.copy(homePages = pages)
        }
    }

    fun addNewHomePage() {
        updateConfig { cfg ->
            cfg.copy(homePages = cfg.homePages + listOf(emptyList()))
        }
    }

    fun createFolder(title: String, initialAppIds: List<String>, pageIndex: Int = 0) {
        updateConfig { cfg ->
            val pages = cfg.homePages.toMutableList()
            while (pages.size <= pageIndex) pages.add(emptyList())
            val folder = HomeGridItem.FolderItem(
                id = "folder_${UUID.randomUUID().toString().take(6)}",
                title = title.ifBlank { "Папка" },
                appIds = initialAppIds.distinct()
            )
            pages[pageIndex] = pages[pageIndex] + folder
            cfg.copy(homePages = pages)
        }
    }

    fun addAppToFolder(folderId: String, appId: String) {
        updateConfig { cfg ->
            val updatedPages = cfg.homePages.map { page ->
                page.map { item ->
                    if (item is HomeGridItem.FolderItem && item.id == folderId) {
                        item.copy(appIds = (item.appIds + appId).distinct())
                    } else {
                        item
                    }
                }
            }
            cfg.copy(homePages = updatedPages)
        }
    }

    fun removeAppFromFolder(folderId: String, appId: String) {
        updateConfig { cfg ->
            val updatedPages = cfg.homePages.map { page ->
                page.mapNotNull { item ->
                    if (item is HomeGridItem.FolderItem && item.id == folderId) {
                        val remaining = item.appIds - appId
                        if (remaining.isEmpty()) null else item.copy(appIds = remaining)
                    } else {
                        item
                    }
                }
            }
            cfg.copy(homePages = updatedPages)
        }
    }

    fun renameFolder(folderId: String, newTitle: String) {
        updateConfig { cfg ->
            val updatedPages = cfg.homePages.map { page ->
                page.map { item ->
                    if (item is HomeGridItem.FolderItem && item.id == folderId) {
                        item.copy(title = newTitle.ifBlank { "Папка" })
                    } else {
                        item
                    }
                }
            }
            cfg.copy(homePages = updatedPages)
        }
    }

    fun toggleHidden(appId: String) {
        updateConfig { cfg ->
            val next = if (appId in cfg.hiddenAppIds) cfg.hiddenAppIds - appId else cfg.hiddenAppIds + appId
            cfg.copy(hiddenAppIds = next)
        }
    }

    fun toggleFavorite(appId: String) {
        updateConfig { cfg ->
            val next = if (appId in cfg.favoriteAppIds) cfg.favoriteAppIds - appId else cfg.favoriteAppIds + appId
            cfg.copy(favoriteAppIds = next)
        }
    }

    fun saveIconOverride(appId: String, override: IconOverride?) {
        updateConfig { cfg ->
            val mutable = cfg.iconOverrides.toMutableMap()
            if (override == null || (
                    override.customLabel == null &&
                    override.customTintArgb == null &&
                    override.customShape == null &&
                    override.customGlyphKey == null &&
                    override.iconZoomOverride == null
                )
            ) {
                mutable.remove(appId)
            } else {
                mutable[appId] = override
            }
            cfg.copy(iconOverrides = mutable)
        }
    }

    fun resetVisualDefaults() {
        viewModelScope.launch {
            val current = prefsRepo.configFlow.first()
            prefsRepo.saveConfig(
                LauncherConfig(
                    dockAppIds = current.dockAppIds,
                    homePages = current.homePages,
                    layoutInitialized = current.layoutInitialized
                )
            )
        }
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
