package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.compose.runtime.Immutable
import com.example.BuildConfig
import com.example.billing.SupporterProductIds
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

private val Context.coinPreferencesDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "flip_of_fate_preferences")

@Immutable
data class BestStreaks(
  val sideA: Int = 0,
  val sideB: Int = 0,
)

class CoinPreferencesRepository(private val context: Context) {

  private object Keys {
    val SIDE_A_LABEL = stringPreferencesKey("side_a_label")
    val SIDE_B_LABEL = stringPreferencesKey("side_b_label")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val PICK_OF_FATE_ENABLED = booleanPreferencesKey("pick_of_fate_enabled")
    val COIN_COUNT = intPreferencesKey("coin_count")
    val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
    val HAPTICS_INTENSITY = floatPreferencesKey("haptics_intensity")
    val SOUND_VOLUME = floatPreferencesKey("sound_volume")
    val IS_MUTED = booleanPreferencesKey("is_muted")
    val IS_SUPPORTER = booleanPreferencesKey("is_supporter")
    val DEBUG_UNLOCK_THEMES = booleanPreferencesKey("debug_unlock_themes")
    val PURCHASED_TIP_IDS = stringSetPreferencesKey("purchased_tip_ids")

    val CUSTOM_PRESET_A =
      List(MAX_CUSTOM_PRESET_SLOTS) { idx -> stringPreferencesKey("custom_preset_a_$idx") }
    val CUSTOM_PRESET_B =
      List(MAX_CUSTOM_PRESET_SLOTS) { idx -> stringPreferencesKey("custom_preset_b_$idx") }

    val ACTIVE_STREAK_SIDE = stringPreferencesKey("active_streak_side")
    val ACTIVE_STREAK_COUNT = intPreferencesKey("active_streak_count")
    val BEST_SIDE_A_STREAK = intPreferencesKey("best_side_a_streak")
    val BEST_SIDE_B_STREAK = intPreferencesKey("best_side_b_streak")
  }

  private val defaults = CoinPreferences()

  val preferencesFlow: Flow<CoinPreferences> =
    context.coinPreferencesDataStore.data.map { prefs ->
      val slots =
        List(MAX_CUSTOM_PRESET_SLOTS) { idx ->
          CustomPresetSlot(
            slotIndex = idx,
            sideALabel = prefs[Keys.CUSTOM_PRESET_A[idx]] ?: "",
            sideBLabel = prefs[Keys.CUSTOM_PRESET_B[idx]] ?: "",
          )
        }
      val purchasedTipIds = prefs[Keys.PURCHASED_TIP_IDS] ?: emptySet()
      val hasTipTier = purchasedTipIds.any { it in SupporterProductIds.TIP_TIERS }
      val isSupporter = (prefs[Keys.IS_SUPPORTER] == true) || hasTipTier
      val debugUnlockThemes = BuildConfig.DEBUG && (prefs[Keys.DEBUG_UNLOCK_THEMES] == true)
      val savedThemeName = prefs[Keys.THEME_MODE]
      val parsedTheme =
        AppThemeMode.entries.firstOrNull { it.name == savedThemeName } ?: AppThemeMode.NIGHT
      val rawPrefs =
        CoinPreferences(
          sideALabel = prefs[Keys.SIDE_A_LABEL] ?: defaults.sideALabel,
          sideBLabel = prefs[Keys.SIDE_B_LABEL] ?: defaults.sideBLabel,
          themeMode = parsedTheme,
          pickOfFateEnabled = prefs[Keys.PICK_OF_FATE_ENABLED] ?: defaults.pickOfFateEnabled,
          coinCount = (prefs[Keys.COIN_COUNT] ?: defaults.coinCount).coerceIn(1, 10),
          hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: defaults.hapticsEnabled,
          hapticsIntensity = (prefs[Keys.HAPTICS_INTENSITY] ?: defaults.hapticsIntensity).coerceIn(0f, 1f),
          soundVolume = (prefs[Keys.SOUND_VOLUME] ?: defaults.soundVolume).coerceIn(0f, 1f),
          isMuted = prefs[Keys.IS_MUTED] ?: defaults.isMuted,
          isSupporter = isSupporter,
          debugUnlockThemes = debugUnlockThemes,
          purchasedTipIds = purchasedTipIds,
          customPresets = slots,
        )
      if (rawPrefs.isThemeUnlocked(parsedTheme)) {
        rawPrefs
      } else {
        rawPrefs.copy(themeMode = AppThemeMode.NIGHT)
      }
    }

