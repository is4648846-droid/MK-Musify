
package com.mkmusify.app

data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val res: Int?,
    val language: String = "English"
)

private fun makeTracks(
    language: String,
    songs: List<Pair<String, String>>
): List<Track> {
    return songs.mapIndexed { index, song ->
        Track(
            "${language.lowercase()}-${index + 1}",
            song.first,
            song.second,
            "$language Hits",
            null,
            language
        )
    }
}

val catalog = listOf(
    Track("1", "Violet Dawn", "MK Demo", "First Light", R.raw.violet_dawn),
    Track("2", "Night Rickshaw", "MK Demo", "City Loops", R.raw.night_rickshaw),
    Track("3", "Monsoon Glow", "MK Demo", "City Loops", R.raw.monsoon_glow)
) +

makeTracks("Bangla", listOf(
    "Amake Amar Moto Thakte Dao" to "Anupam Roy",
    "Benche Thakar Gaan" to "Anupam Roy",
    "Bojhena Shey Bojhena" to "Arijit Singh",
    "Tomake Chai" to "Arijit Singh",
    "Mon Majhi Re" to "Arijit Singh",
    "Ekhon Onek Raat" to "Anupam Roy",
    "Shey Je Boshe Ache" to "Arnob",
    "Hariye Giyechi" to "Arnob",
    "Cholo Bodle Jai" to "James",
    "Maa" to "James",
    "Bhalobashi Tai" to "Habib Wahid",
    "Din Gelo" to "Habib Wahid",
    "Oporadhi" to "Ankhi Alamgir",
    "Bondhu Chol" to "Chirkutt",
    "Jadur Shohor" to "Chirkutt",
    "Abar Hashimukh" to "Shironamhin",
    "Pakhi" to "Shironamhin",
    "Ei Obelay" to "Shironamhin",
    "Hasnuhana" to "Fossils",
    "Aro Ekbar" to "Fossils",
    "Amar Bhindeshi Tara" to "Chandrabindoo",
    "Bariye Dao" to "Shunno",
    "Rajahin Rajjo" to "Shunno",
    "Dure Dure" to "Minar Rahman",
    "Jhoom" to "Minar Rahman",
    "Keu Kotha Rakheni" to "Minar Rahman",
    "Tumi Jake Bhalobasho" to "Iman Chakraborty",
    "Prithibi Ta Naki Choto Hote Hote" to "Mohiner Ghoraguli",
    "Obak Bhalobasha" to "Warfaze",
    "Purnota" to "Warfaze"
)) +

makeTracks("Hindi", listOf(
    "Tum Hi Ho" to "Arijit Singh",
    "Channa Mereya" to "Arijit Singh",
    "Kesariya" to "Arijit Singh",
    "Agar Tum Saath Ho" to "Alka Yagnik, Arijit Singh",
    "Phir Le Aya Dil" to "Arijit Singh",
    "Raabta" to "Arijit Singh",
    "Apna Bana Le" to "Arijit Singh",
    "Khairiyat" to "Arijit Singh",
    "Tera Ban Jaunga" to "Akhil Sachdeva",
    "Hawayein" to "Arijit Singh",
    "Shayad" to "Arijit Singh",
    "Heeriye" to "Jasleen Royal",
    "Ranjha" to "B Praak, Jasleen Royal",
    "Maan Meri Jaan" to "King",
    "Tu Aake Dekhle" to "King",
    "Excuses" to "AP Dhillon",
    "Brown Munde" to "AP Dhillon",
    "With You" to "AP Dhillon",
    "Pasoori" to "Ali Sethi, Shae Gill",
    "Tera Yaar Hoon Main" to "Arijit Singh",
    "Kalank" to "Arijit Singh",
    "Ve Maahi" to "Arijit Singh",
    "Kabira" to "Tochi Raina, Rekha Bhardwaj",
    "Ilahi" to "Arijit Singh",
    "Galliyan" to "Ankit Tiwari",
    "Sun Saathiya" to "Priya Saraiya, Divya Kumar",
    "Gerua" to "Arijit Singh, Antara Mitra",
    "Zara Sa" to "KK",
    "Labon Ko" to "KK",
    "Tujhe Kitna Chahne Lage" to "Arijit Singh"
)) +

makeTracks("English", listOf(
    "Perfect" to "Ed Sheeran",
    "Shape of You" to "Ed Sheeran",
    "Photograph" to "Ed Sheeran",
    "Thinking Out Loud" to "Ed Sheeran",
    "Blinding Lights" to "The Weeknd",
    "Save Your Tears" to "The Weeknd",
    "Starboy" to "The Weeknd",
    "Die For You" to "The Weeknd",
    "Someone You Loved" to "Lewis Capaldi",
    "Before You Go" to "Lewis Capaldi",
    "Let Her Go" to "Passenger",
    "Night Changes" to "One Direction",
    "Perfect" to "One Direction",
    "Story of My Life" to "One Direction",
    "See You Again" to "Wiz Khalifa",
    "Attention" to "Charlie Puth",
    "We Don't Talk Anymore" to "Charlie Puth",
    "Until I Found You" to "Stephen Sanchez",
    "Golden Hour" to "JVKE",
    "Dandelions" to "Ruth B.",
    "Love Yourself" to "Justin Bieber",
    "Ghost" to "Justin Bieber",
    "Peaches" to "Justin Bieber",
    "Stay" to "The Kid LAROI, Justin Bieber",
    "Heat Waves" to "Glass Animals",
    "Memories" to "Maroon 5",
    "Sugar" to "Maroon 5",
    "Counting Stars" to "OneRepublic",
    "Believer" to "Imagine Dragons",
    "Demons" to "Imagine Dragons"
))
