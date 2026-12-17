package com.example.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.data.model.FeePayment
import com.example.data.model.SchoolSettings
import com.example.data.model.StaffProfile
import com.example.data.model.StudentProfile
import com.example.data.model.TeacherProfile
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object BackupExporter {

    fun exportSchoolBackupJson(
        context: Context,
        settings: SchoolSettings,
        students: List<StudentProfile>,
        teachers: List<TeacherProfile>,
        staff: List<StaffProfile>,
        payments: List<FeePayment>
    ): Result<File> = try {
        val dir = File(context.filesDir, "exports").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
        val file = File(dir, "school_backup_$stamp.json")

        val root = JSONObject().apply {
            put("exportedAt", stamp)
            put("schoolName", settings.schoolName)
            put("session", settings.session)
            put("studentsCount", students.size)
            put("teachersCount", teachers.size)
            put("students", JSONArray(students.map { s ->
                JSONObject().apply {
                    put("admissionNo", s.admissionNo)
                    put("rollNo", s.rollNo)
                    put("className", s.className)
                    put("fullName", s.fullName)
                    put("email", s.email)
                    put("phone1", s.phone1)
                    put("fatherName", s.fatherName)
                    put("status", s.status)
                }
            }))
            put("teachers", JSONArray(teachers.map { t ->
                JSONObject().apply {
                    put("empId", t.empId)
                    put("fullName", t.fullName)
                    put("email", t.email)
                    put("phone1", t.phone1)
                    put("assignedClasses", JSONArray(t.assignedClasses))
                }
            }))
            put("staff", JSONArray(staff.map { st ->
                JSONObject().apply {
                    put("staffId", st.staffId)
                    put("fullName", st.fullName)
                    put("role", st.staffRole)
                    put("phone1", st.phone1)
                }
            }))
            put("payments", JSONArray(payments.map { p ->
                JSONObject().apply {
                    put("receiptNo", p.receiptNo)
                    put("studentName", p.studentName)
                    put("amount", p.amount)
                    put("receivedBy", p.receivedByName)
                    put("date", p.dateIso)
                }
            }))
        }

        file.writeText(root.toString(2))
        shareFile(context, file, "application/json", "Export School Backup (JSON)")
        Result.success(file)
    } catch (e: Exception) {
        Result.failure(e)
    }

    fun exportStudentsCsv(
        context: Context,
        students: List<StudentProfile>
    ): Result<File> = try {
        val dir = File(context.filesDir, "exports").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
        val file = File(dir, "students_export_$stamp.csv")

        val sb = StringBuilder()
        sb.appendLine("AdmissionNo,RollNo,Class,FullName,Gmail,Phone1,FatherName,MotherName,MonthlyFee,AnnualFee,Status")
        students.forEach { s ->
            sb.appendLine(
                listOf(
                    s.admissionNo, s.rollNo.toString(), s.className,
                    "\"${s.fullName.replace("\"", "'")}\"",
                    s.email, s.phone1,
                    "\"${s.fatherName.replace("\"", "'")}\"",
                    "\"${s.motherName.replace("\"", "'")}\"",
                    s.monthlyFee.toString(), s.annualFee.toString(), s.status
                ).joinToString(",")
            )
        }
        file.writeText(sb.toString())
        shareFile(context, file, "text/csv", "Export Students CSV")
        Result.success(file)
    } catch (e: Exception) {
        Result.failure(e)
    }

    private fun shareFile(context: Context, file: File, mime: String, title: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent.createChooser(
            Intent(Intent.ACTION_SEND).apply {
                type = mime
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            },
            title
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
