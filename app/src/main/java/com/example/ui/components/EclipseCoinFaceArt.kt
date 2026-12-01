package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CoinSide
import com.example.ui.theme.CrimsonCoronaTextColor
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.ShadowedMoonTextColor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class CoronaPlumeLobe(
  val angleRad: Float,
  val offsetFraction: Float,
  val radiusFraction: Float,
  val peakAlpha: Float,
)

private class CachedCoronaLobe(
  val center: Offset,
  val radius: Float,
  val brush: Brush,
)

private val CoronaPlumeLobes =
  listOf(
    CoronaPlumeLobe(angleRad = 0.25f, offsetFraction = 0.14f, radiusFraction = 0.62f, peakAlpha = 0.26f),
    CoronaPlumeLobe(angleRad = 1.18f, offsetFraction = 0.18f, radiusFraction = 0.56f, peakAlpha = 0.22f),
    CoronaPlumeLobe(angleRad = 2.48f, offsetFraction = 0.22f, radiusFraction = 0.66f, peakAlpha = 0.34f),
    CoronaPlumeLobe(angleRad = 3.28f, offsetFraction = 0.15f, radiusFraction = 0.54f, peakAlpha = 0.24f),
    CoronaPlumeLobe(angleRad = 4.12f, offsetFraction = 0.12f, radiusFraction = 0.58f, peakAlpha = 0.20f),
    CoronaPlumeLobe(angleRad = 4.85f, offsetFraction = 0.20f, radiusFraction = 0.64f, peakAlpha = 0.32f),
    CoronaPlumeLobe(angleRad = 5.65f, offsetFraction = 0.16f, radiusFraction = 0.55f, peakAlpha = 0.24f),
    CoronaPlumeLobe(angleRad = 6.08f, offsetFraction = 0.24f, radiusFraction = 0.52f, peakAlpha = 0.22f),
  )

private val CoronaBaseColors =
  listOf(
    Color(0xFF990014),
    Color(0xFFEC0D28),
    Color(0xCC9F0618),
    Color(0x555E0410),
    Color(0x00240005),
  )

private val CoronaWispColors =
  listOf(
    Color(0xFFFF3848),
    Color(0xFFE11D48),
    Color(0x999F1239),
    Color(0x3364071A),
    Color(0x002A0209),
  )

private val TailsCoronaWispColors =
  listOf(
    Color(0xFFFB7185),
    Color(0xFFBE123C),
    Color(0x887F1D3A),
    Color(0x2E4C0519),
    Color(0x001E020B),
  )

private val HeadsRimGradientColors =
  listOf(
    Color(0xFFFF4D5E),
    Color(0xFFB91C1C),
    Color(0xFF450A0A),
  )

private val HeadsDeepBlackCoreColors =
  listOf(
    Color(0xFF060103),
    Color(0xFF020001),
    Color(0xFF000000),
  )

private val TailsRimGradientColors =
  listOf(
    Color(0xFFFF3848),
    Color(0xFFBE123C),
    Color(0xFF1E020B),
  )

private val TailsCrescentGlowColors =
  listOf(
    Color(0xFFC81432),
    Color(0xFF990D27),
    Color(0xFF630718),
    Color(0xFF2D020A),
  )

private val TailsPenumbraShadowStops =
  arrayOf(
    0.00f to Color(0xFF000000),
    0.72f to Color(0xFF020001),
    0.88f to Color(0xFF060103),
    0.94f to Color(0xEB060103),
    0.98f to Color(0x78060103),
    1.00f to Color(0x00060103),
  )

private val HeadsMoltenBloomSweepColors =
  arrayOf(
    0.00f to Color(0x99FF1A30),
    0.16f to Color(0x55B91C1C),
    0.34f to Color(0xCCFF4D5E),
    0.52f to Color(0x66991B1B),
    0.72f to Color(0xAAFF1E38),
    0.88f to Color(0x447F1D1D),
    1.00f to Color(0x99FF1A30),
  )

private val HeadsMoltenRingSweepColors =
  arrayOf(
    0.00f to Color(0xFFFF3347),
    0.18f to Color(0xFFBE123C),
    0.34f to Color(0xFFFF7A85),
    0.52f to Color(0xFFDC2626),
    0.72f to Color(0xFFFF4D5E),
    0.88f to Color(0xFF9F1239),
    1.00f to Color(0xFFFF3347),
  )

