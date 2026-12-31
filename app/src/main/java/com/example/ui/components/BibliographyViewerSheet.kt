package com.example.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AnnotatedBibliography
import com.example.data.model.BibliographyTopic

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BibliographyViewerSheet(
    onDismiss: () -> Unit,
    onShareDump: (String) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val clipboardManager = LocalClipboardManager.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var copyConfirmation by remember { mutableStateOf(false) }

    val categories = remember {
        listOf("All") + AnnotatedBibliography.topics.map { it.category }.distinct()
    }

    val filteredTopics = remember(searchQuery, selectedCategory) {
        AnnotatedBibliography.topics.filter { topic ->
            val matchCategory = selectedCategory == null || selectedCategory == "All" || topic.category == selectedCategory
            val q = searchQuery.trim().lowercase()
            val matchQuery = q.isEmpty() ||
                topic.topicTitle.lowercase().contains(q) ||
                topic.summary.lowercase().contains(q) ||
                topic.primaryLiterature.any {
                    it.authors.lowercase().contains(q) ||
                    it.title.lowercase().contains(q) ||
                    it.journal.lowercase().contains(q) ||
                    it.keyFinding.lowercase().contains(q)
                } ||
                topic.popularCommunications.any {
                    it.authorOrOrganization.lowercase().contains(q) ||
                    it.titleOrPlatform.lowercase().contains(q) ||
                    it.practicalTranslation.lowercase().contains(q)
                }
            matchCategory && matchQuery
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 8.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.MenuBook,
                        contentDescription = null,
                        tint = cs.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            "Annotated Evidence Bibliography",
                            style = MaterialTheme.typography.titleLarge,
                            color = cs.onSurface
                        )
                        Text(
                            "Primary science literature & patient advocacy translations",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close bibliography")
                }
            }

            Spacer(Modifier.height(10.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search authors, DOI, magnesium, POTS, PEM...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("bibliography_search_input")
            )

            Spacer(Modifier.height(8.dp))

            // Category Filter Chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                categories.forEach { cat ->
                    val isSelected = (selectedCategory == null && cat == "All") || (selectedCategory == cat)
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { selectedCategory = if (cat == "All") null else cat },
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) cs.primaryContainer else cs.surfaceVariant.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, if (isSelected) cs.primary else cs.outlineVariant)
                    ) {
                        Text(
                            text = cat,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) cs.onPrimaryContainer else cs.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Action Buttons: Share Dump & Copy
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        val dump = AnnotatedBibliography.generateFullTextDump()
                        onShareDump(dump)
                    },
                    modifier = Modifier.weight(1f).testTag("share_bibliography_btn")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Export Dump (.txt)")
                }
                OutlinedButton(
                    onClick = {
                        val dump = AnnotatedBibliography.generateFullTextDump()
                        clipboardManager.setText(AnnotatedString(dump))
                        copyConfirmation = true
                    },
                    modifier = Modifier.weight(1f).testTag("copy_bibliography_btn")
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (copyConfirmation) "Copied!" else "Copy All")
                }
            }

            Spacer(Modifier.height(12.dp))

            // Topics List
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredTopics, key = { it.id }) { topic ->
                    BibliographyTopicCard(topic)
                }

                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
fun BibliographyTopicCard(topic: BibliographyTopic) {
    val cs = MaterialTheme.colorScheme

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = cs.surface,
        border = BorderStroke(1.dp, cs.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Category & Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = topic.category.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = topic.topicTitle,
                style = MaterialTheme.typography.titleMedium,
                color = cs.onSurface
            )
            Text(
                text = topic.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = cs.onSurfaceVariant
            )

            Spacer(Modifier.height(4.dp))

            // Primary Literature Section
            Text(
                text = "PRIMARY SCIENCE & MEDICAL LITERATURE",
                style = MaterialTheme.typography.labelSmall,
                color = cs.primary,
                fontWeight = FontWeight.Bold
            )
            topic.primaryLiterature.forEachIndexed { idx, lit ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = cs.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(0.5.dp, cs.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = lit.authors,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = cs.onSurface
                        )
                        Text(
                            text = "\"${lit.title}\" (${lit.year})",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = cs.onSurface
                        )
                        Text(
                            text = "${lit.journal}, ${lit.citationDetails} · ${lit.identifier}",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.primary
                        )
                        Text(
                            text = "Design: ${lit.studyDesign}",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant
                        )
                        Text(
                            text = "Finding: ${lit.keyFinding}",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurface
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            // Popular Communications Section
            Text(
                text = "POPULAR COMMUNICATION & PATIENT ADVOCACY TRANSLATIONS",
                style = MaterialTheme.typography.labelSmall,
                color = cs.primary,
                fontWeight = FontWeight.Bold
            )
            topic.popularCommunications.forEach { pop ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = cs.surfaceVariant.copy(alpha = 0.35f),
                    border = BorderStroke(0.5.dp, cs.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(cs.secondary)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = pop.authorOrOrganization,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = cs.onSurface
                            )
                        }
                        Text(
                            text = pop.titleOrPlatform,
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant
                        )
                        Text(
                            text = "Reach: ${pop.reachAndFormat}",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant
                        )
                        Text(
                            text = "Translation: ${pop.practicalTranslation}",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurface
                        )
                    }
                }
            }

            // Safety Notes
            if (topic.clinicalSafetyNotes.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = cs.errorContainer.copy(alpha = 0.15f),
                    border = BorderStroke(0.5.dp, cs.error.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Safety Note: ${topic.clinicalSafetyNotes}",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurface,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }
    }
}
