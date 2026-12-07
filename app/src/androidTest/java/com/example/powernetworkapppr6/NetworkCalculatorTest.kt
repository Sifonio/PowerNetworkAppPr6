package com.example.powernetworkapppr6

import com.example.powernetworkapppr6.data.NetworkCalculator
import org.junit.Assert.assertEquals
import org.junit.Test


class NetworkCalculatorTest {

    private val calculator = NetworkCalculator()

    @Test
    fun calculateLossesMw_validValues_returnsExpectedLosses() {
        // I = 1000 A, R = 10 Ом -> (1_000_000 * 10) / 1_000_000 = 10.0 МВт
        val result = calculator.calculateLossesMw(1000.0, 10.0)
        assertEquals(10.0, result, 0.01)
    }

    @Test
    fun calculateLossesMw_negativeInput_returnsZero() {
        assertEquals(0.0, calculator.calculateLossesMw(-500.0, 10.0), 0.01)
    }

    @Test
    fun calculateEfficiencyPercent_validValues_returnsCorrectPercentage() {
        // Вхід 200 МВт, втрати 10 МВт -> ККД = 95%
        val eff = calculator.calculateEfficiencyPercent(200.0, 10.0)
        assertEquals(95.0, eff, 0.01)
    }

    @Test
    fun calculateEfficiencyPercent_zeroPower_returnsZero() {
        assertEquals(0.0, calculator.calculateEfficiencyPercent(0.0, 5.0), 0.01)
    }

    @Test
    fun evaluateLineStatus_boundaryConditions_returnsExpectedStatuses() {
        assertEquals("Штатний режим", calculator.evaluateLineStatus(60.0))
        assertEquals("Підвищене навантаження", calculator.evaluateLineStatus(80.0))
        assertEquals("Перевантаження", calculator.evaluateLineStatus(95.0))
        assertEquals("Некоректні дані", calculator.evaluateLineStatus(-5.0))
    }
}