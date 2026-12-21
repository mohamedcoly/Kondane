package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.Goal
import com.example.data.Priority
import com.example.data.TaskItem
import com.example.data.TaskStatus
import com.example.data.toPriority
import com.example.data.toTaskStatus
import com.example.domain.DateUtils
import com.example.ui.AppUiState
import com.example.ui.components.CapCard
import com.example.ui.components.DatePickerField
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.PriorityBadge
import com.example.ui.theme.LocalSemanticColors

private enum class TaskViewFilter(val label: String) {
    ALL("Toutes"),
    TODAY("Aujourd'hui"),
    OVERDUE("En retard"),
    DONE("Terminées")
}

private enum class TaskSort(val label: String) {
    DUE_DATE("Échéance"),
    PRIORITY("Priorité")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TasksScreen(
    uiState: AppUiState,
    openEditorSignal: Boolean,
    onEditorOpened: () -> Unit,
    onSaveTask: (TaskItem) -> Unit,
    onCycleStatus: (TaskItem) -> Unit,
    onDeleteTask: (Long) -> Unit
) {
    val goalsById = remember(uiState.goals) { uiState.goals.associateBy { it.id } }
    var filter by remember { mutableStateOf(TaskViewFilter.ALL) }
    var sort by remember { mutableStateOf(TaskSort.DUE_DATE) }
    var showEditor by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskItem?>(null) }

    if (openEditorSignal) {
        editingTask = null
        showEditor = true
        onEditorOpened()
    }

