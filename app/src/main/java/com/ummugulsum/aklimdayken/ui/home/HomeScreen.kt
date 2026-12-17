package com.ummugulsum.aklimdayken.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ummugulsum.aklimdayken.data.AppThemeMode
import com.ummugulsum.aklimdayken.ui.common.ThemePicker
import com.ummugulsum.aklimdayken.ui.theme.LocalExtraColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Ana ekran ("Bugün"). Bu commit'te: degradeli karşılama kartı + tema seçici.
 * Görev / önemli gün / alışveriş özet kartları Commit 3'te eklenecek.
 */
@Composable
fun HomeScreen(currentTheme: AppThemeMode, onThemeChange: (AppThemeMode) -> Unit) {
    val extra = LocalExtraColors.current
    val today = LocalDate.now().format(
        DateTimeFormatter.ofPattern("d MMMM EEEE", Locale.forLanguageTag("tr-TR"))
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        // Degradeli karşılama kartı
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.large)
                .background(Brush.linearGradient(listOf(extra.gradientStart, extra.gradientEnd)))
                .padding(24.dp)
        ) {
            Text(
                if (extra.useEmoji) "Merhaba 👋" else "Merhaba",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                today,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.9f)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Aklındakileri buraya bırak, gerisini ben hatırlarım.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f)
            )
        }

        Spacer(Modifier.height(28.dp))
        Text(
            "Görünüm modu",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(12.dp))
        ThemePicker(current = currentTheme, onSelect = onThemeChange)
    }
}
