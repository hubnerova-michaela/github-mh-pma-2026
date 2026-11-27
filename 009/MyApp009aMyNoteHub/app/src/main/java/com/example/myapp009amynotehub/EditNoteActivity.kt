package com.example.myapp009amynotehub

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.myapp009amynotehub.data.Categories
import com.example.myapp009amynotehub.data.Note
import com.example.myapp009amynotehub.data.NoteDao
import com.example.myapp009amynotehub.data.NoteHubDatabaseInstance
import com.example.myapp009amynotehub.databinding.ActivityEditNoteBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EditNoteActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_NOTE_ID = "note_id"
    }

    private lateinit var binding: ActivityEditNoteBinding
    private lateinit var noteDao: NoteDao

    // Původní poznámka z DB – při uložení z ní vytvoříme kopii se změnami,
    // aby se zachovalo ID i datum vytvoření
    private var originalNote: Note? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityEditNoteBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.applySystemBarsPadding()

        noteDao = NoteHubDatabaseInstance.getDatabase(this).noteDao()
        binding.spinnerCategory.setupCategories()
        binding.etEditTag.setupTagSuggestions(this, noteDao)
        binding.btnSaveChanges.isEnabled = false // povolíme až po načtení poznámky

        // Získáme ID poznámky z Intentu a zobrazíme ho (úkol 15.2)
        val noteId = intent.getIntExtra(EXTRA_NOTE_ID, -1)
        binding.tvNoteId.text = getString(R.string.note_id_label, noteId)

        // Načteme poznámku z DB a naplníme formulář
        lifecycleScope.launch {
            val note = withContext(Dispatchers.IO) { noteDao.getNoteById(noteId) }
            if (note == null) {
                Toast.makeText(this@EditNoteActivity, R.string.error_note_not_found, Toast.LENGTH_SHORT).show()
                finish()
                return@launch
            }
            originalNote = note
            // Při otočení obrazovky necháme rozepsané změny (EditTexty si stav ukládají samy)
            if (savedInstanceState == null) {
                binding.etEditTitle.setText(note.title)
                binding.etEditContent.setText(note.content)
                binding.spinnerCategory.setSelection(Categories.indexOf(note.category))
                binding.etEditTag.setText(note.tag, false) // false = neotvírat našeptávač
            }
            binding.textCreatedAtInfo.text = getString(R.string.created_at, formatDate(note.createdAt))
            binding.btnSaveChanges.isEnabled = true
        }

        // Kliknutí na Uložit
        binding.btnSaveChanges.setOnClickListener {
            val note = originalNote ?: return@setOnClickListener
            val updatedTitle = binding.etEditTitle.text.toString().trim()
            val updatedContent = binding.etEditContent.text.toString().trim()

            if (updatedTitle.isEmpty() || updatedContent.isEmpty()) {
                Toast.makeText(this, R.string.error_fill_all, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val updatedNote = note.copy(
                title = updatedTitle,
                content = updatedContent,
                category = binding.spinnerCategory.selectedCategoryKey,
                tag = binding.etEditTag.tagValue
            )

            binding.btnSaveChanges.isEnabled = false
            lifecycleScope.launch {
                withContext(Dispatchers.IO) { noteDao.update(updatedNote) }
                finish()
            }
        }
    }
}
