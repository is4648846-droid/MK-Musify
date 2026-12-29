package com.mkmusify.app

import android.graphics.Color as AColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

private val Accent = Color(0xFFA970FF)
private val Theme = darkColorScheme(
    primary = Accent, onPrimary = Color(0xFF14081F),
    background = Color(0xFF0E0A14), onBackground = Color(0xFFF5F2FA),
    surface = Color(0xFF0E0A14), onSurface = Color(0xFFF5F2FA),
    surfaceContainer = Color(0xFF1A1424), onSurfaceVariant = Color(0xFFB7ADC9),
    secondaryContainer = Color(0xFF261D35), onSecondaryContainer = Color(0xFFF5F2FA),
)

class MainActivity : ComponentActivity() {
    private val vm: PlayerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bars = SystemBarStyle.dark(AColor.TRANSPARENT)
        enableEdgeToEdge(bars, bars)
        setContent { MaterialTheme(colorScheme = Theme) { App(vm) } }
    }
}

@Composable
private fun App(vm: PlayerViewModel) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var full by rememberSaveable { mutableStateOf(false) }
    val track = vm.current
    if (full && track != null) {
        BackHandler { full = false }
        FullPlayer(vm, track)
        return
    }
    val tabs = listOf(
        R.string.home to R.drawable.ic_home,
        R.string.search to R.drawable.ic_search,
        R.string.library to R.drawable.ic_library,
    )
    Scaffold(bottomBar = {
        Column {
            if (track != null) ListItem(
                modifier = Modifier.clickable { full = true },
                colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                headlineContent = { Text(track.title) },
                supportingContent = { Text(track.artist) },
                trailingContent = { PlayButton(vm) },
            )
            NavigationBar {
                tabs.forEachIndexed { i, (label, icon) ->
                    NavigationBarItem(
                        selected = tab == i, onClick = { tab = i },
                        icon = { Icon(painterResource(icon), null) },
                        label = { Text(stringResource(label)) },
                    )
                }
            }
        }
    }) { padding ->
        var query by rememberSaveable { mutableStateOf("") }
        val shown = when (tab) {
            1 -> catalog.filter { t -> listOf(t.title, t.artist, t.album).any { it.contains(query.trim(), true) } }
            2 -> catalog.filter { it.id in vm.favourites }
            else -> catalog
        }
        Column(Modifier.padding(padding).padding(horizontal = 16.dp)) {
            Text(
                if (tab == 0) "MK MUSIFY" else stringResource(tabs[tab].first),
                style = MaterialTheme.typography.headlineMedium,
                color = if (tab == 0) Accent else MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(vertical = 16.dp),
            )
            if (tab == 1) OutlinedTextField(
                query, { query = it }, Modifier.fillMaxWidth(), singleLine = true,
                label = { Text(stringResource(R.string.search_hint)) },
            )
            if (shown.isEmpty()) Text(stringResource(if (tab == 2) R.string.no_favourites else R.string.no_results))
            LazyColumn {
                items(shown, key = { it.id }) { t ->
                    ListItem(
                        modifier = Modifier.clickable { vm.play(t) },
                        headlineContent = { Text(t.title) },
                        supportingContent = { Text("${t.artist} · ${t.album}") },
                        leadingContent = { Cover(Modifier.size(52.dp)) },
                        trailingContent = { Heart(vm, t) },
                    )
                }
            }
        }
    }
}

@Composable
private fun FullPlayer(vm: PlayerViewModel, track: Track) {
    var progress by remember { mutableFloatStateOf(0f) }
    var dragging by remember { mutableStateOf(false) }
    LaunchedEffect(track.id) {
        while (true) { if (!dragging) progress = vm.progress(); delay(500) }
    }
    Surface(Modifier.fillMaxSize()) {
        Column(
            Modifier.safeDrawingPadding().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Cover(Modifier.fillMaxWidth().aspectRatio(1f))
            Spacer(Modifier.height(24.dp))
            Text(track.title, style = MaterialTheme.typography.headlineSmall)
            Text(track.artist, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Heart(vm, track)
            Slider(progress, { dragging = true; progress = it },
                onValueChangeFinished = { vm.seek(progress); dragging = false })
            Row(horizontalArrangement = Arrangement.spacedBy(32.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton({ vm.previous() }) { Icon(painterResource(R.drawable.ic_previous), stringResource(R.string.previous)) }
                PlayButton(vm)
                IconButton({ vm.next() }) { Icon(painterResource(R.drawable.ic_next), stringResource(R.string.next)) }
            }
        }
    }
}

@Composable
private fun Cover(modifier: Modifier) = Box(
    modifier.background(Brush.linearGradient(listOf(Accent, Color(0xFF261D35))), RoundedCornerShape(16.dp))
)

@Composable
private fun PlayButton(vm: PlayerViewModel) = FilledIconButton({ vm.toggle() }) {
    Icon(
        painterResource(if (vm.playing) R.drawable.ic_pause else R.drawable.ic_play),
        stringResource(if (vm.playing) R.string.pause else R.string.play),
    )
}

@Composable
private fun Heart(vm: PlayerViewModel, t: Track) {
    val on = t.id in vm.favourites
    TextButton({ vm.toggleFavourite(t.id) }) {
        Text(if (on) "♥" else "♡", style = MaterialTheme.typography.titleLarge)
    }
}
