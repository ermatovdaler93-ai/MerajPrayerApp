package tj.meraj.prayertimes

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayerName = intent.getStringExtra(EXTRA_PRAYER_NAME) ?: "Намоз"
        val isReminder = intent.getBooleanExtra(EXTRA_IS_REMINDER, false)
        val channelId = if (isReminder) CHANNEL_REMINDER else CHANNEL_ADHAN
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelName = if (isReminder) "Ёдрасонии намоз" else "Вақти намоз"
            val importance = if (isReminder) NotificationManager.IMPORTANCE_DEFAULT else NotificationManager.IMPORTANCE_HIGH
            manager.createNotificationChannel(NotificationChannel(channelId, channelName, importance))
        }

        val title = if (isReminder) "$prayerName — 5 дақиқа мондааст" else "Вақти намози $prayerName"
        val body = if (isReminder) "Омодагӣ ба намозро фаромӯш накунед." else "Вақти намоз фаро расид."
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(if (isReminder) NotificationCompat.PRIORITY_DEFAULT else NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        manager.notify(intent.getIntExtra(EXTRA_NOTIFICATION_ID, 100), notification)
        val adhanEnabled = context.getSharedPreferences("meraj_prayer_settings", Context.MODE_PRIVATE).getBoolean("adhan_enabled", true)
        if (!isReminder && adhanEnabled) {
            try {
                ContextCompat.startForegroundService(context, Intent(context, AdhanPlaybackService::class.java))
            } catch (_: Exception) {
                // The high-priority prayer notification remains available if playback cannot start.
            }
        }
        PrayerAlarmScheduler.scheduleNextDays(context)
    }

    companion object {
        const val EXTRA_PRAYER_NAME = "prayer_name"
        const val EXTRA_IS_REMINDER = "is_reminder"
        const val EXTRA_NOTIFICATION_ID = "notification_id"
        const val CHANNEL_REMINDER = "prayer_reminders"
        const val CHANNEL_ADHAN = "prayer_time"
    }
}
