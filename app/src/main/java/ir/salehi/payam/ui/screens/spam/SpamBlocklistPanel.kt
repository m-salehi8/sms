package ir.salehi.payam.ui.screens.spam

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ir.salehi.payam.data.local.SpamBlocklistEntity
import ir.salehi.payam.data.local.SpamBlocklistType
import ir.salehi.payam.ui.components.HairlineCard
import ir.salehi.payam.ui.components.SectionLabelHeader
import ir.salehi.payam.ui.theme.LocalDisplaySettings
import ir.salehi.payam.ui.theme.TextPrimary
import ir.salehi.payam.ui.theme.TextSecondary

@Composable
fun SpamBlocklistPanel(
    entries: List<SpamBlocklistEntity>,
  onAdd: (SpamBlocklistType, String) -> Unit,
    onRemove: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val display = LocalDisplaySettings.current
    var input by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(SpamBlocklistType.EXACT_NUMBER) }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionLabelHeader(title = if (display.isRtl) "لیست مسدودسازی" else "Custom blocklist")
        HairlineCard {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = type == SpamBlocklistType.EXACT_NUMBER,
                        onClick = { type = SpamBlocklistType.EXACT_NUMBER },
                        label = { Text(if (display.isRtl) "شماره" else "Number") }
                    )
                    FilterChip(
                        selected = type == SpamBlocklistType.NUMBER_PREFIX,
                        onClick = { type = SpamBlocklistType.NUMBER_PREFIX },
                        label = { Text(if (display.isRtl) "پیشوند" else "Prefix") }
                    )
                    FilterChip(
                        selected = type == SpamBlocklistType.KEYWORD,
                        onClick = { type = SpamBlocklistType.KEYWORD },
                        label = { Text(if (display.isRtl) "کلمه" else "Keyword") }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = input,
                        onValueChange = { input = it },
                        modifier = Modifier.weight(1f),
                        placeholder = {
                            Text(
                                when (type) {
                                    SpamBlocklistType.EXACT_NUMBER -> "981234567890"
                                    SpamBlocklistType.NUMBER_PREFIX -> "981000"
                                    SpamBlocklistType.KEYWORD -> "تبلیغات"
                                }
                            )
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = if (type == SpamBlocklistType.KEYWORD) KeyboardType.Text else KeyboardType.Phone
                        ),
                        singleLine = true
                    )
                    IconButton(
                        onClick = {
                            if (input.isNotBlank()) {
                                onAdd(type, input)
                                input = ""
                            }
                        }
                    ) {
                        Icon(imageVector = Icons.Rounded.Add, contentDescription = "Add")
                    }
                }
                entries.take(8).forEach { entry ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = entry.value, color = TextPrimary)
                            Text(text = entry.typeEnum.name, color = TextSecondary)
                        }
                        IconButton(onClick = { onRemove(entry.id) }) {
                            Icon(imageVector = Icons.Rounded.Delete, contentDescription = "Remove")
                        }
                    }
                }
            }
        }
    }
}