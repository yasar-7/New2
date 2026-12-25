package com.example.sonicdialer.sonicdialer.ui.call

import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.PhoneAccountHandle
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallSplit
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AddIcCall
import androidx.compose.material.icons.filled.BluetoothAudio
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.automirrored.filled.CallMerge
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sonicdialer.data.model.CallDisplayMode
import com.example.sonicdialer.data.model.CallWallpaperOption
import com.example.sonicdialer.data.model.IncomingCallLayout
import com.example.sonicdialer.data.model.OngoingCallLayout
import com.example.sonicdialer.data.model.SimAccountInfo
import com.example.sonicdialer.data.model.SonicSettings
import com.example.sonicdialer.telecom.CallEntryUi
import com.example.sonicdialer.telecom.CallSessionState
import com.example.sonicdialer.telecom.RecordingState
import com.example.sonicdialer.theme.AnimationEventTarget
import com.example.sonicdialer.theme.ButtonStyleConfig
import com.example.sonicdialer.theme.CallScreenLayoutConfig
import com.example.sonicdialer.theme.CallScreenSlot
import com.example.sonicdialer.theme.CallWindowStyle
import com.example.sonicdialer.theme.CallWindowVerticalPos
import com.example.sonicdialer.theme.AfterAnswerBehavior
import com.example.sonicdialer.theme.IncomingCallDisplayMode
import com.example.sonicdialer.theme.ResolvedScreenTheme
import com.example.sonicdialer.theme.TextElementId
import com.example.sonicdialer.theme.ThemeTargetScreen
import com.example.sonicdialer.theme.VisualElementConfig
import com.example.sonicdialer.theme.VisualElementId
import com.example.sonicdialer.ui.components.CallerIdBadge
import com.example.sonicdialer.ui.components.ContactAvatar
import com.example.sonicdialer.ui.components.LiquidDropletMath
import com.example.sonicdialer.ui.components.LiquidDropletShape
import com.example.sonicdialer.ui.components.LiquidGlassSurface
import com.example.sonicdialer.ui.components.PinchGestureMath
import com.example.sonicdialer.ui.components.PopupDustbinTarget
import com.example.sonicdialer.ui.components.StyledCallActionButton
import com.example.sonicdialer.ui.components.ThemeBackgroundImageLayer
import com.example.sonicdialer.ui.components.VisualElementStyleHelper
import com.example.sonicdialer.ui.components.VisualElementStyleHelper.applyVisualElementBox
import com.example.sonicdialer.ui.components.VisualElementStyleHelper.safeVisualBlur
import com.example.sonicdialer.ui.components.VisualElementStyleHelper.visualOverlays
import com.example.sonicdialer.ui.components.rememberTimelineAnimationState
import com.example.sonicdialer.util.PhoneNumberUtils
import com.example.ui.theme.LocalSonicColors
import com.example.ui.theme.toFontFamily
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

