package com.example.haptics

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import kotlin.math.roundToInt

object CoinHapticEngine {

  fun performToss(
    context: Context,
    fallbackHaptic: HapticFeedback,
    intensity: Float,
  ) {
    vibrate(
      context = context,
      fallbackHaptic = fallbackHaptic,
      fallbackType = HapticFeedbackType.LongPress,
      intensity = intensity,
      baseDurationMs = 20L,
      maxExtraDurationMs = 18L,
      amplitudeScale = 1f,
    )
  }

  fun performLand(
    context: Context,
    fallbackHaptic: HapticFeedback,
    intensity: Float,
  ) {
    vibrate(
      context = context,
      fallbackHaptic = fallbackHaptic,
      fallbackType = HapticFeedbackType.TextHandleMove,
      intensity = intensity,
      baseDurationMs = 14L,
      maxExtraDurationMs = 14L,
      amplitudeScale = 0.85f,
    )
  }

  private fun vibrate(
    context: Context,
    fallbackHaptic: HapticFeedback,
    fallbackType: HapticFeedbackType,
    intensity: Float,
    baseDurationMs: Long,
    maxExtraDurationMs: Long,
    amplitudeScale: Float,
  ) {
    val clamped = intensity.coerceIn(0f, 1f)
    if (clamped <= 0.01f) return

    val vibrator = resolveVibrator(context)
    if (vibrator != null && vibrator.hasVibrator()) {
      val handled =
        runCatching {
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (vibrator.hasAmplitudeControl()) {
              val amplitude = (clamped * amplitudeScale * 255f).roundToInt().coerceIn(1, 255)
              val duration = baseDurationMs + (maxExtraDurationMs * clamped).roundToInt()
              vibrator.vibrate(VibrationEffect.createOneShot(duration, amplitude))
            } else {
              val duration = (10L + (34f * clamped * amplitudeScale).roundToInt()).coerceAtLeast(10L)
              vibrator.vibrate(VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE))
            }
          } else {
            val duration = (10L + (34f * clamped * amplitudeScale).roundToInt()).coerceAtLeast(10L)
            @Suppress("DEPRECATION")
            vibrator.vibrate(duration)
          }
          true
        }.getOrDefault(false)
      if (handled) return
    }

    fallbackHaptic.performHapticFeedback(fallbackType)
  }

  private fun resolveVibrator(context: Context): Vibrator? {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      context.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
      @Suppress("DEPRECATION")
      context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }
  }
}
