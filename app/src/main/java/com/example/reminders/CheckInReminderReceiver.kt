package com.example.reminders

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

class CheckInReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val slotLabel = intent.getStringExtra(EXTRA_SLOT_LABEL) ?: "Check-In"
        val slotCode = intent.getIntExtra(EXTRA_SLOT_CODE, 100)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Daily Somatrix Check-Ins",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Gentle morning, afternoon, and evening somatic check-in reminders."
            }
            nm.createNotificationChannel(channel)
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context,
            slotCode,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val message = when (slotLabel) {
            "Morning" -> "Gentle check-in: log your baseline, Stability Score & sleep."
            "Afternoon" -> "Midday pause: notice any dips, somatic cues, or doses."
            "Night" -> "Night bridge (11p–2a): record overnight symptoms between days."
            else -> "Evening wrap-up: note late flares, onset times & rest."
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Somatrix · $slotLabel")
            .setContentText(message)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()

        nm.notify(slotCode, notification)
    }

    companion object {
        const val CHANNEL_ID = "somatrix_checkins"
        const val EXTRA_SLOT_LABEL = "slot_label"
        const val EXTRA_SLOT_CODE = "slot_code"
    }
}
