package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AppRole
import com.example.data.model.AttendanceRecord
import com.example.data.model.AuditLogItem
import com.example.data.model.BridgeSecrets
import com.example.data.model.ClassRankSummary
import com.example.data.model.DirectorProfile
import com.example.data.model.DoubtItem
import com.example.data.model.FeeLedger
import com.example.data.model.FeePayment
import com.example.data.model.FeedbackItem
import com.example.data.model.HelpRequestItem
import com.example.data.model.HolidayItem
import com.example.data.model.HomeworkItem
import com.example.data.model.HomeworkSubmission
import com.example.data.model.LeaveRequest
import com.example.data.model.LoginActivityItem
import com.example.data.model.NoticeItem
import com.example.data.model.PrincipalProfile
import com.example.data.model.SchoolSettings
import com.example.data.model.StaffProfile
import com.example.data.model.StudentProfile
import com.example.data.model.StudyMaterial
import com.example.data.model.SubjectItem
import com.example.data.model.TeacherProfile
import com.example.data.model.TestExam
import com.example.data.model.TestResult
import com.example.data.model.TimetableSlot
import com.example.data.network.BridgeStatusResult
import com.example.data.network.WhatsAppBridgeClient
import com.example.data.repository.AcademicsRepository
import com.example.data.repository.AiTutorRepository
import com.example.data.repository.AuthAndSettingsRepository
import com.example.data.repository.DirectoryRepository
import com.example.data.repository.FinanceRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Streaming(val text: String) : AiUiState
    data class Success(val text: String) : AiUiState
    data class Error(val message: String) : AiUiState
}

