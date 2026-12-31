package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.EvidenceDirection
import com.example.data.model.EvidenceTier
import com.example.ui.SomatrixUiState
import com.example.ui.components.MatrixCard
import com.example.ui.components.SectionHeaderLabel
import com.example.ui.components.SourceTierBadge
import com.example.ui.components.SparklineChart
import com.example.ui.components.dotMatrixBackdrop
import com.example.ui.theme.LocalSomatrixStyle

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun PatternsScreen(
    state: SomatrixUiState,
    onStartTrialFromEvidence: (name: String, targetSymptoms: String) -> Unit,
    onShareBibliography: (String) -> Unit = {}
) {
    val cs = MaterialTheme.colorScheme
    val style = LocalSomatrixStyle.current
    var showVault by remember { mutableStateOf(false) }
    var showTierInfo by remember { mutableStateOf(false) }
    var showBibliographySheet by remember { mutableStateOf(false) }

    // Evidence Vault Filters
    var searchQuery by remember { mutableStateOf("") }
    var tierFilter by remember { mutableStateOf<EvidenceTier?>(null) }
    var dirFilter by remember { mutableStateOf<EvidenceDirection?>(null) }

    val filteredEvidence = remember(state.evidenceEntries, searchQuery, tierFilter, dirFilter) {
        state.evidenceEntries.filter { ev ->
            val matchTier = tierFilter == null || ev.tier == tierFilter!!.name
            val matchDir = dirFilter == null || ev.direction == dirFilter!!.name
            val q = searchQuery.trim().lowercase()
            val matchQuery = q.isEmpty() ||
                ev.title.lowercase().contains(q) ||
                ev.itemName.lowercase().contains(q) ||
                ev.symptomTags.lowercase().contains(q) ||
                ev.conditionTags.lowercase().contains(q) ||
                ev.summary.lowercase().contains(q)
            matchTier && matchDir && matchQuery
        }
    }

    val analysis = state.analysis
    val sparklinePoints = remember(state.dailyLogs) {
        state.dailyLogs
            .sortedBy { it.dateIso }
            .takeLast(14)
            .map { it.overallSeverity.toFloat() to it.stabilityScore?.toFloat() }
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
                    Text(
                        if (showVault) "EVIDENCE VAULT" else "MY PATTERNS",
                        style = MaterialTheme.typography.displaySmall,
                        color = cs.onBackground
                    )
                    Text(
                        if (showVault) "Curated offline peer-reviewed & community pool" else "0–72h lag windows, onset stats & trends",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant
                    )
                }
            }

            // Segmented Switcher
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SegmentTab("My Patterns", !showVault, Modifier.weight(1f).testTag("tab_my_patterns")) { showVault = false }
                    SegmentTab("Evidence Vault", showVault, Modifier.weight(1f).testTag("tab_evidence_vault")) { showVault = true }
                }
            }

            if (!showVault) {
                // MY PATTERNS VIEW
                item {
                    MatrixCard {
                        SectionHeaderLabel(text = "14-Day Severity vs. Stability", trailing = "${sparklinePoints.size} DAYS")
                        Spacer(Modifier.height(8.dp))
                        if (sparklinePoints.isEmpty()) {
                            Text(
                                "Log daily severity and Stability Scores on the Today tab to draw your trend curve.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = cs.onSurfaceVariant
                            )
                        } else {
                            SparklineChart(sparklinePoints)
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                Text("● Severity (0–10)", style = MaterialTheme.typography.labelSmall, color = style.severityHigh)
                                Text("● Stability (scaled)", style = MaterialTheme.typography.labelSmall, color = style.severityMild)
                            }
                        }
                    }
                }

                // Trigger Lag Correlations (0h / 24h / 48h / 72h for PEM)
                item {
                    MatrixCard {
                        SectionHeaderLabel(text = "Trigger-to-Flare Lag (0–72h)", trailing = "PEM AWARE")
                        Spacer(Modifier.height(8.dp))
                        if (analysis.lagCorrelations.isEmpty()) {
                            Text(
                                "No trigger correlations yet. Log triggers and daily severity to see delayed 24–72h crash offsets.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = cs.onSurfaceVariant
                            )
                        } else {
                            analysis.lagCorrelations.take(8).forEach { c ->
                                val sign = if (c.deltaSeverity >= 0) "+" else ""
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(c.triggerName, style = MaterialTheme.typography.bodyLarge, color = cs.onSurface)
                                        Text(
                                            "Peak lag +${c.bestLagHours}h · n=${c.occurrences} · avg ${c.avgSeverityAfterTrigger}/10",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = cs.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = "$sign${c.deltaSeverity}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (c.deltaSeverity >= 1.5f) style.severityHigh else cs.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Intervention Onset & Effectiveness Summary
                item {
                    MatrixCard {
                        SectionHeaderLabel(text = "Intervention Onset & 7d Efficacy")
                        Spacer(Modifier.height(8.dp))
                        if (analysis.interventionInsights.isEmpty()) {
                            Text(
                                "Start a trial to see median onset time (minutes) and multi-week subjective ratings.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = cs.onSurfaceVariant
                            )
                        } else {
                            analysis.interventionInsights.forEach { ins ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(ins.name, style = MaterialTheme.typography.bodyLarge)
                                        val onsetText = ins.medianOnsetMinutes?.let {
                                            "median ${it}m (${ins.minOnsetMinutes}–${ins.maxOnsetMinutes}m)"
                                        } ?: "no onset logged"
                                        Text(
                                            "${ins.daysLogged}d logged · $onsetText",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = cs.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = ins.latestEffectiveness?.let { "$it/5" } ?: "Pending",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = cs.primary
                                    )
                                }
                            }
                        }
                    }
                }

                // Environmental Correlations (Barometric Pressure & Moon Phase)
                if (state.prefs.barometerEnabled || state.prefs.moonPhaseEnabled) {
                    item {
                        MatrixCard {
                            SectionHeaderLabel(text = "Pressure & Lunar Context")
                            Spacer(Modifier.height(8.dp))
                            if (state.prefs.barometerEnabled) {
                                val drop = analysis.pressureDropInsight
                                val steady = analysis.pressureSteadyInsight
                                if (drop == null && steady == null) {
                                    Text(
                                        "Log barometric pressure on 2+ days to detect ≥4 hPa drop sensitivity.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = cs.onSurfaceVariant
                                    )
                                } else {
                                    drop?.let {
                                        Text(
                                            "• ${it.label} (n=${it.sampleCount}): avg ${"%.1f".format(it.avgSeverity)}/10",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                    steady?.let {
                                        Text(
                                            "• ${it.label} (n=${it.sampleCount}): avg ${"%.1f".format(it.avgSeverity)}/10",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                            if (state.prefs.moonPhaseEnabled && analysis.moonInsights.isNotEmpty()) {
                                Spacer(Modifier.height(6.dp))
                                Text("LUNAR PHASE AVERAGES", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                                analysis.moonInsights.take(4).forEach { m ->
                                    Text(
                                        "• ${m.label} (n=${m.sampleCount}): avg ${"%.1f".format(m.avgSeverity)}/10",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cs.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // EVIDENCE VAULT VIEW
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(" search intervention, condition, or symptom") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("evidence_search_input")
                    )
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FlowRow(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SelectableChip("All Tiers", tierFilter == null) { tierFilter = null }
                            EvidenceTier.entries.forEach { t ->
                                SelectableChip(t.label, tierFilter == t) { tierFilter = if (tierFilter == t) null else t }
                            }
                            SelectableChip("Helps", dirFilter == EvidenceDirection.INTERVENTION) {
                                dirFilter = if (dirFilter == EvidenceDirection.INTERVENTION) null else EvidenceDirection.INTERVENTION
                            }
                            SelectableChip("Triggers", dirFilter == EvidenceDirection.TRIGGER) {
                                dirFilter = if (dirFilter == EvidenceDirection.TRIGGER) null else EvidenceDirection.TRIGGER
                            }
                        }
                        IconButton(
                            onClick = { showTierInfo = true },
                            modifier = Modifier.testTag("evidence_tier_info_btn")
                        ) {
                            Icon(
                                Icons.Rounded.Info,
                                contentDescription = "Explain source tiers",
                                tint = cs.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            stringResource(R.string.cds_medical_disclaimer),
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = { showBibliographySheet = true },
                            modifier = Modifier.testTag("open_vault_bibliography_btn")
                        ) {
                            Icon(Icons.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Bibliography")
                        }
                    }
                }
                items(filteredEvidence, key = { it.id }) { ev ->
                    val tierEnum = runCatching { EvidenceTier.valueOf(ev.tier) }.getOrDefault(EvidenceTier.COMMUNITY_SIGNAL)
                    val isIntervention = ev.direction == EvidenceDirection.INTERVENTION.name
                    MatrixCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SourceTierBadge(tierEnum)
                            Text(
                                text = if (isIntervention) "HELPS" else "TRIGGER",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isIntervention) style.severityMild else style.severityHigh
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(ev.title, style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                        Spacer(Modifier.height(4.dp))
                        Text(ev.summary, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
                        if (ev.practicalNote.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(ev.practicalNote, style = MaterialTheme.typography.bodySmall, color = cs.onSurface)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Conditions: ${ev.conditionTags.replace(",", ", ")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant
                        )
                        Text(
                            "Source Pool: ${ev.sourceOrigin}",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                        if (isIntervention) {
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = { onStartTrialFromEvidence(ev.itemName, ev.symptomTags.replace(",", ", ")) },
                                modifier = Modifier.testTag("start_trial_from_ev_${ev.id}")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Start 7-Day Trial")
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    // Tier Information Sheet
    if (showTierInfo) {
        ModalBottomSheet(
            onDismissRequest = { showTierInfo = false },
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
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = cs.primary, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Understanding Evidence Tiers", style = MaterialTheme.typography.headlineSmall, color = cs.onSurface)
                }
                Text(
                    "Chronic illnesses like EDS, POTS, MCAS, and ME/CFS often sit in areas where scientific research is emerging or historically underfunded. Somatrix transparently labels sources into three distinct tiers so you and your clinician know where every finding comes from:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = cs.onSurfaceVariant
                )

                // Tier 1 Card
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = cs.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, cs.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SourceTierBadge(EvidenceTier.PEER_REVIEWED)
                            Spacer(Modifier.width(8.dp))
                            Text("Tier 1: Peer-Reviewed Medical Literature", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            "Rigorous randomized controlled trials (RCTs), prospective cohort studies, systematic reviews, and meta-analyses published in indexed journals (e.g., Cochrane, JACC, PLoS One, AJCN, PubMed). Gold standard for physiological mechanisms.",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurface
                        )
                    }
                }

                // Tier 2 Card
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = cs.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, cs.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SourceTierBadge(EvidenceTier.CLINICAL_CONSENSUS)
                            Spacer(Modifier.width(8.dp))
                            Text("Tier 2: Clinical Consensus & Practice Guidelines", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            "Official consensus criteria, specialist clinical management guidelines, and expert medical society papers (e.g., 2017 EDS International Classification, Heart Rhythm Society POTS consensus, NICE NG206, CDC ME/CFS guidelines, Sjögren's Foundation).",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurface
                        )
                    }
                }

                // Tier 3 Card
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = cs.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, cs.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SourceTierBadge(EvidenceTier.COMMUNITY_SIGNAL)
                            Spacer(Modifier.width(8.dp))
                            Text("Tier 3: Community Signal & Patient Experience", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            "High-frequency patterns aggregated across patient forums, Reddit (r/cfs, r/POTS, r/MCAS, r/ehlersdanlos), Tumblr, and public Discord pacing groups. Surfaces emerging interventions, formulation intolerances, and delayed triggers that trials haven't captured yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurface
                        )
                    }
                }

                Button(
                    onClick = { showTierInfo = false },
                    modifier = Modifier.fillMaxWidth().testTag("close_tier_info_btn")
                ) { Text("Got It") }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showBibliographySheet) {
        com.example.ui.components.BibliographyViewerSheet(
            onDismiss = { showBibliographySheet = false },
            onShareDump = onShareBibliography
        )
    }
}

@Composable
private fun SegmentTab(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) cs.primary else cs.surface,
        border = BorderStroke(1.dp, if (selected) cs.primary else cs.outlineVariant)
    ) {
        Box(modifier = Modifier.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) cs.onPrimary else cs.onSurface
            )
        }
    }
}
