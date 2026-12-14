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

    fun scheduleNextDays(context: Context, days: Int = 3) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val now = System.currentTimeMillis()
        for (offset in 0 until days) {
            val date = Calendar.getInstance().apply {
                timeInMillis = now
                add(Calendar.DAY_OF_YEAR, offset)
            }.time
            PrayerTimeCalculator.calculate(date).forEachIndexed { index, entry ->
                val key = entry.prayer.name.lowercase()
                val prayerEnabled = prefs.getBoolean("enabled_$key", true)
                val reminderEnabled = prefs.getBoolean("reminder_$key", true)
                val prayerAt = entry.time.time
                if (prayerAt > now && prayerEnabled) {
                    setAlarm(context, alarmManager, index, prayerAt, false, entry.titleTg)
                }
                val reminderAt = prayerAt - 5 * 60 * 1000L
                if (reminderAt > now && reminderEnabled) {
                    setAlarm(context, alarmManager, index, reminderAt, true, entry.titleTg)
                }
            }
        }
    }

    private fun setAlarm(
        context: Context,
        manager: AlarmManager,
        prayerIndex: Int,
        at: Long,
        reminder: Boolean,
        title: String
    ) {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            putExtra(PrayerAlarmReceiver.EXTRA_PRAYER_NAME, title)
            putExtra(PrayerAlarmReceiver.EXTRA_IS_REMINDER, reminder)
            putExtra(PrayerAlarmReceiver.EXTRA_NOTIFICATION_ID, prayerIndex * 2 + if (reminder) 1 else 0)
        }
        val requestCode = ((at / 60_000L).toInt() * 31) xor (prayerIndex * 2 + if (reminder) 1 else 0)
        val pending = PendingIntent.getBroadcast(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
        } else {
            manager.setExact(AlarmManager.RTC_WAKEUP, at, pending)
        }
    }
}
