package com.example

import com.example.tools.ReportBuilder
import com.example.tools.SpeedTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReportBuilderTest {

  @Test
  fun formatBytes_handlesUnits() {
    assertEquals("500 B", ReportBuilder.formatBytes(500))
    assertEquals("1.0 KB", ReportBuilder.formatBytes(1024))
    assertEquals("1.5 KB", ReportBuilder.formatBytes(1536))
    assertEquals("1.0 GB", ReportBuilder.formatBytes(1024L * 1024 * 1024))
  }

  @Test
  fun wrapLines_splitsLongLinesAndKeepsBlankLines() {
    val lines = ReportBuilder.wrapLines("a".repeat(25) + "\n\nshort", 10)
    assertTrue(lines.all { it.length <= 14 })
    assertTrue(lines.contains(""))
    assertEquals("short", lines.last())
  }

  @Test
  fun speedMath_isCorrect() {
    // 12.5 MB in 1 second = 100 Mbps
    assertEquals(100.0, SpeedTest.mbps(12_500_000L, 1_000_000_000L), 0.001)
    assertEquals(0.0, SpeedTest.mbps(1000L, 0L), 0.0)
  }
}
