package com.driveui.carlauncher.ui.components

import android.os.SystemClock
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.driveui.carlauncher.model.MediaState
import com.driveui.carlauncher.ui.theme.CarColors
import kotlinx.coroutines.delay

@Composable
fun UniversalMediaBar(
    mediaState: MediaState,
    isCompactHeight: Boolean,
    onPrevious: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onOpenSourceApp: () -> Unit,
    onGrantMediaPermission: () -> Unit,
    onExpandPlayer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val barHeight = if (isCompactHeight) 70.dp else 80.dp
    val cardShape = RoundedCornerShape(22.dp)

    val livePositionMs = rememberLiveMediaPosition(mediaState)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(barHeight)
            .clip(cardShape)
            .background(CarColors.CardGlass)
            .border(1.dp, CarColors.GlassBorder, cardShape)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            when {
                !mediaState.hasPermission -> {
                    Box(
                        modifier = Modifier
                            .size(if (isCompactHeight) 48.dp else 54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0x223A9BFF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = CarColors.AccentBlue,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onGrantMediaPermission)
                    ) {
                        Text(
                            text = "Connect Universal Media Controls",
                            color = CarColors.TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Enable Notification Access for Spotify, YouTube Music & BT",
                            color = CarColors.TextSecondary,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onGrantMediaPermission,
                        colors = ButtonDefaults.buttonColors(containerColor = CarColors.AccentBlue),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Enable", fontWeight = FontWeight.SemiBold, color = Color.White)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    TransportButtonsRow(
                        isPlaying = false,
                        buttonSize = if (isCompactHeight) 40.dp else 44.dp,
                        onPrevious = onPrevious,
                        onTogglePlayPause = onTogglePlayPause,
                        onNext = onNext
                    )
                }

                !mediaState.isActiveSession -> {
                    MediaArtThumb(
                        mediaState = mediaState,
                        size = if (isCompactHeight) 48.dp else 56.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Now Playing",
                            color = CarColors.TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                        Text(
                            text = "Start Spotify, YouTube Music, or Bluetooth Audio",
                            color = CarColors.TextSecondary,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    TransportButtonsRow(
                        isPlaying = false,
                        buttonSize = if (isCompactHeight) 42.dp else 46.dp,
                        onPrevious = onPrevious,
                        onTogglePlayPause = onTogglePlayPause,
                        onNext = onNext
                    )
                }

                else -> {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onExpandPlayer)
                            .padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MediaArtThumb(
                            mediaState = mediaState,
                            size = if (isCompactHeight) 48.dp else 56.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (mediaState.sourceAppName.isNotBlank()) {
                                    Text(
                                        text = mediaState.sourceAppName.uppercase(),
                                        color = CarColors.AccentBlue,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                                Text(
                                    text = if (mediaState.isPlaying) "• PLAYING" else "• PAUSED",
                                    color = if (mediaState.isPlaying) CarColors.AccentGreen else CarColors.TextMuted,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                            Text(
                                text = mediaState.title,
                                color = CarColors.TextPrimary,
                                fontSize = if (isCompactHeight) 15.sp else 16.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                modifier = Modifier.basicMarquee()
                            )
                            if (mediaState.artist.isNotBlank()) {
                                Text(
                                    text = mediaState.artist,
                                    color = CarColors.TextSecondary,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    TransportButtonsRow(
                        isPlaying = mediaState.isPlaying,
                        buttonSize = if (isCompactHeight) 44.dp else 48.dp,
                        onPrevious = onPrevious,
                        onTogglePlayPause = onTogglePlayPause,
                        onNext = onNext
                    )

                    if (mediaState.sourcePackageName != null) {
                        Spacer(modifier = Modifier.width(6.dp))
                        MediaCircleButton(
                            icon = Icons.Rounded.OpenInNew,
                            contentDescription = "Open player app",
                            size = if (isCompactHeight) 38.dp else 42.dp,
                            containerColor = Color(0x1EFFFFFF),
                            iconTint = CarColors.TextSecondary,
                            onClick = onOpenSourceApp
                        )
                    }
                }
            }
        }

        if (mediaState.isActiveSession && mediaState.durationMs > 0L) {
            val fraction = (livePositionMs.toFloat() / mediaState.durationMs.toFloat()).coerceIn(0f, 1f)
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(3.dp),
                color = CarColors.AccentBlue,
                trackColor = Color(0x24FFFFFF)
            )
        }
    }
}

@Composable
fun ExpandedMediaDialog(
    mediaState: MediaState,
    onDismiss: () -> Unit,
    onPrevious: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onOpenSourceApp: () -> Unit
) {
    val livePos = rememberLiveMediaPosition(mediaState)

    Dialog(onDismissRequest = onDismiss) {
        val shape = RoundedCornerShape(28.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(CarColors.ModalSurface)
                .border(1.dp, CarColors.GlassBorder, shape)
                .verticalScroll(rememberScrollState())
                .padding(22.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = mediaState.sourceAppName.ifBlank { "Now Playing" },
                    color = CarColors.AccentBlue,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0x1FFFFFFF))
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = CarColors.TextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MediaArtThumb(mediaState = mediaState, size = 124.dp, cornerRadius = 22.dp)
                Spacer(modifier = Modifier.width(18.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = mediaState.title.ifBlank { "Not Playing" },
                        color = CarColors.TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (mediaState.artist.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = mediaState.artist,
                            color = CarColors.TextSecondary,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (mediaState.album.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = mediaState.album,
                            color = CarColors.TextMuted,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (mediaState.durationMs > 0L) {
                        Spacer(modifier = Modifier.height(14.dp))
                        val progress = (livePos.toFloat() / mediaState.durationMs.toFloat()).coerceIn(0f, 1f)
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(CircleShape),
                            color = CarColors.AccentBlue,
                            trackColor = Color(0x28FFFFFF)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(formatDuration(livePos), color = CarColors.TextMuted, fontSize = 12.sp)
                            Text(formatDuration(mediaState.durationMs), color = CarColors.TextMuted, fontSize = 12.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TransportButtonsRow(
                    isPlaying = mediaState.isPlaying,
                    buttonSize = 56.dp,
                    onPrevious = onPrevious,
                    onTogglePlayPause = onTogglePlayPause,
                    onNext = onNext
                )

                if (mediaState.sourcePackageName != null) {
                    Button(
                        onClick = {
                            onDismiss()
                            onOpenSourceApp()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x29FFFFFF)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.OpenInNew,
                            contentDescription = null,
                            tint = CarColors.TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Open App", color = CarColors.TextPrimary)
                    }
                }
            }
        }
    }
}

@Composable
private fun MediaArtThumb(
    mediaState: MediaState,
    size: Dp,
    cornerRadius: Dp = 14.dp
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF23324D), Color(0xFF151C29))
                )
            )
            .border(1.dp, CarColors.GlassBorder, shape),
        contentAlignment = Alignment.Center
    ) {
        val art = mediaState.albumArt
        if (art != null) {
            Image(
                bitmap = art,
                contentDescription = mediaState.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.MusicNote,
                contentDescription = null,
                tint = CarColors.AccentBlue,
                modifier = Modifier.size(size * 0.48f)
            )
        }
    }
}

@Composable
private fun TransportButtonsRow(
    isPlaying: Boolean,
    buttonSize: Dp,
    onPrevious: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MediaCircleButton(
            icon = Icons.Rounded.SkipPrevious,
            contentDescription = "Previous track",
            size = buttonSize,
            containerColor = Color(0x22FFFFFF),
            iconTint = CarColors.TextPrimary,
            onClick = onPrevious
        )
        MediaCircleButton(
            icon = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
            contentDescription = if (isPlaying) "Pause" else "Play",
            size = buttonSize + 4.dp,
            containerColor = Color.White,
            iconTint = Color(0xFF0E131D),
            onClick = onTogglePlayPause
        )
        MediaCircleButton(
            icon = Icons.Rounded.SkipNext,
            contentDescription = "Next track",
            size = buttonSize,
            containerColor = Color(0x22FFFFFF),
            iconTint = CarColors.TextPrimary,
            onClick = onNext
        )
    }
}

@Composable
private fun MediaCircleButton(
    icon: ImageVector,
    contentDescription: String,
    size: Dp,
    containerColor: Color,
    iconTint: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(containerColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(size * 0.56f)
        )
    }
}

@Composable
private fun rememberLiveMediaPosition(mediaState: MediaState): Long {
    var position by remember(
        mediaState.positionMs,
        mediaState.lastUpdateElapsedMs,
        mediaState.isPlaying,
        mediaState.durationMs
    ) {
        mutableLongStateOf(computeEstimatedPosition(mediaState))
    }

    LaunchedEffect(
        mediaState.isPlaying,
        mediaState.positionMs,
        mediaState.lastUpdateElapsedMs,
        mediaState.durationMs
    ) {
        position = computeEstimatedPosition(mediaState)
        while (mediaState.isPlaying && mediaState.durationMs > 0L) {
            delay(500L)
            position = computeEstimatedPosition(mediaState)
        }
    }
    return position
}

private fun computeEstimatedPosition(mediaState: MediaState): Long {
    if (!mediaState.isPlaying || mediaState.lastUpdateElapsedMs <= 0L) {
        return mediaState.positionMs
    }
    val delta = (SystemClock.elapsedRealtime() - mediaState.lastUpdateElapsedMs).coerceAtLeast(0L)
    val estimated = mediaState.positionMs + (delta * mediaState.playbackSpeed).toLong()
    return if (mediaState.durationMs > 0L) {
        estimated.coerceIn(0L, mediaState.durationMs)
    } else {
        estimated.coerceAtLeast(0L)
    }
}

private fun formatDuration(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%d:%02d".format(minutes, seconds)
    }
}
