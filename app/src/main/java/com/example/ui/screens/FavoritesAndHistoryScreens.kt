package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.Video
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ListItemDivider
import com.example.ui.components.NovaPullToRefreshBox
import com.example.ui.components.VideoCard
import com.example.ui.components.VideoSelectionHeader
import com.example.ui.theme.NovaAccent
import com.example.ui.theme.NovaPrimary
import com.example.ui.utils.shareVideos

@Composable
fun FavoritesScreen(
    favorites: List<Video>,
    currentPlayingVideoId: String? = null,
    isPlaying: Boolean = false,
    currentPosMs: Long = 0L,
    onPlayVideo: (Video, List<Video>) -> Unit,
    onToggleFavorite: (Video) -> Unit,
    onToggleFavoritesBatch: (List<Video>) -> Unit = {},
    onAddToPlaylist: (Video) -> Unit,
    onShowVideoInfo: (Video) -> Unit,
    onClearAllFavorites: () -> Unit,
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {},
    isMiniPlayerActive: Boolean = false
) {
    val context = LocalContext.current
    var selectedVideoIds by remember { mutableStateOf(setOf<String>()) }

    LaunchedEffect(favorites) {
        if (selectedVideoIds.isNotEmpty()) {
            val validIds = favorites.map { it.id }.toSet()
            selectedVideoIds = selectedVideoIds.intersect(validIds)
        }
    }

    val selectedVideos = remember(favorites, selectedVideoIds) {
        favorites.filter { it.id in selectedVideoIds }
    }
    val isSelectionMode = selectedVideos.isNotEmpty()

    fun toggleSelection(videoId: String) {
        selectedVideoIds = if (videoId in selectedVideoIds) {
            selectedVideoIds - videoId
        } else {
            selectedVideoIds + videoId
        }
    }

    BackHandler(enabled = isSelectionMode) {
        selectedVideoIds = emptySet()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("favorites_screen")
    ) {
        if (isSelectionMode) {
            VideoSelectionHeader(
                selectedCount = selectedVideos.size,
                allFavorites = selectedVideos.all { it.isFavorite },
                showInfoAction = (selectedVideos.size == 1),
                onClearSelection = { selectedVideoIds = emptySet() },
                onShare = { shareVideos(context, selectedVideos) },
                onToggleFavorite = {
                    onToggleFavoritesBatch(selectedVideos)
                    selectedVideoIds = emptySet()
                },
                onShowInfo = { selectedVideos.singleOrNull()?.let { onShowVideoInfo(it) } },
                onDelete = {
                    onToggleFavoritesBatch(selectedVideos)
                    selectedVideoIds = emptySet()
                },
                selectedTitles = selectedVideos.map { it.title }
            )
        } else if (favorites.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${favorites.size} Favorite Videos",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Button(
                    onClick = { onPlayVideo(favorites.first(), favorites) },
                    colors = ButtonDefaults.buttonColors(containerColor = NovaAccent, contentColor = Color.White),
                    shape = androidx.compose.foundation.shape.CircleShape,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Play All", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        NovaPullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) {
        if (favorites.isEmpty()) {
            EmptyStateView(
                icon = Icons.Default.Favorite,
                title = "No Favorite Videos",
                description = "Tap the heart icon on any video to add it to your quick-access favorites."
            )
        } else {
            val latestPlayedVideoId = androidx.compose.runtime.remember(favorites, currentPlayingVideoId) {
                if (currentPlayingVideoId != null) {
                    currentPlayingVideoId
                } else {
                    favorites.filter { it.lastPlayedTimestamp > 0L }.maxByOrNull { it.lastPlayedTimestamp }?.id
                }
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 6.dp, bottom = if (isMiniPlayerActive) 86.dp else 24.dp)
            ) {
                itemsIndexed(favorites, key = { _, video -> video.id }) { index, video ->
                    val isSelected = video.id in selectedVideoIds
                    VideoCard(
                        video = video,
                        onClick = {
                            if (isSelectionMode) {
                                toggleSelection(video.id)
                            } else {
                                onPlayVideo(video, favorites)
                            }
                        },
                        isCurrentlyPlaying = (currentPlayingVideoId == video.id && isPlaying),
                        isLatestPlayed = (video.id == latestPlayedVideoId),
                        currentPosMs = currentPosMs,
                        onToggleFavorite = { onToggleFavorite(video) },
                        onAddToPlaylist = { onAddToPlaylist(video) },
                        onShowInfo = { onShowVideoInfo(video) },
                        onDelete = { onToggleFavorite(video) },
                        isSelectionMode = isSelectionMode,
                        isSelected = isSelected,
                        onLongClick = { toggleSelection(video.id) }
                    )
                    if (index < favorites.lastIndex) {
                        ListItemDivider(modifier = Modifier.padding(start = 164.dp, end = 16.dp))
                    }
                }
            }
        }
        }
    }
}

