package com.application.pos.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.core.app.NotificationCompat
import com.application.pos.MainActivity
import com.pos.ui.R
import com.pos.utils.Notification
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlin.math.abs
import kotlin.random.Random

/**
 * A utility class for creating and sending notifications.
 *
 * This class handles the creation of a notification channel and provides a method to send notifications
 * with customizable titles and bodies.
 *
 * @property context The application context used to access system services.
 */
class NotificationHelper @Inject constructor(@ApplicationContext private val context: Context) {

    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager


    /**
     * Initializes the Notification class by creating a notification channel.
     *
     * This constructor creates a notification channel with the specified ID and name,
     * setting its importance to high. This ensures that notifications are displayed
     * prominently to the user.
     */
    init {
        notificationManager.createNotificationChannel(
            NotificationChannel(
                Notification.CHANNEL_ID,
                Notification.CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            )
        )

    }


    /**
     * Sends a notification with the specified title and body.
     *
     * This method builds a notification using NotificationCompat.Builder, sets the small icon,
     * title, body, and style (BigTextStyle). It also configures the notification to auto-cancel,
     * vibrate, and play the default notification sound.
     *
     * @param title The title of the notification.
     * @param body The body text of the notification.
     */
    fun sendNotification(title: String, body: String) {
        val bigTextStyle = NotificationCompat.BigTextStyle().bigText(body)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(
            context,
            Notification.CHANNEL_ID
        )  // This variable is holding the builder of notification
            .setSmallIcon(R.drawable.logo_bongaon_municipalty)
            .setAutoCancel(true)
            .setOngoing(true)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(bigTextStyle)
            .setContentIntent(pendingIntent)
            .setVibrate(longArrayOf(0, 500, 250, 500))
            .setSound(Settings.System.DEFAULT_NOTIFICATION_URI)
            .build()

        notificationManager.notify(abs(Random.Default.nextInt()), notification)

    }
}