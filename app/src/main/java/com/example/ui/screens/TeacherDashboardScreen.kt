package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppRole
import com.example.data.model.AttendanceRecord
import com.example.data.model.HomeworkItem
import com.example.data.model.LeaveRequest
import com.example.data.model.StudentProfile
import com.example.data.model.StudyMaterial
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.MonthlyAttendanceCalendar
import com.example.ui.components.NavyHeroCard
import com.example.ui.components.StatusPillBadge
import com.example.ui.components.Student360ProfileSheet
import com.example.ui.components.UniversalStudentSearchBar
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
import com.example.ui.theme.StatusWarnBg
import com.example.ui.theme.StatusWarnFg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.SchoolWorkspaceViewModel
import com.example.util.PdfReceiptGenerator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TeacherDashboardScreen(
    vm: SchoolWorkspaceViewModel,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val settings by vm.settings.collectAsStateWithLifecycle()
    val ownTeacher by vm.ownTeacher.collectAsStateWithLifecycle()
    val assignedStudents by vm.students.collectAsStateWithLifecycle()
    val studentAttendance by vm.attendance.collectAsStateWithLifecycle()
    val ownTeacherAttendance by vm.ownTeacherAttendance.collectAsStateWithLifecycle()
    val holidays by vm.holidays.collectAsStateWithLifecycle()
    val studentLeaves by vm.leaves.collectAsStateWithLifecycle()
    val ownLeaves by vm.ownTeacherLeaves.collectAsStateWithLifecycle()
    val subjects by vm.subjects.collectAsStateWithLifecycle()
    val homeworkList by vm.homeworkList.collectAsStateWithLifecycle()
    val homeworkSubmissions by vm.homeworkSubmissions.collectAsStateWithLifecycle()
    val tests by vm.tests.collectAsStateWithLifecycle()
    val testResults by vm.testResults.collectAsStateWithLifecycle()
    val myCollectedFees by vm.feePayments.collectAsStateWithLifecycle()
    val timetable by vm.timetable.collectAsStateWithLifecycle()
    val notices by vm.notices.collectAsStateWithLifecycle()
    val materials by vm.materials.collectAsStateWithLifecycle()
    val doubts by vm.doubts.collectAsStateWithLifecycle()
    val toastMessage by vm.toastMessage.collectAsStateWithLifecycle()
    val generatedResetCode by vm.generatedResetCode.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            snackbarHostState.showSnackbar(toastMessage.orEmpty())
            vm.consumeToast()
        }
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var inspectedStudent by remember { mutableStateOf<StudentProfile?>(null) }

    var showApplyLeaveDialog by remember { mutableStateOf(false) }
    var showCreateHomeworkDialog by remember { mutableStateOf(false) }
    var showCreateTestDialog by remember { mutableStateOf(false) }
    var showAddMaterialDialog by remember { mutableStateOf(false) }
    var showAddSubjectDialog by remember { mutableStateOf(false) }
    var showPostNoticeDialog by remember { mutableStateOf(false) }

    val activeStudents = remember(assignedStudents) { assignedStudents.filter { it.status == "active" } }
    val assignedClasses = remember(ownTeacher, activeStudents) {
        (ownTeacher?.assignedClasses.orEmpty() + activeStudents.map { it.className }).distinct().ifEmpty { settings.classes }
    }

    Scaffold(
        containerColor = AppBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = CardSurface,
                modifier = Modifier.navigationBarsPadding()
            ) {
                listOf(
                    Triple(0, "Overview", Icons.Default.Home),
                    Triple(1, "Attendance", Icons.Default.EventAvailable),
                    Triple(2, "Academics", Icons.Default.MenuBook)
                ).forEach { (idx, label, icon) ->
                    NavigationBarItem(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NavyPrimary,
                            selectedTextColor = NavyPrimary,
                            indicatorColor = LimeSoft
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Surface(color = NavyPrimary) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        InitialsAvatar(ownTeacher?.fullName ?: settings.schoolName, size = 40.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = settings.schoolName,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Teacher Portal • ${ownTeacher?.fullName ?: vm.userEmail}",
                                style = MaterialTheme.typography.labelSmall,
                                color = LimeAccent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = onSignOut) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign Out", tint = Color.White)
                        }
                    }

                    UniversalStudentSearchBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        students = assignedStudents,
                        placeholder = "Search assigned student • tap for 360° & 4-digit reset code",
                        onSelectStudent = { stu ->
                            searchQuery = ""
                            vm.clearResetCode()
                            inspectedStudent = stu
                        }
                    )
                }
            }

            when (selectedTab) {
                0 -> TeacherOverviewTab(
                    teacherName = ownTeacher?.fullName ?: "Faculty",
                    empId = ownTeacher?.empId ?: "-",
                    assignedClasses = assignedClasses,
                    studentsCount = activeStudents.size,
                    timetable = timetable.filter {
                        it.teacherEmail.equals(vm.userEmail, true) || assignedClasses.contains(it.className)
                    },
                    ownAttendance = ownTeacherAttendance,
                    holidays = holidays,
                    ownLeaves = ownLeaves,
                    collectedFees = myCollectedFees,
                    settings = settings,
                    onApplyLeave = { showApplyLeaveDialog = true },
                    onOpenPdf = { pay -> PdfReceiptGenerator.generateAndOpenReceipt(context, pay, settings) }
                )
                1 -> TeacherAttendanceTab(
                    assignedClasses = assignedClasses,
                    students = activeStudents,
                    attendanceRecords = studentAttendance,
                    studentLeaves = studentLeaves,
                    onSaveAttendance = { vm.saveAttendanceBatch(it) },
                    onReviewLeave = { id, approved, remark -> vm.reviewLeave(id, approved, remark) }
                )
                2 -> TeacherAcademicsTab(
                    assignedClasses = assignedClasses,
                    students = activeStudents,
                    subjects = subjects,
                    homeworkList = homeworkList.filter { assignedClasses.contains(it.className) },
                    submissions = homeworkSubmissions,
                    tests = tests.filter { assignedClasses.contains(it.className) },
                    testResults = testResults,
                    doubts = doubts,
                    materials = materials.filter { assignedClasses.contains(it.className) },
                    notices = notices,
                    onInspectStudent = { stu -> vm.clearResetCode(); inspectedStudent = stu },
                    onOpenCreateHomework = { showCreateHomeworkDialog = true },
                    onGradeSubmission = { subId, remark -> vm.gradeHomework(subId, remark) },
                    onOpenCreateTest = { showCreateTestDialog = true },
                    onOpenAddSubject = { showAddSubjectDialog = true },
                    onArchiveSubject = { vm.archiveSubject(it) },
                    onReplyDoubt = { id, reply -> vm.replyDoubt(id, reply, ownTeacher?.fullName ?: "Teacher") },
                    onOpenAddMaterial = { showAddMaterialDialog = true },
                    onOpenPostNotice = { showPostNoticeDialog = true }
                )
            }
        }
    }

    val stu = inspectedStudent
    if (stu != null) {
        Student360ProfileSheet(
            student = stu,
            viewerRole = AppRole.TEACHER,
            settings = settings,
            rankSummary = vm.computeRank(stu),
            attendanceRecords = studentAttendance,
            holidays = holidays,
            testResults = testResults,
            ledger = null,
            payments = emptyList(),
            generatedResetCode = generatedResetCode?.takeIf { it.first == stu.fullName }?.second,
            onGenerateResetCode = { vm.generateResetCodeForStudent(stu) },
            onRevealAadhaarLogged = {},
            onArchiveToggle = {},
            onDismiss = { inspectedStudent = null }
        )
    }

    if (showApplyLeaveDialog) {
        val teacher = ownTeacher
        TeacherApplyLeaveDialog(
            teacherName = teacher?.fullName ?: vm.userEmail,
            teacherId = teacher?.id ?: vm.userEmail,
            onSubmit = { req -> vm.applyLeave(req); showApplyLeaveDialog = false },
            onDismiss = { showApplyLeaveDialog = false }
        )
    }

    if (showCreateHomeworkDialog) {
        CreateHomeworkDialog(
            classes = assignedClasses,
            subjects = subjects,
            teacherName = ownTeacher?.fullName ?: "Teacher",
            onCreate = { hw -> vm.createHomework(hw); showCreateHomeworkDialog = false },
            onDismiss = { showCreateHomeworkDialog = false }
        )
    }

    if (showCreateTestDialog) {
        CreateTestMarksDialog(
            classes = assignedClasses,
            subjects = subjects,
            students = activeStudents,
            onSave = { cls, sub, title, dateIso, maxM, scores ->
                vm.saveTestMarks(cls, sub, title, dateIso, maxM, scores)
                showCreateTestDialog = false
            },
            onDismiss = { showCreateTestDialog = false }
        )
    }

    if (showAddMaterialDialog) {
        AddStudyMaterialDialog(
            classes = assignedClasses,
            subjects = subjects,
            onAdd = { mat -> vm.addMaterial(mat); showAddMaterialDialog = false },
            onDismiss = { showAddMaterialDialog = false }
        )
    }

    if (showAddSubjectDialog) {
        AddSubjectDialog(
            classes = assignedClasses,
            onAdd = { cls, nm, cd -> vm.addSubject(cls, nm, cd); showAddSubjectDialog = false },
            onDismiss = { showAddSubjectDialog = false }
        )
    }

    if (showPostNoticeDialog) {
        PostNoticeDialog(
            classes = assignedClasses,
            authorName = ownTeacher?.fullName ?: "Teacher",
            onPost = { t, b, c, tc, an, d -> vm.postNotice(t, b, c, tc, an, d); showPostNoticeDialog = false },
            onDismiss = { showPostNoticeDialog = false }
        )
    }
}

