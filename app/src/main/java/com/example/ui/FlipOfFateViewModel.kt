package com.example.ui

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppThemeMode
import com.example.data.local.BestStreaks
import com.example.data.local.CoinPreferences
import com.example.data.local.CoinPreferencesRepository
import com.example.data.local.CoinSide
import com.example.data.local.FlipAggregateTuple
import com.example.data.local.FlipRecordEntity
import com.example.data.local.FlipRepository
import kotlin.random.Random
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class FlipStageState(
  val isFlipping: Boolean = false,
  val flipBatchId: Long = 0L,
  val currentOutcomes: List<CoinSide> = listOf(CoinSide.A),
  val hasFlippedInSession: Boolean = false,
)

@Immutable
data class SessionStreakState(
  val sideACount: Int = 0,
  val sideBCount: Int = 0,
  val streakCount: Int = 0,
  val streakSide: CoinSide? = null,
) {
  val hasAnyFlips: Boolean
    get() = sideACount > 0 || sideBCount > 0
}

@Immutable
data class FlipStatistics(
  val totalSessions: Int = 0,
  val totalCoinsFlipped: Int = 0,
  val totalSideA: Int = 0,
  val totalSideB: Int = 0,
  val sideAPercent: Float = 50f,
  val sideBPercent: Float = 50f,
  val bestSideAStreak: Int = 0,
  val bestSideBStreak: Int = 0,
)

@Immutable
data class DashboardUiState(
  val totalRecordCount: Int = 0,
  val stats: FlipStatistics = FlipStatistics(),
)

private data class LivePrefOverrides(
  val sideALabel: String? = null,
  val sideBLabel: String? = null,
  val themeMode: AppThemeMode? = null,
  val pickOfFateEnabled: Boolean? = null,
  val hapticsEnabled: Boolean? = null,
  val hapticsIntensity: Float? = null,
  val soundVolume: Float? = null,
  val isMuted: Boolean? = null,
  val coinCount: Int? = null,
  val debugUnlockThemes: Boolean? = null,
)

