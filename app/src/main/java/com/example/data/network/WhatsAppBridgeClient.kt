package com.example.data.network

import android.content.Context
import android.content.Intent
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class BridgeStatusResult(
    val online: Boolean,
    val whatsappConnected: Boolean,
    val phoneNumber: String = "",
    val qrDataUrl: String = "",
    val pairingCode: String = "",
    val message: String = ""
)

class WhatsAppBridgeClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .writeTimeout(12, TimeUnit.SECONDS)
        .build()

    private val jsonMedia = "application/json; charset=utf-8".toMediaType()

    suspend fun getStatus(baseUrl: String, apiKey: String): BridgeStatusResult = withContext(Dispatchers.IO) {
        val cleanUrl = baseUrl.trim().trimEnd('/')
        if (cleanUrl.isBlank()) {
            return@withContext BridgeStatusResult(false, false, message = "WhatsApp Bridge URL not configured.")
        }
        try {
            val req = Request.Builder()
                .url("$cleanUrl/status")
                .addHeader("x-api-key", apiKey.trim())
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    return@withContext BridgeStatusResult(false, false, message = "Bridge HTTP ${resp.code}")
                }
                val json = JSONObject(body)
                BridgeStatusResult(
                    online = true,
                    whatsappConnected = json.optBoolean("connected", false),
                    phoneNumber = json.optString("phone", ""),
                    qrDataUrl = json.optString("qr", ""),
                    pairingCode = json.optString("pairingCode", ""),
                    message = json.optString("status", "Ready")
                )
            }
        } catch (e: Exception) {
            BridgeStatusResult(false, false, message = e.localizedMessage ?: "Bridge offline")
        }
    }

    suspend fun requestPairingCode(baseUrl: String, apiKey: String, phone: String): Result<String> =
        withContext(Dispatchers.IO) {
            val cleanUrl = baseUrl.trim().trimEnd('/')
            if (cleanUrl.isBlank()) return@withContext Result.failure(IllegalStateException("Bridge URL missing"))
            try {
                val payload = JSONObject().put("phone", normalizeIndianPhone(phone)).toString()
                val req = Request.Builder()
                    .url("$cleanUrl/pair-code")
                    .addHeader("x-api-key", apiKey.trim())
                    .post(payload.toRequestBody(jsonMedia))
                    .build()
                client.newCall(req).execute().use { resp ->
                    val body = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) {
                        return@withContext Result.failure(IllegalStateException("HTTP ${resp.code}: $body"))
                    }
                    val code = JSONObject(body).optString("code", "")
                    if (code.isBlank()) Result.failure(IllegalStateException("No pairing code returned"))
                    else Result.success(code)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun disconnect(baseUrl: String, apiKey: String): Result<Unit> = withContext(Dispatchers.IO) {
        val cleanUrl = baseUrl.trim().trimEnd('/')
        if (cleanUrl.isBlank()) return@withContext Result.failure(IllegalStateException("Bridge URL missing"))
        try {
            val req = Request.Builder()
                .url("$cleanUrl/disconnect")
                .addHeader("x-api-key", apiKey.trim())
                .post("{}".toRequestBody(jsonMedia))
                .build()
            client.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) Result.success(Unit)
                else Result.failure(IllegalStateException("HTTP ${resp.code}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendLoginOtp(
        baseUrl: String,
        apiKey: String,
        registeredPhone: String,
        otp: String,
        schoolName: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val cleanUrl = baseUrl.trim().trimEnd('/')
        if (cleanUrl.isBlank()) {
            return@withContext Result.failure(IllegalStateException("WhatsApp Bridge is not configured"))
        }
        try {
            val payload = JSONObject()
                .put("phone", normalizeIndianPhone(registeredPhone))
                .put("otp", otp)
                .put("schoolName", schoolName)
                .toString()
            val req = Request.Builder()
                .url("$cleanUrl/send-otp")
                .addHeader("x-api-key", apiKey.trim())
                .post(payload.toRequestBody(jsonMedia))
                .build()
            client.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (resp.isSuccessful) Result.success(Unit)
                else Result.failure(IllegalStateException("Bridge error (${resp.code}): $body"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendAdmissionWelcome(
        baseUrl: String,
        apiKey: String,
        registeredPhone: String,
        messageText: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val cleanUrl = baseUrl.trim().trimEnd('/')
        if (cleanUrl.isBlank()) {
            return@withContext Result.failure(IllegalStateException("WhatsApp Bridge is not configured"))
        }
        try {
            val payload = JSONObject()
                .put("phone", normalizeIndianPhone(registeredPhone))
                .put("message", messageText)
                .toString()
            val req = Request.Builder()
                .url("$cleanUrl/send-welcome")
                .addHeader("x-api-key", apiKey.trim())
                .post(payload.toRequestBody(jsonMedia))
                .build()
            client.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (resp.isSuccessful) Result.success(Unit)
                else Result.failure(IllegalStateException("Bridge error (${resp.code}): $body"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        fun normalizeIndianPhone(raw: String): String {
            val digits = raw.filter { it.isDigit() }
            return when {
                digits.length == 10 -> "91$digits"
                digits.startsWith("0") && digits.length == 11 -> "91${digits.drop(1)}"
                else -> digits
            }
        }

        fun openWhatsAppFallback(context: Context, phone: String, message: String) {
            val normalized = normalizeIndianPhone(phone)
            val encoded = URLEncoder.encode(message, "UTF-8")
            val uri = Uri.parse("https://wa.me/$normalized?text=$encoded")
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }
}
