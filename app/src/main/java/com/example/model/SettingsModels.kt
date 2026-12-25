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
    DOCK_SIDE("side", "Yana al (Köşe)")
}

enum class ScreenRotationMode(val id: String, val displayName: String) {
    AUTO("auto", "Otomatik"),
    LANDSCAPE("landscape", "Yatay"),
    REVERSE_LANDSCAPE("rev_landscape", "Ters Yatay"),
    PORTRAIT("portrait", "Dikey")
}

@Immutable
data class PersonalizationSettings(
    val themePreset: PadDeskThemePreset = PadDeskThemePreset.PADDESK_NEON,
    val iconPack: IconPackStyle = IconPackStyle.PADDESK_NEON,
    val accent: AccentPreset = AccentPreset.ELECTRIC_BLUE,
    val glassEnabled: Boolean = true,
    val glassAlpha: Float = 0.84f,
    val clockStyle: ClockStylePreset = ClockStylePreset.WINDOWS_CLASSIC,
    val showDesktopClockWidget: Boolean = false,
    val hideTopStatusBar: Boolean = true,
    val hideSystemClockViaBlacklist: Boolean = false,
    val iconSize: IconSizePreset = IconSizePreset.MEDIUM,
    val autoAlignIcons: Boolean = true,
    val showDesktopLabels: Boolean = true,
    val sortOrder: SortOrder = SortOrder.TYPE,
    val gameModeEnabled: Boolean = false,
    val targetRefreshRateHz: Int = 144,
    val rotationMode: ScreenRotationMode = ScreenRotationMode.AUTO,
    val freeformAppPackages: Set<String> = emptySet(),
    val appSnapModes: Map<String, WindowSnapMode> = emptyMap(),
    val customAppNames: Map<String, String> = emptyMap(),
    val customAppIconColors: Map<String, Long> = emptyMap(),
    val customAppIconUris: Map<String, String> = emptyMap(),
    val hiddenShortcutIds: Set<String> = emptySet(),
    val customShortcutOrder: List<String> = emptyList(),
    val desktopCustomOffsets: Map<String, Pair<Float, Float>> = emptyMap(),
    val showHiddenApps: Boolean = false
)
