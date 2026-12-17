package com.example.data.repository

import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.AppRole
import com.example.data.model.DirectorProfile
import com.example.data.model.PasswordResetCode
import com.example.data.model.PrincipalProfile
import com.example.data.model.StaffProfile
import com.example.data.model.StudentProfile
import com.example.data.model.TeacherProfile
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.random.Random

class DirectoryRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireEmail(): String =
        auth.currentUser?.email?.lowercase()?.trim()
            ?: throw IllegalStateException("Authenticated Gmail required")

    // Role-isolated observers
    fun observeDirectors(): Flow<List<DirectorProfile>> =
        db.collection("directors").snapshots()
            .map { it.toObjects(DirectorProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observePrincipals(): Flow<List<PrincipalProfile>> =
        db.collection("principals").snapshots()
            .map { it.toObjects(PrincipalProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeAllTeachers(): Flow<List<TeacherProfile>> =
        db.collection("teachers").snapshots()
            .map { it.toObjects(TeacherProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeOwnTeacher(email: String): Flow<TeacherProfile?> =
        db.collection("teachers").whereEqualTo("email", email.lowercase().trim()).snapshots()
            .map { snap ->
                snap.toObjects(TeacherProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE).firstOrNull()
            }

    fun observeStaff(): Flow<List<StaffProfile>> =
        db.collection("staff").snapshots()
            .map { it.toObjects(StaffProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeAllStudents(): Flow<List<StudentProfile>> =
        db.collection("students").snapshots()
            .map { it.toObjects(StudentProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeStudentsForTeacher(teacherEmail: String): Flow<List<StudentProfile>> =
        db.collection("students")
            .whereArrayContains("teacherEmails", teacherEmail.lowercase().trim())
            .snapshots()
            .map { it.toObjects(StudentProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeOwnStudent(studentEmail: String): Flow<StudentProfile?> =
        db.collection("students")
            .whereEqualTo("email", studentEmail.lowercase().trim())
            .snapshots()
            .map { snap ->
                snap.toObjects(StudentProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE).firstOrNull()
            }

    suspend fun getNextRollAndAdmission(className: String, existingStudents: List<StudentProfile>): Pair<String, Long> {
        val nextRoll = (existingStudents.filter { it.className == className }.maxOfOrNull { it.rollNo } ?: 0L) + 1L
        val year = SimpleDateFormat("yyyy", Locale.US).format(Date())
        val seq = existingStudents.size + 1
        val admNo = "ADM-$year-${seq.toString().padStart(4, '0')}"
        return admNo to nextRoll
    }

    suspend fun admitStudent(
        student: StudentProfile,
        initialInstallments: List<Map<String, Any>>
    ): Result<String> = try {
        val cleanEmail = student.email.lowercase().trim()
        require(cleanEmail.contains("@")) { "Valid Student Gmail is required" }
        require(student.phone1.filter { it.isDigit() }.length >= 10) { "10-digit Phone Number 1 is required" }
        val studentId = "stu_${UUID.randomUUID().toString().take(10)}"

        // Lookup active teachers assigned to this class so Teacher queries stay isolated without get() in allow list
        val classTeachers = try {
            db.collection("teachers")
                .whereArrayContains("assignedClasses", student.className)
                .get().await()
                .documents.mapNotNull { it.getString("email")?.lowercase()?.trim() }
        } catch (_: Exception) {
            emptyList()
        }

        val defaultPassword = student.phone1.filter { it.isDigit() }.takeLast(10)
        val totalFee = (student.monthlyFee * 12.0) + student.annualFee

        val batch = db.batch()
        batch.set(
            db.collection("students").document(studentId),
            mapOf(
                "admissionNo" to student.admissionNo.trim(),
                "rollNo" to student.rollNo,
                "className" to student.className,
                "fullName" to student.fullName.trim(),
                "email" to cleanEmail,
                "schoolPasswordHash" to defaultPassword,
                "dob" to student.dob.trim(),
                "gender" to student.gender.trim(),
                "bloodGroup" to student.bloodGroup.trim(),
                "address" to student.address.trim(),
                "fatherName" to student.fatherName.trim(),
                "motherName" to student.motherName.trim(),
                "studentAadhaar" to student.studentAadhaar.filter { it.isDigit() },
                "fatherAadhaar" to student.fatherAadhaar.filter { it.isDigit() },
                "phone1" to defaultPassword,
                "phone2" to student.phone2.filter { it.isDigit() },
                "photoUrl" to student.photoUrl.trim(),
                "teacherEmails" to classTeachers,
                "monthlyFee" to student.monthlyFee,
                "annualFee" to student.annualFee,
                "status" to "active",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            db.collection("userRoles").document(cleanEmail),
            mapOf(
                "email" to cleanEmail,
                "role" to AppRole.STUDENT.wire,
                "profileId" to studentId,
                "fullName" to student.fullName.trim(),
                "phone1" to defaultPassword,
                "assignedClasses" to listOf(student.className),
                "status" to "active",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            db.collection("feeLedgers").document(studentId),
            mapOf(
                "studentId" to studentId,
                "studentEmail" to cleanEmail,
                "studentName" to student.fullName.trim(),
                "admissionNo" to student.admissionNo.trim(),
                "className" to student.className,
                "teacherEmails" to classTeachers,
                "monthlyFee" to student.monthlyFee,
                "annualFee" to student.annualFee,
                "totalFee" to totalFee,
                "paidAmount" to 0.0,
                "installments" to initialInstallments,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
        Result.success(studentId)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "students")
        Result.failure(e)
    }

    suspend fun addTeacher(teacher: TeacherProfile): Result<String> = try {
        val cleanEmail = teacher.email.lowercase().trim()
        require(cleanEmail.contains("@")) { "Valid Teacher Gmail is required" }
        val teacherId = "tch_${UUID.randomUUID().toString().take(10)}"
        val batch = db.batch()
        batch.set(
            db.collection("teachers").document(teacherId),
            mapOf(
                "email" to cleanEmail,
                "empId" to teacher.empId.trim(),
                "fullName" to teacher.fullName.trim(),
                "phone1" to teacher.phone1.filter { it.isDigit() },
                "phone2" to teacher.phone2.filter { it.isDigit() },
                "assignedClasses" to teacher.assignedClasses,
                "subjects" to teacher.subjects,
                "classTeacherOf" to teacher.classTeacherOf,
                "qualification" to teacher.qualification.trim(),
                "aadhaarMasked" to StudentProfile.maskAadhaar(teacher.aadhaarMasked),
                "aadhaarEncrypted" to teacher.aadhaarMasked.filter { it.isDigit() },
                "joiningDate" to teacher.joiningDate.trim(),
                "salary" to teacher.salary,
                "status" to "active",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            db.collection("userRoles").document(cleanEmail),
            mapOf(
                "email" to cleanEmail,
                "role" to AppRole.TEACHER.wire,
                "profileId" to teacherId,
                "fullName" to teacher.fullName.trim(),
                "phone1" to teacher.phone1.filter { it.isDigit() },
                "assignedClasses" to teacher.assignedClasses,
                "status" to "active",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()

        // Sync existing students in assignedClasses so teacher can view them
        for (cls in teacher.assignedClasses) {
            val studentsInClass = db.collection("students").whereEqualTo("className", cls).get().await()
            for (doc in studentsInClass.documents) {
                doc.reference.update(
                    mapOf(
                        "teacherEmails" to FieldValue.arrayUnion(cleanEmail),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }
        Result.success(teacherId)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "teachers")
        Result.failure(e)
    }

    suspend fun addPrincipal(principal: PrincipalProfile): Result<String> = try {
        val cleanEmail = principal.email.lowercase().trim()
        require(cleanEmail.contains("@")) { "Valid Principal Gmail is required" }
        val principalId = "prn_${UUID.randomUUID().toString().take(10)}"
        val batch = db.batch()
        batch.set(
            db.collection("principals").document(principalId),
            mapOf(
                "email" to cleanEmail,
                "fullName" to principal.fullName.trim(),
                "empId" to principal.empId.trim(),
                "phone1" to principal.phone1.filter { it.isDigit() },
                "phone2" to principal.phone2.filter { it.isDigit() },
                "qualification" to principal.qualification.trim(),
                "status" to "active",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            db.collection("userRoles").document(cleanEmail),
            mapOf(
                "email" to cleanEmail,
                "role" to AppRole.PRINCIPAL.wire,
                "profileId" to principalId,
                "fullName" to principal.fullName.trim(),
                "phone1" to principal.phone1.filter { it.isDigit() },
                "assignedClasses" to emptyList<String>(),
                "status" to "active",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
        Result.success(principalId)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "principals")
        Result.failure(e)
    }

    suspend fun addStaff(staff: StaffProfile): Result<String> = try {
        val staffId = "stf_${UUID.randomUUID().toString().take(10)}"
        db.collection("staff").document(staffId).set(
            mapOf(
                "staffId" to staff.staffId.trim(),
                "fullName" to staff.fullName.trim(),
                "staffRole" to staff.staffRole.trim(),
                "phone1" to staff.phone1.filter { it.isDigit() },
                "phone2" to staff.phone2.filter { it.isDigit() },
                "address" to staff.address.trim(),
                "aadhaarMasked" to StudentProfile.maskAadhaar(staff.aadhaarMasked),
                "joiningDate" to staff.joiningDate.trim(),
                "salary" to staff.salary,
                "status" to "active",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(staffId)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "staff")
        Result.failure(e)
    }

    suspend fun setArchiveStatus(collection: String, docId: String, email: String?, archived: Boolean): Result<Unit> = try {
        val newStatus = if (archived) "archived" else "active"
        db.collection(collection).document(docId).update(
            mapOf("status" to newStatus, "updatedAt" to FieldValue.serverTimestamp())
        ).await()
        if (!email.isNullOrBlank()) {
            db.collection("userRoles").document(email.lowercase().trim()).update(
                mapOf("status" to newStatus, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "$collection/$docId")
        Result.failure(e)
    }

    suspend fun generateTeacherResetCode(student: StudentProfile, teacherName: String): Result<String> = try {
        val code = Random.nextInt(1000, 10000).toString()
        val expiresAt = System.currentTimeMillis() + (15 * 60 * 1000L)
        db.collection("passwordResets").document(student.id).set(
            mapOf(
                "studentId" to student.id,
                "studentEmail" to student.email.lowercase().trim(),
                "code" to code,
                "expiresAtMillis" to expiresAt,
                "generatedByEmail" to requireEmail(),
                "generatedByName" to teacherName,
                "used" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(code)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "passwordResets/${student.id}")
        Result.failure(e)
    }

    suspend fun verifyStudentResetCode(studentId: String, enteredCode: String): Result<Unit> = try {
        val cleanCode = enteredCode.filter { it.isDigit() }.take(4)
        require(cleanCode.length == 4) { "Enter the 4-digit code shown on your Teacher's phone" }
        db.collection("passwordResets").document(studentId).update(
            mapOf(
                "enteredCode" to cleanCode,
                "used" to true,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "passwordResets/$studentId")
        Result.failure(IllegalStateException("Invalid or expired 4-digit code. Ask your Teacher to generate a fresh code."))
    }

    suspend fun updateStudentPassword(studentId: String, newPassword: String): Result<Unit> = try {
        require(newPassword.trim().length >= 4) { "Password must be at least 4 characters" }
        db.collection("students").document(studentId).update(
            mapOf(
                "schoolPasswordHash" to newPassword.trim(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "students/$studentId")
        Result.failure(e)
    }
}
