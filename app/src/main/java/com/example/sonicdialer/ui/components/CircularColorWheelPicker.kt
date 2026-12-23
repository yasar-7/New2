package com.example.sonicdialer.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

enum class ColorWheelStyle(val label: String) {
  THEORY_SEGMENTED("Color Theory"),
  SMOOTH_HSV("Smooth Wheel")
}

enum class ColorHarmonyType(val label: String, val caption: String) {
  ANALOGOUS("Analogous", "Adjacent hues on wheel"),
  TRIADIC("Triadic", "3 hues spaced 120°"),
  COMPLEMENTARY("Complementary", "Opposite 180° hues"),
  SQUARE("Square", "4 hues spaced 90°"),
  GRAYSCALE("Grayscale", "Intensity of black"),
  MONOCHROMATIC("Monochromatic", "Single-hue tints & shades")
}

data class ColorPresetCollection(
  val name: String,
  val colors: List<Long>
)

/**
 * Pure JVM-testable HSV / RGB / HEX & Color-Theory harmony math.
 */
object ColorWheelMath {
  data class HsvState(val hue: Float, val saturation: Float, val value: Float, val alpha: Float = 1f)

  fun normalizeHue(hue: Float): Float = ((hue % 360f) + 360f) % 360f

  fun argbToHsv(argb: Long): HsvState {
    val a = ((argb shr 24) and 0xFFL).toFloat() / 255f
    val r = ((argb shr 16) and 0xFFL).toFloat() / 255f
    val g = ((argb shr 8) and 0xFFL).toFloat() / 255f
    val b = (argb and 0xFFL).toFloat() / 255f
    val max = maxOf(r, g, b)
    val min = minOf(r, g, b)
    val delta = max - min
    val h = when {
      delta == 0f -> 0f
      max == r -> 60f * (((g - b) / delta) % 6f)
      max == g -> 60f * (((b - r) / delta) + 2f)
      else -> 60f * (((r - g) / delta) + 4f)
    }.let { if (it < 0f) it + 360f else it }
    val s = if (max == 0f) 0f else delta / max
    return HsvState(h.coerceIn(0f, 360f), s.coerceIn(0f, 1f), max.coerceIn(0f, 1f), a.coerceIn(0f, 1f))
  }

  fun hsvToArgb(hue: Float, saturation: Float, value: Float, alpha: Float = 1f): Long {
    val h = normalizeHue(hue)
    val s = saturation.coerceIn(0f, 1f)
    val v = value.coerceIn(0f, 1f)
    val a = (alpha.coerceIn(0f, 1f) * 255f).roundToInt().coerceIn(0, 255)
    val c = v * s
    val x = c * (1f - abs((h / 60f) % 2f - 1f))
    val m = v - c
    val (rf, gf, bf) = when {
      h < 60f -> Triple(c, x, 0f)
      h < 120f -> Triple(x, c, 0f)
      h < 180f -> Triple(0f, c, x)
      h < 240f -> Triple(0f, x, c)
      h < 300f -> Triple(x, 0f, c)
      else -> Triple(c, 0f, x)
    }
    val r = ((rf + m) * 255f).roundToInt().coerceIn(0, 255)
    val g = ((gf + m) * 255f).roundToInt().coerceIn(0, 255)
    val b = ((bf + m) * 255f).roundToInt().coerceIn(0, 255)
    return (a.toLong() shl 24) or (r.toLong() shl 16) or (g.toLong() shl 8) or b.toLong()
  }

  fun argbToHex(argb: Long, includeAlpha: Boolean = true): String {
    return if (includeAlpha) {
      String.format("#%08X", argb and 0xFFFFFFFFL)
    } else {
      String.format("#%06X", argb and 0xFFFFFFL)
    }
  }

  fun parseHexToArgb(raw: String): Long? {
    val clean = raw.trim().removePrefix("#").uppercase()
    if (!clean.matches(Regex("^[0-9A-F]{6}$|^[0-9A-F]{8}$"))) return null
    val parsed = clean.toLongOrNull(16) ?: return null
    return if (clean.length == 6) 0xFF000000L or parsed else parsed
  }

