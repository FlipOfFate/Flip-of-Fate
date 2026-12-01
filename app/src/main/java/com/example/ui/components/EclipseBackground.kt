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
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

private data class GothicStarSpec(
  val xFraction: Float,
  val yFraction: Float,
  val radiusDp: Float,
  val baseAlpha: Float,
  val pulseDepth: Float,
  val pulseCycles: Int,
  val phaseOffset: Float,
  val secondaryCycles: Int,
  val secondaryPhaseOffset: Float,
  val tint: Color,
  val isGlint: Boolean,
)

private class CachedGothicStar(
  val center: Offset,
  val radiusPx: Float,
  val haloRadiusPx: Float,
  val armPx: Float,
  val waistPx: Float,
  val baseAlpha: Float,
  val pulseDepth: Float,
  val pulseCycles: Int,
  val phaseOffset: Float,
  val secondaryCycles: Int,
  val secondaryPhaseOffset: Float,
  val tint: Color,
  val isGlint: Boolean,
)

private enum class GothicCloudKind {
  GOTHIC_SUPERCELL,
  ANVIL_WALL,
  TOWERING_THUNDERHEAD,
  BROODING_STORM_MASS,
}

private data class GothicCloudSpec(
  val kind: GothicCloudKind,
  val xFraction: Float,
  val yFraction: Float,
  val widthDp: Float,
  val heightDp: Float,
  val alpha: Float,
  val mirrored: Boolean,
  val swayAmplitudeDp: Float,
  val bobAmplitudeDp: Float,
  val swayCycles: Int,
  val bobCycles: Int,
  val phaseOffset: Float,
  val redTintStrength: Float,
  val flipY: Boolean = false,
)

private class CachedGothicCloud(
  val anchorX: Float,
  val anchorY: Float,
  val swayAmplitudePx: Float,
  val bobAmplitudePx: Float,
  val swayCycles: Int,
  val bobCycles: Int,
  val phaseOffset: Float,
  val alpha: Float,
  val outerMistPath: Path,
  val bodyPath: Path,
  val foldPath: Path,
  val underTintPath: Path,
  val bodyBrush: Brush,
  val foldBrush: Brush,
  val underTintBrush: Brush,
  val outerMistColor: Color,
)

private class CachedGothicStormBorder(
  val bodyPath: Path,
  val outerMistPath: Path,
  val foldPath: Path,
  val underTintPath: Path,
  val bodyBrush: Brush,
  val foldBrush: Brush,
  val underTintBrush: Brush,
  val outerMistColor: Color,
  val alpha: Float,
  val swayAmplitudePx: Float,
  val bobAmplitudePx: Float,
  val phaseOffset: Float,
)

// Deep dark gothic sky infused with a subtle blood-eclipse crimson tint
private val GothicNightSkyColors =
  listOf(
    Color(0xFF060204),
    Color(0xFF100408),
    Color(0xFF18060C),
    Color(0xFF080204),
  )

// Ambient radial eclipse sky glow behind the coin arena
private val EclipseSkyRedGlowColors =
  listOf(
    Color(0x389F1239),
    Color(0x1C680820),
    Color(0x0A380310),
    Color.Transparent,
  )

private val GothicStarTints =
  arrayOf(
    Color(0xFFF8FAFC), // Crisp starlight white
    Color(0xFFD9DFE9), // Cool silver-grey
    Color(0xFFEDE2E6), // Soft moonlit ash
    Color(0xFFF5CBD4), // Subtle pale rose-silver
    Color(0xFFB8C0CE), // Dim distant slate
  )

