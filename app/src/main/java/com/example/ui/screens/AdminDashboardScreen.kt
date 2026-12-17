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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.BeachAccess
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppRole
import com.example.data.model.AttendanceRecord
import com.example.data.model.FeePayment
import com.example.data.model.SchoolSettings
import com.example.data.model.StudentProfile
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.NavyHeroCard
import com.example.ui.components.PastelShortcutTile
import com.example.ui.components.StatusPillBadge
import com.example.ui.components.Student360ProfileSheet
import com.example.ui.components.UniversalStudentSearchBar
import com.example.ui.theme.AppBackground
import com.example.ui.theme.CardSurface
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeSoft
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PastelAmberBg
import com.example.ui.theme.PastelAmberFg
import com.example.ui.theme.PastelBlueBg
import com.example.ui.theme.PastelBlueFg
import com.example.ui.theme.PastelIndigoBg
import com.example.ui.theme.PastelIndigoFg
import com.example.ui.theme.PastelRoseBg
import com.example.ui.theme.PastelRoseFg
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
import com.example.ui.viewmodel.SchoolWorkspaceViewModel
import com.example.util.BackupExporter
import com.example.util.PdfReceiptGenerator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminDashboardScreen(
    vm: SchoolWorkspaceViewModel,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val isDirector = vm.role == AppRole.DIRECTOR

    val settings by vm.settings.collectAsStateWithLifecycle()
    val bridgeSecrets by vm.bridgeSecrets.collectAsStateWithLifecycle()
    val bridgeStatus by vm.bridgeStatus.collectAsStateWithLifecycle()
    val directors by vm.directors.collectAsStateWithLifecycle()
    val principals by vm.principals.collectAsStateWithLifecycle()
    val teachers by vm.teachers.collectAsStateWithLifecycle()
    val staff by vm.staff.collectAsStateWithLifecycle()
    val students by vm.students.collectAsStateWithLifecycle()
    val subjects by vm.subjects.collectAsStateWithLifecycle()
    val attendance by vm.attendance.collectAsStateWithLifecycle()
    val holidays by vm.holidays.collectAsStateWithLifecycle()
    val leaves by vm.leaves.collectAsStateWithLifecycle()
    val notices by vm.notices.collectAsStateWithLifecycle()
    val timetable by vm.timetable.collectAsStateWithLifecycle()
    val feeLedgers by vm.feeLedgers.collectAsStateWithLifecycle()
    val feePayments by vm.feePayments.collectAsStateWithLifecycle()
    val helpRequests by vm.helpRequests.collectAsStateWithLifecycle()
    val auditLogs by vm.auditLogs.collectAsStateWithLifecycle()
    val feedbackList by vm.feedbackList.collectAsStateWithLifecycle()
    val toastMessage by vm.toastMessage.collectAsStateWithLifecycle()
    val generatedResetCode by vm.generatedResetCode.collectAsStateWithLifecycle()
    val welcomeFallback by vm.pendingWelcomeFallback.collectAsStateWithLifecycle()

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

    var showFabMenu by remember { mutableStateOf(false) }
    var showAddStudent by remember { mutableStateOf(false) }
    var showAddTeacher by remember { mutableStateOf(false) }
    var showAddStaff by remember { mutableStateOf(false) }
    var showAddPrincipal by remember { mutableStateOf(false) }
    var showCollectFee by remember { mutableStateOf(false) }
    var showHolidayDialog by remember { mutableStateOf(false) }
    var showNoticeDialog by remember { mutableStateOf(false) }
    var showTimetableDialog by remember { mutableStateOf(false) }
    var showSubjectDialog by remember { mutableStateOf(false) }
    var lastGeneratedPayment by remember { mutableStateOf<FeePayment?>(null) }

    val activeStudents = remember(students) { students.filter { it.status == "active" } }
    val activeTeachers = remember(teachers) { teachers.filter { it.status == "active" } }
    val activeStaff = remember(staff) { staff.filter { it.status == "active" } }

    Scaffold(
        containerColor = AppBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            Box {
                FloatingActionButton(
                    onClick = { showFabMenu = true },
                    containerColor = LimeAccent,
                    contentColor = NavyPrimary,
                    modifier = Modifier.testTag("admin_global_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Quick Actions")
                }
                DropdownMenu(expanded = showFabMenu, onDismissRequest = { showFabMenu = false }) {
                    DropdownMenuItem(text = { Text("Admit Student (2-Step)") }, onClick = { showFabMenu = false; showAddStudent = true })
                    DropdownMenuItem(text = { Text("Collect Fee Payment") }, onClick = { showFabMenu = false; showCollectFee = true })
                    DropdownMenuItem(text = { Text("Add Teacher") }, onClick = { showFabMenu = false; showAddTeacher = true })
                    DropdownMenuItem(text = { Text("Add Non-Teaching Staff") }, onClick = { showFabMenu = false; showAddStaff = true })
                    if (isDirector) {
                        DropdownMenuItem(text = { Text("Add Principal (Director Only)") }, onClick = { showFabMenu = false; showAddPrincipal = true })
                    }
                    DropdownMenuItem(text = { Text("Declare Holiday") }, onClick = { showFabMenu = false; showHolidayDialog = true })
                    DropdownMenuItem(text = { Text("Post In-App Notice") }, onClick = { showFabMenu = false; showNoticeDialog = true })
                    DropdownMenuItem(text = { Text("Add Timetable Slot") }, onClick = { showFabMenu = false; showTimetableDialog = true })
                    DropdownMenuItem(text = { Text("Add Subject") }, onClick = { showFabMenu = false; showSubjectDialog = true })
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = CardSurface,
                modifier = Modifier.navigationBarsPadding()
            ) {
                val navItems = buildList {
                    add(Triple(0, "Overview", Icons.Default.Home))
                    add(Triple(1, "Attendance", Icons.Default.EventAvailable))
                    add(Triple(2, "Fees", Icons.Default.AccountBalanceWallet))
                    add(Triple(3, "Directory", Icons.Default.Groups))
                    if (isDirector) {
                        add(Triple(4, "Settings", Icons.Default.Settings))
                    }
                }
                navItems.forEach { (idx, label, icon) ->
                    NavigationBarItem(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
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
            // Dynamic Branded Top Header + Universal Student 360° Search Bar
            Surface(color = NavyPrimary) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        InitialsAvatar(settings.schoolName, size = 40.dp)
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
                                text = "${vm.role.label} Portal • ${settings.session} • ${vm.userEmail}",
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
                        students = students,
                        onSelectStudent = { stu ->
                            searchQuery = ""
                            vm.clearResetCode()
                            inspectedStudent = stu
                        }
                    )
                }
            }

            when (selectedTab) {
                0 -> AdminOverviewTab(
                    isDirector = isDirector,
                    settings = settings,
                    activeStudents = activeStudents.size,
                    activeTeachers = activeTeachers.size,
                    activeStaff = activeStaff.size,
                    ledgers = feeLedgers,
                    payments = feePayments,
                    pendingLeavesCount = leaves.count { it.status == "Pending" },
                    helpRequests = helpRequests,
                    feedbackList = feedbackList,
                    onAdmitStudent = { showAddStudent = true },
                    onCollectFee = { showCollectFee = true },
                    onGoAttendance = { selectedTab = 1 },
                    onPostNotice = { showNoticeDialog = true },
                    onDeclareHoliday = { showHolidayDialog = true },
                    onResolveHelp = { vm.resolveHelpRequest(it) },
                    onExportJson = {
                        val res = BackupExporter.exportSchoolBackupJson(context, settings, students, teachers, staff, feePayments)
                        vm.notifyUser(if (res.isSuccess) "Backup JSON ready to share/save!" else "Backup export failed")
                    },
                    onExportCsv = {
                        val res = BackupExporter.exportStudentsCsv(context, students)
                        vm.notifyUser(if (res.isSuccess) "Students CSV exported!" else "CSV export failed")
                    }
                )
                1 -> AdminAttendanceTab(
                    teachers = activeTeachers,
                    staff = activeStaff,
                    attendance = attendance,
                    holidays = holidays,
                    leaves = leaves,
                    onSaveAttendance = { vm.saveAttendanceBatch(it) },
                    onOpenHolidayDialog = { showHolidayDialog = true },
                    onReviewLeave = { id, approved, remark -> vm.reviewLeave(id, approved, remark) }
                )
                2 -> AdminFeesTab(
                    settings = settings,
                    ledgers = feeLedgers,
                    payments = feePayments,
                    onCollectFee = { showCollectFee = true }
                )
                3 -> AdminDirectoryAndAcademicsTab(
                    isDirector = isDirector,
                    directors = directors,
                    principals = principals,
                    teachers = teachers,
                    staff = staff,
                    students = students,
                    subjects = subjects,
                    timetable = timetable,
                    notices = notices,
                    auditLogs = auditLogs,
                    onInspectStudent = { stu ->
                        vm.clearResetCode()
                        inspectedStudent = stu
                    },
                    onArchiveToggle = { col, id, mail, archived -> vm.archiveOrRestore(col, id, mail, archived) },
                    onAddSubject = { showSubjectDialog = true },
                    onArchiveSubject = { vm.archiveSubject(it) },
                    onAddTimetable = { showTimetableDialog = true },
                    onPostNotice = { showNoticeDialog = true }
                )
                4 -> if (isDirector) {
                    DirectorSettingsTab(
                        settings = settings,
                        bridgeSecrets = bridgeSecrets,
                        bridgeStatus = bridgeStatus,
                        onSaveSettings = { vm.saveSchoolSettings(it) },
                        onAddCoDirector = { email, name, phone -> vm.addCoDirector(email, name, phone) },
                        onRemoveCoDirector = { vm.removeCoDirector(it) },
                        onTransferPrimary = { vm.transferPrimaryDirector(it) },
                        onSaveBridgeSecrets = { vm.saveBridgeSecrets(it) },
                        onRefreshBridge = { url, key -> vm.refreshBridgeStatus(url, key) },
                        onRequestPairCode = { url, key, phone -> vm.requestBridgePairingCode(url, key, phone) },
                        onDisconnectBridge = { url, key -> vm.disconnectBridge(url, key) }
                    )
                }
            }
        }
    }

    // Student 360° Sheet
    val stu = inspectedStudent
    if (stu != null) {
        Student360ProfileSheet(
            student = stu,
            viewerRole = vm.role,
            settings = settings,
            rankSummary = vm.computeRank(stu),
            attendanceRecords = attendance,
            holidays = holidays,
            testResults = vm.testResults.collectAsStateWithLifecycle().value,
            ledger = feeLedgers.firstOrNull { it.studentId == stu.id },
            payments = feePayments,
            generatedResetCode = generatedResetCode?.takeIf { it.first == stu.fullName }?.second,
            onGenerateResetCode = { vm.generateResetCodeForStudent(stu) },
            onRevealAadhaarLogged = { vm.logAadhaarReveal(stu) },
            onArchiveToggle = { arch ->
                vm.archiveOrRestore("students", stu.id, stu.email, arch)
                inspectedStudent = stu.copy(status = if (arch) "archived" else "active")
            },
            onDismiss = { inspectedStudent = null }
        )
    }

    if (showAddStudent) {
        TwoStepAddStudentDialog(
            classes = settings.classes,
            existingStudents = students,
            onAdmit = { newStu, installments ->
                vm.admitStudent(newStu, installments) { showAddStudent = false }
            },
            onDismiss = { showAddStudent = false }
        )
    }

    if (showAddTeacher) {
        AddTeacherDialog(
            classes = settings.classes,
            onAdd = { tch -> vm.addTeacher(tch) { showAddTeacher = false } },
            onDismiss = { showAddTeacher = false }
        )
    }

    if (showAddStaff) {
        AddStaffDialog(
            onAdd = { st -> vm.addStaff(st) { showAddStaff = false } },
            onDismiss = { showAddStaff = false }
        )
    }

    if (showAddPrincipal && isDirector) {
        AddPrincipalDialog(
            onAdd = { pr -> vm.addPrincipal(pr) { showAddPrincipal = false } },
            onDismiss = { showAddPrincipal = false }
        )
    }

    if (showCollectFee) {
        CollectFeeDialog(
            students = students,
            ledgers = feeLedgers,
            teachers = teachers,
            viewerRole = vm.role,
            viewerEmail = vm.userEmail,
            onCollect = { student, ledger, amt, type, method, dateIso, recName, recEmail, note ->
                vm.collectFeePayment(student, ledger, amt, type, method, dateIso, recName, recEmail, note) { payment ->
                    showCollectFee = false
                    lastGeneratedPayment = payment
                }
            },
            onDismiss = { showCollectFee = false }
        )
    }

    val receiptReady = lastGeneratedPayment
    if (receiptReady != null) {
        AlertDialog(
            onDismissRequest = { lastGeneratedPayment = null },
            title = { Text("Fee Receipt Ready", color = NavyPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text("Receipt ${receiptReady.receiptNo} for ₹${receiptReady.amount.toInt()} (Received By: ${receiptReady.receivedByName}) is saved offline. Open or download the PDF now?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        PdfReceiptGenerator.generateAndOpenReceipt(context, receiptReady, settings)
                        lastGeneratedPayment = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)
                ) { Text("Download / Open PDF", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { lastGeneratedPayment = null }) { Text("Done") }
            }
        )
    }

    if (showHolidayDialog) {
        DeclareHolidayDialog(
            onDeclare = { t, s, e, d -> vm.declareHoliday(t, s, e, d); showHolidayDialog = false },
            onDismiss = { showHolidayDialog = false }
        )
    }

    if (showNoticeDialog) {
        PostNoticeDialog(
            classes = settings.classes,
            authorName = vm.role.label,
            onPost = { t, b, c, tc, an, d -> vm.postNotice(t, b, c, tc, an, d); showNoticeDialog = false },
            onDismiss = { showNoticeDialog = false }
        )
    }

    if (showTimetableDialog) {
        AddTimetableSlotDialog(
            classes = settings.classes,
            teachers = teachers,
            onAdd = { slot -> vm.addTimetableSlot(slot); showTimetableDialog = false },
            onDismiss = { showTimetableDialog = false }
        )
    }

    if (showSubjectDialog) {
        AddSubjectDialog(
            classes = settings.classes,
            onAdd = { cls, nm, cd -> vm.addSubject(cls, nm, cd); showSubjectDialog = false },
            onDismiss = { showSubjectDialog = false }
        )
    }

    val welcome = welcomeFallback
    if (welcome != null) {
        WhatsAppWelcomeFallbackDialog(
            phone = welcome.first,
            message = welcome.second,
            onDismiss = { vm.clearWelcomeFallback() }
        )
    }
}

@Composable
private fun AdminOverviewTab(
    isDirector: Boolean,
    settings: SchoolSettings,
    activeStudents: Int,
    activeTeachers: Int,
    activeStaff: Int,
    ledgers: List<com.example.data.model.FeeLedger>,
    payments: List<FeePayment>,
    pendingLeavesCount: Int,
    helpRequests: List<com.example.data.model.HelpRequestItem>,
    feedbackList: List<com.example.data.model.FeedbackItem>,
    onAdmitStudent: () -> Unit,
    onCollectFee: () -> Unit,
    onGoAttendance: () -> Unit,
    onPostNotice: () -> Unit,
    onDeclareHoliday: () -> Unit,
    onResolveHelp: (String) -> Unit,
    onExportJson: () -> Unit,
    onExportCsv: () -> Unit
) {
    val totalCollected = remember(payments) { payments.sumOf { it.amount } }
    val totalPending = remember(ledgers) { ledgers.sumOf { (it.totalFee - it.paidAmount).coerceAtLeast(0.0) } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            NavyHeroCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Campus Command Center", style = MaterialTheme.typography.titleLarge, color = Color.White)
                            Text(settings.tagline, style = MaterialTheme.typography.labelSmall, color = LimeAccent)
                        }
                        StatusPillBadge(
                            text = if (isDirector) "FULL ACCESS" else "PRINCIPAL SCOPE",
                            fgColor = NavyPrimary,
                            bgColor = LimeAccent
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HeroMetricBox("Students", activeStudents.toString(), Modifier.weight(1f))
                        HeroMetricBox("Teachers", activeTeachers.toString(), Modifier.weight(1f))
                        HeroMetricBox("Staff", activeStaff.toString(), Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HeroMetricBox("Fee Collected", "₹ ${totalCollected.toInt()}", Modifier.weight(1f))
                        HeroMetricBox("Pending Dues", "₹ ${totalPending.toInt()}", Modifier.weight(1f))
                    }
                }
            }
        }

        item {
            Text("Quick Actions", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PastelShortcutTile("Admit", Icons.Default.PersonAdd, PastelBlueBg, PastelBlueFg, modifier = Modifier.weight(1f), onClick = onAdmitStudent)
                PastelShortcutTile("Collect Fee", Icons.Default.AccountBalanceWallet, PastelTealBg, PastelTealFg, modifier = Modifier.weight(1f), onClick = onCollectFee)
                PastelShortcutTile(
                    "Leaves",
                    Icons.AutoMirrored.Filled.EventNote,
                    PastelAmberBg,
                    PastelAmberFg,
                    badgeText = if (pendingLeavesCount > 0) pendingLeavesCount.toString() else null,
                    modifier = Modifier.weight(1f),
                    onClick = onGoAttendance
                )
                PastelShortcutTile("Notice", Icons.Default.Campaign, PastelIndigoBg, PastelIndigoFg, modifier = Modifier.weight(1f), onClick = onPostNotice)
                PastelShortcutTile("Holiday", Icons.Default.BeachAccess, PastelRoseBg, PastelRoseFg, modifier = Modifier.weight(1f), onClick = onDeclareHoliday)
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, SoftBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Backup & Export Data", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                    Text("Export full school data as JSON or Students roster as CSV.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onExportJson, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.UploadFile, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Backup JSON")
                        }
                        OutlinedButton(onClick = onExportCsv, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Download, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Students CSV")
                        }
                    }
                }
            }
        }

        val openHelps = helpRequests.filter { it.status == "Open" }
        if (openHelps.isNotEmpty()) {
            item {
                Text("Login Help & Unlock Requests (${openHelps.size})", style = MaterialTheme.typography.titleMedium, color = StatusBadFg)
            }
            items(openHelps, key = { it.id }) { req ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    border = BorderStroke(1.dp, StatusBadBg)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(req.requesterEmail, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text("Phone: ${req.phone.ifBlank { "-" }}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Text(req.message, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                        }
                        Button(
                            onClick = { onResolveHelp(req.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)
                        ) { Text("Resolve", fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }

        if (feedbackList.isNotEmpty()) {
            item { Text("Recent Student/Parent Feedback", style = MaterialTheme.typography.titleMedium, color = NavyPrimary) }
            items(feedbackList.take(5), key = { it.id }) { fb ->
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("${fb.senderName} (${fb.category})", fontWeight = FontWeight.Bold, color = NavyPrimary)
                        Text(fb.message, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroMetricBox(label: String, value: String, modifier: Modifier) {
    Box(
        modifier = modifier
            .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
            .padding(10.dp)
    ) {
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.72f))
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = LimeAccent)
        }
    }
}

@Composable
private fun AdminAttendanceTab(
    teachers: List<com.example.data.model.TeacherProfile>,
    staff: List<com.example.data.model.StaffProfile>,
    attendance: List<AttendanceRecord>,
    holidays: List<com.example.data.model.HolidayItem>,
    leaves: List<com.example.data.model.LeaveRequest>,
    onSaveAttendance: (List<AttendanceRecord>) -> Unit,
    onOpenHolidayDialog: () -> Unit,
    onReviewLeave: (String, Boolean, String) -> Unit
) {
    var section by remember { mutableIntStateOf(0) }
    val todayIso = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    var dateIso by remember { mutableStateOf(todayIso) }
    val draftStatus = remember { mutableStateMapOf<String, String>() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = section == 0, onClick = { section = 0 }, label = { Text("Teacher & Staff Attendance") })
                FilterChip(selected = section == 1, onClick = { section = 1 }, label = { Text("Leave Approvals (${leaves.count { it.status == "Pending" }})") })
                FilterChip(selected = section == 2, onClick = { section = 2 }, label = { Text("Holidays (${holidays.size})") })
            }
        }

        if (section == 0) {
            item {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = dateIso, onValueChange = { dateIso = it }, label = { Text("Date (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = {
                                teachers.forEach { draftStatus["tch_${it.id}"] = "P" }
                                staff.forEach { draftStatus["stf_${it.id}"] = "P" }
                            }, modifier = Modifier.weight(1f)) { Text("Mark All Present") }
                            Button(
                                onClick = {
                                    val nowTime = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
                                    val records = mutableListOf<AttendanceRecord>()
                                    teachers.forEach { t ->
                                        val st = draftStatus["tch_${t.id}"] ?: attendance.firstOrNull { it.personId == t.id && it.dateIso == dateIso }?.status ?: "P"
                                        records += AttendanceRecord(
                                            personId = t.id, personEmail = t.email, personName = t.fullName,
                                            personType = "teacher", className = t.classTeacherOf, dateIso = dateIso,
                                            status = st, checkInTime = nowTime
                                        )
                                    }
                                    staff.forEach { s ->
                                        val st = draftStatus["stf_${s.id}"] ?: attendance.firstOrNull { it.personId == s.id && it.dateIso == dateIso }?.status ?: "P"
                                        records += AttendanceRecord(
                                            personId = s.id, personEmail = s.staffId, personName = s.fullName,
                                            personType = "staff", className = s.staffRole, dateIso = dateIso,
                                            status = st, checkInTime = nowTime
                                        )
                                    }
                                    onSaveAttendance(records)
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)
                            ) { Text("Save Attendance", fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }
            items(teachers, key = { "tch_${it.id}" }) { t ->
                val cur = draftStatus["tch_${t.id}"] ?: attendance.firstOrNull { it.personId == t.id && it.dateIso == dateIso }?.status ?: "P"
                AttendanceMarkRow(name = "${t.fullName} (Teacher)", sub = t.assignedClasses.joinToString(", "), currentStatus = cur) {
                    draftStatus["tch_${t.id}"] = it
                }
            }
            items(staff, key = { "stf_${it.id}" }) { s ->
                val cur = draftStatus["stf_${s.id}"] ?: attendance.firstOrNull { it.personId == s.id && it.dateIso == dateIso }?.status ?: "P"
                AttendanceMarkRow(name = "${s.fullName} (${s.staffRole})", sub = s.staffId, currentStatus = cur) {
                    draftStatus["stf_${s.id}"] = it
                }
            }
        } else if (section == 1) {
            items(leaves, key = { it.id }) { lv ->
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${lv.applicantName} (${lv.applicantRole})", fontWeight = FontWeight.Bold, color = TextPrimary)
                            StatusPillBadge(
                                text = lv.status,
                                fgColor = when (lv.status) { "Approved" -> StatusGoodFg; "Rejected" -> StatusBadFg; else -> StatusWarnFg },
                                bgColor = when (lv.status) { "Approved" -> StatusGoodBg; "Rejected" -> StatusBadBg; else -> StatusWarnBg }
                            )
                        }
                        Text("${lv.leaveType} • ${lv.startDateIso} to ${lv.endDateIso} (${lv.daysCount}d)", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text(lv.reason, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        if (lv.status == "Pending") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onReviewLeave(lv.id, true, "Approved by Admin") },
                                    colors = ButtonDefaults.buttonColors(containerColor = StatusGoodBg, contentColor = StatusGoodFg),
                                    modifier = Modifier.weight(1f)
                                ) { Text("Approve", fontWeight = FontWeight.Bold) }
                                OutlinedButton(
                                    onClick = { onReviewLeave(lv.id, false, "Declined by Admin") },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusBadFg),
                                    modifier = Modifier.weight(1f)
                                ) { Text("Reject", fontWeight = FontWeight.Bold) }
                            }
                        }
                    }
                }
            }
        } else {
            item {
                Button(
                    onClick = onOpenHolidayDialog,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)
                ) { Text("+ Declare Holiday (Calendar + Notice)", fontWeight = FontWeight.Bold) }
            }
            items(holidays, key = { it.id }) { h ->
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(h.title, fontWeight = FontWeight.Bold, color = NavyPrimary)
                        Text("${h.startDateIso} to ${h.endDateIso}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        if (h.description.isNotBlank()) Text(h.description, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
fun AttendanceMarkRow(name: String, sub: String, currentStatus: String, onSelect: (String) -> Unit) {
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(name, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text(sub, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("P" to "Present", "A" to "Absent", "L" to "Late", "LV" to "Leave").forEach { (code, label) ->
                    FilterChip(
                        selected = currentStatus == code,
                        onClick = { onSelect(code) },
                        label = { Text(label) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminFeesTab(
    settings: SchoolSettings,
    ledgers: List<com.example.data.model.FeeLedger>,
    payments: List<FeePayment>,
    onCollectFee: () -> Unit
) {
    val context = LocalContext.current
    var showOnlyDue by remember { mutableStateOf(false) }
    val shownLedgers = remember(ledgers, showOnlyDue) {
        if (showOnlyDue) ledgers.filter { (it.totalFee - it.paidAmount) > 0.0 } else ledgers
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NavyHeroCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("School Fee Management", style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HeroMetricBox("Total Billed", "₹ ${ledgers.sumOf { it.totalFee }.toInt()}", Modifier.weight(1f))
                        HeroMetricBox("Collected", "₹ ${payments.sumOf { it.amount }.toInt()}", Modifier.weight(1f))
                    }
                    Button(
                        onClick = onCollectFee,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text("+ Collect Fee & Issue Receipt PDF", fontWeight = FontWeight.ExtraBold) }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !showOnlyDue, onClick = { showOnlyDue = false }, label = { Text("All Ledgers (${ledgers.size})") })
                FilterChip(selected = showOnlyDue, onClick = { showOnlyDue = true }, label = { Text("Dues Pending") })
            }
        }

        items(shownLedgers, key = { it.id }) { lg ->
            val due = (lg.totalFee - lg.paidAmount).coerceAtLeast(0.0)
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(lg.studentName, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text("${lg.className} • ${lg.admissionNo}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text("Paid: ₹${lg.paidAmount.toInt()} / ₹${lg.totalFee.toInt()}", style = MaterialTheme.typography.bodySmall, color = NavyPrimary)
                    }
                    StatusPillBadge(
                        text = if (due > 0) "Due ₹${due.toInt()}" else "Cleared",
                        fgColor = if (due > 0) StatusBadFg else StatusGoodFg,
                        bgColor = if (due > 0) StatusBadBg else StatusGoodBg
                    )
                }
            }
        }

        item { Text("Recent Receipts (Offline Vector PDF)", style = MaterialTheme.typography.titleMedium, color = NavyPrimary) }
        items(payments.take(20), key = { it.id }) { pay ->
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${pay.studentName} • ₹${pay.amount.toInt()}", fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text("${pay.receiptNo} • ${pay.dateIso} • ${pay.paymentMethod}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text("Received By: ${pay.receivedByName}", style = MaterialTheme.typography.labelSmall, color = NavyPrimary, fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(onClick = { PdfReceiptGenerator.generateAndOpenReceipt(context, pay, settings) }) {
                        Icon(Icons.Default.Download, contentDescription = "PDF")
                        Spacer(Modifier.width(4.dp))
                        Text("PDF")
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminDirectoryAndAcademicsTab(
    isDirector: Boolean,
    directors: List<com.example.data.model.DirectorProfile>,
    principals: List<com.example.data.model.PrincipalProfile>,
    teachers: List<com.example.data.model.TeacherProfile>,
    staff: List<com.example.data.model.StaffProfile>,
    students: List<StudentProfile>,
    subjects: List<com.example.data.model.SubjectItem>,
    timetable: List<com.example.data.model.TimetableSlot>,
    notices: List<com.example.data.model.NoticeItem>,
    auditLogs: List<com.example.data.model.AuditLogItem>,
    onInspectStudent: (StudentProfile) -> Unit,
    onArchiveToggle: (String, String, String?, Boolean) -> Unit,
    onAddSubject: () -> Unit,
    onArchiveSubject: (String) -> Unit,
    onAddTimetable: () -> Unit,
    onPostNotice: () -> Unit
) {
    var subTab by remember { mutableStateOf("Students") }
    val tabs = buildList {
        add("Students")
        add("Teachers")
        add("Staff")
        if (isDirector) {
            add("Principals")
            add("Directors")
        }
        add("Archived")
        add("Subjects")
        add("Timetable")
        add("Notices")
        if (isDirector) add("Audit Logs")
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                tabs.forEach { t -> FilterChip(selected = subTab == t, onClick = { subTab = t }, label = { Text(t) }) }
            }
        }

        when (subTab) {
            "Students" -> items(students.filter { it.status == "active" }, key = { it.id }) { s ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onInspectStudent(s) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    border = BorderStroke(1.dp, SoftBorder)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        InitialsAvatar(s.fullName, size = 40.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.fullName, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text("${s.className} • Roll ${s.rollNo} • ${s.admissionNo}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                        StatusPillBadge("360°", NavyPrimary, LimeSoft)
                    }
                }
            }
            "Teachers" -> items(teachers.filter { it.status == "active" }, key = { it.id }) { t ->
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(t.fullName, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text("${t.empId} • ${t.email}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Text("Classes: ${t.assignedClasses.joinToString(", ")}", style = MaterialTheme.typography.labelSmall, color = NavyPrimary)
                        }
                        IconButton(onClick = { onArchiveToggle("teachers", t.id, t.email, true) }) {
                            Icon(Icons.Default.Archive, contentDescription = "Archive Teacher", tint = StatusBadFg)
                        }
                    }
                }
            }
            "Staff" -> items(staff.filter { it.status == "active" }, key = { it.id }) { st ->
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${st.fullName} (${st.staffRole})", fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text("${st.staffId} • ${st.phone1}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                        IconButton(onClick = { onArchiveToggle("staff", st.id, null, true) }) {
                            Icon(Icons.Default.Archive, contentDescription = "Archive Staff", tint = StatusBadFg)
                        }
                    }
                }
            }
            "Principals" -> if (isDirector) items(principals, key = { it.id }) { p ->
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(p.fullName, fontWeight = FontWeight.Bold, color = NavyPrimary)
                            Text("${p.email} • ${p.phone1}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                        StatusPillBadge(p.status.uppercase(), StatusGoodFg, StatusGoodBg)
                    }
                }
            }
            "Directors" -> if (isDirector) items(directors, key = { it.id }) { d ->
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = NavyPrimary)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(d.fullName, fontWeight = FontWeight.Bold, color = NavyPrimary)
                            Text("${d.email} • ${d.title}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                    }
                }
            }
            "Archived" -> {
                items(students.filter { it.status == "archived" }, key = { "as_${it.id}" }) { s ->
                    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f).clickable { onInspectStudent(s) }) {
                                Text("${s.fullName} (Student)", fontWeight = FontWeight.Bold)
                                Text("${s.className} • ${s.admissionNo} (Records preserved)", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            }
                            IconButton(onClick = { onArchiveToggle("students", s.id, s.email, false) }) {
                                Icon(Icons.Default.Restore, contentDescription = "Restore", tint = StatusGoodFg)
                            }
                        }
                    }
                }
                items(teachers.filter { it.status == "archived" }, key = { "at_${it.id}" }) { t ->
                    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${t.fullName} (Teacher)", fontWeight = FontWeight.Bold)
                                Text(t.email, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            }
                            IconButton(onClick = { onArchiveToggle("teachers", t.id, t.email, false) }) {
                                Icon(Icons.Default.Restore, contentDescription = "Restore", tint = StatusGoodFg)
                            }
                        }
                    }
                }
            }
            "Subjects" -> {
                item {
                    Button(onClick = onAddSubject, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)) {
                        Icon(Icons.Default.MenuBook, contentDescription = null); Spacer(Modifier.width(6.dp))
                        Text("Add Subject to Class", fontWeight = FontWeight.Bold)
                    }
                }
                items(subjects.filter { !it.archived }, key = { it.id }) { sub ->
                    Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${sub.name} ${if (sub.code.isNotBlank()) "(${sub.code})" else ""}", fontWeight = FontWeight.Bold)
                                Text(sub.className, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            }
                            TextButton(onClick = { onArchiveSubject(sub.id) }) { Text("Archive", color = StatusBadFg) }
                        }
                    }
                }
            }
            "Timetable" -> {
                item {
                    Button(onClick = onAddTimetable, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)) {
                        Icon(Icons.Default.Schedule, contentDescription = null); Spacer(Modifier.width(6.dp))
                        Text("Add Timetable Slot", fontWeight = FontWeight.Bold)
                    }
                }
                items(timetable, key = { it.id }) { slot ->
                    Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("${slot.className} • ${slot.dayOfWeek} (${slot.startTime} - ${slot.endTime})", fontWeight = FontWeight.Bold, color = NavyPrimary)
                            Text("${slot.subjectName} • ${slot.teacherName} • ${slot.room}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
            }
            "Notices" -> {
                item {
                    Button(onClick = onPostNotice, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)) {
                        Icon(Icons.Default.Campaign, contentDescription = null); Spacer(Modifier.width(6.dp))
                        Text("Post In-App Notice", fontWeight = FontWeight.Bold)
                    }
                }
                items(notices, key = { it.id }) { n ->
                    Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("${n.title} [${n.category}]", fontWeight = FontWeight.Bold, color = NavyPrimary)
                            Text("${n.targetClass} • ${n.dateIso}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Text(n.body, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            "Audit Logs" -> if (isDirector) items(auditLogs, key = { it.id }) { log ->
                Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(log.action, fontWeight = FontWeight.Bold, color = StatusBadFg)
                        Text("${log.actorEmail} • ${log.details}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun DirectorSettingsTab(
    settings: SchoolSettings,
    bridgeSecrets: com.example.data.model.BridgeSecrets,
    bridgeStatus: com.example.data.network.BridgeStatusResult,
    onSaveSettings: (SchoolSettings) -> Unit,
    onAddCoDirector: (email: String, name: String, phone: String) -> Unit,
    onRemoveCoDirector: (email: String) -> Unit,
    onTransferPrimary: (email: String) -> Unit,
    onSaveBridgeSecrets: (com.example.data.model.BridgeSecrets) -> Unit,
    onRefreshBridge: (url: String, key: String) -> Unit,
    onRequestPairCode: (url: String, key: String, phone: String) -> Unit,
    onDisconnectBridge: (url: String, key: String) -> Unit
) {
    var schoolName by remember(settings) { mutableStateOf(settings.schoolName) }
    var tagline by remember(settings) { mutableStateOf(settings.tagline) }
    var address by remember(settings) { mutableStateOf(settings.address) }
    var city by remember(settings) { mutableStateOf(settings.city) }
    var officialEmail by remember(settings) { mutableStateOf(settings.officialEmail) }
    var helpEmail by remember(settings) { mutableStateOf(settings.helpEmail) }
    var gstin by remember(settings) { mutableStateOf(settings.gstin) }
    var taxEnabled by remember(settings) { mutableStateOf(settings.taxEnabled) }
    var taxPercentStr by remember(settings) { mutableStateOf(settings.taxPercent.toString()) }
    var session by remember(settings) { mutableStateOf(settings.session) }
    var classesCsv by remember(settings) { mutableStateOf(settings.classes.joinToString(", ")) }
    var thought by remember(settings) { mutableStateOf(settings.thoughtOfDay) }
    var thoughtAuthor by remember(settings) { mutableStateOf(settings.thoughtAuthor) }
    var reqPwd by remember(settings) { mutableStateOf(settings.requireSchoolPassword) }
    var reqOtp by remember(settings) { mutableStateOf(settings.requireWhatsAppOtp) }

    var coEmail by remember { mutableStateOf("") }
    var coName by remember { mutableStateOf("") }
    var coPhone by remember { mutableStateOf("") }
    var transferEmail by remember { mutableStateOf("") }

    var bridgeUrl by remember(bridgeSecrets) { mutableStateOf(bridgeSecrets.whatsappBridgeUrl) }
    var bridgeKey by remember(bridgeSecrets) { mutableStateOf(bridgeSecrets.whatsappBridgeApiKey) }
    var pairPhone by remember { mutableStateOf("") }
    var sendOtpToggle by remember(bridgeSecrets) { mutableStateOf(bridgeSecrets.sendOtpOnLogin) }
    var sendWelcomeToggle by remember(bridgeSecrets) { mutableStateOf(bridgeSecrets.sendWelcomeOnAdmission) }
    var welcomeTemplate by remember(bridgeSecrets) { mutableStateOf(bridgeSecrets.admissionMessageTemplate) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Live School Branding & Receipt Header (Director Only)", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                    Text("Updating School Name immediately renames Splash, Login, Dashboards, PDF Receipts & Welcome messages.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    OutlinedTextField(value = schoolName, onValueChange = { schoolName = it }, label = { Text("School Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = tagline, onValueChange = { tagline = it }, label = { Text("Tagline") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = session, onValueChange = { session = it }, label = { Text("Academic Session (e.g. 2026-27)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("School Address") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City / Jurisdiction") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = officialEmail, onValueChange = { officialEmail = it }, label = { Text("Official Fee Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = helpEmail, onValueChange = { helpEmail = it }, label = { Text("Help / Password Unlock Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = gstin, onValueChange = { gstin = it }, label = { Text("GSTIN (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Include Tax % (SGST+CGST) on PDF Receipts")
                        Switch(checked = taxEnabled, onCheckedChange = { taxEnabled = it })
                    }
                    if (taxEnabled) {
                        OutlinedTextField(value = taxPercentStr, onValueChange = { taxPercentStr = it }, label = { Text("Tax Percent (e.g. 18)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    }
                    OutlinedTextField(value = classesCsv, onValueChange = { classesCsv = it }, label = { Text("Classes List (comma separated)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = thought, onValueChange = { thought = it }, label = { Text("Thought of the Day") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = thoughtAuthor, onValueChange = { thoughtAuthor = it }, label = { Text("Thought Author") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Require Student School Password Gate")
                        Switch(checked = reqPwd, onCheckedChange = { reqPwd = it })
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Require 4-Digit WhatsApp Login OTP")
                        Switch(checked = reqOtp, onCheckedChange = { reqOtp = it })
                    }
                    Button(
                        onClick = {
                            onSaveSettings(
                                settings.copy(
                                    schoolName = schoolName.trim(),
                                    tagline = tagline.trim(),
                                    session = session.trim(),
                                    address = address.trim(),
                                    city = city.trim(),
                                    officialEmail = officialEmail.trim(),
                                    helpEmail = helpEmail.trim(),
                                    gstin = gstin.trim(),
                                    taxEnabled = taxEnabled,
                                    taxPercent = taxPercentStr.toDoubleOrNull() ?: 18.0,
                                    classes = classesCsv.split(",").map { it.trim() }.filter { it.isNotBlank() },
                                    thoughtOfDay = thought.trim(),
                                    thoughtAuthor = thoughtAuthor.trim(),
                                    requireSchoolPassword = reqPwd,
                                    requireWhatsAppOtp = reqOtp
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth().testTag("save_school_settings_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)
                    ) { Text("Save School Branding & Security", fontWeight = FontWeight.Bold) }
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Multi-Director Access Control", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                    Text("Primary Director: ${settings.primaryDirectorEmail}", fontWeight = FontWeight.SemiBold, color = NavyPrimary)
                    settings.coDirectorEmails.forEach { co ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Co-Director: $co", style = MaterialTheme.typography.bodySmall)
                            TextButton(onClick = { onRemoveCoDirector(co) }) { Text("Remove", color = StatusBadFg) }
                        }
                    }
                    OutlinedTextField(value = coName, onValueChange = { coName = it }, label = { Text("Co-Director Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = coEmail, onValueChange = { coEmail = it }, label = { Text("Co-Director Gmail") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = coPhone, onValueChange = { coPhone = it }, label = { Text("Co-Director Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedButton(onClick = {
                        if (coEmail.contains("@") && coName.isNotBlank()) {
                            onAddCoDirector(coEmail, coName, coPhone)
                            coEmail = ""; coName = ""; coPhone = ""
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text("+ Add Co-Director") }

                    OutlinedTextField(value = transferEmail, onValueChange = { transferEmail = it }, label = { Text("Transfer Primary Director Gmail") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    TextButton(onClick = { if (transferEmail.contains("@")) onTransferPrimary(transferEmail) }) {
                        Text("Transfer Primary Director Ownership", color = StatusBadFg)
                    }
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("WhatsApp Bridge (Baileys)", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                        StatusPillBadge(
                            text = if (bridgeStatus.whatsappConnected) "Connected" else if (bridgeStatus.online) "Online • Pair" else "Offline",
                            fgColor = if (bridgeStatus.whatsappConnected) StatusGoodFg else StatusWarnFg,
                            bgColor = if (bridgeStatus.whatsappConnected) StatusGoodBg else StatusWarnBg
                        )
                    }
                    Text("Strictly restricted to ONLY (1) 4-digit Login OTP and (2) English Admission Welcome message.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    OutlinedTextField(value = bridgeUrl, onValueChange = { bridgeUrl = it }, label = { Text("Bridge Server URL (https://...)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = bridgeKey, onValueChange = { bridgeKey = it }, label = { Text("Bridge API Key (x-api-key)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onRefreshBridge(bridgeUrl, bridgeKey) }, modifier = Modifier.weight(1f)) { Text("Refresh Status") }
                        OutlinedButton(onClick = { onDisconnectBridge(bridgeUrl, bridgeKey) }, modifier = Modifier.weight(1f)) { Text("Disconnect") }
                    }
                    OutlinedTextField(value = pairPhone, onValueChange = { pairPhone = it }, label = { Text("Link Number for 8-Digit Pairing Code") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedButton(onClick = { if (pairPhone.isNotBlank()) onRequestPairCode(bridgeUrl, bridgeKey, pairPhone) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Get 8-Digit WhatsApp Pairing Code")
                    }
                    if (bridgeStatus.pairingCode.isNotBlank()) {
                        Surface(color = LimeSoft, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Text("Pairing Code: ${bridgeStatus.pairingCode}", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = NavyPrimary, modifier = Modifier.padding(12.dp))
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Send 4-Digit Login OTP via WhatsApp")
                        Switch(checked = sendOtpToggle, onCheckedChange = { sendOtpToggle = it })
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Send English Welcome on Admission")
                        Switch(checked = sendWelcomeToggle, onCheckedChange = { sendWelcomeToggle = it })
                    }
                    OutlinedTextField(value = welcomeTemplate, onValueChange = { welcomeTemplate = it }, label = { Text("English Welcome Template") }, minLines = 4, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            onSaveBridgeSecrets(
                                bridgeSecrets.copy(
                                    whatsappBridgeUrl = bridgeUrl,
                                    whatsappBridgeApiKey = bridgeKey,
                                    sendOtpOnLogin = sendOtpToggle,
                                    sendWelcomeOnAdmission = sendWelcomeToggle,
                                    admissionMessageTemplate = welcomeTemplate
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)
                    ) { Text("Save WhatsApp Bridge Config", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}
