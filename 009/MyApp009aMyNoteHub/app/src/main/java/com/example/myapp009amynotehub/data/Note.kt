package com.example.myapp009amynotehub.data

import androidx.room3.Entity
import androidx.room3.PrimaryKey

/**
 * Entity = jedna tabulka v databázi. Každá instance třídy Note = jeden řádek tabulky.
 */
@Entity(tableName = "note_table")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,  // ID poznámky, automaticky generované
    val title: String,                                 // Název poznámky
    val content: String,                               // Obsah (popis) poznámky

    // nový atribut 1 — časové razítko vytvoření (DB verze 2)
    val createdAt: Long = System.currentTimeMillis(),

    // nový atribut 2 — kategorie (DB verze 2), ukládáme jazykově nezávislý klíč, viz Categories
    val category: String = Categories.DEFAULT,

    // nový atribut 3 — štítek (DB verze 3), prázdný text = bez štítku
    val tag: String = ""
)
