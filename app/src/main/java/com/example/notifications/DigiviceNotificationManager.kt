package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

enum class DigiviceAlertType(val notificationId: Int, val channelId: String, val cooldownKey: String) {
    HUNGRY(1001, DigiviceNotificationManager.CHANNEL_CARE_ID, "last_notify_hungry"),
    HYGIENE(1002, DigiviceNotificationManager.CHANNEL_CARE_ID, "last_notify_hygiene"),
    SICK(1003, DigiviceNotificationManager.CHANNEL_CARE_ID, "last_notify_sick"),
    EVOLUTION_READY(1004, DigiviceNotificationManager.CHANNEL_MILESTONES_ID, "last_notify_evo_ready"),
    EVOLUTION_COMPLETE(1005, DigiviceNotificationManager.CHANNEL_MILESTONES_ID, "last_notify_evo_complete"),
    FITNESS_GOAL(1006, DigiviceNotificationManager.CHANNEL_MILESTONES_ID, "last_notify_fit_goal"),
    CARE_CHECKIN(1007, DigiviceNotificationManager.CHANNEL_CARE_ID, "last_notify_checkin"),
    TEST_ALERT(1099, DigiviceNotificationManager.CHANNEL_MILESTONES_ID, "last_notify_test")
}

class DigiviceNotificationManager(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    init {
        ensureChannelsCreated()
    }

    fun ensureChannelsCreated() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        val careChannel = NotificationChannel(
            CHANNEL_CARE_ID,
            appContext.getString(R.string.channel_care_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = appContext.getString(R.string.channel_care_desc)
        }

        val milestoneChannel = NotificationChannel(
            CHANNEL_MILESTONES_ID,
            appContext.getString(R.string.channel_milestones_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = appContext.getString(R.string.channel_milestones_desc)
        }

        manager.createNotificationChannel(careChannel)
        manager.createNotificationChannel(milestoneChannel)
    }

    fun isNotificationsEnabledPref(): Boolean =
        prefs.getBoolean(KEY_NOTIFICATIONS_ENABLED, false)

    fun setNotificationsEnabledPref(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_NOTIFICATIONS_ENABLED, enabled).apply()
        if (enabled && hasSystemNotificationPermission()) {
            schedulePeriodicCareCheckIn()
        } else {
            cancelPeriodicCareCheckIn()
        }
    }

    fun hasSystemNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun canPostNotifications(): Boolean =
        isNotificationsEnabledPref() && hasSystemNotificationPermission()

    fun notifyIfEligible(
        type: DigiviceAlertType,
        title: String,
        body: String,
        nowMillis: Long = System.currentTimeMillis(),
        cooldownMs: Long = DEFAULT_COOLDOWN_MS,
        bypassCooldown: Boolean = false
    ): Boolean {
        if (!canPostNotifications()) return false
        if (!bypassCooldown) {
            val lastSent = prefs.getLong(type.cooldownKey, 0L)
            if (lastSent > 0L && nowMillis - lastSent < cooldownMs) return false
        }

        ensureChannelsCreated()
        val launchIntent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            appContext,
            type.notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val priority = if (type.channelId == CHANNEL_MILESTONES_ID) {
            NotificationCompat.PRIORITY_HIGH
        } else {
            NotificationCompat.PRIORITY_DEFAULT
        }

        val notification = NotificationCompat.Builder(appContext, type.channelId)
            .setSmallIcon(R.drawable.ic_digivice_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(priority)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        return runCatching {
            NotificationManagerCompat.from(appContext).notify(type.notificationId, notification)
            prefs.edit().putLong(type.cooldownKey, nowMillis).apply()
            true
        }.getOrDefault(false)
    }

    fun schedulePeriodicCareCheckIn() {
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pending = createReminderPendingIntent()
        val triggerAt = SystemClock.elapsedRealtime() + AlarmManager.INTERVAL_HOUR * 2L
        runCatching {
            alarmManager.setInexactRepeating(
                AlarmManager.ELAPSED_REALTIME_WAKEUP,
                triggerAt,
                AlarmManager.INTERVAL_HALF_DAY,
                pending
            )
        }
    }

    fun cancelPeriodicCareCheckIn() {
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        runCatching {
            alarmManager.cancel(createReminderPendingIntent())
        }
    }

    private fun createReminderPendingIntent(): PendingIntent {
        val intent = Intent(appContext, DigiviceReminderReceiver::class.java).apply {
            action = ACTION_CARE_CHECKIN
        }
        return PendingIntent.getBroadcast(
            appContext,
            REMINDER_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        const val PREFS_NAME = "digivpet_alerts_prefs"
        const val KEY_NOTIFICATIONS_ENABLED = "notifications_enabled"
        const val CHANNEL_CARE_ID = "digivice_care_alerts"
        const val CHANNEL_MILESTONES_ID = "digivice_milestones"
        const val ACTION_CARE_CHECKIN = "com.example.notifications.ACTION_CARE_CHECKIN"
        const val DEFAULT_COOLDOWN_MS = 15L * 60L * 1000L
        private const val REMINDER_REQUEST_CODE = 4201
    }
}
