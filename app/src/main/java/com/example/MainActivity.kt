package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ThemeMode
import com.example.data.toThemeMode
import com.example.ui.AppTab
import com.example.ui.MainViewModel
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GoalsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.SavingsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.screens.WebSitePreviewScreen
import com.example.ui.theme.CapObjectifsTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            CapObjectifsRoot(viewModel = viewModel)
        }
    }
}

private fun AppTab.icon(selected: Boolean): ImageVector = when (this) {
    AppTab.DASHBOARD -> if (selected) Icons.Rounded.Dashboard else Icons.Outlined.Dashboard
    AppTab.GOALS -> if (selected) Icons.Rounded.Flag else Icons.Outlined.Flag
    AppTab.SAVINGS -> if (selected) Icons.Rounded.Savings else Icons.Outlined.Savings
    AppTab.TASKS -> if (selected) Icons.Rounded.TaskAlt else Icons.Outlined.TaskAlt
    AppTab.SETTINGS -> if (selected) Icons.Rounded.Person else Icons.Outlined.Person
}

@Composable
private fun CapObjectifsRoot(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val systemDark = isSystemInDarkTheme()
    val isDarkTheme = when (uiState.profile.themeMode.toThemeMode()) {
        ThemeMode.CLAIR -> false
        ThemeMode.SOMBRE -> true
        ThemeMode.SYSTEME -> systemDark
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // Zero-permission SAF launchers for JSON export/import
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val json = viewModel.exportBackupJson()
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { stream ->
                            stream.write(json.toByteArray(Charsets.UTF_8))
                        }
                    }
                    snackbarHostState.showSnackbar("Sauvegarde JSON exportée")
                } catch (_: Exception) {
                    snackbarHostState.showSnackbar("Erreur lors de l'export JSON")
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val content = withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                    }
                    if (content != null) {
                        viewModel.importBackupJson(content)
                    } else {
                        snackbarHostState.showSnackbar("Impossible de lire le fichier sélectionné")
                    }
                } catch (_: Exception) {
                    snackbarHostState.showSnackbar("Erreur lors de l'import JSON")
                }
            }
        }
    }

    var triggerGoalEditor by remember { mutableStateOf(false) }
    var triggerDepositEditor by remember { mutableStateOf(false) }
    var triggerTaskEditor by remember { mutableStateOf(false) }
    var showWebSite by remember { mutableStateOf(true) }

    // Return to Dashboard when pressing back on secondary tabs
    BackHandler(enabled = !showWebSite && selectedTab != AppTab.DASHBOARD && uiState.profile.hasCompletedOnboarding) {
        viewModel.selectTab(AppTab.DASHBOARD)
    }

    CapObjectifsTheme(darkTheme = isDarkTheme) {
        when {
            showWebSite -> {
                WebSitePreviewScreen(onSwitchToNative = { showWebSite = false })
            }

            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }

            !uiState.profile.hasCompletedOnboarding -> {
                OnboardingScreen(
                    onStartCustom = { profile -> viewModel.completeOnboarding(profile) },
                    onExploreDemo = { viewModel.loadDemoShowcase() }
                )
            }

            else -> {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useRail = maxWidth >= 600.dp

                    Scaffold(
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        containerColor = MaterialTheme.colorScheme.background,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        floatingActionButton = {
                            androidx.compose.material3.ExtendedFloatingActionButton(
                                onClick = { showWebSite = true },
                                icon = { Icon(Icons.Rounded.Language, contentDescription = "Afficher le site web") },
                                text = { Text("Site Web") },
                                modifier = Modifier.testTag("switch_to_web_button")
                            )
                        },
                        bottomBar = {
                            if (!useRail) {
                                NavigationBar(
                                    windowInsets = WindowInsets.navigationBars,
                                    containerColor = MaterialTheme.colorScheme.surface
                                ) {
                                    AppTab.entries.forEach { tab ->
                                        val selected = selectedTab == tab
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { viewModel.selectTab(tab) },
                                            icon = {
                                                Icon(
                                                    imageVector = tab.icon(selected),
                                                    contentDescription = tab.label
                                                )
                                            },
                                            label = { Text(tab.label) },
                                            modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            if (useRail) {
                                NavigationRail(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ) {
                                    AppTab.entries.forEach { tab ->
                                        val selected = selectedTab == tab
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = { viewModel.selectTab(tab) },
                                            icon = {
                                                Icon(
                                                    imageVector = tab.icon(selected),
                                                    contentDescription = tab.label
                                                )
                                            },
                                            label = { Text(tab.label) },
                                            modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
                                        )
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize(),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                Box(
                                    modifier = Modifier
                                        .widthIn(max = 840.dp)
                                        .fillMaxSize()
                                ) {
                                    when (selectedTab) {
                                        AppTab.DASHBOARD -> DashboardScreen(
                                            uiState = uiState,
                                            isDarkTheme = isDarkTheme,
                                            onToggleTheme = { viewModel.toggleThemeQuick() },
                                            onNavigateTab = { viewModel.selectTab(it) },
                                            onQuickAddDeposit = {
                                                triggerDepositEditor = true
                                                viewModel.selectTab(AppTab.SAVINGS)
                                            },
                                            onQuickAddGoal = {
                                                triggerGoalEditor = true
                                                viewModel.selectTab(AppTab.GOALS)
                                            },
                                            onQuickAddTask = {
                                                triggerTaskEditor = true
                                                viewModel.selectTab(AppTab.TASKS)
                                            }
                                        )
                                        AppTab.GOALS -> GoalsScreen(
                                            uiState = uiState,
                                            openEditorSignal = triggerGoalEditor,
                                            onEditorOpened = { triggerGoalEditor = false },
                                            onSaveGoal = { viewModel.saveGoal(it) },
                                            onSetPrimary = { viewModel.setPrimaryGoal(it) },
                                            onDeleteGoal = { viewModel.deleteGoal(it) }
                                        )
                                        AppTab.SAVINGS -> SavingsScreen(
                                            uiState = uiState,
                                            openDepositEditorSignal = triggerDepositEditor,
                                            onDepositEditorOpened = { triggerDepositEditor = false },
                                            onSaveDeposit = { viewModel.saveDeposit(it) },
                                            onDeleteDeposit = { viewModel.deleteDeposit(it) },
                                            onSaveIncomeSource = { viewModel.saveIncomeSource(it) },
                                            onDeleteIncomeSource = { viewModel.deleteIncomeSource(it) }
                                        )
                                        AppTab.TASKS -> TasksScreen(
                                            uiState = uiState,
                                            openEditorSignal = triggerTaskEditor,
                                            onEditorOpened = { triggerTaskEditor = false },
                                            onSaveTask = { viewModel.saveTask(it) },
                                            onCycleStatus = { viewModel.cycleTaskStatus(it) },
                                            onDeleteTask = { viewModel.deleteTask(it) }
                                        )
                                        AppTab.SETTINGS -> SettingsScreen(
                                            profile = uiState.profile,
                                            onSaveProfile = { viewModel.saveProfile(it) },
                                            onExportJson = { exportLauncher.launch("cap_objectifs_sauvegarde.json") },
                                            onImportJson = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                                            onLoadCombinedDemo = { viewModel.loadDemoShowcase() },
                                            onLoadSingleDemo = { viewModel.loadSingleDemoScenario(it) },
                                            onResetAll = { viewModel.resetAllData() }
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
}
