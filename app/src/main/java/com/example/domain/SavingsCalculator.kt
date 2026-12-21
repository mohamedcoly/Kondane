package com.example.domain

import com.example.data.Goal
import com.example.data.IncomeSource
import com.example.data.SavingsDeposit
import com.example.data.SavingFrequency
import com.example.data.toReliability
import kotlin.math.ceil
import kotlin.math.max

enum class PaceStatus(val label: String) {
    REACHED("Atteint"),
    AHEAD("En avance"),
    ON_TRACK("Dans les temps"),
    BEHIND("En retard"),
    OVERDUE("Échéance dépassée"),
    NO_DEADLINE("Sans échéance"),
    NO_RATE("En attente de rythme")
}

data class GoalMetrics(
    val goal: Goal,
    val savedAmount: Double,
    val remainingAmount: Double,
    val progressFraction: Float,
    val daysRemaining: Long?,
    val isOverdue: Boolean,
    val requiredPerDay: Double?,
    val requiredPerWeek: Double?,
    val requiredPerMonth: Double?,
    val observedPerDay: Double,
    val observedPerWeek: Double,
    val observedPerMonth: Double,
    val projectedDaysToGoal: Long?,
    val projectedWeeksToGoal: Double?,
    val projectedMonthsToGoal: Double?,
    val projectedCompletionEpochDay: Long?,
    val paceStatus: PaceStatus,
    val paceRatio: Double?
)

data class DashboardSummary(
    val totalTarget: Double,
    val totalSaved: Double,
    val totalRemaining: Double,
    val globalProgressFraction: Float,
    val globalObservedPerDay: Double,
    val globalObservedPerWeek: Double,
    val globalObservedPerMonth: Double,
    val globalRequiredPerDay: Double?,
    val globalRequiredPerWeek: Double?,
    val globalRequiredPerMonth: Double?,
    val globalProjectedDays: Long?,
    val globalProjectedCompletionDay: Long?,
    val weightedIncomePerMonth: Double,
    val weightedIncomePerDay: Double,
    val behindGoalsCount: Int,
    val reachedGoalsCount: Int,
    val primaryGoalMetrics: GoalMetrics?
)

data class SimulationResult(
    val dailyRate: Double,
    val weeklyRate: Double,
    val monthlyRate: Double,
    val daysNeeded: Long?,
    val weeksNeeded: Double?,
    val monthsNeeded: Double?,
    val completionEpochDay: Long?,
    val projectedTotalAtDeadline: Double?,
    val comparisonDeltaAtDeadline: Double?,
    val status: PaceStatus
)

/**
 * Moteur de calcul centralisé, entièrement documenté et vérifiable à la main.
 *
 * Constantes de conversion temporelle :
 * - 1 semaine = 7,0 jours exacts.
 * - 1 mois moyen grégorien = 365,25 / 12 = 30,4375 jours (évite l'erreur de 30 jours fixes).
 */
object SavingsCalculator {
    const val DAYS_PER_WEEK = 7.0
    const val DAYS_PER_MONTH = 30.4375

    /**
     * Conversion d'un montant exprimé dans une fréquence donnée vers un montant journalier exact.
     * Formule : montant / facteur_en_jours_de_la_fréquence
     */
    fun toDailyRate(amount: Double, frequency: SavingFrequency): Double {
        if (!amount.isFinite() || amount <= 0.0) return 0.0
        return amount / frequency.daysFactor
    }

    /**
     * Formule : montant_journalier × 7
     */
    fun dailyToWeekly(dailyRate: Double): Double = dailyRate * DAYS_PER_WEEK

    /**
     * Formule : montant_journalier × 30,4375
     */
    fun dailyToMonthly(dailyRate: Double): Double = dailyRate * DAYS_PER_MONTH

    /**
     * Capacité mensuelle pondérée des sources de revenus :
     * Somme(revenu_mensuel_estimé × poids_fiabilité)
     * où Élevée = 1,00 ; Moyenne = 0,75 ; Faible = 0,50.
     */
    fun computeWeightedMonthlyIncome(sources: List<IncomeSource>): Double {
        return sources.sumOf { src ->
            src.estimatedMonthlyAmount.coerceAtLeast(0.0) * src.reliability.toReliability().weight
        }
    }

    /**
     * Rythme réel observé (montant/jour moyen) sur une liste de versements :
     * Formule : somme_versements / max(1, (aujourd'hui - date_plus_ancien_versement + 1))
     * On inclut le jour de début (+1) pour éviter les divisions par zéro et lisser dès J1.
     */
    fun computeObservedDailyRate(
        deposits: List<SavingsDeposit>,
        fallbackStartEpochDay: Long? = null,
        todayEpochDay: Long = DateUtils.todayEpochDay()
    ): Double {
        val total = deposits.sumOf { it.amount.coerceAtLeast(0.0) }
        if (total <= 0.0) return 0.0
        val earliestDeposit = deposits.minOfOrNull { it.dateEpochDay } ?: todayEpochDay
        val originDay = if (fallbackStartEpochDay != null) {
            minOf(earliestDeposit, fallbackStartEpochDay)
        } else {
            earliestDeposit
        }
        val elapsedDays = max(1L, todayEpochDay - originDay + 1L)
        return total / elapsedDays.toDouble()
    }

