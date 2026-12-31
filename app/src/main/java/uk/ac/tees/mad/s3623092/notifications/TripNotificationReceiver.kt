package uk.ac.tees.mad.s3623092.notifications

import android.Manifest
import android.R
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import uk.ac.tees.mad.s3623092.MainActivity

class TripNotificationReceiver : BroadcastReceiver() {

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    override fun onReceive(
        context: Context,
        intent: Intent
    ) {
        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val notificationManager =
            NotificationManagerCompat.from(context)

        if (!notificationManager.areNotificationsEnabled()) {
            return
        }

        createNotificationChannel(context)

        val tripId =
            intent.getLongExtra(
                TripNotificationScheduler.EXTRA_TRIP_ID,
                0L
            )

        val title =
            intent.getStringExtra(
                TripNotificationScheduler
                    .EXTRA_NOTIFICATION_TITLE
            ) ?: "TravelPack reminder"

        val message =
            intent.getStringExtra(
                TripNotificationScheduler
                    .EXTRA_NOTIFICATION_MESSAGE
            ) ?: "You have an upcoming trip."

        val openAppIntent =
            Intent(
                context,
                MainActivity::class.java
            ).apply {
                flags =
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP
            }

        val openAppPendingIntent =
            PendingIntent.getActivity(
                context,
                tripId.hashCode(),
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE
            )

        val notification =
            NotificationCompat.Builder(
                context,
                CHANNEL_ID
            )
                .setSmallIcon(
                    R.drawable.ic_dialog_info
                )
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(
                    NotificationCompat.BigTextStyle()
                        .bigText(message)
                )
                .setContentIntent(
                    openAppPendingIntent
                )
                .setPriority(
                    NotificationCompat.PRIORITY_HIGH
                )
                .setCategory(
                    NotificationCompat.CATEGORY_REMINDER
                )
                .setAutoCancel(true)
                .setDefaults(
                    NotificationCompat.DEFAULT_ALL
                )
                .build()

        val notificationId =
            31 * tripId.hashCode() +
                    intent.action.orEmpty().hashCode()

        notificationManager.notify(
            notificationId,
            notification
        )
    }

    private fun createNotificationChannel(
        context: Context
    ) {
        if (
            Build.VERSION.SDK_INT <
            Build.VERSION_CODES.O
        ) {
            return
        }

        val channel =
            NotificationChannel(
                CHANNEL_ID,
                "Trip reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description =
                    "Notifications for upcoming TravelPack trips."
            }

        val manager =
            context.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager

        manager.createNotificationChannel(channel)
    }

    companion object {
        private const val CHANNEL_ID =
            "travelpack_trip_reminders"
    }
}