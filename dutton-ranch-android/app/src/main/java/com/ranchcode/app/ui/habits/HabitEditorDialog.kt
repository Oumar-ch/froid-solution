package com.ranchcode.app.ui.habits

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ranchcode.app.data.local.ALL_DAYS_MASK
import com.ranchcode.app.data.local.HabitEntity
import com.ranchcode.app.data.local.Pillar

private val DAY_LABELS = listOf("L", "M", "M", "J", "V", "S", "D")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HabitEditorDialog(
    initial: HabitEntity?,
    onDismiss: () -> Unit,
    onSave: (HabitEntity) -> Unit,
    onDelete: ((HabitEntity) -> Unit)? = null
) {
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var detail by remember { mutableStateOf(initial?.detail.orEmpty()) }
    var pillar by remember { mutableStateOf(initial?.pillar ?: Pillar.DISCIPLINE) }
    var daysMask by remember { mutableIntStateOf(initial?.daysMask ?: ALL_DAYS_MASK) }
    var weight by remember { mutableIntStateOf(initial?.weight ?: 1) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = if (initial == null) "Nouvelle habitude" else "Modifier l'habitude",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Ce que tu t'engages a faire") },
                    singleLine = false,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = detail,
                    onValueChange = { detail = it },
                    label = { Text("La regle, en une phrase") },
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Pilier", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Pillar.entries.forEach { entry ->
                        FilterChip(
                            selected = pillar == entry,
                            onClick = { pillar = entry },
                            label = { Text(entry.label) }
                        )
                    }
                }

                Text("Jours", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    DAY_LABELS.forEachIndexed { index, label ->
                        val selected = daysMask shr index and 1 == 1
                        FilterChip(
                            selected = selected,
                            onClick = { daysMask = daysMask xor (1 shl index) },
                            label = { Text(label) }
                        )
                    }
                }

                Text("Importance", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        1 to "Ordinaire",
                        2 to "Importante",
                        3 to "Non negociable"
                    ).forEach { (value, label) ->
                        FilterChip(
                            selected = weight == value,
                            onClick = { weight = value },
                            label = { Text(label) }
                        )
                    }
                }

                if (onDelete != null && initial != null) {
                    TextButton(
                        onClick = { onDelete(initial) },
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Text("Supprimer definitivement", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank() && daysMask != 0,
                onClick = {
                    val habit = (initial ?: HabitEntity(title = "")).copy(
                        title = title.trim(),
                        detail = detail.trim(),
                        pillar = pillar,
                        daysMask = daysMask,
                        weight = weight
                    )
                    onSave(habit)
                }
            ) {
                Text("Enregistrer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}