    /**
     * Calcul complet des métriques pour un objectif donné.
     */
    fun computeGoalMetrics(
        goal: Goal,
        allDeposits: List<SavingsDeposit>,
        todayEpochDay: Long = DateUtils.todayEpochDay()
    ): GoalMetrics {
        val goalDeposits = allDeposits.filter { it.goalId == goal.id }
        val saved = goalDeposits.sumOf { it.amount.coerceAtLeast(0.0) }

        // Formule 1 : Montant restant = max(0, montant_cible - montant_épargné)
        val remaining = (goal.targetAmount - saved).coerceAtLeast(0.0)

        // Formule 2 : Progression = min(1, montant_épargné / montant_cible) (sans division par zéro)
        val progress = if (goal.targetAmount > 0.0) {
            (saved / goal.targetAmount).toFloat().coerceIn(0f, 1f)
        } else {
            1f
        }

        // Formule 3 : Rythme réel observé pour cet objectif
        val observedPerDay = computeObservedDailyRate(
            deposits = goalDeposits,
            fallbackStartEpochDay = goal.startEpochDay,
            todayEpochDay = todayEpochDay
        )

        // Formule 4 : Gestion de la date limite et du rythme requis
        val rawDaysRemaining = goal.deadlineEpochDay?.let { it - todayEpochDay }
        val isOverdue = remaining > 0.0 && rawDaysRemaining != null && rawDaysRemaining < 0L
        val effectiveDaysRemaining = rawDaysRemaining?.let { max(1L, it) }

        val requiredPerDay = if (remaining > 0.0 && effectiveDaysRemaining != null) {
            remaining / effectiveDaysRemaining.toDouble()
        } else if (remaining <= 0.0 && goal.deadlineEpochDay != null) {
            0.0
        } else null

        // Formule 5 : Temps nécessaire au rythme réel observé = ceil(montant_restant / rythme_réel_jour)
        val projectedDays = if (remaining <= 0.0) {
            0L
        } else if (observedPerDay > 0.0) {
            ceil(remaining / observedPerDay).toLong().coerceAtLeast(1L)
        } else null

        val projectedCompletionDay = projectedDays?.let { todayEpochDay + it }

        // Formule 6 : Statut de rythme (comparaison rythme réel vs rythme requis)
        val paceRatio = if (requiredPerDay != null && requiredPerDay > 0.0 && observedPerDay > 0.0) {
            observedPerDay / requiredPerDay
        } else null

        val status = when {
            remaining <= 0.0 -> PaceStatus.REACHED
            isOverdue -> PaceStatus.OVERDUE
            goal.deadlineEpochDay == null -> if (observedPerDay > 0.0) PaceStatus.NO_DEADLINE else PaceStatus.NO_RATE
            observedPerDay <= 0.0 -> PaceStatus.NO_RATE
            paceRatio != null && paceRatio >= 1.05 -> PaceStatus.AHEAD
            paceRatio != null && paceRatio >= 0.90 -> PaceStatus.ON_TRACK
            else -> PaceStatus.BEHIND
        }

        return GoalMetrics(
            goal = goal,
            savedAmount = saved,
            remainingAmount = remaining,
            progressFraction = progress,
            daysRemaining = rawDaysRemaining,
            isOverdue = isOverdue,
            requiredPerDay = requiredPerDay,
            requiredPerWeek = requiredPerDay?.let(::dailyToWeekly),
            requiredPerMonth = requiredPerDay?.let(::dailyToMonthly),
            observedPerDay = observedPerDay,
            observedPerWeek = dailyToWeekly(observedPerDay),
            observedPerMonth = dailyToMonthly(observedPerDay),
            projectedDaysToGoal = projectedDays,
            projectedWeeksToGoal = projectedDays?.let { it / DAYS_PER_WEEK },
            projectedMonthsToGoal = projectedDays?.let { it / DAYS_PER_MONTH },
            projectedCompletionEpochDay = projectedCompletionDay,
            paceStatus = status,
            paceRatio = paceRatio
        )
    }

