package com.example.sonicdialer.theme

import org.json.JSONArray
import org.json.JSONObject

/**
 * 30 Animation Categories required by SONIC AI Dialer 2.0 Animation Studio.
 */
enum class AnimationCategory(val label: String, val shortLabel: String) {
  ENTRANCE("Entrance Animations", "Entrance"),
  EXIT("Exit Animations", "Exit"),
  ATTENTION("Attention Animations", "Attention"),
  COMBO("Combo Animations", "Combo"),
  BLUR("Blur Animations", "Blur"),
  SWING("Swing Animations", "Swing"),
  MASK("Mask Animations", "Mask"),
  WIPE("Wipe Animations", "Wipe"),
  RISE("Rise Animations", "Rise"),
  SPIN("Spin Animations", "Spin"),
  PENDULUM("Pendulum Animations", "Pendulum"),
  BOUNCE("Bounce Animations", "Bounce"),
  ELASTIC("Elastic Animations", "Elastic"),
  WOBBLE("Wobble Animations", "Wobble"),
  SWAY("Sway Animations", "Sway"),
  ZOOM("Zoom Animations", "Zoom"),
  SCALE("Scale Animations", "Scale"),
  ROTATION("Rotation Animations", "Rotation"),
  THREE_D("3D Animations", "3D"),
  DISTORTION("Distortion Animations", "Distortion"),
  PERSPECTIVE("Perspective Animations", "Perspective"),
  GLASS("Glass Animations", "Glass"),
  LIQUID("Liquid Animations", "Liquid"),
  PARTICLE("Particle Animations", "Particle"),
  MOTION_BLUR("Motion Blur Animations", "Motion Blur"),
  MORPH("Morph Animations", "Morph"),
  TRANSITION("Transition Animations", "Transition"),
  TEXT("Text Animations", "Text"),
  ICON("Icon Animations", "Icon"),
  ADVANCED_COMBO("Advanced Combo Animations", "Adv Combo")
}

/**
 * 15 real SONIC AI Dialer UI components that can receive independent animation presets.
 */
enum class AnimationComponentTarget(val label: String, val shortLabel: String) {
  CALLER_NAME("Caller Name", "Name"),
  CALLER_PHOTO("Caller Photo", "Photo"),
  ACCEPT_BUTTON("Accept Button", "Accept"),
  DECLINE_BUTTON("Decline Button", "Decline"),
  CALL_DURATION("Call Duration", "Timer"),
  DYNAMIC_ISLAND("Dynamic Island", "Island"),
  DIAL_PAD("Dial Pad", "Pad"),
  DIAL_PAD_BUTTONS("Dial Pad Buttons", "Keys"),
  CONTACT_CARDS("Contact Cards", "Contacts"),
  RECENT_CALL_CARDS("Recent Call Cards", "Recents"),
  NAVIGATION_ICONS("Navigation Icons", "Nav"),
  BACKGROUND("Background", "BG"),
  NOTIFICATIONS("Notifications", "Notif"),
  INCOMING_CALL_SCREEN("Incoming Call Screen", "Incoming"),
  ONGOING_CALL_SCREEN("Ongoing Call Screen", "Ongoing")
}

enum class AnimationDirection(val label: String, val signX: Float, val signY: Float) {
  CENTER("Center", 0f, 0f),
  UP("Up", 0f, -1f),
  DOWN("Down", 0f, 1f),
  LEFT("Left", -1f, 0f),
  RIGHT("Right", 1f, 0f),
  CLOCKWISE("Clockwise", 1f, 0f),
  COUNTER_CLOCKWISE("Counter-CW", -1f, 0f),
  TOP_LEFT("Top-Left", -0.7f, -0.7f),
  BOTTOM_RIGHT("Bottom-Right", 0.7f, 0.7f)
}

enum class AnimationEasing(val label: String) {
  LINEAR("Linear"),
  EASE_IN("Ease In"),
  EASE_OUT("Ease Out"),
  EASE_IN_OUT("Ease In-Out"),
  OVERSHOOT("Overshoot"),
  BOUNCE("Bounce"),
  ELASTIC("Elastic"),
  SPRING_SNAPPY("Spring Snappy"),
  SPRING_SOFT("Spring Soft"),
  DECEL_CUBIC("Decel Cubic")
}

enum class AnimationRepeatModeOption(val label: String) {
  RESTART("Restart"),
  REVERSE("Reverse")
}

enum class AnimationMotionKernel {
  SLIDE_FADE,
  BLUR_FADE,
  SWING,
  MASK_IRIS,
  MASK_ROUNDED,
  WIPE_LINEAR,
  RISE_SPIN,
  SPIN_RISE,
  PENDULUM,
  YOYO,
  BOUNCE_PHYSICS,
  ELASTIC_SNAP,
  WOBBLE_JELLY,
  SWAY_DRIFT,
  ZOOM_PUNCH,
  SCALE_BREATHE,
  ROTATE_TOP,
  FLIP_3D,
  DISTORT_SKEW,
  PERSPECTIVE_TILT,
  GLASS_SHIMMER,
  LIQUID_WAVE,
  PARTICLE_BURST,
  MOTION_BLUR_STREAK,
  MORPH_CORNER,
  TRAIN_CARRIAGE,
  FALL_DROP,
  TEXT_TRACKING,
  ICON_PULSE,
  COMBO_CINEMA
}

data class AnimationPreset(
  val id: String,
  val name: String,
  val category: AnimationCategory,
  val kernel: AnimationMotionKernel,
  val direction: AnimationDirection = AnimationDirection.CENTER,
  val easing: AnimationEasing = AnimationEasing.EASE_OUT,
  val durationMs: Int = 520,
  val delayMs: Int = 0,
  val speed: Float = 1.0f,
  val intensity: Float = 0.75f,
  val startScale: Float = 0.85f,
  val endScale: Float = 1.0f,
  val rotationDeg: Float = 0f,
  val rotation3DXDeg: Float = 0f,
  val rotation3DYDeg: Float = 0f,
  val skewXDeg: Float = 0f,
  val distanceDp: Float = 42f,
  val blurDp: Float = 0f,
  val bounceStrength: Float = 0.4f,
  val springDamping: Float = 0.65f,
  val startAlpha: Float = 0.0f,
  val endAlpha: Float = 1.0f,
  val startCornerDp: Float = 28f,
  val endCornerDp: Float = 16f,
  val repeatCount: Int = 1,
  val repeatMode: AnimationRepeatModeOption = AnimationRepeatModeOption.RESTART,
  val accentColorArgb: Long = 0xFF64D2FFL,
  val isCustom: Boolean = false,
  val description: String = ""
) {
  fun effectiveDurationMs(): Int =
    (durationMs / speed.coerceIn(0.25f, 3.0f)).toInt().coerceIn(100, 4000)

  fun sanitized(): AnimationPreset = copy(
    id = id.trim().replace(Regex("[^a-zA-Z0-9_-]"), "_").take(64).ifBlank { "preset_custom" },
    name = name.trim().take(48).ifBlank { "Custom Preset" },
    durationMs = durationMs.coerceIn(120, 3000),
    delayMs = delayMs.coerceIn(0, 1500),
    speed = speed.coerceIn(0.25f, 3.0f),
    intensity = intensity.coerceIn(0.1f, 1.5f),
    startScale = startScale.coerceIn(0.2f, 2.0f),
    endScale = endScale.coerceIn(0.4f, 1.8f),
    rotationDeg = rotationDeg.coerceIn(-720f, 720f),
    rotation3DXDeg = rotation3DXDeg.coerceIn(-180f, 180f),
    rotation3DYDeg = rotation3DYDeg.coerceIn(-180f, 180f),
    skewXDeg = skewXDeg.coerceIn(-45f, 45f),
    distanceDp = distanceDp.coerceIn(0f, 180f),
    blurDp = blurDp.coerceIn(0f, 24f),
    bounceStrength = bounceStrength.coerceIn(0f, 1.5f),
    springDamping = springDamping.coerceIn(0.2f, 1.0f),
    startAlpha = startAlpha.coerceIn(0f, 1f),
    endAlpha = endAlpha.coerceIn(0.1f, 1f),
    startCornerDp = startCornerDp.coerceIn(0f, 64f),
    endCornerDp = endCornerDp.coerceIn(0f, 64f),
    repeatCount = repeatCount.coerceIn(0, 10)
  )
}

/**
 * Generates and caches 540 genuinely distinct, parameterized animation presets across
 * all 30 required categories (18 distinct variations per category = 540 total).
 * Includes every explicitly requested named preset verbatim.
 */
object AnimationPresetCatalog {

  val REQUIRED_NAMED_PRESETS = listOf(
    "Blur Combo",
    "Swing Combo",
    "Mask Combo",
    "Wipe Combo",
    "Rise Spin",
    "Spin Rise",
    "Pendulum 1",
    "Pendulum 2",
    "Yo-Yo 1",
    "Bounce 2",
    "Wobble",
    "Sway In",
    "Sway Out",
    "Spinning Top 1",
    "Spinning Top 2",
    "Distort Left",
    "Distort Right",
    "Train 1",
    "Train 2",
    "Fall Left"
  )

  private val ACCENT_POOL = longArrayOf(
    0xFF64D2FFL, 0xFF30D158L, 0xFFFF6B6BL, 0xFFB388FFL, 0xFFFFD166L,
    0xFF00E5FFL, 0xFFFF9F1CL, 0xFF4CC9F0L, 0xFF72EFDDL, 0xFFFF5C8AL
  )

  val builtInPresets: List<AnimationPreset> by lazy { buildFullCatalog() }

  fun byId(id: String): AnimationPreset? = builtInPresets.firstOrNull { it.id == id }

  fun byCategory(category: AnimationCategory): List<AnimationPreset> =
    builtInPresets.filter { it.category == category }

