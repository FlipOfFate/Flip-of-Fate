package com.example.ui.components

import android.os.Build
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import kotlin.math.PI
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

private data class StarSpec(
  val xFraction: Float,
  val yFraction: Float,
  val radiusDp: Float,
  val baseAlpha: Float,
  val twinkleCycles: Int,
  val phaseOffset: Float,
  val secondaryCycles: Int,
  val secondaryPhaseOffset: Float,
  val tint: Color,
  val isGlint: Boolean,
)

private class CachedStar(
  val center: Offset,
  val radiusPx: Float,
  val haloRadiusPx: Float,
  val armPx: Float,
  val waistPx: Float,
  val baseAlpha: Float,
  val twinkleCycles: Int,
  val phaseOffset: Float,
  val secondaryCycles: Int,
  val secondaryPhaseOffset: Float,
  val tint: Color,
  val isGlint: Boolean,
)

private val StarTints =
  arrayOf(
    Color(0xFFFFFFFF),
    Color(0xFFE0F2FE),
    Color(0xFFFEF3C7),
    Color(0xFFCBD5E1),
  )

private val SkyGradientColors =
  listOf(
    Color(0xFF040812),
    Color(0xFF0A1224),
    Color(0xFF101B34),
    Color(0xFF070C18),
  )

private val NebulaOneColors = listOf(Color(0x38283B6E), Color.Transparent)
private val NebulaTwoColors = listOf(Color(0x301B435E), Color.Transparent)

