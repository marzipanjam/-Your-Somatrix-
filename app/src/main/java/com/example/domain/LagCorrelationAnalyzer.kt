package com.example.domain

import com.example.data.model.DailyLog
import com.example.data.model.DoseLog
import com.example.data.model.Intervention
import com.example.data.model.OnsetStatus
import com.example.data.model.TriggerEntry
import com.example.data.model.WeeklyCheckIn
import java.time.LocalDate
import kotlin.math.roundToInt

data class TriggerCorrelation(
    val triggerName: String,
    val occurrences: Int,
    val bestLagHours: Int,          // 0, 24, 48, or 72
    val avgSeverityAfterTrigger: Float,
    val baselineAvgSeverity: Float,
    val deltaSeverity: Float        // positive = worse flare after trigger
)

data class InterventionInsight(
    val interventionId: Long,
    val name: String,
    val dosage: String,
    val daysLogged: Int,
    val weeksReviewed: Int,
    val latestEffectiveness: Int?,
    val avgEffectiveness: Float?,
    val medianOnsetMinutes: Int?,
    val minOnsetMinutes: Int?,
    val maxOnsetMinutes: Int?,
    val noEffectCount: Int
)

data class EnvironmentalInsight(
    val label: String,
    val sampleCount: Int,
    val avgSeverity: Float
)

data class AnalysisSummary(
    val lagCorrelations: List<TriggerCorrelation>,
    val interventionInsights: List<InterventionInsight>,
    val pressureDropInsight: EnvironmentalInsight?,
    val pressureSteadyInsight: EnvironmentalInsight?,
    val moonInsights: List<EnvironmentalInsight>
)

object LagCorrelationAnalyzer {

    private val LAG_DAYS = listOf(0, 1, 2, 3) // 0h, 24h, 48h, 72h (crucial for PEM / delayed flares)

    fun analyze(
        dailyLogs: List<DailyLog>,
        triggers: List<TriggerEntry>,
        interventions: List<Intervention>,
        doseLogs: List<DoseLog>,
        weeklyCheckIns: List<WeeklyCheckIn>
    ): AnalysisSummary {
        val logMap = dailyLogs.associateBy { runCatching { LocalDate.parse(it.dateIso) }.getOrNull() }
            .filterKeys { it != null }
            .mapKeys { it.key!! }

        val overallBaseline = if (dailyLogs.isNotEmpty()) {
            dailyLogs.map { it.overallSeverity }.average().toFloat()
        } else 0f

        val triggersByName = triggers.groupBy { it.name }
        val lagCorrelations = triggersByName.mapNotNull { (name, list) ->
            val triggerDates = list.mapNotNull { runCatching { LocalDate.parse(it.dateIso) }.getOrNull() }.distinct()
            if (triggerDates.isEmpty()) return@mapNotNull null

            var bestLag = 0
            var bestAvg = overallBaseline
            var bestDelta = -99f

            LAG_DAYS.forEach { lagDays ->
                val severities = triggerDates.mapNotNull { d ->
                    logMap[d.plusDays(lagDays.toLong())]?.overallSeverity
                }
                if (severities.isNotEmpty()) {
                    val avg = severities.average().toFloat()
                    val delta = avg - overallBaseline
                    if (delta > bestDelta) {
                        bestDelta = delta
                        bestAvg = avg
                        bestLag = lagDays * 24
                    }
                }
            }

            if (bestDelta <= -90f) null
            else TriggerCorrelation(
                triggerName = name,
                occurrences = triggerDates.size,
                bestLagHours = bestLag,
                avgSeverityAfterTrigger = (bestAvg * 10f).roundToInt() / 10f,
                baselineAvgSeverity = (overallBaseline * 10f).roundToInt() / 10f,
                deltaSeverity = (bestDelta * 10f).roundToInt() / 10f
            )
        }.sortedByDescending { it.deltaSeverity }

        val dosesByIntervention = doseLogs.groupBy { it.interventionId }
        val reviewsByIntervention = weeklyCheckIns.groupBy { it.interventionId }

        val interventionInsights = interventions.map { iv ->
            val ivDoses = dosesByIntervention[iv.id].orEmpty()
            val feltMinutes = ivDoses
                .filter { it.onsetStatus == OnsetStatus.FELT.name && it.onsetMinutes != null }
                .mapNotNull { it.onsetMinutes }
                .sorted()
            val noEffectCount = ivDoses.count { it.onsetStatus == OnsetStatus.NO_EFFECT.name }
            val ivReviews = reviewsByIntervention[iv.id].orEmpty().sortedByDescending { it.weekNumber }

            InterventionInsight(
                interventionId = iv.id,
                name = iv.name,
                dosage = iv.dosage,
                daysLogged = ivDoses.map { it.dateIso }.distinct().size,
                weeksReviewed = ivReviews.size,
                latestEffectiveness = ivReviews.firstOrNull()?.effectivenessScore,
                avgEffectiveness = if (ivReviews.isNotEmpty()) ivReviews.map { it.effectivenessScore }.average().toFloat() else null,
                medianOnsetMinutes = if (feltMinutes.isNotEmpty()) feltMinutes[feltMinutes.size / 2] else null,
                minOnsetMinutes = feltMinutes.firstOrNull(),
                maxOnsetMinutes = feltMinutes.lastOrNull(),
                noEffectCount = noEffectCount
            )
        }.sortedByDescending { it.daysLogged }

        // Barometric pressure day-over-day delta correlation
        val sortedLogs = dailyLogs
            .filter { it.pressureHpa != null }
            .sortedBy { it.dateIso }
        val dropSev = mutableListOf<Int>()
        val steadySev = mutableListOf<Int>()
        for (i in 1 until sortedLogs.size) {
            val prev = sortedLogs[i - 1].pressureHpa ?: continue
            val curr = sortedLogs[i].pressureHpa ?: continue
            val delta = curr - prev
            if (delta <= -4f) dropSev += sortedLogs[i].overallSeverity
            else steadySev += sortedLogs[i].overallSeverity
        }
        val dropInsight = if (dropSev.isNotEmpty()) EnvironmentalInsight(
            "Pressure drop (≥4 hPa)", dropSev.size, dropSev.average().toFloat()
        ) else null
        val steadyInsight = if (steadySev.isNotEmpty()) EnvironmentalInsight(
            "Steady/rising pressure", steadySev.size, steadySev.average().toFloat()
        ) else null

        // Moon phase correlations
        val moonInsights = dailyLogs
            .filter { !it.moonPhaseName.isNullOrBlank() }
            .groupBy { it.moonPhaseName!! }
            .map { (phase, logs) ->
                EnvironmentalInsight(phase, logs.size, logs.map { it.overallSeverity }.average().toFloat())
            }
            .sortedByDescending { it.avgSeverity }

        return AnalysisSummary(
            lagCorrelations = lagCorrelations,
            interventionInsights = interventionInsights,
            pressureDropInsight = dropInsight,
            pressureSteadyInsight = steadyInsight,
            moonInsights = moonInsights
        )
    }
}
