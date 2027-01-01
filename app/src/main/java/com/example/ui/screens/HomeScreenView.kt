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
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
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
import com.example.ui.LauncherUiState
import com.example.ui.components.FloatingFrostedDock
import com.example.ui.components.LauncherStatusBar
import com.example.ui.components.LauncherWidgetCard
import com.example.ui.components.PageIndicatorDots
import com.example.ui.icons.PadAppIcon
import com.example.ui.theme.InterFontFamily
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreenView(
    state: LauncherUiState,
    onAppClick: (LauncherApp) -> Unit,
    onAppLongPress: (LauncherApp) -> Unit,
    onRemoveAppFromHome: (LauncherApp) -> Unit,
    onWidgetClick: (WidgetItem) -> Unit,
    onWidgetLongPress: (WidgetItem) -> Unit,
    onRemoveWidget: (String) -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenAppLibrary: () -> Unit,
    onOpenSwitcher: () -> Unit,
    onAddWidget: () -> Unit,
    onDoneEdit: () -> Unit,
    onEmptySpaceLongPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pageCount = maxOf(3, (state.pageApps.keys.maxOrNull() ?: 0) + 1)
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { pageCount })
    val scope = rememberCoroutineScope()

    val jiggleTransition = rememberInfiniteTransition(label = "jiggle")
    val jiggleAngle by jiggleTransition.animateFloat(
        initialValue = -1.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(140, easing = LinearEasing),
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
                        if (totalDrag > 110f) onOpenControlCenter()
                        else if (totalDrag < -110f) onOpenSwitcher()
                    },
                    onVerticalDrag = { _, dragAmount -> totalDrag += dragAmount }
                )
            }
    ) {
        val isTabletWide = maxWidth >= 600.dp
        val gridColumns = if (isTabletWide) 6 else 4
        val widgetColumns = if (isTabletWide) 4 else 2
        val iconSize = if (isTabletWide) 62.dp else 56.dp
        val dockIconSize = if (isTabletWide) 54.dp else 46.dp
        val maxContentWidth = if (isTabletWide) 980.dp else 560.dp

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LauncherStatusBar(
                timeInfo = state.timeInfo,
                batteryPercent = state.batteryPercent,
                wifiEnabled = state.controlCenter.wifiEnabled,
                isEditMode = state.isEditMode,
                showEditActions = true,
                onControlCenterTap = onOpenControlCenter,
                onSwitcherTap = onOpenSwitcher,
                onAddWidgetTap = onAddWidget,
                onDoneEditTap = onDoneEdit
            )

            // Main horizontally paged tablet canvas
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
                        .padding(horizontal = if (isTabletWide) 40.dp else 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(if (isTabletWide) 18.dp else 16.dp)
                ) {
                    Spacer(Modifier.height(if (isTabletWide) 2.dp else 6.dp))

                    if (pageIndex == 0) {
                        // Top Widget Row — 4 rounded-square widgets on tablet, 2x2 on compact
                        WidgetGridSection(
                            widgets = state.widgets,
                            columns = widgetColumns,
                            maxWidth = maxContentWidth,
                            state = state,
                            jiggleAngle = if (state.isEditMode) jiggleAngle * 0.55f else 0f,
                            onWidgetClick = onWidgetClick,
                            onWidgetLongPress = onWidgetLongPress,
                            onRemoveWidget = onRemoveWidget
                        )
                    }

                    // App Icon Grid — exact 6x2 layout on tablet page 0
                    AppGridSection(
                        apps = appsOnPage,
                        columns = gridColumns,
                        iconSize = iconSize,
                        maxWidth = maxContentWidth,
                        calendarDay = state.timeInfo.dayOfMonth,
                        calendarWeekday = state.timeInfo.weekdayShort,
                        isEditMode = state.isEditMode,
                        swapSourceAppId = state.swapSourceAppId,
                        jiggleAngle = if (state.isEditMode) jiggleAngle else 0f,
                        onAppClick = onAppClick,
                        onAppLongPress = onAppLongPress,
                        onRemoveApp = onRemoveAppFromHome
                    )

                    Spacer(Modifier.height(4.dp))
                }
            }

            // Page indicator dots above dock
            PageIndicatorDots(
                pageCount = pageCount,
                currentPage = pagerState.currentPage,
                onPageSelected = { idx -> scope.launch { pagerState.animateScrollToPage(idx) } },
                onLibraryTap = onOpenAppLibrary,
                modifier = Modifier.padding(bottom = 2.dp)
            )

            // Floating Frosted Glass Dock
            FloatingFrostedDock(
                dockApps = state.dockApps,
                iconSize = dockIconSize,
                calendarDay = state.timeInfo.dayOfMonth,
                calendarWeekday = state.timeInfo.weekdayShort,
                swapSourceAppId = state.swapSourceAppId,
                onAppClick = onAppClick,
                onAppLongPress = onAppLongPress
            )
        }
    }
}

@Composable
private fun WidgetGridSection(
    widgets: List<WidgetItem>,
    columns: Int,
    maxWidth: Dp,
    state: LauncherUiState,
    jiggleAngle: Float,
    onWidgetClick: (WidgetItem) -> Unit,
    onWidgetLongPress: (WidgetItem) -> Unit,
    onRemoveWidget: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = maxWidth),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        widgets.chunked(columns).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                rowItems.forEachIndexed { idx, widget ->
                    val sign = if (idx % 2 == 0) 1f else -1f
                    LauncherWidgetCard(
                        widget = widget,
                        timeInfo = state.timeInfo,
                        noteTasks = state.noteTasks,
                        batteryPercent = state.batteryPercent,
                        isEditMode = state.isEditMode,
                        onClick = { onWidgetClick(widget) },
                        onLongPress = { onWidgetLongPress(widget) },
                        onRemove = { onRemoveWidget(widget.id) },
                        modifier = Modifier
                            .weight(1f)
                            .graphicsLayer { rotationZ = jiggleAngle * sign }
                    )
                }
                repeat(columns - rowItems.size) {
                    Spacer(Modifier.weight(1f))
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
    maxWidth: Dp,
    calendarDay: String,
    calendarWeekday: String,
    isEditMode: Boolean,
    swapSourceAppId: String?,
    jiggleAngle: Float,
    onAppClick: (LauncherApp) -> Unit,
    onAppLongPress: (LauncherApp) -> Unit,
    onRemoveApp: (LauncherApp) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = maxWidth),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        apps.chunked(columns).forEachIndexed { rowIdx, rowApps ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                                .padding(horizontal = 4.dp, vertical = 4.dp)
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
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = app.label,
                                style = TextStyle(
                                    color = Color.White,
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.5.sp,
                                    shadow = Shadow(
                                        color = Color(0x88000000),
                                        blurRadius = 6f
                                    )
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }

                        if (isEditMode) {
                            IconButton(
                                onClick = { onRemoveApp(app) },
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .testTag("remove_app_${app.id}")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xE6D1D5DB))
                                        .border(1.dp, Color.White, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Remove,
                                        contentDescription = "Remove ${app.label} from Home",
                                        tint = Color(0xFF1F2937),
                                        modifier = Modifier.size(14.dp)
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
