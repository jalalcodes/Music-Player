package com.jllapps.mymusicplayer

import androidx.compose.ui.platform.LocalContext
import coil.request.ImageRequest
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage

// Reusable Album Cover with Futuristic Fallback
@Composable
fun AlbumCover(uri: Uri, modifier: Modifier = Modifier, cornerRadius: Int = 12, sizePx: Int = 200) {
    val context = LocalContext.current
    val imageRequest = remember(uri, sizePx) {
        ImageRequest.Builder(context)
            .data(uri)
            .size(sizePx)
            .crossfade(false)
            .build()
    }
    SubcomposeAsyncImage(
        model = imageRequest,
        contentDescription = "Album Art",
        contentScale = ContentScale.Crop,
        modifier = modifier.clip(RoundedCornerShape(cornerRadius.dp)),
        error = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.linearGradient(listOf(Color(0xFF3B185F), Color(0xFF1C1C24)))),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.MusicNote, contentDescription = null, tint = ElectricPurple)
            }
        }
    )
}

// Reusable Song Row
@Composable
fun SongRow(
    song: Song,
    isPlaying: Boolean,
    isFavorite: Boolean,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPlay)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AlbumCover(uri = song.albumArtUri, modifier = Modifier.size(48.dp), cornerRadius = 10)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.title,
                color = if (isPlaying) ElectricPurple else TextPrimary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = song.artist,
                color = TextSecondary,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = formatDuration(song.durationMs),
            color = TextSecondary,
            fontSize = 12.sp,
            modifier = Modifier.padding(end = 8.dp)
        )
        IconButton(onClick = onToggleFavorite) {
            Icon(
                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = "Favorite",
                tint = if (isFavorite) ElectricPurple else TextSecondary
            )
        }
    }
}

