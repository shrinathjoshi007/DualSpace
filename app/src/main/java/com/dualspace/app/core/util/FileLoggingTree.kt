package com.dualspace.app.core.util

import android.content.Context
import android.util.Log
import timber.log.Timber
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Timber Tree that writes logs to app files dir: logs/dualspace.log.
 * Uses levels INFO, WARN, ERROR. Caps file at 500 KB; wraps all I/O in try/catch so logging never throws.
 */
class FileLoggingTree(private val context: Context) : Timber.Tree() {

    override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        if (priority < Log.INFO) return
        val level = when (priority) {
            Log.INFO -> "I"
            Log.WARN -> "W"
            Log.ERROR -> "E"
            else -> "?"
        }
        val timestamp = DATE_FORMAT.format(Date())
        val line = "$timestamp $level ${tag ?: ""} $message${if (t != null) " ${t.message}" else ""}\n"
        writeToFile(line)
    }

    private fun writeToFile(line: String) {
        try {
            val logDir = context.filesDir.resolve(LOG_DIR)
            if (!logDir.exists() && !logDir.mkdirs()) return
            val file = logDir.resolve(LOG_FILE)
            if (file.length() >= MAX_FILE_BYTES) {
                val backup = logDir.resolve("dualspace.log.old")
                backup.delete()
                file.renameTo(backup)
            }
            file.appendText(line)
        } catch (e: Exception) {
            // Never throw from logging
        }
    }

    companion object {
        private const val LOG_DIR = "logs"
        private const val LOG_FILE = "dualspace.log"
        private const val MAX_FILE_BYTES = 500 * 1024L // 500 KB
        private val DATE_FORMAT = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)
    }
}
