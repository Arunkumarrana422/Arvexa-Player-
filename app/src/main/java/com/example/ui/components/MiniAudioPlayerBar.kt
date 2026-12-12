package com.example.ui.components

import android.content.ContentUris
import android.net.Uri
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.domain.model.Song
import com.example.domain.model.Video
import com.example.player.AudioPlayerManager
import com.example.ui.screens.getSongFallbackGradient
import com.example.ui.theme.NovaAccent
import com.example.ui.theme.NovaPrimary
import com.example.ui.theme.NovaSecondary
import com.example.ui.theme.isNightMode

@Composable
fun MiniAudioPlayerBar(
    audioPlayerManager: AudioPlayerManager,
    onExpand: () -> Unit,
    modifier: Modifier = Modifier,
    backdropGraphicsLayer: GraphicsLayer? = null,
    backdropOriginInRoot: () -> Offset = { Offset.Zero },
    backdropDrawTick: () -> Int = { 0 }
) {
    val currentSong by audioPlayerManager.currentSong.collectAsState()
    val isPlaying by audioPlayerManager.isPlaying.collectAsState()
    val currentPositionMs by audioPlayerManager.currentPositionMs.collectAsState()
    val durationMs by audioPlayerManager.durationMs.collectAsState()

    MiniAudioPlayerContent(
        song = currentSong,
        isPlaying = isPlaying,
        currentPositionMs = currentPositionMs,
        durationMs = durationMs,
        onExpandFullPlayer = onExpand,
        onTogglePlayPause = { audioPlayerManager.togglePlayPause() },
        onNext = { audioPlayerManager.nextSong() },
        onPrevious = { audioPlayerManager.previousSong() },
        onClose = { audioPlayerManager.stopAndDismiss() },
        modifier = modifier,
        backdropGraphicsLayer = backdropGraphicsLayer,
        backdropOriginInRoot = backdropOriginInRoot,
        backdropDrawTick = backdropDrawTick
    )
}

