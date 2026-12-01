package com.example.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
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
import com.example.ui.theme.YellowSunColor
import com.example.ui.theme.YellowSunHighlight
import com.example.ui.theme.YellowSunRay
import com.example.ui.theme.YellowSunTextColor
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders text-free home screen widget coin bitmaps that match the in-app [com.example.ui.components.CoinFaceArt]
 * geometry, gradients, craters, lunar maria, reeding notches, sun rays, inner rings, and emblems.
 */
object CoinWidgetBitmapRenderer {

  private const val BITMAP_SIZE_PX = 260
  private const val REEDING_NOTCH_COUNT = 48
  private const val SUN_RAY_COUNT = 16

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

  private val ReedingCos =
    FloatArray(REEDING_NOTCH_COUNT) { i -> cos((2.0 * PI * i) / REEDING_NOTCH_COUNT).toFloat() }
  private val ReedingSin =
    FloatArray(REEDING_NOTCH_COUNT) { i -> sin((2.0 * PI * i) / REEDING_NOTCH_COUNT).toFloat() }
  private val SunRayAngles =
    FloatArray(SUN_RAY_COUNT) { i -> ((2.0 * PI * i) / SUN_RAY_COUNT).toFloat() }

  private val cacheLock = Any()
  private val restingBitmapCache = HashMap<Pair<AppThemeMode, CoinSide>, Bitmap>(4)

  fun renderCoin(
    themeMode: AppThemeMode,
    angleDeg: Float = 0f,
    arcProgress: Float = 0f,
  ): Bitmap {
    val normAngle = ((angleDeg % 360f) + 360f) % 360f
    val visibleSide = if (normAngle in 90f..270f) CoinSide.B else CoinSide.A
    val isFlatResting =
      (normAngle < 0.5f || normAngle > 359.5f || abs(normAngle - 180f) < 0.5f) &&
        arcProgress <= 0.001f

    if (isFlatResting) {
      val key = themeMode to visibleSide
      synchronized(cacheLock) {
        val cached = restingBitmapCache[key]
        if (cached != null && !cached.isRecycled) {
          return cached
        }
        val created = drawCoinBitmap(themeMode, visibleSide, scaleY = 1f, scaleArc = 1f)
        restingBitmapCache[key] = created
        return created
      }
    }

    val radians = (normAngle * PI / 180.0).toFloat()
    val scaleY = abs(cos(radians)).coerceAtLeast(0.12f)
    val scaleArc = 1f + 0.08f * sin(arcProgress.coerceIn(0f, 1f) * PI.toFloat())
    return drawCoinBitmap(themeMode, visibleSide, scaleY = scaleY, scaleArc = scaleArc)
  }

