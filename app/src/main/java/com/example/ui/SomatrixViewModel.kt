package com.example.ui

import android.app.Application
import android.content.Intent
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.PreferencesRepository
import com.example.data.local.SomatrixDatabase
import com.example.data.local.UserPreferences
import com.example.data.model.CheckInDecision
import com.example.data.model.CheckInSlot
import com.example.data.model.CheckInSlotEntry
import com.example.data.model.CsvPreset
import com.example.data.model.DailyLog
import com.example.data.model.DoseLog
import com.example.data.model.EnergyPreset
import com.example.data.model.EvidenceEntry
import com.example.data.model.Intervention
import com.example.data.model.InterventionStatus
import com.example.data.model.OnsetStatus
import com.example.data.model.PressureSource
import com.example.data.model.SymptomEntry
import com.example.data.model.TriggerEntry
import com.example.data.model.UserCondition
import com.example.data.model.WeeklyCheckIn
import com.example.data.repository.SomatrixRepository
import com.example.domain.AnalysisSummary
import com.example.domain.ExportFormatter
import com.example.domain.LagCorrelationAnalyzer
import com.example.hardware.BarometerClient
import com.example.reminders.ReminderScheduler
import com.example.ui.theme.Colorway
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate
import java.time.YearMonth

data class SomatrixUiState(
    val prefs: UserPreferences = UserPreferences(),
    val conditions: List<UserCondition> = emptyList(),
    val dailyLogs: List<DailyLog> = emptyList(),
    val checkInSlots: List<CheckInSlotEntry> = emptyList(),
    val symptoms: List<SymptomEntry> = emptyList(),
    val triggers: List<TriggerEntry> = emptyList(),
    val interventions: List<Intervention> = emptyList(),
    val doseLogs: List<DoseLog> = emptyList(),
    val weeklyCheckIns: List<WeeklyCheckIn> = emptyList(),
    val evidenceEntries: List<EvidenceEntry> = emptyList(),
    val selectedDate: LocalDate = LocalDate.now(),
    val visibleMonth: YearMonth = YearMonth.now(),
    val isFetchingPressure: Boolean = false,
    val hasHardwareBarometer: Boolean = false,
    val isUnlocked: Boolean = true
) {
    val logsByDate: Map<String, DailyLog> by lazy { dailyLogs.associateBy { it.dateIso } }
    val slotsByDate: Map<String, List<CheckInSlotEntry>> by lazy { checkInSlots.groupBy { it.dateIso } }
    val selectedLog: DailyLog? by lazy { logsByDate[selectedDate.toString()] }
    val selectedSlots: List<CheckInSlotEntry> by lazy { slotsByDate[selectedDate.toString()].orEmpty() }
    val selectedSymptoms: List<SymptomEntry> by lazy { symptoms.filter { it.dateIso == selectedDate.toString() } }
    val selectedTriggers: List<TriggerEntry> by lazy { triggers.filter { it.dateIso == selectedDate.toString() } }
    val selectedDoses: List<DoseLog> by lazy { doseLogs.filter { it.dateIso == selectedDate.toString() } }

    val analysis: AnalysisSummary by lazy {
        LagCorrelationAnalyzer.analyze(dailyLogs, triggers, interventions, doseLogs, weeklyCheckIns)
    }

    val dueForWeeklyCheckIn: List<Intervention> by lazy {
        interventions.filter { iv ->
            if (iv.status != InterventionStatus.ACTIVE.name) return@filter false
            val since = iv.lastCheckInDateIso
            val loggedSince = doseLogs
                .filter { it.interventionId == iv.id && (since == null || it.dateIso > since) }
                .map { it.dateIso }
                .distinct()
                .size
            loggedSince >= 7
        }
    }
}

class SomatrixViewModel(application: Application) : AndroidViewModel(application) {

    private val db = SomatrixDatabase.getInstance(application)
    val repository = SomatrixRepository(db)
    val prefsRepo = PreferencesRepository(application)
    val barometerClient = BarometerClient(application)

