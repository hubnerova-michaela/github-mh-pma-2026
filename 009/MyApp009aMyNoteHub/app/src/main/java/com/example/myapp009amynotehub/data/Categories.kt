package com.example.myapp009amynotehub.data

import android.content.Context
import com.example.myapp009amynotehub.R

/**
 * Kategorie poznámek.
 * Do databáze ukládáme neměnný klíč (např. "School"), v UI zobrazujeme přeložený název
 * z resources (R.array.category_labels) – díky tomu funguje aplikace ve více jazycích.
 * Pořadí klíčů musí odpovídat pořadí položek v R.array.category_labels.
 */
object Categories {

    const val DEFAULT = "General"

    val keys = listOf(DEFAULT, "School", "Work", "Personal")

    /** Přeložené názvy kategorií pro aktuální jazyk zařízení. */
    fun labels(context: Context): List<String> =
        context.resources.getStringArray(R.array.category_labels).toList()

    /** Přeložený název kategorie podle klíče uloženého v DB. */
    fun label(context: Context, key: String): String {
        val index = keys.indexOf(key)
        return if (index >= 0) labels(context)[index] else key
    }

    /** Index kategorie pro Spinner (neznámý klíč → výchozí kategorie). */
    fun indexOf(key: String): Int = keys.indexOf(key).coerceAtLeast(0)
}
