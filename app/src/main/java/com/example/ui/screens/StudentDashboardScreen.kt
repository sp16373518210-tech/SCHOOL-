package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BeachAccess
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.HomeworkItem
import com.example.data.model.SchoolSettings
import com.example.data.model.StudentProfile
import com.example.ui.components.AttendanceDonutRing
import com.example.ui.components.HomeworkDonutRing
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.NavyHeroCard
import com.example.ui.components.PastelShortcutTile
import com.example.ui.components.StatusPillBadge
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
import com.example.ui.theme.PastelPurpleBg
import com.example.ui.theme.PastelPurpleFg
import com.example.ui.theme.PastelRoseBg
import com.example.ui.theme.PastelRoseFg
import com.example.ui.theme.PastelTealBg
import com.example.ui.theme.PastelTealFg
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.StatusGoodBg
import com.example.ui.theme.StatusGoodFg
import com.example.ui.theme.StatusWarnBg
import com.example.ui.theme.StatusWarnFg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.SchoolWorkspaceViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun StudentDashboardScreen(
    vm: SchoolWorkspaceViewModel,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val settings by vm.settings.collectAsStateWithLifecycle()
    val ownStudent by vm.ownStudent.collectAsStateWithLifecycle()
    val attendance by vm.attendance.collectAsStateWithLifecycle()
    val holidays by vm.holidays.collectAsStateWithLifecycle()
    val leaves by vm.leaves.collectAsStateWithLifecycle()
    val homeworkList by vm.homeworkList.collectAsStateWithLifecycle()
    val submissions by vm.homeworkSubmissions.collectAsStateWithLifecycle()
    val testResults by vm.testResults.collectAsStateWithLifecycle()
    val ledger by vm.ownFeeLedger.collectAsStateWithLifecycle()
    val payments by vm.feePayments.collectAsStateWithLifecycle()
    val notices by vm.notices.collectAsStateWithLifecycle()
    val timetable by vm.timetable.collectAsStateWithLifecycle()
    val materials by vm.materials.collectAsStateWithLifecycle()
    val doubts by vm.doubts.collectAsStateWithLifecycle()
    val loginActivity by vm.loginActivity.collectAsStateWithLifecycle()
    val aiState by vm.aiState.collectAsStateWithLifecycle()
    val toastMessage by vm.toastMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            snackbarHostState.showSnackbar(toastMessage.orEmpty())
            vm.consumeToast()
        }
    }

    val student = ownStudent ?: StudentProfile(fullName = vm.userEmail.substringBefore("@"), email = vm.userEmail, className = "Class 1")
    var selectedTab by remember { mutableIntStateOf(0) }
    var activeSubScreen by remember { mutableStateOf<String?>(null) }
    var showAiSheet by remember { mutableStateOf(false) }
    var showMathGame by remember { mutableStateOf(false) }

    val classHomework = remember(homeworkList, student.className) {
        homeworkList.filter { it.className == student.className }
    }
    val submittedIds = remember(submissions) { submissions.map { it.homeworkId }.toSet() }
    val pendingHwCount = remember(classHomework, submittedIds) {
        classHomework.count { !submittedIds.contains(it.id) }
    }

    // Sub-screen navigation overlays
    when (activeSubScreen) {
        "Attendance" -> {
            StudentAttendanceSubScreen(
                student = student,
                attendanceRecords = attendance,
                holidays = holidays,
                leaves = leaves,
                onApplyLeave = { vm.applyLeave(it) },
                onBack = { activeSubScreen = null }
            )
            return
        }
        "Fees" -> {
            StudentFeesSubScreen(
                student = student,
                settings = settings,
                ledger = ledger,
                payments = payments,
                onBack = { activeSubScreen = null }
            )
            return
        }
        "Timetable", "Notices", "Holidays", "Doubts", "Change Password", "Login Activity", "Feedback" -> {
            StudentMoreSectionScreen(
                section = activeSubScreen.orEmpty(),
                student = student,
                timetable = timetable,
                notices = notices,
                holidays = holidays,
                doubts = doubts,
                loginActivity = loginActivity,
                onAskDoubt = { sub, q -> vm.askDoubt(student, sub, q) },
                onChangePassword = { pwd, ok -> vm.updateMyStudentPassword(student.id, pwd, ok) },
                onSubmitFeedback = { cat, msg -> vm.submitFeedback(student.fullName, cat, msg) },
                onBack = { activeSubScreen = null }
            )
            return
        }
    }

    Scaffold(
        containerColor = AppBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = CardSurface,
                modifier = Modifier.navigationBarsPadding()
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Dashboard") },
                    label = { Text("Dashboard") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = NavyPrimary, selectedTextColor = NavyPrimary, indicatorColor = LimeSoft)
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = "Material") },
                    label = { Text("Material") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = NavyPrimary, selectedTextColor = NavyPrimary, indicatorColor = LimeSoft)
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = {
                        BadgedBox(badge = {
                            if (pendingHwCount > 0) {
                                Badge { Text(if (pendingHwCount > 9) "9+" else pendingHwCount.toString()) }
                            }
                        }) {
                            Icon(Icons.Default.Assignment, contentDescription = "Homework")
                        }
                    },
                    label = { Text("Homework") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = NavyPrimary, selectedTextColor = NavyPrimary, indicatorColor = LimeSoft)
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Description, contentDescription = "Tests") },
                    label = { Text("Tests") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = NavyPrimary, selectedTextColor = NavyPrimary, indicatorColor = LimeSoft)
                )
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { Icon(Icons.Default.MoreHoriz, contentDescription = "More") },
                    label = { Text("More") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = NavyPrimary, selectedTextColor = NavyPrimary, indicatorColor = LimeSoft)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Dynamic Branded Top Header
            Surface(color = CardSurface) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = settings.schoolName,
                            style = MaterialTheme.typography.titleLarge,
                            color = NavyPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Student Portal • ${student.className} • Roll ${student.rollNo} • ${student.admissionNo}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    InitialsAvatar(student.fullName, size = 40.dp)
                }
            }

            when (selectedTab) {
                0 -> StudentDashboardHomeTab(
                    student = student,
                    settings = settings,
                    attendance = attendance,
                    classHomework = classHomework,
                    submittedIds = submittedIds,
                    timetable = timetable.filter { it.className == student.className },
                    notices = notices.filter { it.targetClass == "All Classes" || it.targetClass == student.className },
                    pendingHwCount = pendingHwCount,
                    onOpenAttendance = { activeSubScreen = "Attendance" },
                    onOpenHomework = { selectedTab = 2 },
                    onOpenTests = { selectedTab = 3 },
                    onOpenMaterial = { selectedTab = 1 },
                    onOpenFees = { activeSubScreen = "Fees" },
                    onOpenDoubts = { activeSubScreen = "Doubts" },
                    onOpenAiHelper = { vm.resetAiState(); showAiSheet = true },
                    onOpenMathGame = { showMathGame = true },
                    onOpenNotices = { activeSubScreen = "Notices" }
                )
                1 -> StudentMaterialTab(
                    student = student,
                    materials = materials.filter { it.className == student.className },
                    onToggleDone = { matId, done -> vm.toggleMaterialDone(matId, student.id, done) },
                    onOpenUrl = { url ->
                        try {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        } catch (_: Exception) {
                            vm.notifyUser("Invalid resource link")
                        }
                    }
                )
                2 -> StudentHomeworkTab(
                    student = student,
                    homeworkList = classHomework,
                    submissions = submissions,
                    onSubmitHomework = { hw, ans -> vm.submitHomework(hw, student, ans) }
                )
                3 -> StudentTestsTab(
                    testResults = testResults,
                    onOpenNotices = { activeSubScreen = "Notices" }
                )
                4 -> StudentMoreMenuTab(
                    student = student,
                    onOpenSection = { activeSubScreen = it },
                    onSignOut = onSignOut
                )
            }
        }
    }

    if (showAiSheet) {
        AiStudyHelperSheet(
            aiState = aiState,
            schoolName = settings.schoolName,
            onAsk = { vm.askAiTutor(it) },
            onDismiss = { showAiSheet = false }
        )
    }

    if (showMathGame) {
        MathSpeedGameDialog(onDismiss = { showMathGame = false })
    }
}

