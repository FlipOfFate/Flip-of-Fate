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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CoinSide
import com.example.ui.theme.JadeLotusColor
import com.example.ui.theme.JadeLotusHighlight
import com.example.ui.theme.JadeLotusPetal
import com.example.ui.theme.JadeLotusTextColor
import com.example.ui.theme.KoiGoldColor
import com.example.ui.theme.KoiGoldHighlight
import com.example.ui.theme.KoiGoldPetal
import com.example.ui.theme.KoiGoldTextColor
import com.example.ui.theme.OutfitFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val LOTUS_PETAL_COUNT = 12
private val LotusPetalAngles =
  FloatArray(LOTUS_PETAL_COUNT) { i -> ((2.0 * PI * i) / LOTUS_PETAL_COUNT).toFloat() }

private val JadePetalGradientColors = listOf(Color(0xFFFEF3C7), JadeLotusPetal, Color(0xFFB45309))
private val JadeRimGradientColors = listOf(JadeLotusHighlight, JadeLotusPetal, Color(0xFF047857))
private val JadeDiscGradientColors = listOf(Color(0xFFD1FAE5), JadeLotusColor, Color(0xFF047857))
private val JadeInnerRingColor = Color(0xFF064E3B).copy(alpha = 0.42f)
private val JadeRippleRingColor = Color(0xFFECFDF5).copy(alpha = 0.24f)
private val JadeEmblemColor = JadeLotusTextColor.copy(alpha = 0.56f)

private val KoiGoldPetalGradientColors = listOf(Color(0xFFA7F3D0), KoiGoldPetal, Color(0xFF065F46))
private val KoiGoldRimGradientColors = listOf(KoiGoldHighlight, KoiGoldColor, Color(0xFF78350F))
private val KoiGoldDiscGradientColors = listOf(Color(0xFFFEF08A), KoiGoldColor, Color(0xFF92400E))
private val KoiGoldInnerRingColor = Color(0xFFFEF3C7).copy(alpha = 0.48f)
private val KoiGoldRippleRingColor = Color(0xFFFFFBEB).copy(alpha = 0.20f)
private val KoiGoldEmblemColor = KoiGoldTextColor.copy(alpha = 0.72f)

