package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import kotlin.math.absoluteValue
import com.example.ui.components.VideoThumbnailView
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.domain.model.Playlist
import com.example.domain.model.Video
import com.example.domain.model.VideoFolder
import com.example.ui.components.NovaPullToRefreshBox
import com.example.ui.components.VideoCard
import com.example.ui.theme.NovaAccent
import com.example.ui.theme.nightGlassBorder
import com.example.ui.theme.NovaPrimary
import com.example.ui.theme.NovaSecondary

@Composable
fun HomeScreen(
    continueWatching: List<Video>,
    recentVideos: List<Video>,
    featuredStreams: List<Video>,
    folders: List<VideoFolder>,
    playlists: List<Playlist>,
    allVideosCount: Int,
    currentPlayingVideoId: String? = null,
    isPlaying: Boolean = false,
    currentPosMs: Long = 0L,
    onPlayVideo: (Video, List<Video>) -> Unit,
    onNavigateToMusic: () -> Unit,
    onNavigateToVideos: () -> Unit,
    onNavigateToFolders: () -> Unit,
    onNavigateToPlaylists: () -> Unit,
    onNavigateToFavorites: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onToggleFavorite: (Video) -> Unit,
    onAddToPlaylist: (Video) -> Unit,
    onShowVideoInfo: (Video) -> Unit,
    onDeleteVideo: (String) -> Unit,
    onShowEqualizer: () -> Unit = {},
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {},
    isMiniPlayerActive: Boolean = false,
    selectedVideoIds: Set<String> = emptySet(),
    onToggleVideoSelection: (String) -> Unit = {}
) {
    val latestPlayedVideoId = androidx.compose.runtime.remember(recentVideos, continueWatching, currentPlayingVideoId) {
        if (currentPlayingVideoId != null) {
            currentPlayingVideoId
        } else {
            (recentVideos + continueWatching).filter { it.lastPlayedTimestamp > 0L }.maxByOrNull { it.lastPlayedTimestamp }?.id
        }
    }

    NovaPullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_screen_content"),
        contentPadding = PaddingValues(bottom = if (isMiniPlayerActive) 86.dp else 24.dp)
    ) {
        // QUICK ACTION PILL BUTTONS (Horizontally scrollable, isolated from parent tab HorizontalPager)
        item {
            val blockParentHorizontalScroll = remember {
                object : NestedScrollConnection {
                    override fun onPostScroll(
                        consumed: Offset,
                        available: Offset,
                        source: NestedScrollSource
                    ): Offset = Offset(x = available.x, y = 0f)

                    override suspend fun onPostFling(
                        consumed: Velocity,
                        available: Velocity
                    ): Velocity = Velocity(x = available.x, y = 0f)
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .nestedScroll(blockParentHorizontalScroll)
            ) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        QuickActionButton(
                            icon = Icons.Default.LibraryMusic,
                            label = "Music Player",
                            gradient = listOf(NovaPrimary, NovaSecondary),
                            onClick = onNavigateToMusic
                        )
                    }
                    item {
                        QuickActionButton(
                            icon = Icons.Default.History,
                            label = "Recent",
                            gradient = listOf(Color(0xFF06B6D4), Color(0xFF3B82F6)),
                            onClick = onNavigateToHistory
                        )
                    }
                    item {
                        QuickActionButton(
                            icon = Icons.Default.Folder,
                            label = "Folders",
                            gradient = listOf(NovaSecondary, NovaAccent),
                            onClick = onNavigateToFolders
                        )
                    }
                    item {
                        QuickActionButton(
                            icon = Icons.Default.Favorite,
                            label = "Favorites",
                            gradient = listOf(Color(0xFFE11D48), Color(0xFFF43F5E)),
                            onClick = onNavigateToFavorites
                        )
                    }
                }
            }
        }

        // CONTINUE WATCHING SECTION (Card Carousel matching Video 2)
        if (continueWatching.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Continue Watching",
                    subtitle = "Resume where you left off",
                    actionText = "See History",
                    onActionClick = onNavigateToHistory
                )

                val coroutineScope = rememberCoroutineScope()
                val cardWidth = 245.dp

                val realCount = continueWatching.size
                val initialPageIndex = androidx.compose.runtime.remember(continueWatching, latestPlayedVideoId) {
                    val idx = continueWatching.indexOfFirst { it.id == latestPlayedVideoId }
                    if (idx >= 0) idx else 0
                }
                val initialPage = androidx.compose.runtime.remember(realCount, initialPageIndex) {
                    if (realCount > 0) {
                        (5_000 / realCount) * realCount + initialPageIndex
                    } else 0
                }
                val pagerState = rememberPagerState(
                    initialPage = initialPage,
                    pageCount = { if (realCount > 0) 10_000 else 0 }
                )

                androidx.compose.runtime.LaunchedEffect(latestPlayedVideoId, realCount) {
                    if (realCount > 0 && latestPlayedVideoId != null) {
                        val targetIndex = continueWatching.indexOfFirst { it.id == latestPlayedVideoId }
                        if (targetIndex >= 0) {
                            val currentPage = pagerState.currentPage
                            val currentModulo = currentPage % realCount
                            var diff = targetIndex - currentModulo
                            if (diff > realCount / 2) diff -= realCount
                            if (diff < -realCount / 2) diff += realCount
                            val targetPage = currentPage + diff
                            if (currentPage != targetPage) {
                                pagerState.animateScrollToPage(targetPage)
                            }
                        }
                    }
                }

                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val horizontalPadding = ((maxWidth - cardWidth) / 2).coerceAtLeast(16.dp)
                    HorizontalPager(
                        state = pagerState,
                        pageSize = androidx.compose.foundation.pager.PageSize.Fixed(cardWidth),
                        contentPadding = PaddingValues(horizontal = horizontalPadding),
                        pageSpacing = 12.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                            .testTag("continue_watching_carousel")
                    ) { page ->
                    val actualIndex = if (realCount > 0) page % realCount else 0
                    val video = continueWatching.getOrNull(actualIndex) ?: return@HorizontalPager
                    val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
                    val progressFraction = (1f - pageOffset.coerceIn(0f, 1f))
                    val scale = 0.88f + (0.12f * progressFraction)
                    val alpha = 0.70f + (0.30f * progressFraction)
                    val isCentered = (pagerState.currentPage == page)

                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                this.alpha = alpha
                            }
                            .clip(RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        ContinueWatchingCard(
                            video = video,
                            isCurrentlyPlaying = (currentPlayingVideoId == video.id && isPlaying),
                            isLatestPlayed = (video.id == latestPlayedVideoId),
                            isCentered = isCentered,
                            currentPosMs = currentPosMs,
                            onClick = {
                                if (isCentered) {
                                    onPlayVideo(video, continueWatching)
                                } else {
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(page)
                                    }
                                }
                            }
                        )
                    }
                    }
                }
            }
        }

        // RECENT VIDEOS / ALL VIDEOS SECTION
        if (recentVideos.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Your Videos",
                    subtitle = "$allVideosCount videos on device",
                    actionText = "View All",
                    onActionClick = onNavigateToVideos
                )
            }

            val previewVideos = recentVideos.take(6)
            val isSelectionMode = selectedVideoIds.isNotEmpty()
            itemsIndexed(previewVideos, key = { _, video -> video.id }) { index, video ->
                val isSelected = video.id in selectedVideoIds
                VideoCard(
                    video = video,
                    onClick = {
                        if (isSelectionMode) {
                            onToggleVideoSelection(video.id)
                        } else {
                            onPlayVideo(video, recentVideos)
                        }
                    },
                    isCurrentlyPlaying = (currentPlayingVideoId == video.id && isPlaying),
                    isLatestPlayed = (video.id == latestPlayedVideoId),
                    currentPosMs = currentPosMs,
                    onToggleFavorite = { onToggleFavorite(video) },
                    onAddToPlaylist = { onAddToPlaylist(video) },
                    onShowInfo = { onShowVideoInfo(video) },
                    onDelete = { onDeleteVideo(video.id) },
                    isSelectionMode = isSelectionMode,
                    isSelected = isSelected,
                    onLongClick = { onToggleVideoSelection(video.id) }
                )
                if (index < previewVideos.lastIndex) {
                    com.example.ui.components.ListItemDivider(modifier = Modifier.padding(start = 164.dp, end = 16.dp))
                }
            }
        }

        // QUICK STATS BANNER
        item {
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(14.dp),
                border = nightGlassBorder(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatItem(icon = Icons.Default.Videocam, value = "$allVideosCount", label = "Videos")
                    StatItem(icon = Icons.Default.Folder, value = "${folders.size}", label = "Folders")
                    StatItem(icon = Icons.Default.PlaylistPlay, value = "${playlists.size}", label = "Playlists")
                }
            }
        }
    }
    }
}