@Composable
fun InCallScreen(
  session: CallSessionState,
  recordingState: RecordingState,
  settings: SonicSettings,
  availableSims: List<SimAccountInfo> = emptyList(),
  forceFullScreen: Boolean = false,
  isProximityNear: Boolean = false,
  onPresentationChanged: (Boolean) -> Unit = {},
  onAnswer: () -> Unit,
  onDecline: (String?) -> Unit,
  onSilence: () -> Unit,
  onEndCall: () -> Unit,
  onSelectPhoneAccount: (PhoneAccountHandle) -> Unit = {},
  onToggleMute: () -> Unit,
  onToggleSpeaker: () -> Unit,
  onSelectBluetooth: () -> Unit,
  onToggleHold: () -> Unit,
  onSwapCalls: () -> Unit,
  onMergeCalls: () -> Unit,
  onAddCall: () -> Unit,
  onToggleRecord: () -> Unit,
  onTogglePauseResumeRecord: () -> Unit = {},
  onPlayDtmf: (Char) -> Unit,
  onStopDtmf: () -> Unit,
  onReturnToGame: () -> Unit,
  onToggleDialpad: ((Boolean) -> Unit)? = null,
  onUiExpandedChanged: ((Boolean) -> Unit)? = null,
  onSetPinchMinimized: ((Boolean) -> Unit)? = null,
  onDismissToDustbin: (() -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  val primary = session.primaryCall ?: return
  val sonic = LocalSonicColors.current
  val themeCfg = sonic.themeConfig
  val isRinging = primary.state == Call.STATE_RINGING
  val isDialingOrConnecting = primary.state == Call.STATE_DIALING || primary.state == Call.STATE_CONNECTING
  val isSelectAccount = primary.state == Call.STATE_SELECT_PHONE_ACCOUNT

  val callSlot = when {
    isRinging && forceFullScreen -> CallScreenSlot.INCOMING_LOCKED
    isRinging -> CallScreenSlot.INCOMING_UNLOCKED
    isDialingOrConnecting -> CallScreenSlot.OUTGOING_CALL
    else -> CallScreenSlot.ACTIVE_CALL
  }
  val targetScreen = callSlot.targetScreen
  val callLayout = remember(themeCfg, callSlot) {
    themeCfg.resolveCallLayout(callSlot)
  }
  val resolvedCallTheme = remember(themeCfg, targetScreen) {
    themeCfg.resolveForScreen(targetScreen)
  }
  val reduceMotion = settings.perfReduceMotion ||
    (settings.gameModeEnabled && settings.gameModePauseHeavyAnimations)

  // ---- Premium call-cut choreography ----
  // Tapping end/decline plays a graceful collapse (screen settles down and
  // fades while a glass "Call ended" island pill springs in at the top) and
  // only then actually disconnects, instead of the UI vanishing abruptly.
  var endingCall by remember(primary.callId) { mutableStateOf(false) }
  var endingWasDecline by remember(primary.callId) { mutableStateOf(false) }
  var pendingDeclineSms by remember(primary.callId) { mutableStateOf<String?>(null) }
  var pendingIsDecline by remember(primary.callId) { mutableStateOf(false) }

  val requestDecline: (String?) -> Unit = { sms ->
    if (!endingCall) {
      if (reduceMotion || settings.lowRamMode) {
        onDecline(sms)
      } else {
        pendingDeclineSms = sms
        pendingIsDecline = true
        endingWasDecline = true
        endingCall = true
      }
    }
  }
  val requestEndCall: () -> Unit = {
    if (!endingCall) {
      if (reduceMotion || settings.lowRamMode) {
        onEndCall()
      } else {
        pendingIsDecline = false
        endingWasDecline = false
        endingCall = true
      }
    }
  }

  LaunchedEffect(endingCall) {
    if (endingCall) {
      delay(430)
      if (pendingIsDecline) onDecline(pendingDeclineSms) else onEndCall()
    }
  }

  val endingProgress by animateFloatAsState(
    targetValue = if (endingCall) 1f else 0f,
    animationSpec = tween(durationMillis = 430),
    label = "premium_call_end_progress"
  )

  val callExperienceProfile = session.activeCallProfile ?: themeCfg.callExperience.defaultProfile
  val activeIncomingProfile = remember(callExperienceProfile) {
    callExperienceProfile.activeModeProfile()
  }

  val timelineEvent = when {
    isRinging -> AnimationEventTarget.INCOMING_CALL
    isDialingOrConnecting -> AnimationEventTarget.OUTGOING_CALL
    else -> AnimationEventTarget.CALL_SCREEN_OPEN
  }
  val timelineCfg = remember(themeCfg, timelineEvent) {
    themeCfg.resolveTimelineAnimation(timelineEvent)
  }
  val entrancePose = rememberTimelineAnimationState(
    config = timelineCfg,
    enabled = !reduceMotion && !settings.lowRamMode,
    triggerKey = primary.callId to primary.state
  )

  var isExpanded by remember(
    isRinging,
    forceFullScreen,
    isSelectAccount,
    session.uiModeOverride,
    settings.callDisplayMode,
    settings.incomingCallLayout,
    settings.ongoingCallLayout,
    callLayout.windowStyle,
    callExperienceProfile
  ) {
    mutableStateOf(
      when {
        forceFullScreen || isSelectAccount -> true
        session.uiModeOverride == CallDisplayMode.FULL_SCREEN -> true
        session.uiModeOverride == CallDisplayMode.DYNAMIC_ISLAND -> false
        isRinging && callExperienceProfile.primaryMode == IncomingCallDisplayMode.DYNAMIC_ISLAND -> false
        isRinging && callExperienceProfile.primaryMode == IncomingCallDisplayMode.NOTIFICATION_STYLE -> false
        callLayout.windowStyle == CallWindowStyle.COMPACT_PILL -> false
        settings.callDisplayMode == CallDisplayMode.DYNAMIC_ISLAND -> false
        isRinging -> settings.incomingCallLayout == IncomingCallLayout.FULL_SCREEN &&
          callExperienceProfile.primaryMode == IncomingCallDisplayMode.FULL_SCREEN
        isDialingOrConnecting -> true
        callExperienceProfile.afterAnswerBehavior == AfterAnswerBehavior.FULL_SCREEN_ACTIVE -> true
        callExperienceProfile.afterAnswerBehavior == AfterAnswerBehavior.DYNAMIC_ISLAND_ONGOING -> false
        else -> settings.ongoingCallLayout == OngoingCallLayout.EXPANDED_CARD ||
          settings.ongoingCallLayout == OngoingCallLayout.CLASSIC_GRID
      }
    )
  }

  val isPinchMinimized = session.isPinchMinimized && !forceFullScreen && !isSelectAccount

  BackHandler(enabled = !forceFullScreen && !isRinging && !isSelectAccount) {
    onReturnToGame()
  }

  LaunchedEffect(isExpanded, isPinchMinimized) {
    onPresentationChanged(isExpanded && !isPinchMinimized)
  }

  var showDtmf by remember { mutableStateOf(session.isDialpadVisible) }
  var showQuickSmsDialog by remember { mutableStateOf(false) }

  LaunchedEffect(session.isDialpadVisible) {
    showDtmf = session.isDialpadVisible
  }

  // Upward drag state for Incoming Call Liquid Glass Reverse Water-Droplet Morph
  val density = LocalDensity.current
  val morphThresholdPx = with(density) { 210.dp.toPx() }
  var rawIncomingDragY by remember(primary.callId, isExpanded, isRinging) { mutableFloatStateOf(0f) }
  var dragVelocityY by remember { mutableFloatStateOf(0f) }
  val animatedDragY by animateFloatAsState(
    targetValue = rawIncomingDragY,
    animationSpec = spring(
      dampingRatio = 0.78f,
      stiffness = Spring.StiffnessMediumLow
    ),
    label = "incoming_droplet_drag"
  )
  val morphProgress = if (isRinging && isExpanded && !isPinchMinimized) {
    LiquidDropletMath.morphProgress(animatedDragY, morphThresholdPx)
  } else 0f

  // Non-interfering 2-finger pinch-in detector for Smart Compact Call UI
  val pinchModifier = if (settings.twoFingerPinchMinimizeEnabled && !forceFullScreen && !isSelectAccount && !isPinchMinimized) {
    Modifier.pointerInput(settings.twoFingerPinchMinimizeEnabled, primary.callId) {
      awaitEachGesture {
        var cumulativeZoom = 1f
        var triggered = false
        while (true) {
          val event = awaitPointerEvent()
          val pressedCount = event.changes.count { it.pressed }
          if (pressedCount == 0) break
          if (pressedCount == 2 && !triggered) {
            cumulativeZoom *= event.calculateZoom()
            if (PinchGestureMath.isPinchInTriggered(cumulativeZoom, pressedCount, true)) {
              triggered = true
              onSetPinchMinimized?.invoke(true)
            }
          }
        }
      }
    }
  } else {
    Modifier
  }

  val isDetachedWindow = isExpanded && !isPinchMinimized && !forceFullScreen &&
    (callLayout.windowStyle == CallWindowStyle.FLOATING_WINDOW || callLayout.windowStyle == CallWindowStyle.NOTIFICATION_STYLE)

  val showTapSwallowBackdrop = (!isExpanded || isDetachedWindow) && !isPinchMinimized && settings.preventBackgroundDismiss
  val bgVisualEl = themeCfg.visualElements[VisualElementId.BACKGROUND_WALLPAPER]
  val backgroundModifier = if (!isExpanded || isPinchMinimized || isDetachedWindow) {
    Modifier.fillMaxSize()
  } else {
    val bgBrush = when {
      bgVisualEl != null && bgVisualEl.visible && bgVisualEl.gradientEnabled ->
        VisualElementStyleHelper.backgroundBrush(
          el = bgVisualEl,
          fallbackColor = Color(resolvedCallTheme.backgroundColorArgb),
          widthPx = 1080f,
          heightPx = 2200f
        )
      bgVisualEl != null && bgVisualEl.visible && bgVisualEl.bgColorArgb != null ->
        Brush.verticalGradient(listOf(Color(bgVisualEl.bgColorArgb), Color(bgVisualEl.bgColorArgb)))
      themeCfg.gradientEnabled -> Brush.verticalGradient(
        listOf(Color(themeCfg.gradientStartArgb), Color(themeCfg.gradientEndArgb))
      )
      settings.callWallpaper == CallWallpaperOption.PURE_BLACK ->
        Brush.verticalGradient(listOf(Color(resolvedCallTheme.backgroundColorArgb), Color(resolvedCallTheme.backgroundColorArgb)))
      settings.callWallpaper == CallWallpaperOption.MINIMAL_CHARCOAL ->
        Brush.verticalGradient(listOf(Color(0xFF0E1013), Color.Black))
      settings.callWallpaper == CallWallpaperOption.SUBTLE_EMERALD_GLOW ->
        Brush.verticalGradient(listOf(sonic.callGreen.copy(alpha = 0.16f), Color.Black))
      else -> Brush.verticalGradient(listOf(Color(0xFF14161A), Color.Black))
    }
    Modifier
      .fillMaxSize()
      .background(bgBrush)
      .then(if (bgVisualEl != null && bgVisualEl.visible) Modifier.visualOverlays(bgVisualEl) else Modifier)
  }

  var isDraggingPill by remember { mutableStateOf(false) }
  var isOverDustbin by remember { mutableStateOf(false) }

  Box(
    modifier = modifier
      .fillMaxSize()
      .then(pinchModifier)
      .graphicsLayer {
        translationX = entrancePose.offsetXDp.dp.toPx()
        translationY = entrancePose.offsetYDp.dp.toPx() + endingProgress * 42.dp.toPx()
        val endScale = 1f - endingProgress * 0.09f
        scaleX = entrancePose.scaleX * endScale
        scaleY = entrancePose.scaleY * endScale
        rotationZ = entrancePose.rotationDeg - endingProgress * 1.1f
        alpha = entrancePose.alpha * (1f - endingProgress * 0.45f)
      }
  ) {
    if (showTapSwallowBackdrop) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .clickable(
            indication = null,
            interactionSource = remember { MutableInteractionSource() },
            onClick = {}
          )
      )
    }
    Box(
      modifier = Modifier
        .then(backgroundModifier)
        .then(
          if (isExpanded && !isPinchMinimized) {
            val dropletShape = LiquidDropletShape(morphProgress, cornerRadiusDp = 30f)
            Modifier
              .graphicsLayer {
                translationY = animatedDragY * 0.45f
                scaleX = 1f - (0.14f * morphProgress)
                scaleY = 1f - (0.08f * morphProgress)
                shape = dropletShape
                clip = morphProgress > 0.02f
                alpha = 1f
              }
              .then(
                if (morphProgress > 0.02f) {
                  Modifier.border(
                    width = 1.5.dp,
                    color = Color.White.copy(alpha = 0.55f),
                    shape = dropletShape
                  )
                } else Modifier
              )
          } else Modifier
        )
    ) {
      if (isExpanded && !isPinchMinimized && !isDetachedWindow) {
        val bgTransform = bgVisualEl?.bgImage ?: resolvedCallTheme.bgImage
        ThemeBackgroundImageLayer(
          transform = bgTransform,
          lowRamMode = settings.lowRamMode,
          modifier = Modifier
            .safeVisualBlur(bgVisualEl?.blurDp ?: 0f, settings.lowRamMode)
            .graphicsLayer { alpha = bgVisualEl?.alpha ?: 1f }
        )
      }

      Box(
        modifier = Modifier
          .fillMaxSize()
          .safeDrawingPadding()
          .padding(horizontal = if (isDetachedWindow) callLayout.marginDp.dp else 14.dp, vertical = 10.dp)
      ) {
        when {
          isPinchMinimized -> {
            PinchedCompactCallPill(
              primary = primary,
              isRinging = isRinging,
              durationSeconds = session.activeDurationSeconds,
              answerOverride = resolvedCallTheme.buttons["answer_btn"],
              declineOverride = resolvedCallTheme.buttons["decline_btn"],
              endOverride = resolvedCallTheme.buttons["end_btn"],
              onExpand = { onSetPinchMinimized?.invoke(false) },
              onAnswer = onAnswer,
              onDecline = { requestDecline(null) },
              onEndCall = requestEndCall,
              onDragChanged = { dragging, overDustbin ->
                isDraggingPill = dragging
                isOverDustbin = overDustbin
              },
              onDroppedInDustbin = {
                onDismissToDustbin?.invoke()
                onSetPinchMinimized?.invoke(false)
                onReturnToGame()
              },
              modifier = Modifier.align(Alignment.TopCenter)
            )
          }
          !isExpanded -> {
            val isIncomingNotificationStyle = isRinging &&
              callExperienceProfile.primaryMode == IncomingCallDisplayMode.NOTIFICATION_STYLE
            val compactAlign = when {
              isRinging && callExperienceProfile.primaryMode != IncomingCallDisplayMode.FULL_SCREEN -> Alignment.TopCenter
              callLayout.verticalPos == CallWindowVerticalPos.CENTER -> Alignment.Center
              callLayout.verticalPos == CallWindowVerticalPos.BOTTOM -> Alignment.BottomCenter
              else -> Alignment.TopCenter
            }
            val compactOffsetX = if (isRinging) 0.dp else callLayout.offsetXDp.dp
            val compactOffsetY = if (isRinging) activeIncomingProfile.topOffsetDp.dp else callLayout.offsetYDp.dp
            val compactWidthFraction = if (isRinging) {
              activeIncomingProfile.widthFraction.coerceIn(0.68f, 1.0f)
            } else {
              callLayout.widthFraction.coerceIn(0.75f, 1.0f)
            }
            CompactGameCallCard(
              primary = primary,
              session = session,
              recordingState = recordingState,
              settings = settings,
              resolvedTheme = resolvedCallTheme,
              callLayout = callLayout,
              incomingProfile = if (isRinging) activeIncomingProfile else null,
              isNotificationBanner = isIncomingNotificationStyle,
              reduceMotion = reduceMotion,
              onAnswer = onAnswer,
              onDecline = { requestDecline(null) },
              onOpenSmsReply = { showQuickSmsDialog = true },
              onSilence = onSilence,
              onEndCall = requestEndCall,
              onToggleMute = onToggleMute,
              onToggleSpeaker = onToggleSpeaker,
              onToggleRecord = onToggleRecord,
              onTogglePauseResumeRecord = onTogglePauseResumeRecord,
              onExpand = {
                isExpanded = true
                onUiExpandedChanged?.invoke(true)
              },
              onReturnToGame = onReturnToGame,
              modifier = Modifier
                .align(compactAlign)
                .offset { IntOffset(compactOffsetX.roundToPx(), compactOffsetY.roundToPx()) }
                .fillMaxWidth(compactWidthFraction)
                .widthIn(max = 520.dp)
            )
          }
          else -> {
            val dragToMinimizeMod = if (isRinging && !forceFullScreen) {
              Modifier.pointerInput(primary.callId) {
                detectVerticalDragGestures(
                  onDragEnd = {
                    val progress = LiquidDropletMath.morphProgress(rawIncomingDragY, morphThresholdPx)
                    if (LiquidDropletMath.shouldCollapseOnRelease(progress, dragVelocityY)) {
                      rawIncomingDragY = 0f
                      isExpanded = false
                      onUiExpandedChanged?.invoke(false)
                    } else {
                      rawIncomingDragY = 0f
                    }
                    dragVelocityY = 0f
                  },
                  onDragCancel = {
                    rawIncomingDragY = 0f
                    dragVelocityY = 0f
                  }
                ) { change, dragAmount ->
                  change.consume()
                  dragVelocityY = dragAmount * 60f
                  rawIncomingDragY = (rawIncomingDragY + dragAmount).coerceIn(-morphThresholdPx * 1.15f, 0f)
                }
              }
            } else Modifier

            val layoutHostMod = if (isDetachedWindow) {
              val align = when (callLayout.verticalPos) {
                CallWindowVerticalPos.TOP -> Alignment.TopCenter
                CallWindowVerticalPos.BOTTOM -> Alignment.BottomCenter
                else -> Alignment.Center
              }
              val heightMod = if (callLayout.heightDp > 0) {
                Modifier.heightIn(max = callLayout.heightDp.dp)
              } else Modifier
              Modifier
                .align(align)
                .offset { IntOffset(callLayout.offsetXDp.dp.roundToPx(), callLayout.offsetYDp.dp.roundToPx()) }
                .fillMaxWidth(callLayout.widthFraction.coerceIn(0.72f, 1.0f))
                .then(heightMod)
                .clip(RoundedCornerShape(callLayout.cornerRadiusDp.dp))
                .background(Color(resolvedCallTheme.surfaceColorArgb).copy(alpha = callLayout.bgAlpha))
                .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(callLayout.cornerRadiusDp.dp))
            } else {
              Modifier.fillMaxSize()
            }

            Box(modifier = layoutHostMod) {
              if (isDetachedWindow) {
                ThemeBackgroundImageLayer(
                  transform = resolvedCallTheme.bgImage,
                  lowRamMode = settings.lowRamMode
                )
              }
              FullScreenCallLayout(
                primary = primary,
                secondary = session.secondaryCall,
                session = session,
                recordingState = recordingState,
                settings = settings,
                resolvedTheme = resolvedCallTheme,
                callLayout = callLayout,
                incomingProfile = if (isRinging) callExperienceProfile.fullScreen else null,
                reduceMotion = reduceMotion,
                availableSims = availableSims,
                forceFullScreen = forceFullScreen,
                showDtmf = showDtmf,
                dragUpHintVisible = isRinging && !forceFullScreen,
                dragUpModifier = dragToMinimizeMod,
                visualElements = themeCfg.visualElements,
                onToggleDtmf = {
                  val next = !showDtmf
                  showDtmf = next
                  onToggleDialpad?.invoke(next)
                },
                onCollapseToCompact = {
                  isExpanded = false
                  onUiExpandedChanged?.invoke(false)
                },
                onPinchMinimize = if (settings.twoFingerPinchMinimizeEnabled && !forceFullScreen && !isSelectAccount) {
                  { onSetPinchMinimized?.invoke(true) }
                } else null,
                onReturnToGame = onReturnToGame,
                onAnswer = onAnswer,
                onDecline = { requestDecline(null) },
                onOpenSmsReply = { showQuickSmsDialog = true },
                onSilence = onSilence,
                onEndCall = requestEndCall,
                onSelectPhoneAccount = onSelectPhoneAccount,
                onToggleMute = onToggleMute,
                onToggleSpeaker = onToggleSpeaker,
                onSelectBluetooth = onSelectBluetooth,
                onToggleHold = onToggleHold,
                onSwapCalls = onSwapCalls,
                onMergeCalls = onMergeCalls,
                onAddCall = onAddCall,
                onToggleRecord = onToggleRecord,
                onTogglePauseResumeRecord = onTogglePauseResumeRecord,
                onPlayDtmf = onPlayDtmf,
                onStopDtmf = onStopDtmf
              )
            }
          }
        }
      }
    }

    if (isDraggingPill) {
      PopupDustbinTarget(
        isHovered = isOverDustbin,
        themeConfig = themeCfg,
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .safeDrawingPadding()
          .padding(bottom = 26.dp)
      )
    }

    // Glass "Call ended" island pill that springs in while the screen collapses.
    AnimatedVisibility(
      visible = endingCall,
      enter = fadeIn(tween(200)) + slideInVertically(
        animationSpec = spring(stiffness = 220f, dampingRatio = 0.58f),
        initialOffsetY = { -it }
      ) + scaleIn(
        initialScale = 0.55f,
        animationSpec = spring(stiffness = 220f, dampingRatio = 0.58f)
      ),
      exit = fadeOut(tween(160)) + slideOutVertically(targetOffsetY = { -it }) +
        scaleOut(targetScale = 0.55f, animationSpec = tween(160)),
      modifier = Modifier
        .align(Alignment.TopCenter)
        .safeDrawingPadding()
        .padding(top = 26.dp)
    ) {
      LiquidGlassSurface(
        shape = RoundedCornerShape(50),
        baseColor = Color(0xFF101114),
        accentTint = sonic.declineRed,
        glassOpacityOverride = 0.92f,
        modifier = Modifier.testTag("call_ended_island_pill")
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Box(
            modifier = Modifier
              .size(34.dp)
              .shadow(8.dp, CircleShape, clip = false, spotColor = sonic.declineRed)
              .clip(CircleShape)
              .background(
                Brush.verticalGradient(
                  colors = listOf(
                    Color.White.copy(alpha = 0.42f),
                    sonic.declineRed,
                    sonic.declineRed.copy(alpha = 0.82f)
                  )
                )
              )
              .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.CallEnd,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(17.dp)
            )
          }
          Column {
            Text(
              text = if (endingWasDecline) "Call declined" else "Call ended",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.SemiBold,
              color = Color.White,
              maxLines = 1
            )
            Text(
              text = primary.identity.displayName?.takeIf { it.isNotBlank() } ?: primary.number,
              style = MaterialTheme.typography.labelSmall,
              color = Color.White.copy(alpha = 0.72f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
      }
    }

    // Proximity sensor blackout accidental-touch shield when phone is held near the ear
    if (isProximityNear && !isRinging) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(Color.Black)
          .pointerInput(Unit) {
            awaitPointerEventScope {
              while (true) {
                val event = awaitPointerEvent()
                event.changes.forEach { it.consume() }
              }
            }
          }
          .testTag("proximity_blackout_shield"),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = "Proximity lock active • Screen off near ear",
          style = MaterialTheme.typography.labelSmall,
          color = Color(0xFF44484E)
        )
      }
    }
  }

  if (showQuickSmsDialog) {
    val templates = listOf(
      "In a game right now, I'll call you right back.",
      "Can't talk right now. What's up?",
      "I'll call you back in a few minutes.",
      "Please send a text message."
    )
    AlertDialog(
      onDismissRequest = { showQuickSmsDialog = false },
      containerColor = MaterialTheme.colorScheme.surface,
      title = { Text("Decline with Quick SMS") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          templates.forEach { msg ->
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.surfaceVariant,
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  showQuickSmsDialog = false
                  requestDecline(msg)
                }
            ) {
              Text(msg, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(12.dp))
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showQuickSmsDialog = false }) { Text("Cancel") }
      }
    )
  }
}

