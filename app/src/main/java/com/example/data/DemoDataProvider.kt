package com.example.data

import com.example.domain.DateUtils

data class DemoScenarioBundle(
    val profile: UserProfile,
    val goals: List<Goal>,
    val deposits: List<SavingsDeposit>,
    val tasks: List<TaskItem>,
    val incomeSources: List<IncomeSource>
)

/**
 * 3 scénarios de démonstration complets et réalistes pour démontrer que
 * CapObjectifs fonctionne pour TOUT profil, statut et rythme de revenu.
 */
object DemoDataProvider {

    fun buildCombinedShowcase(today: Long = DateUtils.todayEpochDay()): DemoScenarioBundle {
        val profile = UserProfile(
            id = 1,
            displayName = "Aïssatou & Démo",
            status = UserStatus.ETUDIANT.name,
            incomeType = IncomeType.MIXTE.name,
            estimatedMonthlyIncome = 85_000.0,
            savingFrequency = SavingFrequency.JOURNALIERE.name,
            currencyCode = "FCFA",
            numberFormat = NumberFormatMode.ESPACE.name,
            themeMode = ThemeMode.SYSTEME.name,
            hasCompletedOnboarding = true
        )

        // IDs explicites (1, 2, 3) pour lier proprement les versements et tâches
        val goals = listOf(
            Goal(
                id = 1L,
                title = "Téléphone (Profil Étudiant)",
                targetAmount = 120_000.0,
                startEpochDay = today - 28L,
                deadlineEpochDay = today + 150L,
                priority = Priority.HAUTE.name,
                category = "Équipement",
                note = "Scénario 1 : épargne quotidienne d'environ 500 à 600 FCFA/jour.",
                isPrimary = true
            ),
            Goal(
                id = 2L,
                title = "Fonds d'urgence (Profil Salarié)",
                targetAmount = 300_000.0,
                startEpochDay = today - 65L,
                deadlineEpochDay = today + 240L,
                priority = Priority.HAUTE.name,
                category = "Sécurité",
                note = "Scénario 2 : versements mensuels réguliers de 25 000 FCFA.",
                isPrimary = false
            ),
            Goal(
                id = 3L,
                title = "Réassort stock (Profil Commerçant)",
                targetAmount = 300_000.0,
                startEpochDay = today - 21L,
                deadlineEpochDay = null,
                priority = Priority.MOYENNE.name,
                category = "Activité",
                note = "Scénario 3 : sans date limite fixe — la durée est projetée automatiquement.",
                isPrimary = false
            )
        )

        val deposits = listOf(
            // Scénario 1 — Étudiant (petits versements fréquents)
            SavingsDeposit(id = 1L, goalId = 1L, amount = 3_500.0, dateEpochDay = today - 26L, source = DepositSource.ACTIVITE.name, note = "Semaine 1 - petits cours"),
            SavingsDeposit(id = 2L, goalId = 1L, amount = 4_000.0, dateEpochDay = today - 19L, source = DepositSource.ECONOMIE.name, note = "Économies transport"),
            SavingsDeposit(id = 3L, goalId = 1L, amount = 3_000.0, dateEpochDay = today - 12L, source = DepositSource.DON.name, note = "Soutien familial"),
            SavingsDeposit(id = 4L, goalId = 1L, amount = 4_500.0, dateEpochDay = today - 5L, source = DepositSource.ACTIVITE.name, note = "Dépannage informatique"),
            SavingsDeposit(id = 5L, goalId = 1L, amount = 1_500.0, dateEpochDay = today - 1L, source = DepositSource.ECONOMIE.name, note = "Mise de côté du jour"),

            // Scénario 2 — Salarié (versements mensuels)
            SavingsDeposit(id = 6L, goalId = 2L, amount = 25_000.0, dateEpochDay = today - 60L, source = DepositSource.SALAIRE.name, note = "Virement épargne M-2"),
            SavingsDeposit(id = 7L, goalId = 2L, amount = 25_000.0, dateEpochDay = today - 30L, source = DepositSource.SALAIRE.name, note = "Virement épargne M-1"),
            SavingsDeposit(id = 8L, goalId = 2L, amount = 25_000.0, dateEpochDay = today - 2L, source = DepositSource.SALAIRE.name, note = "Virement épargne ce mois"),

            // Scénario 3 — Commerçant (sans échéance, rythme par vente)
            SavingsDeposit(id = 9L, goalId = 3L, amount = 18_000.0, dateEpochDay = today - 18L, source = DepositSource.VENTE.name, note = "Marge lot accessoires"),
            SavingsDeposit(id = 10L, goalId = 3L, amount = 22_000.0, dateEpochDay = today - 9L, source = DepositSource.VENTE.name, note = "Ventes fin de semaine"),
            SavingsDeposit(id = 11L, goalId = 3L, amount = 15_000.0, dateEpochDay = today - 3L, source = DepositSource.VENTE.name, note = "Bénéfice boutique")
        )

        val tasks = listOf(
            TaskItem(id = 1L, goalId = 1L, title = "Mettre de côté 500 FCFA aujourd'hui", dueEpochDay = today, priority = Priority.HAUTE.name, status = TaskStatus.A_FAIRE.name, note = "Transfert vers la cagnotte dédiée"),
            TaskItem(id = 2L, goalId = 1L, title = "Comparer 3 offres fiables en boutique", dueEpochDay = today + 3L, priority = Priority.MOYENNE.name, status = TaskStatus.EN_COURS.name, note = "Vérifier garantie et état batterie"),
            TaskItem(id = 3L, goalId = 2L, title = "Vérifier le virement mensuel automatique", dueEpochDay = today - 1L, priority = Priority.HAUTE.name, status = TaskStatus.A_FAIRE.name, note = "Rappel en retard pour tester la vue dédiée"),
            TaskItem(id = 4L, goalId = 3L, title = "Négocier le tarif grossiste du prochain lot", dueEpochDay = today + 5L, priority = Priority.MOYENNE.name, status = TaskStatus.A_FAIRE.name, note = "Demander une remise à partir de 10 pièces"),
            TaskItem(id = 5L, goalId = null, title = "Exporter une sauvegarde JSON mensuelle", dueEpochDay = today + 7L, priority = Priority.BASSE.name, status = TaskStatus.A_FAIRE.name, note = "Conserver une copie sur le téléphone ou le cloud"),
            TaskItem(id = 6L, goalId = 2L, title = "Définir le plafond de dépenses loisirs", dueEpochDay = today - 4L, priority = Priority.BASSE.name, status = TaskStatus.TERMINE.name, note = "Budget fixé et appliqué")
        )

        val incomeSources = listOf(
            IncomeSource(id = 1L, name = "Activités / Missions ponctuelles", estimatedMonthlyAmount = 35_000.0, reliability = Reliability.MOYENNE.name, note = "Dépannage, aide numérique ou petits contrats"),
            IncomeSource(id = 2L, name = "Revenu fixe mensuel (ex. salaire)", estimatedMonthlyAmount = 150_000.0, reliability = Reliability.ELEVEE.name, note = "Base régulière pour l'exemple salarié"),
            IncomeSource(id = 3L, name = "Revente / Marge commerciale", estimatedMonthlyAmount = 55_000.0, reliability = Reliability.FAIBLE.name, note = "Variable selon la demande du mois")
        )

        return DemoScenarioBundle(profile, goals, deposits, tasks, incomeSources)
    }

