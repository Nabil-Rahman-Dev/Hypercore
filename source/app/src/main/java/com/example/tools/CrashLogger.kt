package com.example.tools

import android.content.Context
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Writes uncaught exceptions to a local file so bugs can be found later. */
object CrashLogger {
  private const val FILE_NAME = "crash_log.txt"
  private const val MAX_BYTES = 200_000L

  fun install(context: Context) {
    val appContext = context.applicationContext
    val previous = Thread.getDefaultUncaughtExceptionHandler()
    Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
      try {
        append(appContext, thread, throwable)
      } catch (_: Throwable) {
      }
      previous?.uncaughtException(thread, throwable)
    }
  }

  private fun file(context: Context) = File(context.filesDir, FILE_NAME)

  private fun append(context: Context, thread: Thread, t: Throwable) {
    val f = file(context)
    if (f.exists() && f.length() > MAX_BYTES) f.delete()
    val sw = StringWriter()
    t.printStackTrace(PrintWriter(sw))
    val time = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
    f.appendText("=== $time | thread=${thread.name} ===\n$sw\n")
  }

  fun read(context: Context): String {
    val f = file(context)
    return if (f.exists()) f.readText() else ""
  }

  fun clear(context: Context) {
    file(context).delete()
  }
}