  private fun buildFullCatalog(): List<AnimationPreset> {
    val out = ArrayList<AnimationPreset>(560)
    var colorIdx = 0
    fun nextColor(): Long = ACCENT_POOL[colorIdx++ % ACCENT_POOL.size]

    fun addSeries(
      category: AnimationCategory,
      kernel: AnimationMotionKernel,
      specs: List<Triple<String, AnimationDirection, AnimationEasing>>,
      baseDuration: Int,
      baseScaleStart: Float = 0.86f,
      baseScaleEnd: Float = 1.0f,
      baseRot: Float = 0f,
      baseRotX: Float = 0f,
      baseRotY: Float = 0f,
      baseSkew: Float = 0f,
      baseDist: Float = 42f,
      baseBlur: Float = 0f,
      baseBounce: Float = 0.4f,
      startAlpha: Float = 0f,
      endAlpha: Float = 1f,
      repeatMode: AnimationRepeatModeOption = AnimationRepeatModeOption.RESTART
    ) {
      specs.forEachIndexed { idx, (label, dir, easing) ->
        val factor = 0.72f + (idx % 6) * 0.14f
        val id = "${category.name.lowercase()}_${idx}_${label.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')}"
        out.add(
          AnimationPreset(
            id = id,
            name = label,
            category = category,
            kernel = kernel,
            direction = dir,
            easing = easing,
            durationMs = (baseDuration + (idx * 35) % 420).coerceIn(200, 1800),
            speed = (0.85f + (idx % 5) * 0.12f),
            intensity = (0.45f + (idx % 7) * 0.12f).coerceIn(0.35f, 1.35f),
            startScale = if (idx % 3 == 2 && baseScaleStart < 1f) (baseScaleStart * 0.86f).coerceAtLeast(0.35f) else baseScaleStart,
            endScale = baseScaleEnd,
            rotationDeg = if (baseRot != 0f) baseRot * (if (idx % 2 == 0) 1f else -1f) * factor else 0f,
            rotation3DXDeg = if (baseRotX != 0f) baseRotX * factor else 0f,
            rotation3DYDeg = if (baseRotY != 0f) baseRotY * factor else 0f,
            skewXDeg = if (baseSkew != 0f) baseSkew * (if (dir == AnimationDirection.LEFT) -1f else 1f) * factor else 0f,
            distanceDp = (baseDist * factor).coerceIn(8f, 140f),
            blurDp = if (baseBlur > 0f) (baseBlur * factor).coerceIn(2f, 20f) else 0f,
            bounceStrength = (baseBounce + (idx % 4) * 0.16f).coerceIn(0.1f, 1.3f),
            springDamping = (0.42f + (idx % 5) * 0.11f).coerceIn(0.28f, 0.92f),
            startAlpha = startAlpha,
            endAlpha = endAlpha,
            startCornerDp = 10f + (idx % 6) * 8f,
            endCornerDp = 16f + (idx % 4) * 4f,
            repeatMode = repeatMode,
            accentColorArgb = nextColor(),
            description = "${category.shortLabel} • ${dir.label} • ${easing.label}"
          )
        )
      }
    }

    // 1. Entrance (18)
    addSeries(
      AnimationCategory.ENTRANCE, AnimationMotionKernel.SLIDE_FADE,
      listOf(
        Triple("Soft Fade In", AnimationDirection.CENTER, AnimationEasing.EASE_OUT),
        Triple("Glide Up In", AnimationDirection.UP, AnimationEasing.DECEL_CUBIC),
        Triple("Glide Down In", AnimationDirection.DOWN, AnimationEasing.DECEL_CUBIC),
        Triple("Slide Left In", AnimationDirection.LEFT, AnimationEasing.EASE_OUT),
        Triple("Slide Right In", AnimationDirection.RIGHT, AnimationEasing.EASE_OUT),
        Triple("Diagonal Lift", AnimationDirection.TOP_LEFT, AnimationEasing.SPRING_SOFT),
        Triple("Corner Swoop", AnimationDirection.BOTTOM_RIGHT, AnimationEasing.SPRING_SNAPPY),
        Triple("Horizon Arrival", AnimationDirection.LEFT, AnimationEasing.OVERSHOOT),
        Triple("Velvet Drop", AnimationDirection.DOWN, AnimationEasing.EASE_IN_OUT),
        Triple("Floating Reveal", AnimationDirection.UP, AnimationEasing.SPRING_SOFT),
        Triple("Crisp Step In", AnimationDirection.RIGHT, AnimationEasing.LINEAR),
        Triple("AMOLED Wake", AnimationDirection.CENTER, AnimationEasing.EASE_IN_OUT),
        Triple("Silk Ascent", AnimationDirection.UP, AnimationEasing.EASE_OUT),
        Triple("Swift Curtain", AnimationDirection.LEFT, AnimationEasing.DECEL_CUBIC),
        Triple("Whisper Fade", AnimationDirection.CENTER, AnimationEasing.LINEAR),
        Triple("Drift Anchor", AnimationDirection.BOTTOM_RIGHT, AnimationEasing.EASE_OUT),
        Triple("Prism Entry", AnimationDirection.TOP_LEFT, AnimationEasing.OVERSHOOT),
        Triple("Stage Pop In", AnimationDirection.UP, AnimationEasing.BOUNCE)
      ),
      baseDuration = 420, baseScaleStart = 0.90f, baseDist = 48f
    )

    // 2. Exit (18)
    addSeries(
      AnimationCategory.EXIT, AnimationMotionKernel.SLIDE_FADE,
      listOf(
        Triple("Fade Vanish", AnimationDirection.CENTER, AnimationEasing.EASE_IN),
        Triple("Sink Away", AnimationDirection.DOWN, AnimationEasing.EASE_IN),
        Triple("Evaporate Up", AnimationDirection.UP, AnimationEasing.EASE_OUT),
        Triple("Depart Left", AnimationDirection.LEFT, AnimationEasing.EASE_IN),
        Triple("Depart Right", AnimationDirection.RIGHT, AnimationEasing.EASE_IN),
        Triple("Drop Shrink", AnimationDirection.DOWN, AnimationEasing.DECEL_CUBIC),
        Triple("Tuck Corner", AnimationDirection.TOP_LEFT, AnimationEasing.EASE_IN_OUT),
        Triple("Swipe Discard", AnimationDirection.RIGHT, AnimationEasing.OVERSHOOT),
        Triple("Cloud Drift Out", AnimationDirection.UP, AnimationEasing.LINEAR),
        Triple("Quick Dismiss", AnimationDirection.DOWN, AnimationEasing.SPRING_SNAPPY),
        Triple("Ghost Exit", AnimationDirection.CENTER, AnimationEasing.EASE_IN_OUT),
        Triple("Edge Slip Left", AnimationDirection.LEFT, AnimationEasing.EASE_OUT),
        Triple("Edge Slip Right", AnimationDirection.RIGHT, AnimationEasing.EASE_OUT),
        Triple("Fall Out Low", AnimationDirection.BOTTOM_RIGHT, AnimationEasing.EASE_IN),
        Triple("Zoom Out Fade", AnimationDirection.CENTER, AnimationEasing.EASE_IN),
        Triple("Shutter Retreat", AnimationDirection.UP, AnimationEasing.DECEL_CUBIC),
        Triple("Mist Dissolve", AnimationDirection.CENTER, AnimationEasing.LINEAR),
        Triple("Slide Away Fast", AnimationDirection.LEFT, AnimationEasing.SPRING_SNAPPY)
      ),
      baseDuration = 380, baseScaleStart = 1.0f, baseScaleEnd = 0.80f, startAlpha = 1.0f, endAlpha = 0.1f, baseDist = 52f
    )

    // 3. Attention (18)
    addSeries(
      AnimationCategory.ATTENTION, AnimationMotionKernel.ICON_PULSE,
      listOf(
        Triple("Heartbeat Pulse", AnimationDirection.CENTER, AnimationEasing.EASE_IN_OUT),
        Triple("Double Tap Cue", AnimationDirection.CENTER, AnimationEasing.SPRING_SNAPPY),
        Triple("Ring Alert Jiggle", AnimationDirection.LEFT, AnimationEasing.BOUNCE),
        Triple("Signal Flash", AnimationDirection.CENTER, AnimationEasing.LINEAR),
        Triple("Urgent Ping", AnimationDirection.UP, AnimationEasing.OVERSHOOT),
        Triple("Sonar Beacon", AnimationDirection.CENTER, AnimationEasing.EASE_OUT),
        Triple("Call Nudge Left", AnimationDirection.LEFT, AnimationEasing.EASE_IN_OUT),
        Triple("Call Nudge Right", AnimationDirection.RIGHT, AnimationEasing.EASE_IN_OUT),
        Triple("Subtle Breathe", AnimationDirection.CENTER, AnimationEasing.SPRING_SOFT),
        Triple("Spotlight Throb", AnimationDirection.CENTER, AnimationEasing.EASE_IN_OUT),
        Triple("Ringer Shake", AnimationDirection.CLOCKWISE, AnimationEasing.BOUNCE),
        Triple("Vibrate Buzz", AnimationDirection.RIGHT, AnimationEasing.LINEAR),
        Triple("Haptic Nod", AnimationDirection.DOWN, AnimationEasing.SPRING_SNAPPY),
        Triple("Amber Glow Beat", AnimationDirection.CENTER, AnimationEasing.EASE_OUT),
        Triple("Strobe Whisper", AnimationDirection.CENTER, AnimationEasing.EASE_IN),
        Triple("Peek Attention", AnimationDirection.UP, AnimationEasing.ELASTIC),
        Triple("Notice Ripple", AnimationDirection.CENTER, AnimationEasing.DECEL_CUBIC),
        Triple("Focus Flare", AnimationDirection.CENTER, AnimationEasing.OVERSHOOT)
      ),
      baseDuration = 680, baseScaleStart = 1.0f, startAlpha = 1.0f, repeatMode = AnimationRepeatModeOption.REVERSE
    )

    // 4. Combo (18) — includes exact named requested presets
    addSeries(
      AnimationCategory.COMBO, AnimationMotionKernel.COMBO_CINEMA,
      listOf(
        Triple("Blur Combo", AnimationDirection.UP, AnimationEasing.EASE_OUT),
        Triple("Swing Combo", AnimationDirection.CLOCKWISE, AnimationEasing.OVERSHOOT),
        Triple("Mask Combo", AnimationDirection.CENTER, AnimationEasing.DECEL_CUBIC),
        Triple("Wipe Combo", AnimationDirection.RIGHT, AnimationEasing.EASE_IN_OUT),
        Triple("Rise Spin", AnimationDirection.UP, AnimationEasing.SPRING_SNAPPY),
        Triple("Spin Rise", AnimationDirection.CLOCKWISE, AnimationEasing.OVERSHOOT),
        Triple("Train 1", AnimationDirection.LEFT, AnimationEasing.EASE_OUT),
        Triple("Train 2", AnimationDirection.RIGHT, AnimationEasing.EASE_OUT),
        Triple("Fall Left", AnimationDirection.LEFT, AnimationEasing.BOUNCE),
        Triple("Rise & Bounce", AnimationDirection.UP, AnimationEasing.BOUNCE),
        Triple("Fade & Twist", AnimationDirection.CLOCKWISE, AnimationEasing.EASE_IN_OUT),
        Triple("Zoom & Glow", AnimationDirection.CENTER, AnimationEasing.SPRING_SOFT),
        Triple("Drop & Wobble", AnimationDirection.DOWN, AnimationEasing.ELASTIC),
        Triple("Slide & Tilt", AnimationDirection.RIGHT, AnimationEasing.OVERSHOOT),
        Triple("Flip & Shimmer", AnimationDirection.COUNTER_CLOCKWISE, AnimationEasing.EASE_OUT),
        Triple("Sweep & Settle", AnimationDirection.LEFT, AnimationEasing.DECEL_CUBIC),
        Triple("Pop & Orbit", AnimationDirection.TOP_LEFT, AnimationEasing.SPRING_SNAPPY),
        Triple("Glide & Expand", AnimationDirection.BOTTOM_RIGHT, AnimationEasing.EASE_IN_OUT)
      ),
      baseDuration = 620, baseScaleStart = 0.78f, baseRot = 22f, baseBlur = 9f, baseDist = 56f, baseBounce = 0.55f
    )

    // 5. Blur (18)
    addSeries(
      AnimationCategory.BLUR, AnimationMotionKernel.BLUR_FADE,
      listOf(
        Triple("Soft Defocus In", AnimationDirection.CENTER, AnimationEasing.EASE_OUT),
        Triple("Focus Pull Up", AnimationDirection.UP, AnimationEasing.DECEL_CUBIC),
        Triple("Cinema Rack Focus", AnimationDirection.CENTER, AnimationEasing.EASE_IN_OUT),
        Triple("Frost Reveal", AnimationDirection.DOWN, AnimationEasing.SPRING_SOFT),
        Triple("Vapor Slide Left", AnimationDirection.LEFT, AnimationEasing.EASE_OUT),
        Triple("Vapor Slide Right", AnimationDirection.RIGHT, AnimationEasing.EASE_OUT),
        Triple("Bokeh Bloom", AnimationDirection.CENTER, AnimationEasing.OVERSHOOT),
        Triple("Haze Zoom In", AnimationDirection.CENTER, AnimationEasing.EASE_OUT),
        Triple("Lens Mist", AnimationDirection.TOP_LEFT, AnimationEasing.LINEAR),
        Triple("Smoky Ascent", AnimationDirection.UP, AnimationEasing.EASE_IN_OUT),
        Triple("Frosted Snap", AnimationDirection.CENTER, AnimationEasing.SPRING_SNAPPY),
        Triple("Cloud Curtain", AnimationDirection.LEFT, AnimationEasing.DECEL_CUBIC),
        Triple("Deep Blur Pulse", AnimationDirection.CENTER, AnimationEasing.EASE_IN_OUT),
        Triple("Glass Fog Clear", AnimationDirection.DOWN, AnimationEasing.EASE_OUT),
        Triple("Neon Defocus", AnimationDirection.RIGHT, AnimationEasing.SPRING_SOFT),
        Triple("Aperture Focus", AnimationDirection.CENTER, AnimationEasing.OVERSHOOT),
        Triple("Velvet Haze Out", AnimationDirection.DOWN, AnimationEasing.EASE_IN),
        Triple("Crisp Resolve", AnimationDirection.CENTER, AnimationEasing.DECEL_CUBIC)
      ),
      baseDuration = 540, baseScaleStart = 1.12f, baseBlur = 14f, baseDist = 26f
    )

    // 6. Swing (18)
    addSeries(
      AnimationCategory.SWING, AnimationMotionKernel.SWING,
      listOf(
        Triple("Swing In Left", AnimationDirection.LEFT, AnimationEasing.SPRING_SOFT),
        Triple("Swing In Right", AnimationDirection.RIGHT, AnimationEasing.SPRING_SOFT),
        Triple("Door Hinge Swing", AnimationDirection.LEFT, AnimationEasing.OVERSHOOT),
        Triple("Arc Swing Up", AnimationDirection.UP, AnimationEasing.EASE_OUT),
        Triple("Arc Swing Down", AnimationDirection.DOWN, AnimationEasing.EASE_OUT),
        Triple("Cradle Swing", AnimationDirection.CLOCKWISE, AnimationEasing.EASE_IN_OUT),
        Triple("Signboard Swing", AnimationDirection.COUNTER_CLOCKWISE, AnimationEasing.BOUNCE),
        Triple("Top Pivot Swing", AnimationDirection.UP, AnimationEasing.ELASTIC),
        Triple("Corner Swing", AnimationDirection.TOP_LEFT, AnimationEasing.OVERSHOOT),
        Triple("Double Swing Snap", AnimationDirection.RIGHT, AnimationEasing.SPRING_SNAPPY),
        Triple("Gentle Trapeze", AnimationDirection.CLOCKWISE, AnimationEasing.EASE_IN_OUT),
        Triple("Fast Flap Swing", AnimationDirection.DOWN, AnimationEasing.SPRING_SNAPPY),
        Triple("Hero Cape Swing", AnimationDirection.LEFT, AnimationEasing.DECEL_CUBIC),
        Triple("Tilt & Swing", AnimationDirection.BOTTOM_RIGHT, AnimationEasing.OVERSHOOT),
        Triple("Wide Arc Sweep", AnimationDirection.RIGHT, AnimationEasing.EASE_OUT),
        Triple("Micro Swing", AnimationDirection.CENTER, AnimationEasing.SPRING_SOFT),
        Triple("Banner Swing In", AnimationDirection.UP, AnimationEasing.BOUNCE),
        Triple("Echo Swing Settle", AnimationDirection.COUNTER_CLOCKWISE, AnimationEasing.EASE_IN_OUT)
      ),
      baseDuration = 660, baseRot = 28f, baseDist = 34f, baseBounce = 0.5f
    )

    // 7. Mask (18)
    addSeries(
      AnimationCategory.MASK, AnimationMotionKernel.MASK_IRIS,
      listOf(
        Triple("Iris Open Center", AnimationDirection.CENTER, AnimationEasing.EASE_OUT),
        Triple("Aperture Expand", AnimationDirection.CENTER, AnimationEasing.DECEL_CUBIC),
        Triple("Portal Mask Reveal", AnimationDirection.UP, AnimationEasing.SPRING_SOFT),
        Triple("Circle Shutter", AnimationDirection.CENTER, AnimationEasing.EASE_IN_OUT),
        Triple("Diamond Split Mask", AnimationDirection.RIGHT, AnimationEasing.OVERSHOOT),
        Triple("Spotlight Cutout", AnimationDirection.TOP_LEFT, AnimationEasing.EASE_OUT),
        Triple("Capsule Unmask", AnimationDirection.LEFT, AnimationEasing.SPRING_SNAPPY),
        Triple("Keyhole Reveal", AnimationDirection.CENTER, AnimationEasing.EASE_IN),
        Triple("Lens Iris Fast", AnimationDirection.CENTER, AnimationEasing.LINEAR),
        Triple("Soft Oval Mask", AnimationDirection.DOWN, AnimationEasing.EASE_OUT),
        Triple("Radial Peel", AnimationDirection.CLOCKWISE, AnimationEasing.DECEL_CUBIC),
        Triple("Frame Crop In", AnimationDirection.CENTER, AnimationEasing.SPRING_SNAPPY),
        Triple("Halo Mask Bloom", AnimationDirection.CENTER, AnimationEasing.OVERSHOOT),
        Triple("Corner Iris Open", AnimationDirection.BOTTOM_RIGHT, AnimationEasing.EASE_OUT),
        Triple("Pocket Mask Slide", AnimationDirection.LEFT, AnimationEasing.EASE_IN_OUT),
        Triple("Split Ring Mask", AnimationDirection.RIGHT, AnimationEasing.SPRING_SOFT),
        Triple("Cinema Mask Wide", AnimationDirection.CENTER, AnimationEasing.DECEL_CUBIC),
        Triple("Bubble Mask Pop", AnimationDirection.CENTER, AnimationEasing.BOUNCE)
      ),
      baseDuration = 560, baseScaleStart = 0.94f, baseDist = 14f
    )

    // 8. Wipe (18)
    addSeries(
      AnimationCategory.WIPE, AnimationMotionKernel.WIPE_LINEAR,
      listOf(
        Triple("Wipe Right Sweep", AnimationDirection.RIGHT, AnimationEasing.EASE_OUT),
        Triple("Wipe Left Sweep", AnimationDirection.LEFT, AnimationEasing.EASE_OUT),
        Triple("Wipe Up Curtain", AnimationDirection.UP, AnimationEasing.DECEL_CUBIC),
        Triple("Wipe Down Blind", AnimationDirection.DOWN, AnimationEasing.DECEL_CUBIC),
        Triple("Diagonal Wipe NE", AnimationDirection.TOP_LEFT, AnimationEasing.EASE_IN_OUT),
        Triple("Diagonal Wipe SE", AnimationDirection.BOTTOM_RIGHT, AnimationEasing.EASE_IN_OUT),
        Triple("Laser Wipe Fast", AnimationDirection.RIGHT, AnimationEasing.LINEAR),
        Triple("Velvet Wipe Slow", AnimationDirection.LEFT, AnimationEasing.EASE_IN_OUT),
        Triple("Split Center Wipe", AnimationDirection.CENTER, AnimationEasing.SPRING_SOFT),
        Triple("Edge Ribbon Wipe", AnimationDirection.RIGHT, AnimationEasing.SPRING_SNAPPY),
        Triple("Slide Blade Wipe", AnimationDirection.LEFT, AnimationEasing.OVERSHOOT),
        Triple("Soft Glass Wipe", AnimationDirection.UP, AnimationEasing.EASE_OUT),
        Triple("Shutter Roll Down", AnimationDirection.DOWN, AnimationEasing.BOUNCE),
        Triple("Stage Swipe Wipe", AnimationDirection.RIGHT, AnimationEasing.DECEL_CUBIC),
        Triple("Horizon Wipe", AnimationDirection.CENTER, AnimationEasing.EASE_OUT),
        Triple("Ink Brush Wipe", AnimationDirection.LEFT, AnimationEasing.EASE_IN_OUT),
        Triple("Clean Strip Wipe", AnimationDirection.UP, AnimationEasing.LINEAR),
        Triple("Prism Edge Wipe", AnimationDirection.RIGHT, AnimationEasing.OVERSHOOT)
      ),
      baseDuration = 520, baseScaleStart = 1.0f, baseDist = 20f
    )

    // 9. Rise (18)
    addSeries(
      AnimationCategory.RISE, AnimationMotionKernel.RISE_SPIN,
      listOf(
        Triple("Gentle Rise", AnimationDirection.UP, AnimationEasing.EASE_OUT),
        Triple("Rocket Lift", AnimationDirection.UP, AnimationEasing.SPRING_SNAPPY),
        Triple("Cloud Float Rise", AnimationDirection.UP, AnimationEasing.EASE_IN_OUT),
        Triple("Helium Ascent", AnimationDirection.UP, AnimationEasing.DECEL_CUBIC),
        Triple("Elevator Stop", AnimationDirection.UP, AnimationEasing.OVERSHOOT),
        Triple("Sunrise Reveal", AnimationDirection.UP, AnimationEasing.SPRING_SOFT),
        Triple("Bubble Rise Left", AnimationDirection.TOP_LEFT, AnimationEasing.EASE_OUT),
        Triple("Bubble Rise Right", AnimationDirection.BOTTOM_RIGHT, AnimationEasing.EASE_OUT),
        Triple("Thermal Drift", AnimationDirection.UP, AnimationEasing.LINEAR),
        Triple("Spring Pedestal", AnimationDirection.UP, AnimationEasing.BOUNCE),
        Triple("Feather Ascend", AnimationDirection.UP, AnimationEasing.EASE_OUT),
        Triple("Pulse Rise Up", AnimationDirection.UP, AnimationEasing.ELASTIC),
        Triple("Wave Lift", AnimationDirection.LEFT, AnimationEasing.EASE_IN_OUT),
        Triple("Tiered Rise", AnimationDirection.RIGHT, AnimationEasing.DECEL_CUBIC),
        Triple("Arc Rise Bloom", AnimationDirection.UP, AnimationEasing.OVERSHOOT),
        Triple("Glass Card Rise", AnimationDirection.UP, AnimationEasing.SPRING_SOFT),
        Triple("Stage Rise Fast", AnimationDirection.UP, AnimationEasing.SPRING_SNAPPY),
        Triple("Halo Rise Glow", AnimationDirection.UP, AnimationEasing.EASE_OUT)
      ),
      baseDuration = 520, baseScaleStart = 0.88f, baseRot = 12f, baseDist = 68f
    )

    // 10. Spin (18) — includes exact Spinning Top 1 & Spinning Top 2
    addSeries(
      AnimationCategory.SPIN, AnimationMotionKernel.SPIN_RISE,
      listOf(
        Triple("Spinning Top 1", AnimationDirection.CLOCKWISE, AnimationEasing.EASE_OUT),
        Triple("Spinning Top 2", AnimationDirection.COUNTER_CLOCKWISE, AnimationEasing.SPRING_SNAPPY),
        Triple("Quick Quarter Spin", AnimationDirection.CLOCKWISE, AnimationEasing.DECEL_CUBIC),
        Triple("Half Turn Reveal", AnimationDirection.COUNTER_CLOCKWISE, AnimationEasing.EASE_IN_OUT),
        Triple("Full 360 Spin", AnimationDirection.CLOCKWISE, AnimationEasing.OVERSHOOT),
        Triple("Reverse 360 Spin", AnimationDirection.COUNTER_CLOCKWISE, AnimationEasing.OVERSHOOT),
        Triple("Turntable Spin", AnimationDirection.CLOCKWISE, AnimationEasing.LINEAR),
        Triple("Gyro Twist In", AnimationDirection.COUNTER_CLOCKWISE, AnimationEasing.SPRING_SOFT),
        Triple("Vinyl Disc Spin", AnimationDirection.CLOCKWISE, AnimationEasing.EASE_IN_OUT),
        Triple("Whirlwind Pop", AnimationDirection.CLOCKWISE, AnimationEasing.BOUNCE),
        Triple("Compass Snap", AnimationDirection.COUNTER_CLOCKWISE, AnimationEasing.SPRING_SNAPPY),
        Triple("Orbit Spin Rise", AnimationDirection.UP, AnimationEasing.OVERSHOOT),
        Triple("Pinwheel Entry", AnimationDirection.CLOCKWISE, AnimationEasing.DECEL_CUBIC),
        Triple("Double Vortex", AnimationDirection.COUNTER_CLOCKWISE, AnimationEasing.EASE_OUT),
        Triple("Coin Whirl", AnimationDirection.CLOCKWISE, AnimationEasing.ELASTIC),
        Triple("Fan Blade Spin", AnimationDirection.CLOCKWISE, AnimationEasing.LINEAR),
        Triple("Spiral Settle", AnimationDirection.COUNTER_CLOCKWISE, AnimationEasing.SPRING_SOFT),
        Triple("Torque Snap In", AnimationDirection.CLOCKWISE, AnimationEasing.SPRING_SNAPPY)
      ),
      baseDuration = 680, baseScaleStart = 0.65f, baseRot = 180f, baseDist = 28f
    )

    // 11. Pendulum (18) — includes Pendulum 1, Pendulum 2, Yo-Yo 1
    addSeries(
      AnimationCategory.PENDULUM, AnimationMotionKernel.PENDULUM,
      listOf(
        Triple("Pendulum 1", AnimationDirection.CLOCKWISE, AnimationEasing.EASE_IN_OUT),
        Triple("Pendulum 2", AnimationDirection.COUNTER_CLOCKWISE, AnimationEasing.SPRING_SOFT),
        Triple("Yo-Yo 1", AnimationDirection.DOWN, AnimationEasing.ELASTIC),
        Triple("Clock Tick Sway", AnimationDirection.CLOCKWISE, AnimationEasing.LINEAR),
        Triple("Grandfather Arc", AnimationDirection.COUNTER_CLOCKWISE, AnimationEasing.EASE_IN_OUT),
        Triple("Metronome Fast", AnimationDirection.CLOCKWISE, AnimationEasing.SPRING_SNAPPY),
        Triple("Chandelier Swing", AnimationDirection.COUNTER_CLOCKWISE, AnimationEasing.EASE_OUT),
        Triple("Yo-Yo Bounce Back", AnimationDirection.UP, AnimationEasing.BOUNCE),
        Triple("Cradle Arc Left", AnimationDirection.LEFT, AnimationEasing.EASE_IN_OUT),
        Triple("Cradle Arc Right", AnimationDirection.RIGHT, AnimationEasing.EASE_IN_OUT),
        Triple("Gravity Pendulum", AnimationDirection.DOWN, AnimationEasing.DECEL_CUBIC),
        Triple("Damped Swing Low", AnimationDirection.CLOCKWISE, AnimationEasing.SPRING_SOFT),
        Triple("Whip Pendulum", AnimationDirection.COUNTER_CLOCKWISE, AnimationEasing.OVERSHOOT),
        Triple("Soft Harmonic", AnimationDirection.CENTER, AnimationEasing.EASE_IN_OUT),
        Triple("High Pivot Arc", AnimationDirection.UP, AnimationEasing.EASE_OUT),
        Triple("Double Beat Arc", AnimationDirection.CLOCKWISE, AnimationEasing.BOUNCE),
        Triple("Lagoon Pendulum", AnimationDirection.COUNTER_CLOCKWISE, AnimationEasing.SPRING_SOFT),
        Triple("Precision Swing", AnimationDirection.RIGHT, AnimationEasing.EASE_IN_OUT)
      ),
      baseDuration = 760, baseRot = 30f, baseDist = 24f, baseBounce = 0.6f, repeatMode = AnimationRepeatModeOption.REVERSE
    )

    // 12. Bounce (18) — includes exact Bounce 2
    addSeries(
      AnimationCategory.BOUNCE, AnimationMotionKernel.BOUNCE_PHYSICS,
      listOf(
        Triple("Bounce 1 Soft", AnimationDirection.UP, AnimationEasing.BOUNCE),
        Triple("Bounce 2", AnimationDirection.DOWN, AnimationEasing.BOUNCE),
        Triple("Drop Ball Bounce", AnimationDirection.DOWN, AnimationEasing.OVERSHOOT),
        Triple("Trampoline Pop", AnimationDirection.UP, AnimationEasing.ELASTIC),
        Triple("Side Bump Left", AnimationDirection.LEFT, AnimationEasing.BOUNCE),
        Triple("Side Bump Right", AnimationDirection.RIGHT, AnimationEasing.BOUNCE),
        Triple("Rubber Stamp", AnimationDirection.CENTER, AnimationEasing.BOUNCE),
        Triple("Double Hop In", AnimationDirection.UP, AnimationEasing.SPRING_SNAPPY),
        Triple("Pinball Ricochet", AnimationDirection.TOP_LEFT, AnimationEasing.OVERSHOOT),
        Triple("Jelly Hop", AnimationDirection.DOWN, AnimationEasing.ELASTIC),
        Triple("Spring Mattress", AnimationDirection.UP, AnimationEasing.BOUNCE),
        Triple("Quick Rebound", AnimationDirection.RIGHT, AnimationEasing.SPRING_SNAPPY),
        Triple("Heavy Landing", AnimationDirection.DOWN, AnimationEasing.DECEL_CUBIC),
        Triple("Playful Skip", AnimationDirection.LEFT, AnimationEasing.BOUNCE),
        Triple("Mini Hop Pulse", AnimationDirection.CENTER, AnimationEasing.SPRING_SOFT),
        Triple("Triple Bounce", AnimationDirection.DOWN, AnimationEasing.BOUNCE),
        Triple("Corner Ricochet", AnimationDirection.BOTTOM_RIGHT, AnimationEasing.OVERSHOOT),
        Triple("Crisp Bump Up", AnimationDirection.UP, AnimationEasing.SPRING_SNAPPY)
      ),
      baseDuration = 660, baseScaleStart = 0.72f, baseDist = 58f, baseBounce = 0.8f
    )

    // 13. Elastic (18)
    addSeries(
      AnimationCategory.ELASTIC, AnimationMotionKernel.ELASTIC_SNAP,
      listOf(
        Triple("Rubber Snap In", AnimationDirection.CENTER, AnimationEasing.ELASTIC),
        Triple("Bungee Drop", AnimationDirection.DOWN, AnimationEasing.ELASTIC),
        Triple("Slingshot Left", AnimationDirection.LEFT, AnimationEasing.OVERSHOOT),
        Triple("Slingshot Right", AnimationDirection.RIGHT, AnimationEasing.OVERSHOOT),
        Triple("Spring Cord Up", AnimationDirection.UP, AnimationEasing.ELASTIC),
        Triple("Band Stretch X", AnimationDirection.LEFT, AnimationEasing.SPRING_SNAPPY),
        Triple("Band Stretch Y", AnimationDirection.UP, AnimationEasing.SPRING_SNAPPY),
        Triple("Accordion Snap", AnimationDirection.CENTER, AnimationEasing.ELASTIC),
        Triple("Whip Coil In", AnimationDirection.CLOCKWISE, AnimationEasing.OVERSHOOT),
        Triple("Tight Spring Pop", AnimationDirection.CENTER, AnimationEasing.SPRING_SNAPPY),
        Triple("Soft Latex Stretch", AnimationDirection.DOWN, AnimationEasing.SPRING_SOFT),
        Triple("Tension Release", AnimationDirection.RIGHT, AnimationEasing.ELASTIC),
        Triple("Catapult Rise", AnimationDirection.UP, AnimationEasing.OVERSHOOT),
        Triple("Elastic Expand", AnimationDirection.CENTER, AnimationEasing.ELASTIC),
        Triple("Dual Recoil", AnimationDirection.TOP_LEFT, AnimationEasing.SPRING_SNAPPY),
        Triple("Rebound Stretch", AnimationDirection.BOTTOM_RIGHT, AnimationEasing.ELASTIC),
        Triple("Springboard In", AnimationDirection.UP, AnimationEasing.BOUNCE),
        Triple("Gum Pop Reveal", AnimationDirection.CENTER, AnimationEasing.ELASTIC)
      ),
      baseDuration = 740, baseScaleStart = 0.58f, baseDist = 52f, baseBounce = 0.9f
    )

    // 14. Wobble (18) — includes exact Wobble
    addSeries(
      AnimationCategory.WOBBLE, AnimationMotionKernel.WOBBLE_JELLY,
      listOf(
        Triple("Wobble", AnimationDirection.CENTER, AnimationEasing.ELASTIC),
        Triple("Jelly Shake", AnimationDirection.LEFT, AnimationEasing.BOUNCE),
        Triple("Pudding Jiggle", AnimationDirection.RIGHT, AnimationEasing.SPRING_SOFT),
        Triple("Gelatin Pulse", AnimationDirection.CENTER, AnimationEasing.EASE_IN_OUT),
        Triple("Tippy Card Wobble", AnimationDirection.CLOCKWISE, AnimationEasing.OVERSHOOT),
        Triple("Bobble Head", AnimationDirection.UP, AnimationEasing.ELASTIC),
        Triple("Bumper Wobble", AnimationDirection.DOWN, AnimationEasing.BOUNCE),
        Triple("Wave Jiggle", AnimationDirection.LEFT, AnimationEasing.EASE_IN_OUT),
        Triple("Micro Quiver", AnimationDirection.CENTER, AnimationEasing.SPRING_SNAPPY),
        Triple("Drunken Tilt", AnimationDirection.COUNTER_CLOCKWISE, AnimationEasing.EASE_OUT),
        Triple("Rubber Jiggle", AnimationDirection.RIGHT, AnimationEasing.ELASTIC),
        Triple("Spring Wobble X", AnimationDirection.LEFT, AnimationEasing.SPRING_SNAPPY),
        Triple("Spring Wobble Y", AnimationDirection.UP, AnimationEasing.SPRING_SNAPPY),
        Triple("Soft Gelatin", AnimationDirection.CENTER, AnimationEasing.SPRING_SOFT),
        Triple("Buzz Wobble", AnimationDirection.CLOCKWISE, AnimationEasing.LINEAR),
        Triple("Rattle Wobble", AnimationDirection.COUNTER_CLOCKWISE, AnimationEasing.BOUNCE),
        Triple("Echo Jiggle", AnimationDirection.RIGHT, AnimationEasing.EASE_IN_OUT),
        Triple("Ripple Wobble", AnimationDirection.CENTER, AnimationEasing.OVERSHOOT)
      ),
      baseDuration = 680, baseScaleStart = 0.92f, baseRot = 16f, baseDist = 24f, baseBounce = 0.7f
    )

    // 15. Sway (18) — includes exact Sway In, Sway Out
    addSeries(
      AnimationCategory.SWAY, AnimationMotionKernel.SWAY_DRIFT,
      listOf(
        Triple("Sway In", AnimationDirection.LEFT, AnimationEasing.EASE_OUT),
        Triple("Sway Out", AnimationDirection.RIGHT, AnimationEasing.EASE_IN),
        Triple("Ocean Sway Left", AnimationDirection.LEFT, AnimationEasing.EASE_IN_OUT),
        Triple("Ocean Sway Right", AnimationDirection.RIGHT, AnimationEasing.EASE_IN_OUT),
        Triple("Breeze Leaf In", AnimationDirection.UP, AnimationEasing.SPRING_SOFT),
        Triple("Hammock Drift", AnimationDirection.CLOCKWISE, AnimationEasing.EASE_IN_OUT),
        Triple("Calm Float Sway", AnimationDirection.CENTER, AnimationEasing.SPRING_SOFT),
        Triple("Tide Rock In", AnimationDirection.DOWN, AnimationEasing.EASE_OUT),
        Triple("Reed Sway Gentle", AnimationDirection.LEFT, AnimationEasing.EASE_IN_OUT),
        Triple("Curtain Breeze", AnimationDirection.RIGHT, AnimationEasing.DECEL_CUBIC),
        Triple("Buoy Bobbing", AnimationDirection.UP, AnimationEasing.EASE_IN_OUT),
        Triple("Velvet Sway", AnimationDirection.COUNTER_CLOCKWISE, AnimationEasing.SPRING_SOFT),
        Triple("Pendulum Breeze", AnimationDirection.LEFT, AnimationEasing.EASE_OUT),
        Triple("Willow Drift", AnimationDirection.RIGHT, AnimationEasing.EASE_OUT),
        Triple("Horizon Rock", AnimationDirection.CENTER, AnimationEasing.EASE_IN_OUT),
        Triple("Slow Wave In", AnimationDirection.TOP_LEFT, AnimationEasing.DECEL_CUBIC),
        Triple("Slow Wave Out", AnimationDirection.BOTTOM_RIGHT, AnimationEasing.EASE_IN),
        Triple("Feather Sway", AnimationDirection.UP, AnimationEasing.EASE_IN_OUT)
      ),
      baseDuration = 760, baseRot = 14f, baseDist = 36f, repeatMode = AnimationRepeatModeOption.REVERSE
    )

    // 16. Zoom (18)
    addSeries(
      AnimationCategory.ZOOM, AnimationMotionKernel.ZOOM_PUNCH,
      listOf(
        Triple("Zoom Punch In", AnimationDirection.CENTER, AnimationEasing.SPRING_SNAPPY),
        Triple("Cinema Zoom In", AnimationDirection.CENTER, AnimationEasing.DECEL_CUBIC),
        Triple("Crash Zoom Fast", AnimationDirection.CENTER, AnimationEasing.OVERSHOOT),
        Triple("Zoom Back Out", AnimationDirection.CENTER, AnimationEasing.EASE_OUT),
        Triple("Macro Focus In", AnimationDirection.UP, AnimationEasing.EASE_IN_OUT),
        Triple("Micro Pop Zoom", AnimationDirection.CENTER, AnimationEasing.SPRING_SOFT),
        Triple("Telephoto Pull", AnimationDirection.DOWN, AnimationEasing.DECEL_CUBIC),
        Triple("Hyper Zoom In", AnimationDirection.CENTER, AnimationEasing.EASE_IN),
        Triple("Dolly Zoom Lift", AnimationDirection.UP, AnimationEasing.EASE_OUT),
        Triple("Lens Pop Left", AnimationDirection.LEFT, AnimationEasing.OVERSHOOT),
        Triple("Lens Pop Right", AnimationDirection.RIGHT, AnimationEasing.OVERSHOOT),
        Triple("Breath Zoom", AnimationDirection.CENTER, AnimationEasing.EASE_IN_OUT),
        Triple("Flash Zoom In", AnimationDirection.CENTER, AnimationEasing.LINEAR),
        Triple("Portal Dive", AnimationDirection.CENTER, AnimationEasing.EASE_OUT),
        Triple("Recoil Zoom", AnimationDirection.CENTER, AnimationEasing.BOUNCE),
        Triple("Wide Zoom Out", AnimationDirection.CENTER, AnimationEasing.SPRING_SOFT),
        Triple("Snap Focus", AnimationDirection.CENTER, AnimationEasing.SPRING_SNAPPY),
        Triple("Telescope Zoom", AnimationDirection.TOP_LEFT, AnimationEasing.DECEL_CUBIC)
      ),
      baseDuration = 460, baseScaleStart = 0.45f, baseDist = 16f
    )

    // 17. Scale (18)
    addSeries(
      AnimationCategory.SCALE, AnimationMotionKernel.SCALE_BREATHE,
      listOf(
        Triple("Crisp Scale In", AnimationDirection.CENTER, AnimationEasing.EASE_OUT),
        Triple("Stretch Wide X", AnimationDirection.LEFT, AnimationEasing.SPRING_SNAPPY),
        Triple("Stretch Tall Y", AnimationDirection.UP, AnimationEasing.SPRING_SNAPPY),
        Triple("Squash Settle", AnimationDirection.DOWN, AnimationEasing.BOUNCE),
        Triple("Pillow Inflate", AnimationDirection.CENTER, AnimationEasing.OVERSHOOT),
        Triple("Card Grow Soft", AnimationDirection.CENTER, AnimationEasing.SPRING_SOFT),
        Triple("Shrink To Fit", AnimationDirection.CENTER, AnimationEasing.DECEL_CUBIC),
        Triple("Pulse Scale Loop", AnimationDirection.CENTER, AnimationEasing.EASE_IN_OUT),
        Triple("Ribbon Unfold X", AnimationDirection.RIGHT, AnimationEasing.DECEL_CUBIC),
        Triple("Banner Unfold Y", AnimationDirection.DOWN, AnimationEasing.DECEL_CUBIC),
        Triple("Pinch Expand", AnimationDirection.CENTER, AnimationEasing.ELASTIC),
        Triple("Tap Scale Cue", AnimationDirection.CENTER, AnimationEasing.SPRING_SNAPPY),
        Triple("Symmetric Grow", AnimationDirection.CENTER, AnimationEasing.LINEAR),
        Triple("Pop Inflate Fast", AnimationDirection.CENTER, AnimationEasing.OVERSHOOT),
        Triple("Breath Scale", AnimationDirection.CENTER, AnimationEasing.EASE_IN_OUT),
        Triple("Scale Overshoot", AnimationDirection.CENTER, AnimationEasing.OVERSHOOT),
        Triple("Edge Grow Left", AnimationDirection.LEFT, AnimationEasing.EASE_OUT),
        Triple("Edge Grow Right", AnimationDirection.RIGHT, AnimationEasing.EASE_OUT)
      ),
      baseDuration = 480, baseScaleStart = 0.62f, baseDist = 8f
    )

    // 18. Rotation (18)
    addSeries(
      AnimationCategory.ROTATION, AnimationMotionKernel.ROTATE_TOP,
      listOf(
        Triple("Rotate 45 CW", AnimationDirection.CLOCKWISE, AnimationEasing.EASE_OUT),
        Triple("Rotate 45 CCW", AnimationDirection.COUNTER_CLOCKWISE, AnimationEasing.EASE_OUT),
        Triple("Dial Turn 90", AnimationDirection.CLOCKWISE, AnimationEasing.SPRING_SNAPPY),
        Triple("Wheel Roll In", AnimationDirection.LEFT, AnimationEasing.DECEL_CUBIC),
        Triple("Wheel Roll Right", AnimationDirection.RIGHT, AnimationEasing.DECEL_CUBIC),
        Triple("Pivot Snap", AnimationDirection.CLOCKWISE, AnimationEasing.OVERSHOOT),
        Triple("Tilt Correct", AnimationDirection.COUNTER_CLOCKWISE, AnimationEasing.SPRING_SOFT),
        Triple("Clock Hand Tick", AnimationDirection.CLOCKWISE, AnimationEasing.LINEAR),
        Triple("Swivel Left", AnimationDirection.LEFT, AnimationEasing.EASE_IN_OUT),
        Triple("Swivel Right", AnimationDirection.RIGHT, AnimationEasing.EASE_IN_OUT),
        Triple("Screwdriver Spin", AnimationDirection.CLOCKWISE, AnimationEasing.EASE_IN),
        Triple("Tumble Drop", AnimationDirection.DOWN, AnimationEasing.BOUNCE),
        Triple("Gyro Balance", AnimationDirection.CENTER, AnimationEasing.ELASTIC),
        Triple("Radar Sweep Turn", AnimationDirection.CLOCKWISE, AnimationEasing.EASE_IN_OUT),
        Triple("Half Flip Rotate", AnimationDirection.COUNTER_CLOCKWISE, AnimationEasing.EASE_OUT),
        Triple("Corner Pivot In", AnimationDirection.TOP_LEFT, AnimationEasing.OVERSHOOT),
        Triple("Compass Align", AnimationDirection.CLOCKWISE, AnimationEasing.SPRING_SOFT),
        Triple("Spin Lock Fast", AnimationDirection.COUNTER_CLOCKWISE, AnimationEasing.SPRING_SNAPPY)
      ),
      baseDuration = 580, baseRot = 90f, baseDist = 22f
    )

    // 19. 3D (18)
    addSeries(
      AnimationCategory.THREE_D, AnimationMotionKernel.FLIP_3D,
      listOf(
        Triple("3D Flip X In", AnimationDirection.UP, AnimationEasing.EASE_OUT),
        Triple("3D Flip Y In", AnimationDirection.LEFT, AnimationEasing.EASE_OUT),
        Triple("Card Coin Flip", AnimationDirection.RIGHT, AnimationEasing.SPRING_SNAPPY),
        Triple("Cube Rotate Left", AnimationDirection.LEFT, AnimationEasing.DECEL_CUBIC),
        Triple("Cube Rotate Right", AnimationDirection.RIGHT, AnimationEasing.DECEL_CUBIC),
        Triple("Book Page Turn", AnimationDirection.LEFT, AnimationEasing.EASE_IN_OUT),
        Triple("Billboard Fall", AnimationDirection.DOWN, AnimationEasing.BOUNCE),
        Triple("Trapdoor Rise", AnimationDirection.UP, AnimationEasing.OVERSHOOT),
        Triple("Revolving Door", AnimationDirection.CLOCKWISE, AnimationEasing.SPRING_SOFT),
        Triple("3D Tilt Float", AnimationDirection.TOP_LEFT, AnimationEasing.EASE_IN_OUT),
        Triple("Glass Slab Flip", AnimationDirection.RIGHT, AnimationEasing.OVERSHOOT),
        Triple("Deck Shuffler", AnimationDirection.DOWN, AnimationEasing.SPRING_SNAPPY),
        Triple("Spatial Orbit X", AnimationDirection.UP, AnimationEasing.EASE_IN_OUT),
        Triple("Spatial Orbit Y", AnimationDirection.LEFT, AnimationEasing.EASE_IN_OUT),
        Triple("Prism Turn", AnimationDirection.COUNTER_CLOCKWISE, AnimationEasing.DECEL_CUBIC),
        Triple("Vault Swing 3D", AnimationDirection.RIGHT, AnimationEasing.ELASTIC),
        Triple("Domino Flip", AnimationDirection.DOWN, AnimationEasing.EASE_OUT),
        Triple("Hologram Spin 3D", AnimationDirection.CENTER, AnimationEasing.LINEAR)
      ),
      baseDuration = 680, baseScaleStart = 0.85f, baseRotX = 55f, baseRotY = 65f, baseDist = 18f
    )

    // 20. Distortion (18) — includes exact Distort Left, Distort Right
    addSeries(
      AnimationCategory.DISTORTION, AnimationMotionKernel.DISTORT_SKEW,
      listOf(
        Triple("Distort Left", AnimationDirection.LEFT, AnimationEasing.SPRING_SNAPPY),
        Triple("Distort Right", AnimationDirection.RIGHT, AnimationEasing.SPRING_SNAPPY),
        Triple("Glitch Shear X", AnimationDirection.LEFT, AnimationEasing.LINEAR),
        Triple("Wave Warp Right", AnimationDirection.RIGHT, AnimationEasing.EASE_OUT),
        Triple("Speed Skew Left", AnimationDirection.LEFT, AnimationEasing.OVERSHOOT),
        Triple("Speed Skew Right", AnimationDirection.RIGHT, AnimationEasing.OVERSHOOT),
        Triple("Rubber Shear", AnimationDirection.CENTER, AnimationEasing.ELASTIC),
        Triple("Comic Lean In", AnimationDirection.RIGHT, AnimationEasing.BOUNCE),
        Triple("Cyber Slant", AnimationDirection.LEFT, AnimationEasing.DECEL_CUBIC),
        Triple("Kinetic Stretch", AnimationDirection.UP, AnimationEasing.SPRING_SNAPPY),
        Triple("Elastic Skew", AnimationDirection.RIGHT, AnimationEasing.ELASTIC),
        Triple("Snap Shear Back", AnimationDirection.LEFT, AnimationEasing.SPRING_SOFT),
        Triple("Prism Skew", AnimationDirection.TOP_LEFT, AnimationEasing.EASE_IN_OUT),
        Triple("Echo Shear", AnimationDirection.BOTTOM_RIGHT, AnimationEasing.EASE_OUT),
        Triple("Static Jolt", AnimationDirection.LEFT, AnimationEasing.LINEAR),
        Triple("Turbo Lean", AnimationDirection.RIGHT, AnimationEasing.EASE_IN),
        Triple("Liquid Skew", AnimationDirection.CENTER, AnimationEasing.EASE_IN_OUT),
        Triple("Impact Warp", AnimationDirection.DOWN, AnimationEasing.BOUNCE)
      ),
      baseDuration = 540, baseSkew = 24f, baseDist = 36f
    )

    // 21. Perspective (18)
    addSeries(
      AnimationCategory.PERSPECTIVE, AnimationMotionKernel.PERSPECTIVE_TILT,
      listOf(
        Triple("Horizon Tilt In", AnimationDirection.UP, AnimationEasing.EASE_OUT),
        Triple("Depth Push Forward", AnimationDirection.CENTER, AnimationEasing.DECEL_CUBIC),
        Triple("Stage Lean Back", AnimationDirection.DOWN, AnimationEasing.SPRING_SOFT),
        Triple("Isometric Slide L", AnimationDirection.LEFT, AnimationEasing.EASE_OUT),
        Triple("Isometric Slide R", AnimationDirection.RIGHT, AnimationEasing.EASE_OUT),
        Triple("Cinema Crawl", AnimationDirection.UP, AnimationEasing.LINEAR),
        Triple("Vanishing Point", AnimationDirection.CENTER, AnimationEasing.EASE_IN_OUT),
        Triple("Floating Slab Tilt", AnimationDirection.TOP_LEFT, AnimationEasing.SPRING_SOFT),
        Triple("Gyro Parallax Tilt", AnimationDirection.RIGHT, AnimationEasing.EASE_IN_OUT),
        Triple("Floor Plane Lift", AnimationDirection.UP, AnimationEasing.OVERSHOOT),
        Triple("Ceiling Drop Plane", AnimationDirection.DOWN, AnimationEasing.BOUNCE),
        Triple("Bank Turn Left", AnimationDirection.LEFT, AnimationEasing.OVERSHOOT),
        Triple("Bank Turn Right", AnimationDirection.RIGHT, AnimationEasing.OVERSHOOT),
        Triple("Depth Pop Snap", AnimationDirection.CENTER, AnimationEasing.SPRING_SNAPPY),
        Triple("Angle Rise", AnimationDirection.BOTTOM_RIGHT, AnimationEasing.EASE_OUT),
        Triple("Shelf Tilt Reveal", AnimationDirection.UP, AnimationEasing.DECEL_CUBIC),
        Triple("Stereo Shift", AnimationDirection.LEFT, AnimationEasing.EASE_IN_OUT),
        Triple("Mirror Perspective", AnimationDirection.RIGHT, AnimationEasing.SPRING_SOFT)
      ),
      baseDuration = 660, baseScaleStart = 0.78f, baseRotX = 38f, baseRotY = 28f, baseDist = 32f
    )

    // 22. Glass (18)
    addSeries(
      AnimationCategory.GLASS, AnimationMotionKernel.GLASS_SHIMMER,
      listOf(
        Triple("Liquid Glass Sheen", AnimationDirection.RIGHT, AnimationEasing.EASE_IN_OUT),
        Triple("Prism Edge Sweep", AnimationDirection.LEFT, AnimationEasing.DECEL_CUBIC),
        Triple("Frosted Bloom", AnimationDirection.CENTER, AnimationEasing.EASE_OUT),
        Triple("Crystal Flash", AnimationDirection.TOP_LEFT, AnimationEasing.SPRING_SNAPPY),
        Triple("Mirror Glint", AnimationDirection.RIGHT, AnimationEasing.LINEAR),
        Triple("Refracted Glow", AnimationDirection.CENTER, AnimationEasing.SPRING_SOFT),
        Triple("Ice Polish In", AnimationDirection.UP, AnimationEasing.EASE_OUT),
        Triple("Dew Highlight", AnimationDirection.DOWN, AnimationEasing.EASE_IN_OUT),
        Triple("Sapphire Rim Sweep", AnimationDirection.RIGHT, AnimationEasing.EASE_OUT),
        Triple("Quartz Shimmer", AnimationDirection.LEFT, AnimationEasing.EASE_IN_OUT),
        Triple("Specular Arc", AnimationDirection.CLOCKWISE, AnimationEasing.DECEL_CUBIC),
        Triple("Diamond Refraction", AnimationDirection.CENTER, AnimationEasing.OVERSHOOT),
        Triple("Clear Coat Fade", AnimationDirection.CENTER, AnimationEasing.EASE_OUT),
        Triple("Glass Card Float", AnimationDirection.UP, AnimationEasing.SPRING_SOFT),
        Triple("Frost Edge Sweep", AnimationDirection.BOTTOM_RIGHT, AnimationEasing.LINEAR),
        Triple("Lumen Beam", AnimationDirection.LEFT, AnimationEasing.EASE_IN_OUT),
        Triple("Lens Flare Glint", AnimationDirection.RIGHT, AnimationEasing.SPRING_SNAPPY),
        Triple("AMOLED Glass Glow", AnimationDirection.CENTER, AnimationEasing.EASE_IN_OUT)
      ),
      baseDuration = 960, baseScaleStart = 0.96f, baseBlur = 6f, startAlpha = 0.85f, repeatMode = AnimationRepeatModeOption.RESTART
    )

    // 23. Liquid (18)
    addSeries(
      AnimationCategory.LIQUID, AnimationMotionKernel.LIQUID_WAVE,
      listOf(
        Triple("Droplet Ripple In", AnimationDirection.CENTER, AnimationEasing.EASE_OUT),
        Triple("Fluid Wave Sweep", AnimationDirection.RIGHT, AnimationEasing.EASE_IN_OUT),
        Triple("Mercury Blob", AnimationDirection.CENTER, AnimationEasing.SPRING_SOFT),
        Triple("Waterline Rise", AnimationDirection.UP, AnimationEasing.DECEL_CUBIC),
        Triple("Tide Pool Pulse", AnimationDirection.CENTER, AnimationEasing.EASE_IN_OUT),
        Triple("Reverse Droplet", AnimationDirection.UP, AnimationEasing.OVERSHOOT),
        Triple("Ocean Crest", AnimationDirection.LEFT, AnimationEasing.EASE_OUT),
        Triple("Silk Current", AnimationDirection.RIGHT, AnimationEasing.LINEAR),
        Triple("Bubble Float", AnimationDirection.UP, AnimationEasing.BOUNCE),
        Triple("Rain Drop Morph", AnimationDirection.DOWN, AnimationEasing.ELASTIC),
        Triple("Oil Slick Flow", AnimationDirection.TOP_LEFT, AnimationEasing.EASE_IN_OUT),
        Triple("Splash Settle", AnimationDirection.DOWN, AnimationEasing.SPRING_SNAPPY),
        Triple("Liquid Metal Flow", AnimationDirection.RIGHT, AnimationEasing.DECEL_CUBIC),
        Triple("Dew Bounce", AnimationDirection.UP, AnimationEasing.BOUNCE),
        Triple("Aqua Morph Pill", AnimationDirection.CENTER, AnimationEasing.SPRING_SOFT),
        Triple("Wave Surge Left", AnimationDirection.LEFT, AnimationEasing.OVERSHOOT),
        Triple("Wave Surge Right", AnimationDirection.RIGHT, AnimationEasing.OVERSHOOT),
        Triple("Calm Stream", AnimationDirection.CENTER, AnimationEasing.EASE_IN_OUT)
      ),
      baseDuration = 820, baseScaleStart = 0.88f, baseDist = 26f, baseBounce = 0.5f, repeatMode = AnimationRepeatModeOption.REVERSE
    )

    // 24. Particle (18)
    addSeries(
      AnimationCategory.PARTICLE, AnimationMotionKernel.PARTICLE_BURST,
      listOf(
        Triple("Sparkle Burst", AnimationDirection.CENTER, AnimationEasing.EASE_OUT),
        Triple("Confetti Pop", AnimationDirection.UP, AnimationEasing.OVERSHOOT),
        Triple("Starlight Drift", AnimationDirection.UP, AnimationEasing.EASE_IN_OUT),
        Triple("Cyber Dots", AnimationDirection.RIGHT, AnimationEasing.LINEAR),
        Triple("Firefly Aura", AnimationDirection.CENTER, AnimationEasing.SPRING_SOFT),
        Triple("Emerald Sparks", AnimationDirection.UP, AnimationEasing.DECEL_CUBIC),
        Triple("Orbital Dust", AnimationDirection.CLOCKWISE, AnimationEasing.LINEAR),
        Triple("Comet Trail", AnimationDirection.LEFT, AnimationEasing.EASE_OUT),
        Triple("Ring Dust Bloom", AnimationDirection.CENTER, AnimationEasing.EASE_OUT),
        Triple("Glow Embers", AnimationDirection.UP, AnimationEasing.EASE_IN_OUT),
        Triple("Pixel Scatter", AnimationDirection.RIGHT, AnimationEasing.SPRING_SNAPPY),
        Triple("Nova Flash", AnimationDirection.CENTER, AnimationEasing.OVERSHOOT),
        Triple("Snowfall Mist", AnimationDirection.DOWN, AnimationEasing.LINEAR),
        Triple("Prism Motes", AnimationDirection.TOP_LEFT, AnimationEasing.EASE_OUT),
        Triple("Gold Glint Burst", AnimationDirection.CENTER, AnimationEasing.BOUNCE),
        Triple("Pulse Shards", AnimationDirection.LEFT, AnimationEasing.SPRING_SNAPPY),
        Triple("Constellation Dot", AnimationDirection.CENTER, AnimationEasing.EASE_IN_OUT),
        Triple("Photon Ring", AnimationDirection.BOTTOM_RIGHT, AnimationEasing.DECEL_CUBIC)
      ),
      baseDuration = 940, baseScaleStart = 0.94f, startAlpha = 0.78f
    )

    // 25. Motion Blur (18)
    addSeries(
      AnimationCategory.MOTION_BLUR, AnimationMotionKernel.MOTION_BLUR_STREAK,
      listOf(
        Triple("Whip Pan Left", AnimationDirection.LEFT, AnimationEasing.SPRING_SNAPPY),
        Triple("Whip Pan Right", AnimationDirection.RIGHT, AnimationEasing.SPRING_SNAPPY),
        Triple("Speed Streak Up", AnimationDirection.UP, AnimationEasing.DECEL_CUBIC),
        Triple("Speed Streak Down", AnimationDirection.DOWN, AnimationEasing.DECEL_CUBIC),
        Triple("Dash Blur In", AnimationDirection.RIGHT, AnimationEasing.OVERSHOOT),
        Triple("Flash Cut Left", AnimationDirection.LEFT, AnimationEasing.EASE_OUT),
        Triple("Hyper Snap Zoom", AnimationDirection.CENTER, AnimationEasing.SPRING_SNAPPY),
        Triple("Velocity Slide", AnimationDirection.LEFT, AnimationEasing.EASE_IN_OUT),
        Triple("Drift Blur Entry", AnimationDirection.RIGHT, AnimationEasing.EASE_OUT),
        Triple("Rocket Streak", AnimationDirection.UP, AnimationEasing.EASE_IN),
        Triple("Bullet Drop Blur", AnimationDirection.DOWN, AnimationEasing.EASE_IN),
        Triple("Diagonal Streak NE", AnimationDirection.TOP_LEFT, AnimationEasing.DECEL_CUBIC),
        Triple("Diagonal Streak SE", AnimationDirection.BOTTOM_RIGHT, AnimationEasing.DECEL_CUBIC),
        Triple("Swoosh Blur Fast", AnimationDirection.LEFT, AnimationEasing.LINEAR),
        Triple("Afterimage Slide", AnimationDirection.RIGHT, AnimationEasing.EASE_OUT),
        Triple("Shutter Drag", AnimationDirection.UP, AnimationEasing.EASE_IN_OUT),
        Triple("Jet Stream In", AnimationDirection.RIGHT, AnimationEasing.SPRING_SNAPPY),
        Triple("Impact Streak", AnimationDirection.DOWN, AnimationEasing.BOUNCE)
      ),
      baseDuration = 390, baseScaleStart = 0.92f, baseBlur = 12f, baseDist = 92f
    )

    // 26. Morph (18)
    addSeries(
      AnimationCategory.MORPH, AnimationMotionKernel.MORPH_CORNER,
      listOf(
        Triple("Circle To Card", AnimationDirection.CENTER, AnimationEasing.SPRING_SOFT),
        Triple("Pill To Full", AnimationDirection.UP, AnimationEasing.DECEL_CUBIC),
        Triple("Square To Capsule", AnimationDirection.CENTER, AnimationEasing.EASE_IN_OUT),
        Triple("Droplet Expand", AnimationDirection.DOWN, AnimationEasing.OVERSHOOT),
        Triple("Island Unfold", AnimationDirection.UP, AnimationEasing.SPRING_SNAPPY),
        Triple("Badge To Banner", AnimationDirection.RIGHT, AnimationEasing.DECEL_CUBIC),
        Triple("Sharp To Soft", AnimationDirection.CENTER, AnimationEasing.EASE_OUT),
        Triple("Elastic Corner", AnimationDirection.CENTER, AnimationEasing.ELASTIC),
        Triple("Bubble Expand", AnimationDirection.CENTER, AnimationEasing.BOUNCE),
        Triple("Horizon Pill", AnimationDirection.LEFT, AnimationEasing.EASE_IN_OUT),
        Triple("Vertical Sheet", AnimationDirection.UP, AnimationEasing.EASE_OUT),
        Triple("Gem Facet Morph", AnimationDirection.CENTER, AnimationEasing.SPRING_SNAPPY),
        Triple("Orb Collapse In", AnimationDirection.DOWN, AnimationEasing.DECEL_CUBIC),
        Triple("Frame Expand Out", AnimationDirection.CENTER, AnimationEasing.OVERSHOOT),
        Triple("Liquid Pill", AnimationDirection.RIGHT, AnimationEasing.SPRING_SOFT),
        Triple("Fold Corner", AnimationDirection.TOP_LEFT, AnimationEasing.EASE_IN_OUT),
        Triple("Stretch Pill", AnimationDirection.LEFT, AnimationEasing.SPRING_SNAPPY),
        Triple("AMOLED Shape Shift", AnimationDirection.CENTER, AnimationEasing.EASE_IN_OUT)
      ),
      baseDuration = 580, baseScaleStart = 0.72f, baseDist = 18f
    )

    // 27. Transition (18)
    addSeries(
      AnimationCategory.TRANSITION, AnimationMotionKernel.SLIDE_FADE,
      listOf(
        Triple("Crossfade Smooth", AnimationDirection.CENTER, AnimationEasing.EASE_IN_OUT),
        Triple("Material Shared X", AnimationDirection.RIGHT, AnimationEasing.DECEL_CUBIC),
        Triple("Material Shared Y", AnimationDirection.UP, AnimationEasing.DECEL_CUBIC),
        Triple("Material Shared Z", AnimationDirection.CENTER, AnimationEasing.SPRING_SOFT),
        Triple("Push Left Replace", AnimationDirection.LEFT, AnimationEasing.EASE_OUT),
        Triple("Push Right Replace", AnimationDirection.RIGHT, AnimationEasing.EASE_OUT),
        Triple("Cover Lift Up", AnimationDirection.UP, AnimationEasing.SPRING_SNAPPY),
        Triple("Uncover Drop Down", AnimationDirection.DOWN, AnimationEasing.EASE_OUT),
        Triple("Sheet Rise Overlay", AnimationDirection.UP, AnimationEasing.DECEL_CUBIC),
        Triple("Drawer Slide In", AnimationDirection.LEFT, AnimationEasing.EASE_OUT),
        Triple("Card Stack Push", AnimationDirection.BOTTOM_RIGHT, AnimationEasing.SPRING_SOFT),
        Triple("Split Reveal", AnimationDirection.CENTER, AnimationEasing.OVERSHOOT),
        Triple("Quick Swap Fade", AnimationDirection.CENTER, AnimationEasing.LINEAR),
        Triple("Snap Deck Cut", AnimationDirection.RIGHT, AnimationEasing.SPRING_SNAPPY),
        Triple("Smooth Pan Switch", AnimationDirection.LEFT, AnimationEasing.EASE_IN_OUT),
        Triple("Scale Through", AnimationDirection.CENTER, AnimationEasing.DECEL_CUBIC),
        Triple("Focus Switch", AnimationDirection.TOP_LEFT, AnimationEasing.EASE_OUT),
        Triple("Soft Curtains", AnimationDirection.DOWN, AnimationEasing.EASE_IN_OUT)
      ),
      baseDuration = 360, baseScaleStart = 0.94f, baseDist = 54f
    )

    // 28. Text (18)
    addSeries(
      AnimationCategory.TEXT, AnimationMotionKernel.TEXT_TRACKING,
      listOf(
        Triple("Typewriter Glide", AnimationDirection.LEFT, AnimationEasing.LINEAR),
        Triple("Letter Bloom Up", AnimationDirection.UP, AnimationEasing.EASE_OUT),
        Triple("Tracking Expand", AnimationDirection.CENTER, AnimationEasing.DECEL_CUBIC),
        Triple("Headline Drop", AnimationDirection.DOWN, AnimationEasing.SPRING_SNAPPY),
        Triple("Caller Name Fade", AnimationDirection.CENTER, AnimationEasing.EASE_IN_OUT),
        Triple("Neon Lyric Lift", AnimationDirection.UP, AnimationEasing.OVERSHOOT),
        Triple("Kinetic Pop Text", AnimationDirection.CENTER, AnimationEasing.BOUNCE),
        Triple("Soft Whisper Type", AnimationDirection.RIGHT, AnimationEasing.SPRING_SOFT),
        Triple("Focus Title Pull", AnimationDirection.CENTER, AnimationEasing.DECEL_CUBIC),
        Triple("Crisp Timer Flip", AnimationDirection.UP, AnimationEasing.SPRING_SNAPPY),
        Triple("Subtitle Drift L", AnimationDirection.LEFT, AnimationEasing.EASE_OUT),
        Triple("Subtitle Drift R", AnimationDirection.RIGHT, AnimationEasing.EASE_OUT),
        Triple("Hero Name Zoom", AnimationDirection.CENTER, AnimationEasing.OVERSHOOT),
        Triple("Elastic Baseline", AnimationDirection.DOWN, AnimationEasing.ELASTIC),
        Triple("Shutter Title", AnimationDirection.UP, AnimationEasing.EASE_IN_OUT),
        Triple("Slide Digit Up", AnimationDirection.UP, AnimationEasing.DECEL_CUBIC),
        Triple("Echo Name Fade", AnimationDirection.CENTER, AnimationEasing.EASE_OUT),
        Triple("Bold Impact Text", AnimationDirection.CENTER, AnimationEasing.SPRING_SNAPPY)
      ),
      baseDuration = 480, baseScaleStart = 0.90f, baseDist = 26f
    )

    // 29. Icon (18)
    addSeries(
      AnimationCategory.ICON, AnimationMotionKernel.ICON_PULSE,
      listOf(
        Triple("Icon Bounce Tap", AnimationDirection.UP, AnimationEasing.BOUNCE),
        Triple("Ring Bell Jiggle", AnimationDirection.CLOCKWISE, AnimationEasing.ELASTIC),
        Triple("Handset Shake", AnimationDirection.LEFT, AnimationEasing.BOUNCE),
        Triple("Badge Pop Spin", AnimationDirection.CLOCKWISE, AnimationEasing.OVERSHOOT),
        Triple("Ripple Ring Icon", AnimationDirection.CENTER, AnimationEasing.EASE_OUT),
        Triple("Neon Icon Glow", AnimationDirection.CENTER, AnimationEasing.EASE_IN_OUT),
        Triple("Heartbeat Icon", AnimationDirection.CENTER, AnimationEasing.SPRING_SNAPPY),
        Triple("Checkmark Snap", AnimationDirection.UP, AnimationEasing.OVERSHOOT),
        Triple("Nav Icon Lift", AnimationDirection.UP, AnimationEasing.SPRING_SOFT),
        Triple("Keypad Press Dip", AnimationDirection.DOWN, AnimationEasing.SPRING_SNAPPY),
        Triple("Star Sparkle Pop", AnimationDirection.CENTER, AnimationEasing.BOUNCE),
        Triple("Shield Pulse", AnimationDirection.CENTER, AnimationEasing.EASE_IN_OUT),
        Triple("Mic Level Throb", AnimationDirection.UP, AnimationEasing.EASE_OUT),
        Triple("Speaker Wave", AnimationDirection.RIGHT, AnimationEasing.EASE_IN_OUT),
        Triple("Bluetooth Blink", AnimationDirection.CENTER, AnimationEasing.LINEAR),
        Triple("Lock Jiggle", AnimationDirection.RIGHT, AnimationEasing.BOUNCE),
        Triple("Orbit Badge Spin", AnimationDirection.COUNTER_CLOCKWISE, AnimationEasing.DECEL_CUBIC),
        Triple("Quick Wiggle", AnimationDirection.LEFT, AnimationEasing.ELASTIC)
      ),
      baseDuration = 520, baseScaleStart = 0.80f, baseRot = 18f, baseDist = 14f, startAlpha = 0.9f
    )

    // 30. Advanced Combo (18)
    addSeries(
      AnimationCategory.ADVANCED_COMBO, AnimationMotionKernel.COMBO_CINEMA,
      listOf(
        Triple("Cinema Entrance Pro", AnimationDirection.UP, AnimationEasing.OVERSHOOT),
        Triple("Glass Train Sweep", AnimationDirection.LEFT, AnimationEasing.DECEL_CUBIC),
        Triple("3D Blur Flip", AnimationDirection.RIGHT, AnimationEasing.EASE_OUT),
        Triple("Liquid Iris Bloom", AnimationDirection.CENTER, AnimationEasing.SPRING_SOFT),
        Triple("Sparkle Pendulum", AnimationDirection.CLOCKWISE, AnimationEasing.ELASTIC),
        Triple("Hyper Motion Wipe", AnimationDirection.RIGHT, AnimationEasing.SPRING_SNAPPY),
        Triple("Holo Drop Bounce", AnimationDirection.DOWN, AnimationEasing.BOUNCE),
        Triple("AMOLED Aura Rise", AnimationDirection.UP, AnimationEasing.EASE_IN_OUT),
        Triple("Prism Vortex In", AnimationDirection.COUNTER_CLOCKWISE, AnimationEasing.OVERSHOOT),
        Triple("Gravity Whip 3D", AnimationDirection.LEFT, AnimationEasing.BOUNCE),
        Triple("Silk Morph Shimmer", AnimationDirection.CENTER, AnimationEasing.SPRING_SOFT),
        Triple("Turbo Train Combo", AnimationDirection.RIGHT, AnimationEasing.SPRING_SNAPPY),
        Triple("Orbital Glow Spin", AnimationDirection.CLOCKWISE, AnimationEasing.DECEL_CUBIC),
        Triple("Sonic Boom Pop", AnimationDirection.CENTER, AnimationEasing.ELASTIC),
        Triple("Velvet Eclipse", AnimationDirection.TOP_LEFT, AnimationEasing.EASE_IN_OUT),
        Triple("Neon Cascade", AnimationDirection.DOWN, AnimationEasing.OVERSHOOT),
        Triple("Phantom Drift Pro", AnimationDirection.BOTTOM_RIGHT, AnimationEasing.EASE_OUT),
        Triple("Master Finale FX", AnimationDirection.CENTER, AnimationEasing.SPRING_SNAPPY)
      ),
      baseDuration = 820, baseScaleStart = 0.72f, baseRot = 36f, baseRotX = 24f, baseRotY = 30f, baseBlur = 10f, baseDist = 64f, baseBounce = 0.65f
    )

    return out
  }
}