@Composable
fun StarfieldBackground(
  modifier: Modifier = Modifier,
  hintBounds: Rect? = null,
  distortionProgressState: State<Float>? = null,
  distortionCenter: Offset? = null,
  distortionStartRadiusPx: Float = 0f,
) {
  val currentDistortionCenter by rememberUpdatedState(distortionCenter)
  val currentDistortionStartRadius by rememberUpdatedState(distortionStartRadiusPx)
  val stars = remember {
    val rng = Random(20261128L)
    Array(140) { index ->
      val isGlint = index < 9
      StarSpec(
        xFraction = rng.nextFloat(),
        yFraction = rng.nextFloat(),
        radiusDp = if (isGlint) rng.nextFloat() * 1.4f + 2.0f else rng.nextFloat() * 1.35f + 0.55f,
        baseAlpha = if (isGlint) 0.85f else rng.nextFloat() * 0.55f + 0.25f,
        twinkleCycles = rng.nextInt(1, 5),
        phaseOffset = rng.nextFloat() * 2f * PI.toFloat(),
        secondaryCycles = rng.nextInt(1, 4),
        secondaryPhaseOffset = rng.nextFloat() * 2f * PI.toFloat(),
        tint = StarTints[rng.nextInt(StarTints.size)],
        isGlint = isGlint,
      )
    }
  }

  val infiniteTransition = rememberInfiniteTransition(label = "starfield_twinkle")
  // Keep as State<Float> and read ONLY inside draw phase to avoid 60-120fps recomposition.
  // All star frequencies are integers over [0, 2π] so the loop boundary is mathematically seamless.
  val phaseState =
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 2f * PI.toFloat(),
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 12_000, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "star_phase",
    )

  Box(
    modifier =
      modifier.fillMaxSize().drawWithCache {
        val skyBrush = Brush.verticalGradient(colors = SkyGradientColors)
        val nebula1Center = Offset(size.width * 0.25f, size.height * 0.28f)
        val nebula1Radius = size.maxDimension * 0.55f
        val nebula1Brush =
          Brush.radialGradient(
            colors = NebulaOneColors,
            center = nebula1Center,
            radius = nebula1Radius,
          )
        val nebula2Center = Offset(size.width * 0.78f, size.height * 0.62f)
        val nebula2Radius = size.maxDimension * 0.50f
        val nebula2Brush =
          Brush.radialGradient(
            colors = NebulaTwoColors,
            center = nebula2Center,
            radius = nebula2Radius,
          )

        onDrawBehind {
          drawRect(brush = skyBrush)
          drawCircle(brush = nebula1Brush, center = nebula1Center, radius = nebula1Radius)
          drawCircle(brush = nebula2Brush, center = nebula2Center, radius = nebula2Radius)
        }
      },
  ) {
    Spacer(
      modifier =
        Modifier.fillMaxSize().then(
          remember(hintBounds) {
            Modifier.drawWithCache {
              val w = size.width
              val h = size.height
              val padX = 12f * density
              val padY = 8f * density
              val featuredCenter =
                if (hintBounds != null) {
                  Offset(w * 0.5f, (hintBounds.top - 13f * density).coerceAtLeast(16f * density))
                } else {
                  Offset(w * 0.5f, h * 0.725f)
                }
              val featuredClearancePx = 22f * density

              val cachedStars =
                Array(stars.size) { i ->
                  val s = stars[i]
                  val rPx = s.radiusDp * density
                  val center =
                    if (i == 0) {
                      featuredCenter
                    } else {
                      var x = s.xFraction * w
                      var y = s.yFraction * h
                      if (hintBounds != null) {
                        val visualR = if (s.isGlint) rPx * 2.4f else rPx
                        val exclLeft = hintBounds.left - padX - visualR
                        val exclRight = hintBounds.right + padX + visualR
                        val exclTop = hintBounds.top - padY - visualR
                        val exclBottom = hintBounds.bottom + padY + visualR

                        if (x in exclLeft..exclRight && y in exclTop..exclBottom) {
                          val dLeft = x - exclLeft
                          val dRight = exclRight - x
                          val dTop = y - exclTop
                          val dBottom = exclBottom - y
                          val minD = minOf(dLeft, dRight, dTop, dBottom)
                          when (minD) {
                            dLeft -> x = exclLeft
                            dRight -> x = exclRight
                            dTop -> {
                              // Keep the area immediately around the centered bright star uncluttered
                              if (hypot(x - featuredCenter.x, exclTop - featuredCenter.y) < featuredClearancePx) {
                                y = exclBottom
                              } else {
                                y = exclTop
                              }
                            }
                            else -> y = exclBottom
                          }
                        } else if (
                          hypot(x - featuredCenter.x, y - featuredCenter.y) < featuredClearancePx * 0.65f
                        ) {
                          // Nudge any star that would overlap the newly moved bright star
                          val sign = if (x >= featuredCenter.x) 1f else -1f
                          x = featuredCenter.x + sign * featuredClearancePx * 0.75f
                        }
                      }
                      Offset(x, y)
                    }
                  CachedStar(
                    center = center,
                    radiusPx = rPx,
                    haloRadiusPx = rPx * 2.6f,
                    armPx = rPx * 2.2f,
                    waistPx = rPx * 0.35f,
                    baseAlpha = s.baseAlpha,
                    twinkleCycles = s.twinkleCycles,
                    phaseOffset = s.phaseOffset,
                    secondaryCycles = s.secondaryCycles,
                    secondaryPhaseOffset = s.secondaryPhaseOffset,
                    tint = s.tint,
                    isGlint = s.isGlint,
                  )
                }
              val glintPath = Path()

              onDrawBehind {
                val phase = phaseState.value
                val waveProgress =
                  if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                    distortionProgressState?.value ?: 0f
                  } else {
                    0f
                  }
                val waveCenter = currentDistortionCenter
                val waveWindow = waveProgress > 0.001f && waveProgress < 0.999f
                val waveStart = currentDistortionStartRadius
                val waveMax = waveStart + max(w, h) * 0.58f
                val waveAmplitude = 20f * density
                val waveLength = 46f * density

                for (i in cachedStars.indices) {
                  val star = cachedStars[i]
                  val primary = sin(phase * star.twinkleCycles + star.phaseOffset)
                  val secondary = sin(phase * star.secondaryCycles + star.secondaryPhaseOffset)
                  val blended = 0.72f * primary + 0.28f * secondary
                  val wave = 0.72f + 0.28f * blended
                  val alpha = (star.baseAlpha * wave).coerceIn(0.08f, 1f)
                  val drawCenter =
                    if (waveWindow && waveCenter != null) {
                      displacePointByWaterWave(
                        point = star.center,
                        center = waveCenter,
                        progress = waveProgress,
                        startRadiusPx = waveStart,
                        maxRadiusPx = waveMax,
                        amplitudePx = waveAmplitude,
                        wavelengthPx = waveLength,
                      )
                    } else {
                      star.center
                    }

                  if (star.isGlint) {
                    val haloScale = 0.94f + 0.12f * (0.5f + 0.5f * blended)
                    drawCircle(
                      color = star.tint,
                      radius = star.haloRadiusPx * haloScale,
                      center = drawCenter,
                      alpha = alpha * 0.22f,
                    )
                    val cx = drawCenter.x
                    val cy = drawCenter.y
                    val arm = star.armPx
                    val waist = star.waistPx
                    glintPath.rewind()
                    glintPath.moveTo(cx, cy - arm)
                    glintPath.lineTo(cx + waist, cy - waist)
                    glintPath.lineTo(cx + arm, cy)
                    glintPath.lineTo(cx + waist, cy + waist)
                    glintPath.lineTo(cx, cy + arm)
                    glintPath.lineTo(cx - waist, cy + waist)
                    glintPath.lineTo(cx - arm, cy)
                    glintPath.lineTo(cx - waist, cy - waist)
                    glintPath.close()
                    drawPath(path = glintPath, color = star.tint, alpha = alpha)
                  } else {
                    drawCircle(
                      color = star.tint,
                      radius = star.radiusPx,
                      center = drawCenter,
                      alpha = alpha,
                    )
                  }
                }
              }
            }
          }
        ),
    )
  }
}
