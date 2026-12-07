package com.hesapmakinesiplus.app.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.remember
import kotlinx.cinterop.ExperimentalForeignApi
import platform.CoreGraphics.CGRectMake
import platform.Foundation.NSCalendar
import platform.Foundation.NSCharacterSet
import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.NSString
import platform.Foundation.NSURL
import platform.Foundation.URLQueryAllowedCharacterSet
import platform.Foundation.create
import platform.Foundation.currentLocale
import platform.Foundation.dateWithTimeIntervalSince1970
import platform.Foundation.stringByAddingPercentEncodingWithAllowedCharacters
import platform.Foundation.timeIntervalSince1970
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIPasteboard
import platform.UIKit.UIViewController
import platform.UIKit.UIWindow
import platform.UIKit.UIWindowScene
import platform.UIKit.popoverPresentationController

internal val LocalIosToastNotifier = staticCompositionLocalOf<(String) -> Unit> { {} }

@OptIn(ExperimentalForeignApi::class)
class IosPlatformServices(
    private val onShowMessage: (String) -> Unit
) : PlatformServices {

    override fun copyToClipboard(label: String, text: String, feedbackMessage: String) {
        UIPasteboard.generalPasteboard.string = text
        showMessage(feedbackMessage)
    }

    override fun showMessage(message: String) {
        onShowMessage(message)
    }

    override fun openStoreReview(fallbackMessage: String) {
        val reviewUrl = NSURL.URLWithString("https://apps.apple.com")
        if (reviewUrl != null && UIApplication.sharedApplication.canOpenURL(reviewUrl)) {
            UIApplication.sharedApplication.openURL(
                reviewUrl,
                options = emptyMap<Any?, Any>(),
                completionHandler = { ok -> if (!ok) showMessage(fallbackMessage) }
            )
        } else {
            showMessage(fallbackMessage)
        }
    }

    override fun shareText(subject: String, text: String, chooserTitle: String) {
        val controller = topMostViewController() ?: return
        val activity = UIActivityViewController(activityItems = listOf(text), applicationActivities = null)
        activity.popoverPresentationController?.apply {
            sourceView = controller.view
            val bounds = controller.view.bounds
            sourceRect = bounds
            permittedArrowDirections = 0uL
        }
        controller.presentViewController(activity, animated = true, completion = null)
    }

    override fun openSupportEmail(email: String, subject: String, fallbackToast: String) {
        val nsSubject = NSString.create(string = subject)
        val encodedSubject = nsSubject.stringByAddingPercentEncodingWithAllowedCharacters(
            NSCharacterSet.URLQueryAllowedCharacterSet
        ) ?: ""
        val mailUrl = NSURL.URLWithString("mailto:$email?subject=$encodedSubject")
        if (mailUrl != null && UIApplication.sharedApplication.canOpenURL(mailUrl)) {
            UIApplication.sharedApplication.openURL(
                mailUrl,
                options = emptyMap<Any?, Any>(),
                completionHandler = { ok -> if (!ok) showMessage(fallbackToast) }
            )
        } else {
            showMessage(fallbackToast)
        }
    }

    override fun formatHourMinute(timestampMillis: Long): String {
        val formatter = NSDateFormatter().apply {
            dateFormat = "HH:mm"
            locale = NSLocale.currentLocale
        }
        return formatter.stringFromDate(NSDate.dateWithTimeIntervalSince1970(timestampMillis / 1000.0))
    }

    override fun formatMonthDayHourMinute(timestampMillis: Long): String {
        val formatter = NSDateFormatter().apply {
            dateFormat = "dd.MM HH:mm"
            locale = NSLocale.currentLocale
        }
        return formatter.stringFromDate(NSDate.dateWithTimeIntervalSince1970(timestampMillis / 1000.0))
    }

    override fun startOfTodayMillis(): Long {
        val startOfDay = NSCalendar.currentCalendar.startOfDayForDate(NSDate())
        return (startOfDay.timeIntervalSince1970 * 1000.0).toLong()
    }

    private fun topMostViewController(): UIViewController? {
        val windowScene = UIApplication.sharedApplication.connectedScenes
            .filterIsInstance<UIWindowScene>()
            .firstOrNull()
        val keyWindow = windowScene?.windows
            ?.filterIsInstance<UIWindow>()
            ?.firstOrNull { it.isKeyWindow() }
            ?: UIApplication.sharedApplication.keyWindow
        var top = keyWindow?.rootViewController
        while (top?.presentedViewController != null) {
            top = top.presentedViewController
        }
        return top
    }
}

actual fun currentTimeMillis(): Long =
    (NSDate().timeIntervalSince1970 * 1000.0).toLong()

@Composable
actual fun rememberPlatformServices(): PlatformServices {
    val notifier = LocalIosToastNotifier.current
    return remember(notifier) { IosPlatformServices(notifier) }
}
