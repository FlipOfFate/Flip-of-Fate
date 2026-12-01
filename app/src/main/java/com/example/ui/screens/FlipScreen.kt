package com.example.ui.screens

import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.example.R
import com.example.audio.CoinSoundEngine
import com.example.data.local.AppThemeMode
import com.example.data.local.CoinPreferences
import com.example.data.local.CoinSide
import com.example.haptics.CoinHapticEngine
import com.example.ui.FlipStageState
import com.example.ui.SessionStreakState
import com.example.ui.components.AnimatedFlipCoin
import com.example.ui.components.CoinColorDot
import com.example.ui.components.EclipseBackground
import com.example.ui.components.PondBackground
import com.example.ui.components.SkyscapeBackground
import com.example.ui.components.StarfieldBackground
import com.example.ui.components.WaterDistortionShaderHolder
import com.example.ui.theme.BloodEclipsePrimary
import com.example.ui.theme.BloodEclipseStageTextColor
import com.example.ui.theme.CrimsonCoronaColor
import com.example.ui.theme.DarkMoonColor
import com.example.ui.theme.DayStageTextColor
import com.example.ui.theme.JadeLotusColor
import com.example.ui.theme.KoiGoldColor
import com.example.ui.theme.KoiPondPrimary
import com.example.ui.theme.KoiPondStageTextColor
import com.example.ui.theme.LightMoonColor
import com.example.ui.theme.NightStageTextColor
import com.example.ui.theme.OrangeSunColor
import com.example.ui.theme.ShadowedMoonColor
import com.example.ui.theme.WarmDayPrimary
import com.example.ui.theme.YellowSunColor
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

@Immutable
private data class OutcomeBannerState(
  val isFlipping: Boolean,
  val hasFlippedInSession: Boolean,
  val currentOutcomes: List<CoinSide>,
)

private val StreakBarShape = RoundedCornerShape(16.dp)
private val StreakBadgeShape = RoundedCornerShape(8.dp)
private val ResetBtnShape = RoundedCornerShape(12.dp)
private val OutcomeBannerShape = RoundedCornerShape(20.dp)
private val ControlsPanelShape = RoundedCornerShape(24.dp)
private val BadgeShape = RoundedCornerShape(10.dp)

private val DayStagePanelColor = Color(0xFFFFFBF7).copy(alpha = 0.86f)
private val DayStageBorderColor = Color(0xFFE87A5D).copy(alpha = 0.34f)
private val NightStagePanelColor = Color(0xFF0A1020).copy(alpha = 0.68f)
private val NightStageBorderColor = NightStageTextColor.copy(alpha = 0.16f)
private val KoiPondStagePanelColor = Color(0xFF061E1B).copy(alpha = 0.72f)
private val KoiPondStageBorderColor = KoiPondStageTextColor.copy(alpha = 0.22f)
private val BloodEclipseStagePanelColor = Color(0xFF160B14).copy(alpha = 0.74f)
private val BloodEclipseStageBorderColor = CrimsonCoronaColor.copy(alpha = 0.28f)

