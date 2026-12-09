package com.example.myapp014achristmasapp.data

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

/**
 * DAO (Data Access Object) – práce s tabulkou day_progress.
 */
@Dao
interface DayProgressDao {

    // READ - Postup v jednom dni (null = den ještě nemá žádný záznam)
    @Query("SELECT * FROM day_progress WHERE day = :day")
    suspend fun getDay(day: Int): DayProgress?

    // READ - Postup všech dní jako Flow (automaticky hlásí změny v DB) – pro kalendář
    @Query("SELECT * FROM day_progress ORDER BY day")
    fun getAll(): Flow<List<DayProgress>>

    // CREATE + UPDATE - Upsert = když řádek pro daný den neexistuje, vloží ho,
    // jinak ho přepíše. Nemusíme tak řešit, jestli den ukládáme poprvé.
    @Upsert
    suspend fun save(progress: DayProgress)

    // DELETE - Smaže celý postup (pro testování v Nastavení)
    @Query("DELETE FROM day_progress")
    suspend fun deleteAll()
}
