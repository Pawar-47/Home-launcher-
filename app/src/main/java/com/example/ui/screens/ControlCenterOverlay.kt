package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ScreenLockRotation
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.ScreenShare
import androidx.compose.material.icons.rounded.VolumeDown
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ControlCenterState
import com.example.ui.theme.AirplaneOrange
import com.example.ui.theme.CellularGreen
import com.example.ui.theme.ControlTileDark
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.SystemBlue
import com.example.ui.theme.VolumeCoral

@Composable
fun ControlCenterOverlay(
    state: ControlCenterState,
    batteryPercent: Int,
    onToggleAirplane: () -> Unit,
    onToggleCellular: () -> Unit,
    onToggleWifi: () -> Unit,
    onToggleBluetooth: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipPrev: () -> Unit,
    onSkipNext: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onOpenCamera: () -> Unit,
    onToggleRotationLock: () -> Unit,
    onToggleMirroring: () -> Unit,
    onToggleSilent: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onDismiss() }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0x660B1120))
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onDismiss
            )
            .windowInsetsPadding(
                WindowInsets.statusBars
                    .union(WindowInsets.navigationBars)
                    .union(WindowInsets.displayCutout)
                    .only(WindowInsetsSides.Top + WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
            )
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("control_center_overlay")
    ) {
        val isCompact = maxWidth < 400.dp
        val isCompactHeight = maxHeight < 500.dp
        val isLargeTablet = maxWidth >= 960.dp
        val ccBtnSize = if (isCompact || isCompactHeight) 48.dp else if (isLargeTablet) 56.dp else 54.dp
        val tileGap = if (isCompactHeight) 8.dp else 12.dp
        val topRowH = when {
            isCompactHeight -> 124.dp
            isCompact -> 144.dp
            isLargeTablet -> 166.dp
            else -> 158.dp
        }
        val pillRowH = if (isCompactHeight) 54.dp else if (isLargeTablet) 70.dp else 66.dp

        // Right-aligned Control Center cluster (responsive width + vertical scroll safety on landscape phones)
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = if (isCompactHeight) 2.dp else 8.dp)
                .widthIn(max = if (isLargeTablet) 400.dp else 368.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = {}
                ),
            verticalArrangement = Arrangement.spacedBy(tileGap)
        ) {
            // Top Row: 2x2 Connectivity Tile + Now Playing Card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(topRowH),
                horizontalArrangement = Arrangement.spacedBy(tileGap)
            ) {
                // 2x2 Connectivity Tile
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(26.dp))
                        .background(ControlTileDark)
                        .border(1.dp, Color(0x28FFFFFF), RoundedCornerShape(26.dp))
                        .padding(if (isCompactHeight) 10.dp else if (isCompact) 12.dp else 14.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            ConnectivityCircleButton(
                                icon = Icons.Rounded.AirplanemodeActive,
                                contentDescription = "Airplane mode",
                                active = state.airplaneMode,
                                activeColor = AirplaneOrange,
                                buttonSize = ccBtnSize,
                                onClick = onToggleAirplane,
                                testTag = "cc_airplane"
                            )
                            ConnectivityCircleButton(
                                icon = Icons.Rounded.CellTower,
                                contentDescription = "Cellular data",
                                active = state.cellularData,
                                activeColor = if (state.cellularData) SystemBlue else CellularGreen,
                                buttonSize = ccBtnSize,
                                onClick = onToggleCellular,
                                testTag = "cc_cellular"
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            ConnectivityCircleButton(
                                icon = Icons.Rounded.Wifi,
                                contentDescription = "Wi-Fi",
                                active = state.wifiEnabled,
                                activeColor = SystemBlue,
                                buttonSize = ccBtnSize,
                                onClick = onToggleWifi,
                                testTag = "cc_wifi"
                            )
                            ConnectivityCircleButton(
                                icon = Icons.Rounded.Bluetooth,
                                contentDescription = "Bluetooth",
                                active = state.bluetoothEnabled,
                                activeColor = SystemBlue,
                                buttonSize = ccBtnSize,
                                onClick = onToggleBluetooth,
                                testTag = "cc_bluetooth"
                            )
                        }
                    }
                }

                // Now Playing Media Card
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(26.dp))
                        .background(ControlTileDark)
                        .border(1.dp, Color(0x28FFFFFF), RoundedCornerShape(26.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Cast,
                            contentDescription = "Audio Output",
                            tint = Color.White.copy(alpha = 0.65f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = state.trackTitle,
                            color = Color.White,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (state.trackArtist.isNotEmpty()) {
                            Text(
                                text = state.trackArtist,
                                color = Color.White.copy(alpha = 0.68f),
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onSkipPrev, modifier = Modifier.weight(1f).testTag("cc_prev")) {
                            Icon(Icons.Rounded.FastRewind, contentDescription = "Previous track", tint = Color.White.copy(alpha = 0.75f), modifier = Modifier.size(20.dp))
                        }
                        IconButton(onClick = onTogglePlayPause, modifier = Modifier.weight(1f).testTag("cc_play")) {
                            Icon(
                                imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (state.isPlaying) "Pause" else "Play",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        IconButton(onClick = onSkipNext, modifier = Modifier.weight(1f).testTag("cc_next")) {
                            Icon(Icons.Rounded.FastForward, contentDescription = "Next track", tint = Color.White.copy(alpha = 0.75f), modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            // Middle Row: Brightness Pill Slider + Volume Pill + Camera Tile
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(pillRowH),
                horizontalArrangement = Arrangement.spacedBy(tileGap)
            ) {
                ControlPillSlider(
                    value = state.brightness,
                    onValueChange = onBrightnessChange,
                    icon = Icons.Rounded.WbSunny,
                    iconTint = Color(0xFF4B5563),
                    fillColor = Color(0xF5FFFFFF),
                    contentDescription = "Brightness",
                    testTag = "cc_brightness_slider",
                    modifier = Modifier.weight(1.9f)
                )

                ControlPillSlider(
                    value = state.volume,
                    onValueChange = onVolumeChange,
                    icon = if (state.volume <= 0.05f || state.silentMode) Icons.Rounded.VolumeDown else Icons.Rounded.VolumeUp,
                    iconTint = VolumeCoral,
                    fillColor = Color(0xEBFFFFFF),
                    contentDescription = "Volume",
                    testTag = "cc_volume_slider",
                    modifier = Modifier.weight(1.0f)
                )

                ControlToggleTile(
                    icon = Icons.Rounded.PhotoCamera,
                    contentDescription = "Open Camera",
                    active = false,
                    onClick = onOpenCamera,
                    testTag = "cc_camera",
                    modifier = Modifier.size(pillRowH)
                )
            }

            // Bottom Row: Rotation Lock, Screen Mirroring, Bell/Silent, Flashlight
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(pillRowH),
                horizontalArrangement = Arrangement.spacedBy(tileGap)
            ) {
                ControlToggleTile(
                    icon = if (state.rotationLocked) Icons.Rounded.ScreenLockRotation else Icons.Rounded.ScreenRotation,
                    contentDescription = "Rotation Lock",
                    active = state.rotationLocked,
                    activeBorderOnly = true,
                    onClick = onToggleRotationLock,
                    testTag = "cc_rotation_lock",
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
                ControlToggleTile(
                    icon = Icons.Rounded.ScreenShare,
                    contentDescription = "Screen Mirroring",
                    active = state.screenMirroring,
                    onClick = onToggleMirroring,
                    testTag = "cc_mirroring",
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
                ControlToggleTile(
                    icon = if (state.silentMode) Icons.Rounded.NotificationsOff else Icons.Rounded.Notifications,
                    contentDescription = "Silent Mode",
                    active = state.silentMode,
                    activeColor = Color(0xFFFF453A),
                    onClick = onToggleSilent,
                    testTag = "cc_silent",
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
                ControlToggleTile(
                    icon = Icons.Rounded.FlashlightOn,
                    contentDescription = "Flashlight",
                    active = state.flashlightOn,
                    activeColor = Color(0xF5FFFFFF),
                    activeIconTint = SystemBlue,
                    onClick = onToggleFlashlight,
                    testTag = "cc_flashlight",
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
            }
        }
    }
}

@Composable
private fun ConnectivityCircleButton(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    activeColor: Color,
    buttonSize: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .size(buttonSize)
            .clip(CircleShape)
            .background(if (active) activeColor else Color(0x4DFFFFFF))
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun ControlPillSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    icon: ImageVector,
    iconTint: Color,
    fillColor: Color,
    contentDescription: String,
    testTag: String,
    modifier: Modifier = Modifier
) {
    var widthPx by remember { mutableFloatStateOf(1f) }
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(22.dp))
            .background(ControlTileDark)
            .border(1.dp, Color(0x28FFFFFF), RoundedCornerShape(22.dp))
            .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val fraction = (offset.x / widthPx).coerceIn(0f, 1f)
                    onValueChange(fraction)
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val fraction = (change.position.x / widthPx).coerceIn(0f, 1f)
                    onValueChange(fraction)
                }
            }
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(value.coerceIn(0.18f, 1f))
                .fillMaxHeight()
                .align(Alignment.CenterStart)
                .background(fillColor)
        )
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (value >= 0.4f) iconTint else Color.White,
            modifier = Modifier.size(26.dp)
        )
    }
}

@Composable
private fun ControlToggleTile(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    activeBorderOnly: Boolean = false,
    activeColor: Color = SystemBlue,
    activeIconTint: Color = Color.White
) {
    val bg = when {
        active && activeBorderOnly -> Color(0xB3162038)
        active -> activeColor
        else -> ControlTileDark
    }
    val border = if (active && activeBorderOnly) Color(0xAAFFFFFF) else Color(0x28FFFFFF)
    val tint = if (active && !activeBorderOnly) activeIconTint else Color.White

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(bg)
            .border(if (active && activeBorderOnly) 1.5.dp else 1.dp, border, RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(25.dp)
        )
    }
}
