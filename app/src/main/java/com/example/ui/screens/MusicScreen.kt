package com.example.ui.screens

import android.content.ContentUris
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Share
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Sort
import com.example.ui.components.CreatePlaylistDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.domain.model.AudioAlbum
import com.example.domain.model.AudioArtist
import com.example.domain.model.AudioFolder
import com.example.domain.model.AudioPlaylist
import com.example.domain.model.Song
import com.example.ui.components.EmptyStateView
import com.example.ui.components.DeletePlaylistConfirmDialog
import com.example.ui.components.AddSongsScreen
import com.example.ui.components.ListItemDivider
import com.example.ui.components.NovaPullToRefreshBox
import com.example.ui.components.NowPlayingEqualizer
import com.example.ui.components.VideoSelectionHeader
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Velocity
import com.example.ui.theme.NovaAccent
import com.example.ui.theme.isNightMode
import com.example.ui.theme.nightGlassBorder
import com.example.ui.theme.NovaPrimary
import com.example.ui.theme.NovaSecondary
import com.example.ui.utils.shareSongs
import kotlinx.coroutines.launch

fun getSongFallbackGradient(songId: String, songTitle: String): List<Color> {
    val hash = Math.abs((songId + songTitle).hashCode())
    val palettes = listOf(
        listOf(Color(0xFF3B82F6), Color(0xFF1E40AF)), // Royal Blue
        listOf(Color(0xFF8B5CF6), Color(0xFF5B21B6)), // Purple Deep
        listOf(Color(0xFFEC4899), Color(0xFF9D174D)), // Magenta Pink
        listOf(Color(0xFF10B981), Color(0xFF065F46)), // Emerald Green
        listOf(Color(0xFFF59E0B), Color(0xFF92400E)), // Amber Orange
        listOf(Color(0xFF06B6D4), Color(0xFF155E75)), // Cyan Blue
        listOf(Color(0xFF6366F1), Color(0xFF3730A3)), // Indigo Violet
        listOf(Color(0xFFF43F5E), Color(0xFF9F1239)), // Rose Red
        listOf(Color(0xFF14B8A6), Color(0xFF115E59)), // Teal Jade
        listOf(Color(0xFFA855F7), Color(0xFF6B21A8))  // Deep Fuchsia
    )
    return palettes[hash % palettes.size]
}

enum class MusicSort(val label: String) {
    TITLE_ASC("Title (A-Z)"),
    ARTIST_ASC("Artist (A-Z)"),
    DATE_DESC("Date (Newest)"),
    DURATION_DESC("Duration (Longest)")
}

