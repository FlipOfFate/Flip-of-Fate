package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

data class FlipAggregateTuple(
  val totalSessions: Int = 0,
  val totalCoinsFlipped: Int = 0,
  val totalSideA: Int = 0,
  val totalSideB: Int = 0,
)

@Dao
interface FlipDao {
  @Query(
    "SELECT COUNT(*) AS totalSessions, " +
      "COALESCE(SUM(coinCount), 0) AS totalCoinsFlipped, " +
      "COALESCE(SUM(sideACount), 0) AS totalSideA, " +
      "COALESCE(SUM(sideBCount), 0) AS totalSideB " +
      "FROM flip_records",
  )
  fun getFlipAggregates(): Flow<FlipAggregateTuple>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertFlipRecord(record: FlipRecordEntity)

  @Query("DELETE FROM flip_records")
  suspend fun clearAllFlipRecords()
}
