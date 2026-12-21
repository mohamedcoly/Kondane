package com.example.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AppRepository(private val db: AppDatabase) {
    val profileFlow: Flow<UserProfile> = db.profileDao().observeProfile()
        .map { it ?: UserProfile() }
    val goalsFlow: Flow<List<Goal>> = db.goalDao().observeAll()
    val depositsFlow: Flow<List<SavingsDeposit>> = db.depositDao().observeAll()
    val tasksFlow: Flow<List<TaskItem>> = db.taskDao().observeAll()
    val incomeSourcesFlow: Flow<List<IncomeSource>> = db.incomeSourceDao().observeAll()

    suspend fun saveProfile(profile: UserProfile) {
        db.profileDao().upsert(profile.copy(id = 1))
    }

    suspend fun upsertGoal(goal: Goal) {
        db.withTransaction {
            if (goal.isPrimary) {
                db.goalDao().clearPrimary()
            }
            if (goal.id == 0L) {
                db.goalDao().insert(goal)
            } else {
                db.goalDao().update(goal)
            }
        }
    }

    suspend fun setPrimaryGoal(goalId: Long) {
        db.withTransaction {
            db.goalDao().clearPrimary()
            db.goalDao().setPrimary(goalId)
        }
    }

    suspend fun deleteGoal(goalId: Long) {
        db.withTransaction {
            db.depositDao().detachFromGoal(goalId)
            db.taskDao().detachFromGoal(goalId)
            db.goalDao().deleteById(goalId)
        }
    }

    suspend fun upsertDeposit(deposit: SavingsDeposit) {
        if (deposit.id == 0L) db.depositDao().insert(deposit) else db.depositDao().update(deposit)
    }

    suspend fun deleteDeposit(id: Long) = db.depositDao().deleteById(id)

    suspend fun upsertTask(task: TaskItem) {
        if (task.id == 0L) db.taskDao().insert(task) else db.taskDao().update(task)
    }

    suspend fun deleteTask(id: Long) = db.taskDao().deleteById(id)

    suspend fun upsertIncomeSource(source: IncomeSource) {
        if (source.id == 0L) db.incomeSourceDao().insert(source) else db.incomeSourceDao().update(source)
    }

    suspend fun deleteIncomeSource(id: Long) = db.incomeSourceDao().deleteById(id)

    suspend fun exportJson(): String {
        val profile = db.profileDao().getProfileOnce() ?: UserProfile()
        val goals = db.goalDao().getAllOnce()
        val deposits = db.depositDao().getAllOnce()
        val tasks = db.taskDao().getAllOnce()
        val sources = db.incomeSourceDao().getAllOnce()
        return JsonBackupManager.exportToJson(profile, goals, deposits, tasks, sources)
    }

    suspend fun replaceAllData(bundle: DemoScenarioBundle) {
        db.withTransaction {
            db.depositDao().deleteAll()
            db.taskDao().deleteAll()
            db.incomeSourceDao().deleteAll()
            db.goalDao().deleteAll()
            db.profileDao().upsert(bundle.profile.copy(id = 1))
            bundle.goals.forEach { db.goalDao().insert(it) }
            bundle.deposits.forEach { db.depositDao().insert(it) }
            bundle.tasks.forEach { db.taskDao().insert(it) }
            bundle.incomeSources.forEach { db.incomeSourceDao().insert(it) }
        }
    }

    suspend fun resetAllData() {
        db.withTransaction {
            db.depositDao().deleteAll()
            db.taskDao().deleteAll()
            db.incomeSourceDao().deleteAll()
            db.goalDao().deleteAll()
            db.profileDao().upsert(UserProfile(id = 1, hasCompletedOnboarding = false))
        }
    }
}
