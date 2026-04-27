package com.sagyndyk.pdfreader

import android.app.Application
import com.sagyndyk.pdfreader.logging.AppLogger

class PdfReaderApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppLogger.init(this)

        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            AppLogger.logError(
                tag = "Crash",
                message = "Uncaught exception in thread ${thread.name}",
                throwable = throwable,
            )
            previousHandler?.uncaughtException(thread, throwable)
        }

        AppLogger.log("App", "Application started")
    }
}
