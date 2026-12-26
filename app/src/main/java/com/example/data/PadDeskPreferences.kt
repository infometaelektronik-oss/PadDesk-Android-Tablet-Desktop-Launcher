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
import com.example.model.FKeyActionType
import com.example.model.FKeyBinding
import com.example.model.FontFamilyPreset
import com.example.model.FontScalePreset
import com.example.model.FontWeightPreset
import com.example.model.GameModeConfig
import com.example.model.GameProfile
import com.example.model.IconPackStyle
import com.example.model.IconSizePreset
import com.example.model.KeyboardLayoutMode
import com.example.model.KeyboardThemePreset
import com.example.model.PadDeskThemePreset
import com.example.model.PersonalizationSettings
import com.example.model.ScreenRotationMode
import com.example.model.SortOrder
import com.example.model.WindowSnapMode
import com.example.model.defaultFKeyBindings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

val Context.padDeskDataStore: DataStore<Preferences> by preferencesDataStore(name = "paddesk_prefs")

class PadDeskPreferences(private val context: Context) {

    private object Keys {
        val THEME = stringPreferencesKey("theme_preset")
        val ICON_PACK = stringPreferencesKey("icon_pack")
        val ACCENT = stringPreferencesKey("accent")
        val FONT_FAMILY = stringPreferencesKey("font_family")
        val FONT_SCALE = stringPreferencesKey("font_scale")
        val FONT_WEIGHT = stringPreferencesKey("font_weight")
        val GLASS_ENABLED = booleanPreferencesKey("glass_enabled")
        val GLASS_ALPHA = floatPreferencesKey("glass_alpha")
        val CLOCK_STYLE = stringPreferencesKey("clock_style")
        val DESKTOP_CLOCK = booleanPreferencesKey("desktop_clock")
        val HIDE_TOP_STATUS_BAR = booleanPreferencesKey("hide_top_status_bar")
        val HIDE_SYSTEM_CLOCK = booleanPreferencesKey("hide_system_clock_blacklist")
        val ICON_BLACKLIST = stringSetPreferencesKey("sysui_icon_blacklist")
        val ANIM_SCALE = floatPreferencesKey("sysui_anim_scale")
        val HIDE_NAV_GESTURE = booleanPreferencesKey("sysui_hide_nav")
        val CUSTOM_DPI = intPreferencesKey("sysui_custom_dpi")
        val ICON_SIZE = stringPreferencesKey("icon_size")
        val AUTO_ALIGN = booleanPreferencesKey("auto_align")
        val SHOW_LABELS = booleanPreferencesKey("show_labels")
        val SORT_ORDER = stringPreferencesKey("sort_order")
        val GAME_MODE = booleanPreferencesKey("game_mode")
        val GM_HZ = intPreferencesKey("gm_hz")
        val GM_DISABLE_GLASS = booleanPreferencesKey("gm_disable_glass")
        val GM_AUTO_RAM = booleanPreferencesKey("gm_auto_ram")
        val GM_LOCK_LAND = booleanPreferencesKey("gm_lock_landscape")
        val GM_DND_HINT = booleanPreferencesKey("gm_dnd_hint")
        val GM_PROTECTED = stringSetPreferencesKey("gm_protected_pkgs")
        val GM_KILL_TARGETS = stringSetPreferencesKey("gm_kill_targets")
        val REFRESH_RATE = intPreferencesKey("refresh_rate_hz")
        val ROTATION_MODE = stringPreferencesKey("rotation_mode")
        val GLOBAL_FREEFORM = booleanPreferencesKey("global_freeform_enabled")
        val FREEFORM_PKGS = stringSetPreferencesKey("freeform_packages")
        val FULLSCREEN_EX_PKGS = stringSetPreferencesKey("fullscreen_exception_pkgs")
        val APP_SNAP_MODES = stringSetPreferencesKey("app_snap_modes")
        val SHOW_ALL_DESKTOP = booleanPreferencesKey("show_all_desktop")
        val DESKTOP_PINNED = stringSetPreferencesKey("custom_desktop_pinned")
        val TOOLS_FOLDER_IDS = stringSetPreferencesKey("custom_tools_folder_ids")
        val CUSTOM_NAMES = stringSetPreferencesKey("custom_app_names")
        val CUSTOM_COLORS = stringSetPreferencesKey("custom_app_colors")
        val CUSTOM_ICON_URIS = stringSetPreferencesKey("custom_app_icon_uris")
        val HIDDEN_IDS = stringSetPreferencesKey("hidden_shortcut_ids")
        val CUSTOM_ORDER = stringPreferencesKey("custom_shortcut_order")
        val CUSTOM_OFFSETS = stringSetPreferencesKey("desktop_custom_offsets")
        val SHOW_HIDDEN = booleanPreferencesKey("show_hidden_apps")
        val KB_THEME = stringPreferencesKey("kb_theme")
        val KB_LAYOUT = stringPreferencesKey("kb_layout")
        val KB_NUMPAD = booleanPreferencesKey("kb_numpad")
        val KB_FKEYS = booleanPreferencesKey("kb_fkeys")
        val KB_ESC_HOME = booleanPreferencesKey("kb_esc_home")
        val KB_HEIGHT = intPreferencesKey("kb_height_dp")
        val KB_FKEY_BINDINGS = stringPreferencesKey("kb_fkey_bindings")
        val FLUENT_STYLE_MIGRATED = booleanPreferencesKey("win11_fluent_style_v1")
        val FREE_DRAG_MIGRATED = booleanPreferencesKey("free_drag_default_v1")
        val EMPTY_DESKTOP_MIGRATED = booleanPreferencesKey("empty_desktop_v1")
        val TASKBAR_SMALL_BTN = booleanPreferencesKey("taskbar_small_buttons")
        val START_EMPTY_DESKTOP = booleanPreferencesKey("start_with_empty_desktop")
        val ADB_HOST = stringPreferencesKey("adb_host")
        val ADB_PORT = intPreferencesKey("adb_connect_port")
        val ADB_AUTO_CONNECT = booleanPreferencesKey("adb_auto_connect")
        val EXP_VIRTUAL_DISPLAY = booleanPreferencesKey("exp_virtual_display")
        val RAM_SAVER_ENABLED = booleanPreferencesKey("ram_saver_enabled")
        val RAM_SAVER_INTERVAL = intPreferencesKey("ram_saver_interval_min")
        val RAM_SAVER_EXCLUDED = stringSetPreferencesKey("ram_saver_excluded_pkgs")
        val GM_OVERLAY = booleanPreferencesKey("gm_overlay_enabled")
        val GM_OVERHEAT = intPreferencesKey("gm_overheat_threshold_c")
        val GM_PROFILES = stringSetPreferencesKey("gm_game_profiles")
    }

