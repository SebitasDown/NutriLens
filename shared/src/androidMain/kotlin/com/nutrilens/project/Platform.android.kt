package com.nutrilens.project

import android.os.Build
import java.text.SimpleDateFormat
import java.util.Date

class AndroidPlatform : Platform {
    override val name: String = "Android ${Build.VERSION.SDK_INT}"
}

actual fun getPlatform(): Platform = AndroidPlatform()

actual fun getCurrentFormattedDate(): String {
    val formatter = SimpleDateFormat("EEEE, d 'de' MMMM 'de' yyyy", java.util.Locale("es", "ES"))
    return formatter.format(Date())
}

actual fun getTodayIsoDate(): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
    return formatter.format(Date())
}

actual fun getTimezoneOffset(): String {
    val tz = java.util.TimeZone.getDefault()
    val offsetMillis = tz.getOffset(Date().time)
    val totalMinutes = offsetMillis / 60000
    val hours = totalMinutes / 60
    val minutes = kotlin.math.abs(totalMinutes % 60)
    return String.format("%+03d:%02d", hours, minutes)
}