package com.example.data.repository

import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.AttendanceRecord
import com.example.data.model.ClassRankSummary
import com.example.data.model.DoubtItem
import com.example.data.model.HolidayItem
import com.example.data.model.HomeworkItem
import com.example.data.model.HomeworkSubmission
import com.example.data.model.LeaveRequest
import com.example.data.model.NoticeItem
import com.example.data.model.StudentProfile
import com.example.data.model.StudyMaterial
import com.example.data.model.SubjectItem
import com.example.data.model.TestExam
import com.example.data.model.TestResult
import com.example.data.model.TimetableSlot
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID
import kotlin.math.roundToInt

class AcademicsRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireEmail(): String =
        auth.currentUser?.email?.lowercase()?.trim()
            ?: throw IllegalStateException("Authenticated user required")

    // Subjects
    fun observeSubjects(): Flow<List<SubjectItem>> =
        db.collection("subjects").snapshots()
            .map { it.toObjects(SubjectItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    suspend fun addSubject(className: String, name: String, code: String = ""): Result<Unit> = try {
        db.collection("subjects").document().set(
            mapOf(
                "className" to className,
                "name" to name.trim(),
                "code" to code.trim(),
                "archived" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "subjects")
        Result.failure(e)
    }

    suspend fun archiveSubject(subjectId: String): Result<Unit> = try {
        db.collection("subjects").document(subjectId).update(
            mapOf("archived" to true, "updatedAt" to FieldValue.serverTimestamp())
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "subjects/$subjectId")
        Result.failure(e)
    }

    // Attendance
    fun observeAllAttendance(): Flow<List<AttendanceRecord>> =
        db.collection("attendance").snapshots()
            .map { it.toObjects(AttendanceRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeAttendanceForTeacher(email: String): Flow<List<AttendanceRecord>> =
        db.collection("attendance").whereArrayContains("teacherEmails", email.lowercase().trim()).snapshots()
            .map { it.toObjects(AttendanceRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeAttendanceForPerson(email: String): Flow<List<AttendanceRecord>> =
        db.collection("attendance").whereEqualTo("personEmail", email.lowercase().trim()).snapshots()
            .map { it.toObjects(AttendanceRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    suspend fun markAttendanceBatch(records: List<AttendanceRecord>): Result<Unit> = try {
        val marker = requireEmail()
        val batch = db.batch()
        for (rec in records) {
            val docId = "${rec.personType}_${rec.personId}_${rec.dateIso}"
            batch.set(
                db.collection("attendance").document(docId),
                mapOf(
                    "personId" to rec.personId,
                    "personEmail" to rec.personEmail.lowercase().trim(),
                    "personName" to rec.personName,
                    "personType" to rec.personType,
                    "className" to rec.className,
                    "dateIso" to rec.dateIso,
                    "status" to rec.status,
                    "markedByEmail" to marker,
                    "teacherEmails" to rec.teacherEmails,
                    "checkInTime" to rec.checkInTime,
                    "checkOutTime" to rec.checkOutTime,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        batch.commit().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "attendance")
        Result.failure(e)
    }

    // Holidays
    fun observeHolidays(): Flow<List<HolidayItem>> =
        db.collection("holidays").snapshots()
            .map { it.toObjects(HolidayItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    suspend fun declareHoliday(title: String, startIso: String, endIso: String, description: String): Result<Unit> = try {
        val email = requireEmail()
        val batch = db.batch()
        batch.set(
            db.collection("holidays").document(),
            mapOf(
                "title" to title.trim(),
                "startDateIso" to startIso,
                "endDateIso" to endIso,
                "description" to description.trim(),
                "createdByEmail" to email,
                "createdAt" to FieldValue.serverTimestamp()
            )
        )
        // Post in-app Holiday Notice ONLY (never WhatsApp)
        batch.set(
            db.collection("notices").document(),
            mapOf(
                "title" to "HOLIDAY: ${title.trim()}",
                "body" to "${description.trim().ifBlank { "School closed for holiday." }} ($startIso to $endIso)",
                "category" to "Holiday",
                "targetClass" to "All Classes",
                "authorName" to "School Administration",
                "authorEmail" to email,
                "dateIso" to startIso,
                "createdAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "holidays")
        Result.failure(e)
    }

    // Leaves
    fun observeAllLeaves(): Flow<List<LeaveRequest>> =
        db.collection("leaves").snapshots()
            .map { it.toObjects(LeaveRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeLeavesForTeacher(email: String): Flow<List<LeaveRequest>> =
        db.collection("leaves").whereArrayContains("teacherEmails", email.lowercase().trim()).snapshots()
            .map { it.toObjects(LeaveRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeOwnLeaves(email: String): Flow<List<LeaveRequest>> =
        db.collection("leaves").whereEqualTo("applicantEmail", email.lowercase().trim()).snapshots()
            .map { it.toObjects(LeaveRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    suspend fun applyLeave(request: LeaveRequest): Result<Unit> = try {
        val email = requireEmail()
        db.collection("leaves").document().set(
            mapOf(
                "applicantId" to request.applicantId,
                "applicantEmail" to email,
                "applicantName" to request.applicantName,
                "applicantRole" to request.applicantRole,
                "className" to request.className,
                "teacherEmails" to request.teacherEmails,
                "leaveType" to request.leaveType,
                "startDateIso" to request.startDateIso,
                "endDateIso" to request.endDateIso,
                "daysCount" to request.daysCount.coerceAtLeast(1L),
                "reason" to request.reason.trim(),
                "status" to "Pending",
                "reviewerRemark" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "leaves")
        Result.failure(e)
    }

    suspend fun reviewLeave(leaveId: String, approved: Boolean, remark: String): Result<Unit> = try {
        db.collection("leaves").document(leaveId).update(
            mapOf(
                "status" to if (approved) "Approved" else "Rejected",
                "reviewerRemark" to remark.trim(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "leaves/$leaveId")
        Result.failure(e)
    }

    // Homework & Submissions
    fun observeHomework(): Flow<List<HomeworkItem>> =
        db.collection("homework").snapshots()
            .map { it.toObjects(HomeworkItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeAllHomeworkSubmissions(): Flow<List<HomeworkSubmission>> =
        db.collection("homeworkSubmissions").snapshots()
            .map { it.toObjects(HomeworkSubmission::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeHomeworkSubmissionsForTeacher(email: String): Flow<List<HomeworkSubmission>> =
        db.collection("homeworkSubmissions").whereArrayContains("teacherEmails", email.lowercase().trim()).snapshots()
            .map { it.toObjects(HomeworkSubmission::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeOwnHomeworkSubmissions(email: String): Flow<List<HomeworkSubmission>> =
        db.collection("homeworkSubmissions").whereEqualTo("studentEmail", email.lowercase().trim()).snapshots()
            .map { it.toObjects(HomeworkSubmission::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    suspend fun createHomework(item: HomeworkItem): Result<Unit> = try {
        db.collection("homework").document().set(
            mapOf(
                "className" to item.className,
                "subjectName" to item.subjectName,
                "title" to item.title.trim(),
                "instructions" to item.instructions.trim(),
                "dueDateIso" to item.dueDateIso,
                "assignedByEmail" to requireEmail(),
                "assignedByName" to item.assignedByName,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "homework")
        Result.failure(e)
    }

    suspend fun submitHomework(
        homework: HomeworkItem,
        student: StudentProfile,
        answerText: String
    ): Result<Unit> = try {
        val docId = "${homework.id}_${student.id}"
        db.collection("homeworkSubmissions").document(docId).set(
            mapOf(
                "homeworkId" to homework.id,
                "studentId" to student.id,
                "studentEmail" to requireEmail(),
                "studentName" to student.fullName,
                "className" to student.className,
                "teacherEmails" to student.teacherEmails,
                "answerText" to answerText.trim(),
                "status" to "Submitted",
                "teacherRemark" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "homeworkSubmissions")
        Result.failure(e)
    }

    suspend fun gradeHomeworkSubmission(submissionId: String, remark: String): Result<Unit> = try {
        db.collection("homeworkSubmissions").document(submissionId).update(
            mapOf(
                "status" to "Graded",
                "teacherRemark" to remark.trim(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "homeworkSubmissions/$submissionId")
        Result.failure(e)
    }

    // Tests & Results (auto percentage + class rank)
    fun observeTests(): Flow<List<TestExam>> =
        db.collection("tests").snapshots()
            .map { it.toObjects(TestExam::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeAllTestResults(): Flow<List<TestResult>> =
        db.collection("testResults").snapshots()
            .map { it.toObjects(TestResult::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeTestResultsForTeacher(email: String): Flow<List<TestResult>> =
        db.collection("testResults").whereArrayContains("teacherEmails", email.lowercase().trim()).snapshots()
            .map { it.toObjects(TestResult::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeOwnTestResults(email: String): Flow<List<TestResult>> =
        db.collection("testResults").whereEqualTo("studentEmail", email.lowercase().trim()).snapshots()
            .map { it.toObjects(TestResult::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    suspend fun createTestAndMarks(
        className: String,
        subjectName: String,
        title: String,
        dateIso: String,
        maxMarks: Double,
        studentScores: List<Pair<StudentProfile, Double>>
    ): Result<Unit> = try {
        val marker = requireEmail()
        val testId = "tst_${UUID.randomUUID().toString().take(10)}"
        val batch = db.batch()
        batch.set(
            db.collection("tests").document(testId),
            mapOf(
                "className" to className,
                "subjectName" to subjectName,
                "title" to title.trim(),
                "dateIso" to dateIso,
                "maxMarks" to maxMarks,
                "createdByEmail" to marker,
                "createdAt" to FieldValue.serverTimestamp()
            )
        )
        for ((student, obtained) in studentScores) {
            val safeMarks = obtained.coerceIn(0.0, maxMarks)
            val pct = (((safeMarks / maxMarks) * 100.0) * 10.0).roundToInt() / 10.0
            val grade = gradeFromPercent(pct)
            val resId = "${testId}_${student.id}"
            batch.set(
                db.collection("testResults").document(resId),
                mapOf(
                    "testId" to testId,
                    "testTitle" to title.trim(),
                    "className" to className,
                    "subjectName" to subjectName,
                    "dateIso" to dateIso,
                    "studentId" to student.id,
                    "studentEmail" to student.email.lowercase().trim(),
                    "studentName" to student.fullName,
                    "teacherEmails" to student.teacherEmails,
                    "marksObtained" to safeMarks,
                    "maxMarks" to maxMarks,
                    "percentage" to pct,
                    "grade" to grade,
                    "recordedByEmail" to marker,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        batch.commit().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "tests/testResults")
        Result.failure(e)
    }

    // Notices, Timetable, Materials, Doubts
    fun observeNotices(): Flow<List<NoticeItem>> =
        db.collection("notices").snapshots()
            .map { it.toObjects(NoticeItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    suspend fun postNotice(title: String, body: String, category: String, targetClass: String, authorName: String, dateIso: String): Result<Unit> = try {
        db.collection("notices").document().set(
            mapOf(
                "title" to title.trim(),
                "body" to body.trim(),
                "category" to category,
                "targetClass" to targetClass,
                "authorName" to authorName,
                "authorEmail" to requireEmail(),
                "dateIso" to dateIso,
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "notices")
        Result.failure(e)
    }

    fun observeTimetable(): Flow<List<TimetableSlot>> =
        db.collection("timetable").snapshots()
            .map { it.toObjects(TimetableSlot::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    suspend fun addTimetableSlot(slot: TimetableSlot): Result<Unit> = try {
        db.collection("timetable").document().set(
            mapOf(
                "className" to slot.className,
                "dayOfWeek" to slot.dayOfWeek,
                "startTime" to slot.startTime,
                "endTime" to slot.endTime,
                "subjectName" to slot.subjectName,
                "teacherName" to slot.teacherName,
                "teacherEmail" to slot.teacherEmail.lowercase().trim(),
                "room" to slot.room,
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "timetable")
        Result.failure(e)
    }

    fun observeMaterials(): Flow<List<StudyMaterial>> =
        db.collection("materials").snapshots()
            .map { it.toObjects(StudyMaterial::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    suspend fun addMaterial(material: StudyMaterial): Result<Unit> = try {
        db.collection("materials").document().set(
            mapOf(
                "className" to material.className,
                "subjectName" to material.subjectName,
                "title" to material.title.trim(),
                "summary" to material.summary.trim(),
                "resourceUrl" to material.resourceUrl.trim(),
                "materialType" to material.materialType,
                "completedByStudents" to emptyList<String>(),
                "authorEmail" to requireEmail(),
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "materials")
        Result.failure(e)
    }

    suspend fun toggleMaterialCompleted(materialId: String, studentId: String, completed: Boolean): Result<Unit> = try {
        db.collection("materials").document(materialId).update(
            "completedByStudents",
            if (completed) FieldValue.arrayUnion(studentId) else FieldValue.arrayRemove(studentId)
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "materials/$materialId")
        Result.failure(e)
    }

    fun observeAllDoubts(): Flow<List<DoubtItem>> =
        db.collection("doubts").snapshots()
            .map { it.toObjects(DoubtItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeDoubtsForTeacher(email: String): Flow<List<DoubtItem>> =
        db.collection("doubts").whereArrayContains("teacherEmails", email.lowercase().trim()).snapshots()
            .map { it.toObjects(DoubtItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeOwnDoubts(email: String): Flow<List<DoubtItem>> =
        db.collection("doubts").whereEqualTo("studentEmail", email.lowercase().trim()).snapshots()
            .map { it.toObjects(DoubtItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    suspend fun askDoubt(student: StudentProfile, subjectName: String, question: String): Result<Unit> = try {
        db.collection("doubts").document().set(
            mapOf(
                "studentId" to student.id,
                "studentEmail" to requireEmail(),
                "studentName" to student.fullName,
                "className" to student.className,
                "subjectName" to subjectName,
                "question" to question.trim(),
                "reply" to "",
                "repliedByName" to "",
                "status" to "Open",
                "teacherEmails" to student.teacherEmails,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "doubts")
        Result.failure(e)
    }

    suspend fun replyDoubt(doubtId: String, reply: String, replierName: String): Result<Unit> = try {
        db.collection("doubts").document(doubtId).update(
            mapOf(
                "reply" to reply.trim(),
                "repliedByName" to replierName,
                "status" to "Answered",
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "doubts/$doubtId")
        Result.failure(e)
    }

    companion object {
        fun gradeFromPercent(pct: Double): String = when {
            pct >= 90.0 -> "A+"
            pct >= 80.0 -> "A"
            pct >= 70.0 -> "B+"
            pct >= 60.0 -> "B"
            pct >= 50.0 -> "C"
            pct >= 35.0 -> "D"
            else -> "E"
        }

        fun computeRankForStudent(
            studentId: String,
            classStudents: List<StudentProfile>,
            allClassResults: List<TestResult>
        ): ClassRankSummary {
            val activeStudents = classStudents.filter { it.status == "active" }
            val averages = activeStudents.map { stu ->
                val res = allClassResults.filter { it.studentId == stu.id }
                val avg = if (res.isEmpty()) 0.0 else {
                    val totalObtained = res.sumOf { it.marksObtained }
                    val totalMax = res.sumOf { it.maxMarks }.coerceAtLeast(1.0)
                    ((totalObtained / totalMax) * 1000.0).roundToInt() / 10.0
                }
                Triple(stu.id, avg, res.size)
            }.sortedByDescending { it.second }

            val idx = averages.indexOfFirst { it.first == studentId }
            val myEntry = averages.getOrNull(idx)
            return ClassRankSummary(
                rank = if (idx >= 0) idx + 1 else 1,
                totalStudents = activeStudents.size.coerceAtLeast(1),
                overallPercentage = myEntry?.second ?: 0.0,
                testCount = myEntry?.third ?: 0
            )
        }
    }
}
