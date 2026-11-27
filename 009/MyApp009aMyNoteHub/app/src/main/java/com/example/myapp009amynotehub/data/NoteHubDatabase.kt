package com.example.myapp009amynotehub.data

import androidx.room3.Database
import androidx.room3.RoomDatabase

/**
 * Hlavní databázová třída – určuje entity (tabulky) a DAO.
 * Room podle ní při kompilaci (přes KSP) vygeneruje konkrétní implementaci.
 *
 * Verze 1: id, title, content
 * Verze 2: + createdAt, category (viz MIGRATION_1_2 v NoteHubDatabaseInstance)
 * Verze 3: + tag (viz MIGRATION_2_3)
 */
@Database(
    entities = [Note::class],
    version = 3,
    exportSchema = false
)
abstract class NoteHubDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
}
