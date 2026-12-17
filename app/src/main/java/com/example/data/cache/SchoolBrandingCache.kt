package com.example.data.cache

import android.content.Context
import com.example.app.SchoolConfig
import java.security.MessageDigest

class SchoolBrandingCache(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        "school_branding_cache",
        Context.MODE_PRIVATE
    )

    fun getSchoolName(): String =
        prefs.getString(KEY_SCHOOL_NAME, SchoolConfig.DEFAULT_SCHOOL_NAME)
            ?.takeIf { it.isNotBlank() } ?: SchoolConfig.DEFAULT_SCHOOL_NAME

    fun getTagline(): String =
        prefs.getString(KEY_TAGLINE, SchoolConfig.DEFAULT_TAGLINE)
            ?.takeIf { it.isNotBlank() } ?: SchoolConfig.DEFAULT_TAGLINE

    fun getLogoUrl(): String = prefs.getString(KEY_LOGO_URL, "") ?: ""

    fun getHelpEmail(): String =
        prefs.getString(KEY_HELP_EMAIL, SchoolConfig.DEFAULT_HELP_EMAIL)
            ?.takeIf { it.isNotBlank() } ?: SchoolConfig.DEFAULT_HELP_EMAIL

    fun saveBranding(schoolName: String, tagline: String, logoUrl: String, helpEmail: String) {
        prefs.edit()
            .putString(KEY_SCHOOL_NAME, schoolName.ifBlank { SchoolConfig.DEFAULT_SCHOOL_NAME })
            .putString(KEY_TAGLINE, tagline.ifBlank { SchoolConfig.DEFAULT_TAGLINE })
            .putString(KEY_LOGO_URL, logoUrl)
            .putString(KEY_HELP_EMAIL, helpEmail.ifBlank { SchoolConfig.DEFAULT_HELP_EMAIL })
            .apply()
    }

    fun getFailedAttempts(email: String): Int =
        prefs.getInt("attempts_${email.lowercase().trim()}", 0)

    fun getLockoutUntil(email: String): Long =
        prefs.getLong("lockout_${email.lowercase().trim()}", 0L)

    fun recordFailedAttempt(email: String): Pair<Int, Long> {
        val key = email.lowercase().trim()
        val next = getFailedAttempts(key) + 1
        var lockUntil = getLockoutUntil(key)
        if (next >= SchoolConfig.MAX_WRONG_PASSWORD_ATTEMPTS) {
            lockUntil = System.currentTimeMillis() + SchoolConfig.LOCKOUT_DURATION_MS
        }
        prefs.edit()
            .putInt("attempts_$key", next)
            .putLong("lockout_$key", lockUntil)
            .apply()
        return next to lockUntil
    }

    fun clearFailedAttempts(email: String) {
        val key = email.lowercase().trim()
        prefs.edit()
            .remove("attempts_$key")
            .remove("lockout_$key")
            .apply()
    }

    fun isSchoolGateVerified(email: String): Boolean =
        prefs.getBoolean("gate_ok_${email.lowercase().trim()}", false)

    fun setSchoolGateVerified(email: String, verified: Boolean) {
        prefs.edit()
            .putBoolean("gate_ok_${email.lowercase().trim()}", verified)
            .apply()
    }

    companion object {
        private const val KEY_SCHOOL_NAME = "school_name"
        private const val KEY_TAGLINE = "tagline"
        private const val KEY_LOGO_URL = "logo_url"
        private const val KEY_HELP_EMAIL = "help_email"

        fun hashPassword(raw: String): String {
            val digest = MessageDigest.getInstance("SHA-256")
            val bytes = digest.digest(raw.trim().toByteArray(Charsets.UTF_8))
            return bytes.joinToString("") { "%02x".format(it) }
        }

        fun verifyPassword(raw: String, storedHash: String): Boolean {
            val trimmed = raw.trim()
            if (trimmed.isEmpty() || storedHash.isBlank()) return false
            return trimmed == storedHash || hashPassword(trimmed) == storedHash
        }
    }
}
