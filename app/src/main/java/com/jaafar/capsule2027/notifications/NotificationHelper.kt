package com.jaafar.capsule2027.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.jaafar.capsule2027.MainActivity
import com.jaafar.capsule2027.R
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notif_channel_desc)
                enableVibration(true)
                setShowBadge(true)
            }
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    fun hasPostPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showDailyReminder(date: LocalDate = LocalDate.now()) {
        if (!hasPostPermission()) return
        ensureChannel()

        val bodies = listOf(
            R.string.notif_daily_body_1,
            R.string.notif_daily_body_2,
            R.string.notif_daily_body_3
        )
        val bodyRes = bodies[(date.dayOfYear - 1).coerceAtLeast(0) % bodies.size]

        val captureIntent = Intent(context, MainActivity::class.java).apply {
            action = ACTION_QUICK_CAPTURE
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            REQ_QUICK_CAPTURE,
            captureIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setContentTitle(context.getString(R.string.notif_daily_title))
            .setContentText(context.getString(bodyRes))
            .setStyle(NotificationCompat.BigTextStyle().bigText(context.getString(bodyRes)))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIF_ID_DAILY, notification)
    }

    fun showUnlockNotification() {
        if (!hasPostPermission()) return
        ensureChannel()

        val openIntent = Intent(context, MainActivity::class.java).apply {
            action = ACTION_OPEN_RECAP
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            REQ_OPEN_RECAP,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setContentTitle(context.getString(R.string.notif_unlock_title))
            .setContentText(context.getString(R.string.notif_unlock_body))
            .setStyle(NotificationCompat.BigTextStyle().bigText(context.getString(R.string.notif_unlock_body)))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_EVENT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIF_ID_UNLOCK, notification)
    }

    companion object {
        const val CHANNEL_ID = "jaafarcapsule_2027_daily_reminder"
        const val ACTION_QUICK_CAPTURE = "com.jaafar.capsule2027.ACTION_QUICK_CAPTURE"
        const val ACTION_OPEN_RECAP = "com.jaafar.capsule2027.ACTION_OPEN_RECAP"
        const val EXTRA_IS_UNLOCK = "extra_is_unlock"
        private const val REQ_QUICK_CAPTURE = 202701
        private const val REQ_OPEN_RECAP = 202702
        private const val NOTIF_ID_DAILY = 2701
        private const val NOTIF_ID_UNLOCK = 2801
    }
}
