package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppThemeMode
import com.example.data.local.CoinSide
import com.example.ui.theme.DarkMoonColor
import com.example.ui.theme.DarkMoonCrater
import com.example.ui.theme.DarkMoonHighlight
import com.example.ui.theme.DarkMoonTextColor
import com.example.ui.theme.LightMoonColor
import com.example.ui.theme.LightMoonCrater
import com.example.ui.theme.LightMoonHighlight
import com.example.ui.theme.LightMoonTextColor
import com.example.ui.theme.OrangeSunColor
import com.example.ui.theme.OrangeSunHighlight
import com.example.ui.theme.OrangeSunRay
import com.example.ui.theme.OrangeSunTextColor
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.YellowSunColor
import com.example.ui.theme.YellowSunHighlight
import com.example.ui.theme.YellowSunRay
import com.example.ui.theme.YellowSunTextColor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class LunarCrater(
  val offsetX: Float,
  val offsetY: Float,
  val radiusRatio: Float,
)

private val LightSideCraters =
  listOf(
    LunarCrater(-0.38f, -0.34f, 0.14f),
    LunarCrater(0.42f, -0.26f, 0.10f),
    LunarCrater(-0.46f, 0.22f, 0.11f),
    LunarCrater(0.36f, 0.34f, 0.15f),
    LunarCrater(0.14f, -0.48f, 0.08f),
    LunarCrater(-0.18f, 0.45f, 0.09f),
    LunarCrater(0.50f, 0.04f, 0.07f),
  )

private val DarkSideCraters =
  listOf(
    LunarCrater(0.36f, -0.32f, 0.15f),
    LunarCrater(-0.40f, -0.22f, 0.11f),
    LunarCrater(0.44f, 0.24f, 0.10f),
    LunarCrater(-0.34f, 0.36f, 0.13f),
    LunarCrater(-0.14f, -0.46f, 0.08f),
    LunarCrater(0.20f, 0.46f, 0.09f),
    LunarCrater(-0.50f, 0.06f, 0.07f),
  )

private const val REEDING_NOTCH_COUNT = 48
private val ReedingCos =
  FloatArray(REEDING_NOTCH_COUNT) { i -> cos((2.0 * PI * i) / REEDING_NOTCH_COUNT).toFloat() }
private val ReedingSin =
  FloatArray(REEDING_NOTCH_COUNT) { i -> sin((2.0 * PI * i) / REEDING_NOTCH_COUNT).toFloat() }

private const val SUN_RAY_COUNT = 16
private val SunRayAngles = FloatArray(SUN_RAY_COUNT) { i -> ((2.0 * PI * i) / SUN_RAY_COUNT).toFloat() }

private val LightShadowAmbient = Color(0x66E2E8F0)
private val LightShadowSpot = Color(0x77CBD5E1)
private val DarkShadowAmbient = Color(0x88000000)
private val DarkShadowSpot = Color(0x99000000)

// Night Moon gradients & accents
private val LightRimGradientColors = listOf(LightMoonHighlight, LightMoonColor, Color(0xFF7B899E))
private val LightDiscGradientColors = listOf(Color(0xFFFDFEFF), LightMoonColor, Color(0xFFB8C4D4))
private val DarkRimGradientColors = listOf(DarkMoonHighlight, DarkMoonColor, Color(0xFF070B14))
private val DarkDiscGradientColors = listOf(Color(0xFF28344B), DarkMoonColor, Color(0xFF0A0F1A))

private val LightReedingColor = Color(0xFF64748B).copy(alpha = 0.42f)
private val LightMariaColor1 = LightMoonCrater.copy(alpha = 0.16f)
private val LightMariaColor2 = LightMoonCrater.copy(alpha = 0.13f)
private val LightCraterFill = LightMoonCrater.copy(alpha = 0.26f)
private val LightCraterRim = Color.White.copy(alpha = 0.48f)
private val LightInnerRingColor = Color(0xFF475569).copy(alpha = 0.36f)
private val LightEmblemColor = LightMoonTextColor.copy(alpha = 0.50f)

private val DarkReedingColor = Color(0xFF94A3B8).copy(alpha = 0.34f)
private val DarkMariaColor1 = DarkMoonCrater.copy(alpha = 0.48f)
private val DarkMariaColor2 = DarkMoonCrater.copy(alpha = 0.40f)
private val DarkCraterFill = DarkMoonCrater.copy(alpha = 0.62f)
private val DarkCraterRim = Color(0xFF94A3B8).copy(alpha = 0.26f)
private val DarkCrescentGlowColor = Color(0xFFCBD5E1).copy(alpha = 0.42f)
private val DarkInnerRingColor = Color(0xFF94A3B8).copy(alpha = 0.34f)
private val DarkEmblemColor = DarkMoonTextColor.copy(alpha = 0.62f)

