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
import android.hardware.display.DisplayManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.view.Display
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.model.DesktopShortcut
import com.example.model.ShortcutTarget
import com.example.model.SystemToolType
import com.example.model.WindowSnapMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import android.util.LruCache
import java.util.concurrent.ConcurrentHashMap

enum class LaunchModeResult {
    FREEFORM_SHELL,
    VIRTUAL_DISPLAY,
    FREEFORM_OPTIONS,
    FULLSCREEN_FALLBACK,
    FAILED
}

data class AppLaunchResult(
    val success: Boolean,
    val mode: LaunchModeResult,
    val detail: String = ""
)

class AppInfoRepository(private val context: Context) {

    // Bounded LRU cache to save RAM on Xiaomi Mi Pad 6 (evicts unused app icons automatically)
    private val iconCache = LruCache<String, ImageBitmap>(80)
    private val customIconCache = ConcurrentHashMap<String, ImageBitmap>()

    suspend fun loadSystemAndInstalledShortcuts(): List<DesktopShortcut> = withContext(Dispatchers.IO) {
        val systemShortcuts = SystemToolType.entries.map { tool ->
            val label = runCatching { context.getString(tool.labelRes) }.getOrDefault(tool.name)
            DesktopShortcut(
                id = tool.id,
                originalLabel = label,
                label = label,
                target = ShortcutTarget.SystemTool(tool)
            )
        }

        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(mainIntent, PackageManager.ResolveInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(mainIntent, 0)
            }
        }.getOrDefault(emptyList())

        val ownPackage = context.packageName
        val appShortcuts = resolved
            .asSequence()
            .filter { it.activityInfo != null && it.activityInfo.packageName != ownPackage }
            .distinctBy { "${it.activityInfo.packageName}/${it.activityInfo.name}" }
            .mapNotNull { info ->
                runCatching {
                    val pkg = info.activityInfo.packageName ?: return@runCatching null
                    val act = info.activityInfo.name ?: return@runCatching null
                    val key = "$pkg/$act"
                    val label = runCatching { info.loadLabel(pm)?.toString() }
                        .getOrNull()
                        ?.ifBlank { pkg }
                        ?: pkg
                    val icon = iconCache.get(key) ?: runCatching {
                        val drawable = info.loadIcon(pm)
                        if (drawable != null) drawableToCompactImageBitmap(drawable, ICON_SIZE_PX) else null
                    }.getOrNull()?.also { iconCache.put(key, it) }
                    DesktopShortcut(
                        id = "app_$pkg/$act",
                        originalLabel = label,
                        label = label,
                        target = ShortcutTarget.AndroidApp(packageName = pkg, activityName = act),
                        appIcon = icon
                    )
                }.getOrNull()
            }
            .sortedBy { it.label.lowercase() }
            .toList()