/**
 * Ultra-compact two-finger pinch call pill:
 * - Incoming ringing: ONLY caller name + Accept (Green) and Decline (Red)
 * - Ongoing call: ONLY caller name + timer + End Call (Red)
 */
@Composable
private fun PinchedCompactCallPill(
  primary: CallEntryUi,
  isRinging: Boolean,
  durationSeconds: Long,
  answerOverride: ButtonStyleConfig?,
  declineOverride: ButtonStyleConfig?,
  endOverride: ButtonStyleConfig?,
  onExpand: () -> Unit,
  onAnswer: () -> Unit,
  onDecline: () -> Unit,
  onEndCall: () -> Unit,
  onDragChanged: (Boolean, Boolean) -> Unit,
  onDroppedInDustbin: () -> Unit,
  modifier: Modifier = Modifier
) {
  val sonic = LocalSonicColors.current
  val themeCfg = sonic.themeConfig
  val pillAccent = Color(themeCfg.dynamicIslandAccentArgb)
  val pillCorner = themeCfg.dynamicIslandCornerRadiusDp.coerceIn(18, 36).dp
  var offsetX by remember { mutableFloatStateOf(0f) }
  var offsetY by remember { mutableFloatStateOf(0f) }

  val answerColor = answerOverride?.bgColorArgb?.let { Color(it) } ?: sonic.callGreen
  val declineColor = declineOverride?.bgColorArgb?.let { Color(it) } ?: sonic.declineRed
  val endColor = endOverride?.bgColorArgb?.let { Color(it) } ?: sonic.declineRed

  LiquidGlassSurface(
    shape = RoundedCornerShape(pillCorner),
    baseColor = Color(themeCfg.dynamicIslandBgArgb),
    accentTint = pillAccent,
    glassOpacityOverride = themeCfg.dynamicIslandAlpha,
    modifier = modifier
      .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
      .widthIn(max = 360.dp)
      .fillMaxWidth()
      .padding(horizontal = 12.dp, vertical = 8.dp)
      .pointerInput(primary.callId, isRinging) {
        detectDragGestures(
          onDragStart = {
            if (!isRinging) onDragChanged(true, offsetY >= 240f)
          },
          onDrag = { change, dragAmount ->
            change.consume()
            offsetX = (offsetX + dragAmount.x).coerceIn(-160f, 160f)
            offsetY = (offsetY + dragAmount.y).coerceIn(-24f, 650f)
            if (!isRinging) onDragChanged(true, offsetY >= 240f)
          },
          onDragEnd = {
            val drop = !isRinging && offsetY >= 240f
            onDragChanged(false, false)
            if (drop) {
              offsetX = 0f
              offsetY = 0f
              onDroppedInDustbin()
            }
          },
          onDragCancel = {
            onDragChanged(false, false)
          }
        )
      }
      .testTag("pinched_compact_call_pill")
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clickable(onClick = onExpand)
        .padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = primary.identity.displayName?.takeIf { it.isNotBlank() } ?: primary.number,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
          color = Color.White,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = if (isRinging) "Tap pill to expand" else "${PhoneNumberUtils.formatCallTimer(durationSeconds)} • Tap to expand",
          style = MaterialTheme.typography.labelSmall,
          color = pillAccent,
          maxLines = 1
        )
      }

      if (isRinging) {
        Box(
          modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(declineColor)
            .clickable(onClick = onDecline)
            .testTag("pinched_decline_btn"),
          contentAlignment = Alignment.Center
        ) {
          Icon(Icons.Default.CallEnd, contentDescription = "Decline", tint = Color.White, modifier = Modifier.size(21.dp))
        }
        Box(
          modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(answerColor)
            .clickable(onClick = onAnswer)
            .testTag("pinched_answer_btn"),
          contentAlignment = Alignment.Center
        ) {
          Icon(Icons.Default.Call, contentDescription = "Accept", tint = Color.Black, modifier = Modifier.size(21.dp))
        }
      } else {
        Box(
          modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(endColor)
            .clickable(onClick = onEndCall)
            .testTag("pinched_end_btn"),
          contentAlignment = Alignment.Center
        ) {
          Icon(Icons.Default.CallEnd, contentDescription = "End Call", tint = Color.White, modifier = Modifier.size(21.dp))
        }
      }
    }
  }
}