// Day Sun gradients & accents (Yellow Sun vs Orange Sun)
private val YellowSunRayGradientColors = listOf(Color(0xFFFEF08A), YellowSunColor, YellowSunRay)
private val YellowSunRimGradientColors = listOf(YellowSunHighlight, YellowSunColor, Color(0xFFCA8A04))
private val YellowSunDiscGradientColors = listOf(Color(0xFFFFFBEB), YellowSunColor, Color(0xFFF59E0B))
private val YellowSunInnerRingColor = Color(0xFFB45309).copy(alpha = 0.35f)
private val YellowSunFlareColor = Color(0xFFFFFBEB).copy(alpha = 0.35f)
private val YellowSunEmblemColor = YellowSunTextColor.copy(alpha = 0.52f)

private val OrangeSunRayGradientColors = listOf(OrangeSunHighlight, OrangeSunColor, OrangeSunRay)
private val OrangeSunRimGradientColors = listOf(OrangeSunHighlight, OrangeSunColor, Color(0xFF9A3412))
private val OrangeSunDiscGradientColors = listOf(Color(0xFFFFEDD5), OrangeSunColor, Color(0xFFC2410C))
private val OrangeSunInnerRingColor = Color(0xFFFFEDD5).copy(alpha = 0.42f)
private val OrangeSunFlareColor = Color(0xFFFFEDD5).copy(alpha = 0.24f)
private val OrangeSunEmblemColor = OrangeSunTextColor.copy(alpha = 0.68f)

@Composable
fun CoinColorDot(
  color: Color,
  borderColor: Color,
  size: Dp = 12.dp,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .size(size)
        .clip(CircleShape)
        .background(color)
        .border(1.dp, borderColor, CircleShape),
  )
}

