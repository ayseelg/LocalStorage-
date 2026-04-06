package com.example.localstorage.utils

import android.util.Log
import com.example.localstorage.data.exception.AppException


object ExceptionHandler {
    private const val TAG = "AppException"


    fun handle(exception: Throwable): String {
        Log.e(TAG, "Exception occurred", exception)
        
        return when (exception) {
            is AppException -> exception.message ?: "Bilinmeyen hata oluştu"
            is IllegalArgumentException -> "Geçersiz girdi: ${exception.message}"
            is NullPointerException -> "Beklenmeyen bir hata oluştu (null reference)"
            is OutOfMemoryError -> "Bellek yetersiz"
            else -> exception.message ?: "Bilinmeyen hata oluştu"
        }
    }


    fun logException(tag: String, exception: Exception) {
        Log.e(tag, "Exception: ${exception.message}", exception)
        exception.printStackTrace()
    }


    inline fun <T> safeExecute(
        action: () -> T,
        onError: (String) -> Unit,
        noinline onSuccess: ((T) -> Unit)? = null
    ) {
        try {
            val result = action()
            onSuccess?.invoke(result)
        } catch (e: Throwable) {
            val errorMessage = handle(e)
            onError(errorMessage)
        }
    }


    suspend inline fun <T> safeExecuteSuspend(
        action: suspend () -> T,
        onError: (String) -> Unit,
        noinline onSuccess: ((T) -> Unit)? = null
    ) {
        try {
            val result = action()
            onSuccess?.invoke(result)
        } catch (e: Throwable) {
            val errorMessage = handle(e)
            onError(errorMessage)
        }
    }
}
