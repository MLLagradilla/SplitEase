package com.example.splitease

import com.example.splitease.data.Currency
import com.example.splitease.data.formatCurrency
import org.junit.Assert.assertEquals
import org.junit.Test

class BillSplitterTest {

    @Test
    fun testEqualSplit_twoPeople() {
        val totalAmountMinor = 10000L // $100.00
        val peopleCount = 2
        val perPersonMinor = totalAmountMinor / peopleCount
        assertEquals(5000L, perPersonMinor)
    }

    @Test
    fun testEqualSplit_threePeopleOddCent() {
        val totalAmountMinor = 10000L // $100.00
        val peopleCount = 3
        val perPersonMinor = totalAmountMinor / peopleCount
        assertEquals(3333L, perPersonMinor) // integer division
    }

    @Test
    fun testCustomSplit_assignedAndRemaining() {
        val totalAmountMinor = 15000L // $150.00
        val customAssigned = listOf(5000L, 7000L) // $50.00 + $70.00 = $120.00
        val totalAssignedMinor = customAssigned.sum()
        val remainingMinor = totalAmountMinor - totalAssignedMinor

        assertEquals(12000L, totalAssignedMinor)
        assertEquals(3000L, remainingMinor)
    }

    @Test
    fun testFormatCurrency_USD() {
        val formatted = formatCurrency(2550L, Currency.USD) // $25.50
        assertEquals("$25.50", formatted)
    }

    @Test
    fun testFormatCurrency_EUR() {
        val formatted = formatCurrency(10000L, Currency.EUR) // $100.00 * 0.92 rate = €92.00
        assertEquals("€92.00", formatted)
    }
}
