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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.Goal
import com.example.data.Priority
import com.example.data.toNumberFormatMode
import com.example.data.toPriority
import com.example.domain.CurrencyFormatter
import com.example.domain.DateUtils
import com.example.domain.GoalMetrics
import com.example.domain.PaceStatus
import com.example.ui.AppUiState
import com.example.ui.components.AnimatedProgressBar
import com.example.ui.components.CapCard
import com.example.ui.components.DatePickerField
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.MetricPill
import com.example.ui.components.PaceStatusBadge
import com.example.ui.components.PriorityBadge
import com.example.ui.theme.LocalSemanticColors
import com.example.ui.theme.MonoFontFamily
import kotlin.math.roundToInt

private enum class GoalFilter(val label: String) {
    ALL("Tous"),
    ACTIVE("En cours"),
    REACHED("Atteints"),
    NO_DEADLINE("Sans échéance")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GoalsScreen(
    uiState: AppUiState,
    openEditorSignal: Boolean,
    onEditorOpened: () -> Unit,
    onSaveGoal: (Goal) -> Unit,
    onSetPrimary: (Long) -> Unit,
    onDeleteGoal: (Long) -> Unit
) {
    val currency = uiState.profile.currencyCode
    val fmt = uiState.profile.numberFormat.toNumberFormatMode()
    var filter by remember { mutableStateOf(GoalFilter.ALL) }
    var editingGoal by remember { mutableStateOf<Goal?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var goalPendingDelete by remember { mutableStateOf<Goal?>(null) }

    if (openEditorSignal) {
        editingGoal = null
        showEditor = true
        onEditorOpened()
    }

    val filtered = remember(uiState.goalMetrics, filter) {
        when (filter) {
            GoalFilter.ALL -> uiState.goalMetrics
            GoalFilter.ACTIVE -> uiState.goalMetrics.filter { it.paceStatus != PaceStatus.REACHED }
            GoalFilter.REACHED -> uiState.goalMetrics.filter { it.paceStatus == PaceStatus.REACHED }
            GoalFilter.NO_DEADLINE -> uiState.goalMetrics.filter { it.goal.deadlineEpochDay == null }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Objectifs",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${uiState.goals.size} objectif${if (uiState.goals.size > 1) "s" else ""} • ${uiState.summary.reachedGoalsCount} atteint${if (uiState.summary.reachedGoalsCount > 1) "s" else ""}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = {
                        editingGoal = null
                        showEditor = true
                    },
                    modifier = Modifier.testTag("add_goal_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Nouveau")
                }
            }
        }

        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                GoalFilter.entries.forEach { f ->
                    FilterChip(
                        selected = filter == f,
                        onClick = { filter = f },
                        label = { Text(f.label) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Rounded.Flag,
                    title = "Aucun objectif ici",
                    subtitle = "Ajoutez un objectif avec ou sans date limite pour suivre votre progression et vos rythmes d'épargne.",
                    actionLabel = "Ajouter un objectif",
                    onAction = {
                        editingGoal = null
                        showEditor = true
                    }
                )
            }
        } else {
            items(filtered, key = { it.goal.id }) { metrics ->
                GoalMetricCard(
                    metrics = metrics,
                    currency = currency,
                    formatMode = fmt,
                    onSetPrimary = { onSetPrimary(metrics.goal.id) },
                    onEdit = {
                        editingGoal = metrics.goal
                        showEditor = true
                    },
                    onDelete = { goalPendingDelete = metrics.goal }
                )
            }
        }
    }

    if (showEditor) {
        GoalEditorDialog(
            existing = editingGoal,
            currency = currency,
            todayEpochDay = uiState.todayEpochDay,
            onDismiss = { showEditor = false },
            onSave = { goal ->
                onSaveGoal(goal)
                showEditor = false
            }
        )
    }

    goalPendingDelete?.let { g ->
        AlertDialog(
            onDismissRequest = { goalPendingDelete = null },
            title = { Text("Supprimer l'objectif ?") },
            text = { Text("« ${g.title} » sera supprimé. Les versements et tâches liés seront conservés sans objectif associé.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteGoal(g.id)
                        goalPendingDelete = null
                    }
                ) {
                    Text("Supprimer", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { goalPendingDelete = null }) {
                    Text("Annuler")
                }
            }
        )
    }
}

