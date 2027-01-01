package com.example.ui

import android.app.Application
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActiveMiniApp
import com.example.data.ActiveOverlay
import com.example.data.AppCategory
import com.example.data.ControlCenterState
import com.example.data.DefaultCatalog
import com.example.data.HomeAppLayoutEntity
import com.example.data.IconStyle
import com.example.data.LauncherApp
import com.example.data.LauncherRepository
import com.example.data.NoteTask
import com.example.data.SwitcherCard
import com.example.data.WallpaperOption
import com.example.data.WidgetItem
import com.example.data.WidgetType
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

data class LauncherTimeInfo(
    val clockText: String = "9:41",
    val dateShort: String = "Tue, Apr 29",
    val weekdayShort: String = "Tue",
    val dayOfMonth: String = "29",
    val hour: Int = 10,
    val minute: Int = 9,
    val second: Int = 30
)

data class LauncherUiState(
    val widgets: List<WidgetItem> = DefaultCatalog.defaultWidgets,
    val allApps: List<LauncherApp> = DefaultCatalog.defaultApps,
    val dockApps: List<LauncherApp> = DefaultCatalog.defaultApps.filter { it.dockOrder >= 0 }.sortedBy { it.dockOrder },
    val pageApps: Map<Int, List<LauncherApp>> = emptyMap(),
    val noteTasks: List<NoteTask> = DefaultCatalog.defaultNoteTasks,
    val switcherCards: List<SwitcherCard> = DefaultCatalog.defaultSwitcherCards,
    val controlCenter: ControlCenterState = ControlCenterState(),
    val activeOverlay: ActiveOverlay = ActiveOverlay.NONE,
    val activeMiniApp: ActiveMiniApp = ActiveMiniApp.NONE,
    val selectedApp: LauncherApp? = null,
    val selectedWidget: WidgetItem? = null,
    val expandedCategory: AppCategory? = null,
    val searchQuery: String = "",
    val selectedIndexLetter: String? = null,
    val isEditMode: Boolean = false,
    val swapSourceAppId: String? = null,
    val swapSourceWidgetId: String? = null,
    val wallpaper: WallpaperOption = WallpaperOption.AURORA_WAVE,
    val batteryPercent: Int = 100,
    val timeInfo: LauncherTimeInfo = LauncherTimeInfo(),
    val activeTrackIndex: Int = 0,
    val toastMessage: String? = null,
    val useDemoClock: Boolean = false
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LauncherRepository(application)

    private val _installedApps = MutableStateFlow<List<LauncherApp>>(emptyList())
    private val _overlay = MutableStateFlow(ActiveOverlay.NONE)
    private val _miniApp = MutableStateFlow(ActiveMiniApp.NONE)
    private val _selectedApp = MutableStateFlow<LauncherApp?>(null)
    private val _selectedWidget = MutableStateFlow<WidgetItem?>(null)
    private val _expandedCategory = MutableStateFlow<AppCategory?>(null)
    private val _searchQuery = MutableStateFlow("")
    private val _selectedIndexLetter = MutableStateFlow<String?>(null)
    private val _isEditMode = MutableStateFlow(false)
    private val _swapSourceAppId = MutableStateFlow<String?>(null)
    private val _swapSourceWidgetId = MutableStateFlow<String?>(null)
    private val _wallpaper = MutableStateFlow(WallpaperOption.AURORA_WAVE)
    private val _battery = MutableStateFlow(100)
    private val _timeInfo = MutableStateFlow(currentTimeInfo())
    private val _switcherCards = MutableStateFlow(DefaultCatalog.defaultSwitcherCards)
    private val _controlCenter = MutableStateFlow(
        ControlCenterState(volume = repository.readMediaVolume())
    )
    private val _activeTrackIndex = MutableStateFlow(0)
    private val _toastMessage = MutableStateFlow<String?>(null)

    private val _brightnessRequest = MutableStateFlow<Float?>(null)
    val brightnessRequest: StateFlow<Float?> = _brightnessRequest.asStateFlow()

    val uiState: StateFlow<LauncherUiState> = combine(
        combine(
            repository.widgetsFlow,
            repository.appLayoutsFlow,
            repository.noteTasksFlow,
            _installedApps
        ) { widgets, layouts, tasks, installed ->
            Quad(widgets, layouts, tasks, installed)
        },
        combine(
            _overlay,
            _miniApp,
            _selectedApp,
            _selectedWidget,
            _expandedCategory
        ) { overlay, mini, app, widget, cat ->
            Quint(overlay, mini, app, widget, cat)
        },
        combine(
            _searchQuery,
            _selectedIndexLetter,
            _isEditMode,
            _swapSourceAppId,
            _swapSourceWidgetId
        ) { query, letter, edit, swapApp, swapWidget ->
            Quint(query, letter, edit, swapApp, swapWidget)
        },
        combine(
            _wallpaper,
            _battery,
            _timeInfo,
            _switcherCards,
            _controlCenter
        ) { wp, bat, time, cards, cc ->
            Quint(wp, bat, time, cards, cc)
        },
        combine(_activeTrackIndex, _toastMessage) { track, toast -> track to toast }
    ) { data, nav, edit, env, misc ->
        val (widgets, layouts, tasks, installed) = data
        val (overlay, mini, selApp, selWidget, expCat) = nav
        val (query, letter, isEdit, swapApp, swapWidget) = edit
        val (wp, bat, time, cards, cc) = env
        val (trackIdx, toast) = misc

        val mergedApps = (DefaultCatalog.defaultApps + installed).map { app ->
            val saved = layouts[app.id]
            if (saved != null) {
                app.copy(
                    homePage = saved.homePage,
                    homeOrder = saved.homeOrder,
                    dockOrder = saved.dockOrder
                )
            } else {
                app
            }
        }

        val dock = mergedApps.filter { it.dockOrder >= 0 }.sortedBy { it.dockOrder }
        val pages = mergedApps
            .filter { it.homePage >= 0 && it.dockOrder < 0 }
            .groupBy { it.homePage }
            .mapValues { (_, list) -> list.sortedBy { it.homeOrder } }

        LauncherUiState(
            widgets = widgets.ifEmpty { DefaultCatalog.defaultWidgets },
            allApps = mergedApps,
            dockApps = dock,
            pageApps = pages,
            noteTasks = tasks,
            switcherCards = cards,
            controlCenter = cc,
            activeOverlay = overlay,
            activeMiniApp = mini,
            selectedApp = selApp,
            selectedWidget = selWidget,
            expandedCategory = expCat,
            searchQuery = query,
            selectedIndexLetter = letter,
            isEditMode = isEdit,
            swapSourceAppId = swapApp,
            swapSourceWidgetId = swapWidget,
            wallpaper = wp,
            batteryPercent = bat,
            timeInfo = time,
            activeTrackIndex = trackIdx,
            toastMessage = toast
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LauncherUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _battery.value = repository.readBatteryPercent()
            _installedApps.value = repository.loadInstalledApps()
        }
        viewModelScope.launch {
            while (true) {
                _timeInfo.value = currentTimeInfo()
                _battery.value = repository.readBatteryPercent()
                delay(1000L)
            }
        }
    }

    private fun currentTimeInfo(): LauncherTimeInfo {
        val now = Calendar.getInstance()
        val date: Date = now.time
        return LauncherTimeInfo(
            clockText = SimpleDateFormat("h:mm", Locale.getDefault()).format(date),
            dateShort = SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(date),
            weekdayShort = SimpleDateFormat("EEE", Locale.getDefault()).format(date),
            dayOfMonth = SimpleDateFormat("d", Locale.getDefault()).format(date),
            hour = now.get(Calendar.HOUR),
            minute = now.get(Calendar.MINUTE),
            second = now.get(Calendar.SECOND)
        )
    }

    fun openOverlay(overlay: ActiveOverlay) {
        _isEditMode.value = false
        _swapSourceAppId.value = null
        _swapSourceWidgetId.value = null
        _expandedCategory.value = null
        _selectedIndexLetter.value = null
        _overlay.value = overlay
    }

    fun closeOverlays() {
        _overlay.value = ActiveOverlay.NONE
        _expandedCategory.value = null
        _selectedIndexLetter.value = null
        _searchQuery.value = ""
    }

    fun closeMiniApp() {
        _miniApp.value = ActiveMiniApp.NONE
        _selectedApp.value = null
        _selectedWidget.value = null
    }

    fun toggleEditMode(enabled: Boolean? = null) {
        val next = enabled ?: !_isEditMode.value
        _isEditMode.value = next
        if (!next) {
            _swapSourceAppId.value = null
            _swapSourceWidgetId.value = null
        }
    }

    fun updateSearchQuery(q: String) {
        _searchQuery.value = q
        if (q.isNotBlank()) _selectedIndexLetter.value = null
    }

    fun selectIndexLetter(letter: String?) {
        _selectedIndexLetter.value = if (_selectedIndexLetter.value == letter) null else letter
    }

    fun expandCategory(category: AppCategory?) {
        _expandedCategory.value = category
    }

    fun onAppClick(app: LauncherApp) {
        if (_isEditMode.value) {
            handleAppSwap(app)
            return
        }
        if (app.iconStyle == IconStyle.APP_LIBRARY) {
            openOverlay(ActiveOverlay.APP_LIBRARY)
            return
        }
        if (app.packageName != null) {
            val ok = repository.launchExternalPackage(app.packageName)
            if (!ok) showToast("Unable to launch ${app.label}")
            return
        }
        _overlay.value = ActiveOverlay.NONE
        _expandedCategory.value = null
        _selectedApp.value = app
        _miniApp.value = when (app.iconStyle) {
            IconStyle.SETTINGS -> ActiveMiniApp.SETTINGS
            IconStyle.NOTES -> ActiveMiniApp.NOTES
            IconStyle.SAFARI -> ActiveMiniApp.SAFARI
            IconStyle.PHOTOS, IconStyle.GARAGE_PHOTO -> ActiveMiniApp.PHOTOS
            IconStyle.CALENDAR_29, IconStyle.CALENDAR_ALT -> ActiveMiniApp.CALENDAR
            IconStyle.REMINDERS -> ActiveMiniApp.REMINDERS
            IconStyle.CALCULATOR -> ActiveMiniApp.CALCULATOR
            IconStyle.CLOCK -> ActiveMiniApp.CLOCK
            IconStyle.FILES -> ActiveMiniApp.FILES
            IconStyle.MESSAGES, IconStyle.WHATSAPP, IconStyle.TELEGRAM, IconStyle.FACETIME -> ActiveMiniApp.MESSAGES
            IconStyle.MUSIC, IconStyle.SPOTIFY, IconStyle.PODCASTS -> ActiveMiniApp.MUSIC
            IconStyle.APP_STORE, IconStyle.PLAY_STORE -> ActiveMiniApp.WIDGET_PICKER
            IconStyle.CAMERA -> {
                if (!repository.openSystemSettings("android.media.action.STILL_IMAGE_CAMERA")) {
                    ActiveMiniApp.APP_INFO
                } else {
                    ActiveMiniApp.NONE
                }
            }
            else -> ActiveMiniApp.APP_INFO
        }
    }

    fun onAppLongPress(app: LauncherApp) {
        if (app.iconStyle != IconStyle.APP_LIBRARY) {
            _isEditMode.value = true
        }
    }

    private fun handleAppSwap(target: LauncherApp) {
        if (target.iconStyle == IconStyle.APP_LIBRARY) return
        val srcId = _swapSourceAppId.value
        if (srcId == null) {
            _swapSourceAppId.value = target.id
            showToast("Tap another icon to swap with ${target.label}")
            return
        }
        if (srcId == target.id) {
            _swapSourceAppId.value = null
            return
        }
        val current = uiState.value.allApps
        val src = current.find { it.id == srcId } ?: run {
            _swapSourceAppId.value = null
            return
        }
        viewModelScope.launch {
            repository.saveAppLayouts(
                listOf(
                    HomeAppLayoutEntity(src.id, target.homePage, target.homeOrder, target.dockOrder),
                    HomeAppLayoutEntity(target.id, src.homePage, src.homeOrder, src.dockOrder)
                )
            )
            _swapSourceAppId.value = null
            showToast("Swapped ${src.label} and ${target.label}")
        }
    }

    fun removeAppFromHome(app: LauncherApp) {
        if (app.iconStyle == IconStyle.APP_LIBRARY) return
        viewModelScope.launch {
            repository.saveAppLayout(HomeAppLayoutEntity(app.id, homePage = -1, homeOrder = 999, dockOrder = -1))
            showToast("Moved ${app.label} to App Library")
        }
    }

    fun addAppToHome(app: LauncherApp, page: Int = 0) {
        val currentPageApps = uiState.value.pageApps[page].orEmpty()
        val nextOrder = (currentPageApps.maxOfOrNull { it.homeOrder } ?: -1) + 1
        viewModelScope.launch {
            repository.saveAppLayout(HomeAppLayoutEntity(app.id, homePage = page, homeOrder = nextOrder, dockOrder = -1))
            showToast("Added ${app.label} to Home Screen")
        }
    }

    fun onWidgetClick(widget: WidgetItem) {
        if (_isEditMode.value) {
            handleWidgetSwapOrEdit(widget)
            return
        }
        when (widget.type) {
            WidgetType.PHOTOS -> {
                val nextIndex = (widget.photoIndex + 1) % 3
                val labels = listOf("Alpine Lake", "Coastal Cliff", "Twilight Valley")
                viewModelScope.launch {
                    repository.saveWidget(widget.copy(photoIndex = nextIndex, subtitle = labels[nextIndex]))
                }
            }
            WidgetType.WEATHER -> {
                _selectedWidget.value = widget
                _miniApp.value = ActiveMiniApp.WEATHER
            }
            WidgetType.CALENDAR -> _miniApp.value = ActiveMiniApp.CALENDAR
            WidgetType.ANALOG_CLOCK -> _miniApp.value = ActiveMiniApp.CLOCK
            WidgetType.QUICK_NOTES -> _miniApp.value = ActiveMiniApp.NOTES
            WidgetType.REMINDERS -> _miniApp.value = ActiveMiniApp.REMINDERS
            WidgetType.BATTERY -> {
                _selectedWidget.value = widget
                _miniApp.value = ActiveMiniApp.WIDGET_EDITOR
            }
        }
    }

    fun onWidgetLongPress(widget: WidgetItem) {
        _isEditMode.value = true
        _selectedWidget.value = widget
        _miniApp.value = ActiveMiniApp.WIDGET_EDITOR
    }

    private fun handleWidgetSwapOrEdit(target: WidgetItem) {
        val srcId = _swapSourceWidgetId.value
        if (srcId == null) {
            _selectedWidget.value = target
            _miniApp.value = ActiveMiniApp.WIDGET_EDITOR
            return
        }
        if (srcId == target.id) {
            _swapSourceWidgetId.value = null
            return
        }
        val list = uiState.value.widgets.toMutableList()
        val i = list.indexOfFirst { it.id == srcId }
        val j = list.indexOfFirst { it.id == target.id }
        if (i >= 0 && j >= 0) {
            val tmp = list[i]
            list[i] = list[j]
            list[j] = tmp
            viewModelScope.launch { repository.saveWidgets(list) }
        }
        _swapSourceWidgetId.value = null
    }

    fun openWidgetPicker() {
        _miniApp.value = ActiveMiniApp.WIDGET_PICKER
    }

    fun addWidget(type: WidgetType) {
        val current = uiState.value.widgets
        val id = "w_${UUID.randomUUID().toString().take(6)}"
        val newWidget = when (type) {
            WidgetType.ANALOG_CLOCK -> WidgetItem(id, type, current.size, "Clock", "Local Time", "")
            WidgetType.WEATHER -> WidgetItem(id, type, current.size, "Islamabad", "Mostly Sunny", "24°|H:32° L:18°")
            WidgetType.CALENDAR -> WidgetItem(id, type, current.size, uiState.value.timeInfo.weekdayShort, "No more events today", uiState.value.timeInfo.dayOfMonth)
            WidgetType.PHOTOS -> WidgetItem(id, type, current.size, "Featured", "Alpine Lake", "", photoIndex = 0)
            WidgetType.BATTERY -> WidgetItem(id, type, current.size, "Battery", "PadHome Tablet", "${uiState.value.batteryPercent}%")
            WidgetType.QUICK_NOTES -> WidgetItem(id, type, current.size, "Ideas", "Pinned Note", "")
            WidgetType.REMINDERS -> WidgetItem(id, type, current.size, "Reminders", "Today", "3 items")
        }
        viewModelScope.launch {
            repository.saveWidget(newWidget)
            _miniApp.value = ActiveMiniApp.NONE
            showToast("Added ${type.displayName} widget")
        }
    }

    fun updateWidget(widget: WidgetItem) {
        viewModelScope.launch {
            repository.saveWidget(widget)
            _miniApp.value = ActiveMiniApp.NONE
            _selectedWidget.value = null
            showToast("Updated ${widget.type.displayName} widget")
        }
    }

    fun removeWidget(id: String) {
        if (uiState.value.widgets.size <= 1) {
            showToast("Keep at least one widget on Home")
            return
        }
        viewModelScope.launch {
            repository.deleteWidget(id)
            _miniApp.value = ActiveMiniApp.NONE
            _selectedWidget.value = null
        }
    }

    fun cycleWallpaper(option: WallpaperOption) {
        _wallpaper.value = option
    }

    fun resetLauncherLayout() {
        viewModelScope.launch {
            repository.resetDefaults()
            _wallpaper.value = WallpaperOption.AURORA_WAVE
            _switcherCards.value = DefaultCatalog.defaultSwitcherCards
            _isEditMode.value = false
            showToast("Restored default tablet layout")
        }
    }

    fun openDefaultLauncherPicker() {
        if (!repository.openDefaultLauncherSettings()) {
            showToast("Open Android Settings → Apps → Default apps → Home app")
        }
    }

    // Notes checklist actions
    fun toggleNoteTask(task: NoteTask) {
        viewModelScope.launch { repository.toggleNoteTask(task) }
    }

    fun addNoteTask(text: String) {
        viewModelScope.launch { repository.addNoteTask(text) }
    }

    fun deleteNoteTask(id: Long) {
        viewModelScope.launch { repository.deleteNoteTask(id) }
    }

    // Control Center actions
    fun toggleAirplane() {
        _controlCenter.update {
            val next = !it.airplaneMode
            it.copy(
                airplaneMode = next,
                wifiEnabled = if (next) false else true,
                cellularData = if (next) false else true
            )
        }
    }

    fun toggleCellular() = _controlCenter.update { it.copy(cellularData = !it.cellularData, airplaneMode = false) }
    fun toggleWifi() = _controlCenter.update { it.copy(wifiEnabled = !it.wifiEnabled, airplaneMode = false) }
    fun toggleBluetooth() = _controlCenter.update { it.copy(bluetoothEnabled = !it.bluetoothEnabled) }

    fun toggleRotationLock() {
        _controlCenter.update { it.copy(rotationLocked = !it.rotationLocked) }
    }

    fun toggleMirroring() {
        _controlCenter.update { it.copy(screenMirroring = !it.screenMirroring) }
        showToast(if (_controlCenter.value.screenMirroring) "Screen Mirroring active" else "Screen Mirroring off")
    }

    fun toggleSilent() = _controlCenter.update { it.copy(silentMode = !it.silentMode) }

    fun toggleFlashlight() {
        val next = !_controlCenter.value.flashlightOn
        val hwOk = repository.toggleTorch(next)
        _controlCenter.update { it.copy(flashlightOn = next) }
        if (!hwOk && next) showToast("Flashlight toggled")
    }

    fun setBrightness(fraction: Float) {
        val clamped = fraction.coerceIn(0.08f, 1f)
        _controlCenter.update { it.copy(brightness = clamped) }
        _brightnessRequest.value = clamped
    }

    fun setVolume(fraction: Float) {
        val clamped = fraction.coerceIn(0f, 1f)
        _controlCenter.update { it.copy(volume = clamped) }
        repository.setMediaVolume(clamped)
    }

    fun togglePlayPause() {
        val track = DefaultCatalog.sampleTracks[_activeTrackIndex.value]
        _controlCenter.update {
            val nowPlaying = !it.isPlaying
            it.copy(
                isPlaying = nowPlaying,
                trackTitle = if (nowPlaying) track.first else "Not Playing",
                trackArtist = if (nowPlaying) track.second else ""
            )
        }
    }

    fun skipTrack(forward: Boolean) {
        val count = DefaultCatalog.sampleTracks.size
        val nextIdx = (_activeTrackIndex.value + if (forward) 1 else -1 + count) % count
        _activeTrackIndex.value = nextIdx
        val track = DefaultCatalog.sampleTracks[nextIdx]
        _controlCenter.update {
            it.copy(
                isPlaying = true,
                trackTitle = track.first,
                trackArtist = track.second
            )
        }
    }

    fun openCameraFromControlCenter() {
        closeOverlays()
        if (!repository.openSystemSettings("android.media.action.STILL_IMAGE_CAMERA")) {
            _miniApp.value = ActiveMiniApp.APP_INFO
            _selectedApp.value = DefaultCatalog.defaultApps.first { it.id == "camera" }
        }
    }

    fun openWifiSettings() {
        repository.openSystemSettings(Settings.ACTION_WIFI_SETTINGS)
    }

    // App Switcher actions
    fun dismissSwitcherCard(id: String) {
        _switcherCards.update { list -> list.filterNot { it.id == id } }
    }

    fun closeAllSwitcherCards() {
        _switcherCards.value = emptyList()
        showToast("All recent apps closed")
    }

    fun restoreSwitcherCards() {
        _switcherCards.value = DefaultCatalog.defaultSwitcherCards
    }

    fun openSwitcherCard(card: SwitcherCard) {
        closeOverlays()
        when (card.type) {
            com.example.data.SwitcherCardType.SAFARI -> _miniApp.value = ActiveMiniApp.SAFARI
            com.example.data.SwitcherCardType.NOTES -> _miniApp.value = ActiveMiniApp.NOTES
            com.example.data.SwitcherCardType.PHOTOS -> _miniApp.value = ActiveMiniApp.PHOTOS
        }
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun clearToast() {
        _toastMessage.value = null
    }
}

private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
private data class Quint<A, B, C, D, E>(val a: A, val b: B, val c: C, val d: D, val e: E)
