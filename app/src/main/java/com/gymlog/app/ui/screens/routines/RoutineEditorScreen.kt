package com.gymlog.app.ui.screens.routines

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gymlog.app.data.repository.RoutineExerciseInput
import com.gymlog.app.ui.screens.exercises.ExercisePickerSheet

private data class DraftRoutineExercise(
    val uid: Long,
    val exerciseId: Long,
    val name: String,
    val targetSets: String,
    val targetReps: String,
    val restSeconds: String,
    val notes: String = ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineEditorScreen(
    routineId: Long?,
    defaultRestSeconds: Int,
    viewModel: RoutinesViewModel,
    onBack: () -> Unit
) {
    val allExercises by viewModel.allExercises.collectAsStateWithLifecycle()
    var name by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var dayOfWeek by remember { mutableStateOf<Int?>(null) }
    var showPicker by remember { mutableStateOf(false) }
    var nextUid by remember { mutableStateOf(1L) }
    val draftItems = remember { mutableStateListOf<DraftRoutineExercise>() }

    LaunchedEffect(routineId) {
        if (routineId != null && routineId > 0L) {
            val routine = viewModel.getRoutineById(routineId)
            val details = viewModel.getRoutineExercisesOnce(routineId)
            if (routine != null) {
                name = routine.name
                notes = routine.notes
                dayOfWeek = routine.dayOfWeek
            }
            draftItems.clear()
            details.forEach { d ->
                draftItems.add(
                    DraftRoutineExercise(
                        uid = nextUid++,
                        exerciseId = d.exerciseId,
                        name = d.exerciseName,
                        targetSets = d.targetSets.toString(),
                        targetReps = d.targetReps,
                        restSeconds = d.restSeconds.toString(),
                        notes = d.notes
                    )
                )
            }
        }
    }

    val days = listOf(1 to "Mon", 2 to "Tue", 3 to "Wed", 4 to "Thu", 5 to "Fri", 6 to "Sat", 7 to "Sun")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (routineId == null || routineId == 0L) "New Routine" else "Edit Routine") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(
                        enabled = name.isNotBlank(),
                        onClick = {
                            val inputs = draftItems.map { item ->
                                RoutineExerciseInput(
                                    exerciseId = item.exerciseId,
                                    targetSets = item.targetSets.toIntOrNull()?.coerceIn(1, 20) ?: 3,
                                    targetReps = item.targetReps.ifBlank { "8-12" },
                                    restSeconds = item.restSeconds.toIntOrNull()?.coerceIn(15, 600) ?: defaultRestSeconds,
                                    notes = item.notes
                                )
                            }
                            viewModel.saveRoutine(
                                id = routineId,
                                name = name,
                                notes = notes,
                                dayOfWeek = dayOfWeek,
                                exercises = inputs
                            ) { onBack() }
                        }
                    ) {
                        Text("Save")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Routine name") },
                    placeholder = { Text("e.g. Upper Body A") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Description / notes (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Text(
                    text = "Scheduled Day (optional)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    itemsIndexed(days) { _, (dayNum, label) ->
                        FilterChip(
                            selected = dayOfWeek == dayNum,
                            onClick = { dayOfWeek = if (dayOfWeek == dayNum) null else dayNum },
                            label = { Text(label) }
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Exercises (${draftItems.size})",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            itemsIndexed(draftItems, key = { _, item -> item.uid }) { index, item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${index + 1}. ${item.name}",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                enabled = index > 0,
                                onClick = {
                                    val moved = draftItems.removeAt(index)
                                    draftItems.add(index - 1, moved)
                                }
                            ) {
                                Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move up")
                            }
                            IconButton(
                                enabled = index < draftItems.lastIndex,
                                onClick = {
                                    val moved = draftItems.removeAt(index)
                                    draftItems.add(index + 1, moved)
                                }
                            ) {
                                Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move down")
                            }
                            IconButton(onClick = { draftItems.removeAt(index) }) {
                                Icon(
                                    Icons.Rounded.Delete,
                                    contentDescription = "Remove",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = item.targetSets,
                                onValueChange = { v ->
                                    draftItems[index] = item.copy(targetSets = v.filter { it.isDigit() }.take(2))
                                },
                                label = { Text("Sets") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = item.targetReps,
                                onValueChange = { v ->
                                    draftItems[index] = item.copy(targetReps = v.take(8))
                                },
                                label = { Text("Reps") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = item.restSeconds,
                                onValueChange = { v ->
                                    draftItems[index] = item.copy(restSeconds = v.filter { it.isDigit() }.take(3))
                                },
                                label = { Text("Rest (s)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = { showPicker = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Add Exercise")
                }
            }
            item {
                Button(
                    onClick = {
                        val inputs = draftItems.map { item ->
                            RoutineExerciseInput(
                                exerciseId = item.exerciseId,
                                targetSets = item.targetSets.toIntOrNull()?.coerceIn(1, 20) ?: 3,
                                targetReps = item.targetReps.ifBlank { "8-12" },
                                restSeconds = item.restSeconds.toIntOrNull()?.coerceIn(15, 600) ?: defaultRestSeconds,
                                notes = item.notes
                            )
                        }
                        viewModel.saveRoutine(routineId, name, notes, dayOfWeek, inputs) { onBack() }
                    },
                    enabled = name.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save Routine")
                }
            }
            item { Spacer(Modifier.height(32.dp)) }
        }
    }

    if (showPicker) {
        ExercisePickerSheet(
            title = "Add Exercise",
            exercises = allExercises,
            onPick = { ex ->
                draftItems.add(
                    DraftRoutineExercise(
                        uid = nextUid++,
                        exerciseId = ex.id,
                        name = ex.name,
                        targetSets = "3",
                        targetReps = "8-12",
                        restSeconds = defaultRestSeconds.toString()
                    )
                )
                showPicker = false
            },
            onDismiss = { showPicker = false },
            onCreateCustom = { n, m, e, ins ->
                viewModel.createCustomExercise(n, m, e, ins)
            }
        )
    }
}
