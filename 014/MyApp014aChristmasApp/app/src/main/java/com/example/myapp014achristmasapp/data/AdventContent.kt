package com.example.myapp014achristmasapp.data

// Obsah všech 24 okének.
// Odkazy vedou většinou na vyhledávání (YouTube / Spotify), takže nepřestanou fungovat,
// když se konkrétní video nebo skladba smaže.
object AdventContent {

    private val days = listOf(
        AdventDay(
            day = 1,
            songTitle = "Jingle Bells",
            spotifyUrl = "https://open.spotify.com/track/4vZQqaUb8F3Zngq8LFa7cj?si=85eaf95bb60945e4",
            youtubeUrl = "https://youtu.be/3CWJNqyub3o",
            funFact = "Jingle Bells byla první písnička zahraná ve vesmíru. V prosinci 1965 ji astronauti z lodi Gemini 6 zahráli na foukací harmoniku a rolničky.",
            videoTitle = "Gemini 6 a Jingle Bells ve vesmíru",
            videoUrl = "https://www.youtube.com/watch?v=RmsOmqf7Hso",
            challenge = "Pusť si dnešní písničku a zazpívej aspoň refrén nahlas."
        ),
        AdventDay(
            day = 2,
            songTitle = "Wham! – Last Christmas",
            spotifyUrl = "https://open.spotify.com/track/2FRnf9qhLbvw8fu4IBXx78?si=ada01eefacf7465a",
            youtubeUrl = "https://www.youtube.com/watch?v=E8gmARGvPlI&pp=ygUTd2hhbSBsYXN0IGNocmlzdG1hcw%3D%3D",
            funFact = "První doložený vánoční stromeček u nás ozdobil v roce 1812 ředitel Stavovského divadla Jan Karel Liebich na zámečku v pražské Libni.",
            videoTitle = "Historie vánočního stromku",
            videoUrl = "https://www.youtube.com/watch?v=m41KXS-LWsY",
            challenge = "Ozvi se někomu, s kým už ses dlouho neviděl."
        ),
        AdventDay(
            day = 3,
            songTitle = "Nesem vám noviny",
            spotifyUrl = "https://open.spotify.com/track/7uc4ayOEoN4fxputnmjJej?si=d4bc3b6fb76f49b4",
            youtubeUrl = "https://www.youtube.com/watch?v=yj7bLK39bu4",
            funFact = "Adventní věnec vymyslel v roce 1839 hamburský pastor Johann Hinrich Wichern. Na dřevěné kolo dal 24 svíček, aby děti viděly, kolik dní zbývá do Vánoc.",
            videoTitle = "Jak udělat adventní věnec",
            videoUrl = "https://www.youtube.com/watch?v=vMGAkcDgqT4",
            challenge = "Udělej si dnes večer chvilku jen pro sebe: čaj, svíčka a žádný mobil."
        ),
        AdventDay(
            day = 4,
            songTitle = "Snowman",
            spotifyUrl = "https://open.spotify.com/track/7uoFMmxln0GPXQ0AcCBXRq?si=860b5db2fce349fa",
            youtubeUrl = "https://www.youtube.com/results?search_query=sia+snowman",
            funFact = "Na svátek svaté Barbory (4. prosince) se řežou větvičky třešně, kterým se říká barborky. Když do Štědrého dne vykvetou, čeká dívku podle tradice do roka svatba.",
            videoTitle = "Jak na barborky",
            videoUrl = "https://www.youtube.com/results?search_query=barborky+v%C4%9Btvi%C4%8Dky+jak+na+to",
            challenge = "Dej si do vody větvičku třešně a sleduj, jestli do Štědrého dne vykvete."
        ),
        AdventDay(
            day = 5,
            songTitle = "Mariah Carey – All I Want for Christmas Is You",
            spotifyUrl = "https://open.spotify.com/track/0bYg9bo50gSsH3LtXe2SQn?si=8849c2bd85d849a4",
            youtubeUrl = "https://www.youtube.com/watch?v=yXQViqx6GMY&pp=ygUsYWxsIGkgd2FudCBmb3IgY2hyaXN0bWFzIGlzIHlvdSBtYXJpYWggY2FyZXk%3D",
            funFact = "Písnička vyšla už v roce 1994, ale na první místo americké hitparády Billboard Hot 100 se poprvé dostala až v prosinci 2019 – po 25 letech.",
            videoTitle = "Příběh písně All I Want for Christmas Is You",
            videoUrl = "https://www.youtube.com/watch?v=eSSj3bOOISw",
            challenge = "Napiš si seznam přání - ale jen věcí, které se nedají koupit."
        ),
        AdventDay(
            day = 6,
            songTitle = "Jackson 5 – Santa Claus Is Coming to Town",
            spotifyUrl = "https://open.spotify.com/track/2QpN1ZVw8eJO5f7WcvUA1k?si=01848f2d36d54d04",
            youtubeUrl = "https://www.youtube.com/watch?v=nYmPZrvThW8&pp=ygUnc2FudGEgY2xhdXMgaXMgY29taW5nIHRvIHRvd24gamFja3NvbiA1",
            funFact = "Svatý Mikuláš byl ve 4. století biskupem v Myře na území dnešního Turecka. Podle legendy tajně daroval zlato chudým dívkám, a odtud pochází zvyk nadělovat dárky.",
            videoTitle = "Kdo byl svatý Mikuláš",
            videoUrl = "https://www.youtube.com/watch?v=3jLO6A2NpPU",
            challenge = "Nech někomu malé tajné sladké překvapení."
        ),
        AdventDay(
            day = 7,
            songTitle = "Bing Crosby – White Christmas",
            spotifyUrl = "https://open.spotify.com/track/3hScEmuagcQ0TvoJa5oFyI?si=47b68c9642dd4461",
            youtubeUrl = "https://www.youtube.com/watch?v=LwT3LS1e9aY&pp=ygUbd2hpdGUgY2hyaXN0bWFzIGJpbmcgY3Jvc2J5",
            funFact = "Píseň White Christmas složil Irving Berlin, ale slavnou ji udělal Bing Crosby. Jeho nahrávka je podle Guinnessovy knihy rekordů nejprodávanějším singlem všech dob.",
            videoTitle = "Jak vznikla píseň White Christmas",
            videoUrl = "https://www.youtube.com/watch?v=GrvwadyGEwA&pp=ygUjd2hpdGUgY2hyaXN0bWFzIGlydmluZyBiZXJsaW4gc3RvcnnSBwkJ6ggBhyohjO8%3D",
            challenge = "Jdi se aspoň na 20 minut projít ven."
        ),
        AdventDay(
            day = 8,
            songTitle = "Michael Bublé – It's Beginning to Look a Lot Like Christmas",
            spotifyUrl = "https://open.spotify.com/track/3it2BvJfyhPEWF3kD2TZJ1?si=d613197aa5c248e5",
            youtubeUrl = "https://www.youtube.com/watch?v=QJ5DOWPGxwg&pp=ygU5aXQncyBiZWdpbm5pbmcgdG8gbG9vayBhIGxvdCBsaWtlIGNocmlzdG1hcyBtaWNoYWVsIGJ1Ymxl",
            funFact = "Linecké cukroví má jméno podle rakouského města Linec (Linz), odkud pochází i slavný Linzer dort ze stejného těsta.",
            videoTitle = "Recept na linecké cukroví",
            videoUrl = "https://www.youtube.com/watch?v=z7WqJO5mE-s&pp=ygUYbGluZWNrw6kgY3Vrcm92w60gcmVjZXB0",
            challenge = "Upeč nebo aspoň ozdob jeden druh cukroví."
        ),
        AdventDay(
            day = 9,
            songTitle = "Narodil se Kristus Pán",
            spotifyUrl = "https://open.spotify.com/track/5Lwk9UkMboCFNTQVGbJ7Bz?si=3eaa97f4c4154938",
            youtubeUrl = "https://www.youtube.com/watch?v=BBJBANNdhto&pp=ygUebmFyb2RpbCBzZSBrcmlzdHVzIHDDoW4ga29sZWRh",
            funFact = "Narodil se Kristus Pán patří k nejstarším českým koledám. Zpívala se už v 15. století.",
            videoTitle = "Česko zpívá koledy s Čechomorem",
            videoUrl = "https://www.youtube.com/watch?v=E0a7s1H-2Hg",
            challenge = "Zazpívej nebo zabroukej koledu někomu dalšímu."
        ),
        AdventDay(
            day = 10,
            songTitle = "Brenda Lee – Rockin' Around the Christmas Tree",
            spotifyUrl = "https://open.spotify.com/track/2EjXfH91m7f8HiJN1yQg97?si=d49f938194924007",
            youtubeUrl = "https://www.youtube.com/watch?v=WZoZFn4-yCY&pp=ygUrcm9ja2luIGFyb3VuZCB0aGUgY2hyaXN0bWFzIHRyZWUgYnJlbmRhIGxlZQ%3D%3D",
            funFact = "Brenda Lee tuhle písničku nazpívala v roce 1958, když jí bylo teprve 13 let.",
            videoTitle = "Sám doma – Kevinova falešná párty",
            videoUrl = "https://www.youtube.com/watch?v=z3Ye3IFA7Co",
            challenge = "Dej si pětiminutovou taneční pauzu na dnešní písničku."
        ),
        AdventDay(
            day = 11,
            songTitle = "Půjdem spolu do Betléma",
            spotifyUrl = "https://open.spotify.com/track/5AlBWmYSNQsldOfRoF2wK3?si=59f8af79e2e844c1",
            youtubeUrl = "https://www.youtube.com/watch?v=Lxr0FQtPGcI&pp=ygUgcMWvamRlbSBzcG9sdSBkbyBiZXRsw6ltYSBrb2xlZGE%3D",
            funFact = "První živý betlém podle tradice uspořádal svatý František z Assisi v roce 1223 v italském městečku Greccio.",
            videoTitle = "Třebechovický betlém",
            videoUrl = "https://www.youtube.com/watch?v=vl1YJFoXlzE",
            challenge = "Najdi poblíž betlém (v kostele, na náměstí) a prohlédni si ho."
        ),
        AdventDay(
            day = 12,
            songTitle = "Ed Sheeran & Elton John – Merry Christmas",
            spotifyUrl = "https://open.spotify.com/track/3bH2Eu9A9ymI4UnGHRmoXg?si=a4e49f54052b4bdc",
            youtubeUrl = "https://www.youtube.com/watch?v=Q_yuO8UNGmY&pp=ygUlbWVycnkgY2hyaXN0bWFzIGVkIHNoZWVyYW4gZWx0b24gam9obg%3D%3D",
            funFact = "První vánoční pohlednici nechal vytisknout Angličan Henry Cole v roce 1843. Neměl čas psát přání všem známým, a tak si je nechal natisknout.",
            videoTitle = "První vánoční pohlednice",
            videoUrl = "https://www.youtube.com/watch?v=ACfOzOCl6eQ&pp=ygUfZmlyc3QgY2hyaXN0bWFzIGNhcmQgaGVucnkgY29sZQ%3D%3D",
            challenge = "Pošli někomu vánoční přání nebo pohled."
        ),
        AdventDay(
            day = 13,
            songTitle = "Jak jsi krásné neviňátko",
            spotifyUrl = "https://open.spotify.com/track/4Z4mtsEziebLtaJbOc7efX?si=6655721e1d084a7b",
            youtubeUrl = "https://www.youtube.com/watch?v=xHX_FjLiFXI&pp=ygUjamFrIGpzaSBrcsOhc27DqSBuZXZpxYjDoXRrbyBrb2xlZGE%3D",
            funFact = "„Lucie noci upije a dne nepřidá.“ Před zavedením gregoriánského kalendáře připadal svátek svaté Lucie skoro na zimní slunovrat, tedy na nejkratší den roku.",
            videoTitle = "Svatá Lucie a její tradice",
            videoUrl = "https://youtu.be/YGJaRZnfoO4",
            challenge = "Večer zhasni a na hodinu si vystač jen se svíčkami."
        ),
        AdventDay(
            day = 14,
            songTitle = "José Feliciano – Feliz Navidad",
            spotifyUrl = "https://open.spotify.com/track/7taXf5odg9xCAZERYfyOkS?si=25fb1abd92cf40f6",
            youtubeUrl = "https://www.youtube.com/watch?v=N8NcQzMQN_U&pp=ygUcZmVsaXogbmF2aWRhZCBqb3NlIGZlbGljaWFubw%3D%3D",
            funFact = "José Feliciano napsal Feliz Navidad v roce 1970, když se mu o Vánocích stýskalo po rodině v Portoriku.",
            videoTitle = "Příběh písně Feliz Navidad",
            videoUrl = "https://www.youtube.com/watch?v=vMOq0WvhuMs",
            challenge = "Nauč se říct „Veselé Vánoce“ ve třech jazycích."
        ),
        AdventDay(
            day = 15,
            songTitle = "Jakub Jan Ryba – Česká mše vánoční (Hej, mistře)",
            spotifyUrl = "https://open.spotify.com/track/3ExeG2j0IwpnpLBc8ltm9e?si=d891e4a0a5b943d0",
            youtubeUrl = "https://www.youtube.com/watch?v=7FoRZTA49MY&pp=ygUoxI1lc2vDoSBtxaFlIHbDoW5vxI1uw60gaGVqIG1pc3TFmWUgcnliYQ%3D%3D",
            funFact = "Jakub Jan Ryba složil Českou mši vánoční v roce 1796, když byl učitelem v Rožmitále pod Třemšínem.",
            videoTitle = "Perličkové vánoční ozdoby z Poniklé",
            videoUrl = "https://www.youtube.com/watch?v=_JDOb1oNEI8",
            challenge = "Poslechni si začátek mše potmě, jen tak se zavřenýma očima."
        ),
        AdventDay(
            day = 16,
            songTitle = "Andy Williams – It's the Most Wonderful Time of the Year",
            spotifyUrl = "https://open.spotify.com/track/5hslUAKq9I9CG2bAulFkHN?si=ca180bec49e74996",
            youtubeUrl = "https://www.youtube.com/watch?v=AN_R4pR1hck&pp=ygU2aXQncyB0aGUgbW9zdCB3b25kZXJmdWwgdGltZSBvZiB0aGUgeWVhciBhbmR5IHdpbGxpYW1z",
            funFact = "Vánoční hvězda pochází z Mexika. Anglicky se jmenuje poinsettia podle Joela Robertse Poinsetta, prvního amerického vyslance v Mexiku, který ji rozšířil do USA.",
            videoTitle = "Jak se starat o vánoční hvězdu",
            videoUrl = "https://www.youtube.com/watch?v=PS19xp4hixk",
            challenge = "Ukliď jednu poličku nebo šuplík a věci, které nepotřebuješ, daruj."
        ),
        AdventDay(
            day = 17,
            songTitle = "Coldplay - Christmas Lights",
            spotifyUrl = "https://open.spotify.com/track/4fzyvSu73BhGvi96p2zwjL?si=7c955b9aca6241b6",
            youtubeUrl = "https://www.youtube.com/watch?v=z1rYmzQ8C9Q&pp=ygUZY2hyaXN0bWFzIGxpZ2h0cyBjb2xkcGxhedIHCQnqCAGHKiGM7w%3D%3D",
            funFact = "První elektrická světýlka na vánoční stromeček rozsvítil v roce 1882 Edward H. Johnson, spolupracovník Thomase Edisona.",
            videoTitle = "Světelná show na rodinném domě",
            videoUrl = "https://www.youtube.com/watch?v=GcpjFrmNiLE",
            challenge = "Projdi se večer a najdi nejhezčí osvětlený dům nebo strom."
        ),
        AdventDay(
            day = 18,
            songTitle = "Pásli ovce Valaši",
            spotifyUrl = "https://open.spotify.com/track/3cg7oNP1WvWAqJEUxEv0xk?si=bb584e9fdb2f44f7",
            youtubeUrl = "https://www.youtube.com/watch?v=dLa_bkxpWy8&pp=ygUacMOhc2xpIG92Y2UgdmFsYcWhaSBrb2xlZGHSBwkJ6ggBhyohjO8%3D",
            funFact = "Při rozkrojení jablka napříč se věští budoucnost: hvězdička uprostřed znamená zdraví a štěstí, křížek nemoc.",
            videoTitle = "Staročeské vánoční zvyky",
            videoUrl = "https://www.youtube.com/watch?v=VnxZ3iMjoBQ&pp=ygUdc3Rhcm_EjWVza8OpIHbDoW5vxI1uw60genZ5a3k%3D",
            challenge = "Zeptej se rodičů nebo prarodičů, jak slavili Vánoce oni."
        ),
        AdventDay(
            day = 19,
            songTitle = "Chris Rea – Driving Home for Christmas",
            spotifyUrl = "https://open.spotify.com/track/3Z3QhZAZpqwZa1phsbQ3JZ?si=edf1531c59674ba1",
            youtubeUrl = "https://youtu.be/DDt3u2Ev1cI",
            funFact = "Chris Rea dostal nápad na tuhle písničku v roce 1978, když uvízl v zácpě cestou domů na Vánoce.",
            videoTitle = "Santova vesnice v Laponsku",
            videoUrl = "https://www.youtube.com/watch?v=5Y45L5lYVuo",
            challenge = "Zavolej někomu, koho uvidíš o Vánocích, a domluvte se na společném programu."
        ),
        AdventDay(
            day = 20,
            songTitle = "Karel Gott – Kdepak ty ptáčku hnízdo máš",
            spotifyUrl = "https://open.spotify.com/track/0FCCrsgjgqsaqg401j0Bxj?si=65dde983d9df4560",
            youtubeUrl = "https://www.youtube.com/watch?v=SGeyOfawKtA&pp=ygUra2RlcGFrIHR5IHB0w6HEjWt1IGhuw616ZG8gbcOhxaEga2FyZWwgZ290dA%3D%3D",
            funFact = "Pohádka Tři oříšky pro Popelku (1973) se natáčela mimo jiné na zámku Moritzburg u Drážďan a na hradě Švihov.",
            videoTitle = "Jak se slaví Vánoce ve světě",
            videoUrl = "https://www.youtube.com/watch?v=sBKVGdAMKj4",
            challenge = "Podívej se na svou oblíbenou vánoční pohádku."
        ),
        AdventDay(
            day = 21,
            songTitle = "Dean Martin – Let It Snow! Let It Snow! Let It Snow!",
            spotifyUrl = "https://open.spotify.com/track/2uFaJJtFpPDc5Pa95XzTvg?si=5f1f611001334142",
            youtubeUrl = "https://www.youtube.com/watch?v=Rnil5LyK_B0&pp=ygUXbGV0IGl0IHNub3cgZGVhbiBtYXJ0aW4%3D",
            funFact = "Kolem 21. prosince je zimní slunovrat – nejkratší den a nejdelší noc roku. Od zítřka začnou dny zase přibývat.",
            videoTitle = "Co je zimní slunovrat",
            videoUrl = "https://www.youtube.com/watch?v=3UTzYPue52k&pp=ygUdemltbsOtIHNsdW5vdnJhdCB2eXN2xJt0bGVuw60%3D",
            challenge = "Podívej se dnes na východ nebo západ slunce."
        ),
        AdventDay(
            day = 22,
            songTitle = "Kelly Clarkson – Underneath the Tree",
            spotifyUrl = "https://open.spotify.com/track/3nAp4IvdMPPWEH9uuXFFV5?si=080e4db58fef4ccf",
            youtubeUrl = "https://www.youtube.com/watch?v=EM2Fnp_qnE8&pp=ygUidW5kZXJuZWF0aCB0aGUgdHJlZSBrZWxseSBjbGFya3NvbtIHCQnqCAGHKiGM7w%3D%3D",
            funFact = "Šupina z vánočního kapra schovaná pod talířem nebo v peněžence má podle tradice přinést peníze na celý rok.",
            videoTitle = "Jak zabalit dárek bez izolepy",
            videoUrl = "https://www.youtube.com/watch?v=vDW0bmUe1S4&pp=ygUZZnVyb3NoaWtpIGJhbGVuw60gZMOhcmvFrw%3D%3D",
            challenge = "Zabal dárky – a aspoň jeden zkus zabalit bez izolepy."
        ),
        AdventDay(
            day = 23,
            songTitle = "Gene Autry – Rudolph the Red-Nosed Reindeer",
            spotifyUrl = "https://open.spotify.com/track/1dtIaSlyrLI04sqYa8nLyN?si=2c2319ddc9234fec",
            youtubeUrl = "https://www.youtube.com/watch?v=17vAzrb_8vM&pp=ygUpcnVkb2xwaCB0aGUgcmVkIG5vc2VkIHJlaW5kZWVyIGdlbmUgYXV0cnk%3D",
            funFact = "Sobíka Rudolfa vymyslel v roce 1939 Robert L. May pro reklamní knížečku, kterou rozdával obchodní dům Montgomery Ward.",
            videoTitle = "Zajímavosti o sobech",
            videoUrl = "https://www.youtube.com/watch?v=jqQLeH172Ho",
            challenge = "Udělej si večer bez obrazovek: deskovka, nebo kniha."
        ),
        AdventDay(
            day = 24,
            songTitle = "Tichá noc",
            spotifyUrl = "https://open.spotify.com/track/1QWJPrxvMN5hxlwfR39MNb?si=65e28166948b4e15",
            youtubeUrl = "https://www.youtube.com/watch?v=TveCoU-UjPo&pp=ygURdGljaMOhIG5vYyBrb2xlZGE%3D",
            funFact = "Tichá noc poprvé zazněla na Štědrý den roku 1818 v rakouském Oberndorfu. Hudbu složil Franz Xaver Gruber a text napsal Joseph Mohr.",
            videoTitle = "Štědrý den – po stopách tradic a lidových obyčejů",
            videoUrl = "https://www.youtube.com/watch?v=J8qMVGdNY-Y",
            challenge = "Vydrž do večeře bez jídla a uvidíš zlaté prasátko 🐷"
        )
    )

    // Vrátí obsah daného dne, nebo null, pokud ho ještě nemáme doplněný
    fun getDay(day: Int): AdventDay? {
        return days.find { it.day == day }
    }
}
