
package com.example.localstorage.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import com.example.localstorage.data.model.Note
import com.example.localstorage.data.repository.NoteRepository
import com.example.localstorage.utils.ExceptionHandler
import kotlinx.coroutines.launch
//Ui ekranı ıle ver kaynağı arasında köprü kurar

@HiltViewModel
class MainViewModel @Inject constructor(
    private val noteRepository: NoteRepository
) : ViewModel() {

    val noteList: LiveData<List<Note>> = noteRepository.noteList

    private val _messageEvent = MutableLiveData<String>()
    val messageEvent: LiveData<String> = _messageEvent

    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorEvent = MutableLiveData<String>()
    val errorEvent: LiveData<String> = _errorEvent

    init {
        loadNotes()
    }


    fun loadNotes() {
        viewModelScope.launch {
            ExceptionHandler.safeExecuteSuspend(
                action = {
                    _isLoading.value = true
                    noteRepository.loadNotes()
                    _isLoading.value = false
                },
                onError = { error ->
                    _errorEvent.value = error
                    _isLoading.value = false
                },
                onSuccess = {
                    _messageEvent.value = "Notlar yüklendi"
                }
            )
        }
    }


    fun addNewNote(title: String, content: String) {
        viewModelScope.launch {
            ExceptionHandler.safeExecuteSuspend(
                action = {
                    if (title.isBlank() || content.isBlank()) {
                        throw IllegalArgumentException("Lütfen başlık ve notu doldurunuz")
                    }

                    val newNote = Note(
                        id = System.currentTimeMillis().toString(),
                        title = title,
                        content = content
                    )
                    noteRepository.addNote(newNote)
                },
                onError = { error ->
                    _errorEvent.value = error
                },
                onSuccess = {
                    _messageEvent.value = "\"$title\" başarıyla eklendi"
                }
            )
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            ExceptionHandler.safeExecuteSuspend(
                action = {
                    noteRepository.deleteNote(noteId)
                },
                onError = { error ->
                    _errorEvent.value = error
                },
                onSuccess = {
                    _messageEvent.value = "Not silindi"
                }
            )
        }
    }


    fun deleteAllNotes() {
        viewModelScope.launch {
            ExceptionHandler.safeExecuteSuspend(
                action = {
                    _isLoading.value = true
                    noteRepository.deleteAllNotes()
                    _isLoading.value = false
                },
                onError = { error ->
                    _errorEvent.value = error
                    _isLoading.value = false
                },
                onSuccess = {
                    _messageEvent.value = "Tüm notlar silindi"
                }
            )
        }
    }
}
