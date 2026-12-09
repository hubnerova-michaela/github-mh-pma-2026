package com.example.myapp014achristmasapp.ui

// Tvar okénka na desce
enum class WindowShape { SQUARE, CIRCLE, ARCH }

// Stav okénka podle data a uloženého postupu
enum class WindowState { OPENED, TODAY, MISSED, LOCKED }

// Jedno okénko na desce: který den, kde v mřížce leží, kolik políček zabírá a jaký má tvar
data class WindowSpot(
    val day: Int,
    val row: Int,
    val col: Int,
    val rowSpan: Int = 1,
    val colSpan: Int = 1,
    val shape: WindowShape = WindowShape.SQUARE
)

/**
 * Rozmístění 24 okének na desce (mřížka 4 sloupce × 8 řádků).
 * Jako u skutečného adventního kalendáře nejdou čísla popořadě a okénka nejsou stejně velká:
 * 24. je velké 2×2, Mikuláš (6.) je vysoký a čtyři okénka jsou široká.
 * Rozmístění je pevné, aby deska vypadala pořád stejně.
 */
object CalendarBoard {

    const val COLUMNS = 4
    const val ROWS = 8

    val spots = listOf(
        // řádek 0
        WindowSpot(13, row = 0, col = 0, shape = WindowShape.ARCH),
        WindowSpot(7, row = 0, col = 1, shape = WindowShape.CIRCLE),
        WindowSpot(21, row = 0, col = 2, colSpan = 2),
        // řádky 1–2 (uprostřed velké okénko 24)
        WindowSpot(2, row = 1, col = 0),
        WindowSpot(24, row = 1, col = 1, rowSpan = 2, colSpan = 2, shape = WindowShape.ARCH),
        WindowSpot(16, row = 1, col = 3, shape = WindowShape.ARCH),
        WindowSpot(9, row = 2, col = 0, shape = WindowShape.CIRCLE),
        WindowSpot(11, row = 2, col = 3, shape = WindowShape.CIRCLE),
        // řádky 3–4 (vlevo vysoký Mikuláš)
        WindowSpot(6, row = 3, col = 0, rowSpan = 2, shape = WindowShape.ARCH),
        WindowSpot(18, row = 3, col = 1),
        WindowSpot(3, row = 3, col = 2, shape = WindowShape.CIRCLE),
        WindowSpot(22, row = 3, col = 3, shape = WindowShape.ARCH),
        WindowSpot(15, row = 4, col = 1, colSpan = 2),
        WindowSpot(1, row = 4, col = 3),
        // řádek 5
        WindowSpot(10, row = 5, col = 0, colSpan = 2),
        WindowSpot(19, row = 5, col = 2, shape = WindowShape.CIRCLE),
        WindowSpot(8, row = 5, col = 3),
        // řádek 6
        WindowSpot(4, row = 6, col = 0, shape = WindowShape.ARCH),
        WindowSpot(23, row = 6, col = 1),
        WindowSpot(12, row = 6, col = 2, colSpan = 2),
        // řádek 7
        WindowSpot(20, row = 7, col = 0),
        WindowSpot(5, row = 7, col = 1, shape = WindowShape.CIRCLE),
        WindowSpot(14, row = 7, col = 2),
        WindowSpot(17, row = 7, col = 3, shape = WindowShape.ARCH)
    )
}
