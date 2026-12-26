package com.example.model

import androidx.compose.runtime.Immutable

enum class PadDeskThemePreset(val id: String, val displayName: String, val description: String) {
    WIN7_AERO("win7_aero", "Windows 7 Aero Glass", "Parlak mavi cam kenarlar ve yumuşak köşeler"),
    WIN11_FROST("win11_frost", "Windows 11 Buzlu Koyu", "Modern buzlu koyu pencere görünümü"),
    PADDESK_NEON("paddesk_neon", "PadDesk Neon Gece", "Derin lacivert, elektrik mavi ve neon yeşil"),
    WIN10_FLAT("win10_flat", "Windows 10 Koyu Düz", "Keskin köşeli, en düşük RAM kullanımlı düz tema"),
    CLASSIC_LIGHT("classic_light", "Klasik Açık Masaüstü", "Aydınlık yüksek okunaklı masaüstü teması")
}

enum class IconPackStyle(val id: String, val displayName: String, val description: String) {
    FLUENT_3D("fluent_3d", "Windows 11 Fluent 3D", "Katmanlı parlak renkli modern Windows 11 simgeleri"),
    ALIENWARE_INVADER("alienware_invader", "Alienware Invader", "Krom gümüş, obsidyen siyah ve neon camgöbeği simgeler"),
    VIVID_GLASS("vivid_glass", "Canlı Cam 3D", "Koyu lacivert, parlak elektrik mavi ve mor derin 3D simgeler"),
    SOFT_FROST("soft_frost", "Yumuşak Buz", "Ferah pastel mavi, inci beyazı ve mat gümüş simgeler"),
    PADDESK_NEON("paddesk_neon", "PadDesk Neon", "Koyu çerçeve ve neon/mavi kenar çizgisi"),
    WIN11_ROUND("win11_round", "Windows 11 Yuvarlak", "Renkli dolgulu yuvarlak rozetler"),
    WIN10_FLAT("win10_flat", "Windows 10 Düz", "Keskin kare ve minimal kontur"),
    AERO_GLASS("aero_glass", "Aero Cam", "Parlak saydam cam çerçeveli simgeler"),
    ORIGINAL("original", "Orijinal Sistem", "Çerçevesiz doğal Android simgeleri")
}

enum class AccentPreset(val id: String, val displayName: String, val colorHex: Long) {
    ELECTRIC_BLUE("blue", "Elektrik Mavi", 0xFF0078FF),
    NEON_GREEN("green", "Neon Yeşil", 0xFF6BD81F),
    CYAN_AERO("cyan", "Aero Camgöbeği", 0xFF00B4D8),
    VIOLET_NIGHT("violet", "Mor Gece", 0xFF7C4DFF),
    AMBER_GOLD("amber", "Kehribar", 0xFFFFB300),
    CRIMSON("crimson", "Kızıl", 0xFFE53935)
}

enum class FontFamilyPreset(val id: String, val displayName: String, val previewText: String) {
    INTER("inter", "Inter (Varsayılan)", "Temiz ve dengeli modern arayüz"),
    PLUS_JAKARTA("jakarta", "Plus Jakarta Sans", "Yumuşak Windows 11 tarzı"),
    SPACE_GROTESK("space", "Space Grotesk", "Teknik ve keskin karakterli"),
    OUTFIT("outfit", "Outfit", "Yuvarlak ve ferah görünüm"),
    JETBRAINS_MONO("jetbrains", "JetBrains Mono", "Kod ve geliştirici stili"),
    ROBOTO_MONO("roboto_mono", "Roboto Mono", "Klasik sabit genişlikli terminal")
}

enum class FontScalePreset(val id: String, val displayName: String, val multiplier: Float) {
    SMALL("small", "Küçük", 0.90f),
    NORMAL("normal", "Normal", 1.00f),
    LARGE("large", "Büyük", 1.12f),
    XLARGE("xlarge", "Çok Büyük", 1.24f)
}

enum class FontWeightPreset(val id: String, val displayName: String, val weightDelta: Int) {
    LIGHT("light", "İnce", -100),
    REGULAR("regular", "Normal", 0),
    MEDIUM("medium", "Orta", 100),
    BOLD("bold", "Kalın", 200)
}

enum class ClockStylePreset(val id: String, val displayName: String) {
    WINDOWS_CLASSIC("classic", "Klasik Windows (24s + Tarih)"),
    DIGITAL_SECONDS("seconds", "Dijital Saniyeli"),
    TWELVE_HOUR("twelve", "12 Saat (AM/PM)"),
    NEON_DUAL("neon_dual", "Neon Çift Satır"),
    MINIMAL_INLINE("minimal", "Minimal Tek Satır"),
    COMPACT("compact", "Sadece Saat")
}

