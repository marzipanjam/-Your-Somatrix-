package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.CheckInSlot
import com.example.data.model.ConditionCatalog
import com.example.data.model.EnergyPreset
import com.example.data.model.PressureSource
import com.example.domain.MoonPhaseCalculator
import com.example.domain.RichTextMarkup
import com.example.ui.SomatrixUiState
import com.example.ui.SomatrixViewModel
import com.example.ui.components.DotCalendarHeatmap
import com.example.ui.components.DotScaleGauge
import com.example.ui.components.MatrixCard
import com.example.ui.components.RichTextEditorCard
import com.example.ui.components.SectionHeaderLabel
import com.example.ui.components.SomatrixBrandTitle
import com.example.ui.components.TimeOfDayIcon
import com.example.ui.components.dotMatrixBackdrop
import com.example.ui.components.formatTimeOfDay
import com.example.ui.components.showSystemTimePicker
import com.example.ui.theme.LocalSomatrixStyle
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

private val dateHeaderFmt = DateTimeFormatter.ofPattern("EEE · dd MMM yyyy")

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    state: SomatrixUiState,
    vm: SomatrixViewModel,
    onJumpToTrials: () -> Unit,
    onJumpToBackup: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val style = LocalSomatrixStyle.current
    val ctx = LocalContext.current
    val prefs = state.prefs

    var activeSlotSheet by remember { mutableStateOf<CheckInSlot?>(null) }
    var showVitalsDialog by remember { mutableStateOf(false) }
    var showSleepDialog by remember { mutableStateOf(false) }
    var showAddSymptomSheet by remember { mutableStateOf(false) }
    var showAddTriggerSheet by remember { mutableStateOf(false) }
    var showNoteEditor by remember { mutableStateOf(false) }
    var showManualPressure by remember { mutableStateOf(false) }

    val selectedLog = state.selectedLog
    val moonInfo = remember(state.selectedDate) { MoonPhaseCalculator.calculate(state.selectedDate) }
    val completedSlots = remember(state.selectedSlots) { state.selectedSlots.map { it.slot }.toSet() }

    val enabledSlots = remember(
        prefs.morningCheckInEnabled,
        prefs.afternoonCheckInEnabled,
        prefs.eveningCheckInEnabled,
        prefs.nightTrackerEnabled
    ) {
        buildList {
            if (prefs.morningCheckInEnabled) add(CheckInSlot.MORNING)
            if (prefs.afternoonCheckInEnabled) add(CheckInSlot.AFTERNOON)
            if (prefs.eveningCheckInEnabled) add(CheckInSlot.EVENING)
            if (prefs.nightTrackerEnabled) add(CheckInSlot.NIGHT)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .dotMatrixBackdrop(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item { Spacer(Modifier.height(4.dp)) }

            // Header ("Your" in accent color elsewhere)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        SomatrixBrandTitle(yourColor = cs.primary, somatrixColor = cs.onBackground)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = state.selectedDate.format(dateHeaderFmt).uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant
                            )
                            if (prefs.moonPhaseEnabled) {
                                Text(
                                    text = "  ${moonInfo.phase.glyph} ${moonInfo.phase.shortLabel} ${moonInfo.illuminationPct}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cs.primary
                                )
                            }
                        }
                    }
                    if (prefs.stabilityTrackerEnabled) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = cs.surface,
                            border = BorderStroke(1.dp, cs.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text("STABILITY", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                                Text(
                                    text = selectedLog?.stabilityScore?.let { "$it / 5" } ?: "— / 5",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = cs.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Dismissable Monthly Backup Reminder
            if (prefs.shouldShowBackupReminder && state.dailyLogs.size >= 3) {
                item {
                    MatrixCard(accentBorder = true) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.CloudDownload, contentDescription = "Offline backup reminder", tint = cs.primary, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Save an offline backup copy", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                            }
                            IconButton(
                                onClick = { vm.dismissBackupReminder() },
                                modifier = Modifier.testTag("dismiss_backup_reminder_btn")
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Dismiss reminder", modifier = Modifier.size(18.dp))
                            }
                        }
                        Text(
                            text = "All data lives solely on this device. Export a JSON backup or CSV spreadsheet anytime.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = cs.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = onJumpToBackup) { Text("Back Up") }
                            OutlinedButton(onClick = { vm.snoozeBackupReminder() }) { Text("Snooze 30d") }
                        }
                    }
                }
            }

            // 7-Day Check-In Due Banner
            if (state.dueForWeeklyCheckIn.isNotEmpty()) {
                item {
                    MatrixCard(accentBorder = true) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.NotificationsActive, contentDescription = "Weekly check-in due", tint = cs.primary, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("7-DAY CHECK-IN READY", style = MaterialTheme.typography.labelMedium, color = cs.primary)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "${state.dueForWeeklyCheckIn.first().name} reached 7 logged days. Assess effectiveness.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = cs.onSurface
                                )
                            }
                            Button(onClick = onJumpToTrials, modifier = Modifier.testTag("open_due_review_btn")) { Text("Review") }
                        }
                    }
                }
            }

            // Optional Check-In Rhythm + Low-Spoon Quick Log
            if (enabledSlots.isNotEmpty() || prefs.quickLogEnabled) {
                item {
                    MatrixCard(contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 10.dp)) {
                        if (enabledSlots.isNotEmpty()) {
                            val doneEnabledCount = enabledSlots.count { completedSlots.contains(it.name) }
                            SectionHeaderLabel(
                                text = "Daily Check-In Rhythm",
                                trailing = "$doneEnabledCount/${enabledSlots.size} LOGGED"
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val slotTimes = mapOf(
                                    CheckInSlot.MORNING to formatTimeOfDay(prefs.morningTimeMinutes, prefs.use24HourTime),
                                    CheckInSlot.AFTERNOON to formatTimeOfDay(prefs.afternoonTimeMinutes, prefs.use24HourTime),
                                    CheckInSlot.EVENING to formatTimeOfDay(prefs.eveningTimeMinutes, prefs.use24HourTime),
                                    CheckInSlot.NIGHT to "11p–2a"
                                )
                                enabledSlots.forEach { slot ->
                                    val done = completedSlots.contains(slot.name)
                                    val iconTint = if (done) cs.primary else cs.onSurfaceVariant
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .clickable { activeSlotSheet = slot }
                                            .testTag("slot_${slot.shortLabel.lowercase()}_btn"),
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (done) cs.primaryContainer else cs.surfaceVariant,
                                        border = BorderStroke(1.dp, if (done) cs.primary else cs.outlineVariant)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                TimeOfDayIcon(slot = slot, tint = iconTint, modifier = Modifier.size(15.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text(
                                                    text = slot.shortLabel,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = if (done) cs.onPrimaryContainer else cs.onSurface
                                                )
                                                if (done) {
                                                    Spacer(Modifier.width(2.dp))
                                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Done", tint = cs.primary, modifier = Modifier.size(12.dp))
                                                }
                                            }
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = slotTimes[slot].orEmpty(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (done) cs.onPrimaryContainer.copy(alpha = 0.85f) else cs.onSurfaceVariant,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                            if (prefs.nightTrackerEnabled && completedSlots.contains(CheckInSlot.NIGHT.name)) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Night bridge recorded between ${state.selectedDate} ↔ ${state.selectedDate.plusDays(1)} (11 PM – 2 AM)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cs.primary
                                )
                            }
                        }

                        if (prefs.quickLogEnabled) {
                            if (enabledSlots.isNotEmpty()) Spacer(Modifier.height(8.dp))
                            Text("LOW-SPOON QUICK LOG", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                            Spacer(Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                EnergyPreset.entries.forEach { preset ->
                                    val selected = selectedLog?.energyPreset == preset.name
                                    val tint = when (preset) {
                                        EnergyPreset.CALM -> style.severityMild
                                        EnergyPreset.BASELINE -> cs.onSurfaceVariant
                                        EnergyPreset.FLARE -> style.severityMod
                                        EnergyPreset.CRASH -> Color.White
                                    }
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .clickable { vm.applyQuickPreset(preset) }
                                            .testTag("preset_${preset.name.lowercase()}_btn"),
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selected) cs.primary.copy(alpha = 0.24f) else cs.surface,
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) (if (preset == EnergyPreset.CRASH && style.darkMode) Color.White else cs.primary) else cs.outlineVariant
                                        )
                                    ) {
                                        Text(
                                            text = preset.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected && preset == EnergyPreset.CRASH && style.darkMode) Color.White
                                            else if (selected) tint else cs.onSurface,
                                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Dot-Matrix Calendar Heatmap (reduced top padding to close gap with quick log)
            if (prefs.calendarEnabled) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = cs.surface,
                        border = BorderStroke(1.dp, cs.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 2.dp, bottom = 10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { vm.shiftMonth(-1) },
                                    modifier = Modifier.testTag("cal_prev_month")
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous month")
                                }
                                Text(
                                    text = "${state.visibleMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault()).uppercase()} ${state.visibleMonth.year}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = cs.onSurface
                                )
                                IconButton(
                                    onClick = { vm.shiftMonth(1) },
                                    modifier = Modifier.testTag("cal_next_month")
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next month")
                                }
                            }
                            DotCalendarHeatmap(
                                yearMonth = state.visibleMonth,
                                selectedDate = state.selectedDate,
                                logsByDate = state.logsByDate,
                                slotsByDate = state.slotsByDate,
                                showMoonPhase = prefs.moonPhaseEnabled,
                                onSelectDate = { vm.selectDate(it) }
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    LegendDot(style.severityMild, "Mild")
                                    LegendDot(cs.primary, "Mod")
                                    LegendDot(Color.White, "Peak Flare", borderColor = cs.outline)
                                }
                                Text(
                                    if (prefs.nightTrackerEnabled) "Edge dot = 11p–2a" else "Dots = check-ins",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cs.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Sleep Tracker Card (toggleable, reduced header padding ~20px)
            if (prefs.sleepTrackerEnabled) {
                item {
                    MatrixCard(contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Bedtime, contentDescription = "Sleep tracker", tint = cs.primary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                SectionHeaderLabel(text = "Sleep Tracker", modifier = Modifier.weight(1f, fill = false))
                            }
                            TextButton(
                                onClick = { showSleepDialog = true },
                                modifier = Modifier.testTag("edit_sleep_btn"),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) { Text(if (selectedLog?.sleepHours != null) "Edit" else "Log Sleep") }
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetricTile("DURATION", selectedLog?.sleepHours?.let { "%.1fh".format(it) } ?: "—", Modifier.weight(1f))
                            MetricTile("QUALITY", selectedLog?.sleepQuality?.let { "$it/5" } ?: "—", Modifier.weight(1f))
                            MetricTile(
                                "BED → WAKE",
                                if (selectedLog?.sleepBedtimeMinutes != null && selectedLog.sleepWakeMinutes != null)
                                    "${formatTimeOfDay(selectedLog.sleepBedtimeMinutes, prefs.use24HourTime).substringBefore(" ")}"
                                else "—",
                                Modifier.weight(1.2f)
                            )
                            MetricTile("WAKE-UPS", selectedLog?.sleepWakeUps?.toString() ?: "—", Modifier.weight(1f))
                        }
                    }
                }
            }

            // Visible Stability Score Card (toggleable)
            if (prefs.stabilityTrackerEnabled) {
                item {
                    val currentStability = selectedLog?.stabilityScore ?: 0
                    val stabilityLabels = mapOf(
                        1 to "Very unstable",
                        2 to "Unstable",
                        3 to "Mixed",
                        4 to "Mostly stable",
                        5 to "Stable"
                    )
                    MatrixCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(
                                    Icons.Rounded.Speed,
                                    contentDescription = "Visible Stability Score",
                                    tint = style.severityMild,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                SectionHeaderLabel(text = "Visible Stability Score", modifier = Modifier.weight(1f, fill = false))
                            }
                            if (currentStability > 0) {
                                TextButton(
                                    onClick = { vm.saveStabilityScore(null) },
                                    modifier = Modifier.testTag("clear_stability_btn")
                                ) { Text("Clear") }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        DotScaleGauge(
                            value = currentStability,
                            max = 5,
                            label = stabilityLabels[currentStability] ?: "Not logged yet",
                            onSelect = { vm.saveStabilityScore(it) },
                            activeColor = style.severityMild,
                            modifier = Modifier.testTag("stability_score_gauge")
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Manual entry from the Visible app (no automatic import or health permissions).",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                }
            }

            // Manual Biometrics & Pressure (individually toggleable)
            if (prefs.biometricsEnabled || prefs.barometerEnabled) {
                item {
                    MatrixCard {
                        SectionHeaderLabel(
                            text = "Manual Biometrics & Pressure",
                            trailing = selectedLog?.overallSeverity?.let { "SEV $it/10" } ?: "UNLOGGED"
                        )
                        Spacer(Modifier.height(10.dp))
                        if (prefs.biometricsEnabled) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MetricTile("RHR", selectedLog?.restingHr?.let { "$it" } ?: "—", Modifier.weight(1f))
                                MetricTile("HRV", selectedLog?.hrvMs?.let { "$it ms" } ?: "—", Modifier.weight(1f))
                                MetricTile("SEVERITY", selectedLog?.overallSeverity?.let { "$it/10" } ?: "—", Modifier.weight(1f))
                            }
                            Spacer(Modifier.height(10.dp))
                        }
                        if (prefs.barometerEnabled) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = cs.surfaceVariant.copy(alpha = 0.55f),
                                border = BorderStroke(1.dp, cs.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Icon(Icons.Rounded.Air, contentDescription = "Barometric pressure", tint = cs.primary, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = selectedLog?.pressureHpa?.let { "$it hPa" } ?: "Pressure not recorded",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = cs.onSurface
                                            )
                                            Text(
                                                text = selectedLog?.pressureSource?.let {
                                                    runCatching { PressureSource.valueOf(it).label }.getOrDefault(it)
                                                } ?: if (state.hasHardwareBarometer) "Hardware sensor ready" else "Manual or opt-in 1-shot lookup",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = cs.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (state.isFetchingPressure) {
                                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                        } else {
                                            TextButton(
                                                onClick = { vm.fetchPressureSmart() },
                                                modifier = Modifier.testTag("fetch_pressure_btn")
                                            ) { Text("Read") }
                                            TextButton(onClick = { showManualPressure = true }) { Text("Set") }
                                        }
                                    }
                                }
                            }
                            if (prefs.biometricsEnabled) Spacer(Modifier.height(8.dp))
                        }
                        if (prefs.biometricsEnabled) {
                            OutlinedButton(
                                onClick = { showVitalsDialog = true },
                                modifier = Modifier.fillMaxWidth().testTag("edit_vitals_btn")
                            ) {
                                Text("Edit Severity, RHR & HRV")
                            }
                        }
                    }
                }
            }

            // Day's Symptoms & Triggers
            if (prefs.symptomsTriggersEnabled) {
                item {
                    MatrixCard {
                        SectionHeaderLabel(text = "Symptoms Logged", trailing = "${state.selectedSymptoms.size} ITEMS")
                        Spacer(Modifier.height(8.dp))
                        if (state.selectedSymptoms.isEmpty()) {
                            Text(
                                text = "No symptoms logged for this date yet. Tap a check-in slot or Add Symptom.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = cs.onSurfaceVariant
                            )
                        } else {
                            state.selectedSymptoms.forEach { sym ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(sym.name, style = MaterialTheme.typography.bodyLarge, color = cs.onSurface)
                                        Text(
                                            "${sym.bodySystem}${sym.slot?.let { " · $it" } ?: ""} · ${sym.severity}/5",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = cs.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { vm.deleteSymptom(sym.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete symptom", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { showAddSymptomSheet = true },
                                modifier = Modifier.weight(1f).testTag("add_symptom_btn")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Symptom")
                            }
                            OutlinedButton(
                                onClick = { showAddTriggerSheet = true },
                                modifier = Modifier.weight(1f).testTag("add_trigger_btn")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Trigger")
                            }
                        }
                        if (state.selectedTriggers.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            SectionHeaderLabel(text = "Triggers Logged", trailing = "${state.selectedTriggers.size} ITEMS")
                            Spacer(Modifier.height(6.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                state.selectedTriggers.forEach { trig ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = cs.surfaceVariant,
                                        border = BorderStroke(1.dp, cs.outlineVariant),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clickable { vm.deleteTrigger(trig.id) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("${trig.name} (${trig.intensity}/5)", style = MaterialTheme.typography.labelSmall)
                                            Spacer(Modifier.width(4.dp))
                                            Icon(Icons.Rounded.Close, contentDescription = "Remove trigger", modifier = Modifier.size(14.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Formatted Rich-Text Daily Note Card
            if (prefs.notesEnabled) {
                item {
                    MatrixCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SectionHeaderLabel(text = "Rich-Text Journal Note", modifier = Modifier.weight(1f))
                            TextButton(
                                onClick = { showNoteEditor = true },
                                modifier = Modifier.testTag("open_rich_note_btn")
                            ) {
                                Icon(Icons.Rounded.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Edit")
                            }
                        }
                        val noteText = selectedLog?.noteMarkup.orEmpty()
                        if (noteText.isBlank()) {
                            Text(
                                text = "Optional formatted notes (Bold, Italic, Underline). Exports cleanly to CSV spreadsheets.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = cs.onSurfaceVariant
                            )
                        } else {
                            Text(
                                text = RichTextMarkup.toAnnotatedString(noteText),
                                style = MaterialTheme.typography.bodyLarge,
                                color = cs.onSurface
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    // Check-In Sheet (AM / MID / PM / Night Bridge)
    activeSlotSheet?.let { slot ->
        val existingSlot = state.selectedSlots.firstOrNull { it.slot == slot.name }
        CheckInSheet(
            slot = slot,
            existingSlot = existingSlot,
            currentDayLog = selectedLog,
            toolbarAtBottom = style.oneHandedMode,
            showStability = prefs.stabilityTrackerEnabled,
            onDismiss = { activeSlotSheet = null },
            onSave = { sev, stab, hr, hrv, sleep, tags, note, syms, trigs ->
                vm.saveCheckInSlot(slot, sev, stab, hr, hrv, sleep, tags, note, syms, trigs)
                activeSlotSheet = null
            }
        )
    }

    // Sleep Tracker Modal (with native Android TimePickerDialog for Bedtime & Wake)
    if (showSleepDialog) {
        var hours by remember { mutableStateOf(selectedLog?.sleepHours ?: 7.5f) }
        var quality by remember { mutableStateOf(selectedLog?.sleepQuality ?: 3) }
        var wakeUps by remember { mutableStateOf(selectedLog?.sleepWakeUps ?: 0) }
        var bedtimeMins by remember { mutableStateOf(selectedLog?.sleepBedtimeMinutes ?: (23 * 60)) }
        var wakeMins by remember { mutableStateOf(selectedLog?.sleepWakeMinutes ?: (7 * 60)) }

        ModalBottomSheet(
            onDismissRequest = { showSleepDialog = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Sleep Tracker · ${state.selectedDate}", style = MaterialTheme.typography.headlineSmall)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Hours Slept", style = MaterialTheme.typography.labelLarge)
                    Text("${"%.1f".format(hours)} h", style = MaterialTheme.typography.titleSmall, color = cs.primary, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = hours,
                    onValueChange = { hours = (it * 2f).roundToInt() / 2f },
                    valueRange = 0f..14f,
                    steps = 27
                )
                DotScaleGauge(quality, max = 5, label = "Sleep Quality", onSelect = { quality = it }, activeColor = cs.primary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            showSystemTimePicker(ctx, bedtimeMins, prefs.use24HourTime) { bedtimeMins = it }
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Bed: ${formatTimeOfDay(bedtimeMins, prefs.use24HourTime)}") }
                    OutlinedButton(
                        onClick = {
                            showSystemTimePicker(ctx, wakeMins, prefs.use24HourTime) { wakeMins = it }
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Wake: ${formatTimeOfDay(wakeMins, prefs.use24HourTime)}") }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Night Wake-Ups", style = MaterialTheme.typography.bodyLarge)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { wakeUps = (wakeUps - 1).coerceAtLeast(0) }) { Text("−") }
                        Text("$wakeUps", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        TextButton(onClick = { wakeUps = (wakeUps + 1).coerceAtMost(20) }) { Text("+") }
                    }
                }
                Button(
                    onClick = {
                        vm.saveSleepEntry(hours, quality, bedtimeMins, wakeMins, wakeUps)
                        showSleepDialog = false
                    },
                    modifier = Modifier.fillMaxWidth().testTag("save_sleep_btn")
                ) { Text("Save Sleep") }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // Edit Daily Vitals Modal
    if (showVitalsDialog) {
        var sev by remember { mutableStateOf(selectedLog?.overallSeverity ?: 0) }
        var hrText by remember { mutableStateOf(selectedLog?.restingHr?.toString().orEmpty()) }
        var hrvText by remember { mutableStateOf(selectedLog?.hrvMs?.toString().orEmpty()) }

        ModalBottomSheet(
            onDismissRequest = { showVitalsDialog = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Manual Biometrics · ${state.selectedDate}", style = MaterialTheme.typography.headlineSmall)
                DotScaleGauge(sev, max = 10, label = "Overall Severity", onSelect = { sev = it })
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = hrText,
                        onValueChange = { hrText = it.filter(Char::isDigit).take(3) },
                        label = { Text("Resting HR (bpm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = hrvText,
                        onValueChange = { hrvText = it.filter(Char::isDigit).take(3) },
                        label = { Text("HRV (ms)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Button(
                    onClick = {
                        vm.saveDailyMetrics(
                            overallSeverity = sev,
                            stabilityScore = selectedLog?.stabilityScore,
                            restingHr = hrText.toIntOrNull(),
                            hrvMs = hrvText.toIntOrNull(),
                            sleepQuality = selectedLog?.sleepQuality,
                            pressureHpa = selectedLog?.pressureHpa,
                            pressureSource = selectedLog?.pressureSource?.let { runCatching { PressureSource.valueOf(it) }.getOrNull() },
                            noteMarkup = selectedLog?.noteMarkup.orEmpty()
                        )
                        showVitalsDialog = false
                    },
                    modifier = Modifier.fillMaxWidth().testTag("save_vitals_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = cs.primary)
                ) { Text("Save Telemetry") }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // Rich-Text Note Sheet
    if (showNoteEditor) {
        var noteField by remember { mutableStateOf(TextFieldValue(selectedLog?.noteMarkup.orEmpty())) }
        ModalBottomSheet(
            onDismissRequest = { showNoteEditor = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Journal Note · ${state.selectedDate}", style = MaterialTheme.typography.headlineSmall)
                RichTextEditorCard(
                    value = noteField,
                    onValueChange = { noteField = it },
                    label = "Bold (**text**), Italic (*text*), Underline (__text__)",
                    toolbarAtBottom = style.oneHandedMode
                )
                Button(
                    onClick = {
                        vm.saveDailyNote(noteField.text)
                        showNoteEditor = false
                    },
                    modifier = Modifier.fillMaxWidth().testTag("save_rich_note_btn")
                ) { Text("Save Note") }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // Manual Pressure Entry
    if (showManualPressure) {
        var pText by remember { mutableStateOf(selectedLog?.pressureHpa?.toString().orEmpty()) }
        ModalBottomSheet(onDismissRequest = { showManualPressure = false }) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Manual Barometric Pressure", style = MaterialTheme.typography.headlineSmall)
                OutlinedTextField(
                    value = pText,
                    onValueChange = { pText = it.filter { c -> c.isDigit() || c == '.' }.take(6) },
                    label = { Text("Pressure (hPa / mbar)") },
                    placeholder = { Text("e.g. 1013.2") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        pText.toFloatOrNull()?.takeIf { it in 800f..1100f }?.let {
                            vm.saveManualPressure(it)
                            showManualPressure = false
                        } ?: vm.notifyMessage("Enter a valid hPa value (800–1100)")
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Save Pressure") }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showAddSymptomSheet) {
        QuickItemPickerSheet(
            title = "Add Symptom",
            presets = ConditionCatalog.symptomPresets,
            scaleLabel = "Severity",
            onDismiss = { showAddSymptomSheet = false },
            onAdd = { name, cat, score ->
                vm.addSymptom(name, cat, score)
                showAddSymptomSheet = false
            }
        )
    }

    if (showAddTriggerSheet) {
        QuickItemPickerSheet(
            title = "Add Trigger",
            presets = ConditionCatalog.triggerPresets,
            scaleLabel = "Intensity",
            onDismiss = { showAddTriggerSheet = false },
            onAdd = { name, cat, score ->
                vm.addTrigger(name, cat, score)
                showAddTriggerSheet = false
            }
        )
    }
}

@Composable
private fun LegendDot(color: Color, label: String, borderColor: Color? = null) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
                .then(
                    if (borderColor != null) Modifier.border(0.75.dp, borderColor, CircleShape) else Modifier
                )
        )
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun MetricTile(label: String, value: String, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(cs.surfaceVariant.copy(alpha = 0.55f))
            .border(1.dp, cs.outlineVariant, RoundedCornerShape(10.dp))
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant, maxLines = 1)
        Spacer(Modifier.height(2.dp))
        Text(value, style = MaterialTheme.typography.titleSmall, color = cs.onSurface, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}
