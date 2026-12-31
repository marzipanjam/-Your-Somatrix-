package com.example.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.Calendar

object ReminderScheduler {

    private const val REQ_MORNING = 3101
    private const val REQ_AFTERNOON = 3102
    private const val REQ_EVENING = 3103
    private const val REQ_NIGHT = 3104

    fun syncReminders(
        context: Context,
        enabled: Boolean,
        morningEnabled: Boolean,
        afternoonEnabled: Boolean,
        eveningEnabled: Boolean,
        nightEnabled: Boolean,
        morningMinutes: Int,
        afternoonMinutes: Int,
        eveningMinutes: Int,
        nightMinutes: Int
    ) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        if (enabled && morningEnabled) scheduleDaily(context, am, REQ_MORNING, "Morning", morningMinutes)
        else cancel(context, am, REQ_MORNING)

        if (enabled && afternoonEnabled) scheduleDaily(context, am, REQ_AFTERNOON, "Afternoon", afternoonMinutes)
        else cancel(context, am, REQ_AFTERNOON)

        if (enabled && eveningEnabled) scheduleDaily(context, am, REQ_EVENING, "Evening", eveningMinutes)
        else cancel(context, am, REQ_EVENING)

        if (enabled && nightEnabled) scheduleDaily(context, am, REQ_NIGHT, "Night", nightMinutes)
        else cancel(context, am, REQ_NIGHT)
    }

    private fun scheduleDaily(
        context: Context,
        am: AlarmManager,
        reqCode: Int,
        label: String,
        minutesOfDay: Int
    ) {
        val intent = Intent(context, CheckInReminderReceiver::class.java).apply {
            putExtra(CheckInReminderReceiver.EXTRA_SLOT_LABEL, label)
            putExtra(CheckInReminderReceiver.EXTRA_SLOT_CODE, reqCode)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, (minutesOfDay / 60).coerceIn(0, 23))
            set(Calendar.MINUTE, (minutesOfDay % 60).coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        am.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            cal.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pi
        )
    }

    private fun cancel(context: Context, am: AlarmManager, reqCode: Int) {
        val intent = Intent(context, CheckInReminderReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) am.cancel(pi)
    }
}
