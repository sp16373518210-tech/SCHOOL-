package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AttendanceRecord
import com.example.data.model.HolidayItem
import com.example.data.model.StudentProfile
import com.example.ui.theme.CardSurface
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeSoft
import com.example.ui.theme.NavyLightOverlay
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySecondary
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.StatusBadBg
import com.example.ui.theme.StatusBadFg
import com.example.ui.theme.StatusGoodBg
import com.example.ui.theme.StatusGoodFg
import com.example.ui.theme.StatusHolidayBg
import com.example.ui.theme.StatusHolidayFg
import com.example.ui.theme.StatusLeaveBg
import com.example.ui.theme.StatusLeaveFg
import com.example.ui.theme.StatusWarnBg
import com.example.ui.theme.StatusWarnFg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun NavyHeroCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                Brush.linearGradient(
                    colors = listOf(NavyPrimary, NavySecondary)
                )
            )
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = NavyLightOverlay.copy(alpha = 0.45f),
                radius = size.width * 0.42f,
                center = Offset(size.width * 0.92f, size.height * 0.25f)
            )
            drawCircle(
                color = LimeAccent.copy(alpha = 0.08f),
                radius = size.width * 0.28f,
                center = Offset(size.width * 0.1f, size.height * 0.95f)
            )
        }
        Box(modifier = Modifier.padding(18.dp)) {
            content()
        }
    }
}

@Composable
fun InitialsAvatar(
    name: String,
    size: Dp = 44.dp,
    backgroundColor: Color = LimeAccent,
    textColor: Color = NavyPrimary,
    borderColor: Color? = null
) {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    val initials = when {
        parts.size >= 2 -> "${parts.first().first()}${parts.last().first()}"
        parts.size == 1 -> parts.first().take(2)
        else -> "SA"
    }.uppercase(Locale.US)

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(backgroundColor)
            .then(
                if (borderColor != null) Modifier.border(2.5.dp, borderColor, CircleShape)
                else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            color = textColor,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (size.value * 0.36f).sp
        )
    }
}

@Composable
fun StatusPillBadge(
    text: String,
    fgColor: Color,
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = bgColor,
        shape = RoundedCornerShape(999.dp)
    ) {
        Text(
            text = text,
            color = fgColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun AttendanceDonutRing(
    percentage: Int,
    size: Dp = 108.dp,
    strokeWidth: Dp = 11.dp
) {
    val clamped = percentage.coerceIn(0, 100)
    val animatedSweep by animateFloatAsState(
        targetValue = (clamped / 100f) * 360f,
        animationSpec = tween(700),
        label = "att_ring"
    )
    val ringColor = when {
        clamped >= 75 -> StatusGoodFg
        clamped >= 60 -> StatusWarnFg
        else -> StatusBadFg
    }
    val label = when {
        clamped >= 85 -> "Excellent"
        clamped >= 75 -> "Good"
        else -> "Poor"
    }

    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            drawArc(
                color = SoftBorder,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = Size(this.size.width - strokePx, this.size.height - strokePx),
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = animatedSweep,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = Size(this.size.width - strokePx, this.size.height - strokePx),
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$clamped%",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = ringColor
            )
        }
    }
}

