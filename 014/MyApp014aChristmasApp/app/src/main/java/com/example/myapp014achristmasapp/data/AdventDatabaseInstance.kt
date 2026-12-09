package com.example.myapp014achristmasapp.data

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver

/**
 * Singleton, který zajistí, že v celé aplikaci existuje jen jedna instance databáze.
 */
object AdventDatabaseInstance {

    /* @Volatile = změna hodnoty v jednom vlákně je okamžitě viditelná ve všech ostatních vláknech. */
    @Volatile
    private var INSTANCE: AdventDatabase? = null

    /**
     * Vrátí instanci databáze. Pokud ještě neexistuje, vytvoří ji.
     */
    fun getDatabase(context: Context): AdventDatabase {
        return INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                AdventDatabase::class.java,
                "advent_database"
            )
                .setDriver(AndroidSQLiteDriver()) // Room 3: ovladač SQLite pro Android
                .build()
                .also { INSTANCE = it }
        }
    }
}
