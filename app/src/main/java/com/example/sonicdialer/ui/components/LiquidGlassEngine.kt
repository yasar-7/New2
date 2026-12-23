package com.example.sonicdialer.ui.components

import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

enum class LiquidPressAnimStyle(val label: String) {
  SPRING_BOUNCE("Spring Bounce"),
  SOFT_DEPTH("Soft Depth"),
  GLOSS_FLASH("Gloss Flash"),
  NONE("Instant")
}

/**
 * Persisted Liquid Glass 2.0 material definition controlling real optical sheen,
 * rim thickness, dispersion, blur, texture blending, shadow, glow & press physics.
 */
data class LiquidGlassMaterialConfig(
  val cornerRadiusDp: Int = 24,
  val transparency: Float = 0.72f,
  val blurIntensity: Float = 14f,
  val borderThicknessDp: Float = 1.2f,
  val highlightIntensity: Float = 0.78f,
  val reflectionIntensity: Float = 0.48f,
  val shadowDp: Int = 10,
  val glowRadiusDp: Float = 0f,
  val chromaticRimEnabled: Boolean = true,
  val textureAssetId: String = "",
  val textureAlpha: Float = 0.24f,
  val iconSizeDp: Int = 22,
  val pressAnimStyle: LiquidPressAnimStyle = LiquidPressAnimStyle.SPRING_BOUNCE
) {
  fun toJson(): JSONObject = JSONObject().apply {
    put("cornerRadiusDp", cornerRadiusDp)
    put("transparency", transparency.toDouble())
    put("blurIntensity", blurIntensity.toDouble())
    put("borderThicknessDp", borderThicknessDp.toDouble())
    put("highlightIntensity", highlightIntensity.toDouble())
    put("reflectionIntensity", reflectionIntensity.toDouble())
    put("shadowDp", shadowDp)
    put("glowRadiusDp", glowRadiusDp.toDouble())
    put("chromaticRimEnabled", chromaticRimEnabled)
    put("textureAssetId", textureAssetId)
    put("textureAlpha", textureAlpha.toDouble())
    put("iconSizeDp", iconSizeDp)
    put("pressAnimStyle", pressAnimStyle.name)
  }

  companion object {
    fun sanitize(raw: LiquidGlassMaterialConfig): LiquidGlassMaterialConfig = raw.copy(
      cornerRadiusDp = raw.cornerRadiusDp.coerceIn(0, 64),
      transparency = raw.transparency.coerceIn(0.18f, 0.98f),
      blurIntensity = raw.blurIntensity.coerceIn(0f, 30f),
      borderThicknessDp = raw.borderThicknessDp.coerceIn(0f, 4.5f),
      highlightIntensity = raw.highlightIntensity.coerceIn(0f, 1f),
      reflectionIntensity = raw.reflectionIntensity.coerceIn(0f, 1f),
      shadowDp = raw.shadowDp.coerceIn(0, 28),
      glowRadiusDp = raw.glowRadiusDp.coerceIn(0f, 28f),
      textureAssetId = raw.textureAssetId.trim().take(64),
      textureAlpha = raw.textureAlpha.coerceIn(0f, 0.85f),
      iconSizeDp = raw.iconSizeDp.coerceIn(14, 38)
    )

    fun fromJson(obj: JSONObject?): LiquidGlassMaterialConfig {
      if (obj == null) return LiquidGlassMaterialConfig()
      val style = runCatching {
        LiquidPressAnimStyle.valueOf(obj.optString("pressAnimStyle", LiquidPressAnimStyle.SPRING_BOUNCE.name))
      }.getOrDefault(LiquidPressAnimStyle.SPRING_BOUNCE)
      return sanitize(
        LiquidGlassMaterialConfig(
          cornerRadiusDp = obj.optInt("cornerRadiusDp", 24),
          transparency = obj.optDouble("transparency", 0.72).toFloat(),
          blurIntensity = obj.optDouble("blurIntensity", 14.0).toFloat(),
          borderThicknessDp = obj.optDouble("borderThicknessDp", 1.2).toFloat(),
          highlightIntensity = obj.optDouble("highlightIntensity", 0.78).toFloat(),
          reflectionIntensity = obj.optDouble("reflectionIntensity", 0.48).toFloat(),
          shadowDp = obj.optInt("shadowDp", 10),
          glowRadiusDp = obj.optDouble("glowRadiusDp", 0.0).toFloat(),
          chromaticRimEnabled = obj.optBoolean("chromaticRimEnabled", true),
          textureAssetId = obj.optString("textureAssetId", ""),
          textureAlpha = obj.optDouble("textureAlpha", 0.24).toFloat(),
          iconSizeDp = obj.optInt("iconSizeDp", 22),
          pressAnimStyle = style
        )
      )
    }
  }
}

