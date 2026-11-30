package com.openroot.travelmanager.data

import android.content.Context
import com.openroot.travelmanager.model.AppLanguage
import com.openroot.travelmanager.model.AppSnapshot
import com.openroot.travelmanager.model.ExpenseRecord
import com.openroot.travelmanager.model.PaymentType
import org.json.JSONArray
import org.json.JSONObject

/**
 * Offline-first local store. Data stays in the app's private SharedPreferences area;
 * no sign-in, server, or network connection is needed to enter or review expenses.
 */
class ExpenseRepository(context: Context) {
    private val preferences = context.applicationContext
        .getSharedPreferences("openroot_travel_expense_v1", Context.MODE_PRIVATE)

    fun load(): AppSnapshot {
        return try {
            val raw = preferences.getString(KEY_SNAPSHOT, null) ?: return AppSnapshot()
            val root = JSONObject(raw)
            val membersJson = root.optJSONArray("members") ?: JSONArray()
            val members = buildList {
                for (i in 0 until membersJson.length()) {
                    val name = membersJson.optString(i).trim()
                    if (name.isNotEmpty()) add(name)
                }
            }.distinct().take(75)

            val expensesJson = root.optJSONArray("expenses") ?: JSONArray()
            val expenses = buildList {
                for (i in 0 until expensesJson.length().coerceAtMost(500)) {
                    val item = expensesJson.optJSONObject(i) ?: continue
                    val paidBy = readMoneyMap(item.optJSONObject("paidBy"))
                    val distribution = readMoneyMap(item.optJSONObject("distribution"))
                    add(
                        ExpenseRecord(
                            id = item.optString("id", "expense-$i"),
                            title = item.optString("title"),
                            details = item.optString("details", "NA"),
                            amount = item.optDouble("amount", 0.0).coerceIn(0.0, 1_000_000_000.0),
                            paymentType = runCatching {
                                PaymentType.valueOf(item.optString("paymentType", "SINGLE"))
                            }.getOrDefault(PaymentType.SINGLE),
                            paidBy = paidBy,
                            distribution = distribution,
                            dateMillis = item.optLong("dateMillis", System.currentTimeMillis()),
                            editCount = item.optInt("editCount", 0).coerceAtLeast(0),
                            lastEditedAt = if (item.isNull("lastEditedAt")) null else item.optLong("lastEditedAt")
                        )
                    )
                }
            }

            val tripName = root.optString("tripName", "").take(100)
            AppSnapshot(
                tripName = tripName,
                tripLocked = root.optBoolean("tripLocked", false) && tripName.isNotBlank(),
                members = members,
                expenses = expenses,
                language = AppLanguage.fromCode(root.optString("language", "en"))
            )
        } catch (_: Exception) {
            AppSnapshot()
        }
    }

    fun save(snapshot: AppSnapshot) {
        val root = JSONObject().apply {
            put("tripName", snapshot.tripName.take(100))
            put("tripLocked", snapshot.tripLocked)
            put("language", snapshot.language.code)
            put("members", JSONArray(snapshot.members.take(75)))
            put("expenses", JSONArray().apply {
                snapshot.expenses.take(500).forEach { expense ->
                    put(JSONObject().apply {
                        put("id", expense.id)
                        put("title", expense.title.take(80))
                        put("details", expense.details.take(140))
                        put("amount", expense.amount)
                        put("paymentType", expense.paymentType.name)
                        put("paidBy", moneyMapToJson(expense.paidBy))
                        put("distribution", moneyMapToJson(expense.distribution))
                        put("dateMillis", expense.dateMillis)
                        put("editCount", expense.editCount)
                        if (expense.lastEditedAt == null) put("lastEditedAt", JSONObject.NULL)
                        else put("lastEditedAt", expense.lastEditedAt)
                    })
                }
            })
        }
        preferences.edit().putString(KEY_SNAPSHOT, root.toString()).apply()
    }

    fun clear() {
        preferences.edit().remove(KEY_SNAPSHOT).apply()
    }

    private fun moneyMapToJson(map: Map<String, Double>) = JSONObject().apply {
        map.forEach { (key, value) -> put(key, value) }
    }

    private fun readMoneyMap(json: JSONObject?): Map<String, Double> {
        if (json == null) return emptyMap()
        val result = linkedMapOf<String, Double>()
        val iterator = json.keys()
        while (iterator.hasNext()) {
            val key = iterator.next()
            val value = json.optDouble(key, 0.0)
            if (key.isNotBlank() && value.isFinite() && value in 0.0..1_000_000_000.0) {
                result[key] = value
            }
        }
        return result
    }

    private companion object {
        const val KEY_SNAPSHOT = "snapshot_json"
    }
}
