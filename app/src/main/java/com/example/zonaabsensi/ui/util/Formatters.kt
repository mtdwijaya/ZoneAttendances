package com.example.zonaabsensi.ui.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Formatters {
    private val dateTimeFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))
    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))

    fun formatDateTime(millis: Long): String = dateTimeFormat.format(Date(millis))

    fun formatDate(millis: Long): String = dateFormat.format(Date(millis))

    fun formatDistance(meters: Float): String {
        return if (meters >= 1000f) {
            String.format(Locale("id", "ID"), "%.1f km", meters / 1000f)
        } else {
            String.format(Locale("id", "ID"), "%.0f m", meters)
        }
    }

    fun formatCoordinate(value: Double): String =
        String.format(Locale.US, "%.6f", value)
}
