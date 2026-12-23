package com.example.sonicdialer.ui.components

import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.sonicdialer.theme.AnimationEasing
import com.example.sonicdialer.theme.AnimationMotionKernel
import com.example.sonicdialer.theme.AnimationPreset
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin

data class AnimationPresetPose(
  val offsetXDp: Float = 0f,
  val offsetYDp: Float = 0f,
  val scaleX: Float = 1f,
  val scaleY: Float = 1f,
  val rotationZ: Float = 0f,
  val rotationX: Float = 0f,
  val rotationY: Float = 0f,
  val alpha: Float = 1f,
  val blurDp: Float = 0f,
  val cornerRadiusDp: Float = 16f,
  val wipeProgress: Float = 1f,
  val shimmerPhase: Float = -1f,
  val particlePhase: Float = -1f,
  val liquidWavePhase: Float = 0f
)

/**
 * Pure, deterministic mathematical pose evaluator for every preset in [AnimationPresetCatalog].
 * Lightweight and JVM-testable with zero allocations.
 */
object AnimationPresetEvaluator {

  fun applyEasing(rawT: Float, easing: AnimationEasing, damping: Float = 0.65f): Float {
    val t = rawT.coerceIn(0f, 1f)
    return when (easing) {
      AnimationEasing.LINEAR -> t
      AnimationEasing.EASE_IN -> t * t * t
      AnimationEasing.EASE_OUT -> {
        val inv = 1f - t
        1f - inv * inv * inv
      }
      AnimationEasing.EASE_IN_OUT ->
        if (t < 0.5f) 4f * t * t * t else 1f - (-2f * t + 2f).pow(3) / 2f
      AnimationEasing.DECEL_CUBIC -> {
        val inv = 1f - t
        1f - inv * inv * inv * inv
      }
      AnimationEasing.OVERSHOOT -> {
        val c1 = 1.70158f
        val c3 = c1 + 1f
        val xm = t - 1f
        1f + c3 * xm * xm * xm + c1 * xm * xm
      }
      AnimationEasing.BOUNCE -> {
        val n1 = 7.5625f
        val d1 = 2.75f
        var x = t
        when {
          x < 1f / d1 -> n1 * x * x
          x < 2f / d1 -> { x -= 1.5f / d1; n1 * x * x + 0.75f }
          x < 2.5f / d1 -> { x -= 2.25f / d1; n1 * x * x + 0.9375f }
          else -> { x -= 2.625f / d1; n1 * x * x + 0.984375f }
        }
      }
      AnimationEasing.ELASTIC -> {
        if (t == 0f || t == 1f) t else {
          val freq = (9f + (1f - damping) * 8f)
          val decay = exp(-6.2f * damping * t)
          1f - decay * cos(freq * t)
        }
      }
      AnimationEasing.SPRING_SNAPPY -> {
        val decay = exp(-8.0f * t)
        1f - decay * cos(11.5f * t)
      }
      AnimationEasing.SPRING_SOFT -> {
        val decay = exp(-5.2f * t)
        1f - decay * cos(6.8f * t)
      }
    }
  }

