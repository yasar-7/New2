package com.example.sonicdialer.ui.components

import android.telecom.Call
import android.telecom.CallAudioState
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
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
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.sonicdialer.telecom.CallSessionState
import com.example.sonicdialer.theme.ThemeTargetScreen
import com.example.sonicdialer.util.PhoneNumberUtils
import com.example.ui.theme.LocalSonicColors
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

private enum class IslandExitAction { END, DECLINE }

/**
 * Super-premium Liquid Glass Dynamic Island call pill.
 *
 * Arrival: the island is born as a tiny capsule at the top edge and springs
 * open with a liquid overshoot, caller details fading in as it expands.
 * Ringing: soft pulse rings breathe around the call badge and answer button.
 * Call cut: tapping end/decline first collapses the island back into a small
 * capsule (scale + fade + rise) and only then disconnects, so ending a call
 * feels like the island gracefully swallowing itself instead of vanishing.
 * Drag-to-dustbin visual dismissal hides ONLY the pill; the call stays alive.
 */
@Composable
fun DynamicCallPill(
  session: CallSessionState,
  onOpenCallScreen: () -> Unit,
  onToggleMute: () -> Unit,
  onToggleSpeaker: () -> Unit,
  onEndCall: () -> Unit,
  onAnswer: () -> Unit = {},
  onDecline: () -> Unit = {},
  desiredExpanded: Boolean? = null,
  onExpandedChanged: ((Boolean) -> Unit)? = null,
  onDragStateChanged: ((dragging: Boolean, dragDeltaY: Float) -> Unit)? = null,
  onDismissToDustbin: (() -> Unit)? = null,
  onLongPressCustomize: (() -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  val primary = session.primaryCall ?: return
  val sonic = LocalSonicColors.current
  val themeCfg = sonic.themeConfig
  val resolvedIsland = remember(themeCfg) { themeCfg.resolveForScreen(ThemeTargetScreen.DYNAMIC_ISLAND) }
  val isRinging = primary.state == Call.STATE_RINGING
  val isDisconnecting = primary.state == Call.STATE_DISCONNECTING
  val reduceMotion = sonic.settings.lowRamMode ||
    sonic.settings.perfReduceMotion ||
    (sonic.settings.gameModeEnabled && sonic.settings.gameModePauseHeavyAnimations)
  val defaultExpanded = !sonic.settings.dynamicIslandCompactDefault
  var expanded by remember(primary.callId) {
    mutableStateOf(desiredExpanded ?: defaultExpanded)
  }

  LaunchedEffect(desiredExpanded) {
    if (desiredExpanded != null) {
      expanded = desiredExpanded
    }
  }

  // ---- Arrival + exit choreography ----
  var arrived by remember(primary.callId) { mutableStateOf(reduceMotion) }
  LaunchedEffect(primary.callId) {
    if (!reduceMotion) {
      // One frame at capsule size so the spring has somewhere to grow from.
      delay(16)
      arrived = true
    }
  }
  var exitAction by remember(primary.callId) { mutableStateOf<IslandExitAction?>(null) }
  val exiting = exitAction != null || isDisconnecting

  LaunchedEffect(exitAction) {
    when (exitAction) {
      IslandExitAction.END -> {
        delay(if (reduceMotion) 0 else 360)
        onEndCall()
      }
      IslandExitAction.DECLINE -> {
        delay(if (reduceMotion) 0 else 360)
        onDecline()
      }
      null -> Unit
    }
  }

  val arrivalProgress by animateFloatAsState(
    targetValue = when {
      exiting -> 0f
      arrived -> 1f
      else -> 0f
    },
    animationSpec = if (exiting) {
      tween(durationMillis = 340, easing = LinearEasing)
    } else {
      spring(stiffness = 190f, dampingRatio = 0.58f)
    },
    label = "dynamic_island_arrival"
  )

  // Ringing pulse shared by badge rings, status dot and answer button.
  val pulseTransition = rememberInfiniteTransition(label = "island_ring_pulse")
  val pulse by pulseTransition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1500, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "island_ring_pulse_progress"
  )

  var dragOffsetX by remember(primary.callId) { mutableFloatStateOf(0f) }
  var dragOffsetY by remember(primary.callId) { mutableFloatStateOf(0f) }

  val pillBg = Color(resolvedIsland.surfaceColorArgb)
  val pillAccent = Color(resolvedIsland.accentColorArgb)
  val pillCorner = themeCfg.dynamicIslandCornerRadiusDp.coerceIn(14, 36).dp
  val pillShape = RoundedCornerShape(pillCorner)

  val callerLabel = primary.identity.displayName?.takeIf { it.isNotBlank() } ?: primary.number
  val statusLabel = when {
    exiting -> "Ending call…"
    primary.state == Call.STATE_RINGING -> "Incoming call"
    primary.state == Call.STATE_DIALING ||
      primary.state == Call.STATE_CONNECTING ||
      primary.state == Call.STATE_NEW -> "Calling..."
    primary.state == Call.STATE_SELECT_PHONE_ACCOUNT -> "Select SIM"
    primary.state == Call.STATE_HOLDING -> "On hold"
    primary.state == Call.STATE_ACTIVE -> PhoneNumberUtils.formatCallTimer(session.activeDurationSeconds)
    else -> "Active"
  }

  val dragModifier = if (!isRinging && onDismissToDustbin != null) {
    Modifier.pointerInput(primary.callId) {
      detectDragGestures(
        onDragStart = {
          onDragStateChanged?.invoke(true, dragOffsetY)
        },
        onDrag = { change, dragAmount ->
          change.consume()
          dragOffsetX = (dragOffsetX + dragAmount.x).coerceIn(-180f, 180f)
          dragOffsetY = (dragOffsetY + dragAmount.y).coerceIn(-60f, 420f)
          onDragStateChanged?.invoke(true, dragOffsetY)
        },
        onDragEnd = {
          val shouldDismiss = dragOffsetY >= 190f
          onDragStateChanged?.invoke(false, 0f)
          dragOffsetX = 0f
          dragOffsetY = 0f
          if (shouldDismiss) {
            onDismissToDustbin()
          }
        },
        onDragCancel = {
          onDragStateChanged?.invoke(false, 0f)
          dragOffsetX = 0f
          dragOffsetY = 0f
        }
      )
    }
  } else {
    Modifier
  }

  LiquidGlassSurface(
    shape = pillShape,
    baseColor = pillBg,
    accentTint = pillAccent,
    glassOpacityOverride = themeCfg.dynamicIslandAlpha.coerceIn(0.45f, 0.96f),
    onLongPressCustomize = onLongPressCustomize,
    modifier = modifier
      .graphicsLayer {
        // Born as a capsule, springs open; on call cut it collapses back.
        val p = arrivalProgress
        scaleX = 0.62f + 0.38f * p
        scaleY = 0.48f + 0.52f * p
        alpha = (0.15f + 0.85f * p).coerceIn(0f, 1f)
        translationY = -34.dp.toPx() * (1f - p)
        transformOrigin = TransformOrigin(0.5f, 0f)
      }
      .offset { IntOffset(dragOffsetX.roundToInt(), dragOffsetY.roundToInt()) }
      .widthIn(max = 560.dp)
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 6.dp)
      .then(dragModifier)
      .testTag("dynamic_call_pill")
  ) {
    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clickable(onClick = onOpenCallScreen),
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Call badge with breathing pulse rings while ringing.
        Box(contentAlignment = Alignment.Center) {
          if (isRinging && !reduceMotion) {
            listOf(0f, 0.5f).forEach { phase ->
              val ringProgress = (pulse + phase) % 1f
              Box(
                modifier = Modifier
                  .size(34.dp)
                  .graphicsLayer {
                    val s = 1f + ringProgress * 0.85f
                    scaleX = s
                    scaleY = s
                    alpha = (1f - ringProgress) * 0.45f
                  }
                  .clip(CircleShape)
                  .border(1.5.dp, pillAccent, CircleShape)
              )
            }
          }
          Box(
            modifier = Modifier
              .size(34.dp)
              .shadow(8.dp, CircleShape, clip = false)
              .clip(CircleShape)
              .background(
                Brush.verticalGradient(
                  colors = listOf(
                    Color.White.copy(alpha = 0.28f),
                    pillAccent.copy(alpha = 0.20f),
                    pillAccent.copy(alpha = 0.08f)
                  )
                )
              )
              .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.PhoneInTalk,
              contentDescription = "Call indicator",
              tint = pillAccent,
              modifier = Modifier.size(18.dp)
            )
          }
        }

        Spacer(Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
              modifier = Modifier
                .size(7.dp)
                .graphicsLayer {
                  if (isRinging && !reduceMotion) {
                    val s = 1f + pulse * 0.55f
                    scaleX = s
                    scaleY = s
                    alpha = 1f - pulse * 0.35f
                  }
                }
                .clip(CircleShape)
                .background(if (isRinging) Color(0xFFFFB300) else pillAccent)
            )
            Text(
              text = callerLabel,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.SemiBold,
              color = Color.White,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
          Text(
            text = buildString {
              append(statusLabel)
              primary.simLabel?.let { append(" • $it") }
              if (!isRinging && session.audioState.isMuted) append(" • Muted")
            },
            style = MaterialTheme.typography.labelSmall,
            color = pillAccent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }

        if (isRinging) {
          PremiumIslandButton(
            icon = Icons.Default.CallEnd,
            contentDescription = "Decline Call",
            baseColor = sonic.declineRed,
            contentColor = Color.White,
            testTag = "dynamic_pill_decline_btn",
            onClick = { if (exitAction == null) exitAction = IslandExitAction.DECLINE }
          )
          Spacer(Modifier.width(8.dp))
          PremiumIslandButton(
            icon = Icons.Default.Call,
            contentDescription = "Answer Call",
            baseColor = sonic.callGreen,
            contentColor = Color.Black,
            testTag = "dynamic_pill_answer_btn",
            pulseScale = if (reduceMotion) 1f else 1f + (kotlin.math.sin(pulse * Math.PI * 2).toFloat() * 0.045f),
            onClick = onAnswer
          )
        } else {
          val expandRotation by animateFloatAsState(
            targetValue = if (expanded) 180f else 0f,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.6f),
            label = "dynamic_pill_expand_rotation"
          )
          IconButton(
            onClick = {
              val next = !expanded
              expanded = next
              onExpandedChanged?.invoke(next)
            },
            modifier = Modifier
              .size(48.dp)
              .testTag("dynamic_pill_expand_btn")
          ) {
            Icon(
              imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
              contentDescription = if (expanded) "Collapse call pill" else "Expand call pill",
              tint = Color(0xFFD0D8E4),
              modifier = Modifier.graphicsLayer { rotationZ = expandRotation * 0.35f }
            )
          }

          PremiumIslandButton(
            icon = Icons.Default.CallEnd,
            contentDescription = "End Call",
            baseColor = sonic.declineRed,
            contentColor = Color.White,
            testTag = "dynamic_pill_end_btn",
            onClick = { if (exitAction == null) exitAction = IslandExitAction.END }
          )
        }
      }

      AnimatedVisibility(
        visible = expanded && !isRinging && !exiting,
        enter = expandVertically(
          animationSpec = spring(stiffness = 260f, dampingRatio = 0.72f),
          expandFrom = Alignment.Top
        ) + fadeIn(tween(220)),
        exit = shrinkVertically(
          animationSpec = spring(stiffness = 320f, dampingRatio = 0.85f),
          shrinkTowards = Alignment.Top
        ) + fadeOut(tween(150))
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 2.dp),
          horizontalArrangement = Arrangement.SpaceEvenly,
          verticalAlignment = Alignment.CenterVertically
        ) {
          PillQuickAction(
            icon = if (session.audioState.isMuted) Icons.Default.MicOff else Icons.Default.Mic,
            label = if (session.audioState.isMuted) "Unmute" else "Mute",
            active = session.audioState.isMuted,
            accent = pillAccent,
            enterDelayMillis = 0,
            onClick = onToggleMute
          )
          PillQuickAction(
            icon = Icons.AutoMirrored.Filled.VolumeUp,
            label = "Speaker",
            active = session.audioState.route == CallAudioState.ROUTE_SPEAKER,
            accent = pillAccent,
            enterDelayMillis = 55,
            onClick = onToggleSpeaker
          )
          PillQuickAction(
            icon = Icons.Default.OpenInFull,
            label = "Call Screen",
            active = false,
            accent = pillAccent,
            enterDelayMillis = 110,
            onClick = onOpenCallScreen
          )
        }
      }
    }
  }
}

