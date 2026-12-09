package com.example.myapp014achristmasapp.data

import androidx.room3.Entity
import androidx.room3.PrimaryKey

/**
 * Entity = jedna tabulka v databázi. Jeden řádek = postup v jednom dni adventu.
 * Na rozdíl od obsahu dne (AdventContent) se tohle mění podle toho, co uživatel udělá,
 * a musí to vydržet i po zavření aplikace -> proto databáze.
 */
@Entity(tableName = "day_progress")
data class DayProgress(
    @PrimaryKey val day: Int,             // číslo dne 1–24 (každý den má max. jeden řádek)
    val opened: Boolean = false,          // je okénko otevřené?
    val challengeDone: Boolean = false,   // je výzva dne splněná?
    val mood: String = ""                 // nálada dne jako emoji, "" = zatím nevybraná
)
