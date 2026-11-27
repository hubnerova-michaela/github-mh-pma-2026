package com.example.myapp009amynotehub

import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.example.myapp009amynotehub.data.NoteDao
import kotlinx.coroutines.launch

/**
 * Napojí pole pro štítek na seznam už použitých štítků z DB (našeptávání),
 * aby uživatel psal stejné štítky stejně a filtr pak fungoval spolehlivě.
 */
fun AutoCompleteTextView.setupTagSuggestions(owner: LifecycleOwner, noteDao: NoteDao) {
    owner.lifecycleScope.launch {
        noteDao.getAllTags().collect { tags ->
            setAdapter(ArrayAdapter(context, android.R.layout.simple_dropdown_item_1line, tags))
        }
    }
}

/** Text štítku bez mezer na okrajích (prázdný = bez štítku). */
val AutoCompleteTextView.tagValue: String
    get() = text.toString().trim()
