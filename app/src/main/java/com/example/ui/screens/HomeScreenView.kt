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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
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

    val jiggleTransition = rememberInfiniteTransition(label = "jiggle")
    val jiggleAngle by jiggleTransition.animateFloat(
        initialValue = -1.2f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(145, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "jiggleAngle"
    )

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
        val isTabletWide = maxWidth >= 600.dp
        val gridColumns = if (isTabletWide) 6 else 4
        val widgetColumns = if (isTabletWide) 4 else 2
        val baseIconSize = if (isTabletWide) 62.dp else 54.dp
        val iconSize = if (state.largeIconsMode) baseIconSize + 10.dp else baseIconSize
        val maxContentWidth = if (isTabletWide) 980.dp else 560.dp
        val horizontalPad = if (isTabletWide) 36.dp else 16.dp
        val widgetGap = if (isTabletWide) 16.dp else 12.dp
        val availableWidgetRow = (minOf(maxWidth, maxContentWidth) - horizontalPad * 2).coerceAtLeast(240.dp)
        val unitWidgetHeight = ((availableWidgetRow - widgetGap * (widgetColumns - 1)) / widgetColumns)
            .coerceIn(112.dp, 168.dp)

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LauncherActionBar(
                isEditMode = state.isEditMode,
                largeIconsMode = state.largeIconsMode,
                showEditActions = true,
                onControlCenterTap = onOpenControlCenter,
                onSwitcherTap = onOpenSwitcher,
                onSettingsTap = onOpenLauncherSettings,
                onAddWidgetTap = onAddWidget,
                onToggleLargeIcons = onToggleLargeIcons,
                onDoneEditTap = onDoneEdit
            )

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { pageIndex ->
                val appsOnPage = state.pageApps[pageIndex].orEmpty()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .combinedClickable(
                            onClick = { if (state.isEditMode) onDoneEdit() },
                            onLongClick = onEmptySpaceLongPress
                        )
                        .padding(horizontal = horizontalPad),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(if (isTabletWide) 18.dp else 16.dp)
                ) {
                    Spacer(Modifier.height(if (state.isEditMode) 8.dp else 2.dp))

                    if (pageIndex == 0) {
                        SmartWidgetGridSection(
                            widgets = state.widgets,
                            columns = widgetColumns,
                            gap = widgetGap,
                            unitHeight = unitWidgetHeight,
                            maxWidth = maxContentWidth,
                            state = state,
                            jiggleAngle = if (state.isEditMode) jiggleAngle * 0.45f else 0f,
                            onWidgetClick = onWidgetClick,
                            onWidgetLongPress = onWidgetLongPress,
                            onResizeWidget = onResizeWidget,
                            onMoveWidget = onMoveWidget,
                            onRemoveWidget = onRemoveWidget
                        )
                    }

                    AppGridSection(
                        apps = appsOnPage,
                        columns = gridColumns,
                        iconSize = iconSize,
                        largeIconsMode = state.largeIconsMode,
                        maxWidth = maxContentWidth,
                        calendarDay = state.timeInfo.dayOfMonth,
                        calendarWeekday = state.timeInfo.weekdayShort,
                        isEditMode = state.isEditMode,
                        swapSourceAppId = state.swapSourceAppId,
                        jiggleAngle = if (state.isEditMode) jiggleAngle else 0f,
                        onAppClick = onAppClick,
                        onAppLongPress = onAppLongPress,
                        onLinkAppClick = onLinkAppClick,
                        onRemoveApp = onRemoveAppFromHome
                    )

                    Spacer(Modifier.height(6.dp))
                }
            }

            PageIndicatorDots(
                pageCount = pageCount,
                currentPage = pagerState.currentPage,
                onPageSelected = { idx -> scope.launch { pagerState.animateScrollToPage(idx) } },
                onLibraryTap = onOpenAppLibrary,
                modifier = Modifier.padding(bottom = 2.dp)
            )

            FloatingFrostedDock(
                dockApps = state.dockApps,
                calendarDay = state.timeInfo.dayOfMonth,
                calendarWeekday = state.timeInfo.weekdayShort,
                swapSourceAppId = state.swapSourceAppId,
                onAppClick = onAppClick,
                onAppLongPress = onAppLongPress
            )
        }
    }
}