  private fun drawCoinBitmap(
    themeMode: AppThemeMode,
    side: CoinSide,
    scaleY: Float,
    scaleArc: Float,
  ): Bitmap {
    val bitmap = Bitmap.createBitmap(BITMAP_SIZE_PX, BITMAP_SIZE_PX, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val cx = BITMAP_SIZE_PX / 2f
    val cy = BITMAP_SIZE_PX / 2f
    val coinRadius = BITMAP_SIZE_PX * 0.45f

    canvas.save()
    canvas.translate(cx, cy)
    canvas.scale(scaleArc, scaleY * scaleArc)
    canvas.translate(-cx, -cy)

    if (themeMode == AppThemeMode.DAY) {
      drawSunCoin(canvas, cx, cy, coinRadius, isYellowSide = side == CoinSide.A)
    } else {
      drawMoonCoin(canvas, cx, cy, coinRadius, isLightSide = side == CoinSide.A)
    }

    canvas.restore()
    return bitmap
  }

  private fun drawSunCoin(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    radius: Float,
    isYellowSide: Boolean,
  ) {
    val strokeScale = radius / 110f
    val discRadius = radius * 0.77f
    val innerRadius = discRadius * 0.875f

    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    // 1. 16 alternating major & minor radiating sun rays
    val rayBaseR = discRadius * 0.90f
    val raysPath =
      Path().apply {
        for (i in 0 until SUN_RAY_COUNT) {
          val angle = SunRayAngles[i]
          val isMajor = i % 2 == 0
          val tipR = radius * (if (isMajor) 0.99f else 0.90f)
          val halfSpread = if (isMajor) 0.145f else 0.105f

          moveTo(cx + rayBaseR * cos(angle - halfSpread), cy + rayBaseR * sin(angle - halfSpread))
          lineTo(cx + tipR * cos(angle), cy + tipR * sin(angle))
          lineTo(cx + rayBaseR * cos(angle + halfSpread), cy + rayBaseR * sin(angle + halfSpread))
          close()
        }
      }
    paint.style = Paint.Style.FILL
    paint.shader =
      RadialGradient(
        cx,
        cy,
        radius,
        intArrayOf(
          (if (isYellowSide) Color(0xFFFEF08A) else OrangeSunHighlight).toArgb(),
          (if (isYellowSide) YellowSunColor else OrangeSunColor).toArgb(),
          (if (isYellowSide) YellowSunRay else OrangeSunRay).toArgb(),
        ),
        null,
        Shader.TileMode.CLAMP,
      )
    canvas.drawPath(raysPath, paint)

    // 2. Beveled sun rim
    paint.shader =
      LinearGradient(
        cx - discRadius,
        cy - discRadius,
        cx + discRadius,
        cy + discRadius,
        intArrayOf(
          (if (isYellowSide) YellowSunHighlight else OrangeSunHighlight).toArgb(),
          (if (isYellowSide) YellowSunColor else OrangeSunColor).toArgb(),
          (if (isYellowSide) Color(0xFFCA8A04) else Color(0xFF9A3412)).toArgb(),
        ),
        null,
        Shader.TileMode.CLAMP,
      )
    canvas.drawCircle(cx, cy, discRadius, paint)

    // 3. Recessed solar disc
    paint.shader =
      RadialGradient(
        cx - innerRadius * 0.22f,
        cy - innerRadius * 0.22f,
        innerRadius * 1.40f,
        intArrayOf(
          (if (isYellowSide) Color(0xFFFFFBEB) else Color(0xFFFFEDD5)).toArgb(),
          (if (isYellowSide) YellowSunColor else OrangeSunColor).toArgb(),
          (if (isYellowSide) Color(0xFFF59E0B) else Color(0xFFC2410C)).toArgb(),
        ),
        null,
        Shader.TileMode.CLAMP,
      )
    canvas.drawCircle(cx, cy, innerRadius, paint)
    paint.shader = null

    // Soft solar flares
    paint.color =
      if (isYellowSide) Color(0xFFFFFBEB).copy(alpha = 0.35f).toArgb()
      else Color(0xFFFFEDD5).copy(alpha = 0.24f).toArgb()
    canvas.drawCircle(
      cx - innerRadius * 0.26f,
      cy - innerRadius * 0.24f,
      innerRadius * 0.42f,
      paint,
    )
    canvas.drawCircle(
      cx + innerRadius * 0.28f,
      cy + innerRadius * 0.28f,
      innerRadius * 0.30f,
      paint,
    )

    // 4. Inner minted corona ring
    paint.style = Paint.Style.STROKE
    if (isYellowSide) {
      paint.color = Color(0xFFB45309).copy(alpha = 0.35f).toArgb()
      paint.strokeWidth = (1.7f * strokeScale).coerceAtLeast(1f)
      paint.pathEffect = null
    } else {
      paint.color = Color(0xFFFFEDD5).copy(alpha = 0.42f).toArgb()
      paint.strokeWidth = (1.6f * strokeScale).coerceAtLeast(1f)
      paint.pathEffect = DashPathEffect(floatArrayOf(8f * strokeScale, 5f * strokeScale), 0f)
    }
    canvas.drawCircle(cx, cy, discRadius * 0.80f, paint)
    paint.pathEffect = null

    // 5. Top mini sun emblem
    val emblemY = cy - discRadius * 0.63f
    val emblemR = (3.6f * strokeScale).coerceAtLeast(1.8f)
    val emblemColor =
      (if (isYellowSide) YellowSunTextColor.copy(alpha = 0.52f)
      else OrangeSunTextColor.copy(alpha = 0.68f))
        .toArgb()

    paint.style = Paint.Style.FILL
    paint.color = emblemColor
    canvas.drawCircle(cx, emblemY, emblemR, paint)

    paint.style = Paint.Style.STROKE
    paint.strokeCap = Paint.Cap.ROUND
    paint.strokeWidth = (1.3f * strokeScale).coerceAtLeast(0.9f)
    val tickInner = emblemR * 1.45f
    val tickOuter = emblemR * 2.0f
    for (i in 0 until 8) {
      val a = (i * PI / 4.0).toFloat()
      canvas.drawLine(
        cx + tickInner * cos(a),
        emblemY + tickInner * sin(a),
        cx + tickOuter * cos(a),
        emblemY + tickOuter * sin(a),
        paint,
      )
    }
  }

  private fun drawMoonCoin(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    radius: Float,
    isLightSide: Boolean,
  ) {
    val strokeScale = radius / 110f
    val innerRadius = radius * 0.875f
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    // 1. Beveled moon rim
    paint.style = Paint.Style.FILL
    paint.shader =
      LinearGradient(
        cx - radius,
        cy - radius,
        cx + radius,
        cy + radius,
        intArrayOf(
          (if (isLightSide) LightMoonHighlight else DarkMoonHighlight).toArgb(),
          (if (isLightSide) LightMoonColor else DarkMoonColor).toArgb(),
          (if (isLightSide) Color(0xFF7B899E) else Color(0xFF070B14)).toArgb(),
        ),
        null,
        Shader.TileMode.CLAMP,
      )
    canvas.drawCircle(cx, cy, radius, paint)
    paint.shader = null

    // 48 reeding notches along the outer rim
    val startR = innerRadius + (radius - innerRadius) * 0.15f
    val endR = radius - (radius - innerRadius) * 0.10f
    paint.style = Paint.Style.STROKE
    paint.strokeWidth = (1.6f * strokeScale).coerceAtLeast(1f)
    paint.color =
      (if (isLightSide) Color(0xFF64748B).copy(alpha = 0.42f)
      else Color(0xFF94A3B8).copy(alpha = 0.34f))
        .toArgb()
    for (i in 0 until REEDING_NOTCH_COUNT) {
      canvas.drawLine(
        cx + startR * ReedingCos[i],
        cy + startR * ReedingSin[i],
        cx + endR * ReedingCos[i],
        cy + endR * ReedingSin[i],
        paint,
      )
    }

    // 2. Recessed lunar disc clipped cleanly
    val faceClip = Path().apply { addCircle(cx, cy, innerRadius, Path.Direction.CW) }
    canvas.save()
    canvas.clipPath(faceClip)

    paint.style = Paint.Style.FILL
    val discFocusX = if (isLightSide) cx - innerRadius * 0.25f else cx + innerRadius * 0.20f
    val discFocusY = if (isLightSide) cy - innerRadius * 0.25f else cy - innerRadius * 0.22f
    paint.shader =
      RadialGradient(
        discFocusX,
        discFocusY,
        innerRadius * 1.45f,
        intArrayOf(
          (if (isLightSide) Color(0xFFFDFEFF) else Color(0xFF28344B)).toArgb(),
          (if (isLightSide) LightMoonColor else DarkMoonColor).toArgb(),
          (if (isLightSide) Color(0xFFB8C4D4) else Color(0xFF0A0F1A)).toArgb(),
        ),
        null,
        Shader.TileMode.CLAMP,
      )
    canvas.drawCircle(cx, cy, innerRadius, paint)
    paint.shader = null

    // Lunar maria
    paint.color =
      (if (isLightSide) LightMoonCrater.copy(alpha = 0.16f)
      else DarkMoonCrater.copy(alpha = 0.48f))
        .toArgb()
    canvas.drawCircle(
      if (isLightSide) cx - innerRadius * 0.28f else cx + innerRadius * 0.24f,
      if (isLightSide) cy - innerRadius * 0.18f else cy - innerRadius * 0.12f,
      innerRadius * (if (isLightSide) 0.42f else 0.44f),
      paint,
    )

    paint.color =
      (if (isLightSide) LightMoonCrater.copy(alpha = 0.13f)
      else DarkMoonCrater.copy(alpha = 0.40f))
        .toArgb()
    canvas.drawCircle(
      if (isLightSide) cx + innerRadius * 0.30f else cx - innerRadius * 0.26f,
      if (isLightSide) cy + innerRadius * 0.22f else cy + innerRadius * 0.26f,
      innerRadius * (if (isLightSide) 0.34f else 0.36f),
      paint,
    )

    // 7 Lunar craters with 3D rim highlight/shadow
    val craters = if (isLightSide) LightSideCraters else DarkSideCraters
    val craterFill =
      (if (isLightSide) LightMoonCrater.copy(alpha = 0.26f)
      else DarkMoonCrater.copy(alpha = 0.62f))
        .toArgb()
    val craterRim =
      (if (isLightSide) Color.White.copy(alpha = 0.48f)
      else Color(0xFF94A3B8).copy(alpha = 0.26f))
        .toArgb()
    val rimRatio = if (isLightSide) 0.86f else 0.88f
    val craterRimStroke =
      if (isLightSide) (1.4f * strokeScale).coerceAtLeast(1f)
      else (1.3f * strokeScale).coerceAtLeast(1f)

    for (c in craters) {
      val craterX = cx + c.offsetX * innerRadius
      val craterY = cy + c.offsetY * innerRadius
      val cr = c.radiusRatio * innerRadius

      paint.style = Paint.Style.FILL
      paint.color = craterFill
      canvas.drawCircle(craterX, craterY, cr, paint)

      paint.style = Paint.Style.STROKE
      paint.strokeWidth = craterRimStroke
      paint.color = craterRim
      val rimX = if (isLightSide) craterX + cr * 0.12f else craterX - cr * 0.10f
      val rimY = if (isLightSide) craterY + cr * 0.12f else craterY - cr * 0.10f
      canvas.drawCircle(rimX, rimY, cr * rimRatio, paint)
    }

    canvas.restore()

    // Crescent glow on Dark Moon side
    if (!isLightSide) {
      paint.style = Paint.Style.STROKE
      paint.strokeWidth = (2.2f * strokeScale).coerceAtLeast(1.2f)
      paint.color = Color(0xFFCBD5E1).copy(alpha = 0.42f).toArgb()
      val glowRect = RectF(cx - innerRadius, cy - innerRadius, cx + innerRadius, cy + innerRadius)
      canvas.drawArc(glowRect, 150f, 120f, false, paint)
    }

    // 3. Inner minted ring
    paint.style = Paint.Style.STROKE
    if (isLightSide) {
      paint.color = Color(0xFF475569).copy(alpha = 0.36f).toArgb()
      paint.strokeWidth = (1.8f * strokeScale).coerceAtLeast(1f)
      paint.pathEffect = null
    } else {
      paint.color = Color(0xFF94A3B8).copy(alpha = 0.34f).toArgb()
      paint.strokeWidth = (1.6f * strokeScale).coerceAtLeast(1f)
      paint.pathEffect = DashPathEffect(floatArrayOf(9f * strokeScale, 6f * strokeScale), 0f)
    }
    canvas.drawCircle(cx, cy, radius * 0.80f, paint)
    paint.pathEffect = null

    // 4. Top crescent emblem on both faces
    val emblemY = cy - radius * 0.61f
    val emblemR = (5.2f * strokeScale).coerceAtLeast(2.4f)
    paint.style = Paint.Style.STROKE
    paint.strokeWidth = (1.8f * strokeScale).coerceAtLeast(1f)
    paint.color =
      (if (isLightSide) LightMoonTextColor.copy(alpha = 0.50f)
      else DarkMoonTextColor.copy(alpha = 0.62f))
        .toArgb()
    val emblemRect = RectF(cx - emblemR, emblemY - emblemR, cx + emblemR, emblemY + emblemR)
    canvas.drawArc(emblemRect, -55f, 215f, false, paint)
  }
}
