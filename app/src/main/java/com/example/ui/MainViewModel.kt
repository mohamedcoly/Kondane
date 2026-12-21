package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.AppRepository
import com.example.data.DemoDataProvider
import com.example.data.Goal
import com.example.data.IncomeSource
import com.example.data.JsonBackupManager
import com.example.data.SavingsDeposit
import com.example.data.TaskItem
import com.example.data.TaskStatus
import com.example.data.ThemeMode
import com.example.data.UserProfile
import com.example.data.toTaskStatus
import com.example.domain.DashboardSummary
import com.example.domain.DateUtils
import com.example.domain.GoalMetrics
import com.example.domain.SavingsCalculator
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val label: String) {
    DASHBOARD("Tableau"),
    GOALS("Objectifs"),
    SAVINGS("Épargne"),
    TASKS("Tâches"),
    SETTINGS("Profil")
}

data class AppUiState(
    val isLoading: Boolean = true,
    val profile: UserProfile = UserProfile(),
    val goals: List<Goal> = emptyList(),
    val goalMetrics: List<GoalMetrics> = emptyList(),
    val deposits: List<SavingsDeposit> = emptyList(),
    val tasks: List<TaskItem> = emptyList(),
    val incomeSources: List<IncomeSource> = emptyList(),
    val summary: DashboardSummary = SavingsCalculator.computeDashboardSummary(
        emptyList(), emptyList(), emptyList()
    ),
    val todayEpochDay: Long = DateUtils.todayEpochDay()
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AppRepository(AppDatabase.getInstance(application))

    private val _selectedTab = MutableStateFlow(AppTab.DASHBOARD)
    val selectedTab: StateFlow<AppTab> = _selectedTab

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val events: SharedFlow<String> = _events.asSharedFlow()

    val uiState: StateFlow<AppUiState> = combine(
        repository.profileFlow,
        repository.goalsFlow,
        repository.depositsFlow,
        repository.tasksFlow,
        repository.incomeSourcesFlow
    ) { profile, goals, deposits, tasks, incomeSources ->
        val today = DateUtils.todayEpochDay()
        val metrics = goals.map { SavingsCalculator.computeGoalMetrics(it, deposits, today) }
        val summary = SavingsCalculator.computeDashboardSummary(goals, deposits, incomeSources, today)
        AppUiState(
            isLoading = false,
            profile = profile,
            goals = goals,
            goalMetrics = metrics,
            deposits = deposits,
            tasks = tasks,
            incomeSources = incomeSources,
            summary = summary,
            todayEpochDay = today
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppUiState()
    )

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun saveProfile(profile: UserProfile, showToast: Boolean = true) {
        viewModelScope.launch {
            repository.saveProfile(profile)
            if (showToast) _events.tryEmit("Profil enregistré")
        }
    }

    fun completeOnboarding(profile: UserProfile) {
        viewModelScope.launch {
            repository.saveProfile(profile.copy(hasCompletedOnboarding = true))
            _events.tryEmit("Bienvenue ${profile.displayName.ifBlank { "sur CapObjectifs" }}")
        }
    }

    fun toggleThemeQuick() {
        val current = uiState.value.profile
        val next = when (current.themeMode) {
            ThemeMode.CLAIR.name -> ThemeMode.SOMBRE.name
            ThemeMode.SOMBRE.name -> ThemeMode.CLAIR.name
            else -> ThemeMode.SOMBRE.name
        }
        viewModelScope.launch {
            repository.saveProfile(current.copy(themeMode = next))
        }
    }

    fun saveGoal(goal: Goal) {
        viewModelScope.launch {
            repository.upsertGoal(goal)
            _events.tryEmit(if (goal.id == 0L) "Objectif ajouté" else "Objectif mis à jour")
        }
    }

    fun setPrimaryGoal(goalId: Long) {
        viewModelScope.launch {
            repository.setPrimaryGoal(goalId)
            _events.tryEmit("Objectif principal mis à jour")
        }
    }

    fun deleteGoal(goalId: Long) {
        viewModelScope.launch {
            repository.deleteGoal(goalId)
            _events.tryEmit("Objectif supprimé")
        }
    }

    fun saveDeposit(deposit: SavingsDeposit) {
        viewModelScope.launch {
            repository.upsertDeposit(deposit)
            _events.tryEmit(if (deposit.id == 0L) "Versement enregistré" else "Versement modifié")
        }
    }

    fun deleteDeposit(id: Long) {
        viewModelScope.launch {
            repository.deleteDeposit(id)
            _events.tryEmit("Versement supprimé")
        }
    }

    fun saveTask(task: TaskItem) {
        viewModelScope.launch {
            repository.upsertTask(task)
            _events.tryEmit(if (task.id == 0L) "Tâche ajoutée" else "Tâche modifiée")
        }
    }

    fun cycleTaskStatus(task: TaskItem) {
        val next = when (task.status.toTaskStatus()) {
            TaskStatus.A_FAIRE -> TaskStatus.EN_COURS
            TaskStatus.EN_COURS -> TaskStatus.TERMINE
            TaskStatus.TERMINE -> TaskStatus.A_FAIRE
        }
        viewModelScope.launch {
            repository.upsertTask(task.copy(status = next.name))
        }
    }

    fun deleteTask(id: Long) {
        viewModelScope.launch {
            repository.deleteTask(id)
            _events.tryEmit("Tâche supprimée")
        }
    }

    fun saveIncomeSource(source: IncomeSource) {
        viewModelScope.launch {
            repository.upsertIncomeSource(source)
            _events.tryEmit(if (source.id == 0L) "Source ajoutée" else "Source modifiée")
        }
    }

    fun deleteIncomeSource(id: Long) {
        viewModelScope.launch {
            repository.deleteIncomeSource(id)
            _events.tryEmit("Source supprimée")
        }
    }

    fun loadDemoShowcase() {
        viewModelScope.launch {
            repository.replaceAllData(DemoDataProvider.buildCombinedShowcase())
            _selectedTab.value = AppTab.DASHBOARD
            _events.tryEmit("3 scénarios de démonstration chargés")
        }
    }

    fun loadSingleDemoScenario(index: Int) {
        viewModelScope.launch {
            repository.replaceAllData(DemoDataProvider.buildSingleScenario(index))
            _selectedTab.value = AppTab.DASHBOARD
            _events.tryEmit("Scénario de démonstration chargé")
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            repository.resetAllData()
            _selectedTab.value = AppTab.DASHBOARD
            _events.tryEmit("Toutes les données ont été réinitialisées")
        }
    }

    suspend fun exportBackupJson(): String = repository.exportJson()

    fun importBackupJson(jsonString: String) {
        viewModelScope.launch {
            val result = JsonBackupManager.importFromJson(jsonString)
            result.fold(
                onSuccess = { bundle ->
                    repository.replaceAllData(bundle)
                    _selectedTab.value = AppTab.DASHBOARD
                    _events.tryEmit("Sauvegarde importée (${bundle.goals.size} objectifs, ${bundle.deposits.size} versements)")
                },
                onFailure = {
                    _events.tryEmit("Fichier JSON invalide ou incompatible")
                }
            )
        }
    }
}
