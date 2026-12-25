package com.example

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import android.content.pm.ResolveInfo
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppInfoRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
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
}
