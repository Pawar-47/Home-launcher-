package com.example.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.AlarmClock
import android.provider.MediaStore
import android.provider.Settings

data class ResolvedAppTarget(
    val packageName: String?,
    val resolvedLabel: String?,
    val isInstalled: Boolean,
    val playStorePackage: String?
)

/**
 * Resolves curated launcher icon IDs to actual installed Android apps using:
 * 1) User-configured manual package link (if set)
 * 2) Curated list of known package names per app
 * 3) Standard Android category/action intent resolution
 * 4) Fuzzy label match against all installed launchable apps
 */
object AppPackageResolver {

    // Known Android package candidates ordered by popularity
    private val knownPackages: Map<String, List<String>> = mapOf(
        "browser" to listOf(
            "com.android.chrome",
            "com.sec.android.app.sbrowser",
            "com.brave.browser",
            "com.microsoft.emmx",
            "com.opera.browser",
            "org.mozilla.firefox"
        ),
        "calculator" to listOf(
            "com.google.android.calculator",
            "com.sec.android.app.popupcalculator",
            "com.android.calculator2",
            "com.miui.calculator",
            "com.oneplus.calculator"
        ),
        "calendar" to listOf(
            "com.google.android.calendar",
            "com.samsung.android.calendar",
            "com.android.calendar"
        ),
        "camera" to listOf(
            "com.google.android.GoogleCamera",
            "com.sec.android.app.camera",
            "com.android.camera",
            "com.android.camera2",
            "com.oneplus.camera"
        ),
        "chatgpt" to listOf("com.openai.chatgpt"),
        "clock" to listOf(
            "com.google.android.deskclock",
            "com.sec.android.app.clockpackage",
            "com.android.deskclock"
        ),
        "files" to listOf(
            "com.google.android.apps.nbu.files",
            "com.sec.android.app.myfiles",
            "com.google.android.documentsui",
            "com.android.documentsui"
        ),
        "firefox" to listOf("org.mozilla.firefox", "org.mozilla.firefox_beta"),
        "flip_diving" to listOf("com.motionvolt.flipdiving"),
        "fx" to listOf("nextapp.fx", "nextapp.fx.rr"),
        "gallery" to listOf(
            "com.google.android.apps.photos",
            "com.sec.android.gallery3d",
            "com.android.gallery3d",
            "com.miui.gallery",
            "com.oneplus.gallery"
        ),
        "google" to listOf("com.google.android.googlequicksearchbox"),
        "messages" to listOf(
            "com.google.android.apps.messaging",
            "com.samsung.android.messaging",
            "com.android.mms"
        ),
        "music" to listOf(
            "com.google.android.apps.youtube.music",
            "com.spotify.music",
            "com.sec.android.app.music",
            "com.apple.android.music"
        ),
        "notepad" to listOf(
            "com.google.android.keep",
            "com.samsung.android.app.notes",
            "com.microsoft.office.onenote",
            "com.socialnmobile.dictapps.notepad.color.note",
            "com.miui.notes"
        ),
        "play_games" to listOf("com.google.android.play.games"),
        "play_store" to listOf("com.android.vending"),
        "recorder" to listOf(
            "com.google.android.apps.recorder",
            "com.sec.android.app.voicenote",
            "com.android.soundrecorder",
            "com.media.bestrecorder.audiorecorder"
        ),
        "settings" to listOf("com.android.settings"),
        "whatsapp" to listOf("com.whatsapp", "com.whatsapp.w4b"),
        "youtube" to listOf("com.google.android.youtube")
    )

    private val fuzzyKeywords: Map<String, List<String>> = mapOf(
        "browser" to listOf("chrome", "browser", "internet", "samsung internet", "brave", "edge"),
        "calculator" to listOf("calculator", "calc"),
        "calendar" to listOf("calendar"),
        "camera" to listOf("camera"),
        "chatgpt" to listOf("chatgpt"),
        "clock" to listOf("clock", "alarm"),
        "files" to listOf("files", "my files", "file manager"),
        "firefox" to listOf("firefox"),
        "flip_diving" to listOf("flip diving"),
        "fx" to listOf("fx file", "fx "),
        "gallery" to listOf("gallery", "photos"),
        "google" to listOf("google"),
        "messages" to listOf("messages", "messaging", "sms"),
        "music" to listOf("yt music", "music", "spotify"),
        "notepad" to listOf("keep notes", "notes", "notepad", "samsung notes", "colornote"),
        "play_games" to listOf("play games"),
        "play_store" to listOf("play store"),
        "recorder" to listOf("recorder", "voice recorder", "sound recorder"),
        "settings" to listOf("settings"),
        "whatsapp" to listOf("whatsapp"),
        "youtube" to listOf("youtube")
    )

