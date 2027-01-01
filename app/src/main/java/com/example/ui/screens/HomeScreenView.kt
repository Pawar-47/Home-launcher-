package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LauncherApp
import com.example.data.WidgetItem
import com.example.data.WidgetSize
import com.example.ui.LauncherUiState
import com.example.ui.components.FloatingFrostedDock
import com.example.ui.components.LauncherActionBar
import com.example.ui.components.LauncherWidgetCard
import com.example.ui.components.PageIndicatorDots
import com.example.ui.icons.PadAppIcon
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.SystemBlue
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreenView(
    state: LauncherUiState,
    onAppClick: (LauncherApp) -> Unit,
    onAppLongPress: (LauncherApp) -> Unit,
    onLinkAppClick: (LauncherApp) -> Unit,
    onRemoveAppFromHome: (LauncherApp) -> Unit,
    onWidgetClick: (WidgetItem) -> Unit,
    onWidgetLongPress: (WidgetItem) -> Unit,
    onResizeWidget: (WidgetItem, WidgetSize) -> Unit,
    onMoveWidget: (String, Int) -> Unit,
    onRemoveWidget: (String) -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenAppLibrary: () -> Unit,
    onOpenSwitcher: () -> Unit,
    onOpenLauncherSettings: () -> Unit,
    onAddWidget: () -> Unit,
    onToggleLargeIcons: () -> Unit,
    onDoneEdit: () -> Unit,
    onEmptySpaceLongPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pageCount = maxOf(2, (state.pageApps.keys.maxOrNull() ?: 0) + 1)
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { pageCount })
    val scope = rememberCoroutineScope()

    // Only run the infinite jiggle transition while actually in Edit Mode (0 CPU/GPU idle overhead!)
    val jiggleAngleState = if (state.isEditMode) {
        val jiggleTransition = rememberInfiniteTransition(label = "jiggle")
        jiggleTransition.animateFloat(
            initialValue = -1.2f,
            targetValue = 1.2f,
            animationSpec = infiniteRepeatable(
                animation = tween(145, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "jiggleAngle"
        )
    } else {
        null
    }
    val jiggleAngleProvider: () -> Float = { jiggleAngleState?.value ?: 0f }

    val sideCutoutInsets = WindowInsets.displayCutout
        .union(WindowInsets.navigationBars)
        .only(WindowInsetsSides.Horizontal)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                var totalDrag = 0f
                detectVerticalDragGestures(
                    onDragStart = { totalDrag = 0f },
                    onDragEnd = {
                        if (totalDrag > 120f) onOpenControlCenter()
                        else if (totalDrag < -120f) onOpenSwitcher()
                    },
                    onVerticalDrag = { _, dragAmount -> totalDrag += dragAmount }
                )
            }
    ) {
        val isLandscape = maxWidth > maxHeight
        val isCompactHeight = maxHeight < 520.dp
        val isTablet = minOf(maxWidth, maxHeight) >= 600.dp
        val isLargeTablet = isTablet && maxWidth >= 1200.dp

        val gridColumns = when {
            isLandscape && maxWidth >= 680.dp -> 6
            isTablet && maxWidth >= 720.dp -> 6
            isTablet -> 5
            isLandscape -> 6
            else -> 4
        }
        val widgetColumns = when {
            maxWidth >= 680.dp -> 4
            else -> 2
        }
        val maxContentWidth = when {
            isLargeTablet -> 1280.dp
            isTablet && isLandscape -> 1200.dp
            isTablet -> 960.dp
            isLandscape -> 860.dp
            else -> 560.dp
        }
        val horizontalPad = when {
            isCompactHeight -> 18.dp
            isLargeTablet -> 40.dp
            isTablet && isLandscape -> 32.dp
            isTablet -> 28.dp
            else -> 16.dp
        }
        val widgetGap = when {
            isCompactHeight -> 10.dp
            isLargeTablet -> 20.dp
            isTablet && isLandscape -> 18.dp
            isTablet -> 16.dp
            else -> 12.dp
        }
        val sectionGap = when {
            isCompactHeight -> 10.dp
            isLargeTablet -> 24.dp
            isTablet -> 20.dp
            else -> 14.dp
        }
        val rowGap = when {
            isCompactHeight -> 10.dp
            isLargeTablet -> 22.dp
            isTablet && state.largeIconsMode -> 18.dp
            isTablet -> 20.dp
            state.largeIconsMode -> 14.dp
            else -> 16.dp
        }

        val availableContentW = (minOf(maxWidth, maxContentWidth) - horizontalPad * 2).coerceAtLeast(240.dp)
        val widthBasedWidgetH = (availableContentW - widgetGap * (widgetColumns - 1)) / widgetColumns
        val heightBasedWidgetCap = when {
            isCompactHeight -> (maxHeight * 0.28f).coerceIn(88.dp, 118.dp)
            isLargeTablet -> (maxHeight * 0.25f).coerceIn(165.dp, 212.dp)
            isTablet && isLandscape -> (maxHeight * 0.27f).coerceIn(155.dp, 200.dp)
            isTablet -> (maxHeight * 0.22f).coerceIn(150.dp, 195.dp)
            isLandscape -> (maxHeight * 0.26f).coerceIn(116.dp, 156.dp)
            else -> (maxHeight * 0.21f).coerceIn(124.dp, 164.dp)
        }
        val unitWidgetHeight = minOf(widthBasedWidgetH, heightBasedWidgetCap).coerceAtLeast(88.dp)

        val cellWidth = (availableContentW - 8.dp * (gridColumns - 1)) / gridColumns
        val maxIconByHeight = when {
            isCompactHeight -> 48.dp
            isLargeTablet -> 84.dp
            isTablet -> 76.dp
            else -> 60.dp
        }
        val baseIconSize = minOf(cellWidth * 0.74f, maxIconByHeight).coerceIn(42.dp, 84.dp)
        val iconSize = if (state.largeIconsMode) (baseIconSize + 8.dp).coerceAtMost(90.dp) else baseIconSize

        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HorizontalPager(
                    state = pagerState,
                    beyondViewportPageCount = 1,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .windowInsetsPadding(sideCutoutInsets)
                ) { pageIndex ->
                    val appsOnPage = state.pageApps[pageIndex].orEmpty()

                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .combinedClickable(
                                onClick = { if (state.isEditMode) onDoneEdit() },
                                onLongClick = onEmptySpaceLongPress
                            )
                    ) {
                        val pageViewportH = maxHeight
                        val topPillReserve = when {
                            state.isEditMode -> 42.dp
                            isCompactHeight -> 30.dp
                            else -> 36.dp
                        }
                        val appRowCount = ((appsOnPage.size + gridColumns - 1) / gridColumns).coerceAtLeast(1)
                        val estRowH = iconSize + if (state.largeIconsMode) 12.dp else if (isTablet) 30.dp else 26.dp
                        val estWidgetsH = if (pageIndex == 0) unitWidgetHeight else 0.dp
                        val estTotalContentH = topPillReserve + estWidgetsH + estRowH * appRowCount +
                            (if (pageIndex == 0) sectionGap else 0.dp) +
                            rowGap * (appRowCount - 1).coerceAtLeast(0)
                        val spareH = (pageViewportH - estTotalContentH).coerceAtLeast(0.dp)

                        // Distribute spare vertical space comfortably across sections/rows on Page 0
                        // so icons sit naturally right above the Page Dots & Dock instead of leaving a canyon!
                        val dynamicRowGap = if (pageIndex == 0 && spareH > 0.dp) {
                            val share = spareH * (if (isLandscape) 0.28f else 0.14f)
                            (rowGap + share / appRowCount.coerceAtLeast(1))
                                .coerceIn(rowGap, if (isCompactHeight) 22.dp else 48.dp)
                        } else {
                            rowGap
                        }
                        val dynamicSectionGap = if (pageIndex == 0 && spareH > 0.dp) {
                            val share = spareH * (if (isLandscape) 0.34f else 0.18f)
                            (sectionGap + share)
                                .coerceIn(sectionGap, if (isCompactHeight) 24.dp else 56.dp)
                        } else {
                            sectionGap
                        }

                        val balanceSpaceAboveDock = pageIndex == 0 && spareH > 16.dp && !state.isEditMode
                        val useEvenVerticalBalance = balanceSpaceAboveDock && spareH > 240.dp
                        val extraTopPad = 0.dp

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = pageViewportH)
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = horizontalPad),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = when {
                                useEvenVerticalBalance -> Arrangement.SpaceEvenly
                                balanceSpaceAboveDock -> Arrangement.SpaceBetween
                                else -> Arrangement.spacedBy(dynamicSectionGap)
                            }
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Spacer(Modifier.height(topPillReserve + extraTopPad))
                                if (pageIndex == 0) {
                                    SmartWidgetGridSection(
                                        widgets = state.widgets,
                                        columns = widgetColumns,
                                        gap = widgetGap,
                                        unitHeight = unitWidgetHeight,
                                        maxWidth = maxContentWidth,
                                        state = state,
                                        jiggleAngleProvider = jiggleAngleProvider,
                                        onWidgetClick = onWidgetClick,
                                        onWidgetLongPress = onWidgetLongPress,
                                        onResizeWidget = onResizeWidget,
                                        onMoveWidget = onMoveWidget,
                                        onRemoveWidget = onRemoveWidget
                                    )
                                }
                            }

                            if (!balanceSpaceAboveDock && pageIndex == 0) {
                                // Spacer already handled by Arrangement.spacedBy
                            } else if (pageIndex == 0) {
                                Spacer(Modifier.height(dynamicSectionGap * 0.25f))
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = if (isCompactHeight) 6.dp else 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                AppGridSection(
                                    apps = appsOnPage,
                                    columns = gridColumns,
                                    iconSize = iconSize,
                                    largeIconsMode = state.largeIconsMode,
                                    compactHeight = isCompactHeight,
                                    isTablet = isTablet,
                                    rowGap = dynamicRowGap,
                                    maxWidth = maxContentWidth,
                                    calendarDay = state.timeInfo.dayOfMonth,
                                    calendarWeekday = state.timeInfo.weekdayShort,
                                    isEditMode = state.isEditMode,
                                    swapSourceAppId = state.swapSourceAppId,
                                    jiggleAngleProvider = jiggleAngleProvider,
                                    onAppClick = onAppClick,
                                    onAppLongPress = onAppLongPress,
                                    onLinkAppClick = onLinkAppClick,
                                    onRemoveApp = onRemoveAppFromHome
                                )
                            }
                        }
                    }
                }

                PageIndicatorDots(
                    pageCount = pageCount,
                    currentPage = pagerState.currentPage,
                    onPageSelected = { idx -> scope.launch { pagerState.animateScrollToPage(idx) } },
                    onLibraryTap = onOpenAppLibrary,
                    modifier = Modifier.padding(vertical = if (isCompactHeight) 1.dp else 3.dp)
                )

                FloatingFrostedDock(
                    dockApps = state.dockApps,
                    calendarDay = state.timeInfo.dayOfMonth,
                    calendarWeekday = state.timeInfo.weekdayShort,
                    swapSourceAppId = state.swapSourceAppId,
                    onAppClick = onAppClick,
                    onAppLongPress = onAppLongPress,
                    compactHeight = isCompactHeight
                )
            }

            // Floating top-right shortcut pill does NOT consume a full 56dp horizontal band
            LauncherActionBar(
                isEditMode = state.isEditMode,
                largeIconsMode = state.largeIconsMode,
                showEditActions = true,
                onControlCenterTap = onOpenControlCenter,
                onSwitcherTap = onOpenSwitcher,
                onSettingsTap = onOpenLauncherSettings,
                onAddWidgetTap = onAddWidget,
                onToggleLargeIcons = onToggleLargeIcons,
                onDoneEditTap = onDoneEdit,
                compactHeight = isCompactHeight,
                modifier = Modifier.align(Alignment.TopEnd)
            )
        }
    }
}

