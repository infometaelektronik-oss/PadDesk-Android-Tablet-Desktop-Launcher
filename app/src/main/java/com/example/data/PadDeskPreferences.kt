package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AccentPreset
import com.example.model.ClockStylePreset
import com.example.model.IconPackStyle
import com.example.model.IconSizePreset
import com.example.model.PadDeskThemePreset
import com.example.model.PersonalizationSettings
import com.example.model.ScreenRotationMode
import com.example.model.SortOrder
import com.example.model.WindowSnapMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.padDeskDataStore: DataStore<Preferences> by preferencesDataStore(name = "paddesk_prefs")

class PadDeskPreferences(private val context: Context) {

    private object Keys {
        val THEME = stringPreferencesKey("theme_preset")
        val ICON_PACK = stringPreferencesKey("icon_pack")
        val ACCENT = stringPreferencesKey("accent")
        val GLASS_ENABLED = booleanPreferencesKey("glass_enabled")
        val GLASS_ALPHA = floatPreferencesKey("glass_alpha")
        val CLOCK_STYLE = stringPreferencesKey("clock_style")
        val DESKTOP_CLOCK = booleanPreferencesKey("desktop_clock")
        val HIDE_TOP_STATUS_BAR = booleanPreferencesKey("hide_top_status_bar")
        val HIDE_SYSTEM_CLOCK = booleanPreferencesKey("hide_system_clock_blacklist")
        val ICON_SIZE = stringPreferencesKey("icon_size")
        val AUTO_ALIGN = booleanPreferencesKey("auto_align")
        val SHOW_LABELS = booleanPreferencesKey("show_labels")
        val SORT_ORDER = stringPreferencesKey("sort_order")
        val GAME_MODE = booleanPreferencesKey("game_mode")
        val REFRESH_RATE = intPreferencesKey("refresh_rate_hz")
        val ROTATION_MODE = stringPreferencesKey("rotation_mode")
        val FREEFORM_PKGS = stringSetPreferencesKey("freeform_packages")
        val APP_SNAP_MODES = stringSetPreferencesKey("app_snap_modes")
        val CUSTOM_NAMES = stringSetPreferencesKey("custom_app_names")
        val CUSTOM_COLORS = stringSetPreferencesKey("custom_app_colors")
        val CUSTOM_ICON_URIS = stringSetPreferencesKey("custom_app_icon_uris")
        val HIDDEN_IDS = stringSetPreferencesKey("hidden_shortcut_ids")
        val CUSTOM_ORDER = stringPreferencesKey("custom_shortcut_order")
        val CUSTOM_OFFSETS = stringSetPreferencesKey("desktop_custom_offsets")
        val SHOW_HIDDEN = booleanPreferencesKey("show_hidden_apps")
    }

    val settingsFlow: Flow<PersonalizationSettings> = context.padDeskDataStore.data
        .catch { err ->
            if (err is IOException) emit(emptyPreferences()) else throw err
        }
        .map { prefs ->
        PersonalizationSettings(
            themePreset = PadDeskThemePreset.entries.firstOrNull { it.id == prefs[Keys.THEME] }
                ?: PadDeskThemePreset.PADDESK_NEON,
            iconPack = IconPackStyle.entries.firstOrNull { it.id == prefs[Keys.ICON_PACK] }
                ?: IconPackStyle.PADDESK_NEON,
            accent = AccentPreset.entries.firstOrNull { it.id == prefs[Keys.ACCENT] }
                ?: AccentPreset.ELECTRIC_BLUE,
            glassEnabled = prefs[Keys.GLASS_ENABLED] ?: true,
            glassAlpha = (prefs[Keys.GLASS_ALPHA] ?: 0.86f).coerceIn(0.62f, 1.0f),
            clockStyle = ClockStylePreset.entries.firstOrNull { it.id == prefs[Keys.CLOCK_STYLE] }
                ?: ClockStylePreset.WINDOWS_CLASSIC,
            showDesktopClockWidget = prefs[Keys.DESKTOP_CLOCK] ?: false,
            hideTopStatusBar = prefs[Keys.HIDE_TOP_STATUS_BAR] ?: true,
            hideSystemClockViaBlacklist = prefs[Keys.HIDE_SYSTEM_CLOCK] ?: false,
            iconSize = IconSizePreset.entries.firstOrNull { it.id == prefs[Keys.ICON_SIZE] }
                ?: IconSizePreset.MEDIUM,
            autoAlignIcons = prefs[Keys.AUTO_ALIGN] ?: true,
            showDesktopLabels = prefs[Keys.SHOW_LABELS] ?: true,
            sortOrder = SortOrder.entries.firstOrNull { it.id == prefs[Keys.SORT_ORDER] }
                ?: SortOrder.TYPE,
            gameModeEnabled = prefs[Keys.GAME_MODE] ?: false,
            targetRefreshRateHz = prefs[Keys.REFRESH_RATE] ?: 144,
            rotationMode = ScreenRotationMode.entries.firstOrNull { it.id == prefs[Keys.ROTATION_MODE] }
                ?: ScreenRotationMode.AUTO,
            freeformAppPackages = prefs[Keys.FREEFORM_PKGS] ?: emptySet(),
            appSnapModes = decodeSnapMap(prefs[Keys.APP_SNAP_MODES]),
            customAppNames = decodeStringMap(prefs[Keys.CUSTOM_NAMES]),
            customAppIconColors = decodeLongMap(prefs[Keys.CUSTOM_COLORS]),
            customAppIconUris = decodeStringMap(prefs[Keys.CUSTOM_ICON_URIS]),
            hiddenShortcutIds = prefs[Keys.HIDDEN_IDS] ?: emptySet(),
            customShortcutOrder = prefs[Keys.CUSTOM_ORDER]
                ?.split(SEP_LIST)
                ?.filter { it.isNotBlank() }
                ?: emptyList(),
            desktopCustomOffsets = decodeOffsetMap(prefs[Keys.CUSTOM_OFFSETS]),
            showHiddenApps = prefs[Keys.SHOW_HIDDEN] ?: false
        )
    }