private fun buildGothicCloudBodyPath(
  kind: GothicCloudKind,
  w: Float,
  h: Float,
  flipX: Float,
): Path {
  fun px(nx: Float): Float = nx * w * flipX
  fun py(ny: Float): Float = ny * h

  return Path().apply {
    when (kind) {
      GothicCloudKind.GOTHIC_SUPERCELL -> {
        // Massive severe storm supercell with flat left shelf and high craggy cauliflower peaks
        moveTo(px(-0.48f), py(0.32f))
        cubicTo(px(-0.55f), py(0.24f), px(-0.54f), py(0.04f), px(-0.40f), py(0.02f))
        cubicTo(px(-0.38f), py(-0.18f), px(-0.25f), py(-0.24f), px(-0.17f), py(-0.14f))
        cubicTo(px(-0.14f), py(-0.38f), px(0.02f), py(-0.46f), px(0.12f), py(-0.24f))
        cubicTo(px(0.18f), py(-0.54f), px(0.35f), py(-0.48f), px(0.38f), py(-0.16f))
        cubicTo(px(0.48f), py(-0.20f), px(0.56f), py(0.02f), px(0.48f), py(0.22f))
        cubicTo(px(0.32f), py(0.35f), px(-0.18f), py(0.36f), px(-0.48f), py(0.32f))
        close()
      }

      GothicCloudKind.ANVIL_WALL -> {
        // Broad, sprawling horizontal storm anvil wall with layered shelf ridges
        moveTo(px(-0.52f), py(0.30f))
        cubicTo(px(-0.57f), py(0.16f), px(-0.48f), py(-0.06f), px(-0.34f), py(-0.08f))
        cubicTo(px(-0.28f), py(-0.34f), px(-0.08f), py(-0.44f), px(0.06f), py(-0.38f))
        cubicTo(px(0.16f), py(-0.48f), px(0.34f), py(-0.44f), px(0.39f), py(-0.22f))
        cubicTo(px(0.49f), py(-0.24f), px(0.57f), py(-0.04f), px(0.51f), py(0.16f))
        cubicTo(px(0.36f), py(0.34f), px(-0.12f), py(0.35f), px(-0.52f), py(0.30f))
        close()
      }

      GothicCloudKind.TOWERING_THUNDERHEAD -> {
        // Triple-turret boiling thunderhead rising above a heavy flat base
        moveTo(px(-0.49f), py(0.31f))
        cubicTo(px(-0.55f), py(0.16f), px(-0.46f), py(-0.08f), px(-0.31f), py(-0.10f))
        cubicTo(px(-0.27f), py(-0.36f), px(-0.11f), py(-0.42f), px(-0.03f), py(-0.22f))
        cubicTo(px(0.03f), py(-0.56f), px(0.25f), py(-0.54f), px(0.29f), py(-0.20f))
        cubicTo(px(0.39f), py(-0.30f), px(0.53f), py(-0.08f), px(0.47f), py(0.18f))
        cubicTo(px(0.32f), py(0.34f), px(-0.18f), py(0.35f), px(-0.49f), py(0.31f))
        close()
      }

      GothicCloudKind.BROODING_STORM_MASS -> {
        // Expansive, wide, rolling storm mass with multiple volumetric cauliflower lobes
        moveTo(px(-0.50f), py(0.29f))
        cubicTo(px(-0.56f), py(0.12f), px(-0.46f), py(-0.16f), px(-0.29f), py(-0.16f))
        cubicTo(px(-0.22f), py(-0.42f), px(0.00f), py(-0.46f), px(0.08f), py(-0.20f))
        cubicTo(px(0.17f), py(-0.45f), px(0.37f), py(-0.40f), px(0.40f), py(-0.12f))
        cubicTo(px(0.50f), py(-0.14f), px(0.56f), py(0.10f), px(0.48f), py(0.26f))
        cubicTo(px(0.28f), py(0.36f), px(-0.16f), py(0.36f), px(-0.50f), py(0.29f))
        close()
      }
    }
  }
}

private fun buildGothicCloudFoldPath(
  kind: GothicCloudKind,
  w: Float,
  h: Float,
  flipX: Float,
): Path {
  fun px(nx: Float): Float = nx * w * flipX
  fun py(ny: Float): Float = ny * h

  return Path().apply {
    when (kind) {
      GothicCloudKind.GOTHIC_SUPERCELL -> {
        moveTo(px(-0.40f), py(0.06f))
        cubicTo(px(-0.22f), py(-0.16f), px(-0.04f), py(-0.06f), px(0.10f), py(-0.14f))
        cubicTo(px(0.24f), py(-0.08f), px(0.38f), py(0.06f), px(0.42f), py(0.22f))
        cubicTo(px(0.22f), py(0.32f), px(-0.16f), py(0.31f), px(-0.40f), py(0.06f))
        close()
      }
      GothicCloudKind.ANVIL_WALL -> {
        moveTo(px(-0.44f), py(0.08f))
        cubicTo(px(-0.24f), py(-0.14f), px(0.04f), py(-0.18f), px(0.24f), py(-0.10f))
        cubicTo(px(0.38f), py(-0.02f), px(0.46f), py(0.12f), px(0.44f), py(0.24f))
        cubicTo(px(0.20f), py(0.32f), px(-0.18f), py(0.30f), px(-0.44f), py(0.08f))
        close()
      }
      GothicCloudKind.TOWERING_THUNDERHEAD -> {
        moveTo(px(-0.42f), py(0.08f))
        cubicTo(px(-0.20f), py(-0.18f), px(0.04f), py(-0.16f), px(0.22f), py(-0.10f))
        cubicTo(px(0.34f), py(-0.02f), px(0.44f), py(0.12f), px(0.40f), py(0.24f))
        cubicTo(px(0.18f), py(0.32f), px(-0.16f), py(0.31f), px(-0.42f), py(0.08f))
        close()
      }
      GothicCloudKind.BROODING_STORM_MASS -> {
        moveTo(px(-0.42f), py(0.06f))
        cubicTo(px(-0.20f), py(-0.16f), px(0.06f), py(-0.08f), px(0.26f), py(-0.12f))
        cubicTo(px(0.38f), py(-0.02f), px(0.46f), py(0.12f), px(0.42f), py(0.24f))
        cubicTo(px(0.20f), py(0.32f), px(-0.18f), py(0.31f), px(-0.42f), py(0.06f))
        close()
      }
    }
  }
}

private fun buildGothicCloudUnderPath(
  w: Float,
  h: Float,
  flipX: Float,
): Path {
  fun px(nx: Float): Float = nx * w * flipX
  fun py(ny: Float): Float = ny * h

  return Path().apply {
    moveTo(px(-0.50f), py(0.06f))
    cubicTo(px(-0.20f), py(0.14f), px(0.20f), py(0.12f), px(0.50f), py(0.06f))
    cubicTo(px(0.52f), py(0.28f), px(0.28f), py(0.35f), px(0.00f), py(0.36f))
    cubicTo(px(-0.28f), py(0.35f), px(-0.50f), py(0.28f), px(-0.50f), py(0.06f))
    close()
  }
}