@Composable
private fun CompactGameCallCard(
  primary: CallEntryUi,
  session: CallSessionState,
  recordingState: RecordingState,
  settings: SonicSettings,
  resolvedTheme: ResolvedScreenTheme,
  callLayout: CallScreenLayoutConfig,
  incomingProfile: com.example.sonicdialer.theme.IncomingModeProfile?,
  isNotificationBanner: Boolean,
  reduceMotion: Boolean,
  onAnswer: () -> Unit,
  onDecline: () -> Unit,
  onOpenSmsReply: () -> Unit,
  onSilence: () -> Unit,
  onEndCall: () -> Unit,
  onToggleMute: () -> Unit,
  onToggleSpeaker: () -> Unit,
  onToggleRecord: () -> Unit,
  onTogglePauseResumeRecord: () -> Unit,
  onExpand: () -> Unit,
  onReturnToGame: () -> Unit,
  modifier: Modifier = Modifier
) {
  val sonic = LocalSonicColors.current
  val themeCfg = sonic.themeConfig
  val isRinging = primary.state == Call.STATE_RINGING
  val islandVisual = themeCfg.visualElements[VisualElementId.DYNAMIC_ISLAND]
  val cardCorner = (islandVisual?.cornerRadiusDp ?: incomingProfile?.cornerRadiusDp ?: callLayout.cornerRadiusDp).coerceIn(12, 48).dp
  val cardBgColor = islandVisual?.bgColorArgb?.let { Color(it) }
    ?: incomingProfile?.bgColorArgb?.let { Color(it) }
    ?: Color(themeCfg.dynamicIslandBgArgb)
  val cardAccent = islandVisual?.glowColorArgb?.let { Color(it) }
    ?: incomingProfile?.accentColorArgb?.let { Color(it) }
    ?: Color(resolvedTheme.accentColorArgb)
  val cardAlpha = (islandVisual?.alpha ?: incomingProfile?.bgAlpha ?: callLayout.bgAlpha).coerceIn(0.35f, 1.0f)
  val showPhoto = callLayout.showCallerPhoto && (incomingProfile?.showCallerPhoto ?: true)
  val showNumber = callLayout.showCallerNumber &&
    (incomingProfile?.showCallerNumber ?: true) &&
    !(incomingProfile?.privacyHideNumber ?: false)
  val showSim = callLayout.showExtraInfo && (incomingProfile?.showSimBadge ?: true)
  val showSpam = callLayout.showExtraInfo && (incomingProfile?.showSpamBadge ?: true)
  val showQuickSms = incomingProfile?.showQuickSms ?: true
  val compactOnly = incomingProfile?.compactActionsOnly ?: false

  val nameStyle = sonic.textStyleFor(
    TextElementId.CALLER_NAME,
    MaterialTheme.typography.titleMedium,
    settings.contactFont.toFontFamily(),
    themeCfg.visualElements[VisualElementId.CALLER_NAME]?.textColorArgb?.let { Color(it) }
      ?: callLayout.nameColorArgb?.let { Color(it) }
      ?: Color.White
  )
  val statusStyle = sonic.textStyleFor(
    TextElementId.CALL_STATUS,
    MaterialTheme.typography.labelSmall,
    settings.numberFont.toFontFamily(),
    themeCfg.visualElements[VisualElementId.CALL_STATUS]?.textColorArgb?.let { Color(it) }
      ?: callLayout.numberColorArgb?.let { Color(it) }
      ?: Color(0xFFB4BCC8)
  )

  val acceptVis = themeCfg.visualElements[VisualElementId.ACCEPT_BUTTON]
  val declineVis = themeCfg.visualElements[VisualElementId.DECLINE_BUTTON]
  val answerBtnCfg = resolvedTheme.buttons["answer_btn"]?.let { base ->
    if (acceptVis != null) base.copy(
      bgColorArgb = acceptVis.bgColorArgb ?: base.bgColorArgb,
      textColorArgb = acceptVis.textColorArgb ?: acceptVis.iconTintArgb ?: base.textColorArgb,
      borderColorArgb = acceptVis.borderColorArgb,
      borderWidthDp = acceptVis.borderWidthDp,
      cornerRadiusDp = acceptVis.cornerRadiusDp,
      alpha = acceptVis.alpha,
      visible = acceptVis.visible
    ) else base
  }
  val declineBtnCfg = resolvedTheme.buttons["decline_btn"]?.let { base ->
    if (declineVis != null) base.copy(
      bgColorArgb = declineVis.bgColorArgb ?: base.bgColorArgb,
      textColorArgb = declineVis.textColorArgb ?: declineVis.iconTintArgb ?: base.textColorArgb,
      borderColorArgb = declineVis.borderColorArgb,
      borderWidthDp = declineVis.borderWidthDp,
      cornerRadiusDp = declineVis.cornerRadiusDp,
      alpha = declineVis.alpha,
      visible = declineVis.visible
    ) else base
  }
  val answerColor = acceptVis?.bgColorArgb?.let { Color(it) } ?: answerBtnCfg?.bgColorArgb?.let { Color(it) } ?: sonic.callGreen
  val declineColor = declineVis?.bgColorArgb?.let { Color(it) } ?: declineBtnCfg?.bgColorArgb?.let { Color(it) } ?: sonic.declineRed

  LiquidGlassSurface(
    shape = RoundedCornerShape(cardCorner),
    baseColor = cardBgColor,
    accentTint = cardAccent,
    glassOpacityOverride = cardAlpha,
    modifier = modifier
      .fillMaxWidth()
      .then(
        if (islandVisual != null) {
          Modifier.applyVisualElementBox(
            el = islandVisual.copy(cornerRadiusDp = cardCorner.value.roundToInt()),
            fallbackBg = cardBgColor,
            lowRamMode = settings.lowRamMode,
            forceTransparentBgIfUnset = true
          )
        } else Modifier
      )
      .testTag(if (isNotificationBanner) "incoming_notification_banner" else "compact_game_call_card")
  ) {
    Column(
      modifier = Modifier.padding((incomingProfile?.paddingDp ?: 16).dp),
      verticalArrangement = Arrangement.spacedBy(if (isNotificationBanner) 8.dp else 12.dp)
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        if (showPhoto) {
          ContactAvatar(
            name = primary.identity.displayName ?: primary.number,
            photoUri = primary.identity.photoUri,
            customPhoto = primary.identity.customPhoto,
            showPhoto = settings.showContactPhotosInCalls,
            size = if (isNotificationBanner) 42.dp else 48.dp
          )
          Spacer(Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          if (callLayout.showCallerName) {
            val rawCallerLabel = when {
              !primary.identity.displayName.isNullOrBlank() -> primary.identity.displayName
              incomingProfile?.privacyHideNumber == true -> "Private Caller"
              else -> primary.number
            }
            Text(
              text = sonic.transformedText(TextElementId.CALLER_NAME, rawCallerLabel),
              style = nameStyle,
              fontWeight = if (callLayout.nameBold) FontWeight.Bold else FontWeight.Medium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
          if (callLayout.showCallStatus || showNumber) {
            val statusText = if (isRinging) {
              sonic.transformedText(TextElementId.INCOMING_LABEL, callStateLabel(primary.state, session.activeDurationSeconds))
            } else {
              callStateLabel(primary.state, session.activeDurationSeconds)
            }
            Text(
              text = buildString {
                if (callLayout.showCallStatus) append(statusText)
                if (showSim) primary.simLabel?.let {
                  if (isNotEmpty()) append(" • ")
                  append(it)
                }
                if (showNumber && !primary.identity.displayName.isNullOrBlank()) {
                  if (isNotEmpty()) append(" • ")
                  append(primary.number)
                }
              },
              style = statusStyle,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
          if (showSpam) {
            CallerIdBadge(source = primary.identity.source, spamStatus = primary.identity.spamStatus)
          }
        }
        IconButton(onClick = onExpand, modifier = Modifier.testTag("expand_call_controls_btn")) {
          Icon(Icons.Default.ExpandMore, contentDescription = "Expand call controls", tint = Color.White)
        }
      }

      if (isRinging) {
        if (!compactOnly) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            TextButton(onClick = onSilence) {
              Icon(Icons.AutoMirrored.Filled.VolumeOff, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text(if (session.isRingerSilenced) "Silenced" else "Silence")
            }
            if (showQuickSms) {
              TextButton(onClick = onOpenSmsReply) {
                Icon(Icons.AutoMirrored.Filled.Message, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Reply SMS")
              }
            }
          }
        }

        IncomingProtectedControls(
          answerMode = settings.answerGestureMode,
          declineMode = settings.declineGestureMode,
          sensitivity = settings.gestureSensitivity,
          callColor = answerColor,
          declineColor = declineColor,
          onAnswer = onAnswer,
          onDecline = onDecline,
          answerConfig = answerBtnCfg,
          declineConfig = declineBtnCfg,
          showAcceptButton = callLayout.showAcceptButton,
          showDeclineButton = callLayout.showDeclineButton,
          rowSpacingDp = callLayout.buttonRowSpacingDp,
          lowRamMode = settings.lowRamMode,
          reduceMotion = reduceMotion
        )
      } else {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          CompactRoundIcon(
            icon = if (session.audioState.isMuted) Icons.Default.MicOff else Icons.Default.Mic,
            label = "Mute",
            active = session.audioState.isMuted,
            onClick = onToggleMute
          )
          CompactRoundIcon(
            icon = Icons.AutoMirrored.Filled.VolumeUp,
            label = "Speaker",
            active = session.audioState.route == CallAudioState.ROUTE_SPEAKER,
            onClick = onToggleSpeaker
          )
          CompactRoundIcon(
            icon = if (recordingState.isRecording) Icons.Default.Stop else Icons.Default.FiberManualRecord,
            label = when {
              recordingState.isRecording -> "Stop Rec"
              !settings.callRecordingEnabled -> "Rec Off"
              else -> "Record"
            },
            active = recordingState.isRecording,
            activeTint = sonic.declineRed,
            enabled = settings.callRecordingEnabled || recordingState.isRecording,
            onClick = onToggleRecord
          )
          if (recordingState.isRecording) {
            CompactRoundIcon(
              icon = if (recordingState.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
              label = if (recordingState.isPaused) "Resume Rec" else "Pause Rec",
              active = recordingState.isPaused,
              activeTint = sonic.warningAmber,
              onClick = onTogglePauseResumeRecord
            )
          }
          CompactRoundIcon(
            icon = Icons.Default.CallEnd,
            label = "End",
            active = true,
            activeTint = declineColor,
            onClick = onEndCall
          )
        }
        TextButton(
          onClick = onReturnToGame,
          modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
          Text("Minimize to Island (Keep Call Active)", color = sonic.callGreen)
        }
      }
    }
  }
}

@Composable
fun FullScreenCallLayout(
  primary: CallEntryUi,
  secondary: CallEntryUi?,
  session: CallSessionState,
  recordingState: RecordingState,
  settings: SonicSettings,
  resolvedTheme: ResolvedScreenTheme,
  callLayout: CallScreenLayoutConfig,
  incomingProfile: com.example.sonicdialer.theme.IncomingModeProfile?,
  reduceMotion: Boolean,
  availableSims: List<SimAccountInfo>,
  forceFullScreen: Boolean,
  showDtmf: Boolean,
  dragUpHintVisible: Boolean,
  dragUpModifier: Modifier,
  onToggleDtmf: () -> Unit,
  onCollapseToCompact: () -> Unit,
  onPinchMinimize: (() -> Unit)?,
  onReturnToGame: () -> Unit,
  onAnswer: () -> Unit,
  onDecline: () -> Unit,
  onOpenSmsReply: () -> Unit,
  onSilence: () -> Unit,
  onEndCall: () -> Unit,
  onSelectPhoneAccount: (PhoneAccountHandle) -> Unit,
  onToggleMute: () -> Unit,
  onToggleSpeaker: () -> Unit,
  onSelectBluetooth: () -> Unit,
  onToggleHold: () -> Unit,
  onSwapCalls: () -> Unit,
  onMergeCalls: () -> Unit,
  onAddCall: () -> Unit,
  onToggleRecord: () -> Unit,
  onTogglePauseResumeRecord: () -> Unit,
  onPlayDtmf: (Char) -> Unit,
  onStopDtmf: () -> Unit,
  visualElements: Map<VisualElementId, VisualElementConfig> = emptyMap(),
  editModifier: (VisualElementId) -> Modifier = { Modifier }
) {
  val sonic = LocalSonicColors.current
  val isRinging = primary.state == Call.STATE_RINGING
  val isSelectAccount = primary.state == Call.STATE_SELECT_PHONE_ACCOUNT
  val primaryTextColor = if (sonic.themeConfig.isDark) Color.White else MaterialTheme.colorScheme.onBackground

  val photoEl = visualElements[VisualElementId.CALLER_PHOTO]
  val nameEl = visualElements[VisualElementId.CALLER_NAME]
  val numberEl = visualElements[VisualElementId.CALLER_NUMBER]
  val statusEl = visualElements[VisualElementId.CALL_STATUS]
  val incomingLabelEl = visualElements[VisualElementId.INCOMING_LABEL]
  val simEl = visualElements[VisualElementId.SIM_BADGE]
  val durationEl = visualElements[VisualElementId.CALL_DURATION]
  val acceptEl = visualElements[VisualElementId.ACCEPT_BUTTON]
  val declineEl = visualElements[VisualElementId.DECLINE_BUTTON]

  val showPhoto = callLayout.showCallerPhoto && (incomingProfile?.showCallerPhoto ?: true) && (photoEl?.visible ?: true)
  val showName = callLayout.showCallerName && (nameEl?.visible ?: true)
  val showNumber = callLayout.showCallerNumber &&
    (incomingProfile?.showCallerNumber ?: true) &&
    !(incomingProfile?.privacyHideNumber ?: false) &&
    (numberEl?.visible ?: true)
  val showSim = callLayout.showExtraInfo && (incomingProfile?.showSimBadge ?: true) && (simEl?.visible ?: true)
  val showSpam = callLayout.showExtraInfo && (incomingProfile?.showSpamBadge ?: true)
  val showStatus = callLayout.showCallStatus && ((if (isRinging) incomingLabelEl?.visible else statusEl?.visible) ?: true)

  val callerNameStyle = sonic.textStyleFor(
    TextElementId.CALLER_NAME,
    MaterialTheme.typography.headlineMedium,
    settings.contactFont.toFontFamily(),
    nameEl?.textColorArgb?.let { Color(it) } ?: callLayout.nameColorArgb?.let { Color(it) } ?: primaryTextColor
  )
  val callerNumberStyle = sonic.textStyleFor(
    TextElementId.CALLER_NUMBER,
    MaterialTheme.typography.titleMedium,
    settings.numberFont.toFontFamily(),
    numberEl?.textColorArgb?.let { Color(it) } ?: callLayout.numberColorArgb?.let { Color(it) } ?: Color(0xFFA6B0BE)
  )
  val activeStatusEl = if (isRinging) incomingLabelEl ?: statusEl else statusEl
  val callStatusStyle = sonic.textStyleFor(
    if (isRinging) TextElementId.INCOMING_LABEL else TextElementId.CALL_STATUS,
    MaterialTheme.typography.titleMedium,
    settings.numberFont.toFontFamily(),
    activeStatusEl?.textColorArgb?.let { Color(it) } ?: callLayout.statusColorArgb?.let { Color(it) } ?: Color(resolvedTheme.accentColorArgb)
  )

  fun mergeButtonConfig(base: ButtonStyleConfig?, el: VisualElementConfig?, id: String): ButtonStyleConfig? {
    if (base == null && el == null) return null
    val src = base ?: ButtonStyleConfig(id = id)
    if (el == null) return src
    return src.copy(
      labelText = el.labelOverride.ifBlank { src.labelText },
      bgColorArgb = el.bgColorArgb ?: if (el.gradientEnabled) el.gradientStartArgb else src.bgColorArgb,
      textColorArgb = el.textColorArgb ?: el.iconTintArgb ?: src.textColorArgb,
      borderColorArgb = el.borderColorArgb,
      borderWidthDp = el.borderWidthDp,
      cornerRadiusDp = el.cornerRadiusDp.coerceIn(4, 64),
      alpha = el.alpha,
      shadowDp = el.shadowDp,
      offsetXDp = el.xDp * 0.15f,
      offsetYDp = el.yDp * 0.08f,
      visible = el.visible
    )
  }

  val answerBtnCfg = mergeButtonConfig(resolvedTheme.buttons["answer_btn"], acceptEl, "answer_btn")
  val declineBtnCfg = mergeButtonConfig(resolvedTheme.buttons["decline_btn"], declineEl, "decline_btn")
  val answerColor = acceptEl?.bgColorArgb?.let { Color(it) }
    ?: (if (acceptEl?.gradientEnabled == true) Color(acceptEl.gradientStartArgb) else null)
    ?: answerBtnCfg?.bgColorArgb?.let { Color(it) }
    ?: sonic.callGreen
  val declineColor = declineEl?.bgColorArgb?.let { Color(it) }
    ?: (if (declineEl?.gradientEnabled == true) Color(declineEl.gradientStartArgb) else null)
    ?: declineBtnCfg?.bgColorArgb?.let { Color(it) }
    ?: sonic.declineRed
  val endOverride = resolvedTheme.buttons["end_btn"]
  val endColor = endOverride?.bgColorArgb?.let { Color(it) } ?: sonic.declineRed

  // Safe visual transform helper applying user-edited offset/rotation/alpha to real & demo call elements
  fun Modifier.applyElementTransform(el: VisualElementConfig?): Modifier {
    if (el == null) return this
    val relX = el.xDp - el.id.defaultX
    val relY = el.yDp - el.id.defaultY
    return this
      .offset { IntOffset(relX.dp.roundToPx(), relY.dp.roundToPx()) }
      .graphicsLayer {
        rotationZ = el.rotationDeg
        alpha = el.alpha
      }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 12.dp, vertical = 12.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      if (!forceFullScreen) {
        IconButton(onClick = onCollapseToCompact) {
          Icon(Icons.Default.ExpandLess, contentDescription = "Compact mode", tint = primaryTextColor)
        }
      } else {
        Spacer(Modifier.size(48.dp))
      }
      if (showSim) {
        primary.simLabel?.let { sim ->
          Box(
            modifier = Modifier
              .applyElementTransform(simEl).then(editModifier(VisualElementId.SIM_BADGE))
              .then(
                if (simEl != null && (simEl.bgColorArgb != null || simEl.gradientEnabled || simEl.glowRadiusDp > 0.5f)) {
                  Modifier.applyVisualElementBox(
                    el = simEl,
                    fallbackBg = Color(0xFF1A1C20),
                    lowRamMode = settings.lowRamMode
                  )
                } else {
                  Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF1A1C20).copy(alpha = 0.85f))
                    .border(1.dp, Color(resolvedTheme.accentColorArgb).copy(alpha = 0.45f), RoundedCornerShape(50))
                }
              )
          ) {
            Text(
              text = simEl?.labelOverride?.ifBlank { sim } ?: sim,
              style = MaterialTheme.typography.labelSmall,
              color = simEl?.textColorArgb?.let { Color(it) } ?: Color.White,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
            )
          }
        }
      }
      if (!isRinging) {
        TextButton(onClick = onReturnToGame) {
          Text("Minimize", color = Color(0xFFB4BCC8))
        }
      } else {
        Spacer(Modifier.size(48.dp))
      }
    }

    // Upper caller identity zone supports smooth Liquid Glass upward drag-to-minimize when ringing
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .then(dragUpModifier),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      if (showPhoto) {
        val photoSize = (photoEl?.widthDp ?: 96f).coerceIn(64f, 168f).dp
        Spacer(Modifier.height(14.dp))
        Box(
          modifier = Modifier
            .applyElementTransform(photoEl).then(editModifier(VisualElementId.CALLER_PHOTO))
            .then(
              if (photoEl != null && (photoEl.borderWidthDp > 0f || photoEl.glowRadiusDp > 0.5f || photoEl.shadowDp > 0 || photoEl.gradientEnabled)) {
                Modifier.applyVisualElementBox(
                  el = photoEl,
                  fallbackBg = Color.Transparent,
                  lowRamMode = settings.lowRamMode,
                  forceTransparentBgIfUnset = true
                )
              } else Modifier
            )
            .padding(if ((photoEl?.borderWidthDp ?: 0f) > 1.5f) 3.dp else 0.dp)
        ) {
          ContactAvatar(
            name = primary.identity.displayName ?: primary.number,
            photoUri = primary.identity.photoUri,
            customPhoto = primary.identity.customPhoto,
            showPhoto = settings.showContactPhotosInCalls,
            size = photoSize
          )
        }
      }

      if (showName) {
        Spacer(Modifier.height(14.dp))
        val rawName = nameEl?.labelOverride?.takeIf { it.isNotBlank() } ?: when {
          !primary.identity.displayName.isNullOrBlank() -> primary.identity.displayName
          incomingProfile?.privacyHideNumber == true -> "Private Caller"
          else -> primary.number
        }
        val nameBoxMod = if (nameEl != null && (nameEl.bgColorArgb != null || nameEl.gradientEnabled || nameEl.glowRadiusDp > 0.5f || nameEl.borderWidthDp > 1.5f)) {
          Modifier
            .applyVisualElementBox(el = nameEl, fallbackBg = Color.Transparent, lowRamMode = settings.lowRamMode, forceTransparentBgIfUnset = true)
            .padding(horizontal = 14.dp, vertical = 4.dp)
        } else Modifier
        Box(modifier = Modifier.applyElementTransform(nameEl).then(editModifier(VisualElementId.CALLER_NAME)).then(nameBoxMod)) {
          Text(
            text = sonic.transformedText(TextElementId.CALLER_NAME, rawName),
            style = callerNameStyle,
            color = nameEl?.textColorArgb?.let { Color(it) } ?: callerNameStyle.color,
            fontSize = if (sonic.themeConfig.elementTypography.containsKey(TextElementId.CALLER_NAME)) callerNameStyle.fontSize else callLayout.nameSizeSp.sp,
            fontWeight = if (callLayout.nameBold) FontWeight.Bold else callerNameStyle.fontWeight
          )
        }
      }
      if (showNumber && !primary.identity.displayName.isNullOrBlank()) {
        val numBoxMod = if (numberEl != null && (numberEl.bgColorArgb != null || numberEl.gradientEnabled || numberEl.glowRadiusDp > 0.5f)) {
          Modifier
            .applyVisualElementBox(el = numberEl, fallbackBg = Color.Transparent, lowRamMode = settings.lowRamMode, forceTransparentBgIfUnset = true)
            .padding(horizontal = 12.dp, vertical = 3.dp)
        } else Modifier
        Box(modifier = Modifier.applyElementTransform(numberEl).then(editModifier(VisualElementId.CALLER_NUMBER)).then(numBoxMod)) {
          Text(
            text = numberEl?.labelOverride?.ifBlank { null } ?: sonic.transformedText(TextElementId.CALLER_NUMBER, primary.number),
            style = callerNumberStyle,
            color = numberEl?.textColorArgb?.let { Color(it) } ?: callerNumberStyle.color,
            fontSize = if (sonic.themeConfig.elementTypography.containsKey(TextElementId.CALLER_NUMBER)) callerNumberStyle.fontSize else callLayout.numberSizeSp.sp,
            fontWeight = if (callLayout.numberBold) FontWeight.SemiBold else callerNumberStyle.fontWeight
          )
        }
      }

      if (showStatus) {
        Spacer(Modifier.height(8.dp))
        val labelText = activeStatusEl?.labelOverride?.takeIf { it.isNotBlank() }
          ?: callStateLabel(primary.state, session.activeDurationSeconds)
        val statusBoxMod = if (activeStatusEl != null && (activeStatusEl.bgColorArgb != null || activeStatusEl.gradientEnabled || activeStatusEl.glowRadiusDp > 0.5f)) {
          Modifier
            .applyVisualElementBox(el = activeStatusEl, fallbackBg = Color.Transparent, lowRamMode = settings.lowRamMode, forceTransparentBgIfUnset = true)
            .padding(horizontal = 12.dp, vertical = 4.dp)
        } else Modifier
        Box(modifier = Modifier.applyElementTransform(activeStatusEl).then(editModifier(if (isRinging) VisualElementId.INCOMING_LABEL else VisualElementId.CALL_STATUS)).then(statusBoxMod)) {
          Text(
            text = if (isRinging) sonic.transformedText(TextElementId.INCOMING_LABEL, labelText) else sonic.transformedText(TextElementId.CALL_STATUS, labelText),
            style = callStatusStyle,
            color = activeStatusEl?.textColorArgb?.let { Color(it) } ?: callStatusStyle.color,
            fontSize = if (sonic.themeConfig.elementTypography.containsKey(if (isRinging) TextElementId.INCOMING_LABEL else TextElementId.CALL_STATUS)) callStatusStyle.fontSize else callLayout.statusSizeSp.sp,
            fontWeight = if (callLayout.statusBold) FontWeight.SemiBold else callStatusStyle.fontWeight
          )
        }
      }

      if (!isRinging && primary.state == Call.STATE_ACTIVE && (durationEl?.visible ?: true)) {
        Spacer(Modifier.height(4.dp))
        Text(
          text = PhoneNumberUtils.formatCallTimer(session.activeDurationSeconds),
          style = MaterialTheme.typography.labelLarge,
          color = durationEl?.textColorArgb?.let { Color(it) } ?: Color(resolvedTheme.accentColorArgb),
          modifier = Modifier.applyElementTransform(durationEl).then(editModifier(VisualElementId.CALL_DURATION))
        )
      }

      if (showSpam) {
        Spacer(Modifier.height(8.dp))
        CallerIdBadge(source = primary.identity.source, spamStatus = primary.identity.spamStatus)
        primary.identity.externalStatusNote?.let { note ->
          Spacer(Modifier.height(4.dp))
          Text(note, style = MaterialTheme.typography.labelSmall, color = Color(0xFF9AA0A6))
        }
      }
      if (dragUpHintVisible) {
        Spacer(Modifier.height(6.dp))
        Text(
          text = "Drag up to minimize into Liquid Pill",
          style = MaterialTheme.typography.labelSmall,
          color = Color(0xFF90A4AE)
        )
      }
    }

    secondary?.let { sec ->
      Spacer(Modifier.height(10.dp))
      LiquidGlassSurface(
        cornerRadius = 16.dp,
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "On Hold: ${sec.identity.displayName ?: sec.number}",
            style = MaterialTheme.typography.bodyMedium,
            color = primaryTextColor
          )
          TextButton(onClick = onSwapCalls) { Text("Swap") }
        }
      }
    }

    if (recordingState.isRecording && settings.recordingConsentBanner) {
      Spacer(Modifier.height(8.dp))
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = sonic.declineRed.copy(alpha = 0.14f),
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, sonic.declineRed.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = if (recordingState.isPaused) {
                "Paused (${PhoneNumberUtils.formatDuration(recordingState.elapsedSeconds)})"
              } else {
                "Recording (${PhoneNumberUtils.formatDuration(recordingState.elapsedSeconds)})"
              },
              style = MaterialTheme.typography.labelLarge,
              color = sonic.declineRed
            )
            recordingState.statusMessage?.let { msg ->
              Text(msg, style = MaterialTheme.typography.labelSmall, color = Color(0xFF9AA0A6))
            }
          }
          TextButton(
            onClick = onTogglePauseResumeRecord,
            modifier = Modifier.testTag("incall_pause_resume_recording_btn")
          ) {
            Text(if (recordingState.isPaused) "Resume" else "Pause", color = Color.White)
          }
        }
      }
    } else {
      recordingState.statusMessage?.let { msg ->
        Spacer(Modifier.height(8.dp))
        Text(
          text = msg,
          style = MaterialTheme.typography.labelSmall,
          color = Color(0xFF9AA0A6)
        )
      }
    }

    Spacer(Modifier.weight(1f))

    if (showDtmf && !isRinging) {
      DtmfKeypadOverlay(onPlay = onPlayDtmf, onStop = onStopDtmf)
      Spacer(Modifier.height(14.dp))
    }

    if (isSelectAccount) {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Text("Select SIM Card", style = MaterialTheme.typography.titleMedium, color = primaryTextColor)
        availableSims.forEach { sim ->
          val handle = sim.phoneAccountHandle ?: return@forEach
          LiquidGlassSurface(
            cornerRadius = 18.dp,
            accentTint = Color(sim.colorArgb),
            onClick = { onSelectPhoneAccount(handle) },
            modifier = Modifier
              .widthIn(max = 360.dp)
              .fillMaxWidth()
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              Icon(Icons.Default.SimCard, contentDescription = null, tint = Color(sim.colorArgb))
              Column(modifier = Modifier.weight(1f)) {
                Text(sim.displayName, style = MaterialTheme.typography.titleSmall, color = Color.White)
                Text(sim.carrierName, style = MaterialTheme.typography.labelSmall, color = Color(0xFF9AA0A6))
              }
            }
          }
        }
        Spacer(Modifier.height(8.dp))
        StyledCallActionButton(
          config = endOverride ?: ButtonStyleConfig(id = "end_btn", heightDp = 68, shape = com.example.sonicdialer.theme.DialpadShapeStyle.CIRCLE),
          fallbackLabel = "End",
          fallbackIcon = Icons.Default.CallEnd,
          fallbackBgColor = endColor,
          fallbackContentColor = Color.White,
          lowRamMode = settings.lowRamMode,
          reduceMotion = reduceMotion,
          testTagName = "end_call_button",
          onClick = onEndCall
        )
      }
    } else if (isRinging) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
      ) {
        TextButton(onClick = onSilence) {
          Icon(Icons.AutoMirrored.Filled.VolumeOff, contentDescription = null, tint = primaryTextColor)
          Spacer(Modifier.width(6.dp))
          Text(if (session.isRingerSilenced) "Silenced" else "Silence", color = primaryTextColor)
        }
        TextButton(onClick = onOpenSmsReply) {
          Icon(Icons.AutoMirrored.Filled.Message, contentDescription = null, tint = primaryTextColor)
          Spacer(Modifier.width(6.dp))
          Text("Reply SMS", color = primaryTextColor)
        }
        if (onPinchMinimize != null) {
          TextButton(onClick = onPinchMinimize) {
            Text("Compact", color = primaryTextColor)
          }
        }
      }
      IncomingProtectedControls(
        answerMode = settings.answerGestureMode,
        declineMode = settings.declineGestureMode,
        sensitivity = settings.gestureSensitivity,
        callColor = answerColor,
        declineColor = declineColor,
        onAnswer = onAnswer,
        onDecline = onDecline,
        answerConfig = answerBtnCfg,
        declineConfig = declineBtnCfg,
        showAcceptButton = callLayout.showAcceptButton,
        showDeclineButton = callLayout.showDeclineButton,
        rowSpacingDp = callLayout.buttonRowSpacingDp,
        lowRamMode = settings.lowRamMode,
        reduceMotion = reduceMotion
      )
    } else if (!session.areControlsVisible) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Text(
          text = "Call controls hidden by hardware button shortcut",
          style = MaterialTheme.typography.labelMedium,
          color = Color(0xFF9AA0A6)
        )
        StyledCallActionButton(
          config = endOverride ?: ButtonStyleConfig(id = "end_btn", heightDp = 70, shape = com.example.sonicdialer.theme.DialpadShapeStyle.CIRCLE),
          fallbackLabel = "End",
          fallbackIcon = Icons.Default.CallEnd,
          fallbackBgColor = endColor,
          fallbackContentColor = Color.White,
          lowRamMode = settings.lowRamMode,
          reduceMotion = reduceMotion,
          testTagName = "end_call_button",
          onClick = onEndCall
        )
      }
    } else {
      val hasBluetooth = (session.audioState.supportedRoutes and CallAudioState.ROUTE_BLUETOOTH) != 0
      Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
          CallGridButton(
            icon = if (session.audioState.isMuted) Icons.Default.MicOff else Icons.Default.Mic,
            label = "Mute",
            active = session.audioState.isMuted,
            onClick = onToggleMute
          )
          CallGridButton(
            icon = Icons.Default.Dialpad,
            label = "Keypad",
            active = showDtmf,
            onClick = onToggleDtmf
          )
          CallGridButton(
            icon = Icons.AutoMirrored.Filled.VolumeUp,
            label = "Speaker",
            active = session.audioState.route == CallAudioState.ROUTE_SPEAKER,
            onClick = onToggleSpeaker
          )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
          CallGridButton(
            icon = if (primary.state == Call.STATE_HOLDING) Icons.Default.PlayArrow else Icons.Default.Pause,
            label = if (primary.state == Call.STATE_HOLDING) "Resume" else "Hold",
            active = primary.state == Call.STATE_HOLDING,
            enabled = primary.canHold,
            onClick = onToggleHold
          )
          CallGridButton(
            icon = Icons.Default.BluetoothAudio,
            label = "Bluetooth",
            active = session.audioState.route == CallAudioState.ROUTE_BLUETOOTH,
            enabled = hasBluetooth,
            onClick = onSelectBluetooth
          )
          CallGridButton(
            icon = if (recordingState.isRecording) Icons.Default.Stop else Icons.Default.FiberManualRecord,
            label = when {
              recordingState.isRecording -> "Stop Rec"
              !settings.callRecordingEnabled -> "Rec Off"
              else -> "Record"
            },
            active = recordingState.isRecording,
            enabled = settings.callRecordingEnabled || recordingState.isRecording,
            onClick = onToggleRecord
          )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
          CallGridButton(
            icon = Icons.Default.AddIcCall,
            label = "Add Call",
            active = false,
            onClick = onAddCall
          )
          if (recordingState.isRecording) {
            CallGridButton(
              icon = if (recordingState.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
              label = if (recordingState.isPaused) "Resume Rec" else "Pause Rec",
              active = recordingState.isPaused,
              onClick = onTogglePauseResumeRecord
            )
          }
          if (session.calls.size >= 2) {
            CallGridButton(
              icon = Icons.AutoMirrored.Filled.CallSplit,
              label = "Swap",
              active = false,
              onClick = onSwapCalls
            )
            CallGridButton(
              icon = Icons.AutoMirrored.Filled.CallMerge,
              label = "Merge",
              active = false,
              onClick = onMergeCalls
            )
          }
        }

        Spacer(Modifier.height(6.dp))
        StyledCallActionButton(
          config = endOverride ?: ButtonStyleConfig(id = "end_btn", heightDp = 70, shape = com.example.sonicdialer.theme.DialpadShapeStyle.CIRCLE),
          fallbackLabel = "End",
          fallbackIcon = Icons.Default.CallEnd,
          fallbackBgColor = endColor,
          fallbackContentColor = Color.White,
          lowRamMode = settings.lowRamMode,
          reduceMotion = reduceMotion,
          testTagName = "end_call_button",
          onClick = onEndCall
        )
      }
    }
    Spacer(Modifier.height(14.dp))
  }
}

