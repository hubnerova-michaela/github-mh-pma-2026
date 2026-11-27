package com.example.myapp009amynotehub

import android.widget.ArrayAdapter
import android.widget.Spinner
import com.example.myapp009amynotehub.data.Categories

/** Naplní Spinner přeloženými názvy kategorií. */
fun Spinner.setupCategories() {
    val adapter = ArrayAdapter(
        context,
        android.R.layout.simple_spinner_item,
        Categories.labels(context)
    )
    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
    this.adapter = adapter
}

/** Klíč vybrané kategorie (ten se ukládá do DB). */
val Spinner.selectedCategoryKey: String
    get() = Categories.keys[selectedItemPosition.coerceAtLeast(0)]
