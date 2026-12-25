package com.example.data

import android.app.ActivityOptions
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Rect
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.model.DesktopShortcut
import com.example.model.ShortcutTarget
import com.example.model.SystemToolType
import com.example.model.WindowSnapMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppInfoRepository(private val context: Context) {

    private val iconCache = mutableMapOf<String, ImageBitmap>()
    private val customIconCache = mutableMapOf<String, ImageBitmap>()

    suspend fun loadSystemAndInstalledShortcuts(): List<DesktopShortcut> = withContext(Dispatchers.IO) {
        val systemShortcuts = SystemToolType.entries.map { tool ->
            val label = context.getString(tool.labelRes)
            DesktopShortcut(
                id = tool.id,
                originalLabel = label,
                label = label,
                target = ShortcutTarget.SystemTool(tool)
            )
        }

        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(mainIntent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(mainIntent, 0)
        }

        val ownPackage = context.packageName
        val appShortcuts = resolved
            .asSequence()
            .filter { it.activityInfo.packageName != ownPackage }
            .distinctBy { "${it.activityInfo.packageName}/${it.activityInfo.name}" }
            .map { info ->
                val pkg = info.activityInfo.packageName
                val act = info.activityInfo.name
                val key = "$pkg/$act"
                val label = info.loadLabel(pm).toString().ifBlank { pkg }
                val icon = iconCache.getOrPut(key) {
                    drawableToCompactImageBitmap(info.loadIcon(pm), ICON_SIZE_PX)
                }
                DesktopShortcut(
                    id = "app_$pkg",
                    originalLabel = label,
                    label = label,
                    target = ShortcutTarget.AndroidApp(packageName = pkg, activityName = act),
                    appIcon = icon
                )
            }
            .sortedBy { it.label.lowercase() }
            .toList()

        systemShortcuts + appShortcuts
    }

    fun loadCustomIconBitmap(uriString: String): ImageBitmap? {
        customIconCache[uriString]?.let { return it }
        return runCatching {
            val uri = Uri.parse(uriString)
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val raw = BitmapFactory.decodeStream(stream) ?: return null
                val scaled = Bitmap.createScaledBitmap(raw, ICON_SIZE_PX, ICON_SIZE_PX, true)
                if (scaled != raw) raw.recycle()
                scaled.asImageBitmap().also { customIconCache[uriString] = it }
            }
        }.getOrNull()
    }

    suspend fun launchAndroidApp(
        packageName: String,
        activityName: String,
        useFreeform: Boolean,
        snapMode: WindowSnapMode,
        screenWidthPx: Int,
        screenHeightPx: Int
    ): Boolean {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            component = ComponentName(packageName, activityName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (useFreeform) {
                addFlags(Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
            } else {
                addFlags(Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            }
        }

        if (useFreeform) {
            val bounds = computeLaunchBounds(snapMode, screenWidthPx, screenHeightPx)
            if (ShizukuBridge.hasPermission()) {
                val res = ShizukuBridge.launchFreeformViaShell(
                    packageName = packageName,
                    activityName = activityName,
                    left = bounds.left,
                    top = bounds.top,
                    right = bounds.right,
                    bottom = bounds.bottom
                )
                if (res.exitCode == 0) return true
            }
            val options = ActivityOptions.makeBasic().apply {
                setLaunchBounds(bounds)
                // Invoke hidden setLaunchWindowingMode(5 = FREEFORM) safely
                runCatching {
                    val m = ActivityOptions::class.java.getMethod(
                        "setLaunchWindowingMode",
                        Int::class.javaPrimitiveType
                    )
                    m.invoke(this, WINDOWING_MODE_FREEFORM)
                }
            }
            val started = runCatching {
                context.startActivity(intent, options.toBundle())
                true
            }.getOrDefault(false)
            if (started) return true
        }

        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openAppInfo(packageName: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun requestUninstall(packageName: String) {
        val intent = Intent(Intent.ACTION_DELETE).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openInStore(packageName: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (runCatching { context.startActivity(intent) }.isFailure) {
            val web = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$packageName")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(web) }
        }
    }

    fun sharePackageText(label: String, packageName: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, label)
            putExtra(Intent.EXTRA_TEXT, "$label ($packageName)")
        }
        val chooser = Intent.createChooser(intent, "Paylaş").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(chooser) }
    }

    private fun computeLaunchBounds(snapMode: WindowSnapMode, w: Int, h: Int): Rect {
        val width = w.coerceAtLeast(800)
        val height = h.coerceAtLeast(600)
        val taskbarReserve = (height * 0.08f).toInt()
        val usableH = height - taskbarReserve
        return when (snapMode) {
            WindowSnapMode.MAXIMIZED -> Rect(0, 0, width, usableH)
            WindowSnapMode.SNAP_LEFT -> Rect(0, 0, width / 2, usableH)
            WindowSnapMode.SNAP_RIGHT -> Rect(width / 2, 0, width, usableH)
            WindowSnapMode.DOCK_SIDE -> Rect((width * 0.62f).toInt(), (usableH * 0.06f).toInt(), width - 16, (usableH * 0.92f).toInt())
            WindowSnapMode.FREE -> Rect(
                (width * 0.12f).toInt(),
                (usableH * 0.08f).toInt(),
                (width * 0.88f).toInt(),
                (usableH * 0.88f).toInt()
            )
        }
    }

    private fun drawableToCompactImageBitmap(drawable: Drawable, sizePx: Int): ImageBitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, sizePx, sizePx)
        drawable.draw(canvas)
        return bitmap.asImageBitmap()
    }

    companion object {
        private const val ICON_SIZE_PX = 96
        private const val WINDOWING_MODE_FREEFORM = 5
    }
}