@Composable
private fun TeacherOverviewTab(
    teacherName: String,
    empId: String,
    assignedClasses: List<String>,
    studentsCount: Int,
    timetable: List<com.example.data.model.TimetableSlot>,
    ownAttendance: List<AttendanceRecord>,
    holidays: List<com.example.data.model.HolidayItem>,
    ownLeaves: List<LeaveRequest>,
    collectedFees: List<com.example.data.model.FeePayment>,
    settings: com.example.data.model.SchoolSettings,
    onApplyLeave: () -> Unit,
    onOpenPdf: (com.example.data.model.FeePayment) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NavyHeroCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(teacherName, style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text("Emp ID: $empId • Assigned: ${assignedClasses.joinToString(", ")}", style = MaterialTheme.typography.labelSmall, color = LimeAccent)
                    Text(
                        "Isolated Faculty View: You see only your own profile, your assigned class students ($studentsCount), and fees marked Received By you.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("My Attendance & Leaves", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                OutlinedButton(onClick = onApplyLeave) { Text("Apply Leave") }
            }
        }

        item { MonthlyAttendanceCalendar(records = ownAttendance, holidays = holidays) }

        if (ownLeaves.isNotEmpty()) {
            items(ownLeaves, key = { it.id }) { lv ->
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${lv.leaveType} (${lv.startDateIso} to ${lv.endDateIso})", fontWeight = FontWeight.Bold)
                            Text(lv.reason, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        StatusPillBadge(
                            text = lv.status,
                            fgColor = when (lv.status) { "Approved" -> StatusGoodFg; "Rejected" -> StatusBadFg; else -> StatusWarnFg },
                            bgColor = when (lv.status) { "Approved" -> StatusGoodBg; "Rejected" -> StatusBadBg; else -> StatusWarnBg }
                        )
                    }
                }
            }
        }

        if (timetable.isNotEmpty()) {
            item { Text("My Schedule / Class Timetable", style = MaterialTheme.typography.titleMedium, color = NavyPrimary) }
            items(timetable.take(8), key = { it.id }) { slot ->
                Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("${slot.subjectName} (${slot.className})", fontWeight = FontWeight.Bold, color = NavyPrimary)
                            Text("${slot.dayOfWeek} • ${slot.startTime} - ${slot.endTime} • ${slot.room}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                    }
                }
            }
        }

        item { Text("Fees Marked Received By Me (${collectedFees.size})", style = MaterialTheme.typography.titleMedium, color = NavyPrimary) }
        if (collectedFees.isEmpty()) {
            item { Text("No fee receipts collected under your name yet.", style = MaterialTheme.typography.bodySmall, color = TextSecondary) }
        } else {
            items(collectedFees, key = { it.id }) { pay ->
                Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${pay.studentName} • ₹${pay.amount.toInt()}", fontWeight = FontWeight.Bold)
                            Text("${pay.receiptNo} • ${pay.dateIso}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                        OutlinedButton(onClick = { onOpenPdf(pay) }) {
                            Icon(Icons.Default.Download, contentDescription = "PDF")
                            Spacer(Modifier.width(4.dp))
                            Text("PDF")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TeacherAttendanceTab(
    assignedClasses: List<String>,
    students: List<StudentProfile>,
    attendanceRecords: List<AttendanceRecord>,
    studentLeaves: List<LeaveRequest>,
    onSaveAttendance: (List<AttendanceRecord>) -> Unit,
    onReviewLeave: (String, Boolean, String) -> Unit
) {
    var selectedClass by remember(assignedClasses) { mutableStateOf(assignedClasses.firstOrNull() ?: "Class 1") }
    var dateIso by remember { mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())) }
    val draftStatus = remember { mutableStateMapOf<String, String>() }
    val classStudents = remember(students, selectedClass) { students.filter { it.className == selectedClass } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                assignedClasses.forEach { cls -> FilterChip(selected = selectedClass == cls, onClick = { selectedClass = cls }, label = { Text(cls) }) }
            }
        }
        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = dateIso, onValueChange = { dateIso = it }, label = { Text("Date (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { classStudents.forEach { draftStatus[it.id] = "P" } }, modifier = Modifier.weight(1f)) {
                            Text("Mark All Present")
                        }
                        Button(
                            onClick = {
                                val records = classStudents.map { stu ->
                                    val st = draftStatus[stu.id] ?: attendanceRecords.firstOrNull { it.personId == stu.id && it.dateIso == dateIso }?.status ?: "P"
                                    AttendanceRecord(
                                        personId = stu.id,
                                        personEmail = stu.email,
                                        personName = stu.fullName,
                                        personType = "student",
                                        className = stu.className,
                                        dateIso = dateIso,
                                        status = st,
                                        teacherEmails = stu.teacherEmails
                                    )
                                }
                                onSaveAttendance(records)
                            },
                            modifier = Modifier.weight(1f).testTag("teacher_save_attendance"),
                            colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)
                        ) { Text("Save Class Attendance", fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }

        items(classStudents, key = { it.id }) { stu ->
            val cur = draftStatus[stu.id] ?: attendanceRecords.firstOrNull { it.personId == stu.id && it.dateIso == dateIso }?.status ?: "P"
            AttendanceMarkRow(name = "${stu.fullName} (Roll ${stu.rollNo})", sub = stu.admissionNo, currentStatus = cur) {
                draftStatus[stu.id] = it
            }
        }

        val pendingLeaves = studentLeaves.filter { it.status == "Pending" }
        if (pendingLeaves.isNotEmpty()) {
            item { Text("Student Leave Requests (${pendingLeaves.size})", style = MaterialTheme.typography.titleMedium, color = NavyPrimary) }
            items(pendingLeaves, key = { it.id }) { lv ->
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("${lv.applicantName} • ${lv.className}", fontWeight = FontWeight.Bold)
                        Text("${lv.leaveType} • ${lv.startDateIso} to ${lv.endDateIso}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text(lv.reason, style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { onReviewLeave(lv.id, true, "Approved by Class Teacher") }, colors = ButtonDefaults.buttonColors(containerColor = StatusGoodBg, contentColor = StatusGoodFg), modifier = Modifier.weight(1f)) {
                                Text("Approve", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(onClick = { onReviewLeave(lv.id, false, "Rejected by Class Teacher") }, colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusBadFg), modifier = Modifier.weight(1f)) {
                                Text("Reject", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TeacherAcademicsTab(
    assignedClasses: List<String>,
    students: List<StudentProfile>,
    subjects: List<com.example.data.model.SubjectItem>,
    homeworkList: List<HomeworkItem>,
    submissions: List<com.example.data.model.HomeworkSubmission>,
    tests: List<com.example.data.model.TestExam>,
    testResults: List<com.example.data.model.TestResult>,
    doubts: List<com.example.data.model.DoubtItem>,
    materials: List<StudyMaterial>,
    notices: List<com.example.data.model.NoticeItem>,
    onInspectStudent: (StudentProfile) -> Unit,
    onOpenCreateHomework: () -> Unit,
    onGradeSubmission: (String, String) -> Unit,
    onOpenCreateTest: () -> Unit,
    onOpenAddSubject: () -> Unit,
    onArchiveSubject: (String) -> Unit,
    onReplyDoubt: (String, String) -> Unit,
    onOpenAddMaterial: () -> Unit,
    onOpenPostNotice: () -> Unit
) {
    var subTab by remember { mutableStateOf("Students") }
    val replyDrafts = remember { mutableStateMapOf<String, String>() }
    val gradeDrafts = remember { mutableStateMapOf<String, String>() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Students", "Homework", "Tests & Marks", "Subjects", "Doubts", "Materials", "Notices").forEach { t ->
                    FilterChip(selected = subTab == t, onClick = { subTab = t }, label = { Text(t) })
                }
            }
        }

        when (subTab) {
            "Students" -> items(students, key = { it.id }) { stu ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onInspectStudent(stu) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    border = BorderStroke(1.dp, SoftBorder)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        InitialsAvatar(stu.fullName, size = 40.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stu.fullName, fontWeight = FontWeight.Bold)
                            Text("${stu.className} • Roll ${stu.rollNo} • ${stu.admissionNo}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                        StatusPillBadge("360° & Code", NavyPrimary, LimeSoft)
                    }
                }
            }
            "Homework" -> {
                item {
                    Button(onClick = onOpenCreateHomework, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)) {
                        Icon(Icons.Default.Assignment, contentDescription = null); Spacer(Modifier.width(6.dp))
                        Text("Assign New Homework", fontWeight = FontWeight.Bold)
                    }
                }
                items(homeworkList, key = { it.id }) { hw ->
                    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("${hw.subjectName} • ${hw.title}", fontWeight = FontWeight.Bold, color = NavyPrimary)
                            Text("${hw.className} • Due: ${hw.dueDateIso}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Text(hw.instructions, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                if (submissions.isNotEmpty()) {
                    item { Text("Student Submissions (${submissions.size})", style = MaterialTheme.typography.titleMedium, color = NavyPrimary) }
                    items(submissions, key = { it.id }) { sub ->
                        val remark = gradeDrafts[sub.id] ?: sub.teacherRemark
                        Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("${sub.studentName} (${sub.className}) • ${sub.status}", fontWeight = FontWeight.Bold)
                                Text(sub.answerText, style = MaterialTheme.typography.bodySmall)
                                OutlinedTextField(value = remark, onValueChange = { gradeDrafts[sub.id] = it }, label = { Text("Teacher Remark") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Button(onClick = { onGradeSubmission(sub.id, remark.ifBlank { "Checked & Approved" }) }, colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)) {
                                    Text("Mark Graded", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
            "Tests & Marks" -> {
                item {
                    Button(onClick = onOpenCreateTest, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)) {
                        Text("+ Create Test & Enter Student Marks", fontWeight = FontWeight.Bold)
                    }
                }
                items(tests, key = { it.id }) { t ->
                    Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("${t.title} (${t.subjectName})", fontWeight = FontWeight.Bold, color = NavyPrimary)
                            Text("${t.className} • ${t.dateIso} • Max: ${t.maxMarks.toInt()}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                    }
                }
                if (testResults.isNotEmpty()) {
                    item { Text("Recent Recorded Scores", style = MaterialTheme.typography.titleMedium, color = NavyPrimary) }
                    items(testResults.take(20), key = { it.id }) { res ->
                        Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                            Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${res.studentName} • ${res.testTitle}", fontWeight = FontWeight.SemiBold)
                                Text("${res.marksObtained.toInt()}/${res.maxMarks.toInt()} (${res.percentage}% • ${res.grade})", fontWeight = FontWeight.Bold, color = StatusGoodFg)
                            }
                        }
                    }
                }
            }
            "Subjects" -> {
                item {
                    Button(onClick = onOpenAddSubject, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)) {
                        Text("+ Add Subject", fontWeight = FontWeight.Bold)
                    }
                }
                items(subjects.filter { !it.archived && assignedClasses.contains(it.className) }, key = { it.id }) { s ->
                    Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${s.name} ${if (s.code.isNotBlank()) "(${s.code})" else ""}", fontWeight = FontWeight.Bold)
                                Text(s.className, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            }
                            TextButton(onClick = { onArchiveSubject(s.id) }) { Text("Archive", color = StatusBadFg) }
                        }
                    }
                }
            }
            "Doubts" -> items(doubts, key = { it.id }) { d ->
                val reply = replyDrafts[d.id] ?: d.reply
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("${d.studentName} (${d.className}) • ${d.subjectName}", fontWeight = FontWeight.Bold, color = NavyPrimary)
                        Text(d.question, style = MaterialTheme.typography.bodyMedium)
                        OutlinedTextField(value = reply, onValueChange = { replyDrafts[d.id] = it }, label = { Text("Your Reply") }, modifier = Modifier.fillMaxWidth())
                        Button(onClick = { if (reply.isNotBlank()) onReplyDoubt(d.id, reply) }, colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)) {
                            Text("Send Reply", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            "Materials" -> {
                item {
                    Button(onClick = onOpenAddMaterial, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)) {
                        Text("+ Add Study Material / Note", fontWeight = FontWeight.Bold)
                    }
                }
                items(materials, key = { it.id }) { m ->
                    Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("${m.title} [${m.materialType}]", fontWeight = FontWeight.Bold, color = NavyPrimary)
                            Text("${m.className} • ${m.subjectName}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            if (m.summary.isNotBlank()) Text(m.summary, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            "Notices" -> {
                item {
                    Button(onClick = onOpenPostNotice, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)) {
                        Icon(Icons.Default.Campaign, contentDescription = null); Spacer(Modifier.width(6.dp))
                        Text("Post In-App Class Notice", fontWeight = FontWeight.Bold)
                    }
                }
                items(notices, key = { it.id }) { n ->
                    Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(n.title, fontWeight = FontWeight.Bold, color = NavyPrimary)
                            Text("${n.targetClass} • ${n.dateIso}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Text(n.body, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TeacherApplyLeaveDialog(
    teacherName: String,
    teacherId: String,
    onSubmit: (LeaveRequest) -> Unit,
    onDismiss: () -> Unit
) {
    val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    var leaveType by remember { mutableStateOf("Casual Leave") }
    var startIso by remember { mutableStateOf(today) }
    var endIso by remember { mutableStateOf(today) }
    var daysStr by remember { mutableStateOf("1") }
    var reason by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Apply Teacher Leave", color = NavyPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Casual Leave", "Sick Leave", "Personal").forEach { t ->
                        FilterChip(selected = leaveType == t, onClick = { leaveType = t }, label = { Text(t) })
                    }
                }
                OutlinedTextField(value = startIso, onValueChange = { startIso = it }, label = { Text("Start Date") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = endIso, onValueChange = { endIso = it }, label = { Text("End Date") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = daysStr, onValueChange = { daysStr = it }, label = { Text("Days Count") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Reason *") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSubmit(
                        LeaveRequest(
                            applicantId = teacherId,
                            applicantName = teacherName,
                            applicantRole = "teacher",
                            leaveType = leaveType,
                            startDateIso = startIso,
                            endDateIso = endIso,
                            daysCount = (daysStr.toLongOrNull() ?: 1L).coerceAtLeast(1L),
                            reason = reason
                        )
                    )
                },
                enabled = reason.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)
            ) { Text("Submit Leave", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun CreateHomeworkDialog(
    classes: List<String>,
    subjects: List<com.example.data.model.SubjectItem>,
    teacherName: String,
    onCreate: (HomeworkItem) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedClass by remember { mutableStateOf(classes.firstOrNull() ?: "Class 1") }
    var subjectName by remember { mutableStateOf(subjects.firstOrNull { !it.archived && it.className == selectedClass }?.name ?: "Mathematics") }
    var title by remember { mutableStateOf("") }
    var instructions by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Assign Homework", color = NavyPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 400.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    classes.forEach { c -> FilterChip(selected = selectedClass == c, onClick = { selectedClass = c }, label = { Text(c) }) }
                }
                OutlinedTextField(value = subjectName, onValueChange = { subjectName = it }, label = { Text("Subject *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Homework Title *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = instructions, onValueChange = { instructions = it }, label = { Text("Instructions / Questions") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = dueDate, onValueChange = { dueDate = it }, label = { Text("Due Date (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onCreate(HomeworkItem(className = selectedClass, subjectName = subjectName.trim(), title = title.trim(), instructions = instructions.trim(), dueDateIso = dueDate.trim(), assignedByName = teacherName))
                },
                enabled = title.isNotBlank() && subjectName.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)
            ) { Text("Assign Homework", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun CreateTestMarksDialog(
    classes: List<String>,
    subjects: List<com.example.data.model.SubjectItem>,
    students: List<StudentProfile>,
    onSave: (String, String, String, String, Double, List<Pair<StudentProfile, Double>>) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedClass by remember { mutableStateOf(classes.firstOrNull() ?: "Class 1") }
    var subjectName by remember { mutableStateOf(subjects.firstOrNull { !it.archived && it.className == selectedClass }?.name ?: "Mathematics") }
    var title by remember { mutableStateOf("") }
    var maxMarksStr by remember { mutableStateOf("100") }
    var dateIso by remember { mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())) }
    val scoreMap = remember { mutableStateMapOf<String, String>() }
    val classStudents = remember(students, selectedClass) { students.filter { it.className == selectedClass } }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Test & Enter Marks", color = NavyPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    classes.forEach { c -> FilterChip(selected = selectedClass == c, onClick = { selectedClass = c }, label = { Text(c) }) }
                }
                OutlinedTextField(value = subjectName, onValueChange = { subjectName = it }, label = { Text("Subject *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Test Title * (e.g. Unit Test 1)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = maxMarksStr, onValueChange = { maxMarksStr = it }, label = { Text("Max Marks") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = dateIso, onValueChange = { dateIso = it }, label = { Text("Date") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Text("Enter Marks (${classStudents.size} students in $selectedClass):", fontWeight = FontWeight.SemiBold, color = NavyPrimary)
                classStudents.forEach { stu ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("${stu.rollNo}. ${stu.fullName}", modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        OutlinedTextField(
                            value = scoreMap[stu.id] ?: "",
                            onValueChange = { scoreMap[stu.id] = it },
                            label = { Text("Marks") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.width(100.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val maxM = (maxMarksStr.toDoubleOrNull() ?: 100.0).coerceAtLeast(1.0)
                    val scores = classStudents.mapNotNull { stu ->
                        val v = scoreMap[stu.id]?.toDoubleOrNull()
                        if (v != null) stu to v else null
                    }
                    onSave(selectedClass, subjectName.trim(), title.trim(), dateIso.trim(), maxM, scores)
                },
                enabled = title.isNotBlank() && subjectName.isNotBlank() && classStudents.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)
            ) { Text("Save Marks & Calc %", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AddStudyMaterialDialog(
    classes: List<String>,
    subjects: List<com.example.data.model.SubjectItem>,
    onAdd: (StudyMaterial) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedClass by remember { mutableStateOf(classes.firstOrNull() ?: "Class 1") }
    var subjectName by remember { mutableStateOf(subjects.firstOrNull { !it.archived && it.className == selectedClass }?.name ?: "Mathematics") }
    var title by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var materialType by remember { mutableStateOf("Note") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Study Material", color = NavyPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    classes.forEach { c -> FilterChip(selected = selectedClass == c, onClick = { selectedClass = c }, label = { Text(c) }) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Note", "PDF", "Syllabus").forEach { t -> FilterChip(selected = materialType == t, onClick = { materialType = t }, label = { Text(t) }) }
                }
                OutlinedTextField(value = subjectName, onValueChange = { subjectName = it }, label = { Text("Subject *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Topic Title *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Notes / Key Summary") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("Resource URL (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onAdd(StudyMaterial(className = selectedClass, subjectName = subjectName.trim(), title = title.trim(), summary = summary.trim(), resourceUrl = url.trim(), materialType = materialType))
                },
                enabled = title.isNotBlank() && subjectName.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)
            ) { Text("Publish Material", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
