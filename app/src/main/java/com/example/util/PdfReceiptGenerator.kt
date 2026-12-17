package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.model.FeePayment
import com.example.data.model.SchoolSettings
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.util.Locale

object PdfReceiptGenerator {

    fun generateAndOpenReceipt(
        context: Context,
        payment: FeePayment,
        settings: SchoolSettings
    ): Result<File> = try {
        val dir = File(context.cacheDir, "receipts").apply { mkdirs() }
        val safeNo = payment.receiptNo.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val file = File(dir, "Receipt_$safeNo.pdf")

        val doc = PdfDocument()
        // Standard A4 portrait @ 72 DPI: 595 x 842
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        drawReceiptPage(page.canvas, payment, settings)
        doc.finishPage(page)

        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val shareIntent = Intent.createChooser(
            Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            },
            "Save or Open Fee Receipt PDF"
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        try {
            context.startActivity(viewIntent)
        } catch (_: Exception) {
            context.startActivity(shareIntent)
        }
        Result.success(file)
    } catch (e: Exception) {
        Result.failure(e)
    }

    private fun formatCurrency(amount: Double): String {
        val nf = NumberFormat.getNumberInstance(Locale("en", "IN"))
        nf.maximumFractionDigits = 2
        return "₹ ${nf.format(amount)}"
    }

    private fun drawReceiptPage(canvas: Canvas, payment: FeePayment, settings: SchoolSettings) {
        val navy = Color.parseColor("#0A1D3D")
        val lime = Color.parseColor("#A3E635")
        val slateText = Color.parseColor("#0F172A")
        val mutedText = Color.parseColor("#64748B")
        val borderColor = Color.parseColor("#E2E8F0")
        val lightBg = Color.parseColor("#F8FAFC")
        val greenBg = Color.parseColor("#DCFCE7")
        val greenFg = Color.parseColor("#16A34A")

        canvas.drawColor(Color.WHITE)

        val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = slateText
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val normalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedText
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val cardStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = borderColor
            strokeWidth = 1f
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
        }

        // Top-left geometric logo mark
        fillPaint.color = navy
        canvas.drawRoundRect(RectF(44f, 44f, 70f, 70f), 6f, 6f, fillPaint)
        fillPaint.color = lime
        canvas.drawCircle(57f, 57f, 6f, fillPaint)

        // School Name & Address
        boldPaint.textSize = 15f
        boldPaint.color = navy
        canvas.drawText(settings.schoolName, 44f, 92f, boldPaint)

        normalPaint.textSize = 9.5f
        normalPaint.color = mutedText
        var leftY = 107f
        if (settings.gstin.isNotBlank()) {
            canvas.drawText("GSTIN: ${settings.gstin}", 44f, leftY, normalPaint)
            leftY += 13f
        }
        if (settings.address.isNotBlank()) {
            canvas.drawText(settings.address.take(55), 44f, leftY, normalPaint)
            leftY += 13f
        }
        if (settings.city.isNotBlank()) {
            canvas.drawText(settings.city.take(55), 44f, leftY, normalPaint)
            leftY += 13f
        }
        if (settings.officialEmail.isNotBlank()) {
            canvas.drawText("Email: ${settings.officialEmail}", 44f, leftY, normalPaint)
        }

        // Top-right RECEIPT box
        val receiptRect = RectF(365f, 44f, 551f, 128f)
        fillPaint.color = lightBg
        canvas.drawRoundRect(receiptRect, 10f, 10f, fillPaint)
        canvas.drawRoundRect(receiptRect, 10f, 10f, cardStroke)

        normalPaint.textAlign = Paint.Align.RIGHT
        normalPaint.textSize = 8.5f
        canvas.drawText("RECEIPT", 537f, 62f, normalPaint)
        boldPaint.textAlign = Paint.Align.RIGHT
        boldPaint.textSize = 13f
        boldPaint.color = slateText
        canvas.drawText(payment.receiptNo, 537f, 80f, boldPaint)
        normalPaint.textSize = 7f
        canvas.drawText(payment.receiptUuid.take(36), 537f, 93f, normalPaint)
        canvas.drawLine(380f, 101f, 537f, 101f, cardStroke)
        normalPaint.textSize = 9f
        canvas.drawText("Date:  ${payment.dateIso}", 537f, 117f, normalPaint)