    fun resolve(
        context: Context,
        app: LauncherApp,
        installedApps: List<LauncherApp>
    ): ResolvedAppTarget {
        val pm = context.packageManager

        // 1. Explicit user-linked package or external app package
        val explicitPkg = app.linkedPackage ?: app.packageName
        if (!explicitPkg.isNullOrBlank() && isLaunchable(pm, explicitPkg)) {
            val label = installedApps.find { it.packageName == explicitPkg }?.label ?: loadAppLabel(pm, explicitPkg)
            return ResolvedAppTarget(explicitPkg, label, true, knownPackages[app.id]?.firstOrNull())
        }

        // 2. Curated known package candidates
        val candidates = knownPackages[app.id].orEmpty()
        for (pkg in candidates) {
            if (isLaunchable(pm, pkg)) {
                val label = installedApps.find { it.packageName == pkg }?.label ?: loadAppLabel(pm, pkg)
                return ResolvedAppTarget(pkg, label, true, candidates.firstOrNull())
            }
        }

        // 3. System intent resolution fallback
        val intentPkg = resolveViaSystemIntent(pm, app.id)
        if (intentPkg != null && isLaunchable(pm, intentPkg)) {
            val label = installedApps.find { it.packageName == intentPkg }?.label ?: loadAppLabel(pm, intentPkg)
            return ResolvedAppTarget(intentPkg, label, true, candidates.firstOrNull())
        }

        // 4. Fuzzy label matching across installed launchable apps
        val keywords = fuzzyKeywords[app.id].orEmpty()
        if (keywords.isNotEmpty()) {
            val match = installedApps.firstOrNull { installed ->
                val lbl = installed.label.lowercase()
                keywords.any { kw ->
                    lbl == kw || lbl.startsWith(kw) || (kw.length >= 4 && kw in lbl)
                }
            }
            if (match?.packageName != null) {
                return ResolvedAppTarget(match.packageName, match.label, true, candidates.firstOrNull())
            }
        }

        return ResolvedAppTarget(
            packageName = null,
            resolvedLabel = null,
            isInstalled = false,
            playStorePackage = candidates.firstOrNull()
        )
    }

    fun buildFallbackSystemIntent(appId: String): Intent? = when (appId) {
        "browser" -> Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"))
        "calculator" -> Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALCULATOR)
        "calendar" -> Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALENDAR)
        "camera" -> Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
        "clock" -> Intent(AlarmClock.ACTION_SHOW_ALARMS)
        "files" -> Intent(Intent.ACTION_VIEW).apply { type = "resource/folder" }
        "gallery" -> Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_GALLERY)
        "google" -> Intent(Intent.ACTION_WEB_SEARCH)
        "messages" -> Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MESSAGING)
        "music" -> Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MUSIC)
        "recorder" -> Intent(MediaStore.Audio.Media.RECORD_SOUND_ACTION)
        "settings" -> Intent(Settings.ACTION_SETTINGS)
        else -> null
    }

    fun openPlayStoreListing(context: Context, packageName: String): Boolean {
        val market = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val web = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$packageName")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(market); true }.getOrElse {
            runCatching { context.startActivity(web); true }.getOrDefault(false)
        }
    }

    private fun resolveViaSystemIntent(pm: PackageManager, appId: String): String? {
        val probeIntent = buildFallbackSystemIntent(appId) ?: return null
        return runCatching {
            val info = pm.resolveActivity(probeIntent, PackageManager.MATCH_DEFAULT_ONLY)
            val pkg = info?.activityInfo?.packageName
            if (pkg != null && pkg != "android" && pkg != "com.android.internal.app") pkg else null
        }.getOrNull()
    }

    private fun isLaunchable(pm: PackageManager, packageName: String): Boolean {
        return runCatching {
            pm.getLaunchIntentForPackage(packageName) != null
        }.getOrDefault(false)
    }

    private fun loadAppLabel(pm: PackageManager, packageName: String): String {
        return runCatching {
            val info = pm.getApplicationInfo(packageName, 0)
            pm.getApplicationLabel(info).toString()
        }.getOrDefault(packageName)
    }
}
