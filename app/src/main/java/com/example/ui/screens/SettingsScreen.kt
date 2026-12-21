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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import com.example.data.IncomeType
import com.example.data.NumberFormatMode
import com.example.data.SavingFrequency
import com.example.data.ThemeMode
import com.example.data.UserProfile
import com.example.data.UserStatus
import com.example.data.toIncomeType
import com.example.data.toNumberFormatMode
import com.example.data.toSavingFrequency
import com.example.data.toThemeMode
import com.example.data.toUserStatus
import com.example.domain.CurrencyFormatter
import com.example.ui.components.CapCard

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    profile: UserProfile,
    onSaveProfile: (UserProfile) -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onLoadCombinedDemo: () -> Unit,
    onLoadSingleDemo: (Int) -> Unit,
    onResetAll: () -> Unit
) {
    var displayName by remember(profile.displayName) { mutableStateOf(profile.displayName) }
    var status by remember(profile.status) { mutableStateOf(profile.status.toUserStatus()) }
    var incomeType by remember(profile.incomeType) { mutableStateOf(profile.incomeType.toIncomeType()) }
    var incomeText by remember(profile.estimatedMonthlyIncome) {
        mutableStateOf(profile.estimatedMonthlyIncome?.toLong()?.toString() ?: "")
    }
    var frequency by remember(profile.savingFrequency) { mutableStateOf(profile.savingFrequency.toSavingFrequency()) }
    var currency by remember(profile.currencyCode) { mutableStateOf(profile.currencyCode) }
    var numberFormat by remember(profile.numberFormat) { mutableStateOf(profile.numberFormat.toNumberFormatMode()) }
    var themeMode by remember(profile.themeMode) { mutableStateOf(profile.themeMode.toThemeMode()) }
    var showResetConfirm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Profil & Paramètres",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Personnalisez votre profil, votre devise et vos sauvegardes locales.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Theme & Display card
        item {
            CapCard {
                Text("Apparence & format", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Text("Thème", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(4.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = themeMode == mode,
                            onClick = {
                                themeMode = mode
                                onSaveProfile(profile.copy(themeMode = mode.name))
                            },
                            label = { Text(mode.label) }
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text("Séparateur de milliers", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(4.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumberFormatMode.entries.forEach { mode ->
                        FilterChip(
                            selected = numberFormat == mode,
                            onClick = {
                                numberFormat = mode
                                onSaveProfile(profile.copy(numberFormat = mode.name))
                            },
                            label = { Text(mode.label) }
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text("Devise", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(4.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CurrencyFormatter.presetCurrencies.forEach { cur ->
                        FilterChip(
                            selected = currency == cur,
                            onClick = { currency = cur },
                            label = { Text(cur) }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = currency,
                    onValueChange = { currency = it.take(10) },
                    label = { Text("Devise personnalisée") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Profile editor card
        item {
            CapCard {
                Text("Mon profil utilisateur", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("Prénom ou nom") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Text("Statut", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    UserStatus.entries.forEach { s ->
                        FilterChip(selected = status == s, onClick = { status = s }, label = { Text(s.label) })
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("Type de revenu", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IncomeType.entries.forEach { i ->
                        FilterChip(selected = incomeType == i, onClick = { incomeType = i }, label = { Text(i.label) })
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = incomeText,
                    onValueChange = { t -> incomeText = t.filter { it.isDigit() || it == '.' || it == ',' } },
                    label = { Text("Revenu mensuel estimé (optionnel)") },
                    suffix = { Text(currency) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Text("Fréquence d'épargne habituelle", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SavingFrequency.entries.forEach { f ->
                        FilterChip(selected = frequency == f, onClick = { frequency = f }, label = { Text(f.label) })
                    }
                }
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        onSaveProfile(
                            profile.copy(
                                displayName = displayName.trim(),
                                status = status.name,
                                incomeType = incomeType.name,
                                estimatedMonthlyIncome = incomeText.replace(',', '.').toDoubleOrNull()?.takeIf { it > 0.0 },
                                savingFrequency = frequency.name,
                                currencyCode = currency.trim().ifEmpty { "FCFA" },
                                numberFormat = numberFormat.name,
                                themeMode = themeMode.name,
                                hasCompletedOnboarding = true
                            )
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_profile_button")
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Enregistrer le profil")
                }
            }
        }

        // JSON Backup Card
        item {
            CapCard {
                Text("Sauvegarde & transfert JSON", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Exportez vos données en JSON pour les sauvegarder ou les transférer vers un autre appareil.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilledTonalButton(
                        onClick = onExportJson,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("export_json_button")
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Exporter")
                    }
                    OutlinedButton(
                        onClick = onImportJson,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("import_json_button")
                    ) {
                        Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Importer")
                    }
                }
            }
        }

        // Demo scenarios card
        item {
            CapCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.width(8.dp))
                    Text("Scénarios de démonstration", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Remplace temporairement les données actuelles par un exemple prêt à tester.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                FilledTonalButton(
                    onClick = onLoadCombinedDemo,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("load_all_demos_button")
                ) {
                    Text("Charger les 3 profils combinés")
                }
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    OutlinedButton(onClick = { onLoadSingleDemo(1) }) { Text("Étudiant (500/j)") }
                    OutlinedButton(onClick = { onLoadSingleDemo(2) }) { Text("Salarié (25k/mois)") }
                    OutlinedButton(onClick = { onLoadSingleDemo(3) }) { Text("Commerçant (libre)") }
                }
            }
        }

        // Local limits & reset card
        item {
            CapCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text("Confidentialité & limites locales", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Toutes vos données restent stockées localement sur cet appareil (aucun serveur, aucun compte). En cas de désinstallation ou de changement d'appareil, utilisez l'export JSON pour restaurer votre progression.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { showResetConfirm = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reset_all_button"),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Réinitialiser toutes les données")
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Tout réinitialiser ?") },
            text = { Text("Tous vos objectifs, versements, tâches et sources de revenus seront effacés définitivement de l'appareil. Pensez à exporter en JSON avant.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetConfirm = false
                        onResetAll()
                    }
                ) {
                    Text("Effacer tout", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Annuler") }
            }
        )
    }
}
