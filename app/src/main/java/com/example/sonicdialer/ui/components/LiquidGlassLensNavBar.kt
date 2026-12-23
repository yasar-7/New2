package com.example.sonicdialer.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.sonicdialer.assets.LiquidGlassAssetPack
import com.example.sonicdialer.theme.TextElementId
import com.example.ui.theme.LocalSonicColors
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Floating Apple-style Liquid Glass capsule bottom navigation bar featuring a REAL
 * finger-tracking optical magnifying lens bubble that slides across tabs with spring
 * physics, stretches slightly during motion, casts a chromatic rim sheen, and gently
 * inflates the active/hovered icon underneath.
 */
@Composable
fun LiquidGlassLensNavBar(
  items: List<LiquidNavItem>,
  currentRoute: String,
  onSelectRoute: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  if (items.isEmpty()) return
  val context = LocalContext.current
  val sonic = LocalSonicColors.current
  val cfg = sonic.themeConfig
  val palette = sonic.palette
  val accent = Color(palette.selectedStateArgb)
  val navBaseColor = if (palette.overrideActive) Color(palette.bottomNavArgb) else Color(cfg.dynamicIslandBgArgb)
  val navLabelBase = MaterialTheme.typography.labelSmall
  val navTextStyle = remember(sonic.themeConfig, sonic.customFonts, navLabelBase) {
    sonic.textStyleFor(TextElementId.NAV_LABELS, navLabelBase)
  }
  val lowMotion = sonic.settings.lowRamMode || sonic.settings.perfReduceMotion

  val selectedIdx = items.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)
  var isDragging by remember { mutableStateOf(false) }
  var dragFraction by remember { mutableFloatStateOf(LiquidGlassLensMath.slotCenterFraction(selectedIdx, items.size)) }
  var dragVelocityNorm by remember { mutableFloatStateOf(0f) }
  var lastTickIdx by remember { mutableIntStateOf(selectedIdx) }

  val targetFraction = if (isDragging) {
    dragFraction
  } else {
    LiquidGlassLensMath.slotCenterFraction(selectedIdx, items.size)
  }

  val animatedFraction by animateFloatAsState(
    targetValue = targetFraction,
    animationSpec = if (isDragging || lowMotion) {
      spring(stiffness = Spring.StiffnessHigh, dampingRatio = 1f)
    } else {
      spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy)
    },
    label = "lens_bubble_x"
  )

  val stretchX by animateFloatAsState(
    targetValue = if (isDragging && !lowMotion) LiquidGlassLensMath.computeBubbleStretchX(dragVelocityNorm) else 1f,
    animationSpec = spring(stiffness = Spring.StiffnessMedium, dampingRatio = 0.65f),
    label = "lens_bubble_stretch"
  )

  val lensElevate by animateFloatAsState(
    targetValue = if (isDragging && !lowMotion) 1.12f else 1f,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
    label = "lens_bubble_scale"
  )

  val rimBrush = Brush.linearGradient(
    colors = listOf(
      Color.White.copy(alpha = if (cfg.isDark) 0.56f else 0.92f),
      Color(0xFF64D2FF).copy(alpha = 0.25f),
      Color.White.copy(alpha = if (cfg.isDark) 0.14f else 0.45f),
      Color(0xFFFF7AD9).copy(alpha = 0.22f),
      Color.White.copy(alpha = if (cfg.isDark) 0.42f else 0.78f)
    )
  )

  val lensRimBrush = Brush.linearGradient(
    colors = listOf(
      Color.White.copy(alpha = 0.85f),
      accent.copy(alpha = 0.55f),
      Color(0xFF64D2FF).copy(alpha = 0.45f),
      Color.White.copy(alpha = 0.65f)
    )
  )

  Box(
    modifier = modifier
      .fillMaxWidth()
      .navigationBarsPadding()
      .padding(horizontal = 14.dp, vertical = 10.dp),
    contentAlignment = Alignment.Center
  ) {
    BoxWithConstraints(
      modifier = Modifier
        .widthIn(max = 540.dp)
        .fillMaxWidth()
        .height(68.dp)
        .shadow(
          elevation = if (lowMotion) 0.dp else 16.dp,
          shape = RoundedCornerShape(36.dp),
          clip = false,
          ambientColor = Color.Black,
          spotColor = accent.copy(alpha = 0.35f)
        )
        .clip(RoundedCornerShape(36.dp))
        .background(navBaseColor.copy(alpha = (cfg.glassOpacity + 0.08f).coerceIn(0.62f, 0.94f)))
        .background(
          Brush.verticalGradient(
            listOf(
              Color.White.copy(alpha = if (cfg.isDark) 0.14f else 0.52f),
              Color.Transparent,
              accent.copy(alpha = 0.08f)
            )
          )
        )
        .border(1.2.dp, rimBrush, RoundedCornerShape(36.dp))
        .testTag("liquid_glass_nav_bar")
    ) {
      val density = LocalDensity.current
      val innerPadPx = with(density) { 6.dp.toPx() }
      val totalWidthPx = with(density) { maxWidth.toPx() }
      val usableWidthPx = (totalWidthPx - innerPadPx * 2f).coerceAtLeast(1f)
      val slotWidthDp = (maxWidth - 12.dp) / items.size
      val lensWidthDp = slotWidthDp
      val lensCenterPx = animatedFraction * usableWidthPx
      val lensLeftPx = (lensCenterPx - with(density) { (lensWidthDp / 2f).toPx() })
        .coerceIn(0f, (usableWidthPx - with(density) { lensWidthDp.toPx() }).coerceAtLeast(0f))

      val dragModifier = Modifier.pointerInput(items.size, usableWidthPx) {
        detectHorizontalDragGestures(
          onDragStart = { startOffset ->
            isDragging = true
            dragFraction = LiquidGlassLensMath.computeCenterFraction(
              rawX = startOffset.x - innerPadPx,
              widthPx = usableWidthPx,
              tabCount = items.size
            )
            lastTickIdx = LiquidGlassLensMath.computeActiveIndex(dragFraction, items.size)
          },
          onHorizontalDrag = { change, dragAmount ->
            change.consume()
            val nextFrac = LiquidGlassLensMath.computeCenterFraction(
              rawX = change.position.x - innerPadPx,
              widthPx = usableWidthPx,
              tabCount = items.size
            )
            dragVelocityNorm = (abs(dragAmount) / 28f).coerceIn(0f, 1f)
            dragFraction = nextFrac
            val nextIdx = LiquidGlassLensMath.computeActiveIndex(nextFrac, items.size)
            if (nextIdx != lastTickIdx) {
              lastTickIdx = nextIdx
              LiquidGlassAssetPack.findAudio("glass_lens_tick")?.let {
                LiquidGlassAssetPack.playChime(context, it, isExplicitPreview = false)
              }
            }
          },
          onDragEnd = {
            val targetIdx = LiquidGlassLensMath.computeActiveIndex(dragFraction, items.size)
            isDragging = false
            dragVelocityNorm = 0f
            onSelectRoute(items[targetIdx].route)
          },
          onDragCancel = {
            isDragging = false
            dragVelocityNorm = 0f
          }
        )
      }

      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(6.dp)
          .then(dragModifier)
      ) {
        // Sliding Optical Magnifying Glass Lens Bubble
        Box(
          modifier = Modifier
            .offset { IntOffset(lensLeftPx.roundToInt(), 0) }
            .width(lensWidthDp)
            .fillMaxHeight()
            .graphicsLayer {
              scaleX = stretchX * lensElevate
              scaleY = lensElevate
            }
            .clip(RoundedCornerShape(30.dp))
            .background(
              Brush.verticalGradient(
                listOf(
                  Color.White.copy(alpha = if (cfg.isDark) 0.24f else 0.78f),
                  accent.copy(alpha = if (isDragging) 0.30f else 0.22f),
                  Color.White.copy(alpha = if (cfg.isDark) 0.08f else 0.32f)
                )
              )
            )
            .border(1.4.dp, lensRimBrush, RoundedCornerShape(30.dp))
        )

        // Tab Icons & Labels (zooming smoothly under the lens bubble)
        Row(
          modifier = Modifier.fillMaxSize(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          items.forEachIndexed { idx, item ->
            val active = if (isDragging) {
              LiquidGlassLensMath.computeActiveIndex(dragFraction, items.size) == idx
            } else {
              currentRoute == item.route
            }
            val itemScale = if (lowMotion) 1f else {
              LiquidGlassLensMath.computeItemScale(
                index = idx,
                lensCenterFraction = animatedFraction,
                tabCount = items.size,
                isDragging = isDragging
              )
            }

            Box(
              modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clickable(
                  interactionSource = remember { MutableInteractionSource() },
                  indication = null,
                  onClick = { onSelectRoute(item.route) }
                )
                .testTag("nav_${item.route}"),
              contentAlignment = Alignment.Center
            ) {
              Column(
                modifier = Modifier.graphicsLayer {
                  scaleX = itemScale
                  scaleY = itemScale
                },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
              ) {
                Icon(
                  imageVector = if (active) item.selectedIcon else item.unselectedIcon,
                  contentDescription = item.label,
                  tint = if (active) {
                    if (cfg.isDark) Color.White else accent
                  } else {
                    Color(palette.iconArgb).copy(alpha = 0.70f)
                  },
                  modifier = Modifier.size(21.dp)
                )
                Text(
                  text = sonic.transformedText(TextElementId.NAV_LABELS, item.label),
                  style = navTextStyle,
                  fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                  color = if (active) {
                    if (cfg.isDark) Color.White else accent
                  } else {
                    Color(palette.textSecondaryArgb)
                  },
                  maxLines = 1
                )
              }
            }
          }
        }
      }
    }
  }
}
