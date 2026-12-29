package com.mkmusify.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.viewModels
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.media3.common.Player
import kotlinx.coroutines.delay

private val Ivory: Color @Composable get() = LocalMusifyPalette.current.background
private val Charcoal: Color @Composable get() = LocalMusifyPalette.current.foreground
private val CardWhite: Color @Composable get() = LocalMusifyPalette.current.card
private val Grey: Color @Composable get() = LocalMusifyPalette.current.muted
private val WarmGrey: Color @Composable get() = LocalMusifyPalette.current.accent

class MainActivity : ComponentActivity() {
    private val vm by viewModels<PlayerViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MusifyTheme(vm.paletteId) {
                VantaApp(vm)
            }
        }
    }
}

@Composable
fun MusifyTheme(paletteId: String, content: @Composable () -> Unit) {
    val palette = musifyPalettes.firstOrNull { it.id == paletteId } ?: musifyPalettes.first()
    CompositionLocalProvider(LocalMusifyPalette provides palette) {
        val scheme = if (palette.dark) darkColorScheme(
            primary = palette.accent, background = palette.background,
            surface = palette.card, onSurface = palette.foreground
        ) else lightColorScheme(
            primary = palette.accent, background = palette.background,
            surface = palette.card, onSurface = palette.foreground
        )
        MaterialTheme(colorScheme = scheme, content = content)
    }
}

