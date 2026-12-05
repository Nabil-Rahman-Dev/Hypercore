package com.example.tools

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.security.MessageDigest

data class FoundFile(
  val path: String,
  val sizeBytes: Long,
  val lastModified: Long
) {
  val name: String get() = path.substringAfterLast('/')
}

data class StorageScanResult(
  val large: List<FoundFile>,
  val apks: List<FoundFile>,
  /** Each inner list = files with identical content, oldest first. */
  val duplicates: List<List<FoundFile>>,
  val filesScanned: Int
)

object StorageScanner {
  const val LARGE_THRESHOLD = 50L * 1024 * 1024
  private const val DUP_MIN = 1L * 1024 * 1024
  private const val MAX_HASH_SIZE = 700L * 1024 * 1024
  private const val MAX_CANDIDATES = 30_000

  fun hasAccess(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
      Environment.isExternalStorageManager()
    } else {
      ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) ==
        PackageManager.PERMISSION_GRANTED &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) ==
        PackageManager.PERMISSION_GRANTED
    }
  }

  suspend fun scan(onProgress: (Int) -> Unit): StorageScanResult = withContext(Dispatchers.IO) {
    val root = Environment.getExternalStorageDirectory()
    val stack = mutableListOf(root)
    val large = mutableListOf<FoundFile>()
    val apks = mutableListOf<FoundFile>()
    val candidates = mutableListOf<File>()
    var count = 0

    while (stack.isNotEmpty()) {
      ensureActive()
      val dir = stack.removeAt(stack.lastIndex)
      val children = (try { dir.listFiles() } catch (_: Exception) { null }) ?: continue
      for (f in children) {
        if (f.isDirectory) {
          if (f.name.startsWith(".")) continue
          if (dir == root && f.name == "Android") continue
          stack.add(f)
        } else {
          count++
          val len = f.length()
          if (len >= LARGE_THRESHOLD) large.add(FoundFile(f.absolutePath, len, f.lastModified()))
          if (f.name.endsWith(".apk", ignoreCase = true)) apks.add(FoundFile(f.absolutePath, len, f.lastModified()))
          if (len >= DUP_MIN && len <= MAX_HASH_SIZE && candidates.size < MAX_CANDIDATES) candidates.add(f)
          if (count % 500 == 0) onProgress(count)
        }
      }
    }
    onProgress(count)

    val duplicates = mutableListOf<List<FoundFile>>()
    val bySize = candidates.groupBy { it.length() }.filter { it.value.size > 1 }
    for ((_, files) in bySize) {
      ensureActive()
      val byHash = HashMap<String, MutableList<File>>()
      for (f in files) {
        val h = md5(f) ?: continue
        byHash.getOrPut(h) { mutableListOf() }.add(f)
      }
      for ((_, same) in byHash) {
        if (same.size > 1) {
          duplicates.add(
            same.map { FoundFile(it.absolutePath, it.length(), it.lastModified()) }
              .sortedBy { it.lastModified }
          )
        }
      }
    }

    StorageScanResult(
      large = large.sortedByDescending { it.sizeBytes }.take(100),
      apks = apks.sortedByDescending { it.sizeBytes },
      duplicates = duplicates.sortedByDescending { it[0].sizeBytes * (it.size - 1) },
      filesScanned = count
    )
  }

  private fun md5(file: File): String? {
    return try {
      val md = MessageDigest.getInstance("MD5")
      FileInputStream(file).use { input ->
        val buf = ByteArray(1024 * 1024)
        while (true) {
          val n = input.read(buf)
          if (n <= 0) break
          md.update(buf, 0, n)
        }
      }
      md.digest().joinToString("") { "%02x".format(it) }
    } catch (_: Exception) {
      null
    }
  }

  /** Returns (deleted count, freed bytes). */
  suspend fun delete(paths: Collection<String>): Pair<Int, Long> = withContext(Dispatchers.IO) {
    var deleted = 0
    var freed = 0L
    for (p in paths) {
      val f = File(p)
      val size = f.length()
      if (f.exists() && f.isFile && f.delete()) {
        deleted++
        freed += size
      }
    }
    Pair(deleted, freed)
  }
}