/**
 * Pure JVM-testable math for the Liquid Glass dragging magnifying lens navigation bar.
 */
object LiquidGlassLensMath {
  fun computeCenterFraction(rawX: Float, widthPx: Float, tabCount: Int): Float {
    if (tabCount <= 1 || widthPx <= 1f) return 0.5f
    val halfSlot = 0.5f / tabCount
    return (rawX / widthPx).coerceIn(halfSlot, 1f - halfSlot)
  }

  fun computeActiveIndex(centerFraction: Float, tabCount: Int): Int {
    if (tabCount <= 1) return 0
    return (centerFraction * tabCount).toInt().coerceIn(0, tabCount - 1)
  }

  fun slotCenterFraction(index: Int, tabCount: Int): Float {
    if (tabCount <= 1) return 0.5f
    return (index.coerceIn(0, tabCount - 1) + 0.5f) / tabCount
  }

  fun computeItemScale(index: Int, lensCenterFraction: Float, tabCount: Int, isDragging: Boolean): Float {
    if (tabCount <= 1) return 1f
    val slotCenter = slotCenterFraction(index, tabCount)
    val dist = abs(lensCenterFraction - slotCenter) * tabCount
    val proximity = (1f - dist).coerceIn(0f, 1f)
    val maxBoost = if (isDragging) 0.22f else 0.06f
    return 1f + proximity * maxBoost
  }

  fun computeBubbleStretchX(velocityNormalized: Float): Float {
    return 1f + (abs(velocityNormalized).coerceIn(0f, 1f) * 0.16f)
  }
}

/**
 * API 33+ (Android 13 — Realme 8 5G native!) AGSL optical rim/caustic shader helper.
 * Cleanly skips shader creation on API < 33 or Low-RAM mode.
 */
object LiquidGlassShaderHelper {
  private const val CAUSTIC_EDGE_AGSL = """
    uniform shader content;
    uniform float2 resolution;
    uniform float rimStrength;
    half4 main(float2 fragCoord) {
      float2 uv = fragCoord / max(resolution, float2(1.0));
      half4 base = content.eval(fragCoord);
      float edgeDist = min(min(uv.x, 1.0 - uv.x), min(uv.y, 1.0 - uv.y));
      float rim = smoothstep(0.14, 0.0, edgeDist) * rimStrength;
      half4 rShift = content.eval(fragCoord + float2(rim * 2.5, 0.0));
      half4 bShift = content.eval(fragCoord - float2(rim * 2.5, 0.0));
      half3 disp = half3(rShift.r, base.g, bShift.b);
      return half4(mix(base.rgb, disp, rim * 0.55), base.a);
    }
  """

  @RequiresApi(Build.VERSION_CODES.TIRAMISU)
  fun createDispersionEffect(widthPx: Float, heightPx: Float, rimStrength: Float): AndroidRenderEffect? {
    return runCatching {
      val shader = RuntimeShader(CAUSTIC_EDGE_AGSL)
      shader.setFloatUniform("resolution", widthPx.coerceAtLeast(1f), heightPx.coerceAtLeast(1f))
      shader.setFloatUniform("rimStrength", rimStrength.coerceIn(0f, 1f))
      AndroidRenderEffect.createRuntimeShaderEffect(shader, "content")
    }.getOrNull()
  }

