package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.billing.SupporterBillingUiState
import com.example.data.local.AppThemeMode
import com.example.data.local.CoinPreferences
import com.example.data.local.CoinSide
import com.example.haptics.CoinHapticEngine
import com.example.ui.components.AnimatedFlipCoin
import com.example.ui.components.CoinColorDot
import com.example.ui.components.CustomPresetsBottomSheet
import com.example.ui.components.EclipseBackground
import com.example.ui.components.PondBackground
import com.example.ui.components.SkyscapeBackground
import com.example.ui.components.StarfieldBackground
import com.example.ui.components.SupporterTipJarCard
import com.example.ui.theme.BloodEclipseStageTextColor
import com.example.ui.theme.CrimsonCoronaColor
import com.example.ui.theme.DarkMoonColor
import com.example.ui.theme.DayStageTextColor
import com.example.ui.theme.JadeLotusColor
import com.example.ui.theme.KoiGoldColor
import com.example.ui.theme.KoiPondStageTextColor
import com.example.ui.theme.LightMoonColor
import com.example.ui.theme.NightStageTextColor
import com.example.ui.theme.OrangeSunColor
import com.example.ui.theme.ShadowedMoonColor
import com.example.ui.theme.YellowSunColor
import kotlin.math.roundToInt

private val QuickLabelPresets =
  listOf(
    "Heads" to "Tails",
    "Yes" to "No",
    "Stay" to "Go",
  )

private data class ThemeCardSpec(
  val mode: AppThemeMode,
  val titleRes: Int,
  val subtitleRes: Int,
  val iconRes: Int,
  val swatchA: Color,
  val swatchB: Color,
  val backdropPreview: Color,
  val testTag: String,
)

private val ThemeCardSpecs =
  listOf(
    ThemeCardSpec(
      mode = AppThemeMode.NIGHT,
      titleRes = R.string.theme_night_title,
      subtitleRes = R.string.theme_night_subtitle,
      iconRes = R.drawable.ic_nights_stay,
      swatchA = LightMoonColor,
      swatchB = DarkMoonColor,
      backdropPreview = Color(0xFF0A1224),
      testTag = "theme_night_card",
    ),
    ThemeCardSpec(
      mode = AppThemeMode.DAY,
      titleRes = R.string.theme_day_title,
      subtitleRes = R.string.theme_day_subtitle,
      iconRes = R.drawable.ic_wb_sunny,
      swatchA = YellowSunColor,
      swatchB = OrangeSunColor,
      backdropPreview = Color(0xFF8FD0FC),
      testTag = "theme_day_card",
    ),
    ThemeCardSpec(
      mode = AppThemeMode.KOI_POND,
      titleRes = R.string.theme_koi_pond_title,
      subtitleRes = R.string.theme_koi_pond_subtitle,
      iconRes = R.drawable.ic_lotus,
      swatchA = JadeLotusColor,
      swatchB = KoiGoldColor,
      backdropPreview = Color(0xFF062A25),
      testTag = "theme_koi_pond_card",
    ),
    ThemeCardSpec(
      mode = AppThemeMode.BLOOD_ECLIPSE,
      titleRes = R.string.theme_blood_eclipse_title,
      subtitleRes = R.string.theme_blood_eclipse_subtitle,
      iconRes = R.drawable.ic_blood_eclipse,
      swatchA = CrimsonCoronaColor,
      swatchB = ShadowedMoonColor,
      backdropPreview = Color(0xFF0D070C),
      testTag = "theme_blood_eclipse_card",
    ),
  )

