package com.example.sonicdialer.ui.screens.settings

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.sonicdialer.data.model.AiLanguageOption
import com.example.sonicdialer.data.model.AnimationSpeedOption
import com.example.sonicdialer.data.model.SonicSettings
import com.example.sonicdialer.telecom.SystemTelephonyHelper
import com.example.sonicdialer.theme.ThemeAssetStorage
import com.example.ui.theme.LocalSonicColors
import kotlin.math.roundToInt

@Composable
fun SonicShieldSettingsScreen(
  settings: SonicSettings,
  isCallScreeningHeld: Boolean,
  onRequestCallScreening: () -> Unit,
  onUpdateSettings: ((SonicSettings) -> SonicSettings) -> Unit,
  onOpenShieldTab: () -> Unit,
  onBack: () -> Unit
) {
  val sonic = LocalSonicColors.current
  SettingsScaffoldPage("SONIC Shield Settings", "Spam screening, caller lookup & call protection", onBack) {
    item {
      SettingsGroupCard("Real-Time Screening & Caller ID") {
        SettingsRoleRow(
          title = "Android Call Screening Role",
          subtitle = if (isCallScreeningHeld) "Active system CallScreeningService" else "Grant role for pre-ring spam blocking",
          isActive = isCallScreeningHeld,
          onAction = onRequestCallScreening,
          testTagName = "shield_role_enable_btn"
        )
        SettingsToggleRow(
          title = "Smart Call Screening (Silence Unknown)",
          subtitle = "Automatically silence callers not saved in your contacts",
          checked = settings.smartCallScreening,
          onCheckedChange = { v -> onUpdateSettings { it.copy(smartCallScreening = v) } },
          testTagName = "shield_smart_screening_switch"
        )
        SettingsToggleRow(
          title = "External Caller ID Lookup",
          subtitle = "Query configured lookup endpoint for unknown numbers",
          checked = settings.externalLookupEnabled,
          onCheckedChange = { v -> onUpdateSettings { it.copy(externalLookupEnabled = v) } }
        )
        OutlinedTextField(
          value = settings.externalLookupUrlTemplate,
          onValueChange = { url -> onUpdateSettings { it.copy(externalLookupUrlTemplate = url.trim()) } },
          label = { Text("Optional HTTPS Lookup Template ({number})") },
          placeholder = { Text("https://api.example.com/lookup?num={number}") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )
      }
    }
    item {
      SettingsGroupCard("Block Rules & Spam Reports") {
        SettingsActionRow(
          title = "Open SONIC Shield & Recordings",
          subtitle = "Manage number series rules, spam reports & call lookup",
          icon = Icons.Default.Shield,
          iconTint = sonic.callGreen,
          onClick = onOpenShieldTab
        )
      }
    }
  }
}

@Composable
fun VoiceAssistantSettingsScreen(
  settings: SonicSettings,
  onUpdateSettings: ((SonicSettings) -> SonicSettings) -> Unit,
  onOpenVoiceAssistant: () -> Unit,
  onBack: () -> Unit
) {
  val sonic = LocalSonicColors.current
  SettingsScaffoldPage("Voice Assistant Settings", "English, Tamil, Tanglish & voice automation", onBack) {
    item {
      SettingsGroupCard("Voice & Language Recognition") {
        SettingsChipGroup(
          title = "Preferred Assistant Language",
          options = AiLanguageOption.entries,
          selected = settings.aiPreferredLanguage,
          labelFor = { it.label },
          onSelect = { lang -> onUpdateSettings { it.copy(aiPreferredLanguage = lang) } }
        )
        SettingsToggleRow(
          title = "Keep Command & Chat History",
          subtitle = "Preserve recent assistant commands in session",
          checked = settings.voiceHistoryEnabled,
          onCheckedChange = { v -> onUpdateSettings { it.copy(voiceHistoryEnabled = v) } }
        )
        SettingsToggleRow(
          title = "Text-to-Speech Voice Feedback",
          subtitle = "Speak assistant confirmations aloud using Android TTS",
          checked = settings.voiceTtsFeedbackEnabled,
          onCheckedChange = { v -> onUpdateSettings { it.copy(voiceTtsFeedbackEnabled = v) } }
        )
        SettingsToggleRow(
          title = "Offline NLU Fallback",
          subtitle = "Always process local dial, missed-call & reminder intents offline",
          checked = settings.aiOfflineFallbackEnabled,
          onCheckedChange = { v -> onUpdateSettings { it.copy(aiOfflineFallbackEnabled = v) } }
        )
      }
    }
    item {
      SettingsGroupCard("Assistant Launch") {
        SettingsActionRow(
          title = "Open SONIC AI Assistant",
          subtitle = "Test voice commands in English, தமிழ் or Tanglish",
          icon = Icons.Default.GraphicEq,
          iconTint = sonic.callGreen,
          onClick = onOpenVoiceAssistant
        )
      }
    }
  }
}

@Composable
fun GameModeSettingsScreen(
  settings: SonicSettings,
  onUpdateSettings: ((SonicSettings) -> SonicSettings) -> Unit,
  onApplyLowCacheNow: () -> Unit,
  onBack: () -> Unit
) {
  val sonic = LocalSonicColors.current
  SettingsScaffoldPage("Game Mode Settings", "Maximize FPS, silence distractions & protect touch", onBack) {
    item {
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (settings.gameModeEnabled) sonic.callGreen.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(
              Icons.Default.SportsEsports,
              contentDescription = null,
              tint = if (settings.gameModeEnabled) sonic.callGreen else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
              if (settings.gameModeEnabled) "Game Mode is ACTIVE" else "Game Mode is OFF",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold
            )
          }
          Text(
            "When active, SONIC strips GPU blur shaders, pauses decorative animations, suppresses non-essential background AI/cache overhead, and guards against accidental taps.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          SettingsToggleRow(
            title = "Enable Game Mode",
            subtitle = "Master switch for lightweight gaming behavior",
            checked = settings.gameModeEnabled,
            onCheckedChange = { enabled ->
              onUpdateSettings { it.copy(gameModeEnabled = enabled) }
              if (enabled) onApplyLowCacheNow()
            },
            testTagName = "game_mode_master_switch"
          )
        }
      }
    }

    item {
      SettingsGroupCard("Active Game Mode Controls") {
        SettingsToggleRow(
          title = "Pause Decorative Animations",
          subtitle = "Stops Animation Store loops & button spring effects",
          checked = settings.gameModePauseHeavyAnimations,
          onCheckedChange = { v -> onUpdateSettings { it.copy(gameModePauseHeavyAnimations = v) } }
        )
        SettingsToggleRow(
          title = "Disable Liquid Glass Blur Shaders",
          subtitle = "Replaces API 31+ RenderEffect blur with zero-cost dark glass",
          checked = settings.gameModeDisableGlassBlur,
          onCheckedChange = { v -> onUpdateSettings { it.copy(gameModeDisableGlassBlur = v) } }
        )
        SettingsToggleRow(
          title = "Lower Image Memory Cache",
          subtitle = "Frees Coil bitmap memory immediately for foreground games",
          checked = settings.gameModeLowerImageCache,
          onCheckedChange = { v ->
            onUpdateSettings { it.copy(gameModeLowerImageCache = v) }
            if (v) onApplyLowCacheNow()
          }
        )
        SettingsToggleRow(
          title = "Pause Background AI Tasks",
          subtitle = "Suspends non-interactive AI requests while Game Mode is active",
          checked = settings.gameModePauseBackgroundAi,
          onCheckedChange = { v -> onUpdateSettings { it.copy(gameModePauseBackgroundAi = v) } }
        )
        SettingsToggleRow(
          title = "Hide Floating Dynamic Pill Overlay",
          subtitle = "Hides the active-call Dynamic Pill overlay during gameplay",
          checked = settings.gameModeHideDynamicPillOverlay,
          onCheckedChange = { v -> onUpdateSettings { it.copy(gameModeHideDynamicPillOverlay = v) } }
        )
        SettingsToggleRow(
          title = "In-Game Accidental Touch Guard",
          subtitle = "Keeps incoming controls guarded against stray gaming touches",
          checked = settings.lockControlsInGame,
          onCheckedChange = { v -> onUpdateSettings { it.copy(lockControlsInGame = v) } }
        )
      }
    }
  }
}

