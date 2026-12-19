package com.example.util

import java.util.Calendar
import java.util.Locale

private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

fun String.toPersianDigits(): String {
    val sb = StringBuilder(length)
    for (ch in this) {
        if (ch in '0'..'9') {
            sb.append(persianDigits[ch - '0'])
        } else {
            sb.append(ch)
        }
    }
    return sb.toString()
}

fun Int.toPersian(): String = this.toString().toPersianDigits()

fun Long.toPersian(): String = this.toString().toPersianDigits()

fun Float.toPersianDecimal(decimals: Int = 1): String {
    val formatted = if (this % 1f == 0f) {
        this.toInt().toString()
    } else {
        String.format(Locale.US, "%.${decimals}f", this)
    }
    return formatted.toPersianDigits()
}

fun Double.toPersianFormatted(): String {
    val rounded = kotlin.math.round(this).toLong()
    return String.format(Locale.US, "%,d", rounded).toPersianDigits()
}

fun Int.toPersianGrouped(): String {
    return String.format(Locale.US, "%,d", this).toPersianDigits()
}

fun formatTimerPersian(totalSeconds: Int): String {
    val clamped = totalSeconds.coerceAtLeast(0)
    val mins = clamped / 60
    val secs = clamped % 60
    return String.format(Locale.US, "%02d:%02d", mins, secs).toPersianDigits()
}

fun String.normalizeDigitsToLatin(): String {
    val sb = StringBuilder(length)
    for (ch in this) {
        when (ch) {
            in '۰'..'۹' -> sb.append(('0' + (ch - '۰')))
            in '٠'..'٩' -> sb.append(('0' + (ch - '٠')))
            '٫' -> sb.append('.')
            else -> sb.append(ch)
        }
    }
    return sb.toString()
}

fun todayDateKey(): String {
    val cal = Calendar.getInstance()
    return String.format(
        Locale.US,
        "%04d-%02d-%02d",
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH) + 1,
        cal.get(Calendar.DAY_OF_MONTH)
    )
}

/**
 * Accurate Gregorian to Solar Hijri (Jalali / Shamsi) date converter.
 */
object JalaliDate {
    private val monthNames = arrayOf(
        "فروردین", "اردیبهشت", "خرداد",
        "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر",
        "دی", "بهمن", "اسفند"
    )

    data class DateParts(val year: Int, val month: Int, val day: Int) {
        val monthName: String get() = monthNames[(month - 1).coerceIn(0, 11)]
        fun formatShort(): String = "${day.toPersian()} $monthName"
        fun formatFull(): String = "${day.toPersian()} $monthName ${year.toPersian()}"
    }

    fun fromMillis(millis: Long): DateParts {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        return gregorianToJalali(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    private fun gregorianToJalali(gy: Int, gm: Int, gd: Int): DateParts {
        val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400) + gd + gdm[gm - 1]
        var jy = -1595 + (33 * (days / 12053))
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm: Int
        val jd: Int
        if (days < 186) {
            jm = 1 + (days / 31)
            jd = 1 + (days % 31)
        } else {
            jm = 7 + ((days - 186) / 30)
            jd = 1 + ((days - 186) % 30)
        }
        return DateParts(jy, jm, jd)
    }
}
