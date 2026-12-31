package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.example.data.model.ConditionCatalog
import com.example.data.model.CsvPreset
import com.example.security.AppLockHelper
import com.example.ui.SomatrixUiState
import com.example.ui.SomatrixViewModel
import com.example.data.model.AnnotatedBibliography
import com.example.ui.components.BibliographyViewerSheet
import com.example.ui.components.MatrixCard
import com.example.ui.components.SectionHeaderLabel
import com.example.ui.components.dotMatrixBackdrop
import com.example.ui.theme.Colorway
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SettingsExportScreen(
    state: SomatrixUiState,
    vm: SomatrixViewModel
) {
    val cs = MaterialTheme.colorScheme
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()

    var exportWindowDays by remember { mutableStateOf<Int?>(30) }
    var showConditionsSheet by remember { mutableStateOf(false) }
    var showBibliographySheet by remember { mutableStateOf(false) }
    var pendingSavePayload by remember { mutableStateOf<String?>(null) }

    // SAF CreateDocument launchers (Zero storage permissions!)
    val saveCsvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        val payload = pendingSavePayload
        pendingSavePayload = null
        if (uri != null && payload != null) {
            scope.launch(Dispatchers.IO) {
                runCatching {
                    ctx.contentResolver.openOutputStream(uri)?.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
                }.onSuccess {
                    vm.notifyMessage("Spreadsheet exported successfully")
                }.onFailure { err ->
                    vm.notifyMessage("Export failed: ${err.message}")
                }
            }
        }
    }

    val saveJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val payload = pendingSavePayload
        pendingSavePayload = null
        if (uri != null && payload != null) {
            scope.launch(Dispatchers.IO) {
                runCatching {
                    ctx.contentResolver.openOutputStream(uri)?.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
                }.onSuccess {
                    vm.notifyMessage("Full offline backup saved")
                }.onFailure { err ->
                    vm.notifyMessage("Backup failed: ${err.message}")
                }
            }
        }
    }

    val restoreJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                runCatching {
                    ctx.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                        ?: error("Could not read file")
                }.onSuccess { text ->
                    vm.restoreJsonBackup(text)
                }.onFailure { err ->
                    vm.notifyMessage("Open failed: ${err.message}")
                }
            }
        }
    }

    val saveTxtLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        val payload = pendingSavePayload
        pendingSavePayload = null
        if (uri != null && payload != null) {
            scope.launch(Dispatchers.IO) {
                runCatching {
                    ctx.contentResolver.openOutputStream(uri)?.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
                }.onSuccess {
                    vm.notifyMessage("Bibliography text file saved")
                }.onFailure { err ->
                    vm.notifyMessage("Save failed: ${err.message}")
                }
            }
        }
    }

    // Runtime permissions (only triggered by explicit opt-in toggles)
    val locationPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            vm.setBarometerOpenMeteoConsent(true)
            vm.notifyMessage("One-shot pressure lookup enabled (coordinates discarded)")
        } else {
            vm.setBarometerOpenMeteoConsent(false)
            vm.notifyMessage("Location declined. Hardware sensor or manual entry remains available.")
        }
    }

    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        vm.updateCheckInSchedule(
            state.prefs.morningTimeMinutes,
            state.prefs.afternoonTimeMinutes,
            state.prefs.eveningTimeMinutes,
            state.prefs.nightTimeMinutes,
            remindersEnabled = granted
        )
        if (!granted) vm.notifyMessage("Notification permission denied; in-app slots remain active.")
    }

    Box(
        modifier = Modifier.fillMaxSize().dotMatrixBackdrop(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Spacer(Modifier.height(4.dp)) }

            item {
                Column {
                    Text("SYSTEM & EXPORT", style = MaterialTheme.typography.displaySmall, color = cs.onBackground)
                    Text(
                        "Themes, privacy consent, schedules & clinician files",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant
                    )
                }
            }

            // 1. CLINICIAN EXPORT & OFFLINE BACKUP
            item {
                MatrixCard {
                    SectionHeaderLabel(text = "Spreadsheet & Clinician Export", trailing = "ZERO-PERM SAF")
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(30 to "30d", 90 to "90d", 180 to "6m", null to "All").forEach { (days, lbl) ->
                            SelectableChip(lbl, exportWindowDays == days) { exportWindowDays = days }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("CSV COLUMN PRESET", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        CsvPreset.entries.forEach { preset ->
                            SelectableChip(preset.label, state.prefs.csvPreset == preset) { vm.setCsvPreset(preset) }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                scope.launch {
                                    val csv = vm.generateDailyCsv(exportWindowDays)
                                    pendingSavePayload = csv
                                    saveCsvLauncher.launch("somatrix_log_${LocalDate.now()}.csv")
                                }
                            },
                            modifier = Modifier.weight(1f).testTag("export_daily_csv_btn")
                        ) { Text("Save CSV") }
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    val csv = vm.generateDailyCsv(exportWindowDays)
                                    vm.shareTextFile("somatrix_log_${LocalDate.now()}.csv", "text/csv", csv)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Share CSV")
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    val csv = vm.generateInterventionsCsv()
                                    pendingSavePayload = csv
                                    saveCsvLauncher.launch("somatrix_trials_${LocalDate.now()}.csv")
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("Trials CSV") }
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    val summary = vm.generateClinicianSummary(exportWindowDays)
                                    vm.shareTextFile("somatrix_clinician_summary_${LocalDate.now()}.txt", "text/plain", summary)
                                }
                            },
                            modifier = Modifier.weight(1f).testTag("share_summary_btn")
                        ) { Text("1-Page Summary") }
                    }
                    Spacer(Modifier.height(10.dp))
                    SectionHeaderLabel(text = "Full Local Backup & Restore (JSON)")
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    val json = vm.generateJsonBackup()
                                    pendingSavePayload = json
                                    saveJsonLauncher.launch("somatrix_backup_${LocalDate.now()}.json")
                                }
                            },
                            modifier = Modifier.weight(1f).testTag("export_json_backup_btn")
                        ) { Text("Save JSON") }
                        OutlinedButton(
                            onClick = { restoreJsonLauncher.launch(arrayOf("application/json", "*/*")) },
                            modifier = Modifier.weight(1f)
                        ) { Text("Restore JSON") }
                    }
                }
            }

            // 1b. EVIDENCE VAULT BIBLIOGRAPHY & PRIMARY SOURCE POOL
            item {
                MatrixCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SectionHeaderLabel(text = "Evidence Vault Bibliography", trailing = "PRIMARY SOURCES")
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Annotated dump of peer-reviewed science literature, international clinical practice guidelines, and popular patient-advocacy communications (r/cfs, r/POTS, r/MCAS, Dysautonomia Int, Bateman Horne, Ehlers-Danlos Society).",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { showBibliographySheet = true },
                            modifier = Modifier.weight(1f).testTag("open_system_bibliography_btn")
                        ) {
                            Icon(Icons.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Browse")
                        }
                        OutlinedButton(
                            onClick = {
                                val dump = AnnotatedBibliography.generateFullTextDump()
                                vm.shareTextFile("somatrix_annotated_bibliography_${LocalDate.now()}.txt", "text/plain", dump)
                            },
                            modifier = Modifier.weight(1f).testTag("share_system_bibliography_btn")
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Share Dump (.txt)")
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = {
                            val dump = AnnotatedBibliography.generateFullTextDump()
                            pendingSavePayload = dump
                            saveTxtLauncher.launch("somatrix_annotated_bibliography_${LocalDate.now()}.txt")
                        },
                        modifier = Modifier.fillMaxWidth().testTag("save_bibliography_txt_btn")
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save Text File to Device")
                    }
                }
            }

            // 2. RETRO / NOTHING OS THEMES + LIGHT/DARK
            item {
                MatrixCard {
                    SectionHeaderLabel(text = "Colorway & Polarity", trailing = "5 THEMES")
                    Spacer(Modifier.height(8.dp))
                    SettingSwitchRow(
                        title = "Dark Mode",
                        subtitle = "Toggle light or dark variant for every theme",
                        checked = state.prefs.darkMode,
                        testTag = "toggle_dark_mode",
                        onCheckedChange = { vm.setDarkMode(it) }
                    )
                    Spacer(Modifier.height(6.dp))
                    Colorway.entries.forEach { cw ->
                        val active = state.prefs.colorway == cw
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .minimumInteractiveComponentSize()
                                .clickable { vm.setColorway(cw) }
                                .testTag("theme_${cw.name.lowercase()}"),
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) cs.primaryContainer else cs.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, if (active) cs.primary else cs.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(cw.swatchHex))
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(cw.label, style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                                    Text(cw.tagline, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                                }
                                if (active) Text("ACTIVE", style = MaterialTheme.typography.labelSmall, color = cs.primary)
                            }
                        }
                    }
                }
            }

            // 3. CHECK-IN SCHEDULE (All Optional & Custom via Android System Time Picker)
            item {
                MatrixCard {
                    SectionHeaderLabel(text = "Check-In Schedule (Optional & Custom)")
                    Spacer(Modifier.height(6.dp))
                    SettingSwitchRow(
                        title = "Gentle Reminder Notifications",
                        subtitle = "Non-punitive daily nudges for enabled check-ins",
                        checked = state.prefs.remindersEnabled,
                        onCheckedChange = { enable ->
                            if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                vm.updateCheckInSchedule(
                                    state.prefs.morningTimeMinutes,
                                    state.prefs.afternoonTimeMinutes,
                                    state.prefs.eveningTimeMinutes,
                                    state.prefs.nightTimeMinutes,
                                    enable
                                )
                            }
                        }
                    )
                    Spacer(Modifier.height(6.dp))
                    ScheduleToggleTimeRow(
                        label = "Morning (Sunrise)",
                        enabled = state.prefs.morningCheckInEnabled,
                        minutesOfDay = state.prefs.morningTimeMinutes,
                        use24Hour = state.prefs.use24HourTime,
                        onToggle = { vm.setMorningEnabled(it) },
                        onPickTime = {
                            com.example.ui.components.showSystemTimePicker(ctx, state.prefs.morningTimeMinutes, state.prefs.use24HourTime) { picked ->
                                vm.updateCheckInSchedule(picked, state.prefs.afternoonTimeMinutes, state.prefs.eveningTimeMinutes, state.prefs.nightTimeMinutes, state.prefs.remindersEnabled)
                            }
                        }
                    )
                    ScheduleToggleTimeRow(
                        label = "Afternoon (High Sun)",
                        enabled = state.prefs.afternoonCheckInEnabled,
                        minutesOfDay = state.prefs.afternoonTimeMinutes,
                        use24Hour = state.prefs.use24HourTime,
                        onToggle = { vm.setAfternoonEnabled(it) },
                        onPickTime = {
                            com.example.ui.components.showSystemTimePicker(ctx, state.prefs.afternoonTimeMinutes, state.prefs.use24HourTime) { picked ->
                                vm.updateCheckInSchedule(state.prefs.morningTimeMinutes, picked, state.prefs.eveningTimeMinutes, state.prefs.nightTimeMinutes, state.prefs.remindersEnabled)
                            }
                        }
                    )
                    ScheduleToggleTimeRow(
                        label = "Evening (Sunset)",
                        enabled = state.prefs.eveningCheckInEnabled,
                        minutesOfDay = state.prefs.eveningTimeMinutes,
                        use24Hour = state.prefs.use24HourTime,
                        onToggle = { vm.setEveningEnabled(it) },
                        onPickTime = {
                            com.example.ui.components.showSystemTimePicker(ctx, state.prefs.eveningTimeMinutes, state.prefs.use24HourTime) { picked ->
                                vm.updateCheckInSchedule(state.prefs.morningTimeMinutes, state.prefs.afternoonTimeMinutes, picked, state.prefs.nightTimeMinutes, state.prefs.remindersEnabled)
                            }
                        }
                    )
                    ScheduleToggleTimeRow(
                        label = "Night Bridge (11p–2a)",
                        enabled = state.prefs.nightTrackerEnabled,
                        minutesOfDay = state.prefs.nightTimeMinutes,
                        use24Hour = state.prefs.use24HourTime,
                        onToggle = { vm.setNightTrackerEnabled(it) },
                        onPickTime = {
                            com.example.ui.components.showSystemTimePicker(ctx, state.prefs.nightTimeMinutes, state.prefs.use24HourTime) { picked ->
                                vm.updateCheckInSchedule(state.prefs.morningTimeMinutes, state.prefs.afternoonTimeMinutes, state.prefs.eveningTimeMinutes, picked, state.prefs.remindersEnabled)
                            }
                        }
                    )
                }
            }

            // 3b. ALL TRACKERS TOGGLEABLE
            item {
                MatrixCard {
                    SectionHeaderLabel(text = "Active Trackers", trailing = "ALL TOGGLEABLE")
                    Spacer(Modifier.height(6.dp))
                    SettingSwitchRow("Low-Spoon Quick Log", "Calm / Baseline / Flare / Crash bar", state.prefs.quickLogEnabled) { vm.setQuickLogEnabled(it) }
                    SettingSwitchRow("Dot-Matrix Calendar", "Monthly severity heatmap & day picker", state.prefs.calendarEnabled) { vm.setCalendarEnabled(it) }
                    SettingSwitchRow("Sleep Tracker", "Hours, quality, bedtime, wake & wake-ups", state.prefs.sleepTrackerEnabled, testTag = "toggle_sleep_tracker") { vm.setSleepTrackerEnabled(it) }
                    SettingSwitchRow("Visible Stability Score", "Dedicated manual 1–5 stability card on Today", state.prefs.stabilityTrackerEnabled, testTag = "toggle_stability_tracker") { vm.setStabilityTrackerEnabled(it) }
                    SettingSwitchRow("Manual Biometrics", "RHR, HRV & overall severity", state.prefs.biometricsEnabled) { vm.setBiometricsEnabled(it) }
                    SettingSwitchRow("Symptoms & Triggers", "Logged daily symptoms and triggers", state.prefs.symptomsTriggersEnabled) { vm.setSymptomsTriggersEnabled(it) }
                    SettingSwitchRow("Rich-Text Journal Notes", "Optional B/I/U notes card", state.prefs.notesEnabled) { vm.setNotesEnabled(it) }
                    SettingSwitchRow("Moon Phase Tracking", "100% offline math (0 permissions)", state.prefs.moonPhaseEnabled) { vm.setMoonPhaseEnabled(it) }
                    SettingSwitchRow("Barometric Pressure", "Hardware sensor or opt-in Open-Meteo", state.prefs.barometerEnabled) { vm.setBarometerEnabled(it) }
                }
            }

            // 4. HYBRID BAROMETRIC PRESSURE & PLAIN-LANGUAGE INFORMED CONSENT
            item {
                MatrixCard(accentBorder = true) {
                    SectionHeaderLabel(text = "Barometric Pressure & Consent", trailing = "PRIVACY FIRST")
                    Spacer(Modifier.height(8.dp))
                    SettingSwitchRow(
                        title = "Track Barometric Pressure (hPa)",
                        subtitle = if (state.hasHardwareBarometer) "Hardware barometer chip detected (0 permissions)" else "No hardware sensor; use manual or opt-in lookup",
                        checked = state.prefs.barometerEnabled,
                        onCheckedChange = { vm.setBarometerEnabled(it) }
                    )
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = cs.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, cs.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("How One-Shot Pressure Lookup Works", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("• What it asks for: Your rough city/area (coarse location, not GPS pinpoint) and internet access—only when you tap Read.", style = MaterialTheme.typography.bodySmall)
                            Text("• What leaves your phone: Only that rounded rough area is sent to Open-Meteo (free, open-source weather service, no tracking or account) to ask for air pressure (hPa).", style = MaterialTheme.typography.bodySmall)
                            Text("• What is thrown away: Your location is wiped right away. It is never saved to your database, backups, spreadsheets, or logs.", style = MaterialTheme.typography.bodySmall)
                            Text("• What is saved: Only the pressure number (e.g. 1013.2 hPa) and the time you logged it.", style = MaterialTheme.typography.bodySmall)
                            Text("• Your choice: Leave this off to use only your phone's built-in pressure chip (if available) or type the number yourself.", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    SettingSwitchRow(
                        title = "Enable One-Shot Open-Meteo Lookup",
                        subtitle = "Optional fallback when no hardware barometer is present",
                        checked = state.prefs.barometerOpenMeteoConsent,
                        testTag = "toggle_open_meteo_consent",
                        onCheckedChange = { enable ->
                            if (enable) locationPermLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                            else vm.setBarometerOpenMeteoConsent(false)
                        }
                    )
                    Spacer(Modifier.height(6.dp))
                    SettingSwitchRow(
                        title = "Moon Phase Background Tracking",
                        subtitle = "100% offline math — zero permissions, zero network",
                        checked = state.prefs.moonPhaseEnabled,
                        onCheckedChange = { vm.setMoonPhaseEnabled(it) }
                    )
                }
            }

            // 5. ACCESSIBILITY & SECURITY (Approved #2-#5 + 12/24h Time + App Lock)
            item {
                MatrixCard {
                    SectionHeaderLabel(text = "Accessibility & App Lock")
                    Spacer(Modifier.height(6.dp))
                    SettingSwitchRow(
                        title = "Use 24-Hour Time",
                        subtitle = "Off = 12-hour AM/PM · On = 24-hour clock",
                        checked = state.prefs.use24HourTime,
                        testTag = "toggle_24hr_time",
                        onCheckedChange = { vm.setUse24HourTime(it) }
                    )
                    SettingSwitchRow(
                        title = "OLED True-Black Dimming",
                        subtitle = "Pure black background for migraine & photophobia flares",
                        checked = state.prefs.oledTrueBlack,
                        onCheckedChange = { vm.setOledTrueBlack(it) }
                    )
                    SettingSwitchRow(
                        title = "One-Handed Bottom Mode",
                        subtitle = "Places B/I/U toolbar & actions lower for thumb reach",
                        checked = state.prefs.oneHandedMode,
                        onCheckedChange = { vm.setOneHandedMode(it) }
                    )
                    SettingSwitchRow(
                        title = "Brain-Fog / Dyslexia-Friendly Type",
                        subtitle = "Swaps dot-matrix & mono to Lexend with generous line spacing",
                        checked = state.prefs.brainFogDyslexiaMode,
                        testTag = "toggle_dyslexia_mode",
                        onCheckedChange = { vm.setBrainFogDyslexiaMode(it) }
                    )
                    SettingSwitchRow(
                        title = "Reduced Motion",
                        subtitle = "Calms transitions & disables haptics during sensory overload",
                        checked = state.prefs.reducedMotion,
                        onCheckedChange = { vm.setReducedMotion(it) }
                    )
                    SettingSwitchRow(
                        title = "Haptic Confirmation",
                        subtitle = "Subtle tactile ticks when tapping controls",
                        checked = state.prefs.hapticsEnabled,
                        onCheckedChange = { vm.setHapticsEnabled(it) }
                    )
                    SettingSwitchRow(
                        title = "App Lock (Biometric / Device PIN)",
                        subtitle = "Protects your journal if someone borrows your device",
                        checked = state.prefs.appLockEnabled,
                        onCheckedChange = { enable ->
                            val act = ctx as? FragmentActivity
                            if (enable && act != null && !AppLockHelper.canAuthenticate(act)) {
                                vm.notifyMessage("Set a screen lock or biometric on this device first.")
                            } else {
                                vm.setAppLockEnabled(enable)
                            }
                        }
                    )
                }
            }

            // 6. CONDITIONS, ALL 13 EDS SUBTYPES & TRANSPARENCY NOTE
            item {
                MatrixCard {
                    SectionHeaderLabel(
                        text = "Conditions & EDS Genetic Markers",
                        trailing = "${state.conditions.count { it.isSelected }} ACTIVE"
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { showConditionsSheet = true },
                        modifier = Modifier.fillMaxWidth().testTag("manage_conditions_btn")
                    ) { Text("Select Conditions & All 13 EDS Subtypes") }
                    Spacer(Modifier.height(10.dp))
                    Text("WHY ALL 13 EDS SUBTYPES ARE INCLUDED", style = MaterialTheme.typography.labelSmall, color = cs.primary)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        ConditionCatalog.edsCriteriaTransparencyNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                }
            }

            // 7. F-DROID / ZERO-CLOUD HYGIENE BADGE
            item {
                MatrixCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = cs.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("F-DROID & FLOSS HYGIENE", style = MaterialTheme.typography.titleSmall)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Somatrix app code uses 100% open-source AndroidX, Room, DataStore, OkHttp, and SIL OFL bundled fonts. Zero ads, zero trackers, zero cloud accounts. See docs/FDROID_CHECKLIST.md for the post-export steps to strip starter-template build plugins before F-Droid submission.",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = cs.onSurfaceVariant, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Local DB: somatrix_offline.db · Schema v1", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    if (showConditionsSheet) {
        ConditionsPickerSheet(
            conditions = state.conditions,
            onToggle = { code, selected -> vm.setConditionSelected(code, selected) },
            onDismiss = { showConditionsSheet = false }
        )
    }

    if (showBibliographySheet) {
        BibliographyViewerSheet(
            onDismiss = { showBibliographySheet = false },
            onShareDump = { dump ->
                vm.shareTextFile("somatrix_annotated_bibliography_${LocalDate.now()}.txt", "text/plain", dump)
            }
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String? = null,
    onCheckedChange: (Boolean) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = cs.onSurface)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier
        )
    }
}

@Composable
private fun ScheduleToggleTimeRow(
    label: String,
    enabled: Boolean,
    minutesOfDay: Int,
    use24Hour: Boolean,
    onToggle: (Boolean) -> Unit,
    onPickTime: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Switch(checked = enabled, onCheckedChange = onToggle)
            Spacer(Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium, color = if (enabled) cs.onSurface else cs.onSurfaceVariant)
        }
        OutlinedButton(
            onClick = onPickTime,
            enabled = enabled
        ) {
            Text(
                com.example.ui.components.formatTimeOfDay(minutesOfDay, use24Hour),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConditionsPickerSheet(
    conditions: List<com.example.data.model.UserCondition>,
    onToggle: (String, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val grouped = remember(conditions) { conditions.groupBy { it.category } }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text("Select Your Conditions", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Includes HSD, all 13 EDS subtypes with genetic markers, ME/CFS, and underserved conditions.",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
            }
            grouped.forEach { (category, list) ->
                item {
                    Spacer(Modifier.height(6.dp))
                    SectionHeaderLabel(text = category, trailing = "${list.count { it.isSelected }}")
                }
                items(list.size) { idx ->
                    val c = list[idx]
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clickable { onToggle(c.code, !c.isSelected) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (c.isSelected) cs.primaryContainer else cs.surfaceVariant.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, if (c.isSelected) cs.primary else cs.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(c.name, style = MaterialTheme.typography.bodyMedium, color = cs.onSurface)
                                if (c.geneticMarker.isNotBlank()) {
                                    Text("Marker: ${c.geneticMarker}", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                                }
                            }
                            Text(
                                text = if (c.isSelected) "ON" else "OFF",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (c.isSelected) cs.primary else cs.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            item {
                Spacer(Modifier.height(10.dp))
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text("Done") }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}