    val settingsFlow: Flow<PersonalizationSettings> = context.padDeskDataStore.data
        .catch { err ->
            if (err is IOException) emit(emptyPreferences()) else throw err
        }
        .map { prefs ->
            val dpiRaw = prefs[Keys.CUSTOM_DPI] ?: -1
            val fluentMigrated = prefs[Keys.FLUENT_STYLE_MIGRATED] ?: false
            val freeDragMigrated = prefs[Keys.FREE_DRAG_MIGRATED] ?: false
            val emptyDesktopMigrated = prefs[Keys.EMPTY_DESKTOP_MIGRATED] ?: false
            PersonalizationSettings(
                themePreset = if (!fluentMigrated) PadDeskThemePreset.WIN11_FROST else (
                    PadDeskThemePreset.entries.firstOrNull { it.id == prefs[Keys.THEME] }
                        ?: PadDeskThemePreset.WIN11_FROST
                    ),
                iconPack = if (!fluentMigrated) IconPackStyle.FLUENT_3D else (
                    IconPackStyle.entries.firstOrNull { it.id == prefs[Keys.ICON_PACK] }
                        ?: IconPackStyle.FLUENT_3D
                    ),
                accent = AccentPreset.entries.firstOrNull { it.id == prefs[Keys.ACCENT] }
                    ?: AccentPreset.ELECTRIC_BLUE,
                fontFamily = FontFamilyPreset.entries.firstOrNull { it.id == prefs[Keys.FONT_FAMILY] }
                    ?: FontFamilyPreset.INTER,
                fontScale = FontScalePreset.entries.firstOrNull { it.id == prefs[Keys.FONT_SCALE] }
                    ?: FontScalePreset.NORMAL,
                fontWeight = FontWeightPreset.entries.firstOrNull { it.id == prefs[Keys.FONT_WEIGHT] }
                    ?: FontWeightPreset.REGULAR,
                glassEnabled = prefs[Keys.GLASS_ENABLED] ?: true,
                glassAlpha = (prefs[Keys.GLASS_ALPHA] ?: 0.86f).coerceIn(0.62f, 1.0f),
                clockStyle = ClockStylePreset.entries.firstOrNull { it.id == prefs[Keys.CLOCK_STYLE] }
                    ?: ClockStylePreset.WINDOWS_CLASSIC,
                showDesktopClockWidget = prefs[Keys.DESKTOP_CLOCK] ?: false,
                hideTopStatusBar = prefs[Keys.HIDE_TOP_STATUS_BAR] ?: true,
                hideSystemClockViaBlacklist = prefs[Keys.HIDE_SYSTEM_CLOCK] ?: false,
                iconBlacklist = prefs[Keys.ICON_BLACKLIST] ?: emptySet(),
                animationScale = (prefs[Keys.ANIM_SCALE] ?: 0.5f).coerceIn(0f, 1.5f),
                hideNavBarGestureMode = prefs[Keys.HIDE_NAV_GESTURE] ?: false,
                customDpiOverride = if (dpiRaw > 0) dpiRaw else null,
                iconSize = IconSizePreset.entries.firstOrNull { it.id == prefs[Keys.ICON_SIZE] }
                    ?: IconSizePreset.MEDIUM,
                autoAlignIcons = if (!freeDragMigrated) false else (prefs[Keys.AUTO_ALIGN] ?: false),
                showDesktopLabels = prefs[Keys.SHOW_LABELS] ?: true,
                sortOrder = SortOrder.entries.firstOrNull { it.id == prefs[Keys.SORT_ORDER] }
                    ?: SortOrder.TYPE,
                gameModeEnabled = prefs[Keys.GAME_MODE] ?: false,
                gameModeConfig = GameModeConfig(
                    lockRefreshRateHz = prefs[Keys.GM_HZ] ?: 144,
                    disableGlassEffects = prefs[Keys.GM_DISABLE_GLASS] ?: true,
                    autoCleanRamOnEnable = prefs[Keys.GM_AUTO_RAM] ?: true,
                    lockLandscape = prefs[Keys.GM_LOCK_LAND] ?: true,
                    enableDndHint = prefs[Keys.GM_DND_HINT] ?: true,
                    protectedPackages = prefs[Keys.GM_PROTECTED] ?: emptySet(),
                    killTargetPackages = prefs[Keys.GM_KILL_TARGETS] ?: emptySet(),
                    showInGameOverlay = prefs[Keys.GM_OVERLAY] ?: false,
                    overheatThresholdC = (prefs[Keys.GM_OVERHEAT] ?: 42).coerceIn(36, 55),
                    gameProfiles = decodeGameProfiles(prefs[Keys.GM_PROFILES])
                ),
                targetRefreshRateHz = prefs[Keys.REFRESH_RATE] ?: 144,
                rotationMode = ScreenRotationMode.entries.firstOrNull { it.id == prefs[Keys.ROTATION_MODE] }
                    ?: ScreenRotationMode.AUTO,
                globalFreeformEnabled = prefs[Keys.GLOBAL_FREEFORM] ?: true,
                freeformAppPackages = prefs[Keys.FREEFORM_PKGS] ?: emptySet(),
                fullscreenExceptionPackages = prefs[Keys.FULLSCREEN_EX_PKGS] ?: emptySet(),
                appSnapModes = decodeSnapMap(prefs[Keys.APP_SNAP_MODES]),
                showAllAppsOnDesktop = prefs[Keys.SHOW_ALL_DESKTOP] ?: false,
                customDesktopPinnedIds = prefs[Keys.DESKTOP_PINNED] ?: emptySet(),
                customToolsFolderIds = prefs[Keys.TOOLS_FOLDER_IDS] ?: emptySet(),
                customAppNames = decodeStringMap(prefs[Keys.CUSTOM_NAMES]),
                customAppIconColors = decodeLongMap(prefs[Keys.CUSTOM_COLORS]),
                customAppIconUris = decodeStringMap(prefs[Keys.CUSTOM_ICON_URIS]),
                hiddenShortcutIds = prefs[Keys.HIDDEN_IDS] ?: emptySet(),
                customShortcutOrder = prefs[Keys.CUSTOM_ORDER]
                    ?.split(SEP_LIST)
                    ?.filter { it.isNotBlank() }
                    ?: emptyList(),
                desktopCustomOffsets = decodeOffsetMap(prefs[Keys.CUSTOM_OFFSETS]),
                showHiddenApps = prefs[Keys.SHOW_HIDDEN] ?: false,
                keyboardTheme = KeyboardThemePreset.entries.firstOrNull { it.id == prefs[Keys.KB_THEME] }
                    ?: KeyboardThemePreset.WIN11_FROST,
                keyboardLayout = KeyboardLayoutMode.entries.firstOrNull { it.id == prefs[Keys.KB_LAYOUT] }
                    ?: KeyboardLayoutMode.TR_Q,
                keyboardShowNumpad = prefs[Keys.KB_NUMPAD] ?: true,
                keyboardShowFKeys = prefs[Keys.KB_FKEYS] ?: true,
                keyboardEscReturnsToLauncher = prefs[Keys.KB_ESC_HOME] ?: true,
                keyboardHeightDp = (prefs[Keys.KB_HEIGHT] ?: 276).coerceIn(220, 380),
                fKeyBindings = decodeFKeyBindings(prefs[Keys.KB_FKEY_BINDINGS]),
                taskbarSmallButtons = prefs[Keys.TASKBAR_SMALL_BTN] ?: false,
                startWithEmptyDesktop = if (!emptyDesktopMigrated) true else (prefs[Keys.START_EMPTY_DESKTOP] ?: true),
                adbHost = prefs[Keys.ADB_HOST]?.ifBlank { "127.0.0.1" } ?: "127.0.0.1",
                adbConnectPort = (prefs[Keys.ADB_PORT] ?: 5555).coerceIn(1, 65535),
                adbAutoConnect = prefs[Keys.ADB_AUTO_CONNECT] ?: true,
                experimentalVirtualDisplay = prefs[Keys.EXP_VIRTUAL_DISPLAY] ?: false,
                ramSaverEnabled = prefs[Keys.RAM_SAVER_ENABLED] ?: false,
                ramSaverIntervalMinutes = (prefs[Keys.RAM_SAVER_INTERVAL] ?: 10).coerceIn(1, 120),
                ramSaverExcludedPackages = prefs[Keys.RAM_SAVER_EXCLUDED] ?: emptySet()
            )
        }

