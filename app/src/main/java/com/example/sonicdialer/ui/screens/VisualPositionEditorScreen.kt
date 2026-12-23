package com.example.sonicdialer.ui.screens

import kotlin.math.sin
import kotlin.math.cos
import kotlin.math.PI
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.calculateRotation
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitEachGesture
import android.net.Uri
import android.telecom.Call
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Gradient
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import com.example.sonicdialer.data.model.CallerIdSource
import com.example.sonicdialer.data.model.CallerIdentity
import com.example.sonicdialer.data.model.SpamStatus
import com.example.sonicdialer.sonicdialer.ui.call.FullScreenCallLayout
import com.example.sonicdialer.telecom.CallEntryUi
import com.example.sonicdialer.telecom.CallSessionState
import com.example.sonicdialer.telecom.RecordingState
import com.example.sonicdialer.theme.AnimationEventTarget
import com.example.sonicdialer.theme.ButtonStyleConfig
import com.example.sonicdialer.theme.CallScreenSlot
import com.example.sonicdialer.theme.ImageTransformConfig
import com.example.sonicdialer.theme.SonicThemeConfig
import com.example.sonicdialer.theme.ThemeAssetStorage
import com.example.sonicdialer.theme.ThemeTargetScreen
import com.example.sonicdialer.theme.VisualElementConfig
import com.example.sonicdialer.theme.VisualElementId
import com.example.sonicdialer.ui.components.ColorStudioSheet
import com.example.sonicdialer.ui.components.PositionGridMath
import com.example.sonicdialer.ui.components.ThemeBackgroundImageLayer
import com.example.sonicdialer.ui.components.VisualElementStyleHelper
import com.example.sonicdialer.ui.components.VisualElementStyleHelper.applyVisualElementBox
import com.example.sonicdialer.ui.components.VisualElementStyleHelper.safeVisualBlur
import com.example.sonicdialer.ui.components.VisualElementStyleHelper.visualOverlays
import com.example.sonicdialer.ui.components.rememberTimelineAnimationState
import com.example.ui.theme.LocalSonicColors
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.roundToInt

private val EDITOR_ACCENT = Color(0xFFD6D3CE)
private val CAPCUT_SURFACE = Color(0xFF111317)
private val CAPCUT_TRACK_BG = Color(0xFF181B21)

private enum class EditorCanvasMode(val label: String, val elements: List<VisualElementId>) {
  INCOMING(
    "Incoming",
    listOf(
      VisualElementId.BACKGROUND_WALLPAPER,
      VisualElementId.SIM_BADGE,
      VisualElementId.INCOMING_LABEL,
      VisualElementId.CALLER_PHOTO,
      VisualElementId.CALLER_NAME,
      VisualElementId.CALLER_NUMBER,
      VisualElementId.CALL_STATUS,
      VisualElementId.DECLINE_BUTTON,
      VisualElementId.ACCEPT_BUTTON
    )
  ),
  OUTGOING(
    "Outgoing",
    listOf(
      VisualElementId.BACKGROUND_WALLPAPER,
      VisualElementId.SIM_BADGE,
      VisualElementId.CALLER_PHOTO,
      VisualElementId.CALLER_NAME,
      VisualElementId.CALLER_NUMBER,
      VisualElementId.CALL_STATUS,
      VisualElementId.DECLINE_BUTTON
    )
  ),
  ACTIVE(
    "Active",
    listOf(
      VisualElementId.BACKGROUND_WALLPAPER,
      VisualElementId.SIM_BADGE,
      VisualElementId.CALLER_PHOTO,
      VisualElementId.CALLER_NAME,
      VisualElementId.CALL_STATUS,
      VisualElementId.CALL_DURATION,
      VisualElementId.DECLINE_BUTTON
    )
  ),
  DIAL_PAD(
    "Dial Pad",
    listOf(
      VisualElementId.BACKGROUND_WALLPAPER,
      VisualElementId.DIAL_PAD_GRID,
      VisualElementId.CALL_BUTTON,
      VisualElementId.DELETE_BUTTON
    )
  ),
  ISLAND(
    "Island",
    listOf(
      VisualElementId.BACKGROUND_WALLPAPER,
      VisualElementId.DYNAMIC_ISLAND,
      VisualElementId.NOTIFICATION_BANNER,
      VisualElementId.ACCEPT_BUTTON,
      VisualElementId.DECLINE_BUTTON
    )
  ),
  CONTACTS(
    "Contacts",
    listOf(
      VisualElementId.BACKGROUND_WALLPAPER,
      VisualElementId.CALLER_PHOTO,
      VisualElementId.CALLER_NAME,
      VisualElementId.CALLER_NUMBER,
      VisualElementId.CALL_BUTTON
    )
  ),
  RECENTS(
    "Recents",
    listOf(
      VisualElementId.BACKGROUND_WALLPAPER,
      VisualElementId.CALLER_NAME,
      VisualElementId.CALLER_NUMBER,
      VisualElementId.CALL_STATUS,
      VisualElementId.CALL_BUTTON
    )
  )
}

private enum class EditorDrawerTool { NONE, EDIT, TEXT, OVERLAY, LAYOUT }

private data class SampleContactSimulation(
  val name: String,
  val number: String,
  val status: String,
  val badge: String
)

private val SAMPLE_SIMULATIONS = listOf(
  SampleContactSimulation("Priya Raman", "+91 98401 44210", "Incoming • SIM 1", "VIP Contact"),
  SampleContactSimulation("Suspicious Caller", "+91 140 908 1122", "Suspected Spam", "SONIC Shield"),
  SampleContactSimulation("Arjun Karthik", "+91 94431 77890", "01:42 • HD Voice", "Work")
)

