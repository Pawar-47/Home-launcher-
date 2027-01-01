package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.AppCategory
import com.example.data.DefaultCatalog
import com.example.data.IconStyle
import com.example.data.LauncherApp
import com.example.ui.LauncherUiState
import com.example.ui.components.HomeIndicatorBar
import com.example.ui.components.LauncherActionBar
import com.example.ui.icons.PadAppIcon
import com.example.ui.theme.FrostWhiteBorderSubtle
import com.example.ui.theme.FrostWhiteFolder
import com.example.ui.theme.FrostWhiteSearch
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily

@Composable
fun AppLibraryScreen(
    state: LauncherUiState,
    onSearchChange: (String) -> Unit,
    onIndexLetterClick: (String?) -> Unit,
    onExpandCategory: (AppCategory?) -> Unit,
    onAppClick: (LauncherApp) -> Unit,
    onAddAppToHome: (LauncherApp) -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenSwitcher: () -> Unit,
    onOpenLauncherSettings: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        when {
            state.expandedCategory != null -> onExpandCategory(null)
            state.searchQuery.isNotBlank() -> onSearchChange("")
            state.selectedIndexLetter != null -> onIndexLetterClick(null)
            else -> onDismiss()
        }
    }

    val allLibraryApps = remember(state.allApps) {
        state.allApps.filter { it.iconStyle != IconStyle.APP_LIBRARY }
    }

    val folderAppsByCategory = remember(allLibraryApps) {
        AppCategory.entries.associateWith { cat -> resolveFolderApps(cat, allLibraryApps) }
    }

    val searchResults = remember(allLibraryApps, state.searchQuery, state.selectedIndexLetter) {
        when {
            state.searchQuery.isNotBlank() -> {
                val q = state.searchQuery.trim().lowercase()
                allLibraryApps.filter { it.label.lowercase().contains(q) }.sortedBy { it.label.lowercase() }
            }
            state.selectedIndexLetter != null -> {
                val letter = state.selectedIndexLetter
                if (letter == "#") {
                    allLibraryApps.filter { !it.label.first().isLetter() }.sortedBy { it.label.lowercase() }
                } else {
                    allLibraryApps.filter { it.label.startsWith(letter, ignoreCase = true) }.sortedBy { it.label.lowercase() }
                }
            }
            else -> emptyList()
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0x4D0C1428))
    ) {
        val isWide = maxWidth >= 600.dp
        val isLargeTablet = maxWidth >= 1100.dp
        val isCompactHeight = maxHeight < 500.dp
        val folderColumns = if (isWide) 4 else 2
        val maxContentWidth = when {
            isLargeTablet -> 1160.dp
            isWide -> 940.dp
            else -> 540.dp
        }
        val safeInsets = WindowInsets.navigationBars
            .union(WindowInsets.displayCutout)
            .only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(safeInsets),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LauncherActionBar(
                isEditMode = false,
                largeIconsMode = false,
                showEditActions = false,
                onControlCenterTap = onOpenControlCenter,
                onSwitcherTap = onOpenSwitcher,
                onSettingsTap = onOpenLauncherSettings,
                onAddWidgetTap = {},
                onToggleLargeIcons = {},
                onDoneEditTap = {},
                compactHeight = isCompactHeight
            )

            Spacer(Modifier.height(if (isCompactHeight) 2.dp else 6.dp))

            // Frosted Search Apps pill bar matching screenshot (centered placeholder when empty)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = if (isWide) 620.dp else 440.dp)
                    .padding(horizontal = 24.dp)
                    .height(if (isCompactHeight) 42.dp else 48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(FrostWhiteSearch)
                    .border(1.dp, FrostWhiteBorderSubtle, RoundedCornerShape(24.dp))
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                if (state.searchQuery.isEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Search Apps",
                            color = Color.White.copy(alpha = 0.85f),
                            fontFamily = InterFontFamily,
                            fontSize = 15.sp
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (state.searchQuery.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search Apps",
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    BasicTextField(
                        value = state.searchQuery,
                        onValueChange = onSearchChange,
                        singleLine = true,
                        cursorBrush = SolidColor(Color.White),
                        textStyle = TextStyle(
                            color = Color.White,
                            fontFamily = InterFontFamily,
                            fontSize = 15.sp
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("app_library_search_input")
                    )
                    if (state.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(if (isCompactHeight) 8.dp else if (isWide) 18.dp else 14.dp))

            // Main content area with A–Z index strip on right edge
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (state.searchQuery.isNotBlank() || state.selectedIndexLetter != null) {
                    SearchResultsGrid(
                        title = state.selectedIndexLetter?.let { "Apps starting with $it" }
                            ?: "Results for \"${state.searchQuery}\"",
                        apps = searchResults,
                        calendarDay = state.timeInfo.dayOfMonth,
                        calendarWeekday = state.timeInfo.weekdayShort,
                        columns = if (isWide) 6 else 4,
                        maxWidth = maxContentWidth,
                        onAppClick = onAppClick,
                        onClearFilter = {
                            onSearchChange("")
                            onIndexLetterClick(null)
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(end = 28.dp)
                    )
                } else {
                    // Exact 4x2 frosted Category Folder grid
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(start = if (isWide) 42.dp else 16.dp, end = if (isWide) 50.dp else 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 10.dp else if (isWide) 18.dp else 12.dp)
                    ) {
                        val categories = AppCategory.entries
                        categories.chunked(folderColumns).forEach { rowCats ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = maxContentWidth),
                                horizontalArrangement = Arrangement.spacedBy(if (isCompactHeight) 12.dp else if (isWide) 22.dp else 14.dp)
                            ) {
                                rowCats.forEach { cat ->
                                    val folderApps = folderAppsByCategory[cat].orEmpty()
                                    CategoryFolderCard(
                                        category = cat,
                                        apps = folderApps,
                                        calendarDay = state.timeInfo.dayOfMonth,
                                        calendarWeekday = state.timeInfo.weekdayShort,
                                        onCategoryTap = { onExpandCategory(cat) },
                                        onAppClick = onAppClick,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(folderColumns - rowCats.size) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }

                // Vertical A–Z quick-jump index strip on the right edge
                AlphabetIndexStrip(
                    selectedLetter = state.selectedIndexLetter,
                    compactHeight = isCompactHeight,
                    onLetterClick = onIndexLetterClick,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 6.dp, top = 4.dp, bottom = 4.dp)
                )
            }

            HomeIndicatorBar(onClick = onDismiss)
        }
    }

    // Expanded folder sheet
    val expanded = state.expandedCategory
    if (expanded != null) {
        val folderApps = folderAppsByCategory[expanded].orEmpty()
        ExpandedCategoryDialog(
            category = expanded,
            apps = folderApps,
            calendarDay = state.timeInfo.dayOfMonth,
            calendarWeekday = state.timeInfo.weekdayShort,
            onAppClick = onAppClick,
            onAddAppToHome = onAddAppToHome,
            onDismiss = { onExpandCategory(null) }
        )
    }
}

private fun resolveFolderApps(category: AppCategory, allApps: List<LauncherApp>): List<LauncherApp> {
    val curatedIds = DefaultCatalog.libraryFolderIds[category].orEmpty()
    val curated = curatedIds.mapNotNull { id -> allApps.find { it.id == id } }
    val extras = allApps.filter { it.category == category && it.id !in curatedIds }
    return curated + extras
}

@Composable
private fun CategoryFolderCard(
    category: AppCategory,
    apps: List<LauncherApp>,
    calendarDay: String,
    calendarWeekday: String,
    onCategoryTap: () -> Unit,
    onAppClick: (LauncherApp) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(26.dp))
                .background(FrostWhiteFolder)
                .border(1.dp, FrostWhiteBorderSubtle, RoundedCornerShape(26.dp))
                .clickable(onClick = onCategoryTap)
                .padding(11.dp)
                .testTag("library_folder_${category.name.lowercase()}"),
            contentAlignment = Alignment.Center
        ) {
            val topFour = apps.take(4)
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (r in 0..1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (c in 0..1) {
                            val item = topFour.getOrNull(r * 2 + c)
                            if (item != null) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(percent = 23))
                                        .clickable { onAppClick(item) }
                                ) {
                                    PadAppIcon(
                                        style = item.iconStyle,
                                        size = 56.dp,
                                        drawableIcon = item.drawableIcon,
                                        calendarDay = calendarDay,
                                        calendarWeekday = calendarWeekday,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            } else {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(7.dp))
        Text(
            text = category.displayName,
            color = Color.White,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun AlphabetIndexStrip(
    selectedLetter: String?,
    compactHeight: Boolean,
    onLetterClick: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val letters = remember(compactHeight) {
        if (compactHeight) {
            listOf("A", "D", "G", "J", "M", "P", "S", "V", "Z", "#")
        } else {
            ('A'..'Z').map { it.toString() } + "#"
        }
    }
    Column(
        modifier = modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        letters.forEach { letter ->
            val selected = letter == selectedLetter
            Box(
                modifier = Modifier
                    .weight(1f)
                    .width(20.dp)
                    .clip(CircleShape)
                    .background(if (selected) Color(0xAAFFFFFF) else Color.Transparent)
                    .clickable { onLetterClick(letter) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = letter,
                    color = if (selected) Color(0xFF0F172A) else Color.White.copy(alpha = 0.86f),
                    fontSize = 8.sp,
                    lineHeight = 9.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun SearchResultsGrid(
    title: String,
    apps: List<LauncherApp>,
    calendarDay: String,
    calendarWeekday: String,
    columns: Int,
    maxWidth: androidx.compose.ui.unit.Dp,
    onAppClick: (LauncherApp) -> Unit,
    onClearFilter: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = maxWidth),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                color = Color.White,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 17.sp
            )
            Surface(
                onClick = onClearFilter,
                shape = CircleShape,
                color = Color(0x44FFFFFF)
            ) {
                Text(
                    "Show All",
                    color = Color.White,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        if (apps.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("No matching apps found", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = maxWidth)
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(apps, key = { it.id }) { app ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onAppClick(app) }
                            .padding(6.dp)
                    ) {
                        PadAppIcon(
                            style = app.iconStyle,
                            size = 58.dp,
                            drawableIcon = app.drawableIcon,
                            calendarDay = calendarDay,
                            calendarWeekday = calendarWeekday,
                            modifier = Modifier.size(58.dp)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = app.label,
                            color = Color.White,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpandedCategoryDialog(
    category: AppCategory,
    apps: List<LauncherApp>,
    calendarDay: String,
    calendarWeekday: String,
    onAppClick: (LauncherApp) -> Unit,
    onAddAppToHome: (LauncherApp) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = Color(0xE61B2642),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, FrostWhiteBorderSubtle, RoundedCornerShape(30.dp))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = category.displayName,
                        color = Color.White,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close folder", tint = Color.White)
                    }
                }
                Spacer(Modifier.height(12.dp))
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 76.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp, max = 300.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(apps, key = { it.id }) { app ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onAppClick(app) }
                                .padding(4.dp)
                        ) {
                            PadAppIcon(
                                style = app.iconStyle,
                                size = 56.dp,
                                drawableIcon = app.drawableIcon,
                                calendarDay = calendarDay,
                                calendarWeekday = calendarWeekday,
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                app.label,
                                color = Color.White,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (app.homePage < 0 && app.dockOrder < 0) {
                                Surface(
                                    onClick = { onAddAppToHome(app) },
                                    shape = CircleShape,
                                    color = Color(0x44FFFFFF),
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = "Add to Home", tint = Color.White, modifier = Modifier.size(12.dp))
                                        Text("Home", color = Color.White, fontSize = 9.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
