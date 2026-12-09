package com.example.zonaabsensi.util

import java.util.Calendar
import java.util.TimeZone

object DateUtils {
    fun startOfTodayLocal(): Long {
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    /** Midnight UTC for "today" in local calendar — cocok untuk Material DatePicker. */
    fun startOfTodayUtc(): Long {
        val local = Calendar.getInstance()
        return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(Calendar.YEAR, local.get(Calendar.YEAR))
            set(Calendar.MONTH, local.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, local.get(Calendar.DAY_OF_MONTH))
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun isOnOrAfterToday(utcOrLocalMillis: Long): Boolean {
        return utcOrLocalMillis >= startOfTodayUtc() ||
            utcOrLocalMillis >= startOfTodayLocal()
    }
}
