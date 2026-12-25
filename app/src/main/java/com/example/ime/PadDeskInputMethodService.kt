package com.example.ime

import android.content.Intent
import android.inputmethodservice.InputMethodService
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.MainActivity
import com.example.data.PadDeskPreferences
import com.example.model.FKeyActionType
import com.example.model.KeyboardLayoutMode
import com.example.model.KeyboardThemePreset
import com.example.model.PersonalizationSettings
import com.example.ui.components.WindowsOnScreenKeyboard
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * System-wide Android InputMethodService exposing PadDesk's Windows-style On-Screen Keyboard
 * (Ctrl, Alt, Del, Esc->Launcher, F1-F12, Numpad, Copy/Paste, 6 themes) inside Termux, Chrome, WPS, etc.
 */
class PadDeskInputMethodService : InputMethodService(), LifecycleOwner, SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateController = SavedStateRegistryController.create(this)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var prefs: PadDeskPreferences

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry

    override fun onCreate() {
        super.onCreate()
        savedStateController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        prefs = PadDeskPreferences(applicationContext)
    }

    override fun onCreateInputView(): View {
        window?.window?.decorView?.let { decor ->
            decor.setViewTreeLifecycleOwner(this)
            decor.setViewTreeSavedStateRegistryOwner(this)
        }
        if (lifecycleRegistry.currentState < Lifecycle.State.STARTED) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        }
        if (lifecycleRegistry.currentState < Lifecycle.State.RESUMED) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        }

        return ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@PadDeskInputMethodService)
            setViewTreeSavedStateRegistryOwner(this@PadDeskInputMethodService)
            setContent {
                val settings by prefs.settingsFlow.collectAsState(initial = PersonalizationSettings())
                WindowsOnScreenKeyboard(
                    theme = settings.keyboardTheme,
                    layout = settings.keyboardLayout,
                    showNumpad = settings.keyboardShowNumpad,
                    showFKeys = settings.keyboardShowFKeys,
                    fKeyBindings = settings.fKeyBindings,
                    clipboardHistory = emptyList(),
                    onCommitText = { text -> currentInputConnection?.commitText(text, 1) },
                    onBackspace = { sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL) },
                    onDelete = { sendDownUpKeyEvents(KeyEvent.KEYCODE_FORWARD_DEL) },
                    onEnter = {
                        val ic = currentInputConnection
                        val info = currentInputEditorInfo
                        if (info != null && (info.imeOptions and EditorInfo.IME_FLAG_NO_ENTER_ACTION) == 0 &&
                            (info.imeOptions and EditorInfo.IME_MASK_ACTION) == EditorInfo.IME_ACTION_SEARCH
                        ) {
                            ic?.performEditorAction(EditorInfo.IME_ACTION_SEARCH)
                        } else {
                            sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
                        }
                    },
                    onTab = { sendDownUpKeyEvents(KeyEvent.KEYCODE_TAB) },
                    onEsc = {
                        if (settings.keyboardEscReturnsToLauncher) {
                            openLauncher()
                        } else {
                            sendDownUpKeyEvents(KeyEvent.KEYCODE_ESCAPE)
                        }
                    },
                    onArrow = { dir ->
                        val code = when (dir) {
                            "UP" -> KeyEvent.KEYCODE_DPAD_UP
                            "DOWN" -> KeyEvent.KEYCODE_DPAD_DOWN
                            "LEFT" -> KeyEvent.KEYCODE_DPAD_LEFT
                            else -> KeyEvent.KEYCODE_DPAD_RIGHT
                        }
                        sendDownUpKeyEvents(code)
                    },
                    onShortcutCombo = { combo -> handleCombo(combo) },
                    onCtrlAltDel = { openLauncher() },
                    onFKeyPressed = { b ->
                        when (b.actionType) {
                            FKeyActionType.SHORTCUT_COMBO -> handleCombo(b.payload)
                            FKeyActionType.INSERT_TEXT -> currentInputConnection?.commitText(b.payload, 1)
                            FKeyActionType.SHELL_COMMAND -> {
                                currentInputConnection?.commitText(b.payload, 1)
                                sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
                            }
                            FKeyActionType.GO_HOME, FKeyActionType.LAUNCHER_TOOL -> openLauncher()
                            FKeyActionType.NONE -> Unit
                        }
                    },
                    onToggleNumpad = {
                        scope.launch { prefs.save(settings.copy(keyboardShowNumpad = !settings.keyboardShowNumpad)) }
                    },
                    onToggleLayout = {
                        val next = if (settings.keyboardLayout == KeyboardLayoutMode.TR_Q) KeyboardLayoutMode.EN_US else KeyboardLayoutMode.TR_Q
                        scope.launch { prefs.save(settings.copy(keyboardLayout = next)) }
                    },
                    onCycleTheme = {
                        val vals = KeyboardThemePreset.entries
                        val next = vals[(vals.indexOf(settings.keyboardTheme) + 1) % vals.size]
                        scope.launch { prefs.save(settings.copy(keyboardTheme = next)) }
                    },
                    onClose = { requestHideSelf(0) }
                )
            }
        }
    }

    private fun handleCombo(combo: String) {
        val ic = currentInputConnection ?: return
        when (combo.uppercase()) {
            "CTRL+C" -> ic.performContextMenuAction(android.R.id.copy)
            "CTRL+X" -> ic.performContextMenuAction(android.R.id.cut)
            "CTRL+V" -> ic.performContextMenuAction(android.R.id.paste)
            "CTRL+A" -> ic.performContextMenuAction(android.R.id.selectAll)
            "CTRL+Z" -> sendCtrlKey(KeyEvent.KEYCODE_Z)
            "CTRL+S" -> sendCtrlKey(KeyEvent.KEYCODE_S)
            else -> {
                if (combo.startsWith("CTRL+") && combo.length == 6) {
                    val ch = combo.last().lowercaseChar()
                    val code = KeyEvent.keyCodeFromString("KEYCODE_${ch.uppercaseChar()}")
                    if (code != KeyEvent.KEYCODE_UNKNOWN) sendCtrlKey(code)
                }
            }
        }
    }

    private fun sendCtrlKey(keyCode: Int) {
        val ic = currentInputConnection ?: return
        val now = android.os.SystemClock.uptimeMillis()
        ic.sendKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0, KeyEvent.META_CTRL_ON))
        ic.sendKeyEvent(KeyEvent(now, now + 10, KeyEvent.ACTION_UP, keyCode, 0, KeyEvent.META_CTRL_ON))
    }

    private fun openLauncher() {
        runCatching {
            val intent = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            }
            startActivity(intent)
        }
    }

    override fun onDestroy() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        scope.cancel()
        super.onDestroy()
    }
}
