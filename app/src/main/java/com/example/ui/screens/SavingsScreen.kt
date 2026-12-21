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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DepositSource
import com.example.data.Goal
import com.example.data.IncomeSource
import com.example.data.Reliability
import com.example.data.SavingsDeposit
import com.example.data.toDepositSource
import com.example.data.toNumberFormatMode
import com.example.data.toReliability
import com.example.domain.CurrencyFormatter
import com.example.domain.DateUtils
import com.example.domain.SavingsCalculator
import com.example.ui.AppUiState
import com.example.ui.components.CapCard
import com.example.ui.components.CumulativeSavingsChart
import com.example.ui.components.DatePickerField
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.MetricPill
import com.example.ui.theme.LocalSemanticColors
import com.example.ui.theme.MonoFontFamily

@Composable
fun SavingsScreen(
    uiState: AppUiState,
    openDepositEditorSignal: Boolean,
    onDepositEditorOpened: () -> Unit,
    onSaveDeposit: (SavingsDeposit) -> Unit,
    onDeleteDeposit: (Long) -> Unit,
    onSaveIncomeSource: (IncomeSource) -> Unit,
    onDeleteIncomeSource: (Long) -> Unit
) {
    val currency = uiState.profile.currencyCode
    val fmt = uiState.profile.numberFormat.toNumberFormatMode()
    val goalsById = remember(uiState.goals) { uiState.goals.associateBy { it.id } }

    var subTab by remember { mutableIntStateOf(0) } // 0 = Versements, 1 = Sources de revenus
    var showDepositDialog by remember { mutableStateOf(false) }
    var editingDeposit by remember { mutableStateOf<SavingsDeposit?>(null) }
    var showSourceDialog by remember { mutableStateOf(false) }
    var editingSource by remember { mutableStateOf<IncomeSource?>(null) }

    if (openDepositEditorSignal) {
        subTab = 0
        editingDeposit = null
        showDepositDialog = true
        onDepositEditorOpened()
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
                        text = "Épargne & Revenus",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = CurrencyFormatter.formatAmount(uiState.summary.totalSaved, currency, fmt) + " cumulés",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = {
                        if (subTab == 0) {
                            editingDeposit = null
                            showDepositDialog = true
                        } else {
                            editingSource = null
                            showSourceDialog = true
                        }
                    },
                    modifier = Modifier.testTag("add_savings_or_source_btn")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (subTab == 0) "Versement" else "Source")
                }
            }
        }

        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    selected = subTab == 0,
                    onClick = { subTab = 0 },
                    label = { Text("Versements (${uiState.deposits.size})") }
                )
                SegmentedButton(
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    selected = subTab == 1,
                    onClick = { subTab = 1 },
                    label = { Text("Revenus (${uiState.incomeSources.size})") }
                )
            }
        }

        if (subTab == 0) {
            item {
                CapCard {
                    Text(
                        text = "Rythme réel observé",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricPill("Par jour", CurrencyFormatter.formatCompact(uiState.summary.globalObservedPerDay, currency, fmt), Modifier.weight(1f))
                        MetricPill("Par sem.", CurrencyFormatter.formatCompact(uiState.summary.globalObservedPerWeek, currency, fmt), Modifier.weight(1f))
                        MetricPill("Par mois", CurrencyFormatter.formatCompact(uiState.summary.globalObservedPerMonth, currency, fmt), Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(12.dp))
                    CumulativeSavingsChart(
                        deposits = uiState.deposits,
                        targetAmount = uiState.summary.totalTarget.takeIf { it > 0.0 },
                        currencyCode = currency,
                        formatMode = fmt
                    )
                }
            }

            if (uiState.deposits.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = Icons.Rounded.Savings,
                        title = "Aucun versement enregistré",
                        subtitle = "Ajoutez vos dépôts pour calculer votre rythme moyen réel et estimer la date d'atteinte de vos objectifs.",
                        actionLabel = "Ajouter un versement",
                        onAction = {
                            editingDeposit = null
                            showDepositDialog = true
                        }
                    )
                }
            } else {
                items(uiState.deposits, key = { it.id }) { deposit ->
                    val goalTitle = deposit.goalId?.let { goalsById[it]?.title }
                    CapCard(contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "+ " + CurrencyFormatter.formatAmount(deposit.amount, currency, fmt),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = LocalSemanticColors.current.success
                                )
                                Text(
                                    text = buildString {
                                        append(DateUtils.formatFull(deposit.dateEpochDay))
                                        append(" • ")
                                        append(deposit.source.toDepositSource().label)
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (goalTitle != null) {
                                    Spacer(Modifier.height(4.dp))
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = goalTitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                if (deposit.note.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = deposit.note,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Row {
                                IconButton(onClick = {
                                    editingDeposit = deposit
                                    showDepositDialog = true
                                }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Modifier le versement", tint = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { onDeleteDeposit(deposit.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Supprimer le versement", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            item {
                val rawSum = uiState.incomeSources.sumOf { it.estimatedMonthlyAmount.coerceAtLeast(0.0) }
                val weighted = SavingsCalculator.computeWeightedMonthlyIncome(uiState.incomeSources)
                CapCard {
                    Text(
                        text = "Capacité mensuelle agrégée",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Pondération selon la fiabilité : Élevée 100 %, Moyenne 75 %, Faible 50 %.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricPill("Brut / mois", CurrencyFormatter.formatCompact(rawSum, currency, fmt), Modifier.weight(1f))
                        MetricPill("Pondéré / mois", CurrencyFormatter.formatCompact(weighted, currency, fmt), Modifier.weight(1f))
                        MetricPill("Pondéré / jour", CurrencyFormatter.formatCompact(weighted / SavingsCalculator.DAYS_PER_MONTH, currency, fmt), Modifier.weight(1f))
                    }
                }
            }

            if (uiState.incomeSources.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = Icons.Rounded.AccountBalanceWallet,
                        title = "Aucune source de revenu",
                        subtitle = "Listez vos sources (salaire, ventes, missions, aides) pour visualiser ce qui finance vos objectifs.",
                        actionLabel = "Ajouter une source",
                        onAction = {
                            editingSource = null
                            showSourceDialog = true
                        }
                    )
                }
            } else {
                items(uiState.incomeSources, key = { it.id }) { source ->
                    val rel = source.reliability.toReliability()
                    val weightedVal = source.estimatedMonthlyAmount * rel.weight
                    CapCard(contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = source.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${CurrencyFormatter.formatAmount(source.estimatedMonthlyAmount, currency, fmt)}/mois • Fiabilité : ${rel.label}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Pris en compte : ${CurrencyFormatter.formatAmount(weightedVal, currency, fmt)}/mois (${CurrencyFormatter.formatAmount(weightedVal / SavingsCalculator.DAYS_PER_MONTH, currency, fmt)}/j)",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (source.note.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = source.note,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Row {
                                IconButton(onClick = {
                                    editingSource = source
                                    showSourceDialog = true
                                }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Modifier la source", tint = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { onDeleteIncomeSource(source.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Supprimer la source", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDepositDialog) {
        DepositEditorDialog(
            existing = editingDeposit,
            goals = uiState.goals,
            currency = currency,
            todayEpochDay = uiState.todayEpochDay,
            onDismiss = { showDepositDialog = false },
            onSave = {
                onSaveDeposit(it)
                showDepositDialog = false
            }
        )
    }

    if (showSourceDialog) {
        IncomeSourceEditorDialog(
            existing = editingSource,
            currency = currency,
            onDismiss = { showSourceDialog = false },
            onSave = {
                onSaveIncomeSource(it)
                showSourceDialog = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DepositEditorDialog(
    existing: SavingsDeposit?,
    goals: List<Goal>,
    currency: String,
    todayEpochDay: Long,
    onDismiss: () -> Unit,
    onSave: (SavingsDeposit) -> Unit
) {
    var amountText by remember { mutableStateOf(existing?.amount?.toLong()?.toString() ?: "") }
    var dateDay by remember { mutableStateOf(existing?.dateEpochDay ?: todayEpochDay) }
    var selectedGoalId by remember { mutableStateOf(existing?.goalId ?: goals.firstOrNull { it.isPrimary }?.id ?: goals.firstOrNull()?.id) }
    var source by remember { mutableStateOf(existing?.source?.toDepositSource() ?: DepositSource.ACTIVITE) }
    var note by remember { mutableStateOf(existing?.note ?: "") }

    val amount = amountText.replace(',', '.').toDoubleOrNull() ?: 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Nouveau versement" else "Modifier le versement") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { t -> amountText = t.filter { it.isDigit() || it == '.' || it == ',' } },
                    label = { Text("Montant *") },
                    suffix = { Text(currency) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("deposit_amount_input")
                )
                DatePickerField(label = "Date du versement", epochDay = dateDay, onDateSelected = { dateDay = it })

                if (goals.isNotEmpty()) {
                    Text("Objectif lié", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedGoalId == null,
                            onClick = { selectedGoalId = null },
                            label = { Text("Global") }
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

                Text("Source", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DepositSource.entries.forEach { s ->
                        FilterChip(
                            selected = source == s,
                            onClick = { source = s },
                            label = { Text(s.label) }
                        )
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
                enabled = amount > 0.0,
                onClick = {
                    onSave(
                        SavingsDeposit(
                            id = existing?.id ?: 0L,
                            goalId = selectedGoalId,
                            amount = amount,
                            dateEpochDay = dateDay,
                            source = source.name,
                            note = note.trim(),
                            createdAt = existing?.createdAt ?: System.currentTimeMillis()
                        )
                    )
                },
                modifier = Modifier.testTag("deposit_save_button")
            ) {
                Text("Enregistrer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IncomeSourceEditorDialog(
    existing: IncomeSource?,
    currency: String,
    onDismiss: () -> Unit,
    onSave: (IncomeSource) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var amountText by remember { mutableStateOf(existing?.estimatedMonthlyAmount?.toLong()?.toString() ?: "") }
    var reliability by remember { mutableStateOf(existing?.reliability?.toReliability() ?: Reliability.MOYENNE) }
    var note by remember { mutableStateOf(existing?.note ?: "") }

    val amount = amountText.replace(',', '.').toDoubleOrNull() ?: 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Nouvelle source de revenu" else "Modifier la source") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nom de la source *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { t -> amountText = t.filter { it.isDigit() || it == '.' || it == ',' } },
                    label = { Text("Montant mensuel estimé *") },
                    suffix = { Text(currency) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Fiabilité", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Reliability.entries.forEach { r ->
                        FilterChip(
                            selected = reliability == r,
                            onClick = { reliability = r },
                            label = { Text(r.label) }
                        )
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
                enabled = name.isNotBlank() && amount > 0.0,
                onClick = {
                    onSave(
                        IncomeSource(
                            id = existing?.id ?: 0L,
                            name = name.trim(),
                            estimatedMonthlyAmount = amount,
                            reliability = reliability.name,
                            note = note.trim(),
                            createdAt = existing?.createdAt ?: System.currentTimeMillis()
                        )
                    )
                }
            ) {
                Text("Enregistrer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}
