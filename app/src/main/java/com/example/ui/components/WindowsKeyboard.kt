package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.FKeyBinding
import com.example.model.KeyboardLayoutMode
import com.example.model.KeyboardThemePreset

private data class KbPalette(
    val bg: Color,
    val keyBg: Color,
    val modBg: Color,
    val activeBg: Color,
    val border: Color,
    val text: Color,
    val accentText: Color,
    val dangerBg: Color
)

private fun paletteFor(theme: KeyboardThemePreset): KbPalette = when (theme) {
    KeyboardThemePreset.WIN11_FROST -> KbPalette(
        bg = Color(0xF0181F2C), keyBg = Color(0xFF283244), modBg = Color(0xFF1E2736),
        activeBg = Color(0xFF0078FF), border = Color(0xFF425470), text = Color(0xFFF4F7FB),
        accentText = Color(0xFF6EC4FF), dangerBg = Color(0xFFB71C1C)
    )
    KeyboardThemePreset.AERO_GLASS -> KbPalette(
        bg = Color(0xE80C2644), keyBg = Color(0xCC1B4675), modBg = Color(0xCC123156),
        activeBg = Color(0xFF2EA3FF), border = Color(0xFF7FD0FF), text = Color.White,
        accentText = Color(0xFF9EE1FF), dangerBg = Color(0xFFC62828)
    )
    KeyboardThemePreset.NEON_PADDESK -> KbPalette(
        bg = Color(0xF408111E), keyBg = Color(0xFF12233A), modBg = Color(0xFF0E1B2D),
        activeBg = Color(0xFF6BD81F), border = Color(0xFF1D6DFF), text = Color(0xFFEAF7FF),
        accentText = Color(0xFF6BD81F), dangerBg = Color(0xFFD32F2F)
    )
    KeyboardThemePreset.MECHANICAL_DARK -> KbPalette(
        bg = Color(0xFA141416), keyBg = Color(0xFF232327), modBg = Color(0xFF1A1A1E),
        activeBg = Color(0xFFFF7043), border = Color(0xFF3A3A40), text = Color(0xFFECEFF1),
        accentText = Color(0xFFFFAB91), dangerBg = Color(0xFFC62828)
    )
    KeyboardThemePreset.CLASSIC_LIGHT -> KbPalette(
        bg = Color(0xF4E6ECF5), keyBg = Color(0xFFFFFFFF), modBg = Color(0xFFD4DEEC),
        activeBg = Color(0xFF0067C0), border = Color(0xFFAAB9CC), text = Color(0xFF122033),
        accentText = Color(0xFF005AA8), dangerBg = Color(0xFFD32F2F)
    )
    KeyboardThemePreset.TERMINAL_GREEN -> KbPalette(
        bg = Color(0xF8070E09), keyBg = Color(0xFF0F1F14), modBg = Color(0xFF0B170F),
        activeBg = Color(0xFF22C55E), border = Color(0xFF1F6E3D), text = Color(0xFF86EFAC),
        accentText = Color(0xFF4ADE80), dangerBg = Color(0xFF991B1B)
    )
}

