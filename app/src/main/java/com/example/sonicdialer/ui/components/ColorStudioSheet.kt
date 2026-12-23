package com.example.sonicdialer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sonicdialer.theme.VisualElementConfig
import com.example.sonicdialer.theme.VisualGradientType
import kotlin.math.roundToInt

enum class ColorEditTarget(val label: String) {
  BACKGROUND("Fill / BG"),
  TEXT("Text"),
  ICON("Icon"),
  BORDER("Border"),
  SHADOW("Shadow"),
  GLOW("Glow"),
  OVERLAY("Overlay"),
  TINT("Tint")
}

private data class GradientPreset(
  val name: String,
  val stops: List<Long>,
  val type: VisualGradientType,
  val angle: Float
)

private val GRADIENT_PRESETS = listOf(
  GradientPreset("Ocean Glass", listOf(0xFF0A2444L, 0xFF18C9CCL, 0xFF03070FL), VisualGradientType.LINEAR, 135f),
  GradientPreset("Neon Dusk", listOf(0xFFFF007FL, 0xFF7B2FFFL, 0xFF0A0518L), VisualGradientType.LINEAR, 120f),
  GradientPreset("Emerald Pulse", listOf(0xFF00E676L, 0xFF00796BL, 0xFF020C0AL), VisualGradientType.RADIAL, 90f),
  GradientPreset("Sunset Flare", listOf(0xFFFF512FL, 0xFFDD2476L, 0xFF2B0A1EL), VisualGradientType.LINEAR, 45f),
  GradientPreset("AMOLED Velvet", listOf(0xFF1D2430L, 0xFF080A0EL, 0xFF000000L), VisualGradientType.LINEAR, 90f)
)