        // Reset alignments
        normalPaint.textAlign = Paint.Align.LEFT
        boldPaint.textAlign = Paint.Align.LEFT

        // Divider
        canvas.drawLine(44f, 162f, 551f, 162f, cardStroke)

        // BILL TO & PAYMENT DETAILS side-by-side cards
        val billToRect = RectF(44f, 182f, 288f, 276f)
        val payDetRect = RectF(307f, 182f, 551f, 276f)
        fillPaint.color = lightBg
        canvas.drawRoundRect(billToRect, 10f, 10f, fillPaint)
        canvas.drawRoundRect(billToRect, 10f, 10f, cardStroke)
        canvas.drawRoundRect(payDetRect, 10f, 10f, fillPaint)
        canvas.drawRoundRect(payDetRect, 10f, 10f, cardStroke)

        // Accent vertical bars
        fillPaint.color = navy
        canvas.drawRect(58f, 198f, 60.5f, 212f, fillPaint)
        canvas.drawRect(321f, 198f, 323.5f, 212f, fillPaint)

        normalPaint.textSize = 8.5f
        normalPaint.color = mutedText
        canvas.drawText("BILL TO", 66f, 208f, normalPaint)
        canvas.drawText("PAYMENT DETAILS", 329f, 208f, normalPaint)

        boldPaint.textSize = 11.5f
        boldPaint.color = slateText
        canvas.drawText(payment.studentName.uppercase(Locale.US).take(28), 58f, 228f, boldPaint)
        normalPaint.textSize = 9.5f
        canvas.drawText("Adm: ${payment.admissionNo.ifBlank { payment.studentId }}", 58f, 244f, normalPaint)
        canvas.drawText(payment.studentAddress.ifBlank { payment.className }.take(34), 58f, 260f, normalPaint)

        canvas.drawText("Payment Method:", 321f, 232f, normalPaint)
        boldPaint.textAlign = Paint.Align.RIGHT
        boldPaint.textSize = 10f
        canvas.drawText(payment.paymentMethod, 537f, 232f, boldPaint)
        boldPaint.textAlign = Paint.Align.LEFT

        // Table Header (Navy)
        val tableHeaderRect = RectF(44f, 306f, 551f, 336f)
        fillPaint.color = navy
        canvas.drawRoundRect(tableHeaderRect, 8f, 8f, fillPaint)
        boldPaint.color = Color.WHITE
        boldPaint.textSize = 9.5f
        canvas.drawText("DESCRIPTION", 60f, 325f, boldPaint)
        boldPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText("AMOUNT", 535f, 325f, boldPaint)
        boldPaint.textAlign = Paint.Align.LEFT

        // Row 1: Description & Base Amount
        val rowTop = 338f
        boldPaint.color = slateText
        boldPaint.textSize = 10f
        canvas.drawText(payment.description.ifBlank { "${payment.className} - ${payment.paymentType}" }.take(48), 60f, rowTop + 22f, boldPaint)
        boldPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(formatCurrency(payment.baseAmount), 535f, rowTop + 22f, boldPaint)
        boldPaint.textAlign = Paint.Align.LEFT
        canvas.drawLine(44f, rowTop + 34f, 551f, rowTop + 34f, cardStroke)

        var nextRowY = rowTop + 34f
        if (payment.taxPercent > 0.0) {
            val halfTax = payment.taxPercent / 2.0
            normalPaint.color = mutedText
            normalPaint.textSize = 9.5f
            canvas.drawText("Tax ${payment.taxPercent.toInt()}% (SGST @ $halfTax% + CGST @ $halfTax%)", 72f, nextRowY + 22f, normalPaint)
            boldPaint.textAlign = Paint.Align.RIGHT
            boldPaint.color = slateText
            canvas.drawText(formatCurrency(payment.taxAmount), 535f, nextRowY + 22f, boldPaint)
            boldPaint.textAlign = Paint.Align.LEFT
            nextRowY += 34f
        }

