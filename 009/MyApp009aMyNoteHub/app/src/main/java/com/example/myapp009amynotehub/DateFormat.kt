package com.example.myapp009amynotehub

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Naformátuje časové razítko (ms) na text "dd.MM.yyyy HH:mm". */
fun formatDate(millis: Long): String =
    SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(millis))