    suspend fun save(settings: PersonalizationSettings) {
        context.padDeskDataStore.edit { prefs ->
            prefs[Keys.THEME] = settings.themePreset.id
            prefs[Keys.ICON_PACK] = settings.iconPack.id
            prefs[Keys.ACCENT] = settings.accent.id
            prefs[Keys.FONT_FAMILY] = settings.fontFamily.id
            prefs[Keys.FONT_SCALE] = settings.fontScale.id
            prefs[Keys.FONT_WEIGHT] = settings.fontWeight.id
            prefs[Keys.GLASS_ENABLED] = settings.glassEnabled
            prefs[Keys.GLASS_ALPHA] = settings.glassAlpha
            prefs[Keys.CLOCK_STYLE] = settings.clockStyle.id
            prefs[Keys.DESKTOP_CLOCK] = settings.showDesktopClockWidget
            prefs[Keys.HIDE_TOP_STATUS_BAR] = settings.hideTopStatusBar
            prefs[Keys.HIDE_SYSTEM_CLOCK] = settings.hideSystemClockViaBlacklist
            prefs[Keys.ICON_BLACKLIST] = settings.iconBlacklist
            prefs[Keys.ANIM_SCALE] = settings.animationScale
            prefs[Keys.HIDE_NAV_GESTURE] = settings.hideNavBarGestureMode
            prefs[Keys.CUSTOM_DPI] = settings.customDpiOverride ?: -1
            prefs[Keys.ICON_SIZE] = settings.iconSize.id
            prefs[Keys.AUTO_ALIGN] = settings.autoAlignIcons
            prefs[Keys.SHOW_LABELS] = settings.showDesktopLabels
            prefs[Keys.SORT_ORDER] = settings.sortOrder.id
            prefs[Keys.GAME_MODE] = settings.gameModeEnabled
            prefs[Keys.GM_HZ] = settings.gameModeConfig.lockRefreshRateHz
            prefs[Keys.GM_DISABLE_GLASS] = settings.gameModeConfig.disableGlassEffects
            prefs[Keys.GM_AUTO_RAM] = settings.gameModeConfig.autoCleanRamOnEnable
            prefs[Keys.GM_LOCK_LAND] = settings.gameModeConfig.lockLandscape
            prefs[Keys.GM_DND_HINT] = settings.gameModeConfig.enableDndHint
            prefs[Keys.GM_PROTECTED] = settings.gameModeConfig.protectedPackages
            prefs[Keys.GM_KILL_TARGETS] = settings.gameModeConfig.killTargetPackages
            prefs[Keys.REFRESH_RATE] = settings.targetRefreshRateHz
            prefs[Keys.ROTATION_MODE] = settings.rotationMode.id
            prefs[Keys.GLOBAL_FREEFORM] = settings.globalFreeformEnabled
            prefs[Keys.FREEFORM_PKGS] = settings.freeformAppPackages
            prefs[Keys.FULLSCREEN_EX_PKGS] = settings.fullscreenExceptionPackages
            prefs[Keys.APP_SNAP_MODES] = encodeSnapMap(settings.appSnapModes)
            prefs[Keys.SHOW_ALL_DESKTOP] = settings.showAllAppsOnDesktop
            prefs[Keys.DESKTOP_PINNED] = settings.customDesktopPinnedIds
            prefs[Keys.TOOLS_FOLDER_IDS] = settings.customToolsFolderIds
            prefs[Keys.CUSTOM_NAMES] = encodeStringMap(settings.customAppNames)
            prefs[Keys.CUSTOM_COLORS] = encodeLongMap(settings.customAppIconColors)
            prefs[Keys.CUSTOM_ICON_URIS] = encodeStringMap(settings.customAppIconUris)
            prefs[Keys.HIDDEN_IDS] = settings.hiddenShortcutIds
            prefs[Keys.CUSTOM_ORDER] = settings.customShortcutOrder.joinToString(SEP_LIST)
            prefs[Keys.CUSTOM_OFFSETS] = encodeOffsetMap(settings.desktopCustomOffsets)
            prefs[Keys.SHOW_HIDDEN] = settings.showHiddenApps
            prefs[Keys.KB_THEME] = settings.keyboardTheme.id
            prefs[Keys.KB_LAYOUT] = settings.keyboardLayout.id
            prefs[Keys.KB_NUMPAD] = settings.keyboardShowNumpad
            prefs[Keys.KB_FKEYS] = settings.keyboardShowFKeys
            prefs[Keys.KB_ESC_HOME] = settings.keyboardEscReturnsToLauncher
            prefs[Keys.KB_HEIGHT] = settings.keyboardHeightDp
            prefs[Keys.KB_FKEY_BINDINGS] = encodeFKeyBindings(settings.fKeyBindings)
            prefs[Keys.TASKBAR_SMALL_BTN] = settings.taskbarSmallButtons
            prefs[Keys.START_EMPTY_DESKTOP] = settings.startWithEmptyDesktop
            prefs[Keys.ADB_HOST] = settings.adbHost
            prefs[Keys.ADB_PORT] = settings.adbConnectPort
            prefs[Keys.ADB_AUTO_CONNECT] = settings.adbAutoConnect
            prefs[Keys.EXP_VIRTUAL_DISPLAY] = settings.experimentalVirtualDisplay
            prefs[Keys.RAM_SAVER_ENABLED] = settings.ramSaverEnabled
            prefs[Keys.RAM_SAVER_INTERVAL] = settings.ramSaverIntervalMinutes
            prefs[Keys.RAM_SAVER_EXCLUDED] = settings.ramSaverExcludedPackages
            prefs[Keys.GM_OVERLAY] = settings.gameModeConfig.showInGameOverlay
            prefs[Keys.GM_OVERHEAT] = settings.gameModeConfig.overheatThresholdC
            prefs[Keys.GM_PROFILES] = encodeGameProfiles(settings.gameModeConfig.gameProfiles)
            prefs[Keys.FLUENT_STYLE_MIGRATED] = true
            prefs[Keys.FREE_DRAG_MIGRATED] = true
            prefs[Keys.EMPTY_DESKTOP_MIGRATED] = true
        }
    }

