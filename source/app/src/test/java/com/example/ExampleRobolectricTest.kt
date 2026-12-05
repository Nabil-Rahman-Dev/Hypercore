package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.core.DeviceInspector
import com.example.core.PerformanceBooster
import com.example.core.SecurityAuditor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("HyperCore", appName)
  }

  @Test
  fun `verify device inspector returns valid telemetry`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val cpu = DeviceInspector.getCpuInfo()
    assertTrue(cpu.coreCount >= 1)
    assertNotNull(cpu.model)

    val ram = DeviceInspector.getRamInfo(context)
    assertTrue(ram.totalBytes >= 0)
    assertTrue(ram.usagePercent in 0..100)

    val storage = DeviceInspector.getStorageInfo()
    assertTrue(storage.totalBytes >= 0)
    assertTrue(storage.usagePercent in 0..100)

    val build = DeviceInspector.getBuildInfo()
    assertNotNull(build.model)
    assertNotNull(build.androidVersion)
  }

  @Test
  fun `verify security auditor functions safely`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val audit = SecurityAuditor.performAudit(context)
    assertTrue(audit.score in 0..100)
    assertNotNull(audit.riskLevel)
    assertTrue(audit.issues.isNotEmpty())
  }

  @Test
  fun `verify performance booster identifies supported and unsupported operations`() {
    val optimizations = PerformanceBooster.getSupportedOptimizations()
    assertTrue(optimizations.isNotEmpty())

    val supported = optimizations.filter { it.isSupported }
    val unsupported = optimizations.filter { !it.isSupported }

    assertTrue(supported.isNotEmpty())
    assertTrue(unsupported.isNotEmpty())
    // Verify unsupported reason is populated
    unsupported.forEach {
      assertNotNull(it.unsupportedReason)
      assertTrue(it.unsupportedReason!!.contains("Not Supported on This Device"))
    }
  }
}
