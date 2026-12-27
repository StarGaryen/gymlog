package com.gymlog.app.ui.screens.active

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gymlog.app.data.local.SetType
import com.gymlog.app.data.local.WorkoutSetEntity
import com.gymlog.app.data.local.WorkoutSetWithExercise
import com.gymlog.app.data.repository.FinishWorkoutResult
import com.gymlog.app.timer.RestTimerManager
import com.gymlog.app.ui.components.ConfirmDialog
import com.gymlog.app.ui.components.RestTimerBar
import com.gymlog.app.ui.components.SetTypeBadge
import com.gymlog.app.ui.components.StatTile
import com.gymlog.app.ui.screens.exercises.ExercisePickerSheet
import com.gymlog.app.util.formatDuration
import com.gymlog.app.util.formatKgNumber
import com.gymlog.app.util.formatRestShort
import com.gymlog.app.util.formatVolumeKg
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveWorkoutScreen(
    viewModel: ActiveWorkoutViewModel,
    autoStartRestTimer: Boolean,
    keepScreenAwake: Boolean,
    onKeepScreenAwakeChanged: (Boolean) -> Unit,
    onOpenExerciseDetail: (Long) -> Unit,
    onExit: () -> Unit
) {
    val context = LocalContext.current
    val workout by viewModel.workout.collectAsStateWithLifecycle()
    val groups by viewModel.groups.collectAsStateWithLifecycle()
    val allExercises by viewModel.allExercises.collectAsStateWithLifecycle()
    val restTimer by RestTimerManager.state.collectAsStateWithLifecycle()

    var elapsedSeconds by remember { mutableLongStateOf(0L) }
    var showAddExercise by remember { mutableStateOf(false) }
    var swapTargetExerciseId by remember { mutableStateOf<Long?>(null) }
    var showDiscardDialog by remember { mutableStateOf(false) }
    var showFinishConfirm by remember { mutableStateOf(false) }
    var summaryResult by remember { mutableStateOf<FinishWorkoutResult?>(null) }

    DisposableEffect(keepScreenAwake) {
        if (keepScreenAwake) onKeepScreenAwakeChanged(true)
        onDispose { onKeepScreenAwakeChanged(false) }
    }

    LaunchedEffect(workout?.startedAt) {
        val start = workout?.startedAt ?: return@LaunchedEffect
        while (true) {
            elapsedSeconds = ((System.currentTimeMillis() - start) / 1000L).coerceAtLeast(0L)
            delay(1000L)
        }
    }

    val totalCompleted = groups.sumOf { g -> g.sets.count { it.isCompleted } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = workout?.name ?: "Workout",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = formatDuration(elapsedSeconds),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "· $totalCompleted sets done",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onExit) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Minimize")
                    }
                },
                actions = {
                    Button(
                        onClick = { showFinishConfirm = true },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text("Finish")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 12.dp,
                    end = 12.dp,
                    top = 8.dp,
                    bottom = if (restTimer.isRunning) 110.dp else 40.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(groups, key = { it.exerciseId }) { group ->
                    ActiveExerciseCard(
                        group = group,
                        onUpdateSet = { set, weight, reps, completed, setType ->
                            val justChecked = !set.isCompleted && completed
                            viewModel.updateSet(set, weight, reps, completed, setType)
                            if (justChecked && autoStartRestTimer) {
                                RestTimerManager.start(context, group.restSeconds, group.exerciseName)
                            }
                        },
                        onAddSet = { viewModel.addSet(group.exerciseId) },
                        onDeleteSet = { setId -> viewModel.deleteSet(setId) },
                        onStartRest = {
                            RestTimerManager.start(context, group.restSeconds, group.exerciseName)
                        },
                        onSwapExercise = { swapTargetExerciseId = group.exerciseId },
                        onOpenInfo = { onOpenExerciseDetail(group.exerciseId) },
                        onRemoveExercise = { viewModel.removeExercise(group.exerciseId) }
                    )
                }

                item {
                    OutlinedButton(
                        onClick = { showAddExercise = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Add Exercise")
                    }
                }

                item {
                    TextButton(
                        onClick = { showDiscardDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Discard Workout", color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            if (restTimer.isRunning || restTimer.remainingSeconds > 0) {
                RestTimerBar(
                    timer = restTimer,
                    onSubtract15 = { RestTimerManager.adjust(context, -15) },
                    onAdd15 = { RestTimerManager.adjust(context, 15) },
                    onSkip = { RestTimerManager.stop(context) },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }
        }
    }

    if (showAddExercise) {
        ExercisePickerSheet(
            title = "Add Exercise",
            exercises = allExercises,
            onPick = { ex ->
                viewModel.addExercise(ex.id)
                showAddExercise = false
            },
            onDismiss = { showAddExercise = false },
            onCreateCustom = { n, m, e, ins -> viewModel.createCustomExercise(n, m, e, ins) }
        )
    }

    swapTargetExerciseId?.let { oldId ->
        ExercisePickerSheet(
            title = "Swap Exercise",
            exercises = allExercises,
            onPick = { ex ->
                viewModel.swapExercise(oldId, ex.id)
                swapTargetExerciseId = null
            },
            onDismiss = { swapTargetExerciseId = null },
            onCreateCustom = { n, m, e, ins -> viewModel.createCustomExercise(n, m, e, ins) }
        )
    }

    if (showFinishConfirm) {
        ConfirmDialog(
            title = "Finish Workout?",
            message = if (totalCompleted > 0) {
                "Save $totalCompleted completed sets to your diary? Unchecked sets will be removed."
            } else {
                "No sets are checked off yet. Save anyway?"
            },
            confirmText = "Finish",
            onConfirm = {
                showFinishConfirm = false
                RestTimerManager.stop(context)
                viewModel.finishWorkout { result ->
                    summaryResult = result
                }
            },
            onDismiss = { showFinishConfirm = false }
        )
    }

    if (showDiscardDialog) {
        ConfirmDialog(
            title = "Discard Workout?",
            message = "This will permanently delete this in-progress session.",
            confirmText = "Discard",
            isDestructive = true,
            onConfirm = {
                showDiscardDialog = false
                RestTimerManager.stop(context)
                viewModel.discardWorkout { onExit() }
            },
            onDismiss = { showDiscardDialog = false }
        )
    }

    summaryResult?.let { result ->
        WorkoutSummaryDialog(
            result = result,
            onDone = {
                summaryResult = null
                onExit()
            }
        )
    }
}

@Composable
private fun ActiveExerciseCard(
    group: ExerciseGroupInWorkout,
    onUpdateSet: (WorkoutSetWithExercise, Double, Int, Boolean, SetType) -> Unit,
    onAddSet: () -> Unit,
    onDeleteSet: (Long) -> Unit,
    onStartRest: () -> Unit,
    onSwapExercise: () -> Unit,
    onOpenInfo: () -> Unit,
    onRemoveExercise: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = group.exerciseName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${group.primaryMuscle.label} · ${group.equipment.label} · Rest ${formatRestShort(group.restSeconds)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onStartRest, modifier = Modifier.size(36.dp)) {
                    Icon(
                        Icons.Rounded.Timer,
                        contentDescription = "Start rest timer",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Box {
                    IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Rounded.MoreVert, contentDescription = "Exercise options")
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Exercise Info") },
                            leadingIcon = { Icon(Icons.Rounded.Info, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onOpenInfo()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Swap Exercise") },
                            leadingIcon = { Icon(Icons.Rounded.SwapHoriz, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onSwapExercise()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Remove Exercise", color = MaterialTheme.colorScheme.error) },
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.Delete,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onRemoveExercise()
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Column headers
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "SET",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(34.dp),
                    textAlign = TextAlign.Center
                )
                Text(
                    "PREV",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1.1f),
                    textAlign = TextAlign.Center
                )
                Text(
                    "KG",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "REPS",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(0.9f),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.width(6.dp))
                Box(modifier = Modifier.width(36.dp), contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Rounded.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(Modifier.width(24.dp))
            }

            group.sets.forEachIndexed { idx, set ->
                val prev = group.previousSets.getOrNull(idx)
                ActiveSetRow(
                    set = set,
                    prevSet = prev,
                    onUpdate = { w, r, c, t -> onUpdateSet(set, w, r, c, t) },
                    onDelete = { onDeleteSet(set.id) }
                )
                Spacer(Modifier.height(4.dp))
            }

            Spacer(Modifier.height(4.dp))
            TextButton(
                onClick = onAddSet,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Add Set")
            }
        }
    }
}

@Composable
private fun ActiveSetRow(
    set: WorkoutSetWithExercise,
    prevSet: WorkoutSetEntity?,
    onUpdate: (Double, Int, Boolean, SetType) -> Unit,
    onDelete: () -> Unit
) {
    var weightText by remember(set.id, set.exerciseId) { mutableStateOf(formatKgNumber(set.weightKg)) }
    var repsText by remember(set.id, set.exerciseId) {
        mutableStateOf(if (set.reps > 0) set.reps.toString() else "")
    }

    val rowBg = if (set.isCompleted) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    } else {
        MaterialTheme.colorScheme.surface
    }

    val prevText = if (prevSet != null && (prevSet.weightKg > 0 || prevSet.reps > 0)) {
        "${formatKgNumber(prevSet.weightKg).ifEmpty { "0" }}×${prevSet.reps}"
    } else "—"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(rowBg)
            .padding(horizontal = 2.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SetTypeBadge(
            setNumber = set.setOrder,
            setType = set.setType,
            onClick = {
                val nextType = when (set.setType) {
                    SetType.NORMAL -> SetType.WARMUP
                    SetType.WARMUP -> SetType.DROP
                    SetType.DROP -> SetType.FAILURE
                    SetType.FAILURE -> SetType.NORMAL
                }
                onUpdate(
                    weightText.toDoubleOrNull() ?: 0.0,
                    repsText.toIntOrNull() ?: 0,
                    set.isCompleted,
                    nextType
                )
            }
        )

        Text(
            text = prevText,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .weight(1.1f)
                .clickable(enabled = prevSet != null) {
                    if (prevSet != null) {
                        weightText = formatKgNumber(prevSet.weightKg)
                        repsText = if (prevSet.reps > 0) prevSet.reps.toString() else ""
                        onUpdate(prevSet.weightKg, prevSet.reps, set.isCompleted, set.setType)
                    }
                }
                .padding(vertical = 6.dp)
        )

        CompactNumberField(
            value = weightText,
            placeholder = "0",
            isDecimal = true,
            onValueChange = { raw ->
                val cleaned = raw.filter { it.isDigit() || it == '.' }.take(6)
                weightText = cleaned
                onUpdate(cleaned.toDoubleOrNull() ?: 0.0, repsText.toIntOrNull() ?: 0, set.isCompleted, set.setType)
            },
            modifier = Modifier.weight(1f)
        )

        Spacer(Modifier.width(6.dp))

        CompactNumberField(
            value = repsText,
            placeholder = "0",
            isDecimal = false,
            onValueChange = { raw ->
                val cleaned = raw.filter { it.isDigit() }.take(4)
                repsText = cleaned
                onUpdate(weightText.toDoubleOrNull() ?: 0.0, cleaned.toIntOrNull() ?: 0, set.isCompleted, set.setType)
            },
            modifier = Modifier.weight(0.9f)
        )

        Spacer(Modifier.width(6.dp))

        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    if (set.isCompleted) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceVariant
                )
                .clickable {
                    onUpdate(
                        weightText.toDoubleOrNull() ?: 0.0,
                        repsText.toIntOrNull() ?: 0,
                        !set.isCompleted,
                        set.setType
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Complete set",
                tint = if (set.isCompleted) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }

        IconButton(
            onClick = onDelete,
            modifier = Modifier.size(24.dp)
        ) {
            Icon(
                Icons.Rounded.Delete,
                contentDescription = "Delete set",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun CompactNumberField(
    value: String,
    placeholder: String,
    isDecimal: Boolean,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(36.dp),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions = KeyboardOptions(
                    keyboardType = if (isDecimal) KeyboardType.Decimal else KeyboardType.Number
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
            )
        }
    }
}

@Composable
private fun WorkoutSummaryDialog(
    result: FinishWorkoutResult,
    onDone: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDone,
        icon = {
            Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = null,
                tint = if (result.prCount > 0) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
        },
        title = { Text("Workout Complete!") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatTile(
                        label = "Duration",
                        value = formatDuration(result.durationSeconds),
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = "Sets",
                        value = result.completedSets.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = "Volume",
                        value = formatVolumeKg(result.totalVolumeKg),
                        valueColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (result.prCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "${result.prCount} New Personal Record${if (result.prCount > 1) "s" else ""}!",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.tertiary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = result.prExercises.joinToString(", "),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDone) { Text("Done") }
        }
    )
}