@Composable
private fun QuickActionButton(
    icon: ImageVector,
    label: String,
    gradient: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier
            .height(40.dp)
            .testTag("quick_action_$label"),
        shape = CircleShape,
        border = nightGlassBorder(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(start = 5.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(gradient), shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(7.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 12.5.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    subtitle: String,
    actionText: String? = null,
    onActionClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (actionText != null) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = actionText,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = NovaAccent
                )
                Spacer(modifier = Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = NovaAccent,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun ContinueWatchingCard(
    video: Video,
    isCurrentlyPlaying: Boolean = false,
    isLatestPlayed: Boolean = false,
    isCentered: Boolean = false,
    currentPosMs: Long = 0L,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(14.dp)
    val isPartiallyWatched = video.isPartiallyWatched || (video.lastPositionMs > 5000L && video.progressFraction in 0.02f..0.95f)
    val halfWatchedColor = NovaAccent
    val titleColor = when {
        isCurrentlyPlaying -> NovaAccent
        isLatestPlayed -> NovaAccent
        else -> MaterialTheme.colorScheme.onSurface
    }

    val isDark = com.example.ui.theme.isNightMode()
    val cardBorder = when {
        isCurrentlyPlaying -> androidx.compose.foundation.BorderStroke(1.5.dp, NovaAccent)
        isDark -> nightGlassBorder()
        else -> androidx.compose.foundation.BorderStroke(0.8.dp, Color(0xFFE2E8F0))
    }

    Card(
        onClick = onClick,
        modifier = modifier
            .width(245.dp)
            .clip(cardShape)
            .testTag("continue_card_${video.id}"),
        shape = cardShape,
        border = cardBorder,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isCentered) 1.dp else 0.dp
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth().clip(cardShape)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(125.dp)
                    .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
            ) {
                VideoThumbnailView(
                    video = video,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                )

                if (isCurrentlyPlaying) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0x88000000)),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = Modifier
                                .background(Color(0xCC000000), RoundedCornerShape(6.dp))
                                .padding(horizontal = 7.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            com.example.ui.components.NowPlayingEqualizer(barColor = NovaAccent)
                            Text(
                                text = "PLAYING",
                                color = NovaAccent,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(listOf(Color.Transparent, Color(0x99000000)))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(NovaPrimary.copy(alpha = 0.85f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                val activePos = if (isCurrentlyPlaying) currentPosMs else video.lastPositionMs
                val activeFraction = if (video.durationMs > 0) (activePos.toFloat() / video.durationMs.toFloat()).coerceIn(0f, 1f) else video.progressFraction
                if (activePos > 0 || isCurrentlyPlaying) {
                    LinearProgressIndicator(
                        progress = { activeFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.5.dp)
                            .align(Alignment.BottomCenter),
                        color = NovaAccent,
                        trackColor = Color(0x55FFFFFF)
                    )
                }
            }

            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${Video.formatDuration(video.lastPositionMs)} / ${video.durationFormatted}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isPartiallyWatched) halfWatchedColor else NovaAccent,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "${(video.progressFraction * 100).toInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = halfWatchedColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun FeaturedStreamCard(
    video: Video,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(240.dp)
            .clickable(onClick = onClick)
            .testTag("featured_stream_${video.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(125.dp)
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF1E1B4B), Color(0xFF0F172A))
                        )
                    )
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(video.uri)
                        .crossfade(true)
                        .build(),
                    contentDescription = video.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Stream Format Badge
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .background(NovaPrimary, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = video.containerFormat,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .background(Color(0xCC000000), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = video.durationFormatted,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = video.folderName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun StatItem(
    icon: ImageVector,
    value: String,
    label: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = NovaAccent, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp
        )
    }
}