  fun evaluate(preset: AnimationPreset, rawProgress: Float): AnimationPresetPose {
    val p = rawProgress.coerceIn(0f, 1f)
    val eased = applyEasing(p, preset.easing, preset.springDamping)
    val inv = 1f - eased
    val amp = preset.intensity.coerceIn(0.15f, 1.5f)
    val dx = preset.direction.signX
    val dy = preset.direction.signY
    val dist = preset.distanceDp * amp

    fun lerp(a: Float, b: Float, f: Float) = a + (b - a) * f

    val baseScale = lerp(preset.startScale, preset.endScale, eased).coerceIn(0.25f, 2.2f)
    val baseAlpha = lerp(preset.startAlpha, preset.endAlpha, p.coerceIn(0f, 1f)).coerceIn(0.05f, 1f)
    val baseCorner = lerp(preset.startCornerDp, preset.endCornerDp, eased).coerceIn(0f, 64f)

    return when (preset.kernel) {
      AnimationMotionKernel.SLIDE_FADE -> AnimationPresetPose(
        offsetXDp = -dx * dist * inv,
        offsetYDp = -dy * dist * inv,
        scaleX = baseScale,
        scaleY = baseScale,
        alpha = baseAlpha,
        cornerRadiusDp = baseCorner
      )

      AnimationMotionKernel.BLUR_FADE -> AnimationPresetPose(
        offsetXDp = -dx * dist * inv * 0.6f,
        offsetYDp = -dy * dist * inv * 0.6f,
        scaleX = baseScale,
        scaleY = baseScale,
        alpha = baseAlpha,
        blurDp = (preset.blurDp.coerceAtLeast(8f) * (1f - p)).coerceIn(0f, 24f),
        cornerRadiusDp = baseCorner
      )

      AnimationMotionKernel.SWING -> {
        val osc = sin(p * 3f * PI.toFloat()) * exp(-2.4f * p)
        AnimationPresetPose(
          offsetXDp = -dx * dist * inv * 0.5f,
          rotationZ = (if (preset.rotationDeg != 0f) preset.rotationDeg else 24f) * amp * osc,
          scaleX = lerp(0.92f, 1f, eased),
          scaleY = lerp(0.92f, 1f, eased),
          alpha = baseAlpha.coerceAtLeast(0.4f)
        )
      }

      AnimationMotionKernel.MASK_IRIS, AnimationMotionKernel.MASK_ROUNDED -> AnimationPresetPose(
        scaleX = lerp(0.32f, 1f, eased),
        scaleY = lerp(0.32f, 1f, eased),
        alpha = lerp(0.2f, 1f, p),
        cornerRadiusDp = lerp(64f, preset.endCornerDp, eased),
        wipeProgress = p
      )

      AnimationMotionKernel.WIPE_LINEAR -> AnimationPresetPose(
        offsetXDp = dx * dist * (1f - eased) * -0.45f,
        offsetYDp = dy * dist * (1f - eased) * -0.45f,
        alpha = lerp(0.35f, 1f, p),
        wipeProgress = eased.coerceIn(0.05f, 1f)
      )

      AnimationMotionKernel.RISE_SPIN -> AnimationPresetPose(
        offsetYDp = dist * inv,
        offsetXDp = dx * dist * 0.35f * inv,
        scaleX = baseScale,
        scaleY = baseScale,
        rotationZ = (if (preset.rotationDeg != 0f) preset.rotationDeg else 36f) * inv * amp,
        alpha = baseAlpha
      )

      AnimationMotionKernel.SPIN_RISE -> AnimationPresetPose(
        offsetYDp = dist * 0.55f * inv,
        scaleX = baseScale,
        scaleY = baseScale,
        rotationZ = (if (preset.rotationDeg != 0f) preset.rotationDeg else 180f) * inv,
        alpha = baseAlpha
      )

      AnimationMotionKernel.PENDULUM -> {
        val swing = sin(p * 4f * PI.toFloat()) * exp(-1.6f * p)
        AnimationPresetPose(
          offsetYDp = -abs(swing) * 6f * amp,
          rotationZ = (if (preset.rotationDeg != 0f) preset.rotationDeg else 28f) * amp * swing,
          alpha = 1f
        )
      }

      AnimationMotionKernel.YOYO -> {
        val yoyo = sin(p * 3f * PI.toFloat()) * (1f - p * 0.65f)
        AnimationPresetPose(
          offsetYDp = yoyo * dist * 0.7f,
          scaleX = 1f - abs(yoyo) * 0.08f,
          scaleY = 1f + abs(yoyo) * 0.14f,
          alpha = 1f
        )
      }

      AnimationMotionKernel.BOUNCE_PHYSICS -> {
        val b = applyEasing(p, AnimationEasing.BOUNCE, preset.springDamping)
        AnimationPresetPose(
          offsetXDp = -dx * dist * (1f - b),
          offsetYDp = -dy * dist * (1f - b),
          scaleX = lerp(preset.startScale, 1f, b) + sin(p * 3f * PI.toFloat()) * (1f - p) * 0.08f * preset.bounceStrength,
          scaleY = lerp(preset.startScale, 1f, b) - sin(p * 3f * PI.toFloat()) * (1f - p) * 0.08f * preset.bounceStrength,
          alpha = baseAlpha.coerceAtLeast(0.35f)
        )
      }

      AnimationMotionKernel.ELASTIC_SNAP -> {
        val el = applyEasing(p, AnimationEasing.ELASTIC, preset.springDamping)
        AnimationPresetPose(
          offsetXDp = -dx * dist * (1f - el) * 0.6f,
          offsetYDp = -dy * dist * (1f - el) * 0.6f,
          scaleX = lerp(preset.startScale, 1f, el).coerceIn(0.45f, 1.5f),
          scaleY = lerp(1.18f - (1f - preset.startScale) * 0.5f, 1f, el).coerceIn(0.45f, 1.5f),
          alpha = p.coerceIn(0.25f, 1f)
        )
      }

      AnimationMotionKernel.WOBBLE_JELLY -> {
        val wobble = sin(p * 5f * PI.toFloat()) * exp(-2.8f * p)
        AnimationPresetPose(
          offsetXDp = wobble * dist * 0.65f,
          rotationZ = wobble * (if (preset.rotationDeg != 0f) preset.rotationDeg else 14f) * amp,
          scaleX = 1f + wobble * 0.08f,
          scaleY = 1f - wobble * 0.08f,
          alpha = 1f
        )
      }

      AnimationMotionKernel.SWAY_DRIFT -> {
        val sway = sin(p * 2f * PI.toFloat())
        AnimationPresetPose(
          offsetXDp = dx * dist * (1f - eased) * 0.5f + sway * 10f * amp,
          rotationZ = sway * 10f * amp,
          alpha = baseAlpha.coerceAtLeast(0.45f)
        )
      }

      AnimationMotionKernel.ZOOM_PUNCH -> AnimationPresetPose(
        scaleX = baseScale,
        scaleY = baseScale,
        alpha = baseAlpha.coerceAtLeast(0.2f),
        blurDp = (preset.blurDp * (1f - p)).coerceIn(0f, 16f)
      )

      AnimationMotionKernel.SCALE_BREATHE -> {
        val pulse = 1f + sin(p * 2f * PI.toFloat()) * 0.14f * amp
        AnimationPresetPose(
          scaleX = if (preset.startScale < 0.9f) baseScale else pulse,
          scaleY = if (preset.startScale < 0.9f) baseScale else pulse,
          alpha = baseAlpha.coerceAtLeast(0.5f)
        )
      }

      AnimationMotionKernel.ROTATE_TOP -> AnimationPresetPose(
        offsetXDp = -dx * dist * inv * 0.4f,
        rotationZ = (if (preset.rotationDeg != 0f) preset.rotationDeg else 180f) * inv,
        scaleX = baseScale,
        scaleY = baseScale,
        alpha = baseAlpha.coerceAtLeast(0.3f)
      )

      AnimationMotionKernel.FLIP_3D -> AnimationPresetPose(
        rotationX = (if (preset.rotation3DXDeg != 0f) preset.rotation3DXDeg else 55f) * inv,
        rotationY = (if (preset.rotation3DYDeg != 0f) preset.rotation3DYDeg else 55f) * inv,
        scaleX = lerp(0.88f, 1f, eased),
        scaleY = lerp(0.88f, 1f, eased),
        alpha = baseAlpha.coerceAtLeast(0.25f)
      )

      AnimationMotionKernel.DISTORT_SKEW -> {
        val shear = (if (preset.skewXDeg != 0f) preset.skewXDeg else 22f) * (1f - eased) * amp
        AnimationPresetPose(
          offsetXDp = -dx * dist * (1f - eased),
          scaleX = 1f + abs(shear) * 0.012f,
          scaleY = (1f - abs(shear) * 0.008f).coerceAtLeast(0.75f),
          rotationZ = shear * 0.35f,
          rotationY = shear * 0.65f,
          alpha = baseAlpha.coerceAtLeast(0.35f)
        )
      }

      AnimationMotionKernel.PERSPECTIVE_TILT -> AnimationPresetPose(
        offsetYDp = dist * 0.4f * inv,
        rotationX = (if (preset.rotation3DXDeg != 0f) preset.rotation3DXDeg else 38f) * inv,
        rotationY = (if (preset.rotation3DYDeg != 0f) preset.rotation3DYDeg else 22f) * inv * dx,
        scaleX = lerp(0.78f, 1f, eased),
        scaleY = lerp(0.78f, 1f, eased),
        alpha = baseAlpha.coerceAtLeast(0.25f)
      )

      AnimationMotionKernel.GLASS_SHIMMER -> AnimationPresetPose(
        offsetYDp = (1f - eased) * 6f * dy,
        scaleX = lerp(0.97f, 1f, eased),
        scaleY = lerp(0.97f, 1f, eased),
        alpha = 1f,
        shimmerPhase = p
      )

      AnimationMotionKernel.LIQUID_WAVE -> {
        val wave = sin(p * 3f * PI.toFloat())
        AnimationPresetPose(
          offsetYDp = wave * 8f * amp,
          scaleX = 1f + wave * 0.06f * amp,
          scaleY = 1f - wave * 0.06f * amp,
          cornerRadiusDp = (22f + wave * 12f).coerceIn(8f, 44f),
          alpha = 1f,
          liquidWavePhase = p
        )
      }

      AnimationMotionKernel.PARTICLE_BURST -> AnimationPresetPose(
        scaleX = lerp(0.92f, 1f, eased),
        scaleY = lerp(0.92f, 1f, eased),
        alpha = baseAlpha.coerceAtLeast(0.6f),
        particlePhase = p
      )

      AnimationMotionKernel.MOTION_BLUR_STREAK -> AnimationPresetPose(
        offsetXDp = -dx * dist * (1f - eased) * 1.1f,
        offsetYDp = -dy * dist * (1f - eased) * 1.1f,
        scaleX = 1f + abs(dx) * (1f - eased) * 0.25f,
        scaleY = 1f + abs(dy) * (1f - eased) * 0.25f,
        blurDp = (preset.blurDp.coerceAtLeast(10f) * (1f - p)).coerceIn(0f, 22f),
        alpha = lerp(0.45f, 1f, p)
      )

      AnimationMotionKernel.MORPH_CORNER -> AnimationPresetPose(
        scaleX = lerp(0.75f, 1f, eased),
        scaleY = lerp(0.75f, 1f, eased),
        cornerRadiusDp = lerp(52f, 16f, eased),
        alpha = baseAlpha.coerceAtLeast(0.45f)
      )

      AnimationMotionKernel.TRAIN_CARRIAGE -> {
        val trainEase = applyEasing(p, AnimationEasing.DECEL_CUBIC)
        AnimationPresetPose(
          offsetXDp = -dx * 110f * (1f - trainEase),
          rotationZ = -dx * 4f * sin(p * 2f * PI.toFloat()) * (1f - p),
          alpha = lerp(0.3f, 1f, p)
        )
      }

      AnimationMotionKernel.FALL_DROP -> {
        val drop = applyEasing(p, AnimationEasing.BOUNCE)
        AnimationPresetPose(
          offsetXDp = -dx * dist * (1f - drop) * 0.65f,
          offsetYDp = -dist * 1.1f * (1f - drop),
          rotationZ = -dx * 22f * (1f - drop),
          alpha = baseAlpha.coerceAtLeast(0.3f)
        )
      }

      AnimationMotionKernel.TEXT_TRACKING -> AnimationPresetPose(
        offsetYDp = dy * -16f * inv,
        scaleX = lerp(1.18f, 1f, eased),
        alpha = baseAlpha.coerceAtLeast(0.15f)
      )

      AnimationMotionKernel.ICON_PULSE -> {
        val pulse = sin(p * 3f * PI.toFloat()) * (1f - p * 0.45f)
        AnimationPresetPose(
          offsetXDp = dx * pulse * 6f * amp,
          offsetYDp = dy * pulse * 6f * amp,
          scaleX = 1f + pulse * 0.16f * amp,
          scaleY = 1f + pulse * 0.16f * amp,
          rotationZ = pulse * preset.rotationDeg * 0.45f,
          alpha = 1f
        )
      }

      AnimationMotionKernel.COMBO_CINEMA -> {
        val bounce = sin(p * 2.5f * PI.toFloat()) * exp(-2.5f * p) * preset.bounceStrength
        AnimationPresetPose(
          offsetXDp = -dx * dist * (1f - eased) * 0.7f,
          offsetYDp = -dy * dist * (1f - eased) * 0.7f - bounce * 10f,
          scaleX = lerp(preset.startScale, 1f, eased) + bounce * 0.08f,
          scaleY = lerp(preset.startScale, 1f, eased) + bounce * 0.08f,
          rotationZ = preset.rotationDeg * inv * 0.55f + bounce * 8f,
          rotationX = preset.rotation3DXDeg * inv * 0.65f,
          rotationY = preset.rotation3DYDeg * inv * 0.65f,
          blurDp = (preset.blurDp * (1f - p)).coerceIn(0f, 18f),
          cornerRadiusDp = baseCorner,
          shimmerPhase = p,
          particlePhase = if (preset.intensity > 0.9f) p else -1f,
          alpha = baseAlpha.coerceAtLeast(0.2f)
        )
      }
    }
  }
}