@Composable
fun AnimatedFlipCoin(
  targetSide: CoinSide,
  flipBatchId: Long,
  coinIndex: Int,
  sideALabel: String,
  sideBLabel: String,
  coinSize: Dp,
  modifier: Modifier = Modifier,
  themeMode: AppThemeMode = AppThemeMode.NIGHT,
  sharedEdgeAngleState: State<Float>? = null,
  onClick: (() -> Unit)? = null,
) {
  val rotationAnim = remember { Animatable(if (targetSide == CoinSide.A) 0f else 180f) }
  val tossProgressAnim = remember { Animatable(0f) }
  var lastHandledBatchId by remember { mutableLongStateOf(0L) }

  LaunchedEffect(targetSide, flipBatchId) {
    if (flipBatchId == 0L || flipBatchId == lastHandledBatchId) {
      val restingAngle = if (targetSide == CoinSide.A) 0f else 180f
      rotationAnim.snapTo(restingAngle)
      tossProgressAnim.snapTo(0f)
    }
  }

  LaunchedEffect(flipBatchId) {
    if (flipBatchId > 0L && flipBatchId != lastHandledBatchId) {
      lastHandledBatchId = flipBatchId
      val staggerMs = (coinIndex * 24L).coerceAtMost(72L)
      if (staggerMs > 0L) delay(staggerMs)

      val currentNorm = ((rotationAnim.value % 360f) + 360f) % 360f
      rotationAnim.snapTo(currentNorm)

      val fullTurns = 4 + (coinIndex % 2)
      val targetRemainder = if (targetSide == CoinSide.A) 0f else 180f
      val destination = (fullTurns * 360f) + targetRemainder

      val duration = (1050 - staggerMs.toInt()).coerceAtLeast(850)
      tossProgressAnim.snapTo(0f)

      coroutineScope {
        launch {
          rotationAnim.animateTo(
            targetValue = destination,
            animationSpec = tween(durationMillis = duration, easing = FastOutSlowInEasing),
          )
        }
        launch {
          tossProgressAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = duration, easing = FastOutSlowInEasing),
          )
        }
      }
      tossProgressAnim.snapTo(0f)
    }
  }

  val resolvedSideALabel = sideALabel.ifBlank { "Heads" }
  val resolvedSideBLabel = sideBLabel.ifBlank { "Tails" }
  val targetLabel = if (targetSide == CoinSide.A) resolvedSideALabel else resolvedSideBLabel
  val isDayMode = themeMode == AppThemeMode.DAY

  val rayAngleState: State<Float> =
    sharedEdgeAngleState
      ?: rememberInfiniteTransition(label = "coin_edge_spin").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec =
          infiniteRepeatable(
            animation = tween(durationMillis = 56_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
          ),
        label = "coin_edge_angle",
      )

  val density = LocalDensity.current
  val cameraDistPx = remember(density) { with(density) { 14.dp.toPx() } }
  val maxLiftPx = remember(density) { with(density) { (-48.dp).toPx() } }

  val interactionSource = remember { MutableInteractionSource() }
  val clickableMod =
    if (onClick != null) {
      Modifier.clickable(
        interactionSource = interactionSource,
        indication = null,
        role = Role.Button,
        onClick = onClick,
      )
    } else {
      Modifier
    }

  Box(
    contentAlignment = Alignment.Center,
    modifier =
      modifier
        .size(coinSize)
        .semantics {
          contentDescription =
            when (themeMode) {
              AppThemeMode.DAY -> "Sun coin showing $targetLabel"
              AppThemeMode.KOI_POND -> "Lotus coin showing $targetLabel"
              AppThemeMode.BLOOD_ECLIPSE -> "Eclipse coin showing $targetLabel"
              AppThemeMode.NIGHT -> "Moon coin showing $targetLabel"
            }
        }
        .then(clickableMod)
        .graphicsLayer {
          // Read animation states strictly in draw/layer phase -> 0 recompositions during flip
          val rot = rotationAnim.value
          val tossArc = sin(tossProgressAnim.value * PI.toFloat())

          translationY = maxLiftPx * tossArc
          val scale = 1f + (0.20f * tossArc)
          scaleX = scale
          scaleY = scale
          rotationX = rot
          cameraDistance = cameraDistPx
        },
  ) {
    // Both faces stay mounted and flip visibility in graphicsLayer -> 0 recompositions at 90°/270°
    Box(
      contentAlignment = Alignment.Center,
      modifier =
        Modifier.fillMaxSize().graphicsLayer {
          val normAngle = ((rotationAnim.value % 360f) + 360f) % 360f
          alpha = if (normAngle in 90f..270f) 0f else 1f
        },
    ) {
      CoinFaceArt(
        side = CoinSide.A,
        label = resolvedSideALabel,
        coinSize = coinSize,
        themeMode = themeMode,
        rayAngleState = rayAngleState,
      )
    }

    Box(
      contentAlignment = Alignment.Center,
      modifier =
        Modifier.fillMaxSize().graphicsLayer {
          val normAngle = ((rotationAnim.value % 360f) + 360f) % 360f
          alpha = if (normAngle in 90f..270f) 1f else 0f
          rotationX = 180f
        },
    ) {
      CoinFaceArt(
        side = CoinSide.B,
        label = resolvedSideBLabel,
        coinSize = coinSize,
        themeMode = themeMode,
        rayAngleState = rayAngleState,
      )
    }
  }
}

@Composable
fun CoinFaceArt(
  side: CoinSide,
  label: String,
  coinSize: Dp,
  themeMode: AppThemeMode,
  modifier: Modifier = Modifier,
  rayAngleState: State<Float>? = null,
) {
  when (themeMode) {
    AppThemeMode.DAY ->
      SunCoinFaceArt(
        side = side,
        label = label,
        coinSize = coinSize,
        rayAngleState = rayAngleState,
        modifier = modifier,
      )
    AppThemeMode.KOI_POND ->
      LotusCoinFaceArt(
        side = side,
        label = label,
        coinSize = coinSize,
        petalAngleState = rayAngleState,
        modifier = modifier,
      )
    AppThemeMode.BLOOD_ECLIPSE ->
      EclipseCoinFaceArt(
        side = side,
        label = label,
        coinSize = coinSize,
        dialAngleState = rayAngleState,
        modifier = modifier,
      )
    AppThemeMode.NIGHT ->
      LunarCoinFaceArt(
        side = side,
        label = label,
        coinSize = coinSize,
        edgeAngleState = rayAngleState,
        modifier = modifier,
      )
  }
}