/**
 * CapCut-style Advanced Colour Studio bottom sheet for editing an individual [VisualElementConfig]:
 * supports independent fill/text/icon/border/shadow/glow/overlay/tint channels, segmented Color-Theory
 * wheel, harmony palettes, linear/radial multi-stop gradients, angle slider, blur & glow effects.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ColorStudioSheet(
  element: VisualElementConfig,
  initialTab: Int = 0,
  onApply: (VisualElementConfig) -> Unit,
  onDismiss: () -> Unit
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var draft by remember(element.id) { mutableStateOf(element) }
  var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
  var editTarget by remember { mutableStateOf(ColorEditTarget.BACKGROUND) }
  var activeStopIndex by remember { mutableIntStateOf(0) }

  fun readChannelColor(cfg: VisualElementConfig, target: ColorEditTarget): Long = when (target) {
    ColorEditTarget.BACKGROUND -> cfg.bgColorArgb ?: 0xFF162234L
    ColorEditTarget.TEXT -> cfg.textColorArgb ?: 0xFFFFFFFFL
    ColorEditTarget.ICON -> cfg.iconTintArgb ?: 0xFFFFFFFFL
    ColorEditTarget.BORDER -> cfg.borderColorArgb
    ColorEditTarget.SHADOW -> cfg.shadowColorArgb ?: 0xFF000000L
    ColorEditTarget.GLOW -> cfg.glowColorArgb ?: 0xFF18C9CCL
    ColorEditTarget.OVERLAY -> cfg.overlayColorArgb ?: 0xFF000000L
    ColorEditTarget.TINT -> cfg.tintColorArgb ?: 0xFF64D2FFL
  }

  fun writeChannelColor(cfg: VisualElementConfig, target: ColorEditTarget, argb: Long): VisualElementConfig =
    when (target) {
      ColorEditTarget.BACKGROUND -> cfg.copy(bgColorArgb = argb)
      ColorEditTarget.TEXT -> cfg.copy(textColorArgb = argb)
      ColorEditTarget.ICON -> cfg.copy(iconTintArgb = argb)
      ColorEditTarget.BORDER -> cfg.copy(borderColorArgb = argb)
      ColorEditTarget.SHADOW -> cfg.copy(shadowColorArgb = argb)
      ColorEditTarget.GLOW -> cfg.copy(glowColorArgb = argb, glowRadiusDp = if (cfg.glowRadiusDp < 1f) 10f else cfg.glowRadiusDp)
      ColorEditTarget.OVERLAY -> cfg.copy(overlayColorArgb = argb, overlayAlpha = if (cfg.overlayAlpha < 0.05f) 0.25f else cfg.overlayAlpha)
      ColorEditTarget.TINT -> cfg.copy(tintColorArgb = argb, tintAlpha = if (cfg.tintAlpha < 0.05f) 0.22f else cfg.tintAlpha)
    }

  val beforeColor = remember(element, editTarget) { readChannelColor(element, editTarget) }
  val activeChannelColor = readChannelColor(draft, editTarget)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = Color(0xFF0C1016),
    contentColor = Color.White
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(max = 680.dp)
        .padding(horizontal = 16.dp)
        .padding(bottom = 18.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      // Sheet Header with live element preview chip
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Box(
            modifier = Modifier
              .size(38.dp)
              .then(
                with(VisualElementStyleHelper) {
                  Modifier.applyVisualElementBox(
                    el = draft,
                    fallbackBg = Color(0xFF162234),
                    scaleFactor = 0.6f
                  )
                }
              ),
            contentAlignment = Alignment.Center
          ) {
            Text(
              "Aa",
              color = Color(draft.textColorArgb ?: 0xFFFFFFFFL),
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold
            )
          }
          Column {
            Text(
              "${element.id.label} Studio",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = Color.White
            )
            Text(
              "Live colour, gradient & FX editor",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFF9AA7B8)
            )
          }
        }
        IconButton(onClick = onDismiss) {
          Icon(Icons.Default.Close, contentDescription = "Cancel colour edits", tint = Color.White)
        }
      }

      // Tabs
      TabRow(
        selectedTabIndex = selectedTab,
        containerColor = Color(0xFF141922),
        contentColor = Color(0xFF18C9CC)
      ) {
        Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Colour Wheel") })
        Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Gradient") })
        Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Effects") })
      }

      Column(
        modifier = Modifier
          .weight(1f, fill = false)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        when (selectedTab) {
          0 -> {
            // Channel Target selector so editing Text/Icon/Border never mutates Fill
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
              ColorEditTarget.entries.forEach { target ->
                FilterChip(
                  selected = editTarget == target,
                  onClick = { editTarget = target },
                  label = { Text(target.label, fontSize = 11.sp) }
                )
              }
            }
            CircularColorWheelPicker(
              selectedArgb = activeChannelColor,
              beforeArgb = beforeColor,
              onColorChanged = { picked ->
                draft = writeChannelColor(draft, editTarget, picked)
              },
              showExtendedControls = true
            )
          }

          1 -> {
            // Live Gradient Preview Banner
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                  VisualElementStyleHelper.backgroundBrush(
                    el = draft.copy(gradientEnabled = true),
                    fallbackColor = Color(draft.gradientStartArgb),
                    widthPx = 900f,
                    heightPx = 180f
                  )
                )
                .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(16.dp)),
              contentAlignment = Alignment.Center
            ) {
              Text(
                "${draft.resolvedGradientType().label} • ${draft.gradientAngleDeg.roundToInt()}° • ${draft.resolvedGradientColors().size} stops",
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text("Enable Gradient Fill", color = Color.White, fontWeight = FontWeight.Medium)
              Switch(
                checked = draft.gradientEnabled,
                onCheckedChange = { enabled ->
                  draft = draft.copy(
                    gradientEnabled = enabled,
                    gradientType = if (enabled && draft.gradientType == VisualGradientType.SOLID.name) {
                      VisualGradientType.LINEAR.name
                    } else draft.gradientType
                  )
                }
              )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              VisualGradientType.entries.forEach { gType ->
                FilterChip(
                  selected = draft.resolvedGradientType() == gType,
                  onClick = {
                    draft = draft.copy(
                      gradientEnabled = gType != VisualGradientType.SOLID,
                      gradientType = gType.name
                    )
                  },
                  label = { Text(gType.label) }
                )
              }
            }

            if (draft.gradientEnabled) {
              Text("Gradient Angle: ${draft.gradientAngleDeg.roundToInt()}°", style = MaterialTheme.typography.labelSmall)
              Slider(
                value = draft.gradientAngleDeg,
                onValueChange = { draft = draft.copy(gradientAngleDeg = it) },
                valueRange = 0f..360f
              )

              val stops = draft.resolvedGradientColors().toMutableList()
              if (activeStopIndex !in stops.indices) activeStopIndex = 0

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text("Colour Stops (${stops.size}/5)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Row {
                  if (stops.size < 5) {
                    IconButton(onClick = {
                      val next = stops + 0xFF64D2FFL
                      draft = draft.copy(
                        gradientStops = next,
                        gradientStartArgb = next.first(),
                        gradientEndArgb = next.last()
                      )
                      activeStopIndex = next.lastIndex
                    }) {
                      Icon(Icons.Default.Add, contentDescription = "Add colour stop", tint = Color(0xFF18C9CC))
                    }
                  }
                  if (stops.size > 2) {
                    IconButton(onClick = {
                      val next = stops.toMutableList().apply { removeAt(activeStopIndex.coerceIn(0, lastIndex)) }
                      draft = draft.copy(
                        gradientStops = next,
                        gradientStartArgb = next.first(),
                        gradientEndArgb = next.last()
                      )
                      activeStopIndex = activeStopIndex.coerceIn(0, next.lastIndex)
                    }) {
                      Icon(Icons.Default.DeleteOutline, contentDescription = "Remove stop", tint = Color(0xFFFF453A))
                    }
                  }
                }
              }

              LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(stops.size) { idx ->
                  val isSel = idx == activeStopIndex
                  Box(
                    modifier = Modifier
                      .size(44.dp)
                      .clip(RoundedCornerShape(12.dp))
                      .background(Color(stops[idx]))
                      .border(if (isSel) 2.5.dp else 1.dp, if (isSel) Color(0xFF18C9CC) else Color.White.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                      .clickable { activeStopIndex = idx },
                    contentAlignment = Alignment.Center
                  ) {
                    Text("${idx + 1}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                  }
                }
              }

              CircularColorWheelPicker(
                selectedArgb = stops[activeStopIndex],
                beforeArgb = stops[activeStopIndex],
                showExtendedControls = false,
                onColorChanged = { picked ->
                  val next = stops.toMutableList().apply { this[activeStopIndex] = picked }
                  draft = draft.copy(
                    gradientStops = next,
                    gradientStartArgb = next.first(),
                    gradientMidArgb = if (next.size >= 3) next[1] else null,
                    gradientEndArgb = next.last()
                  )
                }
              )

              Text("Quick Gradient Presets", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
              LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(GRADIENT_PRESETS) { preset ->
                  Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF141922),
                    modifier = Modifier
                      .clip(RoundedCornerShape(12.dp))
                      .clickable {
                        draft = draft.copy(
                          gradientEnabled = true,
                          gradientType = preset.type.name,
                          gradientAngleDeg = preset.angle,
                          gradientStops = preset.stops,
                          gradientStartArgb = preset.stops.first(),
                          gradientMidArgb = preset.stops.getOrNull(1),
                          gradientEndArgb = preset.stops.last()
                        )
                      }
                  ) {
                    Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                      Box(
                        modifier = Modifier
                          .width(74.dp)
                          .height(26.dp)
                          .clip(RoundedCornerShape(8.dp))
                          .background(
                            VisualElementStyleHelper.backgroundBrush(
                              el = draft.copy(
                                gradientEnabled = true,
                                gradientType = preset.type.name,
                                gradientAngleDeg = preset.angle,
                                gradientStops = preset.stops
                              ),
                              fallbackColor = Color(preset.stops.first()),
                              widthPx = 220f,
                              heightPx = 80f
                            )
                          )
                      )
                      Spacer(Modifier.height(4.dp))
                      Text(preset.name, fontSize = 10.sp, color = Color.White)
                    }
                  }
                }
              }
            }
          }

          2 -> {
            Text("Border Width: ${String.format("%.1f", draft.borderWidthDp)} dp", style = MaterialTheme.typography.labelMedium)
            Slider(
              value = draft.borderWidthDp,
              onValueChange = { draft = draft.copy(borderWidthDp = it) },
              valueRange = 0f..8f
            )
            Text("Shadow Elevation: ${draft.shadowDp} dp", style = MaterialTheme.typography.labelMedium)
            Slider(
              value = draft.shadowDp.toFloat(),
              onValueChange = { draft = draft.copy(shadowDp = it.roundToInt()) },
              valueRange = 0f..24f
            )
            Text("Glow Radius: ${draft.glowRadiusDp.roundToInt()} dp", style = MaterialTheme.typography.labelMedium)
            Slider(
              value = draft.glowRadiusDp,
              onValueChange = { draft = draft.copy(glowRadiusDp = it) },
              valueRange = 0f..28f
            )
            Text("Surface Opacity: ${(draft.alpha * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium)
            Slider(
              value = draft.alpha,
              onValueChange = { draft = draft.copy(alpha = it) },
              valueRange = 0.1f..1.0f
            )
            Text("Overlay Strength: ${(draft.overlayAlpha * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium)
            Slider(
              value = draft.overlayAlpha,
              onValueChange = { draft = draft.copy(overlayAlpha = it) },
              valueRange = 0f..0.9f
            )
            Text("Tint Strength: ${(draft.tintAlpha * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium)
            Slider(
              value = draft.tintAlpha,
              onValueChange = { draft = draft.copy(tintAlpha = it) },
              valueRange = 0f..0.85f
            )
            Text("Blur Radius: ${draft.blurDp.roundToInt()} dp (API 31+ / auto-off in Low-RAM)", style = MaterialTheme.typography.labelMedium)
            Slider(
              value = draft.blurDp,
              onValueChange = { draft = draft.copy(blurDp = it) },
              valueRange = 0f..24f
            )
          }
        }
      }

      // Action Footer: Reset | Cancel | Apply
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        OutlinedButton(
          onClick = {
            draft = VisualElementConfig(id = element.id)
          },
          modifier = Modifier.testTag("color_studio_reset_btn")
        ) {
          Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("Reset")
        }
        OutlinedButton(
          onClick = onDismiss,
          modifier = Modifier.weight(1f)
        ) {
          Text("Cancel")
        }
        Button(
          onClick = {
            draft.bgColorArgb?.let { SonicColorPaletteMemory.pushRecent(it) }
            draft.textColorArgb?.let { SonicColorPaletteMemory.pushRecent(it) }
            onApply(VisualElementConfig.sanitize(draft))
          },
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF18C9CC)),
          modifier = Modifier
            .weight(1.3f)
            .testTag("color_studio_apply_btn")
        ) {
          Icon(Icons.Default.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("Apply", color = Color.Black, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}
