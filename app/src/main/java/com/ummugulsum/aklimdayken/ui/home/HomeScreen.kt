package com.ummugulsum.aklimdayken.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ummugulsum.aklimdayken.data.AppThemeMode
import com.ummugulsum.aklimdayken.ui.common.CelebrationBanner
import com.ummugulsum.aklimdayken.ui.navigation.Destination
import com.ummugulsum.aklimdayken.ui.theme.LocalExtraColors
import com.ummugulsum.aklimdayken.util.DateUtils
import com.ummugulsum.aklimdayken.util.ReminderTime
import java.time.LocalDate
import java.time.LocalTime

/** Saate göre selamlama: Günaydın / İyi günler / İyi akşamlar / İyi geceler */
private fun greeting(useEmoji: Boolean): String {
    val hour = LocalTime.now().hour
    val (text, emoji) = when (hour) {
        in 5..11 -> "Günaydın" to "☀️"
        in 12..17 -> "İyi günler" to "🌤️"
        in 18..21 -> "İyi akşamlar" to "🌙"
        else -> "İyi geceler" to "✨"
    }
    return if (useEmoji) "$text $emoji" else text
}

/** Ana ekran ("Bugün"): bugünün görevleri, yaklaşan günler, alışveriş ve sıradaki hatırlatıcı. */
@Composable
fun HomeScreen(
    userName: String,
    currentTheme: AppThemeMode,
    onThemeChange: (AppThemeMode) -> Unit,
    onNameChange: (String) -> Unit,
    onNavigate: (Destination) -> Unit,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsState()
    val extra = LocalExtraColors.current
    var showSettings by remember { mutableStateOf(false) }
    var showAllowance by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ---- Degradeli karşılama kartı ----
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.large)
                .background(Brush.linearGradient(listOf(extra.gradientStart, extra.gradientEnd)))
                .padding(start = 22.dp, end = 8.dp, top = 12.dp, bottom = 22.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    DateUtils.format(LocalDate.now(), "d MMMM EEEE"),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { showSettings = true }) {
                    Icon(Icons.Filled.Settings, contentDescription = "Ayarlar", tint = Color.White)
                }
            }
            Text(
                "${greeting(extra.useEmoji)},",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
            Text(
                userName,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(Modifier.height(6.dp))
            Text(
                when {
                    state.allDone -> "Bugünün bütün işleri bitti, keyfine bak."
                    state.totalCount == 0 -> "Bugün için henüz görev yok. Aklındakileri ekle, ben hatırlarım."
                    else -> "Bugün ${state.totalCount - state.doneCount} işin kaldı. Hadi bakalım!"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.9f)
            )
        }

        CelebrationBanner(visible = state.allDone)

        // ---- Harçlık İste ----
        Card(
            onClick = { showAllowance = true },
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                if (extra.useEmoji) {
                    Text("💸", style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.width(14.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Harçlık İste",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Text(
                        "Miktarı seç, mesaj WhatsApp'ta hazır olsun",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
                Text(
                    "›",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }

        // ---- Bugünün görevleri ----
        SummaryCard(
            title = if (extra.useEmoji) "✅  Bugünün görevleri" else "Bugünün görevleri",
            trailing = "${state.doneCount}/${state.totalCount}",
            onClick = { onNavigate(Destination.TASKS) }
        ) {
            if (state.totalCount == 0) {
                EmptyLine("Görev eklemek için dokun")
            } else {
                LinearProgressIndicator(
                    progress = { state.doneCount.toFloat() / state.totalCount },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                    color = extra.success,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
                Spacer(Modifier.height(8.dp))
                state.todayTasks.take(4).forEach { task ->
                    Text(
                        "•  ${task.title}",
                        style = MaterialTheme.typography.bodyMedium,
                        textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None,
                        color = if (task.isDone) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (state.totalCount > 4) EmptyLine("+${state.totalCount - 4} görev daha")
            }
        }

        // ---- Yaklaşan önemli günler ----
        SummaryCard(
            title = if (extra.useEmoji) "📅  Yaklaşan günler" else "Yaklaşan günler",
            onClick = { onNavigate(Destination.DAYS) }
        ) {
            if (state.upcomingDays.isEmpty()) {
                EmptyLine("Doğum günü veya sınav eklemek için dokun")
            } else {
                state.upcomingDays.forEach { day ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (extra.useEmoji) "${day.type.emoji}  ${day.entity.title}" else day.entity.title,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = if (day.daysLeft == 0L) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                DateUtils.daysLeftText(day.daysLeft),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (day.daysLeft == 0L) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }

        // ---- Alışveriş ----
        SummaryCard(
            title = if (extra.useEmoji) "🛒  Alışveriş" else "Alışveriş",
            trailing = if (state.shoppingToBuy.isEmpty()) null else "${state.shoppingToBuy.size} ürün",
            onClick = { onNavigate(Destination.SHOPPING) }
        ) {
            if (state.shoppingToBuy.isEmpty()) {
                EmptyLine("Alınacak bir şey yok")
            } else {
                Text(
                    state.shoppingToBuy.take(6).joinToString(", ") { it.name } +
                        if (state.shoppingToBuy.size > 6) "…" else "",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // ---- Sıradaki hatırlatıcı ----
        SummaryCard(
            title = if (extra.useEmoji) "🔔  Sıradaki hatırlatıcı" else "Sıradaki hatırlatıcı",
            onClick = { onNavigate(Destination.REMINDERS) }
        ) {
            val reminder = state.nextReminder
            val time = state.nextReminderTime
            if (reminder == null || time == null) {
                EmptyLine("İlaç saati gibi hatırlatıcı kurmak için dokun")
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        ReminderTime.format(reminder.hour, reminder.minute),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(reminder.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                        Text(
                            DateUtils.friendlyDay(time.toLocalDate()),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }

    if (showAllowance) {
        AllowanceDialog(onDismiss = { showAllowance = false })
    }

    if (showSettings) {
        SettingsDialog(
            userName = userName,
            currentTheme = currentTheme,
            onThemeChange = onThemeChange,
            onNameChange = onNameChange,
            onDismiss = { showSettings = false }
        )
    }
}

/** Ana ekrandaki her özet kartının ortak kalıbı: başlık + sağda küçük bilgi + içerik. */
@Composable
private fun SummaryCard(
    title: String,
    onClick: () -> Unit,
    trailing: String? = null,
    content: @Composable () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                if (trailing != null) {
                    Text(
                        trailing,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun EmptyLine(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}
