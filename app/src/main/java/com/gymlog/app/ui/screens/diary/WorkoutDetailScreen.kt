package com.gymlog.app.ui.screens.diary

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.gymlog.app.data.local.WorkoutSetWithExercise
import com.gymlog.app.ui.components.ConfirmDialog
import com.gymlog.app.ui.components.PrBadge
import com.gymlog.app.ui.components.StatTile
import com.gymlog.app.util.formatDuration
import com.gymlog.app.util.formatFullDate
import com.gymlog.app.util.formatKg
import com.gymlog.app.util.formatKgNumber
import com.gymlog.app.util.formatTime
import com.gymlog.app.util.formatVolumeKg

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutDetailScreen(
    workoutId: Long,
    viewModel: DiaryViewModel,
    onBack: () -> Unit,
    onRepeatStarted: (Long) -> Unit
) {
    val workout by viewModel.observeWorkout(workoutId).collectAsStateWithLifecycle(initialValue = null)
    val sets by viewModel.observeWorkoutSets(workoutId).collectAsStateWithLifecycle(initialValue = emptyList())
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var editingSet by remember { mutableStateOf<WorkoutSetWithExercise?>(null) }

    val w = workout
    val grouped = sets.groupBy { it.exerciseId }.values.toList()
    val durationSec = if (w?.finishedAt != null) {
        ((w.finishedAt - w.startedAt) / 1000L).coerceAtLeast(0L)
    } else 0L

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(w?.name ?: "Workout") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete workout")
                    }
                }
            )
        }
    ) { padding ->
        if (w == null) return@Scaffold

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "${formatFullDate(w.startedAt)} · ${formatTime(w.startedAt)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile(
                        label = "Duration",
                        value = formatDuration(durationSec),
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = "Sets",
                        value = sets.count { it.isCompleted }.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = "Volume",
                        value = formatVolumeKg(w.totalVolumeKg),
                        valueColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item {
                Button(
                    onClick = { viewModel.repeatWorkout(w.id, onRepeatStarted) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.Replay, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Repeat This Workout")
                }
            }

            items(grouped, key = { it.first().exerciseId }) { exSets ->
                val head = exSets.first()
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text(
                            text = head.exerciseName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(6.dp))
                        exSets.sortedBy { it.setOrder }.forEach { s ->
                            val label = if (s.setType == SetType.NORMAL) "Set ${s.setOrder}" else s.setType.label
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                                if (s.isPr) {
                                    PrBadge()
                                    Spacer(Modifier.width(6.dp))
                                }
                                Text(
                                    text = "${formatKg(s.weightKg)} × ${s.reps}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                IconButton(
                                    onClick = { editingSet = s },
                                    modifier = Modifier.padding(start = 4.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Edit,
                                        contentDescription = "Edit set",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm && w != null) {
        ConfirmDialog(
            title = "Delete Workout?",
            message = "Permanently remove \"${w.name}\" from your diary?",
            confirmText = "Delete",
            isDestructive = true,
            onConfirm = {
                showDeleteConfirm = false
                viewModel.deleteWorkout(w.id) { onBack() }
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }

    editingSet?.let { target ->
        var kgText by remember(target.id) { mutableStateOf(formatKgNumber(target.weightKg)) }
        var repsText by remember(target.id) { mutableStateOf(target.reps.toString()) }
        AlertDialog(
            onDismissRequest = { editingSet = null },
            title = { Text("Edit ${target.exerciseName} (Set ${target.setOrder})") },
            text = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = kgText,
                        onValueChange = { kgText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Weight (kg)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = repsText,
                        onValueChange = { repsText = it.filter { c -> c.isDigit() } },
                        label = { Text("Reps") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.updateSetValue(
                            target,
                            kgText.toDoubleOrNull() ?: 0.0,
                            repsText.toIntOrNull() ?: 0
                        )
                        editingSet = null
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editingSet = null }) { Text("Cancel") }
            }
        )
    }
}
