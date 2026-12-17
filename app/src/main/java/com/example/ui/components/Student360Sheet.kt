package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppRole
import com.example.data.model.AttendanceRecord
import com.example.data.model.ClassRankSummary
import com.example.data.model.FeeLedger
import com.example.data.model.FeePayment
import com.example.data.model.HolidayItem
import com.example.data.model.SchoolSettings
import com.example.data.model.StudentProfile
import com.example.data.model.TestResult
import com.example.ui.theme.AppBackground
import com.example.ui.theme.CardSurface
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeSoft
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.StatusBadBg
import com.example.ui.theme.StatusBadFg
import com.example.ui.theme.StatusGoodBg
import com.example.ui.theme.StatusGoodFg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.PdfReceiptGenerator
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Student360ProfileSheet(
    student: StudentProfile,
    viewerRole: AppRole,
    settings: SchoolSettings,
    rankSummary: ClassRankSummary,
    attendanceRecords: List<AttendanceRecord>,
    holidays: List<HolidayItem>,
    testResults: List<TestResult>,
    ledger: FeeLedger?,
    payments: List<FeePayment>,
    generatedResetCode: String?,
    onGenerateResetCode: () -> Unit,
    onRevealAadhaarLogged: () -> Unit,
    onArchiveToggle: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showFullAadhaar by remember { mutableStateOf(false) }
    var showAadhaarWarnDialog by remember { mutableStateOf(false) }

    val stuAttendance = remember(attendanceRecords, student) {
        attendanceRecords.filter { it.personId == student.id || it.personEmail.equals(student.email, true) }
    }
    val presentCount = stuAttendance.count { it.status == "P" || it.status == "L" }
    val absentCount = stuAttendance.count { it.status == "A" }
    val leaveCount = stuAttendance.count { it.status == "LV" }
    val workingDays = stuAttendance.count { it.status != "H" }.coerceAtLeast(1)
    val attPct = ((presentCount.toFloat() / workingDays.toFloat()) * 100f).roundToInt()

    val stuTests = remember(testResults, student) {
        testResults.filter { it.studentId == student.id }
    }
    val stuPayments = remember(payments, student) {
        payments.filter { it.studentId == student.id }
    }
    val totalFee = ledger?.totalFee ?: ((student.monthlyFee * 12.0) + student.annualFee)
    val paidFee = ledger?.paidAmount ?: stuPayments.sumOf { it.amount }
    val dueFee = (totalFee - paidFee).coerceAtLeast(0.0)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AppBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Student 360° Profile",
                    style = MaterialTheme.typography.headlineSmall,
                    color = NavyPrimary
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            NavyHeroCard {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        InitialsAvatar(student.fullName, size = 54.dp, borderColor = LimeAccent)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = student.fullName,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Text(
                                text = "${student.className} • Roll ${student.rollNo} • ${student.admissionNo}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Text(
                                text = student.email,
                                style = MaterialTheme.typography.labelSmall,
                                color = LimeAccent
                            )
                        }
                        StatusPillBadge(
                            text = if (student.status == "active") "Active" else "Archived",
                            fgColor = if (student.status == "active") StatusGoodFg else TextSecondary,
                            bgColor = if (student.status == "active") StatusGoodBg else CardSurface
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MiniHeroStat("Class Rank", "#${rankSummary.rank} / ${rankSummary.totalStudents}", Modifier.weight(1f))
                        MiniHeroStat("Overall Avg", "${rankSummary.overallPercentage}%", Modifier.weight(1f))
                        MiniHeroStat("Attendance", "$attPct%", Modifier.weight(1f))
                    }
                }
            }

            // Teacher / Admin 4-Digit Password Reset Code Card
            if (viewerRole == AppRole.TEACHER || viewerRole == AppRole.PRINCIPAL || viewerRole == AppRole.DIRECTOR) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    border = BorderStroke(1.dp, SoftBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Student Password Recovery",
                            style = MaterialTheme.typography.titleMedium,
                            color = NavyPrimary
                        )
                        Text(
                            text = "If this student forgot their password, generate a 4-digit code here and tell them to enter it on their Forgot Password screen.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(Modifier.height(10.dp))
                        if (generatedResetCode != null) {
                            Surface(
                                color = LimeSoft,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("4-Digit Verification Code", style = MaterialTheme.typography.labelSmall, color = NavyPrimary)
                                    Text(
                                        text = generatedResetCode,
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 8.sp,
                                        color = NavyPrimary
                                    )
                                    Text("Valid for 15 minutes • One-time use", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                        }
                        Button(
                            onClick = onGenerateResetCode,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("generate_student_reset_code"),
                            colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.Key, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Forget Password • Show 4-Digit Code", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Personal & Aadhaar Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, SoftBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Personal & Guardian Details", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                    DetailRow("Father's Name", student.fatherName)
                    DetailRow("Mother's Name", student.motherName)
                    DetailRow("Phone 1 (Registered)", student.phone1)
                    if (student.phone2.isNotBlank()) DetailRow("Phone 2", student.phone2)
                    DetailRow("DOB / Blood", "${student.dob.ifBlank { "-" }} • ${student.bloodGroup.ifBlank { "-" }}")
                    DetailRow("Address", student.address.ifBlank { "-" })
                    DetailRow(
                        "Student Aadhaar",
                        if (showFullAadhaar && student.studentAadhaar.length == 12) student.studentAadhaar else student.maskedStudentAadhaar()
                    )
                    DetailRow(
                        "Father Aadhaar",
                        if (showFullAadhaar && student.fatherAadhaar.length == 12) student.fatherAadhaar else student.maskedFatherAadhaar()
                    )

                    if (viewerRole == AppRole.DIRECTOR || viewerRole == AppRole.PRINCIPAL) {
                        TextButton(onClick = {
                            if (showFullAadhaar) showFullAadhaar = false else showAadhaarWarnDialog = true
                        }) {
                            Icon(Icons.Default.Visibility, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(if (showFullAadhaar) "Mask Aadhaar" else "Reveal Full Aadhaar (Audited)")
                        }
                    }
                }
            }

            // Academic Performance Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, SoftBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Academic & Test Performance", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                    if (stuTests.isEmpty()) {
                        Text("No test marks recorded yet.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    } else {
                        stuTests.forEach { res ->
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${res.subjectName} • ${res.testTitle}", fontWeight = FontWeight.SemiBold, color = TextPrimary)
                                    Text(
                                        "${res.marksObtained.toInt()}/${res.maxMarks.toInt()} (${res.percentage}% • ${res.grade})",
                                        fontWeight = FontWeight.Bold,
                                        color = if (res.percentage >= 75) StatusGoodFg else NavyPrimary
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { (res.percentage / 100.0).toFloat().coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp)
                                        .height(6.dp),
                                    color = if (res.percentage >= 75) StatusGoodFg else LimeAccent,
                                    trackColor = SoftBorder
                                )
                            }
                        }
                    }
                }
            }

            // Attendance Summary + Calendar
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, SoftBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Attendance Summary", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Present: $presentCount  •  Absent: $absentCount  •  Leave: $leaveCount  •  Working Days: $workingDays",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
            MonthlyAttendanceCalendar(records = stuAttendance, holidays = holidays)

            // Fee Summary & PDF Receipts
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, SoftBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Fee Ledger & Receipts", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                    DetailRow("Monthly Fee", "₹ ${student.monthlyFee.toInt()}")
                    DetailRow("Annual Fee", "₹ ${student.annualFee.toInt()}")
                    DetailRow("Total Fee", "₹ ${totalFee.toInt()}")
                    DetailRow("Paid Amount", "₹ ${paidFee.toInt()}")
                    DetailRow("Remaining / Due", "₹ ${dueFee.toInt()}")

                    stuPayments.forEach { pay ->
                        Surface(
                            color = AppBackground,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${pay.paymentType} • ₹ ${pay.amount.toInt()}", fontWeight = FontWeight.Bold, color = TextPrimary)
                                    Text("${pay.dateIso} • ${pay.paymentMethod}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    Text("Received By: ${pay.receivedByName}", style = MaterialTheme.typography.labelSmall, color = NavyPrimary, fontWeight = FontWeight.SemiBold)
                                }
                                OutlinedButton(onClick = {
                                    PdfReceiptGenerator.generateAndOpenReceipt(context, pay, settings)
                                }) {
                                    Icon(Icons.Default.Download, contentDescription = "Download PDF")
                                    Spacer(Modifier.width(4.dp))
                                    Text("PDF")
                                }
                            }
                        }
                    }
                }
            }

            // Director/Principal Safe Archive Toggle
            if (viewerRole == AppRole.DIRECTOR || viewerRole == AppRole.PRINCIPAL) {
                val isArchived = student.status == "archived"
                OutlinedButton(
                    onClick = { onArchiveToggle(!isArchived) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = if (isArchived) StatusGoodFg else StatusBadFg
                    )
                ) {
                    Icon(if (isArchived) Icons.Default.Restore else Icons.Default.Archive, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isArchived) "Restore Student to Active" else "Archive Student (Preserves All Marks & Receipts)")
                }
            }
        }
    }

    if (showAadhaarWarnDialog) {
        AlertDialog(
            onDismissRequest = { showAadhaarWarnDialog = false },
            title = { Text("Sensitive PII Access") },
            text = { Text("Revealing full Aadhaar numbers is logged in the Director Audit Log. Proceed?") },
            confirmButton = {
                Button(onClick = {
                    showAadhaarWarnDialog = false
                    showFullAadhaar = true
                    onRevealAadhaarLogged()
                }) { Text("Reveal & Log") }
            },
            dismissButton = {
                TextButton(onClick = { showAadhaarWarnDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun MiniHeroStat(label: String, value: String, modifier: Modifier) {
    Box(
        modifier = modifier
            .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
            .padding(10.dp)
    ) {
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = LimeAccent)
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Spacer(Modifier.width(8.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = TextPrimary)
    }
}
