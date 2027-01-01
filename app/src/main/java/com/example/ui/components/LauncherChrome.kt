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
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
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
import com.example.ui.theme.InterFontFamily

/**
 * Clean launcher top bar with NO duplicate clock, date, Wi-Fi, or battery%
 * (Android's native system status bar handles those above us!).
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
    modifier: Modifier = Modifier
) {
    val topInsets = WindowInsets.statusBars.union(WindowInsets.displayCutout)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(topInsets)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isEditMode && showEditActions) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onAddWidgetTap,
                    shape = CircleShape,
                    color = Color(0x66FFFFFF),
                    modifier = Modifier.testTag("add_widget_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add Widget", tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Widget", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Surface(
                    onClick = onToggleLargeIcons,
                    shape = CircleShape,
                    color = if (largeIconsMode) Color(0xF0FFFFFF) else Color(0x55FFFFFF),
                    modifier = Modifier.testTag("toggle_large_icons_button")
                ) {
                    Text(
                        text = if (largeIconsMode) "Large" else "Standard",
                        color = if (largeIconsMode) Color(0xFF141821) else Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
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
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
        } else {
            // Subtle translucent pill housing ONLY launcher action shortcuts (no duplicate system status info!)
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0x380F172A))
                    .border(0.8.dp, Color(0x38FFFFFF), CircleShape)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onSettingsTap)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("open_launcher_settings_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Launcher Settings",
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(18.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onSwitcherTap)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("open_switcher_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ViewCarousel,
                        contentDescription = "Open Multitasking App Switcher",
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(18.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onControlCenterTap)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("open_control_center_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "Open Control Center",
                        tint = Color.White.copy(alpha = 0.95f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun PageIndicatorDots(
    pageCount: Int,
    currentPage: Int,
    onPageSelected: (Int) -> Unit,
    onLibraryTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalDots = maxOf(pageCount, 4)
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(totalDots) { idx ->
            val isLibraryDot = idx == totalDots - 1
            val selected = idx == currentPage
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(18.dp)
                    .clip(CircleShape)
                    .clickable {
                        if (isLibraryDot && idx >= pageCount) onLibraryTap()
                        else onPageSelected(idx.coerceAtMost(pageCount - 1))
                    }
                    .testTag(if (isLibraryDot) "page_dot_library" else "page_dot_$idx"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(if (selected) 7.dp else 5.2.dp)
                        .clip(CircleShape)
                        .background(if (selected) Color.White else Color.White.copy(alpha = 0.46f))
                )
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
    modifier: Modifier = Modifier
) {
    val dockShape = RoundedCornerShape(30.dp)
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        val count = dockApps.size.coerceAtLeast(1)
        val isWide = maxWidth >= 600.dp
        val spacing = if (isWide) 14.dp else 8.dp
        val innerPadH = if (isWide) 16.dp else 10.dp
        val computedIcon = ((maxWidth - innerPadH * 2 - spacing * (count - 1)) / count)
        val iconSize = if (isWide) minOf(computedIcon, 56.dp) else minOf(computedIcon, 48.dp)

        Row(
            modifier = Modifier
                .shadow(
                    elevation = 16.dp,
                    shape = dockShape,
                    ambientColor = Color(0x55000000),
                    spotColor = Color(0x66000000)
                )
                .clip(dockShape)
                .background(FrostWhiteDock)
                .border(1.dp, FrostWhiteBorder, dockShape)
                .padding(horizontal = innerPadH, vertical = if (isWide) 10.dp else 8.dp),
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
