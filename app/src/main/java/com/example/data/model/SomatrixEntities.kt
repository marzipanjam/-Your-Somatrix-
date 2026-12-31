package com.example.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class CheckInSlot(val label: String, val shortLabel: String) {
    MORNING("Morning", "AM"),
    AFTERNOON("Afternoon", "MID"),
    EVENING("Evening", "PM"),
    NIGHT("Night (11p–2a)", "NGT")
}

enum class EnergyPreset(val label: String, val severity: Int, val stabilityHint: Int) {
    CALM("Calm", 1, 5),
    BASELINE("Baseline", 3, 4),
    FLARE("Flare", 6, 2),
    CRASH("Crash", 9, 1)
}

enum class InterventionCategory(val label: String) {
    SUPPLEMENT("Supplement"),
    MEDICATION("Medication"),
    PACING("Pacing / Rest"),
    PHYSICAL("Physical / Aid"),
    DIET("Diet / Hydration"),
    LIFESTYLE("Lifestyle")
}

enum class InterventionStatus(val label: String) {
    ACTIVE("Active"),
    PAUSED("Paused"),
    STOPPED("Stopped")
}

enum class OnsetStatus(val label: String) {
    PENDING("Pending"),
    FELT("Felt"),
    NO_EFFECT("No Effect")
}

enum class CheckInDecision(val label: String) {
    CONTINUE("Continue"),
    ADJUST("Adjust Dose"),
    PAUSE("Pause"),
    STOP("Stop")
}

enum class EvidenceTier(val label: String, val shortCode: String) {
    PEER_REVIEWED("Peer-Reviewed", "TIER 1"),
    CLINICAL_CONSENSUS("Clinical Consensus", "TIER 2"),
    COMMUNITY_SIGNAL("Community Signal", "TIER 3")
}

enum class EvidenceDirection(val label: String) {
    INTERVENTION("Helps"),
    TRIGGER("Trigger / Flare")
}

enum class CsvPreset(val label: String) {
    CLINICIAN_MINIMAL("Clinician Minimal"),
    FULL_TELEMETRY("Full Raw Telemetry")
}

enum class PressureSource(val label: String) {
    SENSOR("Hardware Sensor"),
    OPEN_METEO("Open-Meteo (1-Shot)"),
    MANUAL("Manual Entry")
}

@Entity(tableName = "user_conditions")
data class UserCondition(
    @PrimaryKey val code: String,
    val name: String,
    val category: String,
    val geneticMarker: String = "",
    val isSelected: Boolean = false
)

@Entity(tableName = "daily_logs")
data class DailyLog(
    @PrimaryKey val dateIso: String, // yyyy-MM-dd
    val overallSeverity: Int = 0,    // 0..10
    val energyPreset: String? = null,
    val stabilityScore: Int? = null, // 1..5 (manual Visible-style score)
    val restingHr: Int? = null,
    val hrvMs: Int? = null,
    val sleepQuality: Int? = null,   // 1..5
    val sleepHours: Float? = null,   // e.g. 7.5
    val sleepBedtimeMinutes: Int? = null,
    val sleepWakeMinutes: Int? = null,
    val sleepWakeUps: Int? = null,
    val pressureHpa: Float? = null,
    val pressureSource: String? = null,
    val pressureTimestampMillis: Long? = null,
    val moonPhaseName: String? = null,
    val moonIlluminationPct: Int? = null,
    val noteMarkup: String = "",
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "checkin_slots",
    indices = [Index(value = ["dateIso", "slot"], unique = true)]
)
data class CheckInSlotEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val slot: String, // CheckInSlot.name
    val severity: Int = 0, // 0..10
    val somaticCheckTags: String = "", // comma-separated interoception tags
    val noteMarkup: String = "",
    val completedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "symptom_entries",
    indices = [Index("dateIso")]
)
data class SymptomEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val slot: String? = null,
    val name: String,
    val bodySystem: String = "General",
    val severity: Int = 3, // 1..5
    val loggedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "trigger_entries",
    indices = [Index("dateIso")]
)
data class TriggerEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val slot: String? = null,
    val name: String,
    val category: String = "General",
    val intensity: Int = 3, // 1..5
    val loggedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "interventions")
data class Intervention(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String = InterventionCategory.SUPPLEMENT.name,
    val dosage: String = "",
    val frequency: String = "Daily",
    val timingNote: String = "",
    val targetSymptoms: String = "",   // comma-separated
    val targetConditions: String = "", // comma-separated
    val startDateIso: String,
    val status: String = InterventionStatus.ACTIVE.name,
    val lastCheckInDateIso: String? = null,
    val daysLoggedTotal: Int = 0,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "dose_logs",
    indices = [Index("interventionId"), Index("dateIso")]
)
data class DoseLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val interventionId: Long,
    val dateIso: String,
    val slot: String? = null,
    val takenAtMillis: Long = System.currentTimeMillis(),
    val onsetStatus: String = OnsetStatus.PENDING.name,
    val onsetMinutes: Int? = null,
    val onsetRecordedAtMillis: Long? = null,
    val note: String = ""
)

@Entity(
    tableName = "weekly_checkins",
    indices = [Index("interventionId")]
)
data class WeeklyCheckIn(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val interventionId: Long,
    val weekNumber: Int,
    val completedDateIso: String,
    val effectivenessScore: Int, // 1=Worsened, 2=No change, 3=Mild, 4=Moderate, 5=Strong
    val medianOnsetMinutes: Int? = null,
    val sideEffects: String = "",
    val decision: String = CheckInDecision.CONTINUE.name,
    val notes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "evidence_entries")
data class EvidenceEntry(
    @PrimaryKey val id: String,
    val title: String,
    val itemName: String,
    val direction: String,      // EvidenceDirection.name
    val tier: String,           // EvidenceTier.name
    val conditionTags: String,  // comma-separated
    val symptomTags: String,    // comma-separated
    val summary: String,
    val practicalNote: String,
    val sourceOrigin: String
)
