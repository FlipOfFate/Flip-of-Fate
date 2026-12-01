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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin

private data class LilyPadSpec(
  val xFraction: Float,
  val yFraction: Float,
  val radiusDp: Float,
  val baseAngleDeg: Float,
  val notchAngleDeg: Float,
  val driftXDp: Float,
  val driftYDp: Float,
  val driftCyclesX: Int,
  val driftCyclesY: Int,
  val swayCycles: Int,
  val phaseOffset: Float,
  val hasLotusBlossom: Boolean,
  val alpha: Float,
)

private enum class KoiPatternStyle {
  KOHAKU_BLOTCHES,
  SHIMMER_STREAKS,
  SAKURA_SPECKLED,
}

private data class KoiSpec(
  val centerXFraction: Float,
  val centerYFraction: Float,
  val orbitRxFraction: Float,
  val orbitRyFraction: Float,
  val lengthDp: Float,
  val speedMultiplier: Float,
  val swimCycles: Int,
  val phaseOffset: Float,
  val bodyColor: Color,
  val accentColor: Color,
  val secondaryColor: Color,
  val finColor: Color,
  val patternStyle: KoiPatternStyle,
  val alpha: Float,
)

private class CachedLilyPad(
  val anchorX: Float,
  val anchorY: Float,
  val driftXPx: Float,
  val driftYPx: Float,
  val driftCyclesX: Int,
  val driftCyclesY: Int,
  val swayCycles: Int,
  val phaseOffset: Float,
  val baseAngleDeg: Float,
  val alpha: Float,
  val radiusPx: Float,
  val padPath: Path,
  val padBrush: Brush,
  val veinColor: Color,
  val veinStarts: Array<Offset>,
  val veinEnds: Array<Offset>,
  val hasLotusBlossom: Boolean,
  val lotusPath: Path?,
)

private class CachedKoi(
  val centerX: Float,
  val centerY: Float,
  val orbitRx: Float,
  val orbitRy: Float,
  val speedMultiplier: Float,
  val swimCycles: Int,
  val phaseOffset: Float,
  val lengthPx: Float,
  val bodyColor: Color,
  val accentColor: Color,
  val secondaryColor: Color,
  val finColor: Color,
  val patternStyle: KoiPatternStyle,
  val alpha: Float,
)

private const val KOI_SPINE_STATIONS = 9

private val KoiHalfWidthProfile =
  floatArrayOf(
    0.024f, // snout base
    0.126f, // head / cheeks
    0.160f, // broad shoulders
    0.146f, // upper torso
    0.116f, // mid torso
    0.082f, // lower torso
    0.052f, // taper
    0.030f, // peduncle
    0.022f, // tail base
  )

private val PondGradientColors =
  listOf(
    Color(0xFF031714),
    Color(0xFF062A25),
    Color(0xFF093630),
    Color(0xFF031613),
  )

private val CausticGlow1Colors = listOf(Color(0x362DD4BF), Color.Transparent)
private val CausticGlow2Colors = listOf(Color(0x2CFACC15), Color.Transparent)

private val LilyPadOuterColor = Color(0xFF14532D)
private val LilyPadInnerColor = Color(0xFF22C55E).copy(alpha = 0.58f)
private val LilyPadVeinColor = Color(0xFF86EFAC).copy(alpha = 0.28f)
private val LotusPetalColor = Color(0xFFFDA4AF)
private val LotusCoreColor = Color(0xFFFDE047)
private val KoiEyeColor = Color(0xFF071512)

