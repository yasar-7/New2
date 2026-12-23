package com.example

import com.example.sonicdialer.theme.AnimationCategory
import com.example.sonicdialer.theme.AnimationPresetCatalog
import com.example.sonicdialer.theme.AnimationPresetSerializer
import com.example.sonicdialer.ui.components.AnimationPresetEvaluator
import com.example.sonicdialer.ui.components.ColorWheelMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SonicDialerV2Test {

  @Test
  fun animationCatalog_hasAtLeast500DistinctPresetsAcross30Categories() {
    val presets = AnimationPresetCatalog.builtInPresets
    assertTrue("Expected >= 500 presets, got ${presets.size}", presets.size >= 500)
    assertEquals(30, AnimationCategory.entries.size)

    val categoriesWithPresets = presets.map { it.category }.toSet()
    assertEquals(AnimationCategory.entries.toSet(), categoriesWithPresets)

    val uniqueIds = presets.map { it.id }.toSet()
    assertEquals("All preset IDs must be unique", presets.size, uniqueIds.size)

    val uniqueNames = presets.map { it.name }.toSet()
    assertEquals("All preset names must be unique", presets.size, uniqueNames.size)
  }

  @Test
  fun animationCatalog_containsAllRequiredNamedPresetsVerbatim() {
    val names = AnimationPresetCatalog.builtInPresets.map { it.name }.toSet()
    AnimationPresetCatalog.REQUIRED_NAMED_PRESETS.forEach { required ->
      assertTrue("Missing required named preset: $required", names.contains(required))
    }
  }

  @Test
  fun animationEvaluator_producesFinitePosesForEveryPreset() {
    val samples = floatArrayOf(0f, 0.5f, 1f)
    AnimationPresetCatalog.builtInPresets.forEach { preset ->
      samples.forEach { t ->
        val pose = AnimationPresetEvaluator.evaluate(preset, t)
        assertTrue("offsetXDp finite for ${preset.id}", pose.offsetXDp.isFinite())
        assertTrue("offsetYDp finite for ${preset.id}", pose.offsetYDp.isFinite())
        assertTrue("scaleX finite for ${preset.id}", pose.scaleX.isFinite())
        assertTrue("scaleY finite for ${preset.id}", pose.scaleY.isFinite())
        assertTrue("rotationZ finite for ${preset.id}", pose.rotationZ.isFinite())
        assertTrue("rotationX finite for ${preset.id}", pose.rotationX.isFinite())
        assertTrue("rotationY finite for ${preset.id}", pose.rotationY.isFinite())
        assertTrue("alpha finite for ${preset.id}", pose.alpha.isFinite())
        assertTrue("blurDp finite for ${preset.id}", pose.blurDp.isFinite())
        assertTrue("cornerRadiusDp finite for ${preset.id}", pose.cornerRadiusDp.isFinite())
        assertTrue("wipeProgress finite for ${preset.id}", pose.wipeProgress.isFinite())
      }
    }
  }

  @Test
  fun animationSerializer_roundTripsPresetList() {
    val subset = AnimationPresetCatalog.builtInPresets.take(5)
    val json = AnimationPresetSerializer.listToJson(subset)
    val decoded = AnimationPresetSerializer.listFromJson(json)
    assertTrue("Expected decode success: ${decoded.exceptionOrNull()}", decoded.isSuccess)
    val list = decoded.getOrThrow()
    assertEquals(subset.size, list.size)
    subset.zip(list).forEach { (orig, roundTripped) ->
      assertEquals(orig.id, roundTripped.id)
      assertEquals(orig.name, roundTripped.name)
      assertEquals(orig.category, roundTripped.category)
      assertEquals(orig.kernel, roundTripped.kernel)
    }
  }

  @Test
  fun colorWheelMath_roundTripsHsvAndHex() {
    val samples = listOf(0xFF30D158L, 0xFF64D2FFL, 0xFFFF453AL, 0xFF0A1019L, 0xFFFFFFFFL, 0x80B388FFL)
    samples.forEach { argb ->
      val hsv = ColorWheelMath.argbToHsv(argb)
      val back = ColorWheelMath.hsvToArgb(hsv.hue, hsv.saturation, hsv.value, hsv.alpha)
      val (r1, g1, b1) = ColorWheelMath.rgbComponents(argb)
      val (r2, g2, b2) = ColorWheelMath.rgbComponents(back)
      assertTrue("R roundtrip diff <= 1 for ${ColorWheelMath.argbToHex(argb)}", abs(r1 - r2) <= 1)
      assertTrue("G roundtrip diff <= 1 for ${ColorWheelMath.argbToHex(argb)}", abs(g1 - g2) <= 1)
      assertTrue("B roundtrip diff <= 1 for ${ColorWheelMath.argbToHex(argb)}", abs(b1 - b2) <= 1)

      val hex = ColorWheelMath.argbToHex(argb, includeAlpha = true)
      val parsed = ColorWheelMath.parseHexToArgb(hex)
      assertNotNull("Expected valid hex parse for $hex", parsed)
      assertEquals(argb, parsed)
    }

    assertEquals(0xFF112233L, ColorWheelMath.parseHexToArgb("#112233"))
    assertEquals(0xAA445566L, ColorWheelMath.parseHexToArgb("aa445566"))
  }
}