    suspend fun save(settings: PersonalizationSettings) {
        context.padDeskDataStore.edit { prefs ->
            prefs[Keys.THEME] = settings.themePreset.id
            prefs[Keys.ICON_PACK] = settings.iconPack.id
            prefs[Keys.ACCENT] = settings.accent.id
            prefs[Keys.GLASS_ENABLED] = settings.glassEnabled
            prefs[Keys.GLASS_ALPHA] = settings.glassAlpha
            prefs[Keys.CLOCK_STYLE] = settings.clockStyle.id
            prefs[Keys.DESKTOP_CLOCK] = settings.showDesktopClockWidget
            prefs[Keys.HIDE_TOP_STATUS_BAR] = settings.hideTopStatusBar
            prefs[Keys.HIDE_SYSTEM_CLOCK] = settings.hideSystemClockViaBlacklist
            prefs[Keys.ICON_SIZE] = settings.iconSize.id
            prefs[Keys.AUTO_ALIGN] = settings.autoAlignIcons
            prefs[Keys.SHOW_LABELS] = settings.showDesktopLabels
            prefs[Keys.SORT_ORDER] = settings.sortOrder.id
            prefs[Keys.GAME_MODE] = settings.gameModeEnabled
            prefs[Keys.REFRESH_RATE] = settings.targetRefreshRateHz
            prefs[Keys.ROTATION_MODE] = settings.rotationMode.id
            prefs[Keys.FREEFORM_PKGS] = settings.freeformAppPackages
            prefs[Keys.APP_SNAP_MODES] = encodeSnapMap(settings.appSnapModes)
            prefs[Keys.CUSTOM_NAMES] = encodeStringMap(settings.customAppNames)
            prefs[Keys.CUSTOM_COLORS] = encodeLongMap(settings.customAppIconColors)
            prefs[Keys.CUSTOM_ICON_URIS] = encodeStringMap(settings.customAppIconUris)
            prefs[Keys.HIDDEN_IDS] = settings.hiddenShortcutIds
            prefs[Keys.CUSTOM_ORDER] = settings.customShortcutOrder.joinToString(SEP_LIST)
            prefs[Keys.CUSTOM_OFFSETS] = encodeOffsetMap(settings.desktopCustomOffsets)
            prefs[Keys.SHOW_HIDDEN] = settings.showHiddenApps
        }
    }

    private fun encodeStringMap(map: Map<String, String>): Set<String> =
        map.entries.map { "${it.key}$SEP_KV${it.value}" }.toSet()

    private fun decodeStringMap(raw: Set<String>?): Map<String, String> =
        raw.orEmpty().mapNotNull { entry ->
            val idx = entry.indexOf(SEP_KV)
            if (idx <= 0) null else entry.substring(0, idx) to entry.substring(idx + SEP_KV.length)
        }.toMap()

    private fun encodeLongMap(map: Map<String, Long>): Set<String> =
        map.entries.map { "${it.key}$SEP_KV${it.value}" }.toSet()

    private fun decodeLongMap(raw: Set<String>?): Map<String, Long> =
        decodeStringMap(raw).mapNotNull { (k, v) -> v.toLongOrNull()?.let { k to it } }.toMap()

    private fun encodeSnapMap(map: Map<String, WindowSnapMode>): Set<String> =
        map.entries.map { "${it.key}$SEP_KV${it.value.id}" }.toSet()

    private fun decodeSnapMap(raw: Set<String>?): Map<String, WindowSnapMode> =
        decodeStringMap(raw).mapNotNull { (k, v) ->
            WindowSnapMode.entries.firstOrNull { it.id == v }?.let { k to it }
        }.toMap()

    private fun encodeOffsetMap(map: Map<String, Pair<Float, Float>>): Set<String> =
        map.entries.map { "${it.key}$SEP_KV${it.value.first},${it.value.second}" }.toSet()

    private fun decodeOffsetMap(raw: Set<String>?): Map<String, Pair<Float, Float>> =
        decodeStringMap(raw).mapNotNull { (k, v) ->
            val parts = v.split(",")
            if (parts.size != 2) null else {
                val x = parts[0].toFloatOrNull()
                val y = parts[1].toFloatOrNull()
                if (x != null && y != null) k to (x to y) else null
            }
        }.toMap()

    companion object {
        private const val SEP_KV = "|||"
        private const val SEP_LIST = ";;;"
    }
}
