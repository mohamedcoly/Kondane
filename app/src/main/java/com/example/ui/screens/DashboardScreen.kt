package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.SavingFrequency
import com.example.data.TaskStatus
import com.example.data.ThemeMode
import com.example.data.toNumberFormatMode
import com.example.data.toSavingFrequency
import com.example.data.toTaskStatus
import com.example.data.toUserStatus
import com.example.domain.CurrencyFormatter
import com.example.domain.DateUtils
import com.example.domain.PaceStatus
import com.example.domain.SavingsCalculator
import com.example.ui.AppTab
import com.example.ui.AppUiState
import com.example.ui.components.AlertBanner
import com.example.ui.components.AnimatedProgressBar
import com.example.ui.components.CapCard
import com.example.ui.components.CumulativeSavingsChart
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.MetricPill
import com.example.ui.components.PaceStatusBadge
import com.example.ui.theme.LocalSemanticColors
import com.example.ui.theme.MonoFontFamily
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    uiState: AppUiState,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onNavigateTab: (AppTab) -> Unit,
    onQuickAddDeposit: () -> Unit,
    onQuickAddGoal: () -> Unit,
    onQuickAddTask: () -> Unit
) {
    val profile = uiState.profile
    val currency = profile.currencyCode
    val fmt = profile.numberFormat.toNumberFormatMode()
    val summary = uiState.summary
    val primary = summary.primaryGoalMetrics
    val semantic = LocalSemanticColors.current

    val overdueTasksCount = remember(uiState.tasks, uiState.todayEpochDay) {
        uiState.tasks.count {
            it.status.toTaskStatus() != TaskStatus.TERMINE &&
                it.dueEpochDay != null && it.dueEpochDay < uiState.todayEpochDay
        }
    }
    val todayTasksCount = remember(uiState.tasks, uiState.todayEpochDay) {
        uiState.tasks.count {
            it.status.toTaskStatus() != TaskStatus.TERMINE &&
                it.dueEpochDay == uiState.todayEpochDay
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (profile.displayName.isNotBlank()) "Bonjour, ${profile.displayName}" else "Tableau de bord",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${profile.status.toUserStatus().label} • ${profile.savingFrequency.toSavingFrequency().label}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onToggleTheme,
                    modifier = Modifier.testTag("theme_toggle_button")
                ) {
                    Icon(
                        imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = if (isDarkTheme) "Passer au mode clair" else "Passer au mode sombre",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }

        // Hero emerald gradient card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                color = Color.Transparent,
                shadowElevation = 2.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(semantic.heroStart, semantic.heroEnd)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Total épargné",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color.White.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = "${(summary.globalProgressFraction * 100f).roundToInt()} %",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color(0xFFF5B041),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = CurrencyFormatter.formatAmount(summary.totalSaved, currency, fmt),
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        AnimatedProgressBar(
                            progress = summary.globalProgressFraction,
                            trackColor = Color.White.copy(alpha = 0.2f),
                            fillColor = Color(0xFFF5B041),
                            heightDp = 10
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Restant global",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.72f)
                                )
                                Text(
                                    text = CurrencyFormatter.formatAmount(summary.totalRemaining, currency, fmt),
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                                    color = Color.White
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Cible totale",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.72f)
                                )
                                Text(
                                    text = CurrencyFormatter.formatAmount(summary.totalTarget, currency, fmt),
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                                    color = Color.White
                                )
                            }
                        }

                        if (summary.globalProjectedCompletionDay != null && summary.totalRemaining > 0.0) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.12f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Au rythme réel (${CurrencyFormatter.formatAmount(summary.globalObservedPerDay, currency, fmt)}/j), objectif global atteint dans ${DateUtils.formatDurationFr(summary.globalProjectedDays?.toDouble() ?: 0.0)} (${DateUtils.formatFull(summary.globalProjectedCompletionDay)}).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.92f),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Alert banner if any goal behind or overdue tasks
        if (summary.behindGoalsCount > 0 || overdueTasksCount > 0) {
            item {
                val msg = buildString {
                    if (summary.behindGoalsCount > 0) {
                        append("${summary.behindGoalsCount} objectif${if (summary.behindGoalsCount > 1) "s" else ""} en retard sur le rythme requis")
                    }
                    if (summary.behindGoalsCount > 0 && overdueTasksCount > 0) append(" • ")
                    if (overdueTasksCount > 0) {
                        append("$overdueTasksCount tâche${if (overdueTasksCount > 1) "s" else ""} en retard")
                    }
                }
                AlertBanner(message = msg, isDanger = true)
            }
        }

        // Quick action pills
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = onQuickAddDeposit,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_add_deposit_btn"),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Versement", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                FilledTonalButton(
                    onClick = onQuickAddGoal,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_add_goal_btn"),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                ) {
                    Icon(Icons.Rounded.Flag, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Objectif", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                FilledTonalButton(
                    onClick = onQuickAddTask,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_add_task_btn"),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                ) {
                    Icon(Icons.Rounded.TaskAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Tâche", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        // Primary Goal Spotlight or Empty State
        item {
            if (primary == null) {
                EmptyStatePanel(
                    icon = Icons.Rounded.Flag,
                    title = "Aucun objectif pour l'instant",
                    subtitle = "Créez votre premier objectif pour calculer automatiquement votre rythme d'épargne par jour, semaine et mois.",
                    actionLabel = "Créer un objectif",
                    onAction = onQuickAddGoal
                )
            } else {
                CapCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Objectif principal",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = primary.goal.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        PaceStatusBadge(status = primary.paceStatus)
                    }

                    Spacer(Modifier.height(12.dp))
                    AnimatedProgressBar(
                        progress = primary.progressFraction,
                        fillColor = when (primary.paceStatus) {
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
                            text = "${CurrencyFormatter.formatAmount(primary.savedAmount, currency, fmt)} (${(primary.progressFraction * 100f).roundToInt()} %)",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = primary.daysRemaining?.let {
                                if (it >= 0) "$it j restants" else "${-it} j dépassés"
                            } ?: "Sans échéance",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    if (primary.requiredPerDay != null && primary.remainingAmount > 0.0) {
                        Text(
                            text = "Rythme requis pour tenir la date limite",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetricPill(
                                label = "Par jour",
                                value = CurrencyFormatter.formatCompact(primary.requiredPerDay, currency, fmt),
                                modifier = Modifier.weight(1f)
                            )
                            MetricPill(
                                label = "Par semaine",
                                value = CurrencyFormatter.formatCompact(primary.requiredPerWeek ?: 0.0, currency, fmt),
                                modifier = Modifier.weight(1f)
                            )
                            MetricPill(
                                label = "Par mois",
                                value = CurrencyFormatter.formatCompact(primary.requiredPerMonth ?: 0.0, currency, fmt),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (primary.projectedDaysToGoal != null && primary.remainingAmount > 0.0) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Rythme observé : ${CurrencyFormatter.formatAmount(primary.observedPerDay, currency, fmt)}/jour → atteint dans ${DateUtils.formatDurationFr(primary.projectedDaysToGoal.toDouble())} (${primary.projectedCompletionEpochDay?.let(DateUtils::formatFull) ?: "—"})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { onNavigateTab(AppTab.GOALS) }) {
                            Text("Voir tous les objectifs (${uiState.goals.size})")
                        }
                    }
                }
            }
        }

        // Interactive Rate Simulator Card (Key requested calculation engine feature!)
        item {
            InteractivePaceSimulatorCard(
                uiState = uiState,
                currency = currency,
                formatMode = fmt
            )
        }

        // Cumulative Savings Evolution Chart
        item {
            CapCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.TrendingUp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Évolution de l'épargne",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    TextButton(onClick = { onNavigateTab(AppTab.SAVINGS) }) {
                        Text("Historique")
                    }
                }
                Spacer(Modifier.height(10.dp))
                CumulativeSavingsChart(
                    deposits = uiState.deposits,
                    targetAmount = summary.totalTarget.takeIf { it > 0.0 },
                    currencyCode = currency,
                    formatMode = fmt
                )
            }
        }

        // Quick glance cards: Income Capacity + Tasks Today
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CapCard(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Savings,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Capacité pondérée",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = CurrencyFormatter.formatCompact(summary.weightedIncomePerMonth, currency, fmt) + "/m",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${uiState.incomeSources.size} source${if (uiState.incomeSources.size > 1) "s" else ""}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                CapCard(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TaskAlt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Tâches actives",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "$todayTasksCount aujourd'hui",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (overdueTasksCount > 0) "$overdueTasksCount en retard" else "Aucun retard",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (overdueTasksCount > 0) semantic.danger else semantic.success
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InteractivePaceSimulatorCard(
    uiState: AppUiState,
    currency: String,
    formatMode: com.example.data.NumberFormatMode
) {
    val primaryGoal = uiState.summary.primaryGoalMetrics
    val defaultTarget = primaryGoal?.goal?.targetAmount ?: uiState.summary.totalTarget.takeIf { it > 0 } ?: 100_000.0
    val defaultSaved = primaryGoal?.savedAmount ?: uiState.summary.totalSaved
    val defaultDeadline = primaryGoal?.goal?.deadlineEpochDay

    var frequency by remember { mutableStateOf(uiState.profile.savingFrequency.toSavingFrequency()) }
    var amountInput by remember(frequency) {
        val suggested = when (frequency) {
            SavingFrequency.JOURNALIERE -> "500"
            SavingFrequency.HEBDOMADAIRE -> "5000"
            SavingFrequency.MENSUELLE -> "25000"
        }
        mutableStateOf(suggested)
    }

    val numericInput = amountInput.replace(',', '.').toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val sliderMax = when (frequency) {
        SavingFrequency.JOURNALIERE -> 5_000f
        SavingFrequency.HEBDOMADAIRE -> 35_000f
        SavingFrequency.MENSUELLE -> 150_000f
    }

    val sim = remember(defaultTarget, defaultSaved, numericInput, frequency, defaultDeadline, uiState.todayEpochDay) {
        SavingsCalculator.simulateAtRate(
            targetAmount = defaultTarget,
            savedAmount = defaultSaved,
            inputAmount = numericInput,
            frequency = frequency,
            deadlineEpochDay = defaultDeadline,
            todayEpochDay = uiState.todayEpochDay
        )
    }

    CapCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.Calculate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Simulateur jour / semaine / mois",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = primaryGoal?.let { "Basé sur : ${it.goal.title}" } ?: "Projection sur une cible de ${CurrencyFormatter.formatAmount(defaultTarget, currency, formatMode)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            SavingFrequency.entries.forEach { f ->
                FilterChip(
                    selected = frequency == f,
                    onClick = { frequency = f },
                    label = { Text(f.label) },
                    modifier = Modifier.testTag("sim_freq_${f.name.lowercase()}")
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = amountInput,
            onValueChange = { text -> amountInput = text.filter { it.isDigit() || it == '.' || it == ',' } },
            label = { Text("Montant épargné (${frequency.label.lowercase()})") },
            suffix = { Text(currency) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("simulator_amount_input")
        )

        Slider(
            value = numericInput.toFloat().coerceIn(0f, sliderMax),
            onValueChange = { amountInput = it.roundToInt().toString() },
            valueRange = 0f..sliderMax
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MetricPill(
                label = "Équivalent / jour",
                value = CurrencyFormatter.formatCompact(sim.dailyRate, currency, formatMode),
                modifier = Modifier.weight(1f)
            )
            MetricPill(
                label = "Équivalent / sem.",
                value = CurrencyFormatter.formatCompact(sim.weeklyRate, currency, formatMode),
                modifier = Modifier.weight(1f)
            )
            MetricPill(
                label = "Équivalent / mois",
                value = CurrencyFormatter.formatCompact(sim.monthlyRate, currency, formatMode),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(10.dp))
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (sim.daysNeeded == 0L) "Objectif déjà atteint !"
                        else if (sim.daysNeeded != null) "Temps nécessaire : ${DateUtils.formatDurationFr(sim.daysNeeded.toDouble())}"
                        else "Saisissez un montant supérieur à 0",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    PaceStatusBadge(status = sim.status)
                }
                if (sim.completionEpochDay != null && (sim.daysNeeded ?: 0L) > 0L) {
                    Text(
                        text = "Date projetée : ${DateUtils.formatFull(sim.completionEpochDay)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
                    )
                }
                if (sim.projectedTotalAtDeadline != null && sim.comparisonDeltaAtDeadline != null) {
                    val deltaSign = if (sim.comparisonDeltaAtDeadline >= 0) "+" else ""
                    Text(
                        text = "À la date limite : ${CurrencyFormatter.formatAmount(sim.projectedTotalAtDeadline, currency, formatMode)} ($deltaSign${CurrencyFormatter.formatAmount(sim.comparisonDeltaAtDeadline, currency, formatMode)})",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
                    )
                }
            }
        }
    }
}