    val filteredSorted = remember(uiState.tasks, filter, sort, uiState.todayEpochDay) {
        val base = when (filter) {
            TaskViewFilter.ALL -> uiState.tasks
            TaskViewFilter.TODAY -> uiState.tasks.filter {
                it.status.toTaskStatus() != TaskStatus.TERMINE && it.dueEpochDay == uiState.todayEpochDay
            }
            TaskViewFilter.OVERDUE -> uiState.tasks.filter {
                it.status.toTaskStatus() != TaskStatus.TERMINE &&
                    it.dueEpochDay != null && it.dueEpochDay < uiState.todayEpochDay
            }
            TaskViewFilter.DONE -> uiState.tasks.filter { it.status.toTaskStatus() == TaskStatus.TERMINE }
        }
        when (sort) {
            TaskSort.DUE_DATE -> base.sortedWith(
                compareBy<TaskItem> { it.status.toTaskStatus() == TaskStatus.TERMINE }
                    .thenBy { it.dueEpochDay ?: Long.MAX_VALUE }
                    .thenBy { it.priority.toPriority().sortOrder }
            )
            TaskSort.PRIORITY -> base.sortedWith(
                compareBy<TaskItem> { it.status.toTaskStatus() == TaskStatus.TERMINE }
                    .thenBy { it.priority.toPriority().sortOrder }
                    .thenBy { it.dueEpochDay ?: Long.MAX_VALUE }
            )
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Tâches",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${uiState.tasks.count { it.status.toTaskStatus() != TaskStatus.TERMINE }} à réaliser",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = {
                        editingTask = null
                        showEditor = true
                    },
                    modifier = Modifier.testTag("add_task_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Ajouter")
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FlowRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TaskViewFilter.entries.forEach { f ->
                        FilterChip(
                            selected = filter == f,
                            onClick = { filter = f },
                            label = { Text(f.label) }
                        )
                    }
                }
                TextButton(
                    onClick = {
                        sort = if (sort == TaskSort.DUE_DATE) TaskSort.PRIORITY else TaskSort.DUE_DATE
                    }
                ) {
                    Icon(Icons.Rounded.SwapVert, contentDescription = "Trier", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(2.dp))
                    Text(sort.label)
                }
            }
        }

        if (filteredSorted.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Rounded.TaskAlt,
                    title = "Aucune tâche dans cette vue",
                    subtitle = "Créez des actions concrètes liées à vos objectifs ou indépendantes pour garder le rythme.",
                    actionLabel = "Ajouter une tâche",
                    onAction = {
                        editingTask = null
                        showEditor = true
                    }
                )
            }
        } else {
            items(filteredSorted, key = { it.id }) { task ->
                val status = task.status.toTaskStatus()
                val isOverdue = status != TaskStatus.TERMINE &&
                    task.dueEpochDay != null && task.dueEpochDay < uiState.todayEpochDay
                val goalTitle = task.goalId?.let { goalsById[it]?.title }
                val semantic = LocalSemanticColors.current

                CapCard(contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        IconButton(
                            onClick = { onCycleStatus(task) },
                            modifier = Modifier.testTag("task_cycle_${task.id}")
                        ) {
                            Icon(
                                imageVector = when (status) {
                                    TaskStatus.A_FAIRE -> Icons.Rounded.RadioButtonUnchecked
                                    TaskStatus.EN_COURS -> Icons.Rounded.PendingActions
                                    TaskStatus.TERMINE -> Icons.Rounded.CheckCircle
                                },
                                contentDescription = "Statut : ${status.label}. Appuyer pour changer.",
                                tint = when (status) {
                                    TaskStatus.TERMINE -> semantic.success
                                    TaskStatus.EN_COURS -> MaterialTheme.colorScheme.secondary
                                    TaskStatus.A_FAIRE -> if (isOverdue) semantic.danger else MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(top = 6.dp)
                        ) {
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    textDecoration = if (status == TaskStatus.TERMINE) TextDecoration.LineThrough else TextDecoration.None
                                ),
                                color = if (status == TaskStatus.TERMINE) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                PriorityBadge(priority = task.priority.toPriority())
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isOverdue) semantic.dangerContainer else MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = task.dueEpochDay?.let {
                                            if (isOverdue) "En retard • ${DateUtils.formatShort(it)}"
                                            else if (it == uiState.todayEpochDay) "Aujourd'hui"
                                            else DateUtils.formatShort(it)
                                        } ?: "Sans date",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isOverdue) semantic.onDangerContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                if (goalTitle != null) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = goalTitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                            if (task.note.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = task.note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row {
                            IconButton(onClick = {
                                editingTask = task
                                showEditor = true
                            }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Modifier la tâche", tint = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { onDeleteTask(task.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Supprimer la tâche", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        TaskEditorDialog(
            existing = editingTask,
            goals = uiState.goals,
            todayEpochDay = uiState.todayEpochDay,
            onDismiss = { showEditor = false },
            onSave = {
                onSaveTask(it)
                showEditor = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TaskEditorDialog(
    existing: TaskItem?,
    goals: List<Goal>,
    todayEpochDay: Long,
    onDismiss: () -> Unit,
    onSave: (TaskItem) -> Unit
) {
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var hasDue by remember { mutableStateOf(existing?.dueEpochDay != null || existing == null) }
    var dueDay by remember { mutableStateOf(existing?.dueEpochDay ?: todayEpochDay) }
    var priority by remember { mutableStateOf(existing?.priority?.toPriority() ?: Priority.MOYENNE) }
    var status by remember { mutableStateOf(existing?.status?.toTaskStatus() ?: TaskStatus.A_FAIRE) }
    var selectedGoalId by remember { mutableStateOf(existing?.goalId) }
    var note by remember { mutableStateOf(existing?.note ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Nouvelle tâche" else "Modifier la tâche") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Intitulé *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("task_title_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Définir une échéance", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = hasDue, onCheckedChange = { hasDue = it })
                }
                if (hasDue) {
                    DatePickerField(label = "Date d'échéance", epochDay = dueDay, onDateSelected = { dueDay = it })
                }
                Text("Priorité", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Priority.entries.forEach { p ->
                        FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(p.label) })
                    }
                }
                Text("Statut", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TaskStatus.entries.forEach { s ->
                        FilterChip(selected = status == s, onClick = { status = s }, label = { Text(s.label) })
                    }
                }
                if (goals.isNotEmpty()) {
                    Text("Objectif lié", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedGoalId == null,
                            onClick = { selectedGoalId = null },
                            label = { Text("Indépendante") }
                        )
                        goals.forEach { g ->
                            FilterChip(
                                selected = selectedGoalId == g.id,
                                onClick = { selectedGoalId = g.id },
                                label = { Text(g.title, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (optionnel)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = title.isNotBlank(),
                onClick = {
                    onSave(
                        TaskItem(
                            id = existing?.id ?: 0L,
                            goalId = selectedGoalId,
                            title = title.trim(),
                            dueEpochDay = if (hasDue) dueDay else null,
                            priority = priority.name,
                            status = status.name,
                            note = note.trim(),
                            createdAt = existing?.createdAt ?: System.currentTimeMillis()
                        )
                    )
                },
                modifier = Modifier.testTag("task_save_button")
            ) {
                Text("Enregistrer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}
