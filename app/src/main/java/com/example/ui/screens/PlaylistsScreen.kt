package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.Playlist
import com.example.domain.model.Video
import com.example.ui.components.EmptyStateView
import com.example.ui.components.DeletePlaylistConfirmDialog
import com.example.ui.components.AddVideosScreen
import com.example.ui.components.ListItemDivider
import com.example.ui.components.NovaPullToRefreshBox
import com.example.ui.components.PlaylistCard
import com.example.ui.components.VideoCard
import com.example.ui.components.VideoSelectionHeader
import com.example.ui.theme.NovaAccent
import com.example.ui.theme.NovaPrimary
import com.example.ui.theme.isNightMode
import com.example.ui.theme.nightGlassBorder
import com.example.ui.utils.shareVideos
import kotlinx.coroutines.flow.Flow

@Composable
fun CreatePlaylistPillButton(
    onClick: () -> Unit,
    text: String = "Create New Playlist",
    modifier: Modifier = Modifier
) {
    val isDark = isNightMode()

    // Theme-reactive high-contrast styling in Light Mode
    val lightBg = lerp(Color.White, NovaAccent, 0.13f)
    val lightBorder = NovaAccent.copy(alpha = 0.80f)
    val lightContent = lerp(NovaAccent, Color.Black, 0.34f)

    // Glowing metallic glass effect in Dark / Night Mode
    val darkBgGradient = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.09f),
            NovaAccent.copy(alpha = 0.14f),
            Color(0x350B1020)
        )
    )
    val darkContent = NovaAccent

    val glassBorder = nightGlassBorder(intensity = 1.35f) ?: BorderStroke(1.2.dp, lightBorder)

    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("create_playlist_btn"),
        shape = RoundedCornerShape(50),
        color = if (isDark) Color(0xFF131B2E).copy(alpha = 0.75f) else lightBg,
        border = if (isDark) glassBorder else BorderStroke(1.5.dp, lightBorder),
        shadowElevation = if (isDark) 0.dp else 2.dp
    ) {
        Box(
            modifier = if (isDark) Modifier.background(darkBgGradient) else Modifier
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 13.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = if (isDark) darkContent else lightContent,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        letterSpacing = 0.3.sp
                    ),
                    color = if (isDark) darkContent else lightContent
                )
            }
        }
    }
}