private fun buildLeftStormBorderBodyPath(w: Float, h: Float, density: Float): Path {
  return Path().apply {
    moveTo(0.24f * w, 0.17f * h)
    cubicTo(0.27f * w, 0.19f * h, 0.25f * w, 0.23f * h, 0.175f * w, 0.28f * h)
    cubicTo(0.14f * w, 0.298f * h, 0.115f * w, 0.315f * h, 0.125f * w, 0.335f * h)
    cubicTo(0.135f * w, 0.35f * h, 0.115f * w, 0.375f * h, 0.082f * w, 0.395f * h)
    cubicTo(0.068f * w, 0.406f * h, 0.055f * w, 0.42f * h, 0.057f * w, 0.434f * h)
    cubicTo(0.062f * w, 0.448f * h, 0.058f * w, 0.47f * h, 0.052f * w, 0.49f * h)
    cubicTo(0.06f * w, 0.51f * h, 0.075f * w, 0.525f * h, 0.09f * w, 0.54f * h)
    cubicTo(0.125f * w, 0.56f * h, 0.138f * w, 0.59f * h, 0.11f * w, 0.615f * h)
    cubicTo(0.125f * w, 0.63f * h, 0.15f * w, 0.655f * h, 0.18f * w, 0.675f * h)
    cubicTo(0.22f * w, 0.70f * h, 0.25f * w, 0.72f * h, 0.24f * w, 0.74f * h)
    lineTo(-40f * density, 0.74f * h)
    lineTo(-40f * density, 0.17f * h)
    close()
  }
}

private fun buildLeftStormBorderFoldPath(w: Float, h: Float, density: Float): Path {
  val offX = -25f * density
  return Path().apply {
    moveTo(offX, 0.275f * h)
    cubicTo(0.12f * w, 0.29f * h, 0.10f * w, 0.31f * h, 0.06f * w, 0.33f * h)
    lineTo(offX, 0.33f * h)
    close()

    moveTo(offX, 0.395f * h)
    cubicTo(0.062f * w, 0.408f * h, 0.048f * w, 0.42f * h, 0.025f * w, 0.435f * h)
    lineTo(offX, 0.435f * h)
    close()

    moveTo(offX, 0.495f * h)
    cubicTo(0.052f * w, 0.508f * h, 0.068f * w, 0.525f * h, 0.035f * w, 0.545f * h)
    lineTo(offX, 0.545f * h)
    close()

    moveTo(offX, 0.615f * h)
    cubicTo(0.11f * w, 0.625f * h, 0.135f * w, 0.642f * h, 0.07f * w, 0.665f * h)
    lineTo(offX, 0.665f * h)
    close()
  }
}

private fun buildLeftStormBorderUnderPath(w: Float, h: Float, density: Float): Path {
  val offX = -25f * density
  return Path().apply {
    moveTo(offX, 0.18f * h)
    cubicTo(0.24f * w, 0.20f * h, 0.09f * w, 0.36f * h, 0.055f * w, 0.45f * h)
    cubicTo(0.085f * w, 0.56f * h, 0.22f * w, 0.71f * h, offX, 0.73f * h)
    close()
  }
}

private fun buildRightStormBorderBodyPath(w: Float, h: Float, density: Float): Path {
  return Path().apply {
    moveTo(w - 0.24f * w, 0.17f * h)
    cubicTo(w - 0.27f * w, 0.19f * h, w - 0.25f * w, 0.23f * h, w - 0.175f * w, 0.28f * h)
    cubicTo(w - 0.14f * w, 0.298f * h, w - 0.115f * w, 0.315f * h, w - 0.125f * w, 0.335f * h)
    cubicTo(w - 0.135f * w, 0.35f * h, w - 0.115f * w, 0.375f * h, w - 0.082f * w, 0.395f * h)
    cubicTo(w - 0.068f * w, 0.406f * h, w - 0.055f * w, 0.42f * h, w - 0.057f * w, 0.434f * h)
    cubicTo(w - 0.062f * w, 0.448f * h, w - 0.058f * w, 0.47f * h, w - 0.052f * w, 0.49f * h)
    cubicTo(w - 0.06f * w, 0.51f * h, w - 0.075f * w, 0.525f * h, w - 0.09f * w, 0.54f * h)
    cubicTo(w - 0.125f * w, 0.56f * h, w - 0.138f * w, 0.59f * h, w - 0.11f * w, 0.615f * h)
    cubicTo(w - 0.125f * w, 0.63f * h, w - 0.15f * w, 0.655f * h, w - 0.18f * w, 0.675f * h)
    cubicTo(w - 0.22f * w, 0.70f * h, w - 0.25f * w, 0.72f * h, w - 0.24f * w, 0.74f * h)
    lineTo(w + 40f * density, 0.74f * h)
    lineTo(w + 40f * density, 0.17f * h)
    close()
  }
}

private fun buildRightStormBorderFoldPath(w: Float, h: Float, density: Float): Path {
  val offX = w + 25f * density
  return Path().apply {
    moveTo(offX, 0.285f * h)
    cubicTo(w - 0.12f * w, 0.298f * h, w - 0.095f * w, 0.315f * h, w - 0.055f * w, 0.332f * h)
    lineTo(offX, 0.332f * h)
    close()

    moveTo(offX, 0.405f * h)
    cubicTo(w - 0.055f * w, 0.416f * h, w - 0.045f * w, 0.432f * h, w - 0.025f * w, 0.445f * h)
    lineTo(offX, 0.445f * h)
    close()

    moveTo(offX, 0.512f * h)
    cubicTo(w - 0.07f * w, 0.525f * h, w - 0.09f * w, 0.54f * h, w - 0.04f * w, 0.56f * h)
    lineTo(offX, 0.56f * h)
    close()

    moveTo(offX, 0.635f * h)
    cubicTo(w - 0.125f * w, 0.648f * h, w - 0.145f * w, 0.662f * h, w - 0.08f * w, 0.68f * h)
    lineTo(offX, 0.68f * h)
    close()
  }
}

