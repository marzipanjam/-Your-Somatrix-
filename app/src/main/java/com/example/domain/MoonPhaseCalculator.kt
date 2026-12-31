package com.example.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt

enum class MoonPhase(val label: String, val shortLabel: String, val glyph: String) {
    NEW("New Moon", "NEW", "●"),
    WAXING_CRESCENT("Waxing Crescent", "WAX CR", "◐"),
    FIRST_QUARTER("First Quarter", "1Q", "◐"),
    WAXING_GIBBOUS("Waxing Gibbous", "WAX GB", "◔"),
    FULL("Full Moon", "FULL", "○"),
    WANING_GIBBOUS("Waning Gibbous", "WAN GB", "◕"),
    LAST_QUARTER("Last Quarter", "3Q", "◑"),
    WANING_CRESCENT("Waning Crescent", "WAN CR", "◑")
}

data class MoonPhaseInfo(
    val phase: MoonPhase,
    val cycleFraction: Double, // 0.0 (New) .. 0.5 (Full) .. 1.0
    val illuminationPct: Int
)

/**
 * Pure offline mathematical synodic moon phase calculation.
 * Zero network, zero location, zero permissions.
 */
object MoonPhaseCalculator {

    private const val SYNODIC_MONTH = 29.530588853
    // Known astronomical New Moon: 2000-01-06
    private val REFERENCE_NEW_MOON: LocalDate = LocalDate.of(2000, 1, 6)

    fun calculate(date: LocalDate): MoonPhaseInfo {
        val daysSince = ChronoUnit.DAYS.between(REFERENCE_NEW_MOON, date).toDouble() + 0.5
        val rawMod = daysSince % SYNODIC_MONTH
        val phaseDays = if (rawMod < 0) rawMod + SYNODIC_MONTH else rawMod
        val fraction = phaseDays / SYNODIC_MONTH

        val illumination = ((1.0 - cos(2.0 * PI * fraction)) / 2.0 * 100.0).roundToInt().coerceIn(0, 100)

        val phase = when {
            fraction < 0.0625 || fraction >= 0.9375 -> MoonPhase.NEW
            fraction < 0.1875 -> MoonPhase.WAXING_CRESCENT
            fraction < 0.3125 -> MoonPhase.FIRST_QUARTER
            fraction < 0.4375 -> MoonPhase.WAXING_GIBBOUS
            fraction < 0.5625 -> MoonPhase.FULL
            fraction < 0.6875 -> MoonPhase.WANING_GIBBOUS
            fraction < 0.8125 -> MoonPhase.LAST_QUARTER
            else -> MoonPhase.WANING_CRESCENT
        }

        return MoonPhaseInfo(phase = phase, cycleFraction = fraction, illuminationPct = illumination)
    }
}