enum class IconSizePreset(val id: String, val displayName: String, val tileWidthDp: Int, val iconDp: Int) {
    SMALL("small", "Küçük", 76, 36),
    MEDIUM("medium", "Orta", 94, 46),
    LARGE("large", "Büyük", 112, 56)
}

enum class SortOrder(val id: String, val displayName: String) {
    NAME("name", "Ada göre"),
    TYPE("type", "Türüne göre"),
    CUSTOM("custom", "Özel sıra")
}

enum class WindowSnapMode(val id: String, val displayName: String) {
    FREE("free", "Serbest / Ortada"),
    MAXIMIZED("maximized", "Tam ekran"),
    SNAP_LEFT("left", "Sola yasla"),
    SNAP_RIGHT("right", "Sağa yasla"),
    DOCK_SIDE("side", "Yana al (Köşe)"),
    COMPACT("compact", "Küçültülmüş"),
    MINI("mini", "Daha da küçük")
}

enum class ScreenRotationMode(val id: String, val displayName: String) {
    AUTO("auto", "Otomatik"),
    LANDSCAPE("landscape", "Yatay"),
    REVERSE_LANDSCAPE("rev_landscape", "Ters Yatay"),
    PORTRAIT("portrait", "Dikey")
}

enum class KeyboardThemePreset(val id: String, val displayName: String) {
    WIN11_FROST("win11_frost", "Windows 11 Buzlu"),
    AERO_GLASS("aero_glass", "Aero Glass Mavi"),
    NEON_PADDESK("neon_paddesk", "PadDesk Neon Gece"),
    MECHANICAL_DARK("mech_dark", "Mekanik Koyu"),
    CLASSIC_LIGHT("light", "Klasik Açık"),
    TERMINAL_GREEN("term_green", "Terminal Yeşil")
}

enum class KeyboardLayoutMode(val id: String, val displayName: String) {
    TR_Q("tr_q", "Türkçe Q"),
    EN_US("en_us", "İngilizce US")
}

enum class FKeyActionType(val id: String, val displayName: String) {
    NONE("none", "Boş"),
    LAUNCHER_TOOL("tool", "PadDesk Aracı Aç"),
    SHORTCUT_COMBO("combo", "Klavye Kısayolu"),
    INSERT_TEXT("text", "Metin Yazdır"),
    SHELL_COMMAND("shell", "Shell Komutu"),
    GO_HOME("home", "Launcher'a Dön")
}

@Immutable
data class FKeyBinding(
    val key: String, // "F1".."F12"
    val label: String,
    val actionType: FKeyActionType,
    val payload: String
)

fun defaultFKeyBindings(): List<FKeyBinding> = listOf(
    FKeyBinding("F1", "Ayarlar", FKeyActionType.LAUNCHER_TOOL, "sys_settings"),
    FKeyBinding("F2", "Kopyala", FKeyActionType.SHORTCUT_COMBO, "CTRL+C"),
    FKeyBinding("F3", "Yapıştır", FKeyActionType.SHORTCUT_COMBO, "CTRL+V"),
    FKeyBinding("F4", "Seç Tümü", FKeyActionType.SHORTCUT_COMBO, "CTRL+A"),
    FKeyBinding("F5", "Yenile", FKeyActionType.LAUNCHER_TOOL, "reload"),
    FKeyBinding("F6", "Terminal", FKeyActionType.LAUNCHER_TOOL, "sys_terminal"),
    FKeyBinding("F7", "Dosyalar", FKeyActionType.LAUNCHER_TOOL, "sys_documents"),
    FKeyBinding("F8", "Oyun Modu", FKeyActionType.LAUNCHER_TOOL, "sys_game_mode"),
    FKeyBinding("F9", "Görev Y.", FKeyActionType.LAUNCHER_TOOL, "sys_task_manager"),
    FKeyBinding("F10", "Geri Al", FKeyActionType.SHORTCUT_COMBO, "CTRL+Z"),
    FKeyBinding("F11", "Sistem UI", FKeyActionType.LAUNCHER_TOOL, "sys_system_ui"),
    FKeyBinding("F12", "Ana Ekran", FKeyActionType.GO_HOME, "")
)

@Immutable
data class GameProfile(
    val refreshRateHz: Int = 144,
    val brightnessFraction: Float = 0.85f,
    val enableDnd: Boolean = true
)

