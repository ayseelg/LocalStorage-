package com.example.localstorage.utils

import android.util.Log
import com.example.localstorage.data.exception.AppException
import io.mockk.every
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExceptionHandlerTest {

    @Before
    fun setup() {
        mockkStatic(Log::class)
        every { Log.e(any(), any(), any()) } returns 0
    }

    @After
    fun tearDown() {
        unmockkStatic(Log::class)
    }

    @Test
    fun `handle should return app exception message`() {
        val message = ExceptionHandler.handle(AppException("ozel hata"))

        assertEquals("ozel hata", message)
    }

    @Test
    fun `handle should map illegal argument exception`() {
        val message = ExceptionHandler.handle(IllegalArgumentException("hatali alan"))

        assertEquals("Geçersiz girdi: hatali alan", message)
    }

    @Test
    fun `handle should map null pointer exception`() {
        val message = ExceptionHandler.handle(NullPointerException())

        assertEquals("Beklenmeyen bir hata oluştu (null reference)", message)
    }

    @Test
    fun `safeExecute should call onSuccess when action succeeds`() {
        var successValue = -1
        var onErrorCalled = false

        ExceptionHandler.safeExecute(
            action = { 42 },
            onError = { onErrorCalled = true },
            onSuccess = { result -> successValue = result }
        )

        assertEquals(42, successValue)
        assertFalse(onErrorCalled)
    }

    @Test
    fun `safeExecute should call onError when action fails`() {
        var errorMessage = ""
        var onSuccessCalled = false

        ExceptionHandler.safeExecute(
            action = { throw IllegalArgumentException("eksik veri") },
            onError = { error -> errorMessage = error },
            onSuccess = { onSuccessCalled = true }
        )

        assertEquals("Geçersiz girdi: eksik veri", errorMessage)
        assertFalse(onSuccessCalled)
    }

    @Test
    fun `safeExecuteSuspend should call onSuccess when action succeeds`() = runTest {
        var successValue = ""
        var onErrorCalled = false

        ExceptionHandler.safeExecuteSuspend(
            action = { "ok" },
            onError = { onErrorCalled = true },
            onSuccess = { result -> successValue = result }
        )

        assertEquals("ok", successValue)
        assertFalse(onErrorCalled)
    }

    @Test
    fun `safeExecuteSuspend should call onError when action fails`() = runTest {
        var errorMessage = ""

        ExceptionHandler.safeExecuteSuspend(
            action = { throw RuntimeException("beklenmeyen") },
            onError = { error -> errorMessage = error }
        )

        assertEquals("beklenmeyen", errorMessage)
        assertTrue(errorMessage.isNotBlank())
    }
}