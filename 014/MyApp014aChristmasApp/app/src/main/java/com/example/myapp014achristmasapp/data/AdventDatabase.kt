package com.example.myapp014achristmasapp.data

import androidx.room3.Database
import androidx.room3.RoomDatabase

/**
 * Hlavní databázová třída – určuje entity (tabulky) a DAO.
 * Room podle ní při kompilaci (přes KSP) vygeneruje konkrétní implementaci.
 */
@Database(
    entities = [DayProgress::class],
    version = 1,
    exportSchema = false
)
abstract class AdventDatabase : RoomDatabase() {
    abstract fun dayProgressDao(): DayProgressDao
}
