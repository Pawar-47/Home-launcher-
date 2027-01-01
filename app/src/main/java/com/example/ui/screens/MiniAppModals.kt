package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ActiveMiniApp
import com.example.data.DefaultCatalog
import com.example.data.LauncherApp
import com.example.data.NoteTask
import com.example.data.WallpaperOption
import com.example.data.WidgetItem
import com.example.data.WidgetSize
import com.example.data.WidgetType
import com.example.ui.LauncherUiState
import com.example.ui.components.photoWidgetDrawables
import com.example.ui.icons.PadAppIcon
import com.example.ui.theme.CalendarRed
import com.example.ui.theme.CardCream
import com.example.ui.theme.FrostWhiteBorderSubtle
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SunYellow
import com.example.ui.theme.SystemBlue
import com.example.ui.theme.WeatherBlueBottom
import com.example.ui.theme.WeatherBlueTop

@Composable
fun MiniAppHostDialog(
    state: LauncherUiState,
    onDismiss: () -> Unit,
    onAddWidget: (WidgetType, WidgetSize) -> Unit,
    onUpdateWidget: (WidgetItem) -> Unit,
    onMoveWidget: (String, Int) -> Unit,
    onRemoveWidget: (String) -> Unit,
    onSelectWallpaper: (WallpaperOption) -> Unit,
    onToggleLargeIcons: () -> Unit,
    onOpenDefaultLauncherPicker: () -> Unit,
    onEnterEditMode: () -> Unit,
    onResetLayout: () -> Unit,
    onToggleNoteTask: (NoteTask) -> Unit,
    onAddNoteTask: (String) -> Unit,
    onDeleteNoteTask: (Long) -> Unit,
    onOpenAppLibrary: () -> Unit,
    onOpenPlayStoreForApp: (LauncherApp) -> Unit,
    onOpenAppLinkPicker: (LauncherApp) -> Unit,
    onOpenBuiltInPreview: (LauncherApp) -> Unit,
    onLinkAppToPackage: (LauncherApp, String?) -> Unit
) {
    if (state.activeMiniApp == ActiveMiniApp.NONE) return

    Dialog(onDismissRequest = onDismiss) {
        when (state.activeMiniApp) {
            ActiveMiniApp.WIDGET_PICKER -> WidgetPickerContent(onAddWidget, onDismiss)
            ActiveMiniApp.WIDGET_EDITOR -> {
                val widget = state.selectedWidget
                if (widget != null) {
                    val idx = state.widgets.indexOfFirst { it.id == widget.id }
                    WidgetEditorContent(
                        widget = widget,
                        canMovePrev = idx > 0,
                        canMoveNext = idx in 0 until state.widgets.lastIndex,
                        onUpdateWidget = onUpdateWidget,
                        onMovePrev = { onMoveWidget(widget.id, -1) },
                        onMoveNext = { onMoveWidget(widget.id, 1) },
                        onRemoveWidget = onRemoveWidget,
                        onDismiss = onDismiss
                    )
                }
            }
            ActiveMiniApp.APP_NOT_INSTALLED -> {
                val app = state.selectedApp
                if (app != null) {
                    AppNotInstalledContent(
                        app = app,
                        calendarDay = state.timeInfo.dayOfMonth,
                        calendarWeekday = state.timeInfo.weekdayShort,
                        onInstall = { onOpenPlayStoreForApp(app) },
                        onLinkApp = { onOpenAppLinkPicker(app) },
                        onOpenPreview = { onOpenBuiltInPreview(app) },
                        onDismiss = onDismiss
                    )
                }
            }
            ActiveMiniApp.APP_LINK_PICKER -> {
                val app = state.selectedApp
                if (app != null) {
                    AppLinkPickerContent(
                        targetApp = app,
                        installedApps = state.installedApps,
                        onSelectPackage = { pkg -> onLinkAppToPackage(app, pkg) },
                        onDismiss = onDismiss
                    )
                }
            }
            ActiveMiniApp.SETTINGS -> SettingsModalContent(
                currentWallpaper = state.wallpaper,
                largeIconsMode = state.largeIconsMode,
                onSelectWallpaper = onSelectWallpaper,
                onToggleLargeIcons = onToggleLargeIcons,
                onOpenDefaultLauncherPicker = onOpenDefaultLauncherPicker,
                onEnterEditMode = {
                    onDismiss()
                    onEnterEditMode()
                },
                onResetLayout = {
                    onResetLayout()
                    onDismiss()
                },
                onDismiss = onDismiss
            )
            ActiveMiniApp.NOTES, ActiveMiniApp.REMINDERS -> NotesModalContent(
                title = if (state.activeMiniApp == ActiveMiniApp.REMINDERS) "Reminders" else "Ideas",
                tasks = state.noteTasks,
                onToggleTask = onToggleNoteTask,
                onAddTask = onAddNoteTask,
                onDeleteTask = onDeleteNoteTask,
                onDismiss = onDismiss
            )
            ActiveMiniApp.SAFARI -> SafariModalContent(onDismiss)
            ActiveMiniApp.PHOTOS -> PhotosModalContent(onDismiss)
            ActiveMiniApp.WEATHER -> WeatherModalContent(
                widget = state.selectedWidget ?: state.widgets.firstOrNull { it.type == WidgetType.WEATHER },
                onUpdateWidget = onUpdateWidget,
                onDismiss = onDismiss
            )
            ActiveMiniApp.CALCULATOR -> CalculatorModalContent(onDismiss)
            else -> AppPreviewCardContent(
                state = state,
                onOpenAppLibrary = {
                    onDismiss()
                    onOpenAppLibrary()
                },
                onDismiss = onDismiss
            )
        }
    }
}

