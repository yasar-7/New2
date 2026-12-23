package com.example.sonicdialer.ui.screens.settings

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build

enum class InstallOriginType(val label: String) {
  SIDELOADED_OR_UNKNOWN("Sideloaded / Unknown Installer"),
  PLAY_STORE("Google Play Store"),
  THIRD_PARTY_STORE("App Store / Package Manager"),
  ADB_DEBUG("ADB / Development Install")
}

data class RestrictedSettingsDiagnosticReport(
  val androidRelease: String,
  val sdkInt: Int,
  val manufacturer: String,
  val brand: String,
  val model: String,
  val buildDisplay: String,
  val oemSkinNote: String,
  val installerPackage: String?,
  val installOrigin: InstallOriginType,
  val restrictedPermissionsOff: List<String>,
  val whyMenuMayBeMissing: List<String>,
  val recommendedSteps: List<String>
)

/**
 * Pure JVM-testable + Android runtime diagnostic helper explaining accurately why
 * Android 13+ (including Realme UI 4.0 on Realme 8 5G) may hide or omit the
 * `⋮ → Allow restricted settings` menu item in App Info.
 *
 * Never attempts to bypass Android security or falsely report restricted access as enabled.
 */
object RestrictedSettingsDiagnostics {

  fun classifyInstaller(installerPackage: String?): InstallOriginType {
    val pkg = installerPackage?.trim()?.lowercase().orEmpty()
    return when {
      pkg.isEmpty() -> InstallOriginType.SIDELOADED_OR_UNKNOWN
      pkg == "com.android.vending" -> InstallOriginType.PLAY_STORE
      pkg == "com.android.shell" -> InstallOriginType.ADB_DEBUG
      pkg in setOf(
        "com.google.android.packageinstaller",
        "com.android.packageinstaller",
        "com.coloros.filemanager",
        "com.oplus.filemanager",
        "com.mi.android.globalfileexplorer",
        "com.sec.android.app.myfiles"
      ) -> InstallOriginType.SIDELOADED_OR_UNKNOWN
      else -> InstallOriginType.THIRD_PARTY_STORE
    }
  }

  fun buildMissingMenuReasons(
    sdkInt: Int,
    installOrigin: InstallOriginType,
    manufacturer: String,
    restrictedPermissionsOff: List<String>
  ): List<String> = buildList {
    if (sdkInt < Build.VERSION_CODES.TIRAMISU) {
      add("This device runs Android API $sdkInt (< 13). Android only introduced the 'Allow restricted settings' gate on Android 13 (API 33+).")
    } else {
      when (installOrigin) {
        InstallOriginType.PLAY_STORE -> add(
          "This copy appears installed from Google Play Store. Android usually skips restricted-setting locks for store installs, so the ⋮ option may not appear at all."
        )
        InstallOriginType.ADB_DEBUG -> add(
          "This build was installed via ADB / development tools. On many Android 13+ builds, ADB installs are not locked in the same way as browser/file-manager APKs."
        )
        InstallOriginType.THIRD_PARTY_STORE -> add(
          "Installed via a third-party app store or package manager. Depending on OEM policy, Android may already allow or relocate the restricted-settings menu."
        )
        InstallOriginType.SIDELOADED_OR_UNKNOWN -> add(
          "Android 13+ hides '⋮ → Allow restricted settings' until you FIRST try tapping a restricted permission toggle (such as Overlay or Notification Listener) inside System Settings and see the 'Restricted setting' popup."
        )
      }
    }

    val m = manufacturer.lowercase()
    if (m.contains("realme") || m.contains("oppo") || m.contains("oneplus")) {
      add("Realme UI / ColorOS often places App Info menus differently: check the top-right ⋮ icon ONLY after attempting to toggle Overlay or Usage Access once, and check 'Battery usage → Allow background activity'.")
    } else if (m.contains("xiaomi") || m.contains("redmi") || m.contains("poco")) {
      add("MIUI / HyperOS may group sideload controls inside 'Other permissions' or 'Special permissions' instead of the top-right ⋮ menu.")
    } else if (m.contains("samsung")) {
      add("Samsung One UI keeps 'Allow restricted settings' inside App Info → ⋮ (top-right) after a restricted permission is tapped once.")
    }

    if (restrictedPermissionsOff.isEmpty()) {
      add("No optional restricted permissions are currently blocked here; if you already unlocked them previously, Android removes the ⋮ menu item.")
    }
  }

