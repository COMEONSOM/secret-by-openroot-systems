package com.openroot.travelmanager.model

import java.math.BigDecimal
import java.math.RoundingMode

const val MAX_EXPENSES = 500
const val MAX_MEMBERS = 75
const val MAX_AMOUNT = 1_000_000_000.0

/** A language choice persisted on the device. */
enum class AppLanguage(val code: String, val displayName: String) {
    ENGLISH("en", "English"),
    HINDI("hi", "हिन्दी"),
    BENGALI("bn", "বাংলা");

    companion object {
        fun fromCode(code: String?): AppLanguage = entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

enum class PaymentType { SINGLE, MULTIPLE }
enum class DistributionMode { AUTOMATIC, MANUAL }

data class ExpenseRecord(
    val id: String,
    val title: String,
    val details: String,
    val amount: Double,
    val paymentType: PaymentType,
    val paidBy: Map<String, Double>,
    val distribution: Map<String, Double>,
    val dateMillis: Long,
    val editCount: Int = 0,
    val lastEditedAt: Long? = null
)

data class AppSnapshot(
    val tripName: String = "",
    val tripLocked: Boolean = false,
    val members: List<String> = emptyList(),
    val expenses: List<ExpenseRecord> = emptyList(),
    val language: AppLanguage = AppLanguage.ENGLISH
)

data class NetContribution(
    val person: String,
    val paid: Double,
    val shouldPay: Double,
    val netBalance: Double
)

data class Settlement(
    val from: String,
    val to: String,
    val amount: Double
)

data class TripSummary(
    val tripName: String,
    val totalExpense: Double,
    val expenses: List<ExpenseRecord>,
    val contributions: List<NetContribution>,
    val settlements: List<Settlement>
)

object ExpenseCalculator {
    /** Splits an amount by paise so the returned values add up exactly to the input. */
    fun splitAmountExactly(amount: Double, count: Int): List<Double> {
        if (count <= 0) return emptyList()
        val cents = BigDecimal.valueOf(amount.coerceAtLeast(0.0))
            .multiply(BigDecimal(100))
            .setScale(0, RoundingMode.HALF_UP)
            .longValueExact()
        val base = cents / count
        val remainder = cents - base * count
        return List(count) { index -> (base + if (index < remainder) 1 else 0) / 100.0 }
    }

    fun summarize(expenses: List<ExpenseRecord>, members: List<String>, tripName: String): TripSummary {
        val paidTotals = linkedMapOf<String, Double>()
        val owedTotals = linkedMapOf<String, Double>()
        var total = 0.0

        expenses.forEach { expense ->
            expense.paidBy.forEach { (person, paid) ->
                paidTotals[person] = (paidTotals[person] ?: 0.0) + paid
                total += paid
            }
            expense.distribution.forEach { (person, owed) ->
                owedTotals[person] = (owedTotals[person] ?: 0.0) + owed
            }
        }

        val allPeople = linkedSetOf<String>().apply {
            addAll(members)
            addAll(paidTotals.keys)
            addAll(owedTotals.keys)
        }

        val contributions = allPeople.map { person ->
            val paid = paidTotals[person] ?: 0.0
            val shouldPay = owedTotals[person] ?: 0.0
            NetContribution(
                person = person,
                paid = paid,
                shouldPay = shouldPay,
                netBalance = roundMoney(paid - shouldPay)
            )
        }

        return TripSummary(
            tripName = tripName,
            totalExpense = roundMoney(total),
            expenses = expenses,
            contributions = contributions,
            settlements = createSettlements(contributions)
        )
    }

    private fun createSettlements(contributions: List<NetContribution>): List<Settlement> {
        data class Balance(val person: String, var amount: Double)

        val debtors = contributions
            .filter { it.netBalance < -0.005 }
            .map { Balance(it.person, it.netBalance) }
            .sortedBy { it.amount }
            .toMutableList()
        val creditors = contributions
            .filter { it.netBalance > 0.005 }
            .map { Balance(it.person, it.netBalance) }
            .sortedByDescending { it.amount }
            .toMutableList()

        val settlements = mutableListOf<Settlement>()
        var debtorIndex = 0
        var creditorIndex = 0

        while (debtorIndex < debtors.size && creditorIndex < creditors.size) {
            val debtor = debtors[debtorIndex]
            val creditor = creditors[creditorIndex]
            val amount = minOf(creditor.amount, kotlin.math.abs(debtor.amount))
            if (amount <= 0.009) break

            settlements += Settlement(debtor.person, creditor.person, roundMoney(amount))
            debtor.amount = roundMoney(debtor.amount + amount)
            creditor.amount = roundMoney(creditor.amount - amount)

            if (kotlin.math.abs(debtor.amount) < 0.01) debtorIndex++
            if (kotlin.math.abs(creditor.amount) < 0.01) creditorIndex++
        }
        return settlements
    }

    fun roundMoney(value: Double): Double = BigDecimal.valueOf(value)
        .setScale(2, RoundingMode.HALF_UP)
        .toDouble()
}