@Composable
fun FlipScreen(
  preferences: CoinPreferences,
  flipStageState: FlipStageState,
  sessionStreak: SessionStreakState,
  soundEngine: CoinSoundEngine,
  onFlip: () -> Unit,
  onResetSessionStreak: () -> Unit,
  onCoinCountChange: (Int) -> Unit,
  onSoundVolumeChange: (Float) -> Unit,
  onToggleMute: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val haptic = LocalHapticFeedback.current
  val context = LocalContext.current
  var wasFlipping by remember { mutableStateOf(false) }

  val themeMode = preferences.themeMode
  val currentIsFlipping by rememberUpdatedState(flipStageState.isFlipping)
  val currentHapticsIntensity by rememberUpdatedState(preferences.effectiveHapticsIntensity)
  val currentEffectiveVolume by rememberUpdatedState(preferences.effectiveVolume)
  val currentCoinCount by rememberUpdatedState(preferences.coinCount)
  val currentOnFlip by rememberUpdatedState(onFlip)

  val waterDistortionAnim = remember { Animatable(0f) }
  var distortionTriggerId by remember { mutableIntStateOf(0) }
  val waterShaderHolder = remember {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      runCatching { WaterDistortionShaderHolder() }.getOrNull()
    } else {
      null
    }
  }

  LaunchedEffect(flipStageState.isFlipping) {
    if (wasFlipping && !flipStageState.isFlipping) {
      if (currentHapticsIntensity > 0.01f) {
        CoinHapticEngine.performLand(context, haptic, currentHapticsIntensity)
      }
      soundEngine.playLand(currentEffectiveVolume, flipStageState.currentOutcomes.size)
      distortionTriggerId++
    }
    wasFlipping = flipStageState.isFlipping
  }

  LaunchedEffect(distortionTriggerId) {
    if (distortionTriggerId > 0) {
      waterDistortionAnim.snapTo(0f)
      waterDistortionAnim.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 1350, easing = LinearEasing),
      )
      waterDistortionAnim.snapTo(0f)
    }
  }

  val triggerFlip: () -> Unit = remember {
    {
      if (!currentIsFlipping) {
        if (currentHapticsIntensity > 0.01f) {
          CoinHapticEngine.performToss(context, haptic, currentHapticsIntensity)
        }
        soundEngine.playToss(currentEffectiveVolume, currentCoinCount)
        currentOnFlip()
      }
    }
  }

  val textColor =
    when (themeMode) {
      AppThemeMode.DAY -> DayStageTextColor
      AppThemeMode.KOI_POND -> KoiPondStageTextColor
      AppThemeMode.BLOOD_ECLIPSE -> BloodEclipseStageTextColor
      AppThemeMode.NIGHT -> NightStageTextColor
    }
  val controlsSurfaceColor =
    when (themeMode) {
      AppThemeMode.DAY -> DayStagePanelColor
      AppThemeMode.KOI_POND -> KoiPondStagePanelColor
      AppThemeMode.BLOOD_ECLIPSE -> BloodEclipseStagePanelColor
      AppThemeMode.NIGHT -> NightStagePanelColor
    }
  val controlsBorderColor =
    when (themeMode) {
      AppThemeMode.DAY -> DayStageBorderColor
      AppThemeMode.KOI_POND -> KoiPondStageBorderColor
      AppThemeMode.BLOOD_ECLIPSE -> BloodEclipseStageBorderColor
      AppThemeMode.NIGHT -> NightStageBorderColor
    }
  val accentSliderColor =
    when (themeMode) {
      AppThemeMode.DAY -> WarmDayPrimary
      AppThemeMode.KOI_POND -> KoiPondPrimary
      AppThemeMode.BLOOD_ECLIPSE -> BloodEclipsePrimary
      AppThemeMode.NIGHT -> LightMoonColor
    }
  val sideAColor =
    when (themeMode) {
      AppThemeMode.DAY -> YellowSunColor
      AppThemeMode.KOI_POND -> JadeLotusColor
      AppThemeMode.BLOOD_ECLIPSE -> CrimsonCoronaColor
      AppThemeMode.NIGHT -> LightMoonColor
    }
  val sideBColor =
    when (themeMode) {
      AppThemeMode.DAY -> OrangeSunColor
      AppThemeMode.KOI_POND -> KoiGoldColor
      AppThemeMode.BLOOD_ECLIPSE -> ShadowedMoonColor
      AppThemeMode.NIGHT -> DarkMoonColor
    }

  val sideALabel = preferences.sideALabel.ifBlank { stringResource(R.string.default_side_a) }
  val sideBLabel = preferences.sideBLabel.ifBlank { stringResource(R.string.default_side_b) }

  var rootBoundsInWindow by remember { mutableStateOf<Rect?>(null) }
  var tapHintBoundsInWindow by remember { mutableStateOf<Rect?>(null) }
  var arenaBoundsInWindow by remember { mutableStateOf<Rect?>(null) }
  var coinDistortionStartRadiusPx by remember { mutableFloatStateOf(0f) }

  val tapHintLocalBounds =
    remember(rootBoundsInWindow, tapHintBoundsInWindow) {
      val root = rootBoundsInWindow
      val hint = tapHintBoundsInWindow
      if (root != null && hint != null) {
        hint.translate(-root.left, -root.top)
      } else {
        null
      }
    }

  val arenaCenterLocal =
    remember(rootBoundsInWindow, arenaBoundsInWindow) {
      val root = rootBoundsInWindow
      val arena = arenaBoundsInWindow
      if (root != null && arena != null) {
        Offset(arena.center.x - root.left, arena.center.y - root.top)
      } else {
        null
      }
    }

  Box(
    modifier =
      modifier.fillMaxSize().onGloballyPositioned { coords ->
        val bounds = coords.boundsInRoot()
        if (rootBoundsInWindow?.size != bounds.size) {
          tapHintBoundsInWindow = null
        }
        if (bounds != rootBoundsInWindow) {
          rootBoundsInWindow = bounds
        }
      },
  ) {
    val backgroundModifier =
      Modifier.fillMaxSize().graphicsLayer {
        val progress = waterDistortionAnim.value
        val holder = waterShaderHolder
        if (
          Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            holder != null &&
            progress > 0.001f &&
            progress < 0.999f &&
            size.width > 1f &&
            size.height > 1f
        ) {
          val center = arenaCenterLocal ?: Offset(size.width * 0.5f, size.height * 0.44f)
          val startR = coinDistortionStartRadiusPx
          val maxR = startR + max(size.width, size.height) * 0.58f
          renderEffect =
            holder.buildRenderEffect(
              width = size.width,
              height = size.height,
              center = center,
              progress = progress,
              startRadiusPx = startR,
              maxRadiusPx = maxR,
              amplitudePx = 20f * density,
              wavelengthPx = 46f * density,
            )
        } else {
          renderEffect = null
        }
      }

    Box(modifier = backgroundModifier) {
      when (themeMode) {
        AppThemeMode.DAY -> {
          SkyscapeBackground(
            distortionProgressState = waterDistortionAnim.asState(),
            distortionCenter = arenaCenterLocal,
            distortionStartRadiusPx = coinDistortionStartRadiusPx,
            modifier = Modifier.fillMaxSize(),
          )
        }
        AppThemeMode.KOI_POND -> {
          PondBackground(
            distortionProgressState = waterDistortionAnim.asState(),
            distortionCenter = arenaCenterLocal,
            distortionStartRadiusPx = coinDistortionStartRadiusPx,
            modifier = Modifier.fillMaxSize(),
          )
        }
        AppThemeMode.BLOOD_ECLIPSE -> {
          EclipseBackground(
            hintBounds = tapHintLocalBounds,
            distortionProgressState = waterDistortionAnim.asState(),
            distortionCenter = arenaCenterLocal,
            distortionStartRadiusPx = coinDistortionStartRadiusPx,
            modifier = Modifier.fillMaxSize(),
          )
        }
        AppThemeMode.NIGHT -> {
          StarfieldBackground(
            hintBounds = tapHintLocalBounds,
            distortionProgressState = waterDistortionAnim.asState(),
            distortionCenter = arenaCenterLocal,
            distortionStartRadiusPx = coinDistortionStartRadiusPx,
            modifier = Modifier.fillMaxSize(),
          )
        }
      }
    }

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier =
        Modifier.fillMaxSize()
          .statusBarsPadding()
          .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
      // Top studio header bar
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp),
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineMedium,
            color = textColor,
          )
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(top = 2.dp),
          ) {
            CoinColorDot(color = sideAColor, borderColor = textColor.copy(alpha = 0.4f), size = 9.dp)
            Text(
              text = sideALabel,
              style = MaterialTheme.typography.bodyMedium,
              color = textColor.copy(alpha = 0.85f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.widthIn(max = 110.dp),
            )
            Text(
              text = "·",
              style = MaterialTheme.typography.bodyMedium,
              color = textColor.copy(alpha = 0.5f),
            )
            CoinColorDot(color = sideBColor, borderColor = textColor.copy(alpha = 0.45f), size = 9.dp)
            Text(
              text = sideBLabel,
              style = MaterialTheme.typography.bodyMedium,
              color = textColor.copy(alpha = 0.85f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.widthIn(max = 110.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Session Counter Bar showing both sides simultaneously (independent of global Stats)
      Surface(
        shape = StreakBarShape,
        color = controlsSurfaceColor,
        modifier =
          Modifier.fillMaxWidth()
            .widthIn(max = 720.dp)
            .border(1.dp, controlsBorderColor, StreakBarShape)
            .testTag("session_streak_bar"),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier =
            Modifier.fillMaxWidth().padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f),
          ) {
            // Side A count
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
              modifier = Modifier.weight(1f, fill = false),
            ) {
              CoinColorDot(color = sideAColor, borderColor = textColor.copy(alpha = 0.45f), size = 11.dp)
              Text(
                text = "${sessionStreak.sideACount} $sideALabel",
                style = MaterialTheme.typography.labelLarge,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("session_side_a_count"),
              )
            }

            Text(
              text = "·",
              style = MaterialTheme.typography.labelLarge,
              color = textColor.copy(alpha = 0.5f),
            )

            // Side B count
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
              modifier = Modifier.weight(1f, fill = false),
            ) {
              CoinColorDot(color = sideBColor, borderColor = textColor.copy(alpha = 0.45f), size = 11.dp)
              Text(
                text = "${sessionStreak.sideBCount} $sideBLabel",
                style = MaterialTheme.typography.labelLarge,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("session_side_b_count"),
              )
            }

            if (sessionStreak.streakCount >= 2) {
              Surface(
                shape = StreakBadgeShape,
                color = textColor.copy(alpha = 0.12f),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(2.dp),
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                  Icon(
                    painter = painterResource(R.drawable.ic_local_fire_department),
                    contentDescription = "Active streak",
                    tint = textColor,
                    modifier = Modifier.size(12.dp),
                  )
                  Text(
                    text = "${sessionStreak.streakCount}×",
                    style = MaterialTheme.typography.labelSmall,
                    color = textColor,
                    modifier = Modifier.testTag("session_streak_text"),
                  )
                }
              }
            }
          }

          Surface(
            onClick = onResetSessionStreak,
            enabled = sessionStreak.hasAnyFlips,
            shape = ResetBtnShape,
            color =
              if (sessionStreak.hasAnyFlips) textColor.copy(alpha = 0.12f)
              else Color.Transparent,
            modifier =
              Modifier.minimumInteractiveComponentSize().testTag("reset_session_streak_btn"),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
              Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = stringResource(R.string.session_streak_reset_cd),
                tint =
                  if (sessionStreak.hasAnyFlips) textColor else textColor.copy(alpha = 0.35f),
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = stringResource(R.string.session_streak_reset),
                style = MaterialTheme.typography.labelMedium,
                color =
                  if (sessionStreak.hasAnyFlips) textColor else textColor.copy(alpha = 0.35f),
              )
            }
          }
        }
      }

      // Coin Arena
      BoxWithConstraints(
        contentAlignment = Alignment.Center,
        modifier =
          Modifier.weight(1f)
            .fillMaxWidth()
            .widthIn(max = 720.dp)
            .onGloballyPositioned { coords ->
              if (coords.isAttached && coords.size.width > 0 && coords.size.height > 0) {
                val bounds = coords.boundsInRoot()
                if (bounds != arenaBoundsInWindow) {
                  arenaBoundsInWindow = bounds
                }
              }
            },
      ) {
        val arenaWidth = maxWidth
        val arenaHeight = maxHeight
        val density = LocalDensity.current
        val coinCount = preferences.coinCount.coerceIn(1, 10)
        val outcomes =
          remember(flipStageState.currentOutcomes, coinCount) {
            if (flipStageState.currentOutcomes.size == coinCount) {
              flipStageState.currentOutcomes
            } else {
              List(coinCount) { idx ->
                flipStageState.currentOutcomes.getOrElse(idx) { CoinSide.A }
              }
            }
          }

        val edgeSpinAngleState =
          rememberInfiniteTransition(label = "arena_coin_spin").animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec =
              infiniteRepeatable(
                animation = tween(durationMillis = 56_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
              ),
            label = "arena_edge_angle",
          )

        val heroSize =
          if (coinCount == 1) min(arenaWidth * 0.64f, arenaHeight * 0.68f).coerceIn(140.dp, 240.dp)
          else 0.dp
        val coinStartRadiusPx =
          if (coinCount == 1) with(density) { (heroSize * 0.28f).toPx() }
          else with(density) { (min(arenaWidth, arenaHeight) * 0.14f).toPx() }
        SideEffect {
          coinDistortionStartRadiusPx = coinStartRadiusPx
        }

        if (coinCount == 1) {
          AnimatedFlipCoin(
            targetSide = outcomes.first(),
            flipBatchId = flipStageState.flipBatchId,
            coinIndex = 0,
            sideALabel = sideALabel,
            sideBLabel = sideBLabel,
            coinSize = heroSize,
            themeMode = preferences.themeMode,
            sharedEdgeAngleState = edgeSpinAngleState,
            onClick = triggerFlip,
            modifier = Modifier.testTag("hero_coin"),
          )
        } else {
          val columns =
            when {
              coinCount <= 4 -> 2
              arenaWidth >= 560.dp && coinCount >= 7 -> 4
              else -> 3
            }
          val rows = ceil(coinCount / columns.toFloat()).toInt()
          val spacing = if (coinCount <= 4) 16.dp else 10.dp
          val maxCoinW = (arenaWidth - spacing * (columns - 1)) / columns
          val maxCoinH = (arenaHeight - spacing * (rows - 1) - 16.dp) / rows
          val coinSize: Dp = min(maxCoinW, maxCoinH).coerceIn(66.dp, 148.dp)
          val chunked = remember(outcomes, columns) { outcomes.chunked(columns) }

          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing, Alignment.CenterVertically),
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
          ) {
            var runningIndex = 0
            chunked.forEach { rowSides ->
              Row(
                horizontalArrangement = Arrangement.spacedBy(spacing, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
              ) {
                rowSides.forEach { side ->
                  val idx = runningIndex++
                  AnimatedFlipCoin(
                    targetSide = side,
                    flipBatchId = flipStageState.flipBatchId,
                    coinIndex = idx,
                    sideALabel = sideALabel,
                    sideBLabel = sideBLabel,
                    coinSize = coinSize,
                    themeMode = preferences.themeMode,
                    sharedEdgeAngleState = edgeSpinAngleState,
                    onClick = triggerFlip,
                    modifier = Modifier.testTag("multi_coin_$idx"),
                  )
                }
              }
            }
          }
        }
      }

      // Outcome Banner
      val bannerState =
        remember(
          flipStageState.isFlipping,
          flipStageState.hasFlippedInSession,
          flipStageState.currentOutcomes,
        ) {
          OutcomeBannerState(
            isFlipping = flipStageState.isFlipping,
            hasFlippedInSession = flipStageState.hasFlippedInSession,
            currentOutcomes = flipStageState.currentOutcomes,
          )
        }
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
      ) {
        // Invisible sizing anchor matching the landed OutcomeBanner Surface height so the
        // Coin Arena never shifts vertically between idle, flipping, and landed states.
        Box(
          modifier =
            Modifier.padding(vertical = 11.dp)
              .clearAndSetSemantics {},
        ) {
          Text(
            text = " ",
            style = MaterialTheme.typography.titleLarge,
            color = Color.Transparent,
            maxLines = 1,
          )
        }

        AnimatedContent(
          targetState = bannerState,
          transitionSpec = { (fadeIn() togetherWith fadeOut()).using(null) },
          contentAlignment = Alignment.Center,
          label = "outcome_banner",
        ) { (isFlipping, hasFlipped, outcomes) ->
          when {
            isFlipping -> {
              Text(
                text = stringResource(R.string.flip_in_progress),
                style = MaterialTheme.typography.titleLarge,
                color = textColor.copy(alpha = 0.85f),
              )
            }
            hasFlipped -> {
              val aCount = remember(outcomes) { outcomes.count { it == CoinSide.A } }
              val bCount = outcomes.size - aCount
              Surface(
                shape = OutcomeBannerShape,
                color = controlsSurfaceColor,
                modifier =
                  Modifier.border(1.dp, controlsBorderColor, OutcomeBannerShape)
                    .testTag("outcome_banner"),
              ) {
                if (outcomes.size == 1) {
                  val landedA = outcomes.first() == CoinSide.A
                  val landedColor = if (landedA) sideAColor else sideBColor
                  val landedText = if (landedA) sideALabel else sideBLabel
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                  ) {
                    CoinColorDot(color = landedColor, borderColor = textColor.copy(alpha = 0.45f), size = 14.dp)
                    Text(
                      text = landedText,
                      style = MaterialTheme.typography.titleLarge,
                      color = textColor,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                } else {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      CoinColorDot(color = sideAColor, borderColor = textColor.copy(alpha = 0.45f), size = 12.dp)
                      Text(
                        text = "$aCount $sideALabel",
                        style = MaterialTheme.typography.titleMedium,
                        color = textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                    Text(
                      text = "·",
                      style = MaterialTheme.typography.titleMedium,
                      color = textColor.copy(alpha = 0.5f),
                    )
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      CoinColorDot(color = sideBColor, borderColor = textColor.copy(alpha = 0.45f), size = 12.dp)
                      Text(
                        text = "$bCount $sideBLabel",
                        style = MaterialTheme.typography.titleMedium,
                        color = textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                  }
                }
              }
            }
            else -> {
              Text(
                text = stringResource(R.string.tap_to_flip_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = textColor.copy(alpha = 0.72f),
                textAlign = TextAlign.Center,
                modifier =
                  Modifier.onGloballyPositioned { coords ->
                    if (coords.isAttached && coords.size.width > 0 && coords.size.height > 0) {
                      val bounds = coords.boundsInRoot()
                      if (bounds != tapHintBoundsInWindow) {
                        tapHintBoundsInWindow = bounds
                      }
                    }
                  },
              )
            }
          }
        }
      }

      // Bottom Controls Panel (Coin count slider + Audio controls)
      Surface(
        shape = ControlsPanelShape,
        color = controlsSurfaceColor,
        modifier =
          Modifier.fillMaxWidth()
            .widthIn(max = 560.dp)
            .border(1.dp, controlsBorderColor, ControlsPanelShape),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = stringResource(R.string.coins_count_label),
              style = MaterialTheme.typography.labelLarge,
              color = textColor.copy(alpha = 0.9f),
            )
            Surface(
              shape = ResetBtnShape,
              color = textColor.copy(alpha = 0.12f),
            ) {
              Text(
                text =
                  pluralStringResource(
                    R.plurals.coins_count_value,
                    preferences.coinCount,
                    preferences.coinCount,
                  ),
                style = MaterialTheme.typography.labelMedium,
                color = textColor,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
          ) {
            IconButton(
              onClick = {
                if (preferences.coinCount > 1) onCoinCountChange(preferences.coinCount - 1)
              },
              enabled = !flipStageState.isFlipping && preferences.coinCount > 1,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("decrease_coins_btn"),
            ) {
              Icon(
                painter = painterResource(R.drawable.ic_remove),
                contentDescription = "Decrease coin count",
                tint =
                  if (preferences.coinCount > 1) textColor else textColor.copy(alpha = 0.3f),
              )
            }

            Slider(
              value = preferences.coinCount.toFloat(),
              onValueChange = { raw ->
                val snapped = raw.roundToInt().coerceIn(1, 10)
                if (snapped != preferences.coinCount) {
                  onCoinCountChange(snapped)
                }
              },
              valueRange = 1f..10f,
              steps = 8,
              enabled = !flipStageState.isFlipping,
              colors =
                SliderDefaults.colors(
                  thumbColor = accentSliderColor,
                  activeTrackColor = accentSliderColor,
                  inactiveTrackColor = textColor.copy(alpha = 0.22f),
                  activeTickColor = textColor.copy(alpha = 0.65f),
                  inactiveTickColor = textColor.copy(alpha = 0.35f),
                ),
              modifier = Modifier.weight(1f).testTag("coin_count_slider"),
            )

            IconButton(
              onClick = {
                if (preferences.coinCount < 10) onCoinCountChange(preferences.coinCount + 1)
              },
              enabled = !flipStageState.isFlipping && preferences.coinCount < 10,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("increase_coins_btn"),
            ) {
              Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Increase coin count",
                tint =
                  if (preferences.coinCount < 10) textColor else textColor.copy(alpha = 0.3f),
              )
            }
          }

          Spacer(modifier = Modifier.height(4.dp))

          // Audio Volume & Mute Row
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
          ) {
            IconButton(
              onClick = onToggleMute,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("controls_mute_btn"),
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
                contentDescription =
                  if (preferences.isMuted) stringResource(R.string.unmute_sound_cd)
                  else stringResource(R.string.mute_sound_cd),
                tint = if (preferences.isMuted) textColor.copy(alpha = 0.45f) else textColor,
              )
            }

            Slider(
              value = if (preferences.isMuted) 0f else preferences.soundVolume,
              onValueChange = onSoundVolumeChange,
              valueRange = 0f..1f,
              colors =
                SliderDefaults.colors(
                  thumbColor = accentSliderColor,
                  activeTrackColor = accentSliderColor,
                  inactiveTrackColor = textColor.copy(alpha = 0.22f),
                ),
              modifier = Modifier.weight(1f).testTag("sound_volume_slider"),
            )

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
              shape = BadgeShape,
              color = textColor.copy(alpha = 0.12f),
              modifier = Modifier.width(64.dp),
            ) {
              Text(
                text =
                  if (preferences.isMuted || preferences.soundVolume <= 0.01f) {
                    stringResource(R.string.sound_muted_badge)
                  } else {
                    "${(preferences.soundVolume * 100).roundToInt()}%"
                  },
                style = MaterialTheme.typography.labelSmall,
                color = textColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
              )
            }
          }
        }
      }
    }
  }
}