        // Total Row (Navy)
        val totalRect = RectF(44f, nextRowY, 551f, nextRowY + 34f)
        fillPaint.color = navy
        canvas.drawRoundRect(totalRect, 8f, 8f, fillPaint)
        boldPaint.color = Color.WHITE
        boldPaint.textSize = 11f
        canvas.drawText("Total Amount", 60f, nextRowY + 21f, boldPaint)
        boldPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(formatCurrency(payment.amount), 535f, nextRowY + 21f, boldPaint)
        boldPaint.textAlign = Paint.Align.LEFT

        // Mint Payment Received Pill
        val pillTop = nextRowY + 50f
        val pillRect = RectF(330f, pillTop, 551f, pillTop + 34f)
        fillPaint.color = greenBg
        canvas.drawRoundRect(pillRect, 10f, 10f, fillPaint)
        val pillStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = greenFg
            strokeWidth = 1f
        }
        canvas.drawRoundRect(pillRect, 10f, 10f, pillStroke)
        boldPaint.color = greenFg
        boldPaint.textSize = 10.5f
        boldPaint.textAlign = Paint.Align.CENTER
        canvas.drawText("✓  Payment Received: ${formatCurrency(payment.amount)}", pillRect.centerX(), pillTop + 21f, boldPaint)
        boldPaint.textAlign = Paint.Align.LEFT

        // Thank You + RECEIVED BY signature block
        val footerTop = pillTop + 82f
        canvas.drawLine(44f, footerTop - 20f, 551f, footerTop - 20f, cardStroke)
        boldPaint.color = slateText
        boldPaint.textSize = 10.5f
        canvas.drawText("Thank you for your payment!", 44f, footerTop + 8f, boldPaint)
        normalPaint.color = mutedText
        normalPaint.textSize = 9.5f
        canvas.drawText("We appreciate your trust in ${settings.schoolName}.", 44f, footerTop + 24f, normalPaint)

        canvas.drawLine(390f, footerTop - 4f, 551f, footerTop - 4f, Paint().apply {
            color = slateText
            strokeWidth = 1f
        })
        boldPaint.textAlign = Paint.Align.RIGHT
        boldPaint.textSize = 10.5f
        canvas.drawText(payment.receivedByName.ifBlank { "Accounts Office" }, 551f, footerTop + 12f, boldPaint)
        normalPaint.textAlign = Paint.Align.RIGHT
        normalPaint.textSize = 8.5f
        canvas.drawText("RECEIVED BY", 551f, footerTop + 26f, normalPaint)
        boldPaint.textAlign = Paint.Align.LEFT
        normalPaint.textAlign = Paint.Align.LEFT

        // Refund Policy Box
        val policyTop = footerTop + 50f
        val policyRect = RectF(44f, policyTop, 551f, policyTop + 104f)
        fillPaint.color = lightBg
        canvas.drawRoundRect(policyRect, 10f, 10f, fillPaint)
        canvas.drawRoundRect(policyRect, 10f, 10f, cardStroke)

        boldPaint.color = slateText
        boldPaint.textSize = 9f
        boldPaint.textAlign = Paint.Align.CENTER
        canvas.drawText("Refund Policy", policyRect.centerX(), policyTop + 18f, boldPaint)
        boldPaint.textAlign = Paint.Align.LEFT

        normalPaint.textSize = 8f
        normalPaint.color = mutedText
        var py = policyTop + 34f
        settings.refundPolicyBullets.take(3).forEach { bullet ->
            canvas.drawText("• ${bullet.take(92)}", 60f, py, normalPaint)
            py += 14f
        }
        if (settings.city.isNotBlank()) {
            normalPaint.textAlign = Paint.Align.CENTER
            canvas.drawText(
                "Any legal dispute will be subject to ${settings.city} jurisdiction.",
                policyRect.centerX(),
                policyTop + 92f,
                normalPaint
            )
            normalPaint.textAlign = Paint.Align.LEFT
        }
    }
}
