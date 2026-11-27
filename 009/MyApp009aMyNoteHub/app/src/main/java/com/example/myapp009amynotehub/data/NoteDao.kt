package com.example.myapp009amynotehub.data

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow

/**
 * DAO (Data Access Object) – CRUD operace nad tabulkou note_table.
 */
@Dao
interface NoteDao {

    // CREATE - Vloží novou poznámku do databáze
    @Insert
    suspend fun insert(note: Note)

    // READ - Načte všechny poznámky jako Flow (automaticky hlásí změny v DB)
    @Query("SELECT * FROM note_table ORDER BY id DESC")
    fun getAllNotes(): Flow<List<Note>>

    // READ - Načte jednu poznámku podle ID (pro editaci)
    @Query("SELECT * FROM note_table WHERE id = :id")
    suspend fun getNoteById(id: Int): Note?

    // SEARCH - Vyhledává v titulku nebo obsahu poznámky
    @Query(
        """
        SELECT *
        FROM note_table
        WHERE title LIKE '%' || :search || '%'
           OR content LIKE '%' || :search || '%'
        ORDER BY id DESC
        """
    )
    fun searchNotes(search: String): Flow<List<Note>>

    // FILTER - Vyhledávání + filtr podle kategorie a štítku najednou.
    // Prázdný search = bez hledání, category/tag = null = bez filtru.
    @Query(
        """
        SELECT *
        FROM note_table
        WHERE (:search = ''
               OR title LIKE '%' || :search || '%'
               OR content LIKE '%' || :search || '%')
          AND (:category IS NULL OR category = :category)
          AND (:tag IS NULL OR tag = :tag)
        ORDER BY id DESC
        """
    )
    fun filterNotes(search: String, category: String?, tag: String?): Flow<List<Note>>

    // Všechny použité štítky (bez prázdných) – pro filtr a našeptávání
    @Query("SELECT DISTINCT tag FROM note_table WHERE tag != '' ORDER BY tag COLLATE NOCASE")
    fun getAllTags(): Flow<List<String>>

    // UPDATE - Aktualizuje existující poznámku
    @Update
    suspend fun update(note: Note)

    // DELETE - Smaže poznámku
    @Delete
    suspend fun delete(note: Note)
}