  fun rgbComponents(argb: Long): Triple<Int, Int, Int> {
    val r = ((argb shr 16) and 0xFFL).toInt()
    val g = ((argb shr 8) and 0xFFL).toInt()
    val b = (argb and 0xFFL).toInt()
    return Triple(r, g, b)
  }

  fun rgbToArgb(r: Int, g: Int, b: Int, alpha: Float = 1f): Long {
    val a = (alpha.coerceIn(0f, 1f) * 255f).roundToInt().coerceIn(0, 255)
    return (a.toLong() shl 24) or
      (r.coerceIn(0, 255).toLong() shl 16) or
      (g.coerceIn(0, 255).toLong() shl 8) or
      b.coerceIn(0, 255).toLong()
  }

  /**
   * Maps polar touch coordinates on the segmented Color-Theory wheel (24 hue wedges x 7 tint rings)
   * into exact hue (center of wedge) and saturation (center of ring).
   */
  fun segmentedWheelToHsv(
    dx: Float,
    dy: Float,
    radius: Float,
    value: Float,
    alpha: Float,
    segments: Int = 24,
    rings: Int = 7
  ): HsvState {
    val rSafe = radius.coerceAtLeast(1f)
    val dist = hypot(dx, dy).coerceAtMost(rSafe)
    val normDist = (dist / rSafe).coerceIn(0f, 0.9999f)
    val angle = normalizeHue((atan2(dy, dx) * 180.0 / PI).toFloat())
    val segIdx = floor(angle / (360f / segments)).toInt().coerceIn(0, segments - 1)
    val ringIdx = floor(normDist * rings).toInt().coerceIn(0, rings - 1)
    val snappedHue = normalizeHue((segIdx + 0.5f) * (360f / segments))
    // Innermost ring is near-white pastel tint; outermost ring is vivid pure hue
    val snappedSat = if (ringIdx == 0 && normDist < 0.14f) 0f else ((ringIdx + 0.5f) / rings).coerceIn(0.08f, 1f)
    return HsvState(snappedHue, snappedSat, value.coerceIn(0f, 1f), alpha.coerceIn(0f, 1f))
  }

  fun isWarmHue(hue: Float): Boolean {
    val h = normalizeHue(hue)
    return h < 95f || h >= 285f
  }

  /**
   * Generates mathematically accurate Color-Theory harmony palettes from [baseArgb].
   */
  fun harmonyPalette(baseArgb: Long, type: ColorHarmonyType): List<Long> {
    val hsv = argbToHsv(baseArgb)
    val sat = hsv.saturation.coerceAtLeast(0.45f)
    val v = hsv.value.coerceAtLeast(0.55f)
    val a = hsv.alpha
    return when (type) {
      ColorHarmonyType.ANALOGOUS -> listOf(-30f, -15f, 0f, 15f, 30f).map { d ->
        hsvToArgb(hsv.hue + d, sat, v, a)
      }
      ColorHarmonyType.TRIADIC -> listOf(0f, 120f, 240f).map { d ->
        hsvToArgb(hsv.hue + d, sat, v, a)
      }
      ColorHarmonyType.COMPLEMENTARY -> listOf(
        hsvToArgb(hsv.hue, sat, v, a),
        hsvToArgb(hsv.hue, (sat * 0.55f).coerceIn(0.2f, 1f), (v * 1.05f).coerceIn(0.2f, 1f), a),
        hsvToArgb(hsv.hue + 180f, sat, v, a),
        hsvToArgb(hsv.hue + 180f, (sat * 0.55f).coerceIn(0.2f, 1f), (v * 1.05f).coerceIn(0.2f, 1f), a)
      )
      ColorHarmonyType.SQUARE -> listOf(0f, 90f, 180f, 270f).map { d ->
        hsvToArgb(hsv.hue + d, sat, v, a)
      }
      ColorHarmonyType.GRAYSCALE -> listOf(0.92f, 0.72f, 0.52f, 0.30f, 0.12f).map { lv ->
        hsvToArgb(0f, 0f, lv, a)
      }
      ColorHarmonyType.MONOCHROMATIC -> listOf(
        hsvToArgb(hsv.hue, (sat * 0.35f).coerceIn(0.15f, 1f), 0.98f, a),
        hsvToArgb(hsv.hue, (sat * 0.65f).coerceIn(0.2f, 1f), 0.90f, a),
        hsvToArgb(hsv.hue, sat, v, a),
        hsvToArgb(hsv.hue, (sat * 1.0f).coerceIn(0.2f, 1f), (v * 0.72f).coerceIn(0.15f, 1f), a),
        hsvToArgb(hsv.hue, (sat * 1.0f).coerceIn(0.2f, 1f), (v * 0.45f).coerceIn(0.12f, 1f), a)
      )
    }
  }
}