private val TRACK_ACCENTS = listOf(
  Color(0xFFD6D3CE),
  Color(0xFF9FB0C3),
  Color(0xFF9DB29F),
  Color(0xFFC49A93),
  Color(0xFFAFA6BC),
  Color(0xFFC3AE8C),
  Color(0xFFB89CA6)
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VisualPositionEditorScreen(
  activeTheme: SonicThemeConfig,
  initialScreen: ThemeTargetScreen,
  canUndo: Boolean,
  canRedo: Boolean,
  onUndo: () -> Unit,
  onRedo: () -> Unit,
  onUpdateButton: (ThemeTargetScreen, String, (ButtonStyleConfig) -> ButtonStyleConfig) -> Unit,
  onResetScreen: (ThemeTargetScreen) -> Unit,
  onApplyScreenGlobally: (ThemeTargetScreen) -> Unit,
  onBack: () -> Unit,
  onUpdateTheme: (SonicThemeConfig) -> Unit = {},
  onEditStart: () -> Unit = {},
  onEditEnd: () -> Unit = {},
  modifier: Modifier = Modifier
) {
  val initialSnapshot = remember { activeTheme }
  var hasUnsavedEdits by remember { mutableStateOf(false) }

  val handleCancelAndRevert = {
    if (hasUnsavedEdits) {
      onUpdateTheme(initialSnapshot)
    }
    onBack()
  }
  BackHandler(onBack = handleCancelAndRevert)

  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val sonic = LocalSonicColors.current
  val density = LocalDensity.current
  val config = LocalConfiguration.current

  var canvasMode by remember(initialScreen) {
    mutableStateOf(
      when (initialScreen) {
        ThemeTargetScreen.DIAL_PAD -> EditorCanvasMode.DIAL_PAD
        ThemeTargetScreen.DYNAMIC_ISLAND -> EditorCanvasMode.ISLAND
        ThemeTargetScreen.OUTGOING_CALL -> EditorCanvasMode.OUTGOING
        ThemeTargetScreen.ACTIVE_CALL -> EditorCanvasMode.ACTIVE
        else -> EditorCanvasMode.INCOMING
      }
    )
  }
  var selectedElementId by remember(canvasMode) {
    mutableStateOf(canvasMode.elements.firstOrNull { it != VisualElementId.BACKGROUND_WALLPAPER } ?: VisualElementId.CALLER_PHOTO)
  }
  var snapToGrid by remember { mutableStateOf(true) }
  var showBeforeAfter by remember { mutableStateOf(false) }
  var playAnimation by remember { mutableStateOf(false) }
  var animTrigger by remember { mutableIntStateOf(0) }
  var sampleIdx by remember { mutableIntStateOf(0) }
  var showDemoCall by remember { mutableStateOf(true) }
  var expandedCanvas by remember { mutableStateOf(true) }
  var samplePhotoPath by remember { mutableStateOf("") }
  var showCenterXGuide by remember { mutableStateOf(false) }
  var showCenterYGuide by remember { mutableStateOf(false) }
  var showModeMenu by remember { mutableStateOf(false) }
  var showSearchBar by remember { mutableStateOf(false) }
  var layerQuery by remember { mutableStateOf("") }
  var activeDrawer by remember { mutableStateOf(EditorDrawerTool.NONE) }
  var showColorStudioSheet by remember { mutableStateOf(false) }
  var colorStudioInitialTab by remember { mutableIntStateOf(0) }

  val samplePhotoPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
  ) { uri: Uri? ->
    if (uri != null) {
      scope.launch {
        ThemeAssetStorage.importPickedImage(context, uri, prefix = "preview_avatar").onSuccess {
          samplePhotoPath = it
        }
      }
    }
  }

  val bgPhotoPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
  ) { uri: Uri? ->
    if (uri != null) {
      scope.launch {
        ThemeAssetStorage.importPickedImage(context, uri, prefix = "call_bg").onSuccess { path ->
          val currentBg = activeTheme.resolveVisualElement(VisualElementId.BACKGROUND_WALLPAPER)
          val updated = VisualElementConfig.sanitize(
            currentBg.copy(
              bgImage = (currentBg.bgImage ?: ImageTransformConfig()).copy(imagePath = path)
            )
          )
          val nextMap = activeTheme.visualElements.toMutableMap().apply {
            put(VisualElementId.BACKGROUND_WALLPAPER, updated)
          }
          hasUnsavedEdits = true
          onUpdateTheme(activeTheme.copy(isBuiltIn = false, visualElements = nextMap))
        }
      }
    }
  }

  val displayedTheme = if (showBeforeAfter) initialSnapshot else activeTheme
  val targetScreen = when (canvasMode) {
    EditorCanvasMode.INCOMING -> ThemeTargetScreen.INCOMING_CALL
    EditorCanvasMode.OUTGOING -> ThemeTargetScreen.OUTGOING_CALL
    EditorCanvasMode.ACTIVE -> ThemeTargetScreen.ACTIVE_CALL
    EditorCanvasMode.DIAL_PAD -> ThemeTargetScreen.DIAL_PAD
    EditorCanvasMode.ISLAND -> ThemeTargetScreen.DYNAMIC_ISLAND
    EditorCanvasMode.CONTACTS -> ThemeTargetScreen.CONTACTS
    EditorCanvasMode.RECENTS -> ThemeTargetScreen.CALL_HISTORY
  }
  val resolvedScreen = remember(displayedTheme, targetScreen) {
    displayedTheme.resolveForScreen(targetScreen)
  }
  val selectedEl = remember(displayedTheme, selectedElementId) {
    displayedTheme.resolveVisualElement(selectedElementId)
  }

  fun updateVisualElement(id: VisualElementId, transform: (VisualElementConfig) -> VisualElementConfig) {
    if (showBeforeAfter) return
    val current = activeTheme.resolveVisualElement(id)
    val updated = VisualElementConfig.sanitize(transform(current))
    val nextMap = activeTheme.visualElements.toMutableMap().apply { put(id, updated) }
    hasUnsavedEdits = true
    onUpdateTheme(activeTheme.copy(isBuiltIn = false, visualElements = nextMap))
    val pairedBtnId = when (id) {
      VisualElementId.ACCEPT_BUTTON -> "answer_btn"
      VisualElementId.DECLINE_BUTTON -> "decline_btn"
      VisualElementId.CALL_BUTTON -> "dial_call_btn"
      else -> null
    }
    if (pairedBtnId != null) {
      onUpdateButton(targetScreen, pairedBtnId) { b ->
        b.copy(
          offsetXDp = updated.xDp,
          offsetYDp = updated.yDp * 0.25f,
          cornerRadiusDp = updated.cornerRadiusDp.coerceIn(4, 42),
          bgColorArgb = updated.bgColorArgb ?: b.bgColorArgb,
          textColorArgb = updated.textColorArgb ?: updated.iconTintArgb ?: b.textColorArgb,
          borderColorArgb = updated.borderColorArgb,
          borderWidthDp = updated.borderWidthDp,
          alpha = updated.alpha,
          visible = updated.visible
        )
      }
    }
  }

  // Gesture blocks outlive recompositions, so they must read the latest values through these.
  val latestUpdate by rememberUpdatedState<(VisualElementId, (VisualElementConfig) -> VisualElementConfig) -> Unit>(
    { id, transform -> updateVisualElement(id, transform) }
  )
  val latestTheme by rememberUpdatedState(activeTheme)
  DisposableEffect(Unit) { onDispose { onEditEnd() } }

  val animEvent = when (canvasMode) {
    EditorCanvasMode.INCOMING -> AnimationEventTarget.INCOMING_CALL
    EditorCanvasMode.OUTGOING -> AnimationEventTarget.OUTGOING_CALL
    EditorCanvasMode.ACTIVE -> AnimationEventTarget.CALL_SCREEN_OPEN
    EditorCanvasMode.ISLAND -> AnimationEventTarget.DYNAMIC_ISLAND_EXPAND
    EditorCanvasMode.DIAL_PAD, EditorCanvasMode.CONTACTS, EditorCanvasMode.RECENTS -> AnimationEventTarget.CALL_SCREEN_OPEN
  }
  val animPose = rememberTimelineAnimationState(
    config = displayedTheme.resolveTimelineAnimation(animEvent),
    enabled = playAnimation,
    triggerKey = animTrigger to canvasMode
  )
  val sample = SAMPLE_SIMULATIONS[sampleIdx % SAMPLE_SIMULATIONS.size]

  val visibleLayerList = remember(canvasMode, layerQuery) {
    val base = canvasMode.elements
    if (layerQuery.isBlank()) base else VisualElementId.entries.filter {
      it.label.contains(layerQuery.trim(), ignoreCase = true)
    }
  }
  val activeLayerIdx = (visibleLayerList.indexOf(selectedElementId) + 1).coerceAtLeast(1)

  // CapCut pure-black full-screen vertical layout
  Column(
    modifier = modifier
      .fillMaxSize()
      .background(Color.Black)
      .safeDrawingPadding()
  ) {
    // 1. CAPCUT TOP BAR: [X] [Search] ... [Mode ▾] [Teal Save]
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(54.dp)
        .padding(horizontal = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = handleCancelAndRevert,
          modifier = Modifier.testTag("visual_editor_back_btn")
        ) {
          Icon(Icons.Default.Close, contentDescription = "Cancel and close", tint = Color.White, modifier = Modifier.size(26.dp))
        }
        IconButton(
          onClick = { showSearchBar = !showSearchBar },
          modifier = Modifier.testTag("visual_editor_search_btn")
        ) {
          Icon(Icons.Default.Search, contentDescription = "Search layers", tint = Color.White, modifier = Modifier.size(24.dp))
        }
      }

      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFF1F2229),
            modifier = Modifier
              .clip(RoundedCornerShape(10.dp))
              .clickable { showModeMenu = true }
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(canvasMode.label, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
              Icon(Icons.Default.ArrowDropDown, contentDescription = "Switch screen mode", tint = Color.White, modifier = Modifier.size(18.dp))
            }
          }
          DropdownMenu(expanded = showModeMenu, onDismissRequest = { showModeMenu = false }) {
            EditorCanvasMode.entries.forEach { mode ->
              DropdownMenuItem(
                text = { Text(mode.label) },
                onClick = {
                  canvasMode = mode
                  showModeMenu = false
                }
              )
            }
          }
        }

        Button(
          onClick = {
            hasUnsavedEdits = false
            onBack()
          },
          colors = ButtonDefaults.buttonColors(containerColor = EDITOR_ACCENT),
          shape = RoundedCornerShape(10.dp),
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
          modifier = Modifier
            .height(36.dp)
            .testTag("visual_editor_save_btn")
        ) {
          Text("Save", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
      }
    }

    if (showSearchBar) {
      OutlinedTextField(
        value = layerQuery,
        onValueChange = { layerQuery = it },
        placeholder = { Text("Filter layers (photo, button, SIM, island...)") },
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 4.dp)
      )
    }

    // 2. DOMINANT PURE-BLACK VIEWPORT WITH CENTERED LIVE INTERACTIVE PHONE CANVAS
    Box(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .background(Color.Black),
      contentAlignment = Alignment.Center
    ) {
      val bgEl = displayedTheme.resolveVisualElement(VisualElementId.BACKGROUND_WALLPAPER)
      val phoneAspectW = if (expandedCanvas) 0.72f else 0.56f
      BoxWithConstraints(
        modifier = Modifier
          .fillMaxHeight(if (expandedCanvas) 0.96f else 0.80f)
          .fillMaxWidth(phoneAspectW)
          .clip(RoundedCornerShape(26.dp))
          .then(
            if (bgEl.visible && bgEl.gradientEnabled) {
              Modifier.background(
                VisualElementStyleHelper.backgroundBrush(
                  el = bgEl,
                  fallbackColor = Color(resolvedScreen.backgroundColorArgb),
                  widthPx = 800f,
                  heightPx = 1500f
                )
              )
            } else if (bgEl.visible && bgEl.bgColorArgb != null) {
              Modifier.background(Color(bgEl.bgColorArgb))
            } else if (displayedTheme.gradientEnabled) {
              Modifier.background(
                Brush.verticalGradient(
                  listOf(Color(displayedTheme.gradientStartArgb), Color(displayedTheme.gradientEndArgb))
                )
              )
            } else {
              Modifier.background(Color(resolvedScreen.backgroundColorArgb))
            }
          )
          .then(if (bgEl.visible) Modifier.visualOverlays(bgEl) else Modifier)
          .border(1.5.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(26.dp))
          .testTag("visual_editor_canvas")
      ) {
        val scaleFactor = (maxHeight.value / 720f).coerceIn(0.46f, 0.82f)

        if (bgEl.visible) {
          ThemeBackgroundImageLayer(
            transform = bgEl.bgImage ?: resolvedScreen.bgImage,
            lowRamMode = sonic.settings.lowRamMode,
            modifier = Modifier
              .safeVisualBlur(bgEl.blurDp, sonic.settings.lowRamMode)
              .graphicsLayer { alpha = bgEl.alpha }
          )
        }

        // Grid & center snap alignment guides
        Canvas(modifier = Modifier.fillMaxSize()) {
          val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
          if (snapToGrid) {
            drawLine(Color.White.copy(alpha = 0.08f), Offset(size.width / 2f, 0f), Offset(size.width / 2f, size.height), pathEffect = dash)
            drawLine(Color.White.copy(alpha = 0.08f), Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f), pathEffect = dash)
          }
          if (showCenterXGuide) {
            drawLine(EDITOR_ACCENT, Offset(size.width / 2f, 0f), Offset(size.width / 2f, size.height), strokeWidth = 2.5f)
          }
          if (showCenterYGuide) {
            drawLine(Color(0xFFFF4081), Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f), strokeWidth = 2.5f)
          }
        }

        val orderedLayers = canvasMode.elements
          .filter { it != VisualElementId.BACKGROUND_WALLPAPER }
          .map { displayedTheme.resolveVisualElement(it) }
          .sortedBy { it.zIndex }

        orderedLayers.forEach { el ->
          if (!el.visible && el.id != selectedElementId) return@forEach
          val isSelected = el.id == selectedElementId
          val minLabelWidth = when (el.id) {
            VisualElementId.INCOMING_LABEL -> 175f
            VisualElementId.SIM_BADGE -> 82f
            VisualElementId.CALLER_NAME -> 180f
            VisualElementId.CALLER_NUMBER -> 160f
            VisualElementId.CALL_STATUS, VisualElementId.CALL_DURATION -> 140f
            else -> 40f
          }
          val boxW = (el.widthDp * scaleFactor).coerceAtLeast(minLabelWidth * scaleFactor).coerceAtLeast(40f).dp
          val boxH = (el.heightDp * scaleFactor).coerceAtLeast(30f).dp
          val fallbackBg = when (el.id) {
            VisualElementId.ACCEPT_BUTTON, VisualElementId.CALL_BUTTON -> Color(displayedTheme.callButtonColorArgb)
            VisualElementId.DECLINE_BUTTON -> Color(displayedTheme.declineButtonColorArgb)
            VisualElementId.DYNAMIC_ISLAND, VisualElementId.NOTIFICATION_BANNER -> Color(displayedTheme.dynamicIslandBgArgb)
            VisualElementId.SIM_BADGE -> Color(0xFF1A1C20).copy(alpha = 0.85f)
            VisualElementId.DIAL_PAD_GRID -> Color(resolvedScreen.surfaceColorArgb)
            else -> Color.Transparent
          }

          Box(
            modifier = Modifier
              .align(Alignment.Center)
              .offset {
                val ox = with(density) { (el.xDp * scaleFactor).dp.toPx() }
                val oy = with(density) { (el.yDp * scaleFactor).dp.toPx() }
                IntOffset(ox.roundToInt(), oy.roundToInt())
              }
              .zIndex(el.zIndex.toFloat())
              .graphicsLayer {
                rotationZ = el.rotationDeg + if (playAnimation) animPose.rotationDeg else 0f
                scaleX = if (playAnimation) animPose.scaleX else 1f
                scaleY = if (playAnimation) animPose.scaleY else 1f
                alpha = (if (el.visible) el.alpha else 0.25f) * (if (playAnimation) animPose.alpha else 1f)
              }
              .size(width = boxW, height = boxH)
              .then(
                with(VisualElementStyleHelper) {
                  Modifier.applyVisualElementBox(
                    el = el,
                    fallbackBg = fallbackBg,
                    isSelected = isSelected,
                    lowRamMode = sonic.settings.lowRamMode,
                    scaleFactor = scaleFactor,
                    forceTransparentBgIfUnset = fallbackBg == Color.Transparent
                  )
                }
              )
              // One detector for move, pinch and rotate: two separate ones cancel each other.
              .pointerInput(el.id, canvasMode, snapToGrid, el.locked, showBeforeAfter) {
                awaitEachGesture {
                  awaitFirstDown(requireUnconsumed = false)
                  selectedElementId = el.id
                  if (el.locked || showBeforeAfter) return@awaitEachGesture
                  val start = latestTheme.resolveVisualElement(el.id)
                  var dragX = start.xDp
                  var dragY = start.yDp
                  var travelled = Offset.Zero
                  var moving = false
                  try {
                    while (true) {
                      val event = awaitPointerEvent()
                      if (event.changes.any { it.isConsumed }) break
                      if (event.changes.none { it.pressed }) break
                      var pan = event.calculatePan()
                      val zoom = event.calculateZoom()
                      val turn = event.calculateRotation()
                      if (!moving) {
                        travelled += pan
                        val multiTouch = event.changes.count { it.pressed } > 1
                        if (travelled.getDistance() <= viewConfiguration.touchSlop && !multiTouch) continue
                        moving = true
                        pan = travelled
                        onEditStart()
                      }
                      // Pointer deltas are in the element's rotated space.
                      val angle = latestTheme.resolveVisualElement(el.id).rotationDeg * (PI.toFloat() / 180f)
                      val dx = (pan.x * cos(angle) - pan.y * sin(angle)).toDp().value / scaleFactor
                      val dy = (pan.x * sin(angle) + pan.y * cos(angle)).toDp().value / scaleFactor
                      dragX = (dragX + dx).coerceIn(-220f, 220f)
                      dragY = (dragY + dy).coerceIn(-320f, 320f)
                      val sx = PositionGridMath.snapWithCenterGuide(dragX, snapToGrid)
                      val sy = PositionGridMath.snapWithCenterGuide(dragY, snapToGrid)
                      showCenterXGuide = sx.snappedToCenter
                      showCenterYGuide = sy.snappedToCenter
                      latestUpdate(el.id) { cur ->
                        cur.copy(
                          xDp = sx.snappedDp,
                          yDp = sy.snappedDp,
                          widthDp = (cur.widthDp * zoom).coerceIn(36f, 440f),
                          heightDp = (cur.heightDp * zoom).coerceIn(24f, 720f),
                          rotationDeg = (cur.rotationDeg + turn).coerceIn(-180f, 180f)
                        )
                      }
                      event.changes.forEach { it.consume() }
                    }
                  } finally {
                    showCenterXGuide = false
                    showCenterYGuide = false
                    if (moving) onEditEnd()
                  }
                }
              }
              .testTag("draggable_btn_${el.id.name.lowercase()}"),
            contentAlignment = Alignment.Center
          ) {
            VisualLayerPreviewContent(
              el = el,
              sample = sample,
              samplePhotoPath = samplePhotoPath,
              accent = Color(resolvedScreen.accentColorArgb),
              textPrimary = Color(resolvedScreen.textPrimaryArgb)
            )

            // Crisp corner resize handle positioned outside clipped text center
            if (isSelected && !el.locked && !showBeforeAfter) {
              Box(
                modifier = Modifier
                  .align(Alignment.BottomEnd)
                  .size(16.dp)
                  .clip(CircleShape)
                  .background(EDITOR_ACCENT)
                  .pointerInput(el.id) {
                    detectDragGestures(
                      onDragStart = { onEditStart() },
                      onDragEnd = { onEditEnd() },
                      onDragCancel = { onEditEnd() }
                    ) { change, dragAmount ->
                      change.consume()
                      val dw = dragAmount.x.toDp().value / scaleFactor
                      val dh = dragAmount.y.toDp().value / scaleFactor
                      latestUpdate(el.id) { cur ->
                        cur.copy(
                          widthDp = (cur.widthDp + dw).coerceIn(36f, 440f),
                          heightDp = (cur.heightDp + dh).coerceIn(24f, 720f)
                        )
                      }
                    }
                  },
                contentAlignment = Alignment.Center
              ) {
                Icon(Icons.Default.OpenWith, contentDescription = "Resize layer", tint = Color.Black, modifier = Modifier.size(10.dp))
              }
            }
          }
        }

        if (showBeforeAfter) {
          Surface(
            shape = RoundedCornerShape(50),
            color = Color.Black.copy(alpha = 0.78f),
            modifier = Modifier
              .align(Alignment.TopStart)
              .padding(8.dp)
          ) {
            Text(
              "BEFORE",
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFFFFD54F),
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
          }
        }
      }
    }

    // 3. CAPCUT TRANSPORT BAR: [Expand] ... [▶ Play] ... [Compare] [Undo] [Redo]
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(44.dp)
        .background(Color.Black)
        .padding(horizontal = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = { expandedCanvas = !expandedCanvas },
          modifier = Modifier.testTag("visual_editor_canvas_size_toggle")
        ) {
          Icon(
            imageVector = if (expandedCanvas) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
            contentDescription = "Toggle canvas size",
            tint = Color.White
          )
        }
        IconButton(onClick = { snapToGrid = !snapToGrid }) {
          Icon(
            Icons.Default.GridOn,
            contentDescription = "Toggle snap grid",
            tint = if (snapToGrid) EDITOR_ACCENT else Color(0xFF7D8590),
            modifier = Modifier.size(20.dp)
          )
        }
      }

      IconButton(onClick = {
        playAnimation = !playAnimation
        animTrigger++
      }) {
        Icon(
          imageVector = if (playAnimation) Icons.Default.Pause else Icons.Default.PlayArrow,
          contentDescription = if (playAnimation) "Pause animation" else "Play animation",
          tint = Color.White,
          modifier = Modifier.size(30.dp)
        )
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { showBeforeAfter = !showBeforeAfter }) {
          Icon(
            Icons.Default.Compare,
            contentDescription = "Compare before and after",
            tint = if (showBeforeAfter) EDITOR_ACCENT else Color.White,
            modifier = Modifier.size(20.dp)
          )
        }
        IconButton(
          onClick = onUndo,
          enabled = canUndo,
          modifier = Modifier.testTag("visual_editor_undo_btn")
        ) {
          Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo", tint = if (canUndo) Color.White else Color(0xFF4A4E57))
        }
        IconButton(
          onClick = onRedo,
          enabled = canRedo,
          modifier = Modifier.testTag("visual_editor_redo_btn")
        ) {
          Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = "Redo", tint = if (canRedo) Color.White else Color(0xFF4A4E57))
        }
      }
    }

    HorizontalDivider(color = Color(0xFF1E222A), thickness = 1.dp)

    // 4. CAPCUT CONTEXTUAL DRAWER (ONLY SHOWN WHEN USER TAPS EDIT / TEXT / OVERLAY / LAYOUT)
    if (activeDrawer != EditorDrawerTool.NONE) {
      Surface(
        color = CAPCUT_SURFACE,
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(max = 220.dp)
      ) {
        Column(
          modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              "${activeDrawer.name} • ${selectedEl.id.label}",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = EDITOR_ACCENT
            )
            IconButton(onClick = { activeDrawer = EditorDrawerTool.NONE }, modifier = Modifier.size(32.dp)) {
              Icon(Icons.Default.Close, contentDescription = "Close drawer", tint = Color.White, modifier = Modifier.size(18.dp))
            }
          }

          when (activeDrawer) {
            EditorDrawerTool.EDIT -> {
              Text(
                "X=${selectedEl.xDp.roundToInt()}  Y=${selectedEl.yDp.roundToInt()}  W=${selectedEl.widthDp.roundToInt()}  H=${selectedEl.heightDp.roundToInt()}  Rot=${selectedEl.rotationDeg.roundToInt()}°",
                fontSize = 11.sp,
                color = Color(0xFFAAB4C4)
              )
              SliderRow("X Offset", selectedEl.xDp, -220f..220f, !selectedEl.locked, onEditStart, onEditEnd) { v ->
                updateVisualElement(selectedElementId) { it.copy(xDp = v) }
              }
              SliderRow("Y Offset", selectedEl.yDp, -320f..320f, !selectedEl.locked, onEditStart, onEditEnd) { v ->
                updateVisualElement(selectedElementId) { it.copy(yDp = v) }
              }
              SliderRow("Width", selectedEl.widthDp, 40f..400f, !selectedEl.locked, onEditStart, onEditEnd) { v ->
                updateVisualElement(selectedElementId) { it.copy(widthDp = v) }
              }
              SliderRow("Height", selectedEl.heightDp, 24f..420f, !selectedEl.locked, onEditStart, onEditEnd) { v ->
                updateVisualElement(selectedElementId) { it.copy(heightDp = v) }
              }
              SliderRow("Rotation", selectedEl.rotationDeg, -180f..180f, !selectedEl.locked, onEditStart, onEditEnd) { v ->
                updateVisualElement(selectedElementId) { it.copy(rotationDeg = v) }
              }
              SliderRow("Corner", selectedEl.cornerRadiusDp.toFloat(), 0f..64f, true, onEditStart, onEditEnd) { v ->
                updateVisualElement(selectedElementId) { it.copy(cornerRadiusDp = v.roundToInt()) }
              }
            }

            EditorDrawerTool.TEXT -> {
              OutlinedTextField(
                value = selectedEl.labelOverride,
                onValueChange = { txt -> updateVisualElement(selectedElementId) { it.copy(labelOverride = txt) } },
                label = { Text("Custom Text Override") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
              )
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                  selected = false,
                  onClick = { sampleIdx = (sampleIdx + 1) % SAMPLE_SIMULATIONS.size },
                  leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(16.dp)) },
                  label = { Text("Sample: ${sample.name.substringBefore(" ")}") }
                )
                FilterChip(
                  selected = false,
                  onClick = {
                    colorStudioInitialTab = 0
                    showColorStudioSheet = true
                  },
                  label = { Text("Text Colour") }
                )
              }
            }

            EditorDrawerTool.OVERLAY -> {
              FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                  selected = samplePhotoPath.isNotBlank(),
                  onClick = {
                    samplePhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                  },
                  leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(16.dp)) },
                  label = { Text("Caller Test Photo") }
                )
                FilterChip(
                  selected = activeTheme.resolveVisualElement(VisualElementId.BACKGROUND_WALLPAPER).bgImage?.hasImage == true,
                  onClick = {
                    bgPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                  },
                  leadingIcon = { Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(16.dp)) },
                  label = { Text("Call Wallpaper") }
                )
                FilterChip(
                  selected = false,
                  onClick = {
                    colorStudioInitialTab = 2
                    showColorStudioSheet = true
                  },
                  label = { Text("Blur / Tint / Glow") }
                )
              }
            }

            EditorDrawerTool.LAYOUT -> {
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                  onClick = { updateVisualElement(selectedElementId) { it.copy(zIndex = it.zIndex + 1) } },
                  modifier = Modifier.weight(1f)
                ) {
                  Icon(Icons.Default.ArrowUpward, contentDescription = null, modifier = Modifier.size(15.dp))
                  Spacer(Modifier.width(3.dp))
                  Text("Front", fontSize = 11.sp)
                }
                OutlinedButton(
                  onClick = { updateVisualElement(selectedElementId) { it.copy(zIndex = it.zIndex - 1) } },
                  modifier = Modifier.weight(1f)
                ) {
                  Icon(Icons.Default.ArrowDownward, contentDescription = null, modifier = Modifier.size(15.dp))
                  Spacer(Modifier.width(3.dp))
                  Text("Back", fontSize = 11.sp)
                }
                OutlinedButton(
                  onClick = {
                    val targetSibling = when (selectedElementId) {
                      VisualElementId.ACCEPT_BUTTON -> VisualElementId.DECLINE_BUTTON
                      VisualElementId.DECLINE_BUTTON -> VisualElementId.ACCEPT_BUTTON
                      else -> null
                    }
                    if (targetSibling != null) {
                      updateVisualElement(targetSibling) { sib ->
                        selectedEl.copy(id = targetSibling, xDp = -selectedEl.xDp, bgColorArgb = sib.bgColorArgb)
                      }
                    } else {
                      updateVisualElement(selectedElementId) { it.copy(xDp = it.xDp + 8f, yDp = it.yDp + 8f) }
                    }
                  },
                  modifier = Modifier.weight(1f)
                ) {
                  Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                  Spacer(Modifier.width(3.dp))
                  Text("Clone", fontSize = 11.sp)
                }
              }
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                  onClick = {
                    val resetMap = activeTheme.visualElements.toMutableMap().apply { remove(selectedElementId) }
                    onUpdateTheme(activeTheme.copy(isBuiltIn = false, visualElements = resetMap))
                    onResetScreen(targetScreen)
                  },
                  modifier = Modifier
                    .weight(1f)
                    .testTag("visual_editor_reset_screen_btn")
                ) {
                  Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(4.dp))
                  Text("Reset Layer", fontSize = 11.sp)
                }
                Button(
                  onClick = { onApplyScreenGlobally(targetScreen) },
                  colors = ButtonDefaults.buttonColors(containerColor = EDITOR_ACCENT),
                  modifier = Modifier
                    .weight(1f)
                    .testTag("visual_editor_apply_global_btn")
                ) {
                  Icon(Icons.Default.Public, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(4.dp))
                  Text("Apply All", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
              }
            }

            EditorDrawerTool.NONE -> Unit
          }
        }
      }
      HorizontalDivider(color = Color(0xFF1E222A), thickness = 1.dp)
    }

    // 5. CAPCUT TIMELINE / LAYER TRACK AREA
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(Color.Black)
        .padding(top = 6.dp, bottom = 6.dp)
    ) {
      // Readout & tick ruler header row
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Text(
          "Layer $activeLayerIdx / ${visibleLayerList.size}",
          color = Color(0xFFB7C0CD),
          fontSize = 11.sp,
          fontWeight = FontWeight.Medium
        )
        Text(
          "00:00  •  00:01  •  00:02  •  ${selectedEl.id.label}",
          color = Color(0xFF6E7785),
          fontSize = 10.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }

      // Main track strip with left quick-action column + vertical white playhead + layer bars
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(92.dp)
          .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Left CapCut quick actions (Hide/Mute, Demo, Cover/BG)
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(end = 8.dp)
        ) {
          TimelineQuickBtn(
            icon = if (selectedEl.visible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
            label = if (selectedEl.visible) "Hide" else "Show",
            active = !selectedEl.visible,
            onClick = { updateVisualElement(selectedElementId) { it.copy(visible = !it.visible) } }
          )
          TimelineQuickBtn(
            icon = if (selectedEl.locked) Icons.Default.Lock else Icons.Default.LockOpen,
            label = if (selectedEl.locked) "Unlock" else "Lock",
            active = selectedEl.locked,
            onClick = { updateVisualElement(selectedElementId) { it.copy(locked = !it.locked) } }
          )
          TimelineQuickBtn(
            icon = Icons.Default.Image,
            label = "BG",
            active = activeTheme.resolveVisualElement(VisualElementId.BACKGROUND_WALLPAPER).bgImage?.hasImage == true,
            onClick = {
              bgPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }
          )
        }

        // Playhead white divider line
        Box(
          modifier = Modifier
            .width(2.dp)
            .fillMaxHeight()
            .background(Color.White.copy(alpha = 0.85f))
        )
        Spacer(Modifier.width(8.dp))

        // Scrollable layer timeline tracks
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f)
        ) {
          items(visibleLayerList, key = { it.name }) { elId ->
            val elCfg = activeTheme.resolveVisualElement(elId)
            val isSel = elId == selectedElementId
            val accent = TRACK_ACCENTS[elId.ordinal % TRACK_ACCENTS.size]
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = if (isSel) accent.copy(alpha = 0.25f) else CAPCUT_TRACK_BG,
              modifier = Modifier
                .width(84.dp)
                .height(64.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(
                  width = if (isSel) 2.dp else 1.dp,
                  color = if (isSel) Color.White else accent.copy(alpha = 0.4f),
                  shape = RoundedCornerShape(10.dp)
                )
                .clickable { selectedElementId = elId }
            ) {
              Column(
                modifier = Modifier
                  .fillMaxSize()
                  .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.SpaceBetween
              ) {
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (elCfg.bgColorArgb != null) Color(elCfg.bgColorArgb) else accent)
                )
                Text(
                  text = elId.label.substringBefore(" Block").substringBefore(" Frame").substringBefore(" Button"),
                  color = if (elCfg.visible) Color.White else Color(0xFF707884),
                  fontSize = 10.sp,
                  fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                  maxLines = 2,
                  lineHeight = 12.sp,
                  overflow = TextOverflow.Ellipsis
                )
              }
            }
          }
        }
      }

      // Compact "+ Add / Demo" rows matching CapCut's "+ Add audio" / "+ Add text"
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .height(30.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(CAPCUT_TRACK_BG)
            .clickable {
              colorStudioInitialTab = 0
              showColorStudioSheet = true
            }
            .padding(horizontal = 10.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(Icons.Default.Add, contentDescription = null, tint = Color(0xFFB7C0CD), modifier = Modifier.size(14.dp))
          Spacer(Modifier.width(6.dp))
          Text(
            "Colour / Gradient / Effects for ${selectedEl.id.label}",
            color = Color(0xFFB7C0CD),
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .height(30.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(CAPCUT_TRACK_BG)
            .clickable { showDemoCall = true }
            .padding(horizontal = 10.dp)
            .testTag("visual_editor_demo_call_btn"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Call, contentDescription = null, tint = EDITOR_ACCENT, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(6.dp))
            Text("Full-screen Live Edit", color = EDITOR_ACCENT, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
          }
          Icon(Icons.Default.Replay, contentDescription = null, tint = Color(0xFF7D8590), modifier = Modifier.size(14.dp))
        }
      }
    }

    // 6. FIXED CAPCUT BOTTOM HORIZONTAL TOOLBAR (Icon over compact label)
    HorizontalDivider(color = Color(0xFF1E222A), thickness = 1.dp)
    LazyRow(
      modifier = Modifier
        .fillMaxWidth()
        .background(Color(0xFF0A0B0E))
        .padding(vertical = 8.dp),
      contentPadding = PaddingValues(horizontal = 6.dp),
      horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
      item {
        CapCutToolBtn(
          icon = Icons.Default.Tune,
          label = "Edit",
          selected = activeDrawer == EditorDrawerTool.EDIT,
          onClick = { activeDrawer = if (activeDrawer == EditorDrawerTool.EDIT) EditorDrawerTool.NONE else EditorDrawerTool.EDIT }
        )
      }
      item {
        CapCutToolBtn(
          icon = Icons.Default.ColorLens,
          label = "Colour",
          selected = showColorStudioSheet && colorStudioInitialTab == 0,
          modifier = Modifier.testTag("visual_editor_color_wheel_btn"),
          onClick = {
            colorStudioInitialTab = 0
            showColorStudioSheet = true
          }
        )
      }
      item {
        CapCutToolBtn(
          icon = Icons.Default.Gradient,
          label = "Gradient",
          selected = showColorStudioSheet && colorStudioInitialTab == 1,
          onClick = {
            colorStudioInitialTab = 1
            showColorStudioSheet = true
          }
        )
      }
      item {
        CapCutToolBtn(
          icon = Icons.Default.AutoAwesome,
          label = "Effects",
          selected = showColorStudioSheet && colorStudioInitialTab == 2,
          onClick = {
            colorStudioInitialTab = 2
            showColorStudioSheet = true
          }
        )
      }
      item {
        CapCutToolBtn(
          icon = Icons.Default.TextFields,
          label = "Text",
          selected = activeDrawer == EditorDrawerTool.TEXT,
          onClick = { activeDrawer = if (activeDrawer == EditorDrawerTool.TEXT) EditorDrawerTool.NONE else EditorDrawerTool.TEXT }
        )
      }
      item {
        CapCutToolBtn(
          icon = Icons.Default.Image,
          label = "Overlay",
          selected = activeDrawer == EditorDrawerTool.OVERLAY,
          onClick = { activeDrawer = if (activeDrawer == EditorDrawerTool.OVERLAY) EditorDrawerTool.NONE else EditorDrawerTool.OVERLAY }
        )
      }
      item {
        CapCutToolBtn(
          icon = Icons.Default.Layers,
          label = "Layout",
          selected = activeDrawer == EditorDrawerTool.LAYOUT,
          onClick = { activeDrawer = if (activeDrawer == EditorDrawerTool.LAYOUT) EditorDrawerTool.NONE else EditorDrawerTool.LAYOUT }
        )
      }
      item {
        CapCutToolBtn(
          icon = Icons.Default.Call,
          label = "Demo",
          selected = showDemoCall,
          onClick = { showDemoCall = true }
        )
      }
    }
  }

  // Advanced Colour Studio Bottom Sheet
  if (showColorStudioSheet) {
    ColorStudioSheet(
      element = activeTheme.resolveVisualElement(selectedElementId),
      initialTab = colorStudioInitialTab,
      onApply = { updatedCfg ->
        updateVisualElement(selectedElementId) { updatedCfg }
        showColorStudioSheet = false
      },
      onDismiss = { showColorStudioSheet = false }
    )
  }

  // Fullscreen Demo Call — renders the EXACT SAME visualElements + gradient/bg + buttons as Real Incoming Calls!
  if (showDemoCall) {
    val demoState = when (canvasMode) {
      EditorCanvasMode.OUTGOING -> Call.STATE_DIALING
      EditorCanvasMode.ACTIVE -> Call.STATE_ACTIVE
      else -> Call.STATE_RINGING
    }
    val demoCaller = remember(demoState, sample) {
      CallEntryUi(
        callId = "sonic-demo-${demoState}",
        number = sample.number,
        state = demoState,
        simLabel = "SIM 1",
        identity = CallerIdentity(
          normalizedNumber = sample.number.filter { it.isDigit() || it == '+' },
          displayName = sample.name,
          businessCategory = null,
          source = CallerIdSource.CONTACTS,
          spamStatus = if (sample.badge.contains("Shield")) SpamStatus.SUSPICIOUS else SpamStatus.CLEAN
        ),
        connectTimeMillis = if (demoState == Call.STATE_ACTIVE) System.currentTimeMillis() - 68_000L else 0L,
        canHold = false,
        canSwap = false,
        canMerge = false,
        isConference = false
      )
    }
    val demoSession = remember(demoCaller) {
      CallSessionState(calls = listOf(demoCaller), primaryCall = demoCaller)
    }
    val demoBgEl = activeTheme.visualElements[VisualElementId.BACKGROUND_WALLPAPER]
    val demoResolvedTheme = activeTheme.resolveForScreen(ThemeTargetScreen.INCOMING_CALL)
    val demoBgMod = when {
      demoBgEl != null && demoBgEl.visible && demoBgEl.gradientEnabled -> Modifier.background(
        VisualElementStyleHelper.backgroundBrush(
          el = demoBgEl,
          fallbackColor = Color(demoResolvedTheme.backgroundColorArgb),
          widthPx = 1080f,
          heightPx = 2200f
        )
      )
      demoBgEl != null && demoBgEl.visible && demoBgEl.bgColorArgb != null -> Modifier.background(Color(demoBgEl.bgColorArgb))
      activeTheme.gradientEnabled -> Modifier.background(
        Brush.verticalGradient(listOf(Color(activeTheme.gradientStartArgb), Color(activeTheme.gradientEndArgb)))
      )
      else -> Modifier.background(Color(demoResolvedTheme.backgroundColorArgb))
    }

    Dialog(
      onDismissRequest = { showDemoCall = false },
      properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .then(demoBgMod)
          .then(if (demoBgEl != null && demoBgEl.visible) Modifier.visualOverlays(demoBgEl) else Modifier)
          .testTag("visual_editor_fullscreen_demo_call")
      ) {
        ThemeBackgroundImageLayer(
          transform = demoBgEl?.bgImage ?: demoResolvedTheme.bgImage,
          lowRamMode = sonic.settings.lowRamMode,
          modifier = Modifier
            .safeVisualBlur(demoBgEl?.blurDp ?: 0f, sonic.settings.lowRamMode)
            .graphicsLayer { alpha = demoBgEl?.alpha ?: 1f }
        )
        FullScreenCallLayout(
          primary = demoCaller,
          secondary = null,
          session = demoSession,
          recordingState = RecordingState(),
          settings = sonic.settings,
          resolvedTheme = demoResolvedTheme,
          callLayout = activeTheme.resolveCallLayout(CallScreenSlot.INCOMING_LOCKED),
          incomingProfile = activeTheme.callExperience.defaultProfile.activeModeProfile(),
          reduceMotion = sonic.settings.perfReduceMotion,
          availableSims = emptyList(),
          forceFullScreen = true,
          showDtmf = false,
          dragUpHintVisible = false,
          dragUpModifier = Modifier,
          visualElements = activeTheme.visualElements,
          editModifier = { id ->
            Modifier.pointerInput(id, demoState) {
              awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false).consume()
                selectedElementId = id
                val start = latestTheme.resolveVisualElement(id)
                var x = start.xDp
                var y = start.yDp
                var changed = false
                try {
                  while (true) {
                    val event = awaitPointerEvent()
                    if (event.changes.none { it.pressed }) break
                    val pan = event.calculatePan()
                    val zoom = event.calculateZoom()
                    if (pan == Offset.Zero && zoom == 1f) continue
                    if (!changed) {
                      changed = true
                      onEditStart()
                    }
                    val angle = latestTheme.resolveVisualElement(id).rotationDeg * (PI.toFloat() / 180f)
                    x = (x + (pan.x * cos(angle) - pan.y * sin(angle)).toDp().value).coerceIn(-240f, 240f)
                    y = (y + (pan.x * sin(angle) + pan.y * cos(angle)).toDp().value).coerceIn(-360f, 360f)
                    latestUpdate(id) { cur ->
                      cur.copy(
                        xDp = x,
                        yDp = y,
                        widthDp = (cur.widthDp * zoom).coerceIn(36f, 440f),
                        heightDp = (cur.heightDp * zoom).coerceIn(24f, 720f)
                      )
                    }
                    event.changes.forEach { it.consume() }
                  }
                } finally {
                  if (changed) onEditEnd()
                }
              }
            }
          },
          onToggleDtmf = {},
          onCollapseToCompact = {},
          onPinchMinimize = null,
          onReturnToGame = { showDemoCall = false },
          onAnswer = {},
          onDecline = {},
          onOpenSmsReply = {},
          onSilence = {},
          onEndCall = {},
          onSelectPhoneAccount = {},
          onToggleMute = {},
          onToggleSpeaker = {},
          onSelectBluetooth = {},
          onToggleHold = {},
          onSwapCalls = {},
          onMergeCalls = {},
          onAddCall = {},
          onToggleRecord = {},
          onTogglePauseResumeRecord = {},
          onPlayDtmf = {},
          onStopDtmf = {}
        )
        Row(
          modifier = Modifier
            .align(Alignment.TopCenter)
            .safeDrawingPadding()
            .padding(top = 52.dp)
        ) {
          TextButton(onClick = onUndo, enabled = canUndo) { Text("Undo") }
          TextButton(onClick = {
            hasUnsavedEdits = true
            onUpdateTheme(activeTheme.copy(isBuiltIn = false, visualElements = emptyMap()))
          }) { Text("Reset layout") }
          TextButton(onClick = { showDemoCall = false }) { Text("Colours & layers") }
        }
        // Close button top-right
        Surface(
          modifier = Modifier
            .align(Alignment.TopEnd)
            .safeDrawingPadding()
            .padding(top = 8.dp, end = 12.dp),
          shape = CircleShape,
          color = Color.Black.copy(alpha = 0.65f)
        ) {
          IconButton(onClick = { showDemoCall = false }) {
            Icon(Icons.Default.Close, contentDescription = "Close demo call", tint = Color.White)
          }
        }
        // Safe non-overlapping DEMO badge anchored at top-left below status bar (never covers SIM 1!)
        Surface(
          modifier = Modifier
            .align(Alignment.TopStart)
            .safeDrawingPadding()
            .padding(top = 12.dp, start = 12.dp),
          shape = RoundedCornerShape(50),
          color = Color.Black.copy(alpha = 0.72f)
        ) {
          Text(
            "LIVE EDIT • drag / pinch",
            color = EDITOR_ACCENT,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
          )
        }
      }
    }
  }
}

