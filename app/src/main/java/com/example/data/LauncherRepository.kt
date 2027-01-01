package com.example.data

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.os.BatteryManager
import android.provider.Settings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class LauncherRepository(private val context: Context) {

    private val db = LauncherDatabase.getInstance(context)
    private val widgetDao = db.widgetDao()
    private val layoutDao = db.homeAppLayoutDao()
    private val noteDao = db.noteTaskDao()

    val widgetsFlow: Flow<List<WidgetItem>> = widgetDao.observeWidgets().map { list ->
        list.map {
            WidgetItem(
                id = it.id,
                type = runCatching { WidgetType.valueOf(it.type) }.getOrDefault(WidgetType.CALENDAR),
                sortOrder = it.sortOrder,
                title = it.title,
                subtitle = it.subtitle,
                meta = it.meta,
                photoIndex = it.photoIndex,
                size = runCatching { WidgetSize.valueOf(it.size) }.getOrDefault(WidgetSize.SMALL)
            )
        }
    }

    val appLayoutsFlow: Flow<Map<String, HomeAppLayoutEntity>> = layoutDao.observeLayouts().map { list ->
        list.associateBy { it.appId }
    }

    val noteTasksFlow: Flow<List<NoteTask>> = noteDao.observeTasks().map { list ->
        list.map { NoteTask(id = it.id, text = it.text, isDone = it.isDone) }
    }

    suspend fun ensureSeeded() {
        if (widgetDao.count() == 0) {
            widgetDao.upsertAll(
                DefaultCatalog.defaultWidgets.map {
                    WidgetEntity(it.id, it.type.name, it.sortOrder, it.title, it.subtitle, it.meta, it.photoIndex, it.size.name)
                }
            )
        }
        if (layoutDao.count() == 0) {
            layoutDao.upsertAll(
                DefaultCatalog.defaultApps.map {
                    HomeAppLayoutEntity(it.id, it.homePage, it.homeOrder, it.dockOrder, it.linkedPackage)
                }
            )
        }
        if (noteDao.count() == 0) {
            noteDao.upsertAll(
                DefaultCatalog.defaultNoteTasks.map {
                    NoteTaskEntity(text = it.text, isDone = it.isDone)
                }
            )
        }
    }

    suspend fun saveWidget(widget: WidgetItem) {
        widgetDao.upsert(
            WidgetEntity(
                id = widget.id,
                type = widget.type.name,
                sortOrder = widget.sortOrder,
                title = widget.title,
                subtitle = widget.subtitle,
                meta = widget.meta,
                photoIndex = widget.photoIndex,
                size = widget.size.name
            )
        )
    }

    suspend fun saveWidgets(widgets: List<WidgetItem>) {
        widgetDao.upsertAll(
            widgets.mapIndexed { idx, it ->
                WidgetEntity(it.id, it.type.name, idx, it.title, it.subtitle, it.meta, it.photoIndex, it.size.name)
            }
        )
    }

    suspend fun deleteWidget(id: String) {
        widgetDao.deleteById(id)
    }

    suspend fun saveAppLayout(layout: HomeAppLayoutEntity) {
        layoutDao.upsert(layout)
    }

    suspend fun saveAppLayouts(layouts: List<HomeAppLayoutEntity>) {
        layoutDao.upsertAll(layouts)
    }

    suspend fun resetDefaults() {
        widgetDao.upsertAll(
            DefaultCatalog.defaultWidgets.map {
                WidgetEntity(it.id, it.type.name, it.sortOrder, it.title, it.subtitle, it.meta, it.photoIndex, it.size.name)
            }
        )
        layoutDao.upsertAll(
            DefaultCatalog.defaultApps.map {
                HomeAppLayoutEntity(it.id, it.homePage, it.homeOrder, it.dockOrder, null)
            }
        )
    }

    suspend fun toggleNoteTask(task: NoteTask) {
        noteDao.upsert(NoteTaskEntity(id = task.id, text = task.text, isDone = !task.isDone))
    }

    suspend fun addNoteTask(text: String) {
        if (text.isNotBlank()) {
            noteDao.upsert(NoteTaskEntity(text = text.trim(), isDone = false))
        }
    }

    suspend fun deleteNoteTask(id: Long) {
        noteDao.deleteById(id)
    }

    suspend fun loadInstalledApps(): List<LauncherApp> = withContext(Dispatchers.IO) {
        val pm: PackageManager = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val selfPkg = context.packageName
        runCatching {
            pm.queryIntentActivities(intent, 0)
                .filter { it.activityInfo.packageName != selfPkg }
                .distinctBy { it.activityInfo.packageName }
                .sortedBy { it.loadLabel(pm).toString().lowercase() }
                .map { resolveInfo ->
                    val pkg = resolveInfo.activityInfo.packageName
                    val label = resolveInfo.loadLabel(pm).toString()
                    LauncherApp(
                        id = "pkg_$pkg",
                        label = label,
                        iconStyle = IconStyle.ANDROID_APP,
                        category = categorizePackage(pkg, label),
                        packageName = pkg,
                        linkedPackage = pkg,
                        resolvedAppLabel = label,
                        isLinkedToDeviceApp = true,
                        drawableIcon = runCatching { resolveInfo.loadIcon(pm) }.getOrNull(),
                        homePage = -1,
                        homeOrder = 999
                    )
                }
        }.getOrDefault(emptyList())
    }

    fun resolveAppTarget(app: LauncherApp, installedApps: List<LauncherApp>): ResolvedAppTarget {
        return AppPackageResolver.resolve(context, app, installedApps)
    }

    fun launchResolvedApp(app: LauncherApp, installedApps: List<LauncherApp>): Boolean {
        val target = resolveAppTarget(app, installedApps)
        if (target.packageName != null && launchExternalPackage(target.packageName)) {
            return true
        }
        val fallbackIntent = AppPackageResolver.buildFallbackSystemIntent(app.id)
        if (fallbackIntent != null) {
            fallbackIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            val launched = runCatching { context.startActivity(fallbackIntent); true }.getOrDefault(false)
            if (launched) return true
        }
        return false
    }

    fun openPlayStoreForApp(app: LauncherApp, installedApps: List<LauncherApp>): Boolean {
        val target = resolveAppTarget(app, installedApps)
        val pkg = target.playStorePackage ?: return false
        return AppPackageResolver.openPlayStoreListing(context, pkg)
    }

    private fun categorizePackage(pkg: String, label: String): AppCategory {
        val key = "$pkg $label".lowercase()
        return when {
            listOf("game", "play", "craft", "race", "clash", "pubg", "diving").any { it in key } -> AppCategory.GAMES
            listOf("chat", "whats", "insta", "snap", "twitter", "telegram", "social", "discord").any { it in key } -> AppCategory.SOCIAL
            listOf("youtube", "netflix", "spotify", "music", "video", "disney", "media", "vlc").any { it in key } -> AppCategory.ENTERTAINMENT
            listOf("photo", "camera", "draw", "edit", "studio", "canvas", "gallery", "record").any { it in key } -> AppCategory.CREATIVITY
            listOf("note", "docs", "sheet", "mail", "gmail", "calendar", "drive", "file", "office", "keep").any { it in key } -> AppCategory.PRODUCTIVITY
            listOf("setting", "clock", "calc", "map", "browser", "chrome", "firefox", "tool", "weather", "fx").any { it in key } -> AppCategory.UTILITIES
            else -> AppCategory.OTHER
        }
    }

    fun launchExternalPackage(packageName: String): Boolean {
        return runCatching {
            val intent = context.packageManager.getLaunchIntentForPackage(packageName)
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                true
            } else {
                false
            }
        }.getOrDefault(false)
    }

    fun openSystemSettings(action: String): Boolean {
        return runCatching {
            val intent = Intent(action).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openDefaultLauncherSettings(): Boolean {
        return openSystemSettings(Settings.ACTION_HOME_SETTINGS) ||
            openSystemSettings(Settings.ACTION_SETTINGS)
    }

    fun readBatteryPercent(): Int = runCatching {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        if (level >= 0 && scale > 0) (level * 100 / scale).coerceIn(1, 100) else 100
    }.getOrDefault(100)

    fun readMediaVolume(): Float {
        return runCatching {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            val cur = am.getStreamVolume(AudioManager.STREAM_MUSIC)
            (cur.toFloat() / max.toFloat()).coerceIn(0f, 1f)
        }.getOrDefault(0.5f)
    }

    fun setMediaVolume(fraction: Float) {
        runCatching {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            val target = (fraction.coerceIn(0f, 1f) * max).toInt()
            am.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        }
    }

    fun toggleTorch(enable: Boolean): Boolean {
        return runCatching {
            val cm = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val id = cm.cameraIdList.firstOrNull { camId ->
                cm.getCameraCharacteristics(camId).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            } ?: return false
            cm.setTorchMode(id, enable)
            true
        }.getOrDefault(false)
    }
}
