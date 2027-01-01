package com.example.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LauncherApp
import com.example.ui.icons.PadAppIcon
import com.example.ui.theme.FrostWhiteBorder
import com.example.ui.theme.FrostWhiteDock

/**
 * Slim floating top-end action pill (zero duplicate clock/battery info!).
 * Overlaid at Alignment.TopEnd with compact visual height so widgets and icons
 * reclaim the full vertical space across the screen.
 */
@Composable
fun LauncherActionBar(
    isEditMode: Boolean,
    largeIconsMode: Boolean,
    showEditActions: Boolean,
    onControlCenterTap: () -> Unit,
    onSwitcherTap: () -> Unit,
    onSettingsTap: () -> Unit,
    onAddWidgetTap: () -> Unit,
    onToggleLargeIcons: () -> Unit,
    onDoneEditTap: () -> Unit,
    compactHeight: Boolean = false,
    modifier: Modifier = Modifier
) {
    val topInsets = WindowInsets.statusBars
        .union(WindowInsets.displayCutout)
        .only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(topInsets)
            .padding(horizontal = 14.dp, vertical = if (compactHeight) 2.dp else 4.dp),
        contentAlignment = Alignment.CenterEnd
    ) {
        if (isEditMode && showEditActions) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onAddWidgetTap,
                    shape = CircleShape,
                    color = Color(0x88141B2D),
                    modifier = Modifier
                        .border(0.8.dp, Color(0x44FFFFFF), CircleShape)
                        .testTag("add_widget_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add Widget", tint = Color.White, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("Widget", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Surface(
                    onClick = onToggleLargeIcons,
                    shape = CircleShape,
                    color = if (largeIconsMode) Color(0xF2FFFFFF) else Color(0x88141B2D),
                    modifier = Modifier
                        .border(0.8.dp, Color(0x44FFFFFF), CircleShape)
                        .testTag("toggle_large_icons_button")
                ) {
                    Text(
                        text = if (largeIconsMode) "Large" else "Standard",
                        color = if (largeIconsMode) Color(0xFF141821) else Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                    )
                }
                Surface(
                    onClick = onDoneEditTap,
                    shape = CircleShape,
                    color = Color(0xF5FFFFFF),
                    modifier = Modifier.testTag("done_edit_button")
                ) {
                    Text(
                        text = "Done",
                        color = Color(0xFF141821),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp)
                    )
                }
            }
        } else {
            // Compact floating translucent pill — full 48dp accessible hit zones without taking a huge layout band
            Box(
                modifier = Modifier
                    .height(34.dp)
                    .wrapContentHeight(unbounded = true),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .height(32.dp)
                        .clip(CircleShape)
                        .background(Color(0x4A0F172A))
                        .border(0.8.dp, Color(0x44FFFFFF), CircleShape)
                        .padding(horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(width = 36.dp, height = 32.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onSettingsTap)
                            .testTag("open_launcher_settings_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Launcher Settings",
                            tint = Color.White.copy(alpha = 0.92f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(width = 36.dp, height = 32.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onSwitcherTap)
                            .testTag("open_switcher_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ViewCarousel,
                            contentDescription = "Open Multitasking App Switcher",
                            tint = Color.White.copy(alpha = 0.92f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(width = 36.dp, height = 32.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onControlCenterTap)
                            .testTag("open_control_center_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Open Control Center",
                            tint = Color.White.copy(alpha = 0.95f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Compact 20dp visual/layout band so Home icons sit naturally near the Dock like iPadOS,
 * while unbounded height keeps comfortable 48dp accessible hit targets on every dot.
 */
@Composable
fun PageIndicatorDots(
    pageCount: Int,
    currentPage: Int,
    onPageSelected: (Int) -> Unit,
    onLibraryTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalDots = pageCount.coerceAtLeast(1)
    Box(
        modifier = modifier
            .height(20.dp)
            .wrapContentHeight(unbounded = true),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(totalDots) { idx ->
                val selected = idx == currentPage
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(width = 18.dp, height = 20.dp)
                        .clip(CircleShape)
                        .clickable { onPageSelected(idx) }
                        .testTag("page_dot_$idx"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (selected) 7.5.dp else 5.5.dp)
                            .clip(CircleShape)
                            .background(if (selected) Color.White else Color.White.copy(alpha = 0.46f))
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FloatingFrostedDock(
    dockApps: List<LauncherApp>,
    calendarDay: String,
    calendarWeekday: String,
    swapSourceAppId: String?,
    onAppClick: (LauncherApp) -> Unit,
    onAppLongPress: (LauncherApp) -> Unit,
    compactHeight: Boolean = false,
    modifier: Modifier = Modifier
) {
    val dockShape = RoundedCornerShape(if (compactHeight) 26.dp else 34.dp)
    val dockInsets = WindowInsets.navigationBars
        .union(WindowInsets.displayCutout)
        .only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(dockInsets)
            .padding(horizontal = 12.dp, vertical = if (compactHeight) 2.dp else 5.dp),
        contentAlignment = Alignment.Center
    ) {
        val count = dockApps.size.coerceAtLeast(1)
        val isWide = maxWidth >= 600.dp
        val isMediumTablet = maxWidth >= 900.dp && !compactHeight
        val isLargeTablet = maxWidth >= 1200.dp && !compactHeight
        val spacing = when {
            isLargeTablet -> 18.dp
            isMediumTablet -> 16.dp
            isWide && !compactHeight -> 14.dp
            compactHeight -> 10.dp
            else -> 9.dp
        }
        val innerPadH = when {
            isLargeTablet -> 22.dp
            isMediumTablet -> 20.dp
            isWide && !compactHeight -> 18.dp
            compactHeight -> 12.dp
            else -> 12.dp
        }
        val innerPadV = when {
            compactHeight -> 7.dp
            isLargeTablet -> 13.dp
            isWide -> 12.dp
            else -> 10.dp
        }
        val computedIcon = ((maxWidth - innerPadH * 2 - spacing * (count - 1)) / count)
        // Proud iPadOS-proportioned Dock icons scaling smoothly from phones to 14" Pro tablets
        val iconCap = when {
            compactHeight -> 48.dp
            isLargeTablet -> 76.dp
            isMediumTablet -> 72.dp
            isWide -> 68.dp
            else -> 54.dp
        }
        val iconSize = minOf(computedIcon, iconCap)

        Row(
            modifier = Modifier
                .shadow(
                    elevation = if (compactHeight) 10.dp else 16.dp,
                    shape = dockShape,
                    ambientColor = Color(0x55000000),
                    spotColor = Color(0x70000000)
                )
                .clip(dockShape)
                .background(FrostWhiteDock)
                .border(1.dp, FrostWhiteBorder, dockShape)
                .padding(horizontal = innerPadH, vertical = innerPadV),
            horizontalArrangement = Arrangement.spacedBy(spacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            dockApps.forEach { app ->
                val isSwapSrc = swapSourceAppId == app.id
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(iconSize)
                        .clip(RoundedCornerShape(percent = 23))
                        .then(
                            if (isSwapSrc) Modifier.border(2.5.dp, Color.White, RoundedCornerShape(percent = 23))
                            else Modifier
                        )
                        .combinedClickable(
                            onClick = { onAppClick(app) },
                            onLongClick = { onAppLongPress(app) }
                        )
                        .testTag("dock_app_${app.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    PadAppIcon(
                        style = app.iconStyle,
                        size = iconSize,
                        drawableIcon = app.drawableIcon,
                        calendarDay = calendarDay,
                        calendarWeekday = calendarWeekday,
                        showShadow = true,
                        modifier = Modifier.size(iconSize)
                    )
                }
            }
        }
    }
}

@Composable
fun HomeIndicatorBar(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp)
            .testTag("home_indicator_bar"),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(136.dp)
                .height(4.5.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.85f))
        )
    }
}
