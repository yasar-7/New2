package com.example.sonicdialer.ui.components

import android.graphics.Color as AndroidColor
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
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Pure JVM-testable HSV / RGB / HEX colour math for [CircularColorWheelPicker].
 */
object ColorWheelMath {
  data class HsvState(val hue: Float, val saturation: Float, val value: Float, val alpha: Float = 1f)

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
    val h = ((hue % 360f) + 360f) % 360f
    val s = saturation.coerceIn(0f, 1f)
    val v = value.coerceIn(0f, 1f)
    val a = (alpha.coerceIn(0f, 1f) * 255f).roundToInt().coerceIn(0, 255)
    val c = v * s
    val x = c * (1f - kotlin.math.abs((h / 60f) % 2f - 1f))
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
}

/**
 * In-memory session store for recently used colours & saved custom palettes,
 * avoiding heavy allocations on every drag frame while remaining instantly accessible.
 */
object SonicColorPaletteMemory {
  val recentColors = mutableStateListOf(
    0xFF30D158L, 0xFF64D2FFL, 0xFFFF453AL, 0xFFB388FFL, 0xFFFFD166L, 0xFF0A1019L, 0xFFFFFFFFL
  )
  val savedPalette = mutableStateListOf(
    0xFF00E676L, 0xFF00B0FFL, 0xFFFF5252L, 0xFF7C4DFFL
  )

  fun pushRecent(argb: Long) {
    recentColors.remove(argb)
    recentColors.add(0, argb)
    while (recentColors.size > 12) recentColors.removeAt(recentColors.lastIndex)
  }

  fun toggleSaved(argb: Long) {
    if (savedPalette.contains(argb)) savedPalette.remove(argb) else savedPalette.add(0, argb)
  }
}

/**
 * Professional draggable HSV circular colour wheel with live Saturation, Brightness (Value),
 * Opacity (Alpha), HEX/RGB manual inputs, recently used colours & saved palettes.
 */
