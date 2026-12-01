package com.example.data.local

import kotlinx.coroutines.flow.Flow

class FlipRepository(private val flipDao: FlipDao) {
  val flipAggregates: Flow<FlipAggregateTuple> = flipDao.getFlipAggregates()

  suspend fun saveFlipRecord(record: FlipRecordEntity) {
    flipDao.insertFlipRecord(record)
  }

  suspend fun clearAllFlipRecords() {
    flipDao.clearAllFlipRecords()
  }
}
