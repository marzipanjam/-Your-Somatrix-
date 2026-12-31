package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.example.data.model.CheckInSlot
import com.example.data.model.CheckInSlotEntry
import com.example.data.model.ConditionCatalog
import com.example.data.model.DailyLog
import com.example.ui.components.DotScaleGauge
import com.example.ui.components.RichTextEditorCard
import com.example.ui.theme.LocalSomatrixStyle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CheckInSheet(
    slot: CheckInSlot,
    existingSlot: CheckInSlotEntry?,
    currentDayLog: DailyLog?,
    toolbarAtBottom: Boolean,
    showStability: Boolean = true,
    onDismiss: () -> Unit,
    onSave: (
        severity: Int,
        stabilityScore: Int?,
        restingHr: Int?,
        hrvMs: Int?,
        sleepQuality: Int?,
        somaticTags: List<String>,
        noteMarkup: String,
        symptoms: List<Pair<String, Int>>,
        triggers: List<Pair<String, Int>>
    ) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val style = LocalSomatrixStyle.current

    var severity by remember { mutableStateOf(existingSlot?.severity ?: currentDayLog?.overallSeverity ?: 0) }
    var stability by remember { mutableStateOf(currentDayLog?.stabilityScore ?: 0) }
    var sleep by remember { mutableStateOf(currentDayLog?.sleepQuality ?: 0) }
    var hrText by remember { mutableStateOf(currentDayLog?.restingHr?.toString().orEmpty()) }
    var hrvText by remember { mutableStateOf(currentDayLog?.hrvMs?.toString().orEmpty()) }
    var noteField by remember { mutableStateOf(TextFieldValue(existingSlot?.noteMarkup.orEmpty())) }

    val selectedSomatic = remember {
        mutableStateListOf<String>().apply {
            existingSlot?.somaticCheckTags?.split(",")?.filter { it.isNotBlank() }?.let { addAll(it) }
        }
    }
    val selectedSymptoms = remember { mutableStateListOf<String>() }
    val selectedTriggers = remember { mutableStateListOf<String>() }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val bridgeNextDate = remember(currentDayLog?.dateIso) {
                runCatching { java.time.LocalDate.parse(currentDayLog?.dateIso ?: java.time.LocalDate.now().toString()).plusDays(1) }
                    .getOrElse { java.time.LocalDate.now().plusDays(1) }
            }
            Text(
                text = when (slot) {
                    CheckInSlot.NIGHT -> "NIGHT BRIDGE · 11 PM – 2 AM"
                    else -> "${slot.label.uppercase()} CHECK-IN"
                },
                style = MaterialTheme.typography.headlineSmall,
                color = cs.onSurface
            )
            Text(
                text = when (slot) {
                    CheckInSlot.MORNING -> if (showStability) "Check your wake baseline, Stability Score, and sleep." else "Check your wake baseline and sleep."
                    CheckInSlot.AFTERNOON -> "Gentle midday pause: notice any dips, cues, or triggers."
                    CheckInSlot.EVENING -> "Evening wrap: late flares, rest needs, and notes."
                    CheckInSlot.NIGHT -> "Logged between ${currentDayLog?.dateIso ?: "today"} and $bridgeNextDate (11:00 PM – 2:00 AM window)."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = cs.onSurfaceVariant
            )

            DotScaleGauge(severity, max = 10, label = "Current Symptom Severity", onSelect = { severity = it })

            if (showStability && (slot == CheckInSlot.MORNING || stability > 0)) {
                DotScaleGauge(stability, max = 5, label = "Stability Score (Manual)", onSelect = { stability = it }, activeColor = style.severityMild)
            }
            if (slot == CheckInSlot.MORNING) {
                DotScaleGauge(sleep, max = 5, label = "Sleep Quality", onSelect = { sleep = it }, activeColor = cs.secondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = hrText,
                        onValueChange = { hrText = it.filter(Char::isDigit).take(3) },
                        label = { Text("RHR (bpm)") },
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
            }

            // Interoception / Somatic Body-Check Tags
            Text("SOMATIC / INTEROCEPTION CHECK", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ConditionCatalog.somaticCheckTags.forEach { tag ->
                    val chosen = selectedSomatic.contains(tag)
                    SelectableChip(tag, chosen) {
                        if (chosen) selectedSomatic.remove(tag) else selectedSomatic.add(tag)
                    }
                }
            }

            // Quick Symptom Pick
            Text("QUICK SYMPTOMS", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ConditionCatalog.symptomPresets.take(10).forEach { (name, _) ->
                    val chosen = selectedSymptoms.contains(name)
                    SelectableChip(name, chosen) {
                        if (chosen) selectedSymptoms.remove(name) else selectedSymptoms.add(name)
                    }
                }
            }

            // Quick Trigger Pick
            Text("QUICK TRIGGERS", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ConditionCatalog.triggerPresets.take(8).forEach { (name, _) ->
                    val chosen = selectedTriggers.contains(name)
                    SelectableChip(name, chosen) {
                        if (chosen) selectedTriggers.remove(name) else selectedTriggers.add(name)
                    }
                }
            }

            RichTextEditorCard(
                value = noteField,
                onValueChange = { noteField = it },
                label = "Slot Notes (Bold / Italic / Underline)",
                toolbarAtBottom = toolbarAtBottom
            )

            Button(
                onClick = {
                    val defaultSymSev = (severity / 2).coerceIn(1, 5)
                    onSave(
                        severity,
                        stability.takeIf { it > 0 },
                        hrText.toIntOrNull(),
                        hrvText.toIntOrNull(),
                        sleep.takeIf { it > 0 },
                        selectedSomatic.toList(),
                        noteField.text,
                        selectedSymptoms.map { it to defaultSymSev },
                        selectedTriggers.map { it to 3 }
                    )
                },
                modifier = Modifier.fillMaxWidth().testTag("save_checkin_slot_btn")
            ) {
                Text("Save ${slot.label} Check-In")
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuickItemPickerSheet(
    title: String,
    presets: List<Pair<String, String>>,
    scaleLabel: String,
    onDismiss: () -> Unit,
    onAdd: (name: String, category: String, score: Int) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    var customName by remember { mutableStateOf("") }
    var chosenCategory by remember { mutableStateOf("General") }
    var score by remember { mutableStateOf(3) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(title, style = MaterialTheme.typography.headlineSmall)
            OutlinedTextField(
                value = customName,
                onValueChange = { customName = it },
                label = { Text("Custom or tap preset below") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            DotScaleGauge(score, max = 5, label = scaleLabel, onSelect = { score = it })
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                presets.forEach { (name, cat) ->
                    SelectableChip(name, customName == name) {
                        customName = name
                        chosenCategory = cat
                    }
                }
            }
            Button(
                onClick = { onAdd(customName.trim(), chosenCategory, score) },
                enabled = customName.isNotBlank(),
                modifier = Modifier.fillMaxWidth().testTag("confirm_quick_item_btn")
            ) {
                Text("Add $title".replace("Add Add", "Add"))
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun SelectableChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = if (selected) cs.primaryContainer else cs.surfaceVariant.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, if (selected) cs.primary else cs.outlineVariant)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) cs.onPrimaryContainer else cs.onSurface,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
        )
    }
}
