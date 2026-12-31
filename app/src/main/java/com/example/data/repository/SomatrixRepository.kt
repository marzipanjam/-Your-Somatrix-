package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.SomatrixDatabase
import com.example.data.model.CheckInDecision
import com.example.data.model.CheckInSlot
import com.example.data.model.CheckInSlotEntry
import com.example.data.model.ConditionCatalog
import com.example.data.model.DailyLog
import com.example.data.model.DoseLog
import com.example.data.model.EnergyPreset
import com.example.data.model.EvidenceEntry
import com.example.data.model.EvidenceSeedData
import com.example.data.model.Intervention
import com.example.data.model.InterventionStatus
import com.example.data.model.OnsetStatus
import com.example.data.model.PressureSource
import com.example.data.model.SymptomEntry
import com.example.data.model.TriggerEntry
import com.example.data.model.UserCondition
import com.example.data.model.WeeklyCheckIn
import com.example.domain.MoonPhaseCalculator
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import kotlin.math.max

class SomatrixRepository(private val db: SomatrixDatabase) {

    private val dao = db.somatrixDao()

    val conditions: Flow<List<UserCondition>> = dao.observeConditions()
    val dailyLogs: Flow<List<DailyLog>> = dao.observeAllDailyLogs()
    val checkInSlots: Flow<List<CheckInSlotEntry>> = dao.observeAllCheckInSlots()
    val symptoms: Flow<List<SymptomEntry>> = dao.observeAllSymptoms()
    val triggers: Flow<List<TriggerEntry>> = dao.observeAllTriggers()
    val interventions: Flow<List<Intervention>> = dao.observeInterventions()
    val doseLogs: Flow<List<DoseLog>> = dao.observeAllDoseLogs()
    val weeklyCheckIns: Flow<List<WeeklyCheckIn>> = dao.observeAllWeeklyCheckIns()
    val evidenceEntries: Flow<List<EvidenceEntry>> = dao.observeEvidence()

    suspend fun ensureSeeded() {
        val condEntities = ConditionCatalog.allConditions.map {
            UserCondition(
                code = it.code,
                name = it.name,
                category = it.category,
                geneticMarker = it.geneticMarker,
                isSelected = false
            )
        }
        dao.insertConditionsIgnore(condEntities)
        if (dao.countEvidence() < EvidenceSeedData.entries.size) {
            dao.insertEvidence(EvidenceSeedData.entries)
        }
    }

    suspend fun setConditionSelected(code: String, selected: Boolean) {
        dao.setConditionSelected(code, selected)
    }

