package com.example.myapp009amynotehub

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.myapp009amynotehub.data.Categories
import com.example.myapp009amynotehub.data.Note
import com.example.myapp009amynotehub.databinding.ItemNoteBinding

/**
 * Adaptér propojuje seznam poznámek z DB s RecyclerView.
 * Mazání ani editaci sám neřeší – kliknutí jen předá přes callbacky do MainActivity.
 */
class NoteAdapter(
    private val onEditClick: (Note) -> Unit,
    private val onDeleteClick: (Note) -> Unit
) : RecyclerView.Adapter<NoteAdapter.NoteViewHolder>() {

    // Seznam poznámek, které se mají zobrazit
    private var notes: List<Note> = emptyList()

    // ViewHolder drží binding jednoho itemu (jedné poznámky)
    class NoteViewHolder(val binding: ItemNoteBinding) :
        RecyclerView.ViewHolder(binding.root)

    // Vytvoří nový ViewHolder – tedy grafiku jedné položky v seznamu
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val binding = ItemNoteBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return NoteViewHolder(binding)
    }

    // Naplní jednu položku daty z konkrétní poznámky
    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val currentNote = notes[position]
        val context = holder.itemView.context

        holder.binding.tvNoteTitle.text = currentNote.title
        holder.binding.tvNoteContent.text = currentNote.content

        // ID · kategorie · štítek (jen pokud je vyplněný) · datum vytvoření
        holder.binding.tvNoteMeta.text = listOfNotNull(
            context.getString(R.string.note_id, currentNote.id),
            Categories.label(context, currentNote.category),
            currentNote.tag.takeIf { it.isNotEmpty() }
                ?.let { context.getString(R.string.tag_display, it) },
            formatDate(currentNote.createdAt)
        ).joinToString(" · ")

        // Kliknutí na EDIT ikonu (nebo na celou položku)
        holder.binding.ivEdit.setOnClickListener { onEditClick(currentNote) }
        holder.binding.root.setOnClickListener { onEditClick(currentNote) }

        // Kliknutí na DELETE ikonu
        holder.binding.ivDelete.setOnClickListener { onDeleteClick(currentNote) }
    }

    // Vrátí počet poznámek → RecyclerView ví, kolik řádků má vykreslit
    override fun getItemCount(): Int = notes.size

    // Aktualizuje seznam poznámek a obnoví zobrazení
    fun submitList(newNotes: List<Note>) {
        notes = newNotes
        notifyDataSetChanged() // oznámí RecyclerView, že má překreslit data
    }
}
