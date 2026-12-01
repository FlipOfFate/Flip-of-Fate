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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.sin

private enum class CloudKind {
  SCULPTED_CUMULUS,
  SWEPT_CUMULUS,
  LAYERED_BANK,
  COZY_CLOUDLET,
  CIRRUS_WISP,
}

private data class CloudPalette(
  val topColor: Color,
  val midColor: Color,
  val underColor: Color,
  val shadowColor: Color,
)

private data class SkyCloudSpec(
  val kind: CloudKind,
  val xFraction: Float,
  val yFraction: Float,
  val widthDp: Float,
  val heightDp: Float,
  val alpha: Float,
  val mirrored: Boolean,
  val palette: CloudPalette,
  val swayAmplitudeDp: Float,
  val bobAmplitudeDp: Float,
  val freqMultiplier: Float,
  val phaseOffset: Float,
)

private class CachedSkyCloud(
  val anchorX: Float,
  val anchorY: Float,
  val swayAmplitudePx: Float,
  val bobAmplitudePx: Float,
  val freqMultiplier: Float,
  val phaseOffset: Float,
  val alpha: Float,
  val isCirrus: Boolean,
  val mistPath: Path,
  val bodyPath: Path,
  val highlightPath: Path,
  val secondaryWispPath: Path?,
  val bodyBrush: Brush,
  val highlightBrush: Brush,
  val mistColor: Color,
  val shadowColor: Color,
  val shadowOffsetY: Float,
)

private val DaySkyGradientColors =
  listOf(
    Color(0xFF56A4F5),
    Color(0xFF8CCDFC),
    Color(0xFFCBEAFE),
    Color(0xFFFFEED9),
  )

private val SolarHaloColors =
  listOf(
    Color(0x66FEF3C7),
    Color(0x28FDE68A),
    Color.Transparent,
  )

private val HighSkyPalette =
  CloudPalette(
    topColor = Color(0xFFFFFFFF),
    midColor = Color(0xFFF3F9FF),
    underColor = Color(0xFFD5E8FA),
    shadowColor = Color(0xFF9AC4EA),
  )

private val SunlitDayPalette =
  CloudPalette(
    topColor = Color(0xFFFFFEFA),
    midColor = Color(0xFFFFFBF4),
    underColor = Color(0xFFE3E6F2),
    shadowColor = Color(0xFFB3C7E0),
  )

private val WarmHorizonPalette =
  CloudPalette(
    topColor = Color(0xFFFFFBF4),
    midColor = Color(0xFFFFF4E8),
    underColor = Color(0xFFF4DAC8),
    shadowColor = Color(0xFFE2BCA8),
  )

