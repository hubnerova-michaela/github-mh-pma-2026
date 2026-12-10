package com.example.myapp014achristmasapp.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import java.time.LocalDate

// Instance DataStore na úrovni souboru (top-level), stejně jako v MyApp008bDataStore.
// Je tady, a ne ve fragmentu, protože ji potřebuje víc obrazovek (Nastavení, Dnes, Kalendář, hra).
val Context.dataStore by preferencesDataStore(name = "advent_settings")

object AdventSettings {

    // Klíče pro uložené hodnoty (typově bezpečné)
    val SIMULATE_KEY = booleanPreferencesKey("SIMULATE")
    val SIMULATED_DAY_KEY = intPreferencesKey("SIMULATED_DAY")
    val MIKULAS_BEST_KEY = intPreferencesKey("MIKULAS_BEST") // nejlepší skóre v Mikulášské hře

    // Vrátí dnešní den adventu:
    //  - v testovacím režimu den nastavený v Nastavení,
    //  - jinak podle data v telefonu (v prosinci číslo dne, jindy 0 = advent ještě nezačal).
    suspend fun getToday(context: Context): Int {
        val prefs = context.dataStore.data.first()

        if (prefs[SIMULATE_KEY] == true) {
            return prefs[SIMULATED_DAY_KEY] ?: 1
        }

        val date = LocalDate.now()
        return if (date.monthValue == 12) date.dayOfMonth else 0
    }
}
