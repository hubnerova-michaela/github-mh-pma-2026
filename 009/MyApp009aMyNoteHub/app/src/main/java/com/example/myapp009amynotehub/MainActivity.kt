package com.example.myapp009amynotehub

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.SearchView
import android.widget.Spinner
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapp009amynotehub.data.Categories
import com.example.myapp009amynotehub.data.Note
import com.example.myapp009amynotehub.data.NoteDao
import com.example.myapp009amynotehub.data.NoteHubDatabaseInstance
import com.example.myapp009amynotehub.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    /**
     * Aktuální nastavení vyhledávání a filtrů.
     * null u kategorie / štítku = "Vše" (bez filtru).
     */
    data class NoteFilter(
        val search: String = "",
        val category: String? = null,
        val tag: String? = null
    ) {
        val isActive: Boolean get() = search.isNotEmpty() || category != null || tag != null
    }

    private lateinit var binding: ActivityMainBinding
    private lateinit var noteDao: NoteDao
    private lateinit var adapter: NoteAdapter

    // Při každé změně filtru se automaticky přepne dotaz do DB
    private val filter = MutableStateFlow(NoteFilter())

    // Štítky aktuálně nabízené ve filtru (index 0 = "Všechny štítky")
    private var filterTags: List<String> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.applySystemBarsPadding()

        // Po kliknutí na FAB otevře AddNoteActivity
        binding.fabAddNote.setOnClickListener {
            startActivity(Intent(this, AddNoteActivity::class.java))
        }

        // DAO
        noteDao = NoteHubDatabaseInstance.getDatabase(applicationContext).noteDao()

        // Adapter s callbacky
        adapter = NoteAdapter(
            onEditClick = { note ->
                val intent = Intent(this, EditNoteActivity::class.java)
                intent.putExtra(EditNoteActivity.EXTRA_NOTE_ID, note.id)
                startActivity(intent)
            },
            onDeleteClick = { note ->
                confirmDelete(note)
            }
        )

        // RecyclerView
        binding.recyclerViewNotes.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewNotes.adapter = adapter

        // --- Vyhledávání v poznámkách ---
        binding.searchViewNotes.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                filter.update { it.copy(search = newText.orEmpty().trim()) }
                return true
            }
        })

        // --- Filtr podle kategorie ---
        setupCategoryFilter()

        // --- Filtr podle štítku (seznam štítků se bere z DB a průběžně aktualizuje) ---
        binding.spinnerFilterTag.onItemSelected { position ->
            filter.update { it.copy(tag = if (position == 0) null else filterTags.getOrNull(position - 1)) }
        }
        lifecycleScope.launch {
            noteDao.getAllTags().collect { tags -> updateTagFilter(tags) }
        }

        // --- Zobrazení poznámek podle aktuálního filtru (Flow z Room) ---
        lifecycleScope.launch {
            filter.collectLatest { f ->
                noteDao.filterNotes(f.search, f.category, f.tag).collectLatest { notes ->
                    adapter.submitList(notes)
                    binding.tvEmpty.visibility = if (notes.isEmpty()) View.VISIBLE else View.GONE
                    binding.tvEmpty.setText(if (f.isActive) R.string.no_results else R.string.empty_notes)
                }
            }
        }
    }

    private fun setupCategoryFilter() {
        val items = listOf(getString(R.string.filter_all_categories)) + Categories.labels(this)
        binding.spinnerFilterCategory.adapter = spinnerAdapter(items)
        binding.spinnerFilterCategory.onItemSelected { position ->
            filter.update { it.copy(category = if (position == 0) null else Categories.keys[position - 1]) }
        }
    }

    /** Naplní spinner štítků; vybraný štítek zachová, pokud pořád existuje. */
    private fun updateTagFilter(tags: List<String>) {
        val selected = filter.value.tag
        filterTags = tags
        binding.spinnerFilterTag.adapter =
            spinnerAdapter(listOf(getString(R.string.filter_all_tags)) + tags)

        val index = selected?.let { tags.indexOf(it) } ?: -1
        binding.spinnerFilterTag.setSelection(if (index >= 0) index + 1 else 0)
        if (index < 0) filter.update { it.copy(tag = null) } // štítek už nikde není → zrušit filtr
    }

    private fun spinnerAdapter(items: List<String>) =
        ArrayAdapter(this, android.R.layout.simple_spinner_item, items).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

    private fun Spinner.onItemSelected(action: (position: Int) -> Unit) {
        onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) =
                action(position)

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
    }

    // Úkol 15.1 – potvrzovací dialog před smazáním (UI na hlavním vlákně)
    private fun confirmDelete(note: Note) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_confirm_title)
            .setMessage(R.string.delete_confirm_message)
            .setPositiveButton(R.string.yes) { _, _ -> deleteNote(note) }
            .setNegativeButton(R.string.no, null)
            .show()
    }

    private fun deleteNote(note: Note) {
        // samotné mazání běží na vlákně pro práci s databází (Dispatchers.IO)
        // a ukončí se automaticky, když se aktivita zničí
        lifecycleScope.launch(Dispatchers.IO) {
            noteDao.delete(note)
        }
    }
}