    private val selectedDateFlow = MutableStateFlow(LocalDate.now())
    private val visibleMonthFlow = MutableStateFlow(YearMonth.now())
    private val isFetchingPressureFlow = MutableStateFlow(false)
    private val isUnlockedFlow = MutableStateFlow(false)
    private var lockEvaluated = false

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.ensureSeeded()
        }
    }

    private val coreDataFlow = combine(
        repository.conditions,
        repository.dailyLogs,
        repository.checkInSlots,
        repository.symptoms,
        repository.triggers
    ) { conditions, logs, slots, symptoms, triggers ->
        CoreTuple(conditions, logs, slots, symptoms, triggers)
    }

    private val trialDataFlow = combine(
        repository.interventions,
        repository.doseLogs,
        repository.weeklyCheckIns,
        repository.evidenceEntries
    ) { interventions, doses, reviews, evidence ->
        TrialTuple(interventions, doses, reviews, evidence)
    }

    private val uiControlFlow = combine(
        prefsRepo.preferences,
        selectedDateFlow,
        visibleMonthFlow,
        isFetchingPressureFlow,
        isUnlockedFlow
    ) { prefs, selDate, visMonth, fetching, unlocked ->
        if (!lockEvaluated) {
            lockEvaluated = true
            isUnlockedFlow.value = !prefs.appLockEnabled
        }
        ControlTuple(prefs, selDate, visMonth, fetching, if (!prefs.appLockEnabled) true else unlocked)
    }

    val uiState: StateFlow<SomatrixUiState> = combine(
        coreDataFlow,
        trialDataFlow,
        uiControlFlow
    ) { core, trial, ctrl ->
        SomatrixUiState(
            prefs = ctrl.prefs,
            conditions = core.conditions,
            dailyLogs = core.logs,
            checkInSlots = core.slots,
            symptoms = core.symptoms,
            triggers = core.triggers,
            interventions = trial.interventions,
            doseLogs = trial.doses,
            weeklyCheckIns = trial.reviews,
            evidenceEntries = trial.evidence,
            selectedDate = ctrl.selectedDate,
            visibleMonth = ctrl.visibleMonth,
            isFetchingPressure = ctrl.fetching,
            hasHardwareBarometer = barometerClient.hasHardwareBarometer(),
            isUnlocked = ctrl.unlocked
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SomatrixUiState(hasHardwareBarometer = barometerClient.hasHardwareBarometer())
    )

    fun notifyMessage(msg: String) {
        _messages.tryEmit(msg)
    }

    fun unlockApp() {
        isUnlockedFlow.value = true
    }

    fun selectDate(date: LocalDate) {
        selectedDateFlow.value = date
        visibleMonthFlow.value = YearMonth.from(date)
    }

    fun shiftMonth(delta: Long) {
        visibleMonthFlow.value = visibleMonthFlow.value.plusMonths(delta)
    }

    // Conditions & Onboarding
    fun setConditionSelected(code: String, selected: Boolean) {
        viewModelScope.launch { repository.setConditionSelected(code, selected) }
    }

    fun completeOnboarding() {
        viewModelScope.launch { prefsRepo.setOnboardingCompleted(true) }
    }

    // Daily Logging & Quick Preset
    fun applyQuickPreset(preset: EnergyPreset) {
        val dateIso = selectedDateFlow.value.toString()
        viewModelScope.launch {
            repository.applyQuickPreset(dateIso, preset)
            notifyMessage("Logged ${preset.label} (${preset.severity}/10) for $dateIso")
        }
    }

    fun saveDailyMetrics(
        overallSeverity: Int,
        stabilityScore: Int?,
        restingHr: Int?,
        hrvMs: Int?,
        sleepQuality: Int?,
        pressureHpa: Float?,
        pressureSource: PressureSource?,
        noteMarkup: String
    ) {
        val dateIso = selectedDateFlow.value.toString()
        viewModelScope.launch {
            repository.saveDailyMetrics(
                dateIso, overallSeverity, stabilityScore, restingHr, hrvMs,
                sleepQuality, pressureHpa, pressureSource, noteMarkup
            )
            notifyMessage("Saved daily telemetry")
        }
    }

    fun saveDailyNote(noteMarkup: String) {
        val dateIso = selectedDateFlow.value.toString()
        viewModelScope.launch {
            repository.saveDailyNote(dateIso, noteMarkup)
            notifyMessage("Note saved")
        }
    }

    fun saveSleepEntry(
        sleepHours: Float?,
        sleepQuality: Int?,
        bedtimeMinutes: Int?,
        wakeMinutes: Int?,
        wakeUps: Int?
    ) {
        val dateIso = selectedDateFlow.value.toString()
        viewModelScope.launch {
            repository.saveSleepEntry(dateIso, sleepHours, sleepQuality, bedtimeMinutes, wakeMinutes, wakeUps)
            notifyMessage("Sleep logged")
        }
    }

    fun saveStabilityScore(stabilityScore: Int?) {
        val dateIso = selectedDateFlow.value.toString()
        viewModelScope.launch {
            repository.saveStabilityScore(dateIso, stabilityScore)
            notifyMessage(stabilityScore?.let { "Stability Score logged: $it/5" } ?: "Stability Score cleared")
        }
    }

    fun saveCheckInSlot(
        slot: CheckInSlot,
        severity: Int,
        stabilityScore: Int?,
        restingHr: Int?,
        hrvMs: Int?,
        sleepQuality: Int?,
        somaticTags: List<String>,
        noteMarkup: String,
        symptoms: List<Pair<String, Int>>,
        triggers: List<Pair<String, Int>>
    ) {
        val dateIso = selectedDateFlow.value.toString()
        viewModelScope.launch {
            repository.saveCheckInSlot(
                dateIso, slot, severity, stabilityScore, restingHr, hrvMs,
                sleepQuality, somaticTags, noteMarkup, symptoms, triggers
            )
            notifyMessage("${slot.label} check-in logged")
        }
    }

    fun addSymptom(name: String, bodySystem: String, severity: Int) {
        if (name.isBlank()) return
        val dateIso = selectedDateFlow.value.toString()
        viewModelScope.launch {
            repository.addSymptom(dateIso, null, name.trim(), bodySystem, severity)
            notifyMessage("Symptom logged")
        }
    }

    fun deleteSymptom(id: Long) {
        viewModelScope.launch { repository.deleteSymptom(id) }
    }

    fun addTrigger(name: String, category: String, intensity: Int) {
        if (name.isBlank()) return
        val dateIso = selectedDateFlow.value.toString()
        viewModelScope.launch {
            repository.addTrigger(dateIso, null, name.trim(), category, intensity)
            notifyMessage("Trigger logged")
        }
    }

    fun deleteTrigger(id: Long) {
        viewModelScope.launch { repository.deleteTrigger(id) }
    }

    // Hybrid Barometric Pressure
    fun fetchPressureSmart() {
        val dateIso = selectedDateFlow.value.toString()
        val consent = uiState.value.prefs.barometerOpenMeteoConsent
        viewModelScope.launch {
            isFetchingPressureFlow.value = true
            try {
                val hw = barometerClient.readHardwareBarometer()
                if (hw != null) {
                    repository.savePressureReading(dateIso, hw.pressureHpa, hw.source)
                    notifyMessage("Pressure: ${hw.pressureHpa} hPa (hardware sensor)")
                    return@launch
                }
                if (!consent) {
                    notifyMessage("No barometer sensor detected. Enable One-Shot Lookup in System or enter hPa manually.")
                    return@launch
                }
                val result = barometerClient.fetchOneShotOpenMeteoPressure()
                result.onSuccess { p ->
                    repository.savePressureReading(dateIso, p.pressureHpa, p.source)
                    notifyMessage("Pressure: ${p.pressureHpa} hPa (location discarded)")
                }.onFailure { err ->
                    notifyMessage(err.message ?: "Pressure lookup failed. Enter hPa manually.")
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (err: Throwable) {
                notifyMessage(err.message ?: "Pressure lookup failed. Enter hPa manually.")
            } finally {
                isFetchingPressureFlow.value = false
            }
        }
    }

    fun saveManualPressure(hpa: Float) {
        val dateIso = selectedDateFlow.value.toString()
        viewModelScope.launch {
            repository.savePressureReading(dateIso, hpa, PressureSource.MANUAL)
            notifyMessage("Manual pressure saved: $hpa hPa")
        }
    }

    // Interventions, Onset Time & 7-Day Check-In Loop
    fun createIntervention(
        name: String,
        category: String,
        dosage: String,
        frequency: String,
        timingNote: String,
        targetSymptoms: String,
        targetConditions: String
    ) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.createIntervention(name, category, dosage, frequency, timingNote, targetSymptoms, targetConditions)
            notifyMessage("Started trial: ${name.trim()}")
        }
    }

    fun updateInterventionStatus(intervention: Intervention, status: InterventionStatus) {
        viewModelScope.launch {
            repository.updateInterventionStatus(intervention, status)
            notifyMessage("${intervention.name} → ${status.label}")
        }
    }

    fun deleteIntervention(id: Long) {
        viewModelScope.launch {
            repository.deleteIntervention(id)
            notifyMessage("Intervention removed")
        }
    }

    fun logDose(interventionId: Long, onsetMinutes: Int?, onsetStatus: OnsetStatus, note: String = "") {
        val dateIso = selectedDateFlow.value.toString()
        viewModelScope.launch {
            repository.logDose(interventionId, dateIso, null, onsetMinutes, onsetStatus, note)
            val suffix = when {
                onsetStatus == OnsetStatus.FELT && onsetMinutes != null -> " (onset ${onsetMinutes}m)"
                onsetStatus == OnsetStatus.NO_EFFECT -> " (no effect)"
                else -> " (onset timer started)"
            }
            notifyMessage("Dose logged$suffix")
        }
    }

    fun markDoseOnset(dose: DoseLog, status: OnsetStatus, customMinutes: Int? = null) {
        viewModelScope.launch {
            repository.markDoseOnset(dose, status, customMinutes)
            val label = when (status) {
                OnsetStatus.FELT -> {
                    val mins = customMinutes ?: ((System.currentTimeMillis() - dose.takenAtMillis) / 60_000L).toInt().coerceAtLeast(1)
                    "Onset recorded: ${mins}m"
                }
                OnsetStatus.NO_EFFECT -> "Marked: no noticeable effect"
                OnsetStatus.PENDING -> "Reset to pending"
            }
            notifyMessage(label)
        }
    }

    fun deleteDoseLog(dose: DoseLog) {
        viewModelScope.launch { repository.deleteDoseLog(dose) }
    }

    fun submitWeeklyCheckIn(
        intervention: Intervention,
        effectivenessScore: Int,
        sideEffects: String,
        decision: CheckInDecision,
        notes: String
    ) {
        viewModelScope.launch {
            repository.submitWeeklyCheckIn(intervention, effectivenessScore, sideEffects, decision, notes)
            notifyMessage("7-day check-in saved for ${intervention.name}")
        }
    }

    // Preferences & Reminders
    fun setColorway(c: Colorway) = viewModelScope.launch { prefsRepo.setColorway(c) }
    fun setDarkMode(dark: Boolean) = viewModelScope.launch { prefsRepo.setDarkMode(dark) }
    fun setOledTrueBlack(on: Boolean) = viewModelScope.launch { prefsRepo.setOledTrueBlack(on) }
    fun setBrainFogDyslexiaMode(on: Boolean) = viewModelScope.launch { prefsRepo.setBrainFogDyslexiaMode(on) }
    fun setReducedMotion(on: Boolean) = viewModelScope.launch { prefsRepo.setReducedMotion(on) }
    fun setHapticsEnabled(on: Boolean) = viewModelScope.launch { prefsRepo.setHapticsEnabled(on) }
    fun setOneHandedMode(on: Boolean) = viewModelScope.launch { prefsRepo.setOneHandedMode(on) }
    fun setUse24HourTime(on: Boolean) = viewModelScope.launch { prefsRepo.setUse24HourTime(on) }
    fun setMorningEnabled(on: Boolean) = viewModelScope.launch {
        prefsRepo.setMorningEnabled(on)
        syncCurrentReminders(morningOverride = on)
    }
    fun setAfternoonEnabled(on: Boolean) = viewModelScope.launch {
        prefsRepo.setAfternoonEnabled(on)
        syncCurrentReminders(afternoonOverride = on)
    }
    fun setEveningEnabled(on: Boolean) = viewModelScope.launch {
        prefsRepo.setEveningEnabled(on)
        syncCurrentReminders(eveningOverride = on)
    }
    fun setNightTrackerEnabled(on: Boolean) = viewModelScope.launch {
        prefsRepo.setNightTrackerEnabled(on)
        syncCurrentReminders(nightOverride = on)
    }
    fun setQuickLogEnabled(on: Boolean) = viewModelScope.launch { prefsRepo.setQuickLogEnabled(on) }
    fun setCalendarEnabled(on: Boolean) = viewModelScope.launch { prefsRepo.setCalendarEnabled(on) }
    fun setSleepTrackerEnabled(on: Boolean) = viewModelScope.launch { prefsRepo.setSleepTrackerEnabled(on) }
    fun setStabilityTrackerEnabled(on: Boolean) = viewModelScope.launch { prefsRepo.setStabilityTrackerEnabled(on) }
    fun setBiometricsEnabled(on: Boolean) = viewModelScope.launch { prefsRepo.setBiometricsEnabled(on) }
    fun setSymptomsTriggersEnabled(on: Boolean) = viewModelScope.launch { prefsRepo.setSymptomsTriggersEnabled(on) }
    fun setNotesEnabled(on: Boolean) = viewModelScope.launch { prefsRepo.setNotesEnabled(on) }
    fun setMoonPhaseEnabled(on: Boolean) = viewModelScope.launch { prefsRepo.setMoonPhaseEnabled(on) }
    fun setBarometerEnabled(on: Boolean) = viewModelScope.launch { prefsRepo.setBarometerEnabled(on) }
    fun setBarometerOpenMeteoConsent(on: Boolean) = viewModelScope.launch { prefsRepo.setBarometerOpenMeteoConsent(on) }
    fun setAppLockEnabled(on: Boolean) = viewModelScope.launch {
        prefsRepo.setAppLockEnabled(on)
        if (!on) isUnlockedFlow.value = true
    }
    fun setCsvPreset(preset: CsvPreset) = viewModelScope.launch { prefsRepo.setCsvPreset(preset) }
    fun snoozeBackupReminder() = viewModelScope.launch {
        prefsRepo.snoozeBackupReminder(30)
        notifyMessage("Backup reminder snoozed for 30 days")
    }
    fun dismissBackupReminder() = viewModelScope.launch {
        prefsRepo.dismissBackupReminderForeverForYear()
        notifyMessage("Backup reminder dismissed")
    }

    private fun syncCurrentReminders(
        morningOverride: Boolean? = null,
        afternoonOverride: Boolean? = null,
        eveningOverride: Boolean? = null,
        nightOverride: Boolean? = null
    ) {
        val p = uiState.value.prefs
        ReminderScheduler.syncReminders(
            context = getApplication(),
            enabled = p.remindersEnabled,
            morningEnabled = morningOverride ?: p.morningCheckInEnabled,
            afternoonEnabled = afternoonOverride ?: p.afternoonCheckInEnabled,
            eveningEnabled = eveningOverride ?: p.eveningCheckInEnabled,
            nightEnabled = nightOverride ?: p.nightTrackerEnabled,
            morningMinutes = p.morningTimeMinutes,
            afternoonMinutes = p.afternoonTimeMinutes,
            eveningMinutes = p.eveningTimeMinutes,
            nightMinutes = p.nightTimeMinutes
        )
    }

    fun updateCheckInSchedule(
        morning: Int,
        afternoon: Int,
        evening: Int,
        night: Int,
        remindersEnabled: Boolean
    ) {
        val p = uiState.value.prefs
        viewModelScope.launch {
            prefsRepo.setCheckInTimes(morning, afternoon, evening, night)
            prefsRepo.setRemindersEnabled(remindersEnabled)
            ReminderScheduler.syncReminders(
                getApplication(),
                remindersEnabled,
                p.morningCheckInEnabled,
                p.afternoonCheckInEnabled,
                p.eveningCheckInEnabled,
                p.nightTrackerEnabled,
                morning,
                afternoon,
                evening,
                night
            )
            notifyMessage(if (remindersEnabled) "Check-in reminders scheduled" else "Check-in times updated")
        }
    }

    // Exports & Backup / Restore
    suspend fun generateDailyCsv(daysBack: Int?): String = withContext(Dispatchers.Default) {
        val s = uiState.value
        ExportFormatter.buildDailyLogCsv(
            preset = s.prefs.csvPreset,
            daysBack = daysBack,
            dailyLogs = s.dailyLogs,
            slots = s.checkInSlots,
            symptoms = s.symptoms,
            triggers = s.triggers,
            doses = s.doseLogs,
            interventions = s.interventions
        )
    }

    suspend fun generateInterventionsCsv(): String = withContext(Dispatchers.Default) {
        val s = uiState.value
        ExportFormatter.buildInterventionsCsv(s.interventions, s.doseLogs, s.weeklyCheckIns)
    }

    suspend fun generateClinicianSummary(daysBack: Int?): String = withContext(Dispatchers.Default) {
        val s = uiState.value
        ExportFormatter.buildClinicianSummaryText(s.conditions, s.dailyLogs, s.analysis, daysBack)
    }

    suspend fun generateJsonBackup(): String = withContext(Dispatchers.IO) {
        val snap = repository.getBackupSnapshot().copy(conditions = uiState.value.conditions)
        ExportFormatter.toJsonBackup(snap).also {
            prefsRepo.markBackupCompleted()
        }
    }

    fun restoreJsonBackup(jsonText: String) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                val snapshot = ExportFormatter.parseJsonBackup(jsonText)
                repository.restoreFromSnapshot(snapshot)
            }.onSuccess {
                notifyMessage("Backup restored successfully")
            }.onFailure { err ->
                notifyMessage("Restore failed: ${err.message ?: "invalid JSON"}")
            }
        }
    }

    fun shareTextFile(fileName: String, mimeType: String, content: String) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                val ctx = getApplication<Application>()
                val dir = File(ctx.cacheDir, "exports").apply { mkdirs() }
                val file = File(dir, fileName)
                file.writeText(content, Charsets.UTF_8)
                val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = mimeType
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                val chooser = Intent.createChooser(sendIntent, "Export $fileName").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                ctx.startActivity(chooser)
            }.onFailure { err ->
                notifyMessage("Share failed: ${err.message}")
            }
        }
    }

    private data class CoreTuple(
        val conditions: List<UserCondition>,
        val logs: List<DailyLog>,
        val slots: List<CheckInSlotEntry>,
        val symptoms: List<SymptomEntry>,
        val triggers: List<TriggerEntry>
    )

    private data class TrialTuple(
        val interventions: List<Intervention>,
        val doses: List<DoseLog>,
        val reviews: List<WeeklyCheckIn>,
        val evidence: List<EvidenceEntry>
    )

    private data class ControlTuple(
        val prefs: UserPreferences,
        val selectedDate: LocalDate,
        val visibleMonth: YearMonth,
        val fetching: Boolean,
        val unlocked: Boolean
    )
}
