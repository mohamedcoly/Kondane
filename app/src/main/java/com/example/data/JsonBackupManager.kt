package com.example.data

import org.json.JSONArray
import org.json.JSONObject

/**
 * Sérialisation et restauration JSON complète (profil, objectifs, versements, tâches, sources).
 * Aucune donnée n'est envoyée vers un serveur externe.
 */
object JsonBackupManager {
    private const val SCHEMA_VERSION = 1

    fun exportToJson(
        profile: UserProfile,
        goals: List<Goal>,
        deposits: List<SavingsDeposit>,
        tasks: List<TaskItem>,
        incomeSources: List<IncomeSource>
    ): String {
        val root = JSONObject()
        root.put("schemaVersion", SCHEMA_VERSION)
        root.put("exportedAt", System.currentTimeMillis())

        val profileObj = JSONObject().apply {
            put("displayName", profile.displayName)
            put("status", profile.status)
            put("incomeType", profile.incomeType)
            if (profile.estimatedMonthlyIncome != null) {
                put("estimatedMonthlyIncome", profile.estimatedMonthlyIncome)
            } else {
                put("estimatedMonthlyIncome", JSONObject.NULL)
            }
            put("savingFrequency", profile.savingFrequency)
            put("currencyCode", profile.currencyCode)
            put("numberFormat", profile.numberFormat)
            put("themeMode", profile.themeMode)
            put("hasCompletedOnboarding", profile.hasCompletedOnboarding)
        }
        root.put("profile", profileObj)

        val goalsArr = JSONArray()
        goals.forEach { g ->
            goalsArr.put(JSONObject().apply {
                put("id", g.id)
                put("title", g.title)
                put("targetAmount", g.targetAmount)
                put("startEpochDay", g.startEpochDay)
                if (g.deadlineEpochDay != null) put("deadlineEpochDay", g.deadlineEpochDay)
                else put("deadlineEpochDay", JSONObject.NULL)
                put("priority", g.priority)
                put("category", g.category)
                put("note", g.note)
                put("isPrimary", g.isPrimary)
                put("createdAt", g.createdAt)
            })
        }
        root.put("goals", goalsArr)

        val depositsArr = JSONArray()
        deposits.forEach { d ->
            depositsArr.put(JSONObject().apply {
                put("id", d.id)
                if (d.goalId != null) put("goalId", d.goalId) else put("goalId", JSONObject.NULL)
                put("amount", d.amount)
                put("dateEpochDay", d.dateEpochDay)
                put("source", d.source)
                put("note", d.note)
                put("createdAt", d.createdAt)
            })
        }
        root.put("deposits", depositsArr)

        val tasksArr = JSONArray()
        tasks.forEach { t ->
            tasksArr.put(JSONObject().apply {
                put("id", t.id)
                if (t.goalId != null) put("goalId", t.goalId) else put("goalId", JSONObject.NULL)
                put("title", t.title)
                if (t.dueEpochDay != null) put("dueEpochDay", t.dueEpochDay)
                else put("dueEpochDay", JSONObject.NULL)
                put("priority", t.priority)
                put("status", t.status)
                put("note", t.note)
                put("createdAt", t.createdAt)
            })
        }
        root.put("tasks", tasksArr)

        val sourcesArr = JSONArray()
        incomeSources.forEach { s ->
            sourcesArr.put(JSONObject().apply {
                put("id", s.id)
                put("name", s.name)
                put("estimatedMonthlyAmount", s.estimatedMonthlyAmount)
                put("reliability", s.reliability)
                put("note", s.note)
                put("createdAt", s.createdAt)
            })
        }
        root.put("incomeSources", sourcesArr)

        return root.toString(2)
    }