class SchoolWorkspaceViewModel(
    val role: AppRole,
    val userEmail: String,
    private val authRepo: AuthAndSettingsRepository,
    private val directoryRepo: DirectoryRepository,
    private val academicsRepo: AcademicsRepository,
    private val financeRepo: FinanceRepository,
    private val aiTutorRepo: AiTutorRepository,
    private val bridgeClient: WhatsAppBridgeClient
) : ViewModel() {

    private val cleanEmail = userEmail.lowercase().trim()

    val settings: StateFlow<SchoolSettings> = authRepo.observeSchoolSettings()
        .catch { /* logged in repo */ }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SchoolSettings())

    val bridgeSecrets: StateFlow<BridgeSecrets> =
        if (role == AppRole.DIRECTOR || role == AppRole.PRINCIPAL) {
            authRepo.observeBridgeSecrets().catch { }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), BridgeSecrets())
        } else {
            flowOf(BridgeSecrets()).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), BridgeSecrets())
        }

    // Strict 4-Tier Role Isolation:
    // Director -> directors, principals, teachers, staff, students, auditLogs
    // Principal -> principals(none needed), teachers, staff, students (NEVER directors or auditLogs!)
    // Teacher -> own teacher doc + assigned students ONLY (NEVER other teachers, principals, or directors!)
    // Student -> own student doc ONLY
    val directors: StateFlow<List<DirectorProfile>> =
        if (role == AppRole.DIRECTOR) directoryRepo.observeDirectors().catch { }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        else MutableStateFlow(emptyList())

    val principals: StateFlow<List<PrincipalProfile>> =
        if (role == AppRole.DIRECTOR) directoryRepo.observePrincipals().catch { }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        else MutableStateFlow(emptyList())

    val teachers: StateFlow<List<TeacherProfile>> =
        if (role == AppRole.DIRECTOR || role == AppRole.PRINCIPAL) {
            directoryRepo.observeAllTeachers().catch { }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        } else MutableStateFlow(emptyList())

    val ownTeacher: StateFlow<TeacherProfile?> =
        if (role == AppRole.TEACHER) {
            directoryRepo.observeOwnTeacher(cleanEmail).catch { }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)
        } else MutableStateFlow(null)

    val staff: StateFlow<List<StaffProfile>> =
        if (role == AppRole.DIRECTOR || role == AppRole.PRINCIPAL) {
            directoryRepo.observeStaff().catch { }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        } else MutableStateFlow(emptyList())

    val students: StateFlow<List<StudentProfile>> = when (role) {
        AppRole.DIRECTOR, AppRole.PRINCIPAL -> directoryRepo.observeAllStudents()
        AppRole.TEACHER -> directoryRepo.observeStudentsForTeacher(cleanEmail)
        else -> flowOf(emptyList())
    }.catch { }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val ownStudent: StateFlow<StudentProfile?> =
        if (role == AppRole.STUDENT) {
            directoryRepo.observeOwnStudent(cleanEmail).catch { }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)
        } else MutableStateFlow(null)

    val subjects: StateFlow<List<SubjectItem>> =
        academicsRepo.observeSubjects().catch { }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val attendance: StateFlow<List<AttendanceRecord>> = when (role) {
        AppRole.DIRECTOR, AppRole.PRINCIPAL -> academicsRepo.observeAllAttendance()
        AppRole.TEACHER -> academicsRepo.observeAttendanceForTeacher(cleanEmail)
        AppRole.STUDENT -> academicsRepo.observeAttendanceForPerson(cleanEmail)
        else -> flowOf(emptyList())
    }.catch { }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val ownTeacherAttendance: StateFlow<List<AttendanceRecord>> =
        if (role == AppRole.TEACHER) {
            academicsRepo.observeAttendanceForPerson(cleanEmail).catch { }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        } else MutableStateFlow(emptyList())

    val holidays: StateFlow<List<HolidayItem>> =
        academicsRepo.observeHolidays().catch { }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val leaves: StateFlow<List<LeaveRequest>> = when (role) {
        AppRole.DIRECTOR, AppRole.PRINCIPAL -> academicsRepo.observeAllLeaves()
        AppRole.TEACHER -> academicsRepo.observeLeavesForTeacher(cleanEmail)
        AppRole.STUDENT -> academicsRepo.observeOwnLeaves(cleanEmail)
        else -> flowOf(emptyList())
    }.catch { }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val ownTeacherLeaves: StateFlow<List<LeaveRequest>> =
        if (role == AppRole.TEACHER) {
            academicsRepo.observeOwnLeaves(cleanEmail).catch { }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        } else MutableStateFlow(emptyList())

    val homeworkList: StateFlow<List<HomeworkItem>> =
        academicsRepo.observeHomework().catch { }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val homeworkSubmissions: StateFlow<List<HomeworkSubmission>> = when (role) {
        AppRole.DIRECTOR, AppRole.PRINCIPAL -> academicsRepo.observeAllHomeworkSubmissions()
        AppRole.TEACHER -> academicsRepo.observeHomeworkSubmissionsForTeacher(cleanEmail)
        AppRole.STUDENT -> academicsRepo.observeOwnHomeworkSubmissions(cleanEmail)
        else -> flowOf(emptyList())
    }.catch { }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val tests: StateFlow<List<TestExam>> =
        academicsRepo.observeTests().catch { }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val testResults: StateFlow<List<TestResult>> = when (role) {
        AppRole.DIRECTOR, AppRole.PRINCIPAL -> academicsRepo.observeAllTestResults()
        AppRole.TEACHER -> academicsRepo.observeTestResultsForTeacher(cleanEmail)
        AppRole.STUDENT -> academicsRepo.observeOwnTestResults(cleanEmail)
        else -> flowOf(emptyList())
    }.catch { }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val feeLedgers: StateFlow<List<FeeLedger>> =
        if (role == AppRole.DIRECTOR || role == AppRole.PRINCIPAL) {
            financeRepo.observeAllLedgers().catch { }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        } else MutableStateFlow(emptyList())

    val ownFeeLedger: StateFlow<FeeLedger?> =
        if (role == AppRole.STUDENT) {
            financeRepo.observeOwnLedger(cleanEmail).catch { }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)
        } else MutableStateFlow(null)

    val feePayments: StateFlow<List<FeePayment>> = when (role) {
        AppRole.DIRECTOR, AppRole.PRINCIPAL -> financeRepo.observeAllPayments()
        AppRole.TEACHER -> financeRepo.observePaymentsCollectedByTeacher(cleanEmail)
        AppRole.STUDENT -> financeRepo.observePaymentsForStudent(cleanEmail)
        else -> flowOf(emptyList())
    }.catch { }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val notices: StateFlow<List<NoticeItem>> =
        academicsRepo.observeNotices().catch { }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val timetable: StateFlow<List<TimetableSlot>> =
        academicsRepo.observeTimetable().catch { }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val materials: StateFlow<List<StudyMaterial>> =
        academicsRepo.observeMaterials().catch { }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val doubts: StateFlow<List<DoubtItem>> = when (role) {
        AppRole.DIRECTOR, AppRole.PRINCIPAL -> academicsRepo.observeAllDoubts()
        AppRole.TEACHER -> academicsRepo.observeDoubtsForTeacher(cleanEmail)
        AppRole.STUDENT -> academicsRepo.observeOwnDoubts(cleanEmail)
        else -> flowOf(emptyList())
    }.catch { }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val helpRequests: StateFlow<List<HelpRequestItem>> =
        if (role == AppRole.DIRECTOR || role == AppRole.PRINCIPAL) {
            authRepo.observeHelpRequests().catch { }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        } else MutableStateFlow(emptyList())

    val loginActivity: StateFlow<List<LoginActivityItem>> =
        authRepo.observeMyLoginActivity().catch { }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val auditLogs: StateFlow<List<AuditLogItem>> =
        if (role == AppRole.DIRECTOR) {
            authRepo.observeAuditLogs().catch { }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        } else MutableStateFlow(emptyList())

    val feedbackList: StateFlow<List<FeedbackItem>> =
        if (role == AppRole.DIRECTOR || role == AppRole.PRINCIPAL) {
            authRepo.observeFeedback().catch { }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        } else MutableStateFlow(emptyList())

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _bridgeStatus = MutableStateFlow(BridgeStatusResult(false, false))
    val bridgeStatus: StateFlow<BridgeStatusResult> = _bridgeStatus.asStateFlow()

    private val _aiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val aiState: StateFlow<AiUiState> = _aiState.asStateFlow()

    private val _generatedResetCode = MutableStateFlow<Pair<String, String>?>(null) // studentName to 4-digit code
    val generatedResetCode: StateFlow<Pair<String, String>?> = _generatedResetCode.asStateFlow()

    private val _pendingWelcomeFallback = MutableStateFlow<Pair<String, String>?>(null) // phone to message
    val pendingWelcomeFallback: StateFlow<Pair<String, String>?> = _pendingWelcomeFallback.asStateFlow()

    fun consumeToast() { _toastMessage.value = null }
    fun clearResetCode() { _generatedResetCode.value = null }
    fun clearWelcomeFallback() { _pendingWelcomeFallback.value = null }

    fun notifyUser(msg: String) { _toastMessage.value = msg }

    // --- Admin & Admission Actions ---
    fun admitStudent(
        student: StudentProfile,
        installments: List<Map<String, Any>>,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val res = directoryRepo.admitStudent(student, installments)
            if (res.isSuccess) {
                val curSettings = settings.value
                val secrets = bridgeSecrets.value
                val welcomeMsg = secrets.admissionMessageTemplate
                    .replace("{schoolName}", curSettings.schoolName)
                    .replace("{studentName}", student.fullName)
                    .replace("{className}", student.className)
                    .replace("{admissionNo}", student.admissionNo)
                    .replace("{rollNo}", student.rollNo.toString())
                    .replace("{email}", student.email.lowercase().trim())
                    .replace("{tempPassword}", student.phone1.filter { it.isDigit() }.takeLast(10))

                if (secrets.sendWelcomeOnAdmission && secrets.whatsappBridgeUrl.isNotBlank()) {
                    val waRes = bridgeClient.sendAdmissionWelcome(
                        secrets.whatsappBridgeUrl,
                        secrets.whatsappBridgeApiKey,
                        student.phone1,
                        welcomeMsg
                    )
                    if (waRes.isSuccess) {
                        _toastMessage.value = "Student admitted & WhatsApp welcome sent!"
                    } else {
                        _pendingWelcomeFallback.value = student.phone1 to welcomeMsg
                        _toastMessage.value = "Student admitted! Bridge offline — tap to send welcome on WhatsApp."
                    }
                } else {
                    _pendingWelcomeFallback.value = student.phone1 to welcomeMsg
                    _toastMessage.value = "Student admitted successfully!"
                }
                onSuccess()
            } else {
                _toastMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Admission failed"
            }
        }
    }

    fun addTeacher(teacher: TeacherProfile, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val res = directoryRepo.addTeacher(teacher)
            _toastMessage.value = if (res.isSuccess) { onSuccess(); "Teacher added!" } else res.exceptionOrNull()?.localizedMessage ?: "Failed"
        }
    }

    fun addPrincipal(principal: PrincipalProfile, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val res = directoryRepo.addPrincipal(principal)
            _toastMessage.value = if (res.isSuccess) { onSuccess(); "Principal added!" } else res.exceptionOrNull()?.localizedMessage ?: "Failed"
        }
    }

    fun addStaff(staff: StaffProfile, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val res = directoryRepo.addStaff(staff)
            _toastMessage.value = if (res.isSuccess) { onSuccess(); "Staff added!" } else res.exceptionOrNull()?.localizedMessage ?: "Failed"
        }
    }

    fun archiveOrRestore(collection: String, docId: String, email: String?, archived: Boolean) {
        viewModelScope.launch {
            val res = directoryRepo.setArchiveStatus(collection, docId, email, archived)
            if (res.isSuccess && role == AppRole.DIRECTOR) {
                authRepo.logAudit(if (archived) "ARCHIVE_USER" else "RESTORE_USER", docId, "$collection/$docId -> archived=$archived")
            }
            _toastMessage.value = if (res.isSuccess) (if (archived) "Archived safely (records preserved)" else "Restored to Active") else "Update failed"
        }
    }

    fun logAadhaarReveal(student: StudentProfile) {
        viewModelScope.launch {
            authRepo.logAudit("REVEAL_AADHAAR", student.id, "Viewed full Aadhaar for ${student.fullName} (${student.admissionNo})")
        }
    }

    // --- Teacher 4-Digit Student Password Reset ---
    fun generateResetCodeForStudent(student: StudentProfile) {
        viewModelScope.launch {
            val teacherName = ownTeacher.value?.fullName ?: role.label
            val res = directoryRepo.generateTeacherResetCode(student, teacherName)
            if (res.isSuccess) {
                _generatedResetCode.value = student.fullName to res.getOrThrow()
            } else {
                _toastMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Could not generate reset code"
            }
        }
    }

    fun updateMyStudentPassword(studentId: String, newPwd: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val res = directoryRepo.updateStudentPassword(studentId, newPwd)
            _toastMessage.value = if (res.isSuccess) { onSuccess(); "Password updated!" } else res.exceptionOrNull()?.localizedMessage ?: "Failed"
        }
    }

    // --- Settings & Multi-Director ---
    fun saveSchoolSettings(updated: SchoolSettings) {
        viewModelScope.launch {
            val res = authRepo.saveSchoolSettings(updated)
            _toastMessage.value = if (res.isSuccess) "School branding & settings updated live!" else res.exceptionOrNull()?.localizedMessage ?: "Save failed"
        }
    }

    fun addCoDirector(email: String, name: String, phone: String) {
        viewModelScope.launch {
            val res = authRepo.addCoDirector(email, name, phone, settings.value)
            _toastMessage.value = if (res.isSuccess) "Co-Director added!" else res.exceptionOrNull()?.localizedMessage ?: "Failed"
        }
    }

    fun removeCoDirector(email: String) {
        viewModelScope.launch {
            val res = authRepo.removeCoDirector(email, settings.value)
            _toastMessage.value = if (res.isSuccess) "Co-Director removed." else res.exceptionOrNull()?.localizedMessage ?: "Failed"
        }
    }

    fun transferPrimaryDirector(newEmail: String) {
        viewModelScope.launch {
            val res = authRepo.transferPrimaryDirector(newEmail, settings.value)
            _toastMessage.value = if (res.isSuccess) "Primary Director transferred!" else res.exceptionOrNull()?.localizedMessage ?: "Failed"
        }
    }

    fun saveBridgeSecrets(updated: BridgeSecrets) {
        viewModelScope.launch {
            val res = authRepo.saveBridgeSecrets(updated)
            _toastMessage.value = if (res.isSuccess) "WhatsApp Bridge settings saved!" else res.exceptionOrNull()?.localizedMessage ?: "Failed"
        }
    }

    fun refreshBridgeStatus(url: String, apiKey: String) {
        viewModelScope.launch {
            _bridgeStatus.value = bridgeClient.getStatus(url, apiKey)
        }
    }

    fun requestBridgePairingCode(url: String, apiKey: String, phone: String) {
        viewModelScope.launch {
            val res = bridgeClient.requestPairingCode(url, apiKey, phone)
            if (res.isSuccess) {
                _bridgeStatus.value = _bridgeStatus.value.copy(pairingCode = res.getOrThrow())
            } else {
                _toastMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Pairing failed"
            }
        }
    }

    fun disconnectBridge(url: String, apiKey: String) {
        viewModelScope.launch {
            val res = bridgeClient.disconnect(url, apiKey)
            if (res.isSuccess) refreshBridgeStatus(url, apiKey)
            _toastMessage.value = if (res.isSuccess) "WhatsApp Bridge disconnected." else "Disconnect failed"
        }
    }

    // --- Academics & Attendance ---
    fun addSubject(className: String, name: String, code: String) {
        viewModelScope.launch {
            val res = academicsRepo.addSubject(className, name, code)
            _toastMessage.value = if (res.isSuccess) "Subject added to $className" else "Failed to add subject"
        }
    }

    fun archiveSubject(subjectId: String) {
        viewModelScope.launch {
            val res = academicsRepo.archiveSubject(subjectId)
            _toastMessage.value = if (res.isSuccess) "Subject archived (past marks preserved)" else "Failed"
        }
    }

    fun saveAttendanceBatch(records: List<AttendanceRecord>) {
        viewModelScope.launch {
            val res = academicsRepo.markAttendanceBatch(records)
            _toastMessage.value = if (res.isSuccess) "Attendance saved!" else res.exceptionOrNull()?.localizedMessage ?: "Failed"
        }
    }

    fun declareHoliday(title: String, startIso: String, endIso: String, desc: String) {
        viewModelScope.launch {
            val res = academicsRepo.declareHoliday(title, startIso, endIso, desc)
            _toastMessage.value = if (res.isSuccess) "Holiday declared & posted to in-app notices!" else "Failed"
        }
    }

    fun applyLeave(req: LeaveRequest) {
        viewModelScope.launch {
            val res = academicsRepo.applyLeave(req)
            _toastMessage.value = if (res.isSuccess) "Leave request submitted!" else "Failed"
        }
    }

    fun reviewLeave(leaveId: String, approved: Boolean, remark: String) {
        viewModelScope.launch {
            val res = academicsRepo.reviewLeave(leaveId, approved, remark)
            _toastMessage.value = if (res.isSuccess) "Leave ${if (approved) "approved" else "rejected"}" else "Failed"
        }
    }

    fun createHomework(item: HomeworkItem) {
        viewModelScope.launch {
            val res = academicsRepo.createHomework(item)
            _toastMessage.value = if (res.isSuccess) "Homework assigned!" else "Failed"
        }
    }

    fun submitHomework(hw: HomeworkItem, student: StudentProfile, answer: String) {
        viewModelScope.launch {
            val res = academicsRepo.submitHomework(hw, student, answer)
            _toastMessage.value = if (res.isSuccess) "Homework submitted!" else "Failed"
        }
    }

    fun gradeHomework(subId: String, remark: String) {
        viewModelScope.launch {
            val res = academicsRepo.gradeHomeworkSubmission(subId, remark)
            _toastMessage.value = if (res.isSuccess) "Remark saved!" else "Failed"
        }
    }

    fun saveTestMarks(
        className: String,
        subjectName: String,
        title: String,
        dateIso: String,
        maxMarks: Double,
        scores: List<Pair<StudentProfile, Double>>
    ) {
        viewModelScope.launch {
            val res = academicsRepo.createTestAndMarks(className, subjectName, title, dateIso, maxMarks, scores)
            _toastMessage.value = if (res.isSuccess) "Marks & percentages saved!" else res.exceptionOrNull()?.localizedMessage ?: "Failed"
        }
    }

    fun postNotice(title: String, body: String, category: String, targetClass: String, authorName: String, dateIso: String) {
        viewModelScope.launch {
            val res = academicsRepo.postNotice(title, body, category, targetClass, authorName, dateIso)
            _toastMessage.value = if (res.isSuccess) "In-app notice posted!" else "Failed"
        }
    }

    fun addTimetableSlot(slot: TimetableSlot) {
        viewModelScope.launch {
            val res = academicsRepo.addTimetableSlot(slot)
            _toastMessage.value = if (res.isSuccess) "Timetable slot added!" else "Failed"
        }
    }

    fun addMaterial(material: StudyMaterial) {
        viewModelScope.launch {
            val res = academicsRepo.addMaterial(material)
            _toastMessage.value = if (res.isSuccess) "Study material added!" else "Failed"
        }
    }

    fun toggleMaterialDone(materialId: String, studentId: String, done: Boolean) {
        viewModelScope.launch { academicsRepo.toggleMaterialCompleted(materialId, studentId, done) }
    }

    fun askDoubt(student: StudentProfile, subject: String, question: String) {
        viewModelScope.launch {
            val res = academicsRepo.askDoubt(student, subject, question)
            _toastMessage.value = if (res.isSuccess) "Doubt sent to subject teacher!" else "Failed"
        }
    }

    fun replyDoubt(doubtId: String, reply: String, replierName: String) {
        viewModelScope.launch {
            val res = academicsRepo.replyDoubt(doubtId, reply, replierName)
            _toastMessage.value = if (res.isSuccess) "Reply sent!" else "Failed"
        }
    }

    fun resolveHelpRequest(requestId: String) {
        viewModelScope.launch {
            val res = authRepo.resolveHelpRequest(requestId)
            _toastMessage.value = if (res.isSuccess) "Help request resolved." else "Failed"
        }
    }

    fun submitFeedback(senderName: String, category: String, message: String) {
        viewModelScope.launch {
            val res = authRepo.submitFeedback(senderName, category, message)
            _toastMessage.value = if (res.isSuccess) "Thank you! Feedback submitted." else "Failed"
        }
    }

    // --- Finance ---
    fun collectFeePayment(
        student: StudentProfile,
        ledger: FeeLedger?,
        amount: Double,
        paymentType: String,
        paymentMethod: String,
        dateIso: String,
        receivedByName: String,
        receivedByEmail: String,
        note: String,
        onReceiptReady: (FeePayment) -> Unit
    ) {
        viewModelScope.launch {
            val res = financeRepo.recordPayment(
                student, ledger, amount, paymentType, paymentMethod, dateIso,
                receivedByName, receivedByEmail, note, settings.value
            )
            if (res.isSuccess) {
                _toastMessage.value = "Payment recorded! Receipt ready."
                onReceiptReady(res.getOrThrow())
            } else {
                _toastMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Payment failed"
            }
        }
    }

    // --- Gemini AI Study Helper ---
    fun askAiTutor(question: String) {
        if (question.isBlank()) return
        viewModelScope.launch {
            _aiState.value = AiUiState.Loading
            try {
                var finalText = ""
                aiTutorRepo.streamStudyAnswer(question, settings.value.schoolName).collect { partial ->
                    finalText = partial
                    _aiState.value = AiUiState.Streaming(partial)
                }
                _aiState.value = if (finalText.isNotBlank()) AiUiState.Success(finalText)
                else AiUiState.Error("AI Study Helper returned an empty response.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _aiState.value = AiUiState.Error(e.localizedMessage ?: "AI Study Helper failed. Please retry.")
            }
        }
    }

    fun resetAiState() { _aiState.value = AiUiState.Idle }

    fun computeRank(student: StudentProfile): ClassRankSummary {
        val sameClassStudents = students.value.filter { it.className == student.className }
        val sameClassResults = testResults.value.filter { it.className == student.className }
        return AcademicsRepository.computeRankForStudent(student.id, sameClassStudents, sameClassResults)
    }
}
