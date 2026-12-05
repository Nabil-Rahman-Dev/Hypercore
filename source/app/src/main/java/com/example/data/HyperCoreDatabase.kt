package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.dao.HyperCoreDao
import com.example.data.entity.BenchmarkRecordEntity
import com.example.data.entity.BoostRecordEntity
import com.example.data.entity.SecurityScanEntity

@Database(
  entities = [
    BoostRecordEntity::class,
    SecurityScanEntity::class,
    BenchmarkRecordEntity::class
  ],
  version = 2,
  exportSchema = false
)
abstract class HyperCoreDatabase : RoomDatabase() {
  abstract fun hyperCoreDao(): HyperCoreDao

  companion object {
    @Volatile
    private var INSTANCE: HyperCoreDatabase? = null

    fun getDatabase(context: Context): HyperCoreDatabase {
      return INSTANCE ?: synchronized(this) {
        val instance = Room.databaseBuilder(
          context.applicationContext,
          HyperCoreDatabase::class.java,
          "hypercore_database"
        ).fallbackToDestructiveMigration().build()
        INSTANCE = instance
        instance
      }
    }
  }
}
