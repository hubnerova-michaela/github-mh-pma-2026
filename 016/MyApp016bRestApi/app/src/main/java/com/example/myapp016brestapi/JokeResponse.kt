package com.example.myapp016brestapi

// Datový model – názvy proměnných se musí shodovat s klíči v JSONu ze serveru.
// Ostatní pole z JSONu (flags, id, lang, ...) Gson bezpečně ignoruje.
data class JokeResponse(
    val error: Boolean,
    val category: String,
    val setup: String,
    val delivery: String
)
