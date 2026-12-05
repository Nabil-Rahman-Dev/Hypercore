package com.example.core

import android.content.Context
import com.example.model.BenchmarkResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext

object BenchmarkEngine {

  // Reference times (ms) that map to a score of 1000 points. Faster device -> higher score.
  private const val SINGLE_REF_MS = 600.0
  private const val MULTI_REF_MS = 600.0
  private const val MEMORY_REF_MS = 400.0

  // Results are written here so the JIT/R8 cannot optimise the workloads away.
  @Volatile private var sink: Double = 0.0

  suspend fun runBenchmark(
    context: Context,
    onProgress: (phase: String, progress: Float) -> Unit
  ): BenchmarkResult = withContext(Dispatchers.Default) {
    val tempBefore = DeviceInspector.getThermalInfo(context).temperatureC

    // Warm-up so the first phase is not penalised by JIT compilation.
    runSingleCoreWorkload(60_000)

    onProgress("Executing Single-Core Compute Test...", 0.15f)
    val singleCoreTime = timeMs { runSingleCoreWorkload(SINGLE_LIMIT) }

    onProgress("Executing Multi-Core Parallel Threads...", 0.50f)
    val multiCoreTime = timeMs { runMultiCoreWorkload() }

    onProgress("Testing RAM Buffer Throughput...", 0.80f)
    val memoryTime = timeMs { runMemoryWorkload() }

    onProgress("Compiling Performance Index...", 1.0f)

    val singleScore = score(SINGLE_REF_MS, singleCoreTime)
    val multiScore = score(MULTI_REF_MS, multiCoreTime)
    val memScore = score(MEMORY_REF_MS, memoryTime)

    val tempAfter = DeviceInspector.getThermalInfo(context).temperatureC
    val peak = maxOf(tempBefore, tempAfter)

    BenchmarkResult(
      singleCoreScore = singleScore,
      multiCoreScore = multiScore,
      memoryScore = memScore,
      totalScore = singleScore + multiScore + memScore,
      durationMs = (singleCoreTime + multiCoreTime + memoryTime).toLong(),
      peakTemp = peak
    )
  }

  private const val SINGLE_LIMIT = 1_200_000

  private inline fun timeMs(block: () -> Unit): Double {
    val start = System.nanoTime()
    block()
    return (System.nanoTime() - start) / 1_000_000.0
  }

  private fun score(refMs: Double, actualMs: Double): Int {
    val safe = actualMs.coerceAtLeast(1.0)
    return (refMs / safe * 1000.0).toInt().coerceAtLeast(1)
  }

  private fun runSingleCoreWorkload(limit: Int) {
    var primesCount = 0
    for (i in 2..limit) {
      var isPrime = true
      val sqrt = Math.sqrt(i.toDouble()).toInt()
      var j = 2
      while (j <= sqrt) {
        if (i % j == 0) {
          isPrime = false
          break
        }
        j++
      }
      if (isPrime) primesCount++
    }
    sink += primesCount
  }

  private suspend fun runMultiCoreWorkload() = coroutineScope {
    val cores = Runtime.getRuntime().availableProcessors().coerceIn(2, 16)
    val tasks = (0 until cores).map { idx ->
      async(Dispatchers.Default) {
        var acc = 1.0 + idx
        for (i in 1..100_000_000) {
          acc = acc * 1.0000001 + 0.0000001
        }
        acc
      }
    }
    sink += tasks.awaitAll().sum()
  }

  private fun runMemoryWorkload() {
    val size = 4_000_000 // 16 MB
    val arr = IntArray(size)
    var sum = 0L
    for (pass in 0 until 6) {
      for (i in 0 until size) {
        arr[i] = i * 3 + pass
      }
      for (i in 0 until size step 3) {
        sum += arr[i]
      }
    }
    sink += sum.toDouble()
  }
}