@Composable
fun PondBackground(
  modifier: Modifier = Modifier,
  distortionProgressState: State<Float>? = null,
  distortionCenter: Offset? = null,
  distortionStartRadiusPx: Float = 0f,
) {
  val currentDistortionCenter by rememberUpdatedState(distortionCenter)
  val currentDistortionStartRadius by rememberUpdatedState(distortionStartRadiusPx)

  val lilyPads = remember {
    arrayOf(
      // Top-left pad moved cleanly below the stats bar
      LilyPadSpec(
        xFraction = 0.14f,
        yFraction = 0.28f,
        radiusDp = 33f,
        baseAngleDeg = -28f,
        notchAngleDeg = 42f,
        driftXDp = 6f,
        driftYDp = 4f,
        driftCyclesX = 1,
        driftCyclesY = 2,
        swayCycles = 1,
        phaseOffset = 0.4f,
        hasLotusBlossom = true,
        alpha = 0.78f,
      ),
      // Top pad positioned slightly right of center, centered between Tails and Reset above the stats bar
      LilyPadSpec(
        xFraction = 0.62f,
        yFraction = 0.088f,
        radiusDp = 24f,
        baseAngleDeg = 64f,
        notchAngleDeg = 140f,
        driftXDp = 4.5f,
        driftYDp = 2.5f,
        driftCyclesX = 2,
        driftCyclesY = 1,
        swayCycles = 2,
        phaseOffset = 1.8f,
        hasLotusBlossom = false,
        alpha = 0.70f,
      ),
      // Upper-right pad filling the negative space right below the stats bar / reset button
      LilyPadSpec(
        xFraction = 0.82f,
        yFraction = 0.26f,
        radiusDp = 23f,
        baseAngleDeg = -18f,
        notchAngleDeg = 250f,
        driftXDp = 5f,
        driftYDp = 3.5f,
        driftCyclesX = 2,
        driftCyclesY = 2,
        swayCycles = 1,
        phaseOffset = 2.7f,
        hasLotusBlossom = false,
        alpha = 0.66f,
      ),
      LilyPadSpec(
        xFraction = 0.12f,
        yFraction = 0.68f,
        radiusDp = 29f,
        baseAngleDeg = 12f,
        notchAngleDeg = 295f,
        driftXDp = 6f,
        driftYDp = 4f,
        driftCyclesX = 1,
        driftCyclesY = 3,
        swayCycles = 1,
        phaseOffset = 3.2f,
        hasLotusBlossom = false,
        alpha = 0.72f,
      ),
      LilyPadSpec(
        xFraction = 0.86f,
        yFraction = 0.73f,
        radiusDp = 40f,
        baseAngleDeg = -45f,
        notchAngleDeg = 210f,
        driftXDp = 7f,
        driftYDp = 4.5f,
        driftCyclesX = 2,
        driftCyclesY = 2,
        swayCycles = 1,
        phaseOffset = 4.6f,
        hasLotusBlossom = true,
        alpha = 0.80f,
      ),
      LilyPadSpec(
        xFraction = 0.74f,
        yFraction = 0.88f,
        radiusDp = 24f,
        baseAngleDeg = 110f,
        notchAngleDeg = 60f,
        driftXDp = 5f,
        driftYDp = 3f,
        driftCyclesX = 1,
        driftCyclesY = 2,
        swayCycles = 2,
        phaseOffset = 5.5f,
        hasLotusBlossom = false,
        alpha = 0.62f,
      ),
    )
  }

  val koiSpecs = remember {
    arrayOf(
      KoiSpec(
        centerXFraction = 0.48f,
        centerYFraction = 0.42f,
        orbitRxFraction = 0.32f,
        orbitRyFraction = 0.22f,
        lengthDp = 64f,
        speedMultiplier = 1f,
        swimCycles = 10,
        phaseOffset = 0.6f,
        bodyColor = Color(0xFFFFF1F2),
        accentColor = Color(0xFFF97316),
        secondaryColor = Color(0xFFFB7185),
        finColor = Color(0xFFFDE68A),
        patternStyle = KoiPatternStyle.KOHAKU_BLOTCHES,
        alpha = 0.48f,
      ),
      KoiSpec(
        centerXFraction = 0.54f,
        centerYFraction = 0.56f,
        orbitRxFraction = 0.36f,
        orbitRyFraction = 0.24f,
        lengthDp = 54f,
        speedMultiplier = -1f,
        swimCycles = 11,
        phaseOffset = 3.5f,
        bodyColor = Color(0xFFF59E0B),
        accentColor = Color(0xFFFEF3C7),
        secondaryColor = Color(0xFFB45309),
        finColor = Color(0xFFFFFBEB),
        patternStyle = KoiPatternStyle.SHIMMER_STREAKS,
        alpha = 0.42f,
      ),
      KoiSpec(
        centerXFraction = 0.36f,
        centerYFraction = 0.28f,
        orbitRxFraction = 0.24f,
        orbitRyFraction = 0.14f,
        lengthDp = 44f,
        speedMultiplier = 1f,
        swimCycles = 12,
        phaseOffset = 2.1f,
        bodyColor = Color(0xFFFDA4AF),
        accentColor = Color(0xFFFFFFFF),
        secondaryColor = Color(0xFFE11D48),
        finColor = Color(0xFFFFE4E6),
        patternStyle = KoiPatternStyle.SAKURA_SPECKLED,
        alpha = 0.38f,
      ),
    )
  }

  val infiniteTransition = rememberInfiniteTransition(label = "pond_animation")
  val phaseState =
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 2f * PI.toFloat(),
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 22_000, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "pond_phase",
    )

  Box(
    modifier =
      modifier.fillMaxSize().drawWithCache {
        val pondBrush = Brush.verticalGradient(colors = PondGradientColors)
        val glow1Center = Offset(size.width * 0.26f, size.height * 0.24f)
        val glow1Radius = size.maxDimension * 0.52f
        val glow1Brush =
          Brush.radialGradient(
            colors = CausticGlow1Colors,
            center = glow1Center,
            radius = glow1Radius,
          )
        val glow2Center = Offset(size.width * 0.78f, size.height * 0.66f)
        val glow2Radius = size.maxDimension * 0.45f
        val glow2Brush =
          Brush.radialGradient(
            colors = CausticGlow2Colors,
            center = glow2Center,
            radius = glow2Radius,
          )

        onDrawBehind {
          drawRect(brush = pondBrush)
          drawCircle(brush = glow1Brush, center = glow1Center, radius = glow1Radius)
          drawCircle(brush = glow2Brush, center = glow2Center, radius = glow2Radius)
        }
      },
  ) {
    Spacer(
      modifier =
        Modifier.fillMaxSize().drawWithCache {
          val w = size.width
          val h = size.height

          val cachedKoi =
            Array(koiSpecs.size) { i ->
              val k = koiSpecs[i]
              CachedKoi(
                centerX = k.centerXFraction * w,
                centerY = k.centerYFraction * h,
                orbitRx = k.orbitRxFraction * w,
                orbitRy = k.orbitRyFraction * h,
                speedMultiplier = k.speedMultiplier,
                swimCycles = k.swimCycles,
                phaseOffset = k.phaseOffset,
                lengthPx = k.lengthDp * density,
                bodyColor = k.bodyColor,
                accentColor = k.accentColor,
                secondaryColor = k.secondaryColor,
                finColor = k.finColor,
                patternStyle = k.patternStyle,
                alpha = k.alpha,
              )
            }

          val cachedPads =
            Array(lilyPads.size) { i ->
              val p = lilyPads[i]
              val rPx = p.radiusDp * density
              val notchHalfDeg = 16f
              val padPath =
                Path().apply {
                  moveTo(0f, 0f)
                  arcTo(
                    rect = Rect(-rPx, -rPx, rPx, rPx),
                    startAngleDegrees = p.notchAngleDeg + notchHalfDeg,
                    sweepAngleDegrees = 360f - notchHalfDeg * 2f,
                    forceMoveTo = false,
                  )
                  close()
                }
              val padBrush =
                Brush.radialGradient(
                  colors = listOf(LilyPadInnerColor, LilyPadOuterColor),
                  center = Offset(-rPx * 0.15f, -rPx * 0.15f),
                  radius = rPx * 1.15f,
                )

              val veinAngles = floatArrayOf(0f, 65f, 130f, 195f, 260f, 315f)
              val veinStarts = Array(veinAngles.size) { Offset.Zero }
              val veinEnds =
                Array(veinAngles.size) { idx ->
                  val rad = ((p.notchAngleDeg + 45f + veinAngles[idx]) * PI / 180.0).toFloat()
                  Offset(cos(rad) * rPx * 0.78f, sin(rad) * rPx * 0.78f)
                }

              val lotusPath =
                if (p.hasLotusBlossom) {
                  val lr = rPx * 0.42f
                  Path().apply {
                    for (petal in 0 until 8) {
                      val a = (petal * 2.0 * PI / 8.0).toFloat()
                      val perp = a + (PI / 2.0).toFloat()
                      val tipX = cos(a) * lr
                      val tipY = sin(a) * lr
                      val ctrlDist = lr * 0.52f
                      val ctrlSpread = lr * 0.30f
                      moveTo(0f, 0f)
                      quadraticTo(
                        cos(a) * ctrlDist + cos(perp) * ctrlSpread,
                        sin(a) * ctrlDist + sin(perp) * ctrlSpread,
                        tipX,
                        tipY,
                      )
                      quadraticTo(
                        cos(a) * ctrlDist - cos(perp) * ctrlSpread,
                        sin(a) * ctrlDist - sin(perp) * ctrlSpread,
                        0f,
                        0f,
                      )
                      close()
                    }
                  }
                } else {
                  null
                }

              CachedLilyPad(
                anchorX = p.xFraction * w,
                anchorY = p.yFraction * h,
                driftXPx = p.driftXDp * density,
                driftYPx = p.driftYDp * density,
                driftCyclesX = p.driftCyclesX,
                driftCyclesY = p.driftCyclesY,
                swayCycles = p.swayCycles,
                phaseOffset = p.phaseOffset,
                baseAngleDeg = p.baseAngleDeg,
                alpha = p.alpha,
                radiusPx = rPx,
                padPath = padPath,
                padBrush = padBrush,
                veinColor = LilyPadVeinColor,
                veinStarts = veinStarts,
                veinEnds = veinEnds,
                hasLotusBlossom = p.hasLotusBlossom,
                lotusPath = lotusPath,
              )
            }

          val koiPath = Path()
          val koiTailPath = Path()
          val koiFinPath = Path()
          val koiDorsalPath = Path()
          val koiMarkingPath = Path()
          val koiSecondaryMarkingPath = Path()
          val spineX = FloatArray(KOI_SPINE_STATIONS)
          val spineY = FloatArray(KOI_SPINE_STATIONS)
          val tanX = FloatArray(KOI_SPINE_STATIONS)
          val tanY = FloatArray(KOI_SPINE_STATIONS)
          val normX = FloatArray(KOI_SPINE_STATIONS)
          val normY = FloatArray(KOI_SPINE_STATIONS)
          val leftX = FloatArray(KOI_SPINE_STATIONS)
          val leftY = FloatArray(KOI_SPINE_STATIONS)
          val rightX = FloatArray(KOI_SPINE_STATIONS)
          val rightY = FloatArray(KOI_SPINE_STATIONS)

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

            // 1. Ambient expanding pond water ripples (smooth fade-in and fade-out at loop boundaries)
            for (rIdx in 0 until 2) {
              val ringT = ((phase / (2f * PI.toFloat())) + rIdx * 0.5f) % 1f
              val ringCenter =
                if (rIdx == 0) Offset(w * 0.24f, h * 0.28f) else Offset(w * 0.78f, h * 0.72f)
              val ringRadius = (18f + 95f * ringT) * density
              val ringAlpha = sin(ringT * PI.toFloat()).coerceAtLeast(0f) * 0.13f
              drawCircle(
                color = Color(0xFF5EEAD4),
                radius = ringRadius,
                center = ringCenter,
                alpha = ringAlpha,
                style = Stroke(width = 1.2f * density),
              )
            }

            // 2. Articulated spine-bending koi fish swimming beneath the lily pads
            for (i in cachedKoi.indices) {
              val koi = cachedKoi[i]
              val len = koi.lengthPx
              val stepArcPx = len / (KOI_SPINE_STATIONS - 1).toFloat()
              val swimPhase = phase * koi.swimCycles + koi.phaseOffset
              val headT = phase * koi.speedMultiplier + koi.phaseOffset

              val headRawX = koi.centerX + cos(headT) * koi.orbitRx
              val headRawY = koi.centerY + sin(headT * 2f) * (koi.orbitRy * 0.55f)
              val rippleShift =
                if (waveWindow && waveCenter != null) {
                  val shifted =
                    displacePointByWaterWave(
                      point = Offset(headRawX, headRawY),
                      center = waveCenter,
                      progress = waveProgress,
                      startRadiusPx = waveStart,
                      maxRadiusPx = waveMax,
                      amplitudePx = waveAmplitude,
                      wavelengthPx = waveLength,
                    )
                  Offset(shifted.x - headRawX, shifted.y - headRawY)
                } else {
                  Offset.Zero
                }

              // March backward along the exact curve in fixed arc-length steps so the body bends into every turn
              var sampleT = headT
              for (s in 0 until KOI_SPINE_STATIONS) {
                val u = s / (KOI_SPINE_STATIONS - 1).toFloat()
                val px = koi.centerX + cos(sampleT) * koi.orbitRx + rippleShift.x
                val py = koi.centerY + sin(sampleT * 2f) * (koi.orbitRy * 0.55f) + rippleShift.y
                val vx = -sin(sampleT) * koi.orbitRx * koi.speedMultiplier
                val vy = cos(sampleT * 2f) * (koi.orbitRy * 1.1f) * koi.speedMultiplier
                val spd = hypot(vx, vy).coerceAtLeast(1f)
                val tx = vx / spd
                val ty = vy / spd
                val nx = -ty
                val ny = tx

                // Traveling swimming S-wave perpendicular to local curved spine
                val swimSway =
                  sin(swimPhase - u * 4.4f) * len * (0.012f + 0.080f * u * u)
                val sx = px + nx * swimSway
                val sy = py + ny * swimSway

                spineX[s] = sx
                spineY[s] = sy
                tanX[s] = tx
                tanY[s] = ty
                normX[s] = nx
                normY[s] = ny

                val hw = KoiHalfWidthProfile[s] * len
                leftX[s] = sx + nx * hw
                leftY[s] = sy + ny * hw
                rightX[s] = sx - nx * hw
                rightY[s] = sy - ny * hw

                // Step backward along the direction of travel regardless of orbit direction
                sampleT -= (stepArcPx / spd) * koi.speedMultiplier
              }

              // Smooth C1 quadratic body outline around bent spine
              val noseX = spineX[0] + tanX[0] * (len * 0.048f)
              val noseY = spineY[0] + tanY[0] * (len * 0.048f)
              koiPath.rewind()
              koiPath.moveTo(noseX, noseY)
              koiPath.quadraticTo(
                spineX[0] + tanX[0] * (len * 0.030f) + normX[0] * (len * 0.025f),
                spineY[0] + tanY[0] * (len * 0.030f) + normY[0] * (len * 0.025f),
                leftX[0],
                leftY[0],
              )
              for (s in 0 until KOI_SPINE_STATIONS - 1) {
                val midX = (leftX[s] + leftX[s + 1]) * 0.5f
                val midY = (leftY[s] + leftY[s + 1]) * 0.5f
                koiPath.quadraticTo(leftX[s], leftY[s], midX, midY)
              }
              val last = KOI_SPINE_STATIONS - 1
              koiPath.lineTo(leftX[last], leftY[last])
              koiPath.lineTo(rightX[last], rightY[last])
              for (s in last downTo 1) {
                val midX = (rightX[s] + rightX[s - 1]) * 0.5f
                val midY = (rightY[s] + rightY[s - 1]) * 0.5f
                koiPath.quadraticTo(rightX[s], rightY[s], midX, midY)
              }
              koiPath.quadraticTo(
                spineX[0] + tanX[0] * (len * 0.030f) - normX[0] * (len * 0.025f),
                spineY[0] + tanY[0] * (len * 0.030f) - normY[0] * (len * 0.025f),
                noseX,
                noseY,
              )
              koiPath.close()

              // Flowing forked caudal tail fin trailing along tail tangent
              val tailBackX = -tanX[last]
              val tailBackY = -tanY[last]
              val tailWhip = sin(swimPhase - 5.3f) * len * 0.095f
              val tipLX =
                spineX[last] + tailBackX * (len * 0.25f) + normX[last] * (len * 0.145f + tailWhip)
              val tipLY =
                spineY[last] + tailBackY * (len * 0.25f) + normY[last] * (len * 0.145f + tailWhip)
              val tipRX =
                spineX[last] + tailBackX * (len * 0.25f) + normX[last] * (-len * 0.145f + tailWhip)
              val tipRY =
                spineY[last] + tailBackY * (len * 0.25f) + normY[last] * (-len * 0.145f + tailWhip)
              val notchX =
                spineX[last] + tailBackX * (len * 0.135f) + normX[last] * (tailWhip * 0.55f)
              val notchY =
                spineY[last] + tailBackY * (len * 0.135f) + normY[last] * (tailWhip * 0.55f)

              koiTailPath.rewind()
              koiTailPath.moveTo(leftX[last], leftY[last])
              koiTailPath.quadraticTo(
                spineX[last] + tailBackX * (len * 0.12f) + normX[last] * (len * 0.12f + tailWhip * 0.4f),
                spineY[last] + tailBackY * (len * 0.12f) + normY[last] * (len * 0.12f + tailWhip * 0.4f),
                tipLX,
                tipLY,
              )
              koiTailPath.quadraticTo(
                spineX[last] + tailBackX * (len * 0.20f) + normX[last] * (len * 0.05f + tailWhip * 0.75f),
                spineY[last] + tailBackY * (len * 0.20f) + normY[last] * (len * 0.05f + tailWhip * 0.75f),
                notchX,
                notchY,
              )
              koiTailPath.quadraticTo(
                spineX[last] + tailBackX * (len * 0.20f) + normX[last] * (-len * 0.05f + tailWhip * 0.75f),
                spineY[last] + tailBackY * (len * 0.20f) + normY[last] * (-len * 0.05f + tailWhip * 0.75f),
                tipRX,
                tipRY,
              )
              koiTailPath.quadraticTo(
                spineX[last] + tailBackX * (len * 0.12f) + normX[last] * (-len * 0.12f + tailWhip * 0.4f),
                spineY[last] + tailBackY * (len * 0.12f) + normY[last] * (-len * 0.12f + tailWhip * 0.4f),
                rightX[last],
                rightY[last],
              )
              koiTailPath.close()

              // Fan-shaped pectoral fins (station 2) + smaller pelvic fins (station 4)
              val rowWave = sin(swimPhase - 1.1f) * len * 0.024f
              koiFinPath.rewind()
              // Left pectoral
              koiFinPath.moveTo(leftX[2] - normX[2] * (len * 0.03f), leftY[2] - normY[2] * (len * 0.03f))
              koiFinPath.quadraticTo(
                spineX[2] + tanX[2] * (len * 0.03f) + normX[2] * (len * 0.30f + rowWave),
                spineY[2] + tanY[2] * (len * 0.03f) + normY[2] * (len * 0.30f + rowWave),
                spineX[2] - tanX[2] * (len * 0.16f) + normX[2] * (len * 0.24f + rowWave * 0.6f),
                spineY[2] - tanY[2] * (len * 0.16f) + normY[2] * (len * 0.24f + rowWave * 0.6f),
              )
              koiFinPath.quadraticTo(
                spineX[3] + normX[3] * (len * 0.14f),
                spineY[3] + normY[3] * (len * 0.14f),
                leftX[3] - normX[3] * (len * 0.02f),
                leftY[3] - normY[3] * (len * 0.02f),
              )
              koiFinPath.close()
              // Right pectoral
              koiFinPath.moveTo(rightX[2] + normX[2] * (len * 0.03f), rightY[2] + normY[2] * (len * 0.03f))
              koiFinPath.quadraticTo(
                spineX[2] + tanX[2] * (len * 0.03f) - normX[2] * (len * 0.30f - rowWave),
                spineY[2] + tanY[2] * (len * 0.03f) - normY[2] * (len * 0.30f - rowWave),
                spineX[2] - tanX[2] * (len * 0.16f) - normX[2] * (len * 0.24f - rowWave * 0.6f),
                spineY[2] - tanY[2] * (len * 0.16f) - normY[2] * (len * 0.24f - rowWave * 0.6f),
              )
              koiFinPath.quadraticTo(
                spineX[3] - normX[3] * (len * 0.14f),
                spineY[3] - normY[3] * (len * 0.14f),
                rightX[3] + normX[3] * (len * 0.02f),
                rightY[3] + normY[3] * (len * 0.02f),
              )
              koiFinPath.close()
              // Left pelvic fin
              koiFinPath.moveTo(leftX[4] - normX[4] * (len * 0.02f), leftY[4] - normY[4] * (len * 0.02f))
              koiFinPath.quadraticTo(
                spineX[4] - tanX[4] * (len * 0.04f) + normX[4] * (len * 0.18f),
                spineY[4] - tanY[4] * (len * 0.04f) + normY[4] * (len * 0.18f),
                leftX[5] - normX[5] * (len * 0.01f),
                leftY[5] - normY[5] * (len * 0.01f),
              )
              koiFinPath.close()
              // Right pelvic fin
              koiFinPath.moveTo(rightX[4] + normX[4] * (len * 0.02f), rightY[4] + normY[4] * (len * 0.02f))
              koiFinPath.quadraticTo(
                spineX[4] - tanX[4] * (len * 0.04f) - normX[4] * (len * 0.18f),
                spineY[4] - tanY[4] * (len * 0.04f) - normY[4] * (len * 0.18f),
                rightX[5] + normX[5] * (len * 0.01f),
                rightY[5] + normY[5] * (len * 0.01f),
              )
              koiFinPath.close()

              // Soft underwater drop shadow
              translate(left = 2.5f * density, top = 4.5f * density) {
                drawPath(path = koiPath, color = Color.Black, alpha = koi.alpha * 0.24f)
                drawPath(path = koiTailPath, color = Color.Black, alpha = koi.alpha * 0.18f)
              }

              // Translucent fins
              drawPath(path = koiFinPath, color = koi.finColor, alpha = koi.alpha * 0.62f)
              drawPath(path = koiTailPath, color = koi.finColor, alpha = koi.alpha * 0.68f)

              // Main bent koi body
              drawPath(path = koiPath, color = koi.bodyColor, alpha = koi.alpha)

              // Organic, asymmetric koi markings clipped cleanly inside the bent silhouette
              koiMarkingPath.rewind()
              koiSecondaryMarkingPath.rewind()

              when (koi.patternStyle) {
                KoiPatternStyle.KOHAKU_BLOTCHES -> {
                  // Asymmetric head-shoulder blaze
                  koiMarkingPath.moveTo(
                    koiPtX(spineX, tanX, normX, len, 0, -0.01f, 0.01f),
                    koiPtY(spineY, tanY, normY, len, 0, -0.01f, 0.01f),
                  )
                  koiMarkingPath.quadraticTo(
                    koiPtX(spineX, tanX, normX, len, 1, 0.04f, 0.14f),
                    koiPtY(spineY, tanY, normY, len, 1, 0.04f, 0.14f),
                    koiPtX(spineX, tanX, normX, len, 2, 0.01f, 0.08f),
                    koiPtY(spineY, tanY, normY, len, 2, 0.01f, 0.08f),
                  )
                  koiMarkingPath.quadraticTo(
                    koiPtX(spineX, tanX, normX, len, 2, -0.05f, -0.02f),
                    koiPtY(spineY, tanY, normY, len, 2, -0.05f, -0.02f),
                    koiPtX(spineX, tanX, normX, len, 1, -0.03f, -0.07f),
                    koiPtY(spineY, tanY, normY, len, 1, -0.03f, -0.07f),
                  )
                  koiMarkingPath.quadraticTo(
                    koiPtX(spineX, tanX, normX, len, 0, -0.02f, -0.04f),
                    koiPtY(spineY, tanY, normY, len, 0, -0.02f, -0.04f),
                    koiPtX(spineX, tanX, normX, len, 0, -0.01f, 0.01f),
                    koiPtY(spineY, tanY, normY, len, 0, -0.01f, 0.01f),
                  )
                  koiMarkingPath.close()

                  // Organic pinched dorsal saddle spanning stations 3..5
                  koiMarkingPath.moveTo(
                    koiPtX(spineX, tanX, normX, len, 3, 0.05f, -0.03f),
                    koiPtY(spineY, tanY, normY, len, 3, 0.05f, -0.03f),
                  )
                  koiMarkingPath.quadraticTo(
                    koiPtX(spineX, tanX, normX, len, 3, 0.03f, -0.17f),
                    koiPtY(spineY, tanY, normY, len, 3, 0.03f, -0.17f),
                    koiPtX(spineX, tanX, normX, len, 4, 0.02f, -0.11f),
                    koiPtY(spineY, tanY, normY, len, 4, 0.02f, -0.11f),
                  )
                  koiMarkingPath.quadraticTo(
                    koiPtX(spineX, tanX, normX, len, 5, -0.03f, -0.09f),
                    koiPtY(spineY, tanY, normY, len, 5, -0.03f, -0.09f),
                    koiPtX(spineX, tanX, normX, len, 5, -0.04f, 0.04f),
                    koiPtY(spineY, tanY, normY, len, 5, -0.04f, 0.04f),
                  )
                  koiMarkingPath.quadraticTo(
                    koiPtX(spineX, tanX, normX, len, 4, -0.01f, 0.09f),
                    koiPtY(spineY, tanY, normY, len, 4, -0.01f, 0.09f),
                    koiPtX(spineX, tanX, normX, len, 3, 0.05f, -0.03f),
                    koiPtY(spineY, tanY, normY, len, 3, 0.05f, -0.03f),
                  )
                  koiMarkingPath.close()

                  // Small asymmetric flank patch near station 6
                  koiSecondaryMarkingPath.moveTo(
                    koiPtX(spineX, tanX, normX, len, 5, -0.02f, 0.02f),
                    koiPtY(spineY, tanY, normY, len, 5, -0.02f, 0.02f),
                  )
                  koiSecondaryMarkingPath.quadraticTo(
                    koiPtX(spineX, tanX, normX, len, 6, 0.04f, 0.09f),
                    koiPtY(spineY, tanY, normY, len, 6, 0.04f, 0.09f),
                    koiPtX(spineX, tanX, normX, len, 7, 0.01f, 0.04f),
                    koiPtY(spineY, tanY, normY, len, 7, 0.01f, 0.04f),
                  )
                  koiSecondaryMarkingPath.quadraticTo(
                    koiPtX(spineX, tanX, normX, len, 6, -0.03f, -0.03f),
                    koiPtY(spineY, tanY, normY, len, 6, -0.03f, -0.03f),
                    koiPtX(spineX, tanX, normX, len, 5, -0.02f, 0.02f),
                    koiPtY(spineY, tanY, normY, len, 5, -0.02f, 0.02f),
                  )
                  koiSecondaryMarkingPath.close()
                }

                KoiPatternStyle.SHIMMER_STREAKS -> {
                  // Flowing irregular dorsal ribbon sweeping left-to-right from stations 1..5
                  koiMarkingPath.moveTo(
                    koiPtX(spineX, tanX, normX, len, 1, 0.02f, 0.04f),
                    koiPtY(spineY, tanY, normY, len, 1, 0.02f, 0.04f),
                  )
                  koiMarkingPath.quadraticTo(
                    koiPtX(spineX, tanX, normX, len, 2, 0.02f, 0.08f),
                    koiPtY(spineY, tanY, normY, len, 2, 0.02f, 0.08f),
                    koiPtX(spineX, tanX, normX, len, 4, 0.00f, 0.02f),
                    koiPtY(spineY, tanY, normY, len, 4, 0.00f, 0.02f),
                  )
                  koiMarkingPath.quadraticTo(
                    koiPtX(spineX, tanX, normX, len, 5, -0.03f, -0.05f),
                    koiPtY(spineY, tanY, normY, len, 5, -0.03f, -0.05f),
                    koiPtX(spineX, tanX, normX, len, 6, -0.02f, -0.01f),
                    koiPtY(spineY, tanY, normY, len, 6, -0.02f, -0.01f),
                  )
                  koiMarkingPath.quadraticTo(
                    koiPtX(spineX, tanX, normX, len, 4, -0.02f, -0.06f),
                    koiPtY(spineY, tanY, normY, len, 4, -0.02f, -0.06f),
                    koiPtX(spineX, tanX, normX, len, 2, -0.01f, -0.03f),
                    koiPtY(spineY, tanY, normY, len, 2, -0.01f, -0.03f),
                  )
                  koiMarkingPath.close()

                  // Scattered warm amber flecks on opposite flanks
                  koiSecondaryMarkingPath.moveTo(
                    koiPtX(spineX, tanX, normX, len, 2, 0.02f, -0.06f),
                    koiPtY(spineY, tanY, normY, len, 2, 0.02f, -0.06f),
                  )
                  koiSecondaryMarkingPath.quadraticTo(
                    koiPtX(spineX, tanX, normX, len, 2, -0.02f, -0.15f),
                    koiPtY(spineY, tanY, normY, len, 2, -0.02f, -0.15f),
                    koiPtX(spineX, tanX, normX, len, 3, -0.02f, -0.09f),
                    koiPtY(spineY, tanY, normY, len, 3, -0.02f, -0.09f),
                  )
                  koiSecondaryMarkingPath.close()

                  koiSecondaryMarkingPath.moveTo(
                    koiPtX(spineX, tanX, normX, len, 4, 0.02f, 0.04f),
                    koiPtY(spineY, tanY, normY, len, 4, 0.02f, 0.04f),
                  )
                  koiSecondaryMarkingPath.quadraticTo(
                    koiPtX(spineX, tanX, normX, len, 5, 0.01f, 0.11f),
                    koiPtY(spineY, tanY, normY, len, 5, 0.01f, 0.11f),
                    koiPtX(spineX, tanX, normX, len, 6, 0.00f, 0.03f),
                    koiPtY(spineY, tanY, normY, len, 6, 0.00f, 0.03f),
                  )
                  koiSecondaryMarkingPath.close()
                }

                KoiPatternStyle.SAKURA_SPECKLED -> {
                  // Diagonal white shoulder sweep across stations 1..3
                  koiMarkingPath.moveTo(
                    koiPtX(spineX, tanX, normX, len, 1, 0.03f, -0.08f),
                    koiPtY(spineY, tanY, normY, len, 1, 0.03f, -0.08f),
                  )
                  koiMarkingPath.quadraticTo(
                    koiPtX(spineX, tanX, normX, len, 2, 0.04f, 0.06f),
                    koiPtY(spineY, tanY, normY, len, 2, 0.04f, 0.06f),
                    koiPtX(spineX, tanX, normX, len, 3, 0.02f, 0.14f),
                    koiPtY(spineY, tanY, normY, len, 3, 0.02f, 0.14f),
                  )
                  koiMarkingPath.quadraticTo(
                    koiPtX(spineX, tanX, normX, len, 3, -0.04f, 0.04f),
                    koiPtY(spineY, tanY, normY, len, 3, -0.04f, 0.04f),
                    koiPtX(spineX, tanX, normX, len, 2, -0.04f, -0.09f),
                    koiPtY(spineY, tanY, normY, len, 2, -0.04f, -0.09f),
                  )
                  koiMarkingPath.close()

                  // Twin-lobe white tail-hip splash
                  koiMarkingPath.moveTo(
                    koiPtX(spineX, tanX, normX, len, 5, 0.02f, -0.02f),
                    koiPtY(spineY, tanY, normY, len, 5, 0.02f, -0.02f),
                  )
                  koiMarkingPath.quadraticTo(
                    koiPtX(spineX, tanX, normX, len, 5, -0.01f, -0.11f),
                    koiPtY(spineY, tanY, normY, len, 5, -0.01f, -0.11f),
                    koiPtX(spineX, tanX, normX, len, 6, -0.02f, -0.06f),
                    koiPtY(spineY, tanY, normY, len, 6, -0.02f, -0.06f),
                  )
                  koiMarkingPath.quadraticTo(
                    koiPtX(spineX, tanX, normX, len, 6, -0.03f, 0.03f),
                    koiPtY(spineY, tanY, normY, len, 6, -0.03f, 0.03f),
                    koiPtX(spineX, tanX, normX, len, 5, 0.02f, -0.02f),
                    koiPtY(spineY, tanY, normY, len, 5, 0.02f, -0.02f),
                  )
                  koiMarkingPath.close()

                  // Contrasting rose-red speckles
                  koiSecondaryMarkingPath.moveTo(
                    koiPtX(spineX, tanX, normX, len, 2, 0.02f, 0.05f),
                    koiPtY(spineY, tanY, normY, len, 2, 0.02f, 0.05f),
                  )
                  koiSecondaryMarkingPath.quadraticTo(
                    koiPtX(spineX, tanX, normX, len, 2, -0.02f, 0.14f),
                    koiPtY(spineY, tanY, normY, len, 2, -0.02f, 0.14f),
                    koiPtX(spineX, tanX, normX, len, 3, -0.01f, 0.06f),
                    koiPtY(spineY, tanY, normY, len, 3, -0.01f, 0.06f),
                  )
                  koiSecondaryMarkingPath.close()

                  koiSecondaryMarkingPath.moveTo(
                    koiPtX(spineX, tanX, normX, len, 4, 0.01f, -0.03f),
                    koiPtY(spineY, tanY, normY, len, 4, 0.01f, -0.03f),
                  )
                  koiSecondaryMarkingPath.quadraticTo(
                    koiPtX(spineX, tanX, normX, len, 4, -0.04f, -0.11f),
                    koiPtY(spineY, tanY, normY, len, 4, -0.04f, -0.11f),
                    koiPtX(spineX, tanX, normX, len, 5, 0.00f, -0.02f),
                    koiPtY(spineY, tanY, normY, len, 5, 0.00f, -0.02f),
                  )
                  koiSecondaryMarkingPath.close()
                }
              }

              clipPath(koiPath) {
                drawPath(
                  path = koiMarkingPath,
                  color = koi.accentColor,
                  alpha = koi.alpha * 0.88f,
                )
                drawPath(
                  path = koiSecondaryMarkingPath,
                  color = koi.secondaryColor,
                  alpha = koi.alpha * 0.82f,
                )
              }

              // Flowing dorsal fin ridge down the spine
              koiDorsalPath.rewind()
              koiDorsalPath.moveTo(spineX[2], spineY[2])
              for (s in 3..6) {
                val dorsalRipple = sin(swimPhase - s * 0.75f) * len * 0.024f
                koiDorsalPath.lineTo(
                  spineX[s] + normX[s] * dorsalRipple,
                  spineY[s] + normY[s] * dorsalRipple,
                )
              }
              drawPath(
                path = koiDorsalPath,
                color = koi.finColor,
                alpha = koi.alpha * 0.72f,
                style = Stroke(width = len * 0.032f, cap = StrokeCap.Round),
              )

              // Paired eyes & subtle snout barbels
              val eyeOffset = len * 0.088f
              val eyeRadius = len * 0.020f
              drawCircle(
                color = KoiEyeColor,
                radius = eyeRadius,
                center = Offset(spineX[1] + normX[1] * eyeOffset, spineY[1] + normY[1] * eyeOffset),
                alpha = koi.alpha * 1.15f,
              )
              drawCircle(
                color = KoiEyeColor,
                radius = eyeRadius,
                center = Offset(spineX[1] - normX[1] * eyeOffset, spineY[1] - normY[1] * eyeOffset),
                alpha = koi.alpha * 1.15f,
              )
              drawLine(
                color = koi.finColor,
                start = Offset(noseX + normX[0] * (len * 0.015f), noseY + normY[0] * (len * 0.015f)),
                end = Offset(
                  noseX + tanX[0] * (len * 0.045f) + normX[0] * (len * 0.060f),
                  noseY + tanY[0] * (len * 0.045f) + normY[0] * (len * 0.060f),
                ),
                strokeWidth = 1f * density,
                cap = StrokeCap.Round,
                alpha = koi.alpha * 0.8f,
              )
              drawLine(
                color = koi.finColor,
                start = Offset(noseX - normX[0] * (len * 0.015f), noseY - normY[0] * (len * 0.015f)),
                end = Offset(
                  noseX + tanX[0] * (len * 0.045f) - normX[0] * (len * 0.060f),
                  noseY + tanY[0] * (len * 0.045f) - normY[0] * (len * 0.060f),
                ),
                strokeWidth = 1f * density,
                cap = StrokeCap.Round,
                alpha = koi.alpha * 0.8f,
              )
            }

            // 3. Drifting lily pads & lotus blossoms (strictly integer harmonics over [0, 2π])
            for (i in cachedPads.indices) {
              val pad = cachedPads[i]
              val xWave =
                0.72f * sin(phase * pad.driftCyclesX + pad.phaseOffset) +
                  0.28f * sin(phase * (pad.driftCyclesX + 1) + pad.phaseOffset * 1.4f)
              val yWave =
                0.72f * cos(phase * pad.driftCyclesY + pad.phaseOffset * 1.3f) +
                  0.28f * cos(phase * (pad.driftCyclesY + 1) + pad.phaseOffset * 0.7f)
              val baseX = pad.anchorX + xWave * pad.driftXPx
              val baseY = pad.anchorY + yWave * pad.driftYPx
              val pos =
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
              val swayRot =
                pad.baseAngleDeg + sin(phase * pad.swayCycles + pad.phaseOffset) * 4.5f

              translate(left = pos.x, top = pos.y) {
                rotate(degrees = swayRot, pivot = Offset.Zero) {
                  // Subtle underwater pad shadow
                  translate(left = 2f * density, top = 4f * density) {
                    drawPath(path = pad.padPath, color = Color.Black, alpha = pad.alpha * 0.28f)
                  }
                  drawPath(path = pad.padPath, brush = pad.padBrush, alpha = pad.alpha)
                  for (v in pad.veinStarts.indices) {
                    drawLine(
                      color = pad.veinColor,
                      start = pad.veinStarts[v],
                      end = pad.veinEnds[v],
                      strokeWidth = 1f * density,
                      cap = StrokeCap.Round,
                      alpha = pad.alpha,
                    )
                  }

                  if (pad.hasLotusBlossom && pad.lotusPath != null) {
                    translate(left = -pad.radiusPx * 0.16f, top = -pad.radiusPx * 0.12f) {
                      drawPath(path = pad.lotusPath, color = LotusPetalColor, alpha = pad.alpha)
                      drawCircle(
                        color = LotusCoreColor,
                        radius = pad.radiusPx * 0.11f,
                        center = Offset.Zero,
                        alpha = pad.alpha,
                      )
                    }
                  }
                }
              }
            }
          }
        },
    )
  }
}

private inline fun koiPtX(
  spineX: FloatArray,
  tanX: FloatArray,
  normX: FloatArray,
  len: Float,
  station: Int,
  along: Float,
  across: Float,
): Float = spineX[station] + tanX[station] * (len * along) + normX[station] * (len * across)

private inline fun koiPtY(
  spineY: FloatArray,
  tanY: FloatArray,
  normY: FloatArray,
  len: Float,
  station: Int,
  along: Float,
  across: Float,
): Float = spineY[station] + tanY[station] * (len * along) + normY[station] * (len * across)
