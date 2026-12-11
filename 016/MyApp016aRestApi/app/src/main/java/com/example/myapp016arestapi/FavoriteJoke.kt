package com.example.myapp016arestapi

import android.content.Context
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

// Instance DataStore na úrovni souboru (top-level) – jedna pro celou aplikaci
val Context.dataStore by preferencesDataStore(name = "joke_settings")

// Klíč, pod kterým je uložený text oblíbeného vtipu
val FAVORITE_JOKE_KEY = stringPreferencesKey("FAVORITE_JOKE")
