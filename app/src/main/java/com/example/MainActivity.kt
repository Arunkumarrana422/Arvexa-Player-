package com.example

import android.Manifest
import android.app.Activity
import android.app.NotificationManager
import android.app.PictureInPictureParams
import android.content.Context
import android.content.res.Configuration
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Rational
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.core.content.ContextCompat
import androidx.activity.result.IntentSenderRequest
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.sp
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import com.example.ui.theme.NovaAccent
import com.example.ui.theme.isNightMode
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.domain.model.AppThemeColor
import com.example.domain.model.Playlist
import com.example.domain.model.Song
import com.example.domain.model.ThemePreference
import com.example.ui.components.DeleteMultipleSongsDialog
import com.example.ui.components.DeleteMultipleVideosDialog
import com.example.ui.components.DeleteSongDialog
import com.example.ui.components.DeleteVideoDialog

import com.example.domain.model.Video
import com.example.ui.components.AddToPlaylistDialog
import com.example.ui.components.AddSongToPlaylistDialog
import com.example.ui.components.CreatePlaylistDialog
import com.example.ui.components.EqualizerBottomSheet
import com.example.ui.components.FloatingBottomNavigationBar
import com.example.ui.components.FullMusicPlayerBottomSheet
import com.example.ui.components.IosMusicWidgetView
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.components.MiniPlayerView
import com.example.ui.components.NovaAppBar
import com.example.ui.components.TopNavigationTabs
import com.example.ui.components.AppUpdateFullScreen
import com.example.ui.components.VideoInfoBottomSheet
import com.example.ui.navigation.BottomNavItems
import com.example.ui.utils.AppUpdateManager
import com.example.ui.utils.UpdateState
import com.example.ui.utils.shareVideos
import com.example.ui.navigation.Screen
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.FoldersScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MusicScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.OnlineStreamScreen
import com.example.ui.screens.PlayerScreen
import com.example.ui.screens.PlaylistsScreen
import com.example.ui.screens.PrivacyPolicyScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.VideosScreen
import com.example.ui.theme.NovaAccent
import com.example.ui.theme.NovaPlayerTheme
import com.example.ui.theme.NovaPrimary
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    private val storagePermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions.values.any { it }
        viewModel.setStoragePermission(granted)
    }

    private val mediaObserver = object : android.database.ContentObserver(android.os.Handler(android.os.Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean, uri: Uri?) {
            super.onChange(selfChange, uri)
            viewModel.scanLibrary()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        checkAndRequestPermissions()
        if (savedInstanceState == null) {
            handleIncomingIntent(intent)
        }

        setContent {
            val userSettings by viewModel.userSettings.collectAsState()
            val isFullPlayerOpen by viewModel.audioPlayerManager.isFullPlayerOpen.collectAsState()
            val currentSong by viewModel.audioPlayerManager.currentSong.collectAsState()
            val openVideoPlayerRequest by viewModel.openVideoPlayerRequest.collectAsState()
            val isMusicPlayerVisible = isFullPlayerOpen && currentSong != null

            NovaPlayerTheme(
                themePreference = userSettings.theme,
                appThemeColor = userSettings.appThemeColor,
                forceDarkSystemBars = isMusicPlayerVisible || openVideoPlayerRequest > 0L
            ) {
                NovaPlayerApp(
                    viewModel = viewModel,
                    onEnterPiP = { enterPiPMode() }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.audioPlayerManager.isAppInForeground = true
        viewModel.playerManager.isAppInForeground = true
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        try {
            notificationManager.cancel(1001)
            notificationManager.cancel(1002)
        } catch (_: Exception) {}
        try {
            contentResolver.registerContentObserver(
                android.provider.MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                true,
                mediaObserver
            )
        } catch (_: Exception) {}
        if (viewModel.hasStoragePermission.value) {
            viewModel.scanLibrary()
        }
    }

    override fun onPause() {
        super.onPause()
        try {
            contentResolver.unregisterContentObserver(mediaObserver)
        } catch (_: Exception) {}

        // Enforce background video playback preference
        val bgVideo = viewModel.userSettings.value.backgroundAudioEnabled
        if (!bgVideo) {
            if (viewModel.playerManager.isPlaying.value) {
                viewModel.playerManager.pause()
            }
        }
    }

    override fun onStop() {
        super.onStop()
        viewModel.audioPlayerManager.isAppInForeground = false
        viewModel.playerManager.isAppInForeground = false
        val bgVideo = viewModel.userSettings.value.backgroundAudioEnabled
        if (!bgVideo) {
            if (viewModel.playerManager.isPlaying.value) {
                viewModel.playerManager.pause()
            }
        } else {
            if (viewModel.playerManager.isPlaying.value) {
                viewModel.playerManager.updateVideoNotification()
            }
        }
        if (viewModel.audioPlayerManager.isPlaying.value) {
            viewModel.audioPlayerManager.updateMediaNotification()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_VIEW) {
            val uri: Uri? = intent.data ?: intent.clipData?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.uri
            if (uri != null) {
                val videoTitle = getDisplayNameFromUri(this, uri)
                val video = Video(
                    id = uri.toString(),
                    title = videoTitle,
                    path = uri.toString(),
                    uri = uri.toString(),
                    durationMs = 0L,
                    sizeBytes = 0L,
                    width = 0,
                    height = 0,
                    mimeType = intent.type ?: "video/*",
                    dateAdded = System.currentTimeMillis(),
                    folderName = "External"
                )
                viewModel.audioPlayerManager.closeFullPlayer()
                viewModel.playerManager.playVideo(video)
                viewModel.requestOpenVideoPlayer()
            }
        }
    }

    private fun getDisplayNameFromUri(context: Context, uri: Uri): String {
        var displayName: String? = null
        if (uri.scheme == "content") {
            try {
                context.contentResolver.query(
                    uri,
                    arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),
                    null,
                    null,
                    null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                        if (nameIndex != -1) {
                            displayName = cursor.getString(nameIndex)
                        }
                    }
                }
            } catch (_: Exception) {}
        }
        if (displayName.isNullOrBlank()) {
            displayName = uri.lastPathSegment
        }
        if (displayName.isNullOrBlank() || displayName == "media" || displayName!!.matches(Regex("^\\d+$"))) {
            try {
                val projection = arrayOf(android.provider.MediaStore.Video.Media.DISPLAY_NAME)
                context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(android.provider.MediaStore.Video.Media.DISPLAY_NAME)
                        if (idx != -1) {
                            displayName = cursor.getString(idx)
                        }
                    }
                }
            } catch (_: Exception) {}
        }
        if (displayName.isNullOrBlank() || displayName == "media" || displayName!!.matches(Regex("^\\d+$"))) {
            displayName = uri.path?.let { path ->
                val lastSlash = path.lastIndexOf('/')
                if (lastSlash != -1 && lastSlash < path.length - 1) path.substring(lastSlash + 1) else null
            } ?: "External Video"
        }
        return displayName!!
    }

    private fun checkAndRequestPermissions() {
        val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(
                Manifest.permission.READ_MEDIA_VIDEO,
                Manifest.permission.READ_MEDIA_AUDIO,
                Manifest.permission.POST_NOTIFICATIONS
            )
        } else {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }

        val hasPermission = permissions.all {
            ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
        }

        viewModel.setStoragePermission(hasPermission)

        if (!hasPermission) {
            storagePermissionLauncher.launch(permissions)
        }
    }

    fun updatePiPParams(isPlayingVideo: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val builder = PictureInPictureParams.Builder()
                .setAspectRatio(Rational(16, 9))

            viewModel.playerManager.playerViewBounds?.let { rect ->
                if (!rect.isEmpty) {
                    builder.setSourceRectHint(rect)
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val bgVideo = viewModel.userSettings.value.backgroundAudioEnabled
                builder.setAutoEnterEnabled(isPlayingVideo && bgVideo)
                builder.setSeamlessResizeEnabled(true)
            }
            try {
                setPictureInPictureParams(builder.build())
            } catch (_: Exception) {}
        }
    }

    private fun enterPiPMode() {
        val bgVideo = viewModel.userSettings.value.backgroundAudioEnabled
        if (!bgVideo) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val builder = PictureInPictureParams.Builder()
                .setAspectRatio(Rational(16, 9))

            viewModel.playerManager.playerViewBounds?.let { rect ->
                if (!rect.isEmpty) {
                    builder.setSourceRectHint(rect)
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                builder.setAutoEnterEnabled(true)
                builder.setSeamlessResizeEnabled(true)
            }
            try {
                enterPictureInPictureMode(builder.build())
            } catch (_: Exception) {}
        }
    }

    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean, newConfig: Configuration) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        viewModel.setIsInPiP(isInPictureInPictureMode)
        if (isInPictureInPictureMode && !viewModel.userSettings.value.backgroundAudioEnabled) {
            viewModel.playerManager.pause()
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        val bgVideo = viewModel.userSettings.value.backgroundAudioEnabled
        if (bgVideo) {
            if (viewModel.playerManager.isPlaying.value && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                enterPiPMode()
            }
        } else {
            // Strictly pause video if background video playback is turned off
            if (viewModel.playerManager.isPlaying.value) {
                viewModel.playerManager.pause()
            }
        }
    }
}

