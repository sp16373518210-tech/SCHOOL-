package com.example.app

object SchoolConfig {
    const val DEFAULT_SCHOOL_NAME = "SCHOOL APPLICATION"
    const val DEFAULT_TAGLINE = "LEARN • PRACTICE • GROW"
    const val BOOTSTRAPPED_DIRECTOR_EMAIL = "sp16373518210@gmail.com"
    const val DEFAULT_HELP_EMAIL = "sp16373518210@gmail.com"
    const val DEFAULT_SESSION = "2026-27"
    const val MAX_WRONG_PASSWORD_ATTEMPTS = 5
    const val LOCKOUT_DURATION_MS = 15 * 60 * 1000L

    val DEFAULT_CLASSES = (1..12).map { "Class $it" }

    val DEFAULT_REFUND_BULLETS = listOf(
        "Below ₹9,999: Fee once paid will not be refunded in any circumstances.",
        "₹9,999 and above: Refund only within 3 working days, with a valid reason, after applicable tax deduction + ₹999 administrative charge."
    )

    const val DEFAULT_ADMISSION_WELCOME_TEMPLATE =
        "Welcome to {schoolName}!\n" +
        "Admission Confirmed Successfully.\n" +
        "Student Name: {studentName}\n" +
        "Class: {className}\n" +
        "Admission / Reg. No.: {admissionNo}\n" +
        "Roll No.: {rollNo}\n" +
        "Login Gmail: {email}\n" +
        "Temporary Password: {tempPassword}\n" +
        "Please keep your credentials safe."
}