@Composable
private fun SunCoinFaceArt(
  side: CoinSide,
  label: String,
  coinSize: Dp,
  modifier: Modifier = Modifier,
  rayAngleState: State<Float>? = null,
) {
  val isYellowSide = side == CoinSide.A
  val faceTextColor = if (isYellowSide) YellowSunTextColor else OrangeSunTextColor
  val sizeFactor = (coinSize.value / 180f).coerceIn(0.42f, 1.3f) * 0.86f
  val baseFontSp =
    when {
      label.length <= 6 -> 26f * sizeFactor
      label.length <= 12 -> 19.5f * sizeFactor
      label.length <= 22 -> 15f * sizeFactor
      else -> 12.5f * sizeFactor
    }.coerceIn(9.5f, 30f)

  val textStyle =
    remember(baseFontSp, isYellowSide) {
      TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = baseFontSp.sp,
        lineHeight = (baseFontSp * 1.15f).sp,
        shadow =
          Shadow(
            color =
              if (isYellowSide) Color.White.copy(alpha = 0.55f)
              else Color(0xFF7C2D12).copy(alpha = 0.65f),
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
          val discRadius = radius * 0.77f
          val innerRadius = discRadius * 0.875f

          val rayBrush =
            Brush.radialGradient(
              colors = if (isYellowSide) YellowSunRayGradientColors else OrangeSunRayGradientColors,
              center = center,
              radius = radius,
            )

          // Build 16 alternating major & minor tapered rays projecting off the sun rim
          val rayBaseR = discRadius * 0.90f
          val raysPath =
            Path().apply {
              for (i in 0 until SUN_RAY_COUNT) {
                val angle = SunRayAngles[i]
                val isMajor = i % 2 == 0
                val tipR = radius * (if (isMajor) 0.99f else 0.90f)
                val halfSpread = if (isMajor) 0.145f else 0.105f

                val leftX = center.x + rayBaseR * cos(angle - halfSpread)
                val leftY = center.y + rayBaseR * sin(angle - halfSpread)
                val tipX = center.x + tipR * cos(angle)
                val tipY = center.y + tipR * sin(angle)
                val rightX = center.x + rayBaseR * cos(angle + halfSpread)
                val rightY = center.y + rayBaseR * sin(angle + halfSpread)

                moveTo(leftX, leftY)
                lineTo(tipX, tipY)
                lineTo(rightX, rightY)
                close()
              }
            }

          val rimBrush =
            Brush.linearGradient(
              colors = if (isYellowSide) YellowSunRimGradientColors else OrangeSunRimGradientColors,
              start = Offset(center.x - discRadius, center.y - discRadius),
              end = Offset(center.x + discRadius, center.y + discRadius),
            )
          val discBrush =
            Brush.radialGradient(
              colors = if (isYellowSide) YellowSunDiscGradientColors else OrangeSunDiscGradientColors,
              center = Offset(center.x - innerRadius * 0.22f, center.y - innerRadius * 0.22f),
              radius = innerRadius * 1.40f,
            )

          val innerRingStroke =
            if (isYellowSide) {
              Stroke(width = (1.7f * sizeFactor).coerceAtLeast(1f))
            } else {
              Stroke(
                width = (1.6f * sizeFactor).coerceAtLeast(1f),
                pathEffect =
                  PathEffect.dashPathEffect(floatArrayOf(8f * sizeFactor, 5f * sizeFactor)),
              )
            }

          // Top mini sun emblem inside the coin
          val emblemY = center.y - discRadius * 0.63f
          val emblemR = (3.6f * sizeFactor).coerceAtLeast(1.8f)
          val emblemTickInner = emblemR * 1.45f
          val emblemTickOuter = emblemR * 2.0f
          val emblemTickStarts =
            Array(8) { i ->
              val a = (i * PI / 4.0).toFloat()
              Offset(center.x + emblemTickInner * cos(a), emblemY + emblemTickInner * sin(a))
            }
          val emblemTickEnds =
            Array(8) { i ->
              val a = (i * PI / 4.0).toFloat()
              Offset(center.x + emblemTickOuter * cos(a), emblemY + emblemTickOuter * sin(a))
            }
          val emblemTickStroke = (1.3f * sizeFactor).coerceAtLeast(0.9f)

          val flareCenter1 = Offset(center.x - innerRadius * 0.26f, center.y - innerRadius * 0.24f)
          val flareCenter2 = Offset(center.x + innerRadius * 0.28f, center.y + innerRadius * 0.28f)

          onDrawBehind {
            // 1. Gently rotating radiating sun rays (read State strictly in draw phase)
            val rayAngle = rayAngleState?.value ?: 0f
            rotate(degrees = rayAngle, pivot = center) {
              drawPath(path = raysPath, brush = rayBrush)
            }

            // 2. Beveled sun rim
            drawCircle(brush = rimBrush, radius = discRadius, center = center)

            // 3. Recessed solar disc
            drawCircle(brush = discBrush, radius = innerRadius, center = center)
            drawCircle(
              color = if (isYellowSide) YellowSunFlareColor else OrangeSunFlareColor,
              radius = innerRadius * 0.42f,
              center = flareCenter1,
            )
            drawCircle(
              color = if (isYellowSide) YellowSunFlareColor else OrangeSunFlareColor,
              radius = innerRadius * 0.30f,
              center = flareCenter2,
            )

            // 4. Inner minted corona ring
            drawCircle(
              color = if (isYellowSide) YellowSunInnerRingColor else OrangeSunInnerRingColor,
              radius = discRadius * 0.80f,
              center = center,
              style = innerRingStroke,
            )

            // 5. Top mini sun emblem
            val emblemColor = if (isYellowSide) YellowSunEmblemColor else OrangeSunEmblemColor
            drawCircle(
              color = emblemColor,
              radius = emblemR,
              center = Offset(center.x, emblemY),
            )
            for (i in 0 until 8) {
              drawLine(
                color = emblemColor,
                start = emblemTickStarts[i],
                end = emblemTickEnds[i],
                strokeWidth = emblemTickStroke,
                cap = StrokeCap.Round,
              )
            }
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

@Composable
private fun LunarCoinFaceArt(
  side: CoinSide,
  label: String,
  coinSize: Dp,
  modifier: Modifier = Modifier,
  edgeAngleState: State<Float>? = null,
) {
  val isLightSide = side == CoinSide.A
  val faceTextColor = if (isLightSide) LightMoonTextColor else DarkMoonTextColor
  val sizeFactor = (coinSize.value / 180f).coerceIn(0.42f, 1.3f)
  val baseFontSp =
    when {
      label.length <= 6 -> 27f * sizeFactor
      label.length <= 12 -> 20f * sizeFactor
      label.length <= 22 -> 15.5f * sizeFactor
      else -> 13f * sizeFactor
    }.coerceIn(10f, 32f)

  val textStyle =
    remember(baseFontSp, isLightSide) {
      TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = baseFontSp.sp,
        lineHeight = (baseFontSp * 1.15f).sp,
        shadow =
          Shadow(
            color =
              if (isLightSide) Color.White.copy(alpha = 0.55f)
              else Color.Black.copy(alpha = 0.65f),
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
          val innerRadius = radius * 0.875f
          val faceClip = Path().apply { addOval(Rect(center, innerRadius)) }

          // Precompute reeding notch endpoints once for this coin size
          val startR = innerRadius + (radius - innerRadius) * 0.15f
          val endR = radius - (radius - innerRadius) * 0.10f
          val reedingStarts = Array(REEDING_NOTCH_COUNT) { i ->
            Offset(center.x + startR * ReedingCos[i], center.y + startR * ReedingSin[i])
          }
          val reedingEnds = Array(REEDING_NOTCH_COUNT) { i ->
            Offset(center.x + endR * ReedingCos[i], center.y + endR * ReedingSin[i])
          }

          val rimBrush =
            Brush.linearGradient(
              colors = if (isLightSide) LightRimGradientColors else DarkRimGradientColors,
              start = Offset.Zero,
              end = Offset(size.width, size.height),
            )
          val discBrush =
            Brush.radialGradient(
              colors = if (isLightSide) LightDiscGradientColors else DarkDiscGradientColors,
              center =
                if (isLightSide) {
                  Offset(center.x - innerRadius * 0.25f, center.y - innerRadius * 0.25f)
                } else {
                  Offset(center.x + innerRadius * 0.20f, center.y - innerRadius * 0.22f)
                },
              radius = innerRadius * 1.45f,
            )

          val craters = if (isLightSide) LightSideCraters else DarkSideCraters
          val craterCenters =
            Array(craters.size) { i ->
              val c = craters[i]
              Offset(center.x + c.offsetX * innerRadius, center.y + c.offsetY * innerRadius)
            }
          val craterRadii = FloatArray(craters.size) { i -> craters[i].radiusRatio * innerRadius }
          val craterRimCenters =
            Array(craters.size) { i ->
              val cr = craterRadii[i]
              val cc = craterCenters[i]
              if (isLightSide) Offset(cc.x + cr * 0.12f, cc.y + cr * 0.12f)
              else Offset(cc.x - cr * 0.10f, cc.y - cr * 0.10f)
            }
          val craterStroke =
            Stroke(
              width =
                if (isLightSide) (1.4f * sizeFactor).coerceAtLeast(1f)
                else (1.3f * sizeFactor).coerceAtLeast(1f),
            )

          val innerRingStroke =
            if (isLightSide) {
              Stroke(width = (1.8f * sizeFactor).coerceAtLeast(1f))
            } else {
              Stroke(
                width = (1.6f * sizeFactor).coerceAtLeast(1f),
                pathEffect =
                  PathEffect.dashPathEffect(floatArrayOf(9f * sizeFactor, 6f * sizeFactor)),
              )
            }

          val maria1Center =
            if (isLightSide) Offset(center.x - innerRadius * 0.28f, center.y - innerRadius * 0.18f)
            else Offset(center.x + innerRadius * 0.24f, center.y - innerRadius * 0.12f)
          val maria2Center =
            if (isLightSide) Offset(center.x + innerRadius * 0.30f, center.y + innerRadius * 0.22f)
            else Offset(center.x - innerRadius * 0.26f, center.y + innerRadius * 0.26f)
          val maria1Radius = innerRadius * (if (isLightSide) 0.42f else 0.44f)
          val maria2Radius = innerRadius * (if (isLightSide) 0.34f else 0.36f)

          val emblemY = center.y - radius * 0.61f

          val crescentTopLeft = Offset(center.x - innerRadius, center.y - innerRadius)
          val crescentSize = Size(innerRadius * 2f, innerRadius * 2f)
          val crescentGlowStroke = Stroke(width = (2.2f * sizeFactor).coerceAtLeast(1.2f))

          val emblemR = (5.2f * sizeFactor).coerceAtLeast(2.4f)
          val emblemTopLeft = Offset(center.x - emblemR, emblemY - emblemR)
          val emblemSize = Size(emblemR * 2f, emblemR * 2f)
          val emblemStroke = Stroke(width = (1.8f * sizeFactor).coerceAtLeast(1f))

          onDrawBehind {
            // 1. Beveled coin rim
            drawCircle(brush = rimBrush, radius = radius, center = center)

            // Reeded notches rotating smoothly along the outer rim
            val edgeAngle = edgeAngleState?.value ?: 0f
            rotate(degrees = edgeAngle, pivot = center) {
              val notchColor = if (isLightSide) LightReedingColor else DarkReedingColor
              for (i in 0 until REEDING_NOTCH_COUNT) {
                drawLine(
                  color = notchColor,
                  start = reedingStarts[i],
                  end = reedingEnds[i],
                  strokeWidth = 1.6f,
                )
              }
            }

            // 2. Recessed lunar disc
            clipPath(faceClip) {
              drawCircle(brush = discBrush, radius = innerRadius, center = center)

              drawCircle(
                color = if (isLightSide) LightMariaColor1 else DarkMariaColor1,
                radius = maria1Radius,
                center = maria1Center,
              )
              drawCircle(
                color = if (isLightSide) LightMariaColor2 else DarkMariaColor2,
                radius = maria2Radius,
                center = maria2Center,
              )

              val fillCol = if (isLightSide) LightCraterFill else DarkCraterFill
              val rimCol = if (isLightSide) LightCraterRim else DarkCraterRim
              val rimRatio = if (isLightSide) 0.86f else 0.88f
              for (i in craters.indices) {
                val cr = craterRadii[i]
                drawCircle(color = fillCol, radius = cr, center = craterCenters[i])
                drawCircle(
                  color = rimCol,
                  radius = cr * rimRatio,
                  center = craterRimCenters[i],
                  style = craterStroke,
                )
              }
            }

            if (!isLightSide) {
              drawArc(
                color = DarkCrescentGlowColor,
                startAngle = 150f,
                sweepAngle = 120f,
                useCenter = false,
                topLeft = crescentTopLeft,
                size = crescentSize,
                style = crescentGlowStroke,
              )
            }

            // 3. Inner minted ring
            drawCircle(
              color = if (isLightSide) LightInnerRingColor else DarkInnerRingColor,
              radius = radius * 0.80f,
              center = center,
              style = innerRingStroke,
            )

            // Top crescent emblem on both faces
            drawArc(
              color = if (isLightSide) LightEmblemColor else DarkEmblemColor,
              startAngle = -55f,
              sweepAngle = 215f,
              useCenter = false,
              topLeft = emblemTopLeft,
              size = emblemSize,
              style = emblemStroke,
            )
          }
        },
    )

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier = Modifier.padding(horizontal = (coinSize * 0.17f)),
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
