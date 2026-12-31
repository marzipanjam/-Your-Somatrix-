package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FormatBold
import androidx.compose.material.icons.rounded.FormatItalic
import androidx.compose.material.icons.rounded.FormatUnderlined
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import android.app.TimePickerDialog
import android.content.Context
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import com.example.data.model.CheckInSlot
import com.example.data.model.CheckInSlotEntry
import com.example.data.model.DailyLog
import com.example.data.model.EvidenceTier
import com.example.domain.FormatAction
import com.example.domain.MoonPhaseCalculator
import com.example.domain.RichTextMarkup
import com.example.ui.theme.LocalSomatrixStyle
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun formatTimeOfDay(minutesOfDay: Int, use24Hour: Boolean): String {
    val h24 = (minutesOfDay / 60).coerceIn(0, 23)
    val m = (minutesOfDay % 60).coerceIn(0, 59)
    return if (use24Hour) {
        "%02d:%02d".format(h24, m)
    } else {
        val period = if (h24 < 12) "AM" else "PM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        "$h12:%02d $period".format(m)
    }
}

fun showSystemTimePicker(
    context: Context,
    initialMinutes: Int,
    use24Hour: Boolean,
    onTimePicked: (Int) -> Unit
) {
    val hour = (initialMinutes / 60).coerceIn(0, 23)
    val minute = (initialMinutes % 60).coerceIn(0, 59)
    TimePickerDialog(
        context,
        { _, h, m -> onTimePicked(h * 60 + m) },
        hour,
        minute,
        use24Hour
    ).show()
}

@Composable
fun SomatrixBrandTitle(
    yourColor: Color,
    somatrixColor: Color,
    modifier: Modifier = Modifier
) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = yourColor)) { append("Your ") }
            withStyle(SpanStyle(color = somatrixColor)) { append("SOMATRIX") }
        },
        style = MaterialTheme.typography.displaySmall,
        modifier = modifier
    )
}

@Composable
fun TimeOfDayIcon(
    slot: CheckInSlot,
    tint: Color,
    modifier: Modifier = Modifier.size(18.dp)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (slot) {
            CheckInSlot.MORNING -> {
                // Sunrise: horizon line, rising half-sun, subtle upward chevron rays
                val hy = h * 0.72f
                drawLine(tint, Offset(w * 0.1f, hy), Offset(w * 0.9f, hy), strokeWidth = 1.6.dp.toPx(), cap = StrokeCap.Round)
                drawArc(
                    color = tint,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.25f, hy - w * 0.25f),
                    size = Size(w * 0.5f, w * 0.5f),
                    style = stroke
                )
                drawLine(tint, Offset(w * 0.5f, h * 0.16f), Offset(w * 0.5f, h * 0.30f), strokeWidth = 1.5.dp.toPx(), cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.38f, h * 0.24f), Offset(w * 0.5f, h * 0.14f), strokeWidth = 1.4.dp.toPx(), cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.62f, h * 0.24f), Offset(w * 0.5f, h * 0.14f), strokeWidth = 1.4.dp.toPx(), cap = StrokeCap.Round)
            }
            CheckInSlot.AFTERNOON -> {
                // High Sun: full sun disk + 8 crisp rays
                val c = Offset(w * 0.5f, h * 0.5f)
                val r = w * 0.20f
                drawCircle(tint, radius = r, center = c, style = stroke)
                for (i in 0 until 8) {
                    val ang = (i * 45.0) * PI / 180.0
                    val inner = w * 0.33f
                    val outer = w * 0.45f
                    drawLine(
                        color = tint,
                        start = Offset(c.x + (cos(ang) * inner).toFloat(), c.y + (sin(ang) * inner).toFloat()),
                        end = Offset(c.x + (cos(ang) * outer).toFloat(), c.y + (sin(ang) * outer).toFloat()),
                        strokeWidth = 1.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
            CheckInSlot.EVENING -> {
                // Sunset: horizon line, sinking half-sun, downward chevron
                val hy = h * 0.64f
                drawLine(tint, Offset(w * 0.1f, hy), Offset(w * 0.9f, hy), strokeWidth = 1.6.dp.toPx(), cap = StrokeCap.Round)
                drawArc(
                    color = tint,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.25f, hy - w * 0.25f),
                    size = Size(w * 0.5f, w * 0.5f),
                    style = stroke
                )
                drawLine(tint, Offset(w * 0.38f, h * 0.78f), Offset(w * 0.5f, h * 0.89f), strokeWidth = 1.4.dp.toPx(), cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.62f, h * 0.78f), Offset(w * 0.5f, h * 0.89f), strokeWidth = 1.4.dp.toPx(), cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.18f, h * 0.46f), Offset(w * 0.24f, h * 0.50f), strokeWidth = 1.3.dp.toPx(), cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.82f, h * 0.46f), Offset(w * 0.76f, h * 0.50f), strokeWidth = 1.3.dp.toPx(), cap = StrokeCap.Round)
            }
            CheckInSlot.NIGHT -> {
                // Overnight bridge crescent + two star dots
                drawArc(
                    color = tint,
                    startAngle = 45f,
                    sweepAngle = 250f,
                    useCenter = false,
                    topLeft = Offset(w * 0.18f, h * 0.18f),
                    size = Size(w * 0.60f, w * 0.60f),
                    style = stroke
                )
                drawCircle(tint, radius = 1.4.dp.toPx(), center = Offset(w * 0.74f, h * 0.26f))
                drawCircle(tint, radius = 1.0.dp.toPx(), center = Offset(w * 0.84f, h * 0.42f))
            }
        }
    }
}

