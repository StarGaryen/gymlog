package com.gymlog.app.ui.screens.exercises

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gymlog.app.data.local.MuscleGroup
import com.gymlog.app.data.local.SetType
import com.gymlog.app.ui.components.ChartPoint
import com.gymlog.app.ui.components.ConfirmDialog
import com.gymlog.app.ui.components.EmptyState
import com.gymlog.app.ui.components.MuscleTag
import com.gymlog.app.ui.components.PrBadge
import com.gymlog.app.ui.components.SimpleLineChart
import com.gymlog.app.ui.components.StatTile
import com.gymlog.app.util.estimate1RM
import com.gymlog.app.util.formatFullDate
import com.gymlog.app.util.formatKg
import com.gymlog.app.util.formatShortDate
import com.gymlog.app.util.formatVolumeKg

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseDetailScreen(
    exerciseId: Long,
    viewModel: ExercisesViewModel,
    onBack: () -> Unit
) {
    val exercise by viewModel.observeExercise(exerciseId).collectAsStateWithLifecycle(initialValue = null)
    val history by viewModel.observeHistory(exerciseId).collectAsStateWithLifecycle(initialValue = emptyList())
    var selectedTab by remember { mutableIntStateOf(0) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val ex = exercise

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(ex?.name ?: "Exercise") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (ex?.isCustom == true) {
                        IconButton(onClick = { showDeleteConfirm = true }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete custom exercise")
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            val tabs = listOf("About", "History", "Records")
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }

            if (ex == null) return@Column

            when (selectedTab) {
                0 -> {
                    val secondary = ex.secondaryMuscles
                        .split(",")
                        .mapNotNull { raw ->
                            raw.trim().takeIf { it.isNotEmpty() }?.let {
                                runCatching { MuscleGroup.valueOf(it).label }.getOrNull()
                            }
                        }

                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(Modifier.padding(16.dp)) {
                                    Text(
                                        text = "Target Muscles & Equipment",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        MuscleTag(
                                            text = "Primary: ${ex.primaryMuscle.label}",
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        MuscleTag(text = ex.equipment.label)
                                    }
                                    if (secondary.isNotEmpty()) {
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            text = "Secondary: ${secondary.joinToString(", ")}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(Modifier.padding(16.dp)) {
                                    Text(
                                        text = "Form Guide",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = ex.instructions.ifBlank { "No form notes added yet." },
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> {
                    val grouped = history.groupBy { it.workoutId }.values.toList()
                    if (grouped.isEmpty()) {
                        EmptyState(
                            icon = Icons.Rounded.History,
                            title = "No history yet",
                            subtitle = "Complete a workout containing this exercise to see past sets."
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(grouped, key = { it.first().workoutId }) { sessionSets ->
                                val head = sessionSets.first()
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    text = head.workoutName,
                                                    style = MaterialTheme.typography.titleMedium
                                                )
                                                Text(
                                                    text = formatFullDate(head.startedAt),
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            if (sessionSets.any { it.isPr }) {
                                                PrBadge()
                                            }
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        sessionSets.sortedBy { it.setOrder }.forEach { s ->
                                            val tag = if (s.setType == SetType.NORMAL) "Set ${s.setOrder}" else s.setType.label
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 2.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = tag,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    if (s.isPr) PrBadge()
                                                    Text(
                                                        text = "${formatKg(s.weightKg)} × ${s.reps}",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    val workingSets = history.filter {
                        it.setType != SetType.WARMUP && it.weightKg > 0 && it.reps > 0
                    }
                    val bestWeight = workingSets.maxOfOrNull { it.weightKg } ?: 0.0
                    val best1RM = workingSets.maxOfOrNull { estimate1RM(it.weightKg, it.reps) } ?: 0.0
                    val bestSetVol = workingSets.maxOfOrNull { it.weightKg * it.reps } ?: 0.0

                    val trendPoints = history
                        .filter { it.setType != SetType.WARMUP && it.weightKg > 0 && it.reps > 0 }
                        .groupBy { it.workoutId }
                        .values
                        .sortedBy { it.first().startedAt }
                        .map { list ->
                            val d = formatShortDate(list.first().startedAt)
                            val top1rm = list.maxOf { estimate1RM(it.weightKg, it.reps) }
                            ChartPoint(d, top1rm)
                        }

                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                StatTile(
                                    label = "Best Weight",
                                    value = if (bestWeight > 0) formatKg(bestWeight) else "—",
                                    modifier = Modifier.weight(1f)
                                )
                                StatTile(
                                    label = "Est. 1RM",
                                    value = if (best1RM > 0) formatKg(best1RM) else "—",
                                    valueColor = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                                StatTile(
                                    label = "Best Set Vol",
                                    value = if (bestSetVol > 0) formatVolumeKg(bestSetVol) else "—",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(Modifier.padding(16.dp)) {
                                    Text(
                                        text = "Estimated 1RM Progression",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    SimpleLineChart(
                                        points = trendPoints,
                                        unitSuffix = " kg"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm && ex != null) {
        ConfirmDialog(
            title = "Delete Exercise?",
            message = "This removes \"${ex.name}\" and any logged sets referencing it.",
            confirmText = "Delete",
            isDestructive = true,
            onConfirm = {
                showDeleteConfirm = false
                viewModel.deleteExercise(ex)
                onBack()
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }
}
