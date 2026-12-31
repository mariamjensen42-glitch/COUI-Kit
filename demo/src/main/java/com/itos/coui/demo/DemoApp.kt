package com.itos.coui.demo

import com.itos.coui.icons.CouiIcons
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import com.itos.coui.scroll.couiVerticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.itos.coui.effect.CouiFloatingRenderer
import com.itos.coui.effect.LocalCouiContourGlowEnabled
import com.itos.coui.effect.couiNavigationFeedback
import com.itos.coui.floatingactionbutton.CouiFabColor
import com.itos.coui.floatingactionbutton.CouiFabDefaults
import com.itos.coui.icon.Icon
import com.itos.coui.navigation.NavigationBar
import com.itos.coui.navigation.CouiNavigationBarAction
import com.itos.coui.navigation.CouiNavigationBarDefaults
import com.itos.coui.navigation.CouiNavigationItem
import com.itos.coui.search.SearchBar
import com.itos.coui.search.rememberCouiSearchBarState
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.menu.CouiMenuItem
import com.itos.coui.layout.Group
import com.itos.coui.layout.Scaffold
import com.itos.coui.motion.couiScaleVisibility
import com.itos.coui.motion.rememberCouiScaleVisibility
import com.itos.coui.navigation3.CouiBackPreset
import com.itos.coui.navigation3.PredictiveBackNavDisplay
import com.itos.coui.topappbar.CollapsingTopAppBar
import com.itos.coui.topappbar.CouiTopAppBarDefaults
import com.itos.coui.topappbar.LargeTopAppBar
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private const val ComponentsPage = 0
private const val EffectsPage = 1
private const val IconsPage = 2
private const val SettingsPage = 3

@RequiresApi(34)
private class DemoRenderers {
    val bottom = CouiFloatingRenderer()
}