@Composable
private fun ModalFrame(
    title: String,
    onDismiss: () -> Unit,
    backgroundColor: Color = Color(0xF018233C),
    titleColor: Color = Color.White,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = backgroundColor,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, FrostWhiteBorderSubtle, RoundedCornerShape(28.dp))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    color = titleColor,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = titleColor)
                }
            }
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun WidgetPickerContent(
    onAddWidget: (WidgetType, WidgetSize) -> Unit,
    onDismiss: () -> Unit
) {
    var chosenSize by remember { mutableStateOf(WidgetSize.SMALL) }
    ModalFrame(title = "Add Widget", onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Size picker pill (Small / Medium / Large)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0x22FFFFFF))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                WidgetSize.entries.forEach { sz ->
                    val label = when (sz) {
                        WidgetSize.SMALL -> "Small"
                        WidgetSize.MEDIUM -> "Medium"
                        WidgetSize.LARGE -> "Large"
                    }
                    val selected = sz == chosenSize
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) SystemBlue else Color.Transparent)
                            .clickable { chosenSize = sz }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.height(300.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(WidgetType.entries) { type ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0x28FFFFFF))
                            .clickable { onAddWidget(type, chosenSize) }
                            .padding(14.dp)
                            .testTag("pick_widget_${type.name.lowercase()}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(type.displayName, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                            Text(type.description, color = Color.White.copy(alpha = 0.72f), fontSize = 12.sp)
                        }
                        Icon(Icons.Rounded.Add, contentDescription = "Add", tint = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun WidgetEditorContent(
    widget: WidgetItem,
    canMovePrev: Boolean,
    canMoveNext: Boolean,
    onUpdateWidget: (WidgetItem) -> Unit,
    onMovePrev: () -> Unit,
    onMoveNext: () -> Unit,
    onRemoveWidget: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember(widget.id) { mutableStateOf(widget.title) }
    var subtitle by remember(widget.id) { mutableStateOf(widget.subtitle) }
    var selectedSize by remember(widget.id) { mutableStateOf(widget.size) }

    ModalFrame(title = "Customize ${widget.type.displayName}", onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Widget Size", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0x22FFFFFF))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                WidgetSize.entries.forEach { sz ->
                    val label = when (sz) {
                        WidgetSize.SMALL -> "Small"
                        WidgetSize.MEDIUM -> "Medium"
                        WidgetSize.LARGE -> "Large"
                    }
                    val active = sz == selectedSize
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) SystemBlue else Color.Transparent)
                            .clickable {
                                selectedSize = sz
                                onUpdateWidget(widget.copy(title = title, subtitle = subtitle, size = sz))
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Position controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onMovePrev,
                    enabled = canMovePrev,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("Move Earlier", fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = onMoveNext,
                    enabled = canMoveNext,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Move Later", fontSize = 12.sp)
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }

            if (widget.type == WidgetType.WEATHER) {
                Text("City Preset", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                DefaultCatalog.weatherPresets.forEach { (city, cond, meta) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (title == city) SystemBlue else Color(0x22FFFFFF))
                            .clickable {
                                onUpdateWidget(widget.copy(title = city, subtitle = cond, meta = meta, size = selectedSize))
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(city, color = Color.White, fontWeight = FontWeight.Medium)
                        Text(meta.substringBefore("|"), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            } else if (widget.type == WidgetType.PHOTOS) {
                Text("Choose Featured Photo", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                val labels = listOf("Alpine Lake", "Coastal Cliff", "Twilight Valley")
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    photoWidgetDrawables.forEachIndexed { idx, resId ->
                        val preview = if (LocalInspectionMode.current) painterResource(resId) else null
                        AsyncImage(
                            model = resId,
                            contentDescription = labels[idx],
                            placeholder = preview,
                            error = preview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    if (widget.photoIndex == idx) 2.5.dp else 1.dp,
                                    if (widget.photoIndex == idx) Color.White else Color(0x44FFFFFF),
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    onUpdateWidget(widget.copy(photoIndex = idx, subtitle = labels[idx], size = selectedSize))
                                }
                        )
                    }
                }
            } else {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title", color = Color.White.copy(alpha = 0.7f)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = SystemBlue,
                        unfocusedBorderColor = Color(0x55FFFFFF)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("Subtitle / Note", color = Color.White.copy(alpha = 0.7f)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = SystemBlue,
                        unfocusedBorderColor = Color(0x55FFFFFF)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { onUpdateWidget(widget.copy(title = title, subtitle = subtitle, size = selectedSize)) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = SystemBlue)
                ) {
                    Text("Save Changes", color = Color.White)
                }
            }

            TextButton(
                onClick = { onRemoveWidget(widget.id) },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Icon(Icons.Rounded.Delete, contentDescription = null, tint = CalendarRed, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Remove Widget", color = CalendarRed)
            }
        }
    }
}

@Composable
private fun AppNotInstalledContent(
    app: LauncherApp,
    calendarDay: String,
    calendarWeekday: String,
    onInstall: () -> Unit,
    onLinkApp: () -> Unit,
    onOpenPreview: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalFrame(title = app.label, onDismiss = onDismiss) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            PadAppIcon(
                style = app.iconStyle,
                size = 72.dp,
                drawableIcon = app.drawableIcon,
                calendarDay = calendarDay,
                calendarWeekday = calendarWeekday,
                modifier = Modifier.size(72.dp)
            )
            Text(
                text = "${app.label} wasn't found automatically on this device. Install it from Play Store or link this icon to any installed app.",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 13.sp
            )
            Button(
                onClick = onLinkApp,
                colors = ButtonDefaults.buttonColors(containerColor = SystemBlue),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Link to Installed App", color = Color.White)
            }
            OutlinedButton(
                onClick = onInstall,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.Shop, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.White)
                Spacer(Modifier.width(8.dp))
                Text("Open in Play Store", color = Color.White)
            }
            TextButton(onClick = onOpenPreview) {
                Text("Open Built-in Preview", color = Color.White.copy(alpha = 0.82f))
            }
        }
    }
}

