package com.example.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.Action
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.ContentScale
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.state.PreferencesGlanceStateDefinition
import com.example.R
import com.example.data.local.AppThemeMode
import kotlin.math.abs
import kotlin.random.Random
import kotlinx.coroutines.delay

private val KEY_IS_SIDE_A = booleanPreferencesKey("widget_coin_is_side_a")
private val KEY_ANGLE_DEG = floatPreferencesKey("widget_coin_angle_deg")
private val KEY_ARC_PROGRESS = floatPreferencesKey("widget_coin_arc_progress")
private val KEY_IS_FLIPPING = booleanPreferencesKey("widget_coin_is_flipping")
private val KEY_FLIP_STARTED_AT_MS = longPreferencesKey("widget_coin_flip_started_at_ms")

private val SAME_SIDE_KEYFRAMES = floatArrayOf(0.15f, 0.36f, 0.60f, 0.84f)
private val OPPOSITE_SIDE_KEYFRAMES = floatArrayOf(0.12f, 0.28f, 0.44f, 0.62f, 0.82f)
private const val KEYFRAME_DELAY_MS = 55L
private const val STALE_FLIP_TIMEOUT_MS = 1_500L

class SunCoinGlanceWidget : GlanceAppWidget() {
  override val stateDefinition = PreferencesGlanceStateDefinition

  override suspend fun provideGlance(context: Context, id: GlanceId) {
    provideContent {
      val prefs = currentState<Preferences>()
      val angleDeg =
        prefs[KEY_ANGLE_DEG] ?: if (prefs[KEY_IS_SIDE_A] != false) 0f else 180f
      val arcProgress = prefs[KEY_ARC_PROGRESS] ?: 0f
      val norm = ((angleDeg % 360f) + 360f) % 360f
      val showingSideA = norm !in 90f..270f
      val contentDescription =
        context.getString(
          if (showingSideA) R.string.widget_sun_coin_yellow_cd
          else R.string.widget_sun_coin_orange_cd,
        )

      CoinOnlyWidgetContent(
        themeMode = AppThemeMode.DAY,
        angleDeg = angleDeg,
        arcProgress = arcProgress,
        contentDescription = contentDescription,
        onClickAction = actionRunCallback<FlipSunCoinAction>(),
      )
    }
  }
}

class SunCoinWidgetReceiver : GlanceAppWidgetReceiver() {
  override val glanceAppWidget: GlanceAppWidget = SunCoinGlanceWidget()
}

class MoonCoinGlanceWidget : GlanceAppWidget() {
  override val stateDefinition = PreferencesGlanceStateDefinition

  override suspend fun provideGlance(context: Context, id: GlanceId) {
    provideContent {
      val prefs = currentState<Preferences>()
      val angleDeg =
        prefs[KEY_ANGLE_DEG] ?: if (prefs[KEY_IS_SIDE_A] != false) 0f else 180f
      val arcProgress = prefs[KEY_ARC_PROGRESS] ?: 0f
      val norm = ((angleDeg % 360f) + 360f) % 360f
      val showingSideA = norm !in 90f..270f
      val contentDescription =
        context.getString(
          if (showingSideA) R.string.widget_moon_coin_light_cd
          else R.string.widget_moon_coin_dark_cd,
        )

      CoinOnlyWidgetContent(
        themeMode = AppThemeMode.NIGHT,
        angleDeg = angleDeg,
        arcProgress = arcProgress,
        contentDescription = contentDescription,
        onClickAction = actionRunCallback<FlipMoonCoinAction>(),
      )
    }
  }
}

class MoonCoinWidgetReceiver : GlanceAppWidgetReceiver() {
  override val glanceAppWidget: GlanceAppWidget = MoonCoinGlanceWidget()
}

class FlipSunCoinAction : ActionCallback {
  override suspend fun onAction(
    context: Context,
    glanceId: GlanceId,
    parameters: ActionParameters,
  ) {
    performWidgetFlip(context, glanceId, SunCoinGlanceWidget())
  }
}

class FlipMoonCoinAction : ActionCallback {
  override suspend fun onAction(
    context: Context,
    glanceId: GlanceId,
    parameters: ActionParameters,
  ) {
    performWidgetFlip(context, glanceId, MoonCoinGlanceWidget())
  }
}

internal suspend fun performWidgetFlip(
  context: Context,
  glanceId: GlanceId,
  widget: GlanceAppWidget,
  pickSideA: () -> Boolean = { Random.nextBoolean() },
  animateFrames: Boolean = true,
) {
  var alreadyFlipping = false
  var startSideA = true
  updateAppWidgetState(context, glanceId) { prefs ->
    val now = System.currentTimeMillis()
    val currentlyFlipping = prefs[KEY_IS_FLIPPING] == true
    val startedAt = prefs[KEY_FLIP_STARTED_AT_MS] ?: 0L
    if (currentlyFlipping && abs(now - startedAt) < STALE_FLIP_TIMEOUT_MS) {
      alreadyFlipping = true
      return@updateAppWidgetState
    }
    startSideA = prefs[KEY_IS_SIDE_A] ?: true
    prefs[KEY_IS_FLIPPING] = true
    prefs[KEY_FLIP_STARTED_AT_MS] = now
  }
  if (alreadyFlipping) return

  val resultIsSideA = pickSideA()
  val startAngle = if (startSideA) 0f else 180f
  val sameSide = resultIsSideA == startSideA
  val totalDelta = if (sameSide) 360f else 540f
  val keyframes = if (sameSide) SAME_SIDE_KEYFRAMES else OPPOSITE_SIDE_KEYFRAMES

  try {
    if (animateFrames) {
      for (progress in keyframes) {
        updateAppWidgetState(context, glanceId) { prefs ->
          prefs[KEY_ANGLE_DEG] = startAngle + totalDelta * progress
          prefs[KEY_ARC_PROGRESS] = progress
        }
        widget.update(context, glanceId)
        delay(KEYFRAME_DELAY_MS)
      }
    }
  } finally {
    updateAppWidgetState(context, glanceId) { prefs ->
      prefs[KEY_IS_SIDE_A] = resultIsSideA
      prefs[KEY_ANGLE_DEG] = if (resultIsSideA) 0f else 180f
      prefs[KEY_ARC_PROGRESS] = 0f
      prefs[KEY_IS_FLIPPING] = false
    }
    widget.update(context, glanceId)
  }
}

@Composable
private fun CoinOnlyWidgetContent(
  themeMode: AppThemeMode,
  angleDeg: Float,
  arcProgress: Float,
  contentDescription: String,
  onClickAction: Action,
) {
  val coinBitmap = CoinWidgetBitmapRenderer.renderCoin(
    themeMode = themeMode,
    angleDeg = angleDeg,
    arcProgress = arcProgress,
  )

  Box(
    modifier = GlanceModifier
      .fillMaxSize()
      .clickable(onClickAction),
    contentAlignment = Alignment.Center,
  ) {
    Image(
      provider = ImageProvider(coinBitmap),
      contentDescription = contentDescription,
      contentScale = ContentScale.Fit,
      modifier = GlanceModifier.fillMaxSize().padding(2.dp),
    )
  }
}
