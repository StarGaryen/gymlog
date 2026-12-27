package com.gymlog.app.ui.screens.progress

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gymlog.app.data.local.SetType
import com.gymlog.app.ui.components.ChartPoint
import com.gymlog.app.ui.components.EmptyState
import com.gymlog.app.ui.components.HorizontalBarList
import com.gymlog.app.ui.components.SimpleLineChart
import com.gymlog.app.util.estimate1RM
import com.gymlog.app.util.formatFullDate
import com.gymlog.app.util.formatKg
import com.gymlog.app.util.formatShortDate
import com.gymlog.app.util.formatVolumeKg

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen(
    viewModel: ProgressViewModel
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Strength", "Volume", "Body kg")

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Progress") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(label) }
                    )
                }
            }

            when (selectedTab) {
                0 -> StrengthProgressTab(viewModel)
                1 -> VolumeAndRecordsTab(viewModel)
                2 -> BodyWeightTab(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StrengthProgressTab(viewModel: ProgressViewModel) {
    val exercises by viewModel.exercisesWithHistory.collectAsStateWithLifecycle()
    val selectedId by viewModel.selectedExerciseId.collectAsStateWithLifecycle()
    var dropdownExpanded by remember { mutableStateOf(false) }
    var metricIndex by remember { mutableIntStateOf(0) } // 0=Est 1RM, 1=Max kg, 2=Volume

    LaunchedEffect(exercises) {
        if (selectedId == null && exercises.isNotEmpty()) {
            viewModel.selectExercise(exercises.first().id)
        }
    }

    if (exercises.isEmpty()) {
        EmptyState(
            icon = Icons.Rounded.ShowChart,
            title = "No strength data yet",
            subtitle = "Finish your first workout to track lift progression in kg."
        )
        return
    }

    val currentEx = exercises.firstOrNull { it.id == selectedId } ?: exercises.first()
    val history by viewModel.observeExerciseHistory(currentEx.id)
        .collectAsStateWithLifecycle(initialValue = emptyList())

    val chartPoints = remember(history, metricIndex) {
        history
            .filter { it.setType != SetType.WARMUP && it.weightKg > 0 && it.reps > 0 }
            .groupBy { it.workoutId }
            .values
            .sortedBy { it.first().startedAt }
            .map { session ->
                val dateLabel = formatShortDate(session.first().startedAt)
                val value = when (metricIndex) {
                    0 -> session.maxOf { estimate1RM(it.weightKg, it.reps) }
                    1 -> session.maxOf { it.weightKg }
                    else -> session.sumOf { it.weightKg * it.reps }
                }
                ChartPoint(dateLabel, value)
            }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ExposedDropdownMenuBox(
                expanded = dropdownExpanded,
                onExpandedChange = { dropdownExpanded = it }
            ) {
                OutlinedTextField(
                    value = currentEx.name,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Exercise") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = dropdownExpanded,
                    onDismissRequest = { dropdownExpanded = false }
                ) {
                    exercises.forEach { ex ->
                        DropdownMenuItem(
                            text = { Text(ex.name) },
                            onClick = {
                                viewModel.selectExercise(ex.id)
                                dropdownExpanded = false
                            }
                        )
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Est. 1RM", "Max kg", "Volume").forEachIndexed { idx, label ->
                    FilterChip(
                        selected = metricIndex == idx,
                        onClick = { metricIndex = idx },
                        label = { Text(label) }
                    )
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
                        text = when (metricIndex) {
                            0 -> "Estimated 1RM Trend"
                            1 -> "Heaviest Set Trend"
                            else -> "Session Volume Trend"
                        },
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(10.dp))
                    SimpleLineChart(points = chartPoints, unitSuffix = " kg")
                }
            }
        }
    }
}

@Composable
private fun VolumeAndRecordsTab(viewModel: ProgressViewModel) {
    val muscleVol by viewModel.weeklyMuscleVolume.collectAsStateWithLifecycle()
    val records by viewModel.personalRecords.collectAsStateWithLifecycle()

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        text = "Last 7 Days Volume by Muscle",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(12.dp))
                    if (muscleVol.isEmpty()) {
                        Text(
                            text = "No completed sets in the last 7 days.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        HorizontalBarList(
                            items = muscleVol.map { "${it.primaryMuscle.label} (${it.totalSets} sets)" to it.totalVolumeKg },
                            valueFormatter = { formatVolumeKg(it) }
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Personal Records",
                style = MaterialTheme.typography.titleMedium
            )
        }

        if (records.isEmpty()) {
            item {
                Text(
                    text = "Records will appear here once you log working sets.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(records, key = { it.exerciseId }) { rec ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = rec.exerciseName,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = rec.muscleLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${formatKg(rec.bestWeightKg)} × ${rec.bestRepsAtMax}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Est. 1RM ${formatKg(rec.bestEst1RmKg)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BodyWeightTab(viewModel: ProgressViewModel) {
    val entries by viewModel.bodyWeights.collectAsStateWithLifecycle()
    var showAdd by remember { mutableStateOf(false) }

    val chartPoints = remember(entries) {
        entries.sortedBy { it.date }.map { ChartPoint(formatShortDate(it.date), it.weightKg) }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Body Weight Trend (kg)",
                            style = MaterialTheme.typography.titleMedium
                        )
                        TextButton(onClick = { showAdd = true }) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                            Text("Log")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    SimpleLineChart(points = chartPoints, unitSuffix = " kg")
                }
            }
        }

        items(entries, key = { it.id }) { item ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = formatKg(item.weightKg),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = formatFullDate(item.date) + if (item.note.isNotBlank()) " · ${item.note}" else "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { viewModel.deleteBodyWeight(item) }) {
                        Icon(
                            Icons.Rounded.Delete,
                            contentDescription = "Delete entry",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (showAdd) {
        var kgInput by remember { mutableStateOf("") }
        var noteInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Log Today's Weight") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = kgInput,
                        onValueChange = { kgInput = it.filter { c -> c.isDigit() || c == '.' }.take(6) },
                        label = { Text("Weight (kg)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = noteInput,
                        onValueChange = { noteInput = it },
                        label = { Text("Note (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = (kgInput.toDoubleOrNull() ?: 0.0) > 0.0,
                    onClick = {
                        viewModel.logBodyWeight(kgInput.toDoubleOrNull() ?: 0.0, noteInput)
                        showAdd = false
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAdd = false }) { Text("Cancel") }
            }
        )
    }
}
