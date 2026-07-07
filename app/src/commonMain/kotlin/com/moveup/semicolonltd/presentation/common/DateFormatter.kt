package com.moveup.semicolonltd.presentation.common

/**
 * KMP-safe date/time formatter — no java.text.SimpleDateFormat or java.util.Locale.
 * Parses "yyyy-MM-dd" input and formats to a readable string.
 */
object DateFormatter {

    private val MONTH_NAMES = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )
    private val DAY_NAMES = arrayOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

    /**
     * Formats a date string "yyyy-MM-dd[ HH:mm:ss]" to "Mon, 7 May 2026".
     */
    fun formatMatchDate(dateString: String?): String {
        if (dateString.isNullOrEmpty()) return ""
        return try {
            // Take only the date part
            val cleanDate = if (dateString.length >= 10) dateString.substring(0, 10) else dateString
            val parts = cleanDate.split("-")
            val year = parts[0].toInt()
            val month = parts[1].toInt()       // 1-based
            val day = parts[2].toInt()

            // Compute day of week using Zeller's congruence (simple algorithm)
            val m = if (month < 3) month + 12 else month
            val y = if (month < 3) year - 1 else year
            val k = y % 100
            val j = y / 100
            val h = (day + (13 * (m + 1)) / 5 + k + k / 4 + j / 4 - 2 * j) % 7
            // h: 0=Sat,1=Sun,2=Mon,...,6=Fri → convert to 0=Sun
            val dayOfWeek = ((h + 6) % 7)

            val monthName = MONTH_NAMES.getOrElse(month - 1) { "" }
            val dayName = DAY_NAMES.getOrElse(dayOfWeek) { "" }
            "$dayName, $day $monthName $year"
        } catch (e: Exception) {
            dateString
        }
    }

    /**
     * Formats a time string "HH:mm:ss" to "6:00 AM" / "1:30 PM".
     */
    fun formatMatchTime(timeString: String?): String {
        if (timeString.isNullOrEmpty()) return ""
        return try {
            val parts = timeString.split(":")
            val hour24 = parts[0].toInt()
            val minute = parts.getOrNull(1) ?: "00"
            val ampm = if (hour24 < 12) "AM" else "PM"
            val hour12 = when {
                hour24 == 0 -> 12
                hour24 > 12 -> hour24 - 12
                else -> hour24
            }
            "$hour12:${minute.padStart(2, '0')} $ampm"
        } catch (e: Exception) {
            timeString
        }
    }
}
