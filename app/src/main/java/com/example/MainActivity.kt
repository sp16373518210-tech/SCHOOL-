package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.app.configureAppCheck
import com.example.data.cache.SchoolBrandingCache
import com.example.data.firebase.FirestoreProvider
import com.example.data.model.AppRole
import com.example.data.network.WhatsAppBridgeClient
import com.example.data.repository.AcademicsRepository
import com.example.data.repository.AiTutorRepository
import com.example.data.repository.AuthAndSettingsRepository
import com.example.data.repository.DirectoryRepository
import com.example.data.repository.FinanceRepository
import com.example.ui.auth.attemptSilentAutoSignIn
import com.example.ui.auth.authStateFlow
import com.example.ui.auth.signOutUser
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.GoogleSignInScreen
import com.example.ui.screens.SchoolSecurityGateScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StudentDashboardScreen
import com.example.ui.screens.TeacherDashboardScreen
import com.example.ui.screens.UnregisteredGmailScreen
import com.example.ui.theme.AppBackground
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SchoolAppTheme
import com.example.ui.theme.StatusBadFg
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.AuthGateViewModel
import com.example.ui.viewmodel.SchoolWorkspaceViewModel
import com.example.ui.viewmodel.SessionResolutionState
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Initialize Firebase & App Check FIRST before edge-to-edge / setContent / ViewModels
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        setContent {
            SchoolAppTheme {
                SchoolAppRoot()
            }
        }
    }
}

@Composable
private fun SchoolAppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val cache = remember { SchoolBrandingCache(context) }
    val db = remember { FirestoreProvider.get(context) }
    val bridgeClient = remember { WhatsAppBridgeClient() }
    val authRepo = remember { AuthAndSettingsRepository(db, cache, Firebase.auth) }
    val directoryRepo = remember { DirectoryRepository(db, Firebase.auth) }
    val academicsRepo = remember { AcademicsRepository(db, Firebase.auth) }
    val financeRepo = remember { FinanceRepository(db) }
    val aiTutorRepo = remember { AiTutorRepository() }
    val credentialManager = remember { CredentialManager.create(context) }

    var splashDone by rememberSaveable { mutableStateOf(false) }

    if (!splashDone) {
        SplashScreen(
            schoolName = cache.getSchoolName(),
            tagline = cache.getTagline(),
            onSplashFinished = { splashDone = true }
        )
        return
    }

    val firebaseUser by remember { Firebase.auth.authStateFlow() }
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    var autoSignInAttempted by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(firebaseUser) {
        if (firebaseUser == null && !autoSignInAttempted) {
            autoSignInAttempted = true
            attemptSilentAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                scope = scope,
                onSuccess = {},
                onNoSession = {}
            )
        }
    }

    val activeUser = firebaseUser
    if (activeUser == null) {
        GoogleSignInScreen(
            schoolName = cache.getSchoolName(),
            tagline = cache.getTagline(),
            onSignedIn = {}
        )
        return
    }

    val uid = activeUser.uid
    val signedInEmail = activeUser.email?.lowercase()?.trim().orEmpty()

    key(uid) {
        val gateVm: AuthGateViewModel = viewModel(
            key = "gate_$uid",
            factory = viewModelFactory {
                initializer {
                    AuthGateViewModel(
                        authRepo = authRepo,
                        directoryRepo = directoryRepo,
                        cache = cache,
                        bridgeClient = bridgeClient,
                        signedInEmail = signedInEmail
                    )
                }
            }
        )

        val sessionState by gateVm.state.collectAsStateWithLifecycle()
        val failedAttempts by gateVm.failedAttempts.collectAsStateWithLifecycle()
        val lockoutUntil by gateVm.lockoutUntil.collectAsStateWithLifecycle()
        val gateMessage by gateVm.gateMessage.collectAsStateWithLifecycle()
        val otpPending by gateVm.otpPending.collectAsStateWithLifecycle()
        val otpStatusNote by gateVm.otpStatusNote.collectAsStateWithLifecycle()

        val performSignOut: () -> Unit = {
            cache.setSchoolGateVerified(signedInEmail, false)
            signOutUser(credentialManager, scope)
        }

        when (val st = sessionState) {
            SessionResolutionState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize().background(AppBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = NavyPrimary)
                        Spacer(Modifier.height(12.dp))
                        Text("Loading ${cache.getSchoolName()}...", color = TextSecondary)
                    }
                }
            }

            is SessionResolutionState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize().background(AppBackground).padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Connection Error", style = MaterialTheme.typography.headlineSmall, color = StatusBadFg)
                        Text(st.message, textAlign = TextAlign.Center, color = TextSecondary)
                        Button(
                            onClick = { gateVm.refreshRole() },
                            colors = ButtonDefaults.buttonColors(containerColor = LimeAccent, contentColor = NavyPrimary)
                        ) { Text("Retry", fontWeight = FontWeight.Bold) }
                        OutlinedButton(onClick = performSignOut) { Text("Switch Gmail") }
                    }
                }
            }

            is SessionResolutionState.Unregistered -> {
                UnregisteredGmailScreen(
                    email = st.email,
                    helpEmail = st.helpEmail,
                    onRetry = { gateVm.refreshRole() }
                )
            }

            is SessionResolutionState.SchoolSecurityGate -> {
                SchoolSecurityGateScreen(
                    gate = st,
                    failedAttempts = failedAttempts,
                    lockoutUntil = lockoutUntil,
                    gateMessage = gateMessage,
                    otpPending = otpPending,
                    otpStatusNote = otpStatusNote,
                    onVerifyCredentials = { ph, pwd -> gateVm.verifySchoolPasswordAndMaybeSendOtp(ph, pwd) },
                    onVerifyOtp = { otp -> gateVm.verifyOtpCode(otp) },
                    onResendOtp = { gateVm.resendOtp() },
                    onTeacherResetSubmit = { code, newPwd, onDone ->
                        gateVm.verifyTeacherResetCodeAndSetPassword(code, newPwd, onDone)
                    },
                    onSendHelpRequest = { ph, msg, onDone -> gateVm.sendHelpRequest(ph, msg, onDone) },
                    onSignOut = performSignOut
                )
            }

            is SessionResolutionState.Verified -> {
                val workspaceVm: SchoolWorkspaceViewModel = viewModel(
                    key = "workspace_${uid}_${st.role.wire}",
                    factory = viewModelFactory {
                        initializer {
                            SchoolWorkspaceViewModel(
                                role = st.role,
                                userEmail = signedInEmail,
                                authRepo = authRepo,
                                directoryRepo = directoryRepo,
                                academicsRepo = academicsRepo,
                                financeRepo = financeRepo,
                                aiTutorRepo = aiTutorRepo,
                                bridgeClient = bridgeClient
                            )
                        }
                    }
                )

                when (st.role) {
                    AppRole.DIRECTOR, AppRole.PRINCIPAL -> AdminDashboardScreen(
                        vm = workspaceVm,
                        onSignOut = performSignOut
                    )
                    AppRole.TEACHER -> TeacherDashboardScreen(
                        vm = workspaceVm,
                        onSignOut = performSignOut
                    )
                    AppRole.STUDENT -> StudentDashboardScreen(
                        vm = workspaceVm,
                        onSignOut = performSignOut
                    )
                    AppRole.UNREGISTERED -> UnregisteredGmailScreen(
                        email = signedInEmail,
                        helpEmail = cache.getHelpEmail(),
                        onRetry = { gateVm.refreshRole() }
                    )
                }
            }
        }
    }
}
