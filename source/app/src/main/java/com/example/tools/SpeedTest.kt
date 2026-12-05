package com.example.tools

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlin.coroutines.coroutineContext
import java.net.HttpURLConnection
import java.net.URL

data class SpeedResult(val pingMs: Int, val downloadMbps: Double, val uploadMbps: Double)

/** Real network speed test against Cloudflare's public speed endpoints. */
object SpeedTest {
  private const val BASE = "https://speed.cloudflare.com"
  private const val DOWNLOAD_SECONDS = 8
  private const val UPLOAD_SECONDS = 6

  suspend fun run(onUpdate: (phase: String, liveMbps: Double) -> Unit): SpeedResult =
    withContext(Dispatchers.IO) {
      onUpdate("ping", 0.0)
      val ping = measurePing()
      coroutineContext.ensureActive()
      onUpdate("download", 0.0)
      val down = measureDownload { onUpdate("download", it) }
      coroutineContext.ensureActive()
      onUpdate("upload", 0.0)
      val up = measureUpload { onUpdate("upload", it) }
      SpeedResult(ping, down, up)
    }

  private fun open(path: String, post: Boolean): HttpURLConnection {
    val c = URL(BASE + path).openConnection() as HttpURLConnection
    c.connectTimeout = 8000
    c.readTimeout = 10000
    c.useCaches = false
    c.requestMethod = if (post) "POST" else "GET"
    return c
  }

  private fun measurePing(): Int {
    val times = mutableListOf<Long>()
    repeat(5) {
      val c = open("/__down?bytes=0", false)
      try {
        val t0 = System.nanoTime()
        c.inputStream.use { it.read() }
        times.add((System.nanoTime() - t0) / 1_000_000)
      } finally {
        c.disconnect()
      }
    }
    // Drop the first (TLS handshake) and take the best of the rest.
    return (times.drop(1).minOrNull() ?: times.minOrNull() ?: 0L).toInt()
  }

  private suspend fun measureDownload(onLive: (Double) -> Unit): Double {
    val c = open("/__down?bytes=100000000", false)
    try {
      var total = 0L
      val start = System.nanoTime()
      var lastReport = start
      val buf = ByteArray(64 * 1024)
      c.inputStream.use { input ->
        while (true) {
          coroutineContext.ensureActive()
          val n = input.read(buf)
          if (n < 0) break
          total += n
          val now = System.nanoTime()
          if (now - lastReport > 300_000_000L) {
            onLive(mbps(total, now - start))
            lastReport = now
          }
          if ((now - start) / 1_000_000_000L >= DOWNLOAD_SECONDS) break
        }
      }
      return mbps(total, System.nanoTime() - start)
    } finally {
      c.disconnect()
    }
  }

  private suspend fun measureUpload(onLive: (Double) -> Unit): Double {
    val totalBytes = 50_000_000L
    val c = open("/__up", true)
    c.doOutput = true
    c.setFixedLengthStreamingMode(totalBytes)
    c.setRequestProperty("Content-Type", "application/octet-stream")
    var sent = 0L
    val start = System.nanoTime()
    try {
      val chunk = ByteArray(64 * 1024)
      var lastReport = start
      c.outputStream.use { out ->
        while (sent < totalBytes) {
          coroutineContext.ensureActive()
          out.write(chunk)
          sent += chunk.size
          val now = System.nanoTime()
          if (now - lastReport > 300_000_000L) {
            onLive(mbps(sent, now - start))
            lastReport = now
          }
          if ((now - start) / 1_000_000_000L >= UPLOAD_SECONDS) break
        }
      }
    } catch (e: kotlinx.coroutines.CancellationException) {
      throw e
    } catch (_: Exception) {
      // Stopping early closes the stream; the bytes already sent are what we measure.
    } finally {
      try { c.disconnect() } catch (_: Exception) {}
    }
    return mbps(sent, System.nanoTime() - start)
  }

  fun mbps(bytes: Long, nanos: Long): Double {
    if (nanos <= 0) return 0.0
    return bytes * 8.0 / (nanos / 1_000_000_000.0) / 1_000_000.0
  }
}
