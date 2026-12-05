package com.example.ui

import android.app.Activity
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AppEntry
import com.example.model.HomeGridItem
import com.example.model.LauncherConfig
import com.example.model.WallpaperSource
import com.example.ui.components.AppContextMenuDialog
import com.example.ui.components.AppDrawerSheet
import com.example.ui.components.CustomizationStudioSheet
import com.example.ui.components.FolderExpandedModal
import com.example.ui.components.HomeFolderIconTile
import com.example.ui.components.LauncherAppIcon
import com.example.ui.components.LiquidClockHeroWidget
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.LiquidQuickTogglesRow
import com.example.ui.components.LiquidSearchPill
import com.example.ui.components.LockScreenOverlay
import com.example.ui.components.OneUi9LaunchOverlay
import com.example.ui.components.PerAppIconEditorDialog
import com.example.ui.components.StudioTab
import com.example.ui.theme.CyanRefraction
import com.example.ui.theme.LiquidOneTheme
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.rememberResolvedMonetPalette
import com.example.viewmodel.LauncherUiState
import com.example.viewmodel.LauncherViewModel
import kotlinx.coroutines.launch

@Composable
fun LauncherScreen(
    viewModel: LauncherViewModel
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val activeLaunch by viewModel.activeLaunch.collectAsStateWithLifecycle()
    val homeReturnTrigger by viewModel.homeReturnTrigger.collectAsStateWithLifecycle()
    val isLockScreenVisible by viewModel.isLockScreenVisible.collectAsStateWithLifecycle()
    val isLockPreview by viewModel.isLockPreview.collectAsStateWithLifecycle()

    val monetPalette = rememberResolvedMonetPalette(state.config)

    LiquidOneTheme(
        monetPalette = monetPalette,
        dynamicColor = state.config.materialYouEnabled
    ) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var studioOpen by remember { mutableStateOf(false) }
    var studioTab by remember { mutableStateOf(StudioTab.ICONS) }
    var contextMenuApp by remember { mutableStateOf<AppEntry?>(null) }
    var editingApp by remember { mutableStateOf<AppEntry?>(null) }
    var openedFolderId by remember { mutableStateOf<String?>(null) }
    val isLaunching = activeLaunch != null

    val roleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshDefaultHomeStatus()
    }

    val requestDefaultHome: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val rm = context.getSystemService(RoleManager::class.java)
            if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_HOME) && !rm.isRoleHeld(RoleManager.ROLE_HOME)) {
                roleLauncher.launch(rm.createRequestRoleIntent(RoleManager.ROLE_HOME))
            } else {
                openHomeSettings(context)
            }
        } else {
            openHomeSettings(context)
        }
    }

    // One UI 9 home-return elastic settle
    val returnBounceScale = remember { Animatable(1f) }
    LaunchedEffect(homeReturnTrigger) {
        if (homeReturnTrigger > 0) {
            returnBounceScale.snapTo(0.93f)
            returnBounceScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.72f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    BackHandler(enabled = state.isEditMode || studioOpen || state.isDrawerOpen || openedFolderId != null) {
        when {
            openedFolderId != null -> openedFolderId = null
            studioOpen -> studioOpen = false
            state.isDrawerOpen -> viewModel.setDrawerOpen(false)
            state.isEditMode -> viewModel.setEditMode(false)
        }
    }

    val config = state.config
    val isOverlayOpen = state.isDrawerOpen || studioOpen || openedFolderId != null ||
        contextMenuApp != null || editingApp != null || isLockScreenVisible
    val shouldBlurWallpaper = isOverlayOpen || state.isEditMode ||
        (isLaunching && config.launchDepthBlurEnabled)

    val blurOverlayAlpha by animateFloatAsState(
        targetValue = if (shouldBlurWallpaper) 1f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "wallpaper_blur_alpha"
    )

    val workspaceScale by animateFloatAsState(
        targetValue = when {
            isLaunching -> 0.90f
            state.isEditMode -> 0.88f
            isOverlayOpen -> 0.94f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = config.animationFeel.dampingRatio,
            stiffness = config.animationFeel.stiffness
        ),
        label = "workspace_scale"
    )

    val workspaceAlpha by animateFloatAsState(
        targetValue = when {
            isLaunching -> 0.50f
            state.isDrawerOpen || studioOpen -> 0.15f
            else -> 1f
        },
        label = "workspace_alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("launcher_root")
    ) {
        // 1. Wallpaper Layer (base sharp + static blurred layer faded via GPU alpha)
        WallpaperLayer(
            config = config,
            blurOverlayAlphaProvider = { blurOverlayAlpha },
            modifier = Modifier.fillMaxSize()
        )

        // 2. Home Desktop Workspace
        val pages = remember(config.homePages) {
            if (config.homePages.isEmpty()) listOf(emptyList()) else config.homePages
        }
        val pagerState = rememberPagerState(pageCount = { pages.size })
        val currentPageIndex = pagerState.currentPage

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val combinedScale = workspaceScale * returnBounceScale.value
                    scaleX = combinedScale
                    scaleY = combinedScale
                    alpha = workspaceAlpha
                }
                .pointerInput(state.isEditMode, studioOpen, state.isDrawerOpen) {
                    var dragSum = 0f
                    detectVerticalDragGestures(
                        onDragStart = { dragSum = 0f },
                        onVerticalDrag = { _, dragAmount ->
                            dragSum += dragAmount
                            if (dragSum < -95f && !state.isEditMode && !studioOpen && !state.isDrawerOpen) {
                                viewModel.setDrawerOpen(true)
                                dragSum = 0f
                            }
                        }
                    )
                }
        ) {
            if (state.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = CyanRefraction)
                }
            } else {
                HomeWorkspaceContent(
                    state = state,
                    pages = pages,
                    pagerState = pagerState,
                    onRequestDefaultHome = requestDefaultHome,
                    onOpenStudio = { tab ->
                        studioTab = tab
                        studioOpen = true
                    },
                    onOpenDrawer = { viewModel.setDrawerOpen(true) },
                    onToggleEditMode = { viewModel.setEditMode(!state.isEditMode) },
                    onLockScreen = {
                        if (config.lockScreenEnabled) viewModel.lockScreen(preview = false)
                    },
                    onAppClick = { app, bounds ->
                        viewModel.startAppLaunchAnimation(app, bounds, previewOnly = false)
                    },
                    onAppLongClick = { app -> contextMenuApp = app },
                    onFolderClick = { folder -> openedFolderId = folder.id },
                    onRemoveItem = { itemId, pageIdx -> viewModel.removeHomeItem(itemId, pageIdx) },
                    onAddPage = {
                        viewModel.addNewHomePage()
                        scope.launch {
                            pagerState.animateScrollToPage(pages.size)
                        }
                    },
                    onOpenSystemSettings = { action -> viewModel.openSystemSettings(action) }
                )
            }

            // Edit Mode Floating Bottom Toolbar
            AnimatedVisibility(
                visible = state.isEditMode,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                EditModeToolbar(
                    config = config,
                    onOpenWallpapers = {
                        studioTab = StudioTab.WALLPAPER
                        studioOpen = true
                    },
                    onOpenIcons = {
                        studioTab = StudioTab.ICONS
                        studioOpen = true
                    },
                    onOpenGlass = {
                        studioTab = StudioTab.GLASS
                        studioOpen = true
                    },
                    onAddPage = {
                        viewModel.addNewHomePage()
                        scope.launch { pagerState.animateScrollToPage(pages.size) }
                    },
                    onDone = { viewModel.setEditMode(false) }
                )
            }
        }

        // 3. App Drawer Overlay
        AnimatedVisibility(
            visible = state.isDrawerOpen,
            enter = slideInVertically(
                initialOffsetY = { (it * 0.35f).toInt() },
                animationSpec = spring(
                    dampingRatio = config.animationFeel.dampingRatio,
                    stiffness = config.animationFeel.stiffness
                )
            ) + fadeIn(),
            exit = slideOutVertically(
                targetOffsetY = { (it * 0.35f).toInt() },
                animationSpec = spring(stiffness = Spring.StiffnessMedium)
            ) + fadeOut()
        ) {
            AppDrawerSheet(
                apps = state.apps,
                config = config,
                searchQuery = state.searchQuery,
                activeFilter = state.drawerFilter,
                onSearchQueryChange = viewModel::updateSearchQuery,
                onFilterChange = viewModel::setDrawerFilter,
                onAppClick = { app, bounds ->
                    viewModel.startAppLaunchAnimation(app, bounds, previewOnly = false)
                },
                onAppLongClick = { app -> contextMenuApp = app },
                onOpenStudio = {
                    studioTab = StudioTab.ICONS
                    studioOpen = true
                },
                onClose = { viewModel.setDrawerOpen(false) }
            )
        }

        // 4. Customization Studio Overlay
        AnimatedVisibility(
            visible = studioOpen,
            enter = scaleIn(
                initialScale = 0.92f,
                animationSpec = spring(
                    dampingRatio = config.animationFeel.dampingRatio,
                    stiffness = config.animationFeel.stiffness
                )
            ) + fadeIn(),
            exit = scaleOut(targetScale = 0.94f) + fadeOut()
        ) {
            CustomizationStudioSheet(
                apps = state.apps,
                config = config,
                isDefaultHome = state.isDefaultHome,
                initialTab = studioTab,
                onUpdateConfig = viewModel::updateConfig,
                onRequestDefaultHome = requestDefaultHome,
                onPreviewLaunchAnimation = { app, bounds ->
                    viewModel.startAppLaunchAnimation(app, bounds, previewOnly = true)
                },
                onPreviewLockScreen = {
                    viewModel.lockScreen(preview = true)
                },
                onResetVisuals = viewModel::resetVisualDefaults,
                onClose = { studioOpen = false }
            )
        }

        // 5. Folder Modal
        val activeFolder = remember(openedFolderId, config.homePages) {
            openedFolderId?.let { fid ->
                config.homePages.flatten().filterIsInstance<HomeGridItem.FolderItem>().firstOrNull { it.id == fid }
            }
        }
        if (activeFolder != null) {
            FolderExpandedModal(
                folder = activeFolder,
                appsById = state.appsById,
                config = config,
                onDismiss = { openedFolderId = null },
                onLaunchApp = { app, bounds ->
                    viewModel.startAppLaunchAnimation(app, bounds, previewOnly = false)
                },
                onRename = { newTitle -> viewModel.renameFolder(activeFolder.id, newTitle) },
                onRemoveApp = { appId -> viewModel.removeAppFromFolder(activeFolder.id, appId) }
            )
        }

        // 6. Long-Press App Context Menu
        contextMenuApp?.let { app ->
            val onCurrentPage = pages.getOrNull(currentPageIndex)?.any {
                it is HomeGridItem.AppShortcut && it.packageName == app.packageName && it.activityName == app.activityName
            } == true
            AppContextMenuDialog(
                app = app,
                config = config,
                isPinnedToDock = app.id in config.dockAppIds,
                isOnCurrentHomePage = onCurrentPage,
                onDismiss = { contextMenuApp = null },
                onCustomizeIcon = { editingApp = app },
                onToggleDock = { viewModel.toggleDockPin(app.id) },
                onToggleHome = {
                    if (onCurrentPage) {
                        val match = pages.getOrNull(currentPageIndex)?.firstOrNull {
                            it is HomeGridItem.AppShortcut && it.packageName == app.packageName && it.activityName == app.activityName
                        }
                        if (match != null) viewModel.removeHomeItem(match.id, currentPageIndex)
                    } else {
                        viewModel.addAppToHome(app, currentPageIndex)
                    }
                },
                onToggleFavorite = { viewModel.toggleFavorite(app.id) },
                onToggleHidden = { viewModel.toggleHidden(app.id) },
                onCreateFolder = {
                    val partner = state.apps.firstOrNull { it.id != app.id }
                    val ids = listOfNotNull(app.id, partner?.id)
                    viewModel.createFolder(app.label, ids, currentPageIndex)
                },
                onOpenAppInfo = { viewModel.openAppInfo(app) },
                onUninstall = { viewModel.uninstallApp(app) }
            )
        }

        // 7. Per-App Icon Editor
        editingApp?.let { app ->
            PerAppIconEditorDialog(
                app = app,
                config = config,
                onDismiss = { editingApp = null },
                onSave = { ov -> viewModel.saveIconOverride(app.id, ov) }
            )
        }

        // 8. Lock Screen Overlay
        AnimatedVisibility(
            visible = isLockScreenVisible,
            enter = fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
            exit = fadeOut(animationSpec = spring(stiffness = Spring.StiffnessMedium))
        ) {
            LockScreenOverlay(
                config = config,
                isPreviewMode = isLockPreview,
                onUnlock = { viewModel.unlockScreen() }
            )
        }

        // 9. One UI 9 App Opening Morph Overlay (Topmost Z-order)
        OneUi9LaunchOverlay(
            launchState = activeLaunch,
            config = config,
            onFireSystemLaunch = { app ->
                viewModel.launchSystemActivityForApp(app)
            },
            onPreviewFinished = {
                viewModel.finishPreviewLaunch()
            }
        )
    }
    }
}

