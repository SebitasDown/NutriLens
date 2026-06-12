package com.nutrilens.project

import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.UIKit.UIDevice

class IOSPlatform: Platform {
    override val name: String = UIDevice.currentDevice.systemName() + " " + UIDevice.currentDevice.systemVersion
}

actual fun getPlatform(): Platform = IOSPlatform()

actual fun getCurrentFormattedDate(): String {
    val formatter = NSDateFormatter()
    formatter.locale = NSLocale(localeIdentifier = "es_ES")
    formatter.dateFormat = "EEEE, d 'de' MMMM 'de' yyyy"
    return formatter.stringFromDate(NSDate())
}

actual fun getTodayIsoDate(): String {
    val formatter = NSDateFormatter()
    formatter.dateFormat = "yyyy-MM-dd"
    return formatter.stringFromDate(NSDate())
}

actual fun getTimezoneOffset(): String {
    val tz = NSTimeZone.defaultTimeZone
    val seconds = tz.secondsFromGMT
    val totalMinutes = seconds / 60
    val hours = totalMinutes / 60
    val minutes = kotlin.math.abs(totalMinutes % 60)
    val sign = if (hours >= 0) "+" else "-"
    val absHours = kotlin.math.abs(hours)
    val h = absHours.toString().padStart(2, '0')
    val m = minutes.toString().padStart(2, '0')
    return "$sign$h:$m"
}