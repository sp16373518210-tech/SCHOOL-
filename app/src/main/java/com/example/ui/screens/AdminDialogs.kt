package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AppRole
import com.example.data.model.FeeLedger
import com.example.data.model.FeePayment
import com.example.data.model.PrincipalProfile
import com.example.data.model.SchoolSettings
import com.example.data.model.StaffProfile
import com.example.data.model.StudentProfile
import com.example.data.model.TeacherProfile
import com.example.data.model.TimetableSlot
import com.example.data.network.WhatsAppBridgeClient
import com.example.ui.theme.AppBackground
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeSoft
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.StatusBadFg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun TwoStepAddStudentDialog(
    classes: List<String>,
    existingStudents: List<StudentProfile>,
    onAdmit: (StudentProfile, List<Map<String, Any>>) -> Unit,
    onDismiss: () -> Unit
) {
    var step by remember { mutableIntStateOf(1) }
    var selectedClass by remember { mutableStateOf(classes.firstOrNull() ?: "Class 1") }
    var customClass by remember { mutableStateOf("") }

    val activeClass = customClass.trim().ifBlank { selectedClass }
    val yearStr = remember { SimpleDateFormat("yyyy", Locale.US).format(Date()) }
    val nextRoll = remember(activeClass, existingStudents) {
        (existingStudents.filter { it.className == activeClass }.maxOfOrNull { it.rollNo } ?: 0L) + 1L
    }
    val nextAdmNo = remember(existingStudents) {
        "ADM-$yearStr-${(existingStudents.size + 1).toString().padStart(4, '0')}"
    }

    var fullName by remember { mutableStateOf("") }
    var gmail by remember { mutableStateOf("") }
    var phone1 by remember { mutableStateOf("") }
    var phone2 by remember { mutableStateOf("") }
    var fatherName by remember { mutableStateOf("") }
    var motherName by remember { mutableStateOf("") }
    var stuAadhaar by remember { mutableStateOf("") }
    var fatherAadhaar by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Male") }
    var bloodGroup by remember { mutableStateOf("O+") }
    var address by remember { mutableStateOf("") }
    var monthlyFeeStr by remember { mutableStateOf("1000") }
    var annualFeeStr by remember { mutableStateOf("2000") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (step == 1) "Step 1/2: Select Class" else "Step 2/2: Student Admission",
                color = NavyPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (step == 1) {
                    Text(
                        "Choose the Class & Section first. Roll number and admission number are assigned automatically.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        classes.chunked(3).forEach { rowCls ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                rowCls.forEach { cls ->
                                    FilterChip(
                                        selected = selectedClass == cls && customClass.isBlank(),
                                        onClick = {
                                            selectedClass = cls
                                            customClass = ""
                                        },
                                        label = { Text(cls) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = customClass,
                        onValueChange = { customClass = it },
                        label = { Text("Or Custom Class/Section (e.g. Class 9-A)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Surface(color = LimeSoft, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Class: $activeClass • Roll #$nextRoll • $nextAdmNo", fontWeight = FontWeight.Bold, color = NavyPrimary)
                            Text("Default login password will be Phone Number 1.", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                    }
                    if (errorText != null) {
                        Text(errorText.orEmpty(), color = StatusBadFg, style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Student Full Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = gmail, onValueChange = { gmail = it }, label = { Text("Student Gmail * (for login)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone1, onValueChange = { phone1 = it }, label = { Text("Phone Number 1 (10-digit & Default Password) *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone2, onValueChange = { phone2 = it }, label = { Text("Phone Number 2 (Optional)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = fatherName, onValueChange = { fatherName = it }, label = { Text("Father's Full Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = motherName, onValueChange = { motherName = it }, label = { Text("Mother's Full Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(
                        value = stuAadhaar,
                        onValueChange = { if (it.filter(Char::isDigit).length <= 12) stuAadhaar = it.filter(Char::isDigit) },
                        label = { Text("Student Aadhaar (12 digits)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = fatherAadhaar,
                        onValueChange = { if (it.filter(Char::isDigit).length <= 12) fatherAadhaar = it.filter(Char::isDigit) },
                        label = { Text("Father Aadhaar (12 digits)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = dob, onValueChange = { dob = it }, label = { Text("DOB (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = bloodGroup, onValueChange = { bloodGroup = it }, label = { Text("Blood") }, singleLine = true, modifier = Modifier.weight(0.6f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Male", "Female", "Other").forEach { g ->
                            FilterChip(selected = gender == g, onClick = { gender = g }, label = { Text(g) })
                        }
                    }
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Full Address") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = monthlyFeeStr,
                            onValueChange = { monthlyFeeStr = it },
                            label = { Text("Monthly Fee ₹") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = annualFeeStr,
                            onValueChange = { annualFeeStr = it },
                            label = { Text("Annual Fee ₹") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (step == 1) {
                Button(
                    onClick = { step = 2 },
                    colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)
                ) { Text("Next: Admission Form", fontWeight = FontWeight.Bold) }
            } else {
                Button(
                    onClick = {
                        val digitsP1 = phone1.filter(Char::isDigit)
                        val cleanGmail = gmail.trim().lowercase()
                        when {
                            fullName.isBlank() -> errorText = "Student name is required."
                            !cleanGmail.contains("@") -> errorText = "Valid Gmail is required."
                            digitsP1.length < 10 -> errorText = "10-digit Phone Number 1 is required."
                            fatherName.isBlank() || motherName.isBlank() -> errorText = "Father & Mother names are required."
                            stuAadhaar.isNotBlank() && stuAadhaar.length != 12 -> errorText = "Student Aadhaar must be 12 digits."
                            fatherAadhaar.isNotBlank() && fatherAadhaar.length != 12 -> errorText = "Father Aadhaar must be 12 digits."
                            else -> {
                                val monthly = monthlyFeeStr.toDoubleOrNull() ?: 0.0
                                val annual = annualFeeStr.toDoubleOrNull() ?: 0.0
                                val total = (monthly * 12.0) + annual
                                val half = (total / 2.0)
                                val cal1 = Calendar.getInstance()
                                val cal2 = Calendar.getInstance().apply { add(Calendar.MONTH, 1) }
                                val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                                val installments = listOf(
                                    mapOf("title" to "Installment 1", "amount" to half, "dueDateIso" to fmt.format(cal1.time), "status" to "Pending"),
                                    mapOf("title" to "Installment 2", "amount" to (total - half), "dueDateIso" to fmt.format(cal2.time), "status" to "Pending")
                                )
                                onAdmit(
                                    StudentProfile(
                                        admissionNo = nextAdmNo,
                                        rollNo = nextRoll,
                                        className = activeClass,
                                        fullName = fullName.trim(),
                                        email = cleanGmail,
                                        dob = dob.trim(),
                                        gender = gender,
                                        bloodGroup = bloodGroup.trim(),
                                        address = address.trim(),
                                        fatherName = fatherName.trim(),
                                        motherName = motherName.trim(),
                                        studentAadhaar = stuAadhaar,
                                        fatherAadhaar = fatherAadhaar,
                                        phone1 = digitsP1.takeLast(10),
                                        phone2 = phone2.filter(Char::isDigit),
                                        monthlyFee = monthly,
                                        annualFee = annual
                                    ),
                                    installments
                                )
                            }
                        }
                    },
                    modifier = Modifier.testTag("confirm_admit_student"),
                    colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)
                ) { Text("Admit Student", fontWeight = FontWeight.Bold) }
            }
        },
        dismissButton = {
            if (step == 2) {
                TextButton(onClick = { step = 1 }) { Text("Back") }
            } else {
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )
}

@Composable
fun AddTeacherDialog(
    classes: List<String>,
    onAdd: (TeacherProfile) -> Unit,
    onDismiss: () -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var gmail by remember { mutableStateOf("") }
    var empId by remember { mutableStateOf("EMP-${(100..999).random()}") }
    var phone1 by remember { mutableStateOf("") }
    var phone2 by remember { mutableStateOf("") }
    var subjectsStr by remember { mutableStateOf("Mathematics, Science") }
    var qualification by remember { mutableStateOf("") }
    var aadhaar by remember { mutableStateOf("") }
    var salaryStr by remember { mutableStateOf("18000") }
    val selectedClasses = remember { mutableStateListOf<String>() }
    var classTeacherOf by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Teacher", color = NavyPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (err != null) Text(err.orEmpty(), color = StatusBadFg, style = MaterialTheme.typography.labelLarge)
                OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = gmail, onValueChange = { gmail = it }, label = { Text("Teacher Gmail *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = empId, onValueChange = { empId = it }, label = { Text("Employee ID *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone1, onValueChange = { phone1 = it }, label = { Text("Phone Number 1 *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone2, onValueChange = { phone2 = it }, label = { Text("Phone Number 2 (Optional)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Assigned Classes (Teacher ONLY sees students in selected classes):", style = MaterialTheme.typography.labelLarge, color = NavyPrimary)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    classes.forEach { cls ->
                        val picked = selectedClasses.contains(cls)
                        FilterChip(
                            selected = picked,
                            onClick = { if (picked) selectedClasses.remove(cls) else selectedClasses.add(cls) },
                            label = { Text(cls) }
                        )
                    }
                }
                OutlinedTextField(value = subjectsStr, onValueChange = { subjectsStr = it }, label = { Text("Subjects (comma separated)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = classTeacherOf, onValueChange = { classTeacherOf = it }, label = { Text("Class Teacher Of (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = qualification, onValueChange = { qualification = it }, label = { Text("Qualification") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = aadhaar,
                    onValueChange = { if (it.filter(Char::isDigit).length <= 12) aadhaar = it.filter(Char::isDigit) },
                    label = { Text("Aadhaar (12 digits)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(value = salaryStr, onValueChange = { salaryStr = it }, label = { Text("Monthly Salary ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val p1 = phone1.filter(Char::isDigit)
                    when {
                        fullName.isBlank() || !gmail.contains("@") || p1.length < 10 -> err = "Name, valid Gmail, and 10-digit phone are required."
                        selectedClasses.isEmpty() -> err = "Select at least one assigned class."
                        else -> onAdd(
                            TeacherProfile(
                                email = gmail.trim().lowercase(),
                                empId = empId.trim(),
                                fullName = fullName.trim(),
                                phone1 = p1.takeLast(10),
                                phone2 = phone2.filter(Char::isDigit),
                                assignedClasses = selectedClasses.toList(),
                                subjects = subjectsStr.split(",").map { it.trim() }.filter { it.isNotBlank() },
                                classTeacherOf = classTeacherOf.trim(),
                                qualification = qualification.trim(),
                                aadhaarMasked = aadhaar,
                                joiningDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()),
                                salary = salaryStr.toDoubleOrNull() ?: 0.0
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)
            ) { Text("Save Teacher", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun AddStaffDialog(
    onAdd: (StaffProfile) -> Unit,
    onDismiss: () -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var staffId by remember { mutableStateOf("STF-${(100..999).random()}") }
    var staffRole by remember { mutableStateOf("Clerk") }
    var phone1 by remember { mutableStateOf("") }
    var phone2 by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var aadhaar by remember { mutableStateOf("") }
    var salaryStr by remember { mutableStateOf("10000") }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Non-Teaching Staff", color = NavyPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (err != null) Text(err.orEmpty(), color = StatusBadFg, style = MaterialTheme.typography.labelLarge)
                OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = staffId, onValueChange = { staffId = it }, label = { Text("Staff ID *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Clerk", "Accountant", "Peon", "Guard", "Driver", "Cleaner").forEach { r ->
                        FilterChip(selected = staffRole == r, onClick = { staffRole = r }, label = { Text(r) })
                    }
                }
                OutlinedTextField(value = phone1, onValueChange = { phone1 = it }, label = { Text("Phone Number 1 *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone2, onValueChange = { phone2 = it }, label = { Text("Phone Number 2 (Optional)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = aadhaar, onValueChange = { if (it.filter(Char::isDigit).length <= 12) aadhaar = it.filter(Char::isDigit) }, label = { Text("Aadhaar (12 digits)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = salaryStr, onValueChange = { salaryStr = it }, label = { Text("Salary ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val p1 = phone1.filter(Char::isDigit)
                    if (fullName.isBlank() || p1.length < 10) {
                        err = "Name and 10-digit Phone 1 are required."
                    } else {
                        onAdd(
                            StaffProfile(
                                staffId = staffId.trim(),
                                fullName = fullName.trim(),
                                staffRole = staffRole,
                                phone1 = p1.takeLast(10),
                                phone2 = phone2.filter(Char::isDigit),
                                address = address.trim(),
                                aadhaarMasked = aadhaar,
                                joiningDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()),
                                salary = salaryStr.toDoubleOrNull() ?: 0.0
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)
            ) { Text("Save Staff", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun AddPrincipalDialog(
    onAdd: (PrincipalProfile) -> Unit,
    onDismiss: () -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var gmail by remember { mutableStateOf("") }
    var empId by remember { mutableStateOf("PRN-${(10..99).random()}") }
    var phone1 by remember { mutableStateOf("") }
    var qualification by remember { mutableStateOf("M.Ed, M.A.") }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Principal (Director Only)", color = NavyPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Principals can manage Teachers, Staff, and Students, and are strictly blocked from Director data.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                if (err != null) Text(err.orEmpty(), color = StatusBadFg, style = MaterialTheme.typography.labelLarge)
                OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Principal Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = gmail, onValueChange = { gmail = it }, label = { Text("Principal Gmail *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = empId, onValueChange = { empId = it }, label = { Text("Employee ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone1, onValueChange = { phone1 = it }, label = { Text("Phone Number *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = qualification, onValueChange = { qualification = it }, label = { Text("Qualification") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val p1 = phone1.filter(Char::isDigit)
                    if (fullName.isBlank() || !gmail.contains("@") || p1.length < 10) {
                        err = "Name, valid Gmail, and 10-digit Phone are required."
                    } else {
                        onAdd(
                            PrincipalProfile(
                                email = gmail.trim().lowercase(),
                                fullName = fullName.trim(),
                                empId = empId.trim(),
                                phone1 = p1.takeLast(10),
                                qualification = qualification.trim()
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)
            ) { Text("Add Principal", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun CollectFeeDialog(
    students: List<StudentProfile>,
    ledgers: List<FeeLedger>,
    teachers: List<TeacherProfile>,
    viewerRole: AppRole,
    viewerEmail: String,
    preselectedStudent: StudentProfile? = null,
    onCollect: (
        student: StudentProfile,
        ledger: FeeLedger?,
        amount: Double,
        paymentType: String,
        paymentMethod: String,
        dateIso: String,
        receivedByName: String,
        receivedByEmail: String,
        note: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val activeStudents = remember(students) { students.filter { it.status == "active" } }
    var searchStu by remember { mutableStateOf("") }
    var selectedStudent by remember { mutableStateOf(preselectedStudent ?: activeStudents.firstOrNull()) }
    var amountStr by remember { mutableStateOf("7000") }
    var paymentType by remember { mutableStateOf("Part 1 Fee Payment") }
    var paymentMethod by remember { mutableStateOf("Cash") }
    var dateIso by remember { mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())) }
    var note by remember { mutableStateOf("") }

    // Received By options (Teacher dropdown + Office counters + Custom)
    val receiverOptions = remember(teachers, viewerRole, viewerEmail) {
        val list = mutableListOf<Pair<String, String>>()
        list += "Director Counter" to viewerEmail
        list += "Principal Office" to viewerEmail
        list += "Accounts Office" to viewerEmail
        teachers.filter { it.status == "active" }.forEach { t ->
            list += t.fullName to t.email
        }
        list += "Custom Name..." to viewerEmail
        list
    }
    var selectedReceiverLabel by remember { mutableStateOf(if (viewerRole == AppRole.DIRECTOR) "Director Counter" else "Accounts Office") }
    var selectedReceiverEmail by remember { mutableStateOf(viewerEmail) }
    var customReceiverName by remember { mutableStateOf("") }
    var receiverMenuOpen by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Collect Fee Payment", color = NavyPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (err != null) Text(err.orEmpty(), color = StatusBadFg, style = MaterialTheme.typography.labelLarge)
                OutlinedTextField(
                    value = searchStu,
                    onValueChange = { searchStu = it },
                    label = { Text("Filter Student Name / Adm No") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                val filtered = remember(searchStu, activeStudents) {
                    if (searchStu.isBlank()) activeStudents.take(5)
                    else activeStudents.filter {
                        it.fullName.contains(searchStu, true) || it.admissionNo.contains(searchStu, true)
                    }.take(5)
                }
                filtered.forEach { stu ->
                    val picked = selectedStudent?.id == stu.id
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedStudent = stu },
                        shape = RoundedCornerShape(12.dp),
                        color = if (picked) LimeSoft else AppBackground,
                        border = BorderStroke(1.dp, if (picked) NavyPrimary else SoftBorder)
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(stu.fullName, fontWeight = FontWeight.Bold, color = TextPrimary)
                                Text("${stu.className} • ${stu.admissionNo}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            }
                            if (picked) Icon(Icons.Default.Check, contentDescription = null, tint = NavyPrimary)
                        }
                    }
                }

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text("Amount Paid (₹) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Payment Type:", style = MaterialTheme.typography.labelLarge, color = NavyPrimary)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Part 1 Fee Payment", "Part 2 Fee Payment", "Monthly Fee", "Annual Fee", "Exam Fee").forEach { pt ->
                        FilterChip(selected = paymentType == pt, onClick = { paymentType = pt }, label = { Text(pt) })
                    }
                }

                Text("Payment Method:", style = MaterialTheme.typography.labelLarge, color = NavyPrimary)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Cash", "UPI", "Bank Transfer", "Cheque").forEach { pm ->
                        FilterChip(selected = paymentMethod == pm, onClick = { paymentMethod = pm }, label = { Text(pm) })
                    }
                }

                // Received By Dropdown (Teacher / Counter) -> prints on Receipt PDF!
                Text("Received By (Printed on Receipt PDF):", style = MaterialTheme.typography.labelLarge, color = NavyPrimary)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { receiverMenuOpen = true },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SoftBorder),
                    color = AppBackground
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(selectedReceiverLabel, fontWeight = FontWeight.SemiBold, color = NavyPrimary)
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Received By")
                    }
                    DropdownMenu(expanded = receiverMenuOpen, onDismissRequest = { receiverMenuOpen = false }) {
                        receiverOptions.forEach { (label, email) ->
                            DropdownMenuItem(
                                text = { Text(label) },
                                onClick = {
                                    selectedReceiverLabel = label
                                    selectedReceiverEmail = email
                                    receiverMenuOpen = false
                                }
                            )
                        }
                    }
                }
                if (selectedReceiverLabel == "Custom Name...") {
                    OutlinedTextField(
                        value = customReceiverName,
                        onValueChange = { customReceiverName = it },
                        label = { Text("Enter Receiver Name *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedTextField(value = dateIso, onValueChange = { dateIso = it }, label = { Text("Date (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Note / Transaction Ref") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val stu = selectedStudent
                    val amt = amountStr.toDoubleOrNull() ?: 0.0
                    val receiverName = if (selectedReceiverLabel == "Custom Name...") customReceiverName.trim() else selectedReceiverLabel
                    when {
                        stu == null -> err = "Select a student first."
                        amt <= 0.0 -> err = "Enter a valid positive amount."
                        receiverName.isBlank() -> err = "Specify Received By name."
                        else -> {
                            val ledger = ledgers.firstOrNull { it.studentId == stu.id }
                            onCollect(stu, ledger, amt, paymentType, paymentMethod, dateIso.trim(), receiverName, selectedReceiverEmail, note)
                        }
                    }
                },
                modifier = Modifier.testTag("confirm_collect_fee"),
                colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)
            ) { Text("Collect & Generate PDF", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun DeclareHolidayDialog(
    onDeclare: (title: String, startIso: String, endIso: String, desc: String) -> Unit,
    onDismiss: () -> Unit
) {
    val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    var title by remember { mutableStateOf("") }
    var startIso by remember { mutableStateOf(today) }
    var endIso by remember { mutableStateOf(today) }
    var desc by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Declare School Holiday", color = NavyPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Holidays highlight on all Attendance Calendars and post an in-app Notice automatically.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Holiday Title *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = startIso, onValueChange = { startIso = it }, label = { Text("Start Date (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = endIso, onValueChange = { endIso = it }, label = { Text("End Date (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { if (title.isNotBlank()) onDeclare(title, startIso, endIso, desc) },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)
            ) { Text("Declare Holiday", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun PostNoticeDialog(
    classes: List<String>,
    authorName: String,
    onPost: (title: String, body: String, category: String, targetClass: String, authorName: String, dateIso: String) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("General") }
    var targetClass by remember { mutableStateOf("All Classes") }
    val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Post In-App Notice", color = NavyPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Delivered exclusively in-app (never via WhatsApp).", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Notice Title *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Notice Message *") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("General", "Exam", "Holiday", "Urgent").forEach { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                    }
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (listOf("All Classes") + classes).forEach { cls ->
                        FilterChip(selected = targetClass == cls, onClick = { targetClass = cls }, label = { Text(cls) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (title.isNotBlank() && body.isNotBlank()) onPost(title, body, category, targetClass, authorName, today) },
                enabled = title.isNotBlank() && body.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)
            ) { Text("Post Notice", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun AddTimetableSlotDialog(
    classes: List<String>,
    teachers: List<TeacherProfile>,
    onAdd: (TimetableSlot) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedClass by remember { mutableStateOf(classes.firstOrNull() ?: "Class 1") }
    var day by remember { mutableStateOf("Mon") }
    var startTime by remember { mutableStateOf("09:00 AM") }
    var endTime by remember { mutableStateOf("09:45 AM") }
    var subjectName by remember { mutableStateOf("") }
    var room by remember { mutableStateOf("Room 101") }
    var selectedTeacher by remember { mutableStateOf(teachers.firstOrNull()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Timetable Slot", color = NavyPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    classes.forEach { cls -> FilterChip(selected = selectedClass == cls, onClick = { selectedClass = cls }, label = { Text(cls) }) }
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach { d -> FilterChip(selected = day == d, onClick = { day = d }, label = { Text(d) }) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = startTime, onValueChange = { startTime = it }, label = { Text("Start") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = endTime, onValueChange = { endTime = it }, label = { Text("End") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = subjectName, onValueChange = { subjectName = it }, label = { Text("Subject *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = room, onValueChange = { room = it }, label = { Text("Room / Lab") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (teachers.isNotEmpty()) {
                    Text("Assign Teacher:", style = MaterialTheme.typography.labelLarge, color = NavyPrimary)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        teachers.filter { it.status == "active" }.forEach { t ->
                            FilterChip(selected = selectedTeacher?.id == t.id, onClick = { selectedTeacher = t }, label = { Text(t.fullName) })
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (subjectName.isNotBlank()) {
                        onAdd(
                            TimetableSlot(
                                className = selectedClass,
                                dayOfWeek = day,
                                startTime = startTime,
                                endTime = endTime,
                                subjectName = subjectName.trim(),
                                teacherName = selectedTeacher?.fullName ?: "Faculty",
                                teacherEmail = selectedTeacher?.email.orEmpty(),
                                room = room.trim()
                            )
                        )
                    }
                },
                enabled = subjectName.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)
            ) { Text("Save Slot", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun AddSubjectDialog(
    classes: List<String>,
    onAdd: (className: String, name: String, code: String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedClass by remember { mutableStateOf(classes.firstOrNull() ?: "Class 1") }
    var name by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Subject", color = NavyPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    classes.forEach { c -> FilterChip(selected = selectedClass == c, onClick = { selectedClass = c }, label = { Text(c) }) }
                }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Subject Name * (e.g. Physics)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Code (Optional, e.g. PHY-101)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onAdd(selectedClass, name, code) },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)
            ) { Text("Add Subject", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun WhatsAppWelcomeFallbackDialog(
    phone: String,
    message: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Send Admission Welcome", color = NavyPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "WhatsApp Bridge was not used or is offline. Send the English Welcome message directly via WhatsApp or copy it:",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Surface(color = AppBackground, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, SoftBorder)) {
                    Text(message, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                }
                if (copied) {
                    Text("Message copied to clipboard!", color = NavyPrimary, fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    WhatsAppBridgeClient.openWhatsAppFallback(context, phone, message)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)
            ) {
                Icon(Icons.Default.Send, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Open WhatsApp", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Row {
                OutlinedButton(onClick = {
                    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cb.setPrimaryClip(ClipData.newPlainText("Admission Welcome", message))
                    copied = true
                }) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Copy")
                }
                Spacer(Modifier.width(6.dp))
                TextButton(onClick = onDismiss) { Text("Close") }
            }
        }
    )
}
