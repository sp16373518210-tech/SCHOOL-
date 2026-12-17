package com.example.data.repository

import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.FeeLedger
import com.example.data.model.FeePayment
import com.example.data.model.SchoolSettings
import com.example.data.model.StudentProfile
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
import kotlin.math.roundToInt

class FinanceRepository(private val db: FirebaseFirestore) {

    fun observeAllLedgers(): Flow<List<FeeLedger>> =
        db.collection("feeLedgers").snapshots()
            .map { it.toObjects(FeeLedger::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeOwnLedger(email: String): Flow<FeeLedger?> =
        db.collection("feeLedgers").whereEqualTo("studentEmail", email.lowercase().trim()).snapshots()
            .map { it.toObjects(FeeLedger::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE).firstOrNull() }

    fun observeAllPayments(): Flow<List<FeePayment>> =
        db.collection("feePayments").snapshots()
            .map { it.toObjects(FeePayment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observePaymentsForStudent(email: String): Flow<List<FeePayment>> =
        db.collection("feePayments").whereEqualTo("studentEmail", email.lowercase().trim()).snapshots()
            .map { it.toObjects(FeePayment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observePaymentsCollectedByTeacher(email: String): Flow<List<FeePayment>> =
        db.collection("feePayments").whereEqualTo("receivedByEmail", email.lowercase().trim()).snapshots()
            .map { it.toObjects(FeePayment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    suspend fun recordPayment(
        student: StudentProfile,
        ledger: FeeLedger?,
        amount: Double,
        paymentType: String,
        paymentMethod: String,
        dateIso: String,
        receivedByName: String,
        receivedByEmail: String,
        note: String,
        settings: SchoolSettings
    ): Result<FeePayment> = try {
        require(amount > 0) { "Amount must be greater than zero" }
        val receiptId = "pay_${UUID.randomUUID().toString().take(10)}"
        val receiptUuid = UUID.randomUUID().toString()
        val dateCode = SimpleDateFormat("ddMM", Locale.US).format(Date())
        val seqCode = (100..999).random()
        val receiptNo = "RC${settings.session.filter { it.isDigit() }.take(4).ifBlank { "2627" }}-$dateCode-$seqCode"

        val taxPct = if (settings.taxEnabled) settings.taxPercent else 0.0
        val baseAmount = if (taxPct > 0) {
            ((amount / (1.0 + taxPct / 100.0)) * 100.0).roundToInt() / 100.0
        } else {
            amount
        }
        val taxAmount = ((amount - baseAmount) * 100.0).roundToInt() / 100.0
        val desc = "${student.className}_${settings.session} - $paymentType"

        val batch = db.batch()
        val paymentMap = mapOf(
            "receiptNo" to receiptNo,
            "receiptUuid" to receiptUuid,
            "studentId" to student.id,
            "studentEmail" to student.email.lowercase().trim(),
            "studentName" to student.fullName,
            "admissionNo" to student.admissionNo,
            "studentAddress" to student.address,
            "className" to student.className,
            "description" to desc,
            "amount" to amount,
            "baseAmount" to baseAmount,
            "taxAmount" to taxAmount,
            "taxPercent" to taxPct,
            "paymentType" to paymentType,
            "paymentMethod" to paymentMethod,
            "dateIso" to dateIso,
            "receivedByName" to receivedByName.trim(),
            "receivedByEmail" to receivedByEmail.lowercase().trim(),
            "note" to note.trim(),
            "createdAt" to FieldValue.serverTimestamp()
        )
        batch.set(db.collection("feePayments").document(receiptId), paymentMap)

        val currentPaid = ledger?.paidAmount ?: 0.0
        val newPaid = currentPaid + amount
        val totalFee = ledger?.totalFee ?: ((student.monthlyFee * 12.0) + student.annualFee).coerceAtLeast(newPaid)

        // Update pending installment statuses sequentially as payments cover them
        val existingInst = ledger?.parsedInstallments() ?: emptyList()
        var remainingCredit = newPaid
        val updatedInstallments = existingInst.map { inst ->
            val paid = remainingCredit >= inst.amount && inst.amount > 0
            if (paid) remainingCredit -= inst.amount
            mapOf(
                "title" to inst.title,
                "amount" to inst.amount,
                "dueDateIso" to inst.dueDateIso,
                "status" to if (paid) "Paid in full" else "Pending"
            )
        }

        if (ledger != null) {
            batch.update(
                db.collection("feeLedgers").document(student.id),
                mapOf(
                    "paidAmount" to newPaid,
                    "installments" to updatedInstallments,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        } else {
            batch.set(
                db.collection("feeLedgers").document(student.id),
                mapOf(
                    "studentId" to student.id,
                    "studentEmail" to student.email.lowercase().trim(),
                    "studentName" to student.fullName,
                    "admissionNo" to student.admissionNo,
                    "className" to student.className,
                    "teacherEmails" to student.teacherEmails,
                    "monthlyFee" to student.monthlyFee,
                    "annualFee" to student.annualFee,
                    "totalFee" to totalFee,
                    "paidAmount" to newPaid,
                    "installments" to updatedInstallments,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }

        batch.commit().await()
        Result.success(
            FeePayment(
                id = receiptId,
                receiptNo = receiptNo,
                receiptUuid = receiptUuid,
                studentId = student.id,
                studentEmail = student.email,
                studentName = student.fullName,
                admissionNo = student.admissionNo,
                studentAddress = student.address,
                className = student.className,
                description = desc,
                amount = amount,
                baseAmount = baseAmount,
                taxAmount = taxAmount,
                taxPercent = taxPct,
                paymentType = paymentType,
                paymentMethod = paymentMethod,
                dateIso = dateIso,
                receivedByName = receivedByName,
                receivedByEmail = receivedByEmail,
                note = note
            )
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "feePayments")
        Result.failure(e)
    }
}
