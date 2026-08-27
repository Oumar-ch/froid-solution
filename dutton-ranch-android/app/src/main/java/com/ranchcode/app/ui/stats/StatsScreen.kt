package com.ranchcode.app.ui.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.item
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ranchcode.app.data.local.Pillar
import com.ranchcode.app.domain.Rank
import com.ranchcode.app.ui.RanchViewModelFactory
import com.ranchcode.app.ui.components.PillarBar
import com.ranchcode.app.ui.components.RanchCard
import com.ranchcode.app.ui.components.SectionTitle
import com.ranchcode.app.ui.components.StatTile

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StatsScreen(
    contentPadding: PaddingValues,
    viewModel: StatsViewModel = viewModel(factory = RanchViewModelFactory)
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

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
                text = "Le bilan",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        item {
            RanchCard(accent = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)) {
                Column {
                    Text(
                        text = state.rank.label.uppercase(),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = state.rank.blurb,
                        style = MaterialTheme.typography.bodyMedium,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Rank.next(state.rank)?.let { next ->
                        Text(
                            text = "Prochain rang : ${next.label} a ${next.threshold} journees tenues " +
                                "(${(next.threshold - state.heldTotal).coerceAtLeast(0)} restantes).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatTile(value = "${state.heldStreak}", label = "Serie")
                        StatTile(value = "${state.heldTotal}", label = "Jours tenus")
                        StatTile(value = "${(state.rate7 * 100).toInt()}%", label = "7 jours")
                        StatTile(value = "${(state.rate30 * 100).toInt()}%", label = "30 jours")
                    }
                }
            }
        }

        item {
            SectionTitle(text = "Les 30 derniers jours")
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                state.last30.forEach { dot ->
                    val base = MaterialTheme.colorScheme.primary
                    val color = when {
                        dot.ratio <= 0f -> MaterialTheme.colorScheme.outline
                        else -> base.copy(alpha = 0.25f + 0.75f * dot.ratio.coerceIn(0f, 1f))
                    }
                    Box(
                        Modifier
                            .size(26.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(color)
                    )
                }
            }
        }

        item {
            SectionTitle(text = "Les piliers (30 jours)")
            Spacer(Modifier.height(4.dp))
            RanchCard {
                Column {
                    Pillar.entries.forEach { pillar ->
                        PillarBar(pillar = pillar, rate = state.pillarRates[pillar] ?: 0f)
                    }
                }
            }
        }

        if (state.habitScores.isNotEmpty()) {
            item { SectionTitle(text = "Habitude par habitude") }
            items(state.habitScores, key = { it.title }) { score ->
                RanchCard {
                    Column {
                        Text(
                            text = score.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Serie : ${score.currentStreak} j",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Record : ${score.bestStreak} j",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "30 j : ${(score.rate30 * 100).toInt()} %",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
