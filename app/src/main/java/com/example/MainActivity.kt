package com.example

import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.data.ActiveOverlay
import com.example.ui.LauncherViewModel
import com.example.ui.screens.AppLibraryScreen
import com.example.ui.screens.AppSwitcherOverlay
import com.example.ui.screens.ControlCenterOverlay
import com.example.ui.screens.HomeScreenView
import com.example.ui.screens.MiniAppHostDialog
import com.example.ui.screens.wallpaperRes
import com.example.ui.theme.PadHomeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
        setContent {
            PadHomeTheme {
                PadHomeLauncherRoot(
                    onApplyBrightness = { level ->
                        val lp = window.attributes
                        lp.screenBrightness = level.coerceIn(0.05f, 1f)
                        window.attributes = lp
                    }
                )
            }
        }
    }
}

@Composable
private fun PadHomeLauncherRoot(
    onApplyBrightness: (Float) -> Unit,
    vm: LauncherViewModel = viewModel()
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val brightnessReq by vm.brightnessRequest.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Automatically refresh installed apps & battery whenever user returns to launcher
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                vm.refreshInstalledApps()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(brightnessReq) {
        brightnessReq?.let(onApplyBrightness)
    }

    LaunchedEffect(state.toastMessage) {
        state.toastMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            vm.clearToast()
        }
    }

    val isBlurred = state.activeOverlay != ActiveOverlay.NONE
    val wallpaperResId = wallpaperRes(state.wallpaper)
    val previewPainter = if (LocalInspectionMode.current) painterResource(wallpaperResId) else null

    Box(modifier = Modifier.fillMaxSize()) {
        val bgModifier = if (isBlurred && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Modifier.fillMaxSize().blur(28.dp)
        } else {
            Modifier.fillMaxSize()
        }

        AsyncImage(
            model = wallpaperResId,
            contentDescription = "Tablet Home Wallpaper",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = bgModifier
        )

        val homeModifier = if (isBlurred && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Modifier.fillMaxSize().blur(22.dp)
        } else {
            Modifier.fillMaxSize()
        }

        HomeScreenView(
            state = state,
            onAppClick = vm::onAppClick,
            onAppLongPress = vm::onAppLongPress,
            onLinkAppClick = vm::openAppLinkPicker,
            onRemoveAppFromHome = vm::removeAppFromHome,
            onWidgetClick = vm::onWidgetClick,
            onWidgetLongPress = vm::onWidgetLongPress,
            onResizeWidget = vm::resizeWidget,
            onMoveWidget = vm::moveWidget,
            onRemoveWidget = vm::removeWidget,
            onOpenControlCenter = { vm.openOverlay(ActiveOverlay.CONTROL_CENTER) },
            onOpenAppLibrary = { vm.openOverlay(ActiveOverlay.APP_LIBRARY) },
            onOpenSwitcher = { vm.openOverlay(ActiveOverlay.APP_SWITCHER) },
            onOpenLauncherSettings = vm::openLauncherSettings,
            onAddWidget = vm::openWidgetPicker,
            onToggleLargeIcons = vm::toggleLargeIconsMode,
            onDoneEdit = { vm.toggleEditMode(false) },
            onEmptySpaceLongPress = { vm.toggleEditMode(true) },
            modifier = homeModifier
        )

        AnimatedVisibility(
            visible = state.activeOverlay == ActiveOverlay.APP_LIBRARY,
            enter = fadeIn() + scaleIn(initialScale = 0.96f),
            exit = fadeOut() + scaleOut(targetScale = 0.96f)
        ) {
            AppLibraryScreen(
                state = state,
                onSearchChange = vm::updateSearchQuery,
                onIndexLetterClick = vm::selectIndexLetter,
                onExpandCategory = vm::expandCategory,
                onAppClick = vm::onAppClick,
                onAddAppToHome = { app -> vm.addAppToHome(app, page = 0) },
                onOpenControlCenter = { vm.openOverlay(ActiveOverlay.CONTROL_CENTER) },
                onOpenSwitcher = { vm.openOverlay(ActiveOverlay.APP_SWITCHER) },
                onOpenLauncherSettings = vm::openLauncherSettings,
                onDismiss = vm::closeOverlays
            )
        }

        AnimatedVisibility(
            visible = state.activeOverlay == ActiveOverlay.CONTROL_CENTER,
            enter = fadeIn() + slideInVertically { -it / 6 },
            exit = fadeOut() + slideOutVertically { -it / 6 }
        ) {
            ControlCenterOverlay(
                state = state.controlCenter,
                batteryPercent = state.batteryPercent,
                onToggleAirplane = vm::toggleAirplane,
                onToggleCellular = vm::toggleCellular,
                onToggleWifi = vm::toggleWifi,
                onToggleBluetooth = vm::toggleBluetooth,
                onTogglePlayPause = vm::togglePlayPause,
                onSkipPrev = { vm.skipTrack(false) },
                onSkipNext = { vm.skipTrack(true) },
                onBrightnessChange = vm::setBrightness,
                onVolumeChange = vm::setVolume,
                onOpenCamera = vm::openCameraFromControlCenter,
                onToggleRotationLock = vm::toggleRotationLock,
                onToggleMirroring = vm::toggleMirroring,
                onToggleSilent = vm::toggleSilent,
                onToggleFlashlight = vm::toggleFlashlight,
                onDismiss = vm::closeOverlays
            )
        }

        AnimatedVisibility(
            visible = state.activeOverlay == ActiveOverlay.APP_SWITCHER,
            enter = fadeIn() + scaleIn(initialScale = 0.95f),
            exit = fadeOut() + scaleOut(targetScale = 0.95f)
        ) {
            AppSwitcherOverlay(
                cards = state.switcherCards,
                noteTasks = state.noteTasks,
                onToggleNoteTask = vm::toggleNoteTask,
                onOpenCard = vm::openSwitcherCard,
                onDismissCard = vm::dismissSwitcherCard,
                onCloseAll = vm::closeAllSwitcherCards,
                onRestoreSampleCards = vm::restoreSwitcherCards,
                onDismiss = vm::closeOverlays
            )
        }

        MiniAppHostDialog(
            state = state,
            onDismiss = vm::closeMiniApp,
            onAddWidget = vm::addWidget,
            onUpdateWidget = vm::updateWidget,
            onMoveWidget = vm::moveWidget,
            onRemoveWidget = vm::removeWidget,
            onSelectWallpaper = vm::cycleWallpaper,
            onToggleLargeIcons = vm::toggleLargeIconsMode,
            onOpenDefaultLauncherPicker = vm::openDefaultLauncherPicker,
            onEnterEditMode = { vm.toggleEditMode(true) },
            onResetLayout = vm::resetLauncherLayout,
            onToggleNoteTask = vm::toggleNoteTask,
            onAddNoteTask = vm::addNoteTask,
            onDeleteNoteTask = vm::deleteNoteTask,
            onOpenAppLibrary = { vm.openOverlay(ActiveOverlay.APP_LIBRARY) },
            onOpenPlayStoreForApp = vm::openPlayStoreForApp,
            onOpenAppLinkPicker = vm::openAppLinkPicker,
            onOpenBuiltInPreview = vm::openBuiltInPreviewForApp,
            onLinkAppToPackage = vm::linkAppToPackage
        )
    }
}
