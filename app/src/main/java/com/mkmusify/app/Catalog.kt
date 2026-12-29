package com.mkmusify.app

data class Track(val id: String, val title: String, val artist: String, val album: String, val res: Int)

/** Demo tones generated for this project. Replace with licensed music from your server. */
val catalog = listOf(
    Track("1", "Violet Dawn", "MK Demo", "First Light", R.raw.violet_dawn),
    Track("2", "Night Rickshaw", "MK Demo", "City Loops", R.raw.night_rickshaw),
    Track("3", "Monsoon Glow", "MK Demo", "City Loops", R.raw.monsoon_glow),
)