private data class AuditedPermissionRow(
  val title: String,
  val purpose: String,
  val isGranted: Boolean,
  val isRequired: Boolean,
  val statusLabel: String,
  val actionLabel: String = "Enable",
  val testTagName: String,
  val onAction: () -> Unit
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrivacyPermissionsSettingsScreen(
  isDefaultDialer: Boolean,
  isCallScreeningHeld: Boolean,
  onRequestDefaultDialer: () -> Unit,
  onRequestCallScreening: () -> Unit,
  onBack: () -> Unit
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val sonic = LocalSonicColors.current
  var refreshTick by remember { mutableIntStateOf(0) }

  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        refreshTick++
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  val multiPermLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestMultiplePermissions()
  ) { refreshTick++ }

  val singlePermLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestPermission()
  ) { refreshTick++ }

  fun isPermGranted(perm: String): Boolean =
    ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED

  fun openAppSettings() {
    val intent = Intent(
      Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
      Uri.parse("package:${context.packageName}")
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(intent) }
  }

  fun openBatteryOptimizationSettings() {
    val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
      .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    if (!runCatching { context.startActivity(intent); true }.getOrDefault(false)) {
      openAppSettings()
    }
  }

  val hasOverlay = remember(refreshTick) { Settings.canDrawOverlays(context) }
  val canFullScreen = remember(refreshTick) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
      SystemTelephonyHelper.canUseFullScreenIntent(context)
    } else true
  }
  val hasMic = remember(refreshTick) { isPermGranted(Manifest.permission.RECORD_AUDIO) }
  val hasPhonePerms = remember(refreshTick) {
    listOf(
      Manifest.permission.CALL_PHONE,
      Manifest.permission.READ_PHONE_STATE,
      Manifest.permission.ANSWER_PHONE_CALLS,
      Manifest.permission.READ_PHONE_NUMBERS
    ).all { isPermGranted(it) }
  }
  val hasCallLog = remember(refreshTick) {
    isPermGranted(Manifest.permission.READ_CALL_LOG) &&
      isPermGranted(Manifest.permission.WRITE_CALL_LOG)
  }
  val hasContacts = remember(refreshTick) {
    isPermGranted(Manifest.permission.READ_CONTACTS) &&
      isPermGranted(Manifest.permission.WRITE_CONTACTS)
  }
  val hasNotifications = remember(refreshTick) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      isPermGranted(Manifest.permission.POST_NOTIFICATIONS)
    } else true
  }
  val hasBluetooth = remember(refreshTick) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      isPermGranted(Manifest.permission.BLUETOOTH_CONNECT)
    } else true
  }
  val ignoringBatteryOpt = remember(refreshTick) {
    val pm = context.getSystemService(PowerManager::class.java)
    pm?.isIgnoringBatteryOptimizations(context.packageName) ?: false
  }

  val roleRows = listOf(
    AuditedPermissionRow(
      title = "Default Phone App Role",
      purpose = "Required to display incoming, outgoing, and active call screens.",
      isGranted = isDefaultDialer,
      isRequired = true,
      statusLabel = if (isDefaultDialer) "Granted" else "Not Set",
      actionLabel = "Set Default",
      testTagName = "privacy_default_dialer_btn",
      onAction = onRequestDefaultDialer
    ),
    AuditedPermissionRow(
      title = "Caller ID & Spam Screening Role",
      purpose = "Lets SONIC Shield inspect unknown callers before the phone rings.",
      isGranted = isCallScreeningHeld,
      isRequired = false,
      statusLabel = if (isCallScreeningHeld) "Granted" else "Not Set",
      actionLabel = "Enable",
      testTagName = "privacy_screening_btn",
      onAction = onRequestCallScreening
    )
  )

  val runtimeRows = buildList {
    add(
      AuditedPermissionRow(
        title = "Calling & Phone State",
        purpose = "Places/answers calls, detects ringing state, and reads active SIM slots.",
        isGranted = hasPhonePerms,
        isRequired = true,
        statusLabel = if (hasPhonePerms) "Granted" else "Denied",
        actionLabel = "Enable",
        testTagName = "privacy_phone_btn",
        onAction = {
          multiPermLauncher.launch(
            arrayOf(
              Manifest.permission.CALL_PHONE,
              Manifest.permission.READ_PHONE_STATE,
              Manifest.permission.ANSWER_PHONE_CALLS,
              Manifest.permission.READ_PHONE_NUMBERS
            )
          )
        }
      )
    )
    add(
      AuditedPermissionRow(
        title = "Call History",
        purpose = "Displays, searches, and manages Recent Calls inside the dialer.",
        isGranted = hasCallLog,
        isRequired = true,
        statusLabel = if (hasCallLog) "Granted" else "Denied",
        actionLabel = "Enable",
        testTagName = "privacy_call_log_btn",
        onAction = {
          multiPermLauncher.launch(
            arrayOf(Manifest.permission.READ_CALL_LOG, Manifest.permission.WRITE_CALL_LOG)
          )
        }
      )
    )
    add(
      AuditedPermissionRow(
        title = "Contacts",
        purpose = "Shows contact names, T9 search matches, favourites, and edits.",
        isGranted = hasContacts,
        isRequired = true,
        statusLabel = if (hasContacts) "Granted" else "Denied",
        actionLabel = "Enable",
        testTagName = "privacy_contacts_btn",
        onAction = {
          multiPermLauncher.launch(
            arrayOf(Manifest.permission.READ_CONTACTS, Manifest.permission.WRITE_CONTACTS)
          )
        }
      )
    )
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      add(
        AuditedPermissionRow(
          title = "Notifications (POST_NOTIFICATIONS)",
          purpose = "Shows incoming call alerts, ongoing call controls, and missed call reminders.",
          isGranted = hasNotifications,
          isRequired = true,
          statusLabel = if (hasNotifications) "Granted" else "Denied",
          actionLabel = "Enable",
          testTagName = "privacy_notifications_btn",
          onAction = { singlePermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
        )
      )
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      add(
        AuditedPermissionRow(
          title = "Bluetooth Audio (BLUETOOTH_CONNECT)",
          purpose = "Routes call audio to Bluetooth headsets and shows connected device name.",
          isGranted = hasBluetooth,
          isRequired = false,
          statusLabel = if (hasBluetooth) "Granted" else "Denied",
          actionLabel = "Enable",
          testTagName = "privacy_bluetooth_btn",
          onAction = { singlePermLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT) }
        )
      )
    }
    add(
      AuditedPermissionRow(
        title = "Microphone (Call Recording)",
        purpose = "Used only when you manually enable call recording or voice commands.",
        isGranted = hasMic,
        isRequired = false,
        statusLabel = if (hasMic) "Granted" else "Denied",
        actionLabel = "Enable",
        testTagName = "privacy_mic_btn",
        onAction = { singlePermLauncher.launch(Manifest.permission.RECORD_AUDIO) }
      )
    )
  }

  val specialRows = buildList {
    add(
      AuditedPermissionRow(
        title = "Display Over Other Apps",
        purpose = "Allows the floating Dynamic Call Pill to appear over games and other apps.",
        isGranted = hasOverlay,
        isRequired = false,
        statusLabel = if (hasOverlay) "Granted" else "Not Set",
        actionLabel = "Open",
        testTagName = "privacy_overlay_btn",
        onAction = { SystemTelephonyHelper.openOverlayPermissionSettings(context) }
      )
    )
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
      add(
        AuditedPermissionRow(
          title = "Full-Screen Call Intent",
          purpose = "Lets incoming calls wake the lock screen in full-screen mode (Android 14+).",
          isGranted = canFullScreen,
          isRequired = false,
          statusLabel = if (canFullScreen) "Granted" else "Not Set",
          actionLabel = "Open",
          testTagName = "privacy_fullscreen_btn",
          onAction = { SystemTelephonyHelper.openFullScreenIntentSettings(context) }
        )
      )
    }
    add(
      AuditedPermissionRow(
        title = "Battery Optimization Exemption",
        purpose = "Prevents Realme UI / Android from pausing incoming call services in background.",
        isGranted = ignoringBatteryOpt,
        isRequired = false,
        statusLabel = if (ignoringBatteryOpt) "Unrestricted" else "Not Set",
        actionLabel = "Guide",
        testTagName = "privacy_battery_opt_btn",
        onAction = ::openBatteryOptimizationSettings
      )
    )
  }

  val allRows = roleRows + runtimeRows + specialRows
  val grantedCount = allRows.count { it.isGranted }
  val requiredMissing = allRows.count { it.isRequired && !it.isGranted }

  SettingsScaffoldPage("Privacy and Permissions", "Live audit • Refreshes automatically on return", onBack) {
    item {
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (requiredMissing == 0) sonic.callGreen.copy(alpha = 0.14f) else sonic.warningAmber.copy(alpha = 0.14f),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            "$grantedCount / ${allRows.size} Permissions Active",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
          )
          Text(
            if (requiredMissing == 0) {
              "All required dialer permissions and roles are granted."
            } else {
              "$requiredMissing required permission(s) missing. Tap Enable or open App Settings below."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
              onClick = ::openAppSettings,
              modifier = Modifier.weight(1f).testTag("privacy_open_app_settings_btn")
            ) {
              Icon(Icons.Default.Settings, contentDescription = null)
              Spacer(Modifier.width(6.dp))
              Text("App Settings")
            }
            OutlinedButton(
              onClick = ::openBatteryOptimizationSettings,
              modifier = Modifier.weight(1f).testTag("privacy_open_battery_btn")
            ) {
              Icon(Icons.Default.BatteryChargingFull, contentDescription = null)
              Spacer(Modifier.width(6.dp))
              Text("Battery")
            }
          }
        }
      }
    }

    item {
      SettingsGroupCard("System Roles") {
        roleRows.forEach { row ->
          AuditedPermissionItemRow(row = row, onOpenSettings = ::openAppSettings)
        }
      }
    }

    item {
      SettingsGroupCard("Runtime Permissions") {
        runtimeRows.forEach { row ->
          AuditedPermissionItemRow(row = row, onOpenSettings = ::openAppSettings)
        }
      }
    }

    item {
      SettingsGroupCard("Special Access & Background") {
        specialRows.forEach { row ->
          AuditedPermissionItemRow(row = row, onOpenSettings = ::openAppSettings)
        }
      }
    }

    item {
      SettingsGroupCard("Data & Privacy Guarantees") {
        Text(
          "• Zero broad storage permissions: wallpapers, button photos, and contact avatars use Android Photo Picker (scoped one-time selection copied privately to app storage).\n" +
            "• Android Keystore AES-256-GCM encrypts all stored AI provider keys.\n" +
            "• Remote Theme & Animation Store downloads strictly enforce HTTPS and <= 128 KB non-executable JSON.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AuditedPermissionItemRow(
  row: AuditedPermissionRow,
  onOpenSettings: () -> Unit
) {
  val sonic = LocalSonicColors.current
  val statusColor = if (row.isGranted) sonic.callGreen else if (row.isRequired) sonic.declineRed else sonic.warningAmber
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 4.dp),
    verticalArrangement = Arrangement.spacedBy(4.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
        Text(row.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
          modifier = Modifier.padding(top = 2.dp)
        ) {
          PermissionBadge(
            text = row.statusLabel,
            color = statusColor
          )
          PermissionBadge(
            text = if (row.isRequired) "Required" else "Optional",
            color = if (row.isRequired) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
      if (!row.isGranted) {
        TextButton(
          onClick = row.onAction,
          modifier = Modifier.testTag(row.testTagName)
        ) {
          Text(row.actionLabel)
        }
      } else {
        TextButton(
          onClick = onOpenSettings,
          modifier = Modifier.testTag("${row.testTagName}_settings")
        ) {
          Text("Manage", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }
    }
    Text(
      row.purpose,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant
    )
  }
}

@Composable
private fun PermissionBadge(text: String, color: Color) {
  Surface(
    shape = RoundedCornerShape(50),
    color = color.copy(alpha = 0.16f)
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      color = color,
      fontWeight = FontWeight.SemiBold,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
    )
  }
}

@Composable
fun StorageDownloadsSettingsScreen(
  settings: SonicSettings,
  usage: ThemeAssetStorage.StorageUsageBreakdown,
  onUpdateSettings: ((SonicSettings) -> SonicSettings) -> Unit,
  onRefreshUsage: () -> Unit,
  onClearRemoteThemes: () -> Unit,
  onClearThemeAssets: () -> Unit,
  onClearContactPhotos: () -> Unit,
  onClearAnimationCache: () -> Unit,
  onBack: () -> Unit
) {
  val sonic = LocalSonicColors.current
  SettingsScaffoldPage("Storage and Downloads", "App-private media, store caches & limits", onBack) {
    item {
      SettingsGroupCard("Storage Footprint (${formatStorageBytes(usage.totalManagedBytes)})") {
        StorageStatRow("Theme & Button Photos", usage.themeAssetsBytes)
        StorageStatRow("Custom Contact Photos", usage.contactPhotosBytes)
        StorageStatRow("Online Theme Store Cache", usage.remoteThemesCacheBytes)
        StorageStatRow("Downloaded Animation Packs", usage.animationPacksBytes)
        StorageStatRow("Saved Call Recordings", usage.callRecordingsBytes)
        OutlinedButton(onClick = onRefreshUsage, modifier = Modifier.fillMaxWidth()) {
          Text("Refresh Storage Usage")
        }
      }
    }

    item {
      SettingsGroupCard("Download Cap & Cleanup") {
        Text("Maximum Store Cache Cap: ${settings.storeCacheMaxMb} MB")
        Slider(
          value = settings.storeCacheMaxMb.toFloat(),
          onValueChange = { v -> onUpdateSettings { it.copy(storeCacheMaxMb = v.roundToInt().coerceIn(8, 256)) } },
          valueRange = 8f..256f
        )
        OutlinedButton(onClick = onClearRemoteThemes, modifier = Modifier.fillMaxWidth()) {
          Text("Clear Online Theme Store Cache (${formatStorageBytes(usage.remoteThemesCacheBytes)})")
        }
        OutlinedButton(onClick = onClearAnimationCache, modifier = Modifier.fillMaxWidth()) {
          Text("Clear Downloaded Animation Packs (${formatStorageBytes(usage.animationPacksBytes)})")
        }
        Button(
          onClick = onClearThemeAssets,
          colors = ButtonDefaults.buttonColors(containerColor = sonic.declineRed),
          modifier = Modifier.fillMaxWidth()
        ) {
          Text("Clear Imported Wallpaper & Button Photos (${formatStorageBytes(usage.themeAssetsBytes)})")
        }
        Button(
          onClick = onClearContactPhotos,
          colors = ButtonDefaults.buttonColors(containerColor = sonic.declineRed),
          modifier = Modifier.fillMaxWidth()
        ) {
          Text("Clear All Custom Contact Photos (${formatStorageBytes(usage.contactPhotosBytes)})")
        }
      }
    }
  }
}

@Composable
private fun StorageStatRow(label: String, bytes: Long) {
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
    Text(label, style = MaterialTheme.typography.bodyMedium)
    Text(formatStorageBytes(bytes), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
  }
}

@Composable
fun PerformanceSettingsScreen(
  settings: SonicSettings,
  onUpdateSettings: ((SonicSettings) -> SonicSettings) -> Unit,
  onClearMemoryCache: () -> Unit,
  onBack: () -> Unit
) {
  SettingsScaffoldPage("Performance Settings", "Tuned for 4 GB RAM devices & low battery", onBack) {
    item {
      SettingsGroupCard("4 GB RAM & Battery Optimization") {
        SettingsToggleRow(
          title = "Low RAM Mode",
          subtitle = "Disables decorative shaders, lowers bitmap caching & saves memory",
          checked = settings.lowRamMode,
          onCheckedChange = { v ->
            onUpdateSettings { it.copy(lowRamMode = v) }
            if (v) onClearMemoryCache()
          },
          testTagName = "perf_low_ram_switch"
        )
        SettingsToggleRow(
          title = "Reduce Motion Globally",
          subtitle = "Minimizes spring bounces and continuous Canvas overlays",
          checked = settings.perfReduceMotion,
          onCheckedChange = { v -> onUpdateSettings { it.copy(perfReduceMotion = v) } },
          testTagName = "perf_reduce_motion_switch"
        )
        SettingsToggleRow(
          title = "Disable Decorative Shadows",
          subtitle = "Flattens elevation shadows on cards and dial pads for faster rendering",
          checked = settings.perfDisableShadows,
          onCheckedChange = { v -> onUpdateSettings { it.copy(perfDisableShadows = v) } }
        )
        SettingsChipGroup(
          title = "UI Animation Speed",
          options = AnimationSpeedOption.entries,
          selected = settings.animationSpeed,
          labelFor = { it.label },
          onSelect = { spd -> onUpdateSettings { it.copy(animationSpeed = spd) } }
        )
      }
    }

    item {
      SettingsGroupCard("Call History Memory Cap") {
        Text("Loaded Call History Depth: ${settings.perfLimitCallHistoryDepth} entries")
        Slider(
          value = settings.perfLimitCallHistoryDepth.toFloat(),
          onValueChange = { v ->
            onUpdateSettings { it.copy(perfLimitCallHistoryDepth = v.roundToInt().coerceIn(50, 500)) }
          },
          valueRange = 50f..500f
        )
        OutlinedButton(onClick = onClearMemoryCache, modifier = Modifier.fillMaxWidth()) {
          Text("Trim Image Memory Cache Now")
        }
      }
    }
  }
}
