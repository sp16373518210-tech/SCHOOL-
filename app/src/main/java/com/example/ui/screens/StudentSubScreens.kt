package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AttendanceRecord
import com.example.data.model.DoubtItem
import com.example.data.model.FeeLedger
import com.example.data.model.FeePayment
import com.example.data.model.HolidayItem
import com.example.data.model.LeaveRequest
import com.example.data.model.LoginActivityItem
import com.example.data.model.NoticeItem
import com.example.data.model.SchoolSettings
import com.example.data.model.StudentProfile
import com.example.data.model.TimetableSlot
import com.example.ui.components.AttendanceDonutRing
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.MonthlyAttendanceCalendar
import com.example.ui.components.NavyHeroCard
import com.example.ui.components.StatusPillBadge
import com.example.ui.theme.AppBackground
import com.example.ui.theme.CardSurface
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeSoft
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PastelTealBg
import com.example.ui.theme.PastelTealFg
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.StatusBadBg
import com.example.ui.theme.StatusBadFg
import com.example.ui.theme.StatusGoodBg
import com.example.ui.theme.StatusGoodFg
import com.example.ui.theme.StatusWarnBg
import com.example.ui.theme.StatusWarnFg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.AiUiState
import com.example.util.PdfReceiptGenerator
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.random.Random

@Composable
fun SubScreenHeader(
    title: String,
    subtitle: String,
    avatarName: String,
    onBack: () -> Unit
) {
    Surface(color = CardSurface) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NavyPrimary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleLarge, color = NavyPrimary)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
            InitialsAvatar(avatarName, size = 38.dp)
        }
    }
}

