package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.CoinPreferencesRepository
import com.example.data.local.FlipOfFateDatabase
import com.example.data.local.FlipRecordEntity
import com.example.data.local.FlipRepository
import com.example.ui.FlipOfFateViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  private lateinit var context: Context
  private lateinit var db: FlipOfFateDatabase

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    db = Room.inMemoryDatabaseBuilder(context, FlipOfFateDatabase::class.java).allowMainThreadQueries().build()
  }

  @After
  fun tearDown() {
    db.close()
  }

  @Test
  fun `read string from context`() {
    val appName = context.getString(R.string.app_name)
    assertEquals("Flip of Fate", appName)
  }

  @Test
  fun `sql aggregates compute accurate totals without loading full rows`() = runBlocking {
    val dao = db.flipDao()
    val empty = dao.getFlipAggregates().first()
    assertEquals(0, empty.totalSessions)
    assertEquals(0, empty.totalCoinsFlipped)
    assertEquals(0, empty.totalSideA)
    assertEquals(0, empty.totalSideB)

    dao.insertFlipRecord(FlipRecordEntity(coinCount = 3, sideACount = 2, sideBCount = 1))
    dao.insertFlipRecord(FlipRecordEntity(coinCount = 2, sideACount = 0, sideBCount = 2))

    val agg = dao.getFlipAggregates().first()
    assertEquals(2, agg.totalSessions)
    assertEquals(5, agg.totalCoinsFlipped)
    assertEquals(2, agg.totalSideA)
    assertEquals(3, agg.totalSideB)

    dao.clearAllFlipRecords()
    val cleared = dao.getFlipAggregates().first()
    assertEquals(0, cleared.totalSessions)
    assertEquals(0, cleared.totalCoinsFlipped)
  }

  @Test
  fun `viewmodel session reset does not alter global stats repository`() = runBlocking {
    val repo = FlipRepository(db.flipDao())
    val prefsRepo = CoinPreferencesRepository(context)
    val vm = FlipOfFateViewModel(prefsRepo, repo)

    repo.saveFlipRecord(FlipRecordEntity(coinCount = 1, sideACount = 1, sideBCount = 0))

    vm.resetSessionStreak()
    assertFalse(vm.sessionStreak.value.hasAnyFlips)
    val agg = repo.flipAggregates.first()
    assertTrue(agg.totalSessions == 1)
    assertEquals(1, agg.totalSideA)
  }

  @Test
  fun `custom preset slots save clear and survive reset to defaults`() = runBlocking {
    val prefsRepo = CoinPreferencesRepository(context)
    prefsRepo.updateSideLabels("Pizza", "Sushi")
    prefsRepo.saveCustomPreset(0, "Pizza", "Sushi")
    prefsRepo.saveCustomPreset(4, "Walk", "Run")

    val loaded = prefsRepo.preferencesFlow.first()
    assertEquals(5, loaded.customPresets.size)
    assertEquals("Pizza", loaded.customPresets[0].sideALabel)
    assertEquals("Sushi", loaded.customPresets[0].sideBLabel)
    assertTrue(loaded.customPresets[1].isEmpty)
    assertEquals("Walk", loaded.customPresets[4].sideALabel)
    assertEquals("Run", loaded.customPresets[4].sideBLabel)

    prefsRepo.resetToDefaults()
    val afterReset = prefsRepo.preferencesFlow.first()
    assertEquals("Heads", afterReset.sideALabel)
    assertEquals("Tails", afterReset.sideBLabel)
    assertEquals("Pizza", afterReset.customPresets[0].sideALabel)
    assertEquals("Walk", afterReset.customPresets[4].sideALabel)

    prefsRepo.clearCustomPreset(0)
    val afterClear = prefsRepo.preferencesFlow.first()
    assertTrue(afterClear.customPresets[0].isEmpty)
    assertFalse(afterClear.customPresets[4].isEmpty)
  }

  @Test
  fun `theme mode switches to day and resets back to night`() = runBlocking {
    val prefsRepo = CoinPreferencesRepository(context)
    val initial = prefsRepo.preferencesFlow.first()
    assertEquals(com.example.data.local.AppThemeMode.NIGHT, initial.themeMode)

    prefsRepo.updateThemeMode(com.example.data.local.AppThemeMode.DAY)
    val afterDay = prefsRepo.preferencesFlow.first()
    assertEquals(com.example.data.local.AppThemeMode.DAY, afterDay.themeMode)

    prefsRepo.resetToDefaults()
    val afterReset = prefsRepo.preferencesFlow.first()
    assertEquals(com.example.data.local.AppThemeMode.NIGHT, afterReset.themeMode)
  }

  @Test
  fun `best streaks track highest consecutive runs per side and reset on clear`() = runBlocking {
    val prefsRepo = CoinPreferencesRepository(context)
    val initial = prefsRepo.bestStreaksFlow.first()
    assertEquals(0, initial.sideA)
    assertEquals(0, initial.sideB)

    // 3 consecutive Side A flips, then 2 Side B, then tie, then 1 Side A
    repeat(3) { prefsRepo.recordStreakOutcome(com.example.data.local.CoinSide.A) }
    repeat(2) { prefsRepo.recordStreakOutcome(com.example.data.local.CoinSide.B) }
    prefsRepo.recordStreakOutcome(null)
    prefsRepo.recordStreakOutcome(com.example.data.local.CoinSide.A)

    val streaks = prefsRepo.bestStreaksFlow.first()
    assertEquals(3, streaks.sideA)
    assertEquals(2, streaks.sideB)

    // Resetting customization preferences must preserve best streaks
    prefsRepo.resetToDefaults()
    val afterPrefReset = prefsRepo.bestStreaksFlow.first()
    assertEquals(3, afterPrefReset.sideA)
    assertEquals(2, afterPrefReset.sideB)

    // Resetting stats clears best streaks
    prefsRepo.resetBestStreaks()
    val cleared = prefsRepo.bestStreaksFlow.first()
    assertEquals(0, cleared.sideA)
    assertEquals(0, cleared.sideB)
  }

  @org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
  @Test
  fun `widget coin renderer draws distinct faces matching sun and moon coins`() {
    val yellowSun =
      com.example.widget.CoinWidgetBitmapRenderer.renderCoin(
        themeMode = com.example.data.local.AppThemeMode.DAY,
        angleDeg = 0f,
      )
    val orangeSun =
      com.example.widget.CoinWidgetBitmapRenderer.renderCoin(
        themeMode = com.example.data.local.AppThemeMode.DAY,
        angleDeg = 180f,
      )
    val lightMoon =
      com.example.widget.CoinWidgetBitmapRenderer.renderCoin(
        themeMode = com.example.data.local.AppThemeMode.NIGHT,
        angleDeg = 0f,
      )
    val darkMoon =
      com.example.widget.CoinWidgetBitmapRenderer.renderCoin(
        themeMode = com.example.data.local.AppThemeMode.NIGHT,
        angleDeg = 180f,
      )

    assertEquals(260, yellowSun.width)
    assertEquals(260, yellowSun.height)
    assertTrue(yellowSun.getPixel(130, 130) != orangeSun.getPixel(130, 130))
    assertTrue(lightMoon.getPixel(130, 130) != darkMoon.getPixel(130, 130))
    assertTrue(yellowSun.getPixel(130, 130) != lightMoon.getPixel(130, 130))

    val midFlip =
      com.example.widget.CoinWidgetBitmapRenderer.renderCoin(
        themeMode = com.example.data.local.AppThemeMode.NIGHT,
        angleDeg = 60f,
        arcProgress = 0.25f,
      )
    assertEquals(260, midFlip.width)
    assertEquals(260, midFlip.height)
  }
}