@Composable
fun LotusCoinFaceArt(
  side: CoinSide,
  label: String,
  coinSize: Dp,
  modifier: Modifier = Modifier,
  petalAngleState: State<Float>? = null,
) {
  val isJadeSide = side == CoinSide.A
  val faceTextColor = if (isJadeSide) JadeLotusTextColor else KoiGoldTextColor
  val sizeFactor = (coinSize.value / 180f).coerceIn(0.42f, 1.3f) * 0.86f
  val baseFontSp =
    when {
      label.length <= 6 -> 26f * sizeFactor
      label.length <= 12 -> 19.5f * sizeFactor
      label.length <= 22 -> 15f * sizeFactor
      else -> 12.5f * sizeFactor
    }.coerceIn(9.5f, 30f)

  val textStyle =
    remember(baseFontSp, isJadeSide) {
      TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = baseFontSp.sp,
        lineHeight = (baseFontSp * 1.15f).sp,
        shadow =
          Shadow(
            color =
              if (isJadeSide) Color.White.copy(alpha = 0.50f)
              else Color(0xFF451A03).copy(alpha = 0.70f),
            offset = Offset(0f, 1.5f),
            blurRadius = 3f,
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
          val discRadius = radius * 0.78f
          val innerRadius = discRadius * 0.875f

          val petalBrush =
            Brush.radialGradient(
              colors = if (isJadeSide) JadePetalGradientColors else KoiGoldPetalGradientColors,
              center = center,
              radius = radius,
            )

          // Build 12 layered lotus petals gracefully curving off the outer rim
          val petalBaseR = discRadius * 0.90f
          val petalsPath =
            Path().apply {
              for (i in 0 until LOTUS_PETAL_COUNT) {
                val angle = LotusPetalAngles[i]
                val isMajor = i % 2 == 0
                val tipR = radius * (if (isMajor) 0.99f else 0.92f)
                val halfSpread = if (isMajor) 0.21f else 0.16f
                val midR = discRadius + (tipR - discRadius) * 0.52f

                val leftX = center.x + petalBaseR * cos(angle - halfSpread)
                val leftY = center.y + petalBaseR * sin(angle - halfSpread)
                val ctrlLeftX = center.x + midR * cos(angle - halfSpread * 0.95f)
                val ctrlLeftY = center.y + midR * sin(angle - halfSpread * 0.95f)
                val tipX = center.x + tipR * cos(angle)
                val tipY = center.y + tipR * sin(angle)
                val ctrlRightX = center.x + midR * cos(angle + halfSpread * 0.95f)
                val ctrlRightY = center.y + midR * sin(angle + halfSpread * 0.95f)
                val rightX = center.x + petalBaseR * cos(angle + halfSpread)
                val rightY = center.y + petalBaseR * sin(angle + halfSpread)

                moveTo(leftX, leftY)
                quadraticTo(ctrlLeftX, ctrlLeftY, tipX, tipY)
                quadraticTo(ctrlRightX, ctrlRightY, rightX, rightY)
                close()
              }
            }

          val rimBrush =
            Brush.linearGradient(
              colors = if (isJadeSide) JadeRimGradientColors else KoiGoldRimGradientColors,
              start = Offset(center.x - discRadius, center.y - discRadius),
              end = Offset(center.x + discRadius, center.y + discRadius),
            )

          val discBrush =
            Brush.radialGradient(
              colors = if (isJadeSide) JadeDiscGradientColors else KoiGoldDiscGradientColors,
              center = Offset(center.x - innerRadius * 0.22f, center.y - innerRadius * 0.22f),
              radius = innerRadius * 1.42f,
            )

          val innerRingStroke =
            if (isJadeSide) {
              Stroke(width = (1.7f * sizeFactor).coerceAtLeast(1f))
            } else {
              Stroke(
                width = (1.6f * sizeFactor).coerceAtLeast(1f),
                pathEffect =
                  PathEffect.dashPathEffect(floatArrayOf(8f * sizeFactor, 5f * sizeFactor)),
              )
            }
          val rippleStroke = Stroke(width = (1.1f * sizeFactor).coerceAtLeast(0.8f))

          // Top 3-petal lotus emblem
          val emblemY = center.y - discRadius * 0.62f
          val emblemH = (8.5f * sizeFactor).coerceAtLeast(4f)
          val emblemPath =
            Path().apply {
              // Center petal
              moveTo(center.x, emblemY + emblemH * 0.42f)
              quadraticTo(
                center.x - emblemH * 0.34f,
                emblemY - emblemH * 0.10f,
                center.x,
                emblemY - emblemH * 0.58f,
              )
              quadraticTo(
                center.x + emblemH * 0.34f,
                emblemY - emblemH * 0.10f,
                center.x,
                emblemY + emblemH * 0.42f,
              )
              // Left petal
              moveTo(center.x, emblemY + emblemH * 0.42f)
              quadraticTo(
                center.x - emblemH * 0.72f,
                emblemY + emblemH * 0.18f,
                center.x - emblemH * 0.62f,
                emblemY - emblemH * 0.26f,
              )
              quadraticTo(
                center.x - emblemH * 0.26f,
                emblemY - emblemH * 0.04f,
                center.x,
                emblemY + emblemH * 0.42f,
              )
              // Right petal
              moveTo(center.x, emblemY + emblemH * 0.42f)
              quadraticTo(
                center.x + emblemH * 0.72f,
                emblemY + emblemH * 0.18f,
                center.x + emblemH * 0.62f,
                emblemY - emblemH * 0.26f,
              )
              quadraticTo(
                center.x + emblemH * 0.26f,
                emblemY - emblemH * 0.04f,
                center.x,
                emblemY + emblemH * 0.42f,
              )
            }

          onDrawBehind {
            // 1. Rotating outer lotus petals
            val petalAngle = petalAngleState?.value ?: 0f
            rotate(degrees = petalAngle, pivot = center) {
              drawPath(path = petalsPath, brush = petalBrush)
            }

            // 2. Beveled jade-and-gold rim
            drawCircle(brush = rimBrush, radius = discRadius, center = center)

            // 3. Recessed lotus disc
            drawCircle(brush = discBrush, radius = innerRadius, center = center)

            // Subtle concentric pond ripple rings inside the disc
            val rippleColor = if (isJadeSide) JadeRippleRingColor else KoiGoldRippleRingColor
            drawCircle(
              color = rippleColor,
              radius = innerRadius * 0.74f,
              center = center,
              style = rippleStroke,
            )
            drawCircle(
              color = rippleColor,
              radius = innerRadius * 0.50f,
              center = center,
              style = rippleStroke,
            )

            // 4. Inner minted ring
            drawCircle(
              color = if (isJadeSide) JadeInnerRingColor else KoiGoldInnerRingColor,
              radius = discRadius * 0.80f,
              center = center,
              style = innerRingStroke,
            )

            // 5. Top 3-petal lotus emblem
            val emblemColor = if (isJadeSide) JadeEmblemColor else KoiGoldEmblemColor
            drawPath(
              path = emblemPath,
              color = emblemColor,
              style = Stroke(width = (1.4f * sizeFactor).coerceAtLeast(0.9f), cap = StrokeCap.Round),
            )
          }
        },
    )

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier = Modifier.padding(horizontal = (coinSize * 0.22f)),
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
