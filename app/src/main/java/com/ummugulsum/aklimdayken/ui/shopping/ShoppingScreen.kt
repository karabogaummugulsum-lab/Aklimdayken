package com.ummugulsum.aklimdayken.ui.shopping

import android.content.Intent
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ummugulsum.aklimdayken.data.local.ShoppingCategory
import com.ummugulsum.aklimdayken.data.local.ShoppingItemEntity
import com.ummugulsum.aklimdayken.ui.common.PlaceholderScreen
import com.ummugulsum.aklimdayken.ui.common.ScreenHeader
import com.ummugulsum.aklimdayken.ui.theme.LocalExtraColors
import com.ummugulsum.aklimdayken.util.ShoppingCategorizer
import kotlinx.coroutines.launch

@Composable
fun ShoppingScreen(viewModel: ShoppingViewModel = viewModel(factory = ShoppingViewModel.Factory)) {
    val state by viewModel.uiState.collectAsState()
    val extra = LocalExtraColors.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var newItemName by remember { mutableStateOf("") }
    var editingItem by remember { mutableStateOf<ShoppingItemEntity?>(null) }

    val addItem = {
        viewModel.quickAdd(newItemName)
        newItemName = ""
    }

    val onDelete: (ShoppingItemEntity) -> Unit = { item ->
        viewModel.delete(item)
        scope.launch {
            val result = snackbarHostState.showSnackbar(message = "${item.name} silindi", actionLabel = "Geri al")
            if (result == SnackbarResult.ActionPerformed) viewModel.restore(item)
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp)) {
            ScreenHeader(
                title = if (extra.useEmoji) "Alışveriş 🛒" else "Alışveriş",
                subtitle = "${state.remainingCount} ürün alınacak · ${state.boughtCount} alındı",
                action = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Listeyi WhatsApp, SMS vb. ile paylaş
                        IconButton(
                            onClick = {
                                val send = Intent(Intent.ACTION_SEND)
                                    .setType("text/plain")
                                    .putExtra(Intent.EXTRA_TEXT, buildShareText(state, extra.useEmoji))
                                context.startActivity(Intent.createChooser(send, "Listeyi paylaş"))
                            },
                            enabled = state.remainingCount > 0
                        ) { Icon(Icons.Filled.Share, contentDescription = "Listeyi paylaş") }
                        TextButton(
                            onClick = {
                                viewModel.clearBought()
                                scope.launch { snackbarHostState.showSnackbar("Alınan ürünler temizlendi") }
                            },
                            enabled = state.boughtCount > 0
                        ) { Text("Alınanları\ntemizle") }
                    }
                }
            )

            // Hızlı ekleme satırı: yaz + Enter (veya + butonu). Reyon otomatik bulunur.
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = newItemName,
                    onValueChange = { newItemName = it },
                    placeholder = { Text("Ne alınacak? (ör. Süt)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Done,
                        capitalization = KeyboardCapitalization.Sentences
                    ),
                    keyboardActions = KeyboardActions(onDone = { addItem() }),
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                FilledIconButton(onClick = addItem, enabled = newItemName.isNotBlank()) {
                    Icon(Icons.Filled.Add, contentDescription = "Ekle")
                }
            }
            Text(
                "Ürünler reyonlarına kendiliğinden ayrılır. Miktar, not veya reyon için ürüne dokun.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp, start = 4.dp)
            )

            if (state.items.isEmpty()) {
                PlaceholderScreen(
                    emoji = if (extra.useEmoji) "🧺" else "—",
                    title = "Liste boş",
                    text = "Yukarıdaki kutuya ürün adını yazıp ekleyebilirsin."
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Reyon reyon alınacaklar
                    state.groupedToBuy.forEach { (category, items) ->
                        item(key = "header_${category.name}") {
                            CategoryHeader(
                                text = if (extra.useEmoji) "${category.emoji}  ${category.label}" else category.label,
                                count = items.size
                            )
                        }
                        items(items, key = { it.id }) { item ->
                            ShoppingRow(
                                item = item,
                                onToggle = { viewModel.toggleBought(item) },
                                onClick = { editingItem = item },
                                onDelete = { onDelete(item) }
                            )
                        }
                    }
                    // Alınanlar en altta
                    if (state.bought.isNotEmpty()) {
                        item(key = "header_bought") {
                            CategoryHeader(text = if (extra.useEmoji) "✅  Alınanlar" else "Alınanlar", count = state.boughtCount)
                        }
                        items(state.bought, key = { it.id }) { item ->
                            ShoppingRow(
                                item = item,
                                onToggle = { viewModel.toggleBought(item) },
                                onClick = { editingItem = item },
                                onDelete = { onDelete(item) }
                            )
                        }
                    }
                }
            }
        }
    }

    editingItem?.let { item ->
        ShoppingDialog(
            item = item,
            onDismiss = { editingItem = null },
            onSave = { name, quantity, note, category ->
                viewModel.update(item, name, quantity, note, category)
                editingItem = null
            }
        )
    }
}

