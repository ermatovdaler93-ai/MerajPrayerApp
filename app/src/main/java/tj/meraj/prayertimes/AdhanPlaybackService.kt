package tj.meraj.prayertimes

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import java.io.File
import java.net.URL

class AdhanPlaybackService : Service() {
    @Volatile private var destroyed = false
    private var player: MediaPlayer? = null
    private val audioUrl = "https://upload.wikimedia.org/wikipedia/commons/b/b0/Beautiful_adhan.ogg"

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        createChannel()
        startForeground(ADHAN_NOTIFICATION_ID, buildNotification())
        Thread {
            try {
                val audioFile = File(filesDir, "adhan_cc0.ogg")
                if (!audioFile.exists() || audioFile.length() == 0L) {
                    val temp = File(filesDir, "adhan_cc0.tmp")
                    URL(audioUrl).openStream().use { input -> temp.outputStream().use { output -> input.copyTo(output) } }
                    if (!temp.renameTo(audioFile)) throw IllegalStateException("Could not save adhan audio")
                }
                val main = android.os.Handler(mainLooper)
                main.post {
                    if (destroyed) return@post
                    val media = MediaPlayer()
                    player = media
                    media.setWakeMode(this@AdhanPlaybackService, android.os.PowerManager.PARTIAL_WAKE_LOCK)
                    media.setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
                    media.setDataSource(audioFile.absolutePath)
                    val volume = getSharedPreferences("meraj_prayer_settings", MODE_PRIVATE).getFloat("adhan_volume", 1f).coerceIn(0f, 1f)
                    media.setVolume(volume, volume)
                    media.setOnCompletionListener { stopSelf() }
                    media.setOnErrorListener { _, _, _ -> stopSelf(); true }
                    media.setOnPreparedListener { it.start() }
                    media.prepareAsync()
                }
            } catch (_: Exception) {
                stopSelf()
            }
        }.start()
        return START_NOT_STICKY
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(NotificationChannel(ADHAN_CHANNEL, "Азон", NotificationManager.IMPORTANCE_LOW))
        }
    }

    private fun buildNotification(): Notification =
        NotificationCompat.Builder(this, ADHAN_CHANNEL)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Азон")
            .setContentText("Азон дар ҳоли пахш аст")
            .setOngoing(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()

    override fun onDestroy() {
        destroyed = true
        player?.runCatching { stop() }
        player?.release()
        player = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }

    companion object {
        const val ADHAN_CHANNEL = "adhan_playback"
        const val ADHAN_NOTIFICATION_ID = 7001
    }
}
