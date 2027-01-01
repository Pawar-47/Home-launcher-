package com.example.data

object DefaultCatalog {

    val defaultWidgets: List<WidgetItem> = listOf(
        WidgetItem(
            id = "w_clock",
            type = WidgetType.ANALOG_CLOCK,
            sortOrder = 0,
            title = "Clock",
            subtitle = "Local Time",
            meta = ""
        ),
        WidgetItem(
            id = "w_weather",
            type = WidgetType.WEATHER,
            sortOrder = 1,
            title = "Islamabad",
            subtitle = "Mostly Sunny",
            meta = "24°|H:32° L:18°"
        ),
        WidgetItem(
            id = "w_calendar",
            type = WidgetType.CALENDAR,
            sortOrder = 2,
            title = "Tue",
            subtitle = "No more events today",
            meta = "29"
        ),
        WidgetItem(
            id = "w_photos",
            type = WidgetType.PHOTOS,
            sortOrder = 3,
            title = "Featured",
            subtitle = "Alpine Lake",
            meta = "",
            photoIndex = 0
        )
    )

    val defaultNoteTasks: List<NoteTask> = listOf(
        NoteTask(id = 1, text = "Build amazing UI", isDone = false),
        NoteTask(id = 2, text = "Optimize performance", isDone = false),
        NoteTask(id = 3, text = "Launch soon", isDone = false)
    )

    val defaultSwitcherCards: List<SwitcherCard> = listOf(
        SwitcherCard("sw_browser", "Browser", IconStyle.SAFARI, SwitcherCardType.SAFARI),
        SwitcherCard("sw_notepad", "Notepad", IconStyle.NOTES, SwitcherCardType.NOTES),
        SwitcherCard("sw_gallery", "Gallery", IconStyle.PHOTOS, SwitcherCardType.PHOTOS)
    )

    // Exact 21 requested apps arranged across Home Page 0 (6x2), Dock (6), and Home Page 1
    val defaultApps: List<LauncherApp> = listOf(
        // Home Screen Page 0 — Row 1 (6 apps)
        LauncherApp("camera", "Camera", IconStyle.CAMERA, AppCategory.CREATIVITY, homePage = 0, homeOrder = 0),
        LauncherApp("files", "Files", IconStyle.FILES, AppCategory.PRODUCTIVITY, homePage = 0, homeOrder = 1),
        LauncherApp("calendar", "Calendar", IconStyle.CALENDAR_29, AppCategory.PRODUCTIVITY, homePage = 0, homeOrder = 2),
        LauncherApp("clock", "Clock", IconStyle.CLOCK, AppCategory.UTILITIES, homePage = 0, homeOrder = 3),
        LauncherApp("calculator", "Calculator", IconStyle.CALCULATOR, AppCategory.UTILITIES, homePage = 0, homeOrder = 4),
        LauncherApp("chatgpt", "ChatGPT", IconStyle.CHATGPT, AppCategory.PRODUCTIVITY, homePage = 0, homeOrder = 5),

        // Home Screen Page 0 — Row 2 (6 apps)
        LauncherApp("play_store", "Play Store", IconStyle.PLAY_STORE, AppCategory.SUGGESTIONS, homePage = 0, homeOrder = 6),
        LauncherApp("google", "Google", IconStyle.GOOGLE, AppCategory.SUGGESTIONS, homePage = 0, homeOrder = 7),
        LauncherApp("firefox", "Firefox", IconStyle.FIREFOX, AppCategory.UTILITIES, homePage = 0, homeOrder = 8),
        LauncherApp("flip_diving", "Flip Diving", IconStyle.FLIP_DIVING, AppCategory.GAMES, homePage = 0, homeOrder = 9),
        LauncherApp("play_games", "Play Games", IconStyle.PLAY_GAMES, AppCategory.GAMES, homePage = 0, homeOrder = 10),
        LauncherApp("settings", "Settings", IconStyle.SETTINGS, AppCategory.UTILITIES, homePage = 0, homeOrder = 11),

        // Floating Frosted Dock (5 main apps + App Library button, exact match to screenshot)
        LauncherApp("messages", "Messages", IconStyle.MESSAGES, AppCategory.SUGGESTIONS, dockOrder = 0),
        LauncherApp("browser", "Browser", IconStyle.SAFARI, AppCategory.SUGGESTIONS, dockOrder = 1),
        LauncherApp("notepad", "Notepad", IconStyle.NOTES, AppCategory.PRODUCTIVITY, dockOrder = 2),
        LauncherApp("gallery", "Gallery", IconStyle.PHOTOS, AppCategory.CREATIVITY, dockOrder = 3),
        LauncherApp("music", "Music", IconStyle.MUSIC, AppCategory.ENTERTAINMENT, dockOrder = 4),
        LauncherApp("app_library_btn", "Library", IconStyle.APP_LIBRARY, AppCategory.SUGGESTIONS, dockOrder = 5),

        // Home Screen Page 1 — Remaining 4 requested apps
        LauncherApp("whatsapp", "WhatsApp", IconStyle.WHATSAPP, AppCategory.SOCIAL, homePage = 1, homeOrder = 0),
        LauncherApp("youtube", "YouTube", IconStyle.YOUTUBE, AppCategory.ENTERTAINMENT, homePage = 1, homeOrder = 1),
        LauncherApp("recorder", "Recorder", IconStyle.RECORDER, AppCategory.CREATIVITY, homePage = 1, homeOrder = 2),
        LauncherApp("fx", "FX", IconStyle.FX, AppCategory.OTHER, homePage = 1, homeOrder = 3)
    )

    // 4x2 App Library category folders composed cleanly from the 21 requested apps
    val libraryFolderIds: Map<AppCategory, List<String>> = linkedMapOf(
        AppCategory.SUGGESTIONS to listOf("messages", "play_store", "browser", "google"),
        AppCategory.PRODUCTIVITY to listOf("files", "notepad", "calendar", "chatgpt"),
        AppCategory.CREATIVITY to listOf("gallery", "camera", "recorder", "fx"),
        AppCategory.ENTERTAINMENT to listOf("youtube", "music", "play_games", "flip_diving"),
        AppCategory.SOCIAL to listOf("whatsapp", "messages", "google", "firefox"),
        AppCategory.UTILITIES to listOf("settings", "clock", "calculator", "files"),
        AppCategory.GAMES to listOf("flip_diving", "play_games", "play_store", "fx"),
        AppCategory.OTHER to listOf("browser", "firefox", "recorder", "notepad")
    )

    val weatherPresets: List<Triple<String, String, String>> = listOf(
        Triple("Islamabad", "Mostly Sunny", "24°|H:32° L:18°"),
        Triple("San Francisco", "Partly Cloudy", "18°|H:21° L:12°"),
        Triple("Tokyo", "Clear Sky", "22°|H:25° L:15°"),
        Triple("London", "Light Breeze", "16°|H:19° L:11°"),
        Triple("Dubai", "Sunny", "34°|H:38° L:26°")
    )

    val sampleTracks: List<Pair<String, String>> = listOf(
        "Horizon Glow" to "Pad Studio",
        "Alpine Morning" to "Calm Waves",
        "Midnight Drive" to "Neon Coast"
    )
}
