package com.example.myapp014achristmasapp.data

// Obsah všech okének. Zatím jen pár ukázkových dní, zbytek doplníme postupně.
// Odkazy vedou na vyhledávání (YouTube / Spotify), takže nikdy nepřestanou fungovat.
object AdventContent {

    private val days = listOf(
        AdventDay(
            day = 1,
            songTitle = "Jingle Bells",
            songUrl = "https://www.youtube.com/results?search_query=jingle+bells",
            funFact = "Jingle Bells byla první písnička zahraná ve vesmíru. V prosinci 1965 ji astronauti z lodi Gemini 6 zahráli na foukací harmoniku a rolničky.",
            videoTitle = "Gemini 6 a Jingle Bells ve vesmíru",
            videoUrl = "https://www.youtube.com/results?search_query=gemini+6+jingle+bells",
            challenge = "Pusť si dnešní písničku a zazpívej aspoň refrén nahlas."
        ),
        AdventDay(
            day = 2,
            songTitle = "Wham! – Last Christmas",
            songUrl = "https://open.spotify.com/search/last%20christmas%20wham",
            funFact = "První doložený vánoční stromeček u nás ozdobil v roce 1812 ředitel Stavovského divadla Jan Karel Liebich na zámečku v pražské Libni.",
            videoTitle = "Historie vánočního stromku",
            videoUrl = "https://www.youtube.com/results?search_query=historie+v%C3%A1no%C4%8Dn%C3%ADho+stromku",
            challenge = "Ozvi se někomu, s kým už je to dlouho."
        ),
        AdventDay(
            day = 3,
            songTitle = "Nesem vám noviny",
            songUrl = "https://www.youtube.com/results?search_query=nesem+v%C3%A1m+noviny",
            funFact = "Adventní věnec vymyslel v roce 1839 hamburský pastor Johann Hinrich Wichern. Na dřevěné kolo dal 24 svíček, aby děti viděly, kolik dní zbývá do Vánoc.",
            videoTitle = "Jak uvázat adventní věnec",
            videoUrl = "https://www.youtube.com/results?search_query=jak+uv%C3%A1zat+adventn%C3%AD+v%C4%9Bnec",
            challenge = "Udělej si dnes večer chvilku jen pro sebe: čaj, svíčka a žádný mobil."
        )
    )

    // Vrátí obsah daného dne, nebo null, pokud ho ještě nemáme doplněný
    fun getDay(day: Int): AdventDay? {
        return days.find { it.day == day }
    }
}