@Composable
fun SkyscapeBackground(
  modifier: Modifier = Modifier,
  distortionProgressState: State<Float>? = null,
  distortionCenter: Offset? = null,
  distortionStartRadiusPx: Float = 0f,
) {
  val currentDistortionCenter by rememberUpdatedState(distortionCenter)
  val currentDistortionStartRadius by rememberUpdatedState(distortionStartRadiusPx)
  val clouds = remember {
    arrayOf(
      // High-altitude small clouds & wisps near top
      SkyCloudSpec(
        kind = CloudKind.CIRRUS_WISP,
        xFraction = 0.77f,
        yFraction = 0.09f,
        widthDp = 96f,
        heightDp = 18f,
        alpha = 0.50f,
        mirrored = false,
        palette = HighSkyPalette,
        swayAmplitudeDp = 8f,
        bobAmplitudeDp = 1.2f,
        freqMultiplier = 1f,
        phaseOffset = 0.5f,
      ),
      SkyCloudSpec(
        kind = CloudKind.COZY_CLOUDLET,
        xFraction = 0.19f,
        yFraction = 0.13f,
        widthDp = 84f,
        heightDp = 35f,
        alpha = 0.80f,
        mirrored = false,
        palette = HighSkyPalette,
        swayAmplitudeDp = 7f,
        bobAmplitudeDp = 2.0f,
        freqMultiplier = 1f,
        phaseOffset = 1.9f,
      ),
      // Centered cloud gracefully framed right above the sun coin
      SkyCloudSpec(
        kind = CloudKind.SCULPTED_CUMULUS,
        xFraction = 0.485f,
        yFraction = 0.25f,
        widthDp = 132f,
        heightDp = 58f,
        alpha = 0.88f,
        mirrored = false,
        palette = SunlitDayPalette,
        swayAmplitudeDp = 8f,
        bobAmplitudeDp = 2.2f,
        freqMultiplier = 1f,
        phaseOffset = 3.3f,
      ),
      // Mid-sky clouds gradually increasing in size
      SkyCloudSpec(
        kind = CloudKind.CIRRUS_WISP,
        xFraction = 0.18f,
        yFraction = 0.35f,
        widthDp = 128f,
        heightDp = 22f,
        alpha = 0.44f,
        mirrored = true,
        palette = HighSkyPalette,
        swayAmplitudeDp = 9f,
        bobAmplitudeDp = 1.5f,
        freqMultiplier = 2f,
        phaseOffset = 2.6f,
      ),
      SkyCloudSpec(
        kind = CloudKind.COZY_CLOUDLET,
        xFraction = 0.83f,
        yFraction = 0.39f,
        widthDp = 144f,
        heightDp = 58f,
        alpha = 0.84f,
        mirrored = true,
        palette = SunlitDayPalette,
        swayAmplitudeDp = 9f,
        bobAmplitudeDp = 2.5f,
        freqMultiplier = 1f,
        phaseOffset = 4.5f,
      ),
      SkyCloudSpec(
        kind = CloudKind.SWEPT_CUMULUS,
        xFraction = 0.18f,
        yFraction = 0.56f,
        widthDp = 180f,
        heightDp = 76f,
        alpha = 0.86f,
        mirrored = true,
        palette = SunlitDayPalette,
        swayAmplitudeDp = 11f,
        bobAmplitudeDp = 2.8f,
        freqMultiplier = 1f,
        phaseOffset = 5.2f,
      ),
      SkyCloudSpec(
        kind = CloudKind.SCULPTED_CUMULUS,
        xFraction = 0.81f,
        yFraction = 0.63f,
        widthDp = 200f,
        heightDp = 86f,
        alpha = 0.82f,
        mirrored = true,
        palette = WarmHorizonPalette,
        swayAmplitudeDp = 10f,
        bobAmplitudeDp = 2.5f,
        freqMultiplier = 2f,
        phaseOffset = 1.1f,
      ),
      // Largest full cloud banks anchored near the bottom horizon
      SkyCloudSpec(
        kind = CloudKind.LAYERED_BANK,
        xFraction = 0.25f,
        yFraction = 0.78f,
        widthDp = 238f,
        heightDp = 90f,
        alpha = 0.76f,
        mirrored = true,
        palette = WarmHorizonPalette,
        swayAmplitudeDp = 10f,
        bobAmplitudeDp = 2.5f,
        freqMultiplier = 1f,
        phaseOffset = 3.9f,
      ),
      SkyCloudSpec(
        kind = CloudKind.LAYERED_BANK,
        xFraction = 0.72f,
        yFraction = 0.89f,
        widthDp = 276f,
        heightDp = 96f,
        alpha = 0.68f,
        mirrored = false,
        palette = WarmHorizonPalette,
        swayAmplitudeDp = 9f,
        bobAmplitudeDp = 2.0f,
        freqMultiplier = 1f,
        phaseOffset = 5.8f,
      ),
    )
  }

  val infiniteTransition = rememberInfiniteTransition(label = "skyscape_clouds")
  // Read ONLY inside draw phase so 60-120fps animation causes 0 recompositions.
  // All cloud frequencies are integer multiples over [0, 2π] for seamless looping.
  val phaseState =
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 2f * PI.toFloat(),
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 22_000, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "cloud_sway",
    )

  Box(
    modifier =
      modifier.fillMaxSize().drawWithCache {
        val skyBrush = Brush.verticalGradient(colors = DaySkyGradientColors)
        val haloCenter = Offset(size.width * 0.85f, size.height * 0.13f)
        val haloRadius = size.maxDimension * 0.48f
        val haloBrush =
          Brush.radialGradient(
            colors = SolarHaloColors,
            center = haloCenter,
            radius = haloRadius,
          )

        onDrawBehind {
          drawRect(brush = skyBrush)
          drawCircle(brush = haloBrush, center = haloCenter, radius = haloRadius)
        }
      },
  ) {
    Spacer(
      modifier =
        Modifier.fillMaxSize().drawWithCache {
          val w = size.width
          val h = size.height
          val cachedClouds =
            Array(clouds.size) { i ->
              val spec = clouds[i]
              val cw = spec.widthDp * density
              val ch = spec.heightDp * density
              val flipX = if (spec.mirrored) -1f else 1f
              val bodyPath = buildCloudBodyPath(spec.kind, cw, ch, flipX)
              val mistPath =
                Path().apply {
                  addPath(bodyPath)
                  transform(Matrix().apply { scale(1.045f, 1.07f, 1f) })
                }
              val highlightPath = buildCloudHighlightPath(spec.kind, cw, ch, flipX)
              val secondaryWispPath =
                if (spec.kind == CloudKind.CIRRUS_WISP) {
                  buildCirrusSecondaryPath(cw, ch, flipX)
                } else {
                  null
                }

              val bodyBrush =
                if (spec.kind == CloudKind.CIRRUS_WISP) {
                  Brush.horizontalGradient(
                    colorStops =
                      arrayOf(
                        0.00f to Color.Transparent,
                        0.24f to spec.palette.midColor.copy(alpha = 0.85f),
                        0.55f to spec.palette.topColor,
                        0.82f to spec.palette.midColor.copy(alpha = 0.78f),
                        1.00f to Color.Transparent,
                      ),
                    startX = -cw * 0.5f,
                    endX = cw * 0.5f,
                  )
                } else {
                  Brush.verticalGradient(
                    colorStops =
                      arrayOf(
                        0.00f to spec.palette.topColor,
                        0.58f to spec.palette.midColor,
                        1.00f to spec.palette.underColor,
                      ),
                    startY = -ch * 0.5f,
                    endY = ch * 0.45f,
                  )
                }

              val highlightBrush =
                Brush.verticalGradient(
                  colors =
                    listOf(
                      Color.White.copy(alpha = 0.60f),
                      Color.White.copy(alpha = 0.0f),
                    ),
                  startY = -ch * 0.5f,
                  endY = ch * 0.12f,
                )

              CachedSkyCloud(
                anchorX = spec.xFraction * w,
                anchorY = spec.yFraction * h,
                swayAmplitudePx = spec.swayAmplitudeDp * density,
                bobAmplitudePx = spec.bobAmplitudeDp * density,
                freqMultiplier = spec.freqMultiplier,
                phaseOffset = spec.phaseOffset,
                alpha = spec.alpha,
                isCirrus = spec.kind == CloudKind.CIRRUS_WISP,
                mistPath = mistPath,
                bodyPath = bodyPath,
                highlightPath = highlightPath,
                secondaryWispPath = secondaryWispPath,
                bodyBrush = bodyBrush,
                highlightBrush = highlightBrush,
                mistColor = spec.palette.topColor,
                shadowColor = spec.palette.shadowColor,
                shadowOffsetY = 3.5f * density,
              )
            }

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

            for (i in cachedClouds.indices) {
              val cloud = cachedClouds[i]
              val k = cloud.freqMultiplier.toInt().coerceAtLeast(1)
              val primaryAngle = phase * k + cloud.phaseOffset
              val secondaryAngle = phase * (k + 1) + cloud.phaseOffset * 1.7f
              val swayWave = 0.78f * sin(primaryAngle) + 0.22f * sin(secondaryAngle)
              val bobWave = 0.74f * sin(phase * (k + 1) + cloud.phaseOffset + 0.9f) + 0.26f * sin(primaryAngle + 0.4f)
              val baseX = cloud.anchorX + swayWave * cloud.swayAmplitudePx
              val baseY = cloud.anchorY + bobWave * cloud.bobAmplitudePx
              val shifted =
                if (waveWindow && waveCenter != null) {
                  displacePointByWaterWave(
                    point = Offset(baseX, baseY),
                    center = waveCenter,
                    progress = waveProgress,
                    startRadiusPx = waveStart,
                    maxRadiusPx = waveMax,
                    amplitudePx = waveAmplitude,
                    wavelengthPx = waveLength,
                  )
                } else {
                  Offset(baseX, baseY)
                }
              val cx = shifted.x
              val cy = shifted.y
              val dynamicAlpha =
                (cloud.alpha * (0.94f + 0.06f * sin(primaryAngle + 1.2f))).coerceIn(0f, 1f)

              translate(left = cx, top = cy) {
                if (cloud.isCirrus) {
                  drawPath(path = cloud.bodyPath, brush = cloud.bodyBrush, alpha = dynamicAlpha)
                  cloud.secondaryWispPath?.let { wisp ->
                    drawPath(path = wisp, brush = cloud.bodyBrush, alpha = dynamicAlpha * 0.72f)
                  }
                } else {
                  // 1. Soft atmospheric underside shadow veil
                  translate(left = 0f, top = cloud.shadowOffsetY) {
                    drawPath(
                      path = cloud.bodyPath,
                      color = cloud.shadowColor,
                      alpha = dynamicAlpha * 0.22f,
                    )
                  }

                  // 2. Soft feathered outer mist halo
                  drawPath(
                    path = cloud.mistPath,
                    color = cloud.mistColor,
                    alpha = dynamicAlpha * 0.24f,
                  )

                  // 3. Sculpted sunlit body with vertical volume gradient
                  drawPath(
                    path = cloud.bodyPath,
                    brush = cloud.bodyBrush,
                    alpha = dynamicAlpha,
                  )

                  // 4. Internal sunlit upper-ridge bloom clipped inside cloud silhouette
                  clipPath(cloud.bodyPath) {
                    drawPath(
                      path = cloud.highlightPath,
                      brush = cloud.highlightBrush,
                      alpha = dynamicAlpha,
                    )
                  }
                }
              }
            }
          }
        },
    )
  }
}

