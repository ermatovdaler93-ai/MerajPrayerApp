package tj.meraj.prayertimes

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar
import java.util.Date

object PrayerAlarmScheduler {
    private const val PREFS = "meraj_prayer_settings"

    fun scheduleNextDays(context: Context, days: Int = 4) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val now = System.currentTimeMillis()
        for (offset in 0 until days) {
            val calendar = Calendar.getInstance().apply {
                timeInMillis = now
                add(Calendar.DAY_OF_YEAR, offset)
            }
            val date = calendar.time
            val dayKey = calendar.get(Calendar.YEAR) * 1000 + calendar.get(Calendar.DAY_OF_YEAR)
            PrayerTimeCalculator.calculate(date).forEachIndexed { index, entry ->
                val key = entry.prayer.name.lowercase()
                val prayerAt = entry.time.time
                val prayerCode = dayKey * 10 + index * 2
                val reminderCode = prayerCode + 1
                val prayerEnabled = prefs.getBoolean("enabled_" + key, true)
                val reminderEnabled = prefs.getBoolean("reminder_" + key, true)
                if (prayerAt > now && prayerEnabled) {
                    setAlarm(context, manager, prayerCode, prayerAt, false, entry.titleTg, index)
                } else cancelAlarm(context, manager, prayerCode, false, index)
                val reminderAt = prayerAt - 5 * 60 * 1000L
                if (reminderAt > now && reminderEnabled) {
                    setAlarm(context, manager, reminderCode, reminderAt, true, entry.titleTg, index)
                } else cancelAlarm(context, manager, reminderCode, true, index)
            }
        }
    }

    private fun makePending(
        context: Context,
        requestCode: Int,
        reminder: Boolean,
        prayerIndex: Int,
        title: String
    ): PendingIntent {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            putExtra(PrayerAlarmReceiver.EXTRA_PRAYER_NAME, title)
            putExtra(PrayerAlarmReceiver.EXTRA_IS_REMINDER, reminder)
            putExtra(PrayerAlarmReceiver.EXTRA_NOTIFICATION_ID, prayerIndex * 2 + if (reminder) 1 else 0)
        }
        return PendingIntent.getBroadcast(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun setAlarm(context: Context, manager: AlarmManager, code: Int, at: Long, reminder: Boolean, title: String, index: Int) {
        val pending = makePending(context, code, reminder, index, title)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
            else manager.setExact(AlarmManager.RTC_WAKEUP, at, pending)
        } catch (_: SecurityException) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
            else manager.set(AlarmManager.RTC_WAKEUP, at, pending)
        }
    }

    private fun cancelAlarm(context: Context, manager: AlarmManager, code: Int, reminder: Boolean, index: Int) {
        val pending = makePending(context, code, reminder, index, "")
        manager.cancel(pending)
        pending.cancel()
    }
}
