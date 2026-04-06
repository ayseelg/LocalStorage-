package com.example.localstorage.data.repository

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.localstorage.data.model.Note
import io.mockk.MockKAnnotations
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NoteRepositoryTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()//  tüm LiveData güncellemlerini anında ve senkron olarak çalıştırır

    private lateinit var repository: NoteRepository


    @MockK//
    lateinit var context: Context

    @MockK
    lateinit var sharedPreferences: SharedPreferences// testte sahte bir sharedPreferences oluşturuyor test işlemleri sırasında istenildiğiğ gibi harekete edebilmek için

    @MockK(relaxed = true)
    lateinit var editor: SharedPreferences.Editor

    @Before
    fun setup() {
        // @before junit testlerınde   junit test sınfııfında kaç test varsa her test başlamadan önce bu fonksiyon çalışır
        MockKAnnotations.init(this)

        mockkStatic(Log::class)
        every { Log.d(any(), any()) } returns 0
        every { Log.w(any(), any(), any()) } returns 0
        every { Log.e(any(), any(), any()) } returns 0

        every { context.getSharedPreferences(any(), any()) } returns sharedPreferences
        every { sharedPreferences.edit() } returns editor
        every { sharedPreferences.getString(any(), any()) } returns "[]"
        every { editor.putString(any(), any()) } returns editor
        every { editor.commit() } returns true

        repository = NoteRepository(context)
    }

    @After
    fun tearDown() {
        unmockkStatic(Log::class)
    }

    @Test
    fun `addNote should add a note to list`() = runTest {// not listeye ekleniyor mu SharedPreferences a yazıldı mı kontrol eder
        val newNote = Note(id = "1", title = "Test", content = "Test Content")

        repository.addNote(newNote)

        val currentList = repository.noteList.value
        assertEquals(1, currentList?.size)
        verify { editor.commit() }
    }

    @Test(expected = IllegalArgumentException::class)
    fun `addNote with empty title should throw exception`() = runTest {
        val invalidNote = Note(id = "1", title = "", content = "Content")
        repository.addNote(invalidNote) // bu test uygulamanın hatalı veri geldiğinde doğru şekilde hata fırlatmasını doğrular
    }

    @Test
    fun `deleteAllNotes should clear the list`() = runTest {// bu test önce veri ekliyor  sonra siliyor son durum kontrol edilerek fonksiyonun temel işlevi test edilmiş olur

        repository.addNote(Note(id = "1", title = "T", content = "C"))


        repository.deleteAllNotes()

        assertEquals(0, repository.noteList.value?.size)
    }

    @Test
    fun `deleteNote should remove a specific note`() = runTest {// bu test deleteNote fonksiyonun doğru notu silip diğer notları koruyupp korumadığını test ediyor
        val note1 = Note(id = "1", title = "A", content = "X")
        val note2 = Note(id = "2", title = "B", content = "Y")
        repository.addNote(note1)
        repository.addNote(note2)

        repository.deleteNote("1")

        val notes = repository.noteList.value
        assertEquals(1, notes?.size)
        assertEquals("2", notes?.first()?.id)
    }

    @Test
    fun `updateNote should modify an existing note`() = runTest {//Bu test, updateNote fonksiyonunun notu bulup doğru şekilde güncellediğini doğrular
        val note = Note(id = "1", title = "Old", content = "Content")
        repository.addNote(note)

        val updatedNote = Note(id = "1", title = "New", content = "Updated Content")
        repository.updateNote(updatedNote)

        val notes = repository.noteList.value
        assertEquals("New", notes?.first()?.title)
        assertEquals("Updated Content", notes?.first()?.content)
    }

    @Test
    fun `getNoteById should return correct note`() = runTest {//Bu test, repository içinde bir not ekledikten sonra getNoteById ile doğru notu alıp almadığımızı doğruluyor.
        val note = Note(id = "1", title = "Test", content = "Content")
        repository.addNote(note)

        val foundNote = repository.getNoteById("1")
        assertEquals(note, foundNote)
    }
}