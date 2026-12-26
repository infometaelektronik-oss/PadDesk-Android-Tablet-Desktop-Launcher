package com.example

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import android.content.pm.ResolveInfo
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import com.example.data.AdbConnectionState
import com.example.data.AppInfoRepository
import com.example.data.DesktopRules
import com.example.data.ShellBackend
import com.example.data.WirelessAdbClient
import com.example.model.DesktopShortcut
import com.example.model.ShortcutTarget
import com.example.model.SystemStatus
import com.example.model.SystemToolType
import com.example.model.defaultFKeyBindings
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PadDeskStartupTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun mainActivity_launchesWithoutCrash() {
        composeRule.waitForIdle()
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertTrue(context.getString(R.string.app_name) == "PadDesk")
    }

    @Test
    fun appInfoRepository_producesUniqueIdsWhenPackageHasMultipleLauncherActivities() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val shadowPm = shadowOf(context.packageManager)

        val sharedPkg = "com.miui.dualapp"
        val appInfo = ApplicationInfo().apply {
            packageName = sharedPkg
            name = "DualApp"
        }
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val first = ResolveInfo().apply {
            activityInfo = ActivityInfo().apply {
                packageName = sharedPkg
                name = "com.miui.dualapp.MainActivity"
                applicationInfo = appInfo
            }
            nonLocalizedLabel = "DualApp Main"
        }
        val second = ResolveInfo().apply {
            activityInfo = ActivityInfo().apply {
                packageName = sharedPkg
                name = "com.miui.dualapp.AltActivity"
                applicationInfo = appInfo
            }
            nonLocalizedLabel = "DualApp Alt"
        }
        shadowPm.addResolveInfoForIntent(launcherIntent, first)
        shadowPm.addResolveInfoForIntent(launcherIntent, second)

        val repo = AppInfoRepository(context)
        val result = runBlocking { repo.loadSystemAndInstalledShortcuts() }
        val ids = result.map { it.id }
        assertEquals("Shortcut IDs must be unique", ids.size, ids.toSet().size)
        assertTrue(ids.contains("app_$sharedPkg/com.miui.dualapp.MainActivity"))
        assertTrue(ids.contains("app_$sharedPkg/com.miui.dualapp.AltActivity"))
        assertTrue(ComponentName(sharedPkg, "com.miui.dualapp.MainActivity").packageName == sharedPkg)
    }

    @Test
    fun desktopRules_curatesDesktopAndToolsFolderAccurately() {
        fun app(label: String, pkg: String) = DesktopShortcut(
            id = "app_$pkg",
            originalLabel = label,
            label = label,
            target = ShortcutTarget.AndroidApp(pkg, "$pkg.Main")
        )
        fun sys(tool: SystemToolType) = DesktopShortcut(
            id = tool.id,
            originalLabel = tool.name,
            label = tool.name,
            target = ShortcutTarget.SystemTool(tool)
        )

        // Root desktop system items
        assertTrue(DesktopRules.matchesDesktopPinned(sys(SystemToolType.COMPUTER)))
        assertTrue(DesktopRules.matchesDesktopPinned(sys(SystemToolType.DOCUMENTS)))
        assertTrue(DesktopRules.matchesDesktopPinned(sys(SystemToolType.NETWORK)))
        assertTrue(DesktopRules.matchesDesktopPinned(sys(SystemToolType.RECYCLE_BIN)))
        assertTrue(DesktopRules.matchesDesktopPinned(sys(SystemToolType.TOOLS_FOLDER)))
        assertFalse(DesktopRules.matchesDesktopPinned(sys(SystemToolType.TERMINAL)))

        // Pinned desktop apps
        assertTrue(DesktopRules.matchesDesktopPinned(app("PUBG Mobile", "com.tencent.ig")))
        assertTrue(DesktopRules.matchesDesktopPinned(app("PUBG Mobile Flash", "com.pubg.flash")))
        assertTrue(DesktopRules.matchesDesktopPinned(app("Delta Force", "com.delta.force")))
        assertTrue(DesktopRules.matchesDesktopPinned(app("Garena Delta Force", "com.garena.game.df")))
        assertTrue(DesktopRules.matchesDesktopPinned(app("Gemini", "com.google.android.apps.bard")))
        assertTrue(DesktopRules.matchesDesktopPinned(app("Cloud", "com.example.cloud")))

        // Unrelated app stays off clean desktop
        assertFalse(DesktopRules.matchesDesktopPinned(app("Calculator", "com.android.calculator2")))

        // Araçlar folder items
        assertTrue(DesktopRules.matchesToolsFolder(sys(SystemToolType.TERMINAL)))
        assertTrue(DesktopRules.matchesToolsFolder(sys(SystemToolType.PERSONALIZE)))
        assertTrue(DesktopRules.matchesToolsFolder(app("Kaydedici", "com.android.soundrecorder")))
        assertTrue(DesktopRules.matchesToolsFolder(app("Mi Home", "com.xiaomi.smarthome")))
        assertTrue(DesktopRules.matchesToolsFolder(app("Vahale TV App", "com.vahale.tv")))
        assertTrue(DesktopRules.matchesToolsFolder(app("Vahale TV Kontrol", "com.vahale.control")))
        assertTrue(DesktopRules.matchesToolsFolder(app("Vector TV Launcher", "com.vector.tv")))
        assertTrue(DesktopRules.matchesToolsFolder(app("WPS Office", "cn.wps.moffice_eng")))
        assertTrue(DesktopRules.matchesToolsFolder(app("WPS WPA Tester", "com.tester.wpswpatester")))
        assertTrue(DesktopRules.matchesToolsFolder(app("WPS App", "com.wpsapp")))
    }

    @Test
    fun keyboard_defaultFKeyBindingsContainsTwelveUniqueKeys() {
        val bindings = defaultFKeyBindings()
        assertEquals(12, bindings.size)
        val expectedKeys = (1..12).map { "F$it" }.toSet()
        assertEquals(expectedKeys, bindings.map { it.key }.toSet())
    }

    @Test
    fun personalization_defaultsToWin11TaskbarAndFluent3DIcons() {
        val defaults = com.example.model.PersonalizationSettings()
        assertEquals(com.example.model.PadDeskThemePreset.WIN11_FROST, defaults.themePreset)
        assertEquals(com.example.model.IconPackStyle.FLUENT_3D, defaults.iconPack)
    }

    @Test
    fun wirelessAdb_parseShellResponse_extractsExitCodeAndDetectsAospErrors() {
        val okRes = WirelessAdbClient.parseShellResponse("1\r\n__PD_RC__:0\r\n")
        assertEquals(0, okRes.exitCode)
        assertEquals("1", okRes.stdout)
        assertEquals("", okRes.stderr)

        val failRc = WirelessAdbClient.parseShellResponse("permission denied\n__PD_RC__:126\n")
        assertEquals(126, failRc.exitCode)
        assertEquals("permission denied", failRc.stderr)

        val unknownOpt = WirelessAdbClient.parseShellResponse(
            "Error: Unknown option: --bounds\n__PD_RC__:0\n"
        )
        assertEquals(1, unknownOpt.exitCode)
        assertTrue(unknownOpt.stderr.contains("Unknown option", ignoreCase = true))

        val secErr = WirelessAdbClient.parseShellResponse(
            "java.lang.SecurityException: Permission denial\n__PD_RC__:0\n"
        )
        assertEquals(1, secErr.exitCode)
        assertTrue(secErr.stderr.contains("SecurityException"))
    }

    @Test
    fun shellBackend_extractTaskId_supportsAospAndAndroid14Formats() {
        val stackListDump = """
            RootTask id=1 bounds=[0,0][2880,1800] displayId=0 userId=0
              taskId=42: com.tencent.ig/com.epicgames.ue4.GameActivity bounds=[100,100][1500,900]
        """.trimIndent()
        assertEquals(42, ShellBackend.extractTaskId(stackListDump, "com.tencent.ig"))

        val activitiesDump = """
            * Task{9ab12cd #108 type=standard A=10241:com.android.chrome U=0 visible=true}
            * Task{5ef34aa #109 type=standard I=com.example.demo/.MainActivity U=0 visible=false}
        """.trimIndent()
        assertEquals(108, ShellBackend.extractTaskId(activitiesDump, "com.android.chrome"))
        assertEquals(109, ShellBackend.extractTaskId(activitiesDump, "com.example.demo"))

        val legacyDump = "id=77 visible=true com.spotify.music/com.spotify.music.MainActivity"
        assertEquals(77, ShellBackend.extractTaskId(legacyDump, "com.spotify.music"))

        // Escaped dots must not match arbitrary characters
        assertNull(ShellBackend.extractTaskId("taskId=99: comXtencentXig/Main", "com.tencent.ig"))
    }

    @Test
    fun systemStatusAndAdbState_haveSafeWifiAndDiscoveryDefaults() {
        val status = SystemStatus()
        assertFalse(status.isWifiEnabled)

        val adb = AdbConnectionState()
        assertFalse(adb.isConnected)
        assertNull(adb.discoveredHost)
        assertNull(adb.discoveredConnectPort)
        assertNull(adb.discoveredPairingPort)
    }
}
