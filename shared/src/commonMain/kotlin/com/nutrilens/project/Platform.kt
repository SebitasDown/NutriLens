package com.nutrilens.project

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform

expect fun getCurrentFormattedDate(): String

expect fun getTodayIsoDate(): String

expect fun getTimezoneOffset(): String