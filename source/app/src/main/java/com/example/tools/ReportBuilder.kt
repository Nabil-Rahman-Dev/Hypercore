package com.example.tools

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.model.BatteryInfo
import com.example.model.BenchmarkResult
import com.example.model.BuildInfo
import com.example.model.CpuInfo
import com.example.model.DisplayInfo
import com.example.model.GpuInfo
import com.example.model.RamInfo
import com.example.model.SecurityAudit
import com.example.model.StorageInfo
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReportBuilder {

  fun formatBytes(bytes: Long): String {
    if (bytes < 1024) return "$bytes B"
    val units = arrayOf("KB", "MB", "GB", "TB")
    var value = bytes.toDouble()
    var idx = -1
    while (value >= 1024 && idx < units.lastIndex) {
      value /= 1024
      idx++
    }
    return String.format(Locale.US, "%.1f %s", value, units[idx])
  }

  fun wrapLines(text: String, width: Int): List<String> {
    val out = mutableListOf<String>()
    for (raw in text.split("\n")) {
      var line = raw
      if (line.isEmpty()) {
        out.add("")
        continue
      }
      while (line.length > width) {
        out.add(line.substring(0, width))
        line = "    " + line.substring(width)
      }
      out.add(line)
    }
    return out
  }

  fun buildText(
    build: BuildInfo,
    cpu: CpuInfo,
    gpu: GpuInfo,
    ram: RamInfo,
    storage: StorageInfo,
    display: DisplayInfo,
    battery: BatteryInfo,
    audit: SecurityAudit?,
    bench: BenchmarkResult?
  ): String {
    val sb = StringBuilder()
    val time = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
    sb.appendLine("HYPERCORE DEVICE REPORT")
    sb.appendLine("Generated: $time")
    sb.appendLine("========================================")
    sb.appendLine("DEVICE")
    sb.appendLine("  ${build.manufacturer} ${build.model} (${build.device})")
    sb.appendLine("  Android ${build.androidVersion} (API ${build.apiLevel})")
    sb.appendLine("  Security patch: ${build.securityPatch}")
    sb.appendLine("  Build: ${build.buildId}")
    sb.appendLine()
    sb.appendLine("PROCESSOR")
    sb.appendLine("  ${cpu.model} | ${cpu.coreCount} cores | ${cpu.architecture}")
    sb.appendLine("  Max frequency: ${if (cpu.maxFreqKhz > 0) "${cpu.maxFreqKhz / 1000} MHz" else "N/A"}")
    sb.appendLine("GPU: ${gpu.renderer} (${gpu.version})")
    sb.appendLine()
    sb.appendLine("MEMORY & STORAGE")
    sb.appendLine("  RAM: ${formatBytes(ram.usedBytes)} / ${formatBytes(ram.totalBytes)} (${ram.usagePercent}%)")
    sb.appendLine("  Storage: ${formatBytes(storage.usedBytes)} / ${formatBytes(storage.totalBytes)} (${storage.usagePercent}%)")
    sb.appendLine()
    sb.appendLine("DISPLAY")
    sb.appendLine("  ${display.resolution} @ ${display.refreshRate.toInt()} Hz, ${display.densityDpi} dpi, HDR: ${if (display.isHdrSupported) "yes" else "no"}")
    sb.appendLine()
    sb.appendLine("BATTERY")
    sb.appendLine("  ${battery.level}% | ${battery.status} | health: ${battery.health} | ${battery.temperatureC}°C | ${battery.voltageMv} mV")
    if (audit != null) {
      sb.appendLine()
      sb.appendLine("SECURITY")
      sb.appendLine("  Score: ${audit.score}/100 (${audit.riskLevel})")
      sb.appendLine("  Screen lock: ${if (audit.screenLockSecure) "yes" else "no"} | Encryption: ${if (audit.deviceEncrypted) "yes" else "no"}")
      sb.appendLine("  Apps audited: ${audit.appsAuditedCount} | High-risk: ${audit.highRiskAppsCount}")
      audit.issues.forEach { sb.appendLine("  - [${it.severity}] ${it.title}") }
    }
    if (bench != null) {
      sb.appendLine()
      sb.appendLine("BENCHMARK")
      sb.appendLine("  Single-core: ${bench.singleCoreScore} | Multi-core: ${bench.multiCoreScore} | Memory: ${bench.memoryScore}")
      sb.appendLine("  Total: ${bench.totalScore} | Duration: ${bench.durationMs} ms | Peak temp: ${bench.peakTemp}°C")
    }
    return sb.toString()
  }

  fun createPdf(context: Context, text: String): File {
    val doc = PdfDocument()
    val paint = Paint().apply {
      textSize = 10f
      typeface = Typeface.MONOSPACE
      isAntiAlias = true
    }
    val pageW = 595
    val pageH = 842
    val margin = 36f
    val lineH = 14f
    val lines = wrapLines(text, 82)

    var pageNo = 1
    var page = doc.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNo).create())
    var y = margin + lineH
    for (line in lines) {
      if (y > pageH - margin) {
        doc.finishPage(page)
        pageNo++
        page = doc.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNo).create())
        y = margin + lineH
      }
      page.canvas.drawText(line, margin, y, paint)
      y += lineH
    }
    doc.finishPage(page)

    val dir = File(context.cacheDir, "reports").apply { mkdirs() }
    val file = File(dir, "hypercore_report.pdf")
    FileOutputStream(file).use { doc.writeTo(it) }
    doc.close()
    return file
  }

  fun shareText(context: Context, text: String) {
    val send = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_SUBJECT, "HyperCore Device Report")
      putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(send, "Share report").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
  }

  fun sharePdf(context: Context, file: File) {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val send = Intent(Intent.ACTION_SEND).apply {
      type = "application/pdf"
      putExtra(Intent.EXTRA_STREAM, uri)
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(send, "Share PDF").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
  }
}
