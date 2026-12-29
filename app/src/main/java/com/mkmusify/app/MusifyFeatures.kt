package com.mkmusify.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class MusifyPalette(
    val id: String, val name: String, val dark: Boolean,
    val background: Color, val card: Color, val foreground: Color,
    val muted: Color, val accent: Color
)

val musifyPalettes = listOf(
    MusifyPalette("violet", "Violet", false, Color(0xFFF5F2FA), Color.White,
        Color(0xFF252132), Color(0xFF625B70), Color(0xFF7151A8)),
    MusifyPalette("ocean", "Ocean", false, Color(0xFFEDF6F7), Color.White,
        Color(0xFF18343B), Color(0xFF526B73), Color(0xFF18798B)),
    MusifyPalette("sunset", "Sunset", false, Color(0xFFFFF3EA), Color(0xFFFFFBF7),
        Color(0xFF392820), Color(0xFF795D50), Color(0xFFB45232)),
    MusifyPalette("night", "Night", true, Color(0xFF171720), Color(0xFF262633),
        Color(0xFFF1EDF9), Color(0xFFB5ADC5), Color(0xFF9872D4))
)

val LocalMusifyPalette = staticCompositionLocalOf { musifyPalettes.first() }

@Composable
fun PaletteDialog(selected: String, onSelect: (String) -> Unit, onClose: () -> Unit) {
    AlertDialog(onDismissRequest = onClose, title = { Text("Appearance") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                musifyPalettes.forEach { palette ->
                    Row(Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium)
                        .clickable { onSelect(palette.id) }.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(30.dp).clip(CircleShape).background(palette.accent))
                        Spacer(Modifier.width(14.dp))
                        Text(palette.name, Modifier.weight(1f))
                        if (selected == palette.id) Text("✓")
                    }
                }
            }
        }, confirmButton = { TextButton(onClick = onClose) { Text("Close") } })
}

@Composable
fun SleepDialog(minutes: Int, onSelect: (Int) -> Unit, onClose: () -> Unit) {
    AlertDialog(onDismissRequest = onClose, title = { Text("Sleep timer") },
        text = {
            Column {
                Text(if (minutes > 0) "Timer set for " + minutes + " minutes" else "Timer is off")
                listOf(0, 15, 30, 45, 60).forEach { value ->
                    TextButton(onClick = { onSelect(value) }) {
                        Text(if (value == 0) "Off" else value.toString() + " minutes")
                    }
                }
            }
        }, confirmButton = { TextButton(onClick = onClose) { Text("Close") } })
}

data class LyricLine(val timeMs: Long, val text: String)

fun parseLyrics(text: String): List<LyricLine> {
    val stamp = Regex("""[(d{1,3}):(d{2})(?:[.:](d{1,3}))?]""")
    return text.lineSequence().flatMap { line ->
        val matches = stamp.findAll(line).toList()
        val words = stamp.replace(line, "").trim()
        matches.asSequence().map { match ->
            val minutes = match.groupValues[1].toLong()
            val seconds = match.groupValues[2].toLong()
            val fraction = match.groupValues[3].padEnd(3, '0').toLongOrNull() ?: 0L
            LyricLine((minutes * 60 + seconds) * 1000 + fraction, words)
        }
    }.sortedBy { it.timeMs }.toList()
}

@Composable
fun LyricsDialog(track: Track, initial: String, positionMs: Long,
    onSave: (String) -> Unit, onClose: () -> Unit) {
    var saved by remember(track.id) { mutableStateOf(initial) }
    var draft by remember(track.id) { mutableStateOf(initial) }
    var editing by remember(track.id) { mutableStateOf(initial.isBlank()) }
    val lines = remember(saved) { parseLyrics(saved) }
    val active = lines.indexOfLast { it.timeMs <= positionMs }
    val listState = rememberLazyListState()
    LaunchedEffect(active, editing) {
        if (!editing && active >= 0) listState.animateScrollToItem(active)
    }
    AlertDialog(onDismissRequest = onClose, title = { Text("Lyrics · " + track.title) },
        text = {
            if (editing) {
                OutlinedTextField(value = draft, onValueChange = { draft = it },
                    modifier = Modifier.fillMaxWidth().height(250.dp),
                    placeholder = { Text("Paste your lyrics or LRC timestamps here") })
            } else if (lines.isNotEmpty()) {
                LazyColumn(Modifier.fillMaxWidth().height(260.dp), state = listState,
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    itemsIndexed(lines) { index, line ->
                        Text(line.text, fontWeight = if (index == active) FontWeight.Bold else FontWeight.Normal,
                            color = if (index == active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(Modifier.fillMaxWidth().heightIn(max = 260.dp)) {
                    items(saved.lines()) { Text(it) }
                }
            }
        }, confirmButton = {
            TextButton(onClick = {
                if (editing) { saved = draft; onSave(draft); editing = false }
                else { draft = saved; editing = true }
            }) { Text(if (editing) "Save" else "Edit lyrics") }
        }, dismissButton = { TextButton(onClick = onClose) { Text("Close") } })
}
