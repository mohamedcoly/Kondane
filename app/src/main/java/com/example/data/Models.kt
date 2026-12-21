package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class UserStatus(val label: String) {
    ETUDIANT("Étudiant(e)"),
    SALARIE("Salarié(e)"),
    INDEPENDANT("Indépendant(e)"),
    COMMERCANT("Commerçant(e)"),
    AGRICULTEUR("Agriculteur(trice)"),
    ARTISAN("Artisan(e)"),
    SANS_EMPLOI("Sans emploi"),
    AUTRE("Autre")
}

enum class IncomeType(val label: String) {
    FIXE_MENSUEL("Fixe mensuel"),
    IRREGULIER("Irrégulier"),
    SAISONNIER("Saisonnier"),
    PAR_VENTE("Par vente"),
    MIXTE("Mixte")
}

enum class SavingFrequency(val label: String, val daysFactor: Double) {
    JOURNALIERE("Journalière", 1.0),
    HEBDOMADAIRE("Hebdomadaire", 7.0),
    MENSUELLE("Mensuelle", 30.4375)
}

enum class Priority(val label: String, val sortOrder: Int) {
    HAUTE("Haute", 0),
    MOYENNE("Moyenne", 1),
    BASSE("Basse", 2)
}

enum class TaskStatus(val label: String) {
    A_FAIRE("À faire"),
    EN_COURS("En cours"),
    TERMINE("Terminé")
}

enum class DepositSource(val label: String) {
    ACTIVITE("Activité / Mission"),
    SALAIRE("Salaire"),
    VENTE("Vente"),
    DON("Don / Soutien"),
    ECONOMIE("Économie budget"),
    AUTRE("Autre")
}

enum class Reliability(val label: String, val weight: Double) {
    ELEVEE("Élevée (100%)", 1.0),
    MOYENNE("Moyenne (75%)", 0.75),
    FAIBLE("Faible (50%)", 0.5)
}

enum class ThemeMode(val label: String) {
    SYSTEME("Système"),
    CLAIR("Clair"),
    SOMBRE("Sombre")
}

enum class NumberFormatMode(val label: String, val separator: Char) {
    ESPACE("120 000", ' '),
    POINT("120.000", '.'),
    VIRGULE("120,000", ',')
}

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val displayName: String = "",
    val status: String = UserStatus.AUTRE.name,
    val incomeType: String = IncomeType.IRREGULIER.name,
    val estimatedMonthlyIncome: Double? = null,
    val savingFrequency: String = SavingFrequency.JOURNALIERE.name,
    val currencyCode: String = "FCFA",
    val numberFormat: String = NumberFormatMode.ESPACE.name,
    val themeMode: String = ThemeMode.SYSTEME.name,
    val hasCompletedOnboarding: Boolean = false
)

@Entity(tableName = "goals")
data class Goal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val targetAmount: Double,
    val startEpochDay: Long,
    val deadlineEpochDay: Long? = null,
    val priority: String = Priority.MOYENNE.name,
    val category: String = "Personnel",
    val note: String = "",
    val isPrimary: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "deposits")
data class SavingsDeposit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val goalId: Long? = null,
    val amount: Double,
    val dateEpochDay: Long,
    val source: String = DepositSource.AUTRE.name,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tasks")
data class TaskItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val goalId: Long? = null,
    val title: String,
    val dueEpochDay: Long? = null,
    val priority: String = Priority.MOYENNE.name,
    val status: String = TaskStatus.A_FAIRE.name,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "income_sources")
data class IncomeSource(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val estimatedMonthlyAmount: Double,
    val reliability: String = Reliability.MOYENNE.name,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

// Safe enum parsing helpers
fun String.toUserStatus(): UserStatus = runCatching { UserStatus.valueOf(this) }.getOrDefault(UserStatus.AUTRE)
fun String.toIncomeType(): IncomeType = runCatching { IncomeType.valueOf(this) }.getOrDefault(IncomeType.IRREGULIER)
fun String.toSavingFrequency(): SavingFrequency = runCatching { SavingFrequency.valueOf(this) }.getOrDefault(SavingFrequency.JOURNALIERE)
fun String.toPriority(): Priority = runCatching { Priority.valueOf(this) }.getOrDefault(Priority.MOYENNE)
fun String.toTaskStatus(): TaskStatus = runCatching { TaskStatus.valueOf(this) }.getOrDefault(TaskStatus.A_FAIRE)
fun String.toDepositSource(): DepositSource = runCatching { DepositSource.valueOf(this) }.getOrDefault(DepositSource.AUTRE)
fun String.toReliability(): Reliability = runCatching { Reliability.valueOf(this) }.getOrDefault(Reliability.MOYENNE)
fun String.toThemeMode(): ThemeMode = runCatching { ThemeMode.valueOf(this) }.getOrDefault(ThemeMode.SYSTEME)
fun String.toNumberFormatMode(): NumberFormatMode = runCatching { NumberFormatMode.valueOf(this) }.getOrDefault(NumberFormatMode.ESPACE)
