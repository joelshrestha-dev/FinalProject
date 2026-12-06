package com.example.finalproject.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.StringRes
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.finalproject.MainActivity
import com.example.finalproject.R

internal object LinkNotifications {
    private const val CHANNEL_ID = "link_updates"
    private const val EXAMPLES_LOADED = 1
    private const val LINK_CLEANED = 2

    // Keep one pending notification per action while the first-run prompt is open.
    private val pendingMessages = mutableMapOf<Int, Int>()
    private var permissionRequestPending = false

    fun beginPermissionRequest(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || hasPermission(context)) {
            return false
        }

        val preferences = context.getSharedPreferences("link_notifications", Context.MODE_PRIVATE)
        if (preferences.getBoolean("permission_requested", false)) return false

        preferences.edit().putBoolean("permission_requested", true).apply()
        permissionRequestPending = true
        return true
    }

    fun finishPermissionRequest(context: Context, granted: Boolean) {
        permissionRequestPending = false
        val messages = pendingMessages.toMap()
        pendingMessages.clear()
        if (granted) messages.forEach { (id, message) -> show(context, id, message) }
    }

    fun examplesLoaded(context: Context) =
        show(context, EXAMPLES_LOADED, R.string.notification_examples_loaded)

    fun linkCleaned(context: Context) =
        show(context, LINK_CLEANED, R.string.notification_link_cleaned)

    private fun hasPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    private fun show(context: Context, id: Int, @StringRes message: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            if (permissionRequestPending) pendingMessages[id] = message
            return
        }

        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.notification_channel_link_updates),
                    NotificationManager.IMPORTANCE_HIGH,
                )
            )
        }

        val openApp = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        val contentIntent = PendingIntent.getActivity(
            context, 0, openApp, PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(message))
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        manager.notify(id, notification)
    }
}