/** Glossy gradient call button with liquid press squash and soft coloured glow. */
@Composable
private fun PremiumIslandButton(
  icon: ImageVector,
  contentDescription: String,
  baseColor: Color,
  contentColor: Color,
  testTag: String,
  pulseScale: Float = 1f,
  onClick: () -> Unit
) {
  val interactionSource = remember { MutableInteractionSource() }
  val pressed by interactionSource.collectIsPressedAsState()
  val pressScale by animateFloatAsState(
    targetValue = if (pressed) 0.86f else 1f,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.5f),
    label = "premium_island_button_press"
  )
  Box(
    modifier = Modifier
      .size(42.dp)
      .graphicsLayer {
        val s = pressScale * pulseScale
        scaleX = s
        scaleY = s
      }
      .shadow(10.dp, CircleShape, clip = false, spotColor = baseColor, ambientColor = baseColor)
      .clip(CircleShape)
      .background(
        Brush.verticalGradient(
          colors = listOf(
            Color.White.copy(alpha = 0.42f),
            baseColor,
            baseColor.copy(alpha = 0.82f)
          )
        )
      )
      .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape)
      .clickable(
        interactionSource = interactionSource,
        indication = null,
        onClick = onClick
      )
      .testTag(testTag),
    contentAlignment = Alignment.Center
  ) {
    Icon(
      imageVector = icon,
      contentDescription = contentDescription,
      tint = contentColor,
      modifier = Modifier.size(19.dp)
    )
  }
}