private fun buildCloudBodyPath(
  kind: CloudKind,
  w: Float,
  h: Float,
  flipX: Float,
): Path {
  fun px(nx: Float): Float = nx * w * flipX
  fun py(ny: Float): Float = ny * h

  return Path().apply {
    when (kind) {
      CloudKind.SCULPTED_CUMULUS -> {
        // Tapered gentle base with smooth asymmetric billowing upper ridges
        moveTo(px(-0.41f), py(0.30f))
        cubicTo(px(-0.50f), py(0.29f), px(-0.51f), py(0.06f), px(-0.39f), py(0.01f))
        cubicTo(px(-0.37f), py(-0.20f), px(-0.20f), py(-0.28f), px(-0.11f), py(-0.18f))
        cubicTo(px(-0.07f), py(-0.46f), px(0.16f), py(-0.50f), px(0.24f), py(-0.22f))
        cubicTo(px(0.36f), py(-0.26f), px(0.49f), py(-0.04f), px(0.46f), py(0.14f))
        cubicTo(px(0.49f), py(0.26f), px(0.42f), py(0.32f), px(0.33f), py(0.31f))
        cubicTo(px(0.14f), py(0.34f), px(-0.18f), py(0.33f), px(-0.41f), py(0.30f))
        close()
      }

      CloudKind.SWEPT_CUMULUS -> {
        // Wind-swept cloud leaning smoothly forward with a trailing wispy tail
        moveTo(px(-0.47f), py(0.26f))
        cubicTo(px(-0.51f), py(0.22f), px(-0.45f), py(0.08f), px(-0.33f), py(0.06f))
        cubicTo(px(-0.28f), py(-0.12f), px(-0.13f), py(-0.19f), px(-0.03f), py(-0.11f))
        cubicTo(px(0.03f), py(-0.44f), px(0.27f), py(-0.47f), px(0.33f), py(-0.14f))
        cubicTo(px(0.45f), py(-0.14f), px(0.51f), py(0.10f), px(0.44f), py(0.24f))
        cubicTo(px(0.36f), py(0.32f), px(0.06f), py(0.31f), px(-0.47f), py(0.26f))
        close()
      }

      CloudKind.LAYERED_BANK -> {
        // Wide, calm multi-ridge cloud bank
        moveTo(px(-0.44f), py(0.27f))
        cubicTo(px(-0.51f), py(0.24f), px(-0.49f), py(0.01f), px(-0.37f), py(-0.02f))
        cubicTo(px(-0.31f), py(-0.32f), px(-0.11f), py(-0.34f), px(-0.04f), py(-0.14f))
        cubicTo(px(0.04f), py(-0.26f), px(0.16f), py(-0.25f), px(0.20f), py(-0.14f))
        cubicTo(px(0.28f), py(-0.36f), px(0.45f), py(-0.22f), px(0.46f), py(0.04f))
        cubicTo(px(0.51f), py(0.16f), px(0.46f), py(0.30f), px(0.36f), py(0.29f))
        cubicTo(px(0.10f), py(0.33f), px(-0.18f), py(0.31f), px(-0.44f), py(0.27f))
        close()
      }

      CloudKind.COZY_CLOUDLET -> {
        // Soft, light mid-sky cloudlet with tapered edges
        moveTo(px(-0.42f), py(0.25f))
        cubicTo(px(-0.51f), py(0.22f), px(-0.48f), py(-0.02f), px(-0.31f), py(-0.04f))
        cubicTo(px(-0.22f), py(-0.38f), px(0.14f), py(-0.42f), px(0.24f), py(-0.11f))
        cubicTo(px(0.42f), py(-0.10f), px(0.50f), py(0.12f), px(0.40f), py(0.24f))
        cubicTo(px(0.20f), py(0.31f), px(-0.18f), py(0.30f), px(-0.42f), py(0.25f))
        close()
      }

      CloudKind.CIRRUS_WISP -> {
        // Graceful tapered brushstroke streak
        moveTo(px(-0.50f), py(0.18f))
        cubicTo(px(-0.25f), py(-0.32f), px(0.15f), py(-0.38f), px(0.50f), py(-0.06f))
        cubicTo(px(0.20f), py(0.04f), px(-0.18f), py(0.28f), px(-0.50f), py(0.18f))
        close()
      }
    }
  }
}

