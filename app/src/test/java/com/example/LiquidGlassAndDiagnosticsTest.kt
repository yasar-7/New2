package com.example

import com.example.sonicdialer.assets.LiquidGlassAssetPack
import com.example.sonicdialer.data.model.FontChoice
import com.example.sonicdialer.ui.components.LiquidGlassLensMath
import com.example.sonicdialer.ui.components.LiquidGlassMaterialConfig
import com.example.sonicdialer.ui.components.LiquidPressAnimStyle
import com.example.sonicdialer.ui.screens.settings.InstallOriginType
import com.example.sonicdialer.ui.screens.settings.RestrictedSettingsDiagnostics
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LiquidGlassAndDiagnosticsTest {

  @Test
  fun liquidGlassMaterialConfig_roundTripAndSanitize() {
    val raw = LiquidGlassMaterialConfig(
      cornerRadiusDp = 999,
      transparency = -1f,
      blurIntensity = 120f,
      borderThicknessDp = 12f,
      highlightIntensity = 2f,
      reflectionIntensity = 0.62f,
      shadowDp = 50,
      glowRadiusDp = 14f,
      chromaticRimEnabled = true,
      textureAssetId = "specular_caustics",
      textureAlpha = 0.3f,
      iconSizeDp = 24,
      pressAnimStyle = LiquidPressAnimStyle.GLOSS_FLASH
    )
    val sanitized = LiquidGlassMaterialConfig.sanitize(raw)
    assertEquals(64, sanitized.cornerRadiusDp)
    assertEquals(0.18f, sanitized.transparency, 0.001f)
    assertEquals(30f, sanitized.blurIntensity, 0.001f)
    assertEquals(4.5f, sanitized.borderThicknessDp, 0.001f)
    assertEquals(1f, sanitized.highlightIntensity, 0.001f)
    assertEquals(28, sanitized.shadowDp)

    val parsed = LiquidGlassMaterialConfig.fromJson(sanitized.toJson())
    assertEquals(sanitized, parsed)
  }

  @Test
  fun lensNavMath_computesSlotsIndexScaleAndStretch() {
    val tabCount = 5
    val center0 = LiquidGlassLensMath.slotCenterFraction(0, tabCount)
    val center4 = LiquidGlassLensMath.slotCenterFraction(4, tabCount)
    assertEquals(0.1f, center0, 0.001f)
    assertEquals(0.9f, center4, 0.001f)

    assertEquals(0, LiquidGlassLensMath.computeActiveIndex(0.05f, tabCount))
    assertEquals(2, LiquidGlassLensMath.computeActiveIndex(0.50f, tabCount))
    assertEquals(4, LiquidGlassLensMath.computeActiveIndex(0.98f, tabCount))

    val clamped = LiquidGlassLensMath.computeCenterFraction(-50f, 500f, tabCount)
    assertEquals(0.1f, clamped, 0.001f)

    val activeScale = LiquidGlassLensMath.computeItemScale(2, 0.5f, tabCount, isDragging = true)
    val distantScale = LiquidGlassLensMath.computeItemScale(0, 0.5f, tabCount, isDragging = true)
    assertTrue(activeScale > distantScale)
    assertTrue(activeScale >= 1.2f)

    assertEquals(1.0f, LiquidGlassLensMath.computeBubbleStretchX(0f), 0.001f)
    assertEquals(1.16f, LiquidGlassLensMath.computeBubbleStretchX(2.5f), 0.001f)
  }

  @Test
  fun restrictedSettingsDiagnostics_classifiesInstallerAndExplainsMissingMenu() {
    assertEquals(
      InstallOriginType.PLAY_STORE,
      RestrictedSettingsDiagnostics.classifyInstaller("com.android.vending")
    )
    assertEquals(
      InstallOriginType.ADB_DEBUG,
      RestrictedSettingsDiagnostics.classifyInstaller("com.android.shell")
    )
    assertEquals(
      InstallOriginType.SIDELOADED_OR_UNKNOWN,
      RestrictedSettingsDiagnostics.classifyInstaller("com.google.android.packageinstaller")
    )
    assertEquals(
      InstallOriginType.SIDELOADED_OR_UNKNOWN,
      RestrictedSettingsDiagnostics.classifyInstaller(null)
    )

    val reasonsRealmeSideload = RestrictedSettingsDiagnostics.buildMissingMenuReasons(
      sdkInt = 33,
      installOrigin = InstallOriginType.SIDELOADED_OR_UNKNOWN,
      manufacturer = "realme",
      restrictedPermissionsOff = listOf("Display Over Other Apps")
    )
    assertTrue(reasonsRealmeSideload.any { it.contains("FIRST try tapping") })
    assertTrue(reasonsRealmeSideload.any { it.contains("Realme UI") })

    val reasonsPre13 = RestrictedSettingsDiagnostics.buildMissingMenuReasons(
      sdkInt = 31,
      installOrigin = InstallOriginType.SIDELOADED_OR_UNKNOWN,
      manufacturer = "Google",
      restrictedPermissionsOff = listOf("Usage Access")
    )
    assertTrue(reasonsPre13.any { it.contains("< 13") })

    val reasonsPlay = RestrictedSettingsDiagnostics.buildMissingMenuReasons(
      sdkInt = 34,
      installOrigin = InstallOriginType.PLAY_STORE,
      manufacturer = "Samsung",
      restrictedPermissionsOff = emptyList()
    )
    assertTrue(reasonsPlay.any { it.contains("Play Store") })
  }

  @Test
  fun bundledLiquidGlassAssets_allCatalogEntriesExistAndAreNonEmpty() {
    assertEquals(11, LiquidGlassAssetPack.WALLPAPERS.size)
    assertEquals(6, LiquidGlassAssetPack.TEXTURES.size)
    assertEquals(8, LiquidGlassAssetPack.AUDIO_CHIMES.size)

    assertNotNull(LiquidGlassAssetPack.findWallpaper("smoky_obsidian_glass"))
    assertNotNull(LiquidGlassAssetPack.findTexture("frosted_micro_grain"))
    assertNotNull(LiquidGlassAssetPack.findAudio("glass_tap"))

    val assetRoot = File("src/main/assets")
    assertTrue("Missing assets root at ${assetRoot.absolutePath}", assetRoot.exists())

    LiquidGlassAssetPack.WALLPAPERS.forEach { wp ->
      val f = File(assetRoot, wp.assetPath)
      assertTrue("Missing wallpaper: ${f.path}", f.exists() && f.length() > 500_000L)
    }
    LiquidGlassAssetPack.TEXTURES.forEach { tex ->
      val f = File(assetRoot, tex.assetPath)
      assertTrue("Missing texture: ${f.path}", f.exists() && f.length() > 100_000L)
    }
    LiquidGlassAssetPack.AUDIO_CHIMES.forEach { audio ->
      val f = File(assetRoot, audio.assetPath)
      assertTrue("Missing chime: ${f.path}", f.exists() && f.length() > 10_000L)
    }
  }

  @Test
  fun dotMatrixAndEditorialFontsAreRegistered() {
    val entries = FontChoice.entries.map { it.name }.toSet()
    assertTrue("DOT_GOTHIC" in entries)
    assertTrue("SILKSCREEN" in entries)
    assertTrue("SYNE" in entries)
    assertTrue("SORA" in entries)
    assertTrue("MANROPE" in entries)
    assertTrue("PLAYFAIR" in entries)
    assertTrue("IBM_PLEX_MONO" in entries)
  }
}
