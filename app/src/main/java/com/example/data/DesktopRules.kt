package com.example.data

import com.example.model.DesktopShortcut
import com.example.model.ShortcutTarget
import com.example.model.SystemToolType

/**
 * Curates the clean PC-style desktop layout requested for Xiaomi Mi Pad 6:
 * - System items: Bilgisayar, Belgelerim, Ağ, Çöp Kutusu, Araçlar
 * - Desktop pinned apps: PUBG Mobile, PUBG Mobile Flash, Delta Force, Garena Delta Force, Gemini, Cloud
 * - Araçlar folder contents: Komut Penceresi, Kaydedici, Kişiselleştir, Mi Home, Vahale TV App,
 *   Vahale TV Kontrol, Vector TV Launcher, WPS Office, WPS WPA Tester, WPS App
 */
object DesktopRules {

    val DESKTOP_SYSTEM_TOOLS: List<SystemToolType> = listOf(
        SystemToolType.COMPUTER,
        SystemToolType.DOCUMENTS,
        SystemToolType.NETWORK,
        SystemToolType.RECYCLE_BIN,
        SystemToolType.TOOLS_FOLDER,
        SystemToolType.GAMES_FOLDER
    )

    val DEFAULT_TOOLS_FOLDER_SYSTEM_TOOLS: List<SystemToolType> = listOf(
        SystemToolType.TERMINAL,
        SystemToolType.PERSONALIZE
    )

    private val TOOLS_KEYWORDS: List<String> = listOf(
        "kaydedici", "recorder",
        "mi home", "xiaomi.smarthome",
        "vahale tv app", "vahale tv kontrol", "vahale",
        "vector tv launcher", "vector tv",
        "wps office", "cn.wps.moffice",
        "wps wpa tester", "wpatester",
        "wps app", "wpsapp"
    )

    private val DESKTOP_PINNED_KEYWORDS: List<String> = listOf(
        "pubg mobile flash",
        "pubg mobile",
        "com.tencent.ig",
        "com.pubg",
        "garena delta force",
        "delta force",
        "com.garena.game.df",
        "gemini",
        "bard",
        "cloud"
    )

    fun matchesToolsFolder(shortcut: DesktopShortcut): Boolean {
        if (shortcut.target is ShortcutTarget.SystemTool) {
            return shortcut.target.tool in DEFAULT_TOOLS_FOLDER_SYSTEM_TOOLS
        }
        val haystack = buildHaystack(shortcut)
        return TOOLS_KEYWORDS.any { haystack.contains(it) }
    }

    private val GAME_KEYWORDS: List<String> = listOf(
        "pubg", "com.tencent.ig", "com.pubg",
        "delta force", "com.garena.game.df",
        "arena breakout", "com.proximabeta.mf",
        "call of duty", "com.activision.callofduty",
        "modern ops", "edkon.modernops",
        "free fire", "com.dts.freefire",
        "genshin", "mihoyo", "honkai",
        "minecraft", "roblox", "fortnite",
        "brawl stars", "clash", "supercell",
        "mobile legends", "wild rift", "valorant",
        "asphalt", "efootball", "fifa", "fc mobile",
        "stumble", "subway surfers", "shadow fight",
        "standoff", "critical ops", "warzone",
        "com.garena.", "game"
    )

    fun matchesGamesFolder(shortcut: DesktopShortcut): Boolean {
        if (shortcut.target !is ShortcutTarget.AndroidApp) return false
        val haystack = buildHaystack(shortcut)
        return GAME_KEYWORDS.any { haystack.contains(it) }
    }

    fun matchesDesktopPinned(shortcut: DesktopShortcut): Boolean {
        if (shortcut.target is ShortcutTarget.SystemTool) {
            return shortcut.target.tool in DESKTOP_SYSTEM_TOOLS
        }
        if (shortcut.target is ShortcutTarget.DesktopFile) return true
        val haystack = buildHaystack(shortcut)
        return DESKTOP_PINNED_KEYWORDS.any { haystack.contains(it) }
    }

    private fun buildHaystack(shortcut: DesktopShortcut): String {
        val pkg = (shortcut.target as? ShortcutTarget.AndroidApp)?.packageName.orEmpty()
        return "${shortcut.originalLabel} ${shortcut.label} $pkg".lowercase()
    }
}