    private fun encodeFKeyBindings(list: List<FKeyBinding>): String =
        list.joinToString(SEP_LIST) { b ->
            listOf(b.key, b.label.replace(SEP_KV, " "), b.actionType.id, b.payload.replace(SEP_KV, " ")).joinToString(SEP_KV)
        }

    private fun decodeFKeyBindings(raw: String?): List<FKeyBinding> {
        if (raw.isNullOrBlank()) return defaultFKeyBindings()
        val parsed = raw.split(SEP_LIST).mapNotNull { entry ->
            val parts = entry.split(SEP_KV)
            if (parts.size < 4) return@mapNotNull null
            val type = FKeyActionType.entries.firstOrNull { it.id == parts[2] } ?: FKeyActionType.NONE
            FKeyBinding(parts[0], parts[1], type, parts[3])
        }
        return if (parsed.size == 12) parsed else defaultFKeyBindings()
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

    private fun encodeGameProfiles(map: Map<String, GameProfile>): Set<String> =
        map.entries.map { (pkg, p) -> "$pkg$SEP_KV${p.refreshRateHz},${p.brightnessFraction},${p.enableDnd}" }.toSet()

    private fun decodeGameProfiles(raw: Set<String>?): Map<String, GameProfile> =
        decodeStringMap(raw).mapNotNull { (pkg, value) ->
            val parts = value.split(",")
            if (parts.size < 3) return@mapNotNull null
            val hz = parts[0].toIntOrNull() ?: 144
            val br = parts[1].toFloatOrNull() ?: 0.85f
            val dnd = parts[2].toBooleanStrictOrNull() ?: true
            pkg to GameProfile(hz.coerceIn(60, 144), br.coerceIn(0.1f, 1f), dnd)
        }.toMap()

    companion object {
        private const val SEP_KV = "|||"
        private const val SEP_LIST = ";;;"
    }
}