@Composable
internal fun DemoApp(dark: Boolean, preferences: DemoPreferences, onToggleTheme: () -> Unit, openPage: (String) -> Unit) {
    var effectPage by rememberSaveable { mutableStateOf<String?>(null) }
    val home by rememberUpdatedState<@Composable () -> Unit> {
        DemoHome(dark, preferences, onToggleTheme, openPage, atRoot = effectPage == null, openEffect = { effectPage = it })
    }
    val effectDetail by rememberUpdatedState<@Composable (String) -> Unit> { route ->
        DemoSecondaryPage(route, dark, preferences, back = { effectPage = null })
    }
    val entries = rememberDecoratedNavEntries(
        backStack = listOfNotNull("home", effectPage),
        entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator<String>()),
    ) { route ->
        NavEntry(route) { if (route == "home") home() else effectDetail(route) }
    }
    PredictiveBackNavDisplay(
        entries = entries,
        preset = preferences.backPreset,
        onBack = { effectPage = null },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DemoHome(dark: Boolean, preferences: DemoPreferences, onToggleTheme: () -> Unit,
    openPage: (String) -> Unit, atRoot: Boolean, openEffect: (String) -> Unit) {
    val contour = preferences.contour
    var leftAccessory by rememberSaveable { mutableStateOf(true) }
    var rightAccessory by rememberSaveable { mutableStateOf(true) }
    var query by rememberSaveable { mutableStateOf("") }
    var searching by rememberSaveable { mutableStateOf(false) }
    var searchPage by rememberSaveable { mutableIntStateOf(ComponentsPage) }
    val rendering = remember { if (Build.VERSION.SDK_INT >= 34) runCatching { DemoRenderers() } else null }
    val renderers = rendering?.getOrNull()
    val titles = listOf(stringResource(R.string.controls), stringResource(R.string.effects),
        stringResource(R.string.icon_gallery), stringResource(R.string.demo_settings))
    val navigation = listOf(CouiIcons.Filled.Grid, DemoIcons.Effects, CouiIcons.Outlined.Photo, DemoIcons.Settings)
    val selectedNavigation = listOf(CouiIcons.Filled.Grid, DemoIcons.EffectsSelected, CouiIcons.Filled.Photo,
        DemoIcons.SettingsSelected)
    val pager = rememberPagerState { titles.size }
    val scope = rememberCoroutineScope()
    var selectedPage by remember { mutableIntStateOf(pager.currentPage) }
    var pageAnimation by remember { mutableStateOf<Job?>(null) }
    var animationTarget by remember { mutableIntStateOf(pager.currentPage) }
    LaunchedEffect(pager) {
        snapshotFlow { pager.targetPage }.collect { selectedPage = it }
    }
    fun selectPage(target: Int) {
        if (pageAnimation?.isActive == true && animationTarget == target) return
        if (target == selectedPage && target == pager.currentPage && target == pager.targetPage) return
        selectedPage = target
        pageAnimation?.cancel()
        animationTarget = target
        pageAnimation = scope.launch { pager.animateScrollToPage(target) }
    }
    fun closeSearch() {
        searching = false
        query = ""
    }
    // 侧滑中途折返时保留查询和搜索结果的滚动位置。
    LaunchedEffect(pager.settledPage) {
        if (pager.settledPage != searchPage) closeSearch()
    }
    BackHandler(atRoot && (pager.currentPage != ComponentsPage || searching)) {
        if (searching && pager.currentPage == searchPage) closeSearch() else selectPage(ComponentsPage)
    }
    val componentSearchScroll = rememberScrollState()
    val iconGrid = rememberLazyGridState()
    val iconResults = rememberLazyGridState()
    LaunchedEffect(query, searchPage) {
        if (searchPage == IconsPage) {
            if (query.isNotBlank()) iconResults.scrollToItem(0)
        } else {
            componentSearchScroll.scrollTo(0)
        }
    }
    val colors = MaterialTheme.colorScheme
    val background = CouiPageDefaults.themeColors(dark).background
    CompositionLocalProvider(LocalCouiContourGlowEnabled provides contour) {
        val density = LocalDensity.current
        // 输入法以目标高度通知显隐，让底栏从键盘开始收起的那一帧就在原处回弹。
        val bottomBarVisible = !(pager.currentPage == searchPage && searching &&
            WindowInsets.imeAnimationTarget.getBottom(density) > 0)
        val imePadding = if (LocalWindowInfo.current.isWindowFocused) Modifier.imePadding() else Modifier
        Scaffold(modifier = Modifier.fillMaxSize(), containerColor = background,
            bottomBar = {
                if (Build.VERSION.SDK_INT >= 34 && renderers != null) {
                    Box(Modifier.fillMaxWidth()) {
                        NavigationBar(
                            modifier = Modifier.align(Alignment.BottomCenter),
                            renderer = renderers.bottom,
                            items = titles.mapIndexed { index, title ->
                                CouiNavigationItem(title = title, icon = navigation[index], selectedIcon = selectedNavigation[index])
                            },
                            selectedIndex = selectedPage,
                            visible = bottomBarVisible,
                            leftAction = CouiNavigationBarAction(
                                icon = CouiIcons.Filled.DarkLight,
                                contentDescription = stringResource(R.string.toggle_theme),
                                onClick = onToggleTheme,
                                visible = leftAccessory,
                            ),
                            rightAction = CouiNavigationBarAction(
                                icon = CouiIcons.Filled.Add,
                                contentDescription = stringResource(R.string.catalog_fab),
                                onClick = { openPage("fab") },
                                visible = rightAccessory,
                                style = CouiNavigationBarDefaults.coloredActionStyle(
                                    containerColor = if (preferences.materialTheme) Color.Unspecified
                                        else CouiFabDefaults.containerColor(CouiFabColor.Notes, dark),
                                    dark = dark,
                                ),
                            ),
                            dark = dark,
                            onSelection = ::selectPage,
                        )
                    }
                } else PlainDemoBottomBar(titles, navigation, selectedNavigation, selectedPage, ::selectPage, dark, bottomBarVisible)
            }) { innerPadding ->
            HorizontalPager(
                state = pager,
                modifier = Modifier.fillMaxSize(),
                beyondViewportPageCount = pager.pageCount - 1,
                userScrollEnabled = atRoot,
            ) { page ->
                val scroll = rememberScrollState()
                val showIcons = page == IconsPage
                val pageQuery = if (page == searchPage) query else ""
                val behavior = CouiTopAppBarDefaults.exitUntilCollapsedScrollBehavior(if (showIcons) iconGrid else scroll)
                val contentScroll = if (page == ComponentsPage && pageQuery.isNotBlank()) componentSearchScroll else scroll
                // 顶栏随本页移动，只采样本页正文。外层只负责常驻底栏。
                Scaffold(
                    modifier = Modifier.fillMaxSize().clipToBounds().nestedScroll(behavior.nestedScrollConnection),
                    containerColor = background,
                    topBar = {
                        if (page == ComponentsPage || showIcons) {
                            val search = rememberCouiSearchBarState(searching && page == searchPage)
                            CollapsingTopAppBar(state = behavior.state, searchState = search, title = titles[page],
                                color = colors.onSurface, dark = dark) {
                                SearchBar(state = search, query = pageQuery, onQueryChange = { query = it },
                                    onExpandedChange = { expanded ->
                                        if (expanded) {
                                            searchPage = page
                                            searching = true
                                        } else if (page == searchPage) closeSearch()
                                    },
                                    placeholder = stringResource(if (showIcons) R.string.icon_search_hint else R.string.catalog_search_hint),
                                    cancelText = stringResource(R.string.catalog_search_cancel),
                                    clearDescription = stringResource(R.string.catalog_search_clear),
                                    dark = dark, shadowProgress = behavior.state.collapsedFraction)
                            }
                        } else {
                            LargeTopAppBar(title = { Text(titles[page], maxLines = 1) },
                                scrollBehavior = behavior, dark = dark,
                                colors = CouiTopAppBarDefaults.colors(titleColor = colors.onSurface, dark = dark))
                        }
                    },
                ) { pagePadding ->
                    val padding = remember(innerPadding, pagePadding) {
                        object : PaddingValues by pagePadding {
                            override fun calculateBottomPadding() = innerPadding.calculateBottomPadding()
                        }
                    }
                    val contentPadding = remember(behavior, padding, density) { behavior.state.contentPadding(padding, density) }
                    val body = Modifier.fillMaxSize().consumeWindowInsets(padding).then(imePadding)
                    if (showIcons) {
                        val grid = if (pageQuery.isBlank()) iconGrid else iconResults
                        DemoIconGallery(pageQuery, grid, contentPadding, body, rendering?.exceptionOrNull())
                    } else Column(body.couiVerticalScroll(contentScroll).padding(contentPadding).padding(bottom = 16.dp)) {
                        rendering?.exceptionOrNull()?.let { failure ->
                            Text(stringResource(R.string.renderer_error, failure.message ?: failure.javaClass.simpleName),
                                Modifier.padding(32.dp), color = colors.error)
                        }
                        when (page) {
                            ComponentsPage -> DemoCatalog(DemoComponentGroups, openPage, query = pageQuery)
                            EffectsPage -> EffectsCatalog(dark, preferences, openEffect)
                            SettingsPage -> SettingsDemo(dark, preferences, leftAccessory, { leftAccessory = it },
                                rightAccessory, { rightAccessory = it }, onAbout = { openPage("about") },
                                onReset = { preferences.reset(); leftAccessory = true; rightAccessory = true })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EffectsCatalog(dark: Boolean, preferences: DemoPreferences, openEffect: (String) -> Unit) {
    var menuExpanded by remember { mutableStateOf(false) }
    val options = CouiBackPreset.entries.map { preset ->
        val label = when (preset) {
            CouiBackPreset.AOSP -> R.string.effect_transition_aosp
            CouiBackPreset.CHATGPT -> R.string.effect_transition_chatgpt
        }
        CouiMenuItem(preset, stringResource(label), selected = preset == preferences.backPreset)
    }
    Group {
        DemoPopupPreference(
            title = stringResource(R.string.effect_transition_style),
            value = options.first { it.selected }.text,
            expanded = menuExpanded,
            onExpandedChange = { menuExpanded = it },
            items = options,
            onItemClick = { preferences.setTransitionPreset(it.value) },
            menuStyle = demoMenuStyle(dark),
        )
    }
    DemoCatalog(DemoEffectGroups, openEffect)
}

@Composable
private fun PlainDemoBottomBar(titles: List<String>, icons: List<ImageVector>, selectedIcons: List<ImageVector>, page: Int,
    select: (Int) -> Unit, dark: Boolean, visible: Boolean) {
    val visibility = rememberCouiScaleVisibility(visible)
    Box(Modifier.fillMaxWidth().couiScaleVisibility(visibility).background(MaterialTheme.colorScheme.surface)
        .windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.displayCutout).only(WindowInsetsSides.Bottom))
        .height(64.dp)) {
        if (!visibility.isPresent) return@Box
        Row(Modifier.fillMaxSize().then(if (visible) Modifier.selectableGroup() else Modifier.clearAndSetSemantics {}),
            verticalAlignment = Alignment.CenterVertically) {
            titles.forEachIndexed { index, title ->
                val source = remember { MutableInteractionSource() }
                Column(Modifier.weight(1f).clip(DemoShapes.couiCapsule).couiNavigationFeedback(dark, source)
                    .selectable(index == page, source, null, visible, Role.Tab, onClick = { select(index) }).padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    val color = if (index == page) com.itos.coui.theme.CouiTheme.colorScheme.accent else MaterialTheme.colorScheme.onSurfaceVariant
                    Icon(modifier = Modifier.size(24.dp), imageVector = if (index == page) selectedIcons[index] else icons[index],
                        contentDescription = null, tint = color)
                    Text(title, style = MaterialTheme.typography.labelMedium, color = color)
                }
            }
        }
    }
}
