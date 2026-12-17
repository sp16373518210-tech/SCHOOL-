package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.app.SchoolConfig
import com.example.ui.auth.launchInteractiveGoogleSignIn
import com.example.ui.auth.signOutUser
import com.example.ui.components.NavyHeroCard
import com.example.ui.theme.AppBackground
import com.example.ui.theme.CardSurface
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeSoft
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.StatusBadBg
import com.example.ui.theme.StatusBadFg
import com.example.ui.theme.StatusWarnBg
import com.example.ui.theme.StatusWarnFg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.SessionResolutionState

@Composable
fun GoogleSignInScreen(
    schoolName: String,
    tagline: String,
    onSignedIn: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(Modifier.height(12.dp))

        NavyHeroCard(cornerRadius = 28.dp) {
            Column(modifier = Modifier.padding(6.dp)) {
                Surface(
                    modifier = Modifier.size(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.School, contentDescription = null, tint = NavyPrimary, modifier = Modifier.size(32.dp))
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = schoolName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = tagline,
                    style = MaterialTheme.typography.labelLarge,
                    color = LimeAccent,
                    letterSpacing = 1.2.sp
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Sign in with your registered School Gmail to access Director, Principal, Teacher, or Student portals.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(1.dp, SoftBorder)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Welcome Back",
                    style = MaterialTheme.typography.headlineSmall,
                    color = NavyPrimary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Verify your Gmail via Google Sign-In. Students can use their registered Phone Number as default password or a 4-digit Teacher reset code.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))

                if (errorMsg != null) {
                    Surface(
                        color = StatusBadBg,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        Text(
                            text = errorMsg.orEmpty(),
                            color = StatusBadFg,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        isLoading = true
                        errorMsg = null
                        launchInteractiveGoogleSignIn(
                            context = context,
                            credentialManager = credentialManager,
                            scope = scope,
                            onSuccess = {
                                isLoading = false
                                onSignedIn()
                            },
                            onCancelled = { isLoading = false },
                            onError = { msg ->
                                isLoading = false
                                errorMsg = msg
                            }
                        )
                    },
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("google_sign_in_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LimeAccent,
                        contentColor = NavyPrimary
                    )
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = NavyPrimary, strokeWidth = 2.5.dp)
                    } else {
                        Icon(Icons.Default.Email, contentDescription = null)
                        Spacer(Modifier.width(10.dp))
                        Text("Continue with Gmail", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            text = "Protected by 4-Tier Role Isolation & Firebase Security",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun SchoolSecurityGateScreen(
    gate: SessionResolutionState.SchoolSecurityGate,
    failedAttempts: Int,
    lockoutUntil: Long,
    gateMessage: String?,
    otpPending: Boolean,
    otpStatusNote: String?,
    onVerifyCredentials: (phone: String, password: String) -> Unit,
    onVerifyOtp: (otp: String) -> Unit,
    onResendOtp: () -> Unit,
    onTeacherResetSubmit: (code: String, newPwd: String, onDone: (Boolean, String) -> Unit) -> Unit,
    onSendHelpRequest: (phone: String, msg: String, onDone: (String) -> Unit) -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPwd by remember { mutableStateOf(false) }

    var otpInput by remember { mutableStateOf("") }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showTeacherResetDialog by remember { mutableStateOf(false) }

    val isLockedOut = lockoutUntil > System.currentTimeMillis() || failedAttempts >= SchoolConfig.MAX_WRONG_PASSWORD_ATTEMPTS
    val showHelpButton = isLockedOut || failedAttempts >= 3

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        NavyHeroCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(gate.settings.schoolName, style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text("Signed in: ${gate.email}", style = MaterialTheme.typography.labelSmall, color = LimeAccent)
                }
                IconButton(onClick = onSignOut) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Switch Gmail", tint = Color.White)
                }
            }
        }

        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(1.dp, SoftBorder)
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Verify School Credentials",
                    style = MaterialTheme.typography.headlineSmall,
                    color = NavyPrimary
                )
                Text(
                    text = "Enter your registered Phone Number 1 and Password (on admission, your default password is your registered phone number).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                if (gateMessage != null) {
                    Surface(color = StatusBadBg, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(gateMessage, color = StatusBadFg, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(12.dp))
                    }
                }
                if (otpStatusNote != null) {
                    Surface(color = StatusWarnBg, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(otpStatusNote, color = StatusWarnFg, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(12.dp))
                    }
                }

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Registered Phone Number") },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                if (gate.requiresPassword) {
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("School Password (Default = Phone No.)") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = { showPwd = !showPwd }) {
                                Icon(if (showPwd) Icons.Default.VisibilityOff else Icons.Default.Visibility, contentDescription = "Toggle password")
                            }
                        },
                        visualTransformation = if (showPwd) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )
                }

                Button(
                    onClick = { onVerifyCredentials(phone, password) },
                    enabled = !isLockedOut,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("verify_school_credentials_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = if (gate.requiresOtp) "Send 4-Digit WhatsApp OTP & Login" else "Verify & Enter Portal",
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (gate.studentProfile != null) {
                        TextButton(onClick = { showTeacherResetDialog = true }) {
                            Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Forgot Password (4-Digit Teacher Code)")
                        }
                    }
                    if (showHelpButton || gate.studentProfile == null) {
                        TextButton(
                            onClick = { showHelpDialog = true },
                            modifier = Modifier.testTag("help_forgot_password_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Help", color = StatusBadFg, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // 4-Box Animated WhatsApp OTP Modal
    if (otpPending) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Enter 4-Digit WhatsApp OTP") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Sent from Director's linked WhatsApp to your registered number ending in ${gate.registeredPhone.takeLast(4)}.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                    ) {
                        for (i in 0..3) {
                            val ch = otpInput.getOrNull(i)?.toString() ?: ""
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .border(2.dp, if (ch.isNotEmpty()) NavyPrimary else SoftBorder, RoundedCornerShape(12.dp))
                                    .background(if (ch.isNotEmpty()) LimeSoft else CardSurface, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(ch, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = NavyPrimary)
                            }
                        }
                    }
                    OutlinedTextField(
                        value = otpInput,
                        onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) otpInput = it },
                        label = { Text("4-Digit OTP") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    TextButton(onClick = onResendOtp) { Text("Resend OTP") }
                }
            },
            confirmButton = {
                Button(
                    onClick = { onVerifyOtp(otpInput) },
                    enabled = otpInput.length == 4,
                    colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)
                ) { Text("Verify OTP", fontWeight = FontWeight.Bold) }
            }
        )
    }

    // Teacher-Assisted 4-Digit Password Reset Dialog
    if (showTeacherResetDialog) {
        var codeInput by remember { mutableStateOf("") }
        var newPwd by remember { mutableStateOf("") }
        var confirmPwd by remember { mutableStateOf("") }
        var resetFeedback by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showTeacherResetDialog = false },
            title = { Text("Forgot Password • Teacher Code") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Contact your Teacher. Your Teacher will open your profile and tap 'Forget Password' to show a 4-digit code on their phone. Enter that code below to set a new password:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    if (resetFeedback != null) {
                        Text(resetFeedback.orEmpty(), color = StatusBadFg, style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedTextField(
                        value = codeInput,
                        onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) codeInput = it },
                        label = { Text("4-Digit Code from Teacher") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newPwd,
                        onValueChange = { newPwd = it },
                        label = { Text("New Password (min 4 chars)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = confirmPwd,
                        onValueChange = { confirmPwd = it },
                        label = { Text("Confirm New Password") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newPwd.trim().length < 4) {
                            resetFeedback = "Password must be at least 4 characters."
                        } else if (newPwd != confirmPwd) {
                            resetFeedback = "Passwords do not match."
                        } else {
                            onTeacherResetSubmit(codeInput, newPwd) { ok, msg ->
                                if (ok) showTeacherResetDialog = false else resetFeedback = msg
                            }
                        }
                    },
                    enabled = codeInput.length == 4,
                    colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)
                ) { Text("Set New Password", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showTeacherResetDialog = false }) { Text("Cancel") }
            }
        )
    }

    // 5-Attempt Help / Forgot Password Dialog
    if (showHelpDialog) {
        var helpMsg by remember { mutableStateOf("I need password unlock / reset assistance for ${gate.email}") }
        var helpSent by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text("School Help & Unlock Request") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "School Help Gmail: ${gate.settings.helpEmail}",
                        fontWeight = FontWeight.Bold,
                        color = NavyPrimary
                    )
                    OutlinedButton(
                        onClick = {
                            val mailto = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${gate.settings.helpEmail}"))
                            context.startActivity(mailto)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Email, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Email School Help Gmail")
                    }
                    OutlinedTextField(
                        value = helpMsg,
                        onValueChange = { helpMsg = it },
                        label = { Text("Message to School Admin Inbox") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (helpSent != null) {
                        Text(helpSent.orEmpty(), color = NavyPrimary, fontWeight = FontWeight.SemiBold)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { onSendHelpRequest(phone, helpMsg) { helpSent = it } },
                    colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)
                ) { Text("Send Request") }
            },
            dismissButton = {
                TextButton(onClick = { showHelpDialog = false }) { Text("Close") }
            }
        )
    }
}

@Composable
fun UnregisteredGmailScreen(
    email: String,
    helpEmail: String,
    onRetry: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val cm = remember { CredentialManager.create(context) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(1.dp, SoftBorder)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Gmail Not Registered", style = MaterialTheme.typography.headlineSmall, color = NavyPrimary)
                Text(
                    text = "$email is not yet registered in this school. Ask the Director, Principal, or Admission Office to admit/register this Gmail.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Text("Help Gmail: $helpEmail", style = MaterialTheme.typography.labelLarge, color = NavyPrimary)
                Button(
                    onClick = onRetry,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)
                ) { Text("Check Again", fontWeight = FontWeight.Bold) }
                OutlinedButton(
                    onClick = { signOutUser(cm, scope) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Switch Gmail Account") }
            }
        }
    }
}