/**
 * Smart row-packing widget grid supporting Small (1x1), Medium (2x1), and Large (2x2)
 * widgets cleanly on both 4-column tablets and 2-column compact phones.
 */
@Composable
private fun SmartWidgetGridSection(
    widgets: List<WidgetItem>,
    columns: Int,
    gap: Dp,
    unitHeight: Dp,
    maxWidth: Dp,
    state: LauncherUiState,
    jiggleAngle: Float,
    onWidgetClick: (WidgetItem) -> Unit,
    onWidgetLongPress: (WidgetItem) -> Unit,
    onResizeWidget: (WidgetItem, WidgetSize) -> Unit,
    onMoveWidget: (String, Int) -> Unit,
    onRemoveWidget: (String) -> Unit
) {
    // Pack widgets greedily into rows respecting column spans
    val rows = mutableListOf<List<Pair<Int, WidgetItem>>>()
    var currentRow = mutableListOf<Pair<Int, WidgetItem>>()
    var usedCols = 0

    widgets.forEachIndexed { index, widget ->
        val span = widget.size.colSpan.coerceAtMost(columns)
        if (usedCols + span > columns && currentRow.isNotEmpty()) {
            rows.add(currentRow)
            currentRow = mutableListOf()
            usedCols = 0
        }
        currentRow.add(index to widget)
        usedCols += span
    }
    if (currentRow.isNotEmpty()) rows.add(currentRow)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = maxWidth),
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        rows.forEach { rowPairs ->
            val maxRowUnits = rowPairs.maxOfOrNull { it.second.size.rowUnits } ?: 1
            val rowHeight = if (maxRowUnits >= 2) unitHeight * 1.85f + gap else unitHeight
            val totalSpanUsed = rowPairs.sumOf { it.second.size.colSpan.coerceAtMost(columns) }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
                rowPairs.forEach { (globalIdx, widget) ->
                    val span = widget.size.colSpan.coerceAtMost(columns)
                    val sign = if (globalIdx % 2 == 0) 1f else -1f
                    LauncherWidgetCard(
                        widget = widget,
                        timeInfo = state.timeInfo,
                        noteTasks = state.noteTasks,
                        batteryPercent = state.batteryPercent,
                        isEditMode = state.isEditMode,
                        canMovePrev = globalIdx > 0,
                        canMoveNext = globalIdx < widgets.lastIndex,
                        cardHeight = if (widget.size == WidgetSize.LARGE) rowHeight else unitHeight,
                        onClick = { onWidgetClick(widget) },
                        onLongPress = { onWidgetLongPress(widget) },
                        onResize = { newSize -> onResizeWidget(widget, newSize) },
                        onMovePrev = { onMoveWidget(widget.id, -1) },
                        onMoveNext = { onMoveWidget(widget.id, 1) },
                        onRemove = { onRemoveWidget(widget.id) },
                        modifier = Modifier
                            .weight(span.toFloat())
                            .graphicsLayer { rotationZ = jiggleAngle * sign }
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
    maxWidth: Dp,
    calendarDay: String,
    calendarWeekday: String,
    isEditMode: Boolean,
    swapSourceAppId: String?,
    jiggleAngle: Float,
    onAppClick: (LauncherApp) -> Unit,
    onAppLongPress: (LauncherApp) -> Unit,
    onLinkAppClick: (LauncherApp) -> Unit,
    onRemoveApp: (LauncherApp) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = maxWidth),
        verticalArrangement = Arrangement.spacedBy(if (largeIconsMode) 16.dp else 18.dp)
    ) {
        apps.chunked(columns).forEachIndexed { rowIdx, rowApps ->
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
                            .graphicsLayer { rotationZ = jiggleAngle * sign },
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .combinedClickable(
                                    onClick = { onAppClick(app) },
                                    onLongClick = { onAppLongPress(app) }
                                )
                                .padding(horizontal = 2.dp, vertical = 4.dp)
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
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            if (!largeIconsMode) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = app.label,
                                    style = TextStyle(
                                        color = Color.White,
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 11.sp,
                                        shadow = Shadow(
                                            color = Color(0x99000000),
                                            blurRadius = 6f
                                        )
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        if (isEditMode) {
                            // Top-left remove badge positioned safely at corner edge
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
                            // Top-right link badge to bind icon to any real installed app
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