private fun buildCirrusSecondaryPath(w: Float, h: Float, flipX: Float): Path {
  fun px(nx: Float): Float = nx * w * flipX
  fun py(ny: Float): Float = ny * h

  return Path().apply {
    moveTo(px(-0.36f), py(0.42f))
    cubicTo(px(-0.10f), py(0.06f), px(0.22f), py(0.02f), px(0.46f), py(0.22f))
    cubicTo(px(0.18f), py(0.26f), px(-0.08f), py(0.46f), px(-0.36f), py(0.42f))
    close()
  }
}

private fun buildCloudHighlightPath(
  kind: CloudKind,
  w: Float,
  h: Float,
  flipX: Float,
): Path {
  fun px(nx: Float): Float = nx * w * flipX
  fun py(ny: Float): Float = ny * h

  return Path().apply {
    when (kind) {
      CloudKind.SCULPTED_CUMULUS -> {
        moveTo(px(-0.38f), py(0.02f))
        cubicTo(px(-0.34f), py(-0.20f), px(-0.18f), py(-0.26f), px(-0.09f), py(-0.16f))
        cubicTo(px(-0.05f), py(-0.44f), px(0.16f), py(-0.48f), px(0.24f), py(-0.20f))
        cubicTo(px(0.36f), py(-0.24f), px(0.46f), py(-0.02f), px(0.42f), py(0.10f))
        cubicTo(px(0.22f), py(0.02f), px(-0.12f), py(0.04f), px(-0.38f), py(0.02f))
        close()
      }

      CloudKind.SWEPT_CUMULUS -> {
        moveTo(px(-0.30f), py(0.04f))
        cubicTo(px(-0.24f), py(-0.12f), px(-0.10f), py(-0.16f), px(-0.01f), py(-0.09f))
        cubicTo(px(0.05f), py(-0.42f), px(0.27f), py(-0.45f), px(0.33f), py(-0.12f))
        cubicTo(px(0.43f), py(-0.12f), px(0.48f), py(0.06f), px(0.40f), py(0.12f))
        cubicTo(px(0.18f), py(0.04f), px(-0.08f), py(0.06f), px(-0.30f), py(0.04f))
        close()
      }

      CloudKind.LAYERED_BANK -> {
        moveTo(px(-0.36f), py(-0.01f))
        cubicTo(px(-0.29f), py(-0.30f), px(-0.10f), py(-0.32f), px(-0.03f), py(-0.12f))
        cubicTo(px(0.05f), py(-0.24f), px(0.16f), py(-0.23f), px(0.20f), py(-0.12f))
        cubicTo(px(0.28f), py(-0.34f), px(0.44f), py(-0.20f), px(0.44f), py(0.04f))
        cubicTo(px(0.20f), py(-0.02f), px(-0.12f), py(0.02f), px(-0.36f), py(-0.01f))
        close()
      }

      CloudKind.COZY_CLOUDLET -> {
        moveTo(px(-0.32f), py(-0.02f))
        cubicTo(px(-0.21f), py(-0.36f), px(0.14f), py(-0.40f), px(0.24f), py(-0.09f))
        cubicTo(px(0.39f), py(-0.08f), px(0.45f), py(0.06f), px(0.38f), py(0.12f))
        cubicTo(px(0.15f), py(0.02f), px(-0.12f), py(0.04f), px(-0.32f), py(-0.02f))
        close()
      }

      CloudKind.CIRRUS_WISP -> Unit
    }
  }
}