  fun Modifier.applyAgslRefractionIfSupported(
    enabled: Boolean,
    rimStrength: Float,
    lowRamMode: Boolean
  ): Modifier {
    if (!enabled || lowRamMode || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return this
    return this.graphicsLayer {
      val fx = createDispersionEffect(size.width, size.height, rimStrength)
      if (fx != null) {
        renderEffect = fx.asComposeRenderEffect()
      }
    }
  }
}

/**
 * Tactile bevelled metallic-glass button inspired by luxury precision steppers:
 * deep outer shadow, thick bevelled dark edge ring, directional top specular rim,
 * soft inner sheen, and crisp spring press feedback.
 */
@Composable
fun LiquidGlassBevelButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  shape: Shape = CircleShape,
  baseColor: Color = Color(0xFF1A1D24),
  rimHighlight: Color = Color.White,
  borderWidth: Dp = 1.4.dp,
  shadowElevation: Dp = 10.dp,
  isDark: Boolean = true,
  chromaticRim: Boolean = true,
  content: @Composable BoxScope.() -> Unit
) {
  val interactionSource = remember { MutableInteractionSource() }
  val pressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (pressed) 0.94f else 1f,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
    label = "bevel_press"
  )

  val rimColors = if (chromaticRim) {
    listOf(
      rimHighlight.copy(alpha = if (isDark) 0.68f else 0.90f),
      Color(0xFF64D2FF).copy(alpha = 0.28f),
      Color(0xFF14171D).copy(alpha = if (isDark) 0.72f else 0.22f),
      Color(0xFFFF75C3).copy(alpha = 0.22f),
      rimHighlight.copy(alpha = if (isDark) 0.36f else 0.62f)
    )
  } else {
    listOf(
      rimHighlight.copy(alpha = if (isDark) 0.62f else 0.88f),
      rimHighlight.copy(alpha = 0.14f),
      rimHighlight.copy(alpha = if (isDark) 0.32f else 0.55f)
    )
  }

  val bevelSheen = Brush.verticalGradient(
    colors = listOf(
      Color.White.copy(alpha = if (isDark) 0.18f else 0.55f),
      Color.Transparent,
      Color.Black.copy(alpha = if (isDark) 0.22f else 0.08f)
    )
  )

  Box(
    modifier = modifier
      .scale(scale)
      .shadow(elevation = shadowElevation, shape = shape, clip = false, ambientColor = Color.Black, spotColor = Color.Black)
      .clip(shape)
      .background(baseColor)
      .background(bevelSheen)
      .border(borderWidth, Brush.linearGradient(rimColors), shape)
      .clickable(
        interactionSource = interactionSource,
        indication = null,
        onClick = onClick
      ),
    contentAlignment = Alignment.Center,
    content = content
  )
}

/**
 * Chromatic Rainbow Hue Slider featuring a transparent refracting water-droplet
 * Liquid Glass magnifying thumb that picks up the underlying hue as you slide.
 */
@Composable
fun LiquidGlassRainbowSlider(
  hue: Float,
  onHueChange: (Float) -> Unit,
  modifier: Modifier = Modifier
) {
  var widthPx by remember { mutableFloatStateOf(1f) }
  var isDragging by remember { mutableStateOf(false) }
  val fraction = ((hue % 360f + 360f) % 360f) / 360f
  val thumbScale by animateFloatAsState(
    targetValue = if (isDragging) 1.24f else 1f,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
    label = "droplet_scale"
  )
  val currentHueColor = Color.hsv(((hue % 360f + 360f) % 360f), 1f, 1f)

  val rainbowStops = remember {
    listOf(
      Color.hsv(0f, 1f, 1f),
      Color.hsv(60f, 1f, 1f),
      Color.hsv(120f, 1f, 1f),
      Color.hsv(180f, 1f, 1f),
      Color.hsv(240f, 1f, 1f),
      Color.hsv(300f, 1f, 1f),
      Color.hsv(360f, 1f, 1f)
    )
  }

  Box(
    modifier = modifier
      .fillMaxWidth()
      .height(50.dp)
      .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
      .pointerInput(Unit) {
        detectTapGestures { offset ->
          val next = (offset.x / widthPx).coerceIn(0f, 1f) * 360f
          onHueChange(next)
        }
      }
      .pointerInput(Unit) {
        detectHorizontalDragGestures(
          onDragStart = { offset ->
            isDragging = true
            onHueChange((offset.x / widthPx).coerceIn(0f, 1f) * 360f)
          },
          onHorizontalDrag = { change, _ ->
            change.consume()
            onHueChange((change.position.x / widthPx).coerceIn(0f, 1f) * 360f)
          },
          onDragEnd = { isDragging = false },
          onDragCancel = { isDragging = false }
        )
      }
      .testTag("liquid_glass_rainbow_slider"),
    contentAlignment = Alignment.CenterStart
  ) {
    // Chromatic glass track
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(14.dp)
        .padding(horizontal = 10.dp)
        .clip(RoundedCornerShape(50))
        .background(Brush.horizontalGradient(rainbowStops))
        .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(50))
    )

    // Refracting glass droplet thumb
    val trackUsable = (widthPx - 64f).coerceAtLeast(1f)
    val thumbOffsetX = (fraction * trackUsable).roundToInt()
    Box(
      modifier = Modifier
        .offset { IntOffset(thumbOffsetX, 0) }
        .size(38.dp)
        .scale(thumbScale)
        .drawBehind {
          drawCircle(
            color = currentHueColor.copy(alpha = if (isDragging) 0.48f else 0.30f),
            radius = size.minDimension * 0.65f
          )
        }
        .clip(CircleShape)
        .background(
          Brush.radialGradient(
            colors = listOf(
              Color.White.copy(alpha = 0.65f),
              currentHueColor.copy(alpha = 0.48f),
              currentHueColor.copy(alpha = 0.85f)
            ),
            center = Offset(12f, 10f)
          )
        )
        .border(
          width = 1.6.dp,
          brush = Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.95f), currentHueColor.copy(alpha = 0.8f), Color.White.copy(alpha = 0.55f))
          ),
          shape = CircleShape
        )
    )
  }
}

