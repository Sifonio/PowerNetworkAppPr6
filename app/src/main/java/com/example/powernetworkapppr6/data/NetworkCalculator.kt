package com.example.powernetworkapppr6.data

import kotlin.math.roundToInt

class NetworkCalculator {

    fun calculateLossesMw(currentA: Double, resistanceOhm: Double): Double {
        if (currentA < 0.0 || resistanceOhm < 0.0) return 0.0
        val rawMw = (currentA * currentA * resistanceOhm) / 1_000_000.0
        return (rawMw * 100.0).roundToInt() / 100.0
    }

    fun calculateEfficiencyPercent(inputPowerMw: Double, lossesMw: Double): Double {
        if (inputPowerMw <= 0.0) return 0.0
        val eff = ((inputPowerMw - lossesMw) / inputPowerMw) * 100.0
        return (eff.coerceIn(0.0, 100.0) * 100.0).roundToInt() / 100.0
    }

    fun evaluateLineStatus(loadPercent: Double): String = when {
        loadPercent < 0.0 -> "Некоректні дані"
        loadPercent > 90.0 -> "Перевантаження"
        loadPercent > 70.0 -> "Підвищене навантаження"
        else -> "Штатний режим"
    }
}