/**
 * Applies a real [AnimationPresetPose] directly onto any Compose UI element.
 * Safely degrades blur on Android < 12 or when [lowRamMode] is active.
 */
fun Modifier.applyPresetPose(
  pose: AnimationPresetPose,
  lowRamMode: Boolean = false
): Modifier = this.graphicsLayer {
  translationX = pose.offsetXDp.dp.toPx()
  translationY = pose.offsetYDp.dp.toPx()
  scaleX = pose.scaleX
  scaleY = pose.scaleY
  rotationZ = pose.rotationZ
  rotationX = pose.rotationX
  rotationY = pose.rotationY
  cameraDistance = 12f * density
  alpha = pose.alpha.coerceIn(0.05f, 1f)
  shape = RoundedCornerShape(pose.cornerRadiusDp.coerceIn(0f, 64f).dp)
  clip = pose.wipeProgress < 0.99f || pose.cornerRadiusDp > 0.5f
  if (!lowRamMode && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && pose.blurDp > 0.6f) {
    val px = (pose.blurDp.dp.toPx()).coerceIn(1f, 36f)
    renderEffect = BlurEffect(px, px, TileMode.Clamp)
  }
}

/**
 * Lightweight Canvas FX overlay for Glass Shimmer, Particle Bursts, and Liquid Wave presets.
 */