@Composable
fun WindowsOnScreenKeyboard(
    theme: KeyboardThemePreset,
    layout: KeyboardLayoutMode,
    showNumpad: Boolean,
    showFKeys: Boolean,
    fKeyBindings: List<FKeyBinding>,
    clipboardHistory: List<String>,
    onCommitText: (String) -> Unit,
    onBackspace: () -> Unit,
    onDelete: () -> Unit,
    onEnter: () -> Unit,
    onTab: () -> Unit,
    onEsc: () -> Unit,
    onArrow: (String) -> Unit,
    onShortcutCombo: (String) -> Unit,
    onCtrlAltDel: () -> Unit,
    onFKeyPressed: (FKeyBinding) -> Unit,
    onToggleNumpad: () -> Unit,
    onToggleLayout: () -> Unit,
    onCycleTheme: () -> Unit,
    onClose: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val pal = paletteFor(theme)
    var shiftOn by remember { mutableStateOf(false) }
    var capsOn by remember { mutableStateOf(false) }
    var ctrlOn by remember { mutableStateOf(false) }
    var altOn by remember { mutableStateOf(false) }
    var numLockOn by remember { mutableStateOf(true) }

    val upper = shiftOn xor capsOn

    fun sendChar(raw: String) {
        val out = if (upper) raw.uppercase() else raw.lowercase()
        when {
            ctrlOn && altOn && out.equals("d", true) -> {
                onCtrlAltDel()
            }
            ctrlOn -> {
                onShortcutCombo("CTRL+${raw.uppercase()}")
            }
            altOn -> {
                onShortcutCombo("ALT+${raw.uppercase()}")
            }
            else -> onCommitText(out)
        }
        if (shiftOn) shiftOn = false
        if (ctrlOn) ctrlOn = false
        if (altOn) altOn = false
    }

    val row1 = if (layout == KeyboardLayoutMode.TR_Q) {
        listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0", "*", "-")
    } else {
        listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0", "-", "=")
    }
    val row2 = if (layout == KeyboardLayoutMode.TR_Q) {
        listOf("q", "w", "e", "r", "t", "y", "u", "ı", "o", "p", "ğ", "ü")
    } else {
        listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p", "[", "]")
    }
    val row3 = if (layout == KeyboardLayoutMode.TR_Q) {
        listOf("a", "s", "d", "f", "g", "h", "j", "k", "l", "ş", "i")
    } else {
        listOf("a", "s", "d", "f", "g", "h", "j", "k", "l", ";", "'")
    }
    val row4 = if (layout == KeyboardLayoutMode.TR_Q) {
        listOf("z", "x", "c", "v", "b", "n", "m", "ö", "ç", ".")
    } else {
        listOf("z", "x", "c", "v", "b", "n", "m", ",", ".", "/")
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(pal.bg)
            .border(1.dp, pal.border)
            .padding(horizontal = 6.dp, vertical = 5.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Utility / Clipboard / Developer Shortcuts Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            KbActionChip("Kopyala", pal) { onShortcutCombo("CTRL+C") }
            KbActionChip("Kes", pal) { onShortcutCombo("CTRL+X") }
            KbActionChip("Yapıştır", pal) { onShortcutCombo("CTRL+V") }
            KbActionChip("Tümü", pal) { onShortcutCombo("CTRL+A") }
            KbActionChip("Geri Al", pal) { onShortcutCombo("CTRL+Z") }
            KbActionChip("Ctrl+Alt+Del", pal, isDanger = true) { onCtrlAltDel() }
            KbActionChip(if (layout == KeyboardLayoutMode.TR_Q) "TR-Q" else "EN-US", pal, isAccent = true, onClick = onToggleLayout)
            KbActionChip(if (showNumpad) "Num: Açık" else "Num: Kapalı", pal, isAccent = showNumpad, onClick = onToggleNumpad)
            KbActionChip("Tema: ${theme.displayName.substringBefore(' ')}", pal, onClick = onCycleTheme)
            clipboardHistory.take(2).forEach { clip ->
                KbActionChip("📋 ${clip.take(12)}", pal) { onCommitText(clip) }
            }
            if (onClose != null) {
                KbActionChip("Gizle ✕", pal, onClick = onClose)
            }
        }

        // Function key row: Esc + F1..F12 + Del
        if (showFKeys) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                KbKey("Esc", pal, Modifier.weight(1.15f).height(30.dp), isMod = true) { onEsc() }
                fKeyBindings.take(12).forEach { binding ->
                    KbKey(
                        label = binding.key,
                        sub = binding.label.take(6),
                        pal = pal,
                        modifier = Modifier.weight(1f).height(30.dp),
                        isMod = true
                    ) { onFKeyPressed(binding) }
                }
                KbKey("Del", pal, Modifier.weight(1.1f).height(30.dp), isDanger = true) { onDelete() }
            }
        }

        // Main Keyboard + Optional Right Numpad
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Left Main Keys Block
            Column(
                modifier = Modifier.weight(if (showNumpad) 3.4f else 1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Row 1: Numbers + Backspace
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    row1.forEach { k ->
                        KbKey(k, pal, Modifier.weight(1f).height(38.dp)) { sendChar(k) }
                    }
                    KbKey("⌫", pal, Modifier.weight(1.6f).height(38.dp), isMod = true) { onBackspace() }
                }
                // Row 2: Tab + QWERTY
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    KbKey("Tab", pal, Modifier.weight(1.3f).height(38.dp), isMod = true) { onTab() }
                    row2.forEach { k ->
                        KbKey(if (upper) k.uppercase() else k, pal, Modifier.weight(1f).height(38.dp)) { sendChar(k) }
                    }
                }
                // Row 3: Caps + ASDF + Enter
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    KbKey("Caps", pal, Modifier.weight(1.4f).height(38.dp), isMod = true, isActive = capsOn) { capsOn = !capsOn }
                    row3.forEach { k ->
                        KbKey(if (upper) k.uppercase() else k, pal, Modifier.weight(1f).height(38.dp)) { sendChar(k) }
                    }
                    KbKey("Enter ↵", pal, Modifier.weight(1.7f).height(38.dp), isActive = true) { onEnter() }
                }
                // Row 4: Shift + ZXCV + Up + Shift
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    KbKey("Shift", pal, Modifier.weight(1.5f).height(38.dp), isMod = true, isActive = shiftOn) { shiftOn = !shiftOn }
                    row4.forEach { k ->
                        KbKey(if (upper) k.uppercase() else k, pal, Modifier.weight(1f).height(38.dp)) { sendChar(k) }
                    }
                    KbKey("▲", pal, Modifier.weight(1f).height(38.dp), isMod = true) { onArrow("UP") }
                    KbKey("Shift", pal, Modifier.weight(1.3f).height(38.dp), isMod = true, isActive = shiftOn) { shiftOn = !shiftOn }
                }
                // Row 5: Ctrl + Win + Alt + Space + Alt + Arrows
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    KbKey("Ctrl", pal, Modifier.weight(1.2f).height(38.dp), isMod = true, isActive = ctrlOn) { ctrlOn = !ctrlOn }
                    KbKey("Win", pal, Modifier.weight(1f).height(38.dp), isMod = true) { onEsc() }
                    KbKey("Alt", pal, Modifier.weight(1.1f).height(38.dp), isMod = true, isActive = altOn) { altOn = !altOn }
                    KbKey("Boşluk", pal, Modifier.weight(4.4f).height(38.dp)) {
                        if (ctrlOn) onShortcutCombo("CTRL+SPACE") else onCommitText(" ")
                        ctrlOn = false; altOn = false
                    }
                    KbKey("Alt", pal, Modifier.weight(1f).height(38.dp), isMod = true, isActive = altOn) { altOn = !altOn }
                    KbKey("◀", pal, Modifier.weight(0.95f).height(38.dp), isMod = true) { onArrow("LEFT") }
                    KbKey("▼", pal, Modifier.weight(0.95f).height(38.dp), isMod = true) { onArrow("DOWN") }
                    KbKey("▶", pal, Modifier.weight(0.95f).height(38.dp), isMod = true) { onArrow("RIGHT") }
                }
            }

            // Right Numpad Block
            if (showNumpad) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        KbKey("Num", pal, Modifier.weight(1f).height(38.dp), isMod = true, isActive = numLockOn) { numLockOn = !numLockOn }
                        KbKey("/", pal, Modifier.weight(1f).height(38.dp), isMod = true) { onCommitText("/") }
                        KbKey("*", pal, Modifier.weight(1f).height(38.dp), isMod = true) { onCommitText("*") }
                        KbKey("-", pal, Modifier.weight(1f).height(38.dp), isMod = true) { onCommitText("-") }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        KbKey("7", pal, Modifier.weight(1f).height(38.dp)) { onCommitText("7") }
                        KbKey("8", pal, Modifier.weight(1f).height(38.dp)) { onCommitText("8") }
                        KbKey("9", pal, Modifier.weight(1f).height(38.dp)) { onCommitText("9") }
                        KbKey("+", pal, Modifier.weight(1f).height(38.dp), isMod = true) { onCommitText("+") }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        KbKey("4", pal, Modifier.weight(1f).height(38.dp)) { onCommitText("4") }
                        KbKey("5", pal, Modifier.weight(1f).height(38.dp)) { onCommitText("5") }
                        KbKey("6", pal, Modifier.weight(1f).height(38.dp)) { onCommitText("6") }
                        KbKey("=", pal, Modifier.weight(1f).height(38.dp), isMod = true) { onCommitText("=") }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        KbKey("1", pal, Modifier.weight(1f).height(38.dp)) { onCommitText("1") }
                        KbKey("2", pal, Modifier.weight(1f).height(38.dp)) { onCommitText("2") }
                        KbKey("3", pal, Modifier.weight(1f).height(38.dp)) { onCommitText("3") }
                        KbKey("↵", pal, Modifier.weight(1f).height(38.dp), isActive = true) { onEnter() }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        KbKey("0", pal, Modifier.weight(2.05f).height(38.dp)) { onCommitText("0") }
                        KbKey(".", pal, Modifier.weight(1f).height(38.dp)) { onCommitText(".") }
                        KbKey("_", pal, Modifier.weight(1f).height(38.dp), isMod = true) { onCommitText("_") }
                    }
                }
            }
        }
    }
}

