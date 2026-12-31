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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.SomatrixUiState
import com.example.ui.SomatrixViewModel
import com.example.ui.components.MatrixCard
import com.example.ui.components.SectionHeaderLabel
import com.example.ui.components.dotMatrixBackdrop
import com.example.ui.theme.Colorway

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    state: SomatrixUiState,
    vm: SomatrixViewModel
) {
    val cs = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background)
            .dotMatrixBackdrop(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                com.example.ui.components.SomatrixBrandTitle(
                    yourColor = androidx.compose.ui.graphics.Color.White,
                    somatrixColor = cs.primary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Soma(tic) · Matrix — Your offline chronic illness journal & interoception tracker.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = cs.onBackground
                )
            }

            MatrixCard {
                SectionHeaderLabel(text = "Choose Aesthetic")
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Colorway.entries.forEach { cw ->
                        val active = state.prefs.colorway == cw
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { vm.setColorway(cw) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) cs.primaryContainer else cs.surfaceVariant,
                            border = BorderStroke(1.dp, if (active) cs.primary else cs.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(cw.swatchHex))
                                Spacer(Modifier.width(6.dp))
                                Text(cw.label, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SelectableChip("Dark", state.prefs.darkMode) { vm.setDarkMode(true) }
                    SelectableChip("Light", !state.prefs.darkMode) { vm.setDarkMode(false) }
                    SelectableChip("OLED Black", state.prefs.oledTrueBlack) { vm.setOledTrueBlack(!state.prefs.oledTrueBlack) }
                }
            }

            MatrixCard {
                SectionHeaderLabel(text = "Conditions (Optional — Editable Anytime)")
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    state.conditions.take(16).forEach { c ->
                        val label = c.code.replace("_", "/")
                        SelectableChip(label, c.isSelected) { vm.setConditionSelected(c.code, !c.isSelected) }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Full list including all 13 EDS subtypes with genetic markers & underserved conditions is in System → Conditions.",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant
                )
            }

            val ctx = androidx.compose.ui.platform.LocalContext.current
            MatrixCard {
                SectionHeaderLabel(text = "Afternoon Check-In Time (Optional)")
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        com.example.ui.components.formatTimeOfDay(state.prefs.afternoonTimeMinutes, state.prefs.use24HourTime),
                        style = MaterialTheme.typography.headlineSmall,
                        color = cs.primary
                    )
                    OutlinedButton(onClick = {
                        com.example.ui.components.showSystemTimePicker(
                            ctx,
                            state.prefs.afternoonTimeMinutes,
                            state.prefs.use24HourTime
                        ) { picked ->
                            vm.updateCheckInSchedule(
                                state.prefs.morningTimeMinutes,
                                picked,
                                state.prefs.eveningTimeMinutes,
                                state.prefs.nightTimeMinutes,
                                false
                            )
                        }
                    }) { Text("Set Time") }
                }
            }

            Button(
                onClick = { vm.completeOnboarding() },
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("finish_onboarding_btn")
            ) {
                Text("Enter Your Somatrix")
            }
        }
    }
}
