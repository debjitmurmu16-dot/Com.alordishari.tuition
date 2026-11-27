package com.example.core

import android.content.Context
import android.content.Intent
import android.net.Uri
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * Immutable calendar date in Asia/Kolkata (IST) compatible with Android minSdk 24+
 * without requiring core library desugaring.
 */
data class IstDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..31
) : Comparable<IstDate> {

    override fun toString(): String =
        String.format(Locale.ENGLISH, "%04d-%02d-%02d", year, month, day)

    override fun compareTo(other: IstDate): Int {
        if (year != other.year) return year.compareTo(other.year)
        if (month != other.month) return month.compareTo(other.month)
        return day.compareTo(other.day)
    }

    /**
     * Adds exact calendar months (e.g., 10 Jan -> 10 Feb, 31 Jan -> 28/29 Feb).
     */
    fun plusMonths(monthsToAdd: Int): IstDate {
        val totalMonths = (year * 12 + (month - 1)) + monthsToAdd
        val targetYear = Math.floorDiv(totalMonths, 12)
        val targetMonth = Math.floorMod(totalMonths, 12) + 1
        val maxDay = daysInMonth(targetYear, targetMonth)
        return IstDate(targetYear, targetMonth, day.coerceAtMost(maxDay))
    }

    fun plusDays(daysToAdd: Int): IstDate {
        val cal = Calendar.getInstance(AppConstants.IST_TIMEZONE, Locale.ENGLISH).apply {
            clear()
            set(year, month - 1, day, 12, 0, 0)
            add(Calendar.DAY_OF_YEAR, daysToAdd)
        }
        return IstDate(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun toStartOfDayEpochMillis(): Long {
        val cal = Calendar.getInstance(AppConstants.IST_TIMEZONE, Locale.ENGLISH).apply {
            clear()
            set(year, month - 1, day, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    companion object {
        private val MONTH_NAMES = arrayOf(
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
        )

        fun parse(isoDate: String): IstDate? {
            val parts = isoDate.trim().split("-")
            if (parts.size != 3) return null
            val y = parts[0].toIntOrNull() ?: return null
            val m = parts[1].toIntOrNull() ?: return null
            val d = parts[2].toIntOrNull() ?: return null
            if (m !in 1..12) return null
            val maxD = daysInMonth(y, m)
            if (d !in 1..maxD) return null
            return IstDate(y, m, d)
        }

        fun daysInMonth(year: Int, month: Int): Int {
            return when (month) {
                1, 3, 5, 7, 8, 10, 12 -> 31
                4, 6, 9, 11 -> 30
                2 -> if (isLeapYear(year)) 29 else 28
                else -> 30
            }
        }

        fun isLeapYear(year: Int): Boolean {
            return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)
        }

        fun formatDisplay(date: IstDate): String {
            val monthStr = MONTH_NAMES.getOrElse(date.month - 1) { "Jan" }
            return String.format(Locale.ENGLISH, "%02d %s %04d", date.day, monthStr, date.year)
        }

        fun daysBetween(start: IstDate, end: IstDate): Long {
            val diffMillis = end.toStartOfDayEpochMillis() - start.toStartOfDayEpochMillis()
            // IST has no DST transitions (constant UTC+5:30), so 86_400_000L ms == 1 exact day.
            return Math.floorDiv(diffMillis, 86_400_000L)
        }
    }
}

object AppConstants {
    const val ACADEMY_NAME = "ALOR DISHARI ENGLISH TUITION"
    const val ACADEMY_SHORT_NAME = "ALOR DISHARI"
    const val TAGLINE_EN = "Start with a Dream, Finish with a Future."
    const val TAGLINE_BN = "স্বপ্ন দিয়ে শুরু, ভবিষ্যৎ দিয়ে শেষ।"

    const val MENTOR_NAME = "Bhajahari Gorai"
    const val MENTOR_QUALIFICATION = "M.A., B.Ed."
    val MENTOR_QUALIFICATIONS = listOf("M.A.", "B.Ed.")
    const val MENTOR_ROLE_EN = "Founder & Lead English Mentor"
    const val MENTOR_ROLE_BN = "প্রতিষ্ঠাতা ও প্রধান ইংরেজি শিক্ষক"
    const val CENTRE_LOCATION = "Jamtora, Kamalpur"
    const val GOOGLE_MAPS_URL = "https://maps.app.goo.gl/AfKqRVsYqC2uA5rz5"
    const val OFFICIAL_PHONE_1 = "8145614076"
    const val OFFICIAL_PHONE_2 = "7908523487"
    const val WHATSAPP_URL = "https://wa.me/918145614076"
    const val UPI_ID = "bhajaharigorai8@okhdfcbank"

    const val BOOTSTRAPPED_ADMIN_EMAIL = "murmusanjitkumar493@gmail.com"

    const val CLASS_XI_XII_WHATSAPP_MESSAGE =
        "Hello Sir, I am interested in joining ALOR DISHARI English Tuition for Class XI–XII. Please share the available courses, fees, schedule and admission details."

    const val CLASSES_V_IX_ANNOUNCEMENT_EN =
        "Admissions for Classes V–IX will begin on 5 December 2026."
    const val CLASSES_V_IX_ANNOUNCEMENT_BN =
        "পঞ্চম থেকে নবম শ্রেণির ভর্তি ৫ ডিসেম্বর ২০২৬ থেকে শুরু হবে।"

    val IST_TIMEZONE: TimeZone = TimeZone.getTimeZone("Asia/Kolkata")
    val CLASSES_V_IX_OPEN_DATE: IstDate = IstDate(2026, 12, 5)
    val CLASSES_V_IX_OPEN_EPOCH_MILLIS: Long = CLASSES_V_IX_OPEN_DATE.toStartOfDayEpochMillis()

    fun nowEpochMillis(): Long = System.currentTimeMillis()

    fun todayIst(nowMillis: Long = nowEpochMillis()): IstDate {
        val cal = Calendar.getInstance(IST_TIMEZONE, Locale.ENGLISH).apply {
            timeInMillis = nowMillis
        }
        return IstDate(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun areClassesVToIxAdmissionsOpen(nowMillis: Long = nowEpochMillis()): Boolean {
        return nowMillis >= CLASSES_V_IX_OPEN_EPOCH_MILLIS
    }

    data class CountdownParts(
        val isOpen: Boolean,
        val days: Long,
        val hours: Long,
        val minutes: Long,
        val seconds: Long
    )

    fun getClassesVToIxCountdown(nowMillis: Long = nowEpochMillis()): CountdownParts {
        if (nowMillis >= CLASSES_V_IX_OPEN_EPOCH_MILLIS) {
            return CountdownParts(isOpen = true, days = 0, hours = 0, minutes = 0, seconds = 0)
        }
        val totalSeconds = ((CLASSES_V_IX_OPEN_EPOCH_MILLIS - nowMillis) / 1000L).coerceAtLeast(0L)
        val days = totalSeconds / 86400L
        val hours = (totalSeconds % 86400L) / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return CountdownParts(false, days, hours, minutes, seconds)
    }

    /**
     * SHAKTIMAN COURSE exact 1-calendar-month validity in Asia/Kolkata.
     * Example: 10 January -> 10 February; 31 January -> 28 February (29 in leap year).
     */
    fun calculateShaktimanExpiryDate(activationDate: IstDate = todayIst()): IstDate {
        return activationDate.plusMonths(1)
    }

    /**
     * Separate Membership Card validity using admin-configurable days policy.
     */
    fun calculateMembershipExpiryDate(
        issueDate: IstDate = todayIst(),
        validityDays: Int
    ): IstDate {
        return issueDate.plusDays(validityDays.coerceAtLeast(1))
    }

    fun formatIsoDateForDisplay(isoDate: String): String {
        if (isoDate.isBlank()) return "—"
        val parsed = IstDate.parse(isoDate) ?: return isoDate
        return IstDate.formatDisplay(parsed)
    }

    data class ValiditySnapshot(
        val active: Boolean,
        val expired: Boolean,
        val expiringSoon: Boolean,
        val daysRemaining: Long
    )

    fun evaluateValidity(
        status: String,
        expiryDateIso: String,
        today: IstDate = todayIst()
    ): ValiditySnapshot {
        if (status != "ACTIVE" || expiryDateIso.isBlank()) {
            return ValiditySnapshot(
                active = false,
                expired = status == "EXPIRED",
                expiringSoon = false,
                daysRemaining = 0
            )
        }
        val expiry = IstDate.parse(expiryDateIso)
            ?: return ValiditySnapshot(false, true, false, 0)
        val daysLeft = IstDate.daysBetween(today, expiry)
        return if (daysLeft < 0) {
            ValiditySnapshot(active = false, expired = true, expiringSoon = false, daysRemaining = 0)
        } else {
            ValiditySnapshot(
                active = true,
                expired = false,
                expiringSoon = daysLeft <= 5,
                daysRemaining = daysLeft
            )
        }
    }

    fun maskPhoneNumber(rawPhone: String): String {
        val digits = rawPhone.filter { it.isDigit() }
        if (digits.length < 4) return "+91 **********"
        val last4 = digits.takeLast(4)
        return "+91 ******$last4"
    }

    fun openWhatsAppEnquiry(context: Context, message: String = CLASS_XI_XII_WHATSAPP_MESSAGE) {
        val encoded = Uri.encode(message)
        val url = "$WHATSAPP_URL?text=$encoded"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openPhoneDialer(context: Context, phoneNumber: String) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phoneNumber")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openGoogleMapsDirections(context: Context) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(GOOGLE_MAPS_URL)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }
}
