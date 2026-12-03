package com.example.restoranapp.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object DateUtils {
    private val wibTimeZone: TimeZone = TimeZone.getTimeZone("Asia/Jakarta")

    private fun getIsoFormat(): SimpleDateFormat {
        return SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
    }

    private fun getIsoAltFormat(): SimpleDateFormat {
        return SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
    }

    private fun getDateFormatWib(): SimpleDateFormat {
        return SimpleDateFormat("yyyy-MM-dd", Locale("id", "ID")).apply {
            timeZone = wibTimeZone
        }
    }

    private fun getTimeFormatWib(): SimpleDateFormat {
        return SimpleDateFormat("HH:mm", Locale("id", "ID")).apply {
            timeZone = wibTimeZone
        }
    }

    private fun getDisplayDateFormatWib(): SimpleDateFormat {
        return SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).apply {
            timeZone = wibTimeZone
        }
    }

    private fun getDayNameFormatWib(): SimpleDateFormat {
        return SimpleDateFormat("EEE", Locale("id", "ID")).apply {
            timeZone = wibTimeZone
        }
    }

    private fun getDayNumFormatWib(): SimpleDateFormat {
        return SimpleDateFormat("dd", Locale("id", "ID")).apply {
            timeZone = wibTimeZone
        }
    }

    fun parseIsoToDate(isoString: String?): Date? {
        if (isoString.isNullOrEmpty()) return null
        return try {
            getIsoFormat().parse(isoString)
        } catch (e: Exception) {
            try {
                getIsoAltFormat().parse(isoString)
            } catch (e2: Exception) {
                null
            }
        }
    }

    fun formatToWibDate(isoString: String?): String {
        val date = parseIsoToDate(isoString) ?: return ""
        return getDateFormatWib().format(date)
    }

    fun formatToWibTime(isoString: String?): String {
        val date = parseIsoToDate(isoString) ?: return ""
        return getTimeFormatWib().format(date) + " WIB"
    }

    fun formatToWibDisplayDate(isoString: String?): String {
        val date = parseIsoToDate(isoString) ?: return ""
        return getDisplayDateFormatWib().format(date)
    }

    fun formatDateToWibString(date: Date): String {
        return getDateFormatWib().format(date)
    }

    fun getTodayWibString(): String {
        val calendar = Calendar.getInstance(wibTimeZone)
        return getDateFormatWib().format(calendar.time)
    }

    data class DayItem(
        val dayName: String,
        val dayNum: String,
        val dateString: String
    )

    fun getRecentDaysWib(count: Int = 7, referenceDateString: String? = null): List<DayItem> {
        val calendar = Calendar.getInstance(wibTimeZone)
        if (!referenceDateString.isNullOrEmpty()) {
            try {
                val parsed = getDateFormatWib().parse(referenceDateString)
                if (parsed != null) {
                    calendar.time = parsed
                }
            } catch (ignored: Exception) { }
        }

        val list = mutableListOf<DayItem>()
        // Generate days ending at reference date
        for (i in (count - 1) downTo 0) {
            val cal = calendar.clone() as Calendar
            cal.add(Calendar.DAY_OF_YEAR, -i)
            val d = cal.time
            val dayName = getDayNameFormatWib().format(d).take(1).uppercase()
            val dayNum = getDayNumFormatWib().format(d)
            val dateStr = getDateFormatWib().format(d)
            list.add(DayItem(dayName, dayNum, dateStr))
        }
        return list
    }
}