@Composable
fun CustomizeScreen(
  preferences: CoinPreferences,
  billingUiState: SupporterBillingUiState = SupporterBillingUiState(),
  onUpdateLabels: (String, String) -> Unit,
  onSaveCustomPreset: (Int, String, String) -> Unit,
  onClearCustomPreset: (Int) -> Unit,
  onUpdateThemeMode: (AppThemeMode) -> Unit,
  onUpdatePickOfFate: (Boolean) -> Unit = {},
  onUpdateDebugUnlockThemes: (Boolean) -> Unit = {},
  onUpdateHaptics: (Boolean) -> Unit,
  onUpdateHapticsIntensity: (Float) -> Unit,
  onUpdateSoundVolume: (Float) -> Unit,
  onUpdateMuted: (Boolean) -> Unit,
  onSelectTipTier: (String) -> Unit = {},
  onRestorePurchases: () -> Unit = {},
  onResetDefaults: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val haptic = LocalHapticFeedback.current
  val latestHapticsIntensity by rememberUpdatedState(preferences.effectiveHapticsIntensity)
  var previewSide by remember { mutableStateOf(CoinSide.A) }
  var previewBatchId by remember { mutableLongStateOf(0L) }
  var previewThemeMode by remember { mutableStateOf(preferences.themeMode) }
  var showCustomPresetsSheet by remember { mutableStateOf(false) }

  var sideAField by remember {
    mutableStateOf(
      TextFieldValue(preferences.sideALabel, TextRange(preferences.sideALabel.length)),
    )
  }
  var sideBField by remember {
    mutableStateOf(
      TextFieldValue(preferences.sideBLabel, TextRange(preferences.sideBLabel.length)),
    )
  }

  // Sync only if preferences changed externally (e.g. initial DataStore hydration or reset)
  LaunchedEffect(preferences.sideALabel) {
    if (preferences.sideALabel != sideAField.text) {
      sideAField =
        TextFieldValue(preferences.sideALabel, TextRange(preferences.sideALabel.length))
    }
  }
  LaunchedEffect(preferences.sideBLabel) {
    if (preferences.sideBLabel != sideBField.text) {
      sideBField =
        TextFieldValue(preferences.sideBLabel, TextRange(preferences.sideBLabel.length))
    }
  }
  LaunchedEffect(preferences.themeMode) {
    previewThemeMode = preferences.themeMode
  }
  LaunchedEffect(preferences.isThemeUnlocked(previewThemeMode)) {
    if (
      preferences.isThemeUnlocked(previewThemeMode) &&
        previewThemeMode.isSupporterTheme &&
        preferences.themeMode != previewThemeMode
    ) {
      onUpdateThemeMode(previewThemeMode)
    }
  }

  if (showCustomPresetsSheet) {
    CustomPresetsBottomSheet(
      slots = preferences.customPresets,
      currentSideA = sideAField.text,
      currentSideB = sideBField.text,
      themeMode = preferences.themeMode,
      onApplyPreset = { a, b ->
        sideAField = TextFieldValue(a, TextRange(a.length))
        sideBField = TextFieldValue(b, TextRange(b.length))
        onUpdateLabels(a, b)
      },
      onSaveSlot = onSaveCustomPreset,
      onClearSlot = onClearCustomPreset,
      onDismiss = { showCustomPresetsSheet = false },
    )
  }

  val isDayMode = preferences.themeMode == AppThemeMode.DAY
  val previewStageTextColor =
    when (previewThemeMode) {
      AppThemeMode.DAY -> DayStageTextColor
      AppThemeMode.KOI_POND -> KoiPondStageTextColor
      AppThemeMode.BLOOD_ECLIPSE -> BloodEclipseStageTextColor
      AppThemeMode.NIGHT -> NightStageTextColor
    }
  val sideAColor =
    when (preferences.themeMode) {
      AppThemeMode.DAY -> YellowSunColor
      AppThemeMode.KOI_POND -> JadeLotusColor
      AppThemeMode.BLOOD_ECLIPSE -> CrimsonCoronaColor
      AppThemeMode.NIGHT -> LightMoonColor
    }
  val sideBColor =
    when (preferences.themeMode) {
      AppThemeMode.DAY -> OrangeSunColor
      AppThemeMode.KOI_POND -> KoiGoldColor
      AppThemeMode.BLOOD_ECLIPSE -> ShadowedMoonColor
      AppThemeMode.NIGHT -> DarkMoonColor
    }
  val sideALabel = preferences.sideALabel
  val sideBLabel = preferences.sideBLabel
  val panelBorder = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier =
      modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.background)
        .statusBarsPadding(),
  ) {
    Column(
      modifier =
        Modifier.fillMaxSize()
          .widthIn(max = 780.dp)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 14.dp),
    ) {
      Text(
        text = stringResource(R.string.customize_title),
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Text(
        text = stringResource(R.string.customize_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Spacer(modifier = Modifier.height(16.dp))

      // Live Coin & Backdrop Preview Card
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp)),
      ) {
        when (previewThemeMode) {
          AppThemeMode.DAY -> SkyscapeBackground(modifier = Modifier.matchParentSize())
          AppThemeMode.KOI_POND -> PondBackground(modifier = Modifier.matchParentSize())
          AppThemeMode.BLOOD_ECLIPSE -> EclipseBackground(modifier = Modifier.matchParentSize())
          AppThemeMode.NIGHT -> StarfieldBackground(modifier = Modifier.matchParentSize())
        }

        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.fillMaxWidth().padding(20.dp),
        ) {
          Text(
            text = stringResource(R.string.live_preview_label),
            style = MaterialTheme.typography.labelMedium,
            color = previewStageTextColor.copy(alpha = 0.80f),
          )
          Spacer(modifier = Modifier.height(14.dp))
          AnimatedFlipCoin(
            targetSide = previewSide,
            flipBatchId = previewBatchId,
            coinIndex = 0,
            sideALabel = sideALabel.ifBlank { stringResource(R.string.default_side_a) },
            sideBLabel = sideBLabel.ifBlank { stringResource(R.string.default_side_b) },
            coinSize = 140.dp,
            themeMode = previewThemeMode,
            onClick = {
              previewSide = if (previewSide == CoinSide.A) CoinSide.B else CoinSide.A
              previewBatchId += 1L
            },
            modifier = Modifier.testTag("preview_coin"),
          )
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text =
              if (previewSide == CoinSide.A) sideALabel.ifBlank { stringResource(R.string.default_side_a) }
              else sideBLabel.ifBlank { stringResource(R.string.default_side_b) },
            style = MaterialTheme.typography.titleMedium,
            color = previewStageTextColor,
          )
          val previewProductId = previewThemeMode.productId
          if (!preferences.isThemeUnlocked(previewThemeMode) && previewProductId != null) {
            Spacer(modifier = Modifier.height(10.dp))
            val previewTint =
              when (previewThemeMode) {
                AppThemeMode.BLOOD_ECLIPSE -> CrimsonCoronaColor
                else -> JadeLotusColor
              }
            val previewBadgeBg =
              when (previewThemeMode) {
                AppThemeMode.BLOOD_ECLIPSE -> Color(0xFF1A0A14).copy(alpha = 0.86f)
                else -> Color(0xFF031714).copy(alpha = 0.80f)
              }
            val previewTitle =
              ThemeCardSpecs.firstOrNull { it.mode == previewThemeMode }?.let {
                stringResource(it.titleRes)
              } ?: ""
            val priceLabel =
              billingUiState.formattedPrices[previewProductId]
                ?: stringResource(R.string.theme_single_price)

            Surface(
              onClick = { onSelectTipTier(previewProductId) },
              enabled = !billingUiState.isPurchasing,
              shape = CircleShape,
              color = previewBadgeBg,
              border = BorderStroke(1.dp, previewTint.copy(alpha = 0.72f)),
              modifier = Modifier.minimumInteractiveComponentSize().testTag("unlock_preview_theme_pill"),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
              ) {
                Icon(
                  painter = painterResource(R.drawable.ic_card_giftcard),
                  contentDescription = null,
                  tint = previewTint,
                  modifier = Modifier.size(15.dp),
                )
                Text(
                  text = stringResource(R.string.unlock_theme_pill, previewTitle, priceLabel),
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.SemiBold,
                  color = previewStageTextColor,
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Pick of Fate: On/Off toggle to select a random unlocked theme when opening the app
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = panelBorder,
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth().testTag("pick_of_fate_card"),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
          Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
              text = stringResource(R.string.pick_of_fate_title),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = stringResource(R.string.pick_of_fate_subtitle),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Switch(
            checked = preferences.pickOfFateEnabled,
            onCheckedChange = onUpdatePickOfFate,
            modifier = Modifier.testTag("pick_of_fate_switch"),
          )
        }
      }

      Spacer(modifier = Modifier.height(22.dp))

      // Section: Theme (Night Sky, Warm Day, Koi Pond, Blood Eclipse)
      Text(
        text = stringResource(R.string.section_theme),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Spacer(modifier = Modifier.height(10.dp))

      val themeRows = remember { ThemeCardSpecs.chunked(2) }
      Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
        themeRows.forEach { rowSpecs ->
          Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            rowSpecs.forEach { spec ->
              val unlocked = preferences.isThemeUnlocked(spec.mode)
              ThemeOptionCard(
                title = stringResource(spec.titleRes),
                subtitle = stringResource(spec.subtitleRes),
                iconRes = spec.iconRes,
                swatchA = spec.swatchA,
                swatchB = spec.swatchB,
                backdropPreview = spec.backdropPreview,
                selected = preferences.themeMode == spec.mode,
                isSupporterTheme = spec.mode.isSupporterTheme,
                isUnlocked = unlocked,
                isPreviewing =
                  previewThemeMode == spec.mode && preferences.themeMode != spec.mode,
                onClick = {
                  previewThemeMode = spec.mode
                  if (unlocked) {
                    onUpdateThemeMode(spec.mode)
                  }
                },
                modifier = Modifier.weight(1f).testTag(spec.testTag),
              )
            }
            if (rowSpecs.size == 1) {
              Spacer(modifier = Modifier.weight(1f))
            }
          }
        }
      }

      if (BuildConfig.DEBUG) {
        Spacer(modifier = Modifier.height(12.dp))
        Card(
          shape = RoundedCornerShape(16.dp),
          colors =
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
          border =
            BorderStroke(
              1.dp,
              if (preferences.debugUnlockThemes) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.outlineVariant,
            ),
          modifier = Modifier.fillMaxWidth().testTag("debug_theme_tester_card"),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
          ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = stringResource(R.string.debug_theme_tester_title),
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Surface(
                  shape = RoundedCornerShape(6.dp),
                  color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                  Text(
                    text = stringResource(R.string.debug_theme_tester_badge),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                  )
                }
              }
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = stringResource(R.string.debug_theme_tester_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = preferences.debugUnlockThemes,
              onCheckedChange = onUpdateDebugUnlockThemes,
              modifier = Modifier.testTag("debug_unlock_themes_switch"),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(22.dp))

      // Section: Coin Side Descriptions
      Text(
        text = stringResource(R.string.section_descriptions),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Spacer(modifier = Modifier.height(10.dp))

      val fieldColors =
        if (isDayMode) {
          OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color(0xFFFFF5EE),
            unfocusedContainerColor = Color(0xFFFFF5EE),
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
          )
        } else {
          OutlinedTextFieldDefaults.colors()
        }

      Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = panelBorder,
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          verticalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.padding(16.dp),
        ) {
          OutlinedTextField(
            value = sideAField,
            onValueChange = { updated ->
              val clamped =
                if (updated.text.length <= 40) updated
                else updated.copy(text = updated.text.take(40))
              sideAField = clamped
              onUpdateLabels(clamped.text, sideBField.text)
            },
            label = { Text(stringResource(R.string.side_a_label_hint)) },
            singleLine = true,
            colors = fieldColors,
            leadingIcon = {
              CoinColorDot(
                color = sideAColor,
                borderColor = MaterialTheme.colorScheme.outlineVariant,
                size = 16.dp,
              )
            },
            trailingIcon = {
              if (sideAField.text.isNotEmpty()) {
                IconButton(
                  onClick = {
                    sideAField = TextFieldValue("")
                    onUpdateLabels("", sideBField.text)
                  },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Icon(Icons.Default.Clear, contentDescription = "Clear Side A description")
                }
              }
            },
            modifier = Modifier.fillMaxWidth().testTag("side_a_input"),
          )

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth(),
          ) {
            OutlinedButton(
              onClick = {
                val newA = sideBField.text
                val newB = sideAField.text
                sideAField = TextFieldValue(newA, TextRange(newA.length))
                sideBField = TextFieldValue(newB, TextRange(newB.length))
                onUpdateLabels(newA, newB)
              },
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.minimumInteractiveComponentSize().testTag("swap_labels_btn"),
            ) {
              Icon(painter = painterResource(R.drawable.ic_swap_horiz), contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Swap Sides")
            }
          }

          OutlinedTextField(
            value = sideBField,
            onValueChange = { updated ->
              val clamped =
                if (updated.text.length <= 40) updated
                else updated.copy(text = updated.text.take(40))
              sideBField = clamped
              onUpdateLabels(sideAField.text, clamped.text)
            },
            label = { Text(stringResource(R.string.side_b_label_hint)) },
            singleLine = true,
            colors = fieldColors,
            leadingIcon = {
              CoinColorDot(
                color = sideBColor,
                borderColor = MaterialTheme.colorScheme.outlineVariant,
                size = 16.dp,
              )
            },
            trailingIcon = {
              if (sideBField.text.isNotEmpty()) {
                IconButton(
                  onClick = {
                    sideBField = TextFieldValue("")
                    onUpdateLabels(sideAField.text, "")
                  },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Icon(Icons.Default.Clear, contentDescription = "Clear Side B description")
                }
              }
            },
            modifier = Modifier.fillMaxWidth().testTag("side_b_input"),
          )

          val savedCustomPresets = remember(preferences.customPresets) {
            preferences.customPresets.filter { !it.isEmpty }
          }

          Text(
            text = stringResource(R.string.quick_label_presets),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          ) {
            QuickLabelPresets.forEach { (a, b) ->
              val isSelected =
                sideAField.text.trim().equals(a, ignoreCase = true) &&
                  sideBField.text.trim().equals(b, ignoreCase = true)
              FilterChip(
                selected = isSelected,
                onClick = {
                  sideAField = TextFieldValue(a, TextRange(a.length))
                  sideBField = TextFieldValue(b, TextRange(b.length))
                  onUpdateLabels(a, b)
                },
                label = { Text("$a / $b") },
                modifier = Modifier.testTag("label_preset_${a.lowercase()}_${b.lowercase()}"),
              )
            }
            val customLabel =
              if (savedCustomPresets.isEmpty()) stringResource(R.string.custom_preset_option)
              else "${stringResource(R.string.custom_preset_option)} (${savedCustomPresets.size}/5)"
            AssistChip(
              onClick = { showCustomPresetsSheet = true },
              leadingIcon = {
                Icon(
                  painter = painterResource(R.drawable.ic_bookmarks),
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
              },
              label = { Text(customLabel) },
              modifier = Modifier.testTag("custom_presets_btn"),
            )
          }

          if (savedCustomPresets.isNotEmpty()) {
            Text(
              text = stringResource(R.string.custom_presets_saved_row),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            ) {
              savedCustomPresets.forEach { slot ->
                val isSelected =
                  sideAField.text.trim().equals(slot.sideALabel, ignoreCase = true) &&
                    sideBField.text.trim().equals(slot.sideBLabel, ignoreCase = true)
                FilterChip(
                  selected = isSelected,
                  onClick = {
                    sideAField = TextFieldValue(slot.sideALabel, TextRange(slot.sideALabel.length))
                    sideBField = TextFieldValue(slot.sideBLabel, TextRange(slot.sideBLabel.length))
                    onUpdateLabels(slot.sideALabel, slot.sideBLabel)
                  },
                  label = { Text("${slot.sideALabel} / ${slot.sideBLabel}") },
                  modifier = Modifier.testTag("custom_preset_chip_${slot.slotIndex}"),
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(22.dp))

      // Section: Flip Feel & Audio
      Text(
        text = stringResource(R.string.section_preferences),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Spacer(modifier = Modifier.height(10.dp))

      Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = panelBorder,
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
          ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
              Text(
                text = stringResource(R.string.haptic_feedback_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = stringResource(R.string.haptic_feedback_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = preferences.hapticsEnabled,
              onCheckedChange = onUpdateHaptics,
              modifier = Modifier.testTag("haptics_switch"),
            )
          }

          Column(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  painter = painterResource(R.drawable.ic_vibration),
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = stringResource(R.string.haptic_intensity_title),
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
              Text(
                text =
                  if (!preferences.hapticsEnabled || preferences.hapticsIntensity <= 0.01f) {
                    stringResource(R.string.haptic_intensity_off_badge)
                  } else {
                    "${(preferences.hapticsIntensity * 100).roundToInt()}%"
                  },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Slider(
              value = if (preferences.hapticsEnabled) preferences.hapticsIntensity else 0f,
              onValueChange = onUpdateHapticsIntensity,
              onValueChangeFinished = {
                if (latestHapticsIntensity > 0.01f) {
                  CoinHapticEngine.performToss(context, haptic, latestHapticsIntensity)
                }
              },
              valueRange = 0f..1f,
              modifier = Modifier.fillMaxWidth().testTag("haptics_intensity_slider"),
            )
          }

          HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier.padding(horizontal = 16.dp),
          )

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
          ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
              Text(
                text = stringResource(R.string.mute_audio_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = stringResource(R.string.sound_volume_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = preferences.isMuted,
              onCheckedChange = onUpdateMuted,
              modifier = Modifier.testTag("customize_mute_switch"),
            )
          }

          Column(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  painter =
                    painterResource(
                      if (preferences.isMuted || preferences.soundVolume <= 0.01f) {
                        R.drawable.ic_volume_off
                      } else {
                        R.drawable.ic_volume_up
                      },
                    ),
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = stringResource(R.string.sound_volume_title),
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
              Text(
                text =
                  if (preferences.isMuted || preferences.soundVolume <= 0.01f) {
                    stringResource(R.string.sound_muted_badge)
                  } else {
                    "${(preferences.soundVolume * 100).toInt()}%"
                  },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Slider(
              value = if (preferences.isMuted) 0f else preferences.soundVolume,
              onValueChange = onUpdateSoundVolume,
              valueRange = 0f..1f,
              modifier = Modifier.fillMaxWidth().testTag("customize_volume_slider"),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(22.dp))

      SupporterTipJarCard(
        preferences = preferences,
        billingUiState = billingUiState,
        onSelectTipTier = onSelectTipTier,
        onRestorePurchases = onRestorePurchases,
      )

      Spacer(modifier = Modifier.height(16.dp))

      OutlinedButton(
        onClick = onResetDefaults,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier =
          Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("reset_defaults_btn"),
      ) {
        Icon(painter = painterResource(R.drawable.ic_restart_alt), contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(stringResource(R.string.reset_defaults))
      }

      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@Composable
private fun ThemeOptionCard(
  title: String,
  subtitle: String,
  iconRes: Int,
  swatchA: Color,
  swatchB: Color,
  backdropPreview: Color,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  isSupporterTheme: Boolean = false,
  isUnlocked: Boolean = true,
  isPreviewing: Boolean = false,
) {
  val border =
    when {
      selected -> BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
      isPreviewing -> BorderStroke(2.dp, MaterialTheme.colorScheme.secondary)
      else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    }

  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    border = border,
    elevation = CardDefaults.cardElevation(defaultElevation = if (selected || isPreviewing) 3.dp else 1.dp),
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(18.dp))
        .clickable(onClick = onClick),
  ) {
    Box(modifier = Modifier.fillMaxWidth()) {
      Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth().padding(14.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Box(
            contentAlignment = Alignment.Center,
            modifier =
              Modifier.size(38.dp)
                .clip(CircleShape)
                .background(backdropPreview)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
          ) {
            Icon(
              painter = painterResource(iconRes),
              contentDescription = null,
              tint = swatchA,
              modifier = Modifier.size(20.dp),
            )
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            CoinColorDot(
              color = swatchA,
              borderColor = MaterialTheme.colorScheme.outlineVariant,
              size = 14.dp,
            )
            CoinColorDot(
              color = swatchB,
              borderColor = MaterialTheme.colorScheme.outlineVariant,
              size = 14.dp,
            )
            if (selected) {
              Spacer(modifier = Modifier.width(2.dp))
              Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Selected theme",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }

        Column(
          modifier = Modifier.padding(end = if (isSupporterTheme && !isUnlocked) 18.dp else 0.dp),
        ) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      if (isSupporterTheme && !isUnlocked) {
        Icon(
          painter = painterResource(R.drawable.ic_card_giftcard),
          contentDescription = stringResource(R.string.supporter_gift_cd),
          tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
          modifier =
            Modifier.align(Alignment.BottomEnd)
              .padding(end = 10.dp, bottom = 10.dp)
              .size(15.dp)
              .testTag("supporter_gift_badge"),
        )
      }
    }
  }
}