  val bestStreaksFlow: Flow<BestStreaks> =
    context.coinPreferencesDataStore.data
      .map { prefs ->
        BestStreaks(
          sideA = (prefs[Keys.BEST_SIDE_A_STREAK] ?: 0).coerceAtLeast(0),
          sideB = (prefs[Keys.BEST_SIDE_B_STREAK] ?: 0).coerceAtLeast(0),
        )
      }
      .distinctUntilChanged()

  suspend fun updateSideLabels(sideA: String, sideB: String) {
    context.coinPreferencesDataStore.edit { prefs ->
      prefs[Keys.SIDE_A_LABEL] = sideA.take(40)
      prefs[Keys.SIDE_B_LABEL] = sideB.take(40)
    }
  }

  suspend fun saveCustomPreset(slotIndex: Int, sideA: String, sideB: String) {
    if (slotIndex !in 0 until MAX_CUSTOM_PRESET_SLOTS) return
    val cleanA = sideA.trim().take(40)
    val cleanB = sideB.trim().take(40)
    if (cleanA.isEmpty() && cleanB.isEmpty()) return
    context.coinPreferencesDataStore.edit { prefs ->
      prefs[Keys.CUSTOM_PRESET_A[slotIndex]] = cleanA
      prefs[Keys.CUSTOM_PRESET_B[slotIndex]] = cleanB
    }
  }

  suspend fun clearCustomPreset(slotIndex: Int) {
    if (slotIndex !in 0 until MAX_CUSTOM_PRESET_SLOTS) return
    context.coinPreferencesDataStore.edit { prefs ->
      prefs.remove(Keys.CUSTOM_PRESET_A[slotIndex])
      prefs.remove(Keys.CUSTOM_PRESET_B[slotIndex])
    }
  }

  suspend fun updateThemeMode(mode: AppThemeMode) {
    context.coinPreferencesDataStore.edit { prefs ->
      prefs[Keys.THEME_MODE] = mode.name
    }
  }

  suspend fun updatePickOfFateEnabled(enabled: Boolean) {
    context.coinPreferencesDataStore.edit { prefs ->
      prefs[Keys.PICK_OF_FATE_ENABLED] = enabled
    }
  }

  suspend fun recordSupporterUnlock(purchasedProductIds: Set<String>) {
    if (purchasedProductIds.isEmpty()) return
    context.coinPreferencesDataStore.edit { prefs ->
      val existing = prefs[Keys.PURCHASED_TIP_IDS] ?: emptySet()
      val combined = existing + purchasedProductIds
      prefs[Keys.PURCHASED_TIP_IDS] = combined
      if (combined.any { it in SupporterProductIds.TIP_TIERS }) {
        prefs[Keys.IS_SUPPORTER] = true
      }
    }
  }

  suspend fun updateDebugUnlockThemes(enabled: Boolean) {
    if (!BuildConfig.DEBUG) return
    context.coinPreferencesDataStore.edit { prefs ->
      prefs[Keys.DEBUG_UNLOCK_THEMES] = enabled
      if (!enabled) {
        val purchasedTipIds = prefs[Keys.PURCHASED_TIP_IDS] ?: emptySet()
        val hasTipTier = purchasedTipIds.any { it in SupporterProductIds.TIP_TIERS }
        val isSupporter = (prefs[Keys.IS_SUPPORTER] == true) || hasTipTier
        val currentTheme =
          AppThemeMode.entries.firstOrNull { it.name == prefs[Keys.THEME_MODE] }
            ?: AppThemeMode.NIGHT
        val withoutDebug =
          CoinPreferences(
            isSupporter = isSupporter,
            debugUnlockThemes = false,
            purchasedTipIds = purchasedTipIds,
          )
        if (!withoutDebug.isThemeUnlocked(currentTheme)) {
          prefs[Keys.THEME_MODE] = AppThemeMode.NIGHT.name
        }
      }
    }
  }

