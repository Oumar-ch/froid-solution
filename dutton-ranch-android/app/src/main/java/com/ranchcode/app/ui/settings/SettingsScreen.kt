package com.ranchcode.app.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ranchcode.app.ui.RanchViewModelFactory
import com.ranchcode.app.ui.components.RanchCard
import com.ranchcode.app.ui.components.SectionTitle
import com.ranchcode.app.ui.formatTime

@Composable
fun SettingsScreen(
    contentPadding: PaddingValues,
    viewModel: SettingsViewModel = viewModel(factory = RanchViewModelFactory)
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    var name by remember { mutableStateOf(settings.name) }
    var restored by remember { mutableStateOf(false) }

    LaunchedEffect(settings.name) {
        if (name.isBlank() && settings.name.isNotBlank()) name = settings.name
    }

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(
                start = 16.dp,
                end = 16.dp,
                top = contentPadding.calculateTopPadding() + 12.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp
            ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Reglages",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onSurface
        )

        SectionTitle(text = "Ton nom")
        RanchCard {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Comment le ranch t'appelle") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                TextButton(onClick = { viewModel.setName(name) }) { Text("Enregistrer") }
            }
        }

        SectionTitle(text = "Rappels")
        RanchCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ReminderRow(
                    title = "Reveil",
                    subtitle = "Le code, avant le premier cafe.",
                    enabled = settings.morningReminder,
                    hour = settings.morningHour,
                    minute = settings.morningMinute,
                    onChange = { enabled, hour, minute -> viewModel.setMorning(enabled, hour, minute) }
                )
                Spacer(Modifier.height(4.dp))
                ReminderRow(
                    title = "Bilan du soir",
                    subtitle = "Ce qui reste ouvert, avant de dormir.",
                    enabled = settings.eveningReminder,
                    hour = settings.eveningHour,
                    minute = settings.eveningMinute,
                    onChange = { enabled, hour, minute -> viewModel.setEvening(enabled, hour, minute) }
                )
            }
        }

        SectionTitle(text = "Exigence")
        RanchCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Mode dur", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Une journee ne compte que si elle est tenue a 100 %. " +
                            "Sinon, 80 % suffisent.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = settings.hardMode,
                    onCheckedChange = viewModel::setHardMode
                )
            }
        }

        SectionTitle(text = "Programme")
        RanchCard {
            Column {
                Text(
                    text = "Remet les habitudes du programme de depart qui ont ete supprimees. " +
                        "Celles que tu as ecrites ne bougent pas.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(
                    onClick = {
                        viewModel.restoreDefaultProgram()
                        restored = true
                    }
                ) {
                    Text(if (restored) "Programme restaure" else "Restaurer le programme de depart")
                }
            }
        }

        RanchCard {
            Text(
                text = "Le Code du Ranch est une application personnelle de discipline, " +
                    "inspiree par la figure du vieux proprietaire de ranch : lever tot, " +
                    "parole tenue, famille protegee, colere maitrisee. " +
                    "Aucune donnee ne quitte ce telephone.",
                style = MaterialTheme.typography.bodySmall,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ReminderRow(
    title: String,
    subtitle: String,
    enabled: Boolean,
    hour: Int,
    minute: Int,
    onChange: (Boolean, Int, Int) -> Unit
) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = enabled,
                onCheckedChange = { onChange(it, hour, minute) }
            )
        }
        if (enabled) {
            Row(
                modifier = Modifier.padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Stepper(
                    label = "h",
                    onMinus = { onChange(true, (hour + 23) % 24, minute) },
                    onPlus = { onChange(true, (hour + 1) % 24, minute) }
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = formatTime(hour, minute),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(8.dp))
                Stepper(
                    label = "min",
                    onMinus = { onChange(true, hour, (minute + 55) % 60) },
                    onPlus = { onChange(true, hour, (minute + 5) % 60) }
                )
            }
        }
    }
}

@Composable
private fun Stepper(label: String, onMinus: () -> Unit, onPlus: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onMinus) {
            Icon(
                Icons.Filled.Remove,
                contentDescription = "Diminuer $label",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        IconButton(onClick = onPlus) {
            Icon(
                Icons.Filled.Add,
                contentDescription = "Augmenter $label",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