@Composable
fun HistoryScreen(
    history: List<Video>,
    currentPlayingVideoId: String? = null,
    isPlaying: Boolean = false,
    currentPosMs: Long = 0L,
    onPlayVideo: (Video, List<Video>) -> Unit,
    onRemoveFromHistory: (String) -> Unit,
    onClearAllHistory: (() -> Unit)? = null,
    onToggleFavorite: (Video) -> Unit,
    onToggleFavoritesBatch: (List<Video>) -> Unit = {},
    onAddToPlaylist: (Video) -> Unit,
    onShowVideoInfo: (Video) -> Unit,
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {},
    isMiniPlayerActive: Boolean = false
) {
    val context = LocalContext.current
    var selectedVideoIds by remember { mutableStateOf(setOf<String>()) }

    LaunchedEffect(history) {
        if (selectedVideoIds.isNotEmpty()) {
            val validIds = history.map { it.id }.toSet()
            selectedVideoIds = selectedVideoIds.intersect(validIds)
        }
    }

    val selectedVideos = remember(history, selectedVideoIds) {
        history.filter { it.id in selectedVideoIds }
    }
    val isSelectionMode = selectedVideos.isNotEmpty()

    fun toggleSelection(videoId: String) {
        selectedVideoIds = if (videoId in selectedVideoIds) {
            selectedVideoIds - videoId
        } else {
            selectedVideoIds + videoId
        }
    }

    BackHandler(enabled = isSelectionMode) {
        selectedVideoIds = emptySet()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("history_screen")
    ) {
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
                    selectedVideos.forEach { onRemoveFromHistory(it.id) }
                    selectedVideoIds = emptySet()
                },
                selectedTitles = selectedVideos.map { it.title }
            )
        } else if (history.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${history.size} Watched Videos",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        NovaPullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) {
        if (history.isEmpty()) {
            EmptyStateView(
                icon = Icons.Default.History,
                title = "No Watch History",
                description = "Videos you watch will appear here with your saved playback progress."
            )
        } else {
            val latestPlayedVideoId = androidx.compose.runtime.remember(history, currentPlayingVideoId) {
                if (currentPlayingVideoId != null) {
                    currentPlayingVideoId
                } else {
                    history.filter { it.lastPlayedTimestamp > 0L }.maxByOrNull { it.lastPlayedTimestamp }?.id
                }
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 6.dp, bottom = if (isMiniPlayerActive) 86.dp else 24.dp)
            ) {
                itemsIndexed(history, key = { _, video -> video.id }) { index, video ->
                    val isSelected = video.id in selectedVideoIds
                    VideoCard(
                        video = video,
                        onClick = {
                            if (isSelectionMode) {
                                toggleSelection(video.id)
                            } else {
                                onPlayVideo(video, history)
                            }
                        },
                        isCurrentlyPlaying = (currentPlayingVideoId == video.id && isPlaying),
                        isLatestPlayed = (video.id == latestPlayedVideoId),
                        currentPosMs = currentPosMs,
                        onToggleFavorite = { onToggleFavorite(video) },
                        onAddToPlaylist = { onAddToPlaylist(video) },
                        onShowInfo = { onShowVideoInfo(video) },
                        onDelete = { onRemoveFromHistory(video.id) },
                        isSelectionMode = isSelectionMode,
                        isSelected = isSelected,
                        onLongClick = { toggleSelection(video.id) }
                    )
                    if (index < history.lastIndex) {
                        ListItemDivider(modifier = Modifier.padding(start = 164.dp, end = 16.dp))
                    }
                }
            }
        }
        }
    }
}
