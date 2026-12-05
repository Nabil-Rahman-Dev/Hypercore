package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.entity.BenchmarkRecordEntity
import com.example.data.entity.BoostRecordEntity
import com.example.data.entity.SecurityScanEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HyperCoreDao {

  // Boost Records
  @Query("SELECT * FROM boost_records ORDER BY timestamp DESC")
  fun getAllBoostRecords(): Flow<List<BoostRecordEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertBoostRecord(record: BoostRecordEntity)

  @Query("DELETE FROM boost_records WHERE id NOT IN (SELECT id FROM boost_records ORDER BY timestamp DESC LIMIT 100)")
  suspend fun trimBoostRecords()

  @Query("DELETE FROM boost_records")
  suspend fun clearBoostRecords()

  // Security Scans
  @Query("SELECT * FROM security_scans ORDER BY timestamp DESC")
  fun getAllSecurityScans(): Flow<List<SecurityScanEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSecurityScan(scan: SecurityScanEntity)

  @Query("DELETE FROM security_scans WHERE id NOT IN (SELECT id FROM security_scans ORDER BY timestamp DESC LIMIT 100)")
  suspend fun trimSecurityScans()

  @Query("DELETE FROM security_scans")
  suspend fun clearSecurityScans()

  // Benchmark Records
  @Query("SELECT * FROM benchmark_records ORDER BY timestamp DESC")
  fun getAllBenchmarkRecords(): Flow<List<BenchmarkRecordEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertBenchmarkRecord(record: BenchmarkRecordEntity)

  @Query("DELETE FROM benchmark_records WHERE id NOT IN (SELECT id FROM benchmark_records ORDER BY timestamp DESC LIMIT 100)")
  suspend fun trimBenchmarkRecords()

  @Query("DELETE FROM benchmark_records")
  suspend fun clearBenchmarkRecords()
}
