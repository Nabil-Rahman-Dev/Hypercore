package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "boost_records")
data class BoostRecordEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val timestamp: Long = System.currentTimeMillis(),
  val ramFreedMb: Long,
  val cacheClearedMb: Float,
  val optimizationsApplied: String,
  val beforeRamPercent: Int,
  val afterRamPercent: Int,
  val deviceTemp: Float
)

@Entity(tableName = "security_scans")
data class SecurityScanEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val timestamp: Long = System.currentTimeMillis(),
  val securityScore: Int,
  val riskLevel: String,
  val issuesCount: Int,
  val detailsSummary: String
)

@Entity(tableName = "benchmark_records")
data class BenchmarkRecordEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val timestamp: Long = System.currentTimeMillis(),
  val singleCoreScore: Int,
  val multiCoreScore: Int,
  val memoryScore: Int,
  val totalScore: Int,
  val durationMs: Long,
  val deviceTemp: Float
)
