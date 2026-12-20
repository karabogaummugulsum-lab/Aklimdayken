package com.ummugulsum.aklimdayken.ui.tasks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ummugulsum.aklimdayken.data.local.TaskEntity
import com.ummugulsum.aklimdayken.data.local.TaskPriority
import com.ummugulsum.aklimdayken.ui.common.CelebrationBanner
import com.ummugulsum.aklimdayken.ui.common.DaySelector
import com.ummugulsum.aklimdayken.ui.common.PlaceholderScreen
import com.ummugulsum.aklimdayken.ui.common.ScreenHeader
import com.ummugulsum.aklimdayken.ui.theme.LocalExtraColors
import kotlinx.coroutines.launch

@Composable
fun TasksScreen(viewModel: TasksViewModel = viewModel(factory = TasksViewModel.Factory)) {
    val state by viewModel.uiState.collectAsState()
    val extra = LocalExtraColors.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskEntity?>(null) }

    Scaffold(
        contentWindowInsets = WindowInsets(0), // dış iskelet boşlukları zaten veriyor
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = { editingTask = null; showDialog = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Görev ekle")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp)
        ) {
            ScreenHeader(
                title = if (extra.useEmoji) "Görevler ✅" else "Görevler",
                subtitle = "${state.doneCount}/${state.totalCount} tamamlandı"
            )
            DaySelector(
                day = state.day,
                onPrevious = viewModel::previousDay,
                onNext = viewModel::nextDay,
                onToday = viewModel::goToday
            )
            if (state.totalCount > 0) {
                LinearProgressIndicator(
                    progress = { state.doneCount.toFloat() / state.totalCount },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .height(8.dp)
                        .clip(CircleShape),
                    color = extra.success,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
            }
            CelebrationBanner(
                visible = state.totalCount > 0 && state.doneCount == state.totalCount,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TaskFilter.entries.forEach { f ->
                    FilterChip(
                        selected = state.filter == f,
                        onClick = { viewModel.setFilter(f) },
                        label = { Text(f.label) }
                    )
                }
            }

            if (state.tasks.isEmpty()) {
                PlaceholderScreen(
                    emoji = if (extra.useEmoji) "🌷" else "—",
                    title = "Burada görev yok",
                    text = "Sağ alttaki + butonuyla bu güne görev ekleyebilirsin."
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.tasks, key = { it.id }) { task ->
                        TaskCard(
                            task = task,
                            onToggle = { viewModel.toggleDone(task) },
                            onClick = { editingTask = task; showDialog = true },
                            onPostpone = {
                                viewModel.postpone(task)
                                scope.launch {
                                    val result = snackbarHostState.showSnackbar(
                                        message = "\"${task.title}\" ertesi güne ertelendi",
                                        actionLabel = "Geri al"
                                    )
                                    if (result == SnackbarResult.ActionPerformed) viewModel.undoPostpone(task)
                                }
                            },
                            onDelete = {
                                viewModel.delete(task)
                                scope.launch {
                                    val result = snackbarHostState.showSnackbar(
                                        message = "Görev silindi",
                                        actionLabel = "Geri al"
                                    )
                                    if (result == SnackbarResult.ActionPerformed) viewModel.restore(task)
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    if (showDialog) {
        TaskDialog(
            initial = editingTask,
            onDismiss = { showDialog = false },
            onSave = { title, note, priority ->
                viewModel.save(title, note, priority, editingTask)
                showDialog = false
            }
        )
    }
}

@Composable
private fun TaskCard(
    task: TaskEntity,
    onToggle: () -> Unit,
    onClick: () -> Unit,
    onPostpone: () -> Unit,
    onDelete: () -> Unit
) {
    val priority = TaskPriority.from(task.priority)
    val extra = LocalExtraColors.current
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (task.isDone) MaterialTheme.colorScheme.surfaceContainer
            else MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (task.isDone) 0.dp else 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = task.isDone,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(checkedColor = extra.success)
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Öncelik noktası: kırmızı = acil, sarı = normal, yeşil = sonra
                    Box(
                        Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(if (task.isDone) MaterialTheme.colorScheme.outlineVariant else priorityColor(priority))
                    )
                    Spacer(Modifier.width(8.dp))
                    if (priority == TaskPriority.HIGH && !task.isDone) {
                        Text(
                            "ACİL",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = priorityColor(priority)
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        task.title,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None,
                        color = if (task.isDone) MaterialTheme.colorScheme.onSurfaceVariant
                        else MaterialTheme.colorScheme.onSurface
                    )
                }
                task.note?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (!task.isDone) {
                IconButton(onClick = onPostpone) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Ertesi güne ertele",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = "Sil",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun TaskDialog(
    initial: TaskEntity?,
    onDismiss: () -> Unit,
    onSave: (title: String, note: String, priority: TaskPriority) -> Unit
) {
    val extra = LocalExtraColors.current
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var note by remember { mutableStateOf(initial?.note ?: "") }
    var priority by remember { mutableStateOf(initial?.let { TaskPriority.from(it.priority) } ?: TaskPriority.NORMAL) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Yeni görev" else "Görevi düzenle") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Görev") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Not (isteğe bağlı)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Öncelik", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Acil en solda olsun
                    TaskPriority.entries.reversed().forEach { p ->
                        FilterChip(
                            selected = priority == p,
                            onClick = { priority = p },
                            label = { Text(if (extra.useEmoji) "${p.emoji} ${p.label}" else p.label) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(title, note, priority) }, enabled = title.isNotBlank()) { Text("Kaydet") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Vazgeç") } }
    )
}

/** Öncelik renkleri: iki temada da okunaklı tonlar. */
@Composable
private fun priorityColor(priority: TaskPriority): Color = when (priority) {
    TaskPriority.HIGH -> Color(0xFFE5484D)
    TaskPriority.NORMAL -> Color(0xFFF2A93B)
    TaskPriority.LOW -> LocalExtraColors.current.success
}