@Composable
fun PlaylistsScreen(
    playlists: List<Playlist>,
    selectedPlaylist: Playlist?,
    playlistVideosFlow: ((Long) -> Flow<List<Video>>)?,
    allVideos: List<Video> = emptyList(),
    currentPlayingVideoId: String? = null,
    isPlaying: Boolean = false,
    currentPosMs: Long = 0L,
    onSelectPlaylist: (Playlist?) -> Unit,
    onCreatePlaylistClick: () -> Unit,
    onDeletePlaylist: (Long) -> Unit,
    onRemoveFromPlaylist: (Long, String) -> Unit,
    onAddVideosToPlaylist: ((Long, List<Video>) -> Unit)? = null,
    onPlayVideo: (Video, List<Video>) -> Unit,
    onToggleFavorite: (Video) -> Unit,
    onAddToPlaylist: (Video) -> Unit,
    onShowVideoInfo: (Video) -> Unit,
    onToggleFavoritesBatch: (List<Video>) -> Unit = {},
    onToggleBottomBarVisibility: ((Boolean) -> Unit)? = null,
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {},
    isMiniPlayerActive: Boolean = false,
    listState: LazyListState = rememberLazyListState()
) {
    val context = LocalContext.current
    val currentSelectedPlaylist = remember(selectedPlaylist, playlists) {
        selectedPlaylist?.let { sp -> playlists.find { it.id == sp.id } ?: sp }
    }

    if (currentSelectedPlaylist != null && playlistVideosFlow != null) {
        val playlistVideos by playlistVideosFlow(currentSelectedPlaylist.id).collectAsState(initial = emptyList())
        var showDeleteConfirm by remember { mutableStateOf(false) }
        var showMultiSelectAdd by remember { mutableStateOf(false) }
        var selectedVideoIds by remember(currentSelectedPlaylist.id) { mutableStateOf(setOf<String>()) }

        LaunchedEffect(playlistVideos) {
            if (selectedVideoIds.isNotEmpty()) {
                val validIds = playlistVideos.map { it.id }.toSet()
                selectedVideoIds = selectedVideoIds.intersect(validIds)
            }
        }

        val selectedVideos = remember(playlistVideos, selectedVideoIds) {
            playlistVideos.filter { it.id in selectedVideoIds }
        }
        val isSelectionMode = selectedVideos.isNotEmpty()

        fun toggleSelection(videoId: String) {
            selectedVideoIds = if (videoId in selectedVideoIds) {
                selectedVideoIds - videoId
            } else {
                selectedVideoIds + videoId
            }
        }

        if (showDeleteConfirm) {
            DeletePlaylistConfirmDialog(
                playlistName = currentSelectedPlaylist.name,
                onDismiss = { showDeleteConfirm = false },
                onConfirm = {
                    showDeleteConfirm = false
                    onDeletePlaylist(currentSelectedPlaylist.id)
                    onSelectPlaylist(null)
                }
            )
        }

        if (showMultiSelectAdd) {
            DisposableEffect(Unit) {
                onToggleBottomBarVisibility?.invoke(false)
                onDispose {
                    onToggleBottomBarVisibility?.invoke(true)
                }
            }
            AddVideosScreen(
                allVideos = allVideos,
                existingVideoIds = playlistVideos.map { it.id }.toSet(),
                onBack = { showMultiSelectAdd = false },
                onAddVideos = { videos ->
                    showMultiSelectAdd = false
                    onAddVideosToPlaylist?.invoke(currentSelectedPlaylist.id, videos)
                }
            )
            return
        }

        BackHandler {
            if (isSelectionMode) {
                selectedVideoIds = emptySet()
            } else {
                onSelectPlaylist(null)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag("playlist_detail_screen")
        ) {
            // Header
            if (isSelectionMode) {
                VideoSelectionHeader(
                    selectedCount = selectedVideos.size,
                    allFavorites = selectedVideos.all { it.isFavorite },
                    showInfoAction = (selectedVideos.size == 1),
                    onClearSelection = { selectedVideoIds = emptySet() },
                    onShare = { shareVideos(context, selectedVideos) },
                    onToggleFavorite = { onToggleFavoritesBatch(selectedVideos) },
                    onShowInfo = { selectedVideos.singleOrNull()?.let { onShowVideoInfo(it) } },
                    onDelete = {
                        selectedVideos.forEach { video ->
                            onRemoveFromPlaylist(currentSelectedPlaylist.id, video.id)
                        }
                        selectedVideoIds = emptySet()
                    },
                    selectedTitles = selectedVideos.map { it.title }
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = currentSelectedPlaylist.name,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${playlistVideos.size} videos",
                            style = MaterialTheme.typography.bodySmall,
                            color = NovaAccent
                        )
                    }
                    IconButton(onClick = { showMultiSelectAdd = true }) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Videos",
                            tint = NovaAccent
                        )
                    }
                    IconButton(onClick = {
                        showDeleteConfirm = true
                    }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Playlist",
                            tint = Color(0xFFEF4444)
                        )
                    }
                }
            }

            // Play / Shuffle Row
            if (playlistVideos.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { onPlayVideo(playlistVideos.first(), playlistVideos) },
                        colors = ButtonDefaults.buttonColors(containerColor = NovaAccent, contentColor = Color.White),
                        shape = androidx.compose.foundation.shape.CircleShape,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 7.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Play All", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }

                    OutlinedButton(
                        onClick = { onPlayVideo(playlistVideos.shuffled().first(), playlistVideos.shuffled()) },
                        shape = androidx.compose.foundation.shape.CircleShape,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 7.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Shuffle, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Shuffle", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            NovaPullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier.fillMaxSize()
            ) {
            if (playlistVideos.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Default.PlaylistPlay,
                    title = "Playlist is Empty",
                    description = "Add videos to '${currentSelectedPlaylist.name}' from your video library or folders."
                )
            } else {
                val latestPlayedVideoId = remember(playlistVideos, currentPlayingVideoId) {
                    if (currentPlayingVideoId != null) {
                        currentPlayingVideoId
                    } else {
                        playlistVideos.filter { it.lastPlayedTimestamp > 0L }.maxByOrNull { it.lastPlayedTimestamp }?.id
                    }
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 4.dp, bottom = if (isMiniPlayerActive) 86.dp else 24.dp)
                ) {
                    itemsIndexed(playlistVideos, key = { _, video -> video.id }) { index, video ->
                        val isSelected = video.id in selectedVideoIds
                        VideoCard(
                            video = video,
                            onClick = {
                                if (isSelectionMode) {
                                    toggleSelection(video.id)
                                } else {
                                    onPlayVideo(video, playlistVideos)
                                }
                            },
                            isCurrentlyPlaying = (currentPlayingVideoId == video.id && isPlaying),
                            isLatestPlayed = (video.id == latestPlayedVideoId),
                            currentPosMs = currentPosMs,
                            onToggleFavorite = { onToggleFavorite(video) },
                            onAddToPlaylist = { onAddToPlaylist(video) },
                            onShowInfo = { onShowVideoInfo(video) },
                            onRemoveFromPlaylist = { onRemoveFromPlaylist(currentSelectedPlaylist.id, video.id) },
                            isSelectionMode = isSelectionMode,
                            isSelected = isSelected,
                            onLongClick = { toggleSelection(video.id) }
                        )
                        if (index < playlistVideos.lastIndex) {
                            ListItemDivider(modifier = Modifier.padding(start = 164.dp, end = 16.dp))
                        }
                    }
                }
            }
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag("playlists_screen")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                CreatePlaylistPillButton(
                    onClick = onCreatePlaylistClick,
                    text = "Create New Playlist"
                )
            }

            NovaPullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier.fillMaxSize()
            ) {
            if (playlists.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Default.PlaylistPlay,
                    title = "No Playlists Yet",
                    description = "Create custom playlists to organize your favorite movies, clips, and series."
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 4.dp, bottom = if (isMiniPlayerActive) 86.dp else 24.dp)
                ) {
                    itemsIndexed(playlists, key = { _, playlist -> playlist.id }) { index, playlist ->
                        PlaylistCard(
                            playlist = playlist,
                            onClick = { onSelectPlaylist(playlist) },
                            onDelete = { onDeletePlaylist(playlist.id) }
                        )
                        if (index < playlists.lastIndex) {
                            ListItemDivider(modifier = Modifier.padding(start = 76.dp, end = 16.dp))
                        }
                    }
                }
            }
            }
        }
    }
}