/**
 * Sleek frosted Liquid Glass voice/ringing waveform pill (editorial glass widget style).
 */
@Composable
fun LiquidGlassWaveformPill(
  label: String,
  accentColor: Color = Color(0xFF00E676),
  isAnimating: Boolean = true,
  modifier: Modifier = Modifier
) {
  val inf = rememberInfiniteTransition(label = "glass_wave")
  val phase by inf.animateFloat(
    initialValue = 0f,
    targetValue = 6.28318f,
    animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart),
    label = "wave_phase"
  )

  Row(
    modifier = modifier
      .clip(RoundedCornerShape(50))
      .background(Color.White.copy(alpha = 0.14f))
      .border(
        1.dp,
        Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.52f), accentColor.copy(alpha = 0.42f))),
        RoundedCornerShape(50)
      )
      .padding(horizontal = 14.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    Icon(
      imageVector = Icons.Default.GraphicEq,
      contentDescription = label,
      tint = accentColor,
      modifier = Modifier.size(16.dp)
    )
    Canvas(modifier = Modifier.width(68.dp).height(18.dp)) {
      val bars = 12
      val step = size.width / bars
      for (i in 0 until bars) {
        val hFrac = if (isAnimating) {
          (0.32f + 0.62f * abs(sin(phase + i * 0.55f))).coerceIn(0.22f, 0.96f)
        } else {
          0.35f + 0.25f * abs(sin(i * 0.8f))
        }
        val barH = size.height * hFrac
        val x = i * step + step * 0.5f
        drawLine(
          color = accentColor.copy(alpha = 0.88f),
          start = Offset(x, (size.height - barH) / 2f),
          end = Offset(x, (size.height + barH) / 2f),
          strokeWidth = 3.2f
        )
      }
    }
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = Color.White,
      fontWeight = FontWeight.Medium
    )
  }
}

data class GlassMorphMenuItem(
  val label: String,
  val icon: ImageVector,
  val onClick: () -> Unit
)

/**
 * Morphing `+` / `×` Liquid Glass action button that smoothly expands into a vertical
 * frosted popover menu card.
 */
@Composable
fun LiquidGlassMenuMorph(
  items: List<GlassMorphMenuItem>,
  modifier: Modifier = Modifier,
  accentColor: Color = Color(0xFF64D2FF)
) {
  var expanded by remember { mutableStateOf(false) }
  val rotation by animateFloatAsState(
    targetValue = if (expanded) 45f else 0f,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
    label = "morph_plus_rot"
  )

  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.End,
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    AnimatedVisibility(
      visible = expanded,
      enter = fadeIn() + expandVertically(expandFrom = Alignment.Bottom),
      exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Bottom)
    ) {
      Column(
        modifier = Modifier
          .clip(RoundedCornerShape(22.dp))
          .background(Color(0xFF101622).copy(alpha = 0.88f))
          .border(
            1.dp,
            Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.55f), accentColor.copy(alpha = 0.32f))),
            RoundedCornerShape(22.dp)
          )
          .padding(vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
      ) {
        items.forEach { item ->
          Row(
            modifier = Modifier
              .clickable {
                expanded = false
                item.onClick()
              }
              .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Icon(item.icon, contentDescription = item.label, tint = accentColor, modifier = Modifier.size(18.dp))
            Text(item.label, style = MaterialTheme.typography.bodySmall, color = Color.White, fontWeight = FontWeight.Medium)
          }
        }
      }
    }

    LiquidGlassBevelButton(
      onClick = { expanded = !expanded },
      baseColor = Color(0xFF161E2C).copy(alpha = 0.90f),
      rimHighlight = if (expanded) accentColor else Color.White,
      modifier = Modifier
        .size(48.dp)
        .testTag("liquid_glass_morph_menu_btn")
    ) {
      Icon(
        imageVector = Icons.Default.Add,
        contentDescription = if (expanded) "Close menu" else "Open quick menu",
        tint = Color.White,
        modifier = Modifier
          .size(22.dp)
          .graphicsLayer { rotationZ = rotation }
      )
    }
  }
}

