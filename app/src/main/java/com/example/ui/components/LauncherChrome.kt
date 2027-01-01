package com.example.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material.icons.rounded.Wifi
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LauncherApp
import com.example.ui.LauncherTimeInfo
import com.example.ui.icons.PadAppIcon
import com.example.ui.theme.DockDivider
import com.example.ui.theme.FrostWhiteBorder
import com.example.ui.theme.FrostWhiteDock
import com.example.ui.theme.InterFontFamily

@Composable
fun LauncherStatusBar(
    timeInfo: LauncherTimeInfo,
    batteryPercent: Int,
    wifiEnabled: Boolean,
    isEditMode: Boolean,
    showEditActions: Boolean,
    onControlCenterTap: () -> Unit,
    onSwitcherTap: () -> Unit,
    onAddWidgetTap: () -> Unit,
    onDoneEditTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 20.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: Time & Date (exact screenshot styling)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = timeInfo.clockText,
                color = Color.White,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
            Text(
                text = timeInfo.dateShort,
                color = Color.White.copy(alpha = 0.92f),
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp
            )
        }

        // Right: Edit actions OR Wi-Fi + Battery % + Switcher shortcut (tap opens Control Center)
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
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add Widget", tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Widget", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Surface(
                    onClick = onDoneEditTap,
                    shape = CircleShape,
                    color = Color(0xF0FFFFFF),
                    modifier = Modifier.testTag("done_edit_button")
                ) {
                    Text(
                        text = "Done",
                        color = Color(0xFF141821),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Subtle quick button to open App Switcher / Multitasking
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onSwitcherTap)
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                        .testTag("open_switcher_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ViewCarousel,
                        contentDescription = "Open Multitasking App Switcher",
                        tint = Color.White.copy(alpha = 0.88f),
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Tapping status cluster opens Control Center (mimics swipe-down from top right)
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onControlCenterTap)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("open_control_center_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Wifi,
                        contentDescription = "Control Center",
                        tint = if (wifiEnabled) Color.White else Color.White.copy(alpha = 0.4f),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "$batteryPercent%",
                        color = Color.White,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                    BatteryPillIcon(percent = batteryPercent)
                }
            }
        }
    }
}

@Composable
fun BatteryPillIcon(percent: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(24.dp)
                .height(12.dp)
                .border(1.2.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(3.5.dp))
                .padding(1.8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth((percent / 100f).coerceIn(0.08f, 1f))
                    .height(8.4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color.White)
            )
        }
        Spacer(Modifier.width(1.5.dp))
        Box(
            modifier = Modifier
                .width(2.dp)
                .height(5.dp)
                .clip(RoundedCornerShape(1.dp))
                .background(Color.White.copy(alpha = 0.7f))
        )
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
    iconSize: Dp,
    calendarDay: String,
    calendarWeekday: String,
    swapSourceAppId: String?,
    onAppClick: (LauncherApp) -> Unit,
    onAppLongPress: (LauncherApp) -> Unit,
    modifier: Modifier = Modifier
) {
    val dockShape = RoundedCornerShape(30.dp)
    Box(
        modifier = modifier
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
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
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            dockApps.forEach { app ->
                val isSwapSrc = swapSourceAppId == app.id
                Box(
                    modifier = Modifier
                        .size(iconSize.coerceAtLeast(48.dp))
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