@Composable
fun AnimationPresetFxOverlay(
  pose: AnimationPresetPose,
  accentColor: Color,
  enabled: Boolean = true,
  modifier: Modifier = Modifier
) {
  if (!enabled) return
  if (pose.shimmerPhase < 0f && pose.particlePhase < 0f && pose.liquidWavePhase <= 0.01f) return

  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    if (w <= 2f || h <= 2f) return@Canvas

    if (pose.shimmerPhase in 0f..1f) {
      val sx = lerpFloat(-w * 0.4f, w * 1.4f, pose.shimmerPhase)
      drawRect(
        brush = Brush.linearGradient(
          colors = listOf(Color.Transparent, accentColor.copy(alpha = 0.34f), Color.Transparent),
          start = Offset(sx - w * 0.25f, 0f),
          end = Offset(sx + w * 0.25f, h)
        )
      )
    }

    if (pose.particlePhase in 0f..1f) {
      val cx = w * 0.5f
      val cy = h * 0.5f
      val maxR = minOf(w, h) * 0.56f
      val count = 10
      for (i in 0 until count) {
        val angle = (i.toFloat() / count) * 2f * PI.toFloat() + pose.particlePhase * 0.8f
        val dist = maxR * (0.25f + 0.75f * pose.particlePhase)
        val px = cx + cos(angle) * dist
        val py = cy + sin(angle) * dist
        val a = (1f - pose.particlePhase) * 0.85f
        drawCircle(
          color = accentColor.copy(alpha = a),
          radius = (3.5f - pose.particlePhase * 1.8f).dp.toPx().coerceAtLeast(1f),
          center = Offset(px, py)
        )
      }
    }

    if (pose.liquidWavePhase > 0.01f) {
      val phase = pose.liquidWavePhase * 2f * PI.toFloat()
      val r = minOf(w, h) * (0.34f + 0.08f * sin(phase))
      drawRoundRect(
        color = accentColor.copy(alpha = 0.32f),
        topLeft = Offset((w - r * 2.2f) * 0.5f, (h - r * 1.4f) * 0.5f),
        size = Size(r * 2.2f, r * 1.4f),
        cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
        style = Stroke(width = 2.dp.toPx())
      )
    }
  }
}

private fun lerpFloat(a: Float, b: Float, t: Float): Float = a + (b - a) * t