@Composable
private fun WallpaperLayer(
    config: LauncherConfig,
    blurOverlayAlphaProvider: () -> Float,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        WallpaperContent(config = config, modifier = Modifier.fillMaxSize())

        // Static-radius blurred overlay faded via GPU alpha (zero RenderEffect thrashing)
        if (config.glassBlurDp > 1f && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            WallpaperContent(
                config = config,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = blurOverlayAlphaProvider()
                    }
                    .blur(config.glassBlurDp.coerceIn(2f, 28f).dp)
            )
        }

        if (config.wallpaperDimming > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = config.wallpaperDimming.coerceIn(0f, 0.7f)))
            )
        }
    }
}

@Composable
private fun WallpaperContent(
    config: LauncherConfig,
    modifier: Modifier = Modifier
) {
    when (config.wallpaperSource) {
        WallpaperSource.AURORA -> Image(
            painter = painterResource(id = R.drawable.img_wall_aurora_1796496474171),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
        WallpaperSource.OBSIDIAN -> Image(
            painter = painterResource(id = R.drawable.img_wall_obsidian_1796496474979),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
        WallpaperSource.PRISM -> Image(
            painter = painterResource(id = R.drawable.img_wall_prism_1796496476170),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
        WallpaperSource.CUSTOM_URI -> {
            if (config.customWallpaperUri != null) {
                AsyncImage(
                    model = config.customWallpaperUri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = modifier
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.img_wall_aurora_1796496474171),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = modifier
                )
            }
        }
        WallpaperSource.SYSTEM_WALLPAPER -> {
            Box(
                modifier = modifier.background(
                    androidx.compose.ui.graphics.Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF16325C),
                            Color(0xFF0A1428),
                            Color(0xFF050811)
                        )
                    )
                )
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeWorkspaceContent(
    state: LauncherUiState,
    pages: List<List<HomeGridItem>>,
    pagerState: androidx.compose.foundation.pager.PagerState,
    onRequestDefaultHome: () -> Unit,
    onOpenStudio: (StudioTab) -> Unit,
    onOpenDrawer: () -> Unit,
    onToggleEditMode: () -> Unit,
    onLockScreen: () -> Unit,
    onAppClick: (AppEntry, Rect) -> Unit,
    onAppLongClick: (AppEntry) -> Unit,
    onFolderClick: (HomeGridItem.FolderItem) -> Unit,
    onRemoveItem: (String, Int) -> Unit,
    onAddPage: () -> Unit,
    onOpenSystemSettings: (String) -> Unit
) {
    val config = state.config
    val boundsMap = remember { mutableStateMapOf<String, Rect>() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
                onDoubleClick = {
                    if (config.lockScreenEnabled && config.doubleTapToLock && !state.isEditMode) {
                        onLockScreen()
                    }
                },
                onLongClick = onToggleEditMode
            )
    ) {
        // Edit mode top header
        AnimatedVisibility(visible = state.isEditMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Редактирование рабочего стола",
                    color = Color.White,
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
                LiquidGlassSurface(
                    config = config,
                    shape = CircleShape,
                    tintOverride = CyanRefraction,
                    onClick = onToggleEditMode,
                    modifier = Modifier.height(34.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = "Готово", tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Готово", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { pageIndex ->
            val itemsOnPage = pages[pageIndex]
            val columns = config.gridColumns.coerceIn(4, 6)

            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (pageIndex == 0) {
                    if (config.showClockWidget) {
                        item(span = { GridItemSpan(columns) }, key = "widget_clock") {
                            LiquidClockHeroWidget(
                                config = config,
                                isDefaultHome = state.isDefaultHome,
                                onRequestDefaultHome = onRequestDefaultHome,
                                onOpenStudio = { onOpenStudio(StudioTab.ICONS) }
                            )
                        }
                    }

                    if (config.showQuickTogglesWidget) {
                        item(span = { GridItemSpan(columns) }, key = "widget_toggles") {
                            LiquidQuickTogglesRow(
                                config = config,
                                onOpenStudio = { onOpenStudio(StudioTab.ICONS) },
                                onLockScreen = onLockScreen,
                                onOpenSystemSettings = onOpenSystemSettings
                            )
                        }
                    }

                    if (config.showSearchPill) {
                        item(span = { GridItemSpan(columns) }, key = "widget_search") {
                            LiquidSearchPill(
                                config = config,
                                onClick = onOpenDrawer
                            )
                        }
                    }
                }

                if (itemsOnPage.isEmpty() && pageIndex > 0) {
                    item(span = { GridItemSpan(columns) }, key = "empty_page_$pageIndex") {
                        LiquidGlassSurface(
                            config = config,
                            shape = RoundedCornerShape(26.dp),
                            onClick = onOpenDrawer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 40.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = CyanRefraction, modifier = Modifier.size(34.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Пустая страница",
                                    color = Color.White,
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 17.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Откройте меню приложений и удерживайте любую иконку, чтобы добавить её сюда",
                                    color = Color.White.copy(alpha = 0.72f),
                                    fontFamily = PlusJakartaFontFamily,
                                    fontSize = 12.5.sp
                                )
                            }
                        }
                    }
                } else {
                    items(itemsOnPage, key = { it.id }) { gridItem ->
                        when (gridItem) {
                            is HomeGridItem.AppShortcut -> {
                                val appId = "${gridItem.packageName}/${gridItem.activityName}"
                                val app = state.appsById[appId]
                                if (app != null && app.id !in config.hiddenAppIds) {
                                    Box {
                                        LauncherAppIcon(
                                            app = app,
                                            config = config,
                                            onBoundsChanged = { rect -> boundsMap["home_${gridItem.id}"] = rect },
                                            onClick = {
                                                if (state.isEditMode) {
                                                    onAppLongClick(app)
                                                } else {
                                                    val bounds = boundsMap["home_${gridItem.id}"] ?: Rect(350f, 800f, 520f, 970f)
                                                    onAppClick(app, bounds)
                                                }
                                            },
                                            onLongClick = { onAppLongClick(app) }
                                        )
                                        if (state.isEditMode) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .size(22.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFFE53935))
                                                    .clickable { onRemoveItem(gridItem.id, pageIndex) },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Rounded.Close, contentDescription = "Убрать", tint = Color.White, modifier = Modifier.size(14.dp))
                                            }
                                        }
                                    }
                                }
                            }
                            is HomeGridItem.FolderItem -> {
                                Box {
                                    HomeFolderIconTile(
                                        folder = gridItem,
                                        appsById = state.appsById,
                                        config = config,
                                        onClick = { onFolderClick(gridItem) },
                                        onLongClick = onToggleEditMode
                                    )
                                    if (state.isEditMode) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFFE53935))
                                                .clickable { onRemoveItem(gridItem.id, pageIndex) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Rounded.Close, contentDescription = "Удалить папку", tint = Color.White, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Page Indicators + Quick Action Dots
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(pages.size) { index ->
                val isSelected = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .height(7.dp)
                        .width(if (isSelected) 22.dp else 7.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) CyanRefraction else Color.White.copy(alpha = 0.36f)
                        )
                )
            }
            if (state.isEditMode) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.22f))
                        .clickable(onClick = onAddPage),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Добавить экран", tint = Color.White, modifier = Modifier.size(14.dp))
                }
            }
        }

        // Floating Liquid Glass Dock
        if (config.dockVisible && !state.isEditMode) {
            val dockApps = config.dockAppIds.mapNotNull { state.appsById[it] }
                .filterNot { it.id in config.hiddenAppIds }
            LiquidGlassDock(
                dockApps = dockApps,
                config = config,
                onBoundsUpdated = { id, rect -> boundsMap["dock_$id"] = rect },
                onAppClick = { app ->
                    val rect = boundsMap["dock_${app.id}"] ?: Rect(350f, 1750f, 520f, 1920f)
                    onAppClick(app, rect)
                },
                onAppLongClick = onAppLongClick,
                onOpenDrawer = onOpenDrawer,
                onOpenStudio = { onOpenStudio(StudioTab.ICONS) }
            )
        }
    }
}