// 1. HOME SCREEN
@Composable
fun HomeScreen(
    songs: List<Song>,
    currentSong: Song?,
    onPlaySong: (Int) -> Unit,
    onOpenPlaylist: (String, List<Song>) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AmbientHeaderBrush),
        contentPadding = PaddingValues(bottom = 140.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ElectricPurple.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("JlL", color = ElectricPurple, fontWeight = FontWeight.ExtraBold)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Good evening, player", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text("Ready for your session", fontSize = 13.sp, color = TextSecondary)
                }
            }
        }

        // Quick-Pick Grid
        item {
            Text("Quick Picks", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
            val picks = songs.take(6)
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                picks.chunked(2).forEach { rowSongs ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowSongs.forEach { song ->
                            val idx = songs.indexOf(song)
                            Surface(
                                color = ElevatedCard,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onPlaySong(idx) }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    AlbumCover(uri = song.albumArtUri, modifier = Modifier.size(52.dp), cornerRadius = 12)
                                    Text(
                                        text = song.title,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Recently Added Carousel
        item {
            Spacer(Modifier.height(16.dp))
            Text("Recently Added", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                itemsIndexed(songs.take(10)) { index, song ->
                    Column(modifier = Modifier.width(140.dp).clickable { onPlaySong(index) }) {
                        AlbumCover(uri = song.albumArtUri, modifier = Modifier.size(140.dp), cornerRadius = 16)
                        Spacer(Modifier.height(6.dp))
                        Text(song.title, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(song.artist, color = TextSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        // Featured Mixes
        item {
            Spacer(Modifier.height(16.dp))
            Text("Featured Mixes", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                val mixes = listOf("Late Night Focus" to songs.take(8), "Cybernetic Beats" to songs.reversed().take(8))
                items(mixes) { (title, mixSongs) ->
                    Surface(
                        color = ElevatedCard,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .width(180.dp)
                            .height(90.dp)
                            .clickable { onOpenPlaylist(title, mixSongs) }
                    ) {
                        Box(
                            modifier = Modifier
                                .background(Brush.horizontalGradient(listOf(Color(0xFF3B185F), ElevatedCard)))
                                .padding(14.dp),
                            contentAlignment = Alignment.BottomStart
                        ) {
                            Column {
                                Text(title, fontWeight = FontWeight.Bold, color = TextPrimary)
                                Text("${mixSongs.size} tracks", fontSize = 12.sp, color = TextSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}

// 2. LIBRARY SCREEN
@Composable
fun LibraryScreen(
    songs: List<Song>,
    currentSong: Song?,
    favoriteIds: Set<Long>,
    onPlaySong: (Int) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onOpenCollection: (String, List<Song>) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var sortOption by remember { mutableStateOf("A-Z") }
    var showSortMenu by remember { mutableStateOf(false) }
    val tabs = listOf("Songs", "Albums", "Artists")

    val sortedSongs = remember(songs, sortOption) {
        when (sortOption) {
            "Newest" -> songs.sortedByDescending { it.dateAdded }
            "Duration" -> songs.sortedByDescending { it.durationMs }
            "Artist" -> songs.sortedBy { it.artist.lowercase() }
            else -> songs.sortedBy { it.title.lowercase() }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(DeepBlack)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Library", fontSize = 26.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Box {
                FilledTonalButton(onClick = { showSortMenu = true }) {
                    Icon(Icons.Default.Sort, contentDescription = "Sort", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(sortOption, fontSize = 13.sp)
                }
                DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                    listOf("A-Z", "Newest", "Duration", "Artist").forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = { sortOption = option; showSortMenu = false }
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .clip(CircleShape)
                .background(CharcoalSurface)
                .padding(4.dp)
        ) {
            tabs.forEachIndexed { index, label ->
                val selected = selectedTab == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(if (selected) ElectricPurple else Color.Transparent)
                        .clickable { selectedTab = index }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, color = if (selected) Color.White else TextSecondary, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        when (selectedTab) {
            0 -> LazyColumn(contentPadding = PaddingValues(bottom = 140.dp)) {
                items(sortedSongs, key = { it.id }) { song ->
                    SongRow(
                        song = song,
                        isPlaying = currentSong?.id == song.id,
                        isFavorite = favoriteIds.contains(song.id),
                        onPlay = { onPlaySong(songs.indexOf(song)) },
                        onToggleFavorite = { onToggleFavorite(song.id) }
                    )
                }
            }
            1 -> {
                val albums = sortedSongs.groupBy { it.album }.toList()
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 140.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(albums, key = { it.first }) { (albumName, albumSongs) ->
                        Column(modifier = Modifier.clickable { onOpenCollection(albumName, albumSongs) }) {
                            AlbumCover(uri = albumSongs.first().albumArtUri, modifier = Modifier.fillMaxWidth().aspectRatio(1f), cornerRadius = 16, sizePx = 350)
                            Spacer(Modifier.height(6.dp))
                            Text(albumName, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${albumSongs.size} tracks", color = TextSecondary, fontSize = 12.sp)
                        }
                    }
                }
            }
            2 -> {
                val artists = sortedSongs.groupBy { it.artist }.toList()
                LazyColumn(contentPadding = PaddingValues(bottom = 140.dp)) {
                    items(artists, key = { it.first }) { (artistName, artistSongs) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenCollection(artistName, artistSongs) }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(48.dp).clip(CircleShape).background(ElevatedCard),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = ElectricPurple)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(artistName, fontWeight = FontWeight.SemiBold)
                                Text("${artistSongs.size} songs", color = TextSecondary, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// 3. SEARCH SCREEN
@Composable
fun SearchScreen(
    songs: List<Song>,
    currentSong: Song?,
    favoriteIds: Set<Long>,
    onPlaySong: (Song) -> Unit,
    onToggleFavorite: (Long) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query, songs) {
        if (query.isBlank()) emptyList()
        else songs.filter {
            it.title.contains(query, ignoreCase = true) ||
                    it.artist.contains(query, ignoreCase = true) ||
                    it.album.contains(query, ignoreCase = true)
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(DeepBlack).padding(top = 16.dp)) {
        Text("Search", fontSize = 26.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp))
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Songs, artists, or albums...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ElectricPurple) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) { Icon(Icons.Default.Close, contentDescription = "Clear") }
                }
            },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        )
        Spacer(Modifier.height(12.dp))

        if (query.isBlank()) {
            Text("Quick Filters", fontWeight = FontWeight.SemiBold, color = TextSecondary, modifier = Modifier.padding(horizontal = 16.dp))
            Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Instrumental", "Bass", "Live", "Remix").forEach { tag ->
                    AssistChip(onClick = { query = tag }, label = { Text(tag) })
                }
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(bottom = 140.dp)) {
                items(filtered) { song ->
                    SongRow(
                        song = song,
                        isPlaying = currentSong?.id == song.id,
                        isFavorite = favoriteIds.contains(song.id),
                        onPlay = { onPlaySong(song) },
                        onToggleFavorite = { onToggleFavorite(song.id) }
                    )
                }
            }
        }
    }
}

// 4. PLAYLISTS & COLLECTION DETAIL SCREEN
@Composable
fun PlaylistsScreen(
    playlists: Map<String, List<Song>>,
    onCreatePlaylist: (String) -> Unit,
    onOpenPlaylist: (String, List<Song>) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().background(DeepBlack).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text("Playlists", fontSize = 26.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            FilledTonalButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("New")
            }
        }
        Spacer(Modifier.height(16.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 140.dp)
        ) {
            items(playlists.toList()) { (name, list) ->
                Surface(
                    color = ElevatedCard,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.clickable { onOpenPlaylist(name, list) }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Brush.linearGradient(listOf(ElectricPurple.copy(alpha = 0.4f), CharcoalSurface))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.QueueMusic, contentDescription = null, modifier = Modifier.size(48.dp), tint = ElectricPurple)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(name, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${list.size} tracks", color = TextSecondary, fontSize = 12.sp)
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("New Playlist") },
            text = { OutlinedTextField(value = newName, onValueChange = { newName = it }, placeholder = { Text("Playlist name") }) },
            confirmButton = {
                Button(onClick = {
                    if (newName.isNotBlank()) {
                        onCreatePlaylist(newName.trim())
                        newName = ""
                        showDialog = false
                    }
                }) { Text("Create") }
            }
        )
    }
}

// 5. FAVORITES & COLLECTION VIEW
@Composable
fun CollectionDetailScreen(
    title: String,
    songs: List<Song>,
    currentSong: Song?,
    favoriteIds: Set<Long>,
    showBack: Boolean = false,
    onBack: () -> Unit = {},
    onPlayAll: (List<Song>, Boolean) -> Unit,
    onPlaySong: (Song) -> Unit,
    onToggleFavorite: (Long) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(DeepBlack),
        contentPadding = PaddingValues(bottom = 140.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AmbientHeaderBrush)
                    .padding(16.dp)
            ) {
                Column {
                    if (showBack) {
                        IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(ElectricPurple.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Favorite, contentDescription = null, tint = ElectricPurple, modifier = Modifier.size(36.dp))
                        }
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text(title, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                            Text("${songs.size} Tracks", color = TextSecondary)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = { onPlayAll(songs, false) },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Play All")
                        }
                        FilledTonalButton(
                            onClick = { onPlayAll(songs, true) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Shuffle, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Shuffle")
                        }
                    }
                }
            }
        }
        items(songs) { song ->
            SongRow(
                song = song,
                isPlaying = currentSong?.id == song.id,
                isFavorite = favoriteIds.contains(song.id),
                onPlay = { onPlaySong(song) },
                onToggleFavorite = { onToggleFavorite(song.id) }
            )
        }
    }
}

// 6. NOW PLAYING FULL-SCREEN CENTERPIECE
@Composable
fun NowPlayingScreen(
    song: Song,
    isPlaying: Boolean,
    isFavorite: Boolean,
    shuffleEnabled: Boolean,
    repeatMode: Int,
    positionMs: Long,
    durationMs: Long,
    onClose: () -> Unit,
    onOpenQueue: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onSeek: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleRepeat: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val safeDuration = durationMs.coerceAtLeast(1L)
    var sliderPos by remember(positionMs) { mutableFloatStateOf(positionMs.toFloat() / safeDuration) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NowPlayingAmbientBrush)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onClose) { Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Minimize", modifier = Modifier.size(30.dp)) }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("PLAYING FROM LIBRARY", fontSize = 11.sp, color = TextSecondary, letterSpacing = 1.sp)
                Text(song.album, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = onOpenQueue) { Icon(Icons.Default.QueueMusic, contentDescription = "Queue") }
        }

        Spacer(Modifier.weight(1f))

        // Hero Album Cover with Purple Glow
        AlbumCover(
            uri = song.albumArtUri,
            cornerRadius = 24,
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .aspectRatio(1f)
                .shadow(24.dp, RoundedCornerShape(24.dp), ambientColor = ElectricPurple, spotColor = ElectricPurple)
        )

        Spacer(Modifier.weight(1f))

        // Song Info & Favorite Heart
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(song.title, fontSize = 22.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(song.artist, fontSize = 15.sp, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (isFavorite) ElectricPurple else TextSecondary,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // Interactive Scrubber
        Slider(
            value = sliderPos.coerceIn(0f, 1f),
            onValueChange = { sliderPos = it },
            onValueChangeFinished = { onSeek((sliderPos * safeDuration).toLong()) },
            colors = SliderDefaults.colors(thumbColor = ElectricPurple, activeTrackColor = ElectricPurple)
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(formatDuration((sliderPos * safeDuration).toLong()), fontSize = 12.sp, color = TextSecondary)
            Text(formatDuration(safeDuration), fontSize = 12.sp, color = TextSecondary)
        }

        Spacer(Modifier.height(20.dp))

        // 5-Button Transport Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onToggleShuffle) {
                Icon(Icons.Default.Shuffle, contentDescription = "Shuffle", tint = if (shuffleEnabled) ElectricPurple else TextSecondary)
            }
            IconButton(onClick = onPrev) {
                Icon(Icons.Default.SkipPrevious, contentDescription = "Previous", modifier = Modifier.size(36.dp))
            }
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .shadow(16.dp, CircleShape, ambientColor = ElectricPurple, spotColor = ElectricPurple)
                    .clip(CircleShape)
                    .background(ElectricPurple)
                    .clickable(onClick = onTogglePlay),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = "Play/Pause",
                    tint = Color.White,
                    modifier = Modifier.size(38.dp)
                )
            }
            IconButton(onClick = onNext) {
                Icon(Icons.Default.SkipNext, contentDescription = "Next", modifier = Modifier.size(36.dp))
            }
            IconButton(onClick = onToggleRepeat) {
                Icon(
                    imageVector = if (repeatMode == 1) Icons.Default.RepeatOne else Icons.Default.Repeat,
                    contentDescription = "Repeat",
                    tint = if (repeatMode != 0) ElectricPurple else TextSecondary
                )
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

// 7. QUEUE DRAWER SHEET
@Composable
fun QueueSheetContent(
    queue: List<Song>,
    currentIndex: Int,
    onSelectTrack: (Int) -> Unit,
    onMoveUp: (Int) -> Unit,
    onRemove: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Text("Up Next Queue", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("${queue.size} songs in session", fontSize = 13.sp, color = TextSecondary)
        Spacer(Modifier.height(12.dp))
        LazyColumn(modifier = Modifier.heightIn(max = 420.dp)) {
            itemsIndexed(queue) { index, song ->
                val isCurrent = index == currentIndex
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isCurrent) ElectricPurple.copy(alpha = 0.15f) else Color.Transparent)
                        .clickable { onSelectTrack(index) }
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (index > 0) {
                        IconButton(onClick = { onMoveUp(index) }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Move Up", tint = TextSecondary)
                        }
                    } else {
                        Spacer(Modifier.width(32.dp))
                    }
                    AlbumCover(uri = song.albumArtUri, modifier = Modifier.size(40.dp), cornerRadius = 8)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(song.title, fontWeight = FontWeight.SemiBold, color = if (isCurrent) ElectricPurple else TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(song.artist, fontSize = 12.sp, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    if (!isCurrent) {
                        IconButton(onClick = { onRemove(index) }) {
                            Icon(Icons.Default.Close, contentDescription = "Remove", tint = TextSecondary)
                        }
                    }
                }
            }
        }
    }
}

fun formatDuration(ms: Long): String {
    val totalSeconds = (ms / 1000).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}

