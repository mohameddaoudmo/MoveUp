package com.moveup.semicolonltd.presentation.common

import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

object DateFormatter {

    fun formatMatchDate(dateString: String?): String {
        if (dateString.isNullOrEmpty()) return ""
        return try {
            // Input: "2026-05-07 00:00:00" or "2026-05-07"
            // We need to handle potentially both or just safe parsing
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
            // If the string contains time, we might need a different parser or substring
            // But let's assume the API returns "yyyy-MM-dd" or "yyyy-MM-dd HH:mm:ss"
            // If it's "yyyy-MM-dd HH:mm:ss", substring(0, 10) works
            val cleanDate = if (dateString.length >= 10) dateString.substring(0, 10) else dateString
            
            val date = parser.parse(cleanDate) ?: return dateString
            val formatter = SimpleDateFormat("EEE, d MMM yyyy", Locale.getDefault())
            formatter.format(date)
        } catch (e: Exception) {
            dateString
        }
    }

    fun formatMatchTime(timeString: String?): String {
        if (timeString.isNullOrEmpty()) return ""
        return try {
            // Input: "06:00:00"
            val parser = SimpleDateFormat("HH:mm:ss", Locale.ENGLISH)
            val date = parser.parse(timeString) ?: return timeString
            val formatter = SimpleDateFormat("h:mm a", Locale.getDefault())
            formatter.format(date)
        } catch (e: Exception) {
            timeString
        }
    }
}