    fun importFromJson(jsonString: String): Result<DemoScenarioBundle> = runCatching {
        val root = JSONObject(jsonString)
        val pObj = root.getJSONObject("profile")
        val profile = UserProfile(
            id = 1,
            displayName = pObj.optString("displayName", ""),
            status = pObj.optString("status", UserStatus.AUTRE.name),
            incomeType = pObj.optString("incomeType", IncomeType.IRREGULIER.name),
            estimatedMonthlyIncome = if (pObj.isNull("estimatedMonthlyIncome")) null else pObj.optDouble("estimatedMonthlyIncome"),
            savingFrequency = pObj.optString("savingFrequency", SavingFrequency.JOURNALIERE.name),
            currencyCode = pObj.optString("currencyCode", "FCFA").ifBlank { "FCFA" },
            numberFormat = pObj.optString("numberFormat", NumberFormatMode.ESPACE.name),
            themeMode = pObj.optString("themeMode", ThemeMode.SYSTEME.name),
            hasCompletedOnboarding = true
        )

        val goals = mutableListOf<Goal>()
        val goalsArr = root.optJSONArray("goals") ?: JSONArray()
        for (i in 0 until goalsArr.length()) {
            val g = goalsArr.getJSONObject(i)
            val title = g.optString("title", "").trim()
            if (title.isEmpty()) continue
            goals.add(
                Goal(
                    id = g.optLong("id", 0L),
                    title = title,
                    targetAmount = g.optDouble("targetAmount", 0.0).coerceAtLeast(0.0),
                    startEpochDay = g.optLong("startEpochDay", 0L),
                    deadlineEpochDay = if (g.isNull("deadlineEpochDay")) null else g.optLong("deadlineEpochDay"),
                    priority = g.optString("priority", Priority.MOYENNE.name),
                    category = g.optString("category", "Personnel"),
                    note = g.optString("note", ""),
                    isPrimary = g.optBoolean("isPrimary", false),
                    createdAt = g.optLong("createdAt", System.currentTimeMillis())
                )
            )
        }

        val deposits = mutableListOf<SavingsDeposit>()
        val depArr = root.optJSONArray("deposits") ?: JSONArray()
        for (i in 0 until depArr.length()) {
            val d = depArr.getJSONObject(i)
            val amount = d.optDouble("amount", 0.0)
            if (amount <= 0.0) continue
            deposits.add(
                SavingsDeposit(
                    id = d.optLong("id", 0L),
                    goalId = if (d.isNull("goalId")) null else d.optLong("goalId"),
                    amount = amount,
                    dateEpochDay = d.optLong("dateEpochDay", 0L),
                    source = d.optString("source", DepositSource.AUTRE.name),
                    note = d.optString("note", ""),
                    createdAt = d.optLong("createdAt", System.currentTimeMillis())
                )
            )
        }

        val tasks = mutableListOf<TaskItem>()
        val tasksArr = root.optJSONArray("tasks") ?: JSONArray()
        for (i in 0 until tasksArr.length()) {
            val t = tasksArr.getJSONObject(i)
            val title = t.optString("title", "").trim()
            if (title.isEmpty()) continue
            tasks.add(
                TaskItem(
                    id = t.optLong("id", 0L),
                    goalId = if (t.isNull("goalId")) null else t.optLong("goalId"),
                    title = title,
                    dueEpochDay = if (t.isNull("dueEpochDay")) null else t.optLong("dueEpochDay"),
                    priority = t.optString("priority", Priority.MOYENNE.name),
                    status = t.optString("status", TaskStatus.A_FAIRE.name),
                    note = t.optString("note", ""),
                    createdAt = t.optLong("createdAt", System.currentTimeMillis())
                )
            )
        }

        val sources = mutableListOf<IncomeSource>()
        val srcArr = root.optJSONArray("incomeSources") ?: JSONArray()
        for (i in 0 until srcArr.length()) {
            val s = srcArr.getJSONObject(i)
            val name = s.optString("name", "").trim()
            if (name.isEmpty()) continue
            sources.add(
                IncomeSource(
                    id = s.optLong("id", 0L),
                    name = name,
                    estimatedMonthlyAmount = s.optDouble("estimatedMonthlyAmount", 0.0).coerceAtLeast(0.0),
                    reliability = s.optString("reliability", Reliability.MOYENNE.name),
                    note = s.optString("note", ""),
                    createdAt = s.optLong("createdAt", System.currentTimeMillis())
                )
            )
        }

        DemoScenarioBundle(profile, goals, deposits, tasks, sources)
    }
}
