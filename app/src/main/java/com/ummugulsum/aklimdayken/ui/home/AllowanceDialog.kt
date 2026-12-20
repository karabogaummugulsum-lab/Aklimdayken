package com.ummugulsum.aklimdayken.ui.home

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ummugulsum.aklimdayken.AsistanApp
import com.ummugulsum.aklimdayken.ui.theme.LocalExtraColors
import kotlinx.coroutines.launch

/** Miktar seçenekleri. amount = null → "Gönlünden ne koparsa", CUSTOM → elle yazılır. */
private enum class AllowanceOption(val label: String, val amount: Int?) {
    A250("250 TL", 250),
    A500("500 TL", 500),
    A1000("1000 TL", 1000),
    A2000("2000 TL", 2000),
    CUSTOM("Başka", -1),
    FROM_HEART("Gönlünden ne koparsa", null)
}

/** İsteğe bağlı sebepler: mesajda "... için" diye geçer. */
private enum class AllowanceReason(val emoji: String, val label: String, val inMessage: String) {
    BOOKS("📚", "Kitap", "kitap ve kırtasiye"),
    FOOD("🍔", "Yemek", "yemek"),
    TRAVEL("🚌", "Yol", "yol parası"),
    COFFEE("☕", "Kahve", "kahve"),
    EXAM("📝", "Sınav", "sınav ücreti")
}

/**
 * "Harçlık İste" penceresi: miktar + sebep seç, mesaj kendiliğinden yazılsın,
 * butona basınca WhatsApp'ta babanın sohbeti mesaj yazılı halde açılsın.
 * Mesajı göndermek için son dokunuşu kullanıcı yapar (Android uygulamaların kendi kendine mesaj atmasına izin vermez).
 */
@Composable
fun AllowanceDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val extra = LocalExtraColors.current
    val prefs = (context.applicationContext as AsistanApp).themePreferences
    val savedPhone by prefs.parentPhoneFlow.collectAsState(initial = "")
    val scope = rememberCoroutineScope()

    var phone by remember { mutableStateOf<String?>(null) } // null = henüz kayıtlı numarayı göster
    var option by remember { mutableStateOf(AllowanceOption.A500) }
    var customAmount by remember { mutableStateOf("") }
    val reasons = remember { mutableStateListOf<AllowanceReason>() }
    var messageEditedByUser by remember { mutableStateOf(false) }
    var editedMessage by remember { mutableStateOf("") }

    val phoneText = phone ?: savedPhone
    val autoMessage = buildMessage(option, customAmount, reasons, extra.useEmoji)
    val message = if (messageEditedByUser) editedMessage else autoMessage
    val waNumber = normalizeTurkishPhone(phoneText)
    val amountOk = option != AllowanceOption.CUSTOM || customAmount.toIntOrNull()?.let { it > 0 } == true

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (extra.useEmoji) "Harçlık İste 💸" else "Harçlık İste") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = phoneText,
                    onValueChange = { phone = it },
                    label = { Text("Babamın numarası (ör. 0532 123 45 67)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    supportingText = { Text("Sadece bu telefonda saklanır.") },
                    isError = phoneText.isNotBlank() && waNumber == null,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Ne kadar?", style = MaterialTheme.typography.labelLarge)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AllowanceOption.entries.take(3).forEach { o -> AmountChip(o, option) { option = it; messageEditedByUser = false } }
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AllowanceOption.entries.drop(3).forEach { o ->
                        AmountChip(o, option, if (o == AllowanceOption.FROM_HEART && extra.useEmoji) " 💗" else "") {
                            option = it; messageEditedByUser = false
                        }
                    }
                }
                if (option == AllowanceOption.CUSTOM) {
                    OutlinedTextField(
                        value = customAmount,
                        onValueChange = { v -> customAmount = v.filter { it.isDigit() }.take(6); messageEditedByUser = false },
                        label = { Text("Miktar (TL)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Text("Ne için? (isteğe bağlı)", style = MaterialTheme.typography.labelLarge)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AllowanceReason.entries.forEach { r ->
                        FilterChip(
                            selected = r in reasons,
                            onClick = {
                                if (r in reasons) reasons.remove(r) else reasons.add(r)
                                messageEditedByUser = false
                            },
                            label = { Text(if (extra.useEmoji) "${r.emoji} ${r.label}" else r.label) }
                        )
                    }
                }

                OutlinedTextField(
                    value = message,
                    onValueChange = { editedMessage = it; messageEditedByUser = true },
                    label = { Text("Mesaj (istersen düzenle)") },
                    minLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = waNumber != null && amountOk && message.isNotBlank(),
                onClick = {
                    scope.launch { prefs.setParentPhone(phoneText) } // numarayı bir dahakine hatırla
                    val uri = Uri.parse("https://wa.me/$waNumber?text=${Uri.encode(message)}")
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                        onDismiss()
                    } catch (e: ActivityNotFoundException) {
                        Toast.makeText(context, "WhatsApp açılamadı", Toast.LENGTH_SHORT).show()
                    }
                }
            ) { Text("WhatsApp'ta aç") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Vazgeç") } }
    )
}

@Composable
private fun AmountChip(
    option: AllowanceOption,
    selected: AllowanceOption,
    suffix: String = "",
    onSelect: (AllowanceOption) -> Unit
) {
    FilterChip(
        selected = option == selected,
        onClick = { onSelect(option) },
        label = { Text(option.label + suffix) }
    )
}

/** Seçimlere göre mesajı yazar. */
private fun buildMessage(
    option: AllowanceOption,
    customAmount: String,
    reasons: List<AllowanceReason>,
    useEmoji: Boolean
): String {
    val amountText = when (option) {
        AllowanceOption.FROM_HEART -> "gönlünden ne koparsa"
        AllowanceOption.CUSTOM -> if (customAmount.isBlank()) "biraz harçlık" else "$customAmount TL"
        else -> option.label
    }
    val reasonText = when (reasons.size) {
        0 -> ""
        1 -> reasons[0].inMessage + " için "
        else -> reasons.dropLast(1).joinToString(", ") { it.inMessage } + " ve " + reasons.last().inMessage + " için "
    }
    return if (useEmoji) {
        "Babacığım merhaba 🥰\n" +
            "Bu ara ${reasonText}biraz sıkıştım, $amountText gönderebilir misin? 🙈\n" +
            "Seni çok seviyorum, sen dünyanın en iyi babasısın 💗"
    } else {
        "Merhaba babacığım,\n" +
            "Bu ara ${reasonText}biraz sıkıştım. Müsait olduğunda $amountText gönderebilir misin?\n" +
            "Teşekkür ederim, seni seviyorum."
    }
}

/**
 * WhatsApp linki numarayı ülke koduyla ve sadece rakam olarak ister: 905321234567
 * "0532 123 45 67", "532...", "+90 532..." gibi yazımların hepsini bu biçime çevirir.
 */
private fun normalizeTurkishPhone(input: String): String? {
    val digits = input.filter { it.isDigit() }
    val normalized = when {
        digits.length == 12 && digits.startsWith("90") -> digits
        digits.length == 11 && digits.startsWith("0") -> "9$digits"
        digits.length == 10 && digits.startsWith("5") -> "90$digits"
        else -> return null
    }
    return normalized
}