@Composable
fun Modifier.dotMatrixBackdrop(): Modifier {
    val dotColor = LocalSomatrixStyle.current.dotMatrixColor
    return this.drawBehind {
        val spacing = 18.dp.toPx()
        val radius = 1.2.dp.toPx()
        var y = spacing / 2f
        while (y < size.height) {
            var x = spacing / 2f
            while (x < size.width) {
                drawCircle(color = dotColor, radius = radius, center = Offset(x, y))
                x += spacing
            }
            y += spacing
        }
    }
}

@Composable
fun MatrixCard(
    modifier: Modifier = Modifier,
    accentBorder: Boolean = false,
    contentPadding: androidx.compose.foundation.layout.PaddingValues = androidx.compose.foundation.layout.PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = cs.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (accentBorder) cs.primary.copy(alpha = 0.65f) else cs.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun SectionHeaderLabel(
    text: String,
    trailing: String? = null,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(cs.primary)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = text.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = cs.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (!trailing.isNullOrBlank()) {
            Text(
                text = trailing,
                style = MaterialTheme.typography.labelSmall,
                color = cs.onSurfaceVariant
            )
        }
    }
}

@Composable
fun DotScaleGauge(
    value: Int,
    max: Int = 5,
    label: String,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    activeColor: Color = MaterialTheme.colorScheme.primary
) {
    val style = LocalSomatrixStyle.current
    val haptic = LocalHapticFeedback.current
    val cs = MaterialTheme.colorScheme

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
            Text(
                text = if (value > 0) "$value/$max" else "—/$max",
                style = MaterialTheme.typography.labelLarge,
                color = if (value > 0) cs.onSurface else cs.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            for (step in 1..max) {
                val filled = step <= value
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .height(38.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (filled) activeColor else cs.surfaceVariant)
                        .border(
                            1.dp,
                            if (filled) activeColor else cs.outlineVariant,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable {
                            if (style.hapticsEnabled && !style.reducedMotion) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onSelect(step)
                        }
                        .semantics { contentDescription = "$label $step of $max" },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$step",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (filled) FontWeight.Bold else FontWeight.Normal,
                        color = if (filled) cs.onPrimary else cs.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun SourceTierBadge(tier: EvidenceTier) {
    val cs = MaterialTheme.colorScheme
    val (bg, fg) = when (tier) {
        EvidenceTier.PEER_REVIEWED -> cs.primaryContainer to cs.onPrimaryContainer
        EvidenceTier.CLINICAL_CONSENSUS -> cs.secondaryContainer to cs.onSecondaryContainer
        EvidenceTier.COMMUNITY_SIGNAL -> cs.surfaceVariant to cs.onSurfaceVariant
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .border(1.dp, fg.copy(alpha = 0.25f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = "${tier.shortCode} · ${tier.label.uppercase()}",
            style = MaterialTheme.typography.labelSmall,
            color = fg
        )
    }
}

@Composable
fun DotCalendarHeatmap(
    yearMonth: YearMonth,
    selectedDate: LocalDate,
    logsByDate: Map<String, DailyLog>,
    slotsByDate: Map<String, List<CheckInSlotEntry>>,
    showMoonPhase: Boolean,
    onSelectDate: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val style = LocalSomatrixStyle.current
    val haptic = LocalHapticFeedback.current
    val today = remember { LocalDate.now() }

    val firstDay = yearMonth.atDay(1)
    val startOffset = (firstDay.dayOfWeek.value - 1) // Monday = 0
    val daysInMonth = yearMonth.lengthOfMonth()
    val totalCells = startOffset + daysInMonth
    val rows = (totalCells + 6) / 7

    Column(modifier = modifier.fillMaxWidth()) {
        // Day of week header
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("M", "T", "W", "T", "F", "S", "S").forEach { d ->
                Text(
                    text = d,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(6.dp))

        for (r in 0 until rows) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                for (c in 0 until 7) {
                    val idx = r * 7 + c
                    val dayNum = idx - startOffset + 1
                    if (dayNum < 1 || dayNum > daysInMonth) {
                        Spacer(Modifier.weight(1f).height(48.dp))
                    } else {
                        val date = yearMonth.atDay(dayNum)
                        val iso = date.toString()
                        val log = logsByDate[iso]
                        val slotCount = slotsByDate[iso].orEmpty().size
                        val hasNightBridge = slotsByDate[iso].orEmpty().any { it.slot == CheckInSlot.NIGHT.name }
                        val isSelected = date == selectedDate
                        val isToday = date == today

                        // More intense flare -> closer to pure white
                        val severityColor = when {
                            log == null -> cs.outlineVariant.copy(alpha = 0.35f)
                            log.overallSeverity <= 2 -> style.severityMild
                            log.overallSeverity <= 4 -> lerp(style.severityMild, cs.primary, (log.overallSeverity - 2) / 3f)
                            else -> {
                                val heat = ((log.overallSeverity - 4) / 6f).coerceIn(0f, 1f)
                                lerp(cs.primary, Color.White, heat * 0.88f)
                            }
                        }
                        val moonGlyph = if (showMoonPhase) {
                            MoonPhaseCalculator.calculate(date).phase.glyph
                        } else ""

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .height(46.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    when {
                                        isSelected -> cs.primary.copy(alpha = 0.16f)
                                        log != null && log.overallSeverity >= 7 ->
                                            lerp(cs.primary, Color.White, ((log.overallSeverity - 6) / 4f).coerceIn(0f, 1f) * 0.55f)
                                                .copy(alpha = if (style.darkMode) 0.28f else 0.22f)
                                        log != null -> severityColor.copy(alpha = 0.14f)
                                        else -> Color.Transparent
                                    }
                                )
                                .border(
                                    width = when {
                                        isSelected -> 1.5.dp
                                        log != null && log.overallSeverity >= 8 -> 1.dp
                                        isToday -> 1.dp
                                        else -> 0.dp
                                    },
                                    color = when {
                                        isSelected -> cs.primary
                                        log != null && log.overallSeverity >= 8 -> if (style.darkMode) Color.White.copy(alpha = 0.72f) else cs.primary
                                        isToday -> cs.onSurfaceVariant.copy(alpha = 0.55f)
                                        else -> Color.Transparent
                                    },
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    if (style.hapticsEnabled && !style.reducedMotion) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    onSelectDate(date)
                                }
                                .semantics {
                                    val sevText = log?.let { "severity ${it.overallSeverity} of 10" } ?: "no entry"
                                    val bridgeText = if (hasNightBridge) ", night bridge logged" else ""
                                    contentDescription = "$date, $sevText, $slotCount check-ins$bridgeText"
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "$dayNum",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = when {
                                            isSelected -> cs.primary
                                            log != null && log.overallSeverity >= 8 && style.darkMode -> Color.White
                                            else -> cs.onSurface
                                        }
                                    )
                                    if (showMoonPhase && dayNum in listOf(1, 8, 15, 22)) {
                                        Text(
                                            text = moonGlyph,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = cs.onSurfaceVariant.copy(alpha = 0.7f)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(3.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                                    for (dotIdx in 0 until 3) {
                                        val filled = dotIdx < slotCount
                                        Box(
                                            modifier = Modifier
                                                .size(if (filled) 5.dp else 4.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (filled) severityColor
                                                    else if (log != null && dotIdx == 0) severityColor
                                                    else cs.outlineVariant
                                                )
                                        )
                                    }
                                }
                            }
                            if (hasNightBridge) {
                                // Subtle connector dot on right edge indicating 11p–2a entry between this day and next
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.CenterEnd)
                                        .padding(end = 2.dp)
                                        .size(4.dp)
                                        .clip(CircleShape)
                                        .background(if (style.darkMode) Color.White.copy(alpha = 0.8f) else cs.primary)
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(2.dp))
        }
    }
}

@Composable
fun RichTextEditorCard(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    label: String = "Optional Notes",
    placeholder: String = "Add context, symptoms, relief notes...",
    toolbarAtBottom: Boolean = false,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    var previewMode by remember { mutableStateOf(false) }

    val toolbar: @Composable () -> Unit = {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onValueChange(RichTextMarkup.wrapSelection(value, FormatAction.BOLD)) },
                    modifier = Modifier.testTag("fmt_bold_btn")
                ) {
                    Icon(Icons.Rounded.FormatBold, contentDescription = "Bold text", modifier = Modifier.size(20.dp))
                }
                IconButton(
                    onClick = { onValueChange(RichTextMarkup.wrapSelection(value, FormatAction.ITALIC)) },
                    modifier = Modifier.testTag("fmt_italic_btn")
                ) {
                    Icon(Icons.Rounded.FormatItalic, contentDescription = "Italic text", modifier = Modifier.size(20.dp))
                }
                IconButton(
                    onClick = { onValueChange(RichTextMarkup.wrapSelection(value, FormatAction.UNDERLINE)) },
                    modifier = Modifier.testTag("fmt_underline_btn")
                ) {
                    Icon(Icons.Rounded.FormatUnderlined, contentDescription = "Underline text", modifier = Modifier.size(20.dp))
                }
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (previewMode) cs.primaryContainer else cs.surfaceVariant,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable { previewMode = !previewMode }
            ) {
                Text(
                    text = if (previewMode) "EDIT" else "PREVIEW",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (previewMode) cs.onPrimaryContainer else cs.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(cs.surfaceVariant.copy(alpha = 0.5f))
            .border(1.dp, cs.outlineVariant, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
        if (!toolbarAtBottom) {
            toolbar()
        }
        Spacer(Modifier.height(4.dp))
        if (previewMode) {
            Text(
                text = if (value.text.isBlank()) androidx.compose.ui.text.AnnotatedString(placeholder)
                else RichTextMarkup.toAnnotatedString(value.text),
                style = MaterialTheme.typography.bodyMedium,
                color = if (value.text.isBlank()) cs.onSurfaceVariant else cs.onSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp, horizontal = 4.dp)
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp, horizontal = 4.dp)
            ) {
                if (value.text.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = cs.onSurface),
                    cursorBrush = SolidColor(cs.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rich_note_input")
                )
            }
        }
        if (toolbarAtBottom) {
            toolbar()
        }
    }
}

@Composable
fun SparklineChart(
    values: List<Pair<Float, Float?>>, // severity 0..10, optional stability 1..5
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val style = LocalSomatrixStyle.current

    Canvas(modifier = modifier.fillMaxWidth().height(92.dp)) {
        if (values.isEmpty()) return@Canvas
        val w = size.width
        val h = size.height
        val pad = 8.dp.toPx()
        val usableW = (w - pad * 2f).coerceAtLeast(1f)
        val usableH = (h - pad * 2f).coerceAtLeast(1f)

        // Hairline grid lines
        for (i in 0..2) {
            val y = pad + usableH * (i / 2f)
            drawLine(
                color = cs.outlineVariant.copy(alpha = 0.5f),
                start = Offset(pad, y),
                end = Offset(w - pad, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        val stepX = if (values.size > 1) usableW / (values.size - 1) else 0f

        // Severity line (0..10)
        val sevPath = Path()
        values.forEachIndexed { idx, (sev, _) ->
            val x = pad + stepX * idx
            val y = pad + usableH * (1f - (sev / 10f).coerceIn(0f, 1f))
            if (idx == 0) sevPath.moveTo(x, y) else sevPath.lineTo(x, y)
            drawCircle(style.severityHigh, radius = 3.dp.toPx(), center = Offset(x, y))
        }
        if (values.size > 1) {
            drawPath(
                sevPath,
                color = style.severityHigh,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        // Stability line (1..5 mapped to 0..10 scale)
        val stabPoints = values.mapIndexedNotNull { idx, (_, stab) ->
            stab?.let { idx to (it * 2f) }
        }
        if (stabPoints.size > 1) {
            val stabPath = Path()
            stabPoints.forEachIndexed { i, (idx, scaled) ->
                val x = pad + stepX * idx
                val y = pad + usableH * (1f - (scaled / 10f).coerceIn(0f, 1f))
                if (i == 0) stabPath.moveTo(x, y) else stabPath.lineTo(x, y)
            }
            drawPath(
                stabPath,
                color = style.severityMild,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}
