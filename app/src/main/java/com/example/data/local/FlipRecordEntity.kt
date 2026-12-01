package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class CoinSide {
  A,
  B,
}

@Entity(tableName = "flip_records")
data class FlipRecordEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val coinCount: Int,
  val sideACount: Int,
  val sideBCount: Int,
)