object AnimationPresetSerializer {
  fun toJson(preset: AnimationPreset): JSONObject = JSONObject().apply {
    put("id", preset.id)
    put("name", preset.name)
    put("category", preset.category.name)
    put("kernel", preset.kernel.name)
    put("direction", preset.direction.name)
    put("easing", preset.easing.name)
    put("durationMs", preset.durationMs)
    put("delayMs", preset.delayMs)
    put("speed", preset.speed.toDouble())
    put("intensity", preset.intensity.toDouble())
    put("startScale", preset.startScale.toDouble())
    put("endScale", preset.endScale.toDouble())
    put("rotationDeg", preset.rotationDeg.toDouble())
    put("rotation3DXDeg", preset.rotation3DXDeg.toDouble())
    put("rotation3DYDeg", preset.rotation3DYDeg.toDouble())
    put("skewXDeg", preset.skewXDeg.toDouble())
    put("distanceDp", preset.distanceDp.toDouble())
    put("blurDp", preset.blurDp.toDouble())
    put("bounceStrength", preset.bounceStrength.toDouble())
    put("springDamping", preset.springDamping.toDouble())
    put("startAlpha", preset.startAlpha.toDouble())
    put("endAlpha", preset.endAlpha.toDouble())
    put("startCornerDp", preset.startCornerDp.toDouble())
    put("endCornerDp", preset.endCornerDp.toDouble())
    put("repeatCount", preset.repeatCount)
    put("repeatMode", preset.repeatMode.name)
    put("accentColor", ThemeJsonSerializer.argbToHex(preset.accentColorArgb))
    put("isCustom", preset.isCustom)
    put("description", preset.description)
  }