@Composable
fun VantaApp(vm: PlayerViewModel) {
    val context = LocalContext.current
    var tab by remember { mutableStateOf("Home") }
    var search by remember { mutableStateOf("") }
    var fullPlayer by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var showSettings by remember { mutableStateOf(false) }
    var showLyrics by remember { mutableStateOf(false) }
    var showSleep by remember { mutableStateOf(false) }
    var positionMs by remember { mutableLongStateOf(0L) }
    LaunchedEffect(vm.current?.id) { showLyrics = false }
    if (showSettings) PaletteDialog(vm.paletteId, { vm.setPalette(it); showSettings = false }, { showSettings = false })
    if (showLyrics && vm.current != null) {
        val id = vm.current!!.id
        LyricsDialog(vm.current!!, vm.lyrics(id), positionMs, { vm.saveLyrics(id, it) }, { showLyrics = false })
    }
    if (showSleep) SleepDialog(vm.sleepMinutes, { vm.setSleepTimer(it); showSleep = false }, { showSleep = false })

    val permission = remember {
        if (Build.VERSION.SDK_INT >= 33) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
    }

    fun hasAudioPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            permission
        ) == PackageManager.PERMISSION_GRANTED
    }

    var allowed by remember { mutableStateOf(hasAudioPermission()) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        allowed = granted
        if (granted) vm.scanDeviceAudio()
    }

    LaunchedEffect(Unit) {
        if (allowed) vm.scanDeviceAudio()
    }

    LaunchedEffect(vm.current, vm.playing) {
        while (true) {
            progress = vm.progress()
            positionMs = vm.positionMs()
            delay(500)
        }
    }

    Scaffold(
        containerColor = Ivory,
        bottomBar = {
            if (!fullPlayer) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(CardWhite)
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    NavItem("⌂", "Home", tab) { tab = "Home" }
                    NavItem("⌕", "Search", tab) { tab = "Search" }
                    NavItem("♡", "Library", tab) { tab = "Library" }
                }
            }
        }
    ) { padding ->

        if (fullPlayer && vm.current != null) {
            FullPlayer(
                track = vm.current!!,
                playing = vm.playing,
                progress = progress,
                shuffle = vm.shuffle,
                repeat = vm.repeat,
                favourite = vm.current!!.id in vm.favourites,
                onBack = { fullPlayer = false },
                onToggle = { vm.toggle() },
                onNext = { vm.next() },
                onPrevious = { vm.previous() },
                onSeek = { vm.seek(it) },
                onShuffle = { vm.toggleShuffle() },
                onRepeat = { vm.cycleRepeat() },
                onFavourite = { vm.toggleFavourite(vm.current!!.id) },
                speed = vm.speed,
                onSpeed = { vm.cycleSpeed() },
                onLyrics = { showLyrics = true },
                onSleep = { showSleep = true }
            )
        } else {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "VANTA",
                            fontSize = 27.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Charcoal,
                            letterSpacing = 4.sp
                        )
                        Text(
                            "Your music. Your moment. · Creator: KANON",
                            color = Grey,
                            fontSize = 12.sp
                        )
                    }
                    Text("⚙", fontSize = 30.sp, color = Charcoal,
                        modifier = Modifier.clip(CircleShape).clickable { showSettings = true }.padding(8.dp))
                }

                if (!allowed) {
                    Column(
                        Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(25.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("♫", fontSize = 65.sp, color = Charcoal)
                        Spacer(Modifier.height(15.dp))
                        Text(
                            "Your music library",
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold,
                            color = Charcoal
                        )
                        Text(
                            "Allow audio access to find music on your phone.",
                            color = Grey
                        )
                        Spacer(Modifier.height(20.dp))
                        Button(
                            onClick = { permissionLauncher.launch(permission) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Charcoal
                            )
                        ) {
                            Text("Allow Audio Access")
                        }
                    }
                } else {
                    when (tab) {
                        "Home" -> {
                            LazyColumn(
                                Modifier.weight(1f),
                                contentPadding = PaddingValues(
                                    start = 20.dp,
                                    end = 20.dp,
                                    bottom = 15.dp
                                ),
                                verticalArrangement = Arrangement.spacedBy(13.dp)
                            ) {
                                item {
                                    Box(
                                        Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(24.dp))
                                            .background(Brush.linearGradient(listOf(Color(0xFF202331), LocalMusifyPalette.current.accent)))
                                            .padding(24.dp)
                                    ) {
                                        Column {
                                            Text(
                                                "YOUR SOUND.",
                                                color = WarmGrey,
                                                fontSize = 12.sp,
                                                letterSpacing = 2.sp
                                            )
                                            Spacer(Modifier.height(8.dp))
                                            Text(
                                                "Feel the\nMusic.",
                                                color = Color.White,
                                                fontSize = 35.sp,
                                                fontWeight = FontWeight.Bold,
                                                lineHeight = 40.sp
                                            )
                                            Text(
                                                "${vm.tracks.size} songs on your device",
                                                color = Color.LightGray,
                                                fontSize = 13.sp
                                            )
                                        }
                                    }
                                }

                                item {
                                    Row(
                                        Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "Your Songs",
                                            fontSize = 21.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Charcoal,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            "↻ Refresh",
                                            color = Grey,
                                            modifier = Modifier.clickable {
                                                vm.scanDeviceAudio()
                                            }
                                        )
                                    }
                                }

                                if (vm.tracks.isEmpty()) {
                                    item {
                                        EmptyMessage("No music found on your device.")
                                    }
                                }

                                items(vm.tracks, key = { it.id }) { track ->
                                    TrackRow(
                                        track,
                                        track.id in vm.favourites,
                                        { vm.play(track) },
                                        { vm.toggleFavourite(track.id) }
                                    )
                                }
                            }
                        }

                        "Search" -> {
                            Column(
                                Modifier
                                    .weight(1f)
                                    .padding(horizontal = 20.dp)
                            ) {
                                Text(
                                    "Search music",
                                    fontSize = 25.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Charcoal
                                )
                                Spacer(Modifier.height(12.dp))
                                OutlinedTextField(
                                    value = search,
                                    onValueChange = { search = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = { Text("Songs, artists, albums") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                Spacer(Modifier.height(12.dp))

                                val results = vm.tracks.filter {
                                    it.title.contains(search, true) ||
                                    it.artist.contains(search, true) ||
                                    it.album.contains(search, true)
                                }

                                LazyColumn {
                                    items(results, key = { it.id }) { track ->
                                        TrackRow(
                                            track,
                                            track.id in vm.favourites,
                                            { vm.play(track) },
                                            { vm.toggleFavourite(track.id) }
                                        )
                                    }
                                }
                            }
                        }

                        "Library" -> {
                            Column(
                                Modifier
                                    .weight(1f)
                                    .padding(horizontal = 20.dp)
                            ) {
                                Text(
                                    "Your Library",
                                    fontSize = 25.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Charcoal
                                )
                                Spacer(Modifier.height(15.dp))
                                Text(
                                    "♥  Favourite Songs",
                                    color = Grey,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(Modifier.height(10.dp))

                                val favTracks = vm.tracks.filter {
                                    it.id in vm.favourites
                                }

                                if (favTracks.isEmpty()) {
                                    EmptyMessage("No favourite songs yet.")
                                } else {
                                    LazyColumn {
                                        items(favTracks, key = { it.id }) { track ->
                                            TrackRow(
                                                track,
                                                true,
                                                { vm.play(track) },
                                                { vm.toggleFavourite(track.id) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (vm.current != null && !fullPlayer) {
                    MiniPlayer(
                        vm.current!!,
                        vm.playing,
                        { fullPlayer = true },
                        { vm.toggle() },
                        { vm.next() }
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyMessage(message: String) {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(25.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(message, color = Grey)
    }
}

@Composable
fun NavItem(
    symbol: String,
    label: String,
    selected: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 22.dp, vertical = 4.dp)
    ) {
        Text(
            symbol,
            fontSize = 23.sp,
            color = if (selected == label) Charcoal else Grey
        )
        Text(
            label,
            fontSize = 11.sp,
            color = if (selected == label) Charcoal else Grey
        )
    }
}

@Composable
fun TrackRow(
    track: Track,
    favourite: Boolean,
    onClick: () -> Unit,
    onFavourite: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(17.dp))
            .background(CardWhite)
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(53.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Charcoal),
            contentAlignment = Alignment.Center
        ) {
            Text("♪", color = Color.White, fontSize = 27.sp)
        }

        Spacer(Modifier.width(13.dp))

        Column(Modifier.weight(1f)) {
            Text(
                track.title,
                fontWeight = FontWeight.Bold,
                color = Charcoal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                track.artist,
                color = Grey,
                fontSize = 12.sp,
                maxLines = 1
            )
        }

        Text(
            if (favourite) "♥" else "♡",
            color = Charcoal,
            fontSize = 23.sp,
            modifier = Modifier
                .clickable { onFavourite() }
                .padding(8.dp)
        )
    }
}

@Composable
fun MiniPlayer(
    track: Track,
    playing: Boolean,
    onOpen: () -> Unit,
    onToggle: () -> Unit,
    onNext: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 7.dp)
            .clip(RoundedCornerShape(17.dp))
            .background(Charcoal)
            .clickable { onOpen() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("♪", color = Color.White, fontSize = 25.sp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                track.title,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                track.artist,
                color = Color.LightGray,
                fontSize = 11.sp
            )
        }
        Text(
            if (playing) "Ⅱ" else "▶",
            color = Color.White,
            fontSize = 20.sp,
            modifier = Modifier.clickable { onToggle() }.padding(8.dp)
        )
        Text(
            "»",
            color = Color.White,
            fontSize = 24.sp,
            modifier = Modifier.clickable { onNext() }.padding(5.dp)
        )
    }
}

@Composable
fun FullPlayer(
    track: Track,
    playing: Boolean,
    progress: Float,
    shuffle: Boolean,
    repeat: Int,
    favourite: Boolean,
    onBack: () -> Unit,
    onToggle: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Float) -> Unit,
    onShuffle: () -> Unit,
    onRepeat: () -> Unit,
    onFavourite: () -> Unit,
    speed: Float,
    onSpeed: () -> Unit,
    onLyrics: () -> Unit,
    onSleep: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Ivory)
            .padding(horizontal = 25.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "⌄",
                fontSize = 32.sp,
                color = Charcoal,
                modifier = Modifier.clickable { onBack() }
            )
            Spacer(Modifier.weight(1f))
            Text(
                "NOW PLAYING",
                color = Grey,
                fontSize = 12.sp,
                letterSpacing = 2.sp
            )
            Spacer(Modifier.weight(1f))
            Text("♪", fontSize = 24.sp, color = Charcoal)
        }

        Spacer(Modifier.weight(1f))

        Box(
            Modifier
                .fillMaxWidth()
                .heightIn(max = 290.dp)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(28.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF202331), LocalMusifyPalette.current.accent))),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "VANTA\n♪",
                color = Color.White,
                fontSize = 55.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 65.sp
            )
        }

        Spacer(Modifier.height(30.dp))

        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    track.title,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Charcoal,
                    maxLines = 1
                )
                Text(track.artist, color = Grey)
                Text(track.album, color = WarmGrey, fontSize = 12.sp)
            }
            Text(
                if (favourite) "♥" else "♡",
                fontSize = 28.sp,
                color = Charcoal,
                modifier = Modifier.clickable { onFavourite() }
            )
        }

        Slider(
            value = progress,
            onValueChange = onSeek,
            modifier = Modifier.fillMaxWidth(),
            colors = SliderDefaults.colors(
                thumbColor = Charcoal,
                activeTrackColor = Charcoal,
                inactiveTrackColor = WarmGrey
            )
        )

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                if (shuffle) "🔀" else "⇄",
                fontSize = 22.sp,
                color = if (shuffle) Charcoal else Grey,
                modifier = Modifier.clickable { onShuffle() }
            )
            Text(
                "|◀",
                fontSize = 27.sp,
                color = Charcoal,
                modifier = Modifier.clickable { onPrevious() }
            )
            Box(
                Modifier
                    .size(68.dp)
                    .clip(CircleShape)
                    .background(Charcoal)
                    .clickable { onToggle() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (playing) "Ⅱ" else "▶",
                    color = Color.White,
                    fontSize = 26.sp
                )
            }
            Text(
                "▶|",
                fontSize = 27.sp,
                color = Charcoal,
                modifier = Modifier.clickable { onNext() }
            )
            Text(
                when (repeat) {
                    Player.REPEAT_MODE_ALL -> "🔁"
                    Player.REPEAT_MODE_ONE -> "🔂"
                    else -> "↻"
                },
                fontSize = 22.sp,
                color = if (repeat == Player.REPEAT_MODE_OFF) Grey else Charcoal,
                modifier = Modifier.clickable { onRepeat() }
            )
        }

        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            TextButton(onClick = onLyrics) { Text("Lyrics") }
            TextButton(onClick = onSpeed) { Text("${speed}×") }
            TextButton(onClick = onSleep) { Text("Sleep") }
        }
    }
}
