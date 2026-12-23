package com.example

import com.example.sonicdialer.theme.SonicThemePresets
import com.example.sonicdialer.theme.ThemeJsonSerializer
import com.example.sonicdialer.theme.VisualElementConfig
import com.example.sonicdialer.theme.VisualElementId
import com.example.sonicdialer.theme.VisualGradientType
import com.example.sonicdialer.ui.components.ColorHarmonyType
import com.example.sonicdialer.ui.components.ColorWheelMath
import com.example.sonicdialer.ui.screens.settings.isNotificationListenerEnabled
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ColorStudioAndPermissionsTest {

  private fun hueDiffDeg(a: Float, b: Float): Float {
    val diff = abs(ColorWheelMath.normalizeHue(a) - ColorWheelMath.normalizeHue(b))
    return minOf(diff, 360f - diff)
  }

  @Test
  fun colorHarmony_producesValidCountsAndOffsets() {
    val base = ColorWheelMath.hsvToArgb(hue = 200f, saturation = 0.85f, value = 0.92f, alpha = 1f)

    val analogous = ColorWheelMath.harmonyPalette(base, ColorHarmonyType.ANALOGOUS)
    assertEquals(5, analogous.size)
    analogous.forEach { assertEquals(0xFFL, (it ushr 24) and 0xFFL) }

    val triadic = ColorWheelMath.harmonyPalette(base, ColorHarmonyType.TRIADIC)
    assertEquals(3, triadic.size)
    val tHues = triadic.map { ColorWheelMath.argbToHsv(it).hue }
    assertTrue("Triadic hue spacing ~120°", hueDiffDeg(tHues[0], tHues[1]) in 118f..122f)
    assertTrue("Triadic hue spacing ~120°", hueDiffDeg(tHues[1], tHues[2]) in 118f..122f)

    val complementary = ColorWheelMath.harmonyPalette(base, ColorHarmonyType.COMPLEMENTARY)
    assertEquals(4, complementary.size)
    assertTrue(
      "Complementary hue opposite ~180°",
      hueDiffDeg(
        ColorWheelMath.argbToHsv(complementary[0]).hue,
        ColorWheelMath.argbToHsv(complementary[2]).hue
      ) in 178f..182f
    )

    val square = ColorWheelMath.harmonyPalette(base, ColorHarmonyType.SQUARE)
    assertEquals(4, square.size)
    val sHues = square.map { ColorWheelMath.argbToHsv(it).hue }
    assertTrue("Square hue spacing ~90°", hueDiffDeg(sHues[0], sHues[1]) in 88f..92f)
    assertTrue("Square hue spacing ~90°", hueDiffDeg(sHues[1], sHues[2]) in 88f..92f)

    val grayscale = ColorWheelMath.harmonyPalette(base, ColorHarmonyType.GRAYSCALE)
    assertEquals(5, grayscale.size)
    grayscale.forEach { argb ->
      val (r, g, b) = ColorWheelMath.rgbComponents(argb)
      assertEquals(r, g)
      assertEquals(g, b)
    }

    val mono = ColorWheelMath.harmonyPalette(base, ColorHarmonyType.MONOCHROMATIC)
    assertEquals(5, mono.size)
    mono.forEach { argb ->
      assertTrue(hueDiffDeg(ColorWheelMath.argbToHsv(argb).hue, 200f) <= 2f)
    }
  }

  @Test
  fun segmentedWheel_mapsCenterWhiteAndOuterHueAccurately() {
    val center = ColorWheelMath.segmentedWheelToHsv(0f, 0f, radius = 100f, value = 1f, alpha = 1f)
    assertEquals(0f, center.saturation, 0.01f)

    val rightOuter = ColorWheelMath.segmentedWheelToHsv(95f, 0f, radius = 100f, value = 1f, alpha = 1f)
    assertTrue("Right edge hue should be near 0°", rightOuter.hue in 0f..16f)
    assertTrue("Outer ring should be highly saturated", rightOuter.saturation >= 0.85f)
    assertTrue(ColorWheelMath.isWarmHue(rightOuter.hue))

    val leftOuter = ColorWheelMath.segmentedWheelToHsv(-95f, 0f, radius = 100f, value = 1f, alpha = 1f)
    assertTrue("Left edge hue should be near 180°", leftOuter.hue in 165f..200f)
    assertFalse(ColorWheelMath.isWarmHue(leftOuter.hue))
  }

  @Test
  fun themeJsonSerializer_roundTripsExtendedVisualEffectsAndStops() {
    val stops = listOf(0xFFFF007FL, 0xFF7B2FFFL, 0xFF00F0FFL)
    val customEl = VisualElementConfig(
      id = VisualElementId.ACCEPT_BUTTON,
      xDp = 42f,
      yDp = 180f,
      widthDp = 160f,
      heightDp = 64f,
      rotationDeg = -4f,
      bgColorArgb = 0xFF00E676L,
      textColorArgb = 0xFF000000L,
      iconTintArgb = 0xFFFFFFFFL,
      borderColorArgb = 0xFF18C9CCL,
      borderWidthDp = 2.5f,
      shadowDp = 12,
      shadowColorArgb = 0xFF18C9CCL,
      glowColorArgb = 0xFF00F0FFL,
      glowRadiusDp = 14f,
      overlayColorArgb = 0xFF000000L,
      overlayAlpha = 0.25f,
      tintColorArgb = 0xFF64D2FFL,
      tintAlpha = 0.18f,
      blurDp = 8f,
      gradientEnabled = true,
      gradientType = VisualGradientType.RADIAL.name,
      gradientAngleDeg = 135f,
      gradientStartArgb = stops.first(),
      gradientMidArgb = stops[1],
      gradientEndArgb = stops.last(),
      gradientStops = stops,
      labelOverride = "Pick Up"
    )
    val simEl = VisualElementConfig(
      id = VisualElementId.SIM_BADGE,
      bgColorArgb = 0xFF18C9CCL,
      textColorArgb = 0xFF000000L
    )
    val durationEl = VisualElementConfig(
      id = VisualElementId.CALL_DURATION,
      textColorArgb = 0xFFFFD54FL
    )
    val theme = SonicThemePresets.LIQUID_GLASS.copy(
      isBuiltIn = false,
      visualElements = mapOf(
        VisualElementId.ACCEPT_BUTTON to customEl,
        VisualElementId.SIM_BADGE to simEl,
        VisualElementId.CALL_DURATION to durationEl
      )
    )

    val json = ThemeJsonSerializer.toJson(theme)
    val decodedRes = ThemeJsonSerializer.fromJson(json)
    assertTrue("Expected JSON decode success: ${decodedRes.exceptionOrNull()}", decodedRes.isSuccess)
    val decoded = decodedRes.getOrThrow()

    val btn = decoded.resolveVisualElement(VisualElementId.ACCEPT_BUTTON)
    assertEquals(VisualGradientType.RADIAL, btn.resolvedGradientType())
    assertEquals(135f, btn.gradientAngleDeg, 0.01f)
    assertEquals(stops, btn.gradientStops)
    assertEquals(0xFF000000L, btn.textColorArgb)
    assertEquals(0xFFFFFFFFL, btn.iconTintArgb)
    assertEquals(0xFF18C9CCL, btn.shadowColorArgb)
    assertEquals(0xFF00F0FFL, btn.glowColorArgb)
    assertEquals(14f, btn.glowRadiusDp, 0.01f)
    assertEquals(0.25f, btn.overlayAlpha, 0.01f)
    assertEquals(0.18f, btn.tintAlpha, 0.01f)
    assertEquals(8f, btn.blurDp, 0.01f)
    assertEquals("Pick Up", btn.labelOverride)

    assertEquals(0xFF18C9CCL, decoded.resolveVisualElement(VisualElementId.SIM_BADGE).bgColorArgb)
    assertEquals(0xFFFFD54FL, decoded.resolveVisualElement(VisualElementId.CALL_DURATION).textColorArgb)
  }

  @Test
  fun notificationListenerHelper_matchesOnlyExactPackage() {
    val pkg = "com.aistudio.sonicdialer.k9m4x2"
    assertFalse(isNotificationListenerEnabled(null, pkg))
    assertFalse(isNotificationListenerEnabled("", pkg))
    assertFalse(isNotificationListenerEnabled("com.other.app/com.other.Service", pkg))
    assertTrue(
      isNotificationListenerEnabled(
        "com.other.app/com.other.Service:$pkg/com.example.ListenerService",
        pkg
      )
    )
  }
}