@Composable
private fun StudentDashboardHomeTab(
    student: StudentProfile,
    settings: SchoolSettings,
    attendance: List<com.example.data.model.AttendanceRecord>,
    classHomework: List<HomeworkItem>,
    submittedIds: Set<String>,
    timetable: List<com.example.data.model.TimetableSlot>,
    notices: List<com.example.data.model.NoticeItem>,
    pendingHwCount: Int,
    onOpenAttendance: () -> Unit,
    onOpenHomework: () -> Unit,
    onOpenTests: () -> Unit,
    onOpenMaterial: () -> Unit,
    onOpenFees: () -> Unit,
    onOpenDoubts: () -> Unit,
    onOpenAiHelper: () -> Unit,
    onOpenMathGame: () -> Unit,
    onOpenNotices: () -> Unit
) {
    val todayDay = remember { SimpleDateFormat("EEE", Locale.US).format(Date()) }
    val todaySlots = remember(timetable, todayDay) {
        timetable.filter { it.dayOfWeek.equals(todayDay, true) }.ifEmpty { timetable.take(3) }
    }
    val present = attendance.count { it.status == "P" || it.status == "L" }
    val working = attendance.count { it.status != "H" }.coerceAtLeast(1)
    val attPct = ((present.toFloat() / working.toFloat()) * 100f).roundToInt()
    val doneHw = classHomework.count { submittedIds.contains(it.id) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 6-Tile Pastel Shortcut Grid (matching screenshots)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PastelShortcutTile("Attendance", Icons.Default.EventAvailable, PastelTealBg, PastelTealFg, "$attPct%", Modifier.weight(1f), onOpenAttendance)
                    PastelShortcutTile("Homework", Icons.Default.Assignment, PastelBlueBg, PastelBlueFg, if (pendingHwCount > 0) "$pendingHwCount due" else null, Modifier.weight(1f), onOpenHomework)
                    PastelShortcutTile("Tests", Icons.Default.Quiz, PastelPurpleBg, PastelPurpleFg, null, Modifier.weight(1f), onOpenTests)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PastelShortcutTile("Material", Icons.AutoMirrored.Filled.MenuBook, PastelIndigoBg, PastelIndigoFg, null, Modifier.weight(1f), onOpenMaterial)
                    PastelShortcutTile("Fees", Icons.Default.AccountBalanceWallet, PastelAmberBg, PastelAmberFg, null, Modifier.weight(1f), onOpenFees)
                    PastelShortcutTile("Doubts", Icons.AutoMirrored.Filled.HelpOutline, PastelRoseBg, PastelRoseFg, null, Modifier.weight(1f), onOpenDoubts)
                }
            }
        }

        // Today's Schedule
        item {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Today's Schedule", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                    if (todaySlots.isEmpty()) {
                        Text("No classes scheduled yet. Check Timetable in More.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    } else {
                        todaySlots.take(3).forEach { slot ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(color = PastelBlueBg, shape = RoundedCornerShape(12.dp), modifier = Modifier.size(40.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.Schedule, contentDescription = null, tint = PastelBlueFg, modifier = Modifier.size(20.dp))
                                    }
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(slot.subjectName, fontWeight = FontWeight.Bold, color = TextPrimary)
                                    Text("${slot.teacherName} • ${slot.room}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                }
                                Text("${slot.startTime}", style = MaterialTheme.typography.labelLarge, color = NavyPrimary)
                            }
                        }
                    }
                }
            }
        }

        // Dual Donut Ring Analytics (Attendance + Homework)
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Card(
                    modifier = Modifier.weight(1f).clickable(onClick = onOpenAttendance),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    border = BorderStroke(1.dp, SoftBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Attendance", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                        AttendanceDonutRing(percentage = attPct, size = 94.dp, strokeWidth = 10.dp)
                        Text(if (attPct >= 75) "On Track" else "Below 75%", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                }

                Card(
                    modifier = Modifier.weight(1f).clickable(onClick = onOpenHomework),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    border = BorderStroke(1.dp, SoftBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Homework", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                        HomeworkDonutRing(doneCount = doneHw, totalCount = classHomework.size, size = 94.dp)
                        Text("$pendingHwCount pending", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                }
            }
        }

        // AI Study Helper Hero Card (Deep Navy + Lime Ask AI button)
        item {
            NavyHeroCard(cornerRadius = 22.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = LimeAccent.copy(alpha = 0.2f), shape = RoundedCornerShape(14.dp), modifier = Modifier.size(46.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = LimeAccent)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("AI Study Helper", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text("Ask any doubt, get step-by-step clarity", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                    }
                    Button(
                        onClick = onOpenAiHelper,
                        modifier = Modifier.testTag("open_ai_tutor_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text("Ask AI", fontWeight = FontWeight.ExtraBold) }
                }
            }
        }

        // Math Speed Game Card
        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = PastelAmberBg, shape = RoundedCornerShape(14.dp), modifier = Modifier.size(44.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Calculate, contentDescription = null, tint = PastelAmberFg)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Math Speed Game", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                        Text("Sharpen your mental math in 60s", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    OutlinedButton(onClick = onOpenMathGame) { Text("Play", fontWeight = FontWeight.Bold) }
                }
            }
        }

        // Latest Notice + Thought of the Day
        if (notices.isNotEmpty()) {
            val latest = notices.first()
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenNotices),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    border = BorderStroke(1.dp, SoftBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Campaign, contentDescription = null, tint = NavyPrimary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Latest Notice", style = MaterialTheme.typography.labelLarge, color = NavyPrimary)
                        }
                        Text(latest.title, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text(latest.body, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = LimeSoft.copy(alpha = 0.6f)), border = BorderStroke(1.dp, LimeAccent.copy(alpha = 0.4f))) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Default.FormatQuote, contentDescription = null, tint = NavyPrimary)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Thought of the Day", style = MaterialTheme.typography.labelLarge, color = NavyPrimary)
                        Text("\"${settings.thoughtOfDay}\"", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        Text("— ${settings.thoughtAuthor}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentMaterialTab(
    student: StudentProfile,
    materials: List<com.example.data.model.StudyMaterial>,
    onToggleDone: (String, Boolean) -> Unit,
    onOpenUrl: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { Text("Study Materials (${student.className})", style = MaterialTheme.typography.titleLarge, color = NavyPrimary) }
        if (materials.isEmpty()) {
            item { Text("No study materials published for ${student.className} yet.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary) }
        } else {
            items(materials, key = { it.id }) { mat ->
                val done = mat.completedByStudents.contains(student.id)
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = done, onCheckedChange = { onToggleDone(mat.id, it) })
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${mat.title} [${mat.materialType}]", fontWeight = FontWeight.Bold, color = NavyPrimary)
                            Text(mat.subjectName, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            if (mat.summary.isNotBlank()) Text(mat.summary, style = MaterialTheme.typography.bodySmall)
                            if (mat.resourceUrl.isNotBlank()) {
                                TextButton(onClick = { onOpenUrl(mat.resourceUrl) }) { Text("Open Link / Resource") }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentHomeworkTab(
    student: StudentProfile,
    homeworkList: List<HomeworkItem>,
    submissions: List<com.example.data.model.HomeworkSubmission>,
    onSubmitHomework: (HomeworkItem, String) -> Unit
) {
    var filterMode by remember { mutableStateOf("Pending") }
    var activeHw by remember { mutableStateOf<HomeworkItem?>(null) }
    val subByHw = remember(submissions) { submissions.associateBy { it.homeworkId } }

    val filtered = remember(homeworkList, subByHw, filterMode) {
        when (filterMode) {
            "Pending" -> homeworkList.filter { !subByHw.containsKey(it.id) }
            "Submitted" -> homeworkList.filter { subByHw.containsKey(it.id) }
            else -> homeworkList
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { Text("Homework (${student.className})", style = MaterialTheme.typography.titleLarge, color = NavyPrimary) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Pending", "Submitted", "All").forEach { f ->
                    FilterChip(selected = filterMode == f, onClick = { filterMode = f }, label = { Text(f) })
                }
            }
        }
        if (filtered.isEmpty()) {
            item { Text("No $filterMode homework items.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary) }
        } else {
            items(filtered, key = { it.id }) { hw ->
                val sub = subByHw[hw.id]
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${hw.subjectName} • ${hw.title}", fontWeight = FontWeight.Bold, color = NavyPrimary)
                            StatusPillBadge(
                                text = sub?.status ?: "Due ${hw.dueDateIso}",
                                fgColor = if (sub != null) StatusGoodFg else StatusWarnFg,
                                bgColor = if (sub != null) StatusGoodBg else StatusWarnBg
                            )
                        }
                        if (hw.instructions.isNotBlank()) Text(hw.instructions, style = MaterialTheme.typography.bodyMedium)
                        if (sub == null) {
                            Button(
                                onClick = { activeHw = hw },
                                colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary),
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Submit Homework", fontWeight = FontWeight.Bold) }
                        } else {
                            Text("Your Answer: ${sub.answerText}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            if (sub.teacherRemark.isNotBlank()) {
                                Text("Teacher Remark: ${sub.teacherRemark}", style = MaterialTheme.typography.labelLarge, color = StatusGoodFg)
                            }
                        }
                    }
                }
            }
        }
    }

    val targetHw = activeHw
    if (targetHw != null) {
        var answer by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { activeHw = null },
            title = { Text("Submit Homework: ${targetHw.title}", color = NavyPrimary, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = answer,
                    onValueChange = { answer = it },
                    label = { Text("Write your answer / notes *") },
                    minLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = { onSubmitHomework(targetHw, answer); activeHw = null },
                    enabled = answer.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)
                ) { Text("Submit", fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { activeHw = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun StudentTestsTab(
    testResults: List<com.example.data.model.TestResult>,
    onOpenNotices: () -> Unit
) {
    val totalObtained = testResults.sumOf { it.marksObtained }
    val totalMax = testResults.sumOf { it.maxMarks }.coerceAtLeast(1.0)
    val overallPct = if (testResults.isEmpty()) 0.0 else ((totalObtained / totalMax) * 1000.0).roundToInt() / 10.0

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NavyHeroCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Tests & Exam Performance", style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text("Overall Score: $overallPct% across ${testResults.size} test(s)", style = MaterialTheme.typography.bodyMedium, color = LimeAccent)
                    OutlinedButton(onClick = onOpenNotices, colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)) {
                        Text("Check Exam Notices")
                    }
                }
            }
        }
        if (testResults.isEmpty()) {
            item { Text("No test marks published yet.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary) }
        } else {
            items(testResults, key = { it.id }) { res ->
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), border = BorderStroke(1.dp, SoftBorder)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${res.subjectName} • ${res.testTitle}", fontWeight = FontWeight.Bold, color = NavyPrimary)
                            StatusPillBadge("${res.percentage}% • ${res.grade}", StatusGoodFg, StatusGoodBg)
                        }
                        Text("Marks: ${res.marksObtained.toInt()} / ${res.maxMarks.toInt()} • ${res.dateIso}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        LinearProgressIndicator(
                            progress = { (res.percentage / 100.0).toFloat().coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(999.dp)),
                            color = if (res.percentage >= 75) StatusGoodFg else LimeAccent,
                            trackColor = SoftBorder
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentMoreMenuTab(
    student: StudentProfile,
    onOpenSection: (String) -> Unit,
    onSignOut: () -> Unit
) {
    val menuItems = listOf(
        Triple("Attendance", "Calendar, percentage & leave requests", Icons.Default.EventAvailable),
        Triple("Fees", "Billing, installments & offline PDF receipts", Icons.Default.AccountBalanceWallet),
        Triple("Timetable", "Full weekly class schedule", Icons.Default.Schedule),
        Triple("Notices", "School & class announcements", Icons.Default.Campaign),
        Triple("Holidays", "Declared school holidays", Icons.Default.BeachAccess),
        Triple("Doubts", "Ask doubts to subject teachers", Icons.AutoMirrored.Filled.HelpOutline),
        Triple("Change Password", "Update your school login password", Icons.Default.Lock),
        Triple("Login Activity", "Recent sign-ins on your account", Icons.Default.Security),
        Triple("Feedback", "Send suggestions to School Admin", Icons.Default.Feedback)
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            NavyHeroCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    InitialsAvatar(student.fullName, size = 48.dp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(student.fullName, style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text("${student.className} • Adm ${student.admissionNo}", style = MaterialTheme.typography.labelSmall, color = LimeAccent)
                    }
                }
            }
        }
        items(menuItems) { (title, desc, icon) ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onOpenSection(title) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, SoftBorder)
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(icon, contentDescription = title, tint = NavyPrimary)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text(desc, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextSecondary)
                }
            }
        }
        item {
            OutlinedButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Sign Out", fontWeight = FontWeight.Bold)
            }
        }
    }
}
