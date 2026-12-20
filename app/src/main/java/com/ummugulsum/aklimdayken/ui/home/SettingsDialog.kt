package com.ummugulsum.aklimdayken.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ummugulsum.aklimdayken.data.AppThemeMode
import com.ummugulsum.aklimdayken.ui.common.ThemePicker

/** Ana ekrandaki ⚙ butonu: adı ve görünüm modunu değiştirme. Tema anında değişir. */
@Composable
fun SettingsDialog(
    userName: String,
    currentTheme: AppThemeMode,
    onThemeChange: (AppThemeMode) -> Unit,
    onNameChange: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(userName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ayarlar") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Adın") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Görünüm modu", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                ThemePicker(current = currentTheme, onSelect = onThemeChange)
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onNameChange(name); onDismiss() },
                enabled = name.isNotBlank()
            ) { Text("Kaydet") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Kapat") } }
    )
}