/**
 * Session memory for recently used colours, favourites, custom saved palette, and preset collections.
 */
object SonicColorPaletteMemory {
  val recentColors = mutableStateListOf(
    0xFF30D158L, 0xFF64D2FFL, 0xFFFF453AL, 0xFFB388FFL, 0xFFFFD166L, 0xFF18C9CCL, 0xFF0A1019L, 0xFFFFFFFFL
  )
  val favoriteColors = mutableStateListOf(
    0xFF18C9CCL, 0xFF00E676L, 0xFFFF4081L, 0xFF7C4DFFL
  )
  val savedPalette = mutableStateListOf(
    0xFF00E676L, 0xFF00B0FFL, 0xFFFF5252L, 0xFF7C4DFFL, 0xFFFF9100L, 0xFFEA80FCL
  )

  val presetCollections: List<ColorPresetCollection> = listOf(
    ColorPresetCollection(
      name = "Liquid Glass",
      colors = listOf(0xFF09223AL, 0xFF18C9CCL, 0xFF64D2FFL, 0xFF30D158L, 0xFFF7FAFFL)
    ),
    ColorPresetCollection(
      name = "AMOLED Luxe",
      colors = listOf(0xFF000000L, 0xFF11151CL, 0xFF00E676L, 0xFFFFD54FL, 0xFFFFFFFFL)
    ),
    ColorPresetCollection(
      name = "Neon Cyber",
      colors = listOf(0xFFFF007FL, 0xFF00F0FFL, 0xFF7B2FFFL, 0xFF39FF14L, 0xFF0E051FL)
    ),
    ColorPresetCollection(
      name = "Warm Sunset",
      colors = listOf(0xFFFF512FL, 0xFFDD2476L, 0xFFFFB347L, 0xFF3B132AL, 0xFFFFF3E0L)
    )
  )

  fun pushRecent(argb: Long) {
    recentColors.remove(argb)
    recentColors.add(0, argb)
    while (recentColors.size > 14) recentColors.removeAt(recentColors.lastIndex)
  }

  fun toggleSaved(argb: Long) {
    if (savedPalette.contains(argb)) savedPalette.remove(argb) else savedPalette.add(0, argb)
  }

  fun toggleFavorite(argb: Long) {
    if (favoriteColors.contains(argb)) favoriteColors.remove(argb) else favoriteColors.add(0, argb)
  }
}

/**
 * Interactive professional Colour Wheel supporting:
 * - Segmented Color-Theory Wheel (24 hue wedges × 7 concentric tint-to-vivid rings, COOL/WARM arcs)
 * - Smooth Continuous HSV Wheel
 * - Inner Saturation / Brightness picker square (toggleable)
 * - Full synchronized H, S, B, Alpha, R, G, B sliders & numeric inputs + Copy HEX
 * - Before / After comparison swatch
 * - Color-Theory Harmony Palettes (Analogous, Triadic, Complementary, Square, Grayscale, Monochromatic)
 * - Favourites, Recently Used, Saved Custom Palette, and Preset Collections
 */
