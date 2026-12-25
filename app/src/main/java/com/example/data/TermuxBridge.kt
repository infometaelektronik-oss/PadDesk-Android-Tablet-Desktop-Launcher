package com.example.data

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import java.util.concurrent.atomic.AtomicInteger

data class TermuxCommandResult(
    val stdout: String,
    val stderr: String,
    val exitCode: Int,
    val errorCode: Int,
    val errorMessage: String?
)

object TermuxEventBus {
    private val _results = MutableSharedFlow<TermuxCommandResult>(extraBufferCapacity = 32)
    val results: SharedFlow<TermuxCommandResult> = _results.asSharedFlow()

    fun emit(result: TermuxCommandResult) {
        _results.tryEmit(result)
    }
}

class TermuxResultReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent == null) return
        val bundle = intent.getBundleExtra("com.termux.result.BUNDLE")
        if (bundle == null) {
            TermuxEventBus.emit(
                TermuxCommandResult(
                    stdout = "",
                    stderr = "Termux sonuç paketi alınamadı. ~/.termux/termux.properties içinde allow-external-apps=true olduğundan emin olun.",
                    exitCode = -1,
                    errorCode = -1,
                    errorMessage = "Empty bundle"
                )
            )
            return
        }
        val stdout = bundle.getString("com.termux.result.BUNDLE_STDOUT").orEmpty()
        val stderr = bundle.getString("com.termux.result.BUNDLE_STDERR").orEmpty()
        val exitCode = bundle.getInt("com.termux.result.BUNDLE_EXIT_CODE", 0)
        val errCode = bundle.getInt("com.termux.result.BUNDLE_ERR", 0)
        val errMsg = bundle.getString("com.termux.result.BUNDLE_ERRMSG")
        TermuxEventBus.emit(TermuxCommandResult(stdout, stderr, exitCode, errCode, errMsg))
    }
}

object TermuxBridge {
    private const val TERMUX_PACKAGE = "com.termux"
    private const val TERMUX_SERVICE = "com.termux.app.RunCommandService"
    private const val ACTION_RUN_COMMAND = "com.termux.RUN_COMMAND"
    private val reqId = AtomicInteger(2000)

    fun isInstalled(context: Context): Boolean = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getPackageInfo(TERMUX_PACKAGE, PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(TERMUX_PACKAGE, 0)
        }
        true
    }.getOrDefault(false)

    /**
     * Runs a command inside Termux silently (EXTRA_BACKGROUND=true) and streams output back
     * into PadDesk's Command Window without opening the Termux app UI.
     */
    fun executeInBackground(context: Context, command: String): Result<Unit> = runCatching {
        val intent = Intent().apply {
            setClassName(TERMUX_PACKAGE, TERMUX_SERVICE)
            action = ACTION_RUN_COMMAND
            putExtra("com.termux.RUN_COMMAND_PATH", "/data/data/com.termux/files/usr/bin/sh")
            putExtra("com.termux.RUN_COMMAND_ARGUMENTS", arrayOf("-c", command))
            putExtra("com.termux.RUN_COMMAND_WORKDIR", "/data/data/com.termux/files/home")
            putExtra("com.termux.RUN_COMMAND_BACKGROUND", true)
            putExtra("com.termux.RUN_COMMAND_SESSION_ACTION", "0")
        }

        val callbackIntent = Intent(context, TermuxResultReceiver::class.java)
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reqId.incrementAndGet(),
            callbackIntent,
            flags
        )
        intent.putExtra("com.termux.RUN_COMMAND_PENDING_INTENT", pendingIntent)
        context.startService(intent)
    }
}