    suspend fun applyQuickPreset(dateIso: String, preset: EnergyPreset) {
        val moon = MoonPhaseCalculator.calculate(LocalDate.parse(dateIso))
        val existing = dao.getDailyLogSync(dateIso)
        dao.upsertDailyLog(
            (existing ?: DailyLog(dateIso = dateIso)).copy(
                overallSeverity = preset.severity,
                energyPreset = preset.name,
                stabilityScore = existing?.stabilityScore ?: preset.stabilityHint,
                moonPhaseName = existing?.moonPhaseName ?: moon.phase.label,
                moonIlluminationPct = existing?.moonIlluminationPct ?: moon.illuminationPct,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveDailyMetrics(
        dateIso: String,
        overallSeverity: Int,
        stabilityScore: Int?,
        restingHr: Int?,
        hrvMs: Int?,
        sleepQuality: Int?,
        pressureHpa: Float?,
        pressureSource: PressureSource?,
        noteMarkup: String
    ) {
        val moon = MoonPhaseCalculator.calculate(LocalDate.parse(dateIso))
        val existing = dao.getDailyLogSync(dateIso)
        val now = System.currentTimeMillis()
        dao.upsertDailyLog(
            (existing ?: DailyLog(dateIso = dateIso)).copy(
                overallSeverity = overallSeverity.coerceIn(0, 10),
                stabilityScore = stabilityScore?.coerceIn(1, 5),
                restingHr = restingHr?.takeIf { it in 25..240 },
                hrvMs = hrvMs?.takeIf { it in 1..300 },
                sleepQuality = sleepQuality?.coerceIn(1, 5),
                pressureHpa = pressureHpa ?: existing?.pressureHpa,
                pressureSource = pressureSource?.name ?: existing?.pressureSource,
                pressureTimestampMillis = if (pressureHpa != null) now else existing?.pressureTimestampMillis,
                moonPhaseName = moon.phase.label,
                moonIlluminationPct = moon.illuminationPct,
                noteMarkup = noteMarkup,
                updatedAtMillis = now
            )
        )
    }

    suspend fun savePressureReading(dateIso: String, pressureHpa: Float, source: PressureSource) {
        val moon = MoonPhaseCalculator.calculate(LocalDate.parse(dateIso))
        val existing = dao.getDailyLogSync(dateIso)
        val now = System.currentTimeMillis()
        dao.upsertDailyLog(
            (existing ?: DailyLog(dateIso = dateIso)).copy(
                pressureHpa = pressureHpa,
                pressureSource = source.name,
                pressureTimestampMillis = now,
                moonPhaseName = existing?.moonPhaseName ?: moon.phase.label,
                moonIlluminationPct = existing?.moonIlluminationPct ?: moon.illuminationPct,
                updatedAtMillis = now
            )
        )
    }

    suspend fun saveDailyNote(dateIso: String, noteMarkup: String) {
        val moon = MoonPhaseCalculator.calculate(LocalDate.parse(dateIso))
        val existing = dao.getDailyLogSync(dateIso)
        dao.upsertDailyLog(
            (existing ?: DailyLog(dateIso = dateIso)).copy(
                noteMarkup = noteMarkup,
                moonPhaseName = existing?.moonPhaseName ?: moon.phase.label,
                moonIlluminationPct = existing?.moonIlluminationPct ?: moon.illuminationPct,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveSleepEntry(
        dateIso: String,
        sleepHours: Float?,
        sleepQuality: Int?,
        bedtimeMinutes: Int?,
        wakeMinutes: Int?,
        wakeUps: Int?
    ) {
        val moon = MoonPhaseCalculator.calculate(LocalDate.parse(dateIso))
        val existing = dao.getDailyLogSync(dateIso)
        dao.upsertDailyLog(
            (existing ?: DailyLog(dateIso = dateIso)).copy(
                sleepHours = sleepHours?.coerceIn(0f, 24f),
                sleepQuality = sleepQuality?.coerceIn(1, 5),
                sleepBedtimeMinutes = bedtimeMinutes,
                sleepWakeMinutes = wakeMinutes,
                sleepWakeUps = wakeUps?.coerceIn(0, 20),
                moonPhaseName = existing?.moonPhaseName ?: moon.phase.label,
                moonIlluminationPct = existing?.moonIlluminationPct ?: moon.illuminationPct,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveStabilityScore(dateIso: String, stabilityScore: Int?) {
        val moon = MoonPhaseCalculator.calculate(LocalDate.parse(dateIso))
        val existing = dao.getDailyLogSync(dateIso)
        dao.upsertDailyLog(
            (existing ?: DailyLog(dateIso = dateIso)).copy(
                stabilityScore = stabilityScore?.coerceIn(1, 5),
                moonPhaseName = existing?.moonPhaseName ?: moon.phase.label,
                moonIlluminationPct = existing?.moonIlluminationPct ?: moon.illuminationPct,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveCheckInSlot(
        dateIso: String,
        slot: CheckInSlot,
        severity: Int,
        stabilityScore: Int?,
        restingHr: Int?,
        hrvMs: Int?,
        sleepQuality: Int?,
        somaticTags: List<String>,
        noteMarkup: String,
        symptoms: List<Pair<String, Int>>, // name to 1..5
        triggers: List<Pair<String, Int>>  // name to 1..5
    ) = db.withTransaction {
        val existingSlot = dao.getSlotSync(dateIso, slot.name)
        dao.upsertCheckInSlot(
            CheckInSlotEntry(
                id = existingSlot?.id ?: 0L,
                dateIso = dateIso,
                slot = slot.name,
                severity = severity.coerceIn(0, 10),
                somaticCheckTags = somaticTags.joinToString(","),
                noteMarkup = noteMarkup,
                completedAtMillis = System.currentTimeMillis()
            )
        )

        val moon = MoonPhaseCalculator.calculate(LocalDate.parse(dateIso))
        val existingDay = dao.getDailyLogSync(dateIso)
        val mergedSeverity = max(existingDay?.overallSeverity ?: 0, severity.coerceIn(0, 10))
        dao.upsertDailyLog(
            (existingDay ?: DailyLog(dateIso = dateIso)).copy(
                overallSeverity = mergedSeverity,
                stabilityScore = stabilityScore?.coerceIn(1, 5) ?: existingDay?.stabilityScore,
                restingHr = restingHr?.takeIf { it in 25..240 } ?: existingDay?.restingHr,
                hrvMs = hrvMs?.takeIf { it in 1..300 } ?: existingDay?.hrvMs,
                sleepQuality = sleepQuality?.coerceIn(1, 5) ?: existingDay?.sleepQuality,
                moonPhaseName = moon.phase.label,
                moonIlluminationPct = moon.illuminationPct,
                noteMarkup = if (existingDay?.noteMarkup.isNullOrBlank()) noteMarkup else existingDay.noteMarkup,
                updatedAtMillis = System.currentTimeMillis()
            )
        )

        val presetSystemMap = ConditionCatalog.symptomPresets.toMap()
        symptoms.forEach { (name, sev) ->
            dao.insertSymptom(
                SymptomEntry(
                    dateIso = dateIso,
                    slot = slot.name,
                    name = name,
                    bodySystem = presetSystemMap[name] ?: "General",
                    severity = sev.coerceIn(1, 5)
                )
            )
        }
        val presetTriggerMap = ConditionCatalog.triggerPresets.toMap()
        triggers.forEach { (name, intensity) ->
            dao.insertTrigger(
                TriggerEntry(
                    dateIso = dateIso,
                    slot = slot.name,
                    name = name,
                    category = presetTriggerMap[name] ?: "General",
                    intensity = intensity.coerceIn(1, 5)
                )
            )
        }
    }

    suspend fun addSymptom(dateIso: String, slot: String?, name: String, bodySystem: String, severity: Int) {
        dao.insertSymptom(
            SymptomEntry(dateIso = dateIso, slot = slot, name = name, bodySystem = bodySystem, severity = severity.coerceIn(1, 5))
        )
    }

    suspend fun deleteSymptom(id: Long) = dao.deleteSymptom(id)

    suspend fun addTrigger(dateIso: String, slot: String?, name: String, category: String, intensity: Int) {
        dao.insertTrigger(
            TriggerEntry(dateIso = dateIso, slot = slot, name = name, category = category, intensity = intensity.coerceIn(1, 5))
        )
    }

    suspend fun deleteTrigger(id: Long) = dao.deleteTrigger(id)

    suspend fun createIntervention(
        name: String,
        category: String,
        dosage: String,
        frequency: String,
        timingNote: String,
        targetSymptoms: String,
        targetConditions: String,
        startDateIso: String = LocalDate.now().toString()
    ): Long {
        return dao.insertIntervention(
            Intervention(
                name = name.trim(),
                category = category,
                dosage = dosage.trim(),
                frequency = frequency.trim().ifBlank { "Daily" },
                timingNote = timingNote.trim(),
                targetSymptoms = targetSymptoms.trim(),
                targetConditions = targetConditions.trim(),
                startDateIso = startDateIso,
                status = InterventionStatus.ACTIVE.name
            )
        )
    }

    suspend fun updateInterventionStatus(intervention: Intervention, status: InterventionStatus) {
        dao.updateIntervention(intervention.copy(status = status.name))
    }

    suspend fun deleteIntervention(id: Long) {
        dao.deleteIntervention(id)
    }

    suspend fun logDose(
        interventionId: Long,
        dateIso: String,
        slot: String?,
        onsetMinutes: Int?,
        onsetStatus: OnsetStatus,
        note: String = ""
    ) = db.withTransaction {
        val now = System.currentTimeMillis()
        dao.insertDoseLog(
            DoseLog(
                interventionId = interventionId,
                dateIso = dateIso,
                slot = slot,
                takenAtMillis = now,
                onsetStatus = onsetStatus.name,
                onsetMinutes = if (onsetStatus == OnsetStatus.FELT) onsetMinutes else null,
                onsetRecordedAtMillis = if (onsetStatus != OnsetStatus.PENDING) now else null,
                note = note.trim()
            )
        )
        recomputeInterventionDayCount(interventionId)
    }

    suspend fun markDoseOnset(dose: DoseLog, status: OnsetStatus, customMinutes: Int? = null) {
        val now = System.currentTimeMillis()
        val elapsed = customMinutes ?: ((now - dose.takenAtMillis) / 60_000L).toInt().coerceAtLeast(1)
        dao.updateDoseLog(
            dose.copy(
                onsetStatus = status.name,
                onsetMinutes = if (status == OnsetStatus.FELT) elapsed else null,
                onsetRecordedAtMillis = now
            )
        )
    }

    suspend fun deleteDoseLog(dose: DoseLog) = db.withTransaction {
        dao.deleteDoseLog(dose.id)
        recomputeInterventionDayCount(dose.interventionId)
    }

    private suspend fun recomputeInterventionDayCount(interventionId: Long) {
        val intervention = dao.getInterventionSync(interventionId) ?: return
        val distinctDays = dao.getDoseLogsForInterventionSync(interventionId).map { it.dateIso }.distinct().size
        dao.updateIntervention(intervention.copy(daysLoggedTotal = distinctDays))
    }

    suspend fun submitWeeklyCheckIn(
        intervention: Intervention,
        effectivenessScore: Int,
        sideEffects: String,
        decision: CheckInDecision,
        notes: String,
        dateIso: String = LocalDate.now().toString()
    ) = db.withTransaction {
        val existingReviews = dao.getWeeklyCheckInsForInterventionSync(intervention.id)
        val weekNumber = (existingReviews.maxOfOrNull { it.weekNumber } ?: 0) + 1
        val onsetValues = dao.getDoseLogsForInterventionSync(intervention.id)
            .filter { it.onsetStatus == OnsetStatus.FELT.name && it.onsetMinutes != null }
            .mapNotNull { it.onsetMinutes }
            .sorted()
        val medianOnset = if (onsetValues.isNotEmpty()) {
            onsetValues[onsetValues.size / 2]
        } else null

        dao.insertWeeklyCheckIn(
            WeeklyCheckIn(
                interventionId = intervention.id,
                weekNumber = weekNumber,
                completedDateIso = dateIso,
                effectivenessScore = effectivenessScore.coerceIn(1, 5),
                medianOnsetMinutes = medianOnset,
                sideEffects = sideEffects.trim(),
                decision = decision.name,
                notes = notes.trim()
            )
        )

        val nextStatus = when (decision) {
            CheckInDecision.CONTINUE, CheckInDecision.ADJUST -> InterventionStatus.ACTIVE.name
            CheckInDecision.PAUSE -> InterventionStatus.PAUSED.name
            CheckInDecision.STOP -> InterventionStatus.STOPPED.name
        }
        dao.updateIntervention(
            intervention.copy(
                lastCheckInDateIso = dateIso,
                status = nextStatus
            )
        )
    }

    suspend fun getBackupSnapshot(): BackupSnapshot = BackupSnapshot(
        conditions = dao.getAllConditionsSyncFallback(),
        dailyLogs = dao.getAllDailyLogsSync(),
        checkInSlots = dao.getAllSlotsSync(),
        symptoms = dao.getAllSymptomsSync(),
        triggers = dao.getAllTriggersSync(),
        interventions = dao.getAllInterventionsSync(),
        doseLogs = dao.getAllDoseLogsSync(),
        weeklyCheckIns = dao.getAllWeeklyCheckInsSync()
    )

    suspend fun restoreFromSnapshot(snapshot: BackupSnapshot) = db.withTransaction {
        dao.clearDailyLogs()
        dao.clearCheckInSlots()
        dao.clearSymptoms()
        dao.clearTriggers()
        dao.clearInterventions()
        dao.clearDoseLogs()
        dao.clearWeeklyCheckIns()

        if (snapshot.conditions.isNotEmpty()) dao.upsertConditions(snapshot.conditions)
        snapshot.dailyLogs.forEach { dao.upsertDailyLog(it) }
        snapshot.checkInSlots.forEach { dao.upsertCheckInSlot(it) }
        snapshot.symptoms.forEach { dao.insertSymptom(it) }
        snapshot.triggers.forEach { dao.insertTrigger(it) }
        snapshot.interventions.forEach { dao.insertIntervention(it) }
        snapshot.doseLogs.forEach { dao.insertDoseLog(it) }
        snapshot.weeklyCheckIns.forEach { dao.insertWeeklyCheckIn(it) }
    }

    private suspend fun com.example.data.local.SomatrixDao.getAllConditionsSyncFallback(): List<UserCondition> {
        return ConditionCatalog.allConditions.map {
            UserCondition(it.code, it.name, it.category, it.geneticMarker, false)
        }
    }
}

data class BackupSnapshot(
    val conditions: List<UserCondition>,
    val dailyLogs: List<DailyLog>,
    val checkInSlots: List<CheckInSlotEntry>,
    val symptoms: List<SymptomEntry>,
    val triggers: List<TriggerEntry>,
    val interventions: List<Intervention>,
    val doseLogs: List<DoseLog>,
    val weeklyCheckIns: List<WeeklyCheckIn>
)
