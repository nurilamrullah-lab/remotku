package com.remotku.app.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.remotku.app.data.update.UpdateInfo
import com.remotku.app.ui.theme.RemotkuColors
import com.remotku.app.ui.theme.ThemeMode

private val ThemeMode.icon: ImageVector
    get() = when (this) {
        ThemeMode.LIGHT -> Icons.Outlined.LightMode
        ThemeMode.DARK -> Icons.Outlined.DarkMode
        ThemeMode.SYSTEM -> Icons.Outlined.BrightnessAuto
    }

/** Theme picker plus version info and a manual "Cek pembaruan" button. */
@Composable
fun SettingsDialog(state: SettingsUiState, onIntent: (SettingsIntent) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pengaturan") },
        text = {
            Column {
                Text("Tema", style = MaterialTheme.typography.labelLarge, color = RemotkuColors.TextMuted)
                Spacer(Modifier.height(4.dp))
                Column(Modifier.selectableGroup()) {
                    ThemeMode.entries.forEach { mode ->
                        val selected = state.themeMode == mode
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                .clickable(role = Role.RadioButton) { onIntent(SettingsIntent.SetTheme(mode)) }
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(mode.icon, null, tint = if (selected) RemotkuColors.Primary else RemotkuColors.TextMuted, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(mode.label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                            RadioButton(selected = selected, onClick = null)
                        }
                    }
                }
                HorizontalDivider(Modifier.padding(vertical = 14.dp), color = RemotkuColors.Outline)
                Text("Tentang aplikasi", style = MaterialTheme.typography.labelLarge, color = RemotkuColors.TextMuted)
                Spacer(Modifier.height(6.dp))
                Text("Remotku versi ${state.versionName} (${state.versionCode})", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                updateStatusText(state.updateStatus)?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = RemotkuColors.TextMuted, modifier = Modifier.padding(top = 2.dp))
                }
                Spacer(Modifier.height(10.dp))
                val checking = state.updateStatus == UpdateStatus.Checking
                OutlinedButton(onClick = { onIntent(SettingsIntent.CheckUpdate) }, enabled = !checking) {
                    if (checking) {
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Outlined.SystemUpdate, null, Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(if (checking) "Memeriksa…" else "Cek pembaruan")
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Tutup") } },
    )
}

private fun updateStatusText(status: UpdateStatus): String? = when (status) {
    UpdateStatus.Idle, UpdateStatus.Checking -> null
    UpdateStatus.UpToDate -> "Anda sudah memakai versi terbaru."
    is UpdateStatus.Available -> "Versi ${status.info.versionName} tersedia."
    UpdateStatus.Failed -> "Gagal memeriksa pembaruan. Periksa koneksi internet."
}

@Composable
fun UpdateAvailableDialog(info: UpdateInfo, currentVersionName: String, onDismiss: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Outlined.SystemUpdate, null) },
        title = { Text("Pembaruan tersedia") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Remotku ${info.versionName} siap diunduh. Versi Anda saat ini $currentVersionName.")
                if (info.notes.isNotBlank()) {
                    Text(info.notes.trim(), style = MaterialTheme.typography.bodySmall, color = RemotkuColors.TextMuted)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                runCatching { uriHandler.openUri(info.url) }
                onDismiss()
            }) { Text("Unduh pembaruan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Nanti saja") } },
    )
}
