package com.example.myapp014achristmasapp.data

// Obsah jednoho okénka adventního kalendáře.
// Obsah je pevný (stejný pro všechny), proto ho nedáváme do databáze, ale rovnou do kódu.
data class AdventDay(
    val day: Int,           // 1–24
    val songTitle: String,  // písnička dne
    val songUrl: String,    // odkaz na písničku (YouTube / Spotify)
    val funFact: String,    // zajímavost dne
    val videoTitle: String, // název videa
    val videoUrl: String,   // odkaz na video
    val challenge: String   // úkol dne, který si uživatel odškrtne
)