private val TailsMoltenRingSweepColors =
  arrayOf(
    0.00f to Color(0xFFE11D48),
    0.22f to Color(0xFF881337),
    0.45f to Color(0xFFFB7185),
    0.70f to Color(0xFF9F1239),
    0.88f to Color(0xFFBE123C),
    1.00f to Color(0xFFE11D48),
  )

private val HeadsMoltenCoreHairline = Color(0xFFFF8590).copy(alpha = 0.78f)
private val TailsMoltenBloomColor = Color(0xFFE11D48).copy(alpha = 0.32f)

private fun buildWispyCoronaLayerPath(
  seed: Long,
  wispCount: Int,
  center: Offset,
  baseR: Float,
  maxRadius: Float,
  minReach: Float,
  maxReach: Float,
): Path {
  val rng = Random(seed)
  val step = (2.0 * PI) / wispCount
  return Path().apply {
    for (i in 0 until wispCount) {
      val angle = (i * step).toFloat() + (rng.nextFloat() - 0.5f) * step.toFloat() * 0.75f
      val reachRatio = minReach + rng.nextFloat() * (maxReach - minReach)
      val tipR = maxRadius * reachRatio
      val startR = baseR * (0.93f + rng.nextFloat() * 0.08f)
      val midR = startR + (tipR - startR) * (0.42f + rng.nextFloat() * 0.16f)
      val upperR = startR + (tipR - startR) * (0.74f + rng.nextFloat() * 0.12f)

      val curlDir = if (rng.nextBoolean()) 1f else -1f
      val midCurl = curlDir * (0.045f + rng.nextFloat() * 0.085f)
      val tipCurl = midCurl * (0.45f + rng.nextFloat() * 0.95f) * (if (rng.nextFloat() < 0.28f) -1f else 1f)

      val startX = center.x + startR * cos(angle)
      val startY = center.y + startR * sin(angle)
      val c1X = center.x + midR * cos(angle + midCurl)
      val c1Y = center.y + midR * sin(angle + midCurl)
      val c2X = center.x + upperR * cos(angle + (midCurl + tipCurl) * 0.55f)
      val c2Y = center.y + upperR * sin(angle + (midCurl + tipCurl) * 0.55f)
      val tipX = center.x + tipR * cos(angle + tipCurl)
      val tipY = center.y + tipR * sin(angle + tipCurl)

      moveTo(startX, startY)
      cubicTo(c1X, c1Y, c2X, c2Y, tipX, tipY)
    }
  }
}

