
package com.example.localstorage

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import android.util.Log
import kotlin.system.exitProcess



@HiltAndroidApp
class LocalStorageApp : Application() {

    override fun onCreate() {
        super.onCreate()
        
        // Setup global exception handler for uncaught exceptions
        Thread.setDefaultUncaughtExceptionHandler { thread, exception ->
            Log.e(TAG, "Uncaught exception in thread: ${thread.name}", exception)
            handleUncaughtException(exception)
            exitProcess(1)
        }
    }

    private fun handleUncaughtException(exception: Throwable) {
        // Log to file, analytics, or crash reporting service
        Log.e(TAG, "App crashed with exception: ${exception.message}")
        exception.printStackTrace()
        

    }

    companion object {
        private const val TAG = "LocalStorageApp"
    }
}
