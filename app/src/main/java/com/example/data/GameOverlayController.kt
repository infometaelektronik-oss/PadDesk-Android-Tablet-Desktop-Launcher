package com.example.data

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView
import java.util.Locale

/**
 * Lightweight optional system overlay showing live FPS and temperature on top of games.
 * Safely checks Settings.canDrawOverlays(context) and never bypasses user permission.
 */
object GameOverlayController {

    private var overlayView: TextView? = null

    fun canDraw(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) Settings.canDrawOverlays(context) else true

    fun openPermissionSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            runCatching {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:${context.packageName}")
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
            }
        }
    }

    fun update(context: Context, visible: Boolean, fps: Int, tempC: Float, overheat: Boolean) {
        if (!visible || !canDraw(context)) {
            hide(context)
            return
        }
        val wm = context.getSystemService(WindowManager::class.java) ?: return
        val label = String.format(Locale.getDefault(), "%d FPS · %.1f°C%s", fps, tempC, if (overheat) " !" else "")

        val existing = overlayView
        if (existing != null) {
            runCatching {
                existing.text = label
                existing.setTextColor(if (overheat) Color.parseColor("#FF6B6B") else Color.parseColor("#7CFF6B"))
            }
            return
        }

        val tv = TextView(context).apply {
            text = label
            textSize = 11f
            setTextColor(if (overheat) Color.parseColor("#FF6B6B") else Color.parseColor("#7CFF6B"))
            setPadding(22, 10, 22, 10)
            background = GradientDrawable().apply {
                cornerRadius = 24f
                setColor(Color.argb(190, 10, 18, 30))
                setStroke(2, if (overheat) Color.parseColor("#FF5252") else Color.parseColor("#38BDF8"))
            }
        }
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = 24
            y = 40
        }
        runCatching {
            wm.addView(tv, params)
            overlayView = tv
        }
    }

    fun hide(context: Context) {
        val v = overlayView ?: return
        val wm = context.getSystemService(WindowManager::class.java)
        runCatching { wm?.removeView(v) }
        overlayView = null
    }
}
