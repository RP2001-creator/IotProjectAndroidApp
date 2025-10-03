package com.example.iotapp

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

fun scheduleRelayOff(context: Context, schedule: Schedule) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    val hour24 = if (schedule.isAm) {
        schedule.hour % 12
    } else {
        (schedule.hour % 12) + 12
    }

    val intent = Intent(context, RelayReceiver::class.java).apply {
        putExtra("schedule_id", schedule.id) // pass ID if needed
    }

    val requestCode = (hour24 * 100 + schedule.minute) + schedule.repeatDays.hashCode()
    val pendingIntent = PendingIntent.getBroadcast(
        context,
        requestCode,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val calendar = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, hour24)
        set(Calendar.MINUTE, schedule.minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    if (schedule.repeatDays.isEmpty()) {
        // One-time schedule
        if (calendar.timeInMillis <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }
        setExactAlarm(alarmManager, calendar.timeInMillis, pendingIntent)
    } else {
        // Weekly repeat
        schedule.repeatDays.forEach { dayOfWeek ->
            val repeatCalendar = calendar.clone() as Calendar
            repeatCalendar.set(Calendar.DAY_OF_WEEK, dayOfWeek)

            if (repeatCalendar.timeInMillis <= System.currentTimeMillis()) {
                repeatCalendar.add(Calendar.WEEK_OF_YEAR, 1)
            }

            setExactAlarm(alarmManager, repeatCalendar.timeInMillis, pendingIntent)
        }
    }
}

/**
 * Cancel a scheduled alarm.
 */
fun cancelRelaySchedule(context: Context, schedule: Schedule) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    val hour24 = if (schedule.isAm) {
        schedule.hour % 12
    } else {
        (schedule.hour % 12) + 12
    }

    val intent = Intent(context, RelayReceiver::class.java).apply {
        putExtra("schedule_id", schedule.id)
    }

    val requestCode = (hour24 * 100 + schedule.minute) + schedule.repeatDays.hashCode()
    val pendingIntent = PendingIntent.getBroadcast(
        context,
        requestCode,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    alarmManager.cancel(pendingIntent)
}

private fun setExactAlarm(alarmManager: AlarmManager, triggerAtMillis: Long, pendingIntent: PendingIntent) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    } catch (e: SecurityException) {
        e.printStackTrace()
    }
}
