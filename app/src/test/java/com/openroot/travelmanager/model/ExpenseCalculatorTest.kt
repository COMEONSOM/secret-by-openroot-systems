package com.openroot.travelmanager.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ExpenseCalculatorTest {
    @Test
    fun splitKeepsTheExactTotalToThePaisa() {
        val parts = ExpenseCalculator.splitAmountExactly(100.00, 3)
        assertEquals(100.00, parts.sum(), 0.0001)
        assertEquals(33.34, parts[0], 0.0001)
        assertEquals(33.33, parts[1], 0.0001)
        assertEquals(33.33, parts[2], 0.0001)
    }

    @Test
    fun summaryProducesTheExpectedNetBalancesAndSettlement() {
        val expense = ExpenseRecord(
            id = "test",
            title = "Taxi",
            details = "Station",
            amount = 100.0,
            paymentType = PaymentType.SINGLE,
            paidBy = mapOf("A" to 100.0),
            distribution = mapOf("A" to 50.0, "B" to 50.0),
            dateMillis = 0L
        )

        val summary = ExpenseCalculator.summarize(listOf(expense), listOf("A", "B"), "Weekend Trip")
        assertEquals(100.0, summary.totalExpense, 0.0001)
        assertEquals(50.0, summary.contributions.first { it.person == "A" }.netBalance, 0.0001)
        assertEquals(-50.0, summary.contributions.first { it.person == "B" }.netBalance, 0.0001)
        assertEquals(1, summary.settlements.size)
        assertEquals("B", summary.settlements.first().from)
        assertEquals("A", summary.settlements.first().to)
        assertEquals(50.0, summary.settlements.first().amount, 0.0001)
    }
}
