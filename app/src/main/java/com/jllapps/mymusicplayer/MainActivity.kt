package com.jllapps.mymusicplayer

import android.Manifest
import android.content.ComponentName
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            JlLMusicTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = DeepBlack) {
                    JlLMusicApp()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JlLMusicApp() {
    val context = LocalContext.current
    val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    var hasPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED)
    }
    var allSongs by remember { mutableStateOf<List<Song>>(emptyList()) }
    var queue by remember { mutableStateOf<List<Song>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(false) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var shuffleEnabled by remember { mutableStateOf(false) }
    var repeatMode by remember { mutableIntStateOf(Player.REPEAT_MODE_OFF) }

    // App State
    var selectedTab by remember { mutableIntStateOf(0) }
    var showNowPlaying by remember { mutableStateOf(false) }
    var showQueueSheet by remember { mutableStateOf(false) }
    var favoriteIds by remember { mutableStateOf(setOf<Long>()) }
    var customPlaylists by remember { mutableStateOf(mapOf<String, List<Song>>()) }
    var activeCollection by remember { mutableStateOf<Pair<String, List<Song>>?>(null) }

    var controller by remember { mutableStateOf<MediaController?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { hasPermission = it }

    // Connect MediaController
    DisposableEffect(Unit) {
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        future.addListener({
            val mc = future.get()
            controller = mc
            mc.addListener(object : Player.Listener {
                override fun onIsPlayingChanged(playing: Boolean) { isPlaying = playing }
                override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                    currentIndex = mc.currentMediaItemIndex
                    durationMs = mc.duration.coerceAtLeast(0L)
                }
            })
        }, MoreExecutors.directExecutor())
        onDispose { MediaController.releaseFuture(future) }
    }

    // Live Progress Ticker
    LaunchedEffect(isPlaying, controller) {
        while (isPlaying) {
            positionMs = controller?.currentPosition ?: 0L
            durationMs = controller?.duration?.coerceAtLeast(0L) ?: 0L
            delay(500)
        }
    }

    fun playQueue(newQueue: List<Song>, startIndex: Int = 0, shuffle: Boolean = false) {
        if (newQueue.isEmpty()) return
        queue = newQueue
        currentIndex = startIndex
        val items = newQueue.map { song ->
            MediaItem.Builder()
                .setUri(song.uri)
                .setMediaMetadata(MediaMetadata.Builder().setTitle(song.title).setArtist(song.artist).build())
                .build()
        }
        controller?.shuffleModeEnabled = shuffle
        shuffleEnabled = shuffle
        controller?.setMediaItems(items, startIndex, 0L)
        controller?.prepare()
        controller?.play()
    }

    LaunchedEffect(hasPermission, controller) {
        if (hasPermission && controller != null) {
            allSongs = getAllSongs(context)
            if (allSongs.isNotEmpty() && queue.isEmpty()) {
                queue = allSongs
                val items = allSongs.map { song ->
                    MediaItem.Builder()
                        .setUri(song.uri)
                        .setMediaMetadata(MediaMetadata.Builder().setTitle(song.title).setArtist(song.artist).build())
                        .build()
                }
                controller?.setMediaItems(items)
                controller?.prepare()
            }
        }
    }

    if (!hasPermission) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Button(onClick = { launcher.launch(permission) }, colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple)) {
                Text("Grant Audio Permission")
            }
        }
        return
    }

    val currentSong = queue.getOrNull(currentIndex)

    if (showNowPlaying && currentSong != null) {
        NowPlayingScreen(
            song = currentSong,
            isPlaying = isPlaying,
            isFavorite = favoriteIds.contains(currentSong.id),
            shuffleEnabled = shuffleEnabled,
            repeatMode = repeatMode,
            positionMs = positionMs,
            durationMs = durationMs,
            onClose = { showNowPlaying = false },
            onOpenQueue = { showQueueSheet = true },
            onTogglePlay = { if (isPlaying) controller?.pause() else controller?.play() },
            onNext = { controller?.seekToNext() },
            onPrev = { controller?.seekToPrevious() },
            onSeek = { controller?.seekTo(it); positionMs = it },
            onToggleShuffle = {
                shuffleEnabled = !shuffleEnabled
                controller?.shuffleModeEnabled = shuffleEnabled
            },
            onToggleRepeat = {
                repeatMode = when (repeatMode) {
                    Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                    Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                    else -> Player.REPEAT_MODE_OFF
                }
                controller?.repeatMode = repeatMode
            },
            onToggleFavorite = {
                favoriteIds = if (favoriteIds.contains(currentSong.id)) favoriteIds - currentSong.id else favoriteIds + currentSong.id
            }
        )
    } else {
        Scaffold(
            containerColor = DeepBlack,
            bottomBar = {
                Column(modifier = Modifier.background(Color.Transparent)) {
                    // Floating Glass Mini-Player
                    if (currentSong != null) {
                        Surface(
                            color = ElevatedCard.copy(alpha = 0.92f),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .clickable { showNowPlaying = true }
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AlbumCover(uri = currentSong.albumArtUri, modifier = Modifier.size(44.dp), cornerRadius = 10)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(currentSong.title, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(currentSong.artist, fontSize = 12.sp, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    IconButton(onClick = { if (isPlaying) controller?.pause() else controller?.play() }) {
                                        Icon(
                                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            contentDescription = "Play/Pause",
                                            tint = ElectricPurple,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                    IconButton(onClick = { controller?.seekToNext() }) {
                                        Icon(Icons.Default.SkipNext, contentDescription = "Next")
                                    }
                                }
                                val progress = if (durationMs > 0) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
                                LinearProgressIndicator(
                                    progress = { progress },
                                    color = ElectricPurple,
                                    trackColor = Color.Transparent,
                                    modifier = Modifier.fillMaxWidth().height(2.dp)
                                )
                            }
                        }
                    }

                    // 5-Tab Navigation Bar
                    NavigationBar(containerColor = CharcoalSurface) {
                        val navItems = listOf(
                            Triple("Home", Icons.Default.Home, 0),
                            Triple("Library", Icons.Default.LibraryMusic, 1),
                            Triple("Search", Icons.Default.Search, 2),
                            Triple("Playlists", Icons.Default.QueueMusic, 3),
                            Triple("Favorites", Icons.Default.Favorite, 4)
                        )
                        navItems.forEach { (label, icon, idx) ->
                            NavigationBarItem(
                                selected = selectedTab == idx && activeCollection == null,
                                onClick = { selectedTab = idx; activeCollection = null },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label, fontSize = 11.sp) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ElectricPurple,
                                    selectedTextColor = ElectricPurple,
                                    indicatorColor = ElectricPurple.copy(alpha = 0.15f)
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(top = innerPadding.calculateTopPadding())) {
                val collection = activeCollection
                if (collection != null) {
                    CollectionDetailScreen(
                        title = collection.first,
                        songs = collection.second,
                        currentSong = currentSong,
                        favoriteIds = favoriteIds,
                        showBack = true,
                        onBack = { activeCollection = null },
                        onPlayAll = { list, shuf -> playQueue(list, 0, shuf) },
                        onPlaySong = { song -> playQueue(collection.second, collection.second.indexOf(song)) },
                        onToggleFavorite = { id -> favoriteIds = if (favoriteIds.contains(id)) favoriteIds - id else favoriteIds + id }
                    )
                } else {
                    when (selectedTab) {
                        0 -> HomeScreen(
                            songs = allSongs,
                            currentSong = currentSong,
                            onPlaySong = { idx -> playQueue(allSongs, idx) },
                            onOpenPlaylist = { title, list -> activeCollection = title to list }
                        )
                        1 -> LibraryScreen(
                            songs = allSongs,
                            currentSong = currentSong,
                            favoriteIds = favoriteIds,
                            onPlaySong = { idx -> playQueue(allSongs, idx) },
                            onToggleFavorite = { id -> favoriteIds = if (favoriteIds.contains(id)) favoriteIds - id else favoriteIds + id },
                            onOpenCollection = { title, list -> activeCollection = title to list }
                        )
                        2 -> SearchScreen(
                            songs = allSongs,
                            currentSong = currentSong,
                            favoriteIds = favoriteIds,
                            onPlaySong = { song -> playQueue(allSongs, allSongs.indexOf(song)) },
                            onToggleFavorite = { id -> favoriteIds = if (favoriteIds.contains(id)) favoriteIds - id else favoriteIds + id }
                        )
                        3 -> PlaylistsScreen(
                            playlists = customPlaylists.ifEmpty { mapOf("My Mix" to allSongs.take(10)) },
                            onCreatePlaylist = { name -> customPlaylists = customPlaylists + (name to allSongs.take(5)) },
                            onOpenPlaylist = { title, list -> activeCollection = title to list }
                        )
                        4 -> CollectionDetailScreen(
                            title = "Favorites",
                            songs = allSongs.filter { favoriteIds.contains(it.id) },
                            currentSong = currentSong,
                            favoriteIds = favoriteIds,
                            onPlayAll = { list, shuf -> playQueue(list, 0, shuf) },
                            onPlaySong = { song ->
                                val favs = allSongs.filter { favoriteIds.contains(it.id) }
                                playQueue(favs, favs.indexOf(song))
                            },
                            onToggleFavorite = { id -> favoriteIds = if (favoriteIds.contains(id)) favoriteIds - id else favoriteIds + id }
                        )
                    }
                }
            }
        }
    }

    if (showQueueSheet) {
        ModalBottomSheet(
            onDismissRequest = { showQueueSheet = false },
            containerColor = CharcoalSurface
        ) {
            QueueSheetContent(
                queue = queue,
                currentIndex = currentIndex,
                onSelectTrack = { idx -> controller?.seekTo(idx, 0L); controller?.play() },
                onMoveUp = { idx ->
                    if (idx > 0) {
                        val mutable = queue.toMutableList()
                        val item = mutable.removeAt(idx)
                        mutable.add(idx - 1, item)
                        queue = mutable
                        controller?.moveMediaItem(idx, idx - 1)
                    }
                },
                onRemove = { idx ->
                    val mutable = queue.toMutableList()
                    mutable.removeAt(idx)
                    queue = mutable
                    controller?.removeMediaItem(idx)
                }
            )
        }
    }
}

