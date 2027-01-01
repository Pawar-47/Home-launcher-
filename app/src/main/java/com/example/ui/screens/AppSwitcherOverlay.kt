package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.NoteTask
import com.example.data.SwitcherCard
import com.example.data.SwitcherCardType
import com.example.ui.components.HomeIndicatorBar
import com.example.ui.icons.PadAppIcon
import com.example.ui.theme.CardCream
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import kotlin.math.roundToInt

@Composable
fun AppSwitcherOverlay(
    cards: List<SwitcherCard>,
    noteTasks: List<NoteTask>,
    onToggleNoteTask: (NoteTask) -> Unit,
    onOpenCard: (SwitcherCard) -> Unit,
    onDismissCard: (String) -> Unit,
    onCloseAll: () -> Unit,
    onRestoreSampleCards: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onDismiss() }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0x880B1122))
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
            .testTag("app_switcher_overlay")
    ) {
        val isLargeTablet = maxWidth >= 960.dp && maxHeight >= 600.dp
        val cardHeight = if (isLargeTablet) {
            (maxHeight * 0.56f).coerceIn(280.dp, 380.dp)
        } else {
            (maxHeight * 0.58f).coerceIn(155.dp, 310.dp)
        }
        val cardWidth = if (isLargeTablet) {
            (cardHeight * 0.85f).coerceIn(250.dp, 320.dp)
        } else {
            (cardHeight * 0.88f).coerceIn(175.dp, 280.dp)
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(Modifier.height(12.dp))

            if (cards.isEmpty()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.padding(32.dp)
                ) {
                    Text(
                        text = "No Recent Apps",
                        color = Color.White,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 20.sp
                    )
                    Text(
                        text = "All preview cards have been cleared.",
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 13.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(
                            onClick = onRestoreSampleCards,
                            shape = CircleShape,
                            color = Color(0x44FFFFFF)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Restore Cards", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                        Surface(
                            onClick = onDismiss,
                            shape = CircleShape,
                            color = Color.White
                        ) {
                            Text(
                                "Return Home",
                                color = InkBlack,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            } else {
                // Horizontal carousel of live-styled app preview cards matching screenshot
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 28.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    cards.forEach { card ->
                        SwipeableSwitcherCard(
                            card = card,
                            noteTasks = noteTasks,
                            onToggleNoteTask = onToggleNoteTask,
                            cardWidth = cardWidth,
                            cardHeight = cardHeight,
                            onOpen = { onOpenCard(card) },
                            onSwipeDismiss = { onDismissCard(card.id) }
                        )
                    }
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (cards.isNotEmpty()) {
                    Surface(
                        onClick = onCloseAll,
                        shape = CircleShape,
                        color = Color(0x55FFFFFF),
                        modifier = Modifier
                            .border(1.dp, Color(0x44FFFFFF), CircleShape)
                            .testTag("close_all_apps_button")
                    ) {
                        Text(
                            text = "Close All",
                            color = Color.White,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(horizontal = 28.dp, vertical = 11.dp)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                }
                HomeIndicatorBar(onClick = onDismiss)
            }
        }
    }
}

@Composable
private fun SwipeableSwitcherCard(
    card: SwitcherCard,
    noteTasks: List<NoteTask>,
    onToggleNoteTask: (NoteTask) -> Unit,
    cardWidth: androidx.compose.ui.unit.Dp,
    cardHeight: androidx.compose.ui.unit.Dp,
    onOpen: () -> Unit,
    onSwipeDismiss: () -> Unit
) {
    var dragY by remember(card.id) { mutableFloatStateOf(0f) }
    val animatedY by animateFloatAsState(targetValue = dragY, label = "cardDragY")
    val alpha = (1f + animatedY / 380f).coerceIn(0.3f, 1f)

    Column(
        modifier = Modifier
            .offset { IntOffset(0, animatedY.roundToInt()) }
            .alpha(alpha)
            .pointerInput(card.id) {
                detectVerticalDragGestures(
                    onDragEnd = {
                        if (dragY < -140f) {
                            onSwipeDismiss()
                        } else {
                            dragY = 0f
                        }
                    },
                    onDragCancel = { dragY = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        dragY = (dragY + dragAmount).coerceAtMost(24f)
                    }
                )
            }
            .testTag("switcher_card_${card.type.name.lowercase()}")
    ) {
        // Small icon + app title header above each card (exact screenshot look)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
        ) {
            PadAppIcon(
                style = card.iconStyle,
                size = 24.dp,
                showShadow = false,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = card.title,
                color = Color.White,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            )
        }

        // Card Body
        Box(
            modifier = Modifier
                .width(cardWidth)
                .height(cardHeight)
                .shadow(16.dp, RoundedCornerShape(18.dp))
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White)
                .clickable(onClick = onOpen)
        ) {
            when (card.type) {
                SwitcherCardType.SAFARI -> SafariPreviewCardContent()
                SwitcherCardType.NOTES -> NotesPreviewCardContent(noteTasks, onToggleNoteTask)
                SwitcherCardType.PHOTOS -> PhotosPreviewCardContent()
            }
        }
    }
}

@Composable
private fun SafariPreviewCardContent() {
    val resId = R.drawable.img_photo_coastal_cliff
    val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null

    Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
        // Miniature browser URL bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF3F4F6))
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .height(18.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = Color(0xFF9CA3AF), modifier = Modifier.size(10.dp))
                    Spacer(Modifier.width(3.dp))
                    Text("explore.world", color = Color(0xFF6B7280), fontSize = 9.sp)
                }
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = resId,
                contentDescription = "Safari preview coastal cliff",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Soft top fade for crisp black editorial headline matching screenshot
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            listOf(Color(0xF5FFFFFF), Color(0xAAFFFFFF), Color.Transparent)
                        )
                    )
            )
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)) {
                Text(
                    text = "Explore\nthe World",
                    color = InkBlack,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 23.sp
                )
            }
        }
    }
}

@Composable
private fun NotesPreviewCardContent(
    tasks: List<NoteTask>,
    onToggleTask: (NoteTask) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CardCream)
            .padding(16.dp)
    ) {
        Text(
            text = "Ideas",
            color = InkBlack,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp
        )
        Spacer(Modifier.height(14.dp))
        tasks.take(5).forEach { task ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onToggleTask(task) }
                    .padding(vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (task.isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = if (task.isDone) "Completed" else "Incomplete",
                    tint = if (task.isDone) Color(0xFFFF9F0A) else Color(0xFF9CA3AF),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = task.text,
                    color = if (task.isDone) Color(0xFF9CA3AF) else InkBlack,
                    fontFamily = InterFontFamily,
                    fontSize = 13.sp,
                    textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.8.dp)
                    .background(Color(0xFFE5E2DA))
            )
        }
    }
}

@Composable
private fun PhotosPreviewCardContent() {
    val images = remember {
        listOf(
            R.drawable.img_photo_mountain_lake,
            R.drawable.img_photo_valley_sunset,
            R.drawable.img_photo_coastal_cliff
        )
    }
    val matrices = remember {
        listOf(
            ColorMatrix().apply { setToSaturation(1.1f) },
            ColorMatrix().apply { setToSaturation(0.85f) },
            ColorMatrix().apply { setToSaturation(1.25f) }
        )
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(2.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        for (r in 0..2) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                for (c in 0..2) {
                    val idx = (r * 3 + c) % images.size
                    val resId = images[idx]
                    val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
                    AsyncImage(
                        model = resId,
                        contentDescription = "Photo thumbnail",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        colorFilter = ColorFilter.colorMatrix(matrices[(r + c) % matrices.size]),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                    )
                }
            }
        }
    }
}