@Composable
fun MusicScreen(
    songs: List<Song>,
    playlists: List<AudioPlaylist>,
    currentPlayingSongId: String?,
    isPlaying: Boolean,
    onPlaySong: (Song, List<Song>) -> Unit,
    onToggleFavorite: (Song) -> Unit,
    onDeleteSong: (Song) -> Unit,
    onAddToPlaylist: (Song) -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onRemoveFromPlaylist: ((Long, String) -> Unit)? = null,
    onDeletePlaylist: ((Long) -> Unit)? = null,
    onAddSongsToPlaylist: ((Long, List<Song>) -> Unit)? = null,
    onBack: (() -> Unit)? = null,
    onToggleBottomBarVisibility: ((Boolean) -> Unit)? = null,
    onToggleFavoritesBatch: (List<Song>) -> Unit = {},
    onDeleteSongs: (List<Song>) -> Unit = {},
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {},
    modifier: Modifier = Modifier,
    isMiniPlayerActive: Boolean = false
) {
    val context = LocalContext.current
    val tabs = listOf("Tracks", "Artists", "Albums", "Folders", "Playlists", "Favorites")
    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val coroutineScope = rememberCoroutineScope()
    val selectedTab = pagerState.currentPage

    var searchQuery by remember { mutableStateOf("") }
    var isSearchActive by remember { mutableStateOf(false) }
    var currentSort by remember { mutableStateOf(MusicSort.TITLE_ASC) }
    var showSortMenu by remember { mutableStateOf(false) }

    var selectedSongIds by remember { mutableStateOf(setOf<String>()) }
    LaunchedEffect(songs) {
        if (selectedSongIds.isNotEmpty()) {
            val validIds = songs.map { it.id }.toSet()
            selectedSongIds = selectedSongIds.intersect(validIds)
        }
    }
    LaunchedEffect(selectedTab) {
        selectedSongIds = emptySet()
    }
    val selectedSongs = remember(songs, selectedSongIds) {
        songs.filter { it.id in selectedSongIds }
    }
    val isSelectionMode = selectedSongs.isNotEmpty()
    val currentIsSelectionMode by rememberUpdatedState(isSelectionMode)

    fun toggleSongSelection(songId: String) {
        selectedSongIds = if (songId in selectedSongIds) {
            selectedSongIds - songId
        } else {
            selectedSongIds + songId
        }
    }

    val density = LocalDensity.current
    var musicHeaderHeightPx by remember { mutableFloatStateOf(0f) }
    var musicHeaderOffsetPx by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isSelectionMode) {
        if (isSelectionMode) {
            musicHeaderOffsetPx = 0f
        }
    }

    val musicHeaderNestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (currentIsSelectionMode || musicHeaderHeightPx <= 0f) return Offset.Zero
                val delta = available.y
                if (delta < 0f) { // Collapse header on scroll UP
                    val newOffset = (musicHeaderOffsetPx + delta).coerceIn(-musicHeaderHeightPx, 0f)
                    val consumedY = newOffset - musicHeaderOffsetPx
                    musicHeaderOffsetPx = newOffset
                    return Offset(0f, consumedY)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (musicHeaderHeightPx <= 0f) return Offset.Zero
                val delta = available.y
                if (delta > 0f) { // Unhide header ONLY when list reaches top (over-scroll)
                    val newOffset = (musicHeaderOffsetPx + delta).coerceIn(-musicHeaderHeightPx, 0f)
                    val consumedY = newOffset - musicHeaderOffsetPx
                    musicHeaderOffsetPx = newOffset
                    return Offset(0f, consumedY)
                }
                return Offset.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                if (musicHeaderHeightPx > 0f) {
                    val target = if (musicHeaderOffsetPx < -musicHeaderHeightPx / 2f) -musicHeaderHeightPx else 0f
                    Animatable(musicHeaderOffsetPx).animateTo(
                        targetValue = target,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                    ) {
                        musicHeaderOffsetPx = value
                    }
                }
                return super.onPostFling(consumed, available)
            }
        }
    }

    // Navigation sub-screens for folders, albums, artists, playlists
    var selectedFolder by remember { mutableStateOf<AudioFolder?>(null) }
    var selectedAlbum by remember { mutableStateOf<AudioAlbum?>(null) }
    var selectedArtist by remember { mutableStateOf<AudioArtist?>(null) }
    var selectedPlaylist by remember { mutableStateOf<AudioPlaylist?>(null) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }

    // Filtered and sorted songs
    val filteredSongs = remember(songs, searchQuery, currentSort) {
        val filtered = if (searchQuery.isBlank()) {
            songs
        } else {
            songs.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                it.artist.contains(searchQuery, ignoreCase = true) ||
                it.album.contains(searchQuery, ignoreCase = true)
            }
        }
        when (currentSort) {
            MusicSort.TITLE_ASC -> filtered.sortedBy { it.title.lowercase() }
            MusicSort.ARTIST_ASC -> filtered.sortedBy { it.artist.lowercase() }
            MusicSort.DATE_DESC -> filtered.sortedByDescending { it.dateAdded }
            MusicSort.DURATION_DESC -> filtered.sortedByDescending { it.durationMs }
        }
    }

    val favoriteSongs = remember(filteredSongs) {
        filteredSongs.filter { it.isFavorite }
    }

    val artists = remember(filteredSongs) {
        filteredSongs.groupBy { it.artist }.map { (artist, list) ->
            val albumCount = list.map { it.album }.distinct().size
            AudioArtist(name = artist, songCount = list.size, albumCount = albumCount, songs = list)
        }.sortedByDescending { it.songCount }
    }

    val albums = remember(filteredSongs) {
        filteredSongs.groupBy { it.album }.map { (album, list) ->
            val artist = list.firstOrNull()?.artist ?: "Unknown Artist"
            val albumId = list.firstOrNull()?.albumId ?: 0L
            AudioAlbum(id = albumId, name = album, artist = artist, songCount = list.size, songs = list)
        }.sortedByDescending { it.songCount }
    }

    val folders = remember(filteredSongs) {
        filteredSongs.groupBy { it.folderName }.map { (folder, list) ->
            val path = list.firstOrNull()?.dataPath ?: folder
            val totalDur = list.sumOf { it.durationMs }
            AudioFolder(name = folder, path = path, songCount = list.size, totalDurationMs = totalDur, songs = list)
        }.sortedByDescending { it.songCount }
    }

    if (showCreatePlaylistDialog) {
        CreatePlaylistDialog(
            onDismiss = { showCreatePlaylistDialog = false },
            onCreate = { name, desc ->
                onCreatePlaylist(name)
                showCreatePlaylistDialog = false
            }
        )
    }

    val currentSelectedFolder = remember(selectedFolder, folders) {
        selectedFolder?.let { sf -> folders.find { it.name == sf.name } ?: sf }
    }
    val currentSelectedAlbum = remember(selectedAlbum, albums) {
        selectedAlbum?.let { sa -> albums.find { it.name == sa.name } ?: sa }
    }
    val currentSelectedArtist = remember(selectedArtist, artists) {
        selectedArtist?.let { sa -> artists.find { it.name == sa.name } ?: sa }
    }
    val currentSelectedPlaylist = remember(selectedPlaylist, playlists) {
        selectedPlaylist?.let { sp -> playlists.find { it.id == sp.id } ?: sp }
    }

    // Hoisted scroll states above sub-screen early returns so backing out preserves exact scroll position
    val tracksListState = rememberLazyListState()
    val artistsListState = rememberLazyListState()
    val albumsGridState = rememberLazyGridState()
    val foldersListState = rememberLazyListState()
    val playlistsListState = rememberLazyListState()
    val favoritesListState = rememberLazyListState()

    // Handle Sub-screen Detail Views (BackHandler handled inside each screen for selection mode)
    if (currentSelectedFolder != null) {
        FolderDetailScreen(
            folder = currentSelectedFolder,
            currentPlayingSongId = currentPlayingSongId,
            isPlaying = isPlaying,
            onPlaySong = onPlaySong,
            onToggleFavorite = onToggleFavorite,
            onDeleteSong = onDeleteSong,
            onAddToPlaylist = onAddToPlaylist,
            onToggleFavoritesBatch = onToggleFavoritesBatch,
            onDeleteSongs = onDeleteSongs,
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            onBack = { selectedFolder = null },
            isMiniPlayerActive = isMiniPlayerActive
        )
        return
    }

    if (currentSelectedAlbum != null) {
        AlbumDetailScreen(
            album = currentSelectedAlbum,
            currentPlayingSongId = currentPlayingSongId,
            isPlaying = isPlaying,
            onPlaySong = onPlaySong,
            onToggleFavorite = onToggleFavorite,
            onDeleteSong = onDeleteSong,
            onAddToPlaylist = onAddToPlaylist,
            onToggleFavoritesBatch = onToggleFavoritesBatch,
            onDeleteSongs = onDeleteSongs,
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            onBack = { selectedAlbum = null },
            isMiniPlayerActive = isMiniPlayerActive
        )
        return
    }

    if (currentSelectedArtist != null) {
        ArtistDetailScreen(
            artist = currentSelectedArtist,
            currentPlayingSongId = currentPlayingSongId,
            isPlaying = isPlaying,
            onPlaySong = onPlaySong,
            onToggleFavorite = onToggleFavorite,
            onDeleteSong = onDeleteSong,
            onAddToPlaylist = onAddToPlaylist,
            onToggleFavoritesBatch = onToggleFavoritesBatch,
            onDeleteSongs = onDeleteSongs,
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            onBack = { selectedArtist = null },
            isMiniPlayerActive = isMiniPlayerActive
        )
        return
    }

    if (currentSelectedPlaylist != null) {
        PlaylistDetailScreen(
            playlist = currentSelectedPlaylist,
            allSongs = songs,
            currentPlayingSongId = currentPlayingSongId,
            isPlaying = isPlaying,
            onPlaySong = onPlaySong,
            onToggleFavorite = onToggleFavorite,
            onAddToPlaylist = onAddToPlaylist,
            onRemoveFromPlaylist = onRemoveFromPlaylist,
            onDeletePlaylist = onDeletePlaylist,
            onAddSongsToPlaylist = onAddSongsToPlaylist,
            onToggleFavoritesBatch = onToggleFavoritesBatch,
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            onBack = { selectedPlaylist = null },
            onToggleBottomBarVisibility = onToggleBottomBarVisibility,
            isMiniPlayerActive = isMiniPlayerActive
        )
        return
    }

    BackHandler(enabled = isSelectionMode) {
        selectedSongIds = emptySet()
    }

    val visibleMusicHeaderHeightDp = if (musicHeaderHeightPx > 0f) {
        with(density) { (musicHeaderHeightPx + musicHeaderOffsetPx).coerceAtLeast(0f).toDp() }
    } else {
        null
    }

    val musicHeaderProgress = if (musicHeaderHeightPx > 0f) {
        ((musicHeaderHeightPx + musicHeaderOffsetPx) / musicHeaderHeightPx).coerceIn(0f, 1f)
    } else {
        1f
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(musicHeaderNestedScrollConnection)
            .testTag("music_screen")
    ) {
        // Search & Controls Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (visibleMusicHeaderHeightDp != null) {
                        Modifier.height(visibleMusicHeaderHeightDp)
                    } else {
                        Modifier
                    }
                )
                .clipToBounds()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .onSizeChanged { size ->
                        if (size.height > 0 && musicHeaderHeightPx == 0f) {
                            musicHeaderHeightPx = size.height.toFloat()
                        }
                    }
                    .graphicsLayer {
                        alpha = musicHeaderProgress
                        scaleY = musicHeaderProgress
                        scaleX = 0.85f + (0.15f * musicHeaderProgress)
                        transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 0.5f)
                    }
            ) {
                if (isSelectionMode) {
                    VideoSelectionHeader(
                        selectedCount = selectedSongs.size,
                        allFavorites = selectedSongs.all { it.isFavorite },
                        showInfoAction = false,
                        onClearSelection = { selectedSongIds = emptySet() },
                        onShare = { shareSongs(context, selectedSongs) },
                        onToggleFavorite = { onToggleFavoritesBatch(selectedSongs) },
                        onShowInfo = {},
                        onDelete = { onDeleteSongs(selectedSongs) },
                        itemLabel = "song",
                        selectedTitles = selectedSongs.map { it.title }
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (isSearchActive) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("Search songs, artists, albums...", fontSize = 13.sp) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = NovaAccent,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                ),
                                trailingIcon = {
                                    IconButton(onClick = {
                                        searchQuery = ""
                                        isSearchActive = false
                                    }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Close search")
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${filteredSongs.size} Songs",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { isSearchActive = true }) {
                                    Icon(Icons.Default.Search, contentDescription = "Search Music", tint = MaterialTheme.colorScheme.onSurface)
                                }

                                Box {
                                    IconButton(onClick = { showSortMenu = true }) {
                                        Icon(Icons.Default.Sort, contentDescription = "Sort Music", tint = MaterialTheme.colorScheme.onSurface)
                                    }
                                    DropdownMenu(
                                        expanded = showSortMenu,
                                        onDismissRequest = { showSortMenu = false }
                                    ) {
                                        MusicSort.values().forEach { sort ->
                                            DropdownMenuItem(
                                                text = { Text(sort.label) },
                                                onClick = {
                                                    currentSort = sort
                                                    showSortMenu = false
                                                }
                                            )
                                        }
                                    }
                                }

                                Button(
                                    onClick = {
                                        if (filteredSongs.isNotEmpty()) {
                                            onPlaySong(filteredSongs.first(), filteredSongs.shuffled())
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = NovaAccent, contentColor = Color.White),
                                    shape = androidx.compose.foundation.shape.CircleShape,
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 7.dp)
                                ) {
                                    Icon(Icons.Default.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Shuffle", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Horizontal Category Tabs
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = 16.dp,
            containerColor = Color.Transparent,
            contentColor = NovaAccent,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = NovaAccent
                )
            },
            divider = {}
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = {
                        coroutineScope.launch { pagerState.animateScrollToPage(index) }
                    },
                    text = {
                        Text(
                            text = title,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedTab == index) NovaAccent else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Horizontal Pager for Swipeable Tabs
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            when (page) {
                0 -> { // Tracks
                    NovaPullToRefreshBox(
                        isRefreshing = isRefreshing,
                        onRefresh = onRefresh,
                        modifier = Modifier.fillMaxSize()
                    ) {
                    if (filteredSongs.isEmpty()) {
                        EmptyStateView(
                            icon = Icons.Default.MusicNote,
                            title = "No Music Found",
                            description = "No local audio tracks found on device."
                        )
                    } else {
                        LazyColumn(
                            state = tracksListState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(top = 6.dp, bottom = if (isMiniPlayerActive) 86.dp else 24.dp)
                        ) {
                            itemsIndexed(filteredSongs, key = { _, song -> song.id }) { index, song ->
                                val isSelected = song.id in selectedSongIds
                                SongItemCard(
                                    song = song,
                                    isCurrentlyPlaying = (currentPlayingSongId == song.id && isPlaying),
                                    onClick = {
                                        if (isSelectionMode) {
                                            toggleSongSelection(song.id)
                                        } else {
                                            onPlaySong(song, filteredSongs)
                                        }
                                    },
                                    onToggleFavorite = { onToggleFavorite(song) },
                                    onAddToPlaylist = { onAddToPlaylist(song) },
                                    onDeleteSong = { onDeleteSong(song) },
                                    isSelectionMode = isSelectionMode,
                                    isSelected = isSelected,
                                    onLongClick = { toggleSongSelection(song.id) }
                                )
                                if (index < filteredSongs.lastIndex) {
                                    ListItemDivider(modifier = Modifier.padding(start = 74.dp, end = 16.dp))
                                }
                            }
                        }
                    }
                    }
                }

                1 -> { // Artists
                    NovaPullToRefreshBox(
                        isRefreshing = isRefreshing,
                        onRefresh = onRefresh,
                        modifier = Modifier.fillMaxSize()
                    ) {
                    if (artists.isEmpty()) {
                        EmptyStateView(icon = Icons.Default.Person, title = "No Artists", description = "No artist tags available.")
                    } else {
                        LazyColumn(
                            state = artistsListState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(top = 6.dp, bottom = if (isMiniPlayerActive) 86.dp else 24.dp)
                        ) {
                            itemsIndexed(artists, key = { _, artist -> artist.name }) { index, artist ->
                                val firstSong = artist.songs.firstOrNull()

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedArtist = artist }
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(
                                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                                                        NovaAccent
                                                    )
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (firstSong != null) {
                                            com.example.ui.components.SongArtworkView(
                                                song = firstSong,
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                                placeholder = {
                                                    Icon(
                                                        imageVector = Icons.Default.Person,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(24.dp)
                                                    )
                                                }
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Default.Person,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = artist.name,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${artist.songCount} songs • ${artist.albumCount} albums",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                if (index < artists.lastIndex) {
                                    ListItemDivider(modifier = Modifier.padding(start = 78.dp, end = 16.dp))
                                }
                            }
                        }
                    }
                    }
                }

                2 -> { // Albums
                    NovaPullToRefreshBox(
                        isRefreshing = isRefreshing,
                        onRefresh = onRefresh,
                        modifier = Modifier.fillMaxSize()
                    ) {
                    if (albums.isEmpty()) {
                        EmptyStateView(icon = Icons.Default.Album, title = "No Albums", description = "No albums discovered.")
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            state = albumsGridState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = if (isMiniPlayerActive) 86.dp else 24.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(albums, key = { it.name }) { album ->
                                val albumArtUri = remember(album.id) {
                                    ContentUris.withAppendedId(Uri.parse("content://media/external/audio/albumart"), album.id)
                                }
                                Card(
                                    onClick = { selectedAlbum = album },
                                    border = nightGlassBorder(),
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(110.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(
                                                    Brush.radialGradient(listOf(NovaSecondary, NovaPrimary, Color(0xFF1E293B)))
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            AsyncImage(
                                                model = albumArtUri,
                                                contentDescription = null,
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                            )
                                            Icon(
                                                imageVector = Icons.Default.Album,
                                                contentDescription = null,
                                                tint = Color.White.copy(alpha = 0.4f),
                                                modifier = Modifier.size(36.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = album.name,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${album.artist} • ${album.songCount} tracks",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                    }
                }

                3 -> { // Folders
                    NovaPullToRefreshBox(
                        isRefreshing = isRefreshing,
                        onRefresh = onRefresh,
                        modifier = Modifier.fillMaxSize()
                    ) {
                    if (folders.isEmpty()) {
                        EmptyStateView(icon = Icons.Default.Folder, title = "No Music Folders", description = "No audio directories found.")
                    } else {
                        LazyColumn(
                            state = foldersListState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(top = 6.dp, bottom = if (isMiniPlayerActive) 86.dp else 24.dp)
                        ) {
                            itemsIndexed(folders, key = { _, folder -> folder.name }) { index, folder ->
                                val isFolderPlaying = isPlaying && folder.songs.any { it.id == currentPlayingSongId }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            if (isFolderPlaying) NovaAccent.copy(alpha = 0.06f) else Color.Transparent
                                        )
                                        .clickable { selectedFolder = folder }
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    com.example.ui.components.ThemedFolderIcon(
                                        size = 48.dp,
                                        accentColor = NovaAccent,
                                        isCurrentlyPlaying = isFolderPlaying
                                    )
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = folder.name,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = if (isFolderPlaying) FontWeight.Bold else FontWeight.SemiBold
                                            ),
                                            color = if (isFolderPlaying) NovaAccent else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${folder.songCount} songs • ${folder.totalDurationFormatted}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                if (index < folders.lastIndex) {
                                    ListItemDivider(modifier = Modifier.padding(start = 78.dp, end = 16.dp))
                                }
                            }
                        }
                    }
                    }
                }

                4 -> { // Playlists
                    Column(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            CreatePlaylistPillButton(
                                onClick = { showCreatePlaylistDialog = true },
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
                                title = "No Playlists",
                                description = "Create your custom playlists to organize your favorite music."
                            )
                        } else {
                            LazyColumn(
                                state = playlistsListState,
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(top = 4.dp, bottom = if (isMiniPlayerActive) 86.dp else 24.dp)
                            ) {
                                itemsIndexed(playlists, key = { _, pl -> pl.id }) { index, pl ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                val playlistObj = AudioPlaylist(id = pl.id, name = pl.name, description = pl.description, songs = pl.songs, songCount = pl.songCount)
                                                selectedPlaylist = playlistObj
                                            }
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.linearGradient(listOf(NovaSecondary, NovaAccent))
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.PlaylistPlay, contentDescription = null, tint = Color.White)
                                        }
                                        Spacer(modifier = Modifier.width(14.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = pl.name,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "${pl.songCount} tracks • ${pl.description.ifBlank { "Custom Playlist" }}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    if (index < playlists.lastIndex) {
                                        ListItemDivider(modifier = Modifier.padding(start = 78.dp, end = 16.dp))
                                    }
                                }
                            }
                        }
                        }
                    }
                }

                5 -> { // Favorites
                    NovaPullToRefreshBox(
                        isRefreshing = isRefreshing,
                        onRefresh = onRefresh,
                        modifier = Modifier.fillMaxSize()
                    ) {
                    if (favoriteSongs.isEmpty()) {
                        EmptyStateView(
                            icon = Icons.Default.Favorite,
                            title = "No Favorite Songs",
                            description = "Tap the heart icon on any track to add it here."
                        )
                    } else {
                        LazyColumn(
                            state = favoritesListState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(top = 6.dp, bottom = if (isMiniPlayerActive) 86.dp else 24.dp)
                        ) {
                            itemsIndexed(favoriteSongs, key = { _, song -> song.id }) { index, song ->
                                val isSelected = song.id in selectedSongIds
                                SongItemCard(
                                    song = song,
                                    isCurrentlyPlaying = (currentPlayingSongId == song.id && isPlaying),
                                    onClick = {
                                        if (isSelectionMode) {
                                            toggleSongSelection(song.id)
                                        } else {
                                            onPlaySong(song, favoriteSongs)
                                        }
                                    },
                                    onToggleFavorite = { onToggleFavorite(song) },
                                    onAddToPlaylist = { onAddToPlaylist(song) },
                                    onDeleteSong = { onDeleteSong(song) },
                                    isSelectionMode = isSelectionMode,
                                    isSelected = isSelected,
                                    onLongClick = { toggleSongSelection(song.id) }
                                )
                                if (index < favoriteSongs.lastIndex) {
                                    ListItemDivider(modifier = Modifier.padding(start = 74.dp, end = 16.dp))
                                }
                            }
                        }
                    }
                    }
                }
            }
        }
    }
}

// Sub-screen Detail Composables
@Composable
fun FolderDetailScreen(
    folder: AudioFolder,
    isMiniPlayerActive: Boolean = false,
    currentPlayingSongId: String?,
    isPlaying: Boolean,
    onPlaySong: (Song, List<Song>) -> Unit,
    onToggleFavorite: (Song) -> Unit,
    onDeleteSong: (Song) -> Unit,
    onAddToPlaylist: (Song) -> Unit,
    onToggleFavoritesBatch: (List<Song>) -> Unit = {},
    onDeleteSongs: (List<Song>) -> Unit = {},
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {},
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedSongIds by remember(folder.name) { mutableStateOf(setOf<String>()) }
    LaunchedEffect(folder.songs) {
        if (selectedSongIds.isNotEmpty()) {
            val validIds = folder.songs.map { it.id }.toSet()
            selectedSongIds = selectedSongIds.intersect(validIds)
        }
    }
    val selectedSongs = remember(folder.songs, selectedSongIds) {
        folder.songs.filter { it.id in selectedSongIds }
    }
    val isSelectionMode = selectedSongs.isNotEmpty()

    fun toggleSongSelection(songId: String) {
        selectedSongIds = if (songId in selectedSongIds) {
            selectedSongIds - songId
        } else {
            selectedSongIds + songId
        }
    }

    BackHandler {
        if (isSelectionMode) {
            selectedSongIds = emptySet()
        } else {
            onBack()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        if (isSelectionMode) {
            VideoSelectionHeader(
                selectedCount = selectedSongs.size,
                allFavorites = selectedSongs.all { it.isFavorite },
                showInfoAction = false,
                onClearSelection = { selectedSongIds = emptySet() },
                onShare = { shareSongs(context, selectedSongs) },
                onToggleFavorite = { onToggleFavoritesBatch(selectedSongs) },
                onShowInfo = {},
                onDelete = { onDeleteSongs(selectedSongs) },
                itemLabel = "song",
                selectedTitles = selectedSongs.map { it.title }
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
                        text = folder.name,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${folder.songCount} songs • ${folder.totalDurationFormatted}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = {
                        if (folder.songs.isNotEmpty()) {
                            onPlaySong(folder.songs.first(), folder.songs)
                        }
                    },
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

        Spacer(modifier = Modifier.height(6.dp))

        NovaPullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 4.dp, bottom = if (isMiniPlayerActive) 86.dp else 24.dp)
        ) {
            itemsIndexed(folder.songs, key = { _, song -> song.id }) { index, song ->
                val isSelected = song.id in selectedSongIds
                SongItemCard(
                    song = song,
                    isCurrentlyPlaying = (currentPlayingSongId == song.id && isPlaying),
                    onClick = {
                        if (isSelectionMode) {
                            toggleSongSelection(song.id)
                        } else {
                            onPlaySong(song, folder.songs)
                        }
                    },
                    onToggleFavorite = { onToggleFavorite(song) },
                    onAddToPlaylist = { onAddToPlaylist(song) },
                    onDeleteSong = { onDeleteSong(song) },
                    isSelectionMode = isSelectionMode,
                    isSelected = isSelected,
                    onLongClick = { toggleSongSelection(song.id) }
                )
                if (index < folder.songs.lastIndex) {
                    ListItemDivider(modifier = Modifier.padding(start = 74.dp, end = 16.dp))
                }
            }
        }
        }
    }
}

@Composable
fun AlbumDetailScreen(
    album: AudioAlbum,
    isMiniPlayerActive: Boolean = false,
    currentPlayingSongId: String?,
    isPlaying: Boolean,
    onPlaySong: (Song, List<Song>) -> Unit,
    onToggleFavorite: (Song) -> Unit,
    onDeleteSong: (Song) -> Unit,
    onAddToPlaylist: (Song) -> Unit,
    onToggleFavoritesBatch: (List<Song>) -> Unit = {},
    onDeleteSongs: (List<Song>) -> Unit = {},
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {},
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedSongIds by remember(album.name) { mutableStateOf(setOf<String>()) }
    LaunchedEffect(album.songs) {
        if (selectedSongIds.isNotEmpty()) {
            val validIds = album.songs.map { it.id }.toSet()
            selectedSongIds = selectedSongIds.intersect(validIds)
        }
    }
    val selectedSongs = remember(album.songs, selectedSongIds) {
        album.songs.filter { it.id in selectedSongIds }
    }
    val isSelectionMode = selectedSongs.isNotEmpty()

    fun toggleSongSelection(songId: String) {
        selectedSongIds = if (songId in selectedSongIds) {
            selectedSongIds - songId
        } else {
            selectedSongIds + songId
        }
    }

    BackHandler {
        if (isSelectionMode) {
            selectedSongIds = emptySet()
        } else {
            onBack()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        if (isSelectionMode) {
            VideoSelectionHeader(
                selectedCount = selectedSongs.size,
                allFavorites = selectedSongs.all { it.isFavorite },
                showInfoAction = false,
                onClearSelection = { selectedSongIds = emptySet() },
                onShare = { shareSongs(context, selectedSongs) },
                onToggleFavorite = { onToggleFavoritesBatch(selectedSongs) },
                onShowInfo = {},
                onDelete = { onDeleteSongs(selectedSongs) },
                itemLabel = "song",
                selectedTitles = selectedSongs.map { it.title }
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
                        text = album.name,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${album.artist} • ${album.songCount} tracks",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = {
                        if (album.songs.isNotEmpty()) {
                            onPlaySong(album.songs.first(), album.songs)
                        }
                    },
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

        Spacer(modifier = Modifier.height(6.dp))

        NovaPullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 4.dp, bottom = if (isMiniPlayerActive) 86.dp else 24.dp)
        ) {
            itemsIndexed(album.songs, key = { _, song -> song.id }) { index, song ->
                val isSelected = song.id in selectedSongIds
                SongItemCard(
                    song = song,
                    isCurrentlyPlaying = (currentPlayingSongId == song.id && isPlaying),
                    onClick = {
                        if (isSelectionMode) {
                            toggleSongSelection(song.id)
                        } else {
                            onPlaySong(song, album.songs)
                        }
                    },
                    onToggleFavorite = { onToggleFavorite(song) },
                    onAddToPlaylist = { onAddToPlaylist(song) },
                    onDeleteSong = { onDeleteSong(song) },
                    isSelectionMode = isSelectionMode,
                    isSelected = isSelected,
                    onLongClick = { toggleSongSelection(song.id) }
                )
                if (index < album.songs.lastIndex) {
                    ListItemDivider(modifier = Modifier.padding(start = 74.dp, end = 16.dp))
                }
            }
        }
        }
    }
}

@Composable
fun ArtistDetailScreen(
    artist: AudioArtist,
    isMiniPlayerActive: Boolean = false,
    currentPlayingSongId: String?,
    isPlaying: Boolean,
    onPlaySong: (Song, List<Song>) -> Unit,
    onToggleFavorite: (Song) -> Unit,
    onDeleteSong: (Song) -> Unit,
    onAddToPlaylist: (Song) -> Unit,
    onToggleFavoritesBatch: (List<Song>) -> Unit = {},
    onDeleteSongs: (List<Song>) -> Unit = {},
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {},
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedSongIds by remember(artist.name) { mutableStateOf(setOf<String>()) }
    LaunchedEffect(artist.songs) {
        if (selectedSongIds.isNotEmpty()) {
            val validIds = artist.songs.map { it.id }.toSet()
            selectedSongIds = selectedSongIds.intersect(validIds)
        }
    }
    val selectedSongs = remember(artist.songs, selectedSongIds) {
        artist.songs.filter { it.id in selectedSongIds }
    }
    val isSelectionMode = selectedSongs.isNotEmpty()

    fun toggleSongSelection(songId: String) {
        selectedSongIds = if (songId in selectedSongIds) {
            selectedSongIds - songId
        } else {
            selectedSongIds + songId
        }
    }

    BackHandler {
        if (isSelectionMode) {
            selectedSongIds = emptySet()
        } else {
            onBack()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        if (isSelectionMode) {
            VideoSelectionHeader(
                selectedCount = selectedSongs.size,
                allFavorites = selectedSongs.all { it.isFavorite },
                showInfoAction = false,
                onClearSelection = { selectedSongIds = emptySet() },
                onShare = { shareSongs(context, selectedSongs) },
                onToggleFavorite = { onToggleFavoritesBatch(selectedSongs) },
                onShowInfo = {},
                onDelete = { onDeleteSongs(selectedSongs) },
                itemLabel = "song",
                selectedTitles = selectedSongs.map { it.title }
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
                        text = artist.name,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${artist.songCount} songs • ${artist.albumCount} albums",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = {
                        if (artist.songs.isNotEmpty()) {
                            onPlaySong(artist.songs.first(), artist.songs)
                        }
                    },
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

        Spacer(modifier = Modifier.height(6.dp))

        NovaPullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 4.dp, bottom = if (isMiniPlayerActive) 86.dp else 24.dp)
        ) {
            itemsIndexed(artist.songs, key = { _, song -> song.id }) { index, song ->
                val isSelected = song.id in selectedSongIds
                SongItemCard(
                    song = song,
                    isCurrentlyPlaying = (currentPlayingSongId == song.id && isPlaying),
                    onClick = {
                        if (isSelectionMode) {
                            toggleSongSelection(song.id)
                        } else {
                            onPlaySong(song, artist.songs)
                        }
                    },
                    onToggleFavorite = { onToggleFavorite(song) },
                    onAddToPlaylist = { onAddToPlaylist(song) },
                    onDeleteSong = { onDeleteSong(song) },
                    isSelectionMode = isSelectionMode,
                    isSelected = isSelected,
                    onLongClick = { toggleSongSelection(song.id) }
                )
                if (index < artist.songs.lastIndex) {
                    ListItemDivider(modifier = Modifier.padding(start = 74.dp, end = 16.dp))
                }
            }
        }
        }
    }
}

@Composable
fun PlaylistDetailScreen(
    playlist: AudioPlaylist,
    isMiniPlayerActive: Boolean = false,
    allSongs: List<Song> = emptyList(),
    currentPlayingSongId: String?,
    isPlaying: Boolean,
    onPlaySong: (Song, List<Song>) -> Unit,
    onToggleFavorite: (Song) -> Unit,
    onAddToPlaylist: (Song) -> Unit,
    onRemoveFromPlaylist: ((Long, String) -> Unit)?,
    onDeletePlaylist: ((Long) -> Unit)?,
    onAddSongsToPlaylist: ((Long, List<Song>) -> Unit)? = null,
    onToggleFavoritesBatch: (List<Song>) -> Unit = {},
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {},
    onBack: () -> Unit,
    onToggleBottomBarVisibility: ((Boolean) -> Unit)? = null
) {
    val context = LocalContext.current
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showMultiSelectAdd by remember { mutableStateOf(false) }
    var selectedSongIds by remember(playlist.id) { mutableStateOf(setOf<String>()) }
    LaunchedEffect(playlist.songs) {
        if (selectedSongIds.isNotEmpty()) {
            val validIds = playlist.songs.map { it.id }.toSet()
            selectedSongIds = selectedSongIds.intersect(validIds)
        }
    }
    val selectedSongs = remember(playlist.songs, selectedSongIds) {
        playlist.songs.filter { it.id in selectedSongIds }
    }
    val isSelectionMode = selectedSongs.isNotEmpty()

    fun toggleSongSelection(songId: String) {
        selectedSongIds = if (songId in selectedSongIds) {
            selectedSongIds - songId
        } else {
            selectedSongIds + songId
        }
    }

    if (showDeleteConfirm) {
        DeletePlaylistConfirmDialog(
            playlistName = playlist.name,
            onDismiss = { showDeleteConfirm = false },
            onConfirm = {
                showDeleteConfirm = false
                onDeletePlaylist?.invoke(playlist.id)
                onBack()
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
        AddSongsScreen(
            allSongs = allSongs,
            existingSongIds = playlist.songs.map { it.id }.toSet(),
            onBack = { showMultiSelectAdd = false },
            onAddSongs = { songs ->
                showMultiSelectAdd = false
                onAddSongsToPlaylist?.invoke(playlist.id, songs)
            }
        )
        return
    }

    BackHandler {
        if (isSelectionMode) {
            selectedSongIds = emptySet()
        } else {
            onBack()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        if (isSelectionMode) {
            VideoSelectionHeader(
                selectedCount = selectedSongs.size,
                allFavorites = selectedSongs.all { it.isFavorite },
                showInfoAction = false,
                onClearSelection = { selectedSongIds = emptySet() },
                onShare = { shareSongs(context, selectedSongs) },
                onToggleFavorite = { onToggleFavoritesBatch(selectedSongs) },
                onShowInfo = {},
                onDelete = {
                    selectedSongs.forEach { song ->
                        onRemoveFromPlaylist?.invoke(playlist.id, song.id)
                    }
                    selectedSongIds = emptySet()
                },
                itemLabel = "song",
                selectedTitles = selectedSongs.map { it.title }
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
                        text = playlist.name,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${playlist.songs.size} tracks",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = { showMultiSelectAdd = true }) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Songs",
                        tint = NovaAccent
                    )
                }
                IconButton(
                    onClick = {
                        showDeleteConfirm = true
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Playlist",
                        tint = Color(0xFFEF4444)
                    )
                }
            }

            if (playlist.songs.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { onPlaySong(playlist.songs.first(), playlist.songs) },
                        colors = ButtonDefaults.buttonColors(containerColor = NovaAccent, contentColor = Color.White),
                        shape = CircleShape,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Play All")
                    }

                    OutlinedButton(
                        onClick = {
                            val shuffledSongs = playlist.songs.shuffled()
                            if (shuffledSongs.isNotEmpty()) {
                                onPlaySong(shuffledSongs.first(), shuffledSongs)
                            }
                        },
                        shape = CircleShape,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Shuffle")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        NovaPullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) {
        if (playlist.songs.isEmpty()) {
            EmptyStateView(
                icon = Icons.Default.PlaylistPlay,
                title = "Playlist is Empty",
                description = "Add songs to '${playlist.name}' from your music library."
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 4.dp, bottom = if (isMiniPlayerActive) 86.dp else 24.dp)
            ) {
                itemsIndexed(playlist.songs, key = { _, song -> song.id }) { index, song ->
                    val isSelected = song.id in selectedSongIds
                    SongItemCard(
                        song = song,
                        isCurrentlyPlaying = (currentPlayingSongId == song.id && isPlaying),
                        onClick = {
                            if (isSelectionMode) {
                                toggleSongSelection(song.id)
                            } else {
                                onPlaySong(song, playlist.songs)
                            }
                        },
                        onToggleFavorite = { onToggleFavorite(song) },
                        onAddToPlaylist = { onAddToPlaylist(song) },
                        onRemoveFromPlaylist = { onRemoveFromPlaylist?.invoke(playlist.id, song.id) },
                        isSelectionMode = isSelectionMode,
                        isSelected = isSelected,
                        onLongClick = { toggleSongSelection(song.id) }
                    )
                    if (index < playlist.songs.lastIndex) {
                        ListItemDivider(modifier = Modifier.padding(start = 74.dp, end = 16.dp))
                    }
                }
            }
        }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SongItemCard(
    song: Song,
    isCurrentlyPlaying: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onRemoveFromPlaylist: (() -> Unit)? = null,
    onDeleteSong: (() -> Unit)? = null,
    isSelectionMode: Boolean = false,
    isSelected: Boolean = false,
    onLongClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isDark = isNightMode()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                when {
                    isSelected -> NovaAccent.copy(alpha = 0.14f)
                    isCurrentlyPlaying -> NovaAccent.copy(alpha = 0.06f)
                    else -> Color.Transparent
                }
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .testTag("song_item_${song.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Per-Song Real Embedded Art Thumbnail Box with fallback
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(
                        if (isCurrentlyPlaying) Brush.linearGradient(listOf(NovaPrimary, NovaAccent))
                        else Brush.linearGradient(
                            listOf(
                                if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFF1F5F9),
                                if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFF1F5F9)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                com.example.ui.components.SongArtworkView(
                    song = song,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    placeholder = {
                        if (!isCurrentlyPlaying) {
                            Icon(
                                imageVector = Icons.Default.MusicNote,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                )
                if (isCurrentlyPlaying) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0x66000000)),
                        contentAlignment = Alignment.Center
                    ) {
                        NowPlayingEqualizer(modifier = Modifier.size(20.dp), barColor = Color.White)
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Title & Artist
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    color = if (isSelected || isCurrentlyPlaying) NovaAccent else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = song.artist,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Text(
                        text = " • ${song.durationFormatted}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        fontSize = 11.sp
                    )
                }
            }

            if (isSelectionMode) {
                Spacer(modifier = Modifier.width(10.dp))
                Icon(
                    imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = if (isSelected) "Selected" else "Not selected",
                    tint = if (isSelected) NovaAccent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
