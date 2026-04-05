package ca.uwaterloo.utils

import kotlin.test.Test
import kotlin.test.assertEquals

class CurrencyUtilsTest {

    @Test
    fun formatsWholeNumber() {
        assertEquals("100.00", formatCurrency(100.0))
    }

    @Test
    fun formatsZero() {
        assertEquals("0.00", formatCurrency(0.0))
    }

    @Test
    fun formatsSingleDecimalPlace() {
        assertEquals("49.50", formatCurrency(49.5))
    }

    @Test
    fun formatsTwoDecimalPlaces() {
        assertEquals("12.99", formatCurrency(12.99))
    }

    @Test
    fun roundsDownThirdDecimalBelow5() {
        assertEquals("9.99", formatCurrency(9.994))
    }

    @Test
    fun roundsUpThirdDecimalWhenExact() {
        // 19.999 rounds to 20.00 because 19.999 * 100 = 1999.9 rounds to 2000
        assertEquals("20.00", formatCurrency(19.999))
    }

    @Test
    fun formatsLargeWholeNumber() {
        assertEquals("100000.00", formatCurrency(100000.0))
    }

    @Test
    fun formatsSmallFractionalAmount() {
        assertEquals("0.01", formatCurrency(0.01))
    }

    @Test
    fun handlesPrecisionEdgeCase() {
        // 0.1 + 0.2 = 0.30000000000000004 in floating point
        assertEquals("0.30", formatCurrency(0.1 + 0.2))
    }
}
