package com.hesapmakinesiplus.app.platform

import androidx.compose.runtime.Composable

/**
 * Abstraction for platform-specific OS actions (clipboard, feedback messages, store/share/mail
 * actions, and locale date formatting) shared by Compose Multiplatform screens.
 */
interface PlatformServices {
    fun copyToClipboard(label: String, text: String, feedbackMessage: String)
    fun showMessage(message: String)
    fun openStoreReview(fallbackMessage: String)
    fun shareText(subject: String, text: String, chooserTitle: String)
    fun openSupportEmail(email: String, subject: String, fallbackToast: String)
    fun formatHourMinute(timestampMillis: Long): String
    fun formatMonthDayHourMinute(timestampMillis: Long): String
    fun startOfTodayMillis(): Long
}

expect fun currentTimeMillis(): Long

@Composable
expect fun rememberPlatformServices(): PlatformServices
