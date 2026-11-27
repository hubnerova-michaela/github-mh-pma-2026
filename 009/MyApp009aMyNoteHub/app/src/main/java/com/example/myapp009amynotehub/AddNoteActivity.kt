package com.example.myapp009amynotehub

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.myapp009amynotehub.data.Note
import com.example.myapp009amynotehub.data.NoteHubDatabaseInstance
import com.example.myapp009amynotehub.databinding.ActivityAddNoteBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AddNoteActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddNoteBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityAddNoteBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.applySystemBarsPadding()

        val noteDao = NoteHubDatabaseInstance.getDatabase(this).noteDao()

        // ---------- Kategorie (Spinner) ----------
        binding.spinnerCategory.setupCategories()

        // ---------- Štítek (našeptávání z už použitých štítků) ----------
        binding.editTextTag.setupTagSuggestions(this, noteDao)

        // ---------- Datum vytvoření ----------
        val now = System.currentTimeMillis()
        binding.textCreatedAtInfo.text = getString(R.string.created_at, formatDate(now))

        // ---------- Uložení poznámky ----------
        binding.btnSaveNote.setOnClickListener {
            val title = binding.editTextTitle.text.toString().trim()
            val content = binding.editTextContent.text.toString().trim()

            if (title.isEmpty() || content.isEmpty()) {
                Toast.makeText(this, R.string.error_fill_all, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val note = Note(
                title = title,
                content = content,
                category = binding.spinnerCategory.selectedCategoryKey,
                tag = binding.editTextTag.tagValue,
                createdAt = now
            )

            binding.btnSaveNote.isEnabled = false // zabrání dvojitému uložení

            // Uložení na vlákně pro IO operace (nezablokuje UI), pak zavření aktivity na hlavním vlákně
            lifecycleScope.launch {
                withContext(Dispatchers.IO) { noteDao.insert(note) }
                finish()
            }
        }
    }
}