  suspend fun updateCoinCount(count: Int) {
    context.coinPreferencesDataStore.edit { prefs ->
      prefs[Keys.COIN_COUNT] = count.coerceIn(1, 10)
    }
  }

  suspend fun updateHapticsEnabled(enabled: Boolean) {
    context.coinPreferencesDataStore.edit { prefs -> prefs[Keys.HAPTICS_ENABLED] = enabled }
  }

  suspend fun updateHapticsIntensity(intensity: Float) {
    val clamped = intensity.coerceIn(0f, 1f)
    context.coinPreferencesDataStore.edit { prefs ->
      prefs[Keys.HAPTICS_INTENSITY] = clamped
      if (clamped > 0f && (prefs[Keys.HAPTICS_ENABLED] == false)) {
        prefs[Keys.HAPTICS_ENABLED] = true
      }
    }
  }

  suspend fun updateSoundVolume(volume: Float) {
    val clamped = volume.coerceIn(0f, 1f)
    context.coinPreferencesDataStore.edit { prefs ->
      prefs[Keys.SOUND_VOLUME] = clamped
      if (clamped > 0f && (prefs[Keys.IS_MUTED] == true)) {
        prefs[Keys.IS_MUTED] = false
      }
    }
  }

  suspend fun updateMuted(muted: Boolean) {
    context.coinPreferencesDataStore.edit { prefs -> prefs[Keys.IS_MUTED] = muted }
  }

  suspend fun resetToDefaults() {
    context.coinPreferencesDataStore.edit { prefs ->
      prefs.remove(Keys.SIDE_A_LABEL)
      prefs.remove(Keys.SIDE_B_LABEL)
      prefs.remove(Keys.THEME_MODE)
      prefs.remove(Keys.PICK_OF_FATE_ENABLED)
      prefs.remove(Keys.COIN_COUNT)
      prefs.remove(Keys.HAPTICS_ENABLED)
      prefs.remove(Keys.HAPTICS_INTENSITY)
      prefs.remove(Keys.SOUND_VOLUME)
      prefs.remove(Keys.IS_MUTED)
    }
  }

  suspend fun recordStreakOutcome(dominantSide: CoinSide?) {
    context.coinPreferencesDataStore.edit { prefs ->
      when (dominantSide) {
        null -> {
          prefs.remove(Keys.ACTIVE_STREAK_SIDE)
          prefs[Keys.ACTIVE_STREAK_COUNT] = 0
        }
        CoinSide.A -> {
          val nextCount =
            if (prefs[Keys.ACTIVE_STREAK_SIDE] == CoinSide.A.name) {
              (prefs[Keys.ACTIVE_STREAK_COUNT] ?: 0) + 1
            } else {
              1
            }
          prefs[Keys.ACTIVE_STREAK_SIDE] = CoinSide.A.name
          prefs[Keys.ACTIVE_STREAK_COUNT] = nextCount
          val currentBest = prefs[Keys.BEST_SIDE_A_STREAK] ?: 0
          if (nextCount > currentBest) {
            prefs[Keys.BEST_SIDE_A_STREAK] = nextCount
          }
        }
        CoinSide.B -> {
          val nextCount =
            if (prefs[Keys.ACTIVE_STREAK_SIDE] == CoinSide.B.name) {
              (prefs[Keys.ACTIVE_STREAK_COUNT] ?: 0) + 1
            } else {
              1
            }
          prefs[Keys.ACTIVE_STREAK_SIDE] = CoinSide.B.name
          prefs[Keys.ACTIVE_STREAK_COUNT] = nextCount
          val currentBest = prefs[Keys.BEST_SIDE_B_STREAK] ?: 0
          if (nextCount > currentBest) {
            prefs[Keys.BEST_SIDE_B_STREAK] = nextCount
          }
        }
      }
    }
  }

  suspend fun resetBestStreaks() {
    context.coinPreferencesDataStore.edit { prefs ->
      prefs.remove(Keys.ACTIVE_STREAK_SIDE)
      prefs.remove(Keys.ACTIVE_STREAK_COUNT)
      prefs.remove(Keys.BEST_SIDE_A_STREAK)
      prefs.remove(Keys.BEST_SIDE_B_STREAK)
    }
  }
}
