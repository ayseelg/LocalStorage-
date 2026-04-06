package com.example.localstorage

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.localstorage.databinding.ActivityMainBinding
import com.example.localstorage.ui.adapter.NoteAdapter
import com.example.localstorage.ui.viewmodel.MainViewModel
import dagger.hilt.android.AndroidEntryPoint

/**
 * MainActivity using Hilt-based dependency injection
 */
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()
    private lateinit var noteAdapter: NoteAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // ViewBinding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setup adapter
        noteAdapter = NoteAdapter(
            onEdit = { note ->
                showMessage("\"${note.title}\" düzenlenmek üzere açıldı")
            },
            onDelete = { noteId ->
                showDeleteConfirmationDialog(noteId)
            }
        )

        // Setup RecyclerView
        binding.noteRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.noteRecyclerView.adapter = noteAdapter

        // Handle window insets
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Observe ViewModel
        observeViewModel()

        // Setup button listeners
        setupButtonListeners()
    }

    /**
     * Observe ViewModel live data with error handling
     */
    private fun observeViewModel() {
        // Observe note list updates
        viewModel.noteList.observe(this) { notes ->
            noteAdapter.updateNotes(notes)
        }

        // Observe success messages
        viewModel.messageEvent.observe(this) { message ->
            showMessage(message)
        }

        // Observe error messages
        viewModel.errorEvent.observe(this) { error ->
            showError(error)
        }

        // Observe loading state
        viewModel.isLoading.observe(this) { isLoading ->
            binding.addButton.isEnabled = !isLoading
            binding.clearAllButton.isEnabled = !isLoading
        }
    }

    /**
     * Setup button click listeners
     */
    private fun setupButtonListeners() {
        binding.addButton.setOnClickListener {
            val title = binding.titleInput.text.toString()
            val content = binding.contentInput.text.toString()

            viewModel.addNewNote(title, content)

            // Clear input fields
            binding.titleInput.text.clear()
            binding.contentInput.text.clear()
            binding.titleInput.requestFocus()
        }

        binding.clearAllButton.setOnClickListener {
            showClearAllConfirmationDialog()
        }
    }

    /**
     * Show confirmation dialog for single note deletion
     */
    private fun showDeleteConfirmationDialog(noteId: String) {
        AlertDialog.Builder(this)
            .setTitle("Notu Sil")
            .setMessage("Bu notu silmek istediğinize emin misiniz?")
            .setPositiveButton("Evet") { _, _ ->
                viewModel.deleteNote(noteId)
            }
            .setNegativeButton("Hayır") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    /**
     * Show confirmation dialog for clear all notes
     */
    private fun showClearAllConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle("Tüm Notları Sil")
            .setMessage("Tüm notları silmek istediğinize emin misiniz? Bu işlem geri alınamaz.")
            .setPositiveButton("Evet") { _, _ ->
                viewModel.deleteAllNotes()
            }
            .setNegativeButton("Hayır") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    /**
     * Show success message
     */
    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    /**
     * Show error message with red styling
     */
    private fun showError(error: String) {
        Toast.makeText(this, "❌ $error", Toast.LENGTH_LONG).show()
    }
}
