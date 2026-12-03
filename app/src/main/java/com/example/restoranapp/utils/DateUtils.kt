package com.example.restoranapp.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Utilitas pengolahan dan konversi tanggal dengan Zona Waktu Asia/Jakarta (WIB).
 */
object DateUtils {
    // Zona waktu standar laporan transaksi restoran (WIB)
    private val wibTimeZone: TimeZone = TimeZone.getTimeZone("Asia/Jakarta")

    // Formatter ISO-8601 UTC dari server (contoh: 2026-12-03T08:20:02Z)
    private fun getIsoFormat(): SimpleDateFormat {
        return SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
    }

    // Formatter ISO alternatif tanpa karakter Z
    private fun getIsoAltFormat(): SimpleDateFormat {
        return SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
    }

    // Formatter tanggal format YYYY-MM-DD zona waktu WIB
    private fun getDateFormatWib(): SimpleDateFormat {
        return SimpleDateFormat("yyyy-MM-dd", Locale("id", "ID")).apply {
            timeZone = wibTimeZone
        }
    }

    // Formatter jam HH:mm zona waktu WIB
    private fun getTimeFormatWib(): SimpleDateFormat {
        return SimpleDateFormat("HH:mm", Locale("id", "ID")).apply {
            timeZone = wibTimeZone
        }
    }

    // Formatter tanggal tampilan Indonesia (contoh: 03 Des 2026)
    private fun getDisplayDateFormatWib(): SimpleDateFormat {
        return SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).apply {
            timeZone = wibTimeZone
        }
    }

    // Formatter nama hari singkat (contoh: S, R, K, J, M)
    private fun getDayNameFormatWib(): SimpleDateFormat {
        return SimpleDateFormat("EEE", Locale("id", "ID")).apply {
            timeZone = wibTimeZone
        }
    }

    // Formatter tanggal angka dua digit (contoh: 03)
    private fun getDayNumFormatWib(): SimpleDateFormat {
        return SimpleDateFormat("dd", Locale("id", "ID")).apply {
            timeZone = wibTimeZone
        }
    }

    /**
     * Memparsing string ISO-8601 dari API menjadi objek Date.
     */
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

    /**
     * Mengonversi string timestamp ISO menjadi format tanggal YYYY-MM-DD WIB.
     */
    fun formatToWibDate(isoString: String?): String {
        val date = parseIsoToDate(isoString) ?: return ""
        return getDateFormatWib().format(date)
    }

    /**
     * Mengonversi string timestamp ISO menjadi format jam WIB (contoh: 15:20 WIB).
     */
    fun formatToWibTime(isoString: String?): String {
        val date = parseIsoToDate(isoString) ?: return ""
        return getTimeFormatWib().format(date) + " WIB"
    }

    /**
     * Mengonversi string timestamp ISO menjadi tanggal tampilan Indonesia (contoh: 03 Des 2026).
     */
    fun formatToWibDisplayDate(isoString: String?): String {
        val date = parseIsoToDate(isoString) ?: return ""
        return getDisplayDateFormatWib().format(date)
    }

    /**
     * Mengonversi objek Date menjadi string tanggal YYYY-MM-DD WIB.
     */
    fun formatDateToWibString(date: Date): String {
        return getDateFormatWib().format(date)
    }

    /**
     * Mengambil string tanggal hari ini dalam zona waktu WIB (YYYY-MM-DD).
     */
    fun getTodayWibString(): String {
        val calendar = Calendar.getInstance(wibTimeZone)
        return getDateFormatWib().format(calendar.time)
    }

    /**
     * Data holder item chip hari untuk statistik.
     */
    data class DayItem(
        val dayName: String,
        val dayNum: String,
        val dateString: String
    )

    /**
     * Menggenerasi daftar 7 hari terakhir dalam zona waktu WIB untuk chip pemilih tanggal.
     */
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
        // Iterasi 7 hari mundur dari tanggal acuan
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
