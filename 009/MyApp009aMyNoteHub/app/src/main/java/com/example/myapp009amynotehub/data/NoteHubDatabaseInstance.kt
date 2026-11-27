package com.example.myapp009amynotehub.data

import android.content.Context
import androidx.room3.Room
import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.sqlite.execSQL

/**
 * Singleton, který zajistí, že v celé aplikaci existuje jen jedna instance databáze.
 */
object NoteHubDatabaseInstance {

    /* @Volatile = změna hodnoty v jednom vlákně je okamžitě viditelná ve všech ostatních vláknech. */
    @Volatile
    private var INSTANCE: NoteHubDatabase? = null

    /**
     * MIGRACE z verze 1 na 2 – přidáme dva nové sloupce:
     * - createdAt (Long)
     * - category (String)
     *
     * Pozn.: v Room 3 je migrate() suspend funkce a místo SupportSQLiteDatabase
     * dostává SQLiteConnection (SQL se spouští přes connection.execSQL()).
     */
    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override suspend fun migrate(connection: SQLiteConnection) {
            // Přidání createdAt (Long) – nesmí být NULL, proto DEFAULT
            connection.execSQL(
                "ALTER TABLE note_table ADD COLUMN createdAt INTEGER NOT NULL DEFAULT 0"
            )
            // Přidání category (String) – nesmí být NULL, proto DEFAULT
            connection.execSQL(
                "ALTER TABLE note_table ADD COLUMN category TEXT NOT NULL DEFAULT 'General'"
            )
        }
    }

    /**
     * MIGRACE z verze 2 na 3 – přidáme sloupec tag (štítek).
     * Stávající poznámky dostanou prázdný štítek ('').
     */
    private val MIGRATION_2_3 = object : Migration(2, 3) {
        override suspend fun migrate(connection: SQLiteConnection) {
            connection.execSQL(
                "ALTER TABLE note_table ADD COLUMN tag TEXT NOT NULL DEFAULT ''"
            )
        }
    }

    /**
     * Vrátí instanci databáze. Pokud ještě neexistuje, vytvoří ji.
     */
    fun getDatabase(context: Context): NoteHubDatabase {
        return INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                NoteHubDatabase::class.java,
                "notehub_database"
            )
                .setDriver(AndroidSQLiteDriver()) // NOVINKA V ROOM 3: ovladač SQLite pro Android
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .build()
                .also { INSTANCE = it }
        }
    }
}
