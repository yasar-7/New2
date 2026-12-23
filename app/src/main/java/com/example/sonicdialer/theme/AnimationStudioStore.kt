package com.example.sonicdialer.theme

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

private val Context.sonicAnimStudioPrefs: DataStore<Preferences> by preferencesDataStore(name = "sonic_anim_studio_v2")

/**
 * Persistent DataStore repository for SONIC AI Dialer 2.0 Animation Studio:
 * - Maps all 15 real UI components to chosen presets from the 540+ catalog or custom presets
 * - Persists favourite preset IDs, user-created/duplicated/renamed presets, and tuned overrides
 */
class AnimationStudioStore(private val context: Context) {
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  private object Keys {
    val COMPONENT_ASSIGNMENTS = stringPreferencesKey("component_assignments_json")
    val CUSTOM_PRESETS = stringPreferencesKey("custom_presets_json")
    val FAVORITE_IDS = stringPreferencesKey("favorite_preset_ids")
  }

  private val _componentAssignments = MutableStateFlow<Map<AnimationComponentTarget, AnimationPreset>>(emptyMap())
  val componentAssignments: StateFlow<Map<AnimationComponentTarget, AnimationPreset>> = _componentAssignments.asStateFlow()

  private val _customPresets = MutableStateFlow<List<AnimationPreset>>(emptyList())
  val customPresets: StateFlow<List<AnimationPreset>> = _customPresets.asStateFlow()

  private val _favoriteIds = MutableStateFlow<Set<String>>(emptySet())
  val favoriteIds: StateFlow<Set<String>> = _favoriteIds.asStateFlow()

  init {
    scope.launch {
      context.sonicAnimStudioPrefs.data
        .catch { e ->
          if (e is IOException) emit(androidx.datastore.preferences.core.emptyPreferences()) else throw e
        }
        .collect { prefs ->
          _customPresets.value = decodeCustomPresets(prefs[Keys.CUSTOM_PRESETS])
          _favoriteIds.value = decodeFavorites(prefs[Keys.FAVORITE_IDS])
          _componentAssignments.value = decodeAssignments(prefs[Keys.COMPONENT_ASSIGNMENTS])
        }
    }
  }

  fun allPresets(): List<AnimationPreset> = _customPresets.value + AnimationPresetCatalog.builtInPresets

  fun presetFor(component: AnimationComponentTarget): AnimationPreset? = _componentAssignments.value[component]

  fun applyPresetToComponent(component: AnimationComponentTarget, preset: AnimationPreset) {
    val clean = preset.sanitized()
    val updated = _componentAssignments.value.toMutableMap().apply { put(component, clean) }
    _componentAssignments.value = updated
    scope.launch {
      context.sonicAnimStudioPrefs.edit { prefs ->
        prefs[Keys.COMPONENT_ASSIGNMENTS] = encodeAssignments(updated)
      }
    }
  }

  fun resetComponent(component: AnimationComponentTarget) {
    val updated = _componentAssignments.value.toMutableMap().apply { remove(component) }
    _componentAssignments.value = updated
    scope.launch {
      context.sonicAnimStudioPrefs.edit { prefs ->
        prefs[Keys.COMPONENT_ASSIGNMENTS] = encodeAssignments(updated)
      }
    }
  }

  fun restoreAllDefaults() {
    _componentAssignments.value = emptyMap()
    scope.launch {
      context.sonicAnimStudioPrefs.edit { prefs ->
        prefs.remove(Keys.COMPONENT_ASSIGNMENTS)
      }
    }
  }

  fun toggleFavorite(presetId: String) {
    val next = _favoriteIds.value.toMutableSet().apply {
      if (contains(presetId)) remove(presetId) else add(presetId)
    }
    _favoriteIds.value = next
    scope.launch {
      context.sonicAnimStudioPrefs.edit { prefs ->
        prefs[Keys.FAVORITE_IDS] = next.joinToString(",")
      }
    }
  }

  fun saveCustomPreset(preset: AnimationPreset): AnimationPreset {
    val clean = preset.copy(
      id = if (preset.isCustom) preset.id else "custom_${System.currentTimeMillis()}_${preset.name.hashCode() and 0xFFFF}",
      isCustom = true
    ).sanitized()
    val nextList = listOf(clean) + _customPresets.value.filterNot { it.id == clean.id }
    _customPresets.value = nextList
    persistCustomPresets(nextList)
    return clean
  }

  fun duplicatePreset(source: AnimationPreset, newName: String = "${source.name} Copy"): AnimationPreset {
    val copy = source.copy(
      id = "custom_${System.currentTimeMillis()}_${source.id.hashCode() and 0xFFFF}",
      name = newName.trim().take(48).ifBlank { "${source.name} Copy" },
      isCustom = true
    ).sanitized()
    return saveCustomPreset(copy)
  }

  fun renameCustomPreset(id: String, newName: String) {
    val trimmed = newName.trim().take(48)
    if (trimmed.isBlank()) return
    val next = _customPresets.value.map { if (it.id == id) it.copy(name = trimmed) else it }
    _customPresets.value = next
    persistCustomPresets(next)
  }

  fun deleteCustomPreset(id: String) {
    val next = _customPresets.value.filterNot { it.id == id }
    _customPresets.value = next
    persistCustomPresets(next)
  }

  fun importPresetsFromJson(rawJson: String): Result<Int> {
    return AnimationPresetSerializer.listFromJson(rawJson).map { imported ->
      val normalized = imported.mapIndexed { i, p ->
        p.copy(id = "custom_imp_${System.currentTimeMillis()}_$i", isCustom = true).sanitized()
      }
      val next = normalized + _customPresets.value
      _customPresets.value = next
      persistCustomPresets(next)
      normalized.size
    }
  }

  fun exportAllCustomJson(): String = AnimationPresetSerializer.listToJson(_customPresets.value)

  private fun persistCustomPresets(list: List<AnimationPreset>) {
    scope.launch {
      context.sonicAnimStudioPrefs.edit { prefs ->
        prefs[Keys.CUSTOM_PRESETS] = AnimationPresetSerializer.listToJson(list)
      }
    }
  }

  private fun encodeAssignments(map: Map<AnimationComponentTarget, AnimationPreset>): String {
    val root = JSONObject()
    map.forEach { (component, preset) ->
      root.put(component.name, AnimationPresetSerializer.toJson(preset))
    }
    return root.toString()
  }

  private fun decodeAssignments(raw: String?): Map<AnimationComponentTarget, AnimationPreset> {
    if (raw.isNullOrBlank()) return emptyMap()
    return runCatching {
      val root = JSONObject(raw)
      val out = LinkedHashMap<AnimationComponentTarget, AnimationPreset>()
      val keys = root.keys()
      while (keys.hasNext()) {
        val k = keys.next()
        val component = runCatching { AnimationComponentTarget.valueOf(k) }.getOrNull() ?: continue
        val presetObj = root.optJSONObject(k) ?: continue
        val preset = AnimationPresetSerializer.fromJson(presetObj) ?: continue
        out[component] = preset
      }
      out
    }.getOrDefault(emptyMap())
  }

  private fun decodeCustomPresets(raw: String?): List<AnimationPreset> {
    if (raw.isNullOrBlank()) return emptyList()
    return AnimationPresetSerializer.listFromJson(raw).getOrDefault(emptyList())
  }

  private fun decodeFavorites(raw: String?): Set<String> {
    if (raw.isNullOrBlank()) return emptySet()
    return raw.split(",").map { it.trim() }.filter { it.isNotBlank() }.toSet()
  }
}