@Composable
private fun PillQuickAction(
  icon: ImageVector,
  label: String,
  active: Boolean,
  accent: Color,
  enterDelayMillis: Int,
  onClick: () -> Unit
) {
  var shown by remember { mutableStateOf(false) }
  LaunchedEffect(Unit) {
    delay(enterDelayMillis.toLong())
    shown = true
  }
  val interactionSource = remember { MutableInteractionSource() }
  val pressed by interactionSource.collectIsPressedAsState()
  val pressScale by animateFloatAsState(
    targetValue = if (pressed) 0.92f else 1f,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.55f),
    label = "pill_quick_action_press"
  )
  AnimatedVisibility(
    visible = shown,
    enter = fadeIn(tween(240)) + slideInVertically(
      animationSpec = spring(stiffness = 300f, dampingRatio = 0.65f),
      initialOffsetY = { it / 2 }
    )
  ) {
    Row(
      modifier = Modifier
        .graphicsLayer {
          scaleX = pressScale
          scaleY = pressScale
        }
        .clip(RoundedCornerShape(18.dp))
        .background(
          if (active) {
            Brush.verticalGradient(listOf(Color.White, accent.copy(alpha = 0.55f)))
          } else {
            Brush.verticalGradient(
              listOf(Color.White.copy(alpha = 0.16f), Color.White.copy(alpha = 0.06f))
            )
          }
        )
        .border(
          1.dp,
          if (active) Color.White.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.22f),
          RoundedCornerShape(18.dp)
        )
        .clickable(
          interactionSource = interactionSource,
          indication = null,
          onClick = onClick
        )
        .padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = if (active) Color.Black else Color.White,
        modifier = Modifier.size(16.dp)
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = if (active) Color.Black else Color.White
      )
    }
  }
}
