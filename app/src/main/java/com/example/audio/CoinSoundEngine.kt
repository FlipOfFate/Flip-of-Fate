package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class CoinSoundEngine(private val context: Context) {
  private val scopeJob = SupervisorJob()
  private val scope = CoroutineScope(scopeJob + Dispatchers.IO)
  private val soundPool: SoundPool =
    SoundPool.Builder()
      .setMaxStreams(8)
      .setAudioAttributes(
        AudioAttributes.Builder()
          .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
          .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
          .build(),
      )
      .build()

  @Volatile private var tossSoundId: Int = 0
  @Volatile private var landSoundId: Int = 0
  @Volatile private var tossLoaded: Boolean = false
  @Volatile private var landLoaded: Boolean = false
  @Volatile private var released: Boolean = false

  private companion object {
    const val MASTER_GAIN = 0.75f
  }

  init {
    soundPool.setOnLoadCompleteListener { _, sampleId, status ->
      if (status == 0) {
        if (sampleId == tossSoundId) tossLoaded = true
        if (sampleId == landSoundId) landLoaded = true
      }
    }

    tossSoundId = soundPool.load(context, R.raw.coin_toss_drip, 1)
    landSoundId = soundPool.load(context, R.raw.coin_land_drip, 1)
  }

  /**
   * Sound of the coin popping up from the surface of the water on tap.
   * Plays at the exact same master volume as the landing sound.
   */
  fun playToss(volume: Float, coinCount: Int = 1) {
    val v = volume.coerceIn(0f, 1f) * MASTER_GAIN
    if (released || v <= 0.001f || !tossLoaded || tossSoundId == 0) return

    val soundId = tossSoundId
    // Light, buoyant pop upward from the water surface (matches web app rate 1.06)
    soundPool.play(soundId, v, v, 1, 0, 1.06f)

    val hits = coinCount.coerceIn(1, 4)
    if (hits > 1) {
      val secondaryGain = v * 0.70f
      scope.launch {
        for (idx in 1 until hits) {
          delay(28L)
          if (released) return@launch
          val rate = if (idx % 2 == 1) 1.09f else 1.04f
          soundPool.play(soundId, secondaryGain, secondaryGain, 1, 0, rate)
        }
      }
    }
  }

  /**
   * Sound of the coin gently landing back down on the surface of the water.
   * Balanced at the exact same master volume as the toss sound for a soft, calm, relaxing feel.
   */
  fun playLand(volume: Float, coinCount: Int = 1) {
    val v = volume.coerceIn(0f, 1f) * MASTER_GAIN
    if (released || v <= 0.001f || !landLoaded || landSoundId == 0) return

    val soundId = landSoundId
    // Soft water-drop settle back down onto the water surface (matches web app rate 0.95)
    soundPool.play(soundId, v, v, 1, 0, 0.95f)

    val hits = coinCount.coerceIn(1, 4)
    if (hits > 1) {
      val secondaryGain = v * 0.70f
      scope.launch {
        for (idx in 1 until hits) {
          delay(28L)
          if (released) return@launch
          val rate = if (idx % 2 == 1) 0.93f else 0.97f
          soundPool.play(soundId, secondaryGain, secondaryGain, 1, 0, rate)
        }
      }
    }
  }

  fun release() {
    released = true
    scopeJob.cancel()
    soundPool.release()
  }
}
