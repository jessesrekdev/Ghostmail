package com.jessedev.ghostmail.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.jessedev.ghostmail.MainActivity
import com.jessedev.ghostmail.CopyOtpActivity
import com.jessedev.ghostmail.data.provider.OtpExtractor
import com.jessedev.ghostmail.R
import com.jessedev.ghostmail.data.model.EmailMessage

object NotificationHelper {
    private const val CHANNEL_ID = "ghostmail_inbox_channel"
    private const val CHANNEL_NAME = "GhostMail Inbox"
    private const val CHANNEL_DESC = "Notifications for newly received temporary emails"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = CHANNEL_DESC
                enableVibration(true)
                enableLights(true)
                setShowBadge(true)
                lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            manager?.createNotificationChannel(channel)
        }
    }

    fun showEmailNotification(context: Context, message: EmailMessage) {
        createNotificationChannel(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("MESSAGE_ID", message.id)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            message.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val senderName = message.sender.split("<").first().trim().replace("\"", "").ifEmpty { "New Email Received" }
        val otp = (message.otpCode ?: OtpExtractor.extract(message.subject, message.excerpt)).takeIf { it?.matches(Regex("[0-9]{4,8}")) == true }
        val title = if (otp != null) "Verification Code: $otp" else senderName
        val contentText = message.subject.ifEmpty { message.excerpt }
        val copyIntent = otp?.let { code ->
            val copy = Intent(context, CopyOtpActivity::class.java).apply {
                putExtra("OTP_CODE", code)
                putExtra("OTP_CREATED_AT", System.currentTimeMillis())
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION
            }
            PendingIntent.getActivity(context, message.id.hashCode(), copy, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        }

        val largeIcon = try {
            BitmapFactory.decodeResource(context.resources, R.mipmap.ic_launcher)
        } catch (_: Exception) {
            null
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_ghost)
            .setColor(0xFF8A3FFC.toInt())
            .setBadgeIconType(NotificationCompat.BADGE_ICON_SMALL)
            .apply {
                if (largeIcon != null) {
                    setLargeIcon(largeIcon)
                }
            }
            .setContentTitle(title)
            .setContentText(contentText)
            .setCategory(NotificationCompat.CATEGORY_EMAIL)
            .apply {
                if (copyIntent != null) {
                    addAction(android.R.drawable.ic_menu_save, "Copy code", copyIntent)
                    addAction(android.R.drawable.ic_menu_view, "Open email", pendingIntent)
                    setPublicVersion(NotificationCompat.Builder(context, CHANNEL_ID)
                        .setSmallIcon(R.drawable.ic_notification_ghost)
                        .setContentTitle("Ghost Mail")
                        .setContentText("New verification email")
                        .build())
                }
            }
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("${message.subject}\n\n${message.excerpt}")
                    .setSummaryText(senderName)
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setVisibility(if (otp != null) NotificationCompat.VISIBILITY_PRIVATE else NotificationCompat.VISIBILITY_PUBLIC)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(message.id.hashCode(), notification)
        } catch (_: SecurityException) {
            // Handled when permission is not granted on Android 13+
        }
    }
}
