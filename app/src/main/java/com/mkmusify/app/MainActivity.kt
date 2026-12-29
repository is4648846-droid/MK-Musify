
package com.mkmusify.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val Ivory = Color(0xFFF5F4F0)
private val Charcoal = Color(0xFF242424)
private val CardWhite = Color(0xFFFFFFFF)
private val Grey = Color(0xFF858585)
private val WarmGrey = Color(0xFFA49B8C)

class MainActivity : ComponentActivity() {
    private val vm by viewModels<PlayerViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MusifyTheme {
                MusifyApp(vm)
            }
        }
    }
}

@Composable
fun MusifyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Charcoal,
            onPrimary = Color.White,
            background = Ivory,
            surface = CardWhite,
            onSurface = Charcoal,
            secondary = WarmGrey
        ),
        content = content
    )
}

@Composable
fun MusifyApp(vm: PlayerViewModel) {
    var tab by remember { mutableStateOf("Home") }
    var search by remember { mutableStateOf("") }
    var fullPlayer by remember { mutableStateOf(false) }

    val current = vm.current
    val playing = vm.playing
    val favourites = vm.favourites

    var progress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(current, playing) {
        while (true) {
            progress = vm.progress().coerceIn(0f, 1f)
            delay(500)
        }
    }

    Scaffold(
        containerColor = Ivory,
        bottomBar = {
            if (!fullPlayer) {
                Row(
                    modifier = Modifier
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

        if (fullPlayer && current != null) {
            FullPlayer(
                track = current,
                playing = playing,
                progress = progress,
                onBack = { fullPlayer = false },
                onToggle = { vm.toggle() },
                onNext = { vm.next() },
                onPrevious = { vm.previous() },
                onSeek = { vm.seek(it) },
                favourite = current.id in favourites,
                onFavourite = { vm.toggleFavourite(current.id) }
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "MK MUSIFY",
                            fontSize = 23.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Charcoal,
                            letterSpacing = 2.sp
                        )
                        Text(
                            "Your music, your moment.",
                            color = Grey,
                            fontSize = 12.sp
                        )
                    }
                    Text("♪", fontSize = 30.sp, color = Charcoal)
                }

                when (tab) {
                    "Home" -> {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(
                                start = 20.dp,
                                end = 20.dp,
                                bottom = 20.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(Charcoal)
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
                                            fontSize = 34.sp,
                                            fontWeight = FontWeight.Bold,
                                            lineHeight = 39.sp
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            "Discover your favourite sound.",
                                            color = Color.LightGray,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }

                            item {
                                Text(
                                    "Recently Added",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Charcoal
                                )
                            }

                            items(catalog) { track ->
                                TrackRow(
                                    track = track,
                                    favourite = track.id in favourites,
                                    onClick = { vm.play(track) },
                                    onFavourite = {
                                        vm.toggleFavourite(track.id)
                                    }
                                )
                            }
                        }
                    }

                    "Search" -> {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 20.dp)
                        ) {
                            Text(
                                "Search music",
                                fontSize = 25.sp,
                                fontWeight = FontWeight.Bold,
                                color = Charcoal
                            )
                            Spacer(Modifier.height(15.dp))
                            OutlinedTextField(
                                value = search,
                                onValueChange = { search = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("Songs, artists, albums") },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Charcoal,
                                    unfocusedBorderColor = WarmGrey
                                )
                            )
                            Spacer(Modifier.height(15.dp))
                            val results = catalog.filter {
                                it.title.contains(search, true) ||
                                it.artist.contains(search, true) ||
                                it.album.contains(search, true)
                            }
                            LazyColumn {
                                items(results) { track ->
                                    TrackRow(
                                        track = track,
                                        favourite = track.id in favourites,
                                        onClick = { vm.play(track) },
                                        onFavourite = {
                                            vm.toggleFavourite(track.id)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    "Library" -> {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 20.dp)
                        ) {
                            Text(
                                "Your Library",
                                fontSize = 25.sp,
                                fontWeight = FontWeight.Bold,
                                color = Charcoal
                            )
                            Spacer(Modifier.height(18.dp))
                            Text(
                                "♡  Favourite Songs",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Grey
                            )
                            Spacer(Modifier.height(10.dp))

                            val favTracks = catalog.filter {
                                it.id in favourites
                            }

                            if (favTracks.isEmpty()) {
                                Text(
                                    "No favourites yet",
                                    color = Grey,
                                    modifier = Modifier.padding(12.dp)
                                )
                            } else {
                                LazyColumn {
                                    items(favTracks) { track ->
                                        TrackRow(
                                            track = track,
                                            favourite = true,
                                            onClick = { vm.play(track) },
                                            onFavourite = {
                                                vm.toggleFavourite(track.id)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (current != null && !fullPlayer) {
                    MiniPlayer(
                        track = current,
                        playing = playing,
                        onOpen = { fullPlayer = true },
                        onToggle = { vm.toggle() },
                        onNext = { vm.next() }
                    )
                }
            }
        }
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
            color = if (selected == label) Charcoal else Grey,
            fontWeight = if (selected == label) FontWeight.Bold else FontWeight.Normal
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
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(17.dp))
            .background(CardWhite)
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(53.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Charcoal),
            contentAlignment = Alignment.Center
        ) {
            Text("♪", color = Color.White, fontSize = 27.sp)
        }

        Spacer(Modifier.width(13.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                track.title,
                fontWeight = FontWeight.Bold,
                color = Charcoal,
                fontSize = 15.sp
            )
            Text(
                track.artist,
                color = Grey,
                fontSize = 12.sp
            )
        }

        Text(
            if (favourite) "♥" else "♡",
            color = if (favourite) Charcoal else Grey,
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
        modifier = Modifier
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
        Column(modifier = Modifier.weight(1f)) {
            Text(
                track.title,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Text(track.artist, color = Color.LightGray, fontSize = 11.sp)
        }
        Text(
            if (playing) "Ⅱ" else "▶",
            color = Color.White,
            fontSize = 20.sp,
            modifier = Modifier
                .clickable { onToggle() }
                .padding(8.dp)
        )
        Text(
            "»",
            color = Color.White,
            fontSize = 24.sp,
            modifier = Modifier
                .clickable { onNext() }
                .padding(5.dp)
        )
    }
}

@Composable
fun FullPlayer(
    track: Track,
    playing: Boolean,
    progress: Float,
    onBack: () -> Unit,
    onToggle: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Float) -> Unit,
    favourite: Boolean,
    onFavourite: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Ivory)
            .padding(horizontal = 25.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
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
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(28.dp))
                .background(Charcoal),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "MK\n♪",
                color = Color.White,
                fontSize = 65.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 75.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }

        Spacer(Modifier.height(35.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    track.title,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = Charcoal
                )
                Text(track.artist, color = Grey, fontSize = 14.sp)
            }
            Text(
                if (favourite) "♥" else "♡",
                fontSize = 28.sp,
                color = Charcoal,
                modifier = Modifier.clickable { onFavourite() }
            )
        }

        Spacer(Modifier.height(20.dp))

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

        Row(modifier = Modifier.fillMaxWidth()) {
            Text("♪", color = Grey, fontSize = 12.sp)
            Spacer(Modifier.weight(1f))
            Text("MK MUSIFY", color = Grey, fontSize = 12.sp)
        }

        Spacer(Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "|◀",
                fontSize = 27.sp,
                color = Charcoal,
                modifier = Modifier.clickable { onPrevious() }
            )

            Box(
                modifier = Modifier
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
        }

        Spacer(Modifier.weight(1f))
    }
}
