package com.example.localstorage.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.localstorage.R
import com.example.localstorage.data.model.Note

class NoteAdapter(
    var notes: List<Note> = emptyList(),
    private val onEdit: (Note) -> Unit,
    private val onDelete: (String) -> Unit
) : RecyclerView.Adapter<NoteAdapter.NoteViewHolder>() {

    inner class NoteViewHolder(itemView: ViewGroup) : RecyclerView.ViewHolder(itemView) {
        private val noteTitle: TextView = itemView.findViewById(R.id.noteTitle)
        private val noteContent: TextView = itemView.findViewById(R.id.noteContent)
        private val deleteButton: Button = itemView.findViewById(R.id.deleteButton)

        fun bind(note: Note) {
            noteTitle.text = note.title
            noteContent.text = note.content
            noteContent.maxLines = 2
            deleteButton.setOnClickListener {
                onDelete(note.id)
            }
            itemView.setOnClickListener {
                onEdit(note)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_note, parent, false) as ViewGroup
        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        holder.bind(notes[position])
    }

    override fun getItemCount(): Int = notes.size

    fun updateNotes(newNotes: List<Note>) {
        notes = newNotes
        notifyDataSetChanged()
    }
}