@Composable
fun HomeworkDonutRing(
    doneCount: Int,
    totalCount: Int,
    size: Dp = 94.dp
) {
    val ratio = if (totalCount > 0) doneCount.toFloat() / totalCount.toFloat() else 0f
    val animatedSweep by animateFloatAsState(
        targetValue = ratio.coerceIn(0f, 1f) * 360f,
        animationSpec = tween(700),
        label = "hw_ring"
    )
    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 10.dp.toPx()
            val inset = strokePx / 2f
            drawArc(
                color = StatusGoodBg,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = Size(this.size.width - strokePx, this.size.height - strokePx),
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                color = StatusGoodFg,
                startAngle = -90f,
                sweepAngle = animatedSweep,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = Size(this.size.width - strokePx, this.size.height - strokePx),
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$doneCount/$totalCount",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary
            )
            Text(
                text = "done",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun PastelShortcutTile(
    title: String,
    icon: ImageVector,
    chipBg: Color,
    chipFg: Color,
    badgeText: String? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        color = CardSurface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, SoftBorder),
        shadowElevation = 1.dp
    ) {
        Box(modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp)) {
            if (badgeText != null) {
                Surface(
                    color = LimeAccent,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Text(
                        text = badgeText,
                        color = NavyPrimary,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(chipBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = chipFg,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun UniversalStudentSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    students: List<StudentProfile>,
    placeholder: String = "Search student by name, roll, adm no, phone, Gmail...",
    onSelectStudent: (StudentProfile) -> Unit
) {
    val trimmed = query.trim()
    val matches = remember(trimmed, students) {
        if (trimmed.isEmpty()) emptyList()
        else students.filter { s ->
            s.fullName.contains(trimmed, ignoreCase = true) ||
                s.admissionNo.contains(trimmed, ignoreCase = true) ||
                s.rollNo.toString() == trimmed ||
                s.email.contains(trimmed, ignoreCase = true) ||
                s.phone1.contains(trimmed, ignoreCase = true) ||
                s.phone2.contains(trimmed, ignoreCase = true)
        }.take(6)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("universal_student_search"),
            placeholder = {
                Text(
                    text = placeholder,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
            },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = "Search", tint = NavyPrimary)
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear search", tint = TextSecondary)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CardSurface,
                unfocusedContainerColor = CardSurface,
                focusedBorderColor = NavyPrimary,
                unfocusedBorderColor = SoftBorder
            )
        )

        if (trimmed.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                if (matches.isEmpty()) {
                    Text(
                        text = "No matching students found for \"$trimmed\"",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(14.dp)
                    )
                } else {
                    Column {
                        matches.forEach { stu ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectStudent(stu) }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                InitialsAvatar(stu.fullName, size = 36.dp)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stu.fullName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "${stu.className} • Roll ${stu.rollNo} • ${stu.admissionNo}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                                StatusPillBadge(
                                    text = if (stu.status == "active") "360° View" else "Archived",
                                    fgColor = if (stu.status == "active") NavyPrimary else TextSecondary,
                                    bgColor = if (stu.status == "active") LimeSoft else StatusHolidayBg
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MonthlyAttendanceCalendar(
    records: List<AttendanceRecord>,
    holidays: List<HolidayItem>
) {
    val calInit = remember { Calendar.getInstance() }
    var monthOffset by remember { mutableIntStateOf(0) }
    var selectedDayDetails by remember { mutableStateOf<String?>(null) }

    val displayCal = remember(monthOffset) {
        (calInit.clone() as Calendar).apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, monthOffset)
        }
    }

    val year = displayCal.get(Calendar.YEAR)
    val month = displayCal.get(Calendar.MONTH)
    val daysInMonth = displayCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val monthLabel = remember(year, month) {
        SimpleDateFormat("MMMM yyyy", Locale.US).format(displayCal.time)
    }

    // Monday-first offset: Calendar.MONDAY=2 -> 0, TUESDAY=3 -> 1, ..., SUNDAY=1 -> 6
    val firstDow = displayCal.get(Calendar.DAY_OF_WEEK)
    val leadingBlanks = (firstDow + 5) % 7
    val todayIso = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }

    val byDate = remember(records) { records.associateBy { it.dateIso } }

    fun isHolidayIso(iso: String): HolidayItem? = holidays.firstOrNull {
        iso >= it.startDateIso && iso <= it.endDateIso
    }

    var pCount = 0
    var aCount = 0
    var lCount = 0
    var lvCount = 0
    var hCount = 0

    for (day in 1..daysInMonth) {
        val iso = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day)
        val rec = byDate[iso]
        val hol = isHolidayIso(iso)
        val dowCal = (displayCal.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, day) }
        val isSunday = dowCal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY
        when {
            hol != null || rec?.status == "H" || isSunday -> hCount++
            rec?.status == "P" -> pCount++
            rec?.status == "A" -> aCount++
            rec?.status == "L" -> lCount++
            rec?.status == "LV" -> lvCount++
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(1.dp, SoftBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Monthly Attendance",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { monthOffset-- }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous Month")
                    }
                    Text(
                        text = monthLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = NavyPrimary
                    )
                    IconButton(onClick = { monthOffset++ }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next Month")
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach { d ->
                    Text(
                        text = d,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            val totalCells = leadingBlanks + daysInMonth
            val rows = (totalCells + 6) / 7
            for (r in 0 until rows) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                ) {
                    for (c in 0 until 7) {
                        val idx = r * 7 + c
                        val dayNum = idx - leadingBlanks + 1
                        if (dayNum in 1..daysInMonth) {
                            val iso = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayNum)
                            val rec = byDate[iso]
                            val hol = isHolidayIso(iso)
                            val dowCal = (displayCal.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, dayNum) }
                            val isSunday = dowCal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY

                            val (bg, fg, label) = when {
                                hol != null -> Triple(StatusHolidayBg, StatusHolidayFg, "Holiday: ${hol.title}")
                                rec?.status == "P" -> Triple(StatusGoodBg, StatusGoodFg, "Present")
                                rec?.status == "A" -> Triple(StatusBadBg, StatusBadFg, "Absent")
                                rec?.status == "L" -> Triple(StatusWarnBg, StatusWarnFg, "Late")
                                rec?.status == "LV" -> Triple(StatusLeaveBg, StatusLeaveFg, "On Leave")
                                rec?.status == "H" || isSunday -> Triple(StatusHolidayBg, StatusHolidayFg, "Holiday / Sunday")
                                else -> Triple(Color.Transparent, TextPrimary, "No entry")
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                                    .clickable { selectedDayDetails = "$iso • $label" },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(bg)
                                        .then(
                                            if (iso == todayIso) Modifier.border(2.dp, NavyPrimary, CircleShape)
                                            else Modifier
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = dayNum.toString(),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = fg,
                                        fontWeight = if (iso == todayIso || bg != Color.Transparent) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LegendDot("Present", StatusGoodFg)
                LegendDot("Absent", StatusBadFg)
                LegendDot("Late", StatusWarnFg)
                LegendDot("Leave", StatusLeaveFg)
                LegendDot("Holiday", StatusHolidayFg)
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SummaryBox("Present", pCount.toString(), StatusGoodBg, StatusGoodFg, Modifier.weight(1f))
                SummaryBox("Absent", aCount.toString(), StatusBadBg, StatusBadFg, Modifier.weight(1f))
                SummaryBox("Late", lCount.toString(), StatusWarnBg, StatusWarnFg, Modifier.weight(1f))
                SummaryBox("Leave", lvCount.toString(), StatusLeaveBg, StatusLeaveFg, Modifier.weight(1f))
                SummaryBox("Holiday", hCount.toString(), StatusHolidayBg, StatusHolidayFg, Modifier.weight(1f))
            }

            Text(
                text = selectedDayDetails ?: "Tap a day to see its details",
                style = MaterialTheme.typography.labelSmall,
                color = if (selectedDayDetails != null) NavyPrimary else TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
            )
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(4.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}

@Composable
private fun SummaryBox(label: String, value: String, bg: Color, fg: Color, modifier: Modifier) {
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, color = fg, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
            Text(text = label, color = TextSecondary, fontSize = 10.sp)
        }
    }
}
