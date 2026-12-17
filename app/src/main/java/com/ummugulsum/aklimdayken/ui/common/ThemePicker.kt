package com.ummugulsum.aklimdayken.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ummugulsum.aklimdayken.data.AppThemeMode
import com.ummugulsum.aklimdayken.ui.theme.NeseliLilac
import com.ummugulsum.aklimdayken.ui.theme.NeseliMint
import com.ummugulsum.aklimdayken.ui.theme.NeseliPeach
import com.ummugulsum.aklimdayken.ui.theme.NeseliPink
import com.ummugulsum.aklimdayken.ui.theme.SadeIvory
import com.ummugulsum.aklimdayken.ui.theme.SadeNavy
import com.ummugulsum.aklimdayken.ui.theme.SadeSage
import com.ummugulsum.aklimdayken.ui.theme.SadeTaupe

/** İki tema modunu renk örnekleriyle kart olarak gösterir; dokunulan kart seçilir. */
@Composable
fun ThemePicker(current: AppThemeMode, onSelect: (AppThemeMode) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AppThemeMode.entries.forEach { mode ->
            val selected = mode == current
            val swatches = when (mode) {
                AppThemeMode.NESELI -> listOf(NeseliPink, NeseliLilac, NeseliPeach, NeseliMint)
                AppThemeMode.SADE -> listOf(SadeNavy, SadeSage, SadeTaupe, SadeIvory)
            }
            OutlinedCard(
                onClick = { onSelect(mode) },
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            mode.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            mode.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            swatches.forEach { color ->
                                Box(
                                    Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                                )
                            }
                        }
                    }
                    if (selected) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = "Seçili",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