@Composable
private fun CategoryHeader(text: String, count: Int) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 2.dp, start = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f)
        )
        Text("$count", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ShoppingRow(
    item: ShoppingItemEntity,
    onToggle: () -> Unit,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val extra = LocalExtraColors.current
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (item.isBought) MaterialTheme.colorScheme.surfaceContainer
            else MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (item.isBought) 0.dp else 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = item.isBought,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(checkedColor = extra.success)
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        item.name,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        textDecoration = if (item.isBought) TextDecoration.LineThrough else TextDecoration.None,
                        color = if (item.isBought) MaterialTheme.colorScheme.onSurfaceVariant
                        else MaterialTheme.colorScheme.onSurface
                    )
                    item.quantity?.let { qty ->
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                qty,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                item.note?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Sil", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun ShoppingDialog(
    item: ShoppingItemEntity,
    onDismiss: () -> Unit,
    onSave: (name: String, quantity: String, note: String, category: ShoppingCategory) -> Unit
) {
    val extra = LocalExtraColors.current
    var name by remember { mutableStateOf(item.name) }
    var quantity by remember { mutableStateOf(item.quantity ?: "") }
    var note by remember { mutableStateOf(item.note ?: "") }
    var category by remember { mutableStateOf(ShoppingCategory.from(item.category)) }
    var categoryChosenByUser by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ürünü düzenle") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        // Kullanıcı reyonu elle seçmediyse, ad değişince reyonu yeniden tahmin et
                        if (!categoryChosenByUser) category = ShoppingCategorizer.categorize(it)
                    },
                    label = { Text("Ürün") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(quantity, { quantity = it }, label = { Text("Miktar (ör. 2 adet, 1 kg)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(note, { note = it }, label = { Text("Not (ör. laktozsuz)") }, modifier = Modifier.fillMaxWidth())
                Text("Reyon", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ShoppingCategory.entries.forEach { c ->
                        FilterChip(
                            selected = category == c,
                            onClick = { category = c; categoryChosenByUser = true },
                            label = { Text(if (extra.useEmoji) "${c.emoji} ${c.label}" else c.label) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name, quantity, note, category) }, enabled = name.isNotBlank()) { Text("Kaydet") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Vazgeç") } }
    )
}

/** Paylaşılacak metin: sadece alınacaklar, reyon reyon gruplanmış, miktar ve notlarıyla. */
private fun buildShareText(state: ShoppingUiState, useEmoji: Boolean): String = buildString {
    append(if (useEmoji) "🛒 Alışveriş listem\n" else "Alışveriş listem\n")
    state.groupedToBuy.forEach { (category, items) ->
        append("\n")
        append(if (useEmoji) "${category.emoji} ${category.label}" else category.label).append("\n")
        items.forEach { item ->
            append("• ").append(item.name)
            item.quantity?.let { append(" (").append(it).append(")") }
            item.note?.let { append(" – ").append(it) }
            append("\n")
        }
    }
    append(if (useEmoji) "\nAklımdayken ile gönderildi 💗" else "\nAklımdayken ile gönderildi")
}