@Composable
fun StudentAttendanceSubScreen(
    student: StudentProfile,
    attendanceRecords: List<AttendanceRecord>,
    holidays: List<HolidayItem>,
    leaves: List<LeaveRequest>,
    onApplyLeave: (LeaveRequest) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var subTab by remember { mutableIntStateOf(0) }
    var showLeaveModal by remember { mutableStateOf(false) }

    val present = attendanceRecords.count { it.status == "P" || it.status == "L" }
    val absent = attendanceRecords.count { it.status == "A" }
    val leave = attendanceRecords.count { it.status == "LV" }
    val working = attendanceRecords.count { it.status != "H" }.coerceAtLeast(1)
    val pct = ((present.toFloat() / working.toFloat()) * 100f).roundToInt()

    Column(modifier = Modifier.fillMaxSize().background(AppBackground)) {
        SubScreenHeader("Attendance", "${student.className} • Roll ${student.rollNo}", student.fullName, onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = subTab == 0, onClick = { subTab = 0 }, label = { Text("Overview") })
                    FilterChip(selected = subTab == 1, onClick = { subTab = 1 }, label = { Text("Leave (${leaves.size})") })
                    FilterChip(selected = subTab == 2, onClick = { subTab = 2 }, label = { Text("History") })
                }
            }

            when (subTab) {
                0 -> {
                    item {
                        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                            Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                                AttendanceDonutRing(percentage = pct)
                                Spacer(Modifier.width(16.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Overall Attendance", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                                    Text("Present: $present  •  Absent: $absent", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                    Text("Leave: $leave  •  Working Days: $working", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    StatusPillBadge(
                                        text = if (pct >= 75) "Meets 75% Requirement" else "Below 75% • Caution",
                                        fgColor = if (pct >= 75) StatusGoodFg else StatusBadFg,
                                        bgColor = if (pct >= 75) StatusGoodBg else StatusBadBg
                                    )
                                }
                            }
                        }
                    }
                    item { MonthlyAttendanceCalendar(records = attendanceRecords, holidays = holidays) }
                }
                1 -> {
                    item {
                        Button(
                            onClick = { showLeaveModal = true },
                            modifier = Modifier.fillMaxWidth().testTag("student_apply_leave_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary),
                            shape = RoundedCornerShape(14.dp)
                        ) { Text("+ Apply for Leave", fontWeight = FontWeight.Bold) }
                    }
                    if (leaves.isEmpty()) {
                        item { Text("No leave requests submitted yet.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary) }
                    } else {
                        items(leaves, key = { it.id }) { lv ->
                            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(lv.leaveType, fontWeight = FontWeight.Bold, color = NavyPrimary)
                                        StatusPillBadge(
                                            text = lv.status,
                                            fgColor = when (lv.status) { "Approved" -> StatusGoodFg; "Rejected" -> StatusBadFg; else -> StatusWarnFg },
                                            bgColor = when (lv.status) { "Approved" -> StatusGoodBg; "Rejected" -> StatusBadBg; else -> StatusWarnBg }
                                        )
                                    }
                                    Text("${lv.startDateIso} to ${lv.endDateIso} (${lv.daysCount} day)", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    Text(lv.reason, style = MaterialTheme.typography.bodyMedium)
                                    if (lv.reviewerRemark.isNotBlank()) {
                                        Text("Remark: ${lv.reviewerRemark}", style = MaterialTheme.typography.labelSmall, color = NavyPrimary)
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    if (attendanceRecords.isEmpty()) {
                        item { Text("No attendance entries recorded yet.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary) }
                    } else {
                        items(attendanceRecords.sortedByDescending { it.dateIso }, key = { it.id }) { rec ->
                            Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(rec.dateIso, fontWeight = FontWeight.Bold)
                                        Text("Marked by: ${rec.markedByEmail}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    }
                                    StatusPillBadge(
                                        text = when (rec.status) { "P" -> "Present"; "A" -> "Absent"; "L" -> "Late"; "LV" -> "Leave"; else -> "Holiday" },
                                        fgColor = when (rec.status) { "P" -> StatusGoodFg; "A" -> StatusBadFg; "L" -> StatusWarnFg; else -> NavyPrimary },
                                        bgColor = when (rec.status) { "P" -> StatusGoodBg; "A" -> StatusBadBg; "L" -> StatusWarnBg; else -> LimeSoft }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLeaveModal) {
        val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
        var leaveType by remember { mutableStateOf("Sick Leave") }
        var startIso by remember { mutableStateOf(today) }
        var endIso by remember { mutableStateOf(today) }
        var daysStr by remember { mutableStateOf("1") }
        var reason by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showLeaveModal = false },
            title = { Text("Apply for Student Leave", color = NavyPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Sick Leave", "Family Event", "Urgent Work").forEach { lt ->
                            FilterChip(selected = leaveType == lt, onClick = { leaveType = lt }, label = { Text(lt) })
                        }
                    }
                    OutlinedTextField(value = startIso, onValueChange = { startIso = it }, label = { Text("Start Date (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = endIso, onValueChange = { endIso = it }, label = { Text("End Date (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = daysStr, onValueChange = { daysStr = it }, label = { Text("Days Count") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Reason *") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onApplyLeave(
                            LeaveRequest(
                                applicantId = student.id,
                                applicantName = student.fullName,
                                applicantRole = "student",
                                className = student.className,
                                teacherEmails = student.teacherEmails,
                                leaveType = leaveType,
                                startDateIso = startIso,
                                endDateIso = endIso,
                                daysCount = (daysStr.toLongOrNull() ?: 1L).coerceAtLeast(1L),
                                reason = reason
                            )
                        )
                        showLeaveModal = false
                    },
                    enabled = reason.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)
                ) { Text("Submit Leave", fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showLeaveModal = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun StudentFeesSubScreen(
    student: StudentProfile,
    settings: SchoolSettings,
    ledger: FeeLedger?,
    payments: List<FeePayment>,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    val totalFee = ledger?.totalFee ?: ((student.monthlyFee * 12.0) + student.annualFee)
    val paidFee = ledger?.paidAmount ?: payments.sumOf { it.amount }
    val dueFee = (totalFee - paidFee).coerceAtLeast(0.0)
    val paidPct = if (totalFee > 0) ((paidFee / totalFee) * 100.0).roundToInt().coerceIn(0, 100) else 0
    val installments = ledger?.parsedInstallments().orEmpty()
    val nextPending = installments.firstOrNull { it.status != "Paid in full" }

    Column(modifier = Modifier.fillMaxSize().background(AppBackground)) {
        SubScreenHeader("Billing & Fees", "Your fees, payments and receipts", student.fullName, onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                NavyHeroCard(cornerRadius = 24.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(color = LimeAccent, shape = RoundedCornerShape(14.dp), modifier = Modifier.size(44.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = NavyPrimary)
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Billing & Fees", style = MaterialTheme.typography.titleLarge, color = Color.White)
                                Text("Your fees, payments and receipts", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.78f))
                            }
                            InitialsAvatar(student.fullName, size = 38.dp)
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                                .padding(12.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Total fee", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
                                Text("₹ ${totalFee.toInt()}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Paid • $paidPct%", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
                                Text("₹ ${paidFee.toInt()}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = LimeAccent)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Pending / Due", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
                                Text("₹ ${dueFee.toInt()}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Color(0xFFFCA5A5))
                            }
                        }

                        LinearProgressIndicator(
                            progress = { (paidPct / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp)),
                            color = LimeAccent,
                            trackColor = Color.White.copy(alpha = 0.16f)
                        )

                        if (dueFee > 0 && nextPending != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Color(0xFFFCA5A5), modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "Next installment ₹ ${nextPending.amount.toInt()} due on ${nextPending.dueDateIso}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }
                }
            }

            if (installments.isNotEmpty()) {
                item {
                    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Installment Breakdown", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                installments.take(2).forEach { inst ->
                                    val isPaid = inst.status == "Paid in full"
                                    Surface(
                                        modifier = Modifier.weight(1f),
                                        color = if (isPaid) StatusGoodBg.copy(alpha = 0.55f) else StatusWarnBg.copy(alpha = 0.55f),
                                        shape = RoundedCornerShape(16.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(inst.title, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                            Text("₹ ${inst.amount.toInt()}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = if (isPaid) TextPrimary else StatusWarnFg)
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                                Text(inst.status, style = MaterialTheme.typography.labelLarge, color = if (isPaid) StatusGoodFg else StatusWarnFg)
                                                Icon(if (isPaid) Icons.Default.CheckCircle else Icons.Default.Schedule, contentDescription = null, tint = if (isPaid) StatusGoodFg else StatusWarnFg, modifier = Modifier.size(16.dp))
                                            }
                                            Text(inst.dueDateIso, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Payment History", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                        if (payments.isEmpty()) {
                            Text("No fee payments recorded yet.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        } else {
                            payments.forEach { pay ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(color = PastelTealBg, shape = RoundedCornerShape(12.dp), modifier = Modifier.size(40.dp)) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Default.Download, contentDescription = null, tint = PastelTealFg, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(pay.paymentType, fontWeight = FontWeight.Bold, color = TextPrimary)
                                        Text("${pay.dateIso} • ${pay.paymentMethod}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                        Text("Received By: ${pay.receivedByName}", style = MaterialTheme.typography.labelSmall, color = NavyPrimary, fontWeight = FontWeight.SemiBold)
                                        Text("₹ ${pay.amount.toInt()}", fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                                    }
                                    Surface(
                                        color = LimeSoft,
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        TextButton(
                                            onClick = { PdfReceiptGenerator.generateAndOpenReceipt(context, pay, settings) },
                                            modifier = Modifier.testTag("download_receipt_${pay.receiptNo}")
                                        ) {
                                            Text("Receipt PDF", color = NavyPrimary, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Surface(color = StatusWarnBg.copy(alpha = 0.7f), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = StatusWarnFg)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "Please pay before the due date to avoid late fees and examination restrictions. Receipts are downloaded/saved as offline PDFs.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiStudyHelperSheet(
    aiState: AiUiState,
    schoolName: String,
    onAsk: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var prompt by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = AppBackground) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NavyHeroCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = LimeAccent, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("AI Study Helper", style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Text("$schoolName • Step-by-step clarity", style = MaterialTheme.typography.labelSmall, color = LimeAccent)
                    }
                }
            }

            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                    "Explain Pythagoras theorem step by step",
                    "Give a real-life example of Newton's 2nd Law",
                    "Quiz me with 3 short questions on Photosynthesis"
                ).forEach { chip ->
                    FilterChip(selected = false, onClick = { prompt = chip; onAsk(chip) }, label = { Text(chip.take(28) + "...") })
                }
            }

            OutlinedTextField(
                value = prompt,
                onValueChange = { prompt = it },
                label = { Text("Ask any Science, Math, English, or History question...") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            Button(
                onClick = { onAsk(prompt) },
                enabled = prompt.isNotBlank() && aiState !is AiUiState.Loading,
                modifier = Modifier.fillMaxWidth().testTag("ask_ai_submit_button"),
                colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Send, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Ask AI Study Helper", fontWeight = FontWeight.Bold)
            }

            when (aiState) {
                AiUiState.Idle -> Unit
                AiUiState.Loading -> Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), color = NavyPrimary)
                    Spacer(Modifier.width(10.dp))
                    Text("Thinking step-by-step...", color = TextSecondary)
                }
                is AiUiState.Streaming -> Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardSurface)) {
                    Text(aiState.text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(14.dp))
                }
                is AiUiState.Success -> Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                    Text(aiState.text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(14.dp))
                }
                is AiUiState.Error -> Surface(color = StatusBadBg, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(aiState.message, color = StatusBadFg, modifier = Modifier.padding(12.dp))
                }
            }
        }
    }
}

@Composable
fun MathSpeedGameDialog(onDismiss: () -> Unit) {
    var timeLeft by remember { mutableIntStateOf(60) }
    var score by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var a by remember { mutableIntStateOf(Random.nextInt(4, 22)) }
    var b by remember { mutableIntStateOf(Random.nextInt(2, 16)) }
    var op by remember { mutableIntStateOf(Random.nextInt(0, 3)) }
    var answerInput by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf("Solve as fast as you can!") }

    fun nextQuestion() {
        a = Random.nextInt(4, 24)
        b = Random.nextInt(2, 15)
        op = Random.nextInt(0, 3)
        answerInput = ""
    }

    val expected = when (op) {
        0 -> a + b
        1 -> (a + 10) - b
        else -> a * b
    }
    val expr = when (op) {
        0 -> "$a + $b"
        1 -> "${a + 10} - $b"
        else -> "$a × $b"
    }

    LaunchedEffect(timeLeft) {
        if (timeLeft > 0) {
            delay(1000L)
            timeLeft--
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Math Speed Game (60s)", color = NavyPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    StatusPillBadge("Score: $score", NavyPrimary, LimeSoft)
                    StatusPillBadge("Streak: $streak", StatusGoodFg, StatusGoodBg)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Timer, contentDescription = null, tint = if (timeLeft < 10) StatusBadFg else NavyPrimary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("${timeLeft}s", fontWeight = FontWeight.Bold)
                    }
                }
                if (timeLeft > 0) {
                    Surface(color = NavyPrimary, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(expr, color = LimeAccent, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(20.dp))
                    }
                    OutlinedTextField(
                        value = answerInput,
                        onValueChange = { answerInput = it },
                        label = { Text("Your Answer") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(feedback, style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                } else {
                    Text("Time's Up! Final Score: $score", style = MaterialTheme.typography.headlineSmall, color = NavyPrimary)
                }
            }
        },
        confirmButton = {
            if (timeLeft > 0) {
                Button(
                    onClick = {
                        val parsed = answerInput.trim().toIntOrNull()
                        if (parsed == expected) {
                            score += 10 + streak * 2
                            streak++
                            feedback = "Correct! +${10 + (streak - 1) * 2}"
                        } else {
                            streak = 0
                            feedback = "Oops! $expr = $expected"
                        }
                        nextQuestion()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)
                ) { Text("Submit", fontWeight = FontWeight.Bold) }
            } else {
                Button(
                    onClick = { timeLeft = 60; score = 0; streak = 0; nextQuestion() },
                    colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)
                ) { Text("Play Again", fontWeight = FontWeight.Bold) }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

@Composable
fun StudentMoreSectionScreen(
    section: String,
    student: StudentProfile,
    timetable: List<TimetableSlot>,
    notices: List<NoticeItem>,
    holidays: List<HolidayItem>,
    doubts: List<DoubtItem>,
    loginActivity: List<LoginActivityItem>,
    onAskDoubt: (subject: String, question: String) -> Unit,
    onChangePassword: (newPwd: String, onSuccess: () -> Unit) -> Unit,
    onSubmitFeedback: (category: String, message: String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    Column(modifier = Modifier.fillMaxSize().background(AppBackground)) {
        SubScreenHeader(section, "${student.className} • ${student.fullName}", student.fullName, onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (section) {
                "Timetable" -> items(timetable.filter { it.className == student.className }, key = { it.id }) { slot ->
                    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("${slot.dayOfWeek} • ${slot.startTime} - ${slot.endTime}", fontWeight = FontWeight.Bold, color = NavyPrimary)
                            Text("${slot.subjectName} • ${slot.teacherName} (${slot.room})", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                "Notices" -> items(notices.filter { it.targetClass == "All Classes" || it.targetClass == student.className }, key = { it.id }) { n ->
                    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(n.title, fontWeight = FontWeight.Bold, color = NavyPrimary)
                                StatusPillBadge(n.category, NavyPrimary, LimeSoft)
                            }
                            Text(n.body, style = MaterialTheme.typography.bodyMedium)
                            Text("${n.dateIso} • By ${n.authorName}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                    }
                }
                "Holidays" -> items(holidays, key = { it.id }) { h ->
                    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(h.title, fontWeight = FontWeight.Bold, color = NavyPrimary)
                            Text("${h.startDateIso} to ${h.endDateIso}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            if (h.description.isNotBlank()) Text(h.description, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                "Doubts" -> {
                    item {
                        var sub by remember { mutableStateOf("Mathematics") }
                        var q by remember { mutableStateOf("") }
                        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Ask Your Class Teacher", fontWeight = FontWeight.Bold, color = NavyPrimary)
                                OutlinedTextField(value = sub, onValueChange = { sub = it }, label = { Text("Subject") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = q, onValueChange = { q = it }, label = { Text("Your Question *") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                                Button(
                                    onClick = { if (q.isNotBlank()) { onAskDoubt(sub, q); q = "" } },
                                    enabled = q.isNotBlank(),
                                    colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary),
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("Send Doubt", fontWeight = FontWeight.Bold) }
                            }
                        }
                    }
                    items(doubts, key = { it.id }) { d ->
                        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("${d.subjectName} • ${d.status}", fontWeight = FontWeight.Bold, color = NavyPrimary)
                                Text(d.question, style = MaterialTheme.typography.bodyMedium)
                                if (d.reply.isNotBlank()) {
                                    Surface(color = LimeSoft, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                                        Text("${d.repliedByName}: ${d.reply}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(8.dp))
                                    }
                                }
                            }
                        }
                    }
                }
                "Change Password" -> item {
                    var newPwd by remember { mutableStateOf("") }
                    var confirm by remember { mutableStateOf("") }
                    var err by remember { mutableStateOf<String?>(null) }
                    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (err != null) Text(err.orEmpty(), color = StatusBadFg)
                            OutlinedTextField(value = newPwd, onValueChange = { newPwd = it }, label = { Text("New Password (min 4 chars)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = confirm, onValueChange = { confirm = it }, label = { Text("Confirm Password") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Button(
                                onClick = {
                                    if (newPwd.trim().length < 4) err = "Minimum 4 characters required."
                                    else if (newPwd != confirm) err = "Passwords do not match."
                                    else {
                                        err = null
                                        onChangePassword(newPwd) { newPwd = ""; confirm = "" }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)
                            ) { Text("Update Password", fontWeight = FontWeight.Bold) }
                        }
                    }
                }
                "Login Activity" -> items(loginActivity, key = { it.id }) { item ->
                    Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("${item.deviceModel} (${item.role.uppercase()})", fontWeight = FontWeight.Bold)
                            Text(item.email, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                    }
                }
                "Feedback" -> item {
                    var cat by remember { mutableStateOf("App & Classes") }
                    var msg by remember { mutableStateOf("") }
                    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(value = cat, onValueChange = { cat = it }, label = { Text("Category") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = msg, onValueChange = { msg = it }, label = { Text("Share Feedback *") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                            Button(
                                onClick = { if (msg.isNotBlank()) { onSubmitFeedback(cat, msg); msg = "" } },
                                enabled = msg.isNotBlank(),
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)
                            ) { Text("Submit Feedback", fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }
        }
    }
}