@Composable
fun EclipseCoinFaceArt(
  side: CoinSide,
  label: String,
  coinSize: Dp,
  modifier: Modifier = Modifier,
  dialAngleState: State<Float>? = null,
) {
  val isHeads = side == CoinSide.A
  val faceTextColor = if (isHeads) CrimsonCoronaTextColor else ShadowedMoonTextColor
  val sizeFactor = (coinSize.value / 180f).coerceIn(0.42f, 1.3f) * 0.86f
  val baseFontSp =
    when {
      label.length <= 6 -> 26f * sizeFactor
      label.length <= 12 -> 19.5f * sizeFactor
      label.length <= 22 -> 15f * sizeFactor
      else -> 12.5f * sizeFactor
    }.coerceIn(9.5f, 30f)

  val textStyle =
    remember(baseFontSp, isHeads) {
      TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = baseFontSp.sp,
        lineHeight = (baseFontSp * 1.15f).sp,
        shadow =
          Shadow(
            color =
              if (isHeads) Color(0xFF881337).copy(alpha = 0.78f)
              else Color(0xFF090308).copy(alpha = 0.82f),
            offset = Offset(0f, 1.5f),
            blurRadius = 4f,
          ),
      )
    }

  Box(
    contentAlignment = Alignment.Center,
    modifier = modifier.fillMaxSize(),
  ) {
    Box(
      modifier =
        Modifier.fillMaxSize().drawWithCache {
          val radius = size.minDimension / 2f
          val center = Offset(size.width / 2f, size.height / 2f)
          val discRadius = radius * 0.72f
          val innerRadius = discRadius * 0.885f

          val coronaBaseBrush =
            Brush.radialGradient(
              colorStops =
                arrayOf(
                  0.60f to CoronaBaseColors[0],
                  0.70f to CoronaBaseColors[1],
                  0.79f to CoronaBaseColors[2],
                  0.89f to CoronaBaseColors[3],
                  1.00f to CoronaBaseColors[4],
                ),
              center = center,
              radius = radius * 0.99f,
            )

          val plumeAlphaScale = if (isHeads) 1f else 0.70f
          val cachedLobes =
            Array(CoronaPlumeLobes.size) { i ->
              val lobe = CoronaPlumeLobes[i]
              val lobeCenter =
                Offset(
                  center.x + radius * lobe.offsetFraction * cos(lobe.angleRad),
                  center.y + radius * lobe.offsetFraction * sin(lobe.angleRad),
                )
              val lobeRadius = radius * lobe.radiusFraction
              val lobeColor = if (isHeads) Color(0xFFE10B22) else Color(0xFFB91C3C)
              CachedCoronaLobe(
                center = lobeCenter,
                radius = lobeRadius,
                brush =
                  Brush.radialGradient(
                    colorStops =
                      arrayOf(
                        0.0f to lobeColor.copy(alpha = lobe.peakAlpha * plumeAlphaScale),
                        0.48f to
                          Color(0xFF990617).copy(alpha = lobe.peakAlpha * 0.55f * plumeAlphaScale),
                        1.0f to Color.Transparent,
                      ),
                    center = lobeCenter,
                    radius = lobeRadius,
                  ),
              )
            }

          val wispColors = if (isHeads) CoronaWispColors else TailsCoronaWispColors
          val coronaWispBrush =
            Brush.radialGradient(
              colorStops =
                arrayOf(
                  0.66f to wispColors[0],
                  0.74f to wispColors[1],
                  0.83f to wispColors[2],
                  0.91f to wispColors[3],
                  0.965f to wispColors[4],
                ),
              center = center,
              radius = radius,
            )

          val primaryWispsPath =
            buildWispyCoronaLayerPath(
              seed = 7712026L,
              wispCount = 68,
              center = center,
              baseR = discRadius * 0.97f,
              maxRadius = radius * 0.99f,
              minReach = 0.80f,
              maxReach = 0.975f,
            )
          val secondaryWispsPath =
            buildWispyCoronaLayerPath(
              seed = 9942026L,
              wispCount = 44,
              center = center,
              baseR = discRadius * 0.96f,
              maxRadius = radius * 0.99f,
              minReach = 0.78f,
              maxReach = 0.945f,
            )

          val wideSmokyWispStroke =
            Stroke(width = (5.4f * sizeFactor).coerceAtLeast(2.4f), cap = StrokeCap.Round)
          val midSmokyWispStroke =
            Stroke(width = (2.7f * sizeFactor).coerceAtLeast(1.3f), cap = StrokeCap.Round)
          val fineWispStroke =
            Stroke(width = (1.35f * sizeFactor).coerceAtLeast(0.75f), cap = StrokeCap.Round)

          val rimBrush =
            Brush.linearGradient(
              colors = if (isHeads) HeadsRimGradientColors else TailsRimGradientColors,
              start = Offset(center.x - discRadius, center.y - discRadius),
              end = Offset(center.x + discRadius, center.y + discRadius),
            )

          val moltenBloomSweepBrush =
            Brush.sweepGradient(
              colorStops = HeadsMoltenBloomSweepColors,
              center = center,
            )

          val moltenRingSweepBrush =
            Brush.sweepGradient(
              colorStops = if (isHeads) HeadsMoltenRingSweepColors else TailsMoltenRingSweepColors,
              center = center,
            )

          val discBrush =
            Brush.radialGradient(
              colors = HeadsDeepBlackCoreColors,
              center = center,
              radius = innerRadius * 1.32f,
            )

          val tailsDiscClip = Path().apply { addOval(Rect(center, innerRadius)) }
          val tailsCrescentBrush =
            Brush.radialGradient(
              colors = TailsCrescentGlowColors,
              center = Offset(center.x - innerRadius * 0.56f, center.y - innerRadius * 0.26f),
              radius = innerRadius * 1.55f,
            )
          val tailsPenumbraCenter =
            Offset(center.x + innerRadius * 0.33f, center.y + innerRadius * 0.15f)
          val tailsPenumbraRadius = innerRadius * 0.97f
          val tailsPenumbraBrush =
            Brush.radialGradient(
              colorStops = TailsPenumbraShadowStops,
              center = tailsPenumbraCenter,
              radius = tailsPenumbraRadius,
            )

          val moltenBloomStroke = Stroke(width = (5.6f * sizeFactor).coerceAtLeast(2.8f))
          val moltenRingStroke = Stroke(width = (2.5f * sizeFactor).coerceAtLeast(1.4f))
          val moltenHairlineStroke = Stroke(width = (1.1f * sizeFactor).coerceAtLeast(0.75f))
          val tailsBorderStroke = Stroke(width = (2.0f * sizeFactor).coerceAtLeast(1.15f))

          onDrawBehind {
            val dialAngle = dialAngleState?.value ?: 0f

            // 1. Soft atmospheric red eclipse corona base
            drawCircle(
              brush = coronaBaseBrush,
              radius = radius * 0.99f,
              center = center,
              alpha = if (isHeads) 0.95f else 0.65f,
            )

            // Counter-drifting inner corona wisps for living plasma shimmer
            rotate(degrees = -dialAngle, pivot = center) {
              drawPath(
                path = secondaryWispsPath,
                brush = coronaWispBrush,
                alpha = if (isHeads) 0.24f else 0.16f,
                style = midSmokyWispStroke,
              )
              drawPath(
                path = secondaryWispsPath,
                brush = coronaWispBrush,
                alpha = if (isHeads) 0.40f else 0.26f,
                style = fineWispStroke,
              )
            }

            // 2. Rotating outer corona wisps + entire glowing red eclipse ring rotating around the coin body
            rotate(degrees = dialAngle, pivot = center) {
              for (i in cachedLobes.indices) {
                val lobe = cachedLobes[i]
                drawCircle(
                  brush = lobe.brush,
                  radius = lobe.radius,
                  center = lobe.center,
                )
              }
              drawPath(
                path = primaryWispsPath,
                brush = coronaWispBrush,
                alpha = if (isHeads) 0.24f else 0.18f,
                style = wideSmokyWispStroke,
              )
              drawPath(
                path = primaryWispsPath,
                brush = coronaWispBrush,
                alpha = if (isHeads) 0.42f else 0.30f,
                style = midSmokyWispStroke,
              )
              drawPath(
                path = primaryWispsPath,
                brush = coronaWispBrush,
                alpha = if (isHeads) 0.56f else 0.38f,
                style = fineWispStroke,
              )

              if (isHeads) {
                drawCircle(
                  brush = moltenBloomSweepBrush,
                  radius = discRadius * 1.005f,
                  center = center,
                  style = moltenBloomStroke,
                )
                drawCircle(brush = rimBrush, radius = discRadius, center = center)
                drawCircle(
                  brush = moltenRingSweepBrush,
                  radius = discRadius * 0.985f,
                  center = center,
                  style = moltenRingStroke,
                )
                drawCircle(
                  brush = moltenRingSweepBrush,
                  radius = innerRadius * 1.012f,
                  center = center,
                  style = moltenHairlineStroke,
                )
              } else {
                drawCircle(
                  color = TailsMoltenBloomColor,
                  radius = discRadius * 1.005f,
                  center = center,
                  style = moltenBloomStroke,
                )
                drawCircle(brush = rimBrush, radius = discRadius, center = center)
                drawCircle(
                  brush = moltenRingSweepBrush,
                  radius = discRadius * 0.965f,
                  center = center,
                  style = tailsBorderStroke,
                )
              }
            }

            if (isHeads) {
              // Deep pure-black eclipsed core with a crisp scarlet corona rim
              drawCircle(brush = discBrush, radius = innerRadius, center = center)
              drawCircle(
                color = HeadsMoltenCoreHairline,
                radius = innerRadius * 1.004f,
                center = center,
                style = moltenHairlineStroke,
              )
            } else {
              // Tails: Lighter crimson crescent moon along the left edge over the deep black eclipsed core
              clipPath(tailsDiscClip) {
                drawCircle(brush = tailsCrescentBrush, radius = innerRadius, center = center)
                drawCircle(
                  brush = tailsPenumbraBrush,
                  radius = tailsPenumbraRadius,
                  center = tailsPenumbraCenter,
                )
              }
              drawCircle(
                color = HeadsMoltenCoreHairline,
                radius = innerRadius * 1.004f,
                center = center,
                style = moltenHairlineStroke,
              )
            }
          }
        },
    )

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier = Modifier.padding(horizontal = (coinSize * 0.24f)),
    ) {
      Text(
        text = label,
        color = faceTextColor,
        textAlign = TextAlign.Center,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
        style = textStyle,
      )
    }
  }
}
