package com.ranchcode.app.ui.habits

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.item
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ranchcode.app.data.local.HabitEntity
import com.ranchcode.app.domain.Voice
import com.ranchcode.app.ui.RanchViewModelFactory
import com.ranchcode.app.ui.components.PillarTag
import com.ranchcode.app.ui.components.RanchCard
import com.ranchcode.app.ui.components.SectionTitle
import com.ranchcode.app.ui.daysMaskLabel

@Composable
fun HabitsScreen(
    contentPadding: PaddingValues,
    viewModel: HabitsViewModel = viewModel(factory = RanchViewModelFactory)
) {
    val habits by viewModel.habits.collectAsStateWithLifecycle()
    var tab by remember { mutableIntStateOf(0) }
    var editing by remember { mutableStateOf<HabitEntity?>(null) }
    var creating by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.padding(top = contentPadding.calculateTopPadding())) {
            TabRow(
                selectedTabIndex = tab,
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Mes habitudes") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Le Code") })
            }

            when (tab) {
                0 -> HabitList(
                    habits = habits,
                    bottomPadding = contentPadding.calculateBottomPadding(),
                    onEdit = { editing = it },
                    onToggleArchived = viewModel::toggleArchived,
                    onRestoreDefaults = viewModel::restoreDefaults
                )

                else -> CodeList(bottomPadding = contentPadding.calculateBottomPadding())
            }
        }

        if (tab == 0) {
            FloatingActionButton(
                onClick = { creating = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(
                        end = 20.dp,
                        bottom = contentPadding.calculateBottomPadding() + 20.dp
                    )
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Ajouter une habitude")
            }
        }
    }

    if (creating) {
        HabitEditorDialog(
            initial = null,
            onDismiss = { creating = false },
            onSave = {
                viewModel.save(it)
                creating = false
            }
        )
    }

    editing?.let { habit ->
        HabitEditorDialog(
            initial = habit,
            onDismiss = { editing = null },
            onSave = {
                viewModel.save(it)
                editing = null
            },
            onDelete = {
                viewModel.delete(it)
                editing = null
            }
        )
    }
}

@Composable
private fun HabitList(
    habits: List<HabitEntity>,
    bottomPadding: androidx.compose.ui.unit.Dp,
    onEdit: (HabitEntity) -> Unit,
    onToggleArchived: (HabitEntity) -> Unit,
    onRestoreDefaults: () -> Unit
) {
    val active = habits.filter { !it.archived }
    val archived = habits.filter { it.archived }

    LazyColumn(
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = bottomPadding + 96.dp
        ),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            SectionTitle(text = "Programme actif", trailing = "${active.size}")
        }
        items(active, key = { "a_${it.id}" }) { habit ->
            HabitCard(habit = habit, onEdit = { onEdit(habit) }, onToggleArchived = { onToggleArchived(habit) })
        }

        if (archived.isNotEmpty()) {
            item {
                Spacer(Modifier.height(8.dp))
                SectionTitle(text = "Mises de cote", trailing = "${archived.size}")
            }
            items(archived, key = { "z_${it.id}" }) { habit ->
                HabitCard(habit = habit, onEdit = { onEdit(habit) }, onToggleArchived = { onToggleArchived(habit) })
            }
        }

        item {
            Spacer(Modifier.height(12.dp))
            TextButton(onClick = onRestoreDefaults) {
                Text("Restaurer le programme de depart")
            }
        }
    }
}

@Composable
private fun HabitCard(
    habit: HabitEntity,
    onEdit: () -> Unit,
    onToggleArchived: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onEdit)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = habit.title,
                style = MaterialTheme.typography.titleMedium,
                color = if (habit.archived) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
            Text(
                text = daysMaskLabel(habit.daysMask) +
                    if (habit.weight >= 3) " - non negociable" else "",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp)
            )
            Spacer(Modifier.height(6.dp))
            PillarTag(pillar = habit.pillar)
        }
        Spacer(Modifier.width(8.dp))
        IconButton(onClick = onToggleArchived) {
            Icon(
                imageVector = if (habit.archived) Icons.Filled.Unarchive else Icons.Filled.Archive,
                contentDescription = if (habit.archived) "Remettre au programme" else "Mettre de cote",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CodeList(bottomPadding: androidx.compose.ui.unit.Dp) {
    LazyColumn(
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = bottomPadding + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "Dix regles. On ne les discute pas, on les tient.",
                style = MaterialTheme.typography.bodyMedium,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        items(Voice.CODE, key = { it.first }) { (rule, explanation) ->
            RanchCard {
                Column {
                    Text(
                        text = rule,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = explanation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