@Composable
private fun GoalMetricCard(
    metrics: GoalMetrics,
    currency: String,
    formatMode: com.example.data.NumberFormatMode,
    onSetPrimary: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val semantic = LocalSemanticColors.current
    val goal = metrics.goal

    CapCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PaceStatusBadge(status = metrics.paceStatus)
                    PriorityBadge(priority = goal.priority.toPriority())
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = goal.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = buildString {
                        append(goal.category)
                        append(" • ")
                        append(goal.deadlineEpochDay?.let { "Échéance : ${DateUtils.formatFull(it)}" } ?: "Sans date limite")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onSetPrimary,
                modifier = Modifier.testTag("goal_star_${goal.id}")
            ) {
                Icon(
                    imageVector = if (goal.isPrimary) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                    contentDescription = if (goal.isPrimary) "Objectif principal" else "Définir comme principal",
                    tint = if (goal.isPrimary) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        AnimatedProgressBar(
            progress = metrics.progressFraction,
            fillColor = when (metrics.paceStatus) {
                PaceStatus.BEHIND, PaceStatus.OVERDUE -> semantic.danger
                PaceStatus.REACHED, PaceStatus.AHEAD -> semantic.success
                else -> MaterialTheme.colorScheme.primary
            }
        )

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${CurrencyFormatter.formatAmount(metrics.savedAmount, currency, formatMode)} / ${CurrencyFormatter.formatAmount(goal.targetAmount, currency, formatMode)}",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${(metrics.progressFraction * 100f).roundToInt()} %",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(Modifier.height(10.dp))
        if (metrics.remainingAmount <= 0.0) {
            Text(
                text = "Objectif atteint ! Félicitations, aucune épargne supplémentaire requise.",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = semantic.success
            )
        } else {
            if (metrics.requiredPerDay != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricPill("Req. / jour", CurrencyFormatter.formatCompact(metrics.requiredPerDay, currency, formatMode), Modifier.weight(1f))
                    MetricPill("Req. / sem.", CurrencyFormatter.formatCompact(metrics.requiredPerWeek ?: 0.0, currency, formatMode), Modifier.weight(1f))
                    MetricPill("Req. / mois", CurrencyFormatter.formatCompact(metrics.requiredPerMonth ?: 0.0, currency, formatMode), Modifier.weight(1f))
                }
                Spacer(Modifier.height(6.dp))
            }
            Text(
                text = if (metrics.projectedDaysToGoal != null) {
                    "Reste ${CurrencyFormatter.formatAmount(metrics.remainingAmount, currency, formatMode)} • Au rythme observé (${CurrencyFormatter.formatAmount(metrics.observedPerDay, currency, formatMode)}/j), atteint dans ${DateUtils.formatDurationFr(metrics.projectedDaysToGoal.toDouble())} (${metrics.projectedCompletionEpochDay?.let(DateUtils::formatFull) ?: "—"})"
                } else {
                    "Reste ${CurrencyFormatter.formatAmount(metrics.remainingAmount, currency, formatMode)} • Enregistrez un versement lié pour calculer la date de fin projetée."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (goal.note.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = goal.note,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            IconButton(onClick = onEdit, modifier = Modifier.testTag("goal_edit_${goal.id}")) {
                Icon(Icons.Rounded.Edit, contentDescription = "Modifier l'objectif", tint = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = onDelete, modifier = Modifier.testTag("goal_delete_${goal.id}")) {
                Icon(Icons.Rounded.Delete, contentDescription = "Supprimer l'objectif", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GoalEditorDialog(
    existing: Goal?,
    currency: String,
    todayEpochDay: Long,
    onDismiss: () -> Unit,
    onSave: (Goal) -> Unit
) {
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var targetText by remember { mutableStateOf(existing?.targetAmount?.toLong()?.toString() ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: "Équipement") }
    var note by remember { mutableStateOf(existing?.note ?: "") }
    var priority by remember { mutableStateOf(existing?.priority?.toPriority() ?: Priority.MOYENNE) }
    var startDay by remember { mutableStateOf(existing?.startEpochDay ?: todayEpochDay) }
    var hasDeadline by remember { mutableStateOf(existing?.deadlineEpochDay != null) }
    var deadlineDay by remember { mutableStateOf(existing?.deadlineEpochDay ?: (todayEpochDay + 120L)) }
    var isPrimary by remember { mutableStateOf(existing?.isPrimary ?: false) }

    val parsedTarget = targetText.replace(',', '.').toDoubleOrNull() ?: 0.0
    val isValid = title.isNotBlank() && parsedTarget > 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Nouvel objectif" else "Modifier l'objectif") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Titre *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("goal_title_input")
                )
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { t -> targetText = t.filter { it.isDigit() || it == '.' || it == ',' } },
                    label = { Text("Montant cible *") },
                    suffix = { Text(currency) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("goal_amount_input")
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Catégorie") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Priorité", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Priority.entries.forEach { p ->
                        FilterChip(
                            selected = priority == p,
                            onClick = { priority = p },
                            label = { Text(p.label) }
                        )
                    }
                }
                DatePickerField(
                    label = "Date de début",
                    epochDay = startDay,
                    onDateSelected = { startDay = it }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Définir une date limite", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = hasDeadline, onCheckedChange = { hasDeadline = it })
                }
                if (hasDeadline) {
                    DatePickerField(
                        label = "Date limite",
                        epochDay = deadlineDay,
                        onDateSelected = { deadlineDay = it }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Objectif principal", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = isPrimary, onCheckedChange = { isPrimary = it })
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (optionnel)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = isValid,
                onClick = {
                    onSave(
                        Goal(
                            id = existing?.id ?: 0L,
                            title = title.trim(),
                            targetAmount = parsedTarget,
                            startEpochDay = startDay,
                            deadlineEpochDay = if (hasDeadline) deadlineDay else null,
                            priority = priority.name,
                            category = category.trim().ifEmpty { "Personnel" },
                            note = note.trim(),
                            isPrimary = isPrimary,
                            createdAt = existing?.createdAt ?: System.currentTimeMillis()
                        )
                    )
                },
                modifier = Modifier.testTag("goal_save_button")
            ) {
                Text("Enregistrer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}