  fun fromJson(obj: JSONObject): AnimationPreset? = runCatching {
    val category = runCatching { AnimationCategory.valueOf(obj.optString("category")) }
      .getOrDefault(AnimationCategory.COMBO)
    val kernel = runCatching { AnimationMotionKernel.valueOf(obj.optString("kernel")) }
      .getOrDefault(AnimationMotionKernel.COMBO_CINEMA)
    val direction = runCatching { AnimationDirection.valueOf(obj.optString("direction")) }
      .getOrDefault(AnimationDirection.CENTER)
    val easing = runCatching { AnimationEasing.valueOf(obj.optString("easing")) }
      .getOrDefault(AnimationEasing.EASE_OUT)
    val repeatMode = runCatching { AnimationRepeatModeOption.valueOf(obj.optString("repeatMode")) }
      .getOrDefault(AnimationRepeatModeOption.RESTART)
    AnimationPreset(
      id = obj.optString("id", "custom_${System.currentTimeMillis()}"),
      name = obj.optString("name", "Imported Animation"),
      category = category,
      kernel = kernel,
      direction = direction,
      easing = easing,
      durationMs = obj.optInt("durationMs", 520),
      delayMs = obj.optInt("delayMs", 0),
      speed = obj.optDouble("speed", 1.0).toFloat(),
      intensity = obj.optDouble("intensity", 0.75).toFloat(),
      startScale = obj.optDouble("startScale", 0.85).toFloat(),
      endScale = obj.optDouble("endScale", 1.0).toFloat(),
      rotationDeg = obj.optDouble("rotationDeg", 0.0).toFloat(),
      rotation3DXDeg = obj.optDouble("rotation3DXDeg", 0.0).toFloat(),
      rotation3DYDeg = obj.optDouble("rotation3DYDeg", 0.0).toFloat(),
      skewXDeg = obj.optDouble("skewXDeg", 0.0).toFloat(),
      distanceDp = obj.optDouble("distanceDp", 42.0).toFloat(),
      blurDp = obj.optDouble("blurDp", 0.0).toFloat(),
      bounceStrength = obj.optDouble("bounceStrength", 0.4).toFloat(),
      springDamping = obj.optDouble("springDamping", 0.65).toFloat(),
      startAlpha = obj.optDouble("startAlpha", 0.0).toFloat(),
      endAlpha = obj.optDouble("endAlpha", 1.0).toFloat(),
      startCornerDp = obj.optDouble("startCornerDp", 28.0).toFloat(),
      endCornerDp = obj.optDouble("endCornerDp", 16.0).toFloat(),
      repeatCount = obj.optInt("repeatCount", 1),
      repeatMode = repeatMode,
      accentColorArgb = ThemeJsonSerializer.parseHexColor(obj.optString("accentColor", ""), 0xFF64D2FFL),
      isCustom = obj.optBoolean("isCustom", true),
      description = obj.optString("description", "Custom animation preset")
    ).sanitized()
  }.getOrNull()

  fun listToJson(list: List<AnimationPreset>): String {
    val arr = JSONArray()
    list.forEach { arr.put(toJson(it)) }
    return arr.toString(2)
  }

  fun listFromJson(raw: String): Result<List<AnimationPreset>> = runCatching {
    val trimmed = raw.trim()
    val arr = if (trimmed.startsWith("[")) JSONArray(trimmed) else JSONArray().put(JSONObject(trimmed))
    buildList {
      for (i in 0 until arr.length()) {
        val item = arr.optJSONObject(i) ?: continue
        fromJson(item)?.let { add(it) }
      }
    }
  }
}
