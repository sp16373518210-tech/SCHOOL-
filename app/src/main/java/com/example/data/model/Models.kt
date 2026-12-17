package com.example.data.model

import androidx.annotation.Keep
import com.example.app.SchoolConfig
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AppRole(val wire: String, val label: String) {
    DIRECTOR("director", "Director"),
    PRINCIPAL("principal", "Principal"),
    TEACHER("teacher", "Teacher"),
    STUDENT("student", "Student"),
    UNREGISTERED("unregistered", "Unregistered");

    companion object {
        fun fromWire(raw: String?): AppRole =
            entries.firstOrNull { it.wire.equals(raw, ignoreCase = true) } ?: UNREGISTERED
    }
}

@Keep
@IgnoreExtraProperties
data class SchoolSettings(
    @DocumentId val id: String = "",
    val schoolName: String = SchoolConfig.DEFAULT_SCHOOL_NAME,
    val tagline: String = SchoolConfig.DEFAULT_TAGLINE,
    val logoUrl: String = "",
    val address: String = "",
    val city: String = "",
    val officialEmail: String = "",
    val helpEmail: String = SchoolConfig.DEFAULT_HELP_EMAIL,
    val gstin: String = "",
    val taxEnabled: Boolean = false,
    val taxPercent: Double = 18.0,
    val refundPolicyBullets: List<String> = SchoolConfig.DEFAULT_REFUND_BULLETS,
    val session: String = SchoolConfig.DEFAULT_SESSION,
    val classes: List<String> = SchoolConfig.DEFAULT_CLASSES,
    val thoughtOfDay: String = "The journey of a thousand miles begins with a single step.",
    val thoughtAuthor: String = "Lao Tzu",
    val instagramUrl: String = "",
    val facebookUrl: String = "",
    val youtubeUrl: String = "",
    val primaryDirectorEmail: String = SchoolConfig.BOOTSTRAPPED_DIRECTOR_EMAIL,
    val coDirectorEmails: List<String> = emptyList(),
    val requireWhatsAppOtp: Boolean = false,
    val requireSchoolPassword: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toWriteMap(): Map<String, Any> = mapOf(
        "schoolName" to schoolName.ifBlank { SchoolConfig.DEFAULT_SCHOOL_NAME },
        "tagline" to tagline.ifBlank { SchoolConfig.DEFAULT_TAGLINE },
        "logoUrl" to logoUrl,
        "address" to address,
        "city" to city,
        "officialEmail" to officialEmail,
        "helpEmail" to helpEmail,
        "gstin" to gstin,
        "taxEnabled" to taxEnabled,
        "taxPercent" to taxPercent,
        "refundPolicyBullets" to refundPolicyBullets,
        "session" to session,
        "classes" to classes.ifEmpty { SchoolConfig.DEFAULT_CLASSES },
        "thoughtOfDay" to thoughtOfDay,
        "thoughtAuthor" to thoughtAuthor,
        "instagramUrl" to instagramUrl,
        "facebookUrl" to facebookUrl,
        "youtubeUrl" to youtubeUrl,
        "primaryDirectorEmail" to primaryDirectorEmail.lowercase().trim(),
        "coDirectorEmails" to coDirectorEmails.map { it.lowercase().trim() }.distinct(),
        "requireWhatsAppOtp" to requireWhatsAppOtp,
        "requireSchoolPassword" to requireSchoolPassword,
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class BridgeSecrets(
    @DocumentId val id: String = "",
    val whatsappBridgeUrl: String = "",
    val whatsappBridgeApiKey: String = "",
    val sendOtpOnLogin: Boolean = false,
    val sendWelcomeOnAdmission: Boolean = true,
    val admissionMessageTemplate: String = SchoolConfig.DEFAULT_ADMISSION_WELCOME_TEMPLATE,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toWriteMap(): Map<String, Any> = mapOf(
        "whatsappBridgeUrl" to whatsappBridgeUrl.trim(),
        "whatsappBridgeApiKey" to whatsappBridgeApiKey.trim(),
        "sendOtpOnLogin" to sendOtpOnLogin,
        "sendWelcomeOnAdmission" to sendWelcomeOnAdmission,
        "admissionMessageTemplate" to admissionMessageTemplate,
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class UserRoleEntry(
    @DocumentId val id: String = "",
    val email: String = "",
    val role: String = "",
    val profileId: String = "",
    val fullName: String = "",
    val phone1: String = "",
    val assignedClasses: List<String> = emptyList(),
    val status: String = "active",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DirectorProfile(
    @DocumentId val id: String = "",
    val email: String = "",
    val fullName: String = "",
    val title: String = "Director",
    val phone1: String = "",
    val status: String = "active",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PrincipalProfile(
    @DocumentId val id: String = "",
    val email: String = "",
    val fullName: String = "",
    val empId: String = "",
    val phone1: String = "",
    val phone2: String = "",
    val qualification: String = "",
    val status: String = "active",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TeacherProfile(
    @DocumentId val id: String = "",
    val email: String = "",
    val empId: String = "",
    val fullName: String = "",
    val phone1: String = "",
    val phone2: String = "",
    val assignedClasses: List<String> = emptyList(),
    val subjects: List<String> = emptyList(),
    val classTeacherOf: String = "",
    val qualification: String = "",
    val aadhaarMasked: String = "",
    val aadhaarEncrypted: String = "",
    val joiningDate: String = "",
    val salary: Double = 0.0,
    val status: String = "active",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StaffProfile(
    @DocumentId val id: String = "",
    val staffId: String = "",
    val fullName: String = "",
    val staffRole: String = "",
    val phone1: String = "",
    val phone2: String = "",
    val address: String = "",
    val aadhaarMasked: String = "",
    val joiningDate: String = "",
    val salary: Double = 0.0,
    val status: String = "active",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudentProfile(
    @DocumentId val id: String = "",
    val admissionNo: String = "",
    val rollNo: Long = 1L,
    val className: String = "",
    val fullName: String = "",
    val email: String = "",
    val schoolPasswordHash: String = "",
    val dob: String = "",
    val gender: String = "",
    val bloodGroup: String = "",
    val address: String = "",
    val fatherName: String = "",
    val motherName: String = "",
    val studentAadhaar: String = "",
    val fatherAadhaar: String = "",
    val phone1: String = "",
    val phone2: String = "",
    val photoUrl: String = "",
    val teacherEmails: List<String> = emptyList(),
    val monthlyFee: Double = 0.0,
    val annualFee: Double = 0.0,
    val status: String = "active",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun maskedStudentAadhaar(): String = maskAadhaar(studentAadhaar)
    fun maskedFatherAadhaar(): String = maskAadhaar(fatherAadhaar)

    companion object {
        fun maskAadhaar(raw: String): String {
            val digits = raw.filter { it.isDigit() }
            return if (digits.length == 12) "XXXX-XXXX-${digits.takeLast(4)}" else "Not provided"
        }
    }
}

@Keep
@IgnoreExtraProperties
data class PasswordResetCode(
    @DocumentId val id: String = "",
    val studentId: String = "",
    val studentEmail: String = "",
    val code: String = "",
    val enteredCode: String = "",
    val expiresAtMillis: Long = 0L,
    val generatedByEmail: String = "",
    val generatedByName: String = "",
    val used: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SubjectItem(
    @DocumentId val id: String = "",
    val className: String = "",
    val name: String = "",
    val code: String = "",
    val archived: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AttendanceRecord(
    @DocumentId val id: String = "",
    val personId: String = "",
    val personEmail: String = "",
    val personName: String = "",
    val personType: String = "student",
    val className: String = "",
    val dateIso: String = "",
    val status: String = "P",
    val markedByEmail: String = "",
    val teacherEmails: List<String> = emptyList(),
    val checkInTime: String = "",
    val checkOutTime: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HolidayItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val startDateIso: String = "",
    val endDateIso: String = "",
    val description: String = "",
    val createdByEmail: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaveRequest(
    @DocumentId val id: String = "",
    val applicantId: String = "",
    val applicantEmail: String = "",
    val applicantName: String = "",
    val applicantRole: String = "student",
    val className: String = "",
    val teacherEmails: List<String> = emptyList(),
    val leaveType: String = "Sick Leave",
    val startDateIso: String = "",
    val endDateIso: String = "",
    val daysCount: Long = 1L,
    val reason: String = "",
    val status: String = "Pending",
    val reviewerRemark: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HomeworkItem(
    @DocumentId val id: String = "",
    val className: String = "",
    val subjectName: String = "",
    val title: String = "",
    val instructions: String = "",
    val dueDateIso: String = "",
    val assignedByEmail: String = "",
    val assignedByName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HomeworkSubmission(
    @DocumentId val id: String = "",
    val homeworkId: String = "",
    val studentId: String = "",
    val studentEmail: String = "",
    val studentName: String = "",
    val className: String = "",
    val teacherEmails: List<String> = emptyList(),
    val answerText: String = "",
    val status: String = "Submitted",
    val teacherRemark: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TestExam(
    @DocumentId val id: String = "",
    val className: String = "",
    val subjectName: String = "",
    val title: String = "",
    val dateIso: String = "",
    val maxMarks: Double = 100.0,
    val createdByEmail: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TestResult(
    @DocumentId val id: String = "",
    val testId: String = "",
    val testTitle: String = "",
    val className: String = "",
    val subjectName: String = "",
    val dateIso: String = "",
    val studentId: String = "",
    val studentEmail: String = "",
    val studentName: String = "",
    val teacherEmails: List<String> = emptyList(),
    val marksObtained: Double = 0.0,
    val maxMarks: Double = 100.0,
    val percentage: Double = 0.0,
    val grade: String = "A",
    val recordedByEmail: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FeeInstallment(
    val title: String = "",
    val amount: Double = 0.0,
    val dueDateIso: String = "",
    val status: String = "Pending"
)

@Keep
@IgnoreExtraProperties
data class FeeLedger(
    @DocumentId val id: String = "",
    val studentId: String = "",
    val studentEmail: String = "",
    val studentName: String = "",
    val admissionNo: String = "",
    val className: String = "",
    val teacherEmails: List<String> = emptyList(),
    val monthlyFee: Double = 0.0,
    val annualFee: Double = 0.0,
    val totalFee: Double = 0.0,
    val paidAmount: Double = 0.0,
    val installments: List<Map<String, Any>> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun parsedInstallments(): List<FeeInstallment> = installments.map { m ->
        FeeInstallment(
            title = m["title"] as? String ?: "Installment",
            amount = (m["amount"] as? Number)?.toDouble() ?: 0.0,
            dueDateIso = m["dueDateIso"] as? String ?: "",
            status = m["status"] as? String ?: "Pending"
        )
    }
}

@Keep
@IgnoreExtraProperties
data class FeePayment(
    @DocumentId val id: String = "",
    val receiptNo: String = "",
    val receiptUuid: String = "",
    val studentId: String = "",
    val studentEmail: String = "",
    val studentName: String = "",
    val admissionNo: String = "",
    val studentAddress: String = "",
    val className: String = "",
    val description: String = "",
    val amount: Double = 0.0,
    val baseAmount: Double = 0.0,
    val taxAmount: Double = 0.0,
    val taxPercent: Double = 0.0,
    val paymentType: String = "Monthly Fee",
    val paymentMethod: String = "Cash",
    val dateIso: String = "",
    val receivedByName: String = "",
    val receivedByEmail: String = "",
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NoticeItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "General",
    val targetClass: String = "All Classes",
    val authorName: String = "",
    val authorEmail: String = "",
    val dateIso: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TimetableSlot(
    @DocumentId val id: String = "",
    val className: String = "",
    val dayOfWeek: String = "Mon",
    val startTime: String = "",
    val endTime: String = "",
    val subjectName: String = "",
    val teacherName: String = "",
    val teacherEmail: String = "",
    val room: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyMaterial(
    @DocumentId val id: String = "",
    val className: String = "",
    val subjectName: String = "",
    val title: String = "",
    val summary: String = "",
    val resourceUrl: String = "",
    val materialType: String = "Note",
    val completedByStudents: List<String> = emptyList(),
    val authorEmail: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DoubtItem(
    @DocumentId val id: String = "",
    val studentId: String = "",
    val studentEmail: String = "",
    val studentName: String = "",
    val className: String = "",
    val subjectName: String = "",
    val question: String = "",
    val reply: String = "",
    val repliedByName: String = "",
    val status: String = "Open",
    val teacherEmails: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HelpRequestItem(
    @DocumentId val id: String = "",
    val requesterEmail: String = "",
    val requesterName: String = "",
    val phone: String = "",
    val message: String = "",
    val status: String = "Open",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LoginActivityItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val role: String = "",
    val deviceModel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AuditLogItem(
    @DocumentId val id: String = "",
    val actorEmail: String = "",
    val action: String = "",
    val targetId: String = "",
    val details: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FeedbackItem(
    @DocumentId val id: String = "",
    val senderEmail: String = "",
    val senderName: String = "",
    val category: String = "General",
    val message: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class ClassRankSummary(
    val rank: Int,
    val totalStudents: Int,
    val overallPercentage: Double,
    val testCount: Int
)