@Composable
fun CircularColorWheelPicker(
  selectedArgb: Long,
  onColorChanged: (Long) -> Unit,
  modifier: Modifier = Modifier
) {
  val initialHsv = remember(selectedArgb) { ColorWheelMath.argbToHsv(selectedArgb) }
  var hue by remember { mutableFloatStateOf(initialHsv.hue) }
  var saturation by remember { mutableFloatStateOf(initialHsv.saturation) }
  var value by remember { mutableFloatStateOf(initialHsv.value) }
  var alpha by remember { mutableFloatStateOf(initialHsv.alpha) }

  val currentArgb = remember(hue, saturation, value, alpha) {
    ColorWheelMath.hsvToArgb(hue, saturation, value, alpha)
  }
  val (rVal, gVal, bVal) = remember(currentArgb) { ColorWheelMath.rgbComponents(currentArgb) }

  var hexInput by remember(currentArgb) { mutableStateOf(ColorWheelMath.argbToHex(currentArgb)) }
  var rInput by remember(rVal) { mutableStateOf(rVal.toString()) }
  var gInput by remember(gVal) { mutableStateOf(gVal.toString()) }
  var bInput by remember(bVal) { mutableStateOf(bVal.toString()) }

  fun emitFromHsv(h: Float, s: Float, v: Float, a: Float) {
    hue = h.coerceIn(0f, 360f)
    saturation = s.coerceIn(0f, 1f)
    value = v.coerceIn(0f, 1f)
    alpha = a.coerceIn(0f, 1f)
    onColorChanged(ColorWheelMath.hsvToArgb(hue, saturation, value, alpha))
  }

  fun emitFromArgb(argb: Long) {
    val hsv = ColorWheelMath.argbToHsv(argb)
    hue = hsv.hue
    saturation = hsv.saturation
    value = hsv.value
    alpha = hsv.alpha
    onColorChanged(argb)
  }

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    // Live colour swatch + HEX/RGB readout
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Box(
        modifier = Modifier
          .size(48.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(Color(currentArgb))
          .border(1.5.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
          .testTag("color_wheel_preview_swatch")
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = ColorWheelMath.argbToHex(currentArgb),
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold
        )
        Text(
          text = "RGB($rVal, $gVal, $bVal) • ${(alpha * 100).roundToInt()}%",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
      IconButton(
        onClick = { SonicColorPaletteMemory.toggleSaved(currentArgb) },
        modifier = Modifier.testTag("color_wheel_save_palette_btn")
      ) {
        Icon(
          imageVector = if (SonicColorPaletteMemory.savedPalette.contains(currentArgb)) Icons.Default.DeleteOutline else Icons.Default.Add,
          contentDescription = "Save colour to palette",
          tint = MaterialTheme.colorScheme.primary
        )
      }
    }

    // Interactive Circular Hue/Saturation Wheel
    Box(
      modifier = Modifier
        .size(212.dp)
        .aspectRatio(1f)
        .testTag("circular_color_wheel_canvas"),
      contentAlignment = Alignment.Center
    ) {
      val wheelColors = remember {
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
        val dist = hypot(dx, dy).coerceAtMost(radius)
        val angleDeg = ((atan2(dy, dx) * 180.0 / PI).toFloat() + 360f) % 360f
        emitFromHsv(angleDeg, (dist / radius).coerceIn(0f, 1f), value, alpha)
      }

      Canvas(
        modifier = Modifier
          .size(212.dp)
          .pointerInput(value, alpha) {
            detectTapGestures { offset ->
              updateFromTouch(offset, size.width / 2f)
            }
          }
          .pointerInput(value, alpha) {
            detectDragGestures { change, _ ->
              change.consume()
              updateFromTouch(change.position, size.width / 2f)
            }
          }
      ) {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        // Outer hue wheel
        drawCircle(
          brush = Brush.sweepGradient(colors = wheelColors, center = center),
          radius = radius,
          center = center
        )
        // Radial white center saturation fade
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(Color.White, Color.Transparent),
            center = center,
            radius = radius
          ),
          radius = radius,
          center = center
        )
        // Apply brightness overlay so wheel reflects Value slider live
        if (value < 0.99f) {
          drawCircle(
            color = Color.Black.copy(alpha = (1f - value).coerceIn(0f, 0.92f)),
            radius = radius,
            center = center
          )
        }
        drawCircle(
          color = Color.White.copy(alpha = 0.25f),
          radius = radius,
          center = center,
          style = Stroke(width = 1.5.dp.toPx())
        )
        // Thumb indicator
        val rad = hue * (PI / 180.0)
        val thumbDist = saturation * (radius - 8.dp.toPx())
        val thumbCenter = Offset(
          x = center.x + (cos(rad) * thumbDist).toFloat(),
          y = center.y + (sin(rad) * thumbDist).toFloat()
        )
        drawCircle(
          color = Color(currentArgb).copy(alpha = 1f),
          radius = 12.dp.toPx(),
          center = thumbCenter
        )
        drawCircle(
          color = Color.White,
          radius = 12.dp.toPx(),
          center = thumbCenter,
          style = Stroke(width = 2.5.dp.toPx())
        )
      }
    }

    // Saturation Slider
    Column(modifier = Modifier.fillMaxWidth()) {
      Text("Saturation ${(saturation * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall)
      Slider(
        value = saturation,
        onValueChange = { emitFromHsv(hue, it, value, alpha) },
        colors = SliderDefaults.colors(activeTrackColor = Color(ColorWheelMath.hsvToArgb(hue, 1f, value, 1f)))
      )
    }

    // Brightness Slider
    Column(modifier = Modifier.fillMaxWidth()) {
      Text("Brightness ${(value * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall)
      Slider(
        value = value,
        onValueChange = { emitFromHsv(hue, saturation, it, alpha) }
      )
    }

    // Opacity Slider
    Column(modifier = Modifier.fillMaxWidth()) {
      Text("Opacity ${(alpha * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall)
      Slider(
        value = alpha,
        onValueChange = { emitFromHsv(hue, saturation, value, it) }
      )
    }

    // Manual HEX input
    OutlinedTextField(
      value = hexInput,
      onValueChange = { raw ->
        hexInput = raw
        ColorWheelMath.parseHexToArgb(raw)?.let { parsed ->
          emitFromArgb(parsed)
        }
      },
      label = { Text("HEX (#RRGGBB or #AARRGGBB)") },
      singleLine = true,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("color_wheel_hex_input")
    )

    // Manual RGB inputs
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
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

    // Recent & Saved Palettes
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text("Recently Used", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(SonicColorPaletteMemory.recentColors.toList(), key = { "rec_$it" }) { argb ->
          Box(
            modifier = Modifier
              .size(34.dp)
              .clip(CircleShape)
              .background(Color(argb))
              .border(
                width = if (argb == currentArgb) 2.5.dp else 1.dp,
                color = if (argb == currentArgb) Color.White else Color.White.copy(alpha = 0.25f),
                shape = CircleShape
              )
              .clickable { emitFromArgb(argb) }
          )
        }
      }
      if (SonicColorPaletteMemory.savedPalette.isNotEmpty()) {
        Text("Saved Palette", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(SonicColorPaletteMemory.savedPalette.toList(), key = { "sav_$it" }) { argb ->
            Box(
              modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(argb))
                .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                .clickable { emitFromArgb(argb) }
            )
          }
        }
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
    title = { Text(title, fontWeight = FontWeight.Bold) },
    text = {
      Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
        CircularColorWheelPicker(
          selectedArgb = draftArgb,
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
