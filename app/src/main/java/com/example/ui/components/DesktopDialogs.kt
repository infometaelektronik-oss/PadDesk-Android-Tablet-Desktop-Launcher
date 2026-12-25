package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.model.DesktopShortcut
import com.example.model.NewItemType
import com.example.model.ShortcutTarget
import com.example.ui.theme.LocalPadDeskStyle

@Composable
fun NewItemDialog(
    type: NewItemType,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember(type) {
        mutableStateOf(
            when (type) {
                NewItemType.FOLDER -> "Yeni Klasör"
                NewItemType.TEXT_FILE -> "Not"
                NewItemType.ARCHIVE -> "Arsiv"
                NewItemType.SHORTCUT -> "Kisayol"
            }
        )
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(type.title) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                label = { Text("Ad") },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = { onConfirm(name) }) { Text("Oluştur") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("İptal") }
        }
    )
}

@Composable
fun RenameShortcutDialog(
    shortcut: DesktopShortcut,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember(shortcut.id) { mutableStateOf(shortcut.label) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Adını Değiştir") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                label = { Text("Yeni ad") },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = { onConfirm(name) }) { Text("Kaydet") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("İptal") }
        }
    )
}

@Composable
fun IconEditDialog(
    shortcut: DesktopShortcut,
    onDismiss: () -> Unit,
    onSelectColor: (Long?) -> Unit,
    onSelectImageUri: (String?) -> Unit
) {
    val style = LocalPadDeskStyle.current
    val palette = listOf(
        0xFF0078FFL, 0xFF7EE62AL, 0xFF00B4D8L,
        0xFF7C4DFFL, 0xFFFFB300L, 0xFFE53935L
    )
    // Zero-permission Android Photo Picker (Play Policy compliant!)
    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onSelectImageUri(uri.toString())
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Simgesini Değiştir · ${shortcut.label}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Çerçeve / Simge Vurgu Rengi:")
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    palette.forEach { hex ->
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .border(
                                    width = if (shortcut.customTintHex == hex) 2.5.dp else 1.dp,
                                    color = style.textPrimary,
                                    shape = CircleShape
                                )
                                .clickable { onSelectColor(hex) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedButton(
                    onClick = {
                        picker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Galeriden Özel Simge Seç")
                }
                TextButton(
                    onClick = {
                        onSelectColor(null)
                        onSelectImageUri(null)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Orijinal Simgeye Sıfırla")
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Tamam") }
        }
    )
}

@Composable
fun OpenWithDialog(
    shortcut: DesktopShortcut,
    onDismiss: () -> Unit,
    onOpenFreeform: () -> Unit,
    onOpenFullscreen: () -> Unit,
    onOpenTerminal: () -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onOpenStore: (String) -> Unit,
    onShare: (String, String) -> Unit
) {
    val pkg = (shortcut.target as? ShortcutTarget.AndroidApp)?.packageName.orEmpty()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Birlikte Aç · ${shortcut.label}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { onDismiss(); onOpenFreeform() }, modifier = Modifier.fillMaxWidth()) {
                    Text("PadDesk Freeform Penceresi")
                }
                OutlinedButton(onClick = { onDismiss(); onOpenFullscreen() }, modifier = Modifier.fillMaxWidth()) {
                    Text("Tam Ekran Uygulama Modu")
                }
                OutlinedButton(onClick = { onDismiss(); onOpenTerminal() }, modifier = Modifier.fillMaxWidth()) {
                    Text("Komut Penceresi (Terminal)")
                }
                if (pkg.isNotBlank()) {
                    OutlinedButton(onClick = { onDismiss(); onOpenAppInfo(pkg) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Android Uygulama Bilgisi")
                    }
                    OutlinedButton(onClick = { onDismiss(); onOpenStore(pkg) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Mağazada Göster")
                    }
                    OutlinedButton(onClick = { onDismiss(); onShare(shortcut.label, pkg) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Paket Bilgisini Paylaş")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Kapat") }
        }
    )
}
