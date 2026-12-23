package com.example.sonicdialer.ui.components

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.sonicdialer.theme.DialpadShapeStyle
import com.example.sonicdialer.theme.VisualElementConfig
import com.example.sonicdialer.theme.VisualGradientType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Single-source-of-truth visual rendering helper shared by:
 * 1. CapCut Visual Studio live preview
 * 2. Fullscreen Demo Call
 * 3. Real incoming/outgoing/active call screens (`FullScreenCallLayout` & Dynamic Island)
 */
object VisualElementStyleHelper {

  fun shapeFor(el: VisualElementConfig, scaleFactor: Float = 1f): Shape = when (el.shape) {
    DialpadShapeStyle.CIRCLE -> CircleShape
    DialpadShapeStyle.OVAL -> RoundedCornerShape(percent = 45)
    DialpadShapeStyle.PILL -> RoundedCornerShape(50)
    DialpadShapeStyle.SQUIRCLE, DialpadShapeStyle.CUSTOM ->
      RoundedCornerShape((el.cornerRadiusDp * scaleFactor).coerceAtLeast(0f).dp)
  }

  /**
   * Builds a solid, linear (angle-aware), or radial multi-stop [Brush] for [el].
   */
  fun backgroundBrush(
    el: VisualElementConfig,
    fallbackColor: Color,
    widthPx: Float = 400f,
    heightPx: Float = 400f
  ): Brush {
    val gType = el.resolvedGradientType()
    if (gType == VisualGradientType.SOLID) {
      val base = el.bgColorArgb?.let { Color(it) } ?: fallbackColor
      return Brush.linearGradient(listOf(base, base))
    }
    val rawColors = el.resolvedGradientColors().map { Color(it) }
    val colors = if (rawColors.size >= 2) rawColors else listOf(fallbackColor, fallbackColor)
    return when (gType) {
      VisualGradientType.RADIAL -> {
        val radius = maxOf(widthPx, heightPx).coerceAtLeast(1f) * 0.72f
        Brush.radialGradient(
          colors = colors,
          center = Offset(widthPx / 2f, heightPx / 2f),
          radius = radius
        )
      }
      VisualGradientType.LINEAR, VisualGradientType.SOLID -> {
        val rad = el.gradientAngleDeg * (PI / 180.0)
        val dx = cos(rad).toFloat()
        val dy = sin(rad).toFloat()
        val cx = widthPx / 2f
        val cy = heightPx / 2f
        val span = maxOf(widthPx, heightPx).coerceAtLeast(1f) * 0.55f
        Brush.linearGradient(
          colors = colors,
          start = Offset(cx - dx * span, cy - dy * span),
          end = Offset(cx + dx * span, cy + dy * span)
        )
      }
    }
  }

  /**
   * Safe glow halo drawn behind an element without requiring API 31 RenderEffect.
   * Respects Low-RAM mode by simplifying layered rings.
   */
  fun Modifier.visualGlow(
    glowColorArgb: Long?,
    glowRadiusDp: Float,
    cornerRadiusDp: Float,
    isCircle: Boolean = false,
    lowRamMode: Boolean = false
  ): Modifier {
    val colorLong = glowColorArgb ?: return this
    if (glowRadiusDp <= 0.5f) return this
    val glowColor = Color(colorLong)
    val steps = if (lowRamMode) 2 else 4
    return drawBehind {
      val maxStroke = glowRadiusDp.dp.toPx()
      for (i in steps downTo 1) {
        val frac = i.toFloat() / steps.toFloat()
        val spread = maxStroke * frac
        val alpha = (0.34f * (1f - frac * 0.65f)).coerceIn(0.05f, 0.42f)
        if (isCircle) {
          drawCircle(
            color = glowColor.copy(alpha = alpha),
            radius = (size.minDimension / 2f) + spread * 0.5f,
            style = Stroke(width = spread)
          )
        } else {
          val cr = cornerRadiusDp.dp.toPx() + spread * 0.35f
          drawRoundRect(
            color = glowColor.copy(alpha = alpha),
            topLeft = Offset(-spread * 0.25f, -spread * 0.25f),
            size = androidx.compose.ui.geometry.Size(size.width + spread * 0.5f, size.height + spread * 0.5f),
            cornerRadius = CornerRadius(cr, cr),
            style = Stroke(width = spread * 0.55f)
          )
        }
      }
    }
  }