/**
 * Memoized row-packing widget grid supporting Small (1x1), Medium (2x1), and Large (2x2)
 * widgets cleanly across phone/tablet portrait and landscape without empty height voids.
 */
@Composable
private fun SmartWidgetGridSection(
    widgets: List<WidgetItem>,
    columns: Int,
    gap: Dp,
    unitHeight: Dp,
    maxWidth: Dp,
    state: LauncherUiState,
    jiggleAngleProvider: () -> Float,
    onWidgetClick: (WidgetItem) -> Unit,
    onWidgetLongPress: (WidgetItem) -> Unit,
    onResizeWidget: (WidgetItem, WidgetSize) -> Unit,
    onMoveWidget: (String, Int) -> Unit,
    onRemoveWidget: (String) -> Unit
) {
    val rows = remember(widgets, columns) {
        val packed = mutableListOf<List<Pair<Int, WidgetItem>>>()
        var currentRow = mutableListOf<Pair<Int, WidgetItem>>()
        var usedCols = 0

        widgets.forEachIndexed { index, widget ->
            val span = widget.size.colSpan.coerceAtMost(columns)
            if (usedCols + span > columns && currentRow.isNotEmpty()) {
                packed.add(currentRow)
                currentRow = mutableListOf()
                usedCols = 0
            }
            currentRow.add(index to widget)
            usedCols += span
        }
        if (currentRow.isNotEmpty()) packed.add(currentRow)
        packed
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = maxWidth),
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        rows.forEach { rowPairs ->
            val hasLarge = rowPairs.any { it.second.size == WidgetSize.LARGE }
            val largeHeight = unitHeight * 1.78f + gap
            val totalSpanUsed = rowPairs.sumOf { it.second.size.colSpan.coerceAtMost(columns) }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(gap),
                verticalAlignment = Alignment.Top
            ) {
                rowPairs.forEach { (globalIdx, widget) ->
                    val span = widget.size.colSpan.coerceAtMost(columns)
                    val sign = if (globalIdx % 2 == 0) 1f else -1f
                    // Stretch adjacent non-Large widgets slightly when sharing a row with a Large widget
                    // so the row feels balanced rather than leaving a harsh empty void underneath
                    val cardH = when {
                        widget.size == WidgetSize.LARGE -> largeHeight
                        hasLarge && span == 1 -> largeHeight
                        else -> unitHeight
                    }
                    LauncherWidgetCard(
                        widget = widget,
                        timeInfo = state.timeInfo,
                        noteTasks = state.noteTasks,
                        batteryPercent = state.batteryPercent,
                        isEditMode = state.isEditMode,
                        canMovePrev = globalIdx > 0,
                        canMoveNext = globalIdx < widgets.lastIndex,
                        cardHeight = cardH,
                        onClick = { onWidgetClick(widget) },
                        onLongPress = { onWidgetLongPress(widget) },
                        onResize = { newSize -> onResizeWidget(widget, newSize) },
                        onMovePrev = { onMoveWidget(widget.id, -1) },
                        onMoveNext = { onMoveWidget(widget.id, 1) },
                        onRemove = { onRemoveWidget(widget.id) },
                        modifier = Modifier
                            .weight(span.toFloat())
                            .graphicsLayer {
                                rotationZ = jiggleAngleProvider() * 0.4f * sign
                            }
                    )
                }
                val remaining = (columns - totalSpanUsed).coerceAtLeast(0)
                if (remaining > 0) {
                    Spacer(Modifier.weight(remaining.toFloat()))
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppGridSection(
    apps: List<LauncherApp>,
    columns: Int,
    iconSize: Dp,
    largeIconsMode: Boolean,
    compactHeight: Boolean,
    isTablet: Boolean,
    rowGap: Dp,
    maxWidth: Dp,
    calendarDay: String,
    calendarWeekday: String,
    isEditMode: Boolean,
    swapSourceAppId: String?,
    jiggleAngleProvider: () -> Float,
    onAppClick: (LauncherApp) -> Unit,
    onAppLongPress: (LauncherApp) -> Unit,
    onLinkAppClick: (LauncherApp) -> Unit,
    onRemoveApp: (LauncherApp) -> Unit
) {
    val rows = remember(apps, columns) { apps.chunked(columns) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = maxWidth),
        verticalArrangement = Arrangement.spacedBy(rowGap)
    ) {
        rows.forEachIndexed { rowIdx, rowApps ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                rowApps.forEachIndexed { colIdx, app ->
                    val sign = if ((rowIdx + colIdx) % 2 == 0) 1f else -1f
                    val isSwapSelected = swapSourceAppId == app.id
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .graphicsLayer { rotationZ = jiggleAngleProvider() * sign },
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .combinedClickable(
                                    onClick = { onAppClick(app) },
                                    onLongClick = { onAppLongPress(app) }
                                )
                                .padding(horizontal = 2.dp, vertical = if (compactHeight) 2.dp else 4.dp)
                                .testTag("home_app_${app.id}"),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(iconSize)
                                    .then(
                                        if (isSwapSelected) {
                                            Modifier.border(2.5.dp, Color.White, RoundedCornerShape(percent = 23))
                                        } else {
                                            Modifier
                                        }
                                    )
                            ) {
                                PadAppIcon(
                                    style = app.iconStyle,
                                    size = iconSize,
                                    drawableIcon = app.drawableIcon,
                                    calendarDay = calendarDay,
                                    calendarWeekday = calendarWeekday,
                                    showShadow = !compactHeight,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            if (!largeIconsMode) {
                                Spacer(Modifier.height(if (compactHeight) 3.dp else 5.dp))
                                Text(
                                    text = app.label,
                                    style = TextStyle(
                                        color = Color.White,
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = when {
                                            compactHeight -> 10.sp
                                            isTablet -> 12.5.sp
                                            else -> 11.sp
                                        },
                                        shadow = Shadow(
                                            color = Color(0x99000000),
                                            blurRadius = 5f
                                        )
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        if (isEditMode) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .offset(x = (-4).dp, y = (-8).dp)
                                    .minimumInteractiveComponentSize()
                                    .clickable { onRemoveApp(app) }
                                    .testTag("remove_app_${app.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xE6D1D5DB))
                                        .border(1.dp, Color.White, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Remove,
                                        contentDescription = "Remove ${app.label} from Home",
                                        tint = Color(0xFF1F2937),
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 4.dp, y = (-8).dp)
                                    .minimumInteractiveComponentSize()
                                    .clickable { onLinkAppClick(app) }
                                    .testTag("link_app_${app.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(if (app.isLinkedToDeviceApp) SystemBlue else Color(0xE6374151))
                                        .border(1.dp, Color.White, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Link,
                                        contentDescription = "Link ${app.label} to installed app",
                                        tint = Color.White,
                                        modifier = Modifier.size(11.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                repeat(columns - rowApps.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}
