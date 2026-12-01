package com.example.ui.components

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asComposeRenderEffect
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sin
import androidx.compose.ui.graphics.RenderEffect as ComposeRenderEffect

private const val WATER_DISTORTION_AGSL = """
uniform shader contents;
uniform float2 uResolution;
uniform float2 uCenter;
uniform float uProgress;
uniform float uStartRadius;
uniform float uMaxRadius;
uniform float uAmplitude;
uniform float uWavelength;

half4 main(float2 fragCoord) {
    if (uProgress <= 0.001 || uProgress >= 0.999) {
        return contents.eval(fragCoord);
    }

    float2 toPixel = fragCoord - uCenter;
    float dist = length(toPixel);
    float2 dir = (dist > 0.001) ? (toPixel / dist) : float2(0.0, 0.0);

    // Wavefront decelerates naturally as it expands across the water surface
    float easedProgress = 1.0 - pow(1.0 - uProgress, 1.65);
    float waveFront = mix(uStartRadius, uMaxRadius, easedProgress);
    float delta = dist - waveFront;

    float bandWidth = uWavelength * (1.05 + 0.55 * easedProgress);
    float packet = exp(-(delta * delta) / (2.0 * bandWidth * bandWidth));

    float fadeIn = smoothstep(0.0, 0.06, uProgress);
    float fadeOut = pow(1.0 - uProgress, 1.35);
    float span = max(uMaxRadius - uStartRadius, 1.0);
    float radialFade = 1.0 / (1.0 + max(dist - uStartRadius, 0.0) / (span * 0.55));

    float phase = (delta / uWavelength) * 6.2831853;
    float displacement = sin(phase) * packet * fadeIn * fadeOut * radialFade;

    float2 sampleCoord = fragCoord - dir * (displacement * uAmplitude);
    sampleCoord = clamp(sampleCoord, float2(0.0), max(uResolution - float2(1.0), float2(0.0)));

    return contents.eval(sampleCoord);
}
"""

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
class WaterDistortionShaderHolder {
  private val shader = RuntimeShader(WATER_DISTORTION_AGSL)

  fun buildRenderEffect(
    width: Float,
    height: Float,
    center: Offset,
    progress: Float,
    startRadiusPx: Float,
    maxRadiusPx: Float,
    amplitudePx: Float,
    wavelengthPx: Float,
  ): ComposeRenderEffect? {
    if (progress <= 0.001f || progress >= 0.999f || width <= 1f || height <= 1f) {
      return null
    }
    shader.setFloatUniform("uResolution", width, height)
    shader.setFloatUniform("uCenter", center.x, center.y)
    shader.setFloatUniform("uProgress", progress)
    shader.setFloatUniform("uStartRadius", startRadiusPx)
    shader.setFloatUniform("uMaxRadius", maxRadiusPx)
    shader.setFloatUniform("uAmplitude", amplitudePx)
    shader.setFloatUniform("uWavelength", wavelengthPx)
    return RenderEffect.createRuntimeShaderEffect(shader, "contents").asComposeRenderEffect()
  }
}

/**
 * Pure geometric fallback for API 24-32 where AGSL RuntimeShader is unavailable.
 * Returns a displaced point using the same radial water-surface equation.
 */
fun displacePointByWaterWave(
  point: Offset,
  center: Offset,
  progress: Float,
  startRadiusPx: Float,
  maxRadiusPx: Float,
  amplitudePx: Float,
  wavelengthPx: Float,
): Offset {
  if (progress <= 0.001f || progress >= 0.999f) return point
  val dx = point.x - center.x
  val dy = point.y - center.y
  val dist = hypot(dx, dy)
  if (dist <= 0.001f) return point

  val dirX = dx / dist
  val dirY = dy / dist
  val easedProgress = 1f - (1f - progress).pow(1.65f)
  val waveFront = startRadiusPx + (maxRadiusPx - startRadiusPx) * easedProgress
  val delta = dist - waveFront

  val bandWidth = wavelengthPx * (1.05f + 0.55f * easedProgress)
  val packet = exp(-(delta * delta) / (2f * bandWidth * bandWidth))
  val fadeIn = ((progress / 0.06f).coerceIn(0f, 1f)).let { t -> t * t * (3f - 2f * t) }
  val fadeOut = (1f - progress).pow(1.35f)
  val span = (maxRadiusPx - startRadiusPx).coerceAtLeast(1f)
  val radialFade = 1f / (1f + ((dist - startRadiusPx).coerceAtLeast(0f) / (span * 0.55f)))

  val phase = (delta / wavelengthPx) * (2f * PI.toFloat())
  val displacement = sin(phase) * packet * fadeIn * fadeOut * radialFade * amplitudePx

  return Offset(point.x + dirX * displacement, point.y + dirY * displacement)
}
