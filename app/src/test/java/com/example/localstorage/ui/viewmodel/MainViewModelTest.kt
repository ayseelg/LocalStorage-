package com.example.localstorage.ui.viewmodel

import android.util.Log
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import com.example.localstorage.data.model.Note
import com.example.localstorage.data.repository.NoteRepository
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.mockkStatic
import io.mockk.slot
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @MockK
    lateinit var noteRepository: NoteRepository

    private lateinit var noteLiveData: MutableLiveData<List<Note>>

    @Before
    fun setup() {
        MockKAnnotations.init(this)

        mockkStatic(Log::class)
        every { Log.e(any(), any(), any()) } returns 0

        noteLiveData = MutableLiveData(emptyList())
        every { noteRepository.noteList } returns noteLiveData
        coEvery { noteRepository.loadNotes() } returns Unit
        coEvery { noteRepository.addNote(any()) } returns Unit
        coEvery { noteRepository.deleteNote(any()) } returns Unit
        coEvery { noteRepository.deleteAllNotes() } returns Unit
    }

    @After
    fun tearDown() {
        unmockkStatic(Log::class)
    }

    @Test
    fun `init should load notes and emit success message`() = runTest {
        val viewModel = MainViewModel(noteRepository)

        advanceUntilIdle()

        coVerify(exactly = 1) { noteRepository.loadNotes() }
        assertEquals("Notlar yüklendi", viewModel.messageEvent.value)
        assertEquals(false, viewModel.isLoading.value)
    }

    @Test
    fun `addNewNote with blank title should emit validation error`() = runTest {
        val viewModel = MainViewModel(noteRepository)
        advanceUntilIdle()

        viewModel.addNewNote("", "icerik")
        advanceUntilIdle()

        assertEquals("Geçersiz girdi: Lütfen başlık ve notu doldurunuz", viewModel.errorEvent.value)
        coVerify(exactly = 0) { noteRepository.addNote(any()) }
    }

    @Test
    fun `addNewNote with valid data should add note and emit success message`() = runTest {
        val viewModel = MainViewModel(noteRepository)
        val noteSlot = slot<Note>()
        coEvery { noteRepository.addNote(capture(noteSlot)) } returns Unit
        advanceUntilIdle()

        viewModel.addNewNote("Baslik", "Icerik")
        advanceUntilIdle()

        coVerify(exactly = 1) { noteRepository.addNote(any()) }
        assertEquals("Baslik", noteSlot.captured.title)
        assertEquals("Icerik", noteSlot.captured.content)
        assertTrue(noteSlot.captured.id.isNotBlank())
        assertEquals("\"Baslik\" başarıyla eklendi", viewModel.messageEvent.value)
    }

    @Test
    fun `deleteNote should call repository and emit success message`() = runTest {
        val viewModel = MainViewModel(noteRepository)
        advanceUntilIdle()

        viewModel.deleteNote("id-1")
        advanceUntilIdle()

        coVerify(exactly = 1) { noteRepository.deleteNote("id-1") }
        assertEquals("Not silindi", viewModel.messageEvent.value)
    }

    @Test
    fun `deleteAllNotes should toggle loading and emit success message`() = runTest {
        val viewModel = MainViewModel(noteRepository)
        val loadingStates = mutableListOf<Boolean>()
        val observer = Observer<Boolean> { value ->
            loadingStates.add(value)
        }
        viewModel.isLoading.observeForever(observer)

        try {
            advanceUntilIdle()
            viewModel.deleteAllNotes()
            advanceUntilIdle()

            coVerify(exactly = 1) { noteRepository.deleteAllNotes() }
            assertTrue(loadingStates.contains(true))
            assertFalse(loadingStates.last())
            assertEquals("Tüm notlar silindi", viewModel.messageEvent.value)
        } finally {
            viewModel.isLoading.removeObserver(observer)
        }
    }

    @Test
    fun `loadNotes failure should emit error and stop loading`() = runTest {
        coEvery { noteRepository.loadNotes() } throws RuntimeException("boom")

        val viewModel = MainViewModel(noteRepository)
        advanceUntilIdle()

        assertEquals("boom", viewModel.errorEvent.value)
        assertEquals(false, viewModel.isLoading.value)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    private val testDispatcher: TestDispatcher = StandardTestDispatcher()
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(testDispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}