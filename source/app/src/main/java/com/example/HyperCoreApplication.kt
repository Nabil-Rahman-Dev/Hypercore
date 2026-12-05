package com.example

import android.app.Application
import com.example.tools.CrashLogger

class HyperCoreApplication : Application() {
  override fun onCreate() {
    super.onCreate()
    CrashLogger.install(this)
  }
}
