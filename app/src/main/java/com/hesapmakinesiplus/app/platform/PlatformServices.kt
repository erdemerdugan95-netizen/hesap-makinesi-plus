package com.hesapmakinesiplus.app.platform

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Abstraction for platform-specific OS actions (clipboard, feedback messages, store/share/mail
 * intents, and locale date formatting) ahead of Kotlin Multiplatform extraction.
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

/**
 * Android adapter preserving existing ClipboardManager, Toast, Intent, SimpleDateFormat,
 * and Calendar behaviors without modifying current screen implementations.
 */
class AndroidPlatformServices(private val context: Context) : PlatformServices {

    override fun copyToClipboard(label: String, text: String, feedbackMessage: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
        showMessage(feedbackMessage)
    }

    override fun showMessage(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    override fun openStoreReview(fallbackMessage: String) {
        val pkg = context.packageName
        try {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (_: ActivityNotFoundException) {
            showMessage(fallbackMessage)
        }
    }

    override fun shareText(subject: String, text: String, chooserTitle: String) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(
            Intent.createChooser(shareIntent, chooserTitle)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    override fun openSupportEmail(email: String, subject: String, fallbackToast: String) {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:$email")
            putExtra(Intent.EXTRA_SUBJECT, subject)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            showMessage(fallbackToast)
        }
    }

    override fun formatHourMinute(timestampMillis: Long): String =
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestampMillis))

    override fun formatMonthDayHourMinute(timestampMillis: Long): String =
        SimpleDateFormat("dd.MM HH:mm", Locale.getDefault()).format(Date(timestampMillis))

    override fun startOfTodayMillis(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
}