@Composable
private fun CompactRoundIcon(
  icon: ImageVector,
  label: String,
  active: Boolean,
  activeTint: Color = Color.White,
  enabled: Boolean = true,
  onClick: () -> Unit
) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Box(
      modifier = Modifier
        .size(46.dp)
        .clip(CircleShape)
        .background(
          when {
            !enabled -> Color(0xFF14161A)
            active -> activeTint
            else -> Color(0xFF1F2227)
          }
        )
        .clickable(enabled = enabled, onClick = onClick),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = when {
          !enabled -> Color(0xFF555961)
          active && activeTint == Color.White -> Color.Black
          else -> Color.White
        },
        modifier = Modifier.size(22.dp)
      )
    }
    Spacer(Modifier.height(3.dp))
    Text(label, style = MaterialTheme.typography.labelSmall, color = if (enabled) Color(0xFF9AA0A6) else Color(0xFF555961))
  }
}

@Composable
private fun CallGridButton(
  icon: ImageVector,
  label: String,
  active: Boolean,
  enabled: Boolean = true,
  onClick: () -> Unit
) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    LiquidGlassSurface(
      shape = CircleShape,
      baseColor = when {
        !enabled -> Color(0xFF121417)
        active -> Color.White
        else -> Color(0xFF1C232E)
      },
      glassOpacityOverride = if (active) 0.96f else 0.72f,
      onClick = if (enabled) onClick else null,
      modifier = Modifier.size(62.dp)
    ) {
      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = label,
          tint = when {
            !enabled -> Color(0xFF555961)
            active -> Color.Black
            else -> Color.White
          },
          modifier = Modifier.size(26.dp)
        )
      }
    }
    Spacer(Modifier.height(6.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = if (enabled) Color(0xFFD0D4DA) else Color(0xFF555961)
    )
  }
}

