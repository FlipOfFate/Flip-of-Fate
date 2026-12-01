package com.example.data.local

import androidx.compose.runtime.Immutable
import com.example.BuildConfig
import com.example.billing.SupporterProductIds

const val MAX_CUSTOM_PRESET_SLOTS = 5

enum class AppThemeMode(
  val isSupporterTheme: Boolean = false,
  val includedInKeeperTier: Boolean = false,
  val productId: String? = null,
) {
  NIGHT(isSupporterTheme = false, includedInKeeperTier = false, productId = null),
  DAY(isSupporterTheme = false, includedInKeeperTier = false, productId = null),
  KOI_POND(
    isSupporterTheme = true,
    includedInKeeperTier = true,
    productId = SupporterProductIds.THEME_KOI_POND,
  ),
  BLOOD_ECLIPSE(
    isSupporterTheme = true,
    includedInKeeperTier = true,
    productId = SupporterProductIds.THEME_BLOOD_ECLIPSE,
  ),
}

@Immutable
data class CustomPresetSlot(
  val slotIndex: Int,
  val sideALabel: String = "",
  val sideBLabel: String = "",
) {
  val isEmpty: Boolean
    get() = sideALabel.isBlank() && sideBLabel.isBlank()
}

@Immutable
data class CoinPreferences(
  val sideALabel: String = "Heads",
  val sideBLabel: String = "Tails",
  val themeMode: AppThemeMode = AppThemeMode.NIGHT,
  val pickOfFateEnabled: Boolean = false,
  val coinCount: Int = 1,
  val hapticsEnabled: Boolean = true,
  val hapticsIntensity: Float = 0.7f,
  val soundVolume: Float = 0.5f,
  val isMuted: Boolean = false,
  val isSupporter: Boolean = false,
  val debugUnlockThemes: Boolean = false,
  val purchasedTipIds: Set<String> = emptySet(),
  val customPresets: List<CustomPresetSlot> =
    List(MAX_CUSTOM_PRESET_SLOTS) { CustomPresetSlot(slotIndex = it) },
) {
  val effectiveVolume: Float
    get() = if (isMuted) 0f else soundVolume.coerceIn(0f, 1f)

  val effectiveHapticsIntensity: Float
    get() = if (!hapticsEnabled) 0f else hapticsIntensity.coerceIn(0f, 1f)

  val hasMasterSupporterAccess: Boolean
    get() =
      (SupporterProductIds.MASTER_OF_FATE in purchasedTipIds) ||
        (BuildConfig.DEBUG && debugUnlockThemes)

  val hasKeeperSupporterAccess: Boolean
    get() =
      hasMasterSupporterAccess ||
        (SupporterProductIds.KEEPER_OF_FATE in purchasedTipIds)

  val hasAnySupporterTier: Boolean
    get() =
      isSupporter ||
        (SupporterProductIds.KEEPER_OF_FATE in purchasedTipIds) ||
        (SupporterProductIds.MASTER_OF_FATE in purchasedTipIds)

  fun isThemeUnlocked(mode: AppThemeMode): Boolean {
    if (!mode.isSupporterTheme) return true
    if (hasMasterSupporterAccess) return true
    if (hasKeeperSupporterAccess && mode.includedInKeeperTier) return true
    val themeProductId = mode.productId
    if (themeProductId != null && themeProductId in purchasedTipIds) return true
    return false
  }
}