  /**
   * Applies optional tint & overlay colour layers on top of a surface/background.
   */
  fun Modifier.visualOverlays(el: VisualElementConfig): Modifier = drawWithContent {
    drawContent()
    el.tintColorArgb?.let { tc ->
      if (el.tintAlpha > 0.01f) {
        drawRect(color = Color(tc).copy(alpha = el.tintAlpha.coerceIn(0f, 0.85f)))
      }
    }
    el.overlayColorArgb?.let { oc ->
      if (el.overlayAlpha > 0.01f) {
        drawRect(color = Color(oc).copy(alpha = el.overlayAlpha.coerceIn(0f, 0.9f)))
      }
    }
  }

  /**
   * Safely applies Compose blur only on Android 12+ (API 31+) when not in Low-RAM mode.
   */
  fun Modifier.safeVisualBlur(blurDp: Float, lowRamMode: Boolean): Modifier {
    return if (!lowRamMode && blurDp >= 0.5f && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      this.blur(blurDp.coerceIn(0f, 24f).dp)
    } else {
      this
    }
  }

  /**
   * Applies shadow (with optional coloured ambient/spot shadow), clip, gradient/solid background,
   * overlays, and border consistently across editor preview, demo call, and real calls.
   */
  fun Modifier.applyVisualElementBox(
    el: VisualElementConfig,
    fallbackBg: Color,
    isSelected: Boolean = false,
    lowRamMode: Boolean = false,
    scaleFactor: Float = 1f,
    forceTransparentBgIfUnset: Boolean = false
  ): Modifier {
    val shape = shapeFor(el, scaleFactor)
    val shadowColor = el.shadowColorArgb?.let { Color(it) } ?: Color.Black
    val borderWidth = if (isSelected) 2.dp else (el.borderWidthDp * scaleFactor).coerceAtLeast(0f).dp
    val borderColor = if (isSelected) Color(0xFF00E5FF) else Color(el.borderColorArgb)
    val hasExplicitBg = el.gradientEnabled || el.bgColorArgb != null
    val bgBrush = when {
      forceTransparentBgIfUnset && !hasExplicitBg -> null
      el.gradientEnabled -> backgroundBrush(
        el = el,
        fallbackColor = fallbackBg,
        widthPx = (el.widthDp * 3f).coerceAtLeast(64f),
        heightPx = (el.heightDp * 3f).coerceAtLeast(64f)
      )
      else -> null
    }
    val solidBg = when {
      forceTransparentBgIfUnset && !hasExplicitBg -> Color.Transparent
      el.gradientEnabled -> Color.Transparent
      else -> el.bgColorArgb?.let { Color(it) } ?: fallbackBg
    }
    val elevDp: Dp = if (lowRamMode) 0.dp else (el.shadowDp * scaleFactor).coerceIn(0f, 24f).dp
    return this
      .visualGlow(
        glowColorArgb = el.glowColorArgb,
        glowRadiusDp = el.glowRadiusDp * scaleFactor,
        cornerRadiusDp = el.cornerRadiusDp * scaleFactor,
        isCircle = el.shape == DialpadShapeStyle.CIRCLE,
        lowRamMode = lowRamMode
      )
      .then(
        if (elevDp > 0.dp) {
          Modifier.shadow(
            elevation = elevDp,
            shape = shape,
            clip = false,
            ambientColor = shadowColor,
            spotColor = shadowColor
          )
        } else Modifier
      )
      .clip(shape)
      .then(
        if (bgBrush != null) Modifier.background(bgBrush, shape)
        else Modifier.background(solidBg, shape)
      )
      .visualOverlays(el)
      .then(
        if (borderWidth > 0.dp) Modifier.border(borderWidth, borderColor, shape) else Modifier
      )
  }
}

@Composable
fun VisualGradientBackgroundBox(
  bgEl: VisualElementConfig,
  fallbackStart: Color,
  fallbackEnd: Color,
  useFallbackGradient: Boolean,
  lowRamMode: Boolean,
  modifier: Modifier = Modifier
) {
  val gType = bgEl.resolvedGradientType()
  val bgMod = when {
    bgEl.gradientEnabled -> {
      val brush = VisualElementStyleHelper.backgroundBrush(
        el = bgEl,
        fallbackColor = fallbackStart,
        widthPx = 1080f,
        heightPx = 2200f
      )
      Modifier.background(brush)
    }
    bgEl.bgColorArgb != null -> Modifier.background(Color(bgEl.bgColorArgb))
    useFallbackGradient -> Modifier.background(Brush.verticalGradient(listOf(fallbackStart, fallbackEnd)))
    else -> Modifier.background(fallbackStart)
  }
  androidx.compose.foundation.layout.Box(
    modifier = modifier
      .then(bgMod)
      .then(with(VisualElementStyleHelper) { Modifier.visualOverlays(bgEl) })
  )
}
