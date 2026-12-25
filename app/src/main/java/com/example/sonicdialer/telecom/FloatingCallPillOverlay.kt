package com.example.sonicdialer.telecom

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.provider.Settings
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.example.R
import com.example.sonicdialer.sonicdialer.ui.call.InCallActivity
import com.example.sonicdialer.util.PhoneNumberUtils
import kotlin.math.abs
import kotlin.math.hypot

object DustbinHitboxMath {
  fun isOverDustbin(
    pillCenterX: Float,
    pillCenterY: Float,
    dustbinCenterX: Float,
    dustbinCenterY: Float,
    radiusPx: Float
  ): Boolean {
    if (radiusPx <= 0f) return false
    return hypot(pillCenterX - dustbinCenterX, pillCenterY - dustbinCenterY) <= radiusPx
  }

  fun isOverDustbin(
    pillCenterX: Float,
    pillCenterY: Float,
    screenWidthPx: Int,
    screenHeightPx: Int
  ): Boolean {
    if (screenWidthPx <= 0 || screenHeightPx <= 0) return false
    val dustbinX = screenWidthPx * 0.5f
    val dustbinY = screenHeightPx * 0.86f
    val radius = (screenWidthPx * 0.22f).coerceAtLeast(140f)
    return isOverDustbin(pillCenterX, pillCenterY, dustbinX, dustbinY, radius)
  }
}

/**
 * Lightweight native WindowManager Dynamic Island-style call pill (<1 MB RAM).
 * Dynamically reflects active SonicThemeConfig colors, corner radius, and transparency.
 */