    fun buildSingleScenario(index: Int, today: Long = DateUtils.todayEpochDay()): DemoScenarioBundle {
        return when (index) {
            1 -> DemoScenarioBundle(
                profile = UserProfile(
                    id = 1,
                    displayName = "Moussa",
                    status = UserStatus.ETUDIANT.name,
                    incomeType = IncomeType.IRREGULIER.name,
                    estimatedMonthlyIncome = 30_000.0,
                    savingFrequency = SavingFrequency.JOURNALIERE.name,
                    currencyCode = "FCFA",
                    numberFormat = NumberFormatMode.ESPACE.name,
                    themeMode = ThemeMode.SYSTEME.name,
                    hasCompletedOnboarding = true
                ),
                goals = listOf(
                    Goal(id = 1L, title = "Téléphone performant", targetAmount = 120_000.0, startEpochDay = today - 20L, deadlineEpochDay = today + 180L, priority = Priority.HAUTE.name, category = "Équipement", note = "500 FCFA par jour de côté", isPrimary = true)
                ),
                deposits = listOf(
                    SavingsDeposit(id = 1L, goalId = 1L, amount = 5_000.0, dateEpochDay = today - 18L, source = DepositSource.ECONOMIE.name, note = "Départ"),
                    SavingsDeposit(id = 2L, goalId = 1L, amount = 3_500.0, dateEpochDay = today - 10L, source = DepositSource.ACTIVITE.name, note = "Coup de main"),
                    SavingsDeposit(id = 3L, goalId = 1L, amount = 2_000.0, dateEpochDay = today - 3L, source = DepositSource.DON.name, note = "Épargne semaine")
                ),
                tasks = listOf(
                    TaskItem(id = 1L, goalId = 1L, title = "Épargner 500 FCFA aujourd'hui", dueEpochDay = today, priority = Priority.HAUTE.name, status = TaskStatus.A_FAIRE.name)
                ),
                incomeSources = listOf(
                    IncomeSource(id = 1L, name = "Petits services", estimatedMonthlyAmount = 25_000.0, reliability = Reliability.MOYENNE.name)
                )
            )
            2 -> DemoScenarioBundle(
                profile = UserProfile(
                    id = 1,
                    displayName = "Fatou",
                    status = UserStatus.SALARIE.name,
                    incomeType = IncomeType.FIXE_MENSUEL.name,
                    estimatedMonthlyIncome = 250_000.0,
                    savingFrequency = SavingFrequency.MENSUELLE.name,
                    currencyCode = "FCFA",
                    numberFormat = NumberFormatMode.ESPACE.name,
                    themeMode = ThemeMode.SYSTEME.name,
                    hasCompletedOnboarding = true
                ),
                goals = listOf(
                    Goal(id = 1L, title = "Fonds d'urgence", targetAmount = 300_000.0, startEpochDay = today - 90L, deadlineEpochDay = today + 270L, priority = Priority.HAUTE.name, category = "Sécurité", note = "25 000 FCFA/mois", isPrimary = true)
                ),
                deposits = listOf(
                    SavingsDeposit(id = 1L, goalId = 1L, amount = 25_000.0, dateEpochDay = today - 85L, source = DepositSource.SALAIRE.name, note = "Mois 1"),
                    SavingsDeposit(id = 2L, goalId = 1L, amount = 25_000.0, dateEpochDay = today - 55L, source = DepositSource.SALAIRE.name, note = "Mois 2"),
                    SavingsDeposit(id = 3L, goalId = 1L, amount = 25_000.0, dateEpochDay = today - 25L, source = DepositSource.SALAIRE.name, note = "Mois 3")
                ),
                tasks = listOf(
                    TaskItem(id = 1L, goalId = 1L, title = "Programmer le prochain virement mensuel", dueEpochDay = today + 5L, priority = Priority.HAUTE.name, status = TaskStatus.A_FAIRE.name)
                ),
                incomeSources = listOf(
                    IncomeSource(id = 1L, name = "Salaire net", estimatedMonthlyAmount = 250_000.0, reliability = Reliability.ELEVEE.name)
                )
            )
            3 -> DemoScenarioBundle(
                profile = UserProfile(
                    id = 1,
                    displayName = "Ibrahima",
                    status = UserStatus.COMMERCANT.name,
                    incomeType = IncomeType.PAR_VENTE.name,
                    estimatedMonthlyIncome = 180_000.0,
                    savingFrequency = SavingFrequency.HEBDOMADAIRE.name,
                    currencyCode = "FCFA",
                    numberFormat = NumberFormatMode.ESPACE.name,
                    themeMode = ThemeMode.SYSTEME.name,
                    hasCompletedOnboarding = true
                ),
                goals = listOf(
                    Goal(id = 1L, title = "Stock marchandises", targetAmount = 300_000.0, startEpochDay = today - 30L, deadlineEpochDay = null, priority = Priority.HAUTE.name, category = "Activité", note = "Sans échéance fixe : projection automatique", isPrimary = true)
                ),
                deposits = listOf(
                    SavingsDeposit(id = 1L, goalId = 1L, amount = 20_000.0, dateEpochDay = today - 28L, source = DepositSource.VENTE.name, note = "Semaine 1"),
                    SavingsDeposit(id = 2L, goalId = 1L, amount = 18_500.0, dateEpochDay = today - 20L, source = DepositSource.VENTE.name, note = "Semaine 2"),
                    SavingsDeposit(id = 3L, goalId = 1L, amount = 24_000.0, dateEpochDay = today - 12L, source = DepositSource.VENTE.name, note = "Semaine 3"),
                    SavingsDeposit(id = 4L, goalId = 1L, amount = 19_000.0, dateEpochDay = today - 4L, source = DepositSource.VENTE.name, note = "Semaine 4")
                ),
                tasks = listOf(
                    TaskItem(id = 1L, goalId = 1L, title = "Faire l'inventaire des articles les plus demandés", dueEpochDay = today, priority = Priority.HAUTE.name, status = TaskStatus.A_FAIRE.name)
                ),
                incomeSources = listOf(
                    IncomeSource(id = 1L, name = "Marge ventes boutique", estimatedMonthlyAmount = 120_000.0, reliability = Reliability.MOYENNE.name)
                )
            )
            else -> buildCombinedShowcase(today)
        }
    }
}
