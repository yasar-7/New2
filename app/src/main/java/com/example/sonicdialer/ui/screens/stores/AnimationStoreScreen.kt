package com.example.sonicdialer.ui.screens.stores

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.sonicdialer.data.model.SonicSettings
import com.example.sonicdialer.theme.AnimationCategory
import com.example.sonicdialer.theme.AnimationComponentTarget
import com.example.sonicdialer.theme.AnimationDirection
import com.example.sonicdialer.theme.AnimationEasing
import com.example.sonicdialer.theme.AnimationEffectStyle
import com.example.sonicdialer.theme.AnimationPackItem
import com.example.sonicdialer.theme.AnimationPreset
import com.example.sonicdialer.theme.AnimationPresetCatalog
import com.example.sonicdialer.theme.AnimationRepeatModeOption
import com.example.sonicdialer.theme.AnimationStudioStore
import com.example.sonicdialer.theme.AnimationTarget
import com.example.sonicdialer.theme.shouldRunSonicAnimations
import com.example.sonicdialer.ui.components.AnimationPresetEvaluator
import com.example.sonicdialer.ui.components.AnimationPresetFxOverlay
import com.example.sonicdialer.ui.components.AnimationPresetPose
import com.example.sonicdialer.ui.components.SonicAnimationEffectOverlay
import com.example.sonicdialer.ui.components.applyPresetPose
import com.example.ui.theme.LocalSonicColors
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AnimationStoreScreen(
  settings: SonicSettings,
  availablePacks: List<AnimationPackItem>,
  targetAssignments: Map<AnimationTarget, AnimationEffectStyle>,
  remoteUrl: String,
  isLoading: Boolean,
  statusMessage: String?,
  onRemoteUrlChange: (String) -> Unit,
  onFetchRemoteCatalogue: (String) -> Unit,
  onDownloadPack: (AnimationPackItem) -> Unit,
  onApplyPackToTargets: (AnimationPackItem, Set<AnimationTarget>) -> Unit,
  onAssignTargetStyle: (AnimationTarget, AnimationEffectStyle) -> Unit,
  onDeleteDownloadedPack: (String) -> Unit,
  onClearAnimationCache: () -> Unit,
  onBack: () -> Unit
) {
  BackHandler(onBack = onBack)
  val context = LocalContext.current
  val clipboard = LocalClipboardManager.current
  val sonic = LocalSonicColors.current
  val colors = MaterialTheme.colorScheme
  val studioStore = remember(context.applicationContext) { AnimationStudioStore(context.applicationContext) }
  val componentAssignments by studioStore.componentAssignments.collectAsStateWithLifecycle()
  val customPresets by studioStore.customPresets.collectAsStateWithLifecycle()
  val favoriteIds by studioStore.favoriteIds.collectAsStateWithLifecycle()

  val animationsActive = remember(settings) { shouldRunSonicAnimations(settings) }
  var selectedTab by remember { mutableIntStateOf(0) } // 0=540+ Studio, 1=Online Packs, 2=Targets
  var searchQuery by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf<AnimationCategory?>(null) }
  var onlyFavorites by remember { mutableStateOf(false) }
  var onlyCustom by remember { mutableStateOf(false) }

  var selectedComponent by remember { mutableStateOf(AnimationComponentTarget.INCOMING_CALL_SCREEN) }
  var previewPreset by remember {
    mutableStateOf(AnimationPresetCatalog.builtInPresets.firstOrNull { it.name == "Blur Combo" }
      ?: AnimationPresetCatalog.builtInPresets.first())
  }
  var compareApplied by remember { mutableStateOf(false) }
  var isPlaying by remember { mutableStateOf(true) }
  var playbackProgress by remember { mutableFloatStateOf(0f) }
  var replayTick by remember { mutableIntStateOf(0) }
  var statusToast by remember { mutableStateOf<String?>(null) }

  var tuningPreset by remember { mutableStateOf<AnimationPreset?>(null) }
  var renameTarget by remember { mutableStateOf<AnimationPreset?>(null) }
  var renameDraft by remember { mutableStateOf("") }
  var showImportExport by remember { mutableStateOf(false) }
  var jsonDraft by remember { mutableStateOf("") }
  var jsonError by remember { mutableStateOf<String?>(null) }

  // Online packs legacy states
  var urlInput by remember(remoteUrl) { mutableStateOf(remoteUrl) }
  var assignPack by remember { mutableStateOf<AnimationPackItem?>(null) }
  var selectedTargets by remember { mutableStateOf<Set<AnimationTarget>>(emptySet()) }

  // Stop playback when leaving screen to protect 4 GB RAM / battery
  DisposableEffect(Unit) {
    onDispose { isPlaying = false }
  }

  val appliedForComponent = componentAssignments[selectedComponent]
  val displayedPreset = if (compareApplied && appliedForComponent != null) appliedForComponent else previewPreset

  LaunchedEffect(isPlaying, displayedPreset.id, displayedPreset.durationMs, displayedPreset.speed, replayTick) {
    if (!isPlaying) return@LaunchedEffect
    val totalMs = displayedPreset.effectiveDurationMs().coerceAtLeast(180)
    val delayMs = displayedPreset.delayMs.coerceIn(0, 800)
    var elapsed = 0L
    if (delayMs > 0) delay(delayMs.toLong())
    while (isPlaying) {
      val step = 16L
      elapsed += step
      val raw = (elapsed.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)
      playbackProgress = if (displayedPreset.repeatMode == AnimationRepeatModeOption.REVERSE && (elapsed / totalMs) % 2 == 1L) {
        1f - raw
      } else {
        raw
      }
      if (elapsed >= totalMs) {
        playbackProgress = 1f
        delay(260L)
        elapsed = 0L
      } else {
        delay(step)
      }
    }
  }

  val allPresets = remember(customPresets) { customPresets + AnimationPresetCatalog.builtInPresets }
  val filteredPresets = remember(allPresets, searchQuery, selectedCategory, onlyFavorites, onlyCustom, favoriteIds) {
    val q = searchQuery.trim().lowercase()
    allPresets.filter { preset ->
      (selectedCategory == null || preset.category == selectedCategory) &&
        (!onlyFavorites || favoriteIds.contains(preset.id)) &&
        (!onlyCustom || preset.isCustom) &&
        (q.isEmpty() || preset.name.lowercase().contains(q) || preset.category.label.lowercase().contains(q) || preset.direction.label.lowercase().contains(q))
    }
  }

  val livePose = remember(displayedPreset, playbackProgress) {
    AnimationPresetEvaluator.evaluate(displayedPreset, playbackProgress)
  }

  Scaffold(
    containerColor = Color.Transparent,
    contentWindowInsets = WindowInsets.safeDrawing,
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text("Animation Studio", fontWeight = FontWeight.Bold)
            Text(
              "${allPresets.size} presets • ${AnimationCategory.entries.size} categories • Live preview",
              style = MaterialTheme.typography.labelSmall,
              color = colors.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("anim_store_back_btn")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        },
        actions = {
          IconButton(
            onClick = {
              jsonDraft = studioStore.exportAllCustomJson()
              jsonError = null
              showImportExport = true
            },
            modifier = Modifier.testTag("anim_import_export_btn")
          ) {
            Icon(Icons.Default.FileOpen, contentDescription = "Import / Export presets")
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = Color.Transparent,
          titleContentColor = colors.onBackground
        )
      )
    }
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
    ) {
      TabRow(selectedTabIndex = selectedTab, containerColor = Color.Transparent) {
        Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("540+ Studio", maxLines = 1) })
        Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Online Packs", maxLines = 1) })
        Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Quick Targets", maxLines = 1) })
      }

      if (selectedTab == 0) {
        LazyColumn(
          modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
          contentPadding = PaddingValues(top = 10.dp, bottom = 32.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          if (!animationsActive) {
            item {
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = sonic.warningAmber.copy(alpha = 0.14f),
                modifier = Modifier.fillMaxWidth()
              ) {
                Row(
                  modifier = Modifier.padding(10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  Icon(Icons.Default.WarningAmber, contentDescription = null, tint = sonic.warningAmber, modifier = Modifier.size(18.dp))
                  Text(
                    "Reduced motion active (Game/Low RAM Mode). Live preview works here; live UI stays lightweight.",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurface
                  )
                }
              }
            }
          }

          statusToast?.let { msg ->
            item {
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = sonic.callGreen.copy(alpha = 0.18f),
                modifier = Modifier.fillMaxWidth()
              ) {
                Text(
                  text = msg,
                  color = sonic.callGreen,
                  style = MaterialTheme.typography.labelSmall,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
              }
            }
          }

          // Live Phone Preview Frame
          item {
            Surface(
              shape = RoundedCornerShape(22.dp),
              color = Color.Black,
              modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(displayedPreset.accentColorArgb).copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                .testTag("anim_live_phone_preview")
            ) {
              Column(
                modifier = Modifier.padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = if (compareApplied && appliedForComponent != null) "APPLIED: ${displayedPreset.name}" else displayedPreset.name,
                      color = Color.White,
                      fontWeight = FontWeight.Bold,
                      style = MaterialTheme.typography.titleSmall,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )
                    Text(
                      text = "${displayedPreset.category.shortLabel} • ${selectedComponent.label} • ${displayedPreset.effectiveDurationMs()}ms",
                      color = Color(displayedPreset.accentColorArgb),
                      style = MaterialTheme.typography.labelSmall,
                      maxLines = 1
                    )
                  }
                  IconButton(
                    onClick = { isPlaying = !isPlaying },
                    modifier = Modifier.testTag("anim_preview_play_pause_btn")
                  ) {
                    Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = if (isPlaying) "Pause" else "Play", tint = Color.White)
                  }
                  IconButton(onClick = { playbackProgress = 0f; replayTick++; isPlaying = true }) {
                    Icon(Icons.Default.Replay, contentDescription = "Replay", tint = Color.White)
                  }
                  IconButton(
                    onClick = { compareApplied = !compareApplied },
                    enabled = appliedForComponent != null
                  ) {
                    Icon(
                      Icons.Default.Compare,
                      contentDescription = "Compare with applied",
                      tint = if (compareApplied) sonic.callGreen else Color.White.copy(alpha = if (appliedForComponent != null) 0.85f else 0.3f)
                    )
                  }
                }

                // Miniature centered Phone Preview with pure black flanks
                Box(
                  modifier = Modifier
                    .width(178.dp)
                    .height(256.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color(0xFF060A12))
                    .border(2.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(26.dp))
                    .padding(10.dp)
                ) {
                  AnimationPresetFxOverlay(
                    pose = livePose,
                    accentColor = Color(displayedPreset.accentColorArgb),
                    enabled = isPlaying,
                    modifier = Modifier.fillMaxSize()
                  )
                  PhoneComponentPreviewContent(
                    component = selectedComponent,
                    pose = livePose,
                    accent = Color(displayedPreset.accentColorArgb),
                    lowRamMode = settings.lowRamMode
                  )
                }

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  OutlinedButton(
                    onClick = { tuningPreset = previewPreset },
                    modifier = Modifier.weight(1f)
                  ) {
                    Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Tune")
                  }
                  Button(
                    onClick = {
                      studioStore.applyPresetToComponent(selectedComponent, previewPreset)
                      statusToast = "Applied '${previewPreset.name}' to ${selectedComponent.label}."
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = sonic.callGreen),
                    modifier = Modifier
                      .weight(1f)
                      .testTag("anim_preview_apply_btn")
                  ) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Apply", color = Color.Black)
                  }
                }
              }
            }
          }

          // Target Component Picker (all 15 real UI components)
          item {
            Text("Preview & Apply Component", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              items(AnimationComponentTarget.entries) { comp ->
                val hasApplied = componentAssignments.containsKey(comp)
                FilterChip(
                  selected = selectedComponent == comp,
                  onClick = { selectedComponent = comp; compareApplied = false; replayTick++ },
                  label = { Text(if (hasApplied) "${comp.shortLabel} •" else comp.shortLabel, maxLines = 1) }
                )
              }
            }
          }

          // Search + Favourites / Custom / Restore Defaults
          item {
            OutlinedTextField(
              value = searchQuery,
              onValueChange = { searchQuery = it },
              leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
              trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                  IconButton(onClick = { searchQuery = "" }) {
                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                  }
                }
              },
              placeholder = { Text("Search ${allPresets.size} animations (e.g. Blur Combo, Wobble)...") },
              singleLine = true,
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("anim_studio_search_input")
            )
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              item {
                FilterChip(selected = onlyFavorites, onClick = { onlyFavorites = !onlyFavorites }, label = { Text("Favourites (${favoriteIds.size})") })
              }
              item {
                FilterChip(selected = onlyCustom, onClick = { onlyCustom = !onlyCustom }, label = { Text("Custom (${customPresets.size})") })
              }
              item {
                FilterChip(
                  selected = false,
                  onClick = {
                    studioStore.restoreAllDefaults()
                    statusToast = "Restored default animations for all components."
                  },
                  label = { Text("Reset All") }
                )
              }
            }
          }

          // 30 Category Filter Chips
          item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              item {
                FilterChip(
                  selected = selectedCategory == null,
                  onClick = { selectedCategory = null },
                  label = { Text("All (${allPresets.size})") }
                )
              }
              items(AnimationCategory.entries) { cat ->
                FilterChip(
                  selected = selectedCategory == cat,
                  onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                  label = { Text(cat.shortLabel, maxLines = 1) }
                )
              }
            }
          }

          item {
            Text(
              "Showing ${filteredPresets.size} preset(s)",
              style = MaterialTheme.typography.labelSmall,
              color = colors.onSurfaceVariant
            )
          }

          items(filteredPresets, key = { it.id }) { preset ->
            val isSelected = previewPreset.id == preset.id
            val isFav = favoriteIds.contains(preset.id)
            val isAppliedHere = appliedForComponent?.id == preset.id
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = if (isSelected) Color(preset.accentColorArgb).copy(alpha = 0.14f) else colors.surface,
              modifier = Modifier
                .fillMaxWidth()
                .border(
                  width = if (isSelected) 1.5.dp else 1.dp,
                  color = if (isSelected) Color(preset.accentColorArgb) else sonic.dividerSubtle,
                  shape = RoundedCornerShape(16.dp)
                )
                .clickable {
                  previewPreset = preset
                  compareApplied = false
                  playbackProgress = 0f
                  replayTick++
                  isPlaying = true
                }
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                Box(
                  modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(preset.accentColorArgb).copy(alpha = 0.22f)),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(Icons.Default.Animation, contentDescription = null, tint = Color(preset.accentColorArgb), modifier = Modifier.size(18.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(preset.name, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (isAppliedHere) {
                      Text("APPLIED", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = sonic.callGreen)
                    }
                    if (preset.isCustom) {
                      Text("CUSTOM", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = colors.primary)
                    }
                  }
                  Text(
                    "${preset.category.shortLabel} • ${preset.direction.label} • ${preset.easing.label} • ${preset.durationMs}ms",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }
                IconButton(onClick = { studioStore.toggleFavorite(preset.id) }) {
                  Icon(
                    if (isFav) Icons.Default.Star else Icons.Default.StarBorder,
                    contentDescription = "Favourite",
                    tint = if (isFav) Color(0xFFFFD166) else colors.onSurfaceVariant
                  )
                }
                IconButton(onClick = {
                  previewPreset = preset
                  compareApplied = false
                  playbackProgress = 0f
                  replayTick++
                  isPlaying = true
                }) {
                  Icon(Icons.Default.PlayArrow, contentDescription = "Preview ${preset.name}", tint = Color(preset.accentColorArgb))
                }
                IconButton(onClick = {
                  val dup = studioStore.duplicatePreset(preset)
                  statusToast = "Duplicated as '${dup.name}'."
                }) {
                  Icon(Icons.Default.ContentCopy, contentDescription = "Duplicate", tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
                }
                if (preset.isCustom) {
                  IconButton(onClick = { renameTarget = preset; renameDraft = preset.name }) {
                    Icon(Icons.Default.Edit, contentDescription = "Rename", tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
                  }
                  IconButton(onClick = { studioStore.deleteCustomPreset(preset.id) }) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = sonic.declineRed, modifier = Modifier.size(18.dp))
                  }
                }
              }
            }
          }
        }
      } else if (selectedTab == 1) {
        // Online Animation Packs Tab (preserved 100%)
        LazyColumn(
          modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
          contentPadding = PaddingValues(vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          item {
            Surface(
              shape = RoundedCornerShape(22.dp),
              color = colors.surface,
              modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, sonic.dividerSubtle, RoundedCornerShape(22.dp))
            ) {
              Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Online Animation Pack Catalogue", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                  value = urlInput,
                  onValueChange = { urlInput = it },
                  label = { Text("HTTPS Animation Manifest URL") },
                  placeholder = { Text("https://example.com/sonic-animations.json") },
                  singleLine = true,
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("anim_store_url_input")
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Button(
                    onClick = {
                      onRemoteUrlChange(urlInput)
                      onFetchRemoteCatalogue(urlInput)
                    },
                    enabled = !isLoading,
                    modifier = Modifier
                      .weight(1f)
                      .testTag("anim_store_fetch_btn")
                  ) {
                    if (isLoading) {
                      CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                      Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(6.dp))
                    Text("Fetch Packs")
                  }
                  OutlinedButton(onClick = onClearAnimationCache) { Text("Clear Cache") }
                }
                if (!statusMessage.isNullOrBlank()) {
                  Text(statusMessage, style = MaterialTheme.typography.bodySmall, color = colors.primary)
                }
              }
            }
          }

          items(availablePacks, key = { it.id }) { pack ->
            Surface(
              shape = RoundedCornerShape(20.dp),
              color = colors.surface,
              modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, sonic.dividerSubtle, RoundedCornerShape(20.dp))
            ) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                  Box(
                    modifier = Modifier
                      .size(56.dp)
                      .clip(RoundedCornerShape(16.dp))
                      .background(colors.background)
                      .border(1.dp, Color(pack.primaryColorArgb).copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                  ) {
                    SonicAnimationEffectOverlay(
                      style = pack.style,
                      color = Color(pack.primaryColorArgb),
                      intensity = pack.intensity,
                      periodMs = pack.periodMs,
                      enabled = animationsActive,
                      speedOption = settings.animationSpeed,
                      modifier = Modifier.fillMaxSize()
                    )
                    Icon(Icons.Default.Animation, contentDescription = null, tint = Color(pack.primaryColorArgb), modifier = Modifier.size(22.dp))
                  }
                  Column(modifier = Modifier.weight(1f)) {
                    Text(pack.name, fontWeight = FontWeight.Bold)
                    Text("${if (pack.isBuiltIn) "Built-in" else "Downloadable"} • ${pack.style.label} • ${pack.sizeBytes} B", style = MaterialTheme.typography.labelSmall, color = colors.primary)
                  }
                  if (!pack.isBuiltIn && pack.isDownloaded) {
                    IconButton(onClick = { onDeleteDownloadedPack(pack.id) }) {
                      Icon(Icons.Default.DeleteOutline, contentDescription = "Delete pack", tint = sonic.declineRed)
                    }
                  }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  if (!pack.isDownloaded && !pack.isBuiltIn) {
                    Button(onClick = { onDownloadPack(pack) }, modifier = Modifier.weight(1f)) {
                      Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                      Spacer(Modifier.width(4.dp))
                      Text("Download")
                    }
                  } else {
                    Button(
                      onClick = {
                        selectedTargets = pack.targets
                        assignPack = pack
                      },
                      modifier = Modifier.weight(1f)
                    ) {
                      Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                      Spacer(Modifier.width(4.dp))
                      Text("Assign Targets")
                    }
                  }
                }
              }
            }
          }
        }
      } else {
        // Legacy Per-Target Quick Assignment Tab
        LazyColumn(
          modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
          contentPadding = PaddingValues(vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          items(AnimationTarget.entries, key = { it.name }) { target ->
            val assigned = targetAssignments[target] ?: AnimationEffectStyle.NONE
            Surface(
              shape = RoundedCornerShape(18.dp),
              color = colors.surface,
              modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, sonic.dividerSubtle, RoundedCornerShape(18.dp))
            ) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(target.label, fontWeight = FontWeight.SemiBold)
                Text(target.subtitle, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  AnimationEffectStyle.entries.forEach { style ->
                    FilterChip(
                      selected = assigned == style,
                      onClick = { onAssignTargetStyle(target, style) },
                      label = { Text(style.label, style = MaterialTheme.typography.labelSmall) }
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  // Full Parameter Tuning Dialog
  tuningPreset?.let { base ->
    var draft by remember(base) { mutableStateOf(base) }
    AlertDialog(
      onDismissRequest = { tuningPreset = null },
      title = { Text("Tune: ${draft.name}", fontWeight = FontWeight.Bold) },
      text = {
        Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Duration: ${draft.durationMs} ms", style = MaterialTheme.typography.labelSmall)
          Slider(value = draft.durationMs.toFloat(), onValueChange = { draft = draft.copy(durationMs = it.roundToInt()) }, valueRange = 120f..2500f)

          Text("Delay: ${draft.delayMs} ms", style = MaterialTheme.typography.labelSmall)
          Slider(value = draft.delayMs.toFloat(), onValueChange = { draft = draft.copy(delayMs = it.roundToInt()) }, valueRange = 0f..1000f)

          Text("Speed: ${String.format("%.2fx", draft.speed)}", style = MaterialTheme.typography.labelSmall)
          Slider(value = draft.speed, onValueChange = { draft = draft.copy(speed = it) }, valueRange = 0.25f..3.0f)

          Text("Intensity: ${String.format("%.2f", draft.intensity)}", style = MaterialTheme.typography.labelSmall)
          Slider(value = draft.intensity, onValueChange = { draft = draft.copy(intensity = it) }, valueRange = 0.1f..1.5f)

          Text("Start Scale: ${String.format("%.2fx", draft.startScale)}", style = MaterialTheme.typography.labelSmall)
          Slider(value = draft.startScale, onValueChange = { draft = draft.copy(startScale = it) }, valueRange = 0.2f..1.6f)

          Text("Rotation Z: ${draft.rotationDeg.roundToInt()}°", style = MaterialTheme.typography.labelSmall)
          Slider(value = draft.rotationDeg, onValueChange = { draft = draft.copy(rotationDeg = it) }, valueRange = -360f..360f)

          Text("Blur Amount: ${draft.blurDp.roundToInt()} dp", style = MaterialTheme.typography.labelSmall)
          Slider(value = draft.blurDp, onValueChange = { draft = draft.copy(blurDp = it) }, valueRange = 0f..24f)

          Text("Motion Distance: ${draft.distanceDp.roundToInt()} dp", style = MaterialTheme.typography.labelSmall)
          Slider(value = draft.distanceDp, onValueChange = { draft = draft.copy(distanceDp = it) }, valueRange = 0f..160f)

          Text("Bounce Strength: ${String.format("%.2f", draft.bounceStrength)}", style = MaterialTheme.typography.labelSmall)
          Slider(value = draft.bounceStrength, onValueChange = { draft = draft.copy(bounceStrength = it) }, valueRange = 0f..1.5f)

          Text("Spring Damping: ${String.format("%.2f", draft.springDamping)}", style = MaterialTheme.typography.labelSmall)
          Slider(value = draft.springDamping, onValueChange = { draft = draft.copy(springDamping = it) }, valueRange = 0.2f..1.0f)

          Text("Direction", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
          FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            AnimationDirection.entries.forEach { d ->
              FilterChip(selected = draft.direction == d, onClick = { draft = draft.copy(direction = d) }, label = { Text(d.label, fontSize = 11.sp) })
            }
          }

          Text("Easing Curve", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
          FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            AnimationEasing.entries.forEach { e ->
              FilterChip(selected = draft.easing == e, onClick = { draft = draft.copy(easing = e) }, label = { Text(e.label, fontSize = 11.sp) })
            }
          }

          Text("Repeat Mode", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            AnimationRepeatModeOption.entries.forEach { rm ->
              FilterChip(selected = draft.repeatMode == rm, onClick = { draft = draft.copy(repeatMode = rm) }, label = { Text(rm.label) })
            }
          }
        }
      },
      confirmButton = {
        Button(onClick = {
          val saved = studioStore.saveCustomPreset(draft.copy(name = if (draft.isCustom) draft.name else "${draft.name} Tuned"))
          previewPreset = saved
          studioStore.applyPresetToComponent(selectedComponent, saved)
          statusToast = "Saved & applied '${saved.name}'."
          tuningPreset = null
        }) {
          Text("Save & Apply")
        }
      },
      dismissButton = {
        TextButton(onClick = { tuningPreset = null }) { Text("Cancel") }
      }
    )
  }

  renameTarget?.let { target ->
    AlertDialog(
      onDismissRequest = { renameTarget = null },
      title = { Text("Rename Preset") },
      text = {
        OutlinedTextField(value = renameDraft, onValueChange = { renameDraft = it }, singleLine = true, label = { Text("Preset Name") })
      },
      confirmButton = {
        Button(onClick = {
          studioStore.renameCustomPreset(target.id, renameDraft)
          renameTarget = null
        }) { Text("Save") }
      },
      dismissButton = { TextButton(onClick = { renameTarget = null }) { Text("Cancel") } }
    )
  }

  if (showImportExport) {
    AlertDialog(
      onDismissRequest = { showImportExport = false },
      title = { Text("Import / Export Animation JSON") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = jsonDraft,
            onValueChange = { jsonDraft = it; jsonError = null },
            maxLines = 8,
            label = { Text("Animation Preset JSON Array") },
            modifier = Modifier.fillMaxWidth()
          )
          jsonError?.let { Text(it, color = sonic.declineRed, style = MaterialTheme.typography.labelSmall) }
        }
      },
      confirmButton = {
        Button(onClick = {
          studioStore.importPresetsFromJson(jsonDraft)
            .onSuccess { count ->
              statusToast = "Imported $count custom animation preset(s)."
              showImportExport = false
            }
            .onFailure { jsonError = it.message ?: "Invalid JSON" }
        }) { Text("Import") }
      },
      dismissButton = {
        Row {
          TextButton(onClick = {
            clipboard.setText(AnnotatedString(jsonDraft))
            statusToast = "Copied custom preset JSON to clipboard."
          }) { Text("Copy") }
          TextButton(onClick = { showImportExport = false }) { Text("Close") }
        }
      }
    )
  }

  assignPack?.let { pack ->
    AlertDialog(
      onDismissRequest = { assignPack = null },
      title = { Text("Assign '${pack.name}'") },
      text = {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          AnimationTarget.entries.forEach { target ->
            val checked = selectedTargets.contains(target)
            FilterChip(
              selected = checked,
              onClick = { selectedTargets = if (checked) selectedTargets - target else selectedTargets + target },
              label = { Text(target.label, style = MaterialTheme.typography.labelSmall) }
            )
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            onApplyPackToTargets(pack, selectedTargets)
            assignPack = null
          },
          enabled = selectedTargets.isNotEmpty()
        ) { Text("Apply Selected") }
      },
      dismissButton = { TextButton(onClick = { assignPack = null }) { Text("Cancel") } }
    )
  }
}

@Composable
private fun PhoneComponentPreviewContent(
  component: AnimationComponentTarget,
  pose: AnimationPresetPose,
  accent: Color,
  lowRamMode: Boolean
) {
  Box(modifier = Modifier.fillMaxSize()) {
    when (component) {
      AnimationComponentTarget.CALLER_PHOTO -> {
        Box(
          modifier = Modifier
            .align(Alignment.TopCenter)
            .padding(top = 34.dp)
            .size(72.dp)
            .applyPresetPose(pose, lowRamMode)
            .clip(CircleShape)
            .background(accent.copy(alpha = 0.28f))
            .border(2.dp, accent, CircleShape),
          contentAlignment = Alignment.Center
        ) {
          Text("P", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 28.sp)
        }
      }
      AnimationComponentTarget.CALLER_NAME -> {
        Text(
          "Priya Raman",
          color = Color.White,
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold,
          modifier = Modifier
            .align(Alignment.Center)
            .applyPresetPose(pose, lowRamMode)
        )
      }
      AnimationComponentTarget.CALL_DURATION -> {
        Text(
          "02:14 • HD",
          color = Color(0xFF30D158),
          fontSize = 14.sp,
          fontWeight = FontWeight.SemiBold,
          modifier = Modifier
            .align(Alignment.Center)
            .applyPresetPose(pose, lowRamMode)
        )
      }
      AnimationComponentTarget.ACCEPT_BUTTON -> {
        Box(
          modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = 26.dp)
            .size(62.dp)
            .applyPresetPose(pose, lowRamMode)
            .clip(CircleShape)
            .background(Color(0xFF30D158)),
          contentAlignment = Alignment.Center
        ) {
          Icon(Icons.Default.Call, contentDescription = null, tint = Color.Black)
        }
      }
      AnimationComponentTarget.DECLINE_BUTTON -> {
        Box(
          modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = 26.dp)
            .size(62.dp)
            .applyPresetPose(pose, lowRamMode)
            .clip(CircleShape)
            .background(Color(0xFFFF453A)),
          contentAlignment = Alignment.Center
        ) {
          Icon(Icons.Default.CallEnd, contentDescription = null, tint = Color.White)
        }
      }
      AnimationComponentTarget.DYNAMIC_ISLAND -> {
        Row(
          modifier = Modifier
            .align(Alignment.TopCenter)
            .padding(top = 12.dp)
            .fillMaxWidth()
            .applyPresetPose(pose, lowRamMode)
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFF151C28))
            .border(1.dp, accent, RoundedCornerShape(24.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Box(Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF30D158)))
          Text("Priya • 01:08", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
          Icon(Icons.Default.Call, contentDescription = null, tint = Color(0xFF30D158), modifier = Modifier.size(14.dp))
        }
      }
      AnimationComponentTarget.DIAL_PAD, AnimationComponentTarget.DIAL_PAD_BUTTONS -> {
        Column(
          modifier = Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .applyPresetPose(pose, lowRamMode),
          verticalArrangement = Arrangement.spacedBy(6.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9")).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              row.forEach { d ->
                Box(
                  modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1A2433)),
                  contentAlignment = Alignment.Center
                ) {
                  Text(d, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
              }
            }
          }
        }
      }
      else -> {
        Column(
          modifier = Modifier
            .align(Alignment.Center)
            .fillMaxWidth()
            .applyPresetPose(pose, lowRamMode)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF141C2B))
            .border(1.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
            .padding(12.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Text(component.shortLabel.uppercase(), color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
          Text("Priya Raman", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
          Text("+91 98401 44210", color = Color.White.copy(alpha = 0.65f), fontSize = 10.sp)
        }
      }
    }
  }
}
