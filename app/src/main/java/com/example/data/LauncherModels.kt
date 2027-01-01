package com.example.data

import android.graphics.drawable.Drawable
import androidx.compose.runtime.Immutable

enum class AppCategory(val displayName: String) {
    SUGGESTIONS("Suggestions"),
    PRODUCTIVITY("Productivity"),
    CREATIVITY("Creativity"),
    ENTERTAINMENT("Entertainment"),
    SOCIAL("Social"),
    UTILITIES("Utilities"),
    GAMES("Games"),
    OTHER("Other")
}

enum class IconStyle {
    FACETIME,
    FILES,
    REMINDERS,
    MAPS,
    HOME,
    CAMERA,
    APP_STORE,
    BOOKS,
    PODCASTS,
    TV,
    NEWS,
    SETTINGS,
    MESSAGES,
    SAFARI,
    MAIL,
    PHOTOS,
    MUSIC,
    APP_LIBRARY,
    GMAIL,
    NOTES,
    CALENDAR_ALT,
    CALENDAR_29,
    IMOVIE,
    PROCREATE,
    YOUTUBE,
    NETFLIX,
    DISNEY_PLUS,
    SPOTIFY,
    INSTAGRAM,
    WHATSAPP,
    TELEGRAM,
    X_SOCIAL,
    CLOCK,
    CALCULATOR,
    CHATGPT,
    FIREFOX,
    FLIP_DIVING,
    FX,
    GOOGLE,
    PLAY_GAMES,
    PLAY_STORE,
    RECORDER,
    GAME_RACING,
    GAME_ADVENTURE,
    GAME_RUNNER,
    GAME_ARCADE,
    GARAGE_PHOTO,
    COMPASS,
    ANDROID_APP
}

@Immutable
data class LauncherApp(
    val id: String,
    val label: String,
    val iconStyle: IconStyle,
    val category: AppCategory,
    val packageName: String? = null,
    val linkedPackage: String? = null,
    val resolvedAppLabel: String? = null,
    val isLinkedToDeviceApp: Boolean = false,
    val drawableIcon: Drawable? = null,
    val homePage: Int = -1,
    val homeOrder: Int = 999,
    val dockOrder: Int = -1
)

enum class WidgetType(val displayName: String, val description: String) {
    ANALOG_CLOCK("Clock", "Analog dial & world time"),
    WEATHER("Weather", "Forecast & temperature"),
    CALENDAR("Calendar", "Date, agenda & month"),
    PHOTOS("Photos", "Featured scenic gallery"),
    BATTERY("Battery", "Power & device status"),
    QUICK_NOTES("Notes", "Pinned ideas checklist"),
    REMINDERS("Reminders", "Today's quick tasks")
}

enum class WidgetSize(val shortLabel: String, val colSpan: Int, val rowUnits: Int) {
    SMALL("S", 1, 1),
    MEDIUM("M", 2, 1),
    LARGE("L", 2, 2);

    fun next(): WidgetSize = when (this) {
        SMALL -> MEDIUM
        MEDIUM -> LARGE
        LARGE -> SMALL
    }
}

@Immutable
data class WidgetItem(
    val id: String,
    val type: WidgetType,
    val sortOrder: Int,
    val title: String,
    val subtitle: String,
    val meta: String,
    val photoIndex: Int = 0,
    val size: WidgetSize = WidgetSize.SMALL
)

@Immutable
data class NoteTask(
    val id: Long = 0,
    val text: String,
    val isDone: Boolean
)

enum class SwitcherCardType {
    SAFARI,
    NOTES,
    PHOTOS
}

@Immutable
data class SwitcherCard(
    val id: String,
    val title: String,
    val iconStyle: IconStyle,
    val type: SwitcherCardType
)

@Immutable
data class ControlCenterState(
    val airplaneMode: Boolean = false,
    val cellularData: Boolean = true,
    val wifiEnabled: Boolean = true,
    val bluetoothEnabled: Boolean = true,
    val isPlaying: Boolean = false,
    val trackTitle: String = "Not Playing",
    val trackArtist: String = "",
    val brightness: Float = 0.72f,
    val volume: Float = 0.45f,
    val rotationLocked: Boolean = false,
    val screenMirroring: Boolean = false,
    val silentMode: Boolean = false,
    val flashlightOn: Boolean = false
)

enum class ActiveOverlay {
    NONE,
    APP_LIBRARY,
    CONTROL_CENTER,
    APP_SWITCHER
}

enum class WallpaperOption(val label: String) {
    AURORA_WAVE("Aurora Waves"),
    ALPINE_LAKE("Alpine Lake"),
    COASTAL_CLIFF("Coastal Cliff"),
    TWILIGHT_VALLEY("Twilight Valley")
}

enum class ActiveMiniApp {
    NONE,
    SETTINGS,
    NOTES,
    SAFARI,
    PHOTOS,
    CALENDAR,
    WEATHER,
    REMINDERS,
    CALCULATOR,
    CLOCK,
    FILES,
    MESSAGES,
    MUSIC,
    WIDGET_PICKER,
    WIDGET_EDITOR,
    APP_LINK_PICKER,
    APP_NOT_INSTALLED,
    APP_INFO
}