@Composable
private fun KbKey(
    label: String,
    pal: KbPalette,
    modifier: Modifier = Modifier,
    sub: String? = null,
    isMod: Boolean = false,
    isActive: Boolean = false,
    isDanger: Boolean = false,
    onClick: () -> Unit
) {
    val bg = when {
        isDanger -> pal.dangerBg
        isActive -> pal.activeBg
        isMod -> pal.modBg
        else -> pal.keyBg
    }
    val txtColor = if (isActive || isDanger) Color.White else pal.text

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .border(1.dp, if (isActive) Color.White.copy(alpha = 0.7f) else pal.border.copy(alpha = 0.75f), RoundedCornerShape(6.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (sub != null) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(label, color = pal.accentText, fontSize = 9.sp, fontWeight = FontWeight.Bold, lineHeight = 10.sp)
                Text(sub, color = pal.text.copy(alpha = 0.85f), fontSize = 7.sp, maxLines = 1, lineHeight = 8.sp)
            }
        } else {
            Text(
                text = label,
                color = txtColor,
                fontSize = if (label.length > 3) 10.sp else 13.sp,
                fontWeight = if (isMod || isActive) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Clip
            )
        }
    }
}

@Composable
private fun KbActionChip(
    label: String,
    pal: KbPalette,
    isAccent: Boolean = false,
    isDanger: Boolean = false,
    onClick: () -> Unit
) {
    val bg = when {
        isDanger -> pal.dangerBg
        isAccent -> pal.activeBg.copy(alpha = 0.85f)
        else -> pal.modBg
    }
    Box(
        modifier = Modifier
            .height(28.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .border(1.dp, pal.border.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (isAccent || isDanger) Color.White else pal.text,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}