/**
 * iOS 27-inspired incoming call Liquid Glass `slide to answer` capsule paired with
 * a compact crimson Decline pill and floating vertical side utility strip.
 */
@Composable
fun LiquidGlassSlideToAnswer(
  answerColor: Color,
  declineColor: Color,
  onAnswer: () -> Unit,
  onDecline: () -> Unit,
  onQuickSms: (() -> Unit)? = null,
  onMoreOptions: (() -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  var trackWidthPx by remember { mutableFloatStateOf(300f) }
  var dragX by remember { mutableFloatStateOf(0f) }
  val knobSizePx = 152f
  val maxDrag = (trackWidthPx - knobSizePx).coerceAtLeast(1f)
  val progress = (dragX / maxDrag).coerceIn(0f, 1f)

  Column(
    modifier = modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // Slide-to-answer translucent capsule
    Box(
      modifier = Modifier
        .fillMaxWidth(0.88f)
        .height(66.dp)
        .onSizeChanged { trackWidthPx = it.width.toFloat().coerceAtLeast(1f) }
        .clip(RoundedCornerShape(50))
        .background(Color.White.copy(alpha = 0.14f))
        .border(
          1.2.dp,
          Brush.horizontalGradient(
            listOf(Color.White.copy(alpha = 0.65f), answerColor.copy(alpha = 0.42f), Color.White.copy(alpha = 0.45f))
          ),
          RoundedCornerShape(50)
        )
        .testTag("liquid_slide_to_answer"),
      contentAlignment = Alignment.CenterStart
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 74.dp, end = 18.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = if (progress > 0.7f) "Release to answer" else "slide to answer",
          color = Color.White.copy(alpha = (1f - progress * 0.45f).coerceIn(0.4f, 1f)),
          fontSize = 15.sp,
          fontWeight = FontWeight.Medium,
          letterSpacing = 0.4.sp
        )
        Spacer(Modifier.width(4.dp))
        Icon(
          imageVector = Icons.Default.ChevronRight,
          contentDescription = null,
          tint = Color.White.copy(alpha = 0.65f),
          modifier = Modifier.size(18.dp)
        )
      }

      Box(
        modifier = Modifier
          .padding(start = 5.dp)
          .offset { IntOffset(dragX.roundToInt(), 0) }
          .size(56.dp)
          .clip(CircleShape)
          .background(
            Brush.radialGradient(
              listOf(answerColor.copy(alpha = 0.96f), answerColor)
            )
          )
          .border(1.4.dp, Color.White.copy(alpha = 0.8f), CircleShape)
          .pointerInput(maxDrag) {
            detectDragGestures(
              onDrag = { change, amount ->
                change.consume()
                dragX = (dragX + amount.x).coerceIn(0f, maxDrag)
              },
              onDragEnd = {
                if (dragX >= maxDrag * 0.68f) {
                  dragX = 0f
                  onAnswer()
                } else {
                  dragX = 0f
                }
              },
              onDragCancel = { dragX = 0f }
            )
          }
          .clickable { onAnswer() }
          .testTag("liquid_slide_answer_knob"),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Default.Call,
          contentDescription = "Slide or tap to answer",
          tint = Color.White,
          modifier = Modifier.size(26.dp)
        )
      }
    }

    // Secondary row: Quick SMS | Decline pill | More
    Row(
      horizontalArrangement = Arrangement.spacedBy(16.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      if (onQuickSms != null) {
        LiquidGlassBevelButton(
          onClick = onQuickSms,
          baseColor = Color(0xFF141821).copy(alpha = 0.72f),
          modifier = Modifier.size(50.dp)
        ) {
          Icon(Icons.AutoMirrored.Filled.Message, contentDescription = "Quick SMS", tint = Color.White, modifier = Modifier.size(20.dp))
        }
      }

      LiquidGlassBevelButton(
        onClick = onDecline,
        shape = RoundedCornerShape(50),
        baseColor = declineColor,
        rimHighlight = Color.White,
        modifier = Modifier
          .height(50.dp)
          .width(136.dp)
          .testTag("liquid_slide_decline_btn")
      ) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(Icons.Default.CallEnd, contentDescription = "Decline call", tint = Color.White, modifier = Modifier.size(20.dp))
          Text("Decline", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        }
      }

      if (onMoreOptions != null) {
        LiquidGlassBevelButton(
          onClick = onMoreOptions,
          baseColor = Color(0xFF141821).copy(alpha = 0.72f),
          modifier = Modifier.size(50.dp)
        ) {
          Icon(Icons.Default.MoreHoriz, contentDescription = "More options", tint = Color.White, modifier = Modifier.size(20.dp))
        }
      }
    }
  }
}