  fun buildRecommendedSteps(
    sdkInt: Int,
    installOrigin: InstallOriginType
  ): List<String> = buildList {
    if (sdkInt >= Build.VERSION_CODES.TIRAMISU && installOrigin == InstallOriginType.SIDELOADED_OR_UNKNOWN) {
      add("1. First tap 'Open' on Display Over Other Apps (or Usage Access) below and tap the toggle once so Android registers the restriction prompt.")
      add("2. Close that dialog, tap 'Open App Info', then look for the ⋮ (three-dot menu) in the top-right corner.")
      add("3. Tap 'Allow restricted settings' and confirm with your PIN, pattern, or fingerprint.")
      add("4. Return to SONIC AI Dialer — statuses refresh automatically on resume.")
    } else {
      add("1. Tap 'Open App Info' to inspect Permissions, Notifications, and Battery settings directly.")
      add("2. If you see a 'Restricted setting' dialog when enabling Overlay, re-open App Info and tap ⋮ → Allow restricted settings.")
      add("3. If the ⋮ menu is still absent on your build, check Realme UI / OEM Settings → Privacy → Special app access.")
    }
  }

  fun detectOemSkinNote(manufacturer: String, buildDisplay: String): String {
    val m = manufacturer.lowercase()
    return when {
      m.contains("realme") -> "Realme UI (${buildDisplay.take(40)})"
      m.contains("oppo") || m.contains("oneplus") -> "ColorOS / OxygenOS (${buildDisplay.take(40)})"
      m.contains("samsung") -> "One UI (${buildDisplay.take(40)})"
      m.contains("xiaomi") || m.contains("redmi") || m.contains("poco") -> "MIUI / HyperOS (${buildDisplay.take(40)})"
      else -> "${manufacturer.replaceFirstChar { it.uppercaseChar() }} (${buildDisplay.take(40)})"
    }
  }

  fun inspect(
    context: Context,
    hasOverlay: Boolean,
    hasUsageAccess: Boolean,
    hasNotifListener: Boolean
  ): RestrictedSettingsDiagnosticReport {
    val installerPkg = runCatching {
      val pm = context.packageManager
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        pm.getInstallSourceInfo(context.packageName).installingPackageName
      } else {
        @Suppress("DEPRECATION")
        pm.getInstallerPackageName(context.packageName)
      }
    }.getOrNull()

    val restrictedOff = buildList {
      if (!hasOverlay) add("Display Over Other Apps")
      if (!hasUsageAccess) add("Usage Access")
      if (!hasNotifListener) add("Notification Listener")
    }

    val origin = classifyInstaller(installerPkg)
    val sdk = Build.VERSION.SDK_INT
    val manufacturer = Build.MANUFACTURER.orEmpty()

    return RestrictedSettingsDiagnosticReport(
      androidRelease = Build.VERSION.RELEASE ?: "?",
      sdkInt = sdk,
      manufacturer = manufacturer,
      brand = Build.BRAND.orEmpty(),
      model = Build.MODEL.orEmpty(),
      buildDisplay = Build.DISPLAY.orEmpty(),
      oemSkinNote = detectOemSkinNote(manufacturer, Build.DISPLAY.orEmpty()),
      installerPackage = installerPkg,
      installOrigin = origin,
      restrictedPermissionsOff = restrictedOff,
      whyMenuMayBeMissing = buildMissingMenuReasons(sdk, origin, manufacturer, restrictedOff),
      recommendedSteps = buildRecommendedSteps(sdk, origin)
    )
  }
}