@Composable
fun CircularColorWheelPicker(
  selectedArgb: Long,
  onColorChanged: (Long) -> Unit,
  modifier: Modifier = Modifier,
  beforeArgb: Long = selectedArgb,
  showExtendedControls: Boolean = true
) {
  val clipboard = LocalClipboardManager.current
  val initialHsv = remember(selectedArgb) { ColorWheelMath.argbToHsv(selectedArgb) }
  var hue by remember { mutableFloatStateOf(initialHsv.hue) }
  var saturation by remember { mutableFloatStateOf(initialHsv.saturation) }
  var value by remember { mutableFloatStateOf(initialHsv.value) }
  var alpha by remember { mutableFloatStateOf(initialHsv.alpha) }
  var wheelStyle by remember { mutableStateOf(ColorWheelStyle.THEORY_SEGMENTED) }
  var harmonyType by remember { mutableStateOf(ColorHarmonyType.COMPLEMENTARY) }
  var copiedFeedback by remember { mutableStateOf(false) }

  val currentArgb = remember(hue, saturation, value, alpha) {
    ColorWheelMath.hsvToArgb(hue, saturation, value, alpha)
  }
  val (rVal, gVal, bVal) = remember(currentArgb) { ColorWheelMath.rgbComponents(currentArgb) }

  var hexInput by remember(currentArgb) { mutableStateOf(ColorWheelMath.argbToHex(currentArgb)) }
  var rInput by remember(rVal) { mutableStateOf(rVal.toString()) }
  var gInput by remember(gVal) { mutableStateOf(gVal.toString()) }
  var bInput by remember(bVal) { mutableStateOf(bVal.toString()) }

  fun emitFromHsv(h: Float, s: Float, v: Float, a: Float) {
    hue = ColorWheelMath.normalizeHue(h)
    saturation = s.coerceIn(0f, 1f)
    value = v.coerceIn(0f, 1f)
    alpha = a.coerceIn(0f, 1f)
    copiedFeedback = false
    onColorChanged(ColorWheelMath.hsvToArgb(hue, saturation, value, alpha))
  }

  fun emitFromArgb(argb: Long) {
    val hsv = ColorWheelMath.argbToHsv(argb)
    hue = hsv.hue
    saturation = hsv.saturation
    value = hsv.value
    alpha = hsv.alpha
    copiedFeedback = false
    onColorChanged(argb)
  }

  val harmonyColors = remember(currentArgb, harmonyType) {
    ColorWheelMath.harmonyPalette(currentArgb, harmonyType)
  }

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    // Before / After Comparison Swatch + HEX + Copy + Favourite + Save
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Row(
        modifier = Modifier
          .width(72.dp)
          .height(44.dp)
          .clip(RoundedCornerShape(12.dp))
          .border(1.5.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
          .testTag("color_wheel_preview_swatch")
      ) {
        Box(
          modifier = Modifier
            .weight(1f)
            .height(44.dp)
            .background(Color(beforeArgb))
            .clickable { emitFromArgb(beforeArgb) }
        )
        Box(
          modifier = Modifier
            .weight(1f)
            .height(44.dp)
            .background(Color(currentArgb))
        )
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = ColorWheelMath.argbToHex(currentArgb),
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold
        )
        Text(
          text = if (copiedFeedback) "Copied HEX to clipboard" else "RGB($rVal,$gVal,$bVal) • ${(alpha * 100).roundToInt()}% • ${if (ColorWheelMath.isWarmHue(hue)) "WARM" else "COOL"}",
          style = MaterialTheme.typography.labelSmall,
          color = if (copiedFeedback) Color(0xFF18C9CC) else MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1
        )
      }
      IconButton(
        onClick = {
          clipboard.setText(AnnotatedString(ColorWheelMath.argbToHex(currentArgb)))
          copiedFeedback = true
        },
        modifier = Modifier.testTag("color_wheel_copy_hex_btn")
      ) {
        Icon(Icons.Default.ContentCopy, contentDescription = "Copy HEX", tint = Color(0xFF18C9CC), modifier = Modifier.size(18.dp))
      }
      IconButton(
        onClick = { SonicColorPaletteMemory.toggleFavorite(currentArgb) },
        modifier = Modifier.testTag("color_wheel_favorite_btn")
      ) {
        val isFav = SonicColorPaletteMemory.favoriteColors.contains(currentArgb)
        Icon(
          imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
          contentDescription = "Favourite colour",
          tint = if (isFav) Color(0xFFFF4081) else MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(18.dp)
        )
      }
      IconButton(
        onClick = { SonicColorPaletteMemory.toggleSaved(currentArgb) },
        modifier = Modifier.testTag("color_wheel_save_palette_btn")
      ) {
        val isSaved = SonicColorPaletteMemory.savedPalette.contains(currentArgb)
        Icon(
          imageVector = if (isSaved) Icons.Default.DeleteOutline else Icons.Default.Add,
          contentDescription = "Save colour to palette",
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp)
        )
      }
    }

    // Wheel Style Mode Toggle
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      ColorWheelStyle.entries.forEach { st ->
        FilterChip(
          selected = wheelStyle == st,
          onClick = { wheelStyle = st },
          label = { Text(st.label, fontSize = 11.sp) }
        )
      }
    }

    // Interactive Segmented Color-Theory Wheel / Smooth Continuous HSV Wheel
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text("C\nO\nO\nL", fontSize = 9.sp, lineHeight = 11.sp, color = Color(0xFF64D2FF), fontWeight = FontWeight.Bold)
      Spacer(Modifier.width(8.dp))
      Box(
        modifier = Modifier
          .size(220.dp)
          .aspectRatio(1f)
          .testTag("circular_color_wheel_canvas"),
        contentAlignment = Alignment.Center
      ) {
        val smoothColors = remember {
          listOf(
            Color(0xFFFF0000),
            Color(0xFFFFFF00),
            Color(0xFF00FF00),
            Color(0xFF00FFFF),
            Color(0xFF0000FF),
            Color(0xFFFF00FF),
            Color(0xFFFF0000)
          )
        }

        fun updateFromTouch(offset: Offset, radius: Float) {
          val dx = offset.x - radius
          val dy = offset.y - radius
          if (wheelStyle == ColorWheelStyle.THEORY_SEGMENTED) {
            val picked = ColorWheelMath.segmentedWheelToHsv(dx, dy, radius, value, alpha, segments = 24, rings = 7)
            emitFromHsv(picked.hue, picked.saturation, picked.value, picked.alpha)
          } else {
            val dist = hypot(dx, dy).coerceAtMost(radius)
            val angleDeg = ColorWheelMath.normalizeHue((atan2(dy, dx) * 180.0 / PI).toFloat())
            emitFromHsv(angleDeg, (dist / radius).coerceIn(0f, 1f), value, alpha)
          }
        }

        Canvas(
          modifier = Modifier
            .size(220.dp)
            .pointerInput(wheelStyle, value, alpha) {
              detectTapGestures { offset ->
                updateFromTouch(offset, size.width / 2f)
              }
            }
            .pointerInput(wheelStyle, value, alpha) {
              detectDragGestures { change, _ ->
                change.consume()
                updateFromTouch(change.position, size.width / 2f)
              }
            }
        ) {
          val radius = size.minDimension / 2f
          val center = Offset(size.width / 2f, size.height / 2f)

          if (wheelStyle == ColorWheelStyle.THEORY_SEGMENTED) {
            val segments = 24
            val rings = 7
            val sweep = 360f / segments
            // Draw concentric rings from outside in (vivid pure hue -> pastel -> white center)
            for (ring in (rings - 1) downTo 0) {
              val ringOuter = radius * ((ring + 1).toFloat() / rings)
              val sat = if (ring == 0) 0.14f else ((ring + 0.5f) / rings).coerceIn(0f, 1f)
              val topLeft = Offset(center.x - ringOuter, center.y - ringOuter)
              val sz = Size(ringOuter * 2f, ringOuter * 2f)
              for (seg in 0 until segments) {
                val startAngle = seg * sweep
                val cellHue = ColorWheelMath.normalizeHue(startAngle + sweep * 0.5f)
                val cellColor = Color(ColorWheelMath.hsvToArgb(cellHue, sat, value, 1f))
                drawArc(
                  color = cellColor,
                  startAngle = startAngle,
                  sweepAngle = sweep + 0.45f,
                  useCenter = true,
                  topLeft = topLeft,
                  size = sz
                )
              }
            }
            // Inner crisp pure white dot
            drawCircle(color = Color.White, radius = radius * 0.08f, center = center)
          } else {
            drawCircle(
              brush = Brush.sweepGradient(colors = smoothColors, center = center),
              radius = radius,
              center = center
            )
            drawCircle(
              brush = Brush.radialGradient(
                colors = listOf(Color.White, Color.Transparent),
                center = center,
                radius = radius
              ),
              radius = radius,
              center = center
            )
            if (value < 0.99f) {
              drawCircle(
                color = Color.Black.copy(alpha = (1f - value).coerceIn(0f, 0.92f)),
                radius = radius,
                center = center
              )
            }
          }

          drawCircle(
            color = Color.White.copy(alpha = 0.28f),
            radius = radius,
            center = center,
            style = Stroke(width = 1.5.dp.toPx())
          )

          // Active glowing selection pointer
          val rad = hue * (PI / 180.0)
          val thumbDist = saturation * (radius - 10.dp.toPx())
          val thumbCenter = Offset(
            x = center.x + (cos(rad) * thumbDist).toFloat(),
            y = center.y + (sin(rad) * thumbDist).toFloat()
          )
          drawCircle(color = Color.Black.copy(alpha = 0.55f), radius = 13.dp.toPx(), center = thumbCenter)
          drawCircle(color = Color(currentArgb).copy(alpha = 1f), radius = 10.dp.toPx(), center = thumbCenter)
          drawCircle(color = Color.White, radius = 11.dp.toPx(), center = thumbCenter, style = Stroke(width = 2.5.dp.toPx()))
        }
      }
      Spacer(Modifier.width(8.dp))
      Text("W\nA\nR\nM", fontSize = 9.sp, lineHeight = 11.sp, color = Color(0xFFFF8A65), fontWeight = FontWeight.Bold)
    }

    // Inner interactive Saturation / Brightness (SV) Precision Square
    if (showExtendedControls) {
      Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("Saturation & Brightness Pad", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(12.dp))
        ) {
          Canvas(
            modifier = Modifier
              .fillMaxWidth()
              .height(92.dp)
              .pointerInput(hue, alpha) {
                detectTapGestures { offset ->
                  val s = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                  val v = (1f - offset.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                  emitFromHsv(hue, s, v, alpha)
                }
              }
              .pointerInput(hue, alpha) {
                detectDragGestures { change, _ ->
                  change.consume()
                  val s = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                  val v = (1f - change.position.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                  emitFromHsv(hue, s, v, alpha)
                }
              }
          ) {
            val pureHue = Color(ColorWheelMath.hsvToArgb(hue, 1f, 1f, 1f))
            drawRect(brush = Brush.horizontalGradient(listOf(Color.White, pureHue)))
            drawRect(brush = Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
            val px = saturation * size.width
            val py = (1f - value) * size.height
            drawCircle(Color.White, radius = 8.dp.toPx(), center = Offset(px, py), style = Stroke(width = 2.dp.toPx()))
          }
        }
      }
    }

    // Hue, Saturation, Brightness, Opacity sliders
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text("Hue ${hue.roundToInt()}°", style = MaterialTheme.typography.labelSmall)
      Slider(
        value = hue,
        onValueChange = { emitFromHsv(it, saturation, value, alpha) },
        valueRange = 0f..360f,
        colors = SliderDefaults.colors(activeTrackColor = Color(ColorWheelMath.hsvToArgb(hue, 1f, 1f, 1f)))
      )
      Text("Saturation ${(saturation * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall)
      Slider(
        value = saturation,
        onValueChange = { emitFromHsv(hue, it, value, alpha) },
        colors = SliderDefaults.colors(activeTrackColor = Color(ColorWheelMath.hsvToArgb(hue, 1f, value, 1f)))
      )
      Text("Brightness ${(value * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall)
      Slider(
        value = value,
        onValueChange = { emitFromHsv(hue, saturation, it, alpha) }
      )
      Text("Opacity ${(alpha * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall)
      Slider(
        value = alpha,
        onValueChange = { emitFromHsv(hue, saturation, value, it) }
      )
    }

    // HEX & RGB numeric inputs
    OutlinedTextField(
      value = hexInput,
      onValueChange = { raw ->
        hexInput = raw
        ColorWheelMath.parseHexToArgb(raw)?.let { emitFromArgb(it) }
      },
      label = { Text("HEX (#RRGGBB or #AARRGGBB)") },
      singleLine = true,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("color_wheel_hex_input")
    )

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      OutlinedTextField(
        value = rInput,
        onValueChange = { s ->
          rInput = s.filter { it.isDigit() }.take(3)
          val rv = rInput.toIntOrNull()?.coerceIn(0, 255) ?: return@OutlinedTextField
          emitFromArgb(ColorWheelMath.rgbToArgb(rv, gVal, bVal, alpha))
        },
        label = { Text("R") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.weight(1f)
      )
      OutlinedTextField(
        value = gInput,
        onValueChange = { s ->
          gInput = s.filter { it.isDigit() }.take(3)
          val gv = gInput.toIntOrNull()?.coerceIn(0, 255) ?: return@OutlinedTextField
          emitFromArgb(ColorWheelMath.rgbToArgb(rVal, gv, bVal, alpha))
        },
        label = { Text("G") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.weight(1f)
      )
      OutlinedTextField(
        value = bInput,
        onValueChange = { s ->
          bInput = s.filter { it.isDigit() }.take(3)
          val bv = bInput.toIntOrNull()?.coerceIn(0, 255) ?: return@OutlinedTextField
          emitFromArgb(ColorWheelMath.rgbToArgb(rVal, gVal, bv, alpha))
        },
        label = { Text("B") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.weight(1f)
      )
    }

    if (showExtendedControls) {
      // Color Theory Harmony Generator
      Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Color-Theory Harmonies", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFF18C9CC))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(ColorHarmonyType.entries) { hType ->
            FilterChip(
              selected = harmonyType == hType,
              onClick = { harmonyType = hType },
              label = { Text(hType.label, fontSize = 11.sp) }
            )
          }
        }
        Text(harmonyType.caption, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          harmonyColors.forEach { hColor ->
            Column(
              modifier = Modifier.weight(1f),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(34.dp)
                  .clip(RoundedCornerShape(8.dp))
                  .background(Color(hColor))
                  .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                  .clickable { emitFromArgb(hColor) }
              )
              Text(
                ColorWheelMath.argbToHex(hColor, includeAlpha = false),
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
      }

      // Favourites, Recent, Saved Palette & Preset Collections
      PaletteSwatchRow("Favourite Colours", SonicColorPaletteMemory.favoriteColors.toList(), currentArgb, ::emitFromArgb)
      PaletteSwatchRow("Recently Used", SonicColorPaletteMemory.recentColors.toList(), currentArgb, ::emitFromArgb)
      if (SonicColorPaletteMemory.savedPalette.isNotEmpty()) {
        PaletteSwatchRow("Saved Custom Palette", SonicColorPaletteMemory.savedPalette.toList(), currentArgb, ::emitFromArgb)
      }

      Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Preset Collections", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        SonicColorPaletteMemory.presetCollections.forEach { col ->
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFF141820),
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text(col.name, style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Medium)
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                col.colors.forEach { c ->
                  Box(
                    modifier = Modifier
                      .size(22.dp)
                      .clip(CircleShape)
                      .background(Color(c))
                      .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                      .clickable { emitFromArgb(c) }
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun PaletteSwatchRow(
  title: String,
  colors: List<Long>,
  selectedArgb: Long,
  onPick: (Long) -> Unit
) {
  Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      items(colors, key = { "${title}_$it" }) { argb ->
        Box(
          modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(Color(argb))
            .border(
              width = if (argb == selectedArgb) 2.5.dp else 1.dp,
              color = if (argb == selectedArgb) Color(0xFF18C9CC) else Color.White.copy(alpha = 0.3f),
              shape = CircleShape
            )
            .clickable { onPick(argb) }
        )
      }
    }
  }
}

@Composable
fun ColorWheelPickerDialog(
  title: String,
  initialArgb: Long,
  onConfirm: (Long) -> Unit,
  onDismiss: () -> Unit
) {
  var draftArgb by remember(initialArgb) { mutableStateOf(initialArgb) }
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = Color(0xFF0E1218),
    title = { Text(title, fontWeight = FontWeight.Bold, color = Color.White) },
    text = {
      Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
        CircularColorWheelPicker(
          selectedArgb = draftArgb,
          beforeArgb = initialArgb,
          onColorChanged = { draftArgb = it }
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          SonicColorPaletteMemory.pushRecent(draftArgb)
          onConfirm(draftArgb)
        },
        modifier = Modifier.testTag("color_wheel_apply_btn")
      ) {
        Text("Apply Colour")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    }
  )
}
