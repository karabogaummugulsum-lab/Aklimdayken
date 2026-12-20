package com.ummugulsum.aklimdayken.ui.reminders

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.TimeInput
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ummugulsum.aklimdayken.data.local.ReminderEntity
import com.ummugulsum.aklimdayken.notifications.NotificationHelper
import com.ummugulsum.aklimdayken.ui.common.PlaceholderScreen
import com.ummugulsum.aklimdayken.ui.common.ScreenHeader
import com.ummugulsum.aklimdayken.ui.theme.LocalExtraColors
import com.ummugulsum.aklimdayken.util.DateUtils
import com.ummugulsum.aklimdayken.util.ReminderTime
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset

@Composable
fun RemindersScreen(viewModel: RemindersViewModel = viewModel(factory = RemindersViewModel.Factory)) {
    val reminders by viewModel.reminders.collectAsState()
    val extra = LocalExtraColors.current
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showDialog by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<ReminderEntity?>(null) }

    // Bildirim izni durumu (Android 13+ kullanıcıdan izin ister)
    var notificationsOn by remember { mutableStateOf(NotificationHelper.canNotify(context)) }
    var askedOnce by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        notificationsOn = NotificationHelper.canNotify(context)
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = { editing = null; showDialog = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Hatırlatıcı ekle")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp)) {
            ScreenHeader(
                title = if (extra.useEmoji) "Hatırlatıcılar 🔔" else "Hatırlatıcılar",
                subtitle = "İlaç saati, su içmek, aramalar…",
                action = {
                    // Sunumda işe yarar: anında örnek bildirim gönder
                    IconButton(onClick = {
                        if (NotificationHelper.canNotify(context)) {
                            NotificationHelper.show(context, 999, "🔔 Deneme bildirimi", "Bildirimler çalışıyor! Aklımdayken hep yanında 💗")
                        } else {
                            scope.launch { snackbarHostState.showSnackbar("Önce bildirim iznini aç") }
                        }
                    }) { Icon(Icons.Filled.Notifications, contentDescription = "Deneme bildirimi gönder") }
                }
            )

            if (!notificationsOn) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Bildirim izni kapalı", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            "Hatırlatmaların gelebilmesi için bildirimlere izin vermelisin.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(Modifier.width(8.dp))
                        FilledTonalButton(onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !askedOnce) {
                                askedOnce = true
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                // Daha önce reddedildiyse telefonun bildirim ayarlarını aç
                                context.startActivity(
                                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            }
                        }, modifier = Modifier.padding(top = 8.dp)) { Text("İzin ver") }
                    }
                }
            }

            if (reminders.isEmpty()) {
                PlaceholderScreen(
                    emoji = if (extra.useEmoji) "💊" else "—",
                    title = "Henüz hatırlatıcı yok",
                    text = "İlaç saati gibi her gün tekrarlanan ya da tek seferlik hatırlatıcı eklemek için + butonuna dokun."
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(reminders, key = { it.reminder.id }) { ui ->
                        ReminderCard(
                            ui = ui,
                            onToggle = { viewModel.setEnabled(ui.reminder, it) },
                            onClick = { editing = ui.reminder; showDialog = true },
                            onTaken = { viewModel.markTaken(ui.reminder) },
                            onUndoTaken = { viewModel.unmarkTaken(ui.reminder) }
                        )
                    }
                }
            }
        }
    }

    if (showDialog) {
        val current = editing
        ReminderDialog(
            initial = current,
            onDismiss = { showDialog = false },
            onSave = { title, hour, minute, daily, date, isMedication ->
                viewModel.save(title, hour, minute, daily, date, isMedication, current)
                showDialog = false
            },
            onDelete = if (current == null) null else {
                {
                    viewModel.delete(current)
                    showDialog = false
                    scope.launch {
                        val result = snackbarHostState.showSnackbar("${current.title} silindi", actionLabel = "Geri al")
                        if (result == SnackbarResult.ActionPerformed) viewModel.restore(current)
                    }
                    Unit
                }
            }
        )
    }
}