private fun buildRightStormBorderUnderPath(w: Float, h: Float, density: Float): Path {
  val offX = w + 25f * density
  return Path().apply {
    moveTo(offX, 0.18f * h)
    cubicTo(w - 0.24f * w, 0.20f * h, w - 0.09f * w, 0.36f * h, w - 0.052f * w, 0.45f * h)
    cubicTo(w - 0.085f * w, 0.56f * h, w - 0.22f * w, 0.71f * h, offX, 0.73f * h)
    close()
  }
}

@Composable
fun EclipseBackground(
  modifier: Modifier = Modifier,
  hintBounds: Rect? = null,
  distortionProgressState: State<Float>? = null,
  distortionCenter: Offset? = null,
  distortionStartRadiusPx: Float = 0f,
) {
  val currentDistortionCenter by rememberUpdatedState(distortionCenter)
  val currentDistortionStartRadius by rememberUpdatedState(distortionStartRadiusPx)

  val stars = remember {
    val rng = Random(20261130L)
    Array(136) { index ->
      val isGlint = index < 9
      val tier = rng.nextFloat()
      val radiusDp =
        when {
          isGlint -> 1.85f + rng.nextFloat() * 1.05f
          tier < 0.56f -> 0.42f + rng.nextFloat() * 0.45f
          tier < 0.88f -> 0.90f + rng.nextFloat() * 0.55f
          else -> 1.45f + rng.nextFloat() * 0.60f
        }
      val baseAlpha =
        when {
          isGlint -> 0.72f + rng.nextFloat() * 0.22f
          tier < 0.56f -> 0.16f + rng.nextFloat() * 0.30f
          tier < 0.88f -> 0.40f + rng.nextFloat() * 0.34f
          else -> 0.66f + rng.nextFloat() * 0.28f
        }
      GothicStarSpec(
        xFraction = rng.nextFloat(),
        yFraction = rng.nextFloat(),
        radiusDp = radiusDp,
        baseAlpha = baseAlpha,
        pulseDepth =
          if (isGlint || tier > 0.75f) 0.36f + rng.nextFloat() * 0.22f
          else 0.22f + rng.nextFloat() * 0.24f,
        pulseCycles = rng.nextInt(1, 5),
        phaseOffset = rng.nextFloat() * 2f * PI.toFloat(),
        secondaryCycles = rng.nextInt(1, 4),
        secondaryPhaseOffset = rng.nextFloat() * 2f * PI.toFloat(),
        tint = GothicStarTints[rng.nextInt(GothicStarTints.size)],
        isGlint = isGlint,
      )
    }
  }

  // Large, menacing horizontal storm clouds framing the Blood Eclipse coin without crossing behind it
  val clouds = remember {
    arrayOf(
      // 1. Stretched upper storm mass (flipped, layered behind other top clouds)
      GothicCloudSpec(
        kind = GothicCloudKind.GOTHIC_SUPERCELL,
        xFraction = 0.50f,
        yFraction = 0.16f,
        widthDp = 820f,
        heightDp = 145f,
        alpha = 0.55f,
        mirrored = false,
        swayAmplitudeDp = 8f,
        bobAmplitudeDp = 1.6f,
        swayCycles = 2,
        bobCycles = 1,
        phaseOffset = 3.0f,
        redTintStrength = 0.92f,
        flipY = true,
      ),
      // 2. Sprawling storm ceiling bank across the very top
      GothicCloudSpec(
        kind = GothicCloudKind.BROODING_STORM_MASS,
        xFraction = 0.50f,
        yFraction = -0.04f,
        widthDp = 490f,
        heightDp = 175f,
        alpha = 0.62f,
        mirrored = false,
        swayAmplitudeDp = 7f,
        bobAmplitudeDp = 1.8f,
        swayCycles = 1,
        bobCycles = 1,
        phaseOffset = 0.2f,
        redTintStrength = 0.86f,
      ),
      // 3. Heavy top-left colossal anvil cloud
      GothicCloudSpec(
        kind = GothicCloudKind.ANVIL_WALL,
        xFraction = 0.15f,
        yFraction = 0.08f,
        widthDp = 390f,
        heightDp = 165f,
        alpha = 0.60f,
        mirrored = false,
        swayAmplitudeDp = 8f,
        bobAmplitudeDp = 2.0f,
        swayCycles = 1,
        bobCycles = 1,
        phaseOffset = 0.5f,
        redTintStrength = 0.88f,
      ),
      // 4. Heavy top-right colossal thunderhead
      GothicCloudSpec(
        kind = GothicCloudKind.TOWERING_THUNDERHEAD,
        xFraction = 0.85f,
        yFraction = 0.09f,
        widthDp = 400f,
        heightDp = 170f,
        alpha = 0.60f,
        mirrored = true,
        swayAmplitudeDp = 8f,
        bobAmplitudeDp = 2.2f,
        swayCycles = 1,
        bobCycles = 2,
        phaseOffset = 1.8f,
        redTintStrength = 0.90f,
      ),
      // 5. Lower storm mass framing below the coin clearance
      GothicCloudSpec(
        kind = GothicCloudKind.BROODING_STORM_MASS,
        xFraction = 0.50f,
        yFraction = 0.72f,
        widthDp = 390f,
        heightDp = 140f,
        alpha = 0.56f,
        mirrored = true,
        swayAmplitudeDp = 9f,
        bobAmplitudeDp = 1.8f,
        swayCycles = 2,
        bobCycles = 1,
        phaseOffset = 4.4f,
        redTintStrength = 0.92f,
      ),
      // 6. Lower-left massive thunderhead
      GothicCloudSpec(
        kind = GothicCloudKind.TOWERING_THUNDERHEAD,
        xFraction = 0.16f,
        yFraction = 0.81f,
        widthDp = 430f,
        heightDp = 180f,
        alpha = 0.60f,
        mirrored = false,
        swayAmplitudeDp = 9f,
        bobAmplitudeDp = 2.4f,
        swayCycles = 1,
        bobCycles = 1,
        phaseOffset = 3.5f,
        redTintStrength = 0.95f,
      ),
      // 7. Lower-right massive anvil wall
      GothicCloudSpec(
        kind = GothicCloudKind.ANVIL_WALL,
        xFraction = 0.84f,
        yFraction = 0.82f,
        widthDp = 440f,
        heightDp = 185f,
        alpha = 0.60f,
        mirrored = true,
        swayAmplitudeDp = 9f,
        bobAmplitudeDp = 2.2f,
        swayCycles = 1,
        bobCycles = 2,
        phaseOffset = 1.2f,
        redTintStrength = 0.96f,
      ),
      // 8. Deep sprawling bottom horizon storm wall
      GothicCloudSpec(
        kind = GothicCloudKind.GOTHIC_SUPERCELL,
        xFraction = 0.50f,
        yFraction = 0.95f,
        widthDp = 490f,
        heightDp = 180f,
        alpha = 0.64f,
        mirrored = false,
        swayAmplitudeDp = 8f,
        bobAmplitudeDp = 2.0f,
        swayCycles = 1,
        bobCycles = 1,
        phaseOffset = 4.8f,
        redTintStrength = 0.98f,
      ),
    )
  }

  val infiniteTransition = rememberInfiniteTransition(label = "eclipse_gothic_sky")
  val starPhaseState =
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 2f * PI.toFloat(),
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 16_000, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "gothic_star_pulse",
    )

  val cloudPhaseState =
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 2f * PI.toFloat(),
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 28_000, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "gothic_cloud_drift",
    )

  Box(
    modifier =
      modifier.fillMaxSize().drawWithCache {
        val w = size.width
        val h = size.height
        val skyBrush = Brush.verticalGradient(colors = GothicNightSkyColors)
        val eclipseGlowCenter = Offset(w * 0.50f, h * 0.45f)
        val eclipseGlowRadius = size.maxDimension * 0.68f
        val eclipseGlowBrush =
          Brush.radialGradient(
            colorStops =
              arrayOf(
                0.00f to EclipseSkyRedGlowColors[0],
                0.42f to EclipseSkyRedGlowColors[1],
                0.76f to EclipseSkyRedGlowColors[2],
                1.00f to EclipseSkyRedGlowColors[3],
              ),
            center = eclipseGlowCenter,
            radius = eclipseGlowRadius,
          )

        onDrawBehind {
          drawRect(brush = skyBrush)
          val glowPulse = 0.88f + 0.12f * sin(starPhaseState.value)
          drawCircle(
            brush = eclipseGlowBrush,
            radius = eclipseGlowRadius,
            center = eclipseGlowCenter,
            alpha = glowPulse,
          )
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
                          when (minOf(dLeft, dRight, dTop, dBottom)) {
                            dLeft -> x = exclLeft
                            dRight -> x = exclRight
                            dTop -> {
                              y =
                                if (
                                  hypot(x - featuredCenter.x, exclTop - featuredCenter.y) <
                                    featuredClearancePx
                                ) {
                                  exclBottom
                                } else {
                                  exclTop
                                }
                            }
                            else -> y = exclBottom
                          }
                        } else if (
                          hypot(x - featuredCenter.x, y - featuredCenter.y) <
                            featuredClearancePx * 0.65f
                        ) {
                          val sign = if (x >= featuredCenter.x) 1f else -1f
                          x = featuredCenter.x + sign * featuredClearancePx * 0.75f
                        }
                      }
                      Offset(x, y)
                    }
                  CachedGothicStar(
                    center = center,
                    radiusPx = rPx,
                    haloRadiusPx = rPx * 2.8f,
                    armPx = rPx * 2.25f,
                    waistPx = rPx * 0.34f,
                    baseAlpha = s.baseAlpha,
                    pulseDepth = s.pulseDepth,
                    pulseCycles = s.pulseCycles,
                    phaseOffset = s.phaseOffset,
                    secondaryCycles = s.secondaryCycles,
                    secondaryPhaseOffset = s.secondaryPhaseOffset,
                    tint = s.tint,
                    isGlint = s.isGlint,
                  )
                }

              val cachedClouds =
                Array(clouds.size) { i ->
                  val spec = clouds[i]
                  val cw = spec.widthDp * density
                  val ch = spec.heightDp * density
                  val flipX = if (spec.mirrored) -1f else 1f
                  val flipYScale = if (spec.flipY) -1f else 1f
                  val scaleMatrix = Matrix().apply { scale(1f, flipYScale) }

                  val bodyPath = buildGothicCloudBodyPath(spec.kind, cw, ch, flipX).apply {
                    if (spec.flipY) transform(scaleMatrix)
                  }
                  val outerMistPath =
                    Path().apply {
                      addPath(bodyPath)
                      transform(Matrix().apply { scale(1.08f, 1.13f, 1f) })
                    }
                  val foldPath = buildGothicCloudFoldPath(spec.kind, cw, ch, flipX).apply {
                    if (spec.flipY) transform(scaleMatrix)
                  }
                  val underTintPath = buildGothicCloudUnderPath(cw, ch, flipX).apply {
                    if (spec.flipY) transform(scaleMatrix)
                  }

                  val bodyBrush =
                    Brush.verticalGradient(
                      colorStops =
                        arrayOf(
                          0.00f to Color(0xFF423B47),
                          0.28f to Color(0xFF2C2430),
                          0.62f to Color(0xFF1E1420),
                          0.84f to Color(0xFF2C101B),
                          1.00f to Color(0xFF450D1D),
                        ),
                      startY = if (spec.flipY) ch * 0.42f else -ch * 0.52f,
                      endY = if (spec.flipY) -ch * 0.52f else ch * 0.42f,
                    )

                  val foldBrush =
                    Brush.verticalGradient(
                      colorStops =
                        arrayOf(
                          0.00f to Color(0x00060205),
                          0.35f to Color(0x77080206),
                          0.75f to Color(0x9918040B),
                          1.00f to Color(0xBB2A0612),
                        ),
                      startY = if (spec.flipY) ch * 0.36f else -ch * 0.22f,
                      endY = if (spec.flipY) -ch * 0.22f else ch * 0.36f,
                    )

                  val underTintBrush =
                    Brush.verticalGradient(
                      colors =
                        listOf(
                          Color.Transparent,
                          Color(0xFF881337).copy(alpha = 0.36f * spec.redTintStrength),
                          Color(0xFFE11D48).copy(alpha = 0.54f * spec.redTintStrength),
                        ),
                      startY = if (spec.flipY) ch * 0.44f else -ch * 0.05f,
                      endY = if (spec.flipY) -ch * 0.05f else ch * 0.44f,
                    )

                  CachedGothicCloud(
                    anchorX = spec.xFraction * w,
                    anchorY = spec.yFraction * h,
                    swayAmplitudePx = spec.swayAmplitudeDp * density,
                    bobAmplitudePx = spec.bobAmplitudeDp * density,
                    swayCycles = spec.swayCycles,
                    bobCycles = spec.bobCycles,
                    phaseOffset = spec.phaseOffset,
                    alpha = spec.alpha,
                    outerMistPath = outerMistPath,
                    bodyPath = bodyPath,
                    foldPath = foldPath,
                    underTintPath = underTintPath,
                    bodyBrush = bodyBrush,
                    foldBrush = foldBrush,
                    underTintBrush = underTintBrush,
                    outerMistColor = Color(0xFF38141F),
                  )
                }

              // Left and right continuous storm cloud borders framing the edges in an almost circular form
              val leftBodyPath = buildLeftStormBorderBodyPath(w, h, density)
              val leftOuterMistPath =
                Path().apply {
                  addPath(leftBodyPath)
                  transform(Matrix().apply { translate(6f * density, 0f) })
                }
              val leftFoldPath = buildLeftStormBorderFoldPath(w, h, density)
              val leftUnderTintPath = buildLeftStormBorderUnderPath(w, h, density)

              val leftBodyBrush =
                Brush.horizontalGradient(
                  colorStops =
                    arrayOf(
                      0.00f to Color(0xFF1E1420),
                      0.55f to Color(0xFF2C2430),
                      0.85f to Color(0xFF38141F),
                      1.00f to Color(0xFF450D1D),
                    ),
                  startX = 0f,
                  endX = 0.22f * w,
                )

              val leftFoldBrush =
                Brush.horizontalGradient(
                  colorStops =
                    arrayOf(
                      0.00f to Color(0xBB2A0612),
                      0.55f to Color(0x9918040B),
                      0.85f to Color(0x77080206),
                      1.00f to Color.Transparent,
                    ),
                  startX = 0f,
                  endX = 0.20f * w,
                )

              val leftUnderTintBrush =
                Brush.horizontalGradient(
                  colorStops =
                    arrayOf(
                      0.00f to Color.Transparent,
                      0.45f to Color(0xFF881337).copy(alpha = 0.32f),
                      1.00f to Color(0xFFE11D48).copy(alpha = 0.52f),
                    ),
                  startX = 0f,
                  endX = 0.21f * w,
                )

              val cachedLeftBorder =
                CachedGothicStormBorder(
                  bodyPath = leftBodyPath,
                  outerMistPath = leftOuterMistPath,
                  foldPath = leftFoldPath,
                  underTintPath = leftUnderTintPath,
                  bodyBrush = leftBodyBrush,
                  foldBrush = leftFoldBrush,
                  underTintBrush = leftUnderTintBrush,
                  outerMistColor = Color(0xFF38141F),
                  alpha = 0.60f,
                  swayAmplitudePx = 4.2f * density,
                  bobAmplitudePx = 2.0f * density,
                  phaseOffset = 0.7f,
                )

              val rightBodyPath = buildRightStormBorderBodyPath(w, h, density)
              val rightOuterMistPath =
                Path().apply {
                  addPath(rightBodyPath)
                  transform(Matrix().apply { translate(-6f * density, 0f) })
                }
              val rightFoldPath = buildRightStormBorderFoldPath(w, h, density)
              val rightUnderTintPath = buildRightStormBorderUnderPath(w, h, density)

              val rightBodyBrush =
                Brush.horizontalGradient(
                  colorStops =
                    arrayOf(
                      0.00f to Color(0xFF450D1D),
                      0.15f to Color(0xFF38141F),
                      0.45f to Color(0xFF2C2430),
                      1.00f to Color(0xFF1E1420),
                    ),
                  startX = w - 0.22f * w,
                  endX = w,
                )

              val rightFoldBrush =
                Brush.horizontalGradient(
                  colorStops =
                    arrayOf(
                      0.00f to Color.Transparent,
                      0.15f to Color(0x77080206),
                      0.45f to Color(0x9918040B),
                      1.00f to Color(0xBB2A0612),
                    ),
                  startX = w - 0.20f * w,
                  endX = w,
                )

              val rightUnderTintBrush =
                Brush.horizontalGradient(
                  colorStops =
                    arrayOf(
                      0.00f to Color(0xFFE11D48).copy(alpha = 0.52f),
                      0.55f to Color(0xFF881337).copy(alpha = 0.32f),
                      1.00f to Color.Transparent,
                    ),
                  startX = w - 0.21f * w,
                  endX = w,
                )

              val cachedRightBorder =
                CachedGothicStormBorder(
                  bodyPath = rightBodyPath,
                  outerMistPath = rightOuterMistPath,
                  foldPath = rightFoldPath,
                  underTintPath = rightUnderTintPath,
                  bodyBrush = rightBodyBrush,
                  foldBrush = rightFoldBrush,
                  underTintBrush = rightUnderTintBrush,
                  outerMistColor = Color(0xFF38141F),
                  alpha = 0.60f,
                  swayAmplitudePx = 4.2f * density,
                  bobAmplitudePx = 2.2f * density,
                  phaseOffset = 3.6f,
                )

              val glintPath = Path()

              onDrawBehind {
                val starPhase = starPhaseState.value
                val cloudPhase = cloudPhaseState.value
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

                // 1. Pulsating gothic starfield
                for (i in cachedStars.indices) {
                  val star = cachedStars[i]
                  val primary = sin(starPhase * star.pulseCycles + star.phaseOffset)
                  val secondary =
                    sin(starPhase * star.secondaryCycles + star.secondaryPhaseOffset)
                  val blended = 0.72f * primary + 0.28f * secondary
                  val wave = (1f - star.pulseDepth * 0.5f) + (star.pulseDepth * 0.5f) * blended
                  val alpha = (star.baseAlpha * wave).coerceIn(0.06f, 0.96f)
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
                    val haloScale = 0.90f + 0.18f * (0.5f + 0.5f * blended)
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
                    if (star.baseAlpha > 0.58f) {
                      drawCircle(
                        color = star.tint,
                        radius = star.haloRadiusPx * 0.72f,
                        center = drawCenter,
                        alpha = alpha * 0.16f,
                      )
                    }
                    drawCircle(
                      color = star.tint,
                      radius = star.radiusPx,
                      center = drawCenter,
                      alpha = alpha,
                    )
                  }
                }

                // 2. Large menacing horizontal storm clouds framing the eclipse coin without crossing behind it
                val coinClearCenter = currentDistortionCenter ?: Offset(w * 0.50f, h * 0.46f)
                val coinClearRadius =
                  (currentDistortionStartRadius * 1.08f).coerceIn(95f * density, 125f * density)
                val cloudClipExcludingCoin =
                  Path().apply {
                    addRect(Rect(0f, 0f, w, h))
                    addOval(Rect(coinClearCenter, coinClearRadius))
                    fillType = PathFillType.EvenOdd
                  }

                clipPath(cloudClipExcludingCoin) {
                  // A. Left continuous storm cloud border swaying and bobbing in place
                  val leftPrimary = sin(cloudPhase * 1.0f + cachedLeftBorder.phaseOffset)
                  val leftSecondary = sin(cloudPhase * 2.0f + cachedLeftBorder.phaseOffset * 1.7f)
                  val leftSway =
                    (0.78f * leftPrimary + 0.22f * leftSecondary) * cachedLeftBorder.swayAmplitudePx
                  val leftBob =
                    (0.74f * sin(cloudPhase * 2.0f + cachedLeftBorder.phaseOffset + 0.9f) +
                      0.26f * sin(leftPrimary + 0.4f)) * cachedLeftBorder.bobAmplitudePx
                  val leftShifted =
                    if (waveWindow && waveCenter != null) {
                      displacePointByWaterWave(
                        point = Offset(leftSway, leftBob),
                        center = waveCenter,
                        progress = waveProgress,
                        startRadiusPx = waveStart,
                        maxRadiusPx = waveMax,
                        amplitudePx = waveAmplitude,
                        wavelengthPx = waveLength,
                      )
                    } else {
                      Offset(leftSway, leftBob)
                    }
                  val leftBreathAlpha =
                    (cachedLeftBorder.alpha * (0.92f + 0.08f * sin(leftPrimary + 1.1f))).coerceIn(0f, 0.75f)

                  translate(left = leftShifted.x, top = leftShifted.y) {
                    drawPath(
                      path = cachedLeftBorder.outerMistPath,
                      color = cachedLeftBorder.outerMistColor,
                      alpha = leftBreathAlpha * 0.32f,
                    )
                    drawPath(
                      path = cachedLeftBorder.bodyPath,
                      brush = cachedLeftBorder.bodyBrush,
                      alpha = leftBreathAlpha,
                    )
                    clipPath(cachedLeftBorder.bodyPath) {
                      drawPath(
                        path = cachedLeftBorder.foldPath,
                        brush = cachedLeftBorder.foldBrush,
                        alpha = leftBreathAlpha,
                      )
                      drawPath(
                        path = cachedLeftBorder.underTintPath,
                        brush = cachedLeftBorder.underTintBrush,
                        alpha = leftBreathAlpha * 1.25f,
                      )
                    }
                  }

                  // B. Right continuous storm cloud border swaying and bobbing in place (unmirrored)
                  val rightPrimary = sin(cloudPhase * 1.0f + cachedRightBorder.phaseOffset)
                  val rightSecondary = sin(cloudPhase * 2.0f + cachedRightBorder.phaseOffset * 1.7f)
                  val rightSway =
                    (0.78f * rightPrimary + 0.22f * rightSecondary) * cachedRightBorder.swayAmplitudePx
                  val rightBob =
                    (0.74f * sin(cloudPhase * 2.0f + cachedRightBorder.phaseOffset + 0.9f) +
                      0.26f * sin(rightPrimary + 0.4f)) * cachedRightBorder.bobAmplitudePx
                  val rightShifted =
                    if (waveWindow && waveCenter != null) {
                      displacePointByWaterWave(
                        point = Offset(rightSway, rightBob),
                        center = waveCenter,
                        progress = waveProgress,
                        startRadiusPx = waveStart,
                        maxRadiusPx = waveMax,
                        amplitudePx = waveAmplitude,
                        wavelengthPx = waveLength,
                      )
                    } else {
                      Offset(rightSway, rightBob)
                    }
                  val rightBreathAlpha =
                    (cachedRightBorder.alpha * (0.92f + 0.08f * sin(rightPrimary + 1.1f))).coerceIn(0f, 0.75f)

                  translate(left = rightShifted.x, top = rightShifted.y) {
                    drawPath(
                      path = cachedRightBorder.outerMistPath,
                      color = cachedRightBorder.outerMistColor,
                      alpha = rightBreathAlpha * 0.32f,
                    )
                    drawPath(
                      path = cachedRightBorder.bodyPath,
                      brush = cachedRightBorder.bodyBrush,
                      alpha = rightBreathAlpha,
                    )
                    clipPath(cachedRightBorder.bodyPath) {
                      drawPath(
                        path = cachedRightBorder.foldPath,
                        brush = cachedRightBorder.foldBrush,
                        alpha = rightBreathAlpha,
                      )
                      drawPath(
                        path = cachedRightBorder.underTintPath,
                        brush = cachedRightBorder.underTintBrush,
                        alpha = rightBreathAlpha * 1.25f,
                      )
                    }
                  }

                  for (i in cachedClouds.indices) {
                    val cloud = cachedClouds[i]
                    val swayAngle = cloudPhase * cloud.swayCycles + cloud.phaseOffset
                    val bobAngle = cloudPhase * cloud.bobCycles + cloud.phaseOffset + 0.8f
                    val rawX =
                      cloud.anchorX +
                        (0.78f * sin(swayAngle) + 0.22f * cos(swayAngle * 2f)) * cloud.swayAmplitudePx
                    val rawY =
                      cloud.anchorY +
                        (0.75f * sin(bobAngle) + 0.25f * sin(swayAngle + 0.4f)) * cloud.bobAmplitudePx
                    val shifted =
                      if (waveWindow && waveCenter != null) {
                        displacePointByWaterWave(
                          point = Offset(rawX, rawY),
                          center = waveCenter,
                          progress = waveProgress,
                          startRadiusPx = waveStart,
                          maxRadiusPx = waveMax,
                          amplitudePx = waveAmplitude,
                          wavelengthPx = waveLength,
                        )
                      } else {
                        Offset(rawX, rawY)
                      }

                    val breathAlpha =
                      (cloud.alpha * (0.91f + 0.09f * sin(swayAngle + 1.1f))).coerceIn(0f, 0.72f)

                    translate(left = shifted.x, top = shifted.y) {
                      drawPath(
                        path = cloud.outerMistPath,
                        color = cloud.outerMistColor,
                        alpha = breathAlpha * 0.34f,
                      )
                      drawPath(
                        path = cloud.bodyPath,
                        brush = cloud.bodyBrush,
                        alpha = breathAlpha,
                      )
                      clipPath(cloud.bodyPath) {
                        drawPath(
                          path = cloud.foldPath,
                          brush = cloud.foldBrush,
                          alpha = breathAlpha,
                        )
                        drawPath(
                          path = cloud.underTintPath,
                          brush = cloud.underTintBrush,
                          alpha = breathAlpha * 1.30f,
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        ),
    )
  }
}