    /**
     * Synthèse globale agrégée pour le tableau de bord.
     */
    fun computeDashboardSummary(
        goals: List<Goal>,
        deposits: List<SavingsDeposit>,
        incomeSources: List<IncomeSource>,
        todayEpochDay: Long = DateUtils.todayEpochDay()
    ): DashboardSummary {
        val metricsList = goals.map { computeGoalMetrics(it, deposits, todayEpochDay) }
        val totalTarget = goals.sumOf { it.targetAmount.coerceAtLeast(0.0) }
        val totalSaved = deposits.sumOf { it.amount.coerceAtLeast(0.0) }
        val totalRemaining = (totalTarget - totalSaved).coerceAtLeast(0.0)
        val globalProgress = if (totalTarget > 0.0) {
            (totalSaved / totalTarget).toFloat().coerceIn(0f, 1f)
        } else 0f

        val globalObservedPerDay = computeObservedDailyRate(deposits, null, todayEpochDay)

        // Somme des rythmes journaliers requis des objectifs actifs avec date limite
        val activeWithDeadline = metricsList.filter { it.remainingAmount > 0.0 && it.requiredPerDay != null }
        val globalReqPerDay = if (activeWithDeadline.isNotEmpty()) {
            activeWithDeadline.sumOf { it.requiredPerDay ?: 0.0 }
        } else null

        val globalProjectedDays = if (totalTarget > 0.0 && totalRemaining <= 0.0) {
            0L
        } else if (totalRemaining > 0.0 && globalObservedPerDay > 0.0) {
            ceil(totalRemaining / globalObservedPerDay).toLong().coerceAtLeast(1L)
        } else null

        val weightedIncomeMonth = computeWeightedMonthlyIncome(incomeSources)
        val primary = metricsList.firstOrNull { it.goal.isPrimary }
            ?: metricsList.firstOrNull { it.paceStatus != PaceStatus.REACHED }
            ?: metricsList.firstOrNull()

        return DashboardSummary(
            totalTarget = totalTarget,
            totalSaved = totalSaved,
            totalRemaining = totalRemaining,
            globalProgressFraction = globalProgress,
            globalObservedPerDay = globalObservedPerDay,
            globalObservedPerWeek = dailyToWeekly(globalObservedPerDay),
            globalObservedPerMonth = dailyToMonthly(globalObservedPerDay),
            globalRequiredPerDay = globalReqPerDay,
            globalRequiredPerWeek = globalReqPerDay?.let(::dailyToWeekly),
            globalRequiredPerMonth = globalReqPerDay?.let(::dailyToMonthly),
            globalProjectedDays = globalProjectedDays,
            globalProjectedCompletionDay = globalProjectedDays?.let { todayEpochDay + it },
            weightedIncomePerMonth = weightedIncomeMonth,
            weightedIncomePerDay = weightedIncomeMonth / DAYS_PER_MONTH,
            behindGoalsCount = metricsList.count {
                it.paceStatus == PaceStatus.BEHIND || it.paceStatus == PaceStatus.OVERDUE
            },
            reachedGoalsCount = metricsList.count { it.paceStatus == PaceStatus.REACHED },
            primaryGoalMetrics = primary
        )
    }

    /**
     * Simulateur interactif : à partir d'un rythme saisi (par jour / semaine / mois),
     * calcule la durée exacte pour atteindre le montant restant et le total projeté à l'échéance.
     */
    fun simulateAtRate(
        targetAmount: Double,
        savedAmount: Double,
        inputAmount: Double,
        frequency: SavingFrequency,
        deadlineEpochDay: Long?,
        todayEpochDay: Long = DateUtils.todayEpochDay()
    ): SimulationResult {
        val remaining = (targetAmount - savedAmount).coerceAtLeast(0.0)
        val dailyRate = toDailyRate(inputAmount, frequency)
        val daysNeeded = when {
            remaining <= 0.0 -> 0L
            dailyRate > 0.0 -> ceil(remaining / dailyRate).toLong().coerceAtLeast(1L)
            else -> null
        }
        val completionDay = daysNeeded?.let { todayEpochDay + it }

        val daysAvailable = deadlineEpochDay?.let { max(0L, it - todayEpochDay) }
        val projectedAtDeadline = if (daysAvailable != null) {
            savedAmount + dailyRate * daysAvailable.toDouble()
        } else null
        val delta = projectedAtDeadline?.let { it - targetAmount }

        val status = when {
            remaining <= 0.0 -> PaceStatus.REACHED
            dailyRate <= 0.0 -> PaceStatus.NO_RATE
            deadlineEpochDay == null -> PaceStatus.NO_DEADLINE
            projectedAtDeadline != null && projectedAtDeadline >= targetAmount * 1.02 -> PaceStatus.AHEAD
            projectedAtDeadline != null && projectedAtDeadline >= targetAmount * 0.98 -> PaceStatus.ON_TRACK
            else -> PaceStatus.BEHIND
        }

        return SimulationResult(
            dailyRate = dailyRate,
            weeklyRate = dailyToWeekly(dailyRate),
            monthlyRate = dailyToMonthly(dailyRate),
            daysNeeded = daysNeeded,
            weeksNeeded = daysNeeded?.let { it / DAYS_PER_WEEK },
            monthsNeeded = daysNeeded?.let { it / DAYS_PER_MONTH },
            completionEpochDay = completionDay,
            projectedTotalAtDeadline = projectedAtDeadline,
            comparisonDeltaAtDeadline = delta,
            status = status
        )
    }
}