@Composable
private fun ReminderCard(
    ui: ReminderUi,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit,
    onTaken: () -> Unit,
    onUndoTaken: () -> Unit
) {
    val reminder = ui.reminder
    val extra = LocalExtraColors.current
    val whenText = if (reminder.repeatDaily) {
        "Her gün"
    } else {
        reminder.dateEpochDay?.let { DateUtils.friendlyDay(LocalDate.ofEpochDay(it)) } ?: "Tek sefer"
    }
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (reminder.isEnabled) MaterialTheme.colorScheme.surfaceContainerLowest
            else MaterialTheme.colorScheme.surfaceContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (reminder.isEnabled) 2.dp else 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                ReminderTime.format(reminder.hour, reminder.minute),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = if (reminder.isEnabled) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    if (reminder.isMedication && extra.useEmoji) "💊 ${reminder.title}" else reminder.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(whenText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = reminder.isEnabled, onCheckedChange = onToggle)
        }

        // ---- İlaç takibi bölümü ----
        if (reminder.isMedication) {
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant)
            Row(verticalAlignment = Alignment.CenterVertically) {
                val taken = ui.takenToday
                Text(
                    if (taken != null) {
                        val time = Instant.ofEpochMilli(taken.takenAtMillis).atZone(ZoneId.systemDefault()).toLocalTime()
                        "Bugün içildi · ${ReminderTime.format(time.hour, time.minute)}" + if (extra.useEmoji) " ✅" else ""
                    } else {
                        "Bugün henüz içilmedi"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = if (taken != null) extra.success else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                if (taken == null) {
                    FilledTonalButton(onClick = onTaken) { Text(if (extra.useEmoji) "İçtim ✅" else "İçtim") }
                } else {
                    TextButton(onClick = onUndoTaken) { Text("Geri al") }
                }
            }
            Spacer(Modifier.height(10.dp))
            // Son 7 gün: dolu nokta = içildi, boş halka = içilmedi
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ui.lastSevenDays.forEach { (day, wasTaken) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(if (wasTaken) extra.success else MaterialTheme.colorScheme.surface)
                                .border(1.5.dp, if (wasTaken) extra.success else MaterialTheme.colorScheme.outline, CircleShape)
                        )
                        Text(
                            DateUtils.format(day, "EE"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReminderDialog(
    initial: ReminderEntity?,
    onDismiss: () -> Unit,
    onSave: (title: String, hour: Int, minute: Int, repeatDaily: Boolean, date: LocalDate, isMedication: Boolean) -> Unit,
    onDelete: (() -> Unit)?
) {
    val extra = LocalExtraColors.current
    val now = LocalTime.now()
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var repeatDaily by remember { mutableStateOf(initial?.repeatDaily ?: true) }
    var isMedication by remember { mutableStateOf(initial?.isMedication ?: false) }
    var date by remember { mutableStateOf(initial?.dateEpochDay?.let { LocalDate.ofEpochDay(it) } ?: LocalDate.now()) }
    var showDatePicker by remember { mutableStateOf(false) }
    val timeState = rememberTimePickerState(
        initialHour = initial?.hour ?: ((now.hour + 1) % 24),
        initialMinute = initial?.minute ?: 0,
        is24Hour = true
    )

    // Tek seferlik hatırlatıcı geçmiş bir zamana kurulamasın
    val isInPast = !repeatDaily &&
        !date.atTime(timeState.hour, timeState.minute).isAfter(LocalDateTime.now())

    val suggestions = listOf("💊 İlaç", "💧 Su iç", "📞 Annemi ara", "🧘 Mola ver")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Yeni hatırlatıcı" else "Hatırlatıcıyı düzenle") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Ne hatırlatayım? (ör. Vitamin D)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    suggestions.forEach { s ->
                        val clean = s.substringAfter(" ")
                        AssistChip(
                            onClick = {
                                title = clean
                                isMedication = clean == "İlaç"
                            },
                            label = { Text(if (extra.useEmoji) s else clean) }
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (extra.useEmoji) "💊 İlaç hatırlatıcısı" else "İlaç hatırlatıcısı")
                        Text(
                            "Bildirimde \"İçtim\" butonu çıkar, günlük takip tutulur",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = isMedication, onCheckedChange = { isMedication = it })
                }
                Text("Saat", style = MaterialTheme.typography.labelLarge)
                TimeInput(state = timeState)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Her gün tekrarla", modifier = Modifier.weight(1f))
                    Switch(checked = repeatDaily, onCheckedChange = { repeatDaily = it })
                }
                if (!repeatDaily) {
                    OutlinedButton(onClick = { showDatePicker = true }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.DateRange, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(DateUtils.format(date, "d MMMM yyyy EEEE"))
                    }
                    if (isInPast) {
                        Text(
                            "Bu zaman geçmişte kaldı, ileri bir saat seç.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(title, timeState.hour, timeState.minute, repeatDaily, date, isMedication) },
                enabled = title.isNotBlank() && !isInPast
            ) { Text("Kaydet") }
        },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    TextButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) { Text("Sil") }
                }
                TextButton(onClick = onDismiss) { Text("Vazgeç") }
            }
        }
    )

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let {
                        date = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
                    }
                    showDatePicker = false
                }) { Text("Tamam") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Vazgeç") } }
        ) { DatePicker(state = pickerState) }
    }
}
