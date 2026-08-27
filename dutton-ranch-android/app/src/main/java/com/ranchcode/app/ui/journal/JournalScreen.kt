package com.ranchcode.app.ui.journal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.item
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ranchcode.app.ui.RanchViewModelFactory
import com.ranchcode.app.ui.components.RanchCard
import com.ranchcode.app.ui.components.SectionTitle
import com.ranchcode.app.ui.longFr
import java.time.LocalDate

private val GRIT_LABELS = listOf(
    1 to "Molle",
    2 to "Correcte",
    3 to "Franche",
    4 to "Dure",
    5 to "De fer"
)

@Composable
fun JournalScreen(
    contentPadding: PaddingValues,
    viewModel: JournalViewModel = viewModel(factory = RanchViewModelFactory)
) {
    val today by viewModel.todayEntry.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()

    var held by remember { mutableStateOf("") }
    var folded by remember { mutableStateOf("") }
    var tomorrow by remember { mutableStateOf("") }
    var grit by remember { mutableIntStateOf(3) }
    var saved by remember { mutableStateOf(false) }

    // On ne remplit les champs qu'une fois, quand le bilan du jour est charge.
    LaunchedEffect(today?.epochDay, today?.entry?.updatedAt) {
        val entry = today?.entry ?: return@LaunchedEffect
        if (held.isBlank() && folded.isBlank() && tomorrow.isBlank()) {
            held = entry.held
            folded = entry.folded
            tomorrow = entry.tomorrow
            grit = entry.grit
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Bilan du soir",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = LocalDate.now().longFr(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            RanchCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Trois questions. Reponses courtes, reponses vraies.",
                        style = MaterialTheme.typography.bodySmall,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = held,
                        onValueChange = { held = it; saved = false },
                        label = { Text("Ce que j'ai tenu") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = folded,
                        onValueChange = { folded = it; saved = false },
                        label = { Text("Ou j'ai plie") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tomorrow,
                        onValueChange = { tomorrow = it; saved = false },
                        label = { Text("Demain, une seule chose") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("La journee", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        GRIT_LABELS.forEach { (value, label) ->
                            FilterChip(
                                selected = grit == value,
                                onClick = { grit = value; saved = false },
                                label = { Text(label) }
                            )
                        }
                    }

                    Spacer(Modifier.height(2.dp))
                    Button(
                        onClick = {
                            viewModel.save(held, folded, tomorrow, grit)
                            saved = true
                        },
                        enabled = held.isNotBlank() || folded.isNotBlank() || tomorrow.isNotBlank()
                    ) {
                        Text(if (saved) "Enregistre" else "Fermer la journee")
                    }
                }
            }
        }

        if (history.isNotEmpty()) {
            item { SectionTitle(text = "Les jours d'avant", trailing = "${history.size}") }
            items(history, key = { it.epochDay }) { entry ->
                RanchCard {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = LocalDate.ofEpochDay(entry.epochDay).longFr(),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = GRIT_LABELS.firstOrNull { it.first == entry.grit }?.second.orEmpty(),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (entry.held.isNotBlank()) {
                            JournalLine("Tenu", entry.held)
                        }
                        if (entry.folded.isNotBlank()) {
                            JournalLine("Plie", entry.folded)
                        }
                        if (entry.tomorrow.isNotBlank()) {
                            JournalLine("Le lendemain", entry.tomorrow)
                        }
                        TextButton(onClick = { viewModel.delete(entry.epochDay) }) {
                            Text("Effacer", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun JournalLine(label: String, value: String) {
    Column(Modifier.padding(top = 8.dp)) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