@Composable
private fun DtmfKeypadOverlay(
  onPlay: (Char) -> Unit,
  onStop: () -> Unit
) {
  val rows = listOf(
    listOf('1', '2', '3'),
    listOf('4', '5', '6'),
    listOf('7', '8', '9'),
    listOf('*', '0', '#')
  )
  Column(
    modifier = Modifier
      .widthIn(max = 300.dp)
      .fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    rows.forEach { row ->
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        row.forEach { ch ->
          LiquidGlassSurface(
            shape = CircleShape,
            baseColor = Color(0xFF1A1D22),
            onClick = {
              onPlay(ch)
              onStop()
            },
            modifier = Modifier.size(56.dp)
          ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
              Text(ch.toString(), color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Medium)
            }
          }
        }
      }
    }
  }
}

private fun callStateLabel(state: Int, durationSecs: Long): String {
  return when (state) {
    Call.STATE_RINGING -> "Incoming call"
    Call.STATE_NEW, Call.STATE_DIALING, Call.STATE_CONNECTING -> "Calling..."
    Call.STATE_SELECT_PHONE_ACCOUNT -> "Choose SIM..."
    Call.STATE_HOLDING -> "On hold"
    Call.STATE_DISCONNECTING -> "Ending..."
    Call.STATE_DISCONNECTED -> "Disconnected"
    Call.STATE_ACTIVE -> PhoneNumberUtils.formatCallTimer(durationSecs)
    else -> "Call"
  }
}