class FloatingCallPillOverlay(
  private val context: Context,
  private val onAnswer: () -> Unit,
  private val onDecline: () -> Unit,
  private val onToggleMute: () -> Unit,
  private val onToggleSpeaker: () -> Unit,
  private val onEndCall: () -> Unit,
  private val onExpandedChanged: (Boolean) -> Unit = {},
  private val onDismissToDustbin: () -> Unit = {}
) {
  private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
  private var containerView: LinearLayout? = null
  private var phoneIconView: ImageView? = null
  private var titleView: TextView? = null
  private var timerView: TextView? = null
  private var statusDot: View? = null
  private var incomingActionsRow: LinearLayout? = null
  private var answerPillView: TextView? = null
  private var declinePillView: TextView? = null
  private var endBtn: TextView? = null
  private var expandedActionsRow: LinearLayout? = null
  private var muteActionBtn: TextView? = null
  private var speakerActionBtn: TextView? = null
  private var fullScreenActionBtn: TextView? = null
  private var layoutParams: WindowManager.LayoutParams? = null
  private var dustbinView: TextView? = null
  private var dustbinLayoutParams: WindowManager.LayoutParams? = null

  private var isExpanded: Boolean = false
  private var currentIsRinging: Boolean = false
  private var currentDeclineColorInt: Int = Color.parseColor("#D32F2F")
  private var isDismissing: Boolean = false
  private var widthAnimator: ValueAnimator? = null
  private var dotPulseAnimator: ObjectAnimator? = null

  fun update(
    shouldShow: Boolean,
    isRinging: Boolean,
    callerLabel: String,
    statusOrDuration: String,
    isMuted: Boolean,
    isSpeakerOn: Boolean,
    desiredExpanded: Boolean = isExpanded,
    pillBgArgb: Long = 0xFF0A0C0EL,
    pillAccentArgb: Long = 0xFF00C853L,
    declineColorArgb: Long = 0xFFD32F2FL,
    cornerRadiusDp: Int = 28,
    alpha: Float = 0.96f
  ) {
    if (!shouldShow || !Settings.canDrawOverlays(context) || windowManager == null) {
      dismiss()
      return
    }

    if (containerView == null) {
      attachOverlay()
    } else if (isDismissing) {
      // A new call arrived while the island was collapsing: cancel the exit
      // and spring back to full size instead of removing the view.
      isDismissing = false
      containerView?.animate()?.cancel()
      containerView?.apply {
        this.alpha = 1f
        scaleX = 1f
        scaleY = 1f
        translationY = 0f
      }
    }

    val targetExpanded = if (isRinging) false else desiredExpanded
    if (currentIsRinging != isRinging || isExpanded != targetExpanded) {
      currentIsRinging = isRinging
      isExpanded = targetExpanded
      updateWidthForMode(isRinging)
    }

    val density = context.resources.displayMetrics.density
    val accentColorInt = pillAccentArgb.toInt()
    val declineColorInt = declineColorArgb.toInt()
    currentDeclineColorInt = declineColorInt
    val bgWithAlpha = applyAlpha(pillBgArgb.toInt(), alpha)
    val borderWithAlpha = applyAlpha(Color.WHITE, 0.30f)

    containerView?.background = GradientDrawable(
      GradientDrawable.Orientation.TOP_BOTTOM,
      intArrayOf(
        applyAlpha(blendWithWhite(pillBgArgb.toInt(), 0.16f), alpha),
        bgWithAlpha,
        applyAlpha(blendWithBlack(pillBgArgb.toInt(), 0.22f), alpha)
      )
    ).apply {
      cornerRadius = cornerRadiusDp.coerceIn(12, 36) * density
      setStroke((1.2f * density).toInt().coerceAtLeast(1), borderWithAlpha)
    }
    phoneIconView?.setColorFilter(accentColorInt)
    phoneIconView?.background = GradientDrawable(
      GradientDrawable.Orientation.TOP_BOTTOM,
      intArrayOf(
        applyAlpha(Color.WHITE, 0.26f),
        applyAlpha(accentColorInt, 0.20f),
        applyAlpha(accentColorInt, 0.08f)
      )
    ).apply {
      shape = GradientDrawable.OVAL
      setStroke((1f * density).toInt().coerceAtLeast(1), applyAlpha(Color.WHITE, 0.35f))
    }

    titleView?.text = if (!isRinging && isMuted) "$callerLabel • Muted" else callerLabel
    timerView?.text = statusOrDuration
    timerView?.setTextColor(if (isRinging) Color.parseColor("#B0BEC5") else accentColorInt)

    (statusDot?.background as? GradientDrawable)?.setColor(
      if (isRinging) Color.parseColor("#FFB300") else accentColorInt
    )

    answerPillView?.background = premiumButtonGradient(accentColorInt, density)
    declinePillView?.background = premiumButtonGradient(declineColorInt, density)
    endBtn?.background = premiumButtonGradient(declineColorInt, density)
    fullScreenActionBtn?.setTextColor(accentColorInt)

    incomingActionsRow?.visibility = if (isRinging) View.VISIBLE else View.GONE
    endBtn?.visibility = if (isRinging) View.GONE else View.VISIBLE
    expandedActionsRow?.visibility = if (!isRinging && isExpanded) View.VISIBLE else View.GONE

    muteActionBtn?.apply {
      text = if (isMuted) "Unmute" else "Mute"
      (background as? GradientDrawable)?.setColor(
        if (isMuted) Color.WHITE else Color.parseColor("#1D2025")
      )
      setTextColor(if (isMuted) Color.BLACK else Color.WHITE)
    }

    speakerActionBtn?.apply {
      text = if (isSpeakerOn) "Speaker On" else "Speaker"
      (background as? GradientDrawable)?.setColor(
        if (isSpeakerOn) Color.WHITE else Color.parseColor("#1D2025")
      )
      setTextColor(if (isSpeakerOn) Color.BLACK else Color.WHITE)
    }

    if (isRinging) startDotPulse() else stopDotPulse()
  }

  private fun premiumButtonGradient(baseColorInt: Int, density: Float): GradientDrawable {
    return GradientDrawable(
      GradientDrawable.Orientation.TOP_BOTTOM,
      intArrayOf(
        blendWithWhite(baseColorInt, 0.38f),
        baseColorInt,
        blendWithBlack(baseColorInt, 0.16f)
      )
    ).apply {
      cornerRadius = 18f * density
      setStroke((1f * density).toInt().coerceAtLeast(1), applyAlpha(Color.WHITE, 0.45f))
    }
  }

  private fun blendWithWhite(colorInt: Int, fraction: Float): Int {
    val f = fraction.coerceIn(0f, 1f)
    val r = (Color.red(colorInt) + (255 - Color.red(colorInt)) * f).toInt()
    val g = (Color.green(colorInt) + (255 - Color.green(colorInt)) * f).toInt()
    val b = (Color.blue(colorInt) + (255 - Color.blue(colorInt)) * f).toInt()
    return Color.argb(Color.alpha(colorInt), r, g, b)
  }

  private fun blendWithBlack(colorInt: Int, fraction: Float): Int {
    val f = 1f - fraction.coerceIn(0f, 1f)
    return Color.argb(
      Color.alpha(colorInt),
      (Color.red(colorInt) * f).toInt(),
      (Color.green(colorInt) * f).toInt(),
      (Color.blue(colorInt) * f).toInt()
    )
  }

  private fun startDotPulse() {
    val dot = statusDot ?: return
    if (dotPulseAnimator?.isRunning == true) return
    dotPulseAnimator = ObjectAnimator.ofFloat(dot, View.SCALE_X, 1f, 1.65f).apply {
      duration = 620
      repeatMode = ValueAnimator.REVERSE
      repeatCount = ValueAnimator.INFINITE
      interpolator = DecelerateInterpolator()
      addUpdateListener { dot.scaleY = dot.scaleX }
      start()
    }
  }

  private fun stopDotPulse() {
    dotPulseAnimator?.cancel()
    dotPulseAnimator = null
    statusDot?.apply {
      scaleX = 1f
      scaleY = 1f
    }
  }

  /** Liquid press squash for the small pill buttons. */
  @SuppressLint("ClickableViewAccessibility")
  private fun addPressFeedback(view: View) {
    view.setOnTouchListener { v, event ->
      when (event.actionMasked) {
        MotionEvent.ACTION_DOWN -> v.animate()
          .scaleX(0.88f).scaleY(0.88f)
          .setDuration(90)
          .setInterpolator(DecelerateInterpolator())
          .start()
        MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> v.animate()
          .scaleX(1f).scaleY(1f)
          .setDuration(260)
          .setInterpolator(OvershootInterpolator(2.2f))
          .start()
      }
      false
    }
  }

  /**
   * Premium call-cut exit: the island collapses back into a small capsule
   * (shrink + fade + rise) before the window is removed, mirroring its
   * arrival. If a new call shows up mid-collapse, [update] cancels this.
   */
  fun dismiss() {
    hideDustbin()
    stopDotPulse()
    val view = containerView ?: return
    if (isDismissing) return
    isDismissing = true
    isExpanded = false
    currentIsRinging = false
    val density = context.resources.displayMetrics.density
    view.pivotX = view.width / 2f
    view.pivotY = 0f
    view.animate()
      .alpha(0f)
      .scaleX(0.62f)
      .scaleY(0.48f)
      .translationY(-30f * density)
      .setDuration(340)
      .setInterpolator(AccelerateInterpolator(1.15f))
      .withEndAction {
        if (containerView === view && isDismissing) {
          clearOverlayRefs()
          runCatching { windowManager?.removeViewImmediate(view) }
        }
      }
      .start()
  }

  private fun clearOverlayRefs() {
    isDismissing = false
    widthAnimator?.cancel()
    widthAnimator = null
    containerView = null
    phoneIconView = null
    titleView = null
    timerView = null
    statusDot = null
    incomingActionsRow = null
    answerPillView = null
    declinePillView = null
    endBtn = null
    expandedActionsRow = null
    muteActionBtn = null
    speakerActionBtn = null
    fullScreenActionBtn = null
    layoutParams = null
  }

  private fun applyAlpha(colorInt: Int, alpha: Float): Int {
    val a = (alpha.coerceIn(0.4f, 1.0f) * 255).toInt().coerceIn(0, 255)
    return (colorInt and 0x00FFFFFF) or (a shl 24)
  }

  private fun updateWidthForMode(isRinging: Boolean) {
    val wm = windowManager ?: return
    val view = containerView ?: return
    val params = layoutParams ?: return
    val density = context.resources.displayMetrics.density
    val targetWidth = ((if (isRinging || isExpanded) 330 else 284) * density).toInt()
    if (params.width == targetWidth) return
    widthAnimator?.cancel()
    // Liquid width morph with a gentle overshoot, like the island stretching.
    widthAnimator = ValueAnimator.ofInt(params.width, targetWidth).apply {
      duration = 430
      interpolator = OvershootInterpolator(0.9f)
      addUpdateListener { animator ->
        params.width = animator.animatedValue as Int
        if (containerView === view) {
          runCatching { wm.updateViewLayout(view, params) }
        }
      }
      start()
    }
  }

  @SuppressLint("ClickableViewAccessibility")
  private fun attachOverlay() {
    val wm = windowManager ?: return
    val density = context.resources.displayMetrics.density
    fun dp(v: Int): Int = (v * density).toInt()

    val root = LinearLayout(context).apply {
      orientation = LinearLayout.VERTICAL
      setPadding(dp(12), dp(8), dp(10), dp(8))
      elevation = dp(12).toFloat()
      background = GradientDrawable().apply {
        setColor(Color.parseColor("#F507090B"))
        cornerRadius = dp(26).toFloat()
        setStroke(dp(1), Color.parseColor("#4400C853"))
      }
    }

    val headerRow = LinearLayout(context).apply {
      orientation = LinearLayout.HORIZONTAL
      gravity = Gravity.CENTER_VERTICAL
      layoutParams = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
      )
    }

    val dot = View(context).apply {
      layoutParams = LinearLayout.LayoutParams(dp(9), dp(9)).apply {
        marginEnd = dp(8)
      }
      background = GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setColor(Color.parseColor("#00E676"))
      }
    }
    statusDot = dot
    headerRow.addView(dot)

    val phoneIcon = ImageView(context).apply {
      layoutParams = LinearLayout.LayoutParams(dp(30), dp(30)).apply {
        marginEnd = dp(9)
      }
      setPadding(dp(7), dp(7), dp(7), dp(7))
      setImageResource(R.drawable.ic_call_handset)
      setColorFilter(Color.parseColor("#00E676"))
      contentDescription = "Call indicator"
    }
    phoneIconView = phoneIcon
    headerRow.addView(phoneIcon)

    val textCol = LinearLayout(context).apply {
      orientation = LinearLayout.VERTICAL
      layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
    }
    val nameTv = TextView(context).apply {
      setTextColor(Color.WHITE)
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f)
      typeface = Typeface.DEFAULT_BOLD
      maxLines = 1
      ellipsize = TextUtils.TruncateAt.END
    }
    val timeTv = TextView(context).apply {
      setTextColor(Color.parseColor("#00E676"))
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
      typeface = Typeface.MONOSPACE
      maxLines = 1
    }
    textCol.addView(nameTv)
    textCol.addView(timeTv)
    headerRow.addView(textCol)

    val incomingRow = LinearLayout(context).apply {
      orientation = LinearLayout.HORIZONTAL
      gravity = Gravity.CENTER_VERTICAL
      visibility = View.GONE
    }
    val declinePill = TextView(context).apply {
      text = "Decline"
      setTextColor(Color.WHITE)
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
      typeface = Typeface.DEFAULT_BOLD
      gravity = Gravity.CENTER
      setPadding(dp(11), dp(8), dp(11), dp(8))
      layoutParams = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.WRAP_CONTENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
      ).apply { marginStart = dp(8) }
      background = GradientDrawable().apply {
        setColor(Color.parseColor("#D32F2F"))
        cornerRadius = dp(18).toFloat()
      }
      contentDescription = "Decline Call"
      setOnClickListener { onDecline() }
    }
    val answerPill = TextView(context).apply {
      text = "Answer"
      setTextColor(Color.BLACK)
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
      typeface = Typeface.DEFAULT_BOLD
      gravity = Gravity.CENTER
      setPadding(dp(11), dp(8), dp(11), dp(8))
      layoutParams = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.WRAP_CONTENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
      ).apply { marginStart = dp(6) }
      background = GradientDrawable().apply {
        setColor(Color.parseColor("#00C853"))
        cornerRadius = dp(18).toFloat()
      }
      contentDescription = "Answer Call"
      setOnClickListener { onAnswer() }
    }
    addPressFeedback(declinePill)
    addPressFeedback(answerPill)
    declinePillView = declinePill
    answerPillView = answerPill
    incomingRow.addView(declinePill)
    incomingRow.addView(answerPill)
    incomingActionsRow = incomingRow
    headerRow.addView(incomingRow)

    val quickEndBtn = TextView(context).apply {
      text = "End"
      setTextColor(Color.WHITE)
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
      typeface = Typeface.DEFAULT_BOLD
      gravity = Gravity.CENTER
      setPadding(dp(12), dp(8), dp(12), dp(8))
      layoutParams = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.WRAP_CONTENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
      ).apply { marginStart = dp(8) }
      background = GradientDrawable().apply {
        setColor(Color.parseColor("#D32F2F"))
        cornerRadius = dp(18).toFloat()
      }
      contentDescription = "End Call"
      setOnClickListener { onEndCall() }
    }
    addPressFeedback(quickEndBtn)
    endBtn = quickEndBtn
    headerRow.addView(quickEndBtn)
    root.addView(headerRow)

    val expandedRow = LinearLayout(context).apply {
      orientation = LinearLayout.HORIZONTAL
      gravity = Gravity.CENTER
      visibility = View.GONE
      layoutParams = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
      ).apply { topMargin = dp(10) }
    }

    fun makeActionChip(label: String, bgHex: String, textColor: Int, onClick: () -> Unit): TextView {
      return TextView(context).apply {
        text = label
        setTextColor(textColor)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
        typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
        setPadding(dp(10), dp(8), dp(10), dp(8))
        layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
          marginStart = dp(3)
          marginEnd = dp(3)
        }
        background = GradientDrawable().apply {
          setColor(Color.parseColor(bgHex))
          cornerRadius = dp(16).toFloat()
        }
        setOnClickListener { onClick() }
      }.also { addPressFeedback(it) }
    }

    val muteBtn = makeActionChip("Mute", "#1D2025", Color.WHITE) { onToggleMute() }
    val speakerBtn = makeActionChip("Speaker", "#1D2025", Color.WHITE) { onToggleSpeaker() }
    val fullScreenBtn = makeActionChip("Full Screen", "#1D2025", Color.parseColor("#00E676")) {
      openInCallActivity()
    }
    expandedRow.addView(muteBtn)
    expandedRow.addView(speakerBtn)
    expandedRow.addView(fullScreenBtn)
    muteActionBtn = muteBtn
    speakerActionBtn = speakerBtn
    fullScreenActionBtn = fullScreenBtn
    expandedActionsRow = expandedRow
    root.addView(expandedRow)

    val params = WindowManager.LayoutParams(
      dp(284),
      WindowManager.LayoutParams.WRAP_CONTENT,
      WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
      WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
      PixelFormat.TRANSLUCENT
    ).apply {
      gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
      y = dp(40)
    }

    var startX = 0
    var startY = 0
    var touchX = 0f
    var touchY = 0f
    var dragged = false
    var hoveredDustbin = false

    root.setOnTouchListener { _, event ->
      val dm = context.resources.displayMetrics
      val screenW = dm.widthPixels.toFloat()
      val screenH = dm.heightPixels.toFloat()
      val dustbinCenterX = screenW / 2f
      val dustbinCenterY = screenH - dp(72).toFloat()
      val hitRadius = dp(78).toFloat()

      when (event.actionMasked) {
        MotionEvent.ACTION_DOWN -> {
          startX = params.x
          startY = params.y
          touchX = event.rawX
          touchY = event.rawY
          dragged = false
          hoveredDustbin = false
          true
        }
        MotionEvent.ACTION_MOVE -> {
          val dx = (event.rawX - touchX).toInt()
          val dy = (event.rawY - touchY).toInt()
          if (abs(dx) > dp(6) || abs(dy) > dp(6)) {
            dragged = true
            params.x = startX + dx
            params.y = (startY + dy).coerceAtLeast(dp(16))
            runCatching { wm.updateViewLayout(root, params) }
            if (!currentIsRinging) {
              showDustbin()
              val over = DustbinHitboxMath.isOverDustbin(
                pillCenterX = event.rawX,
                pillCenterY = event.rawY,
                dustbinCenterX = dustbinCenterX,
                dustbinCenterY = dustbinCenterY,
                radiusPx = hitRadius
              )
              if (over != hoveredDustbin) {
                hoveredDustbin = over
                updateDustbinHighlight(over)
              }
            }
          }
          true
        }
        MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
          hideDustbin()
          if (dragged && hoveredDustbin && !currentIsRinging) {
            hoveredDustbin = false
            onDismissToDustbin()
            dismiss()
          } else if (!dragged && event.actionMasked == MotionEvent.ACTION_UP) {
            if (currentIsRinging) {
              openInCallActivity()
            } else {
              isExpanded = !isExpanded
              expandedActionsRow?.let { row ->
                if (isExpanded) {
                  row.visibility = View.VISIBLE
                  row.alpha = 0f
                  row.translationY = dp(10).toFloat()
                  row.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(320)
                    .setInterpolator(OvershootInterpolator(1.1f))
                    .start()
                } else {
                  row.animate()
                    .alpha(0f)
                    .translationY(dp(8).toFloat())
                    .setDuration(170)
                    .setInterpolator(AccelerateInterpolator())
                    .withEndAction {
                      if (!isExpanded) row.visibility = View.GONE
                      row.alpha = 1f
                      row.translationY = 0f
                    }
                    .start()
                }
              }
              updateWidthForMode(currentIsRinging)
              onExpandedChanged(isExpanded)
            }
          }
          true
        }
        else -> false
      }
    }

    runCatching {
      wm.addView(root, params)
      containerView = root
      titleView = nameTv
      timerView = timeTv
      layoutParams = params
      // Super-premium arrival: born as a tiny capsule at the top edge, then
      // springs open with a liquid overshoot.
      root.alpha = 0f
      root.scaleX = 0.58f
      root.scaleY = 0.44f
      root.translationY = -dp(34).toFloat()
      root.post {
        root.pivotX = root.width / 2f
        root.pivotY = 0f
        root.animate()
          .alpha(1f)
          .scaleX(1f)
          .scaleY(1f)
          .translationY(0f)
          .setDuration(560)
          .setInterpolator(OvershootInterpolator(1.25f))
          .start()
      }
    }
  }

  private fun showDustbin() {
    val wm = windowManager ?: return
    if (dustbinView != null) return
    val density = context.resources.displayMetrics.density
    fun dp(v: Int): Int = (v * density).toInt()

    val tv = TextView(context).apply {
      text = "✕  Hide Pill"
      setTextColor(Color.WHITE)
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
      typeface = Typeface.DEFAULT_BOLD
      gravity = Gravity.CENTER
      setPadding(dp(18), dp(12), dp(18), dp(12))
      background = GradientDrawable().apply {
        setColor(applyAlpha(Color.parseColor("#10141A"), 0.88f))
        cornerRadius = dp(28).toFloat()
        setStroke(dp(1), applyAlpha(Color.WHITE, 0.35f))
      }
    }
    val dParams = WindowManager.LayoutParams(
      WindowManager.LayoutParams.WRAP_CONTENT,
      WindowManager.LayoutParams.WRAP_CONTENT,
      WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
      WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
      PixelFormat.TRANSLUCENT
    ).apply {
      gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
      y = dp(48)
    }
    runCatching {
      wm.addView(tv, dParams)
      dustbinView = tv
      dustbinLayoutParams = dParams
      tv.alpha = 0f
      tv.scaleX = 0.7f
      tv.scaleY = 0.7f
      tv.translationY = dp(26).toFloat()
      tv.animate()
        .alpha(1f)
        .scaleX(1f)
        .scaleY(1f)
        .translationY(0f)
        .setDuration(380)
        .setInterpolator(OvershootInterpolator(1.4f))
        .start()
    }
  }

  private fun updateDustbinHighlight(highlighted: Boolean) {
    val tv = dustbinView ?: return
    val bg = tv.background as? GradientDrawable ?: return
    val density = context.resources.displayMetrics.density
    if (highlighted) {
      bg.setColor(applyAlpha(currentDeclineColorInt, 0.94f))
      bg.setStroke((2f * density).toInt().coerceAtLeast(2), Color.WHITE)
      tv.animate().scaleX(1.12f).scaleY(1.12f).setDuration(240)
        .setInterpolator(OvershootInterpolator(2f)).start()
      tv.text = "Drop to Hide Pill"
    } else {
      bg.setColor(applyAlpha(Color.parseColor("#10141A"), 0.88f))
      bg.setStroke((1f * density).toInt().coerceAtLeast(1), applyAlpha(Color.WHITE, 0.35f))
      tv.animate().scaleX(1f).scaleY(1f).setDuration(240)
        .setInterpolator(OvershootInterpolator(2f)).start()
      tv.text = "✕  Hide Pill"
    }
  }

  private fun hideDustbin() {
    val view = dustbinView ?: return
    dustbinView = null
    dustbinLayoutParams = null
    runCatching { windowManager?.removeViewImmediate(view) }
  }

  private fun openInCallActivity() {
    val intent = Intent(context, InCallActivity::class.java).apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
    }
    runCatching { context.startActivity(intent) }
  }

  companion object {
    fun formatStatusText(state: Int, durationSeconds: Long): String {
      return when (state) {
        android.telecom.Call.STATE_RINGING -> "Incoming call"
        android.telecom.Call.STATE_DIALING,
        android.telecom.Call.STATE_CONNECTING,
        android.telecom.Call.STATE_NEW -> "Calling..."
        android.telecom.Call.STATE_HOLDING -> "On hold"
        android.telecom.Call.STATE_DISCONNECTING -> "Ending..."
        android.telecom.Call.STATE_ACTIVE -> PhoneNumberUtils.formatCallTimer(durationSeconds)
        else -> "Active"
      }
    }
  }
}
