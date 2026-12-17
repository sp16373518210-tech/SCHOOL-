package com.example.data.repository

import android.os.Build
import com.example.app.SchoolConfig
import com.example.data.cache.SchoolBrandingCache
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.AppRole
import com.example.data.model.AuditLogItem
import com.example.data.model.BridgeSecrets
import com.example.data.model.FeedbackItem
import com.example.data.model.HelpRequestItem
import com.example.data.model.LoginActivityItem
import com.example.data.model.SchoolSettings
import com.example.data.model.UserRoleEntry
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class AuthAndSettingsRepository(
    private val db: FirebaseFirestore,
    private val cache: SchoolBrandingCache,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUid(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Google Sign-In required.")

    private fun currentVerifiedEmail(): String =
        auth.currentUser?.email?.lowercase()?.trim().orEmpty()

    fun observeSchoolSettings(): Flow<SchoolSettings> =
        db.collection("settings").document("school")
            .snapshots()
            .map { snap ->
                val settings = if (snap.exists()) {
                    snap.toObject(SchoolSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: SchoolSettings()
                } else {
                    SchoolSettings()
                }
                cache.saveBranding(
                    schoolName = settings.schoolName,
                    tagline = settings.tagline,
                    logoUrl = settings.logoUrl,
                    helpEmail = settings.helpEmail
                )
                settings
            }
            .catch { error ->
                handleFirestoreError(error, OperationType.GET, "settings/school")
                throw error
            }

    suspend fun ensureDefaultSettingsIfDirector(): Result<Unit> = try {
        val email = currentVerifiedEmail()
        if (email == SchoolConfig.BOOTSTRAPPED_DIRECTOR_EMAIL) {
            val docRef = db.collection("settings").document("school")
            val snap = docRef.get().await()
            if (!snap.exists()) {
                docRef.set(SchoolSettings().toWriteMap()).await()
            }
            val roleRef = db.collection("userRoles").document(email)
            if (!roleRef.get().await().exists()) {
                roleRef.set(
                    mapOf(
                        "email" to email,
                        "role" to AppRole.DIRECTOR.wire,
                        "profileId" to "primary_director",
                        "fullName" to (auth.currentUser?.displayName ?: "Primary Director"),
                        "phone1" to "",
                        "assignedClasses" to emptyList<String>(),
                        "status" to "active",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            val dirRef = db.collection("directors").document("primary_director")
            if (!dirRef.get().await().exists()) {
                dirRef.set(
                    mapOf(
                        "email" to email,
                        "fullName" to (auth.currentUser?.displayName ?: "Primary Director"),
                        "title" to "Primary Director",
                        "phone1" to "",
                        "status" to "active",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "settings/school")
        Result.failure(e)
    }

    suspend fun resolveMyRole(): Result<Pair<AppRole, UserRoleEntry?>> = try {
        val email = currentVerifiedEmail()
        if (email.isBlank()) {
            return Result.success(AppRole.UNREGISTERED to null)
        }
        val roleSnap = db.collection("userRoles").document(email).get().await()
        val roleEntry = roleSnap.toObject(UserRoleEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        val settingsSnap = try {
            db.collection("settings").document("school").get().await()
                .toObject(SchoolSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        } catch (_: Exception) {
            null
        }
        val isCoDirector = settingsSnap?.coDirectorEmails?.any { it.equals(email, ignoreCase = true) } == true
        val isPrimaryDirector = email == SchoolConfig.BOOTSTRAPPED_DIRECTOR_EMAIL ||
            settingsSnap?.primaryDirectorEmail?.equals(email, ignoreCase = true) == true

        val resolvedRole = when {
            isPrimaryDirector || isCoDirector -> AppRole.DIRECTOR
            roleEntry != null && roleEntry.status == "active" -> AppRole.fromWire(roleEntry.role)
            else -> AppRole.UNREGISTERED
        }
        Result.success(resolvedRole to roleEntry)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.GET, "userRoles/${currentVerifiedEmail()}")
        Result.failure(e)
    }

    suspend fun saveSchoolSettings(settings: SchoolSettings): Result<Unit> = try {
        requireUid()
        db.collection("settings").document("school").set(settings.toWriteMap()).await()
        cache.saveBranding(
            schoolName = settings.schoolName,
            tagline = settings.tagline,
            logoUrl = settings.logoUrl,
            helpEmail = settings.helpEmail
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "settings/school")
        Result.failure(e)
    }

    fun observeBridgeSecrets(): Flow<BridgeSecrets> =
        db.collection("settings").document("bridgeSecrets")
            .snapshots()
            .map { snap ->
                if (snap.exists()) {
                    snap.toObject(BridgeSecrets::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: BridgeSecrets()
                } else {
                    BridgeSecrets()
                }
            }

    suspend fun getBridgeSecretsOnce(): BridgeSecrets? = try {
        val snap = db.collection("settings").document("bridgeSecrets").get().await()
        snap.toObject(BridgeSecrets::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
    } catch (_: Exception) {
        null
    }

    suspend fun saveBridgeSecrets(secrets: BridgeSecrets): Result<Unit> = try {
        requireUid()
        db.collection("settings").document("bridgeSecrets").set(secrets.toWriteMap()).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "settings/bridgeSecrets")
        Result.failure(e)
    }

    suspend fun addCoDirector(email: String, fullName: String, phone1: String, currentSettings: SchoolSettings): Result<Unit> = try {
        val cleanEmail = email.lowercase().trim()
        require(cleanEmail.contains("@")) { "Valid Gmail required" }
        val profileId = "dir_${UUID.randomUUID().toString().take(8)}"
        val batch = db.batch()
        batch.set(
            db.collection("directors").document(profileId),
            mapOf(
                "email" to cleanEmail,
                "fullName" to fullName.trim().ifBlank { "Co-Director" },
                "title" to "Co-Director",
                "phone1" to phone1.trim(),
                "status" to "active",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            db.collection("userRoles").document(cleanEmail),
            mapOf(
                "email" to cleanEmail,
                "role" to AppRole.DIRECTOR.wire,
                "profileId" to profileId,
                "fullName" to fullName.trim().ifBlank { "Co-Director" },
                "phone1" to phone1.trim(),
                "assignedClasses" to emptyList<String>(),
                "status" to "active",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        val updatedCoDirectors = (currentSettings.coDirectorEmails + cleanEmail).distinct()
        batch.set(
            db.collection("settings").document("school"),
            currentSettings.copy(coDirectorEmails = updatedCoDirectors).toWriteMap()
        )
        batch.commit().await()
        logAudit("ADD_CO_DIRECTOR", cleanEmail, "Added Co-Director $fullName ($cleanEmail)")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "directors")
        Result.failure(e)
    }

    suspend fun removeCoDirector(email: String, currentSettings: SchoolSettings): Result<Unit> = try {
        val cleanEmail = email.lowercase().trim()
        val updated = currentSettings.copy(
            coDirectorEmails = currentSettings.coDirectorEmails.filterNot { it.equals(cleanEmail, ignoreCase = true) }
        )
        db.collection("settings").document("school").set(updated.toWriteMap()).await()
        db.collection("userRoles").document(cleanEmail).update(
            mapOf("status" to "archived", "updatedAt" to FieldValue.serverTimestamp())
        ).await()
        logAudit("REMOVE_CO_DIRECTOR", cleanEmail, "Removed Co-Director access for $cleanEmail")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "settings/school")
        Result.failure(e)
    }

    suspend fun transferPrimaryDirector(newEmail: String, currentSettings: SchoolSettings): Result<Unit> = try {
        val cleanEmail = newEmail.lowercase().trim()
        require(cleanEmail.contains("@")) { "Valid Gmail required" }
        val batch = db.batch()
        batch.set(
            db.collection("userRoles").document(cleanEmail),
            mapOf(
                "email" to cleanEmail,
                "role" to AppRole.DIRECTOR.wire,
                "profileId" to "primary_director_${UUID.randomUUID().toString().take(6)}",
                "fullName" to "Primary Director",
                "phone1" to "",
                "assignedClasses" to emptyList<String>(),
                "status" to "active",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        val updatedCo = (currentSettings.coDirectorEmails + currentSettings.primaryDirectorEmail)
            .map { it.lowercase().trim() }
            .filterNot { it == cleanEmail }
            .distinct()
        batch.set(
            db.collection("settings").document("school"),
            currentSettings.copy(primaryDirectorEmail = cleanEmail, coDirectorEmails = updatedCo).toWriteMap()
        )
        batch.commit().await()
        logAudit("TRANSFER_PRIMARY_DIRECTOR", cleanEmail, "Transferred Primary Director to $cleanEmail")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "settings/school")
        Result.failure(e)
    }

    suspend fun recordLoginActivity(role: AppRole): Result<Unit> = try {
        val uid = requireUid()
        val email = currentVerifiedEmail()
        val device = "${Build.MANUFACTURER} ${Build.MODEL} (API ${Build.VERSION.SDK_INT})"
        db.collection("users").document(uid).collection("loginActivity").document().set(
            mapOf(
                "userId" to uid,
                "email" to email,
                "role" to role.wire,
                "deviceModel" to device.take(120),
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "users/loginActivity")
        Result.failure(e)
    }

    fun observeMyLoginActivity(): Flow<List<LoginActivityItem>> = flow {
        val uid = requireUid()
        db.collection("users").document(uid).collection("loginActivity")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(20)
            .snapshots()
            .map { it.toObjects(LoginActivityItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .collect { emit(it) }
    }

    suspend fun submitHelpRequest(email: String, name: String, phone: String, message: String): Result<Unit> = try {
        requireUid()
        db.collection("helpRequests").document().set(
            mapOf(
                "requesterEmail" to email.lowercase().trim(),
                "requesterName" to name.trim(),
                "phone" to phone.trim(),
                "message" to message.trim(),
                "status" to "Open",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != "" || true }
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "helpRequests")
        Result.failure(e)
    }

    fun observeHelpRequests(): Flow<List<HelpRequestItem>> =
        db.collection("helpRequests")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { it.toObjects(HelpRequestItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    suspend fun resolveHelpRequest(requestId: String): Result<Unit> = try {
        requireUid()
        db.collection("helpRequests").document(requestId).update(
            mapOf("status" to "Resolved", "updatedAt" to FieldValue.serverTimestamp())
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "helpRequests/$requestId")
        Result.failure(e)
    }

    suspend fun logAudit(action: String, targetId: String, details: String) {
        try {
            val email = currentVerifiedEmail().ifBlank { "system" }
            db.collection("auditLogs").document().set(
                mapOf(
                    "actorEmail" to email,
                    "action" to action,
                    "targetId" to targetId,
                    "details" to details.take(500),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "auditLogs")
        }
    }

    fun observeAuditLogs(): Flow<List<AuditLogItem>> =
        db.collection("auditLogs")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(100)
            .snapshots()
            .map { it.toObjects(AuditLogItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    suspend fun submitFeedback(senderName: String, category: String, message: String): Result<Unit> = try {
        requireUid()
        db.collection("feedback").document().set(
            mapOf(
                "senderEmail" to currentVerifiedEmail(),
                "senderName" to senderName.trim(),
                "category" to category.trim(),
                "message" to message.trim(),
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "feedback")
        Result.failure(e)
    }

    fun observeFeedback(): Flow<List<FeedbackItem>> =
        db.collection("feedback")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { it.toObjects(FeedbackItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
}
