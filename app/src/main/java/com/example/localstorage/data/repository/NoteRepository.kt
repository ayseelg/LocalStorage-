package com.example.localstorage.data.repository

import android.content.Context
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.localstorage.data.exception.SerializationException
import com.example.localstorage.data.exception.StorageException
import com.example.localstorage.data.model.Note
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
// repositoru genel olarak  verinin nerden geldiğini umursamadan uygulamaa sunar

class NoteRepository(private val context: Context) {
    companion object {// sabit isimler tek yerde toplanıyor
        private const val PREFS_NAME = "notes_storage"
        private const val NOTES_KEY = "saved_notes"
        private const val TAG = "NoteRepository"
    }

    private val sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)//telefonun ıcjne verıyı kaydetmek
    private val gson = Gson()// listeyi yazıya ceviriyor

    private val _noteList = MutableLiveData<List<Note>>(emptyList())//not lıstesını tutar
    val noteList: LiveData<List<Note>> = _noteList//veriyi kaydededilebilir hale getirir


    suspend fun loadNotes() = withContext(Dispatchers.IO) {// suspend bir fonk bekleyebilir ama uygulamayı durdurmaz
        val json = sharedPreferences.getString(NOTES_KEY, "[]")//veriyi al
        if (json == null) {
            _noteList.postValue(emptyList())
            return@withContext//bu işi arka planda yap
        }

        val notes = try {
            val type = object : TypeToken<List<Note>>() {}.type//veri tipini stringe dönüştür
            gson.fromJson(json, type) as? List<Note> ?: emptyList()
        } catch (e: Exception) {
            Log.w(TAG, "Failed to deserialize notes", e)
            throw SerializationException("Notlar yüklenemedi", e)//eğer veri bozuksa anlamlı hata fırlat
        }

        _noteList.postValue(notes)
        Log.d(TAG, "Notlar başarıyla yüklendi: ${notes.size} items")
    }


    private suspend fun saveNotes(notes: List<Note>) = withContext(Dispatchers.IO) { // listeyi yazıya çevirir telefona kaydeder Uı gunclelle withContext işi arka planda yap demek
        val json = try { // eğer çevirme başarsızsa
            gson.toJson(notes)
        } catch (e: Exception) {
            throw SerializationException("Notlar kaydedilemedi", e)
        }

        // commit() yerine apply() kullanarak direkt asenkron olarak hafızaya yazılmasını sağlıyoruz.
        sharedPreferences.edit().putString(NOTES_KEY, json).apply()

        _noteList.postValue(notes) // yeni listeyi ekrana gönder
        Log.d(TAG, "Notlar başarıyla kaydedildi (async): ${notes.size} items")
    }

    suspend fun addNote(note: Note) {// not doğru mu kontrol eder listeye ekleyip kaydeder
        if (note.title.isBlank() || note.content.isBlank()) {
            throw IllegalArgumentException("Not başlığı ve içeriği boş olamaz")
        }

        val currentList = _noteList.value.orEmpty().toMutableList()
        currentList.add(note)
        saveNotes(currentList)
        Log.d(TAG, "Not eklendi: ${note.id}")
    }

    suspend fun deleteNote(noteId: String) {// notu silmek için kullanılır
        if (noteId.isBlank()) {
            throw IllegalArgumentException("Not ID boş olamaz")
        }

        val currentList = _noteList.value.orEmpty().toMutableList()
        val removed = currentList.removeAll { it.id == noteId }

        if (!removed) {
            Log.w(TAG, "Note not found for deletion: $noteId")
        }

        saveNotes(currentList)
        Log.d(TAG, "Not Silindi: $noteId")
    }


    suspend fun updateNote(note: Note) {// var olan notu guncelle
        if (note.id.isBlank()) {
            throw IllegalArgumentException("Not ID boş olamaz")
        }

        val currentList = _noteList.value.orEmpty().toMutableList()
        val index = currentList.indexOfFirst { it.id == note.id }

        if (index == -1) {
            throw IllegalArgumentException("Not bulunamadı: ${note.id}")
        }

        currentList[index] = note
        saveNotes(currentList)
        Log.d(TAG, "Not güncellendi: ${note.id}")
    }


    fun getNoteById(noteId: String): Note? {// ıd ye gore not bul
        return _noteList.value?.find { it.id == noteId }
    }


    suspend fun deleteAllNotes() {// tum notları sıl
        saveNotes(emptyList())
        Log.d(TAG, "Tüm notlar silindi")
    }
}
