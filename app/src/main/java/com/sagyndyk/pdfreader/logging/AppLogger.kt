package com.sagyndyk.pdfreader.logging

import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object AppLogger {
    private const val LOG_FILE_NAME = "app-logs.txt"
    private const val MAX_LOG_SIZE_BYTES = 200_000L

    private lateinit var appContext: Context
    private val timeFormatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    fun log(tag: String, message: String) {
        append("INFO", tag, message, null)
    }

    fun logError(tag: String, message: String, throwable: Throwable? = null) {
        append("ERROR", tag, message, throwable)
    }

    fun readLogs(): String {
        val file = logFileOrNull() ?: return "Логи пока отсутствуют."
        if (!file.exists()) {
            return "Логи пока отсутствуют."
        }
        return file.readText()
            .ifBlank { "Логи пока отсутствуют." }
    }

    fun clearLogs() {
        val file = logFileOrNull() ?: return
        if (file.exists()) {
            file.writeText("")
        }
    }

    private fun append(level: String, tag: String, message: String, throwable: Throwable?) {
        val file = logFileOrNull() ?: return
        val timestamp = timeFormatter.format(Date())
        val builder = StringBuilder()
            .append(timestamp)
            .append(" ")
            .append(level)
            .append("/")
            .append(tag)
            .append(": ")
            .append(message)
            .append('\n')

        if (throwable != null) {
            builder.append(throwable.stackTraceToString()).append('\n')
        }

        synchronized(this) {
            if (!file.exists()) {
                file.parentFile?.mkdirs()
                file.createNewFile()
            }
            file.appendText(builder.toString())
            trimIfNeeded(file)
        }
    }

    private fun trimIfNeeded(file: File) {
        if (file.length() <= MAX_LOG_SIZE_BYTES) {
            return
        }

        val text = file.readText()
        val trimmed = text.takeLast((MAX_LOG_SIZE_BYTES * 0.7).toInt())
        file.writeText(trimmed)
    }

    private fun logFileOrNull(): File? {
        if (!::appContext.isInitialized) {
            return null
        }
        return File(appContext.filesDir, LOG_FILE_NAME)
    }
}