@Composable
fun MiniAudioPlayerContent(
    song: Song?,
    isPlaying: Boolean,
    currentPositionMs: Long,
    durationMs: Long,
    onExpandFullPlayer: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    backdropGraphicsLayer: GraphicsLayer? = null,
    backdropOriginInRoot: () -> Offset = { Offset.Zero },
    backdropDrawTick: () -> Int = { 0 }
) {
    AnimatedVisibility(
        visible = song != null,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn() + scaleIn(initialScale = 0.92f),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut() + scaleOut(targetScale = 0.92f),
        modifier = modifier
    ) {
        if (song != null) {
            val isDark = isNightMode()
            val supportsLiveBlur = isDark && backdropGraphicsLayer != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
            val progressFraction = if (durationMs > 0) (currentPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
            var pillOriginInRoot by remember { mutableStateOf(Offset.Zero) }

            val darkGlassBorder = remember(isDark) {
                if (isDark) {
                    BorderStroke(
                        width = 1.15.dp,
                        brush = Brush.linearGradient(
                            colorStops = arrayOf(
                                0.0f to Color.White.copy(alpha = 0.46f),
                                0.28f to Color.White.copy(alpha = 0.18f),
                                0.68f to Color.White.copy(alpha = 0.24f),
                                1.0f to Color.White.copy(alpha = 0.36f)
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                        )
                    )
                } else {
                    null
                }
            }

            Card(
                onClick = onExpandFullPlayer,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp)
                    .testTag("mini_audio_player_bar"),
                shape = CircleShape,
                border = darkGlassBorder,
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) Color.Transparent else MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 0.dp else 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .onGloballyPositioned { coords ->
                            pillOriginInRoot = coords.positionInRoot()
                        }
                ) {
                    // Real-time GPU frosted backdrop blur layer (Android 12+)
                    if (supportsLiveBlur) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .graphicsLayer {
                                    val blurPx = 20.dp.toPx()
                                    renderEffect = BlurEffect(
                                        radiusX = blurPx,
                                        radiusY = blurPx,
                                        edgeTreatment = TileMode.Clamp
                                    )
                                    clip = true
                                }
                                .drawWithContent {
                                    @Suppress("UNUSED_VARIABLE")
                                    val tick = backdropDrawTick()
                                    val layer = backdropGraphicsLayer
                                    if (layer != null && layer.size.width > 0 && layer.size.height > 0) {
                                        val contentOrigin = backdropOriginInRoot()
                                        val dx = contentOrigin.x - pillOriginInRoot.x
                                        val dy = contentOrigin.y - pillOriginInRoot.y
                                        clipRect {
                                            translate(left = dx, top = dy) {
                                                drawLayer(layer)
                                            }
                                        }
                                    }
                                }
                        )
                    }

                    // Frosted dark glass tint & liquid-glass specular reflections
                    if (isDark) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = if (supportsLiveBlur) {
                                            listOf(
                                                Color(0x88323B4C),
                                                Color(0x94202736),
                                                Color(0xA6141A27)
                                            )
                                        } else {
                                            listOf(
                                                Color(0xDB242C3D),
                                                Color(0xE6181F2E),
                                                Color(0xED111724)
                                            )
                                        }
                                    )
                                )
                                .background(
                                    Brush.verticalGradient(
                                        colorStops = arrayOf(
                                            0.0f to Color.White.copy(alpha = 0.20f),
                                            0.30f to Color.White.copy(alpha = 0.06f),
                                            0.72f to Color.Transparent,
                                            1.0f to Color.White.copy(alpha = 0.07f)
                                        )
                                    )
                                )
                                .background(
                                    Brush.horizontalGradient(
                                        colorStops = arrayOf(
                                            0.0f to Color.White.copy(alpha = 0.11f),
                                            0.18f to Color.Transparent,
                                            0.82f to Color.Transparent,
                                            1.0f to Color.White.copy(alpha = 0.10f)
                                        )
                                    )
                                )
                        )
                    }

                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 6.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Circular Album Art Thumbnail
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .then(
                                        if (isDark) {
                                            Modifier.border(0.8.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .background(
                                        if (isPlaying) Brush.linearGradient(listOf(NovaPrimary, NovaSecondary))
                                        else Brush.linearGradient(
                                            listOf(
                                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f),
                                                MaterialTheme.colorScheme.surfaceVariant
                                            )
                                        ),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                SongArtworkView(
                                    song = song,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop,
                                    placeholder = {
                                        if (!isPlaying) {
                                            Icon(
                                                imageVector = Icons.Default.MusicNote,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                )
                                if (isPlaying) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                            .background(Color(0x55000000)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        NowPlayingEqualizer(
                                            modifier = Modifier.size(18.dp),
                                            barColor = Color.White
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            // Title & Artist / Time Status
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = song.title,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${Video.formatDuration(currentPositionMs)} / ${Video.formatDuration(durationMs.takeIf { it > 0 } ?: song.durationMs)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NovaAccent,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "• ${song.artist}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isDark) Color.White.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            val secondaryControlTint = if (isDark) Color.White.copy(alpha = 0.86f) else MaterialTheme.colorScheme.onSurfaceVariant
                            val primaryControlTint = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface

                            // Previous Track
                            IconButton(
                                onClick = onPrevious,
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SkipPrevious,
                                    contentDescription = "Previous",
                                    tint = secondaryControlTint,
                                    modifier = Modifier.size(19.dp)
                                )
                            }

                            // Play/Pause Action
                            IconButton(
                                onClick = onTogglePlayPause,
                                modifier = Modifier
                                    .size(34.dp)
                                    .testTag("mini_audio_play_pause")
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = if (isPlaying) "Pause" else "Play",
                                    tint = primaryControlTint,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            // Next Track
                            IconButton(
                                onClick = onNext,
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SkipNext,
                                    contentDescription = "Next",
                                    tint = secondaryControlTint,
                                    modifier = Modifier.size(19.dp)
                                )
                            }

                            // Close Action
                            IconButton(
                                onClick = onClose,
                                modifier = Modifier
                                    .size(30.dp)
                                    .testTag("mini_audio_close")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close",
                                    tint = secondaryControlTint,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        // Bottom progress indicator
                        LinearProgressIndicator(
                            progress = { progressFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.dp),
                            color = NovaAccent,
                            trackColor = if (isDark) Color.White.copy(alpha = 0.14f) else Color(0x33FFFFFF)
                        )
                    }
                }
            }
        }
    }
}
