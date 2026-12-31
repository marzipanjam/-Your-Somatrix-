package com.example.domain

import com.example.data.model.CheckInSlotEntry
import com.example.data.model.CsvPreset
import com.example.data.model.DailyLog
import com.example.data.model.DoseLog
import com.example.data.model.Intervention
import com.example.data.model.SymptomEntry
import com.example.data.model.TriggerEntry
import com.example.data.model.UserCondition
import com.example.data.model.WeeklyCheckIn
import com.example.data.repository.BackupSnapshot
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Generates RFC 4180 UTF-8 (+ BOM) CSV exports for Excel / Sheets / Numbers / LibreOffice,
 * printable 1-page Clinician Summaries, and full local JSON backup/restore payloads.
 */
object ExportFormatter {

    private const val UTF8_BOM = "\uFEFF"
    private val dateTimeFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

    private fun csvEscape(value: Any?): String {
        val raw = value?.toString() ?: ""
        val needsQuotes = raw.contains(',') || raw.contains('"') || raw.contains('\n') || raw.contains('\r')
        return if (needsQuotes) "\"${raw.replace("\"", "\"\"")}\"" else raw
    }

    fun buildDailyLogCsv(
        preset: CsvPreset,
        daysBack: Int?,
        dailyLogs: List<DailyLog>,
        slots: List<CheckInSlotEntry>,
        symptoms: List<SymptomEntry>,
        triggers: List<TriggerEntry>,
        doses: List<DoseLog>,
        interventions: List<Intervention>
    ): String {
        val cutoff = daysBack?.let { LocalDate.now().minusDays(it.toLong()) }
        val filteredLogs = dailyLogs
            .filter { cutoff == null || runCatching { !LocalDate.parse(it.dateIso).isBefore(cutoff) }.getOrDefault(true) }
            .sortedBy { it.dateIso }

        val slotsByDate = slots.groupBy { it.dateIso }
        val symByDate = symptoms.groupBy { it.dateIso }
        val trigByDate = triggers.groupBy { it.dateIso }
        val ivName = interventions.associate { it.id to it.name }
        val doseByDate = doses.groupBy { it.dateIso }

        val sb = StringBuilder(UTF8_BOM)
        if (preset == CsvPreset.CLINICIAN_MINIMAL) {
            sb.appendLine("Date,Overall Severity (0-10),Stability Score (1-5),RHR (bpm),HRV (ms),Sleep (1-5),Top Symptoms,Triggers,Interventions & Onset (min),Notes")
            filteredLogs.forEach { log ->
                val syms = symByDate[log.dateIso].orEmpty().joinToString("; ") { "${it.name} (${it.severity}/5)" }
                val trigs = trigByDate[log.dateIso].orEmpty().joinToString("; ") { it.name }
                val ds = doseByDate[log.dateIso].orEmpty().joinToString("; ") { d ->
                    val name = ivName[d.interventionId] ?: "Intervention"
                    val onset = d.onsetMinutes?.let { " [${it}m]" } ?: ""
                    "$name$onset"
                }
                val plainNote = RichTextMarkup.toPlainText(log.noteMarkup)
                sb.appendLine(
                    listOf(
                        log.dateIso,
                        log.overallSeverity,
                        log.stabilityScore ?: "",
                        log.restingHr ?: "",
                        log.hrvMs ?: "",
                        log.sleepQuality ?: "",
                        syms,
                        trigs,
                        ds,
                        plainNote
                    ).joinToString(",") { csvEscape(it) }
                )
            }
        } else {
            sb.appendLine("Date,Overall Severity (0-10),Energy Preset,Stability Score (1-5),RHR (bpm),HRV (ms),Sleep (1-5),Sleep Hours,Sleep Wake-Ups,Pressure (hPa),Pressure Source,Moon Phase,Moon Illumination (%),Check-In Slots Completed,Night Bridge Window,Somatic Check Tags,Symptoms (Severity/5),Triggers (Intensity/5),Doses & Onset Minutes,Notes (Plain Text)")
            filteredLogs.forEach { log ->
                val daySlots = slotsByDate[log.dateIso].orEmpty()
                val slotNames = daySlots.joinToString("/") { it.slot }
                val hasNight = daySlots.any { it.slot == "NIGHT" }
                val nightBridge = if (hasNight) {
                    val nextDay = runCatching { LocalDate.parse(log.dateIso).plusDays(1).toString() }.getOrDefault("")
                    "${log.dateIso} 23:00 ↔ $nextDay 02:00"
                } else ""
                val somaticTags = daySlots.flatMap { it.somaticCheckTags.split(",") }.filter { it.isNotBlank() }.distinct().joinToString("; ")
                val syms = symByDate[log.dateIso].orEmpty().joinToString("; ") { "${it.name} (${it.severity}/5)" }
                val trigs = trigByDate[log.dateIso].orEmpty().joinToString("; ") { "${it.name} (${it.intensity}/5)" }
                val ds = doseByDate[log.dateIso].orEmpty().joinToString("; ") { d ->
                    val name = ivName[d.interventionId] ?: "Intervention"
                    val onset = when {
                        d.onsetMinutes != null -> "onset ${d.onsetMinutes}m"
                        else -> d.onsetStatus.lowercase()
                    }
                    "$name ($onset)"
                }
                val plainNote = RichTextMarkup.toPlainText(log.noteMarkup)
                sb.appendLine(
                    listOf(
                        log.dateIso,
                        log.overallSeverity,
                        log.energyPreset ?: "",
                        log.stabilityScore ?: "",
                        log.restingHr ?: "",
                        log.hrvMs ?: "",
                        log.sleepQuality ?: "",
                        log.sleepHours ?: "",
                        log.sleepWakeUps ?: "",
                        log.pressureHpa ?: "",
                        log.pressureSource ?: "",
                        log.moonPhaseName ?: "",
                        log.moonIlluminationPct ?: "",
                        slotNames,
                        nightBridge,
                        somaticTags,
                        syms,
                        trigs,
                        ds,
                        plainNote
                    ).joinToString(",") { csvEscape(it) }
                )
            }
        }
        return sb.toString()
    }

    fun buildInterventionsCsv(
        interventions: List<Intervention>,
        doses: List<DoseLog>,
        reviews: List<WeeklyCheckIn>
    ): String {
        val sb = StringBuilder(UTF8_BOM)
        sb.appendLine("Intervention,Category,Dosage,Frequency,Start Date,Status,Total Days Logged,Week #,Review Date,Effectiveness (1-5),Median Onset (min),Side Effects,Decision,Notes")
        val reviewMap = reviews.groupBy { it.interventionId }
        val doseMap = doses.groupBy { it.interventionId }

        interventions.forEach { iv ->
            val ivReviews = reviewMap[iv.id].orEmpty().sortedBy { it.weekNumber }
            val ivDoses = doseMap[iv.id].orEmpty()
            val onsetMedian = ivDoses.mapNotNull { it.onsetMinutes }.sorted().let { if (it.isEmpty()) null else it[it.size / 2] }

            if (ivReviews.isEmpty()) {
                sb.appendLine(
                    listOf(
                        iv.name, iv.category, iv.dosage, iv.frequency, iv.startDateIso,
                        iv.status, iv.daysLoggedTotal, "", "", "", onsetMedian ?: "", "", "", ""
                    ).joinToString(",") { csvEscape(it) }
                )
            } else {
                ivReviews.forEach { r ->
                    sb.appendLine(
                        listOf(
                            iv.name, iv.category, iv.dosage, iv.frequency, iv.startDateIso,
                            iv.status, iv.daysLoggedTotal, r.weekNumber, r.completedDateIso,
                            r.effectivenessScore, r.medianOnsetMinutes ?: onsetMedian ?: "",
                            r.sideEffects, r.decision, r.notes
                        ).joinToString(",") { csvEscape(it) }
                    )
                }
            }
        }
        return sb.toString()
    }

    fun buildClinicianSummaryText(
        conditions: List<UserCondition>,
        dailyLogs: List<DailyLog>,
        analysis: AnalysisSummary,
        daysBack: Int?
    ): String {
        val cutoff = daysBack?.let { LocalDate.now().minusDays(it.toLong()) }
        val logs = dailyLogs.filter { cutoff == null || runCatching { !LocalDate.parse(it.dateIso).isBefore(cutoff) }.getOrDefault(true) }
        val generated = Instant.now().atZone(ZoneId.systemDefault()).format(dateTimeFmt)
        val selected = conditions.filter { it.isSelected }

        val sb = StringBuilder()
        sb.appendLine("SOMATRIX — PATIENT-LOGGED CLINICIAN SUMMARY")
        sb.appendLine("Generated: $generated | Window: ${daysBack?.let { "Last $it days" } ?: "All time"}")
        sb.appendLine("Note: Observational self-tracking for clinical discussion; not a diagnosis.")
        sb.appendLine("============================================================")
        sb.appendLine()
        sb.appendLine("CONDITIONS & GENETIC MARKERS")
        if (selected.isEmpty()) {
            sb.appendLine("  (None selected yet)")
        } else {
            selected.forEach {
                val marker = if (it.geneticMarker.isNotBlank()) " [${it.geneticMarker}]" else ""
                sb.appendLine("  • ${it.name}$marker")
            }
        }
        sb.appendLine()
        sb.appendLine("OVERVIEW METRICS (${logs.size} days logged)")
        if (logs.isNotEmpty()) {
            val avgSev = "%.1f".format(logs.map { it.overallSeverity }.average())
            val flareDays = logs.count { it.overallSeverity >= 6 }
            val avgStab = logs.mapNotNull { it.stabilityScore }.takeIf { it.isNotEmpty() }?.average()?.let { "%.1f/5".format(it) } ?: "—"
            val avgHr = logs.mapNotNull { it.restingHr }.takeIf { it.isNotEmpty() }?.average()?.toInt()?.let { "$it bpm" } ?: "—"
            val avgHrv = logs.mapNotNull { it.hrvMs }.takeIf { it.isNotEmpty() }?.average()?.toInt()?.let { "$it ms" } ?: "—"
            sb.appendLine("  Avg Severity: $avgSev/10 | Flare Days (≥6/10): $flareDays")
            sb.appendLine("  Avg Stability Score: $avgStab | Avg RHR: $avgHr | Avg HRV: $avgHrv")
        } else {
            sb.appendLine("  No daily logs recorded in this window.")
        }
        sb.appendLine()
        sb.appendLine("INTERVENTION TRIALS & ONSET TIME")
        if (analysis.interventionInsights.isEmpty()) {
            sb.appendLine("  No interventions tracked yet.")
        } else {
            analysis.interventionInsights.forEach { ins ->
                val eff = ins.latestEffectiveness?.let { "$it/5" } ?: "pending"
                val onset = ins.medianOnsetMinutes?.let { "median ${it}m (${ins.minOnsetMinutes}–${ins.maxOnsetMinutes}m)" } ?: "no onset recorded"
                sb.appendLine("  • ${ins.name} ${ins.dosage}: ${ins.daysLogged}d logged | Effectiveness: $eff | Onset: $onset")
            }
        }
        sb.appendLine()
        sb.appendLine("TOP TRIGGER-FLARE LAG CORRELATIONS (0–72h)")
        if (analysis.lagCorrelations.isEmpty()) {
            sb.appendLine("  Log triggers and daily severity to compute lag offsets.")
        } else {
            analysis.lagCorrelations.take(6).forEach { c ->
                val sign = if (c.deltaSeverity >= 0) "+" else ""
                sb.appendLine("  • ${c.triggerName} (+${c.bestLagHours}h lag, n=${c.occurrences}): avg ${c.avgSeverityAfterTrigger}/10 ($sign${c.deltaSeverity} vs baseline)")
            }
        }
        analysis.pressureDropInsight?.let {
            sb.appendLine("  • Barometric drops (≥4 hPa, n=${it.sampleCount}): avg ${"%.1f".format(it.avgSeverity)}/10")
        }
        return sb.toString()
    }

    fun toJsonBackup(snapshot: BackupSnapshot): String {
        val root = JSONObject()
        root.put("app", "Somatrix")
        root.put("schemaVersion", 1)
        root.put("exportedAtMillis", System.currentTimeMillis())

        root.put("conditions", JSONArray().apply {
            snapshot.conditions.forEach { c ->
                put(JSONObject().apply {
                    put("code", c.code); put("name", c.name); put("category", c.category)
                    put("geneticMarker", c.geneticMarker); put("isSelected", c.isSelected)
                })
            }
        })
        root.put("dailyLogs", JSONArray().apply {
            snapshot.dailyLogs.forEach { d ->
                put(JSONObject().apply {
                    put("dateIso", d.dateIso); put("overallSeverity", d.overallSeverity)
                    put("energyPreset", d.energyPreset ?: JSONObject.NULL)
                    put("stabilityScore", d.stabilityScore ?: JSONObject.NULL)
                    put("restingHr", d.restingHr ?: JSONObject.NULL)
                    put("hrvMs", d.hrvMs ?: JSONObject.NULL)
                    put("sleepQuality", d.sleepQuality ?: JSONObject.NULL)
                    put("sleepHours", d.sleepHours?.toDouble() ?: JSONObject.NULL)
                    put("sleepBedtimeMinutes", d.sleepBedtimeMinutes ?: JSONObject.NULL)
                    put("sleepWakeMinutes", d.sleepWakeMinutes ?: JSONObject.NULL)
                    put("sleepWakeUps", d.sleepWakeUps ?: JSONObject.NULL)
                    put("pressureHpa", d.pressureHpa?.toDouble() ?: JSONObject.NULL)
                    put("pressureSource", d.pressureSource ?: JSONObject.NULL)
                    put("pressureTimestampMillis", d.pressureTimestampMillis ?: JSONObject.NULL)
                    put("moonPhaseName", d.moonPhaseName ?: JSONObject.NULL)
                    put("moonIlluminationPct", d.moonIlluminationPct ?: JSONObject.NULL)
                    put("noteMarkup", d.noteMarkup)
                    put("updatedAtMillis", d.updatedAtMillis)
                })
            }
        })
        root.put("checkInSlots", JSONArray().apply {
            snapshot.checkInSlots.forEach { s ->
                put(JSONObject().apply {
                    put("id", s.id); put("dateIso", s.dateIso); put("slot", s.slot)
                    put("severity", s.severity); put("somaticCheckTags", s.somaticCheckTags)
                    put("noteMarkup", s.noteMarkup); put("completedAtMillis", s.completedAtMillis)
                })
            }
        })
        root.put("symptoms", JSONArray().apply {
            snapshot.symptoms.forEach { s ->
                put(JSONObject().apply {
                    put("id", s.id); put("dateIso", s.dateIso); put("slot", s.slot ?: JSONObject.NULL)
                    put("name", s.name); put("bodySystem", s.bodySystem)
                    put("severity", s.severity); put("loggedAtMillis", s.loggedAtMillis)
                })
            }
        })
        root.put("triggers", JSONArray().apply {
            snapshot.triggers.forEach { t ->
                put(JSONObject().apply {
                    put("id", t.id); put("dateIso", t.dateIso); put("slot", t.slot ?: JSONObject.NULL)
                    put("name", t.name); put("category", t.category)
                    put("intensity", t.intensity); put("loggedAtMillis", t.loggedAtMillis)
                })
            }
        })
        root.put("interventions", JSONArray().apply {
            snapshot.interventions.forEach { iv ->
                put(JSONObject().apply {
                    put("id", iv.id); put("name", iv.name); put("category", iv.category)
                    put("dosage", iv.dosage); put("frequency", iv.frequency); put("timingNote", iv.timingNote)
                    put("targetSymptoms", iv.targetSymptoms); put("targetConditions", iv.targetConditions)
                    put("startDateIso", iv.startDateIso); put("status", iv.status)
                    put("lastCheckInDateIso", iv.lastCheckInDateIso ?: JSONObject.NULL)
                    put("daysLoggedTotal", iv.daysLoggedTotal); put("createdAtMillis", iv.createdAtMillis)
                })
            }
        })
        root.put("doseLogs", JSONArray().apply {
            snapshot.doseLogs.forEach { d ->
                put(JSONObject().apply {
                    put("id", d.id); put("interventionId", d.interventionId); put("dateIso", d.dateIso)
                    put("slot", d.slot ?: JSONObject.NULL); put("takenAtMillis", d.takenAtMillis)
                    put("onsetStatus", d.onsetStatus); put("onsetMinutes", d.onsetMinutes ?: JSONObject.NULL)
                    put("onsetRecordedAtMillis", d.onsetRecordedAtMillis ?: JSONObject.NULL)
                    put("note", d.note)
                })
            }
        })
        root.put("weeklyCheckIns", JSONArray().apply {
            snapshot.weeklyCheckIns.forEach { w ->
                put(JSONObject().apply {
                    put("id", w.id); put("interventionId", w.interventionId); put("weekNumber", w.weekNumber)
                    put("completedDateIso", w.completedDateIso); put("effectivenessScore", w.effectivenessScore)
                    put("medianOnsetMinutes", w.medianOnsetMinutes ?: JSONObject.NULL)
                    put("sideEffects", w.sideEffects); put("decision", w.decision)
                    put("notes", w.notes); put("createdAtMillis", w.createdAtMillis)
                })
            }
        })
        return root.toString(2)
    }

    fun parseJsonBackup(jsonString: String): BackupSnapshot {
        val root = JSONObject(jsonString)
        val conditions = mutableListOf<UserCondition>()
        root.optJSONArray("conditions")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                conditions += UserCondition(
                    code = o.getString("code"),
                    name = o.getString("name"),
                    category = o.optString("category"),
                    geneticMarker = o.optString("geneticMarker"),
                    isSelected = o.optBoolean("isSelected", false)
                )
            }
        }
        val dailyLogs = mutableListOf<DailyLog>()
        root.optJSONArray("dailyLogs")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                dailyLogs += DailyLog(
                    dateIso = o.getString("dateIso"),
                    overallSeverity = o.optInt("overallSeverity", 0),
                    energyPreset = if (o.isNull("energyPreset")) null else o.optString("energyPreset"),
                    stabilityScore = if (o.isNull("stabilityScore")) null else o.optInt("stabilityScore"),
                    restingHr = if (o.isNull("restingHr")) null else o.optInt("restingHr"),
                    hrvMs = if (o.isNull("hrvMs")) null else o.optInt("hrvMs"),
                    sleepQuality = if (o.isNull("sleepQuality")) null else o.optInt("sleepQuality"),
                    sleepHours = if (o.isNull("sleepHours")) null else o.optDouble("sleepHours").toFloat(),
                    sleepBedtimeMinutes = if (o.isNull("sleepBedtimeMinutes")) null else o.optInt("sleepBedtimeMinutes"),
                    sleepWakeMinutes = if (o.isNull("sleepWakeMinutes")) null else o.optInt("sleepWakeMinutes"),
                    sleepWakeUps = if (o.isNull("sleepWakeUps")) null else o.optInt("sleepWakeUps"),
                    pressureHpa = if (o.isNull("pressureHpa")) null else o.optDouble("pressureHpa").toFloat(),
                    pressureSource = if (o.isNull("pressureSource")) null else o.optString("pressureSource"),
                    pressureTimestampMillis = if (o.isNull("pressureTimestampMillis")) null else o.optLong("pressureTimestampMillis"),
                    moonPhaseName = if (o.isNull("moonPhaseName")) null else o.optString("moonPhaseName"),
                    moonIlluminationPct = if (o.isNull("moonIlluminationPct")) null else o.optInt("moonIlluminationPct"),
                    noteMarkup = o.optString("noteMarkup", ""),
                    updatedAtMillis = o.optLong("updatedAtMillis", System.currentTimeMillis())
                )
            }
        }
        val slots = mutableListOf<CheckInSlotEntry>()
        root.optJSONArray("checkInSlots")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                slots += CheckInSlotEntry(
                    id = o.optLong("id", 0L), dateIso = o.getString("dateIso"), slot = o.getString("slot"),
                    severity = o.optInt("severity", 0), somaticCheckTags = o.optString("somaticCheckTags", ""),
                    noteMarkup = o.optString("noteMarkup", ""), completedAtMillis = o.optLong("completedAtMillis", 0L)
                )
            }
        }
        val symptoms = mutableListOf<SymptomEntry>()
        root.optJSONArray("symptoms")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                symptoms += SymptomEntry(
                    id = o.optLong("id", 0L), dateIso = o.getString("dateIso"),
                    slot = if (o.isNull("slot")) null else o.optString("slot"),
                    name = o.getString("name"), bodySystem = o.optString("bodySystem", "General"),
                    severity = o.optInt("severity", 3), loggedAtMillis = o.optLong("loggedAtMillis", 0L)
                )
            }
        }
        val triggers = mutableListOf<TriggerEntry>()
        root.optJSONArray("triggers")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                triggers += TriggerEntry(
                    id = o.optLong("id", 0L), dateIso = o.getString("dateIso"),
                    slot = if (o.isNull("slot")) null else o.optString("slot"),
                    name = o.getString("name"), category = o.optString("category", "General"),
                    intensity = o.optInt("intensity", 3), loggedAtMillis = o.optLong("loggedAtMillis", 0L)
                )
            }
        }
        val interventions = mutableListOf<Intervention>()
        root.optJSONArray("interventions")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                interventions += Intervention(
                    id = o.optLong("id", 0L), name = o.getString("name"),
                    category = o.optString("category"), dosage = o.optString("dosage"),
                    frequency = o.optString("frequency", "Daily"), timingNote = o.optString("timingNote"),
                    targetSymptoms = o.optString("targetSymptoms"), targetConditions = o.optString("targetConditions"),
                    startDateIso = o.getString("startDateIso"), status = o.optString("status", "ACTIVE"),
                    lastCheckInDateIso = if (o.isNull("lastCheckInDateIso")) null else o.optString("lastCheckInDateIso"),
                    daysLoggedTotal = o.optInt("daysLoggedTotal", 0),
                    createdAtMillis = o.optLong("createdAtMillis", 0L)
                )
            }
        }
        val doseLogs = mutableListOf<DoseLog>()
        root.optJSONArray("doseLogs")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                doseLogs += DoseLog(
                    id = o.optLong("id", 0L), interventionId = o.getLong("interventionId"),
                    dateIso = o.getString("dateIso"), slot = if (o.isNull("slot")) null else o.optString("slot"),
                    takenAtMillis = o.optLong("takenAtMillis", 0L), onsetStatus = o.optString("onsetStatus", "PENDING"),
                    onsetMinutes = if (o.isNull("onsetMinutes")) null else o.optInt("onsetMinutes"),
                    onsetRecordedAtMillis = if (o.isNull("onsetRecordedAtMillis")) null else o.optLong("onsetRecordedAtMillis"),
                    note = o.optString("note", "")
                )
            }
        }
        val weeklyCheckIns = mutableListOf<WeeklyCheckIn>()
        root.optJSONArray("weeklyCheckIns")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                weeklyCheckIns += WeeklyCheckIn(
                    id = o.optLong("id", 0L), interventionId = o.getLong("interventionId"),
                    weekNumber = o.getInt("weekNumber"), completedDateIso = o.getString("completedDateIso"),
                    effectivenessScore = o.getInt("effectivenessScore"),
                    medianOnsetMinutes = if (o.isNull("medianOnsetMinutes")) null else o.optInt("medianOnsetMinutes"),
                    sideEffects = o.optString("sideEffects", ""), decision = o.optString("decision", "CONTINUE"),
                    notes = o.optString("notes", ""), createdAtMillis = o.optLong("createdAtMillis", 0L)
                )
            }
        }
        return BackupSnapshot(conditions, dailyLogs, slots, symptoms, triggers, interventions, doseLogs, weeklyCheckIns)
    }
}