@Composable
private fun SliderRow(
  label: String,
  value: Float,
  range: ClosedFloatingPointRange<Float>,
  enabled: Boolean,
  onStart: () -> Unit,
  onEnd: () -> Unit,
  onChange: (Float) -> Unit
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    Text(label, color = Color(0xFFB7C0CD), fontSize = 11.sp, modifier = Modifier.width(64.dp))
    Slider(
      value = value,
      onValueChange = {
        onStart()
        onChange(it)
      },
      onValueChangeFinished = onEnd,
      valueRange = range,
      enabled = enabled,
      modifier = Modifier.weight(1f)
    )
    Text("${value.roundToInt()}", color = Color.White, fontSize = 11.sp, modifier = Modifier.width(34.dp))
  }
}

@Composable
private fun TimelineQuickBtn(
  icon: ImageVector,
  label: String,
  active: Boolean,
  onClick: () -> Unit
) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = if (active) EDITOR_ACCENT.copy(alpha = 0.22f) else CAPCUT_SURFACE,
    modifier = Modifier
      .size(width = 48.dp, height = 64.dp)
      .clip(RoundedCornerShape(10.dp))
      .clickable(onClick = onClick)
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center
    ) {
      Icon(icon, contentDescription = label, tint = if (active) EDITOR_ACCENT else Color.White, modifier = Modifier.size(18.dp))
      Spacer(Modifier.height(3.dp))
      Text(label, color = if (active) EDITOR_ACCENT else Color(0xFFB7C0CD), fontSize = 9.sp, maxLines = 1)
    }
  }
}