        (systemShortcuts + appShortcuts).distinctBy { it.id }
    }

    fun getCachedCustomIconBitmap(uriString: String): ImageBitmap? = customIconCache[uriString]

    suspend fun loadCustomIconBitmap(uriString: String): ImageBitmap? = withContext(Dispatchers.IO) {
        customIconCache[uriString]?.let { return@withContext it }
        runCatching {
            val uri = Uri.parse(uriString)
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val raw = BitmapFactory.decodeStream(stream) ?: return@use null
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
        screenHeightPx: Int,
        tryVirtualDisplay: Boolean = false
    ): AppLaunchResult {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            component = ComponentName(packageName, activityName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (!useFreeform) {
                addFlags(Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            }
        }

        if (useFreeform) {
            val bounds = computeLaunchBounds(snapMode, screenWidthPx, screenHeightPx)
            val elevated = ShellBackend.isElevatedReady()

            if (elevated) {
                // Ensure Android freeform flags are turned on before launching
                if (!ShellBackend.isGlobalFreeformEnabled()) {
                    ShellBackend.enableGlobalFreeformSupport()
                }

                val res = ShellBackend.launchFreeformViaShell(
                    packageName = packageName,
                    activityName = activityName
                )
                val shellFailed = res.exitCode != 0 ||
                    res.stdout.contains("Error", ignoreCase = true) ||
                    res.stdout.contains("Exception", ignoreCase = true) ||
                    res.stdout.contains("Unknown option", ignoreCase = true)
                if (!shellFailed) {
                    delay(350L)
                    ShellBackend.resizeTaskForPackage(
                        packageName = packageName,
                        left = bounds.left,
                        top = bounds.top,
                        right = bounds.right,
                        bottom = bounds.bottom
                    )
                    return AppLaunchResult(
                        success = true,
                        mode = LaunchModeResult.FREEFORM_SHELL,
                        detail = "Pencere (Freeform) modunda açıldı (${res.backend.label})."
                    )
                }

                // Optional experimental VirtualDisplay overlay-display launch using actual secondary Display ID
                if (tryVirtualDisplay) {
                    ShellBackend.runCommand("settings put global overlay_display_devices 1280x720/240")
                    delay(850L)
                    val dm = context.getSystemService(DisplayManager::class.java)
                    val secondaryDisplayId = dm?.displays
                        ?.firstOrNull { it.displayId != Display.DEFAULT_DISPLAY }
                        ?.displayId
                    if (secondaryDisplayId != null) {
                        val vRes = ShellBackend.launchFreeformViaShell(
                            packageName = packageName,
                            activityName = activityName,
                            displayId = secondaryDisplayId
                        )
                        val vFailed = vRes.exitCode != 0 ||
                            vRes.stdout.contains("Error", ignoreCase = true) ||
                            vRes.stdout.contains("Exception", ignoreCase = true)
                        if (!vFailed) {
                            return AppLaunchResult(
                                success = true,
                                mode = LaunchModeResult.VIRTUAL_DISPLAY,
                                detail = "Sanal ekranda (Display #$secondaryDisplayId) açıldı."
                            )
                        }
                    }
                }
            }

            // Try standard ActivityOptions freeform request (works if HyperOS/ROM permits it)
            if (elevated) {
                val options = ActivityOptions.makeBasic().apply {
                    setLaunchBounds(bounds)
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
                if (started) {
                    return AppLaunchResult(
                        success = true,
                        mode = LaunchModeResult.FREEFORM_OPTIONS,
                        detail = "Pencere modu isteğiyle başlatıldı (ROM/uygulama kısıtlayabilir)."
                    )
                }
            }
        }

        val startedFullscreen = runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)

        return if (startedFullscreen) {
            val detail = if (useFreeform) {
                if (!ShellBackend.isElevatedReady()) {
                    "Kablosuz ADB/Shizuku bağlı olmadığı için tam ekran açıldı."
                } else {
                    "Uygulama pencere modunu reddettiği için tam ekran açıldı."
                }
            } else {
                ""
            }
            AppLaunchResult(true, LaunchModeResult.FULLSCREEN_FALLBACK, detail)
        } else {
            AppLaunchResult(false, LaunchModeResult.FAILED, "Uygulama başlatılamadı.")
        }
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
            WindowSnapMode.COMPACT -> Rect(
                (width * 0.24f).toInt(),
                (usableH * 0.16f).toInt(),
                (width * 0.76f).toInt(),
                (usableH * 0.80f).toInt()
            )
            WindowSnapMode.MINI -> Rect(
                (width * 0.30f).toInt(),
                (usableH * 0.24f).toInt(),
                (width * 0.70f).toInt(),
                (usableH * 0.70f).toInt()
            )
            WindowSnapMode.FREE -> Rect(
                (width * 0.12f).toInt(),
                (usableH * 0.08f).toInt(),
                (width * 0.88f).toInt(),
                (usableH * 0.88f).toInt()
            )
        }
    }

    fun clearUnusedIcons() {
        runCatching { iconCache.trimToSize(24) }
    }

    private fun drawableToCompactImageBitmap(drawable: Drawable, sizePx: Int): ImageBitmap {
        val safeSize = sizePx.coerceIn(24, 192)
        val target = runCatching { drawable.constantState?.newDrawable()?.mutate() }.getOrNull() ?: drawable
        val bitmap = Bitmap.createBitmap(safeSize, safeSize, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        target.setBounds(0, 0, safeSize, safeSize)
        target.draw(canvas)
        return bitmap.asImageBitmap()
    }

    companion object {
        private const val ICON_SIZE_PX = 96
        private const val WINDOWING_MODE_FREEFORM = 5
    }
}
