package com.ummugulsum.aklimdayken.ui.days

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ummugulsum.aklimdayken.data.local.DayType
import com.ummugulsum.aklimdayken.data.local.ImportantDayEntity
import com.ummugulsum.aklimdayken.ui.common.PlaceholderScreen
import com.ummugulsum.aklimdayken.ui.common.ScreenHeader
import com.ummugulsum.aklimdayken.ui.theme.LocalExtraColors
import com.ummugulsum.aklimdayken.util.DateUtils
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@Composable
fun ImportantDaysScreen(viewModel: ImportantDaysViewModel = viewModel(factory = ImportantDaysViewModel.Factory)) {
    val days by viewModel.days.collectAsState()
    val extra = LocalExtraColors.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showDialog by remember { mutableStateOf(false) }
    var editingDay by remember { mutableStateOf<ImportantDayEntity?>(null) }

    val upcoming = days.firstOrNull { it.daysLeft >= 0 }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = { editingDay = null; showDialog = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Önemli gün ekle")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp)) {
            ScreenHeader(
                title = if (extra.useEmoji) "Önemli Günler 📅" else "Önemli Günler",
                subtitle = upcoming?.let { "Sıradaki: ${it.entity.title} · ${DateUtils.daysLeftText(it.daysLeft)}" }
                    ?: "Doğum günleri, sınavlar ve teslim tarihleri"
            )
            if (days.isEmpty()) {
                PlaceholderScreen(
                    emoji = if (extra.useEmoji) "🎈" else "—",
                    title = "Henüz önemli gün yok",
                    text = "Doğum günü, sınav ya da teslim tarihi eklemek için + butonuna dokun."
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(days, key = { it.entity.id }) { day ->
                        DayCard(day = day, onClick = { editingDay = day.entity; showDialog = true })
                    }
                }
            }
        }
    }

    if (showDialog) {
        val editing = editingDay
        DayDialog(
            initial = editing,
            onDismiss = { showDialog = false },
            onSave = { title, type, date, repeats, note ->
                viewModel.save(title, type, date, repeats, note, editing)
                showDialog = false
            },
            onDelete = if (editing == null) null else {
                {
                    viewModel.delete(editing)
                    showDialog = false
                    scope.launch {
                        val result = snackbarHostState.showSnackbar("${editing.title} silindi", actionLabel = "Geri al")
                        if (result == SnackbarResult.ActionPerformed) viewModel.restore(editing)
                    }
                    Unit
                }
            }
        )
    }
}

/** Türe göre kartın sol tarafındaki yuvarlağın rengi. */
@Composable
private fun typeColors(type: DayType): Pair<Color, Color> {
    val c = MaterialTheme.colorScheme
    return when (type) {
        DayType.BIRTHDAY -> c.primaryContainer to c.onPrimaryContainer
        DayType.EXAM -> c.secondaryContainer to c.onSecondaryContainer
        DayType.DEADLINE -> c.tertiaryContainer to c.onTertiaryContainer
        DayType.SPECIAL -> c.surfaceVariant to c.onSurfaceVariant
    }
}

@Composable
private fun DayCard(day: ImportantDayUi, onClick: () -> Unit) {
    val extra = LocalExtraColors.current
    val isToday = day.daysLeft == 0L
    val isPast = day.daysLeft < 0
    val (circleBg, circleFg) = typeColors(day.type)

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isToday -> MaterialTheme.colorScheme.primaryContainer
                isPast -> MaterialTheme.colorScheme.surfaceContainer
                else -> MaterialTheme.colorScheme.surfaceContainerLowest
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isPast) 0.dp else 2.dp)
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(46.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(shape = CircleShape, color = circleBg, modifier = Modifier.fillMaxSize()) {}
                Text(
                    if (extra.useEmoji) day.type.emoji else day.type.label.first().toString(),
                    style = MaterialTheme.typography.titleLarge,
                    color = circleFg,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(day.entity.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                val details = buildList {
                    add(DateUtils.format(day.nextDate, "d MMMM EEEE"))
                    day.turningAge?.let { add("$it. yaş") }
                    if (day.entity.repeatsYearly) add("her yıl")
                }.joinToString(" · ")
                Text(details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                day.entity.note?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.width(8.dp))
            Surface(
                shape = MaterialTheme.shapes.small,
                color = when {
                    isToday -> MaterialTheme.colorScheme.primary
                    isPast -> MaterialTheme.colorScheme.surfaceVariant
                    day.daysLeft <= 7 -> MaterialTheme.colorScheme.tertiaryContainer
                    else -> MaterialTheme.colorScheme.secondaryContainer
                }
            ) {
                Text(
                    if (isToday && extra.useEmoji) "Bugün 🎉" else DateUtils.daysLeftText(day.daysLeft),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = when {
                        isToday -> MaterialTheme.colorScheme.onPrimary
                        isPast -> MaterialTheme.colorScheme.onSurfaceVariant
                        day.daysLeft <= 7 -> MaterialTheme.colorScheme.onTertiaryContainer
                        else -> MaterialTheme.colorScheme.onSecondaryContainer
                    },
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DayDialog(
    initial: ImportantDayEntity?,
    onDismiss: () -> Unit,
    onSave: (title: String, type: DayType, date: LocalDate, repeatsYearly: Boolean, note: String) -> Unit,
    onDelete: (() -> Unit)?
) {
    val extra = LocalExtraColors.current
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var type by remember {
        mutableStateOf(initial?.let { e -> DayType.entries.firstOrNull { it.name == e.type } } ?: DayType.BIRTHDAY)
    }
    var date by remember { mutableStateOf(initial?.let { LocalDate.ofEpochDay(it.dateEpochDay) } ?: LocalDate.now()) }
    var repeatsYearly by remember { mutableStateOf(initial?.repeatsYearly ?: true) }
    var note by remember { mutableStateOf(initial?.note ?: "") }
    var showDatePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Yeni önemli gün" else "Önemli günü düzenle") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Başlık (ör. Annemin doğum günü)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DayType.entries.forEach { t ->
                        FilterChip(
                            selected = type == t,
                            onClick = {
                                type = t
                                // Doğum günü her yıl tekrarlar, sınav/teslim genelde tek seferliktir
                                repeatsYearly = t == DayType.BIRTHDAY || t == DayType.SPECIAL
                            },
                            label = { Text(if (extra.useEmoji) "${t.emoji} ${t.label}" else t.label) }
                        )
                    }
                }
                OutlinedButton(onClick = { showDatePicker = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.DateRange, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(DateUtils.format(date, "d MMMM yyyy"))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Her yıl tekrarla", modifier = Modifier.weight(1f))
                    Switch(checked = repeatsYearly, onCheckedChange = { repeatsYearly = it })
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Not (isteğe bağlı)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(title, type, date, repeatsYearly, note) },
                enabled = title.isNotBlank()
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
        // DatePicker tarihi UTC milisaniye olarak tutar; LocalDate'e çevirirken UTC kullanıyoruz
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
        ) {
            DatePicker(state = pickerState)
        }
    }
}