@Immutable
data class GameModeConfig(
    val lockRefreshRateHz: Int = 144,
    val disableGlassEffects: Boolean = true,
    val autoCleanRamOnEnable: Boolean = true,
    val lockLandscape: Boolean = true,
    val enableDndHint: Boolean = true,
    val lockBrightnessFraction: Float? = null,
    val protectedPackages: Set<String> = emptySet(),
    val killTargetPackages: Set<String> = emptySet(),
    val showInGameOverlay: Boolean = false,
    val overheatThresholdC: Int = 42,
    val gameProfiles: Map<String, GameProfile> = emptyMap()
)

@Immutable
data class PersonalizationSettings(
    val themePreset: PadDeskThemePreset = PadDeskThemePreset.WIN11_FROST,
    val iconPack: IconPackStyle = IconPackStyle.FLUENT_3D,
    val accent: AccentPreset = AccentPreset.ELECTRIC_BLUE,
    val fontFamily: FontFamilyPreset = FontFamilyPreset.INTER,
    val fontScale: FontScalePreset = FontScalePreset.NORMAL,
    val fontWeight: FontWeightPreset = FontWeightPreset.REGULAR,
    val glassEnabled: Boolean = true,
    val glassAlpha: Float = 0.84f,
    val clockStyle: ClockStylePreset = ClockStylePreset.WINDOWS_CLASSIC,
    val showDesktopClockWidget: Boolean = false,
    val hideTopStatusBar: Boolean = true,
    val hideSystemClockViaBlacklist: Boolean = false,
    val iconBlacklist: Set<String> = emptySet(),
    val animationScale: Float = 0.5f,
    val hideNavBarGestureMode: Boolean = false,
    val customDpiOverride: Int? = null,
    val iconSize: IconSizePreset = IconSizePreset.MEDIUM,
    val autoAlignIcons: Boolean = false,
    val showDesktopLabels: Boolean = true,
    val sortOrder: SortOrder = SortOrder.TYPE,
    val gameModeEnabled: Boolean = false,
    val gameModeConfig: GameModeConfig = GameModeConfig(),
    val targetRefreshRateHz: Int = 144,
    val rotationMode: ScreenRotationMode = ScreenRotationMode.AUTO,
    // Global Freeform enabled by default so every app opens in a window!
    val globalFreeformEnabled: Boolean = true,
    val freeformAppPackages: Set<String> = emptySet(),
    val fullscreenExceptionPackages: Set<String> = emptySet(),
    val appSnapModes: Map<String, WindowSnapMode> = emptyMap(),
    // Clean curated desktop rules
    val showAllAppsOnDesktop: Boolean = false,
    val customDesktopPinnedIds: Set<String> = emptySet(),
    val customToolsFolderIds: Set<String> = emptySet(),
    val customAppNames: Map<String, String> = emptyMap(),
    val customAppIconColors: Map<String, Long> = emptyMap(),
    val customAppIconUris: Map<String, String> = emptyMap(),
    val hiddenShortcutIds: Set<String> = emptySet(),
    val customShortcutOrder: List<String> = emptyList(),
    val desktopCustomOffsets: Map<String, Pair<Float, Float>> = emptyMap(),
    val showHiddenApps: Boolean = false,
    // Windows-style On-Screen Keyboard settings
    val keyboardTheme: KeyboardThemePreset = KeyboardThemePreset.WIN11_FROST,
    val keyboardLayout: KeyboardLayoutMode = KeyboardLayoutMode.TR_Q,
    val keyboardShowNumpad: Boolean = true,
    val keyboardShowFKeys: Boolean = true,
    val keyboardEscReturnsToLauncher: Boolean = true,
    val keyboardHeightDp: Int = 276,
    val fKeyBindings: List<FKeyBinding> = defaultFKeyBindings(),
    // Taskbar slim controls
    val taskbarSmallButtons: Boolean = false,
    // Empty desktop default: user adds shortcuts manually from Start Menu
    val startWithEmptyDesktop: Boolean = true,
    // In-app Wireless ADB client settings
    val adbHost: String = "127.0.0.1",
    val adbConnectPort: Int = 5555,
    val adbAutoConnect: Boolean = true,
    // Experimental VirtualDisplay toggle for stubborn non-resizable games
    val experimentalVirtualDisplay: Boolean = false,
    // Automatic RAM saver
    val ramSaverEnabled: Boolean = false,
    val ramSaverIntervalMinutes: Int = 10,
    val ramSaverExcludedPackages: Set<String> = emptySet()
)