@Composable
fun NovaPlayerApp(
    viewModel: MainViewModel,
    onEnterPiP: () -> Unit
) {
    val context = LocalContext.current
    val updateManager = remember { AppUpdateManager.getInstance(context) }
    val updateState by updateManager.updateState.collectAsState()
    val availableUpdate by updateManager.availableUpdate.collectAsState()
    val showUpdateScreen by updateManager.showUpdateScreen.collectAsState()

    LaunchedEffect(Unit) {
        updateManager.checkForUpdate(isManual = false)
    }

    val userSettings by viewModel.userSettings.collectAsState()
    val currentVideoPlayingForPip by viewModel.playerManager.currentVideo.collectAsState()
    val isPlayingForPip by viewModel.playerManager.isPlaying.collectAsState()
    LaunchedEffect(isPlayingForPip, currentVideoPlayingForPip, userSettings.backgroundAudioEnabled) {
        (context as? MainActivity)?.let { activity ->
            activity.updatePiPParams(currentVideoPlayingForPip != null && isPlayingForPip && userSettings.backgroundAudioEnabled)
        }
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val isInPiP by viewModel.isInPiP.collectAsState()
    LaunchedEffect(isInPiP) {
        if (isInPiP) {
            if (currentRoute != Screen.Player.route) {
                navController.navigate(Screen.Player.route) {
                    launchSingleTop = true
                }
            }
        }
    }

    val openVideoPlayerRequest by viewModel.openVideoPlayerRequest.collectAsState()
    LaunchedEffect(openVideoPlayerRequest, navBackStackEntry) {
        if (openVideoPlayerRequest > 0L && navBackStackEntry != null) {
            if (currentRoute != Screen.Player.route) {
                navController.navigate(Screen.Player.route) {
                    launchSingleTop = true
                }
            }
            viewModel.consumeOpenVideoPlayerRequest()
        }
    }
    val allVideos by viewModel.allVideos.collectAsState()
    val favoriteVideos by viewModel.favoriteVideos.collectAsState()
    val watchHistory by viewModel.watchHistory.collectAsState()
    val continueWatching by viewModel.continueWatching.collectAsState()
    val onlineVideos by viewModel.onlineVideos.collectAsState()
    val folders by viewModel.folders.collectAsState()
    val playlists by viewModel.playlists.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val recentSearches by viewModel.recentSearches.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedFolder by viewModel.selectedFolder.collectAsState()
    val selectedPlaylist by viewModel.selectedPlaylist.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val isBottomNavVisible by viewModel.isBottomNavVisible.collectAsState()

    // Music states
    val allSongs by viewModel.allSongs.collectAsState()
    val audioPlaylists by viewModel.audioPlaylists.collectAsState()
    val currentSongPlaying by viewModel.audioPlayerManager.currentSong.collectAsState()
    val isAudioPlaying by viewModel.audioPlayerManager.isPlaying.collectAsState()
    val isFullPlayerOpen by viewModel.audioPlayerManager.isFullPlayerOpen.collectAsState()

    // Active Player Manager states
    val currentVideoPlaying by viewModel.playerManager.currentVideo.collectAsState()
    val isPlaying by viewModel.playerManager.isPlaying.collectAsState()
    val currentPosMs by viewModel.playerManager.currentPositionMs.collectAsState()

    val initialOpenPlayer = remember { viewModel.openVideoPlayerRequest.value > 0L }
    val isPlayerScreen = currentRoute == Screen.Player.route || currentRoute == "player" || (currentRoute == null && initialOpenPlayer)
    val isSettingsOrInfoScreen = currentRoute == Screen.Settings.route || currentRoute == Screen.About.route || currentRoute == Screen.PrivacyPolicy.route
    val hideMiniPlayerOnRoutes = remember(currentRoute) {
        setOf(
            Screen.Settings.route,
            Screen.About.route,
            Screen.PrivacyPolicy.route,
            Screen.Player.route,
            "player",
            "settings",
            "about",
            "privacy_policy"
        )
    }
    val rawMiniPlayerActive = isAudioPlaying || (currentSongPlaying != null && !isPlaying)
    val isMiniPlayerActive = rawMiniPlayerActive && !isPlayerScreen && !isSettingsOrInfoScreen && (currentRoute == null || currentRoute !in hideMiniPlayerOnRoutes)

    // Dialog & BottomSheet state
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var videoToAddToPlaylist by remember { mutableStateOf<Video?>(null) }
        var songToAddToPlaylist by remember { mutableStateOf<Song?>(null) }
    var songToDelete by remember { mutableStateOf<Song?>(null) }
    var songsToDelete by remember { mutableStateOf<List<Song>>(emptyList()) }
    var infoVideo by remember { mutableStateOf<Video?>(null) }
    var videoToDelete by remember { mutableStateOf<Video?>(null) }
    var videosToDelete by remember { mutableStateOf<List<Video>>(emptyList()) }
    var showEqualizerSheet by remember { mutableStateOf(false) }

    // Double back to exit state
    var lastBackPressTime by remember { mutableLongStateOf(0L) }
    val coroutineScope = rememberCoroutineScope()

    val needManageStorage by viewModel.needManageStorage.collectAsState()
    LaunchedEffect(needManageStorage) {
        if (needManageStorage && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            viewModel.showToast("Please allow All Files Access once to delete files directly")
            try {
                val intent = Intent(android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                    data = Uri.parse("package:${context.packageName}")
                }
                context.startActivity(intent)
            } catch (e: Exception) {
                try {
                    val intent = Intent(android.provider.Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
                    context.startActivity(intent)
                } catch (_: Exception) {}
            }
            viewModel.clearManageStorageFlag()
        }
    }

    val sharedPrefs = remember { context.getSharedPreferences("nova_prefs", Context.MODE_PRIVATE) }
    val startDestination = if (initialOpenPlayer) Screen.Player.route else Screen.MainTabs.route

    // Main 4 tabs Pager (Default start at Folders = index 2)
    val pagerState = rememberPagerState(initialPage = 2) { 4 }
    val videosListState = rememberLazyListState()
    val videosGridState = rememberLazyGridState()
    val foldersListState = rememberLazyListState()
    val foldersGridState = rememberLazyGridState()
    val playlistsListState = rememberLazyListState()

    val isMainTabs = currentRoute == Screen.MainTabs.route || (currentRoute == null && !initialOpenPlayer)
    val isAtMainRoot = isMainTabs && selectedFolder == null && selectedPlaylist == null && isBottomNavVisible
    val showBottomBar = isAtMainRoot
    val showTopBar = isAtMainRoot

    var selectedMainTabVideoIds by remember { mutableStateOf(setOf<String>()) }
    LaunchedEffect(allVideos) {
        if (selectedMainTabVideoIds.isNotEmpty()) {
            val validIds = allVideos.map { it.id }.toSet()
            selectedMainTabVideoIds = selectedMainTabVideoIds.intersect(validIds)
        }
    }
    LaunchedEffect(pagerState.currentPage, selectedFolder, selectedPlaylist, currentRoute) {
        selectedMainTabVideoIds = emptySet()
    }
    val selectedMainTabVideos = remember(allVideos, selectedMainTabVideoIds) {
        allVideos.filter { it.id in selectedMainTabVideoIds }
    }
    val isMainTabSelectionMode = selectedMainTabVideos.isNotEmpty() && isAtMainRoot

    fun toggleMainTabVideoSelection(videoId: String) {
        selectedMainTabVideoIds = if (videoId in selectedMainTabVideoIds) {
            selectedMainTabVideoIds - videoId
        } else {
            selectedMainTabVideoIds + videoId
        }
    }

    // Double back press to exit (only when not in selection mode)
    BackHandler(enabled = isAtMainRoot && !isMainTabSelectionMode) {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastBackPressTime < 2000L) {
            (context as? Activity)?.finish()
        } else {
            lastBackPressTime = currentTime
            viewModel.showToast("Press back again to exit")
        }
    }

    BackHandler(enabled = isMainTabSelectionMode) {
        selectedMainTabVideoIds = emptySet()
    }

    fun requestDeleteVideo(videoId: String) {
        val target = allVideos.find { it.id == videoId }
            ?: onlineVideos.find { it.id == videoId }
            ?: watchHistory.find { it.id == videoId }
            ?: continueWatching.find { it.id == videoId }
        if (target != null) {
            videoToDelete = target
        } else {
            viewModel.deleteVideo(videoId)
        }
    }

    fun requestDeleteVideos(videos: List<Video>) {
        if (videos.size == 1) {
            videoToDelete = videos.first()
        } else if (videos.size > 1) {
            videosToDelete = videos
        }
    }

    fun requestDeleteSongs(songs: List<Song>) {
        if (songs.size == 1) {
            songToDelete = songs.first()
        } else if (songs.size > 1) {
            songsToDelete = songs
        }
    }

    val density = LocalDensity.current
    var headerHeightPx by remember { mutableFloatStateOf(0f) }
    var headerOffsetPx by remember { mutableFloatStateOf(0f) }
    val currentSelectionMode by androidx.compose.runtime.rememberUpdatedState(isMainTabSelectionMode)

    LaunchedEffect(isMainTabSelectionMode) {
        if (isMainTabSelectionMode) {
            headerOffsetPx = 0f
        }
    }

    val headerNestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (currentSelectionMode || headerHeightPx <= 0f) return Offset.Zero
                val delta = available.y
                if (delta < 0f) { // Collapse header on scroll UP
                    val newOffset = (headerOffsetPx + delta).coerceIn(-headerHeightPx, 0f)
                    val consumedY = newOffset - headerOffsetPx
                    headerOffsetPx = newOffset
                    return Offset(0f, consumedY)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (headerHeightPx <= 0f) return Offset.Zero
                val delta = available.y
                if (delta > 0f) { // Unhide header ONLY when list reaches top (over-scroll)
                    val newOffset = (headerOffsetPx + delta).coerceIn(-headerHeightPx, 0f)
                    val consumedY = newOffset - headerOffsetPx
                    headerOffsetPx = newOffset
                    return Offset(0f, consumedY)
                }
                return Offset.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                if (headerHeightPx > 0f) {
                    val target = if (headerOffsetPx < -headerHeightPx / 2f) -headerHeightPx else 0f
                    Animatable(headerOffsetPx).animateTo(
                        targetValue = target,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                    ) {
                        headerOffsetPx = value
                    }
                }
                return super.onPostFling(consumed, available)
            }
        }
    }

    Scaffold(
        topBar = {
            if (showTopBar) {
                val topTitle = when (pagerState.currentPage) {
                    0 -> "Arvexa Player"
                    1 -> "Video Library"
                    2 -> "Folders"
                    3 -> "Playlists"
                    else -> "Arvexa Player"
                }
                val currentNavIndex = if (currentRoute == Screen.Music.route) {
                    BottomNavItems.indexOfFirst { it.route == Screen.Music.route }
                } else if (currentRoute == Screen.MainTabs.route) {
                    pagerState.currentPage
                } else {
                    -1
                }

                val visibleHeaderHeightDp = if (headerHeightPx > 0f) {
                    with(density) { (headerHeightPx + headerOffsetPx).coerceAtLeast(0f).toDp() }
                } else {
                    null
                }

                val headerProgress = if (headerHeightPx > 0f) {
                    ((headerHeightPx + headerOffsetPx) / headerHeightPx).coerceIn(0f, 1f)
                } else {
                    1f
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (visibleHeaderHeightDp != null) {
                                    Modifier.height(visibleHeaderHeightDp)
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
                                    if (size.height > 0 && headerHeightPx == 0f) {
                                        headerHeightPx = size.height.toFloat()
                                    }
                                }
                                .graphicsLayer {
                                    alpha = headerProgress
                                    scaleY = headerProgress
                                    scaleX = 0.85f + (0.15f * headerProgress)
                                    transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 0.5f)
                                }
                        ) {
                            val currentTab = pagerState.currentPage
                            val activeViewMode = if (currentTab == 2) userSettings.folderViewMode else userSettings.viewMode
                            val activeSortOption = if (currentTab == 2) userSettings.folderSortOption else userSettings.sortOption

                            NovaAppBar(
                                title = topTitle,
                                isRefreshing = isScanning,
                                isUpdateAvailable = (availableUpdate != null),
                                currentViewMode = activeViewMode,
                                currentSortOption = activeSortOption,
                                showViewSortButton = (currentTab in 0..2),
                                onViewModeChange = { mode ->
                                    if (currentTab == 2) {
                                        viewModel.setFolderViewMode(mode)
                                    } else {
                                        viewModel.setViewMode(mode)
                                    }
                                },
                                onSortOptionChange = { sort ->
                                    if (currentTab == 2) {
                                        viewModel.setFolderSortOption(sort)
                                    } else {
                                        viewModel.setSortOption(sort)
                                    }
                                },
                                onUpdateClick = { updateManager.openUpdateScreen() },
                                onSearchClick = { navController.navigate(Screen.Search.route) },
                                onSettingsClick = { navController.navigate(Screen.Settings.route) },
                                isSelectionMode = isMainTabSelectionMode,
                                selectedCount = selectedMainTabVideos.size,
                                allSelectedFavorites = selectedMainTabVideos.all { it.isFavorite },
                                showSelectionInfoAction = (selectedMainTabVideos.size == 1),
                                onClearSelection = { selectedMainTabVideoIds = emptySet() },
                                onSelectionShare = { shareVideos(context, selectedMainTabVideos) },
                                onSelectionFavorite = { viewModel.toggleFavoritesBatch(selectedMainTabVideos) },
                                onSelectionInfo = { selectedMainTabVideos.singleOrNull()?.let { infoVideo = it } },
                                onSelectionDelete = { requestDeleteVideos(selectedMainTabVideos) },
                                selectedTitles = selectedMainTabVideos.map { it.title }
                            )
                        }
                    }
                    TopNavigationTabs(
                        items = BottomNavItems,
                        selectedIndex = currentNavIndex,
                        onItemSelected = { index, item ->
                            if (item.route == Screen.Music.route) {
                                navController.navigate(Screen.Music.route) {
                                    launchSingleTop = true
                                }
                            } else {
                                if (item.route == Screen.Folders.route) {
                                    viewModel.selectFolder(null)
                                } else if (item.route == Screen.Playlists.route) {
                                    viewModel.selectPlaylist(null)
                                }
                                if (currentRoute != Screen.MainTabs.route) {
                                    navController.popBackStack(Screen.MainTabs.route, false)
                                }
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(index)
                                }
                            }
                        }
                    )
                }
            }
        },
        contentWindowInsets = WindowInsets.statusBars,
        containerColor = if (isPlayerScreen) Color.Black else MaterialTheme.colorScheme.background
    ) { innerPadding ->
        val isDarkThemeActive = isNightMode()
        val miniPlayerBackdropLayer = rememberGraphicsLayer()
        val backdropOriginInRoot = remember { mutableStateOf(Offset.Zero) }
        val backdropTickHolder = remember { object { var count = 0 } }
        val backdropDrawTick = remember { mutableIntStateOf(0) }
        val captureMiniPlayerBackdrop = isDarkThemeActive &&
            isMiniPlayerActive &&
            !isPlayerScreen &&
            !isSettingsOrInfoScreen &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

        Box(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(headerNestedScrollConnection)
                .padding(if (isPlayerScreen) androidx.compose.foundation.layout.PaddingValues(0.dp) else innerPadding)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .onGloballyPositioned { coords ->
                        backdropOriginInRoot.value = coords.positionInRoot()
                    }
                    .drawWithContent {
                        if (captureMiniPlayerBackdrop && size.width > 0f && size.height > 0f) {
                            miniPlayerBackdropLayer.record {
                                this@drawWithContent.drawContent()
                            }
                            drawLayer(miniPlayerBackdropLayer)
                            backdropTickHolder.count += 1
                            backdropDrawTick.intValue = backdropTickHolder.count
                        } else {
                            drawContent()
                        }
                    }
                    .background(if (isPlayerScreen) Color.Black else MaterialTheme.colorScheme.background)
            ) {
                NavHost(
                    navController = navController,
                    startDestination = startDestination,
                    modifier = Modifier.fillMaxSize(),
                enterTransition = {
                    if (targetState.destination.route == Screen.Player.route ||
                        initialState.destination.route == Screen.Player.route
                    ) {
                        EnterTransition.None
                    } else {
                        fadeIn(animationSpec = tween(250))
                    }
                },
                exitTransition = {
                    if (targetState.destination.route == Screen.Player.route ||
                        initialState.destination.route == Screen.Player.route
                    ) {
                        ExitTransition.None
                    } else {
                        fadeOut(animationSpec = tween(250))
                    }
                },
                popEnterTransition = {
                    if (targetState.destination.route == Screen.Player.route ||
                        initialState.destination.route == Screen.Player.route
                    ) {
                        EnterTransition.None
                    } else {
                        fadeIn(animationSpec = tween(250))
                    }
                },
                popExitTransition = {
                    if (targetState.destination.route == Screen.Player.route ||
                        initialState.destination.route == Screen.Player.route
                    ) {
                        ExitTransition.None
                    } else {
                        fadeOut(animationSpec = tween(250))
                    }
                }
            ) {
composable(Screen.Onboarding.route) {
                    OnboardingScreen(
                        onGetStarted = {
                            sharedPrefs.edit().putBoolean("onboarding_completed", true).apply()
                            viewModel.setOnboardingCompleted(true)
                            navController.navigate(Screen.MainTabs.route) {
                                popUpTo(Screen.Onboarding.route) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Screen.MainTabs.route) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize(),
                        userScrollEnabled = isAtMainRoot
                    ) { page ->
                        when (page) {
                            0 -> HomeScreen(
                                continueWatching = continueWatching,
                                recentVideos = allVideos,
                                featuredStreams = onlineVideos,
                                folders = folders,
                                playlists = playlists,
                                allVideosCount = allVideos.size,
                                currentPlayingVideoId = currentVideoPlaying?.id,
                                isPlaying = isPlaying,
                                currentPosMs = currentPosMs,
                                onPlayVideo = { video, playlist ->
                                    viewModel.playerManager.playVideo(video, playlist)
                                    navController.navigate(Screen.Player.route)
                                },
                                onNavigateToMusic = {
                                    navController.navigate(Screen.Music.route)
                                },
                                onNavigateToVideos = {
                                    coroutineScope.launch { pagerState.animateScrollToPage(1) }
                                },
                                onNavigateToFolders = {
                                    coroutineScope.launch { pagerState.animateScrollToPage(2) }
                                },
                                onNavigateToPlaylists = {
                                    coroutineScope.launch { pagerState.animateScrollToPage(3) }
                                },
                                onNavigateToFavorites = { navController.navigate(Screen.Favorites.route) },
                                onNavigateToHistory = { navController.navigate(Screen.History.route) },
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onAddToPlaylist = { videoToAddToPlaylist = it },
                                onShowVideoInfo = { infoVideo = it },
                                onDeleteVideo = { requestDeleteVideo(it) },
                                onShowEqualizer = { showEqualizerSheet = true },
                                isMiniPlayerActive = isMiniPlayerActive,
                                isRefreshing = isRefreshing,
                                onRefresh = { viewModel.refreshLibrary() },
                                selectedVideoIds = selectedMainTabVideoIds,
                                onToggleVideoSelection = { toggleMainTabVideoSelection(it) }
                            )

                            1 -> VideosScreen(
                                videos = allVideos,
                                sortOption = userSettings.sortOption,
                                viewMode = userSettings.viewMode,
                                isScanning = isRefreshing,
                                currentPlayingVideoId = currentVideoPlaying?.id,
                                isPlaying = isPlaying,
                                currentPosMs = currentPosMs,
                                onSortChange = { viewModel.setSortOption(it) },
                                onViewModeChange = { viewModel.setViewMode(it) },
                                onRefresh = { viewModel.refreshLibrary() },
                                onPlayVideo = { video, playlist ->
                                    viewModel.playerManager.playVideo(video, playlist)
                                    navController.navigate(Screen.Player.route)
                                },
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onAddToPlaylist = { videoToAddToPlaylist = it },
                                onShowVideoInfo = { infoVideo = it },
                                onDeleteVideo = { requestDeleteVideo(it) },
                                isMiniPlayerActive = isMiniPlayerActive,
                                listState = videosListState,
                                gridState = videosGridState,
                                selectedVideoIds = selectedMainTabVideoIds,
                                onToggleVideoSelection = { toggleMainTabVideoSelection(it) }
                            )

                            2 -> FoldersScreen(
                                folders = folders,
                                selectedFolder = selectedFolder,
                                viewMode = userSettings.folderViewMode,
                                sortOption = userSettings.folderSortOption,
                                onViewModeChange = { viewModel.setFolderViewMode(it) },
                                onSortChange = { viewModel.setFolderSortOption(it) },
                                currentPlayingVideoId = currentVideoPlaying?.id,
                                isPlaying = isPlaying,
                                currentPosMs = currentPosMs,
                                currentPlayingVideo = currentVideoPlaying,
                                isScanning = isRefreshing,
                                onRefresh = { viewModel.refreshLibrary() },
                                onSelectFolder = { viewModel.selectFolder(it) },
                                onPlayVideo = { video, playlist ->
                                    viewModel.playerManager.playVideo(video, playlist)
                                    navController.navigate(Screen.Player.route)
                                },
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onAddToPlaylist = { videoToAddToPlaylist = it },
                                onShowVideoInfo = { infoVideo = it },
                                onDeleteVideo = { requestDeleteVideo(it) },
                                onToggleFavoritesBatch = { viewModel.toggleFavoritesBatch(it) },
                                onDeleteVideos = { requestDeleteVideos(it) },
                                isMiniPlayerActive = isMiniPlayerActive,
                                overviewListState = foldersListState,
                                overviewGridState = foldersGridState
                            )

                            3 -> PlaylistsScreen(
                                playlists = playlists,
                                selectedPlaylist = selectedPlaylist,
                                playlistVideosFlow = { id -> viewModel.getPlaylistVideos(id) },
                                allVideos = allVideos,
                                currentPlayingVideoId = currentVideoPlaying?.id,
                                isPlaying = isPlaying,
                                currentPosMs = currentPosMs,
                                onSelectPlaylist = { viewModel.selectPlaylist(it) },
                                onCreatePlaylistClick = { showCreatePlaylistDialog = true },
                                onDeletePlaylist = { viewModel.deletePlaylist(it) },
                                onRemoveFromPlaylist = { pId, vId -> viewModel.removeVideoFromPlaylist(pId, vId) },
                                onAddVideosToPlaylist = { plId, videos ->
                                    viewModel.addVideosToPlaylist(plId, videos)
                                    viewModel.showToast("Added ${videos.size} videos")
                                },
                                onPlayVideo = { video, playlist ->
                                    viewModel.playerManager.playVideo(video, playlist)
                                    navController.navigate(Screen.Player.route)
                                },
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onAddToPlaylist = { videoToAddToPlaylist = it },
                                onShowVideoInfo = { infoVideo = it },
                                onToggleFavoritesBatch = { viewModel.toggleFavoritesBatch(it) },
                                onToggleBottomBarVisibility = { viewModel.setBottomNavVisible(it) },
                                isMiniPlayerActive = isMiniPlayerActive,
                                isRefreshing = isRefreshing,
                                onRefresh = { viewModel.refreshLibrary() },
                                listState = playlistsListState
                            )
                        }
                    }
                }

                composable(Screen.Music.route) {
                    MusicScreen(
                        songs = allSongs,
                        playlists = audioPlaylists,
                        currentPlayingSongId = currentSongPlaying?.id,
                        isPlaying = isAudioPlaying,
                        onPlaySong = { song, queue ->
                            viewModel.audioPlayerManager.playSong(song, queue)
                            viewModel.audioPlayerManager.openFullPlayer()
                        },
                        onToggleFavorite = { viewModel.toggleFavoriteSong(it) },
                        onDeleteSong = { songToDelete = it },
                        onAddToPlaylist = { song ->
                            songToAddToPlaylist = song
                        },
                        onCreatePlaylist = { name ->
                            viewModel.createAudioPlaylist(name)
                        },
                        onRemoveFromPlaylist = { plId, songId ->
                            viewModel.removeSongFromAudioPlaylist(plId, songId)
                        },
                        onDeletePlaylist = { plId ->
                            viewModel.deleteAudioPlaylist(plId)
                        },
                        onAddSongsToPlaylist = { plId, songs ->
                            viewModel.addSongsToAudioPlaylist(plId, songs)
                            viewModel.showToast("Added ${songs.size} songs")
                        },
                        onBack = { navController.popBackStack() },
                        onToggleBottomBarVisibility = { viewModel.setBottomNavVisible(it) },
                        onToggleFavoritesBatch = { viewModel.toggleFavoriteSongsBatch(it) },
                        onDeleteSongs = { requestDeleteSongs(it) },
                        isMiniPlayerActive = isMiniPlayerActive,
                        isRefreshing = isRefreshing,
                        onRefresh = { viewModel.refreshLibrary() }
                    )
                }

                composable(Screen.Favorites.route) {
                    FavoritesScreen(
                        favorites = favoriteVideos,
                        currentPlayingVideoId = currentVideoPlaying?.id,
                        isPlaying = isPlaying,
                        currentPosMs = currentPosMs,
                        onPlayVideo = { video, playlist ->
                            viewModel.playerManager.playVideo(video, playlist)
                            navController.navigate(Screen.Player.route)
                        },
                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                        onToggleFavoritesBatch = { viewModel.toggleFavoritesBatch(it) },
                        onAddToPlaylist = { videoToAddToPlaylist = it },
                        onShowVideoInfo = { infoVideo = it },
                        onClearAllFavorites = { viewModel.clearAllFavorites() },
                        isMiniPlayerActive = isMiniPlayerActive,
                        isRefreshing = isRefreshing,
                        onRefresh = { viewModel.refreshLibrary() }
                    )
                }

                composable(Screen.History.route) {
                    HistoryScreen(
                        history = watchHistory,
                        currentPlayingVideoId = currentVideoPlaying?.id,
                        isPlaying = isPlaying,
                        currentPosMs = currentPosMs,
                        onPlayVideo = { video, playlist ->
                            viewModel.playerManager.playVideo(video, playlist)
                            navController.navigate(Screen.Player.route)
                        },
                        onRemoveFromHistory = { viewModel.removeFromHistory(it) },
                        onClearAllHistory = { viewModel.clearAllHistory() },
                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                        onToggleFavoritesBatch = { viewModel.toggleFavoritesBatch(it) },
                        onAddToPlaylist = { videoToAddToPlaylist = it },
                        onShowVideoInfo = { infoVideo = it },
                        isMiniPlayerActive = isMiniPlayerActive,
                        isRefreshing = isRefreshing,
                        onRefresh = { viewModel.refreshLibrary() }
                    )
                }

                composable(Screen.Search.route) {
                    SearchScreen(
                        query = searchQuery,
                        searchResults = searchResults,
                        recentSearches = recentSearches,
                        currentPlayingVideoId = currentVideoPlaying?.id,
                        isPlaying = isPlaying,
                        currentPosMs = currentPosMs,
                        onQueryChange = { viewModel.setSearchQuery(it) },
                        onSearch = { viewModel.commitSearchQuery(it) },
                        onBack = { navController.popBackStack() },
                        onDeleteRecentSearch = { viewModel.deleteSearchQuery(it) },
                        onClearAllSearches = { viewModel.clearSearchHistory() },
                        onPlayVideo = { video, playlist ->
                            viewModel.playerManager.playVideo(video, playlist)
                            navController.navigate(Screen.Player.route)
                        },
                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                        onAddToPlaylist = { videoToAddToPlaylist = it },
                        onShowVideoInfo = { infoVideo = it },
                        onDeleteVideo = { requestDeleteVideo(it) },
                        onToggleFavoritesBatch = { viewModel.toggleFavoritesBatch(it) },
                        onDeleteVideos = { requestDeleteVideos(it) },
                        isMiniPlayerActive = isMiniPlayerActive
                    )
                }

                composable(Screen.Settings.route) {
                    SettingsScreen(
                        settings = userSettings,
                        onBack = { navController.popBackStack() },
                        onThemeChange = { viewModel.setTheme(it) },
                        onThemeColorChange = { viewModel.setAppThemeColor(it) },
                        onDefaultSpeedChange = { viewModel.setDefaultSpeed(it) },
                        onDoubleTapSeekChange = { viewModel.setDoubleTapSeek(it) },
                        onDoubleTapPlayPauseToggle = { viewModel.setDoubleTapPlayPause(it) },
                        onGesturesToggle = { viewModel.setGesturesEnabled(it) },
                        onSwipeBrightnessToggle = { viewModel.setSwipeBrightness(it) },
                        onSwipeVolumeToggle = { viewModel.setSwipeVolume(it) },
                        onSwipeSeekToggle = { viewModel.setSwipeSeek(it) },
                        onBackgroundAudioToggle = { viewModel.setBackgroundAudio(it) },
                        onHwDecoderToggle = { viewModel.setHardwareDecoder(it) },
                        onSaveHistoryToggle = { viewModel.setSaveHistory(it) },
                        onIncludeSmallVideosToggle = { viewModel.setIncludeSmallVideos(it) },
                        onRescanLibrary = { viewModel.refreshLibrary() },
                        onClearWatchHistory = { viewModel.clearAllHistory() },
                        onClearSearchHistory = { viewModel.clearSearchHistory() },
                        onNavigateToAbout = { navController.navigate(Screen.About.route) },
                        onNavigateToPrivacyPolicy = { navController.navigate(Screen.PrivacyPolicy.route) },
                        onShowEqualizer = { showEqualizerSheet = true }
                    )
                }

                composable(Screen.About.route) {
                    AboutScreen(
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Screen.PrivacyPolicy.route) {
                    PrivacyPolicyScreen(
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Screen.Player.route) {
                    PlayerScreen(
                        playerManager = viewModel.playerManager,
                        settings = userSettings,
                        onFontSizeChange = { viewModel.setSubtitleFontSize(it) },
                        onColorChange = { text, bg -> viewModel.setSubtitleColors(text, bg) },
                        onBack = {
                            if (!navController.popBackStack()) {
                                navController.navigate(Screen.MainTabs.route) {
                                    popUpTo(Screen.Player.route) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        },
                        onEnterPiP = onEnterPiP
                    )
                }
            }
            }

            // MiniPlayer Overlay with smooth slide in/out animation
            AnimatedVisibility(
                visible = isMiniPlayerActive && !isPlayerScreen && !isSettingsOrInfoScreen,
                enter = slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) + fadeIn(animationSpec = tween(250)),
                exit = slideOutVertically(
                    targetOffsetY = { it },
                    animationSpec = tween(250)
                ) + fadeOut(animationSpec = tween(200)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Floating Pill MiniPlayer bar: Audio only
                    if (isAudioPlaying || (currentSongPlaying != null && !isPlaying)) {
                        MiniAudioPlayerBar(
                            audioPlayerManager = viewModel.audioPlayerManager,
                            onExpand = {
                                viewModel.audioPlayerManager.openFullPlayer()
                            },
                            backdropGraphicsLayer = if (captureMiniPlayerBackdrop) miniPlayerBackdropLayer else null,
                            backdropOriginInRoot = { backdropOriginInRoot.value },
                            backdropDrawTick = { backdropDrawTick.intValue }
                        )
                    }
                }
            }
        }
    }

    // Modal dialogs
    if (showCreatePlaylistDialog) {
        CreatePlaylistDialog(
            onDismiss = { showCreatePlaylistDialog = false },
            onCreate = { name, desc ->
                viewModel.createPlaylist(name, desc)
                showCreatePlaylistDialog = false
            }
        )
    }

    videoToAddToPlaylist?.let { video ->
        AddToPlaylistDialog(
            video = video,
            playlists = playlists,
            onDismiss = { videoToAddToPlaylist = null },
            onSelectPlaylist = { playlist ->
                viewModel.addVideoToPlaylist(playlist.id, video)
                videoToAddToPlaylist = null
            },
            onCreateNewPlaylist = {
                videoToAddToPlaylist = null
                showCreatePlaylistDialog = true
            }
        )
    }

    songToAddToPlaylist?.let { song ->
        AddSongToPlaylistDialog(
            song = song,
            playlists = audioPlaylists,
            onDismiss = { songToAddToPlaylist = null },
            onSelectPlaylist = { playlist ->
                viewModel.addSongToAudioPlaylist(playlist.id, song)
                songToAddToPlaylist = null
                viewModel.showToast("Added to ${playlist.name}")
            },
            onCreateNewPlaylist = {
                songToAddToPlaylist = null
                showCreatePlaylistDialog = true
            }
        )
    }

    songToDelete?.let { song ->
        DeleteSongDialog(
            song = song,
            onDismiss = { songToDelete = null },
            onConfirm = { deleteFromFileSystem ->
                if (deleteFromFileSystem && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !android.os.Environment.isExternalStorageManager()) {
                    viewModel.showToast("Please allow All Files Access to delete from storage")
                    try {
                        val intent = Intent(android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                            data = Uri.parse("package:${context.packageName}")
                        }
                        context.startActivity(intent)
                    } catch (_: Exception) {
                        try {
                            val intent = Intent(android.provider.Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
                            context.startActivity(intent)
                        } catch (_: Exception) {}
                    }
                } else {
                    viewModel.deleteSong(song, deleteFromFileSystem)
                    songToDelete = null
                    viewModel.showToast(
                        if (deleteFromFileSystem) "Song permanently deleted from storage" else "Song removed from library"
                    )
                }
            }
        )
    }

    if (songsToDelete.isNotEmpty()) {
        val count = songsToDelete.size
        DeleteMultipleSongsDialog(
            songs = songsToDelete,
            onDismiss = { songsToDelete = emptyList() },
            onConfirm = { deleteFromFileSystem ->
                if (deleteFromFileSystem && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !android.os.Environment.isExternalStorageManager()) {
                    viewModel.showToast("Please allow All Files Access to delete from storage")
                    try {
                        val intent = Intent(android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                            data = Uri.parse("package:${context.packageName}")
                        }
                        context.startActivity(intent)
                    } catch (_: Exception) {
                        try {
                            val intent = Intent(android.provider.Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
                            context.startActivity(intent)
                        } catch (_: Exception) {}
                    }
                } else {
                    viewModel.deleteSongs(songsToDelete, deleteFromFileSystem)
                    songsToDelete = emptyList()
                    viewModel.showToast(
                        if (deleteFromFileSystem) "$count songs permanently deleted from storage" else "$count songs removed from library"
                    )
                }
            }
        )
    }

    videoToDelete?.let { video ->
        DeleteVideoDialog(
            video = video,
            onDismiss = { videoToDelete = null },
            onConfirm = { deleteFromFileSystem ->
                if (deleteFromFileSystem && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !android.os.Environment.isExternalStorageManager()) {
                    viewModel.showToast("Please allow All Files Access to delete from storage")
                    try {
                        val intent = Intent(android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                            data = Uri.parse("package:${context.packageName}")
                        }
                        context.startActivity(intent)
                    } catch (_: Exception) {
                        try {
                            val intent = Intent(android.provider.Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
                            context.startActivity(intent)
                        } catch (_: Exception) {}
                    }
                } else {
                    viewModel.deleteVideo(video, deleteFromFileSystem)
                    videoToDelete = null
                    selectedMainTabVideoIds = emptySet()
                    viewModel.showToast(
                        if (deleteFromFileSystem) "Video permanently deleted from storage" else "Video removed from library"
                    )
                }
            }
        )
    }

    if (videosToDelete.isNotEmpty()) {
        val count = videosToDelete.size
        DeleteMultipleVideosDialog(
            videos = videosToDelete,
            onDismiss = { videosToDelete = emptyList() },
            onConfirm = { deleteFromFileSystem ->
                if (deleteFromFileSystem && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !android.os.Environment.isExternalStorageManager()) {
                    viewModel.showToast("Please allow All Files Access to delete from storage")
                    try {
                        val intent = Intent(android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                            data = Uri.parse("package:${context.packageName}")
                        }
                        context.startActivity(intent)
                    } catch (_: Exception) {
                        try {
                            val intent = Intent(android.provider.Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
                            context.startActivity(intent)
                        } catch (_: Exception) {}
                    }
                } else {
                    viewModel.deleteVideos(videosToDelete, deleteFromFileSystem)
                    videosToDelete = emptyList()
                    selectedMainTabVideoIds = emptySet()
                    viewModel.showToast(
                        if (deleteFromFileSystem) "$count videos permanently deleted from storage" else "$count videos removed from library"
                    )
                }
            }
        )
    }

    infoVideo?.let { video ->
        VideoInfoBottomSheet(
            video = video,
            onDismiss = { infoVideo = null }
        )
    }

    if (isFullPlayerOpen && currentSongPlaying != null) {
        FullMusicPlayerBottomSheet(
            audioPlayerManager = viewModel.audioPlayerManager,
            onDismiss = { viewModel.audioPlayerManager.closeFullPlayer() }
        )
    }

    if (showEqualizerSheet) {
        EqualizerBottomSheet(
            onDismiss = { showEqualizerSheet = false },
            isForVideo = false
        )
    }

    // Animated Pill Toast Overlay just below header
    val toastMsg by viewModel.toastMessage.collectAsState()
    val isDark = isSystemInDarkTheme()
    val toastBg = if (isDark) Color(0xEEF2F4F8) else Color(0xEE1E2230)
    val toastTextColor = if (isDark) Color(0xFF1A1D24) else Color.White
    val toastBorderColor = if (isDark) NovaAccent.copy(alpha = 0.4f) else NovaAccent.copy(alpha = 0.5f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 130.dp, start = 16.dp, end = 16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        AnimatedVisibility(
            visible = toastMsg != null,
            enter = slideInVertically(initialOffsetY = { -it / 2 }) + fadeIn() + scaleIn(initialScale = 0.9f),
            exit = slideOutVertically(targetOffsetY = { -it / 2 }) + fadeOut() + scaleOut(targetScale = 0.9f)
        ) {
            if (toastMsg != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(toastBg)
                        .border(1.dp, toastBorderColor, RoundedCornerShape(50))
                        .padding(horizontal = 24.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = toastMsg ?: "",
                        color = toastTextColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                LaunchedEffect(toastMsg) {
                    delay(2000L)
                    viewModel.clearToast()
                }
            }
        }
    }

    AnimatedVisibility(
        visible = showUpdateScreen && (availableUpdate != null || updateState !is UpdateState.Idle),
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
    ) {
        AppUpdateFullScreen(
            updateState = updateState,
            fallbackInfo = availableUpdate,
            onUpdateClick = { info -> updateManager.startDownload(info) },
            onInstallClick = { file -> updateManager.installApk(file) },
            onDismiss = { updateManager.closeUpdateScreen() },
            onBrowserDownloadClick = { url -> updateManager.openInBrowser(url) }
        )
    }
}