class FlipOfFateViewModel(
  private val preferencesRepository: CoinPreferencesRepository,
  private val flipRepository: FlipRepository,
) : ViewModel() {

  private val _liveOverrides = MutableStateFlow(LivePrefOverrides())

  val preferences: StateFlow<CoinPreferences> =
    combine(
        preferencesRepository.preferencesFlow,
        _liveOverrides,
      ) { persisted, live ->
        persisted.copy(
          sideALabel = live.sideALabel ?: persisted.sideALabel,
          sideBLabel = live.sideBLabel ?: persisted.sideBLabel,
          themeMode = live.themeMode ?: persisted.themeMode,
          pickOfFateEnabled = live.pickOfFateEnabled ?: persisted.pickOfFateEnabled,
          hapticsEnabled = live.hapticsEnabled ?: persisted.hapticsEnabled,
          hapticsIntensity = live.hapticsIntensity ?: persisted.hapticsIntensity,
          soundVolume = live.soundVolume ?: persisted.soundVolume,
          isMuted = live.isMuted ?: persisted.isMuted,
          coinCount = live.coinCount ?: persisted.coinCount,
          debugUnlockThemes = live.debugUnlockThemes ?: persisted.debugUnlockThemes,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CoinPreferences(),
      )

  private val _flipStageState = MutableStateFlow(FlipStageState())
  val flipStageState: StateFlow<FlipStageState> = _flipStageState

  private val _sessionStreak = MutableStateFlow(SessionStreakState())
  val sessionStreak: StateFlow<SessionStreakState> = _sessionStreak

  val dashboardUiState: StateFlow<DashboardUiState> =
    combine(
        flipRepository.flipAggregates,
        preferencesRepository.bestStreaksFlow,
      ) { agg, bestStreaks ->
        DashboardUiState(
          totalRecordCount = agg.totalSessions,
          stats = computeStatistics(agg, bestStreaks),
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState(),
      )

  private var flipJob: Job? = null
  private var saveLabelsJob: Job? = null
  private var saveVolumeJob: Job? = null
  private var saveHapticsIntensityJob: Job? = null
  private var saveCoinCountJob: Job? = null

  init {
    viewModelScope.launch {
      val initialPrefs = preferencesRepository.preferencesFlow.first()
      if (initialPrefs.pickOfFateEnabled) {
        val unlockedThemes = AppThemeMode.entries.filter { initialPrefs.isThemeUnlocked(it) }
        if (unlockedThemes.size > 1) {
          val picked = unlockedThemes.random()
          _liveOverrides.update { it.copy(themeMode = picked) }
          preferencesRepository.updateThemeMode(picked)
        }
      }
    }

    viewModelScope.launch {
      preferences
        .map { it.coinCount }
        .distinctUntilChanged()
        .collect { targetCount ->
          _flipStageState.update { state ->
            if (state.isFlipping || state.currentOutcomes.size == targetCount) {
              state
            } else {
              val resized =
                List(targetCount) { idx ->
                  state.currentOutcomes.getOrElse(idx) {
                    if (idx % 2 == 0) CoinSide.A else CoinSide.B
                  }
                }
              state.copy(currentOutcomes = resized)
            }
          }
        }
    }
  }

  fun flipCoins() {
    if (_flipStageState.value.isFlipping) return

    val count = preferences.value.coinCount.coerceIn(1, 10)
    val outcomes = List(count) { if (Random.nextBoolean()) CoinSide.A else CoinSide.B }
    val nextBatchId = _flipStageState.value.flipBatchId + 1L

    flipJob?.cancel()
    flipJob =
      viewModelScope.launch {
        _flipStageState.update {
          it.copy(
            isFlipping = true,
            flipBatchId = nextBatchId,
            currentOutcomes = outcomes,
          )
        }

        delay(1050L)

        var sideACount = 0
        for (side in outcomes) {
          if (side == CoinSide.A) sideACount++
        }
        val sideBCount = outcomes.size - sideACount

        // Update session-only counter & streak tracker (independent of global stats)
        val dominantSide: CoinSide? =
          when {
            sideACount > sideBCount -> CoinSide.A
            sideBCount > sideACount -> CoinSide.B
            else -> null
          }
        _sessionStreak.update { current ->
          val nextA = current.sideACount + sideACount
          val nextB = current.sideBCount + sideBCount
          when (dominantSide) {
            null ->
              current.copy(
                sideACount = nextA,
                sideBCount = nextB,
                streakCount = 0,
                streakSide = null,
              )
            current.streakSide ->
              current.copy(
                sideACount = nextA,
                sideBCount = nextB,
                streakCount = current.streakCount + 1,
              )
            else ->
              SessionStreakState(
                sideACount = nextA,
                sideBCount = nextB,
                streakCount = 1,
                streakSide = dominantSide,
              )
          }
        }

        val record =
          FlipRecordEntity(
            coinCount = count,
            sideACount = sideACount,
            sideBCount = sideBCount,
          )
        flipRepository.saveFlipRecord(record)
        preferencesRepository.recordStreakOutcome(dominantSide)

        _flipStageState.update {
          it.copy(
            isFlipping = false,
            hasFlippedInSession = true,
          )
        }
      }
  }

  fun resetSessionStreak() {
    _sessionStreak.value = SessionStreakState()
  }

  fun updateCoinCount(count: Int) {
    val clamped = count.coerceIn(1, 10)
    _liveOverrides.update { it.copy(coinCount = clamped) }
    saveCoinCountJob?.cancel()
    saveCoinCountJob =
      viewModelScope.launch {
        delay(120L)
        preferencesRepository.updateCoinCount(clamped)
      }
  }

  fun updateSideLabels(sideA: String, sideB: String) {
    val cleanA = sideA.take(40)
    val cleanB = sideB.take(40)
    _liveOverrides.update { it.copy(sideALabel = cleanA, sideBLabel = cleanB) }
    saveLabelsJob?.cancel()
    saveLabelsJob =
      viewModelScope.launch {
        delay(220L)
        preferencesRepository.updateSideLabels(cleanA, cleanB)
      }
  }

  fun saveCustomPreset(slotIndex: Int, sideA: String, sideB: String) {
    viewModelScope.launch { preferencesRepository.saveCustomPreset(slotIndex, sideA, sideB) }
  }

  fun clearCustomPreset(slotIndex: Int) {
    viewModelScope.launch { preferencesRepository.clearCustomPreset(slotIndex) }
  }

  fun updateThemeMode(mode: AppThemeMode) {
    if (!preferences.value.isThemeUnlocked(mode)) return
    _liveOverrides.update { it.copy(themeMode = mode) }
    viewModelScope.launch { preferencesRepository.updateThemeMode(mode) }
  }

  fun updatePickOfFateEnabled(enabled: Boolean) {
    _liveOverrides.update { it.copy(pickOfFateEnabled = enabled) }
    viewModelScope.launch { preferencesRepository.updatePickOfFateEnabled(enabled) }
  }

  fun updateDebugUnlockThemes(enabled: Boolean) {
    _liveOverrides.update { current ->
      val currentTheme = current.themeMode ?: preferences.value.themeMode
      val simulated = preferences.value.copy(debugUnlockThemes = enabled)
      val shouldResetTheme = !enabled && !simulated.isThemeUnlocked(currentTheme)
      current.copy(
        debugUnlockThemes = enabled,
        themeMode = if (shouldResetTheme) AppThemeMode.NIGHT else current.themeMode,
      )
    }
    viewModelScope.launch { preferencesRepository.updateDebugUnlockThemes(enabled) }
  }

  fun updateHapticsEnabled(enabled: Boolean) {
    _liveOverrides.update { it.copy(hapticsEnabled = enabled) }
    viewModelScope.launch { preferencesRepository.updateHapticsEnabled(enabled) }
  }

  fun updateHapticsIntensity(intensity: Float) {
    val clamped = intensity.coerceIn(0f, 1f)
    _liveOverrides.update {
      it.copy(
        hapticsIntensity = clamped,
        hapticsEnabled = if (clamped > 0f) true else it.hapticsEnabled,
      )
    }
    saveHapticsIntensityJob?.cancel()
    saveHapticsIntensityJob =
      viewModelScope.launch {
        delay(140L)
        preferencesRepository.updateHapticsIntensity(clamped)
      }
  }

  fun updateSoundVolume(volume: Float) {
    val clamped = volume.coerceIn(0f, 1f)
    _liveOverrides.update {
      it.copy(
        soundVolume = clamped,
        isMuted = if (clamped > 0f) false else it.isMuted,
      )
    }
    saveVolumeJob?.cancel()
    saveVolumeJob =
      viewModelScope.launch {
        delay(140L)
        preferencesRepository.updateSoundVolume(clamped)
      }
  }

  fun updateMuted(muted: Boolean) {
    _liveOverrides.update { it.copy(isMuted = muted) }
    viewModelScope.launch { preferencesRepository.updateMuted(muted) }
  }

  fun toggleMuted() {
    val nextMuted = !preferences.value.isMuted
    _liveOverrides.update { it.copy(isMuted = nextMuted) }
    viewModelScope.launch { preferencesRepository.updateMuted(nextMuted) }
  }

  fun resetCustomizations() {
    saveLabelsJob?.cancel()
    saveVolumeJob?.cancel()
    saveHapticsIntensityJob?.cancel()
    saveCoinCountJob?.cancel()
    val defaults = CoinPreferences()
    _liveOverrides.value =
      LivePrefOverrides(
        sideALabel = defaults.sideALabel,
        sideBLabel = defaults.sideBLabel,
        themeMode = defaults.themeMode,
        pickOfFateEnabled = defaults.pickOfFateEnabled,
        hapticsEnabled = defaults.hapticsEnabled,
        hapticsIntensity = defaults.hapticsIntensity,
        soundVolume = defaults.soundVolume,
        isMuted = defaults.isMuted,
        coinCount = defaults.coinCount,
      )
    viewModelScope.launch {
      preferencesRepository.resetToDefaults()
      _liveOverrides.value = LivePrefOverrides()
    }
  }

  fun clearHistory() {
    viewModelScope.launch {
      flipRepository.clearAllFlipRecords()
      preferencesRepository.resetBestStreaks()
    }
  }

  private fun computeStatistics(
    agg: FlipAggregateTuple,
    bestStreaks: BestStreaks,
  ): FlipStatistics {
    if (agg.totalSessions == 0) return FlipStatistics()

    val sideAPct =
      if (agg.totalCoinsFlipped > 0) (agg.totalSideA * 100f) / agg.totalCoinsFlipped else 50f
    val sideBPct = if (agg.totalCoinsFlipped > 0) 100f - sideAPct else 50f

    return FlipStatistics(
      totalSessions = agg.totalSessions,
      totalCoinsFlipped = agg.totalCoinsFlipped,
      totalSideA = agg.totalSideA,
      totalSideB = agg.totalSideB,
      sideAPercent = sideAPct,
      sideBPercent = sideBPct,
      bestSideAStreak = bestStreaks.sideA,
      bestSideBStreak = bestStreaks.sideB,
    )
  }
}

class FlipOfFateViewModelFactory(
  private val preferencesRepository: CoinPreferencesRepository,
  private val flipRepository: FlipRepository,
) : ViewModelProvider.Factory {
  @Suppress("UNCHECKED_CAST")
  override fun <T : ViewModel> create(modelClass: Class<T>): T {
    if (modelClass.isAssignableFrom(FlipOfFateViewModel::class.java)) {
      return FlipOfFateViewModel(preferencesRepository, flipRepository) as T
    }
    throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
  }
}
