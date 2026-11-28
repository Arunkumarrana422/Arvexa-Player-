package com.example.ui.components

import android.app.Activity
import android.content.ContentUris
import android.net.Uri
import android.os.Build
import coil.compose.AsyncImage
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.math.absoluteValue
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.AudioRepeatMode
import com.example.domain.model.Song
import com.example.domain.model.Video
import com.example.player.AudioPlayerManager
import com.example.ui.screens.getSongFallbackGradient
import com.example.ui.theme.NovaAccent
import com.example.ui.theme.nightGlassBorder
import com.example.ui.theme.isNightMode
import androidx.compose.foundation.BorderStroke
import com.example.ui.theme.NovaPrimary
import com.example.ui.theme.NovaSecondary

@Composable
fun FullMusicPlayerBottomSheet(
    audioPlayerManager: AudioPlayerManager,
    onDismiss: () -> Unit
) {
    val song by audioPlayerManager.currentSong.collectAsState()
    val isPlaying by audioPlayerManager.isPlaying.collectAsState()
    val currentPositionMs by audioPlayerManager.currentPositionMs.collectAsState()
    val durationMs by audioPlayerManager.durationMs.collectAsState()
    val isShuffle by audioPlayerManager.isShuffle.collectAsState()
    val repeatMode by audioPlayerManager.repeatMode.collectAsState()
    val playbackSpeed by audioPlayerManager.playbackSpeed.collectAsState()
    val sleepTimerMinutes by audioPlayerManager.sleepTimerMinutes.collectAsState()
    val queue by audioPlayerManager.queue.collectAsState()
    val queueIndex by audioPlayerManager.queueIndex.collectAsState()

    FullMusicPlayerBottomSheet(
        audioPlayerManager = audioPlayerManager,
        song = song,
        isPlaying = isPlaying,
        currentPositionMs = currentPositionMs,
        durationMs = durationMs,
        isShuffle = isShuffle,
        repeatMode = repeatMode,
        playbackSpeed = playbackSpeed,
        sleepTimerMinutes = sleepTimerMinutes,
        queue = queue,
        queueIndex = queueIndex,
        onClose = onDismiss,
        onToggleFavorite = { audioPlayerManager.toggleFavorite(it) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullMusicPlayerBottomSheet(
    audioPlayerManager: AudioPlayerManager,
    song: Song?,
    isPlaying: Boolean,
    currentPositionMs: Long,
    durationMs: Long,
    isShuffle: Boolean,
    repeatMode: AudioRepeatMode,
    playbackSpeed: Float,
    sleepTimerMinutes: Int?,
    queue: List<Song>,
    queueIndex: Int,
    onClose: () -> Unit,
    onToggleFavorite: (Song) -> Unit
) {
    if (song == null) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showQueueSheet by remember { mutableStateOf(false) }
    var showEqualizerSheet by remember { mutableStateOf(false) }
    var showSpeedSheet by remember { mutableStateOf(false) }
    var showSleepTimerSheet by remember { mutableStateOf(false) }

    val isEqualizerEnabled by audioPlayerManager.isEqualizerEnabled.collectAsState()

    var isUserScrubbing by remember { mutableStateOf(false) }
    var scrubPositionMs by remember { mutableFloatStateOf(0f) }

    val effectivePos = if (isUserScrubbing) scrubPositionMs.toLong() else currentPositionMs
    val effectiveDur = if (durationMs > 0) durationMs else song.durationMs.coerceAtLeast(1L)

    // Rotating vinyl disc animation
    val infiniteTransition = rememberInfiniteTransition(label = "vinyl_spin")
    val spinAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spin"
    )

    val isDark = isNightMode()
    // Music Player always uses default Dark Mode (deep blurred backdrop + crisp white text) regardless of system Light/Dark mode
    val useDeepBackdropWithWhiteText = true
    val ambientStyle = rememberSongAmbientStyle(song)
    val adaptiveColors = remember(useDeepBackdropWithWhiteText) {
        resolvePlayerAdaptiveColors(useLightText = useDeepBackdropWithWhiteText)
    }

    val isAnyPlayerSheetOpen = showQueueSheet || showEqualizerSheet || showSpeedSheet || showSleepTimerSheet
    val playerBackdropBlur by animateDpAsState(
        targetValue = if (isAnyPlayerSheetOpen) 12.dp else 0.dp,
        animationSpec = tween(durationMillis = 260),
        label = "player_eq_backdrop_blur"
    )

    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = sheetState,
        shape = RectangleShape,
        containerColor = Color.Transparent,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        dragHandle = null,
        modifier = Modifier.fillMaxSize().testTag("full_music_player_sheet")
    ) {
        ForceWhiteSystemBars()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (playerBackdropBlur > 0.dp && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Modifier.blur(playerBackdropBlur)
                    } else {
                        Modifier
                    }
                )
        ) {
            MusicPlayerAmbientBackground(
                style = ambientStyle,
                useDeepBackdrop = useDeepBackdropWithWhiteText,
                modifier = Modifier.fillMaxSize()
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Minimize",
                            tint = adaptiveColors.primaryText,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "PLAYING FROM LIBRARY",
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 1.2.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = adaptiveColors.primaryText
                        )
                        Text(
                            text = song.folderName,
                            style = MaterialTheme.typography.bodySmall,
                            color = adaptiveColors.secondaryText
                        )
                    }

                    IconButton(onClick = { showQueueSheet = true }, modifier = Modifier.clip(CircleShape)) {
                        Icon(
                            imageVector = Icons.Default.QueueMusic,
                            contentDescription = "Queue",
                            tint = adaptiveColors.primaryText
                        )
                    }
                }

            Spacer(modifier = Modifier.height(12.dp))

            val pagerState = rememberPagerState(
                initialPage = queueIndex.coerceIn(0, (queue.size - 1).coerceAtLeast(0))
            ) {
                queue.size.coerceAtLeast(1)
            }

            LaunchedEffect(queueIndex) {
                if (queueIndex >= 0 && queueIndex < queue.size && pagerState.currentPage != queueIndex) {
                    pagerState.animateScrollToPage(queueIndex)
                }
            }

            LaunchedEffect(pagerState.currentPage) {
                if (queue.isNotEmpty() && pagerState.currentPage != queueIndex && pagerState.currentPage < queue.size) {
                    val targetSong = queue[pagerState.currentPage]
                    if (targetSong.id != song.id) {
                        audioPlayerManager.playSong(targetSong, queue, pagerState.currentPage)
                    }
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
            ) { page ->
                val pagerSong = queue.getOrNull(page) ?: song
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                                scaleX = 1f - (pageOffset.absoluteValue * 0.1f).coerceIn(0f, 0.15f)
                                scaleY = 1f - (pageOffset.absoluteValue * 0.1f).coerceIn(0f, 0.15f)
                                alpha = 1f - (pageOffset.absoluteValue * 0.3f).coerceIn(0f, 0.5f)
                            },
                        shape = RoundedCornerShape(24.dp),
                        border = nightGlassBorder(intensity = 1.3f),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 8.dp else 12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        SongArtworkView(
                            song = pagerSong,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                            placeholder = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MusicNote,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                        modifier = Modifier.size(64.dp)
                                    )
                                }
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Shuffle & Repeat Controls (Moved above song title where music bar was)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { audioPlayerManager.toggleShuffle() },
                    modifier = Modifier.clip(CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Shuffle,
                        contentDescription = "Shuffle",
                        tint = if (isShuffle) NovaAccent else adaptiveColors.inactiveIcon,
                        modifier = Modifier.size(24.dp)
                    )
                }

                IconButton(
                    onClick = { audioPlayerManager.cycleRepeatMode() },
                    modifier = Modifier.clip(CircleShape)
                ) {
                    Icon(
                        imageVector = when (repeatMode) {
                            AudioRepeatMode.ONE -> Icons.Default.RepeatOne
                            else -> Icons.Default.Repeat
                        },
                        contentDescription = repeatMode.label,
                        tint = if (repeatMode != AudioRepeatMode.OFF) NovaAccent else adaptiveColors.inactiveIcon,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Song Title & Artist & Favorite (Adjusted below Visualizer)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        ),
                        color = adaptiveColors.primaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${song.artist} • ${song.album}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = adaptiveColors.secondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Seek Bar & Timestamps
            Column(modifier = Modifier.fillMaxWidth()) {
                Slider(
                    value = effectivePos.toFloat(),
                    onValueChange = {
                        isUserScrubbing = true
                        scrubPositionMs = it
                    },
                    onValueChangeFinished = {
                        isUserScrubbing = false
                        audioPlayerManager.seekTo(scrubPositionMs.toLong())
                    },
                    valueRange = 0f..effectiveDur.toFloat().coerceAtLeast(1f),
                    colors = SliderDefaults.colors(
                        thumbColor = NovaAccent,
                        activeTrackColor = NovaAccent,
                        inactiveTrackColor = adaptiveColors.sliderInactiveTrack
                    ),
                    thumb = {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .background(
                                    color = NovaAccent,
                                    shape = CircleShape
                                )
                        )
                    },
                    track = { sliderState ->
                        SliderDefaults.Track(
                            sliderState = sliderState,
                            modifier = Modifier.height(3.5.dp),
                            colors = SliderDefaults.colors(
                                activeTrackColor = NovaAccent,
                                inactiveTrackColor = adaptiveColors.sliderInactiveTrack
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = Video.formatDuration(effectivePos),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = adaptiveColors.secondaryText
                    )
                    Text(
                        text = Video.formatDuration(effectiveDur),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = adaptiveColors.secondaryText
                    )
                }
            }

            // Main Playback Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Prev Track
                IconButton(
                    onClick = { audioPlayerManager.previousSong() },
                    modifier = Modifier.clip(CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipPrevious,
                        contentDescription = "Previous",
                        tint = adaptiveColors.primaryText,
                        modifier = Modifier.size(32.dp)
                    )
                }

                // Rewind 10s
                IconButton(
                    onClick = { audioPlayerManager.seekBy(-10000L) },
                    modifier = Modifier.clip(CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Replay10,
                        contentDescription = "Rewind 10s",
                        tint = adaptiveColors.primaryText,
                        modifier = Modifier.size(28.dp)
                    )
                }

                // Big Play / Pause Button with circle ripple
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(NovaPrimary, NovaAccent))
                        )
                        .clickable { audioPlayerManager.togglePlayPause() }
                        .testTag("full_player_play_pause_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }

                // Forward 10s
                IconButton(
                    onClick = { audioPlayerManager.seekBy(10000L) },
                    modifier = Modifier.clip(CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Forward10,
                        contentDescription = "Forward 10s",
                        tint = adaptiveColors.primaryText,
                        modifier = Modifier.size(28.dp)
                    )
                }

                // Next Track
                IconButton(
                    onClick = { audioPlayerManager.nextSong() },
                    modifier = Modifier.clip(CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Next",
                        tint = adaptiveColors.primaryText,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            // Bottom Tools Toolbar (Speed, Equalizer, Sleep Timer) with Frosted Glass Pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Speed Capsule
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = adaptiveColors.pillBackground,
                    border = BorderStroke(1.dp, adaptiveColors.pillBorder),
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { showSpeedSheet = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Speed,
                            contentDescription = null,
                            tint = NovaAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${playbackSpeed}x",
                            color = adaptiveColors.primaryText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Equalizer Capsule
                val eqCapsuleBg = if (isEqualizerEnabled) adaptiveColors.activePillBackground else adaptiveColors.pillBackground
                val eqCapsuleBorder = if (isEqualizerEnabled) BorderStroke(1.dp, NovaAccent.copy(alpha = 0.8f)) else BorderStroke(1.dp, adaptiveColors.pillBorder)
                val eqTextColor = if (isEqualizerEnabled) NovaAccent else adaptiveColors.primaryText
                val eqIconTint = if (isEqualizerEnabled) NovaAccent else adaptiveColors.primaryText

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = eqCapsuleBg,
                    border = eqCapsuleBorder,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { showEqualizerSheet = true }
                        .testTag("full_player_equalizer_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = null,
                            tint = eqIconTint,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Equalizer",
                            color = eqTextColor,
                            fontSize = 12.sp,
                            fontWeight = if (isEqualizerEnabled) FontWeight.Bold else FontWeight.SemiBold
                        )
                    }
                }

                // Sleep Timer Capsule
                val isTimerActive = sleepTimerMinutes != null
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isTimerActive) adaptiveColors.activePillBackground else adaptiveColors.pillBackground,
                    border = if (isTimerActive) BorderStroke(1.dp, NovaAccent.copy(alpha = 0.8f)) else BorderStroke(1.dp, adaptiveColors.pillBorder),
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { showSleepTimerSheet = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = null,
                            tint = if (isTimerActive) NovaAccent else adaptiveColors.primaryText,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isTimerActive) "${sleepTimerMinutes}m" else "Timer",
                            color = if (isTimerActive) NovaAccent else adaptiveColors.primaryText,
                            fontSize = 12.sp,
                            fontWeight = if (isTimerActive) FontWeight.Bold else FontWeight.SemiBold
                        )
                    }
                }
            }
        }
        }
    }

    // Queue Sheet (Transparent Frosted Glass, expandable to top like Equalizer)
    if (showQueueSheet) {
        val queueSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
        ModalBottomSheet(
            onDismissRequest = { showQueueSheet = false },
            sheetState = queueSheetState,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            containerColor = Color.Transparent,
            scrimColor = Color.Black.copy(alpha = 0.14f),
            contentColor = Color.White,
            dragHandle = null
        ) {
            ForceWhiteSystemBars()
            FrostedGlassSheetBox(useDarkGlass = true) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = "Playing Queue (${queue.size} songs)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        itemsIndexed(queue) { index, qSong ->
                            val isItemPlaying = index == queueIndex
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (isItemPlaying) NovaAccent.copy(alpha = 0.18f) else Color.Transparent
                                    )
                                    .clickable {
                                        audioPlayerManager.playSong(qSong, queue, index)
                                        showQueueSheet = false
                                    }
                                    .padding(horizontal = 8.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isItemPlaying) {
                                    NowPlayingEqualizer(modifier = Modifier.size(18.dp), barColor = NovaAccent)
                                } else {
                                    Text(
                                        text = "${index + 1}",
                                        color = Color.White.copy(alpha = 0.65f),
                                        fontSize = 12.sp,
                                        modifier = Modifier.width(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = qSong.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (isItemPlaying) NovaAccent else Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = qSong.artist,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.72f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = qSong.durationFormatted,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.72f)
                                )
                            }
                            if (index < queue.lastIndex) {
                                HorizontalDivider(
                                    color = Color.White.copy(alpha = 0.12f),
                                    thickness = 0.6.dp,
                                    modifier = Modifier.padding(start = 38.dp, end = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Equalizer Sheet (Transparent Frosted Glass, Dark Mode)
    if (showEqualizerSheet) {
        val eqSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
        ModalBottomSheet(
            onDismissRequest = { showEqualizerSheet = false },
            sheetState = eqSheetState,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            containerColor = Color.Transparent,
            scrimColor = Color.Black.copy(alpha = 0.14f),
            contentColor = Color.White,
            dragHandle = null
        ) {
            ForceWhiteSystemBars()
            FrostedGlassEqualizerContainer(
                onDismiss = { showEqualizerSheet = false },
                isForVideo = false,
                forceDarkGlass = true
            )
        }
    }

    // Speed Sheet (Transparent Frosted Glass + Pill Shape Buttons)
    if (showSpeedSheet) {
        val speedSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
        ModalBottomSheet(
            onDismissRequest = { showSpeedSheet = false },
            sheetState = speedSheetState,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            containerColor = Color.Transparent,
            scrimColor = Color.Black.copy(alpha = 0.14f),
            contentColor = Color.White,
            dragHandle = null
        ) {
            ForceWhiteSystemBars()
            FrostedGlassSheetBox(useDarkGlass = true) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = "Playback Speed",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    val speeds = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
                    speeds.forEach { spd ->
                        val isSelected = playbackSpeed == spd
                        val cardBorder = if (isSelected) {
                            BorderStroke(1.5.dp, NovaAccent)
                        } else {
                            BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
                        }
                        val cardBg = if (isSelected) {
                            NovaAccent.copy(alpha = 0.24f)
                        } else {
                            Color.White.copy(alpha = 0.10f)
                        }
                        Card(
                            onClick = {
                                audioPlayerManager.setSpeed(spd)
                                showSpeedSheet = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(containerColor = cardBg),
                            border = cardBorder,
                            shape = CircleShape
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 13.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${spd}x ${if (spd == 1.0f) "(Normal)" else ""}",
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) NovaAccent else Color.White
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }

    // Sleep Timer Sheet (Transparent Frosted Glass + Pill Shape Buttons)
    if (showSleepTimerSheet) {
        val sleepSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
        ModalBottomSheet(
            onDismissRequest = { showSleepTimerSheet = false },
            sheetState = sleepSheetState,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            containerColor = Color.Transparent,
            scrimColor = Color.Black.copy(alpha = 0.14f),
            contentColor = Color.White,
            dragHandle = null
        ) {
            ForceWhiteSystemBars()
            FrostedGlassSheetBox(useDarkGlass = true) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = "Music Sleep Timer",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    val timers = listOf(null to "Off", 15 to "15 minutes", 30 to "30 minutes", 45 to "45 minutes", 60 to "60 minutes")
                    timers.forEach { (mins, label) ->
                        val isSelected = sleepTimerMinutes == mins
                        val cardBorder = if (isSelected) {
                            BorderStroke(1.5.dp, NovaAccent)
                        } else {
                            BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
                        }
                        val cardBg = if (isSelected) {
                            NovaAccent.copy(alpha = 0.24f)
                        } else {
                            Color.White.copy(alpha = 0.10f)
                        }
                        Card(
                            onClick = {
                                audioPlayerManager.setSleepTimer(mins)
                                showSleepTimerSheet = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(containerColor = cardBg),
                            border = cardBorder,
                            shape = CircleShape
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 13.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = label,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) NovaAccent else Color.White
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
fun DynamicMusicVisualizer(
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val barCount = 28
    val infiniteTransition = rememberInfiniteTransition(label = "music_visualizer")
    
    val phase1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase1"
    )
    val phase2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase2"
    )
    val beatPulse by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(420, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "beatPulse"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
            .padding(horizontal = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until barCount) {
            val normalizedPos = (i.toFloat() / (barCount - 1)) * 2f - 1f
            val envelope = (1f - (normalizedPos * normalizedPos * 0.52f)).coerceIn(0.35f, 1f)
            
            val wave1 = kotlin.math.sin(phase1 + i * 0.45f)
            val wave2 = kotlin.math.cos(phase2 - i * 0.62f)
            val dynamicFactor = ((wave1 * 0.5f + wave2 * 0.5f + 1f) * 0.5f).coerceIn(0.15f, 1f)
            
            val targetHeightDp = if (isPlaying) {
                (6f + 25f * envelope * dynamicFactor * (0.65f + 0.35f * beatPulse)).dp
            } else {
                (3.5f + 2f * envelope).dp
            }

            val animatedHeight by animateDpAsState(
                targetValue = targetHeightDp,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "bar_h_$i"
            )

            Box(
                modifier = Modifier
                    .width(3.2.dp)
                    .height(animatedHeight)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                NovaAccent,
                                NovaSecondary,
                                NovaPrimary
                            )
                        )
                    )
            )
        }
    }
}

@Composable
private fun ForceWhiteSystemBars() {
    val view = LocalView.current
    val context = LocalContext.current
    if (!view.isInEditMode) {
        SideEffect {
            val applyWhiteIcons = {
                val dialogWindow = (view.parent as? DialogWindowProvider)?.window
                if (dialogWindow != null) {
                    val controller = WindowCompat.getInsetsController(dialogWindow, view)
                    controller.isAppearanceLightStatusBars = false
                    controller.isAppearanceLightNavigationBars = false
                }
                val activityWindow = (context as? Activity)?.window
                if (activityWindow != null) {
                    val controller = WindowCompat.getInsetsController(activityWindow, activityWindow.decorView)
                    controller.isAppearanceLightStatusBars = false
                    controller.isAppearanceLightNavigationBars = false
                }
            }
            applyWhiteIcons()
            view.post { applyWhiteIcons() }
        }
    }
}