@Composable
private fun AppLinkPickerContent(
    targetApp: LauncherApp,
    installedApps: List<LauncherApp>,
    onSelectPackage: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(installedApps, query) {
        if (query.isBlank()) installedApps
        else installedApps.filter {
            it.label.contains(query, ignoreCase = true) ||
                (it.packageName?.contains(query, ignoreCase = true) == true)
        }
    }

    ModalFrame(title = "Link ${targetApp.label}", onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (targetApp.resolvedAppLabel != null) {
                Text(
                    text = "Currently linked: ${targetApp.resolvedAppLabel}",
                    color = Color(0xFF86EFAC),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Filter installed apps…", color = Color.White.copy(alpha = 0.6f)) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = SystemBlue,
                    unfocusedBorderColor = Color(0x55FFFFFF)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(160.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No installed apps match.", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.height(260.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filtered, key = { it.id }) { installed ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (targetApp.linkedPackage == installed.packageName) SystemBlue.copy(alpha = 0.45f)
                                    else Color(0x1EFFFFFF)
                                )
                                .clickable { onSelectPackage(installed.packageName) }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PadAppIcon(
                                style = installed.iconStyle,
                                size = 36.dp,
                                drawableIcon = installed.drawableIcon,
                                showShadow = false,
                                modifier = Modifier.size(36.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(installed.label, color = Color.White, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(installed.packageName.orEmpty(), color = Color.White.copy(alpha = 0.58f), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            TextButton(
                onClick = { onSelectPackage(null) },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("Reset to Auto-Detect", color = Color.White.copy(alpha = 0.8f))
            }
        }
    }
}

@Composable
private fun SettingsModalContent(
    currentWallpaper: WallpaperOption,
    largeIconsMode: Boolean,
    onSelectWallpaper: (WallpaperOption) -> Unit,
    onToggleLargeIcons: () -> Unit,
    onOpenDefaultLauncherPicker: () -> Unit,
    onEnterEditMode: () -> Unit,
    onResetLayout: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalFrame(title = "PadHome Settings", onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Wallpaper", color = Color.White.copy(alpha = 0.78f), fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WallpaperOption.entries.forEach { option ->
                    val resId = wallpaperRes(option)
                    val preview = if (LocalInspectionMode.current) painterResource(resId) else null
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1.25f)
                            .clip(RoundedCornerShape(12.dp))
                            .border(
                                width = if (option == currentWallpaper) 2.5.dp else 1.dp,
                                color = if (option == currentWallpaper) SystemBlue else Color(0x44FFFFFF),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { onSelectWallpaper(option) }
                    ) {
                        AsyncImage(
                            model = resId,
                            contentDescription = option.label,
                            placeholder = preview,
                            error = preview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            Spacer(Modifier.height(2.dp))
            SettingsRowButton(Icons.Rounded.Apps, if (largeIconsMode) "Icon Size: Large (No Labels)" else "Icon Size: Standard (With Labels)", onToggleLargeIcons)
            SettingsRowButton(Icons.Rounded.Home, "Set as Default Launcher", onOpenDefaultLauncherPicker)
            SettingsRowButton(Icons.Rounded.Edit, "Edit Widgets & Link Apps", onEnterEditMode)
            SettingsRowButton(Icons.Rounded.Refresh, "Restore Default Icons & Widgets", onResetLayout)
        }
    }
}

@Composable
private fun SettingsRowButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0x28FFFFFF))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
        Text(label, color = Color.White, fontFamily = InterFontFamily, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun NotesModalContent(
    title: String,
    tasks: List<NoteTask>,
    onToggleTask: (NoteTask) -> Unit,
    onAddTask: (String) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    var draft by remember { mutableStateOf("") }
    ModalFrame(
        title = title,
        onDismiss = onDismiss,
        backgroundColor = CardCream,
        titleColor = InkBlack
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Add new item…", color = InkMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = InkBlack,
                        unfocusedTextColor = InkBlack,
                        focusedBorderColor = Color(0xFFFF9F0A),
                        unfocusedBorderColor = Color(0xFFD1CCC0)
                    ),
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onAddTask(draft)
                            draft = ""
                        }
                    }
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add task", tint = Color(0xFFFF9F0A))
                }
            }
            LazyColumn(
                modifier = Modifier.height(220.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(tasks, key = { it.id }) { task ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onToggleTask(task) }
                            .padding(vertical = 6.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (task.isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (task.isDone) Color(0xFFFF9F0A) else InkMuted
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = task.text,
                            color = if (task.isDone) InkMuted else InkBlack,
                            textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { onDeleteTask(task.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = InkMuted, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SafariModalContent(onDismiss: () -> Unit) {
    val resId = R.drawable.img_photo_coastal_cliff
    val preview = if (LocalInspectionMode.current) painterResource(resId) else null
    ModalFrame(title = "Browser", onDismiss = onDismiss, backgroundColor = Color.White, titleColor = InkBlack) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            AsyncImage(
                model = resId,
                contentDescription = "Coastal cliff vista",
                placeholder = preview,
                error = preview,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(18.dp))
            )
            Text("Explore the World", color = InkBlack, fontFamily = PlusJakartaSansFontFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp)
            Text("Discover scenic destinations, coastlines, and alpine lakes curated for your next journey.", color = InkMuted, fontSize = 13.sp)
        }
    }
}

@Composable
private fun PhotosModalContent(onDismiss: () -> Unit) {
    ModalFrame(title = "Gallery", onDismiss = onDismiss, backgroundColor = Color.White, titleColor = InkBlack) {
        val labels = listOf("Alpine Lake", "Coastal Cliff", "Twilight Valley")
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            photoWidgetDrawables.forEachIndexed { idx, resId ->
                val preview = if (LocalInspectionMode.current) painterResource(resId) else null
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(105.dp)
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    AsyncImage(
                        model = resId,
                        contentDescription = labels[idx],
                        placeholder = preview,
                        error = preview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Text(
                        labels[idx],
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0x99000000))))
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun WeatherModalContent(
    widget: WidgetItem?,
    onUpdateWidget: (WidgetItem) -> Unit,
    onDismiss: () -> Unit
) {
    val activeCity = widget?.title ?: "Islamabad"
    val temp = widget?.meta?.substringBefore("|") ?: "24°"
    ModalFrame(title = "Weather", onDismiss = onDismiss, backgroundColor = WeatherBlueBottom) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(listOf(WeatherBlueTop, WeatherBlueBottom)))
                    .padding(18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(activeCity, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text(widget?.subtitle ?: "Mostly Sunny", color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = SunYellow, modifier = Modifier.size(30.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(temp, color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Light)
                }
            }
            Text("Switch Widget City", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
            DefaultCatalog.weatherPresets.forEach { (city, cond, meta) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (city == activeCity) Color(0x44FFFFFF) else Color(0x1EFFFFFF))
                        .clickable {
                            widget?.let { onUpdateWidget(it.copy(title = city, subtitle = cond, meta = meta)) }
                        }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(city, color = Color.White)
                    Text(meta.substringBefore("|"), color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun CalculatorModalContent(onDismiss: () -> Unit) {
    var display by remember { mutableStateOf("0") }
    var stored by remember { mutableStateOf<Double?>(null) }
    var op by remember { mutableStateOf<String?>(null) }
    var resetNext by remember { mutableStateOf(false) }

    fun pressKey(key: String) {
        when (key) {
            "C" -> { display = "0"; stored = null; op = null; resetNext = false }
            "+", "-", "×", "÷" -> { stored = display.toDoubleOrNull() ?: 0.0; op = key; resetNext = true }
            "=" -> {
                val a = stored ?: return
                val b = display.toDoubleOrNull() ?: return
                val res = when (op) {
                    "+" -> a + b
                    "-" -> a - b
                    "×" -> a * b
                    "÷" -> if (b != 0.0) a / b else 0.0
                    else -> b
                }
                display = if (res % 1.0 == 0.0) res.toLong().toString() else "%.2f".format(res)
                stored = null; op = null; resetNext = true
            }
            else -> {
                display = if (display == "0" || resetNext) key else display + key
                resetNext = false
            }
        }
    }

    ModalFrame(title = "Calculator", onDismiss = onDismiss, backgroundColor = Color(0xFF1C1C1E)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), contentAlignment = Alignment.CenterEnd) {
                Text(display, color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Light, maxLines = 1)
            }
            val rows = listOf(
                listOf("7", "8", "9", "÷"),
                listOf("4", "5", "6", "×"),
                listOf("1", "2", "3", "-"),
                listOf("C", "0", "=", "+")
            )
            rows.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { key ->
                        val isOp = key in listOf("÷", "×", "-", "+", "=")
                        Surface(
                            onClick = { pressKey(key) },
                            shape = CircleShape,
                            color = if (isOp) Color(0xFFFF9F0A) else if (key == "C") Color(0xFFA5A5A5) else Color(0xFF333333),
                            modifier = Modifier.weight(1f).height(52.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(key, color = if (key == "C") Color.Black else Color.White, fontSize = 20.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppPreviewCardContent(
    state: LauncherUiState,
    onOpenAppLibrary: () -> Unit,
    onDismiss: () -> Unit
) {
    val app = state.selectedApp
    ModalFrame(title = app?.label ?: "PadHome", onDismiss = onDismiss) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        ) {
            if (app != null) {
                PadAppIcon(
                    style = app.iconStyle,
                    size = 76.dp,
                    drawableIcon = app.drawableIcon,
                    calendarDay = state.timeInfo.dayOfMonth,
                    calendarWeekday = state.timeInfo.weekdayShort,
                    modifier = Modifier.size(76.dp)
                )
                Text(
                    text = "${app.category.displayName} • PadHome Launcher",
                    color = Color.White.copy(alpha = 0.78f),
                    fontSize = 13.sp
                )
            }
            Text(
                text = "Tap any installed Android app in App Library to launch it natively on this device.",
                color = Color.White.copy(alpha = 0.72f),
                fontSize = 12.sp
            )
            Button(
                onClick = onOpenAppLibrary,
                colors = ButtonDefaults.buttonColors(containerColor = SystemBlue),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Browse App Library", color = Color.White)
            }
        }
    }
}

fun wallpaperRes(option: WallpaperOption): Int = when (option) {
    WallpaperOption.AURORA_WAVE -> R.drawable.img_wallpaper_aurora
    WallpaperOption.ALPINE_LAKE -> R.drawable.img_photo_mountain_lake
    WallpaperOption.COASTAL_CLIFF -> R.drawable.img_photo_coastal_cliff
    WallpaperOption.TWILIGHT_VALLEY -> R.drawable.img_photo_valley_sunset
}
