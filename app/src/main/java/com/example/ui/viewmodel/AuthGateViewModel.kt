package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app.SchoolConfig
import com.example.data.cache.SchoolBrandingCache
import com.example.data.model.AppRole
import com.example.data.model.SchoolSettings
import com.example.data.model.StudentProfile
import com.example.data.model.UserRoleEntry
import com.example.data.network.WhatsAppBridgeClient
import com.example.data.repository.AuthAndSettingsRepository
import com.example.data.repository.DirectoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlin.random.Random

sealed interface SessionResolutionState {
    data object Loading : SessionResolutionState
    data class Verified(
        val role: AppRole,
        val roleEntry: UserRoleEntry?,
        val studentProfile: StudentProfile?,
        val settings: SchoolSettings
    ) : SessionResolutionState
    data class SchoolSecurityGate(
        val email: String,
        val role: AppRole,
        val roleEntry: UserRoleEntry?,
        val studentProfile: StudentProfile?,
        val settings: SchoolSettings,
        val registeredPhone: String,
        val requiresPassword: Boolean,
        val requiresOtp: Boolean
    ) : SessionResolutionState
    data class Unregistered(val email: String, val helpEmail: String) : SessionResolutionState
    data class Error(val message: String) : SessionResolutionState
}

class AuthGateViewModel(
    private val authRepo: AuthAndSettingsRepository,
    private val directoryRepo: DirectoryRepository,
    private val cache: SchoolBrandingCache,
    private val bridgeClient: WhatsAppBridgeClient,
    private val signedInEmail: String
) : ViewModel() {

    private val _state = MutableStateFlow<SessionResolutionState>(SessionResolutionState.Loading)
    val state: StateFlow<SessionResolutionState> = _state.asStateFlow()

    private val _gateMessage = MutableStateFlow<String?>(null)
    val gateMessage: StateFlow<String?> = _gateMessage.asStateFlow()

    private val _otpPending = MutableStateFlow(false)
    val otpPending: StateFlow<Boolean> = _otpPending.asStateFlow()

    private val _otpStatusNote = MutableStateFlow<String?>(null)
    val otpStatusNote: StateFlow<String?> = _otpStatusNote.asStateFlow()

    private val _failedAttempts = MutableStateFlow(cache.getFailedAttempts(signedInEmail))
    val failedAttempts: StateFlow<Int> = _failedAttempts.asStateFlow()

    private val _lockoutUntil = MutableStateFlow(cache.getLockoutUntil(signedInEmail))
    val lockoutUntil: StateFlow<Long> = _lockoutUntil.asStateFlow()

    private var generatedOtp: String = ""
    private var otpExpiresAt: Long = 0L
    private var otpVerifyAttempts: Int = 0

    init {
        refreshRole()
    }

    fun refreshRole() {
        viewModelScope.launch {
            _state.value = SessionResolutionState.Loading
            try {
                authRepo.ensureDefaultSettingsIfDirector()
                val settings = authRepo.observeSchoolSettings().firstOrNull() ?: SchoolSettings()
                val result = authRepo.resolveMyRole()
                if (result.isFailure) {
                    _state.value = SessionResolutionState.Error(
                        result.exceptionOrNull()?.localizedMessage ?: "Failed to verify school access."
                    )
                    return@launch
                }
                val (role, entry) = result.getOrThrow()
                if (role == AppRole.UNREGISTERED) {
                    _state.value = SessionResolutionState.Unregistered(signedInEmail, settings.helpEmail)
                    return@launch
                }

                val studentProfile = if (role == AppRole.STUDENT) {
                    directoryRepo.observeOwnStudent(signedInEmail).firstOrNull()
                } else null

                val regPhone = studentProfile?.phone1 ?: entry?.phone1.orEmpty()
                val needsPasswordGate = role == AppRole.STUDENT &&
                    settings.requireSchoolPassword &&
                    !cache.isSchoolGateVerified(signedInEmail)
                val needsOtpGate = settings.requireWhatsAppOtp &&
                    regPhone.isNotBlank() &&
                    !cache.isSchoolGateVerified(signedInEmail)

                if (needsPasswordGate || needsOtpGate) {
                    _state.value = SessionResolutionState.SchoolSecurityGate(
                        email = signedInEmail,
                        role = role,
                        roleEntry = entry,
                        studentProfile = studentProfile,
                        settings = settings,
                        registeredPhone = regPhone,
                        requiresPassword = needsPasswordGate,
                        requiresOtp = needsOtpGate
                    )
                } else {
                    authRepo.recordLoginActivity(role)
                    _state.value = SessionResolutionState.Verified(role, entry, studentProfile, settings)
                }
            } catch (e: Exception) {
                _state.value = SessionResolutionState.Error(e.localizedMessage ?: "Failed to load session.")
            }
        }
    }

    fun verifySchoolPasswordAndMaybeSendOtp(enteredPhone: String, enteredPassword: String) {
        val current = _state.value as? SessionResolutionState.SchoolSecurityGate ?: return
        val now = System.currentTimeMillis()
        if (_lockoutUntil.value > now) {
            val minsLeft = ((_lockoutUntil.value - now) / 60000L).coerceAtLeast(1L)
            _gateMessage.value = "Too many wrong attempts. Locked for ~$minsLeft min. Tap Help / Forgot Password below."
            return
        }

        // Verify registered phone if provided/required
        val expectedPhone = current.registeredPhone.filter { it.isDigit() }.takeLast(10)
        val inputPhone = enteredPhone.filter { it.isDigit() }.takeLast(10)
        if (expectedPhone.isNotBlank() && inputPhone != expectedPhone) {
            recordFailure("Phone number does not match your registered school number.")
            return
        }

        if (current.requiresPassword) {
            val stored = current.studentProfile?.schoolPasswordHash
                ?: current.registeredPhone.filter { it.isDigit() }.takeLast(10)
            if (!SchoolBrandingCache.verifyPassword(enteredPassword, stored)) {
                recordFailure("Wrong school password.")
                return
            }
        }

        cache.clearFailedAttempts(signedInEmail)
        _failedAttempts.value = 0
        _lockoutUntil.value = 0L

        if (current.requiresOtp) {
            sendOtpToRegisteredPhone(current)
        } else {
            completeGate(current)
        }
    }

    private fun recordFailure(baseMsg: String) {
        val (attempts, lockUntil) = cache.recordFailedAttempt(signedInEmail)
        _failedAttempts.value = attempts
        _lockoutUntil.value = lockUntil
        val remaining = (SchoolConfig.MAX_WRONG_PASSWORD_ATTEMPTS - attempts).coerceAtLeast(0)
        _gateMessage.value = when {
            remaining == 0 -> "Account temporarily locked after 5 wrong attempts. Use Help or Teacher Reset Code."
            attempts >= 3 -> "$baseMsg $remaining attempt(s) remaining."
            else -> baseMsg
        }
    }

    private fun sendOtpToRegisteredPhone(gate: SessionResolutionState.SchoolSecurityGate) {
        viewModelScope.launch {
            val secrets = authRepo.getBridgeSecretsOnce()
            val bridgeUrl = secrets?.whatsappBridgeUrl.orEmpty()
            val apiKey = secrets?.whatsappBridgeApiKey.orEmpty()
            val status = bridgeClient.getStatus(bridgeUrl, apiKey)

            if (!status.online || !status.whatsappConnected) {
                _otpStatusNote.value = "WhatsApp Bridge is currently offline (${status.message}). " +
                    "Fallback enabled so verified Gmail accounts are not locked out."
                completeGate(gate)
                return@launch
            }

            generatedOtp = Random.nextInt(1000, 10000).toString()
            otpExpiresAt = System.currentTimeMillis() + (5 * 60 * 1000L)
            otpVerifyAttempts = 0

            val sent = bridgeClient.sendLoginOtp(
                baseUrl = bridgeUrl,
                apiKey = apiKey,
                registeredPhone = gate.registeredPhone,
                otp = generatedOtp,
                schoolName = gate.settings.schoolName
            )
            if (sent.isSuccess) {
                _otpPending.value = true
                _otpStatusNote.value = "4-digit OTP sent via WhatsApp to registered mobile ending in ${gate.registeredPhone.takeLast(4)}."
            } else {
                _otpStatusNote.value = "WhatsApp OTP delivery unavailable (${sent.exceptionOrNull()?.message}). Verified Gmail fallback allowed."
                completeGate(gate)
            }
        }
    }

    fun verifyOtpCode(enteredOtp: String) {
        val current = _state.value as? SessionResolutionState.SchoolSecurityGate ?: return
        if (System.currentTimeMillis() > otpExpiresAt) {
            _gateMessage.value = "OTP expired. Tap Resend OTP."
            return
        }
        otpVerifyAttempts++
        if (otpVerifyAttempts > 3) {
            _otpPending.value = false
            _gateMessage.value = "Maximum 3 OTP attempts exceeded. Please request a fresh OTP."
            return
        }
        if (enteredOtp.trim() == generatedOtp) {
            _otpPending.value = false
            completeGate(current)
        } else {
            _gateMessage.value = "Invalid 4-digit OTP (${3 - otpVerifyAttempts} tries left)."
        }
    }

    fun resendOtp() {
        val current = _state.value as? SessionResolutionState.SchoolSecurityGate ?: return
        sendOtpToRegisteredPhone(current)
    }

    fun verifyTeacherResetCodeAndSetPassword(enteredCode: String, newPassword: String, onDone: (Boolean, String) -> Unit) {
        val current = _state.value as? SessionResolutionState.SchoolSecurityGate ?: run {
            onDone(false, "Session not ready.")
            return
        }
        val stu = current.studentProfile ?: run {
            onDone(false, "Teacher 4-digit reset is for student accounts.")
            return
        }
        viewModelScope.launch {
            val verifyRes = directoryRepo.verifyStudentResetCode(stu.id, enteredCode)
            if (verifyRes.isFailure) {
                onDone(false, verifyRes.exceptionOrNull()?.message ?: "Invalid 4-digit code.")
                return@launch
            }
            val pwdRes = directoryRepo.updateStudentPassword(stu.id, newPassword)
            if (pwdRes.isSuccess) {
                cache.clearFailedAttempts(signedInEmail)
                _failedAttempts.value = 0
                _lockoutUntil.value = 0L
                val updatedStu = stu.copy(schoolPasswordHash = newPassword.trim())
                completeGate(current.copy(studentProfile = updatedStu))
                onDone(true, "New password saved! Signing you in...")
            } else {
                onDone(false, pwdRes.exceptionOrNull()?.message ?: "Could not update password.")
            }
        }
    }

    fun sendHelpRequest(phone: String, message: String, onResult: (String) -> Unit) {
        viewModelScope.launch {
            val res = authRepo.submitHelpRequest(signedInEmail, signedInEmail.substringBefore("@"), phone, message)
            onResult(if (res.isSuccess) "Unlock / Reset request sent to School Admin Help Inbox." else "Could not send request.")
        }
    }

    private fun completeGate(gate: SessionResolutionState.SchoolSecurityGate) {
        cache.setSchoolGateVerified(signedInEmail, true)
        viewModelScope.launch {
            authRepo.recordLoginActivity(gate.role)
        }
        _state.value = SessionResolutionState.Verified(gate.role, gate.roleEntry, gate.studentProfile, gate.settings)
    }

    fun clearGateMessage() {
        _gateMessage.value = null
    }
}
