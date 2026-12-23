package com.example.sonicdialer.assets

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class BundledGlassWallpaper(
  val id: String,
  val title: String,
  val subtitle: String,
  val fileName: String,
  val isDark: Boolean,
  val accentHintArgb: Long
) {
  val assetPath: String get() = "liquid_glass/wallpapers/$fileName"
  val assetUri: String get() = "file:///android_asset/$assetPath"
}

data class BundledGlassTexture(
  val id: String,
  val title: String,
  val description: String,
  val fileName: String,
  val defaultAlpha: Float
) {
  val assetPath: String get() = "liquid_glass/textures/$fileName"
  val assetUri: String get() = "file:///android_asset/$assetPath"
}

data class BundledGlassAudio(
  val id: String,
  val title: String,
  val role: String,
  val fileName: String
) {
  val assetPath: String get() = "liquid_glass/audio/$fileName"
}

/**
 * Strongly-typed catalog for all genuine high-resolution Liquid Glass wallpapers,
 * optical refraction/grain overlay textures, and 48kHz stereo WAV UI chimes bundled
 * inside `app/src/main/assets/liquid_glass/`.
 */
object LiquidGlassAssetPack {

  val WALLPAPERS: List<BundledGlassWallpaper> = listOf(
    BundledGlassWallpaper(
      id = "smoky_obsidian_glass",
      title = "Smoky Obsidian",
      subtitle = "Pitch AMOLED • Specular glass silk",
      fileName = "smoky_obsidian_glass.png",
      isDark = true,
      accentHintArgb = 0xFFE2E8F0L
    ),
    BundledGlassWallpaper(
      id = "emerald_prism_dark",
      title = "Emerald Prism",
      subtitle = "Smoked dark glass • Neon emerald rim",
      fileName = "emerald_prism_dark.png",
      isDark = true,
      accentHintArgb = 0xFF00E676L
    ),
    BundledGlassWallpaper(
      id = "cobalt_sapphire_glass",
      title = "Cobalt Sapphire",
      subtitle = "Deep navy • Prismatic cyan lenses",
      fileName = "cobalt_sapphire_glass.png",
      isDark = true,
      accentHintArgb = 0xFF38BDF8L
    ),
    BundledGlassWallpaper(
      id = "violet_nebula_glass",
      title = "Violet Nebula",
      subtitle = "AMOLED black • Amethyst refraction",
      fileName = "violet_nebula_glass.png",
      isDark = true,
      accentHintArgb = 0xFFC084FCL
    ),
    BundledGlassWallpaper(
      id = "amber_gold_glass",
      title = "Amber Gold",
      subtitle = "Smoked bronze • Molten gold glass",
      fileName = "amber_gold_glass.png",
      isDark = true,
      accentHintArgb = 0xFFF59E0BL
    ),
    BundledGlassWallpaper(
      id = "ocean_abyss_caustic",
      title = "Ocean Caustic",
      subtitle = "Midnight teal • Underwater caustics",
      fileName = "ocean_abyss_caustic.png",
      isDark = true,
      accentHintArgb = 0xFF18C9CCL
    ),
    BundledGlassWallpaper(
      id = "aurora_crystal_prism",
      title = "Aurora Crystal",
      subtitle = "Velvet night • Iridescent prism",
      fileName = "aurora_crystal_prism.png",
      isDark = true,
      accentHintArgb = 0xFFF472B6L
    ),
    BundledGlassWallpaper(
      id = "desert_dusk_horizon",
      title = "Desert Dusk",
      subtitle = "Golden dunes • Twilight Dynamic Island",
      fileName = "desert_dusk_horizon.png",
      isDark = true,
      accentHintArgb = 0xFFFB923CL
    ),
    BundledGlassWallpaper(
      id = "botanical_bokeh_glass",
      title = "Botanical Bokeh",
      subtitle = "Editorial soft blur • Dot-Matrix ready",
      fileName = "botanical_bokeh_glass.png",
      isDark = true,
      accentHintArgb = 0xFFA3E635L
    ),
    BundledGlassWallpaper(
      id = "rose_peach_glass",
      title = "Rose Peach",
      subtitle = "Warm daylight frosted glass arcs",
      fileName = "rose_peach_glass.png",
      isDark = false,
      accentHintArgb = 0xFFFDA4AFL
    ),
    BundledGlassWallpaper(
      id = "frosted_studio_silver",
      title = "Frosted Silver",
      subtitle = "Minimal ice-blue studio glass",
      fileName = "frosted_studio_silver.png",
      isDark = false,
      accentHintArgb = 0xFF60A5FAL
    )
  )

