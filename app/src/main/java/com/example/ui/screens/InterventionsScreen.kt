package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.CheckInDecision
import com.example.data.model.DoseLog
import com.example.data.model.Intervention
import com.example.data.model.InterventionCategory
import com.example.data.model.InterventionStatus
import com.example.data.model.OnsetStatus
import com.example.ui.SomatrixUiState
import com.example.ui.SomatrixViewModel
import com.example.ui.components.DotScaleGauge
import com.example.ui.components.MatrixCard
import com.example.ui.components.SectionHeaderLabel
import com.example.ui.components.dotMatrixBackdrop
import com.example.ui.theme.LocalSomatrixStyle

private val ONSET_PRESETS = listOf(5, 15, 30, 45, 60, 90, 120)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun InterventionsScreen(
    state: SomatrixUiState,
    vm: SomatrixViewModel,
    prefillTrialName: String? = null,
    prefillTrialSymptoms: String? = null,
    onPrefillConsumed: () -> Unit = {}
) {
    val cs = MaterialTheme.colorScheme
    val style = LocalSomatrixStyle.current
    var showCreateSheet by remember(prefillTrialName) { mutableStateOf(prefillTrialName != null) }
    var logDoseFor by remember { mutableStateOf<Intervention?>(null) }
    var reviewFor by remember { mutableStateOf<Intervention?>(null) }
    var showScienceInfo by remember { mutableStateOf(false) }
    var statusFilter by remember { mutableStateOf<InterventionStatus?>(InterventionStatus.ACTIVE) }

    val filtered = remember(state.interventions, statusFilter) {
        if (statusFilter == null) state.interventions
        else state.interventions.filter { it.status == statusFilter!!.name }
    }

    val pendingOnsetDoses = remember(state.doseLogs) {
        state.doseLogs.filter { it.onsetStatus == OnsetStatus.PENDING.name }.take(5)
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("TRIALS", style = MaterialTheme.typography.displaySmall, color = cs.onBackground)
                        Text(
                            "Log doses, onset minutes & 7-day reviews",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = { showScienceInfo = true },
                        modifier = Modifier.testTag("trials_science_info_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Science,
                            contentDescription = "About applying the scientific method to personal trials",
                            tint = cs.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Passive Onset Timers waiting for "Mark Onset"
            if (pendingOnsetDoses.isNotEmpty()) {
                item {
                    MatrixCard(accentBorder = true) {
                        SectionHeaderLabel(
                            text = "Active Onset Timers",
                            trailing = "${pendingOnsetDoses.size} PENDING"
                        )
                        Spacer(Modifier.height(8.dp))
                        pendingOnsetDoses.forEach { dose ->
                            val ivName = state.interventions.firstOrNull { it.id == dose.interventionId }?.name ?: "Intervention"
                            val elapsedMin = ((System.currentTimeMillis() - dose.takenAtMillis) / 60_000L).toInt().coerceAtLeast(1)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ivName, style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                                    Text(
                                        "${elapsedMin}m elapsed since dose · ${dose.dateIso}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = cs.primary
                                    )
                                }
                                Row {
                                    TextButton(
                                        onClick = { vm.markDoseOnset(dose, OnsetStatus.FELT, null) },
                                        modifier = Modifier.testTag("mark_onset_felt_btn")
                                    ) {
                                        Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Felt Now")
                                    }
                                    TextButton(onClick = { vm.markDoseOnset(dose, OnsetStatus.NO_EFFECT, null) }) {
                                        Text("None")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Status Filter Pills
            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SelectableChip("Active", statusFilter == InterventionStatus.ACTIVE) { statusFilter = InterventionStatus.ACTIVE }
                    SelectableChip("Paused", statusFilter == InterventionStatus.PAUSED) { statusFilter = InterventionStatus.PAUSED }
                    SelectableChip("Stopped", statusFilter == InterventionStatus.STOPPED) { statusFilter = InterventionStatus.STOPPED }
                    SelectableChip("All", statusFilter == null) { statusFilter = null }
                }
            }

            if (filtered.isNotEmpty()) {
                items(filtered, key = { it.id }) { iv ->
                    val ivDoses = state.doseLogs.filter { it.interventionId == iv.id }
                    val ivReviews = state.weeklyCheckIns.filter { it.interventionId == iv.id }.sortedByDescending { it.weekNumber }
                    val since = iv.lastCheckInDateIso
                    val cycleDays = ivDoses
                        .filter { since == null || it.dateIso > since }
                        .map { it.dateIso }
                        .distinct()
                        .size
                    val isDue = iv.status == InterventionStatus.ACTIVE.name && cycleDays >= 7
                    val feltMinutes = ivDoses.filter { it.onsetStatus == OnsetStatus.FELT.name }.mapNotNull { it.onsetMinutes }.sorted()
                    val medianOnset = if (feltMinutes.isNotEmpty()) feltMinutes[feltMinutes.size / 2] else null

                    MatrixCard(accentBorder = isDue) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(iv.name, style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                                Text(
                                    listOf(iv.dosage, iv.frequency, iv.timingNote).filter { it.isNotBlank() }.joinToString(" · ")
                                        .ifBlank { iv.category },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cs.onSurfaceVariant
                                )
                                if (iv.targetSymptoms.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        "Targets: ${iv.targetSymptoms}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cs.onSurfaceVariant
                                    )
                                }
                            }
                            IconButton(onClick = { vm.deleteIntervention(iv.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete trial", modifier = Modifier.size(18.dp))
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        // 7-day cycle dot tracker
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                                for (d in 1..7) {
                                    val filled = d <= cycleDays
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(if (filled) cs.primary else cs.surfaceVariant)
                                    )
                                }
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "$cycleDays/7d cycle",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isDue) cs.primary else cs.onSurfaceVariant
                                )
                            }
                            medianOnset?.let {
                                Text(
                                    text = "MED ONSET ${it}m",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = style.severityMild,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (ivReviews.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = cs.surfaceVariant.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                val latest = ivReviews.first()
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        "Week ${latest.weekNumber} · Effectiveness ${latest.effectivenessScore}/5",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = cs.onSurface
                                    )
                                    Text(
                                        latest.decision,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = cs.primary
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { logDoseFor = iv },
                                modifier = Modifier.weight(1f).testTag("log_dose_btn_${iv.id}")
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Log Dose")
                            }
                            OutlinedButton(
                                onClick = { reviewFor = iv },
                                modifier = Modifier.weight(1f).testTag("weekly_review_btn_${iv.id}")
                            ) {
                                Text(if (isDue) "7d Review ★" else "Review")
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(if (filtered.isEmpty()) 180.dp else 84.dp)) }
        }

        // Bottom area: empty state sitting snugly above the full-width new trial pill
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (filtered.isEmpty()) {
                MatrixCard {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Rounded.Medication,
                            contentDescription = null,
                            tint = cs.onSurfaceVariant,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text("No trials here yet", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Start a supplement, medication, or pacing trial—or pick one from the Evidence Vault in Patterns.",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            Button(
                onClick = { showCreateSheet = true },
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("new_intervention_btn")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("New Trial")
            }
        }
    }

    // Scientific Method Info Sheet
    if (showScienceInfo) {
        ModalBottomSheet(
            onDismissRequest = { showScienceInfo = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.Science,
                        contentDescription = null,
                        tint = cs.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "N-of-1 Trials in Real Life",
                        style = MaterialTheme.typography.headlineSmall,
                        color = cs.onSurface
                    )
                }
                Text(
                    "Living with chronic illness means you rarely get a sterile lab. Sleep, weather shifts, hormones, stress, and overlapping symptoms make it genuinely hard to control every variable at once.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = cs.onSurfaceVariant
                )
                Text(
                    "That doesn't make your observations meaningless. With intentional, consistent record keeping—logging what changed, when relief started (onset minutes), what else was happening that day, and reflecting after 7 logged days to assess any patterns emerging—you can spot trends that memory alone misses.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = cs.onSurface
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = cs.surfaceVariant.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, cs.primary.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "“Remember kids, the only difference between screwing around and science is writing it down.”",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = cs.onSurface
                        )
                        Text(
                            text = "— Adam Savage, MythBusters (“Bouncing Bullet,” Season 10, Ep. 8 / 2012 Ep. 2). Originally remarked off-camera by ballistics expert Alex Jason.",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                }
                Text(
                    "Practical tips:\n• When safe and advised by your clinician, change one variable at a time.\n• Use 7-day check-ins to separate one-off good/bad days from real trends.\n• Bring the exported Trials CSV to appointments as calm, structured evidence.",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
                Button(
                    onClick = { showScienceInfo = false },
                    modifier = Modifier.fillMaxWidth().testTag("close_science_info_btn")
                ) { Text("Got It") }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // Create Intervention Sheet
    if (showCreateSheet) {
        var name by remember { mutableStateOf(prefillTrialName.orEmpty()) }
        var dosage by remember { mutableStateOf("") }
        var frequency by remember { mutableStateOf("Daily") }
        var timingNote by remember { mutableStateOf("") }
        var targetSymptoms by remember { mutableStateOf(prefillTrialSymptoms.orEmpty()) }
        var category by remember { mutableStateOf(InterventionCategory.SUPPLEMENT) }

        ModalBottomSheet(
            onDismissRequest = {
                showCreateSheet = false
                onPrefillConsumed()
            },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Start New Intervention Trial", style = MaterialTheme.typography.headlineSmall)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Intervention Name (e.g. Magnesium Glycinate)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("trial_name_input")
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    InterventionCategory.entries.forEach { cat ->
                        SelectableChip(cat.label, category == cat) { category = cat }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dosage,
                        onValueChange = { dosage = it },
                        label = { Text("Dosage") },
                        placeholder = { Text("200 mg") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = frequency,
                        onValueChange = { frequency = it },
                        label = { Text("Frequency") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = timingNote,
                    onValueChange = { timingNote = it },
                    label = { Text("Timing (e.g. 60m before bed)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = targetSymptoms,
                    onValueChange = { targetSymptoms = it },
                    label = { Text("Target Symptoms") },
                    placeholder = { Text("Muscle cramping, sleep, brain fog") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        vm.createIntervention(name, category.name, dosage, frequency, timingNote, targetSymptoms, "")
                        showCreateSheet = false
                        onPrefillConsumed()
                    },
                    enabled = name.isNotBlank(),
                    modifier = Modifier.fillMaxWidth().testTag("save_new_trial_btn")
                ) { Text("Start 7-Day Trial") }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // Log Dose + Onset Time (Minutes) Sheet
    logDoseFor?.let { iv ->
        var onsetStatus by remember { mutableStateOf(OnsetStatus.PENDING) }
        var onsetMinText by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }

        ModalBottomSheet(
            onDismissRequest = { logDoseFor = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Log Dose · ${iv.name}", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Record effectiveness onset time now, or start a passive timer and tap \"Felt Now\" later.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = cs.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OnsetStatus.entries.forEach { st ->
                        SelectableChip(
                            label = when (st) {
                                OnsetStatus.PENDING -> "Start Timer"
                                OnsetStatus.FELT -> "Felt Effect"
                                OnsetStatus.NO_EFFECT -> "No Effect"
                            },
                            selected = onsetStatus == st
                        ) { onsetStatus = st }
                    }
                }
                if (onsetStatus == OnsetStatus.FELT) {
                    Text("ONSET TIME (MINUTES)", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ONSET_PRESETS.forEach { m ->
                            val label = if (m == 120) "120m+" else "${m}m"
                            SelectableChip(label, onsetMinText == m.toString()) { onsetMinText = m.toString() }
                        }
                    }
                    OutlinedTextField(
                        value = onsetMinText,
                        onValueChange = { onsetMinText = it.filter(Char::isDigit).take(4) },
                        label = { Text("Exact minutes to onset") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("onset_minutes_input")
                    )
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Optional dose note") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        vm.logDose(
                            interventionId = iv.id,
                            onsetMinutes = onsetMinText.toIntOrNull(),
                            onsetStatus = onsetStatus,
                            note = note
                        )
                        logDoseFor = null
                    },
                    modifier = Modifier.fillMaxWidth().testTag("confirm_log_dose_btn")
                ) { Text("Save Dose Log") }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // 7-Day Subjective Effectiveness Review Sheet
    reviewFor?.let { iv ->
        var score by remember { mutableStateOf(3) }
        var sideEffects by remember { mutableStateOf("") }
        var notes by remember { mutableStateOf("") }
        var decision by remember { mutableStateOf(CheckInDecision.CONTINUE) }
        val labels = mapOf(1 to "Worsened", 2 to "No Change", 3 to "Mild Help", 4 to "Moderate", 5 to "Strong Help")

        ModalBottomSheet(
            onDismissRequest = { reviewFor = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("7-Day Check-In · ${iv.name}", style = MaterialTheme.typography.headlineSmall)
                DotScaleGauge(
                    value = score,
                    max = 5,
                    label = "Effectiveness: ${labels[score] ?: ""}",
                    onSelect = { score = it },
                    activeColor = style.severityMild
                )
                Text("NEXT STEP", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CheckInDecision.entries.forEach { d ->
                        SelectableChip(d.label, decision == d) { decision = d }
                    }
                }
                OutlinedTextField(
                    value = sideEffects,
                    onValueChange = { sideEffects = it },
                    label = { Text("Side effects (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes for your clinician") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        vm.submitWeeklyCheckIn(iv, score, sideEffects, decision, notes)
                        reviewFor = null
                    },
                    modifier = Modifier.fillMaxWidth().testTag("submit_weekly_review_btn")
                ) { Text("Save Weekly Check-In") }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
