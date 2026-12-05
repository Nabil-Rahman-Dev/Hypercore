package com.example.data

import com.example.data.dao.HyperCoreDao
import com.example.data.entity.BenchmarkRecordEntity
import com.example.data.entity.BoostRecordEntity
import com.example.data.entity.SecurityScanEntity
import kotlinx.coroutines.flow.Flow

class HyperCoreRepository(private val dao: HyperCoreDao) {

  val boostRecords: Flow<List<BoostRecordEntity>> = dao.getAllBoostRecords()
  val securityScans: Flow<List<SecurityScanEntity>> = dao.getAllSecurityScans()
  val benchmarkRecords: Flow<List<BenchmarkRecordEntity>> = dao.getAllBenchmarkRecords()

  suspend fun saveBoost(record: BoostRecordEntity) {
    dao.insertBoostRecord(record)
    dao.trimBoostRecords()
  }
  suspend fun clearBoosts() = dao.clearBoostRecords()

  suspend fun saveSecurityScan(scan: SecurityScanEntity) {
    dao.insertSecurityScan(scan)
    dao.trimSecurityScans()
  }
  suspend fun clearSecurityScans() = dao.clearSecurityScans()

  suspend fun saveBenchmark(benchmark: BenchmarkRecordEntity) {
    dao.insertBenchmarkRecord(benchmark)
    dao.trimBenchmarkRecords()
  }
  suspend fun clearBenchmarks() = dao.clearBenchmarkRecords()
}
