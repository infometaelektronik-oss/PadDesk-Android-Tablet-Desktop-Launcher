package com.example

import android.content.pm.ActivityInfo
import android.graphics.Color
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.Bundle
import android.view.Display
import android.view.inputmethod.InputMethodManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.DefaultLauncherHelper
import com.example.model.ScreenRotationMode
import com.example.ui.DesktopViewModel
import com.example.ui.PadDeskDesktopScreen
import com.example.ui.theme.PadDeskTheme

class MainActivity : ComponentActivity() {

    private val desktopViewModel: DesktopViewModel by viewModels()

    private val defaultLauncherRequest = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        desktopViewModel.refreshDefaultLauncherAndFreeformStatus()
        if (DefaultLauncherHelper.isDefaultLauncher(this)) {
            desktopViewModel.toast("PadDesk varsayılan başlatıcı olarak ayarlandı!")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)

        val supported = getSupportedRefreshRates()
        val activeHz = applyTargetRefreshRate(supported.maxOrNull() ?: 60)
        desktopViewModel.startMonitoring(activeHz, supported)

        setContent {
            val uiState by desktopViewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(uiState.settings.hideTopStatusBar) {
                applyTopStatusBarVisibility(hidden = uiState.settings.hideTopStatusBar)
            }

            LaunchedEffect(uiState.settings.rotationMode) {
                applyOrientationMode(uiState.settings.rotationMode)
            }

            LaunchedEffect(uiState.settings.targetRefreshRateHz) {
                val hz = applyTargetRefreshRate(uiState.settings.targetRefreshRateHz)
                desktopViewModel.startMonitoring(hz, supported)
            }

            PadDeskTheme(settings = uiState.settings) {
                PadDeskDesktopScreen(
                    uiState = uiState,
                    viewModel = desktopViewModel,
                    onApplyRefreshRate = { targetHz ->
                        val actual = applyTargetRefreshRate(targetHz)
                        desktopViewModel.startMonitoring(actual, supported)
                        desktopViewModel.applySystemRefreshRate(targetHz)
                        desktopViewModel.toast("Yenileme hızı hedefi: $actual Hz")
                    },
                    onSetWindowBrightness = { fraction ->
                        runCatching {
                            val lp = window.attributes
                            lp.screenBrightness = fraction.coerceIn(0.05f, 1.0f)
                            window.attributes = lp
                        }
                    },
                    onRequestDefaultLauncher = {
                        runCatching {
                            val intent = DefaultLauncherHelper.buildRequestDefaultLauncherIntent(this)
                            defaultLauncherRequest.launch(intent)
                        }.onFailure {
                            DefaultLauncherHelper.openHomeSettingsFallback(this)
                        }
                    },
                    onOpenImePicker = {
                        runCatching {
                            val imm = getSystemService(InputMethodManager::class.java)
                            imm?.showInputMethodPicker()
                        }.onFailure {
                            desktopViewModel.toast("Klavye seçici açılamadı.")
                        }
                    }
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        val supported = getSupportedRefreshRates()
        desktopViewModel.startMonitoring(currentRefreshRateHz(), supported)
    }

    override fun onResume() {
        super.onResume()
        desktopViewModel.refreshDefaultLauncherAndFreeformStatus()
    }

    override fun onStop() {
        desktopViewModel.stopMonitoring()
        super.onStop()
    }

    private fun applyTopStatusBarVisibility(hidden: Boolean) {
        runCatching {
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            if (hidden) {
                controller.hide(WindowInsetsCompat.Type.statusBars())
            } else {
                controller.show(WindowInsetsCompat.Type.statusBars())
            }
        }
    }

    private fun applyOrientationMode(mode: ScreenRotationMode) {
        runCatching {
            requestedOrientation = when (mode) {
                ScreenRotationMode.AUTO -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                ScreenRotationMode.LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                ScreenRotationMode.REVERSE_LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE
                ScreenRotationMode.PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            }
        }
    }

    private fun getSupportedRefreshRates(): List<Int> = runCatching {
        val display = getSystemService(DisplayManager::class.java)
            ?.getDisplay(Display.DEFAULT_DISPLAY) ?: return@runCatching listOf(60)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            display.supportedModes
                .map { it.refreshRate.toInt() }
                .filter { it > 0 }
                .distinct()
                .sortedDescending()
                .ifEmpty { listOf(60) }
        } else {
            listOf(display.refreshRate.toInt().coerceAtLeast(60))
        }
    }.getOrDefault(listOf(60))

    private fun applyTargetRefreshRate(targetHz: Int): Int = runCatching {
        val display = getSystemService(DisplayManager::class.java)
            ?.getDisplay(Display.DEFAULT_DISPLAY) ?: return@runCatching 60
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val bestMode = display.supportedModes.minByOrNull { kotlin.math.abs(it.refreshRate - targetHz) }
            if (bestMode != null) {
                val attrs = window.attributes
                attrs.preferredDisplayModeId = bestMode.modeId
                window.attributes = attrs
                return@runCatching bestMode.refreshRate.toInt().coerceAtLeast(60)
            }
        }
        display.refreshRate.toInt().coerceAtLeast(60)
    }.getOrDefault(60)

    private fun currentRefreshRateHz(): Int = runCatching {
        val display = getSystemService(DisplayManager::class.java)
            ?.getDisplay(Display.DEFAULT_DISPLAY) ?: return@runCatching 60
        display.refreshRate.toInt().coerceAtLeast(60)
    }.getOrDefault(60)
}