@Composable
private fun LiquidGlassDock(
    dockApps: List<AppEntry>,
    config: LauncherConfig,
    onBoundsUpdated: (String, Rect) -> Unit,
    onAppClick: (AppEntry) -> Unit,
    onAppLongClick: (AppEntry) -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenStudio: () -> Unit
) {
    LiquidGlassSurface(
        config = config,
        shape = RoundedCornerShape(32.dp),
        opacityMultiplier = 1.15f,
        elevation = 14.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .testTag("liquid_glass_dock")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            dockApps.take(4).forEach { app ->
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    LauncherAppIcon(
                        app = app,
                        config = config,
                        showLabel = false,
                        iconSizeOverrideDp = (config.iconSizeDp * 0.94f).coerceIn(44f, 64f).dp,
                        onBoundsChanged = { rect -> onBoundsUpdated(app.id, rect) },
                        onClick = { onAppClick(app) },
                        onLongClick = { onAppLongClick(app) }
                    )
                }
            }

            // Dedicated Apps Drawer Glass Button
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                LiquidGlassSurface(
                    config = config,
                    shape = CircleShape,
                    tintOverride = config.glassTintPreset.accentColor,
                    opacityMultiplier = 1.25f,
                    elevation = 4.dp,
                    onClick = onOpenDrawer,
                    modifier = Modifier
                        .size((config.iconSizeDp * 0.92f).coerceIn(44f, 62f).dp)
                        .testTag("dock_apps_drawer_btn")
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Apps,
                            contentDescription = "Все приложения",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EditModeToolbar(
    config: LauncherConfig,
    onOpenWallpapers: () -> Unit,
    onOpenIcons: () -> Unit,
    onOpenGlass: () -> Unit,
    onAddPage: () -> Unit,
    onDone: () -> Unit
) {
    LiquidGlassSurface(
        config = config,
        shape = RoundedCornerShape(28.dp),
        opacityMultiplier = 1.35f,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_edit_toolbar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            EditToolbarItem(Icons.Rounded.Wallpaper, "Обои", onOpenWallpapers)
            EditToolbarItem(Icons.Rounded.Palette, "Иконки", onOpenIcons)
            EditToolbarItem(Icons.Rounded.AutoAwesome, "Стекло", onOpenGlass)
            EditToolbarItem(Icons.Rounded.GridView, "+ Экран", onAddPage)
            EditToolbarItem(Icons.Rounded.Check, "Готово", onDone, highlight = true)
        }
    }
}

@Composable
private fun EditToolbarItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    highlight: Boolean = false
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (highlight) CyanRefraction else Color.White,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            color = if (highlight) CyanRefraction else Color.White.copy(alpha = 0.9f),
            fontFamily = PlusJakartaFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

private fun openHomeSettings(context: Context) {
    val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
        if (context !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
}