  val TEXTURES: List<BundledGlassTexture> = listOf(
    BundledGlassTexture(
      id = "frosted_micro_grain",
      title = "Frosted Micro-Grain",
      description = "Fine satin glass diffusion grain",
      fileName = "frosted_micro_grain.png",
      defaultAlpha = 0.35f
    ),
    BundledGlassTexture(
      id = "specular_caustics",
      title = "Specular Caustics",
      description = "Refracted liquid light ripples",
      fileName = "specular_caustics.png",
      defaultAlpha = 0.28f
    ),
    BundledGlassTexture(
      id = "prism_dispersion_edge",
      title = "Prism Dispersion",
      description = "Chromatic cyan-to-rose sheen",
      fileName = "prism_dispersion_edge.png",
      defaultAlpha = 0.22f
    ),
    BundledGlassTexture(
      id = "brushed_glass_sheen",
      title = "Brushed Glass Sheen",
      description = "Diagonal satin polish highlights",
      fileName = "brushed_glass_sheen.png",
      defaultAlpha = 0.26f
    ),
    BundledGlassTexture(
      id = "soft_bokeh_leak",
      title = "Optical Light Leak",
      description = "Soft cyan/pink lens flare glow",
      fileName = "soft_bokeh_leak.png",
      defaultAlpha = 0.30f
    ),
    BundledGlassTexture(
      id = "water_droplet_ripple",
      title = "Droplet Ripple Map",
      description = "Subtle curved water surface sheen",
      fileName = "water_droplet_ripple.png",
      defaultAlpha = 0.24f
    )
  )

  val AUDIO_CHIMES: List<BundledGlassAudio> = listOf(
    BundledGlassAudio("glass_tap", "Crystal Tap", "Dial Pad Key", "glass_tap.wav"),
    BundledGlassAudio("glass_lens_tick", "Bubble Tick", "Nav Lens Slide", "glass_lens_tick.wav"),
    BundledGlassAudio("glass_toggle", "Emerald Toggle", "Switch Feedback", "glass_toggle.wav"),
    BundledGlassAudio("glass_answer", "Liquid Answer", "Answer Chord", "glass_answer.wav"),
    BundledGlassAudio("glass_decline", "Muted Decline", "Decline Cue", "glass_decline.wav"),
    BundledGlassAudio("glass_island_expand", "Island Expand", "Pill Open", "glass_island_expand.wav"),
    BundledGlassAudio("glass_island_collapse", "Island Collapse", "Pill Tuck", "glass_island_collapse.wav"),
    BundledGlassAudio("glass_ring_chime", "Aurora Ring Chime", "4s Preview Tone", "glass_ring_chime.wav")
  )

  fun findWallpaper(idOrFile: String): BundledGlassWallpaper? =
    WALLPAPERS.firstOrNull { it.id == idOrFile || it.fileName == idOrFile }

  fun findTexture(idOrFile: String): BundledGlassTexture? =
    TEXTURES.firstOrNull { it.id == idOrFile || it.fileName == idOrFile }

  fun findAudio(idOrFile: String): BundledGlassAudio? =
    AUDIO_CHIMES.firstOrNull { it.id == idOrFile || it.fileName == idOrFile }

  /**
   * Materializes a bundled wallpaper into app-internal storage once so existing
   * `ThemeBackgroundImageLayer` / `ImageTransformConfig` pipelines work unchanged.
   */
  suspend fun materializeWallpaper(context: Context, wallpaper: BundledGlassWallpaper): File =
    withContext(Dispatchers.IO) {
      val dir = File(context.filesDir, "liquid_glass_wallpapers").apply { mkdirs() }
      val target = File(dir, wallpaper.fileName)
      if (!target.exists() || target.length() == 0L) {
        context.assets.open(wallpaper.assetPath).use { input ->
          target.outputStream().use { output ->
            input.copyTo(output)
          }
        }
      }
      target
    }

  /**
   * Respects Android native ringer / silent / DND mode — plays only when ringer mode is NORMAL
   * unless `isExplicitPreview` is true (user tapped Play button inside the gallery).
   */
  fun playChime(context: Context, chime: BundledGlassAudio, isExplicitPreview: Boolean = false) {
    runCatching {
      val audioManager = context.getSystemService(AudioManager::class.java)
      if (!isExplicitPreview && audioManager != null && audioManager.ringerMode != AudioManager.RINGER_MODE_NORMAL) {
        return
      }
      val afd = context.assets.openFd(chime.assetPath)
      val player = MediaPlayer()
      player.setAudioAttributes(
        AudioAttributes.Builder()
          .setUsage(
            if (isExplicitPreview) AudioAttributes.USAGE_MEDIA
            else AudioAttributes.USAGE_ASSISTANCE_SONIFICATION
          )
          .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
          .build()
      )
      player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
      afd.close()
      player.setOnCompletionListener { mp ->
        runCatching { mp.release() }
      }
      player.setOnErrorListener { mp, _, _ ->
        runCatching { mp.release() }
        true
      }
      player.setVolume(if (isExplicitPreview) 0.85f else 0.40f, if (isExplicitPreview) 0.85f else 0.40f)
      player.prepareAsync()
      player.setOnPreparedListener { mp -> runCatching { mp.start() } }
    }
  }
}