@Composable
private fun CapCutToolBtn(
  icon: ImageVector,
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val tint = if (selected) EDITOR_ACCENT else Color(0xFFD5DCE6)
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
    modifier = modifier
      .width(60.dp)
      .clip(RoundedCornerShape(10.dp))
      .clickable(onClick = onClick)
      .padding(vertical = 6.dp)
  ) {
    Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(21.dp))
    Spacer(Modifier.height(3.dp))
    Text(label, color = tint, fontSize = 10.sp, maxLines = 1)
  }
}

@Composable
private fun VisualLayerPreviewContent(
  el: VisualElementConfig,
  sample: SampleContactSimulation,
  samplePhotoPath: String,
  accent: Color,
  textPrimary: Color
) {
  val textCol = el.textColorArgb?.let { Color(it) } ?: textPrimary
  val iconCol = el.iconTintArgb?.let { Color(it) } ?: Color.White
  when (el.id) {
    VisualElementId.CALLER_PHOTO -> {
      if (samplePhotoPath.isNotBlank() && ThemeAssetStorage.fileExists(samplePhotoPath)) {
        AsyncImage(
          model = File(samplePhotoPath),
          contentDescription = sample.name,
          modifier = Modifier.fillMaxSize()
        )
      } else {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(accent.copy(alpha = 0.25f)),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = sample.name.first().toString(),
            color = textCol,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
          )
        }
      }
    }
    VisualElementId.CALLER_NAME -> Text(
      text = el.labelOverride.ifBlank { sample.name },
      color = textCol,
      fontSize = 13.sp,
      fontWeight = FontWeight.Bold,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.padding(horizontal = 6.dp)
    )
    VisualElementId.CALLER_NUMBER -> Text(
      text = el.labelOverride.ifBlank { sample.number },
      color = el.textColorArgb?.let { Color(it) } ?: Color(0xFFA6B6CC),
      fontSize = 10.sp,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.padding(horizontal = 6.dp)
    )
    VisualElementId.CALL_STATUS -> Text(
      text = el.labelOverride.ifBlank { sample.status },
      color = el.textColorArgb?.let { Color(it) } ?: accent,
      fontSize = 10.sp,
      fontWeight = FontWeight.SemiBold,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.padding(horizontal = 6.dp)
    )
    VisualElementId.CALL_DURATION -> Text(
      text = el.labelOverride.ifBlank { "01:42" },
      color = el.textColorArgb?.let { Color(it) } ?: accent,
      fontSize = 10.sp,
      fontWeight = FontWeight.Bold,
      maxLines = 1
    )
    VisualElementId.SIM_BADGE -> Text(
      text = el.labelOverride.ifBlank { "SIM 1" },
      color = el.textColorArgb?.let { Color(it) } ?: Color.White,
      fontSize = 9.sp,
      fontWeight = FontWeight.SemiBold,
      maxLines = 1
    )
    VisualElementId.INCOMING_LABEL -> Text(
      text = el.labelOverride.ifBlank { "SONIC INCOMING • ${sample.badge}" },
      color = el.textColorArgb?.let { Color(it) } ?: accent,
      fontSize = 9.sp,
      fontWeight = FontWeight.Bold,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.padding(horizontal = 6.dp)
    )
    VisualElementId.ACCEPT_BUTTON, VisualElementId.CALL_BUTTON -> Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      Icon(Icons.Default.Call, contentDescription = null, tint = iconCol, modifier = Modifier.size(13.dp))
      Text(el.labelOverride.ifBlank { "Accept" }, color = textCol, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
    VisualElementId.DECLINE_BUTTON -> Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      Icon(Icons.Default.CallEnd, contentDescription = null, tint = iconCol, modifier = Modifier.size(13.dp))
      Text(el.labelOverride.ifBlank { "Decline" }, color = textCol, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
    VisualElementId.DELETE_BUTTON -> Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = iconCol, modifier = Modifier.size(16.dp))
    VisualElementId.DIAL_PAD_GRID -> Text("1  2  3\n4  5  6\n7  8  9", color = textCol, fontSize = 11.sp, lineHeight = 14.sp)
    VisualElementId.DYNAMIC_ISLAND -> Text(
      el.labelOverride.ifBlank { "${sample.name} • 00:42" },
      color = textCol,
      fontSize = 10.sp,
      fontWeight = FontWeight.SemiBold,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.padding(horizontal = 8.dp)
    )
    VisualElementId.NOTIFICATION_BANNER -> Text(
      el.labelOverride.ifBlank { "${sample.name} (${sample.badge})" },
      color = textCol,
      fontSize = 10.sp,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.padding(horizontal = 8.dp)
    )
    VisualElementId.BACKGROUND_WALLPAPER -> Unit
  }
}
